package com.defaultnotes.app.model

import kotlinx.serialization.Serializable

@Serializable
data class NoteRevision(
    val savedAt: Long,
    val title: String,
    val content: String,
)

private const val MaxRevisions = 20
private const val DefaultMinRevisionIntervalMs = 3 * 60 * 1000L

/** Appends a snapshot of the note's current title/content if it differs from the last snapshot. */
fun appendRevision(
    note: Note,
    now: Long,
    force: Boolean = false,
    minIntervalMs: Long = DefaultMinRevisionIntervalMs,
    maxCount: Int = MaxRevisions,
): Note {
    if (note.title.isBlank() && note.content.isBlank()) return note
    val last = note.revisions.lastOrNull()
    if (last != null && last.title == note.title && last.content == note.content) return note
    if (!force && last != null && now - last.savedAt < minIntervalMs) return note
    val next = (note.revisions + NoteRevision(savedAt = now, title = note.title, content = note.content))
        .takeLast(maxCount.coerceAtLeast(1))
    return note.copy(revisions = next)
}

/** Restores a snapshot into title/content, keeping a safety snapshot of the pre-restore state. */
fun restoreRevision(note: Note, revision: NoteRevision, now: Long): Note {
    val withSafety = appendRevision(note, now, force = true)
    val restored = withSafety.copy(
        title = revision.title,
        content = revision.content,
        updatedAt = now,
    )
    return appendRevision(restored, now, force = true)
}

/** Extracts [[Wiki Link]] targets (trimmed, non-blank, de-duplicated in order of appearance). */
fun extractWikiLinks(text: String): List<String> {
    val result = mutableListOf<String>()
    val regex = Regex("""\[\[([^\[\]|]+)(?:\|[^\[\]]+)?\]\]""")
    for (match in regex.findAll(text)) {
        val target = match.groupValues[1].trim()
        if (target.isNotEmpty() && target !in result) result.add(target)
    }
    return result
}

/** Returns non-deleted notes (excluding the target itself) whose content links to target's title. */
fun findBacklinks(notes: List<Note>, target: Note): List<Note> {
    val title = target.title.trim()
    if (title.isEmpty()) return emptyList()
    return notes.filter { other ->
        other.id != target.id &&
            !other.isDeleted &&
            other.format != NoteFormat.PLAIN &&
            extractWikiLinks(other.content).any { it.equals(title, ignoreCase = true) }
    }
}

/** Finds a non-deleted note matching a wiki-link title (case-insensitive, trimmed). */
fun findNoteByWikiTitle(notes: List<Note>, linkTitle: String): Note? {
    val clean = linkTitle.trim()
    if (clean.isEmpty()) return null
    return notes.firstOrNull { !it.isDeleted && it.title.trim().equals(clean, ignoreCase = true) }
}

// ---------- Batch operations ----------

fun shouldFavoriteSelection(notes: List<Note>, ids: Set<String>): Boolean {
    val selected = notes.filter { it.id in ids }
    return selected.isNotEmpty() && selected.all { it.isFavorite }
}

fun batchSetFavorite(notes: List<Note>, ids: Set<String>, favorite: Boolean, now: Long): List<Note> =
    notes.map { if (it.id in ids) it.copy(isFavorite = favorite, updatedAt = now) else it }

fun batchAddTag(notes: List<Note>, ids: Set<String>, rawTag: String, now: Long): List<Note> {
    val tag = rawTag.trim().trimStart('#').trim().take(16)
    if (tag.isEmpty()) return notes
    return notes.map { note ->
        if (note.id !in ids) note
        else if (tag in note.tags || note.tags.size >= 8) note
        else note.copy(tags = note.tags + tag, updatedAt = now)
    }
}

fun batchSetCategory(notes: List<Note>, ids: Set<String>, category: String, now: Long): List<Note> =
    notes.map { if (it.id in ids) it.copy(category = category, updatedAt = now) else it }

fun batchMoveToTrash(notes: List<Note>, ids: Set<String>, now: Long): List<Note> =
    notes.map { if (it.id in ids) it.copy(deletedAt = now, isPinned = false) else it }

fun batchRestoreNotes(notes: List<Note>, ids: Set<String>, now: Long): List<Note> =
    notes.map { if (it.id in ids) it.copy(deletedAt = null, updatedAt = now) else it }

fun batchDeleteForever(notes: List<Note>, ids: Set<String>): List<Note> =
    notes.filterNot { it.id in ids }

/** Merges selected notes into a single Markdown document for sharing/export. */
fun mergeNotesForShare(notes: List<Note>, untitledLabel: String, separator: String = "\n\n---\n\n"): String {
    return notes.joinToString(separator) { note ->
        val title = note.title.trim().ifEmpty { untitledLabel }
        val body = if (note.office != null && note.format.isOffice) {
            officeToPlainText(note.format, note.office)
        } else {
            note.content.trim()
        }
        "# $title\n\n$body".trim()
    }
}

/** Removes trash notes deleted at or before now - retentionDays. */
fun purgeExpiredTrash(notes: List<Note>, now: Long, retentionDays: Int = 30): List<Note> {
    val cutoff = now - retentionDays * 86_400_000L
    return notes.filterNot { it.isDeleted && (it.deletedAt ?: now) <= cutoff }
}
