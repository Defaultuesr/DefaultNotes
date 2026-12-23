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
import com.defaultnotes.app.model.ImportResult
import com.defaultnotes.app.model.Note
import com.defaultnotes.app.model.NoteFormat
import com.defaultnotes.app.model.isTaskLine
import com.defaultnotes.app.model.parseBackup
import com.defaultnotes.app.ui.EditorScreen
import com.defaultnotes.app.ui.HomeScreen
import com.defaultnotes.app.ui.SettingsScreen
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

private val AppJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

private fun createWelcomeData(): AppData {
    val now = currentTimeMillis()
    val welcome = Note(
        id = newId(),
        title = "欢迎使用 DefaultNotes 1.1",
        content = """
            ## 你好，欢迎回来

            这里是 DefaultNotes，一个安静、顺手的本地记事本。

            ### 1.1 新功能
            - **Markdown**：支持标题、粗体、斜体、列表、引用、代码块与分割线
            - **待办清单**：点击方框即可勾选，卡片上会显示完成进度
            - **标签**：为笔记添加多个标签，在首页按标签筛选
            - **导入导出**：支持 Markdown、TXT、HTML 与 JSON 备份
            - **排序与字号**：按编辑时间、创建时间、标题或字数排序

            > 所有内容都只保存在这台设备上，不会上传云端。

            - [x] 打开 DefaultNotes
            - [ ] 写下第一条属于你的笔记
        """.trimIndent(),
        createdAt = now,
        updatedAt = now,
        isFavorite = true,
        isPinned = true,
        colorIndex = 1,
        category = "灵感",
        format = NoteFormat.MARKDOWN,
        tags = listOf("欢迎", "更新"),
    )
    return AppData(notes = listOf(welcome))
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

    val controller = remember(settings.themeMode) {
        ThemeController(
            colorSchemeMode = when (settings.themeMode) {
                1 -> ColorSchemeMode.Light
                2 -> ColorSchemeMode.Dark
                else -> ColorSchemeMode.System
            },
        )
    }

    MiuixTheme(controller = controller) {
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
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return ImportResult(error = "没有可导入的内容")
        val lines = trimmed.lines()
        val firstLine = lines.firstOrNull()?.trim().orEmpty()
        val title = firstLine.removePrefix("#").trim().take(48).ifEmpty { "导入的笔记" }
        val body = if (lines.size > 1) lines.drop(1).joinToString("\n").trim() else trimmed
        val content = if (format == NoteFormat.CHECKLIST && body.lines().none { isTaskLine(it) }) {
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
            format = format,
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
                onBack = { route = "home" },
            )
        }

        route.startsWith("editor:") -> {
            val rawId = route.removePrefix("editor:")
            val existing = if (rawId == "new") null else data.notes.firstOrNull { it.id == rawId }
            if (rawId != "new" && existing == null) {
                LaunchedEffect(rawId) { route = "home" }
            } else {
                EditorScreen(
                    existing = existing,
                    defaultFormat = data.settings.defaultFormat,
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

        else -> {
            HomeScreen(
                notes = data.notes,
                settings = data.settings,
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
                onOpenNote = { route = "editor:${it.id}" },
                onNewNote = { route = "editor:new" },
                onOpenSettings = { route = "settings" },
                onRestore = { restoreNote(it) },
                onDeletePermanently = { deleteNotePermanently(it) },
                onEmptyTrash = { emptyTrash() },
                onSortModeChange = { onDataChange(data.copy(settings = data.settings.copy(sortMode = it))) },
            )
        }
    }
}
