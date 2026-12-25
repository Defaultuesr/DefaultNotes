package com.defaultnotes.app.model

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

private fun pad2(v: Int): String = if (v < 10) "0$v" else v.toString()

// ---------------- Focus writing ----------------

const val MIN_FOCUS_GOAL_WORDS = 20
const val MAX_FOCUS_GOAL_WORDS = 20000
const val MIN_FOCUS_MINUTES = 5
const val MAX_FOCUS_MINUTES = 120

fun isValidFocusGoal(goal: Int): Boolean = goal in MIN_FOCUS_GOAL_WORDS..MAX_FOCUS_GOAL_WORDS

fun isValidFocusMinutes(minutes: Int): Boolean = minutes in MIN_FOCUS_MINUTES..MAX_FOCUS_MINUTES

fun focusGoalProgress(words: Int, goal: Int): Float {
    if (goal <= 0) return 0f
    return (words.toFloat() / goal.toFloat()).coerceIn(0f, 1.5f)
}

fun focusGoalReached(words: Int, goal: Int): Boolean = goal > 0 && words >= goal

fun formatFocusClock(totalSeconds: Int): String {
    val safe = max(0, totalSeconds)
    val h = safe / 3600
    val m = (safe % 3600) / 60
    val s = safe % 60
    return if (h > 0) {
        "${pad2(h)}:${pad2(m)}:${pad2(s)}"
    } else {
        "${pad2(m)}:${pad2(s)}"
    }
}

fun remainingFocusSeconds(elapsedSeconds: Int, minutes: Int): Int {
    val total = max(0, minutes) * 60
    return max(0, total - max(0, elapsedSeconds))
}

// ---------------- Wiki link graph ----------------

data class LinkGraphNode(
    val id: String,
    val title: String,
    val category: String,
    val outgoing: List<String> = emptyList(),
    val incoming: List<String> = emptyList(),
) {
    val degree: Int get() = outgoing.size + incoming.size
    val isOrphan: Boolean get() = degree == 0
}

data class LinkGraphEdge(
    val fromId: String,
    val toId: String,
    val fromTitle: String,
    val toTitle: String,
)

data class LinkGraph(
    val nodes: List<LinkGraphNode>,
    val edges: List<LinkGraphEdge>,
) {
    val orphans: List<LinkGraphNode> get() = nodes.filter { it.isOrphan }
    val hubs: List<LinkGraphNode> get() = nodes.sortedByDescending { it.incoming.size }.take(6)
    val linkedCount: Int get() = nodes.count { !it.isOrphan }
}

/** Build a link graph from active notes. Broken [[links]] are ignored as edges. */
fun buildLinkGraph(notes: List<Note>): LinkGraph {
    val active = notes.filter { !it.isDeleted }
    val byTitle = HashMap<String, String>()
    for (note in active) {
        val key = note.displayTitle.trim().lowercase()
        if (key.isNotEmpty() && !byTitle.containsKey(key)) byTitle[key] = note.id
    }
    val outgoingMap = HashMap<String, LinkedHashSet<String>>()
    val incomingMap = HashMap<String, LinkedHashSet<String>>()
    val edges = ArrayList<LinkGraphEdge>()
    for (note in active) {
        val seenTitles = HashSet<String>()
        for (raw in extractWikiLinks(note.content)) {
            val targetKey = raw.trim().lowercase()
            val targetId = byTitle[targetKey] ?: continue
            if (targetId == note.id || !seenTitles.add(targetKey)) continue
            outgoingMap.getOrPut(note.id) { LinkedHashSet() }.add(targetId)
            incomingMap.getOrPut(targetId) { LinkedHashSet() }.add(note.id)
            edges.add(
                LinkGraphEdge(
                    fromId = note.id,
                    toId = targetId,
                    fromTitle = note.displayTitle,
                    toTitle = raw.trim(),
                )
            )
        }
    }
    val nodes = active.map { note ->
        LinkGraphNode(
            id = note.id,
            title = note.displayTitle,
            category = note.category,
            outgoing = outgoingMap[note.id]?.toList() ?: emptyList(),
            incoming = incomingMap[note.id]?.toList() ?: emptyList(),
        )
    }
    return LinkGraph(nodes = nodes, edges = edges.distinctBy { it.fromId to it.toId })
}

