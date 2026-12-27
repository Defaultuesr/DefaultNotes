package com.defaultnotes.app.model

import kotlinx.serialization.Serializable

// ==================== 2.0: Spaced-repetition knowledge cards (SM-2) ====================

@Serializable
data class ReviewCard(
    val id: String,
    val noteId: String,
    val front: String,
    val back: String,
    val kind: String = "auto",
    val createdAt: Long = 0L,
    val dueAt: Long = 0L,
    val intervalDays: Int = 0,
    val easeFactor: Float = 2.5f,
    val repetitions: Int = 0,
    val lapses: Int = 0,
    val lastReviewedAt: Long = 0L,
)

@Serializable
data class ReviewLog(
    val cardId: String,
    val reviewedAt: Long,
    val grade: Int,
)

enum class ReviewGrade(val code: Int) {
    AGAIN(0), HARD(1), GOOD(2), EASY(3)
}

const val DAY_MILLIS = 86_400_000L

/** SM-2 inspired scheduling: local, deterministic and independent of any account. */
fun scheduleCard(card: ReviewCard, grade: ReviewGrade, now: Long): ReviewCard {
    val ease = (card.easeFactor + when (grade) {
        ReviewGrade.AGAIN -> -0.20f
        ReviewGrade.HARD -> -0.15f
        ReviewGrade.GOOD -> 0f
        ReviewGrade.EASY -> 0.15f
    }).coerceIn(1.3f, 3.2f)
    val interval = when (grade) {
        ReviewGrade.AGAIN -> 0
        ReviewGrade.HARD -> if (card.repetitions <= 1) 1 else maxOf(1, (card.intervalDays * 1.2f).toInt())
        ReviewGrade.GOOD -> when (card.repetitions) {
            0 -> 1
            1 -> 6
            else -> maxOf(1, (card.intervalDays * ease).toInt())
        }
        ReviewGrade.EASY -> when (card.repetitions) {
            0 -> 4
            1 -> 10
            else -> maxOf(2, (card.intervalDays * ease * 1.3f).toInt())
        }
    }
    val reps = if (grade == ReviewGrade.AGAIN) 0 else card.repetitions + 1
    val lapses = if (grade == ReviewGrade.AGAIN) card.lapses + 1 else card.lapses
    return card.copy(
        dueAt = now + interval * DAY_MILLIS,
        intervalDays = interval,
        easeFactor = ease,
        repetitions = reps,
        lapses = lapses,
        lastReviewedAt = now,
    )
}

data class ReviewStats(
    val total: Int,
    val due: Int,
    val todayDone: Int,
    val mastered: Int,
    val streakDays: Int,
)

val REVIEW_CARD_LIMIT = 300
val REVIEW_LOG_LIMIT = 2000

private fun shiftDateKey(key: String, deltaDays: Long): String {
    val day = dateKeyToEpochDay(key) ?: return ""
    val (y, m, d) = datePartsOfEpochDay(day + deltaDays)
    return y.toString().padStart(4, '0') + "-" + m.toString().padStart(2, '0') + "-" + d.toString().padStart(2, '0')
}

