package com.defaultnotes.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.FloatingActionButton
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.SnackbarHost
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val controller = remember { ThemeController(ColorSchemeMode.System) }
            MiuixTheme(controller = controller) {
                DefaultNotesApp()
            }
        }
    }
}

@Composable
fun DefaultNotesApp() {
    val context = LocalContext.current
    val repository = remember { NotesRepository(context) }
    var notes by remember { mutableStateOf(repository.loadNotes()) }
    var editingNote by remember { mutableStateOf<Note?>(null) }
    var searchExpanded by remember { mutableStateOf(false) }
    val searchState = rememberTextFieldState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun persist(list: List<Note>) {
        notes = list
        repository.saveNotes(list)
    }

    val current = editingNote
    if (current != null) {
        NoteEditorScreen(
            note = current,
            onBack = { editingNote = null },
            onSave = { title, content ->
                val now = System.currentTimeMillis()
                val isNew = current.id == 0L
                val saved = Note(id = if (isNew) now else current.id, title = title, content = content, updatedAt = now)
                val updated = if (isNew) {
                    listOf(saved) + notes
                } else {
                    notes.map { if (it.id == saved.id) saved else it }
                }
                persist(updated.sortedByDescending { it.updatedAt })
                editingNote = null
                scope.launch { snackbarHostState.showSnackbar(if (isNew) "笔记已创建" else "笔记已保存") }
            },
            onDelete = {
                persist(notes.filter { it.id != current.id })
                editingNote = null
                scope.launch { snackbarHostState.showSnackbar("笔记已删除") }
            }
        )
        return
    }

    val keyword = searchState.text.toString()
    val visibleNotes = if (keyword.isBlank()) {
        notes
    } else {
        notes.filter { it.title.contains(keyword, ignoreCase = true) || it.content.contains(keyword, ignoreCase = true) }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(state = snackbarHostState) },
        topBar = {
            SmallTopAppBar(
                title = "DefaultNotes",
                subtitle = "${notes.size} 条笔记",
                actions = {
                    IconButton(onClick = { searchExpanded = !searchExpanded }) {
                        Text(if (searchExpanded) "×" else "⌕", fontSize = 22.sp)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editingNote = Note(id = 0L, title = "", content = "", updatedAt = System.currentTimeMillis())
            }) {
                Text("+", fontSize = 26.sp)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (searchExpanded) {
                TextField(
                    state = searchState,
                    label = "搜索标题或正文",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            if (visibleNotes.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (keyword.isBlank()) "还没有笔记" else "没有找到匹配的笔记",
                        style = MiuixTheme.textStyles.title2,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                    Text(
                        text = if (keyword.isBlank()) "点击右下角的 + 新建一条笔记" else "换个关键词试试",
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items = visibleNotes, key = { it.id }) { note ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            insideMargin = PaddingValues(16.dp),
                            pressFeedbackType = PressFeedbackType.Sink,
                            showIndication = true,
                            onClick = { editingNote = note }
                        ) {
                            Text(
                                text = note.title.ifBlank { "无标题" },
                                style = MiuixTheme.textStyles.title2,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = note.content.ifBlank { "（空笔记）" },
                                style = MiuixTheme.textStyles.body2,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                            Text(
                                text = formatTime(note.updatedAt),
                                style = MiuixTheme.textStyles.body2,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NoteEditorScreen(
    note: Note,
    onBack: () -> Unit,
    onSave: (String, String) -> Unit,
    onDelete: () -> Unit
) {
    val titleState = rememberTextFieldState(note.title)
    val contentState = rememberTextFieldState(note.content)

    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = if (note.id == 0L) "新建笔记" else "编辑笔记",
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text("返回", fontSize = 14.sp)
                    }
                },
                actions = {
                    if (note.id != 0L) {
                        TextButton(text = "删除", onClick = onDelete)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onSave(titleState.text.toString(), contentState.text.toString()) }
            ) {
                Text("✓", fontSize = 24.sp)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TextField(
                state = titleState,
                label = "标题",
                modifier = Modifier.fillMaxWidth()
            )
            TextField(
                state = contentState,
                label = "正文",
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                lineLimits = TextFieldLineLimits.MultiLine()
            )
        }
    }
}

private fun formatTime(timestamp: Long): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    return formatter.format(Date(timestamp))
}
