package com.defaultnotes.app.model

import com.defaultnotes.app.data.newId
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.decodeFromJsonElement

// ==================== 1. Daily journal & writing streak ====================

const val DAILY_JOURNAL_TAG = "日记"

fun dailyJournalTitle(millis: Long): String = formatDateKey(millis)

/** Creates a lightweight, localized-neutral journal scaffold using the date key. */
fun dailyJournalBody(millis: Long): String {
    val date = formatDateKey(millis)
    return buildString {
        append("# ").append(date).append("\n\n")
        append("## 今日三件小事\n")
        append("- [ ] \n- [ ] \n- [ ] \n\n")
        append("## 随手记\n\n")
        append("## 明日待办\n- [ ] \n")
    }
}

fun findDailyJournal(notes: List<Note>, millis: Long): Note? {
    val title = dailyJournalTitle(millis)
    return notes.firstOrNull { !it.isDeleted && it.title.trim() == title && it.format == NoteFormat.MARKDOWN }
        ?: notes.firstOrNull { !it.isDeleted && it.title.trim() == title }
}

/** Active dates (UTC date keys) that have at least one non-deleted note created or edited. */
fun activeDateKeys(notes: List<Note>): Set<String> {
    val result = HashSet<String>()
    for (note in notes) {
        if (note.isDeleted) continue
        if (note.createdAt > 0L) result.add(formatDateKey(note.createdAt))
        if (note.updatedAt > 0L) result.add(formatDateKey(note.updatedAt))
    }
    return result
}

/** Consecutive days with activity up to today (or yesterday if today has not been written yet). */
fun writingStreak(notes: List<Note>, nowMillis: Long): Int {
    val days = activeDateKeys(notes)
    if (days.isEmpty()) return 0
    var cursor = epochDayOf(nowMillis)
    if (formatDateKey(nowMillis) !in days) cursor -= 1
    if (formatDateKey(cursor * 86_400_000L) !in days) return 0
    var count = 0
    while (formatDateKey(cursor * 86_400_000L) in days) {
        count++
        cursor -= 1
    }
    return count
}

fun longestWritingStreak(notes: List<Note>): Int {
    val sortedDays = activeDateKeys(notes).map { dateKeyToEpochDay(it) }.filterNotNull().sorted()
    if (sortedDays.isEmpty()) return 0
    var best = 1
    var current = 1
    for (i in 1 until sortedDays.size) {
        current = if (sortedDays[i] == sortedDays[i - 1] + 1) current + 1 else 1
        if (current > best) best = current
    }
    return best
}

fun dateKeyToEpochDay(dateKey: String): Long? {
    val parts = dateKey.split("-")
    if (parts.size != 3) return null
    val y = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull() ?: return null
    val d = parts[2].toIntOrNull() ?: return null
    return epochDayOfDate(y, m, d)
}

fun hasDailyJournalToday(notes: List<Note>, nowMillis: Long): Boolean =
    findDailyJournal(notes, nowMillis) != null

// ==================== 2. Calendar view ====================

const val CALENDAR_COUNT_UPDATED = 0
const val CALENDAR_COUNT_CREATED = 1

data class CalendarCell(
    val year: Int,
    val month: Int,
    val day: Int,
    val dateKey: String,
    val inMonth: Boolean,
    val count: Int,
)

fun calendarActivityCounts(notes: List<Note>, mode: Int = CALENDAR_COUNT_UPDATED): Map<String, Int> {
    val counts = HashMap<String, Int>()
    for (note in notes) {
        if (note.isDeleted) continue
        val millis = if (mode == CALENDAR_COUNT_CREATED) note.createdAt else note.updatedAt
        if (millis <= 0L) continue
        val key = formatDateKey(millis)
        counts[key] = (counts[key] ?: 0) + 1
    }
    return counts
}

private fun floorDivLong(a: Long, b: Long): Long {
    val q = a / b
    val r = a % b
    return if (r != 0L && (r < 0L) != (b < 0L)) q - 1 else q
}

private fun floorModLong(a: Long, b: Long): Long {
    val r = a % b
    return if (r != 0L && (r < 0L) != (b < 0L)) r + b else r
}

fun shiftMonth(year: Int, month: Int, delta: Int): Pair<Int, Int> {
    val total = year.toLong() * 12 + (month - 1) + delta
    val y = floorDivLong(total, 12).toInt()
    val m = floorModLong(total, 12).toInt() + 1
    return y to m
}

