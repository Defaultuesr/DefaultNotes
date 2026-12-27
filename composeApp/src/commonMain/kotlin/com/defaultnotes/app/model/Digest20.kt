package com.defaultnotes.app.model

import com.defaultnotes.app.data.currentTimeMillis

// ==================== 2.0: Multi-note offline digest ====================

data class DigestPoint(
    val noteId: String,
    val title: String,
    val summary: String,
)

data class DigestTask(
    val noteId: String,
    val title: String,
    val text: String,
    val done: Boolean,
)

data class DigestEntry(
    val noteId: String,
    val title: String,
    val at: Long,
    val created: Boolean,
)

data class DigestReport(
    val noteCount: Int,
    val totalChars: Int,
    val spanDays: Int,
    val points: List<DigestPoint>,
    val keywords: List<String>,
    val topics: List<AiTopicCluster>,
    val openTasks: List<DigestTask>,
    val doneTasks: List<DigestTask>,
    val timeline: List<DigestEntry>,
    val markdown: String,
)

/** Synthesizes a structured Markdown report from selected notes entirely on-device. */
fun buildDigest(selected: List<Note>, now: Long = currentTimeMillis(), maxPoints: Int = 12): DigestReport {
    val active = selected.filter { !it.isDeleted }
    val chars = active.sumOf { it.wordCount }
    val times = active.flatMap { listOfNotNull(it.createdAt.takeIf { t -> t > 0 }, it.updatedAt.takeIf { t -> t > 0 }) }
    val spanDays = if (times.size >= 2) {
        maxOf(1, ((times.maxOrNull()!! - times.minOrNull()!!) / DAY_MILLIS).toInt() + 1)
    } else {
        1
    }
    val points = active.sortedByDescending { it.updatedAt }.take(maxPoints).map { note ->
        val summary = aiSummarize(note.content, 2).replace('\n', ' ').take(200)
            .ifBlank { note.preview.take(200) }
        DigestPoint(note.id, note.displayTitle, summary)
    }
    val keywords = aiExtractKeywords(active.joinToString("\n") { "${it.displayTitle}\n${it.content}" }, 12)
    val topics = aiTopicClusters(active, 4)
    val openTasks = ArrayList<DigestTask>()
    val doneTasks = ArrayList<DigestTask>()
    active.forEach { note ->
        note.content.lineSequence().forEach { line ->
            if (!isTaskLine(line)) return@forEach
            val text = line.trim()
                .removePrefix("- [ ] ").removePrefix("- [x] ").removePrefix("- [X] ")
                .removePrefix("* [ ] ").removePrefix("* [x] ").removePrefix("* [X] ")
                .trim()
            if (text.isEmpty()) return@forEach
            val item = DigestTask(note.id, note.displayTitle, text, isTaskDone(line))
            if (item.done) doneTasks.add(item) else openTasks.add(item)
        }
    }
    val timeline = active.flatMap { note ->
        listOfNotNull(
            note.createdAt.takeIf { it > 0 }?.let { DigestEntry(note.id, note.displayTitle, it, true) },
            note.updatedAt.takeIf { it > 0 && it > note.createdAt + 60_000L }
                ?.let { DigestEntry(note.id, note.displayTitle, it, false) },
        )
    }.sortedByDescending { it.at }

    val md = StringBuilder()
    md.append("# 知识汇编 · ${formatDateKey(now)}\n\n")
    md.append("> 共 ${active.size} 篇笔记 · $chars 字 · 跨度 $spanDays 天 · 本机生成\n\n")
    if (points.isNotEmpty()) {
        md.append("## 核心要点\n\n")
        points.forEach { md.append("- **${it.title}**：${it.summary}\n") }
        md.append('\n')
    }
    if (keywords.isNotEmpty()) {
        md.append("## 高频关键词\n\n").append(keywords.joinToString(" · ")).append("\n\n")
    }
    if (topics.isNotEmpty()) {
        md.append("## 主题聚类\n\n")
        topics.forEach { md.append("- ${it.label}（${it.noteIds.size} 篇）：${it.titles.joinToString("、")}\n") }
        md.append('\n')
    }
    if (openTasks.isNotEmpty()) {
        md.append("## 待办汇总\n\n")
        openTasks.take(20).forEach { md.append("- [ ] ${it.text}（${it.title}）\n") }
        md.append('\n')
    }
    if (timeline.isNotEmpty()) {
        md.append("## 内容时间线\n\n")
        timeline.take(16).forEach { entry ->
            val verb = if (entry.created) "新建" else "编辑"
            md.append("- ${formatDateKey(entry.at)} · $verb《${entry.title}》\n")
        }
    }
    return DigestReport(
        noteCount = active.size,
        totalChars = chars,
        spanDays = spanDays,
        points = points,
        keywords = keywords,
        topics = topics,
        openTasks = openTasks.take(30),
        doneTasks = doneTasks.take(30),
        timeline = timeline.take(30),
        markdown = md.toString().trim(),
    )
}