data class GraphPoint(val id: String, val title: String, val x: Float, val y: Float, val degree: Int)

/**
 * Deterministic force-directed layout normalized into [0..1] x [0..1].
 * Pure Kotlin so it can be previewed, tested and reused on every platform.
 */
fun layoutLinkGraphNodes(
    graph: LinkGraph,
    iterations: Int = 120,
    centerBias: Float = 0.045f,
): List<GraphPoint> {
    val n = graph.nodes.size
    if (n == 0) return emptyList()
    if (n == 1) return listOf(GraphPoint(graph.nodes[0].id, graph.nodes[0].title, 0.5f, 0.5f, 0))
    val indexOf = graph.nodes.withIndex().associate { it.value.id to it.index }
    val angles = graph.nodes.indices.map { 2.0 * kotlin.math.PI * it / n }
    val radius = 0.36 + min(0.08, n * 0.004)
    val xs = angles.map { 0.5 + radius * cos(it) }.toMutableList()
    val ys = angles.map { 0.5 + radius * sin(it) }.toMutableList()
    val vx = MutableList(n) { 0.0 }
    val vy = MutableList(n) { 0.0 }

    val edgePairs = graph.edges.mapNotNull { e ->
        val a = indexOf[e.fromId]
        val b = indexOf[e.toId]
        if (a != null && b != null && a != b) a to b else null
    }
    val degrees = graph.nodes.map { it.degree.coerceAtMost(8) }

    repeat(iterations.coerceIn(0, 400)) {
        val cooling = 1.0 - it.toDouble() / (max(1, iterations) * 1.25)
        for (i in 0 until n) {
            var fx = (0.5 - xs[i]) * centerBias
            var fy = (0.5 - ys[i]) * centerBias
            for (j in 0 until n) {
                if (i == j) continue
                val dx = xs[i] - xs[j]
                val dy = ys[i] - ys[j]
                val d2 = max(0.0004, dx * dx + dy * dy)
                val repulse = 0.0016 / d2
                val d = sqrt(d2)
                fx += repulse * dx / d
                fy += repulse * dy / d
            }
            vx[i] = (vx[i] + fx * 0.12) * 0.72 * cooling
            vy[i] = (vy[i] + fy * 0.12) * 0.72 * cooling
        }
        for ((a, b) in edgePairs) {
            val dx = xs[b] - xs[a]
            val dy = ys[b] - ys[a]
            val d = max(0.001, sqrt(dx * dx + dy * dy))
            val pull = (d - 0.22) * 0.06
            val ux = pull * dx / d
            val uy = pull * dy / d
            vx[a] += ux; vy[a] += uy
            vx[b] -= ux; vy[b] -= uy
        }
        for (i in 0 until n) {
            xs[i] = (xs[i] + vx[i]).coerceIn(0.06, 0.94)
            ys[i] = (ys[i] + vy[i]).coerceIn(0.06, 0.94)
        }
    }
    return graph.nodes.mapIndexed { i, node ->
        GraphPoint(node.id, node.title, xs[i].toFloat(), ys[i].toFloat(), degrees[i])
    }
}

fun linkGraphRelatedIds(graph: LinkGraph, noteId: String, limit: Int = 6): List<String> {
    val node = graph.nodes.firstOrNull { it.id == noteId } ?: return emptyList()
    val result = LinkedHashSet<String>()
    result.addAll(node.outgoing)
    result.addAll(node.incoming)
    return result.take(max(0, limit)).toList()
}

// ---------------- Similar / duplicate notes ----------------

const val MAX_SIMILARITY_GROUPS = 24

private val tokenSplitRegex = Regex("[\\s\\p{Punct}\\u3000-\\u303F\\uFF00-\\uFFEF]+")