/** 42 cells (6 weeks x 7 days), Monday-first, padded with neighbouring month days. */
fun buildCalendarCells(
    year: Int,
    month: Int,
    counts: Map<String, Int>,
    nowMillis: Long = 0L,
): List<CalendarCell> {
    val firstDay = epochDayOfDate(year, month, 1) ?: return emptyList()
    // 1970-01-01 (epochDay 0) was Thursday; Monday-first index = (epochDay + 3) mod 7.
    val mondayOffset = floorModLong(firstDay + 3, 7).toInt()
    val start = firstDay - mondayOffset
    val todayKey = if (nowMillis > 0L) formatDateKey(nowMillis) else ""
    return (0 until 42).mapNotNull { i ->
        val day = start + i
        val (y, m, d) = datePartsOfEpochDay(day)
        val key = y.toString().padStart(4, '0') + "-" + m.toString().padStart(2, '0') + "-" + d.toString().padStart(2, '0')
        CalendarCell(
            year = y,
            month = m,
            day = d,
            dateKey = key,
            inMonth = m == month && y == year,
            count = counts[key] ?: 0,
        )
    }
}

fun notesForDateKey(notes: List<Note>, dateKey: String, mode: Int = CALENDAR_COUNT_UPDATED): List<Note> =
    notes.filter { note ->
        !note.isDeleted && formatDateKey(if (mode == CALENDAR_COUNT_CREATED) note.createdAt else note.updatedAt) == dateKey
    }

fun monthActivityTotal(notes: List<Note>, year: Int, month: Int, mode: Int = CALENDAR_COUNT_UPDATED): Int {
    val prefix = "$year-${month.toString().padStart(2, '0')}-"
    return calendarActivityCounts(notes, mode).entries
        .filter { it.key.startsWith(prefix) }
        .sumOf { it.value }
}

// ==================== 3. Full backup & restore ====================

const val FULL_BACKUP_FORMAT = "defaultnotes-full-backup"
const val FULL_BACKUP_VERSION = 1

@Serializable
data class FullBackupEnvelope(
    val format: String = FULL_BACKUP_FORMAT,
    val version: Int = FULL_BACKUP_VERSION,
    val appVersion: String = "1.8.0",
    val exportedAt: Long = 0L,
    val noteCount: Int = 0,
    val data: AppData = AppData(),
)

private val BackupJson = kotlinx.serialization.json.Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

fun serializeFullBackup(data: AppData, appVersion: String = "1.8.0", exportedAt: Long = 0L): String =
    BackupJson.encodeToString(
        FullBackupEnvelope(
            appVersion = appVersion,
            exportedAt = exportedAt,
            noteCount = data.notes.size,
            data = data,
        ),
    )

/** Accepts both the 1.8 full envelope and older plain AppData JSON backups. */
fun parseFullBackup(text: String): FullBackupEnvelope? {
    val trimmed = text.trim()
    if (!trimmed.startsWith("{")) return null
    val obj = runCatching { BackupJson.parseToJsonElement(trimmed) }.getOrNull() as? kotlinx.serialization.json.JsonObject
        ?: return null
    return when {
        obj["format"]?.toString()?.trim('"') == FULL_BACKUP_FORMAT -> {
            runCatching { BackupJson.decodeFromJsonElement<FullBackupEnvelope>(obj) }.getOrNull()
                ?.takeIf { it.version in 1..FULL_BACKUP_VERSION && it.data.notes.isNotEmpty() }
        }

        "notes" in obj -> {
            runCatching { BackupJson.decodeFromJsonElement<AppData>(obj) }.getOrNull()
                ?.takeIf { it.notes.isNotEmpty() }
                ?.let { FullBackupEnvelope(noteCount = it.notes.size, data = it) }
        }

        else -> runCatching { BackupJson.decodeFromJsonElement<Note>(obj) }.getOrNull()
            ?.let { FullBackupEnvelope(noteCount = 1, data = AppData(notes = listOf(it))) }
    }
}

data class FullBackupSummary(
    val totalNotes: Int,
    val activeNotes: Int,
    val trashNotes: Int,
    val categories: Int,
    val templates: Int,
    val snippets: Int,
    val appVersion: String,
    val exportedAt: Long,
    val valid: Boolean,
)

fun summarizeFullBackup(backup: FullBackupEnvelope?): FullBackupSummary {
    if (backup == null) {
        return FullBackupSummary(0, 0, 0, 0, 0, 0, "", 0L, false)
    }
    val notes = backup.data.notes
    return FullBackupSummary(
        totalNotes = notes.size,
        activeNotes = notes.count { !it.isDeleted },
        trashNotes = notes.count { it.isDeleted },
        categories = backup.data.customCategories.size,
        templates = backup.data.customTemplates.size,
        snippets = backup.data.snippets.size,
        appVersion = backup.appVersion,
        exportedAt = backup.exportedAt,
        valid = true,
    )
}