/** Removes cards whose source note no longer exists and generates new cards from Q/A, headings and titles. */
fun generateReviewCards(
    notes: List<Note>,
    existing: List<ReviewCard>,
    now: Long,
    newId: () -> String,
): List<ReviewCard> {
    val active = notes.filter { !it.isDeleted }
    val byId = active.associateBy { it.id }
    val kept = existing.filter { it.noteId in byId }
        .map { card ->
            if (card.front.length <= 120 && card.back.length <= 500) card
            else card.copy(front = card.front.take(120), back = card.back.take(500))
        }
        .distinctBy { "${it.noteId}|${it.front}" }
        .takeLast(REVIEW_CARD_LIMIT)
    val existingKeys = kept.map { "${it.noteId}|${it.front}" }.toSet()
    val generated = ArrayList<ReviewCard>()
    for (note in active) {
        if (note.content.isBlank()) continue
        val candidates = ArrayList<Pair<String, String>>()
        candidates.addAll(extractQaCards(note.content))
        val firstPara = note.content.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") && !isTaskLine(it) }
            .firstOrNull()
        if (firstPara != null && firstPara.length >= 24 && note.title.isNotBlank()) {
            candidates.add(
                "「${note.title.take(40)}」的核心内容是什么？" to aiShorten(firstPara, 240)
            )
        }
        candidates.addAll(extractSectionCards(note.title, note.content))
        var addedForNote = 0
        for ((front, back) in candidates) {
            if (addedForNote >= 4 || generated.size + kept.size >= REVIEW_CARD_LIMIT) break
            val cleanFront = front.trim().take(120)
            val cleanBack = back.trim().take(500)
            if (cleanFront.length < 4 || cleanBack.length < 8) continue
            val key = "${note.id}|$cleanFront"
            if (key in existingKeys) continue
            generated.add(
                ReviewCard(
                    id = newId(),
                    noteId = note.id,
                    front = cleanFront,
                    back = cleanBack,
                    kind = "auto",
                    createdAt = now,
                    dueAt = now,
                )
            )
            addedForNote++
        }
    }
    return kept + generated
}

private val QaLineRegex = Regex("""^\s*(?:[Qq][:：]|问[:：])\s*(.+)$""")
private val AnswerLineRegex = Regex("""^\s*(?:[Aa][:：]|答[:：])\s*(.+)$""")
private val HeadingRegex = Regex("""^#{2,6}\s+(.+)$""")

private fun extractQaCards(content: String): List<Pair<String, String>> {
    val lines = content.replace("\r\n?", "\n").lines()
    val out = ArrayList<Pair<String, String>>()
    var i = 0
    while (i < lines.size) {
        val q = QaLineRegex.matchEntire(lines[i])?.groupValues?.get(1)?.trim()
        if (q != null) {
            var j = i + 1
            while (j < lines.size && lines[j].isBlank()) j++
            val a = lines.getOrNull(j)?.let { AnswerLineRegex.matchEntire(it)?.groupValues?.get(1)?.trim() }
            if (!a.isNullOrEmpty()) out.add(q to a)
            i = j + 1
        } else {
            i++
        }
    }
    return out
}

private fun extractSectionCards(noteTitle: String, content: String): List<Pair<String, String>> {
    val lines = content.replace("\r\n?", "\n").lines()
    val out = ArrayList<Pair<String, String>>()
    var currentHeading: String? = null
    val body = ArrayList<String>()
    fun flush() {
        val heading = currentHeading ?: return
        val text = body.joinToString("\n").trim()
        if (text.length >= 24) {
            val front = if (noteTitle.isBlank()) heading else "$heading · $noteTitle"
            out.add(front to aiShorten(text, 240))
        }
        body.clear()
    }
    for (line in lines) {
        val match = HeadingRegex.matchEntire(line)
        if (match != null) {
            flush()
            currentHeading = match.groupValues[1].trim().take(60)
        } else if (currentHeading != null) {
            body.add(line)
        }
    }
    flush()
    return out
}

fun dueCards(cards: List<ReviewCard>, now: Long): List<ReviewCard> =
    cards.filter { it.dueAt <= now }.sortedBy { it.dueAt }

fun reviewStats(cards: List<ReviewCard>, logs: List<ReviewLog>, now: Long): ReviewStats {
    val todayKey = formatDateKey(now)
    val todayDone = logs.count { formatDateKey(it.reviewedAt) == todayKey }
    val activeDays = logs.map { formatDateKey(it.reviewedAt) }.toSet().sortedDescending()
    var streak = 0
    var cursor = todayKey
    if (activeDays.isNotEmpty() && todayKey !in activeDays) {
        cursor = activeDays.first()
        if (cursor != shiftDateKey(todayKey, -1)) cursor = ""
    }
    while (cursor.isNotEmpty() && cursor in activeDays) {
        streak++
        cursor = shiftDateKey(cursor, -1)
    }
    return ReviewStats(
        total = cards.size,
        due = dueCards(cards, now).size,
        todayDone = todayDone,
        mastered = cards.count { it.repetitions >= 2 && it.intervalDays >= 6 },
        streakDays = streak,
    )
}