fun textShingles(text: String, width: Int = 3): Set<String> {
    val tokens = text.lowercase().replace(tokenSplitRegex, " ").trim().split(" ").filter { it.isNotEmpty() }
    if (tokens.isEmpty()) return emptySet()
    if (tokens.size <= width) return setOf(tokens.joinToString(" "))
    val out = HashSet<String>()
    for (i in 0..tokens.size - width) {
        out.add(tokens.subList(i, i + width).joinToString(" "))
    }
    return out
}

fun textSimilarity(a: String, b: String): Float {
    val ta = a.trim()
    val tb = b.trim()
    if (ta.isEmpty() && tb.isEmpty()) return 1f
    if (ta.isEmpty() || tb.isEmpty()) return 0f
    val sa = textShingles(ta)
    val sb = textShingles(tb)
    val intersection = sa.intersect(sb).size
    val union = sa.size + sb.size - intersection
    val body = if (union == 0) 0f else intersection.toFloat() / union.toFloat()
    val titleSimilarity = if (ta.lowercase() == tb.lowercase()) 1f else {
        val ia = ta.lowercase().toSet()
        val ib = tb.lowercase().toSet()
        val common = ia.intersect(ib).size
        val total = max(1, max(ia.size, ib.size))
        common.toFloat() / total.toFloat()
    }
    return (body * 0.75f + titleSimilarity * 0.25f).coerceIn(0f, 1f)
}

fun noteSimilarity(a: Note, b: Note): Float {
    if (a.id == b.id) return 0f
    if (a.format.isOffice != b.format.isOffice) return 0f
    val textA = a.title + "\n" + a.content
    val textB = b.title + "\n" + b.content
    var score = textSimilarity(textA, textB)
    if (a.title.isNotBlank() && a.title.trim().equals(b.title.trim(), ignoreCase = true)) {
        score = max(score, 0.88f)
    }
    return score
}

data class SimilarNoteGroup(
    val noteIds: List<String>,
    val titles: List<String>,
    val maxSimilarity: Float,
)

/** Greedy connected-component clustering over note pairs above [threshold]. */
fun findSimilarNoteGroups(
    notes: List<Note>,
    threshold: Float = 0.72f,
    maxGroups: Int = MAX_SIMILARITY_GROUPS,
): List<SimilarNoteGroup> {
    val active = notes.filter { !it.isDeleted && !it.format.isOffice }
    if (active.size < 2) return emptyList()
    val parent = HashMap<String, String>()
    fun find(x: String): String {
        var cur = x
        while (parent[cur] != null && parent[cur] != cur) cur = parent[cur]!!
        var walk = x
        while (parent[walk] != null && parent[walk] != cur) {
            val next = parent[walk]!!
            parent[walk] = cur
            walk = next
        }
        return cur
    }
    fun union(a: String, b: String) {
        val ra = find(a)
        val rb = find(b)
        if (ra != rb) parent[rb] = ra
    }
    active.forEach { parent[it.id] = it.id }
    val pairScores = HashMap<Pair<String, String>, Float>()
    for (i in active.indices) {
        for (j in i + 1 until active.size) {
            val score = noteSimilarity(active[i], active[j])
            if (score >= threshold) {
                val a = active[i].id
                val b = active[j].id
                union(a, b)
                val key = if (a < b) a to b else b to a
                pairScores[key] = score
            }
        }
    }
    val byRoot = HashMap<String, MutableList<Note>>()
    active.forEach { byRoot.getOrPut(find(it.id)) { ArrayList() }.add(it) }
    val titleById = active.associate { it.id to it.displayTitle }
    return byRoot.values
        .filter { it.size >= 2 }
        .map { group ->
            var best = 0f
            for (i in group.indices) {
                for (j in i + 1 until group.size) {
                    val a = group[i].id
                    val b = group[j].id
                    val key = if (a < b) a to b else b to a
                    best = max(best, pairScores[key] ?: noteSimilarity(group[i], group[j]))
                }
            }
            SimilarNoteGroup(
                noteIds = group.map { it.id },
                titles = group.map { it.displayTitle },
                maxSimilarity = best,
            )
        }
        .sortedByDescending { it.maxSimilarity }
        .take(max(0, maxGroups))
}

