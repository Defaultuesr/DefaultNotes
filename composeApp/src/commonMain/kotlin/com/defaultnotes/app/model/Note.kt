package com.defaultnotes.app.model

import kotlinx.serialization.Serializable

@Serializable
enum class NoteFormat(
    val label: String,
    val shortLabel: String,
    val extension: String,
) {
    MARKDOWN("Markdown", "MD", "md"),
    PLAIN("纯文本", "TXT", "txt"),
    CHECKLIST("待办清单", "待办", "md"),
    WORD("Word 文档", "DOCX", "docx"),
    POWERPOINT("PowerPoint 演示", "PPTX", "pptx"),
    EXCEL("Excel 表格", "XLSX", "xlsx");

    val isOffice: Boolean
        get() = this == WORD || this == POWERPOINT || this == EXCEL

    val mimeType: String
        get() = when (this) {
            WORD -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            POWERPOINT -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
            EXCEL -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            else -> "text/plain"
        }
}

val TextNoteFormats: List<NoteFormat> = listOf(NoteFormat.MARKDOWN, NoteFormat.PLAIN, NoteFormat.CHECKLIST)

private val taskLineRegex = Regex("""^[-*+] \[( |x|X)](\s.*)?$""")
private val doneTaskRegex = Regex("""^[-*+] \[(x|X)](\s.*)?$""")

fun isTaskLine(line: String): Boolean = taskLineRegex.matches(line.trim())

fun isTaskDone(line: String): Boolean = doneTaskRegex.matches(line.trim())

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
    val format: NoteFormat = NoteFormat.MARKDOWN,
    val tags: List<String> = emptyList(),
    val office: OfficeDocument? = null,
    val revisions: List<NoteRevision> = emptyList(),
) {
    val isDeleted: Boolean get() = deletedAt != null

    val displayTitle: String
        get() = title.trim().ifEmpty { "无标题笔记" }

    val preview: String
        get() = if (office != null && format.isOffice) officeSummary(format, office) else content.lineSequence()
            .map { line ->
                var text = line.trim()
                text = text.removePrefix("- [x] ").removePrefix("- [X] ").removePrefix("- [ ] ")
                text = text.removePrefix("* [x] ").removePrefix("* [X] ").removePrefix("* [ ] ")
                text = text.trimStart('#', '>', '-', '*', '+', ' ')
                text = text.replace("**", "").replace("__", "").replace("`", "").replace("~~", "")
                text
            }
            .filter { it.isNotEmpty() }
            .joinToString(" ")
            .ifEmpty { "暂无正文，点击继续书写" }

    val checklistTotal: Int
        get() = content.lineSequence().count { isTaskLine(it) }

    val checklistDone: Int
        get() = content.lineSequence().count { isTaskLine(it) && isTaskDone(it) }

    val wordCount: Int
        get() = content.count { !it.isWhitespace() }
}

@Serializable
data class AppSettings(
    val themeMode: Int = 0, // 0 = follow system, 1 = light, 2 = dark
    val showCharCount: Boolean = true,
    val sortMode: Int = 0, // 0 = updated, 1 = created, 2 = title, 3 = length
    val fontScale: Int = 1, // 0 = small, 1 = normal, 2 = large
    val defaultFormat: NoteFormat = NoteFormat.MARKDOWN,
    val uiStyle: Int = 0, // 0 = Miuix, 1 = Material 3, 2 = Mochi
    val language: String = "system", // system / zh-CN / zh-TW / en / ja / ko / es
    val pinHash: String = "",
    val pinSalt: String = "",
    val autoCleanTrash: Boolean = false,
    val accentColor: Int = 0, // 0 = default, 1..5 = preset accents
    val focusGoalWords: Int = 300,
    val focusMinutes: Int = 25,
)

@Serializable
data class AppData(
    val notes: List<Note> = emptyList(),
    val settings: AppSettings = AppSettings(),
    val customTemplates: List<CustomTemplate> = emptyList(),
    val customCategories: List<String> = emptyList(),
    val snippets: List<Snippet> = emptyList(),
    val reviewCards: List<ReviewCard> = emptyList(),
    val reviewLogs: List<ReviewLog> = emptyList(),
)

data class ImportResult(
    val added: Int = 0,
    val updated: Int = 0,
    val error: String? = null,
) {
    val success: Boolean get() = error == null

    val message: String
        get() = error ?: when {
            added > 0 && updated > 0 -> "导入完成：新增 $added 篇，更新 $updated 篇"
            added > 0 -> "已导入 $added 篇笔记"
            updated > 0 -> "已更新 $updated 篇笔记"
            else -> "没有可导入的新内容"
        }
}

val NoteCategories: List<String> = listOf("未分类", "灵感", "工作", "生活", "学习")

val SortModeLabels: List<String> = listOf("最近编辑", "最近创建", "标题排序", "字数最多")

val FontScaleLabels: List<String> = listOf("小", "标准", "大")

fun fontScaleFactor(scale: Int): Float = when (scale) {
    0 -> 0.88f
    2 -> 1.16f
    else -> 1f
}

fun sortNotes(notes: List<Note>, mode: Int): List<Note> = when (mode) {
    1 -> notes.sortedByDescending { it.createdAt }
    2 -> notes.sortedBy { it.displayTitle.lowercase() }
    3 -> notes.sortedByDescending { it.content.length }
    else -> notes.sortedByDescending { it.updatedAt }
}
