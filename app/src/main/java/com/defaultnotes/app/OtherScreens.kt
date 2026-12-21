package com.defaultnotes.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.SnackbarHost
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 回收站：恢复或永久删除笔记。 */
@Composable
fun TrashScreen(
    notes: List<Note>,
    onBack: () -> Unit,
    onRestore: (Note) -> Unit,
    onPermanentDelete: (Note) -> Unit,
    snackbarHostState: SnackbarHostState
) {
    val deletedNotes = notes.filter { it.deleted }.sortedByDescending { it.updatedAt }

    Scaffold(
        snackbarHost = { SnackbarHost(state = snackbarHostState) },
        topBar = {
            SmallTopAppBar(
                title = "回收站",
                subtitle = "${deletedNotes.size} 条已删除笔记",
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        SymbolIcon(AppSymbol.BACK, "返回")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = paddingValues.calculateTopPadding() + 8.dp,
                bottom = paddingValues.calculateBottomPadding() + 24.dp,
                start = 16.dp,
                end = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (deletedNotes.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 64.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "回收站是空的",
                            style = MiuixTheme.textStyles.title2,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                        )
                    }
                }
            }
            items(items = deletedNotes, key = { it.id }) { note ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    insideMargin = PaddingValues(16.dp),
                    pressFeedbackType = PressFeedbackType.Sink,
                    showIndication = true
                ) {
                    Text(
                        text = note.title.ifBlank { "无标题" },
                        style = MiuixTheme.textStyles.title2,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = note.content,
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                        TextButton(text = "恢复", onClick = { onRestore(note) })
                        TextButton(text = "永久删除", onClick = { onPermanentDelete(note) })
                    }
                }
            }
        }
    }
}

/** 设置页：主题模式切换与应用信息。 */
@Composable
fun SettingsScreen(
    themeMode: String,
    onThemeChange: (String) -> Unit,
    onBack: () -> Unit,
    noteCount: Int,
    snackbarHostState: SnackbarHostState
) {
    Scaffold(
        snackbarHost = { SnackbarHost(state = snackbarHostState) },
        topBar = {
            SmallTopAppBar(
                title = "设置",
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        SymbolIcon(AppSymbol.BACK, "返回")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = paddingValues.calculateTopPadding() + 16.dp,
                start = 16.dp,
                end = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("主题模式", style = MiuixTheme.textStyles.title2)
            }
            item {
                Row(modifier = Modifier.fillMaxWidth()) {
                    ThemeButton("跟随系统", "system", themeMode, onThemeChange, Modifier.weight(1f))
                    ThemeButton("浅色", "light", themeMode, onThemeChange, Modifier.weight(1f))
                    ThemeButton("深色", "dark", themeMode, onThemeChange, Modifier.weight(1f))
                }
            }
            item {
                Text("应用信息", style = MiuixTheme.textStyles.title2)
            }
            item {
                Card(insideMargin = PaddingValues(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Text("DefaultNotes", style = MiuixTheme.textStyles.title2)
                    Text("版本 1.0.1", color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                    Text("笔记数量: $noteCount", color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                    Text("UI: Miuix · HyperOS 设计 · 液态玻璃", color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                }
            }
        }
    }
}

@Composable
private fun ThemeButton(
    label: String,
    mode: String,
    current: String,
    onClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    TextButton(
        text = if (current == mode) "$label ✓" else label,
        onClick = { onClick(mode) },
        modifier = modifier
    )
}
