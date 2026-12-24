package com.defaultnotes.app.model

import kotlinx.serialization.Serializable

// ==================== 1. Cross-note Task Center ====================

data class NoteTaskItem(
    val noteId: String,
    val noteTitle: String,
    val lineIndex: Int,
    val text: String,
    val checked: Boolean,
    val noteUpdatedAt: Long,
)

private val taskPrefixRegex = Regex("""^\s*[-*+] \[[ xX]]\s*""")

fun cleanTaskText(line: String): String = line.replaceFirst(taskPrefixRegex, "").trim()

/** filter: 0 = all, 1 = open (unchecked), 2 = completed. Unchecked tasks are listed first. */
fun collectTasks(notes: List<Note>, filter: Int = 0): List<NoteTaskItem> {
    val items = mutableListOf<NoteTaskItem>()
    for (note in notes) {
        if (note.isDeleted || note.format.isOffice) continue
        note.content.lines().forEachIndexed { index, line ->
            if (isTaskLine(line)) {
                val done = isTaskDone(line)
                val include = when (filter) {
                    1 -> !done
                    2 -> done
                    else -> true
                }
                if (include) {
                    items.add(
                        NoteTaskItem(
                            noteId = note.id,
                            noteTitle = note.displayTitle,
                            lineIndex = index,
                            text = cleanTaskText(line),
                            checked = done,
                            noteUpdatedAt = note.updatedAt,
                        ),
                    )
                }
            }
        }
    }
    return items.sortedWith(compareBy({ it.checked }, { -it.noteUpdatedAt }, { it.lineIndex }))
}

/** Returns Triple(total, completed, percent 0..100). */
fun taskProgress(notes: List<Note>): Triple<Int, Int, Int> {
    val all = collectTasks(notes, 0)
    val total = all.size
    val done = all.count { it.checked }
    val percent = if (total == 0) 0 else done * 100 / total
    return Triple(total, done, percent)
}

fun toggleTaskInNote(note: Note, lineIndex: Int, now: Long): Note {
    val updated = toggleTaskLine(note.content, lineIndex)
    if (updated == note.content) return note
    return note.copy(content = updated, updatedAt = now)
}

// ==================== 2. Find & Replace ====================

data class TextMatch(val start: Int, val end: Int)

fun findTextMatches(text: String, query: String, ignoreCase: Boolean = true): List<TextMatch> {
    if (query.isEmpty() || text.isEmpty()) return emptyList()
    val matches = mutableListOf<TextMatch>()
    var index = text.indexOf(query, 0, ignoreCase)
    while (index >= 0) {
        matches.add(TextMatch(index, index + query.length))
        val next = index + query.length
        if (next > text.length) break
        index = text.indexOf(query, next, ignoreCase)
    }
    return matches
}

/** Replaces the match at [matchIndex] (if still valid), returning new text and next cursor position. */
fun replaceSingleMatch(
    text: String,
    query: String,
    replacement: String,
    matchIndex: Int,
    ignoreCase: Boolean = true,
): Pair<String, Int> {
    val matches = findTextMatches(text, query, ignoreCase)
    if (matchIndex !in matches.indices) return text to 0
    val m = matches[matchIndex]
    val newText = text.substring(0, m.start) + replacement + text.substring(m.end)
    return newText to (m.start + replacement.length).coerceIn(0, newText.length)
}

/** Returns new text and number of replacements made. */
fun replaceAllTextMatches(
    text: String,
    query: String,
    replacement: String,
    ignoreCase: Boolean = true,
): Pair<String, Int> {
    val count = findTextMatches(text, query, ignoreCase).size
    if (count == 0) return text to 0
    return text.replace(query, replacement, ignoreCase) to count
}

// ==================== 3. Merge & Split Notes ====================

private val dividerLineRegex = Regex("""^\s*(-{3,}|\*{3,}|_{3,})\s*$""")

