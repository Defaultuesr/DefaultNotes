package com.defaultnotes.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.defaultnotes.app.data.PlatformActions
import com.defaultnotes.app.i18n.appStrings
import com.defaultnotes.app.i18n.categoryLabel
import com.defaultnotes.app.i18n.paragraphStyleLabel
import com.defaultnotes.app.i18n.tr
import com.defaultnotes.app.model.PptxAccentColors
import com.defaultnotes.app.model.evaluateCellValue
import com.defaultnotes.app.model.summarizeSheetNumbers
import com.defaultnotes.app.data.currentTimeMillis
import com.defaultnotes.app.data.newId
import com.defaultnotes.app.data.platformFormatTime
import com.defaultnotes.app.model.DocBlock
import com.defaultnotes.app.model.Note
import com.defaultnotes.app.model.NoteCategories
import com.defaultnotes.app.model.NoteFormat
import com.defaultnotes.app.model.OfficeDocument
import com.defaultnotes.app.model.ParagraphStyle
import com.defaultnotes.app.model.SheetData
import com.defaultnotes.app.model.SlideData
import com.defaultnotes.app.model.defaultOfficeDocument
import com.defaultnotes.app.model.exportOffice
import com.defaultnotes.app.model.fontScaleFactor
import com.defaultnotes.app.model.normalizeOfficeDocument
import com.defaultnotes.app.model.officeFileName
import com.defaultnotes.app.model.officeToCsv
import com.defaultnotes.app.model.officeToPlainText
import com.defaultnotes.app.model.parseDelimitedTable
import kotlinx.coroutines.delay

