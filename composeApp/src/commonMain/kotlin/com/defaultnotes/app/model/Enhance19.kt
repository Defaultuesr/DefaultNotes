package com.defaultnotes.app.model

import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

// ==================== 1. Offline AI writing actions ====================

enum class AiAction(val key: String) {
    SUMMARIZE("summarize"),
    POLISH("polish"),
    EXPAND("expand"),
    SHORTEN("shorten"),
    CHECKLIST("checklist"),
    CONTINUE("continue"),
    TITLE("title"),
    KEYWORDS("keywords"),
    FORMAL("formal"),
    FRIENDLY("friendly"),
}

data class AiGenerated(
    val action: AiAction,
    val output: String,
    val inputLength: Int,
    val outputLength: Int,
    val keywords: List<String>,
) {
    val isEmpty: Boolean get() = output.isBlank()
}

private val AiStopWords = setOf(
    "the", "and", "for", "with", "that", "this", "from", "are", "was", "were", "have", "has",
    "not", "but", "you", "your", "our", "into", "about", "will", "can", "just", "all",
    "的", "了", "和", "是", "在", "有", "与", "也", "就", "不", "都", "而", "及", "或", "一个",
    "这个", "那个", "我们", "你们", "他们", "可以", "已经", "需要", "进行", "通过", "对于",
    "今日", "今天", "然后", "以及", "因为", "所以", "但是", "如果", "还是", "一下", "什么",
    "に", "は", "を", "が", "で", "と", "の", "も", "や", "する", "した", "です", "ます",
    "은", "는", "을", "를", "이", "가", "와", "과", "의", "에", "도", "하고",
    "de", "la", "el", "en", "y", "que", "los", "las", "un", "una", "para", "con", "por",
)

private val CjkRegex = Regex("[\\u3400-\\u4DBF\\u4E00-\\u9FFF\\u3040-\\u30FF\\uAC00-\\uD7AF]")
private val LatinWordRegex = Regex("[a-zA-Z][a-zA-Z0-9_-]{1,}")
private val SentenceSplitRegex = Regex("(?<=[。！？!?；;\\n])")

/** Tokenizes mixed CJK/Latin text into lowercased words and CJK bigrams for offline AI scoring. */
fun aiTokenize(text: String): List<String> {
    val lower = text.lowercase()
    val out = ArrayList<String>()
    for (word in LatinWordRegex.findAll(lower)) {
        val value = word.value
        if (value.length >= 2 && value !in AiStopWords) out.add(value)
    }
    val cjkRuns = Regex("[\\u3400-\\u4DBF\\u4E00-\\u9FFF\\u3040-\\u30FF\\uAC00-\\uD7AF]+")
    for (run in cjkRuns.findAll(lower)) {
        val s = run.value
        if (s.length == 1) {
            if (s !in AiStopWords) out.add(s)
            continue
        }
        for (i in 0 until s.length - 1) {
            val bi = s.substring(i, i + 2)
            if (bi !in AiStopWords) out.add(bi)
        }
        if (s.length <= 6) out.add(s)
    }
    return out
}

fun aiExtractKeywords(text: String, limit: Int = 8): List<String> {
    val tokens = aiTokenize(text)
    if (tokens.isEmpty()) return emptyList()
    val freq = HashMap<String, Int>()
    tokens.forEach { freq[it] = (freq[it] ?: 0) + 1 }
    val total = tokens.size.toFloat()
    return freq.entries
        .map { (term, count) ->
            val idf = kotlin.math.log(1.0 + total.toDouble() / max(1, count), kotlin.math.E).toFloat()
            val lengthBonus = if (term.length >= 3) 1.18f else 1f
            term to count.toFloat() * idf * lengthBonus
        }
        .sortedByDescending { it.second }
        .map { it.first }
        .distinct()
        .take(max(0, limit))
}

fun aiSplitSentences(text: String): List<String> = text
    .replace(Regex("\\r\\n?"), "\n")
    .split(SentenceSplitRegex)
    .map { it.trim() }
    .filter { it.isNotEmpty() && it != "-" }

