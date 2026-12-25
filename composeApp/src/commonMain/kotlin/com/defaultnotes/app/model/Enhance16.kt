package com.defaultnotes.app.model

// ==================== 1. Custom Categories ====================

fun normalizeCategoryName(raw: String): String = raw.trim().removePrefix("#").take(20)

/** Built-in categories followed by user-defined ones, deduplicated and trimmed. */
fun allCategories(custom: List<String> = emptyList()): List<String> =
    (NoteCategories + custom.map { normalizeCategoryName(it) }.filter { it.isNotEmpty() }).distinct()

fun addCustomCategory(custom: List<String>, raw: String): List<String> {
    val clean = normalizeCategoryName(raw)
    if (clean.isEmpty() || clean in allCategories(custom)) return custom
    return custom + clean
}

fun renameCustomCategory(custom: List<String>, oldCategory: String, newRaw: String): List<String> {
    val clean = normalizeCategoryName(newRaw)
    if (oldCategory.isBlank() || clean.isEmpty() || oldCategory == clean) return custom
    val others = custom.filterNot { it == oldCategory }
    return if (clean in allCategories(others)) others else others + clean
}

fun deleteCustomCategory(custom: List<String>, category: String): List<String> =
    custom.filterNot { it == category }

fun renameCategoryInNotes(notes: List<Note>, oldCategory: String, newRaw: String, now: Long): List<Note> {
    val clean = normalizeCategoryName(newRaw)
    if (oldCategory.isBlank() || clean.isEmpty() || oldCategory == clean) return notes
    return notes.map { note ->
        if (note.isDeleted || note.category != oldCategory) note
        else note.copy(category = clean, updatedAt = now)
    }
}

fun deleteCategoryInNotes(notes: List<Note>, category: String, now: Long): List<Note> {
    val fallback = NoteCategories.first()
    if (category.isBlank() || category == fallback) return notes
    return notes.map { note ->
        if (note.isDeleted || note.category != category) note
        else note.copy(category = fallback, updatedAt = now)
    }
}

fun categoryCounts(notes: List<Note>): List<Pair<String, Int>> {
    val counts = LinkedHashMap<String, Int>()
    for (note in notes) {
        if (note.isDeleted) continue
        val key = note.category.trim().ifEmpty { NoteCategories.first() }
        counts[key] = (counts[key] ?: 0) + 1
    }
    return counts.entries.map { it.key to it.value }
        .sortedWith(compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first })
}

// ==================== 2. UTC Civil Date Helpers ====================

private const val MILLIS_PER_DAY = 86_400_000L

fun epochDayOf(millis: Long): Long {
    val quotient = millis / MILLIS_PER_DAY
    val remainder = millis % MILLIS_PER_DAY
    return if (remainder < 0) quotient - 1 else quotient
}

/** Returns Triple(year, month 1..12, day 1..31) for a day number since 1970-01-01 (UTC). */
fun datePartsOfEpochDay(day: Long): Triple<Int, Int, Int> {
    val z = day + 719468
    val era = if (z >= 0) z / 146097 else (z - 146096) / 146097
    val doe = z - era * 146097
    val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
    val y = yoe + era * 400
    val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
    val mp = (5 * doy + 2) / 153
    val d = doy - (153 * mp + 2) / 5 + 1
    val m = if (mp < 10) mp + 3 else mp - 9
    return Triple((if (m <= 2) y + 1 else y).toInt(), m.toInt(), d.toInt())
}

fun epochDayOfDate(year: Int, month: Int, day: Int): Long? {
    if (month !in 1..12 || day !in 1..31) return null
    val y = if (month <= 2) year - 1L else year.toLong()
    val era = if (y >= 0) y / 400 else (y - 399) / 400
    val yoe = y - era * 400
    val mp = if (month > 2) month - 3 else month + 9
    val doy = (153 * mp + 2) / 5 + day - 1
    val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
    val result = era * 146097 + doe - 719468
    // Reject overflow dates such as 2026-02-30.
    val check = datePartsOfEpochDay(result)
    return if (check == Triple(year, month, day)) result else null
}

fun formatDateKey(millis: Long): String {
    val (y, m, d) = datePartsOfEpochDay(epochDayOf(millis))
    return y.toString().padStart(4, '0') + "-" + m.toString().padStart(2, '0') + "-" + d.toString().padStart(2, '0')
}

// ==================== 3. Advanced Search ====================

