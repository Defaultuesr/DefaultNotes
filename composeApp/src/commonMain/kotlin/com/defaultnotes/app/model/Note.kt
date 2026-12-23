package com.defaultnotes.app.model

import kotlinx.serialization.Serializable

@Serializable
data class Note(
    val id: String,
    val title: String = "",
    val content: String = "",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val deletedAt: Long? = null,
    val isFavorite: Boolean = false,
    val isPinned: Boolean = false,
    val colorIndex: Int = 1,
    val category: String = "未分类",
) {
    val isDeleted: Boolean get() = deletedAt != null

    val displayTitle: String
        get() = title.trim().ifEmpty { "无标题笔记" }

    val preview: String
        get() = content.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString(" ")
            .ifEmpty { "暂无正文，点击继续书写" }
}

@Serializable
data class AppSettings(
    val themeMode: Int = 0, // 0 = follow system, 1 = light, 2 = dark
    val showCharCount: Boolean = true,
)

@Serializable
data class AppData(
    val notes: List<Note> = emptyList(),
    val settings: AppSettings = AppSettings(),
)

val NoteCategories: List<String> = listOf("未分类", "灵感", "工作", "生活", "学习")