@Composable
fun OfficeEditorScreen(
    existing: Note?,
    format: NoteFormat,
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
    val strings = appStrings()
    val noteId = rememberSaveable { existing?.id ?: newId() }
    val createdAt = rememberSaveable { existing?.createdAt ?: currentTimeMillis() }

    var title by rememberSaveable { mutableStateOf(existing?.title.orEmpty()) }
    var office by remember {
        mutableStateOf(
            normalizeOfficeDocument(format, existing?.office ?: defaultOfficeDocument(format)),
        )
    }
    var isFavorite by rememberSaveable { mutableStateOf(existing?.isFavorite ?: false) }
    var isPinned by rememberSaveable { mutableStateOf(existing?.isPinned ?: false) }
    var colorIndex by rememberSaveable { mutableIntStateOf((existing?.colorIndex ?: 1).coerceIn(0, NotePapers.lastIndex)) }
    var category by rememberSaveable { mutableStateOf(existing?.category ?: NoteCategories.first()) }
    var tags by remember { mutableStateOf(existing?.tags ?: emptyList()) }
    var touched by remember { mutableStateOf(existing != null) }
    var preview by rememberSaveable { mutableStateOf(initialPreview) }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var showMoreDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showTagDialog by remember { mutableStateOf(false) }
    var tagInput by remember { mutableStateOf("") }
    var savedAt by remember { mutableStateOf(0L) }
    var notice by remember { mutableStateOf<String?>(null) }

    val scale = fontScaleFactor(fontScale)
    val paper = rememberResolvedPaper(colorIndex)
    val titleHint = when (format) {
        NoteFormat.WORD -> strings.titleHintWord
        NoteFormat.EXCEL -> strings.titleHintExcel
        else -> strings.titleHintPpt
    }

    fun updateOffice(next: OfficeDocument) {
        touched = true
        office = normalizeOfficeDocument(format, next)
    }

    LaunchedEffect(notice) {
        if (notice != null) {
            delay(2800)
            notice = null
        }
    }

    fun buildNote(): Note {
        val plain = officeToPlainText(format, office)
        return Note(
            id = noteId,
            title = title.trim().ifEmpty { when (format) {
                NoteFormat.WORD -> strings.untitledWord
                NoteFormat.EXCEL -> strings.untitledExcel
                else -> strings.untitledPpt
            } },
            content = plain.trim(),
            createdAt = createdAt,
            updatedAt = currentTimeMillis(),
            deletedAt = null,
            isFavorite = isFavorite,
            isPinned = isPinned,
            colorIndex = colorIndex,
            category = category,
            format = format,
            tags = tags,
            office = office,
        )
    }

    fun finish() {
        if (existing != null || touched || title.isNotBlank()) {
            onSave(buildNote())
        }
        onBack()
    }

    fun shareNative() {
        val n = buildNote()
        val error = actions.shareFile(
            officeFileName(n.title, format),
            exportOffice(format, n.title, office),
            format.mimeType,
        )
        notice = error ?: strings.shareOpenedMsg
    }

    LaunchedEffect(title, office, isFavorite, isPinned, colorIndex, category, tags) {
        if (!touched && title.isBlank()) return@LaunchedEffect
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
                title = when (format) {
                    NoteFormat.WORD -> if (existing == null) "Word · ${strings.newLabel}" else "Word"
                    NoteFormat.EXCEL -> if (existing == null) "Excel · ${strings.newLabel}" else "Excel"
                    else -> if (existing == null) "PPT · ${strings.newLabel}" else "PPT"
                },
                navigationIcon = {
                    AppIconButton(onClick = { finish() }) {
                        AppIcon(AppIcons.Back, contentDescription = strings.back)
                    }
                },
                actions = {
                    AppIconButton(onClick = { preview = !preview }) {
                        AppIcon(
                            AppIcons.Preview,
                            contentDescription = if (preview) strings.backToEdit else strings.previewLayoutDesc,
                            tint = if (preview) palette.primary else palette.onSurface,
                        )
                    }
                    AppIconButton(onClick = { shareNative() }) {
                        AppIcon(AppIcons.Export, contentDescription = strings.exportNativeDesc)
                    }
                    AppIconButton(onClick = { isFavorite = !isFavorite }) {
                        AppIcon(
                            if (isFavorite) AppIcons.FavoriteFill else AppIcons.Favorite,
                            contentDescription = if (isFavorite) strings.unfavorite else strings.favorite,
                            tint = if (isFavorite) palette.primary else palette.onSurface,
                        )
                    }
                    if (existing == null) {
                        AppTextButton(text = strings.done, onClick = { finish() })
                    } else {
                        AppIconButton(onClick = { showMoreDialog = true }) {
                            AppIcon(AppIcons.More, contentDescription = strings.moreActions)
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
                onValueChange = {
                    title = it
                    touched = true
                },
                modifier = Modifier.fillMaxWidth(),
                label = titleHint,
                singleLine = true,
                textStyle = styles.headline2,
            )

            Spacer(Modifier.height(10.dp))
            MetaChipsRow(label = strings.categoryLabel) {
                NoteCategories.forEach { item ->
                    OfficeChip(label = categoryLabel(item, strings), selected = category == item, onClick = { category = item })
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AppText(text = strings.tagsLabel, style = styles.footnote1, color = palette.onSurfaceVariant, modifier = Modifier.widthIn(min = 34.dp))
                tags.forEach { tag ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(palette.primaryContainer)
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AppText(text = "#$tag", style = styles.footnote1, color = palette.onPrimaryContainer)
                        Spacer(Modifier.width(6.dp))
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
                    AppText(text = strings.tagsShort, style = styles.footnote1)
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppText(text = strings.paperLabel, style = styles.footnote1, color = palette.onSurfaceVariant, modifier = Modifier.widthIn(min = 34.dp))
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
                        text = tr(strings.charCountSuffix, officeToPlainText(format, office).count { !it.isWhitespace() }),
                        style = styles.footnote2,
                        color = palette.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            when (format) {
                NoteFormat.WORD -> WordWorkspace(
                    office = office,
                    onChange = ::updateOffice,
                    preview = preview,
                    scale = scale,
                )

                NoteFormat.EXCEL -> ExcelWorkspace(
                    office = office,
                    onChange = ::updateOffice,
                    actions = actions,
                    onNotice = { notice = it },
                    scale = scale,
                )

                else -> PowerPointWorkspace(
                    office = office,
                    onChange = ::updateOffice,
                    preview = preview,
                    scale = scale,
                )
            }

            Spacer(Modifier.height(20.dp))
            AppText(
                text = notice ?: when {
                    savedAt > 0 -> tr(strings.officeAutoSaved, platformFormatTime(savedAt))
                    else -> tr(strings.officeAutosaveHint, format.extension)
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
            summary = tr(strings.trashDialogSummary, existing?.title?.trim().takeUnless { it.isNullOrEmpty() } ?: strings.untitledNote),
            onDismissRequest = { showDeleteDialog = false },
        ) {
            DialogButtons(
                cancelText = strings.cancel,
                confirmText = strings.moveToTrash,
                onCancel = { showDeleteDialog = false },
                onConfirm = {
                    showDeleteDialog = false
                    existing?.let(onDelete)
                    onBack()
                },
            )
        }

        AppDialog(
            show = showMoreDialog,
            title = strings.moreActions,
            summary = existing?.displayTitle,
            onDismissRequest = { showMoreDialog = false },
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                AppButton(
                    onClick = {
                        showMoreDialog = false
                        showExportDialog = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { AppText(strings.exportAndShare) }
                AppButton(
                    onClick = {
                        showMoreDialog = false
                        onDuplicate(buildNote())
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { AppText(strings.saveAsCopy) }
                AppButton(
                    onClick = {
                        showMoreDialog = false
                        showDeleteDialog = true
                    },
                    danger = true,
                    modifier = Modifier.fillMaxWidth(),
                ) { AppText(strings.moveToTrash) }
            }
        }

        AppDialog(
            show = showTagDialog,
            title = strings.addTagTitle,
            summary = strings.maxTagsShortSummary,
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
                Spacer(Modifier.height(14.dp))
                DialogButtons(
                    cancelText = strings.cancel,
                    confirmText = strings.add,
                    onCancel = { showTagDialog = false },
                    onConfirm = {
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

@Composable
private fun MetaChipsRow(label: String, content: @Composable () -> Unit) {
    val palette = appColors()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AppText(text = label, style = appTextStyles().footnote1, color = palette.onSurfaceVariant, modifier = Modifier.widthIn(min = 34.dp))
        content()
    }
}

@Composable
private fun OfficeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    AppButton(
        onClick = onClick,
        primary = selected,
        contentPadding = PaddingValues(horizontal = 13.dp, vertical = 7.dp),
    ) {
        AppText(text = label, style = appTextStyles().footnote1, maxLines = 1)
    }
}

@Composable
private fun DialogButtons(
    cancelText: String,
    confirmText: String,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        AppTextButton(text = cancelText, onClick = onCancel, modifier = Modifier.weight(1f))
        AppButton(onClick = onConfirm, primary = true, modifier = Modifier.weight(1f)) {
            AppText(confirmText)
        }
    }
}

// ---------------------------------------------------------------------------
// Word workspace
// ---------------------------------------------------------------------------

@Composable
private fun WordWorkspace(
    office: OfficeDocument,
    onChange: (OfficeDocument) -> Unit,
    preview: Boolean,
    scale: Float,
) {
    val palette = appColors()
    val styles = appTextStyles()
    val strings = appStrings()
    var stylePickerFor by remember { mutableStateOf<Int?>(null) }

    AppButton(
        onClick = {
            onChange(office.copy(blocks = office.blocks + DocBlock(ParagraphStyle.NORMAL, "")))
        },
        primary = true,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(vertical = 10.dp),
    ) {
        AppText(tr(strings.addParagraphBtn, office.blocks.size))
    }
    Spacer(Modifier.height(10.dp))

    if (preview) {
        val paper = rememberResolvedPaper(0)
        AppCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 20.dp,
            contentPadding = PaddingValues(24.dp),
            colors = appCardColors(color = paper.background, contentColor = paper.content),
        ) {
            office.blocks.forEachIndexed { index, block ->
                val align = when (block.align) {
                    1 -> TextAlign.Center
                    2 -> TextAlign.Right
                    else -> TextAlign.Left
                }
                when (block.style) {
                    ParagraphStyle.HEADING1 -> AppText(
                        text = block.text.ifEmpty { strings.headingPlaceholder },
                        style = TextStyle(fontSize = (24 * scale).sp, fontWeight = FontWeight.Bold, lineHeight = (32 * scale).sp),
                        color = paper.content,
                        textAlign = align,
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 8.dp),
                    )

                    ParagraphStyle.HEADING2 -> AppText(
                        text = block.text.ifEmpty { strings.subheadingPlaceholder },
                        style = TextStyle(fontSize = (20 * scale).sp, fontWeight = FontWeight.Bold, lineHeight = (28 * scale).sp),
                        color = paper.content,
                        textAlign = align,
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 6.dp),
                    )

                    ParagraphStyle.BULLET -> AppText(
                        text = "•  ${block.text}",
                        style = TextStyle(fontSize = (16 * scale).sp, lineHeight = (26 * scale).sp),
                        color = paper.content,
                        textAlign = align,
                        modifier = Modifier.fillMaxWidth().padding(start = 10.dp, top = 3.dp, bottom = 3.dp),
                    )

                    ParagraphStyle.NUMBERED -> {
                        var number = 1
                        for (j in (index - 1) downTo 0) {
                            if (office.blocks[j].style == ParagraphStyle.NUMBERED) number++ else break
                        }
                        AppText(
                            text = "$number.  ${block.text}",
                            style = TextStyle(fontSize = (16 * scale).sp, lineHeight = (26 * scale).sp),
                            color = paper.content,
                            textAlign = align,
                            modifier = Modifier.fillMaxWidth().padding(start = 10.dp, top = 3.dp, bottom = 3.dp),
                        )
                    }

                    ParagraphStyle.NORMAL -> AppText(
                        text = block.text.ifEmpty { " " },
                        style = TextStyle(fontSize = (16 * scale).sp, lineHeight = (27 * scale).sp),
                        color = paper.content,
                        textAlign = align,
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 4.dp),
                    )
                }
            }
        }
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        office.blocks.forEachIndexed { index, block ->
            AppCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OfficeChip(
                        label = paragraphStyleLabel(block.style, strings) + " ▾",
                        selected = false,
                        onClick = { stylePickerFor = index },
                    )
                    Spacer(Modifier.weight(1f))
                    AppTextButton(
                        text = strings.moveUp,
                        enabled = index > 0,
                        onClick = {
                            val list = office.blocks.toMutableList()
                            val item = list.removeAt(index)
                            list.add(index - 1, item)
                            onChange(office.copy(blocks = list))
                        },
                    )
                    AppTextButton(
                        text = strings.delete,
                        onClick = {
                            val list = office.blocks.toMutableList().also { l -> l.removeAt(index) }
                            onChange(office.copy(blocks = list))
                        },
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OfficeChip(
                        label = strings.alignLeft,
                        selected = block.align == 0,
                        onClick = {
                            val list = office.blocks.toMutableList()
                            list[index] = block.copy(align = 0)
                            onChange(office.copy(blocks = list))
                        },
                    )
                    OfficeChip(
                        label = strings.alignCenter,
                        selected = block.align == 1,
                        onClick = {
                            val list = office.blocks.toMutableList()
                            list[index] = block.copy(align = 1)
                            onChange(office.copy(blocks = list))
                        },
                    )
                    OfficeChip(
                        label = strings.alignRight,
                        selected = block.align == 2,
                        onClick = {
                            val list = office.blocks.toMutableList()
                            list[index] = block.copy(align = 2)
                            onChange(office.copy(blocks = list))
                        },
                    )
                }
                Spacer(Modifier.height(6.dp))
                val fontSize = when (block.style) {
                    ParagraphStyle.HEADING1 -> (21 * scale).sp
                    ParagraphStyle.HEADING2 -> (18 * scale).sp
                    else -> (16 * scale).sp
                }
                val alignStyle = when (block.align) {
                    1 -> TextAlign.Center
                    2 -> TextAlign.Right
                    else -> TextAlign.Left
                }
                AppTextField(
                    value = block.text,
                    onValueChange = { text ->
                        val list = office.blocks.toMutableList()
                        list[index] = block.copy(text = text)
                        onChange(office.copy(blocks = list))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = when (block.style) {
                        ParagraphStyle.BULLET -> strings.bulletLabel
                        ParagraphStyle.NUMBERED -> strings.numberedLabel
                        else -> strings.paragraphInputLabel
                    },
                    minLines = if (block.style == ParagraphStyle.NORMAL) 2 else 1,
                    maxLines = 12,
                    textStyle = TextStyle(
                        fontSize = fontSize,
                        fontWeight = if (block.style == ParagraphStyle.HEADING1 || block.style == ParagraphStyle.HEADING2) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Normal
                        },
                        textAlign = alignStyle,
                        lineHeight = (fontSize.value * 1.45f).sp,
                    ),
                )
            }
        }
    }

    AppDialog(
        show = stylePickerFor != null,
        title = strings.paragraphStyleTitle,
        summary = tr(strings.paragraphStyleSummary, (stylePickerFor ?: 0) + 1),
        onDismissRequest = { stylePickerFor = null },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            ParagraphStyle.entries.forEach { style ->
                AppButton(
                    onClick = {
                        val idx = stylePickerFor
                        if (idx != null && idx in office.blocks.indices) {
                            val list = office.blocks.toMutableList()
                            list[idx] = list[idx].copy(style = style)
                            onChange(office.copy(blocks = list))
                        }
                        stylePickerFor = null
                    },
                    primary = office.blocks.getOrNull(stylePickerFor ?: -1)?.style == style,
                    modifier = Modifier.fillMaxWidth(),
                ) { AppText(paragraphStyleLabel(style, strings)) }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Excel workspace
// ---------------------------------------------------------------------------

@Composable
private fun ExcelWorkspace(
    office: OfficeDocument,
    onChange: (OfficeDocument) -> Unit,
    actions: PlatformActions,
    onNotice: (String) -> Unit,
    scale: Float,
) {
    val palette = appColors()
    val styles = appTextStyles()
    val strings = appStrings()
    var activeSheet by rememberSaveable { mutableIntStateOf(0) }
    val sheetIndex = activeSheet.coerceIn(0, office.sheets.lastIndex)
    val sheet = office.sheets[sheetIndex]
    var selectedRow by rememberSaveable { mutableIntStateOf(0) }
    var selectedCol by rememberSaveable { mutableIntStateOf(0) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var renameText by remember { mutableStateOf("") }

    fun replaceSheet(next: SheetData) {
        val list = office.sheets.toMutableList()
        list[sheetIndex] = next
        onChange(office.copy(sheets = list))
    }

    AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, contentPadding = PaddingValues(12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            office.sheets.forEachIndexed { index, item ->
                OfficeChip(
                    label = item.name,
                    selected = index == sheetIndex,
                    onClick = {
                        activeSheet = index
                        selectedRow = 0
                        selectedCol = 0
                    },
                )
            }
            OfficeChip(
                label = strings.addSheet,
                selected = false,
                onClick = {
                    val next = office.sheets + SheetData(
                        name = "Sheet${office.sheets.size + 1}",
                        rows = List(10) { List(6) { "" } },
                    )
                    onChange(office.copy(sheets = next))
                    activeSheet = next.lastIndex
                },
            )
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            AppTextButton(text = strings.renameSheet, onClick = {
                renameText = sheet.name
                showRenameDialog = true
            })
            AppTextButton(
                text = strings.deleteSheet,
                enabled = office.sheets.size > 1,
                onClick = {
                    val list = office.sheets.toMutableList().also { l -> l.removeAt(sheetIndex) }
                    onChange(office.copy(sheets = list))
                    activeSheet = (sheetIndex - 1).coerceAtLeast(0)
                },
            )
            AppTextButton(text = strings.addRow, onClick = {
                val width = sheet.rows.maxOfOrNull { it.size }?.coerceAtLeast(1) ?: 1
                val insertAt = (selectedRow + 1).coerceIn(0, sheet.rows.size)
                val list = sheet.rows.toMutableList()
                list.add(insertAt, MutableList(width) { "" })
                replaceSheet(sheet.copy(rows = list))
            })
            AppTextButton(text = strings.addCol, onClick = {
                val rows = sheet.rows.map { it + listOf("") }
                replaceSheet(sheet.copy(rows = rows))
            })
            AppTextButton(
                text = strings.deleteSelectedRow,
                enabled = sheet.rows.size > 1,
                onClick = {
                    val r = selectedRow.coerceIn(0, sheet.rows.lastIndex)
                    val rows = sheet.rows.filterIndexed { idx, _ -> idx != r }
                    replaceSheet(sheet.copy(rows = rows))
                    selectedRow = r.coerceAtMost(rows.lastIndex)
                },
            )
            AppTextButton(
                text = strings.deleteSelectedCol,
                enabled = (sheet.rows.maxOfOrNull { it.size } ?: 0) > 1,
                onClick = {
                    val c = selectedCol
                    val rows = sheet.rows.map { row -> row.filterIndexed { idx, _ -> idx != c } }
                    replaceSheet(sheet.copy(rows = rows))
                    selectedCol = (c - 1).coerceAtLeast(0)
                },
            )
        }

        Spacer(Modifier.height(6.dp))
        AppText(
            text = tr(strings.currentCellLabel, "${columnLabel(selectedCol)}${selectedRow + 1}"),
            style = styles.footnote2,
            color = palette.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        val selectedRaw = sheet.rows.getOrNull(selectedRow)?.getOrNull(selectedCol).orEmpty()
        AppTextField(
            value = selectedRaw,
            onValueChange = { value ->
                val rows = sheet.rows.mapIndexed { ri, row ->
                    if (ri != selectedRow) row else row.mapIndexed { ci, cell -> if (ci == selectedCol) value else cell }
                }
                replaceSheet(sheet.copy(rows = rows))
            },
            modifier = Modifier.fillMaxWidth(),
            label = strings.cellInputLabel,
            singleLine = true,
            textStyle = styles.main,
        )
        if (selectedRaw.trim().startsWith("=") && selectedRaw.trim().length > 1) {
            Spacer(Modifier.height(4.dp))
            AppText(
                text = tr(strings.formulaHint, evaluateCellValue(sheet, selectedRow, selectedCol)),
                style = styles.footnote2,
                color = palette.primary,
            )
        }
        run {
            val summary = remember(sheet) { summarizeSheetNumbers(sheet) }
            Spacer(Modifier.height(4.dp))
            AppText(
                text = tr(strings.sheetSummaryLabel, summary.sum, summary.average, summary.count, summary.max, summary.min),
                style = styles.footnote2,
                color = palette.onSurfaceVariant,
            )
            AppText(
                text = strings.newFormulaHint,
                style = styles.footnote2,
                color = palette.onSurfaceVariant.copy(alpha = 0.8f),
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OfficeChip(
                label = strings.pasteTableBtn,
                selected = false,
                onClick = {
                    val clip = actions.readClipboard()
                    if (clip.isNullOrBlank()) {
                        onNotice(strings.clipboardEmptyTable)
                    } else {
                        val table = parseDelimitedTable(clip)
                        if (table.isEmpty()) {
                            onNotice(strings.pasteTableFailed)
                        } else {
                            val rows = sheet.rows.map { it.toMutableList() }.toMutableList()
                            table.forEachIndexed { dr, rowValues ->
                                val targetRow = selectedRow + dr
                                while (rows.size <= targetRow) rows.add(mutableListOf())
                                rowValues.forEachIndexed { dc, value ->
                                    val targetCol = selectedCol + dc
                                    while (rows[targetRow].size <= targetCol) rows[targetRow].add("")
                                    rows[targetRow][targetCol] = value
                                }
                            }
                            val maxCols = rows.maxOf { it.size }.coerceAtLeast(1)
                            replaceSheet(sheet.copy(rows = rows.map { r -> List(maxCols) { r.getOrElse(it) { "" } } }))
                            onNotice(tr(strings.pasteSuccessMsg, table.size, "${columnLabel(selectedCol)}${selectedRow + 1}"))
                        }
                    }
                },
            )
            AppTextButton(text = strings.exportCsvText, onClick = {
                actions.shareText("${sheet.name} CSV", officeToCsv(office))
            })
        }

        Spacer(Modifier.height(10.dp))
        val colCount = sheet.rows.maxOfOrNull { it.size }?.coerceAtLeast(1) ?: 1
        val cellWidth = 112.dp
        val rowHeaderWidth = 38.dp
        val gridHeight = 360.dp
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(gridHeight)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, palette.outline.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                .background(palette.surface),
        ) {
            Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                Row {
                    Box(
                        modifier = Modifier.width(rowHeaderWidth).height(30.dp).background(palette.surfaceVariant),
                        contentAlignment = Alignment.Center,
                    ) { AppText(text = "#", style = styles.footnote2, color = palette.onSurfaceVariant) }
                    for (c in 0 until colCount) {
                        Box(
                            modifier = Modifier.width(cellWidth).height(30.dp)
                                .background(if (c == selectedCol) palette.primaryContainer else palette.surfaceVariant),
                            contentAlignment = Alignment.Center,
                        ) {
                            AppText(
                                text = columnLabel(c),
                                style = styles.footnote1,
                                color = if (c == selectedCol) palette.onPrimaryContainer else palette.onSurfaceVariant,
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    for (r in sheet.rows.indices) {
                        Row {
                            Box(
                                modifier = Modifier.width(rowHeaderWidth).height(42.dp)
                                    .background(if (r == selectedRow) palette.primaryContainer else palette.surfaceVariant),
                                contentAlignment = Alignment.Center,
                            ) {
                                AppText(
                                    text = (r + 1).toString(),
                                    style = styles.footnote2,
                                    color = if (r == selectedRow) palette.onPrimaryContainer else palette.onSurfaceVariant,
                                )
                            }
                            for (c in 0 until colCount) {
                                val value = sheet.rows[r].getOrElse(c) { "" }
                                val isSelected = r == selectedRow && c == selectedCol
                                val isFormula = value.trim().startsWith("=") && value.trim().length > 1
                                val shownValue = if (isFormula && !isSelected) evaluateCellValue(sheet, r, c) else value
                                Box(
                                    modifier = Modifier
                                        .width(cellWidth)
                                        .height(42.dp)
                                        .border(
                                            width = if (isSelected) 1.6.dp else 0.6.dp,
                                            color = if (isSelected) palette.primary else palette.outline.copy(alpha = 0.28f),
                                        )
                                        .background(if (isSelected) palette.primaryContainer.copy(alpha = 0.45f) else palette.surface)
                                        .clickable {
                                            selectedRow = r
                                            selectedCol = c
                                        }
                                        .padding(horizontal = 6.dp),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    BasicTextField(
                                        value = shownValue,
                                        onValueChange = { newValue ->
                                            selectedRow = r
                                            selectedCol = c
                                            val rows = sheet.rows.mapIndexed { ri, row ->
                                                if (ri != r) row else row.mapIndexed { ci, cell -> if (ci == c) newValue else cell }
                                            }
                                            replaceSheet(sheet.copy(rows = rows))
                                        },
                                        readOnly = isFormula && !isSelected,
                                        singleLine = true,
                                        textStyle = TextStyle(
                                            fontSize = (13.5 * scale).sp,
                                            color = if (isFormula) palette.primary else palette.onSurface,
                                            fontWeight = if (isFormula) FontWeight.Medium else FontWeight.Normal,
                                        ),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    AppDialog(
        show = showRenameDialog,
        title = strings.renameSheetTitle,
        summary = strings.renameSheetSummary,
        onDismissRequest = { showRenameDialog = false },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            AppTextField(
                value = renameText,
                onValueChange = { renameText = it.take(31) },
                modifier = Modifier.fillMaxWidth(),
                label = strings.sheetNameLabel,
                singleLine = true,
            )
            Spacer(Modifier.height(14.dp))
            DialogButtons(
                cancelText = strings.cancel,
                confirmText = strings.confirm,
                onCancel = { showRenameDialog = false },
                onConfirm = {
                    if (renameText.isNotBlank()) {
                        replaceSheet(sheet.copy(name = renameText.trim()))
                    }
                    showRenameDialog = false
                },
            )
        }
    }
}

private fun columnLabel(index: Int): String {
    var value = index + 1
    val builder = StringBuilder()
    while (value > 0) {
        val remainder = (value - 1) % 26
        builder.append('A' + remainder)
        value = (value - 1) / 26
    }
    return builder.reverse().toString()
}

// ---------------------------------------------------------------------------
// PowerPoint workspace
// ---------------------------------------------------------------------------

@Composable
private fun PowerPointWorkspace(
    office: OfficeDocument,
    onChange: (OfficeDocument) -> Unit,
    preview: Boolean,
    scale: Float,
) {
    val palette = appColors()
    val styles = appTextStyles()
    val strings = appStrings()
    var activeSlide by rememberSaveable { mutableIntStateOf(0) }
    val index = activeSlide.coerceIn(0, office.slides.lastIndex)
    val slide = office.slides[index]
    val slideAccent = PptxAccentColors[office.accentIndex.coerceIn(0, PptxAccentColors.lastIndex)]

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        office.slides.forEachIndexed { i, _ ->
            OfficeChip(label = tr(strings.slidePageChip, i + 1), selected = i == index, onClick = { activeSlide = i })
        }
        OfficeChip(
            label = strings.newSlideBtn,
            selected = false,
            onClick = {
                val next = office.slides + SlideData(title = tr(strings.newSlideDefaultTitle, office.slides.size + 1), body = "")
                onChange(office.copy(slides = next))
                activeSlide = next.lastIndex
            },
        )
    }

    if (!preview) {
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppText(text = strings.themeColorLabel, style = styles.footnote1, color = palette.onSurfaceVariant, modifier = Modifier.padding(end = 8.dp))
            PptxAccentColors.forEachIndexed { cIdx, cColor ->
                Box(
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(cColor)
                        .border(
                            width = if (office.accentIndex == cIdx) 2.5.dp else 0.dp,
                            color = if (office.accentIndex == cIdx) palette.onSurface else Color.Transparent,
                            shape = CircleShape,
                        )
                        .clickable { onChange(office.copy(accentIndex = cIdx)) },
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            AppText(text = strings.layoutLabel, style = styles.footnote1, color = palette.onSurfaceVariant, modifier = Modifier.padding(end = 4.dp))
            OfficeChip(label = strings.layoutStandard, selected = slide.layout == 0, onClick = {
                val list = office.slides.toMutableList()
                list[index] = slide.copy(layout = 0)
                onChange(office.copy(slides = list))
            })
            OfficeChip(label = strings.layoutCover, selected = slide.layout == 1, onClick = {
                val list = office.slides.toMutableList()
                list[index] = slide.copy(layout = 1)
                onChange(office.copy(slides = list))
            })
            OfficeChip(label = strings.layoutSection, selected = slide.layout == 2, onClick = {
                val list = office.slides.toMutableList()
                list[index] = slide.copy(layout = 2)
                onChange(office.copy(slides = list))
            })
        }
    }

    Spacer(Modifier.height(12.dp))
    SlideCanvas(
        slide = slide,
        slideNumber = index + 1,
        total = office.slides.size,
        accent = slideAccent,
        modifier = Modifier.fillMaxWidth(),
        scale = scale,
        strings = strings,
    )

    if (!preview) {
        Spacer(Modifier.height(14.dp))
        AppTextField(
            value = slide.title,
            onValueChange = { newTitle ->
                val list = office.slides.toMutableList()
                list[index] = slide.copy(title = newTitle)
                onChange(office.copy(slides = list))
            },
            modifier = Modifier.fillMaxWidth(),
            label = strings.slideTitleLabel,
            singleLine = true,
            textStyle = styles.title3,
        )
        Spacer(Modifier.height(10.dp))
        AppTextField(
            value = slide.body,
            onValueChange = { newBody ->
                val list = office.slides.toMutableList()
                list[index] = slide.copy(body = newBody)
                onChange(office.copy(slides = list))
            },
            modifier = Modifier.fillMaxWidth(),
            label = strings.slideBodyLabel,
            minLines = if (slide.layout == 2) 2 else 5,
            maxLines = 12,
            textStyle = TextStyle(fontSize = (16 * scale).sp, lineHeight = (25 * scale).sp),
        )
        Spacer(Modifier.height(10.dp))
        AppTextField(
            value = slide.notes,
            onValueChange = { newNotes ->
                val list = office.slides.toMutableList()
                list[index] = slide.copy(notes = newNotes)
                onChange(office.copy(slides = list))
            },
            modifier = Modifier.fillMaxWidth(),
            label = strings.slideNotesLabel,
            minLines = 2,
            maxLines = 5,
            textStyle = TextStyle(fontSize = (14 * scale).sp, lineHeight = (21 * scale).sp),
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OfficeChip(label = strings.duplicateSlide, selected = false, onClick = {
                val list = office.slides.toMutableList()
                list.add(index + 1, slide.copy())
                onChange(office.copy(slides = list))
                activeSlide = index + 1
            })
            OfficeChip(label = strings.moveForward, selected = false, onClick = {
                if (index > 0) {
                    val list = office.slides.toMutableList()
                    val item = list.removeAt(index)
                    list.add(index - 1, item)
                    onChange(office.copy(slides = list))
                    activeSlide = index - 1
                }
            })
            OfficeChip(label = strings.moveBackward, selected = false, onClick = {
                if (index < office.slides.lastIndex) {
                    val list = office.slides.toMutableList()
                    val item = list.removeAt(index)
                    list.add(index + 1, item)
                    onChange(office.copy(slides = list))
                    activeSlide = index + 1
                }
            })
            OfficeChip(label = strings.deleteSlide, selected = false, onClick = {
                val list = office.slides.toMutableList().also { l -> l.removeAt(index) }
                val safe = list.ifEmpty { listOf(SlideData()) }
                onChange(office.copy(slides = safe))
                activeSlide = (index - 1).coerceAtMost(safe.lastIndex).coerceAtLeast(0)
            })
        }
    }
}

@Composable
private fun SlideCanvas(
    slide: SlideData,
    slideNumber: Int,
    total: Int,
    accent: Color,
    modifier: Modifier = Modifier,
    scale: Float,
    strings: com.defaultnotes.app.i18n.AppStrings = com.defaultnotes.app.i18n.StringsZhCn,
) {
    Box(
        modifier = modifier
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(18.dp))
            .background(if (slide.layout == 1) accent.copy(alpha = 0.09f) else Color(0xFFFDFCF9))
            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(18.dp)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (slide.layout == 1) 10.dp else 7.dp)
                .background(accent),
        )
        if (slide.layout == 2) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(14.dp)
                    .align(Alignment.CenterStart)
                    .background(accent),
            )
        }

        val isCover = slide.layout == 1
        val isSection = slide.layout == 2
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 26.dp, vertical = 20.dp),
            horizontalAlignment = if (isCover) Alignment.CenterHorizontally else Alignment.Start,
        ) {
            Spacer(modifier = Modifier.weight(if (isCover || isSection) 1f else 0f))
            AppText(
                text = slide.title.ifEmpty { strings.slideTitlePlaceholder },
                style = TextStyle(
                    fontSize = (when { isCover -> 27f; isSection -> 25f; else -> 22f } * scale).sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = (33 * scale).sp,
                ),
                color = when {
                    slide.title.isEmpty() -> Color(0xFF9A9288)
                    isSection -> accent
                    else -> Color(0xFF211A14)
                },
                textAlign = if (isCover) TextAlign.Center else TextAlign.Left,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(if (isCover) 14.dp else 10.dp))
            val bodyLines = slide.body.lines().map { it.trim() }.filter { it.isNotEmpty() }
            if (isCover || isSection) {
                bodyLines.take(3).forEach { line ->
                    AppText(
                        text = line,
                        color = Color(0xFF4A423B),
                        textAlign = if (isCover) TextAlign.Center else TextAlign.Left,
                        style = TextStyle(fontSize = (15 * scale).sp, lineHeight = (22 * scale).sp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            } else {
                bodyLines.take(6).forEach { line ->
                    Row(modifier = Modifier.padding(top = 3.dp, bottom = 3.dp)) {
                        AppText(text = "•", color = accent, style = TextStyle(fontSize = (15 * scale).sp, fontWeight = FontWeight.Bold))
                        Spacer(Modifier.width(8.dp))
                        AppText(
                            text = line,
                            color = Color(0xFF4A423B),
                            style = TextStyle(fontSize = (15 * scale).sp, lineHeight = (21 * scale).sp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                if (bodyLines.isEmpty()) {
                    AppText(text = strings.slideBodyPlaceholder, color = Color(0xFFB0A79E), style = TextStyle(fontSize = (14 * scale).sp))
                }
            }
            Spacer(modifier = Modifier.weight(if (isCover || isSection) 1f else 0f))
        }
        AppText(
            text = "$slideNumber / $total",
            color = Color(0xFF8C837A),
            style = appTextStyles().footnote2,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 8.dp),
        )
    }
}
