package com.defaultnotes.app

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.SnackbarHost
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButton
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 笔记编辑器：修复正文标签居中问题，增加格式工具栏、配色、字号、置顶、分享。 */
@Composable
fun NoteEditorScreen(
    note: Note,
    onBack: () -> Unit,
    onSave: (Note) -> Unit,
    onDelete: () -> Unit,
    onTogglePin: () -> Unit
) {
    val context = LocalContext.current
    val backdrop = rememberLayerBackdrop()
    val titleState = rememberTextFieldState(note.title)
    val contentState = rememberTextFieldState(note.content)
    var color by remember { mutableStateOf(note.color) }
    var category by remember { mutableStateOf(note.category) }
    var fontSize by remember { mutableStateOf(note.fontSize) }
    var pinned by remember { mutableStateOf(note.pinned) }

    val categories = listOf("默认", "工作", "生活", "灵感", "其他")
    val contentText = contentState.text.toString()
    val stats = NoteFormats.stats(contentText)

    fun insertFormat(marker: String) {
        contentState.edit { append(marker) }
    }

    fun currentNote() = Note(
        id = note.id,
        title = titleState.text.toString(),
        content = contentState.text.toString(),
        updatedAt = note.updatedAt,
        createdAt = note.createdAt,
        pinned = pinned,
        color = color,
        category = category,
        deleted = note.deleted,
        fontSize = fontSize
    )

    fun shareNote() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, titleState.text.toString().ifBlank { "无标题" })
            putExtra(Intent.EXTRA_TEXT, contentState.text.toString())
        }
        context.startActivity(Intent.createChooser(intent, "分享笔记"))
    }

    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = if (note.id == 0L) "新建笔记" else "编辑笔记",
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        SymbolIcon(AppSymbol.BACK, "返回")
                    }
                },
                actions = {
                    GlassIconButton(onClick = { pinned = !pinned }) {
                        SymbolIcon(
                            if (pinned) AppSymbol.PIN else AppSymbol.UNPIN,
                            if (pinned) "取消置顶" else "置顶",
                            tint = if (pinned) Color(0xFFFFB300) else Color.Unspecified
                        )
                    }
                    GlassIconButton(onClick = { shareNote() }) {
                        SymbolIcon(AppSymbol.SHARE, "分享")
                    }
                    if (note.id != 0L) {
                        GlassIconButton(onClick = onDelete) {
                            SymbolIcon(AppSymbol.DELETE, "删除")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            GlassFloatingActionButton(onClick = { onSave(currentNote()) }) {
                SymbolIcon(AppSymbol.SAVE, "保存", tint = MiuixTheme.colorScheme.onPrimary)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextField(
                state = titleState,
                label = "标题",
                useLabelAsPlaceholder = true,
                modifier = Modifier.fillMaxWidth()
            )

            // 格式工具栏
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TextButton(text = "标题", onClick = { insertFormat(NoteFormats.HEADING) }, modifier = Modifier.weight(1f))
                TextButton(text = "待办", onClick = { insertFormat(NoteFormats.CHECKBOX) }, modifier = Modifier.weight(1f))
                TextButton(text = "引用", onClick = { insertFormat(NoteFormats.QUOTE) }, modifier = Modifier.weight(1f))
                TextButton(text = "分割线", onClick = { insertFormat("\n${NoteFormats.DIVIDER}\n") }, modifier = Modifier.weight(1f))
            }

            // 正文：标签单独置于上方，避免 Miuix 多行输入框空标签垂直居中
            Text(
                text = "正文",
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )
            TextField(
                state = contentState,
                label = "",
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                lineLimits = TextFieldLineLimits.MultiLine(),
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontSize = fontSize.sp,
                    color = MiuixTheme.colorScheme.onSurface
                )
            )

            // 字数与格式统计
            Text(
                text = buildString {
                    append("${contentText.length} 字")
                    if (stats.headings > 0) append(" · ${stats.headings} 标题")
                    if (stats.checkboxes > 0) append(" · ${stats.checked}/${stats.checkboxes} 待办")
                    if (stats.quotes > 0) append(" · ${stats.quotes} 引用")
                },
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 4.dp)
            )

            // 配色
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("颜色", style = MiuixTheme.textStyles.body2, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                Row(
                    modifier = Modifier.padding(start = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NotePalette.COLORS.forEachIndexed { index, c ->
                        val selected = color == c
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(Color(c), CircleShape)
                                .then(
                                    if (selected) Modifier.border(2.dp, MiuixTheme.colorScheme.onSurface, CircleShape)
                                    else Modifier
                                )
                                .clickable { color = c }
                        )
                    }
                }
            }

            // 字号与分类
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                TextButton(
                    text = "字号 $fontSize",
                    onClick = {
                        fontSize = when (fontSize) { 14 -> 16; 16 -> 18; 18 -> 20; else -> 14 }
                    }
                )
                Text(
                    text = "分类:",
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.padding(start = 8.dp)
                )
                TextButton(text = category, onClick = {
                    val i = categories.indexOf(category)
                    category = categories[(i + 1) % categories.size]
                })
            }
        }
    }
}