fun aiSummarize(text: String, maxSentences: Int = 3): String {
    val sentences = aiSplitSentences(text)
    if (sentences.isEmpty()) return ""
    if (sentences.size <= maxSentences) return sentences.joinToString("\n")
    val keywords = aiExtractKeywords(text, 12).toSet()
    val scored = sentences.mapIndexed { index, sentence ->
        val tokens = aiTokenize(sentence)
        val overlap = tokens.count { it in keywords }
        val density = if (tokens.isEmpty()) 0f else overlap.toFloat() / tokens.size
        val position = when {
            index == 0 -> 1.6f
            index >= sentences.size - 2 -> 0.6f
            else -> 1f
        }
        val lengthFit = if (sentence.length in 12..140) 1.15f else 0.85f
        val score = (overlap * 0.35f + density * 2f + position) * lengthFit
        Triple(index, sentence, score)
    }
    val picked = scored.sortedByDescending { it.third }
        .take(max(1, maxSentences))
        .sortedBy { it.first }
    return picked.joinToString("\n") { it.second }
}

fun aiPolish(text: String): String {
    if (text.isBlank()) return ""
    val normalized = text.replace(Regex("\\r\\n?"), "\n")
        .split("\n")
        .joinToString("\n") { line -> line.trimEnd().replace(Regex("[ \\t]{2,}"), " ") }
        .replace(Regex("\\n{3,}"), "\n\n")
    val sb = StringBuilder()
    for (line in normalized.split("\n")) {
        val trimmed = line.trim()
        if (trimmed.isEmpty()) {
            if (sb.isNotEmpty() && !sb.endsWith("\n\n")) sb.append('\n')
            continue
        }
        val isListItem = trimmed.startsWith("- ") || trimmed.startsWith("* ") ||
            trimmed.startsWith("#") || trimmed.matches(Regex("^\\d+[.)].*"))
        if (isListItem) {
            sb.append(trimmed)
        } else if (sb.isEmpty() || sb.endsWith("\n\n") || sb.endsWith("\n")) {
            sb.append(trimmed)
        } else {
            sb.append(trimmed)
        }
        if (!trimmed.endsWith(".") && !trimmed.endsWith("。") && !trimmed.endsWith("!") &&
            !trimmed.endsWith("！") && !trimmed.endsWith("?") && !trimmed.endsWith("？") &&
            !trimmed.endsWith(":") && !trimmed.endsWith("：") && !isListItem &&
            CjkRegex.containsMatchIn(trimmed)
        ) {
            sb.append('。')
        }
        sb.append('\n')
    }
    return sb.toString().trim().replace(Regex("\\n{3,}"), "\n\n")
}

fun aiShorten(text: String, maxChars: Int = 240): String {
    val compact = aiSummarize(text, 2).replace(Regex("\\n+"), " ").trim()
    if (compact.length <= maxChars) return compact
    var cut = compact.take(maxChars)
    val lastStop = maxOf(cut.lastIndexOf('。'), cut.lastIndexOf('.'), cut.lastIndexOf('；'), cut.lastIndexOf(';'))
    if (lastStop > maxChars * 0.55) cut = cut.substring(0, lastStop + 1)
    return cut.trimEnd(' ', '，', ',', '、') + "…"
}

fun aiToChecklist(text: String): String {
    val lines = aiSplitSentences(text)
    if (lines.isEmpty()) return "- [ ] "
    return lines.joinToString("\n") { raw ->
        val line = raw.trim()
        when {
            line.startsWith("- [ ]") || line.startsWith("- [x]") || line.startsWith("- [X]") -> line
            line.startsWith("- ") || line.startsWith("* ") -> "- [ ] ${line.drop(2).trim()}"
            else -> "- [ ] ${line.trimEnd('。', '.', '；', ';')}"
        }
    }
}

fun aiExpand(text: String, noteTitle: String = ""): String {
    val source = text.trim()
    if (source.isEmpty()) return ""
    val keywords = aiExtractKeywords(source, 5)
    val topic = noteTitle.trim().ifEmpty { keywords.firstOrNull() ?: "本主题" }
    val sentences = aiSplitSentences(source)
    val sb = StringBuilder(source)
    sb.append("\n\n## 背景与目标\n")
    sb.append("围绕「").append(topic).append("」整理当前已知信息，重点梳理")
    if (keywords.isNotEmpty()) sb.append(keywords.take(3).joinToString("、")) else sb.append("核心要点")
    sb.append("之间的关联，并明确后续需要确认的问题。\n\n")
    sb.append("## 关键要点\n")
    sentences.take(4).forEachIndexed { index, sentence ->
        sb.append(index + 1).append(". ").append(sentence.trimEnd('。', '.')).append('\n')
    }
    sb.append("\n## 下一步行动\n")
    sb.append("- [ ] 补充「").append(topic).append("」的具体示例与依据\n")
    sb.append("- [ ] 核对遗漏信息并标注参考来源\n")
    sb.append("- [ ] 将结论同步到相关笔记\n")
    return sb.toString().trim()
}

