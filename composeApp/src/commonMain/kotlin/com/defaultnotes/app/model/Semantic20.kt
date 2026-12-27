package com.defaultnotes.app.model

import kotlin.math.max
import kotlin.math.sqrt

// ==================== 2.0: On-device semantic search ====================

data class SemanticHit(
    val note: Note,
    val score: Float,
    val matchedTerms: List<String>,
    val snippet: String,
) {
    val scorePercent: Int get() = (score.coerceIn(0f, 1f) * 100).toInt()
}

/**
 * Sparse TF-IDF vector index with pseudo-relevance query expansion.
 * Everything runs locally: no embeddings are downloaded and no text leaves the device.
 */
class SemanticIndex(notes: List<Note>) {
    private data class Entry(
        val note: Note,
        val vector: Map<String, Float>,
        val norm: Float,
        val sentences: List<String>,
    )

    private val entries: List<Entry>
    private val documentFrequency: Map<String, Int>
    private val coOccurrence: Map<String, Map<String, Float>>
    private val corpusTerms: Map<String, Float>

    init {
        val active = notes.filter { !it.isDeleted }
        val docVectors = active.map { note -> semanticTerms("${note.displayTitle} ${note.tags.joinToString(" ")} ${note.content}") }
        val df = HashMap<String, Int>()
        docVectors.forEach { terms ->
            terms.toSet().forEach { term -> df[term] = (df[term] ?: 0) + 1 }
        }
        documentFrequency = df
        val n = max(1, active.size)
        val idf = HashMap<String, Float>()
        df.forEach { (term, count) ->
            idf[term] = kotlin.math.log(1.0 + n.toDouble() / count, kotlin.math.E).toFloat() + 0.25f
        }
        entries = active.mapIndexed { index, note ->
            val tf = HashMap<String, Int>()
            docVectors[index].forEach { tf[it] = (tf[it] ?: 0) + 1 }
            val vector = tf.mapValues { (term, count) ->
                (1.0 + kotlin.math.log(count.toDouble(), kotlin.math.E)).toFloat() * (idf[term] ?: 1f)
            }
            val norm = sqrt(vector.values.sumOf { it.toDouble() }).toFloat()
            Entry(
                note = note,
                vector = vector,
                norm = norm,
                sentences = aiSplitSentences("${note.displayTitle}\n${note.content}"),
            )
        }
        val termTotals = HashMap<String, Float>()
        val co = HashMap<String, HashMap<String, Float>>()
        entries.forEach { entry ->
            val top = entry.vector.entries.sortedByDescending { it.value }.take(14).map { it.key }
            top.forEach { term ->
                termTotals[term] = (termTotals[term] ?: 0f) + 1f
                top.forEach { other ->
                    if (other != term) {
                        val row = co.getOrPut(term) { HashMap() }
                        row[other] = (row[other] ?: 0f) + 1f
                    }
                }
            }
        }
        corpusTerms = termTotals
        coOccurrence = co.mapValues { (_, row) ->
            val total = row.values.sum()
            row.mapValues { (_, count) -> count / max(1f, total) }
        }
    }

    fun search(query: String, limit: Int = 12, minScore: Float = 0.04f): List<SemanticHit> {
        val rawTerms = semanticTerms(query)
        if (rawTerms.isEmpty() || entries.isEmpty()) return emptyList()
        val queryTf = HashMap<String, Int>()
        rawTerms.forEach { queryTf[it] = (queryTf[it] ?: 0) + 1 }
        val vector = HashMap<String, Float>()
        queryTf.forEach { (term, count) ->
            val idf = documentFrequency[term]?.let { n ->
                kotlin.math.log(1.0 + entries.size.toDouble() / n, kotlin.math.E).toFloat() + 0.25f
            } ?: (kotlin.math.log(1.0 + entries.size.toDouble(), kotlin.math.E).toFloat() + 0.6f)
            vector[term] = (1.0 + kotlin.math.log(count.toDouble(), kotlin.math.E)).toFloat() * idf
        }
        // Pseudo-relevance feedback: expand with terms that frequently co-occur in this library.
        val seeds = queryTf.entries.sortedByDescending { it.value }.take(4).map { it.key }
        seeds.forEach { seed ->
            coOccurrence[seed]?.entries?.sortedByDescending { it.value }?.take(2)?.forEach { (term, weight) ->
                if (term !in vector && (corpusTerms[term] ?: 0f) >= 1f) {
                    vector[term] = max(vector[term] ?: 0f, 0.22f * weight * (vector[seeds.first()] ?: 1f))
                }
            }
        }
        val queryNorm = sqrt(vector.values.sumOf { it.toDouble() }).toFloat()
        if (queryNorm <= 0f) return emptyList()
        val weights = vector.filterKeys { it in documentFrequency || it in corpusTerms }

        return entries.mapNotNull { entry ->
            var dot = 0f
            val matched = ArrayList<String>()
            weights.forEach { (term, weight) ->
                val docWeight = entry.vector[term] ?: return@forEach
                dot += weight * docWeight
                if (term in entry.vector && term.length >= 2) matched.add(term)
            }
            val denom = queryNorm * entry.norm
            if (denom <= 0f) return@mapNotNull null
            // Cosine similarity scaled to keep partial topical matches readable.
            val score = (dot / denom).coerceIn(0f, 1f)
            if (score < minScore) return@mapNotNull null
            val topTerms = matched.distinct()
                .sortedByDescending { entry.vector[it] ?: 0f }
                .take(5)
            SemanticHit(
                note = entry.note,
                score = score,
                matchedTerms = topTerms,
                snippet = semanticSnippet(entry.sentences, topTerms),
            )
        }.sortedByDescending { it.score }.take(max(0, limit))
    }
}

private fun semanticTerms(text: String): List<String> {
    val tokens = aiTokenize(text).toMutableList()
    val cjkRuns = Regex("[\\u3400-\\u4DBF\\u4E00-\\u9FFF\\u3040-\\u30FF\\uAC00-\\uD7AF]+")
    for (run in cjkRuns.findAll(text.lowercase())) {
        val s = run.value
        if (s.length >= 3) {
            for (i in 0..s.length - 3) tokens.add(s.substring(i, i + 3))
        }
    }
    return tokens
}

private fun semanticSnippet(sentences: List<String>, terms: List<String>): String {
    if (sentences.isEmpty()) return ""
    if (terms.isEmpty()) return sentences.first().take(140)
    val best = sentences.map { sentence ->
        val lower = sentence.lowercase()
        val hits = terms.count { lower.contains(it) }
        hits to sentence
    }.maxByOrNull { it.first }
    return (best?.second ?: sentences.first()).take(140)
}

fun semanticSearch(notes: List<Note>, query: String, limit: Int = 12): List<SemanticHit> =
    SemanticIndex(notes).search(query, limit)