data class ParsedSearch(
    val terms: List<String> = emptyList(),
    val tags: List<String> = emptyList(),
    val categories: List<String> = emptyList(),
    val formats: List<String> = emptyList(),
    val flags: List<String> = emptyList(),
    val after: String? = null,
    val before: String? = null,
) {
    val isStructured: Boolean
        get() = tags.isNotEmpty() || categories.isNotEmpty() || formats.isNotEmpty() ||
            flags.isNotEmpty() || after != null || before != null
}

private val operatorRegex = Regex("""^([a-zA-Z]+):(.+)$""")

fun parseAdvancedQuery(raw: String): ParsedSearch {
    val terms = mutableListOf<String>()
    val tags = mutableListOf<String>()
    val categories = mutableListOf<String>()
    val formats = mutableListOf<String>()
    val flags = mutableListOf<String>()
    var after: String? = null
    var before: String? = null
    raw.trim().split(Regex("""\s+""")).filter { it.isNotEmpty() }.forEach { token ->
        val match = operatorRegex.matchEntire(token)
        if (match == null) {
            terms.add(token)
        } else {
            val key = match.groupValues[1].lowercase()
            val value = match.groupValues[2].trim().trim('"', '\'')
            when (key) {
                "tag", "t" -> if (value.isNotEmpty()) tags.add(value.removePrefix("#").lowercase())
                "category", "cat", "folder" -> if (value.isNotEmpty()) categories.add(value.lowercase())
                "format", "f" -> if (value.isNotEmpty()) formats.add(value.lowercase())
                "is", "status" -> if (value.isNotEmpty()) flags.add(value.lowercase())
                "after", "from" -> if (datePattern.matches(value)) after = value
                "before", "to" -> if (datePattern.matches(value)) before = value
                else -> terms.add(token)
            }
        }
    }
    return ParsedSearch(terms, tags, categories, formats, flags, after, before)
}

private val datePattern = Regex("""^\d{4}-\d{2}-\d{2}$""")

private fun formatMatches(note: Note, raw: String): Boolean = when (raw) {
    "md", "markdown" -> note.format == NoteFormat.MARKDOWN
    "txt", "plain", "text" -> note.format == NoteFormat.PLAIN
    "todo", "checklist" -> note.format == NoteFormat.CHECKLIST
    "word", "docx" -> note.format == NoteFormat.WORD
    "excel", "xlsx", "sheet" -> note.format == NoteFormat.EXCEL
    "ppt", "pptx", "powerpoint" -> note.format == NoteFormat.POWERPOINT
    "office" -> note.format.isOffice
    else -> false
}

private fun flagMatches(note: Note, raw: String): Boolean = when (raw) {
    "pinned", "top" -> note.isPinned
    "favorite", "fav", "starred" -> note.isFavorite
    "todo", "task" -> note.checklistTotal > 0
    "done", "completed" -> note.checklistDone > 0
    "open", "undone" -> note.checklistTotal > note.checklistDone
    "office" -> note.format.isOffice
    "text" -> !note.format.isOffice
    "deleted" -> note.isDeleted
    else -> false
}

/** Structured query operators are combined with AND; free terms match title/content/category/tags. */
fun searchNotesAdvanced(
    notes: List<Note>,
    rawQuery: String,
    untitledLabel: String = "无标题笔记",
): List<Note> {
    val query = rawQuery.trim()
    if (query.isEmpty()) return notes
    val parsed = parseAdvancedQuery(query)
    val afterDay = parsed.after?.let { splitDateKey(it) }?.let { epochDayOfDate(it.first, it.second, it.third) }
    val beforeDay = parsed.before?.let { splitDateKey(it) }?.let { epochDayOfDate(it.first, it.second, it.third) }
    return notes.filter { note ->
        val searchable = if (note.office != null && note.format.isOffice) {
            note.content + "\n" + officeToPlainText(note.format, note.office)
        } else {
            note.content
        }
        val haystack = listOf(
            note.title.ifBlank { untitledLabel },
            searchable,
            note.category,
        ) + note.tags
        val termsOk = parsed.terms.all { term ->
            haystack.any { it.contains(term, ignoreCase = true) }
        }
        val tagsOk = parsed.tags.all { tag ->
            note.tags.any { it.removePrefix("#").lowercase() == tag || it.contains(tag, ignoreCase = true) }
        }
        val categoriesOk = parsed.categories.all { cat ->
            note.category.lowercase().contains(cat)
        }
        val formatsOk = parsed.formats.all { formatMatches(note, it) }
        val flagsOk = parsed.flags.all { flagMatches(note, it) }
        val day = epochDayOf(note.updatedAt)
        val afterOk = afterDay == null || day >= afterDay
        val beforeOk = beforeDay == null || day <= beforeDay
        termsOk && tagsOk && categoriesOk && formatsOk && flagsOk && afterOk && beforeOk
    }
}

