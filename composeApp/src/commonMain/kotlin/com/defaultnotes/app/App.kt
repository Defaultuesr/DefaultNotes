package com.defaultnotes.app

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.defaultnotes.app.data.NoopPlatformActions
import com.defaultnotes.app.data.NoteStorage
import com.defaultnotes.app.data.PlatformActions
import com.defaultnotes.app.data.currentTimeMillis
import com.defaultnotes.app.data.newId
import com.defaultnotes.app.model.AppData
import com.defaultnotes.app.model.DocBlock
import com.defaultnotes.app.model.ImportResult
import com.defaultnotes.app.model.Note
import com.defaultnotes.app.model.NoteFormat
import com.defaultnotes.app.model.OfficeDocument
import com.defaultnotes.app.model.ParagraphStyle
import com.defaultnotes.app.model.SheetData
import com.defaultnotes.app.model.SlideData
import com.defaultnotes.app.model.importOffice
import com.defaultnotes.app.model.isTaskLine
import com.defaultnotes.app.model.normalizeOfficeDocument
import com.defaultnotes.app.model.officeToPlainText
import com.defaultnotes.app.model.parseBackup
import com.defaultnotes.app.ui.AppTheme
import com.defaultnotes.app.ui.EditorScreen
import com.defaultnotes.app.ui.HomeScreen
import com.defaultnotes.app.ui.OfficeEditorScreen
import com.defaultnotes.app.ui.SettingsScreen
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val AppJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

fun createWelcomeData(): AppData {
    val now = currentTimeMillis()
    val welcome = Note(
        id = newId(),
        title = "欢迎使用 DefaultNotes 1.2",
        content = """
            ## 你好，欢迎回来

            DefaultNotes 现在可以直接在本地编辑 **Word、Excel 和 PPT** 文档，并能生成标准的 Office 文件导出分享。

            ### 1.2 新功能
            - **Word 文档**：段落样式（正文、标题、列表）、实时排版预览，导出 `.docx`
            - **Excel 表格**：多工作表网格编辑、行列增删、剪贴板表格粘贴，导出 `.xlsx`
            - **PowerPoint 演示**：16:9 幻灯片实时预览、多页编辑，导出 `.pptx`
            - **本地导入**：打开本机已有的 `.docx` / `.xlsx` / `.pptx` 文件继续编辑
            - **双界面主题**：设置 → 界面风格，可选 **Miuix 风格** 或 **Material 3**

            > 所有内容只保存在这台设备上，不会上传云端。

            - [x] 打开 DefaultNotes 1.2
            - [ ] 新建一篇 Word 或 PPT 文档试试
            - [ ] 在设置页切换 Material 3 界面风格
        """.trimIndent(),
        createdAt = now,
        updatedAt = now - 60_000L,
        isFavorite = true,
        isPinned = true,
        colorIndex = 1,
        category = "灵感",
        format = NoteFormat.MARKDOWN,
        tags = listOf("欢迎", "1.2 更新"),
    )

    val wordOffice = OfficeDocument(
        blocks = listOf(
            DocBlock(ParagraphStyle.HEADING1, "产品季度总结"),
            DocBlock(ParagraphStyle.NORMAL, "本季度我们完成了离线文档引擎的开发，所有文件均在本地生成与编辑。"),
            DocBlock(ParagraphStyle.HEADING2, "重点成果"),
            DocBlock(ParagraphStyle.BULLET, "支持标准 .docx / .xlsx / .pptx 格式导出"),
            DocBlock(ParagraphStyle.BULLET, "支持导入外部 Office 文件并保留主要结构"),
            DocBlock(ParagraphStyle.BULLET, "新增 Miuix 与 Material 3 双界面主题"),
            DocBlock(ParagraphStyle.HEADING2, "下一步计划"),
            DocBlock(ParagraphStyle.NUMBERED, "收集用户反馈，优化表格编辑体验"),
            DocBlock(ParagraphStyle.NUMBERED, "完善富文本与更多导出格式"),
        ),
    )
    val wordNote = Note(
        id = newId(),
        title = "产品季度总结（Word）",
        content = officeToPlainText(NoteFormat.WORD, wordOffice),
        createdAt = now - 300_000L,
        updatedAt = now - 120_000L,
        colorIndex = 3,
        category = "工作",
        format = NoteFormat.WORD,
        tags = listOf("Office", "文档"),
        office = wordOffice,
    )

    val excelOffice = OfficeDocument(
        sheets = listOf(
            SheetData(
                name = "月度预算",
                rows = listOf(
                    listOf("项目", "预算", "实际", "差额"),
                    listOf("房租", "3500", "3500", "0"),
                    listOf("餐饮", "1800", "1650", "150"),
                    listOf("交通", "400", "320", "80"),
                    listOf("学习", "600", "420", "180"),
                    listOf("娱乐", "500", "610", "-110"),
                    listOf("合计", "6800", "6500", "300"),
                ),
            ),
            SheetData(name = "备注", rows = listOf(listOf("说明", "金额单位：元"), listOf("统计月份", "12 月"))),
        ),
    )
    val excelNote = Note(
        id = newId(),
        title = "十二月开支表（Excel）",
        content = officeToPlainText(NoteFormat.EXCEL, excelOffice),
        createdAt = now - 600_000L,
        updatedAt = now - 240_000L,
        colorIndex = 2,
        category = "生活",
        format = NoteFormat.EXCEL,
        tags = listOf("表格", "记账"),
        office = excelOffice,
    )

    val pptOffice = OfficeDocument(
        slides = listOf(
            SlideData(title = "2026 Q4 项目汇报", body = "DefaultNotes 1.2 版本规划\n本地 Office 编辑能力发布\n跨平台双主题体验"),
            SlideData(title = "核心亮点", body = "纯本地编辑与存储，隐私安全\n一键导出标准 Office 文件\n支持导入外部文档继续修改"),
            SlideData(title = "谢谢观看", body = "欢迎提出宝贵建议"),
        ),
    )
    val pptNote = Note(
        id = newId(),
        title = "项目汇报演示（PPT）",
        content = officeToPlainText(NoteFormat.POWERPOINT, pptOffice),
        createdAt = now - 900_000L,
        updatedAt = now - 360_000L,
        colorIndex = 4,
        category = "工作",
        format = NoteFormat.POWERPOINT,
        tags = listOf("演示", "汇报"),
        office = pptOffice,
    )

    return AppData(notes = listOf(welcome, wordNote, excelNote, pptNote))
}