fun aiContinue(text: String, noteTitle: String = ""): String {
    val keywords = aiExtractKeywords(text, 4)
    val focus = keywords.firstOrNull() ?: noteTitle.trim().ifEmpty { "当前内容" }
    val last = aiSplitSentences(text).lastOrNull()?.trimEnd('。', '.', '，', ',') ?: focus
    return buildString {
        append("\n\n## 继续思考\n")
        append("围绕「").append(focus).append("」，可以进一步补充：\n")
        append("- 为什么「").append(last.take(36)).append("」值得关注？\n")
        append("- 相关的背景、数据与反例有哪些？\n")
        append("- 下一步可验证的最小行动是什么？\n")
    }.trimStart()
}

fun aiSuggestTitle(text: String): String {
    val first = aiSplitSentences(text).firstOrNull()?.trim().orEmpty()
    val clean = first.trimStart('#', ' ', '-', '*').trimEnd('。', '.', '：', ':')
    if (clean.isNotEmpty()) return clean.take(36)
    val keywords = aiExtractKeywords(text, 4)
    return keywords.joinToString(" · ").ifEmpty { "未命名笔记" }
}

fun aiFormalTone(text: String): String {
    if (text.isBlank()) return ""
    val replaced = text
        .replace("搞定", "完成")
        .replace("弄好", "处理完毕")
        .replace("很多", "较多")
        .replace("挺", "较为")
        .replace("马上", "尽快")
        .replace("咱们", "我们")
        .replace("嗯", "")
        .replace("啦", "。")
        .replace("哦", "。")
        .replace("!!", "。")
        .replace("!!!", "。")
    val polished = aiPolish(replaced)
    return "关于此事，整理如下：\n\n${polished}\n\n以上供参考。"
}

fun aiFriendlyTone(text: String): String {
    if (text.isBlank()) return ""
    val replaced = text
        .replace("特此", "")
        .replace("综上所述", "简单总结一下")
        .replace("此外", "另外")
        .replace("因此", "所以")
        .replace("进行", "")
        .replace("务必", "记得")
    val polished = aiPolish(replaced)
    return "一起看看这部分内容～\n\n${polished}\n\n有想法随时补充 😊"
}

fun aiApplyAction(text: String, action: AiAction, noteTitle: String = ""): AiGenerated {
    val source = text.trim()
    val keywords = aiExtractKeywords(if (source.isEmpty()) noteTitle else source, 6)
    val output = when (action) {
        AiAction.SUMMARIZE -> aiSummarize(source, 3)
        AiAction.POLISH -> aiPolish(source)
        AiAction.EXPAND -> aiExpand(source, noteTitle)
        AiAction.SHORTEN -> aiShorten(source)
        AiAction.CHECKLIST -> aiToChecklist(source)
        AiAction.CONTINUE -> aiContinue(source, noteTitle)
        AiAction.TITLE -> aiSuggestTitle(source.ifEmpty { noteTitle })
        AiAction.KEYWORDS -> keywords.joinToString("、")
        AiAction.FORMAL -> aiFormalTone(source)
        AiAction.FRIENDLY -> aiFriendlyTone(source)
    }
    return AiGenerated(
        action = action,
        output = output,
        inputLength = source.length,
        outputLength = output.length,
        keywords = keywords,
    )
}

// ==================== 2. Offline semantic search & discovery ====================

data class AiSearchHit(
    val noteId: String,
    val title: String,
    val snippet: String,
    val score: Float,
    val matchedTerms: List<String>,
)