fun mergeNotesIntoSingle(
    selected: List<Note>,
    now: Long,
    newId: String,
    untitledLabel: String = "无标题笔记",
): Note? {
    val eligible = selected.filter { !it.isDeleted && !it.format.isOffice }.sortedBy { it.createdAt }
    if (eligible.size < 2) return null
    val title = "${eligible.first().title.trim().ifEmpty { untitledLabel }} +${eligible.size - 1}"
    val body = eligible.joinToString("\n\n---\n\n") { note ->
        val content = note.content.trim()
        val heading = note.title.trim()
        when {
            heading.isEmpty() -> content
            content.startsWith("# $heading") -> content
            else -> "## $heading\n\n$content"
        }
    }
    return Note(
        id = newId,
        title = title,
        content = body,
        createdAt = now,
        updatedAt = now,
        colorIndex = eligible.first().colorIndex,
        category = eligible.first().category,
        format = NoteFormat.MARKDOWN,
        tags = eligible.flatMap { it.tags }.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(12),
    )
}

fun splitNoteByDivider(
    note: Note,
    now: Long,
    newIds: List<String>,
    untitledLabel: String = "无标题笔记",
): List<Note> {
    if (note.format.isOffice) return emptyList()
    val segments = mutableListOf<MutableList<String>>()
    var current = mutableListOf<String>()
    note.content.lines().forEach { line ->
        if (dividerLineRegex.matches(line)) {
            if (current.any { it.isNotBlank() }) segments.add(current)
            current = mutableListOf()
        } else {
            current.add(line)
        }
    }
    if (current.any { it.isNotBlank() }) segments.add(current)
    val nonEmpty = segments.map { it.joinToString("\n").trim() }.filter { it.isNotBlank() }
    if (nonEmpty.size < 2) return emptyList()

    val baseTitle = note.title.trim().ifEmpty { untitledLabel }
    val usedTitles = mutableSetOf<String>()
    return nonEmpty.mapIndexed { index, segment ->
        val firstLine = segment.lineSequence().firstOrNull { it.isNotBlank() }.orEmpty()
            .trim().trimStart('#', '>', '-', '*', ' ').trim().take(24)
        val candidate = firstLine.ifEmpty { "$baseTitle ${index + 1}" }
        val uniqueTitle = if (usedTitles.add(candidate)) candidate else {
            var suffix = 2
            var next = "$candidate ($suffix)"
            while (!usedTitles.add(next)) {
                suffix++
                next = "$candidate ($suffix)"
            }
            next
        }
        Note(
            id = newIds.getOrElse(index) { "${now}_${index}_$baseTitle" },
            title = uniqueTitle,
            content = segment,
            createdAt = now,
            updatedAt = now,
            colorIndex = note.colorIndex,
            category = note.category,
            format = NoteFormat.MARKDOWN,
            tags = note.tags,
        )
    }
}

// ==================== 4. Custom Templates ====================

@Serializable
data class CustomTemplate(
    val id: String,
    val title: String,
    val content: String,
    val format: NoteFormat = NoteFormat.MARKDOWN,
    val category: String = "未分类",
    val createdAt: Long = 0L,
)

// ==================== 5. Tag Management ====================

fun collectTagCounts(notes: List<Note>): List<Pair<String, Int>> {
    val counts = LinkedHashMap<String, Int>()
    for (note in notes) {
        if (note.isDeleted) continue
        for (tag in note.tags) {
            val clean = tag.trim().removePrefix("#")
            if (clean.isNotEmpty()) counts[clean] = (counts[clean] ?: 0) + 1
        }
    }
    return counts.entries.map { it.key to it.value }.sortedWith(compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first })
}

fun normalizeTagName(raw: String): String = raw.trim().removePrefix("#").take(16)

fun renameTagInNotes(notes: List<Note>, oldTag: String, newTagRaw: String, now: Long): List<Note> {
    val newTag = normalizeTagName(newTagRaw)
    if (oldTag.isBlank() || newTag.isEmpty()) return notes
    return notes.map { note ->
        if (note.isDeleted || oldTag !in note.tags) note
        else note.copy(tags = note.tags.map { if (it == oldTag) newTag else it }.distinct(), updatedAt = now)
    }
}

fun deleteTagFromNotes(notes: List<Note>, tag: String, now: Long): List<Note> {
    if (tag.isBlank()) return notes
    return notes.map { note ->
        if (note.isDeleted || tag !in note.tags) note else note.copy(tags = note.tags - tag, updatedAt = now)
    }
}
