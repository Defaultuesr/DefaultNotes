package com.defaultnotes.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.defaultnotes.app.data.PlatformActions
import com.defaultnotes.app.data.currentTimeMillis
import com.defaultnotes.app.data.newId
import com.defaultnotes.app.data.platformFormatTime
import com.defaultnotes.app.model.Note
import com.defaultnotes.app.model.NoteCategories
import com.defaultnotes.app.model.NoteFormat
import com.defaultnotes.app.model.fontScaleFactor
import com.defaultnotes.app.model.isTaskDone
import com.defaultnotes.app.model.isTaskLine
import com.defaultnotes.app.model.toggleTaskLine
import kotlinx.coroutines.delay
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun EditorScreen(
    existing: Note?,
    defaultFormat: NoteFormat,
    showCharCount: Boolean,
    fontScale: Int,
    actions: PlatformActions,
    onSave: (Note) -> Unit,
    onDelete: (Note) -> Unit,
    onDuplicate: (Note) -> Unit,
    onBack: () -> Unit,
    initialPreview: Boolean = false,
) {
    val scheme = MiuixTheme.colorScheme
    val noteId = rememberSaveable { existing?.id ?: newId() }
    val createdAt = rememberSaveable { existing?.createdAt ?: currentTimeMillis() }

    val titleState = rememberTextFieldState(initialText = existing?.title.orEmpty())
    var contentValue by remember { mutableStateOf(TextFieldValue(existing?.content.orEmpty())) }

    var isFavorite by rememberSaveable { mutableStateOf(existing?.isFavorite ?: false) }
    var isPinned by rememberSaveable { mutableStateOf(existing?.isPinned ?: false) }
    var colorIndex by rememberSaveable { mutableIntStateOf((existing?.colorIndex ?: 1).coerceIn(0, NotePapers.lastIndex)) }
    var category by rememberSaveable { mutableStateOf(existing?.category ?: NoteCategories.first()) }
    var formatOrdinal by rememberSaveable { mutableIntStateOf((existing?.format ?: defaultFormat).ordinal) }
    val format = NoteFormat.entries.getOrElse(formatOrdinal) { NoteFormat.MARKDOWN }
    var tags by remember { mutableStateOf(existing?.tags ?: emptyList()) }
    var preview by rememberSaveable { mutableStateOf(initialPreview) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showMoreDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showTagDialog by remember { mutableStateOf(false) }
    var tagInput by remember { mutableStateOf("") }
    var savedAt by remember { mutableStateOf(0L) }
    var notice by remember { mutableStateOf<String?>(null) }

    val title = titleState.text.toString()
    val content = contentValue.text
    val charCount = remember(content) { content.count { !it.isWhitespace() } }
    val scale = fontScaleFactor(fontScale)
    val baseSize = (MiuixTheme.textStyles.paragraph.fontSize.value * scale).sp
    val paper = rememberResolvedPaper(colorIndex)
    val taskTotal = remember(content) { content.lines().count { isTaskLine(it) } }
    val taskDone = remember(content) { content.lines().count { isTaskDone(it) } }

    LaunchedEffect(notice) {
        if (notice != null) {
            delay(2400)
            notice = null
        }
    }

    fun buildNote(): Note = Note(
        id = noteId,
        title = title.trim(),
        content = content.trimEnd(),
        createdAt = createdAt,
        updatedAt = currentTimeMillis(),
        deletedAt = null,
        isFavorite = isFavorite,
        isPinned = isPinned,
        colorIndex = colorIndex,
        category = category,
        format = format,
        tags = tags,
    )

    fun finish() {
        if (existing != null || title.isNotBlank() || content.isNotBlank()) {
            onSave(buildNote())
        }
        onBack()
    }

    fun replaceContent(newText: String, cursor: Int) {
        contentValue = TextFieldValue(newText, TextRange(cursor.coerceIn(0, newText.length)))
        preview = false
    }

    fun wrapSelection(prefix: String, suffix: String = prefix) {
        val text = contentValue.text
        val start = contentValue.selection.min.coerceIn(0, text.length)
        val end = contentValue.selection.max.coerceIn(0, text.length)
        val selected = text.substring(start, end)
        val newText = text.substring(0, start) + prefix + selected + suffix + text.substring(end)
        val cursor = if (selected.isEmpty()) {
            start + prefix.length
        } else {
            start + prefix.length + selected.length + suffix.length
        }
        replaceContent(newText, cursor)
    }

    fun insertLinePrefix(prefix: String) {
        val text = contentValue.text
        val start = contentValue.selection.min.coerceIn(0, text.length)
        val before = if (start == 0) -1 else text.lastIndexOf('\n', start - 1)
        val lineStart = if (before == -1) 0 else before + 1
        val newText = text.substring(0, lineStart) + prefix + text.substring(lineStart)
        replaceContent(newText, start + prefix.length)
    }

    fun appendLine(line: String) {
        val text = contentValue.text
        val newText = when {
            text.isEmpty() -> line
            text.endsWith("\n") -> text + line
            else -> text + "\n" + line
        }
        replaceContent(newText, newText.length)
    }

    fun selectFormat(next: NoteFormat) {
        formatOrdinal = next.ordinal
        if (next == NoteFormat.CHECKLIST && contentValue.text.isBlank()) {
            contentValue = TextFieldValue("- [ ] ", TextRange(6))
        } else if (next != NoteFormat.CHECKLIST && contentValue.text == "- [ ] ") {
            contentValue = TextFieldValue("")
        }
    }

    LaunchedEffect(title, content, isFavorite, isPinned, colorIndex, category, format, tags) {
        if (title.isBlank() && content.isBlank()) return@LaunchedEffect
        delay(700)
        onSave(buildNote())
        savedAt = currentTimeMillis()
    }

    val navEventState = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(
        state = navEventState,
        isBackEnabled = true,
        onBackCompleted = { finish() },
    )

    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = if (existing == null) "新建笔记" else "编辑笔记",
                navigationIcon = {
                    IconButton(onClick = { finish() }) {
                        Icon(imageVector = AppIcons.Back, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(onClick = { preview = !preview }) {
                        Icon(
                            imageVector = AppIcons.Preview,
                            contentDescription = if (preview) "返回编辑" else "预览",
                            tint = if (preview) scheme.primary else scheme.onSurface,
                        )
                    }
                    if (existing == null) {
                        TextButton(
                            text = "完成",
                            onClick = { finish() },
                        )
                    } else {
                        IconButton(onClick = { isFavorite = !isFavorite }) {
                            Icon(
                                imageVector = if (isFavorite) AppIcons.FavoriteFill else AppIcons.Favorite,
                                contentDescription = if (isFavorite) "取消收藏" else "收藏",
                                tint = if (isFavorite) scheme.primary else scheme.onSurface,
                            )
                        }
                        IconButton(onClick = { isPinned = !isPinned }) {
                            Icon(
                                imageVector = if (isPinned) AppIcons.Pin else AppIcons.Unpin,
                                contentDescription = if (isPinned) "取消置顶" else "置顶",
                                tint = if (isPinned) scheme.primary else scheme.onSurface,
                            )
                        }
                        IconButton(onClick = { showMoreDialog = true }) {
                            Icon(
                                imageVector = AppIcons.More,
                                contentDescription = "更多操作",
                                tint = scheme.onSurface,
                            )
                        }
                    }
                },
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = paddingValues.calculateTopPadding())
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Spacer(Modifier.height(10.dp))
            TextField(
                state = titleState,
                modifier = Modifier.fillMaxWidth(),
                insideMargin = DpSize(16.dp, 14.dp),
                cornerRadius = 18.dp,
                label = "标题",
                useLabelAsPlaceholder = true,
                lineLimits = TextFieldLineLimits.SingleLine,
                textStyle = MiuixTheme.textStyles.headline2,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            )

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "格式",
                    style = MiuixTheme.textStyles.footnote1,
                    color = scheme.onSurfaceVariantSummary,
                    modifier = Modifier.width(34.dp),
                )
                NoteFormat.entries.forEach { item ->
                    val selected = format == item
                    Button(
                        onClick = { selectFormat(item) },
                        minHeight = 36.dp,
                        cornerRadius = 18.dp,
                        insideMargin = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        colors = if (selected) {
                            ButtonDefaults.buttonColorsPrimary()
                        } else {
                            ButtonDefaults.buttonColors()
                        },
                    ) {
                        Text(
                            text = item.label,
                            style = MiuixTheme.textStyles.footnote1,
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "分类",
                    style = MiuixTheme.textStyles.footnote1,
                    color = scheme.onSurfaceVariantSummary,
                    modifier = Modifier.width(34.dp),
                )
                NoteCategories.forEach { item ->
                    val selected = category == item
                    Button(
                        onClick = { category = item },
                        minHeight = 36.dp,
                        cornerRadius = 18.dp,
                        insideMargin = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        colors = if (selected) {
                            ButtonDefaults.buttonColorsPrimary()
                        } else {
                            ButtonDefaults.buttonColors()
                        },
                    ) {
                        Text(
                            text = item,
                            style = MiuixTheme.textStyles.footnote1,
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "标签",
                    style = MiuixTheme.textStyles.footnote1,
                    color = scheme.onSurfaceVariantSummary,
                    modifier = Modifier.width(34.dp),
                )
                tags.forEach { tag ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(scheme.primary.copy(alpha = 0.12f))
                            .clickable { tags = tags - tag }
                            .padding(start = 11.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "#$tag",
                            style = MiuixTheme.textStyles.footnote1,
                            color = scheme.primary,
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = AppIcons.Close,
                            contentDescription = "移除标签 $tag",
                            tint = scheme.primary,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                }
                Button(
                    onClick = {
                        tagInput = ""
                        showTagDialog = true
                    },
                    minHeight = 34.dp,
                    cornerRadius = 17.dp,
                    insideMargin = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Icon(
                        imageVector = AppIcons.Add,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("添加", style = MiuixTheme.textStyles.footnote1)
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "纸张",
                    style = MiuixTheme.textStyles.footnote1,
                    color = scheme.onSurfaceVariantSummary,
                    modifier = Modifier.width(34.dp),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    NotePapers.forEachIndexed { index, _ ->
                        val itemPaper = rememberResolvedPaper(index)
                        val selected = index == colorIndex
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(itemPaper.background)
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) scheme.primary else scheme.outline.copy(alpha = 0.35f),
                                    shape = CircleShape,
                                )
                                .clickable { colorIndex = index },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(itemPaper.accent),
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                if (showCharCount) {
                    Text(
                        text = "$charCount 字",
                        style = MiuixTheme.textStyles.footnote2,
                        color = scheme.onSurfaceVariantSummary,
                        textAlign = TextAlign.End,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            when (format) {
                NoteFormat.MARKDOWN -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        EditorTool("H1") { insertLinePrefix("# ") }
                        EditorTool("H2") { insertLinePrefix("## ") }
                        EditorTool("粗体") { wrapSelection("**") }
                        EditorTool("斜体") { wrapSelection("*") }
                        EditorTool("删除线") { wrapSelection("~~") }
                        EditorTool("列表") { insertLinePrefix("- ") }
                        EditorTool("待办") { insertLinePrefix("- [ ] ") }
                        EditorTool("引用") { insertLinePrefix("> ") }
                        EditorTool("代码") { wrapSelection("`") }
                        EditorTool("代码块") { wrapSelection("```\n", "\n```") }
                        EditorTool("分割线") { appendLine("---") }
                        EditorTool("链接") { wrapSelection("[", "](https://)") }
                    }
                }

                NoteFormat.CHECKLIST -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = { appendLine("- [ ] ") },
                            minHeight = 34.dp,
                            cornerRadius = 17.dp,
                            insideMargin = PaddingValues(horizontal = 13.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColorsPrimary(),
                        ) {
                            Icon(
                                imageVector = AppIcons.Add,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("添加待办", style = MiuixTheme.textStyles.footnote1)
                        }
                        EditorTool("清除已完成") {
                            val newText = contentValue.text.lines()
                                .filterNot { isTaskDone(it) }
                                .joinToString("\n")
                            replaceContent(newText, newText.length)
                        }
                        Text(
                            text = if (taskTotal > 0) "$taskDone/$taskTotal 已完成" else "还没有待办",
                            style = MiuixTheme.textStyles.footnote2,
                            color = scheme.onSurfaceVariantSummary,
                        )
                    }
                }

                NoteFormat.PLAIN -> {
                    Text(
                        text = "纯文本模式：不会解析 Markdown 标记，适合快速记录。",
                        style = MiuixTheme.textStyles.footnote2,
                        color = scheme.onSurfaceVariantSummary,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            if (preview) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp,
                    insideMargin = PaddingValues(18.dp),
                    colors = CardDefaults.defaultColors(
                        color = paper.background,
                        contentColor = paper.content,
                    ),
                ) {
                    MarkdownContent(
                        content = content,
                        format = format,
                        fontScale = scale,
                        paper = paper,
                        onToggleTask = { lineIndex ->
                            val newText = toggleTaskLine(contentValue.text, lineIndex)
                            contentValue = TextFieldValue(newText, TextRange(newText.length))
                        },
                    )
                }
            } else {
                TextField(
                    value = contentValue,
                    onValueChange = { contentValue = it },
                    modifier = Modifier.fillMaxWidth(),
                    insideMargin = DpSize(16.dp, 16.dp),
                    cornerRadius = 20.dp,
                    label = when (format) {
                        NoteFormat.MARKDOWN -> "开始书写… 支持 Markdown 语法"
                        NoteFormat.PLAIN -> "开始书写…"
                        NoteFormat.CHECKLIST -> "每行一个待办，例如：- [ ] 买牛奶"
                    },
                    useLabelAsPlaceholder = true,
                    minLines = 14,
                    maxLines = 40,
                    textStyle = MiuixTheme.textStyles.paragraph.copy(
                        fontSize = baseSize,
                        lineHeight = baseSize * 1.6f,
                    ),
                )
            }

            Spacer(Modifier.height(20.dp))
            Text(
                text = notice ?: when {
                    savedAt > 0 -> "已自动保存 · ${platformFormatTime(savedAt)}"
                    preview -> "预览模式：点击待办方框可切换完成状态。"
                    else -> "内容会自动保存在本机，返回列表后仍可继续编辑。"
                },
                style = MiuixTheme.textStyles.footnote2,
                color = if (notice != null) scheme.primary else scheme.onSurfaceVariantSummary,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(28.dp))
        }

        OverlayDialog(
            show = showDeleteDialog,
            title = "移到回收站？",
            summary = "「${existing?.displayTitle ?: "这篇笔记"}」会移到回收站，可随时恢复。",
            onDismissRequest = { showDeleteDialog = false },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TextButton(
                    text = "取消",
                    onClick = { showDeleteDialog = false },
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = {
                        showDeleteDialog = false
                        existing?.let(onDelete)
                        onBack()
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColorsPrimary(),
                ) {
                    Text("移到回收站")
                }
            }
        }

        OverlayDialog(
            show = showMoreDialog,
            title = "更多操作",
            summary = existing?.displayTitle,
            onDismissRequest = { showMoreDialog = false },
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = {
                        showMoreDialog = false
                        showExportDialog = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    minHeight = 42.dp,
                    insideMargin = PaddingValues(vertical = 10.dp),
                ) {
                    Icon(
                        imageVector = AppIcons.Export,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("导出与分享")
                }
                Button(
                    onClick = {
                        showMoreDialog = false
                        onDuplicate(buildNote())
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    minHeight = 42.dp,
                    insideMargin = PaddingValues(vertical = 10.dp),
                ) {
                    Icon(
                        imageVector = AppIcons.Copy,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("另存为副本")
                }
                Button(
                    onClick = {
                        showMoreDialog = false
                        showDeleteDialog = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    minHeight = 42.dp,
                    insideMargin = PaddingValues(vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        color = scheme.error.copy(alpha = 0.12f),
                        contentColor = scheme.error,
                    ),
                ) {
                    Icon(
                        imageVector = AppIcons.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("移到回收站")
                }
            }
        }

        OverlayDialog(
            show = showTagDialog,
            title = "添加标签",
            summary = "用标签整理笔记，最多添加 8 个。",
            onDismissRequest = { showTagDialog = false },
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                TextField(
                    value = tagInput,
                    onValueChange = { tagInput = it.take(16) },
                    modifier = Modifier.fillMaxWidth(),
                    label = "标签名称",
                    useLabelAsPlaceholder = true,
                    singleLine = true,
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    TextButton(
                        text = "取消",
                        onClick = { showTagDialog = false },
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = {
                            val tag = tagInput.trim().trimStart('#').trim().take(16)
                            when {
                                tag.isEmpty() -> Unit
                                tags.size >= 8 -> notice = "最多添加 8 个标签"
                                tag in tags -> notice = "标签「$tag」已存在"
                                else -> tags = tags + tag
                            }
                            tagInput = ""
                            showTagDialog = false
                        },
                        enabled = tagInput.trim().isNotEmpty(),
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColorsPrimary(),
                    ) {
                        Text("添加")
                    }
                }
            }
        }

        if (showExportDialog) {
            ExportNoteDialog(
                note = buildNote(),
                actions = actions,
                onDismiss = { showExportDialog = false },
                onMessage = { notice = it },
            )
        }
    }
}

@Composable
private fun EditorTool(label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        minHeight = 34.dp,
        cornerRadius = 17.dp,
        insideMargin = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(
            text = label,
            style = MiuixTheme.textStyles.footnote1,
            maxLines = 1,
        )
    }
}
