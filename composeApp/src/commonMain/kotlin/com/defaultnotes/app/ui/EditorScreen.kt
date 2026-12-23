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
import com.defaultnotes.app.model.TextNoteFormats
import com.defaultnotes.app.model.fontScaleFactor
import com.defaultnotes.app.model.isTaskDone
import com.defaultnotes.app.model.isTaskLine
import com.defaultnotes.app.model.toggleTaskLine
import kotlinx.coroutines.delay

@Suppress("DEPRECATION")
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
    val palette = appColors()
    val styles = appTextStyles()
    val noteId = rememberSaveable { existing?.id ?: newId() }
    val createdAt = rememberSaveable { existing?.createdAt ?: currentTimeMillis() }

    var title by rememberSaveable { mutableStateOf(existing?.title.orEmpty()) }
    var contentValue by remember { mutableStateOf(TextFieldValue(existing?.content.orEmpty())) }

    var isFavorite by rememberSaveable { mutableStateOf(existing?.isFavorite ?: false) }
    var isPinned by rememberSaveable { mutableStateOf(existing?.isPinned ?: false) }
    var colorIndex by rememberSaveable { mutableIntStateOf((existing?.colorIndex ?: 1).coerceIn(0, NotePapers.lastIndex)) }
    var category by rememberSaveable { mutableStateOf(existing?.category ?: NoteCategories.first()) }
    val safeDefault = if (defaultFormat.isOffice) NoteFormat.MARKDOWN else defaultFormat
    val initialFormat = (existing?.format ?: safeDefault).let { if (it.isOffice) NoteFormat.MARKDOWN else it }
    var format by rememberSaveable { mutableStateOf(initialFormat) }
    var tags by remember { mutableStateOf(existing?.tags ?: emptyList()) }
    var preview by rememberSaveable { mutableStateOf(initialPreview) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showMoreDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showTagDialog by remember { mutableStateOf(false) }
    var tagInput by remember { mutableStateOf("") }
    var savedAt by remember { mutableStateOf(0L) }
    var notice by remember { mutableStateOf<String?>(null) }

    val content = contentValue.text
    val charCount = remember(content) { content.count { !it.isWhitespace() } }
    val scale = fontScaleFactor(fontScale)
    val baseSize = (styles.paragraph.fontSize.value * scale).sp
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
        format = next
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

    AppScaffold(
        topBar = {
            AppSmallTopBar(
                title = if (existing == null) "新建笔记" else "编辑笔记",
                navigationIcon = {
                    AppIconButton(onClick = { finish() }) {
                        AppIcon(imageVector = AppIcons.Back, contentDescription = "返回")
                    }
                },
                actions = {
                    AppIconButton(onClick = { preview = !preview }) {
                        AppIcon(
                            imageVector = AppIcons.Preview,
                            contentDescription = if (preview) "返回编辑" else "预览",
                            tint = if (preview) palette.primary else palette.onSurface,
                        )
                    }
                    if (existing == null) {
                        AppTextButton(text = "完成", onClick = { finish() })
                    } else {
                        AppIconButton(onClick = { isFavorite = !isFavorite }) {
                            AppIcon(
                                imageVector = if (isFavorite) AppIcons.FavoriteFill else AppIcons.Favorite,
                                contentDescription = if (isFavorite) "取消收藏" else "收藏",
                                tint = if (isFavorite) palette.primary else palette.onSurface,
                            )
                        }
                        AppIconButton(onClick = { isPinned = !isPinned }) {
                            AppIcon(
                                imageVector = if (isPinned) AppIcons.Pin else AppIcons.Unpin,
                                contentDescription = if (isPinned) "取消置顶" else "置顶",
                                tint = if (isPinned) palette.primary else palette.onSurface,
                            )
                        }
                        AppIconButton(onClick = { showMoreDialog = true }) {
                            AppIcon(imageVector = AppIcons.More, contentDescription = "更多操作")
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
            AppTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                label = "标题",
                singleLine = true,
                textStyle = styles.headline2,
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
                AppText(
                    text = "格式",
                    style = styles.footnote1,
                    color = palette.onSurfaceVariant,
                    modifier = Modifier.width(34.dp),
                )
                TextNoteFormats.forEach { item ->
                    AppButton(
                        onClick = { selectFormat(item) },
                        primary = format == item,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 7.dp),
                    ) {
                        AppText(text = item.label, style = styles.footnote1)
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
                AppText(
                    text = "分类",
                    style = styles.footnote1,
                    color = palette.onSurfaceVariant,
                    modifier = Modifier.width(34.dp),
                )
                NoteCategories.forEach { item ->
                    AppButton(
                        onClick = { category = item },
                        primary = category == item,
                        contentPadding = PaddingValues(horizontal = 13.dp, vertical = 7.dp),
                    ) {
                        AppText(text = item, style = styles.footnote1)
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
                AppText(
                    text = "标签",
                    style = styles.footnote1,
                    color = palette.onSurfaceVariant,
                    modifier = Modifier.width(34.dp),
                )
                tags.forEach { tag ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(palette.primaryContainer)
                            .padding(start = 11.dp, end = 9.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AppText(text = "#$tag", style = styles.footnote1, color = palette.onPrimaryContainer)
                        Spacer(Modifier.width(4.dp))
                        AppText(
                            text = "×",
                            style = styles.footnote1,
                            color = palette.primary,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { tags = tags - tag }
                                .padding(horizontal = 4.dp),
                        )
                    }
                }
                AppButton(
                    onClick = {
                        tagInput = ""
                        showTagDialog = true
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    AppText(text = "+ 添加", style = styles.footnote1)
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppText(
                    text = "纸张",
                    style = styles.footnote1,
                    color = palette.onSurfaceVariant,
                    modifier = Modifier.width(34.dp),
                )
                NotePapers.forEachIndexed { index, _ ->
                    val itemPaper = rememberResolvedPaper(index)
                    val selected = index == colorIndex
                    Box(
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(itemPaper.background)
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) palette.primary else palette.outline.copy(alpha = 0.35f),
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
                Spacer(Modifier.weight(1f))
                if (showCharCount) {
                    AppText(
                        text = "$charCount 字",
                        style = styles.footnote2,
                        color = palette.onSurfaceVariant,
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
                        AppButton(
                            onClick = { appendLine("- [ ] ") },
                            primary = true,
                            contentPadding = PaddingValues(horizontal = 13.dp, vertical = 7.dp),
                        ) {
                            AppText("添加待办", style = styles.footnote1)
                        }
                        EditorTool("清除已完成") {
                            val newText = contentValue.text.lines()
                                .filterNot { isTaskDone(it) }
                                .joinToString("\n")
                            replaceContent(newText, newText.length)
                        }
                        AppText(
                            text = if (taskTotal > 0) "$taskDone/$taskTotal 已完成" else "还没有待办",
                            style = styles.footnote2,
                            color = palette.onSurfaceVariant,
                        )
                    }
                }

                else -> {
                    AppText(
                        text = "纯文本模式：不会解析 Markdown 标记，适合快速记录。",
                        style = styles.footnote2,
                        color = palette.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            if (preview) {
                AppCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp,
                    contentPadding = PaddingValues(18.dp),
                    colors = appCardColors(color = paper.background, contentColor = paper.content),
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
                AppTextFieldValue(
                    value = contentValue,
                    onValueChange = { contentValue = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = when (format) {
                        NoteFormat.MARKDOWN -> "开始书写… 支持 Markdown 语法"
                        NoteFormat.PLAIN -> "开始书写…"
                        else -> "每行一个待办，例如：- [ ] 买牛奶"
                    },
                    minLines = 14,
                    maxLines = 40,
                    textStyle = styles.paragraph.copy(
                        fontSize = baseSize,
                        lineHeight = baseSize * 1.6f,
                    ),
                )
            }

            Spacer(Modifier.height(20.dp))
            AppText(
                text = notice ?: when {
                    savedAt > 0 -> "已自动保存 · ${platformFormatTime(savedAt)}"
                    preview -> "预览模式：点击待办方框可切换完成状态。"
                    else -> "内容会自动保存在本机，返回列表后仍可继续编辑。"
                },
                style = styles.footnote2,
                color = if (notice != null) palette.primary else palette.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(28.dp))
        }

        AppDialog(
            show = showDeleteDialog,
            title = "移到回收站？",
            summary = "「${existing?.displayTitle ?: "这篇笔记"}」会移到回收站，可随时恢复。",
            onDismissRequest = { showDeleteDialog = false },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AppTextButton(
                    text = "取消",
                    onClick = { showDeleteDialog = false },
                    modifier = Modifier.weight(1f),
                )
                AppButton(
                    onClick = {
                        showDeleteDialog = false
                        existing?.let(onDelete)
                        onBack()
                    },
                    primary = true,
                    modifier = Modifier.weight(1f),
                ) {
                    AppText("移到回收站")
                }
            }
        }

        AppDialog(
            show = showMoreDialog,
            title = "更多操作",
            summary = existing?.displayTitle,
            onDismissRequest = { showMoreDialog = false },
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AppButton(
                    onClick = {
                        showMoreDialog = false
                        showExportDialog = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AppIcon(AppIcons.Export, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    AppText("导出与分享")
                }
                AppButton(
                    onClick = {
                        showMoreDialog = false
                        onDuplicate(buildNote())
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AppIcon(AppIcons.Copy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    AppText("另存为副本")
                }
                AppButton(
                    onClick = {
                        showMoreDialog = false
                        showDeleteDialog = true
                    },
                    danger = true,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AppIcon(AppIcons.Delete, contentDescription = null, modifier = Modifier.size(18.dp), tint = palette.error)
                    Spacer(Modifier.width(8.dp))
                    AppText("移到回收站", color = palette.error)
                }
            }
        }

        AppDialog(
            show = showTagDialog,
            title = "添加标签",
            summary = "用标签整理笔记，最多添加 8 个。",
            onDismissRequest = { showTagDialog = false },
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                AppTextField(
                    value = tagInput,
                    onValueChange = { tagInput = it.take(16) },
                    modifier = Modifier.fillMaxWidth(),
                    label = "标签名称",
                    singleLine = true,
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AppTextButton(
                        text = "取消",
                        onClick = { showTagDialog = false },
                        modifier = Modifier.weight(1f),
                    )
                    AppButton(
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
                        primary = true,
                        modifier = Modifier.weight(1f),
                    ) {
                        AppText("添加")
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
    AppButton(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
    ) {
        AppText(
            text = label,
            style = appTextStyles().footnote1,
            maxLines = 1,
        )
    }
}
