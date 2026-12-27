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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.text.TextStyle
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
import com.defaultnotes.app.i18n.appStrings
import com.defaultnotes.app.i18n.categoryLabel
import com.defaultnotes.app.i18n.noteFormatLabel
import com.defaultnotes.app.i18n.tr
import com.defaultnotes.app.model.Note
import com.defaultnotes.app.model.NoteCategories
import com.defaultnotes.app.model.NoteFormat
import com.defaultnotes.app.model.TextNoteFormats
import com.defaultnotes.app.model.fontScaleFactor
import com.defaultnotes.app.model.isTaskDone
import com.defaultnotes.app.model.isTaskLine
import com.defaultnotes.app.model.toggleTaskLine
import com.defaultnotes.app.model.NoteRevision
import com.defaultnotes.app.model.appendRevision
import com.defaultnotes.app.model.extractWikiLinks
import com.defaultnotes.app.model.restoreRevision
import com.defaultnotes.app.model.CustomTemplate
import com.defaultnotes.app.model.findTextMatches
import com.defaultnotes.app.model.replaceSingleMatch
import com.defaultnotes.app.model.replaceAllTextMatches
import com.defaultnotes.app.model.extractOutline
import com.defaultnotes.app.model.Snippet
import com.defaultnotes.app.model.expandSnippet
import com.defaultnotes.app.model.focusGoalProgress
import com.defaultnotes.app.model.focusGoalReached
import com.defaultnotes.app.model.formatFocusClock
import com.defaultnotes.app.model.remainingFocusSeconds
import com.defaultnotes.app.model.snippetPreview
import com.defaultnotes.app.model.suggestTagsForNote
import com.defaultnotes.app.model.AiAction
import com.defaultnotes.app.model.aiApplyAction
import com.defaultnotes.app.model.buildNoteDeepLink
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
    initialFocusMode: Boolean = false,
    allNotes: List<Note> = emptyList(),
    onOpenNoteById: ((String) -> Unit)? = null,
    onOpenWikiLink: ((String) -> Unit)? = null,
    onSaveCustomTemplate: (CustomTemplate) -> Unit = {},
    onSplitCurrentNote: ((Note) -> Boolean)? = null,
    categories: List<String> = NoteCategories,
    snippets: List<Snippet> = emptyList(),
    focusGoalWords: Int = 300,
    focusMinutes: Int = 25,
    onManageSnippets: () -> Unit = {},
) {
    val palette = appColors()
    val styles = appTextStyles()
    val strings = appStrings()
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
    var revisions by remember { mutableStateOf(existing?.revisions ?: emptyList()) }
    var showHistoryDialog by remember { mutableStateOf(false) }
    var expandedRevAt by remember { mutableStateOf<Long?>(null) }
    var showFindDialog by remember { mutableStateOf(false) }
    var findQuery by remember { mutableStateOf("") }
    var replaceInput by remember { mutableStateOf("") }
    var findIndex by remember { mutableIntStateOf(0) }
    var showOutlineDialog by remember { mutableStateOf(false) }
    var showFocusMode by remember { mutableStateOf(initialFocusMode) }
    var focusRunning by remember { mutableStateOf(false) }
    var focusElapsed by remember { mutableIntStateOf(0) }
    var focusStartedAt by remember { mutableStateOf(0L) }
    var showSnippetDialog by remember { mutableStateOf(false) }
    var showAiDialog by remember { mutableStateOf(false) }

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

    LaunchedEffect(focusRunning, focusMinutes) {
        if (!focusRunning) return@LaunchedEffect
        focusStartedAt = currentTimeMillis() - focusElapsed * 1000L
        while (focusRunning) {
            delay(400)
            val next = ((currentTimeMillis() - focusStartedAt) / 1000L).toInt().coerceAtLeast(0)
            if (next != focusElapsed) focusElapsed = next
            if (remainingFocusSeconds(focusElapsed, focusMinutes) == 0) {
                focusRunning = false
                notice = strings.focusTimeUp
                break
            }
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
        revisions = revisions,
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
        val snap = appendRevision(buildNote(), currentTimeMillis())
        revisions = snap.revisions
        onSave(snap)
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
                title = if (existing == null) strings.newNoteTitle else strings.editNoteTitle,
                navigationIcon = {
                    AppIconButton(onClick = { finish() }) {
                        AppIcon(imageVector = AppIcons.Back, contentDescription = strings.back)
                    }
                },
                actions = {
                    AppIconButton(onClick = { showAiDialog = true }) {
                        AppIcon(imageVector = AppIcons.Ai, contentDescription = strings.aiEditorEntry)
                    }
                    AppIconButton(onClick = {
                        showFocusMode = !showFocusMode
                        if (showFocusMode) preview = false
                    }) {
                        AppIcon(
                            imageVector = AppIcons.Focus,
                            contentDescription = strings.focusToolLabel,
                            tint = if (showFocusMode) palette.primary else palette.onSurface,
                        )
                    }
                    AppIconButton(onClick = { showSnippetDialog = true }) {
                        AppIcon(
                            imageVector = AppIcons.Snippet,
                            contentDescription = strings.snippetToolLabel,
                        )
                    }
                    AppIconButton(onClick = { preview = !preview }) {
                        AppIcon(
                            imageVector = AppIcons.Preview,
                            contentDescription = if (preview) strings.backToEdit else strings.preview,
                            tint = if (preview) palette.primary else palette.onSurface,
                        )
                    }
                    AppIconButton(onClick = {
                        findQuery = ""
                        replaceInput = ""
                        findIndex = 0
                        showFindDialog = true
                    }) {
                        AppIcon(imageVector = AppIcons.Search, contentDescription = strings.findToolLabel)
                    }
                    if (existing == null) {
                        AppTextButton(text = strings.done, onClick = { finish() })
                    } else {
                        AppIconButton(onClick = { isFavorite = !isFavorite }) {
                            AppIcon(
                                imageVector = if (isFavorite) AppIcons.FavoriteFill else AppIcons.Favorite,
                                contentDescription = if (isFavorite) strings.unfavorite else strings.favorite,
                                tint = if (isFavorite) palette.primary else palette.onSurface,
                            )
                        }
                        AppIconButton(onClick = { isPinned = !isPinned }) {
                            AppIcon(
                                imageVector = if (isPinned) AppIcons.Pin else AppIcons.Unpin,
                                contentDescription = if (isPinned) strings.unpin else strings.pin,
                                tint = if (isPinned) palette.primary else palette.onSurface,
                            )
                        }
                        AppIconButton(onClick = { showMoreDialog = true }) {
                            AppIcon(imageVector = AppIcons.More, contentDescription = strings.moreActions)
                        }
                    }
                },
            )
        },
    ) { paddingValues ->
        if (showFocusMode) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = paddingValues.calculateTopPadding())
                    .imePadding()
                    .padding(horizontal = 20.dp),
            ) {
                Spacer(Modifier.height(16.dp))
                AppText(text = strings.focusTitle, style = styles.title2, color = palette.onSurface)
                Spacer(Modifier.height(6.dp))
                val progress = focusGoalProgress(charCount, focusGoalWords)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(palette.surfaceVariant),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.coerceIn(0f, 1f))
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (focusGoalReached(charCount, focusGoalWords)) palette.primary else palette.primary.copy(alpha = 0.72f)),
                    )
                }
                Spacer(Modifier.height(8.dp))
                AppText(
                    text = if (focusGoalReached(charCount, focusGoalWords)) {
                        tr(strings.focusWordsDone, charCount, focusGoalWords) + " · " + strings.focusGoalReached
                    } else {
                        tr(strings.focusWordsDone, charCount, focusGoalWords)
                    },
                    style = styles.body2,
                    color = palette.onSurfaceVariant,
                )
                Spacer(Modifier.height(18.dp))
                AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                    AppText(
                        text = formatFocusClock(remainingFocusSeconds(focusElapsed, focusMinutes)),
                        style = styles.title2,
                        color = palette.primary,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppButton(
                            onClick = { focusRunning = !focusRunning },
                            primary = true,
                            modifier = Modifier.weight(1f),
                        ) {
                            AppText(
                                text = if (focusRunning) strings.focusPause else if (focusElapsed > 0) strings.focusResume else strings.focusStart,
                                color = palette.onPrimary,
                                maxLines = 1,
                            )
                        }
                        AppButton(
                            onClick = { focusRunning = false; focusElapsed = 0 },
                            modifier = Modifier.weight(1f),
                        ) {
                            AppText(text = strings.focusReset, color = palette.onSurface, maxLines = 1)
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                AppTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = strings.titleLabel,
                    singleLine = true,
                    textStyle = styles.headline2,
                )
                Spacer(Modifier.height(12.dp))
                AppTextFieldValue(
                    value = contentValue,
                    onValueChange = { contentValue = it },
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    label = "",
                    minLines = 10,
                    textStyle = TextStyle(fontSize = baseSize, lineHeight = baseSize * 1.55f),
                )
                Spacer(Modifier.height(12.dp))
                AppTextButton(text = strings.focusExit, onClick = { showFocusMode = false })
            }
        } else {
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
                label = strings.titleLabel,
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
                    text = strings.formatLabel,
                    style = styles.footnote1,
                    color = palette.onSurfaceVariant,
                    modifier = Modifier.widthIn(min = 34.dp),
                )
                TextNoteFormats.forEach { item ->
                    AppButton(
                        onClick = { selectFormat(item) },
                        primary = format == item,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 7.dp),
                    ) {
                        AppText(text = noteFormatLabel(item.label, strings), style = styles.footnote1)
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
                    text = strings.categoryLabel,
                    style = styles.footnote1,
                    color = palette.onSurfaceVariant,
                    modifier = Modifier.widthIn(min = 34.dp),
                )
                categories.forEach { item ->
                    AppButton(
                        onClick = { category = item },
                        primary = category == item,
                        contentPadding = PaddingValues(horizontal = 13.dp, vertical = 7.dp),
                    ) {
                        AppText(text = categoryLabel(item, strings), style = styles.footnote1)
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
                    text = strings.tagsLabel,
                    style = styles.footnote1,
                    color = palette.onSurfaceVariant,
                    modifier = Modifier.widthIn(min = 34.dp),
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
                    AppText(text = strings.addTagShort, style = styles.footnote1)
                }
            }

            val suggestedTags = remember(title, contentValue.text, tags) {
                suggestTagsForNote(
                    Note(id = noteId, title = title, content = contentValue.text, tags = tags),
                    limit = 3,
                )
            }
            if (suggestedTags.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    AppText(
                        text = strings.smartTagsTitle,
                        style = styles.footnote2,
                        color = palette.onSurfaceVariant,
                        maxLines = 1,
                    )
                    suggestedTags.forEach { suggestion ->
                        AppTextButton(
                            text = "+#$suggestion",
                            onClick = {
                                tags = (tags + suggestion).distinctBy { it.lowercase() }.take(16)
                            },
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppText(
                    text = strings.paperLabel,
                    style = styles.footnote1,
                    color = palette.onSurfaceVariant,
                    modifier = Modifier.widthIn(min = 34.dp),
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
                        text = tr(strings.charCountSuffix, charCount),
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
                        EditorTool(strings.outlineToolLabel) { showOutlineDialog = true }
                        EditorTool(strings.toolBold) { wrapSelection("**") }
                        EditorTool(strings.toolItalic) { wrapSelection("*") }
                        EditorTool(strings.toolStrike) { wrapSelection("~~") }
                        EditorTool(strings.toolBullet) { insertLinePrefix("- ") }
                        EditorTool(strings.toolTodo) { insertLinePrefix("- [ ] ") }
                        EditorTool(strings.toolQuote) { insertLinePrefix("> ") }
                        EditorTool(strings.toolCode) { wrapSelection("`") }
                        EditorTool(strings.toolCodeBlock) { wrapSelection("```\n", "\n```") }
                        EditorTool(strings.toolDivider) { appendLine("---") }
                        EditorTool(strings.toolLink) { wrapSelection("[", "](https://)") }
                        EditorTool(strings.tableToolLabel) { appendLine("| A | B |\n| --- | --- |\n| 1 | 2 |") }
                        EditorTool(strings.linkToolLabel) { wrapSelection("[[", "]]") }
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
                            AppText(strings.addTodoBtn, style = styles.footnote1)
                        }
                        EditorTool(strings.clearDoneBtn) {
                            val newText = contentValue.text.lines()
                                .filterNot { isTaskDone(it) }
                                .joinToString("\n")
                            replaceContent(newText, newText.length)
                        }
                        AppText(
                            text = if (taskTotal > 0) tr(strings.todoProgress, taskDone, taskTotal) else strings.noTodos,
                            style = styles.footnote2,
                            color = palette.onSurfaceVariant,
                        )
                    }
                }

                else -> {
                    AppText(
                        text = strings.plainModeHint,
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
                        onOpenWikiLink = onOpenWikiLink,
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
                        NoteFormat.MARKDOWN -> strings.editorLabelMarkdown
                        NoteFormat.PLAIN -> strings.editorLabelPlain
                        else -> strings.editorLabelChecklist
                    },
                    minLines = 14,
                    maxLines = 40,
                    textStyle = styles.paragraph.copy(
                        fontSize = baseSize,
                        lineHeight = baseSize * 1.6f,
                    ),
                )
            }

            val backlinks = remember(allNotes, title, noteId) {
                val t = title.trim()
                if (t.isEmpty()) emptyList()
                else allNotes.filter { other ->
                    other.id != noteId && !other.isDeleted && other.format != NoteFormat.PLAIN &&
                        extractWikiLinks(other.content).any { link -> link.equals(t, ignoreCase = true) }
                }
            }
            if (format != NoteFormat.PLAIN) {
                Spacer(Modifier.height(14.dp))
                AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                    AppText(
                        text = strings.backlinksTitle + " · " + tr(strings.backlinksCountSummary, backlinks.size),
                        style = styles.title4,
                        color = palette.onSurface,
                    )
                    Spacer(Modifier.height(6.dp))
                    if (backlinks.isEmpty()) {
                        AppText(text = strings.backlinksEmpty, style = styles.footnote2, color = palette.onSurfaceVariant)
                    } else {
                        backlinks.take(8).forEach { linked ->
                            AppTextButton(
                                text = "↗ " + linked.displayTitle,
                                onClick = {
                                    onSave(buildNote())
                                    onOpenNoteById?.invoke(linked.id)
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            AppText(
                text = notice ?: when {
                    savedAt > 0 -> tr(strings.autoSavedAt, platformFormatTime(savedAt))
                    preview -> strings.previewHint
                    else -> strings.autosaveHint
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
            title = strings.trashDialogTitle,
            summary = tr(strings.trashDialogSummary, existing?.title?.trim().takeUnless { it.isNullOrEmpty() } ?: strings.thisNote),
            onDismissRequest = { showDeleteDialog = false },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AppTextButton(
                    text = strings.cancel,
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
                    AppText(strings.moveToTrash)
                }
            }
        }

        AppDialog(
            show = showMoreDialog,
            title = strings.moreActions,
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
                        onSaveCustomTemplate(
                            CustomTemplate(
                                id = newId(),
                                title = title.trim().ifEmpty { strings.untitledNote },
                                content = content,
                                format = format,
                                category = category,
                                createdAt = currentTimeMillis(),
                            ),
                        )
                        notice = strings.templateSavedMsg
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AppIcon(AppIcons.Copy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    AppText(strings.saveAsTemplateBtn)
                }
                if (onSplitCurrentNote != null) {
                    AppButton(
                        onClick = {
                            showMoreDialog = false
                            val ok = onSplitCurrentNote(buildNote())
                            if (!ok) notice = strings.splitNoDividerMsg
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        AppIcon(AppIcons.Sort, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        AppText(strings.splitByDividerBtn)
                    }
                }
                AppButton(
                    onClick = {
                        showMoreDialog = false
                        expandedRevAt = null
                        showHistoryDialog = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AppIcon(AppIcons.Undo, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    AppText(strings.historyTitle)
                }
                AppButton(
                    onClick = {
                        showMoreDialog = false
                        showExportDialog = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AppIcon(AppIcons.Export, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    AppText(strings.exportAndShare)
                }
                AppButton(
                    onClick = {
                        showMoreDialog = false
                        actions.copyText(buildNoteDeepLink(noteId))
                        notice = strings.aiShareLinkCopied
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AppIcon(AppIcons.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    AppText(strings.aiShareLink)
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
                    AppText(strings.saveAsCopy)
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
                    AppText(strings.moveToTrash, color = palette.error)
                }
            }
        }

        AppDialog(
            show = showTagDialog,
            title = strings.addTagTitle,
            summary = strings.addTagSummary,
            onDismissRequest = { showTagDialog = false },
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                AppTextField(
                    value = tagInput,
                    onValueChange = { tagInput = it.take(16) },
                    modifier = Modifier.fillMaxWidth(),
                    label = strings.tagNameLabel,
                    singleLine = true,
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AppTextButton(
                        text = strings.cancel,
                        onClick = { showTagDialog = false },
                        modifier = Modifier.weight(1f),
                    )
                    AppButton(
                        onClick = {
                            val tag = tagInput.trim().trimStart('#').trim().take(16)
                            when {
                                tag.isEmpty() -> Unit
                                tags.size >= 8 -> notice = strings.maxTagsMsg
                                tag in tags -> notice = tr(strings.tagExistsMsg, tag)
                                else -> tags = tags + tag
                            }
                            tagInput = ""
                            showTagDialog = false
                        },
                        enabled = tagInput.trim().isNotEmpty(),
                        primary = true,
                        modifier = Modifier.weight(1f),
                    ) {
                        AppText(strings.add)
                    }
                }
            }
        }

        AppDialog(
            show = showFindDialog,
            title = strings.findReplaceTitle,
            onDismissRequest = { showFindDialog = false },
        ) {
            val text = contentValue.text
            val matches = remember(text, findQuery) { findTextMatches(text, findQuery, ignoreCase = true) }
            fun selectMatch(rawIndex: Int) {
                if (matches.isEmpty()) return
                val size = matches.size
                val i = ((rawIndex % size) + size) % size
                findIndex = i
                val m = matches[i]
                preview = false
                contentValue = TextFieldValue(text, TextRange(m.start, m.end))
            }
            Column(modifier = Modifier.fillMaxWidth()) {
                AppTextField(
                    value = findQuery,
                    onValueChange = {
                        findQuery = it
                        findIndex = 0
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = strings.findLabel,
                    singleLine = true,
                )
                Spacer(Modifier.height(8.dp))
                AppTextField(
                    value = replaceInput,
                    onValueChange = { replaceInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = strings.replaceLabel,
                    singleLine = true,
                )
                Spacer(Modifier.height(8.dp))
                AppText(
                    text = when {
                        findQuery.isEmpty() -> " "
                        matches.isEmpty() -> strings.findNoMatch
                        else -> tr(strings.findMatchCounter, findIndex.coerceAtMost(matches.size - 1) + 1, matches.size)
                    },
                    style = styles.footnote1,
                    color = if (findQuery.isNotEmpty() && matches.isEmpty()) palette.error else palette.primary,
                )
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppTextButton(
                        text = strings.findPrevBtn,
                        onClick = { selectMatch(findIndex - 1) },
                        enabled = matches.isNotEmpty(),
                        modifier = Modifier.weight(1f),
                    )
                    AppTextButton(
                        text = strings.findNextBtn,
                        onClick = { selectMatch(findIndex + 1) },
                        enabled = matches.isNotEmpty(),
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppTextButton(
                        text = strings.replaceBtn,
                        onClick = {
                            if (matches.isNotEmpty()) {
                                val safeIndex = findIndex.coerceIn(0, matches.size - 1)
                                val (newText, cursor) = replaceSingleMatch(text, findQuery, replaceInput, safeIndex, true)
                                contentValue = TextFieldValue(newText, TextRange(cursor))
                                preview = false
                                notice = tr(strings.replacedCountMsg, 1)
                            }
                        },
                        enabled = matches.isNotEmpty(),
                        modifier = Modifier.weight(1f),
                    )
                    AppButton(
                        onClick = {
                            if (matches.isNotEmpty()) {
                                val (newText, count) = replaceAllTextMatches(text, findQuery, replaceInput, true)
                                contentValue = TextFieldValue(newText, TextRange(newText.length))
                                findIndex = 0
                                preview = false
                                notice = if (count > 0) tr(strings.replacedCountMsg, count) else strings.findNoMatch
                            }
                        },
                        primary = true,
                        enabled = matches.isNotEmpty(),
                        modifier = Modifier.weight(1f),
                    ) {
                        AppText(strings.replaceAllBtn)
                    }
                }
                Spacer(Modifier.height(8.dp))
                AppTextButton(
                    text = strings.back,
                    onClick = { showFindDialog = false },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        AppDialog(
            show = showHistoryDialog,
            title = strings.historyTitle,
            summary = existing?.displayTitle,
            onDismissRequest = { showHistoryDialog = false },
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                AppButton(
                    onClick = {
                        val now = currentTimeMillis()
                        val snap = appendRevision(buildNote(), now, force = true)
                        revisions = snap.revisions
                        onSave(snap)
                        expandedRevAt = now
                        notice = strings.snapshotSavedMsg
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AppText(strings.saveSnapshotBtn)
                }
                Spacer(Modifier.height(10.dp))
                if (revisions.isEmpty()) {
                    AppText(text = strings.historyEmpty, style = styles.body2, color = palette.onSurfaceVariant)
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 340.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        revisions.asReversed().forEach { rev ->
                            val isOpen = expandedRevAt == rev.savedAt
                            AppCard(
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 16.dp,
                                onClick = { expandedRevAt = if (isOpen) null else rev.savedAt },
                                contentPadding = PaddingValues(12.dp),
                            ) {
                                AppText(
                                    text = platformFormatTime(rev.savedAt) + " · " + tr(strings.versionItemSummary, rev.content.count { ch -> !ch.isWhitespace() }),
                                    style = styles.footnote1,
                                    color = palette.primary,
                                )
                                AppText(
                                    text = if (isOpen) rev.content.ifBlank { rev.title } else (rev.title.ifBlank { rev.content }.take(60)),
                                    style = styles.body2,
                                    color = palette.onSurface,
                                    maxLines = if (isOpen) 12 else 1,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                                if (isOpen) {
                                    Spacer(Modifier.height(8.dp))
                                    AppButton(
                                        onClick = {
                                            val restored = restoreRevision(buildNote(), rev, currentTimeMillis())
                                            revisions = restored.revisions
                                            title = restored.title
                                            contentValue = TextFieldValue(restored.content, TextRange(restored.content.length))
                                            onSave(restored)
                                            showHistoryDialog = false
                                            notice = strings.historyRestoredMsg
                                        },
                                        primary = true,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        AppText(strings.historyRestoreBtn)
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                AppTextButton(
                    text = strings.back,
                    onClick = { showHistoryDialog = false },
                    modifier = Modifier.fillMaxWidth(),
                )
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

    AppDialog(
        show = showOutlineDialog,
        title = strings.outlineTitle,
        summary = strings.outlineToolLabel,
        onDismissRequest = { showOutlineDialog = false },
    ) {
        val outline = remember(content) { extractOutline(content) }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 420.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (outline.isEmpty()) {
                AppText(text = strings.outlineEmpty, style = styles.body2, color = palette.onSurfaceVariant)
            } else {
                outline.forEach { item ->
                    AppButton(
                        onClick = {
                            preview = false
                            contentValue = TextFieldValue(content, TextRange(item.charOffset))
                            showOutlineDialog = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 12.dp + 10.dp * (item.level - 1), vertical = 8.dp),
                    ) {
                        AppText(
                            text = item.title,
                            style = if (item.level <= 2) styles.title4 else styles.body2,
                            maxLines = 1,
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            AppTextButton(
                text = strings.back,
                onClick = { showOutlineDialog = false },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    AppDialog(
        show = showSnippetDialog,
        title = strings.snippetTitle,
        summary = strings.snippetSummary,
        onDismissRequest = { showSnippetDialog = false },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 420.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (snippets.isEmpty()) {
                AppText(
                    text = strings.snippetEmpty,
                    style = styles.body2,
                    color = palette.onSurfaceVariant,
                )
            }
            snippets.forEach { snippet ->
                AppButton(
                    onClick = {
                        val now = currentTimeMillis()
                        val expanded = expandSnippet(
                            body = snippet.body,
                            dateText = com.defaultnotes.app.model.formatDateKey(now),
                            timeText = com.defaultnotes.app.model.formatTimeOfDay(now),
                            noteTitle = title,
                        )
                        wrapSelection(expanded, "")
                        showSnippetDialog = false
                        notice = strings.snippetInsertedMsg
                    },
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Column(Modifier.fillMaxWidth()) {
                        AppText(text = snippet.title.ifBlank { strings.untitledNote }, style = styles.title4, maxLines = 1)
                        AppText(
                            text = snippetPreview(snippet.body),
                            style = styles.body2,
                            color = palette.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            AppTextButton(
                text = strings.snippetAddBtn,
                onClick = {
                    showSnippetDialog = false
                    onManageSnippets()
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    if (showAiDialog) {
        AiQuickDialog(
            text = content,
            title = title,
            actions = actions,
            onApply = { generated, replace ->
                showAiDialog = false
                contentValue = TextFieldValue(
                    if (replace) generated else (content + (if (content.isBlank()) "" else "\n\n") + generated),
                )
                notice = strings.aiResultApplied
            },
            onDismiss = { showAiDialog = false },
        )
    }
}

@Composable
private fun AiQuickDialog(
    text: String,
    title: String,
    actions: PlatformActions,
    onApply: (String, Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = appStrings()
    val styles = appTextStyles()
    val quickActions = listOf(
        AiAction.SUMMARIZE, AiAction.POLISH, AiAction.EXPAND,
        AiAction.SHORTEN, AiAction.CHECKLIST, AiAction.TITLE,
    )
    var selected by remember { mutableStateOf(AiAction.SUMMARIZE) }
    var output by remember { mutableStateOf("") }
    AppDialog(
        show = true,
        title = strings.aiEditorSheetTitle,
        summary = strings.aiSummary,
        onDismissRequest = onDismiss,
    ) {
        Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
            quickActions.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                    row.forEach { action ->
                        val label = when (action) {
                            AiAction.SUMMARIZE -> strings.aiSummarize
                            AiAction.POLISH -> strings.aiPolish
                            AiAction.EXPAND -> strings.aiExpand
                            AiAction.SHORTEN -> strings.aiShorten
                            AiAction.CHECKLIST -> strings.aiChecklist
                            else -> strings.aiTitleAction
                        }
                        MuiChip(
                            text = label,
                            selected = selected == action,
                            outlined = selected != action,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                selected = action
                                output = aiApplyAction(text, action, title).output
                            },
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            AppButton(
                onClick = { output = aiApplyAction(text, selected, title).output },
                primary = true,
                modifier = Modifier.fillMaxWidth(),
            ) {
                AppText(strings.aiRunBtn, style = styles.button)
            }
            if (output.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                AppText(text = strings.aiResultLabel, style = styles.title4)
                Spacer(Modifier.height(4.dp))
                AppText(text = output, style = styles.body2)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppButton(
                        onClick = { actions.copyText(output) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    ) {
                        AppText(strings.aiCopyResult, style = styles.footnote1, maxLines = 1)
                    }
                    AppButton(
                        onClick = { onApply(output, true) },
                        primary = true,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    ) {
                        AppText(strings.aiReplaceNote, style = styles.footnote1, maxLines = 1)
                    }
                    AppButton(
                        onClick = { onApply(output, false) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    ) {
                        AppText(strings.aiAppendNote, style = styles.footnote1, maxLines = 1)
                    }
                }
            }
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