fun aiSearchNotes(notes: List<Note>, query: String, limit: Int = 12): List<AiSearchHit> {
    val terms = aiTokenize(query).distinct()
    if (terms.isEmpty()) return emptyList()
    return notes.filter { !it.isDeleted && !it.format.isOffice }
        .mapNotNull { note ->
            val titleTokens = aiTokenize(note.displayTitle).toSet()
            val tagTokens = aiTokenize(note.tags.joinToString(" ")).toSet()
            val contentTokens = aiTokenize(note.content)
            if (titleTokens.isEmpty() && contentTokens.isEmpty() && tagTokens.isEmpty()) return@mapNotNull null
            val titleHits = terms.count { it in titleTokens }
            val tagHits = terms.count { it in tagTokens }
            val bodyFreq = HashMap<String, Int>()
            contentTokens.forEach { bodyFreq[it] = (bodyFreq[it] ?: 0) + 1 }
            val bodyHits = terms.count { (bodyFreq[it] ?: 0) > 0 }
            val bodyOccurrences = terms.sumOf { bodyFreq[it] ?: 0 }
            val score = titleHits * 3.2f + tagHits * 2f + bodyHits * 1.4f + min(bodyOccurrences, 12) * 0.12f
            if (score <= 0f) return@mapNotNull null
            val bestSentence = aiSplitSentences(note.content)
                .map { sentence -> sentence to terms.count { it in aiTokenize(sentence).toSet() } }
                .maxByOrNull { it.second }
            val snippet = if (bestSentence != null && bestSentence.second > 0) {
                bestSentence.first.take(140)
            } else {
                note.content.replace(Regex("\\s+"), " ").trim().take(140)
            }
            AiSearchHit(
                noteId = note.id,
                title = note.displayTitle,
                snippet = snippet,
                score = score,
                matchedTerms = terms.filter { it in titleTokens || it in tagTokens || (bodyFreq[it] ?: 0) > 0 }
                    .take(5),
            )
        }
        .sortedWith(compareByDescending<AiSearchHit> { it.score }.thenBy { it.title })
        .take(max(0, limit))
}

private fun aiTfIdfVectors(notes: List<Note>): Pair<List<HashMap<String, Float>>, HashMap<String, Float>> {
    val docs = notes.map { note ->
        val tokens = aiTokenize(note.displayTitle + " " + note.displayTitle + " " + note.content + " " + note.tags.joinToString(" "))
        val tf = HashMap<String, Float>()
        tokens.forEach { tf[it] = (tf[it] ?: 0f) + 1f }
        val maxFreq = tf.values.maxOrNull() ?: 1f
        tf.forEach { (k, v) -> tf[k] = 0.5f + 0.5f * (v / maxFreq) }
        tf
    }
    val df = HashMap<String, Int>()
    docs.forEach { doc -> doc.keys.forEach { df[it] = (df[it] ?: 0) + 1 } }
    val n = max(1, docs.size)
    val idf = HashMap<String, Float>()
    df.forEach { (term, count) -> idf[term] = kotlin.math.log((n + 1.0) / (count + 1), kotlin.math.E).toFloat() + 1f }
    val vectors = docs.map { doc ->
        val vec = HashMap<String, Float>()
        doc.forEach { (term, tfv) -> vec[term] = tfv * (idf[term] ?: 1f) }
        val norm = sqrt(vec.values.sumOf { it.toDouble() }).toFloat()
        if (norm > 0f) vec.forEach { (k, v) -> vec[k] = v / norm }
        vec
    }
    return vectors to idf
}

private fun aiCosine(a: Map<String, Float>, b: Map<String, Float>): Float {
    val small = if (a.size <= b.size) a else b
    val large = if (a.size <= b.size) b else a
    var sum = 0f
    small.forEach { (k, v) -> sum += v * (large[k] ?: 0f) }
    return sum.coerceIn(0f, 1f)
}

data class AiRelatedPair(
    val firstId: String,
    val secondId: String,
    val firstTitle: String,
    val secondTitle: String,
    val score: Float,
    val sharedKeywords: List<String>,
)

fun aiRelatedNotes(notes: List<Note>, limit: Int = 12, minScore: Float = 0.12f): List<AiRelatedPair> {
    val active = notes.filter { !it.isDeleted && !it.format.isOffice }
    if (active.size < 2) return emptyList()
    val (vectors, _) = aiTfIdfVectors(active)
    val keywordCache = active.map { aiExtractKeywords(it.displayTitle + " " + it.content, 12).toSet() }
    val result = ArrayList<AiRelatedPair>()
    for (i in active.indices) {
        for (j in i + 1 until active.size) {
            val score = aiCosine(vectors[i], vectors[j])
            if (score < minScore) continue
            val shared = keywordCache[i].intersect(keywordCache[j]).toList().take(4)
            result.add(
                AiRelatedPair(
                    firstId = active[i].id,
                    secondId = active[j].id,
                    firstTitle = active[i].displayTitle,
                    secondTitle = active[j].displayTitle,
                    score = score,
                    sharedKeywords = shared,
                )
            )
        }
    }
    return result.sortedByDescending { it.score }.take(max(0, limit))
}

