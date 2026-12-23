package com.defaultnotes.app.data

interface NoteStorage {
    fun load(): String?
    fun save(data: String)
}

expect fun currentTimeMillis(): Long

expect fun newId(): String

expect fun platformFormatTime(millis: Long): String

fun formatRelativeTime(millis: Long): String {
    val diff = currentTimeMillis() - millis
    return when {
        diff in 0 until 60_000L -> "刚刚"
        diff in 60_000L until 3_600_000L -> "${diff / 60_000L} 分钟前"
        diff in 3_600_000L until 86_400_000L -> "${diff / 3_600_000L} 小时前"
        diff in 86_400_000L until 172_800_000L -> "昨天"
        else -> platformFormatTime(millis)
    }
}