@Composable
fun App(
    storage: NoteStorage,
    actions: PlatformActions = NoopPlatformActions,
    onDarkThemeChanged: ((Boolean) -> Unit)? = null,
) {
    var data by remember {
        mutableStateOf(
            runCatching {
                storage.load()?.let { AppJson.decodeFromString<AppData>(it) }
            }.getOrNull() ?: createWelcomeData(),
        )
    }

    LaunchedEffect(data) {
        try {
            storage.save(AppJson.encodeToString(data))
        } catch (_: Throwable) {
            // Keep the in-memory session usable even if persistence is unavailable.
        }
    }

    val settings = data.settings
    val isDark = when (settings.themeMode) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }
    val currentOnDarkThemeChanged by rememberUpdatedState(onDarkThemeChanged)
    LaunchedEffect(isDark) {
        currentOnDarkThemeChanged?.invoke(isDark)
    }

    AppTheme(
        themeMode = settings.themeMode,
        useMaterial3 = settings.uiStyle == 1,
    ) {
        DefaultNotesRoot(
            data = data,
            actions = actions,
            onDataChange = { data = it },
        )
    }
}

@Composable
private fun DefaultNotesRoot(
    data: AppData,
    actions: PlatformActions,
    onDataChange: (AppData) -> Unit,
) {
    var route by rememberSaveable { mutableStateOf("home") }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    fun upsertNote(note: Note) {
        val exists = data.notes.any { it.id == note.id }
        val notes = if (exists) {
            data.notes.map { if (it.id == note.id) note else it }
        } else {
            data.notes + note
        }
        onDataChange(data.copy(notes = notes))
    }

    fun moveToTrash(note: Note) {
        val now = currentTimeMillis()
        onDataChange(
            data.copy(
                notes = data.notes.map {
                    if (it.id == note.id) it.copy(deletedAt = now, isPinned = false) else it
                },
            ),
        )
    }

    fun restoreNote(note: Note) {
        val now = currentTimeMillis()
        onDataChange(
            data.copy(
                notes = data.notes.map {
                    if (it.id == note.id) it.copy(deletedAt = null, updatedAt = now) else it
                },
            ),
        )
    }

    fun deleteNotePermanently(note: Note) {
        onDataChange(data.copy(notes = data.notes.filterNot { it.id == note.id }))
    }

    fun emptyTrash() {
        onDataChange(data.copy(notes = data.notes.filter { it.deletedAt == null }))
    }

    fun duplicateNote(note: Note) {
        val now = currentTimeMillis()
        val baseTitle = note.title.trim().ifEmpty { "无标题笔记" }
        val copy = note.copy(
            id = newId(),
            title = "$baseTitle 副本",
            createdAt = now,
            updatedAt = now,
            deletedAt = null,
            isPinned = false,
        )
        onDataChange(data.copy(notes = data.notes + copy))
    }

    fun mergeImported(imported: List<Note>): ImportResult {
        val current = data.notes.toMutableList()
        var added = 0
        var updated = 0
        imported.forEach { raw ->
            val note = if (raw.id.isBlank()) raw.copy(id = newId()) else raw
            val index = current.indexOfFirst { it.id == note.id }
            when {
                index == -1 -> {
                    current.add(note)
                    added++
                }

                note.updatedAt > current[index].updatedAt -> {
                    current[index] = note
                    updated++
                }
            }
        }
        if (added > 0 || updated > 0) {
            onDataChange(data.copy(notes = current))
        }
        return ImportResult(added = added, updated = updated)
    }

    fun importText(text: String, format: NoteFormat): ImportResult {
        val targetFormat = if (format.isOffice) NoteFormat.PLAIN else format
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return ImportResult(error = "没有可导入的内容")
        val lines = trimmed.lines()
        val firstLine = lines.firstOrNull()?.trim().orEmpty()
        val title = firstLine.removePrefix("#").trim().take(48).ifEmpty { "导入的笔记" }
        val body = if (lines.size > 1) lines.drop(1).joinToString("\n").trim() else trimmed
        val content = if (targetFormat == NoteFormat.CHECKLIST && body.lines().none { isTaskLine(it) }) {
            body.lines().joinToString("\n") { line ->
                if (line.isBlank()) line else "- [ ] ${line.trim()}"
            }
        } else {
            body
        }
        val now = currentTimeMillis()
        val note = Note(
            id = newId(),
            title = title,
            content = content,
            createdAt = now,
            updatedAt = now,
            colorIndex = 1,
            category = "未分类",
            format = targetFormat,
            tags = listOf("导入"),
        )
        onDataChange(data.copy(notes = data.notes + note))
        return ImportResult(added = 1)
    }

    fun importBackup(text: String): ImportResult {
        val parsed = parseBackup(text) ?: return ImportResult(error = "无法解析备份，请确认是有效的 JSON 备份")
        if (parsed.notes.isEmpty()) return ImportResult(error = "备份中没有笔记")
        return mergeImported(parsed.notes)
    }

    fun launchOfficeImport(onMessage: (String) -> Unit) {
        actions.pickOfficeFile { file ->
            if (file == null) return@pickOfficeFile
            try {
                val imported = importOffice(file.name, file.bytes)
                val now = currentTimeMillis()
                val normalized = normalizeOfficeDocument(imported.format, imported.document)
                val note = Note(
                    id = newId(),
                    title = imported.title,
                    content = officeToPlainText(imported.format, normalized),
                    createdAt = now,
                    updatedAt = now,
                    colorIndex = 3,
                    category = "未分类",
                    format = imported.format,
                    tags = listOf("Office"),
                    office = normalized,
                )
                upsertNote(note)
                route = "editor:${note.id}"
                onMessage("已导入「${note.displayTitle}」")
            } catch (e: Throwable) {
                onMessage("无法打开文件：${e.message ?: "请确认是有效的 .docx / .xlsx / .pptx"}")
            }
        }
    }

    when {
        route == "settings" -> {
            SettingsScreen(
                settings = data.settings,
                notes = data.notes,
                actions = actions,
                onSettingsChange = { onDataChange(data.copy(settings = it)) },
                onEmptyTrash = { emptyTrash() },
                onImportText = { text, format -> importText(text, format) },
                onImportBackup = { text -> importBackup(text) },
                onImportOffice = { callback -> launchOfficeImport(callback) },
                onBack = { route = "home" },
            )
        }

        route.startsWith("editor:") || route.startsWith("new:") -> {
            val isNew = route.startsWith("new:")
            val rawId = if (isNew) route.removePrefix("new:") else route.removePrefix("editor:")
            val existing = if (isNew) null else data.notes.firstOrNull { it.id == rawId }
            if (!isNew && existing == null) {
                LaunchedEffect(rawId) { route = "home" }
            } else {
                val initialFormat = if (isNew) {
                    runCatching { NoteFormat.valueOf(rawId) }.getOrNull()
                } else {
                    existing?.format
                }
                val defaultTextFormat = data.settings.defaultFormat.let {
                    if (it.isOffice) NoteFormat.MARKDOWN else it
                }
                val safeFormat = initialFormat ?: defaultTextFormat
                if (safeFormat.isOffice) {
                    OfficeEditorScreen(
                        existing = existing,
                        format = safeFormat,
                        showCharCount = data.settings.showCharCount,
                        fontScale = data.settings.fontScale,
                        actions = actions,
                        onSave = { upsertNote(it) },
                        onDelete = { moveToTrash(it) },
                        onDuplicate = { duplicateNote(it) },
                        onBack = { route = "home" },
                    )
                } else {
                    EditorScreen(
                        existing = existing,
                        defaultFormat = safeFormat,
                        showCharCount = data.settings.showCharCount,
                        fontScale = data.settings.fontScale,
                        actions = actions,
                        onSave = { upsertNote(it) },
                        onDelete = { moveToTrash(it) },
                        onDuplicate = { duplicateNote(it) },
                        onBack = { route = "home" },
                    )
                }
            }
        }

        else -> {
            HomeScreen(
                notes = data.notes,
                settings = data.settings,
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
                onOpenNote = { route = "editor:${it.id}" },
                onNewNote = { route = "new:${data.settings.defaultFormat.name}" },
                onCreateFormat = { format -> route = "new:${format.name}" },
                onImportOffice = { callback -> launchOfficeImport(callback) },
                onOpenSettings = { route = "settings" },
                onRestore = { restoreNote(it) },
                onDeletePermanently = { deleteNotePermanently(it) },
                onEmptyTrash = { emptyTrash() },
                onSortModeChange = { onDataChange(data.copy(settings = data.settings.copy(sortMode = it))) },
            )
        }
    }
}
