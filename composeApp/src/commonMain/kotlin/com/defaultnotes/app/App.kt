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
import com.defaultnotes.app.data.NoteStorage
import com.defaultnotes.app.data.currentTimeMillis
import com.defaultnotes.app.data.newId
import com.defaultnotes.app.model.AppData
import com.defaultnotes.app.model.Note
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
        title = "欢迎使用 DefaultNotes",
        content = """
            你好！这里是 DefaultNotes，一个安静、顺手的记事本。

            你可以：
            • 点击右下角「新建笔记」记录灵感
            • 用星标收藏重要内容，用图钉把常用笔记置顶
            • 为每篇笔记选择分类和纸张颜色
            • 在回收站恢复误删的笔记，或彻底清空

            所有内容都只保存在这台设备上，不会上传云端。
            现在，写下第一条属于你的笔记吧。
        """.trimIndent(),
        createdAt = now,
        updatedAt = now,
        isFavorite = true,
        isPinned = true,
        colorIndex = 1,
        category = "灵感",
    )
    return AppData(notes = listOf(welcome))
}

@Composable
fun App(
    storage: NoteStorage,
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
            onDataChange = { data = it },
        )
    }
}

@Composable
private fun DefaultNotesRoot(
    data: AppData,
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

    when {
        route == "settings" -> {
            SettingsScreen(
                settings = data.settings,
                notes = data.notes,
                onSettingsChange = { onDataChange(data.copy(settings = it)) },
                onEmptyTrash = { emptyTrash() },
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
                    showCharCount = data.settings.showCharCount,
                    onSave = { upsertNote(it) },
                    onDelete = { moveToTrash(it) },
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
            )
        }
    }
}