private fun splitDateKey(key: String): Triple<Int, Int, Int>? {
    val parts = key.split("-").mapNotNull { it.toIntOrNull() }
    return if (parts.size == 3) Triple(parts[0], parts[1], parts[2]) else null
}

// ==================== 4. Writing Statistics ====================

data class WritingStats(
    val totalNotes: Int,
    val activeNotes: Int,
    val officeNotes: Int,
    val totalWords: Int,
    val avgWords: Int,
    val taskTotal: Int,
    val taskDone: Int,
    val tagCount: Int,
    val dailyCounts: List<Int>,
    val topTags: List<Pair<String, Int>>,
    val categoryCounts: List<Pair<String, Int>>,
)

fun computeWritingStats(notes: List<Note>, now: Long): WritingStats {
    val active = notes.filter { !it.isDeleted }
    val today = epochDayOf(now)
    val buckets = IntArray(14) { 0 }
    for (note in active) {
        val offset = (today - epochDayOf(note.updatedAt)).toInt()
        if (offset in 0..13) buckets[13 - offset]++
    }
    val tasks = collectTasks(notes, 0)
    val totalWords = active.sumOf { it.wordCount }
    return WritingStats(
        totalNotes = notes.size,
        activeNotes = active.size,
        officeNotes = active.count { it.format.isOffice },
        totalWords = totalWords,
        avgWords = if (active.isEmpty()) 0 else totalWords / active.size,
        taskTotal = tasks.size,
        taskDone = tasks.count { it.checked },
        tagCount = collectTagCounts(active).size,
        dailyCounts = buckets.toList(),
        topTags = collectTagCounts(active).take(8),
        categoryCounts = categoryCounts(active),
    )
}

// ==================== 5. Markdown Outline ====================

data class OutlineItem(
    val level: Int,
    val title: String,
    val lineIndex: Int,
    val charOffset: Int,
)

private val headingRegex = Regex("""^(#{1,6})\s+(.+)$""")

/** Extracts ATX headings while ignoring fenced code blocks. */
fun extractOutline(content: String): List<OutlineItem> {
    val result = mutableListOf<OutlineItem>()
    var offset = 0
    var inFence = false
    content.lines().forEachIndexed { index, line ->
        val trimmed = line.trimStart()
        if (trimmed.startsWith("```") || trimmed.startsWith("~~~")) {
            inFence = !inFence
        } else if (!inFence) {
            val match = headingRegex.matchEntire(line.trimEnd())
            if (match != null) {
                val title = match.groupValues[2].trim().trimEnd('#').trim()
                if (title.isNotEmpty()) {
                    result.add(OutlineItem(match.groupValues[1].length, title, index, offset))
                }
            }
        }
        offset += line.length + 1
    }
    return result
}

// ==================== 6. Daily Review & Random Pick ====================

fun isOnThisDayNote(note: Note, now: Long): Boolean {
    val today = datePartsOfEpochDay(epochDayOf(now))
    val created = datePartsOfEpochDay(epochDayOf(note.createdAt))
    return created.second == today.second && created.third == today.third && created.first < today.first
}

fun reviewPool(notes: List<Note>, now: Long): List<Note> {
    val active = notes.filter { !it.isDeleted && (it.title.isNotBlank() || it.content.isNotBlank()) }
    if (active.isEmpty()) return emptyList()
    val today = datePartsOfEpochDay(epochDayOf(now))
    val onThisDay = active.filter { note ->
        val parts = datePartsOfEpochDay(epochDayOf(note.createdAt))
        parts.second == today.second && parts.third == today.third && parts.first < today.first
    }
    if (onThisDay.isNotEmpty()) return onThisDay.sortedByDescending { it.createdAt }
    // Surface notes that have not been touched for a while.
    return active.sortedBy { it.updatedAt }.take(12)
}

fun pickReviewNote(
    notes: List<Note>,
    now: Long,
    excludeId: String? = null,
    seed: Int = 0,
): Note? {
    val pool = reviewPool(notes, now)
    if (pool.isEmpty()) return null
    val candidates = pool.filter { it.id != excludeId }.ifEmpty { pool }
    val index = ((seed % candidates.size) + candidates.size) % candidates.size
    return candidates[index]
}