fun formatSimilarityPercent(value: Float): String = "${(value.coerceIn(0f, 1f) * 100).toInt()}%"

// ---------------- Quick text snippets ----------------

const val MAX_SNIPPETS = 30

@kotlinx.serialization.Serializable
data class Snippet(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val createdAt: Long = 0L,
)

fun sanitizeSnippet(title: String, body: String, maxTitle: Int = 24, maxBody: Int = 4000): Pair<String, String> {
    val t = title.trim().take(maxTitle)
    val b = body.trim().take(maxBody)
    return t to b
}

fun filterSnippets(snippets: List<Snippet>, query: String): List<Snippet> {
    val q = query.trim()
    if (q.isEmpty()) return snippets
    return snippets.filter {
        it.title.contains(q, ignoreCase = true) || it.body.contains(q, ignoreCase = true)
    }
}

/** Expands {date}, {time} and {title} placeholders in a snippet body. */
fun expandSnippet(
    body: String,
    dateText: String,
    timeText: String,
    noteTitle: String = "",
): String = body
    .replace("{date}", dateText)
    .replace("{time}", timeText)
    .replace("{title}", noteTitle)

fun snippetPreview(body: String, maxLength: Int = 48): String {
    val oneLine = body.replace('\n', ' ').trim().replace(Regex("\\s+"), " ")
    return if (oneLine.length <= maxLength) oneLine else oneLine.take(maxLength) + "…"
}

fun canAddSnippet(snippets: List<Snippet>): Boolean = snippets.size < MAX_SNIPPETS

fun replaceSnippet(snippets: List<Snippet>, snippet: Snippet): List<Snippet> =
    snippets.map { if (it.id == snippet.id) snippet else it }

fun removeSnippet(snippets: List<Snippet>, id: String): List<Snippet> =
    snippets.filterNot { it.id == id }

/** Clamps a word-count goal to the valid range for settings UI. */
fun clampFocusGoal(value: Int): Int = value.coerceIn(MIN_FOCUS_GOAL_WORDS, MAX_FOCUS_GOAL_WORDS)

fun clampFocusMinutes(value: Int): Int = value.coerceIn(MIN_FOCUS_MINUTES, MAX_FOCUS_MINUTES)

/** Returns how many notes in the graph are connected to at least one other note. */
fun connectedNoteCount(graph: LinkGraph): Int = graph.linkedCount

/** Absolute distance between two normalized graph points. */
fun graphPointDistance(a: GraphPoint, b: GraphPoint): Float {
    val dx = a.x - b.x
    val dy = a.y - b.y
    return sqrt(dx * dx + dy * dy)
}

fun maxGraphDistance(points: List<GraphPoint>): Float {
    if (points.size < 2) return 0f
    var best = 0f
    for (i in points.indices) {
        for (j in i + 1 until points.size) {
            best = max(best, graphPointDistance(points[i], points[j]))
        }
    }
    return best
}

fun focusTimeUp(elapsedSeconds: Int, minutes: Int): Boolean =
    remainingFocusSeconds(elapsedSeconds, minutes) == 0

fun similarityLabel(score: Float): String = when {
    score >= 0.92f -> "几乎相同"
    score >= 0.80f -> "高度相似"
    else -> "可能重复"
}

fun absDiff(a: Int, b: Int): Int = abs(a - b)

/** Local clock HH:mm derived from epoch millis (UTC-based, consistent with formatDateKey). */
fun formatTimeOfDay(millis: Long): String {
    val day = 86_400_000L
    val secondsOfDay = ((millis % day) + day) % day / 1000L
    val h = secondsOfDay / 3600
    val m = (secondsOfDay % 3600) / 60
    return "${pad2(h.toInt())}:${pad2(m.toInt())}"
}