data class AiTopicCluster(
    val label: String,
    val keywords: List<String>,
    val noteIds: List<String>,
    val titles: List<String>,
)

fun aiTopicClusters(notes: List<Note>, limit: Int = 6): List<AiTopicCluster> {
    val active = notes.filter { !it.isDeleted && !it.format.isOffice }
    if (active.isEmpty()) return emptyList()
    val candidates = HashMap<String, MutableList<Note>>()
    for (note in active) {
        val terms = (aiExtractKeywords(note.displayTitle, 3) + aiExtractKeywords(note.content, 5))
            .distinct().take(5)
        terms.forEach { term ->
            if (term.length >= 2) candidates.getOrPut(term) { ArrayList() }.add(note)
        }
        note.tags.filter { it.isNotBlank() }.forEach { tag ->
            candidates.getOrPut(tag.trim()) { ArrayList() }.add(note)
        }
    }
    return candidates.entries
        .map { (label, list) ->
            val distinct = list.distinctBy { it.id }
            AiTopicCluster(
                label = label,
                keywords = distinct.flatMap { aiExtractKeywords(it.content, 4) }
                    .groupingBy { it }.eachCount().entries.sortedByDescending { it.value }
                    .take(4).map { it.key },
                noteIds = distinct.map { it.id },
                titles = distinct.map { it.displayTitle },
            )
        }
        .filter { it.noteIds.size >= 2 }
        .sortedWith(compareByDescending<AiTopicCluster> { it.noteIds.size }.thenByDescending { it.label.length })
        .take(max(0, limit))
}

data class AiDailyRecap(
    val noteCount: Int,
    val wordCount: Int,
    val topKeywords: List<String>,
    val topCategory: String,
    val suggestion: String,
)

fun aiDailyRecap(notes: List<Note>, nowMillis: Long): AiDailyRecap {
    val todayKey = formatDateKey(nowMillis)
    val todayNotes = notes.filter { !it.isDeleted && formatDateKey(it.updatedAt) == todayKey }
    val joined = todayNotes.joinToString("\n") { it.displayTitle + "\n" + it.content }
    val keywords = aiExtractKeywords(joined, 6)
    val words = todayNotes.sumOf { it.content.trim().length }
    val category = todayNotes.groupBy { it.category }.entries.maxByOrNull { it.value.size }?.key.orEmpty()
    val suggestion = when {
        todayNotes.isEmpty() -> "用「每日日记」或一句话记录今天的第一个想法"
        words < 80 -> "今天的记录还比较简短，可试试 AI 扩写补充细节"
        keywords.size >= 3 -> "可围绕「${keywords.take(2).joinToString("、")}」建立双向链接"
        else -> "试着用 AI 摘要回顾今天写下的内容"
    }
    return AiDailyRecap(
        noteCount = todayNotes.size,
        wordCount = words,
        topKeywords = keywords,
        topCategory = category,
        suggestion = suggestion,
    )
}

data class AiOverview(
    val activeNotes: Int,
    val totalWords: Int,
    val topKeywords: List<String>,
    val topicCount: Int,
    val relatedPairCount: Int,
    val weakConnectedCount: Int,
)

fun aiOverview(notes: List<Note>): AiOverview {
    val active = notes.filter { !it.isDeleted && !it.format.isOffice }
    val corpus = active.joinToString("\n") { it.displayTitle + "\n" + it.content }
    val pairs = aiRelatedNotes(active, limit = 40)
    val linkedIds = pairs.flatMap { listOf(it.firstId, it.secondId) }.toSet()
    return AiOverview(
        activeNotes = active.size,
        totalWords = active.sumOf { it.content.trim().length },
        topKeywords = aiExtractKeywords(corpus, 10),
        topicCount = aiTopicClusters(active).size,
        relatedPairCount = pairs.size,
        weakConnectedCount = (active.size - linkedIds.size).coerceAtLeast(0),
    )
}