/** Union merge: newer note revisions win; settings of the current device stay untouched. */
fun mergeFullBackup(current: AppData, incoming: AppData): AppData {
    val byId = LinkedHashMap<String, Note>()
    current.notes.forEach { byId[it.id] = it }
    for (note in incoming.notes) {
        val target = note.copy(id = note.id.ifBlank { newId() })
        val existing = byId[target.id]
        when {
            existing == null -> byId[target.id] = target
            target.updatedAt > existing.updatedAt -> byId[target.id] = target
        }
    }
    fun <T> mergeById(existing: List<T>, added: List<T>, idOf: (T) -> String): List<T> {
        val map = LinkedHashMap<String, T>()
        existing.forEach { map[idOf(it)] = it }
        added.forEach { map[idOf(it)] = it }
        return map.values.toList()
    }
    return current.copy(
        notes = byId.values.toList(),
        customCategories = (current.customCategories + incoming.customCategories).distinct(),
        customTemplates = mergeById(current.customTemplates, incoming.customTemplates) { it.id }.takeLast(40),
        snippets = mergeById(current.snippets, incoming.snippets) { it.id }.takeLast(MAX_SNIPPETS),
        reviewCards = mergeById(current.reviewCards, incoming.reviewCards) { it.id }.takeLast(REVIEW_CARD_LIMIT),
        reviewLogs = (current.reviewLogs + incoming.reviewLogs)
            .distinctBy { "${it.cardId}|${it.reviewedAt}|${it.grade}" }
            .sortedBy { it.reviewedAt }
            .takeLast(REVIEW_LOG_LIMIT),
        settings = if (incoming.settings.pinHash.isNotEmpty() && current.settings.pinHash.isEmpty()) {
            current.settings.copy(pinHash = incoming.settings.pinHash, pinSalt = incoming.settings.pinSalt)
        } else {
            current.settings
        },
    )
}

fun replaceWithBackup(incoming: AppData): AppData = incoming.copy()

// ==================== 4. Paper color filter ====================

const val NOTE_COLOR_COUNT = 6

fun filterNotesByColor(notes: List<Note>, colorIndex: Int?): List<Note> {
    val active = notes.filter { !it.isDeleted }
    return if (colorIndex == null) active
    else active.filter { it.colorIndex.coerceIn(0, NOTE_COLOR_COUNT - 1) == colorIndex }
}

fun noteColorCounts(notes: List<Note>): List<Int> {
    val counts = MutableList(NOTE_COLOR_COUNT) { 0 }
    for (note in notes) {
        if (note.isDeleted) continue
        val idx = note.colorIndex.coerceIn(0, NOTE_COLOR_COUNT - 1)
        counts[idx]++
    }
    return counts
}

// ==================== 5. Offline smart tag suggestions ====================

private val TAG_KEYWORDS: Map<String, List<String>> = linkedMapOf(
    "工作" to listOf("会议", "项目", "周报", "计划", "客户", "需求", "评审", "排期", "汇报", "KPI", "meeting", "project", "report", "deadline", "会議", "プロジェクト", "proyecto"),
    "生活" to listOf("买", "做饭", "菜", "房租", "天气", "周末", "散步", "家人", "购物", "旅行", "咖啡", "groceries", "cooking", "weather", "family", "買い物", "장보기"),
    "学习" to listOf("读书", "笔记", "课程", "练习", "复习", "考试", "论文", "单词", "学习", "study", "book", "course", "exam", "読書", "공부", "estudio"),
    "灵感" to listOf("想法", "创意", "突然想到", "点子", "脑洞", "灵感", "idea", "inspiration", "draft", "ひらめき", "아이디어"),
    "待办" to listOf("- [ ]", "- [x]", "todo", "待办", "任务", "提醒", "checklist"),
    "重要" to listOf("重要", "紧急", "务必", "截止", "必须", "urgent", "important", "critical", "긴급"),
    "日记" to listOf("今日", "今天", "昨日", "明天", "日记", "随手记", "today", "journal", "diary", "오늘"),
)

/** Pure offline keyword-based tag suggestions, ranked by number of distinct keyword hits. */
fun suggestTagsForNote(note: Note, limit: Int = 4): List<String> {
    if (limit <= 0) return emptyList()
    val haystack = (note.title + "\n" + note.content).lowercase()
    if (haystack.isBlank()) return emptyList()
    val existing = note.tags.map { it.trim().lowercase() }.toSet()
    return TAG_KEYWORDS.entries
        .filter { it.key !in existing }
        .map { entry ->
            val hits = entry.value.count { keyword -> haystack.contains(keyword.trim().lowercase()) }
            entry.key to hits
        }
        .filter { it.second > 0 }
        .sortedWith(compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first })
        .take(limit)
        .map { it.first }
}

fun appendSuggestedTags(note: Note, tags: List<String>): Note {
    val merged = (note.tags + tags.map { it.trim().removePrefix("#").trim() }.filter { it.isNotEmpty() })
        .distinctBy { it.lowercase() }
        .take(16)
    return note.copy(tags = merged)
}

// ==================== 6. Small shared helpers ====================

fun isCalendarDateKey(value: String): Boolean = dateKeyToEpochDay(value) != null

fun formatMonthKey(year: Int, month: Int): String =
    year.toString().padStart(4, '0') + "-" + month.toString().padStart(2, '0')

fun calendarCellActivityLevel(count: Int): Int = when {
    count <= 0 -> 0
    count == 1 -> 1
    count <= 3 -> 2
    else -> 3
}
