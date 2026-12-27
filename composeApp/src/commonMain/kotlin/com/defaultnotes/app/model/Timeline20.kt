package com.defaultnotes.app.model

// ==================== 2.0: Global activity timeline ====================

enum class TimelineEventType {
    CREATED, EDITED, JOURNAL, TASKS
}

data class TimelineEvent(
    val id: String,
    val noteId: String,
    val noteTitle: String,
    val at: Long,
    val type: TimelineEventType,
    val detail: String = "",
)

data class TimelineDay(
    val dateKey: String,
    val events: List<TimelineEvent>,
)

fun buildTimeline(notes: List<Note>, filter: Set<TimelineEventType> = TimelineEventType.entries.toSet()): List<TimelineDay> {
    val events = ArrayList<TimelineEvent>()
    for (note in notes) {
        if (note.isDeleted) continue
        val title = note.displayTitle
        val isJournal = note.tags.any { it.equals(DAILY_JOURNAL_TAG, ignoreCase = true) } ||
            isCalendarDateKey(title) || title == dailyJournalTitle(note.createdAt)
        val doneCount = note.checklistDone
        if (note.createdAt > 0L) {
            val type = if (isJournal) TimelineEventType.JOURNAL else TimelineEventType.CREATED
            if (type in filter) {
                events.add(TimelineEvent("c-${note.id}", note.id, title, note.createdAt, type))
            }
        }
        if (note.updatedAt > note.createdAt + 60_000L) {
            if (TimelineEventType.EDITED in filter) {
                events.add(TimelineEvent("u-${note.id}", note.id, title, note.updatedAt, TimelineEventType.EDITED))
            }
            if (doneCount > 0 && TimelineEventType.TASKS in filter) {
                events.add(
                    TimelineEvent(
                        "t-${note.id}", note.id, title, note.updatedAt,
                        TimelineEventType.TASKS, doneCount.toString(),
                    )
                )
            }
        }
    }
    return events.groupBy { formatDateKey(it.at) }
        .toList()
        .sortedByDescending { it.first }
        .map { (key, list) -> TimelineDay(key, list.sortedByDescending { it.at }) }
}
