package com.defaultnotes.app.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.defaultnotes.app.data.formatRelativeTime
import com.defaultnotes.app.model.AppSettings
import com.defaultnotes.app.model.Note
import com.defaultnotes.app.model.NoteFormat
import com.defaultnotes.app.model.SortModeLabels
import com.defaultnotes.app.model.TextNoteFormats
import com.defaultnotes.app.model.officeToPlainText
import com.defaultnotes.app.model.sortNotes
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    notes: List<Note>,
    settings: AppSettings,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onOpenNote: (Note) -> Unit,
    onNewNote: () -> Unit,
    onCreateFormat: (NoteFormat) -> Unit,
    onImportOffice: (onMessage: (String) -> Unit) -> Unit,
    onOpenSettings: () -> Unit,
    onRestore: (Note) -> Unit,
    onDeletePermanently: (Note) -> Unit,
    onEmptyTrash: () -> Unit,
    onSortModeChange: (Int) -> Unit,
) {
    val palette = appColors()
    val styles = appTextStyles()
    val snackbarHostState = rememberAppSnackbarHostState()
    val scope = rememberCoroutineScope()

    var searchActive by rememberSaveable { mutableStateOf(false) }
    var queryText by rememberSaveable { mutableStateOf("") }
    val query = queryText.trim()

    var selectedTag by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingDelete by remember { mutableStateOf<Note?>(null) }
    var showClearTrashDialog by remember { mutableStateOf(false) }
    var showSortDialog by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }

    LaunchedEffect(selectedTab) {
        if (selectedTab == 2) {
            searchActive = false
            queryText = ""
        }
    }

    val activeNotes = remember(notes) { notes.filter { !it.isDeleted } }
    val trashNotes = remember(notes) { notes.filter { it.isDeleted } }
    val favoriteCount = remember(activeNotes) { activeNotes.count { it.isFavorite } }
    val allTags = remember(activeNotes) { activeNotes.flatMap { it.tags }.distinct().sorted() }

    LaunchedEffect(allTags, selectedTag) {
        if (selectedTag != null && selectedTag !in allTags) {
            selectedTag = null
        }
    }

    val sourceNotes = when (selectedTab) {
        1 -> activeNotes.filter { it.isFavorite }
        2 -> trashNotes
        else -> activeNotes
    }
    val tagFilteredNotes = if (selectedTag != null && selectedTab != 2) {
        sourceNotes.filter { selectedTag in it.tags }
    } else {
        sourceNotes
    }
    val filteredNotes = if (selectedTab != 2 && query.isNotEmpty()) {
        tagFilteredNotes.filter { note ->
            val searchable = if (note.office != null && note.format.isOffice) {
                note.content + "\n" + officeToPlainText(note.format, note.office)
            } else {
                note.content
            }
            note.displayTitle.contains(query, ignoreCase = true) ||
                searchable.contains(query, ignoreCase = true) ||
                note.category.contains(query, ignoreCase = true) ||
                note.tags.any { it.contains(query, ignoreCase = true) }
        }
    } else {
        tagFilteredNotes
    }
    val pinnedNotes = if (selectedTab == 2) {
        emptyList()
    } else {
        sortNotes(filteredNotes.filter { it.isPinned }, settings.sortMode)
    }
    val regularNotes = if (selectedTab == 2) {
        filteredNotes.sortedByDescending { it.deletedAt ?: 0L }
    } else {
        sortNotes(filteredNotes.filter { !it.isPinned }, settings.sortMode)
    }

    val pageTitle = when (selectedTab) {
        1 -> "收藏"
        2 -> "回收站"
        else -> "DefaultNotes"
    }
    val subtitle = when {
        selectedTab == 2 -> "${trashNotes.size} 篇已删除的笔记"
        query.isNotEmpty() -> "找到 ${filteredNotes.size} 篇笔记"
        selectedTag != null -> "#$selectedTag · ${filteredNotes.size} 篇笔记"
        selectedTab == 1 -> "${favoriteCount} 篇重要的笔记"
        else -> "${activeNotes.size} 篇笔记 · 支持 Word / Excel / PPT"
    }

    fun showMessage(message: String) {
        scope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    AppScaffold(
        topBar = {
            AppHomeTopBar(
                title = pageTitle,
                subtitle = subtitle,
                actions = {
                    if (selectedTab != 2) {
                        AppIconButton(
                            onClick = {
                                searchActive = !searchActive
                                if (!searchActive) queryText = ""
                            },
                        ) {
                            AppIcon(
                                imageVector = if (searchActive) AppIcons.Close else AppIcons.Search,
                                contentDescription = if (searchActive) "关闭搜索" else "搜索",
                            )
                        }
                        AppIconButton(onClick = { showSortDialog = true }) {
                            AppIcon(imageVector = AppIcons.Sort, contentDescription = "排序")
                        }
                    }
                    if (selectedTab == 2 && trashNotes.isNotEmpty()) {
                        AppIconButton(onClick = { showClearTrashDialog = true }) {
                            AppIcon(imageVector = AppIcons.Delete, contentDescription = "清空回收站")
                        }
                    }
                    AppIconButton(onClick = onOpenSettings) {
                        AppIcon(imageVector = AppIcons.Settings, contentDescription = "设置")
                    }
                },
            )
        },
        bottomBar = {
            AppNavigationBar {
                AppNavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { onTabSelected(0) },
                    icon = if (selectedTab == 0) AppIcons.NotesFill else AppIcons.Notes,
                    label = "笔记",
                )
                AppNavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { onTabSelected(1) },
                    icon = if (selectedTab == 1) AppIcons.FavoriteFill else AppIcons.Favorite,
                    label = "收藏",
                    badgeCount = favoriteCount,
                )
                AppNavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { onTabSelected(2) },
                    icon = AppIcons.Delete,
                    label = "回收站",
                    badgeCount = trashNotes.size,
                )
            }
        },
        floatingActionButton = {
            if (selectedTab != 2) {
                AppFab(onClick = { showCreateDialog = true }) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AppIcon(
                            imageVector = AppIcons.Add,
                            contentDescription = null,
                            tint = if (isMaterialUi()) palette.onPrimaryContainer else palette.onPrimary,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        AppText(
                            text = "新建",
                            style = styles.button,
                            color = if (isMaterialUi()) palette.onPrimaryContainer else palette.onPrimary,
                        )
                    }
                }
            }
        },
        snackbarHost = { AppSnackbarHost(state = snackbarHostState) },
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = paddingValues.calculateTopPadding() + 4.dp,
                bottom = paddingValues.calculateBottomPadding() + 104.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (searchActive && selectedTab != 2) {
                item(key = "search-field") {
                    AppTextField(
                        value = queryText,
                        onValueChange = { queryText = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = "搜索标题、正文、分类或标签",
                        singleLine = true,
                        leadingIcon = {
                            AppIcon(
                                imageVector = AppIcons.Search,
                                contentDescription = null,
                                tint = palette.onSurfaceVariant,
                                modifier = Modifier
                                    .padding(start = 10.dp)
                                    .size(20.dp),
                            )
                        },
                    )
                }
            }

            if (selectedTab != 2 && allTags.isNotEmpty()) {
                item(key = "tag-filter") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TagChip(
                            label = "全部",
                            selected = selectedTag == null,
                            onClick = { selectedTag = null },
                        )
                        allTags.forEach { tag ->
                            TagChip(
                                label = "#$tag",
                                selected = selectedTag == tag,
                                onClick = { selectedTag = if (selectedTag == tag) null else tag },
                            )
                        }
                    }
                }
            }

            if (filteredNotes.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        tab = selectedTab,
                        hasQuery = query.isNotEmpty(),
                        hasTagFilter = selectedTag != null && selectedTab != 2,
                        onNewNote = { showCreateDialog = true },
                        onClearSearch = {
                            queryText = ""
                            searchActive = false
                        },
                        onClearTag = { selectedTag = null },
                    )
                }
            } else {
                if (pinnedNotes.isNotEmpty()) {
                    item(key = "pinned-header") {
                        AppSectionTitle(
                            text = if (selectedTab == 1) "置顶收藏" else "置顶",
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                    items(items = pinnedNotes, key = { "pinned-${it.id}" }) { note ->
                        NoteCard(note = note, onClick = { onOpenNote(note) })
                    }
                }
                if (regularNotes.isNotEmpty()) {
                    if (pinnedNotes.isNotEmpty()) {
                        item(key = "regular-header") {
                            AppSectionTitle(
                                text = if (selectedTab == 2) "已删除" else "笔记",
                                modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                    }
                    items(items = regularNotes, key = { "${selectedTab}-${it.id}" }) { note ->
                        if (selectedTab == 2) {
                            NoteCard(
                                note = note,
                                onClick = null,
                                onRestore = {
                                    onRestore(note)
                                    showMessage("已恢复「${note.displayTitle}」")
                                },
                                onDelete = { pendingDelete = note },
                            )
                        } else {
                            NoteCard(note = note, onClick = { onOpenNote(note) })
                        }
                    }
                }
            }
        }

        AppDialog(
            show = showCreateDialog,
            title = "新建或导入",
            summary = "选择笔记格式或本地 Office 文档。",
            onDismissRequest = { showCreateDialog = false },
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
                TextNoteFormats.forEach { format ->
                    AppButton(
                        onClick = {
                            showCreateDialog = false
                            onCreateFormat(format)
                        },
                        primary = format == settings.defaultFormat,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        AppText(text = format.label + if (format.extension == "md") "（.md）" else "（.txt）")
                    }
                }
                Spacer(Modifier.height(2.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OfficeCreateCard(
                        title = "Word",
                        subtitle = ".docx 文档",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            showCreateDialog = false
                            onCreateFormat(NoteFormat.WORD)
                        },
                    )
                    OfficeCreateCard(
                        title = "Excel",
                        subtitle = ".xlsx 表格",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            showCreateDialog = false
                            onCreateFormat(NoteFormat.EXCEL)
                        },
                    )
                    OfficeCreateCard(
                        title = "PPT",
                        subtitle = ".pptx 演示",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            showCreateDialog = false
                            onCreateFormat(NoteFormat.POWERPOINT)
                        },
                    )
                }
                AppButton(
                    onClick = {
                        showCreateDialog = false
                        onImportOffice { message -> showMessage(message) }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AppIcon(AppIcons.Import, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    AppText("导入本机 Office 文件（.docx / .xlsx / .pptx）")
                }
            }
        }

        AppDialog(
            show = pendingDelete != null,
            title = "彻底删除？",
            summary = "「${pendingDelete?.displayTitle.orEmpty()}」将被永久删除，无法恢复。",
            onDismissRequest = { pendingDelete = null },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AppTextButton(
                    text = "取消",
                    onClick = { pendingDelete = null },
                    modifier = Modifier.weight(1f),
                )
                AppButton(
                    onClick = {
                        pendingDelete?.let {
                            onDeletePermanently(it)
                            showMessage("已彻底删除")
                        }
                        pendingDelete = null
                    },
                    primary = true,
                    modifier = Modifier.weight(1f),
                ) {
                    AppText("彻底删除")
                }
            }
        }

        AppDialog(
            show = showClearTrashDialog,
            title = "清空回收站？",
            summary = "回收站中的 ${trashNotes.size} 篇笔记将被彻底删除，且无法恢复。",
            onDismissRequest = { showClearTrashDialog = false },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AppTextButton(
                    text = "取消",
                    onClick = { showClearTrashDialog = false },
                    modifier = Modifier.weight(1f),
                )
                AppButton(
                    onClick = {
                        onEmptyTrash()
                        showClearTrashDialog = false
                        showMessage("回收站已清空")
                    },
                    primary = true,
                    modifier = Modifier.weight(1f),
                ) {
                    AppText("清空")
                }
            }
        }

        AppDialog(
            show = showSortDialog,
            title = "排序方式",
            summary = "置顶笔记始终显示在最前面。",
            onDismissRequest = { showSortDialog = false },
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SortModeLabels.forEachIndexed { index, label ->
                    AppButton(
                        onClick = {
                            onSortModeChange(index)
                            showSortDialog = false
                        },
                        primary = settings.sortMode == index,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        AppText(label)
                    }
                }
            }
        }
    }
}

@Composable
private fun OfficeCreateCard(title: String, subtitle: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    AppCard(
        modifier = modifier,
        onClick = onClick,
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 14.dp),
        colors = appCardColors(color = appColors().surfaceVariant),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            AppText(text = title, style = appTextStyles().title3, color = appColors().primary)
            Spacer(Modifier.height(4.dp))
            AppText(text = subtitle, style = appTextStyles().footnote2, color = appColors().onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun TagChip(label: String, selected: Boolean, onClick: () -> Unit) {
    AppButton(
        onClick = onClick,
        primary = selected,
        contentPadding = PaddingValues(horizontal = 13.dp, vertical = 6.dp),
    ) {
        AppText(text = label, style = appTextStyles().footnote1, maxLines = 1)
    }
}

@Composable
private fun NoteCard(
    note: Note,
    onClick: (() -> Unit)?,
    onRestore: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
) {
    val paper = rememberResolvedPaper(note.colorIndex)
    val styles = appTextStyles()
    val formatBadge = when {
        note.format.isOffice -> note.format.shortLabel
        note.format == NoteFormat.CHECKLIST && note.checklistTotal > 0 -> "待办 ${note.checklistDone}/${note.checklistTotal}"
        else -> note.format.shortLabel
    }
    AppCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(18.dp),
        onClick = onClick,
        colors = appCardColors(color = paper.background, contentColor = paper.content),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (note.isPinned && !note.isDeleted) {
                        AppIcon(
                            imageVector = AppIcons.Pin,
                            contentDescription = "已置顶",
                            tint = paper.accent,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    AppText(
                        text = note.displayTitle,
                        style = styles.title3,
                        color = paper.content,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(8.dp))
                AppText(
                    text = note.preview,
                    style = styles.body2,
                    color = paper.secondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                if (note.tags.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    AppText(
                        text = note.tags.take(4).joinToString("  ") { "#$it" } +
                            if (note.tags.size > 4) "  +${note.tags.size - 4}" else "",
                        style = styles.footnote2,
                        color = paper.accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (note.isFavorite && !note.isDeleted) {
                Spacer(Modifier.width(10.dp))
                AppIcon(
                    imageVector = AppIcons.FavoriteFill,
                    contentDescription = "已收藏",
                    tint = paper.accent,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(20.dp),
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(paper.accent.copy(alpha = 0.15f))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                AppText(text = note.category, style = styles.footnote2, color = paper.accent)
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(paper.accent.copy(alpha = if (note.format.isOffice) 0.22f else 0.09f))
                    .padding(horizontal = 9.dp, vertical = 4.dp),
            ) {
                AppText(
                    text = formatBadge,
                    style = styles.footnote2,
                    color = paper.accent,
                )
            }
            Spacer(Modifier.width(10.dp))
            AppText(
                text = if (note.isDeleted) {
                    "删除于 ${formatRelativeTime(note.deletedAt ?: note.updatedAt)}"
                } else {
                    "编辑于 ${formatRelativeTime(note.updatedAt)}"
                },
                style = styles.footnote2,
                color = paper.secondary,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!note.isDeleted) {
                AppIcon(
                    imageVector = AppIcons.Edit,
                    contentDescription = null,
                    tint = paper.secondary,
                    modifier = Modifier.size(15.dp),
                )
            }
        }

        if (note.isDeleted && onRestore != null && onDelete != null) {
            Spacer(Modifier.height(14.dp))
            AppDivider(color = paper.secondary.copy(alpha = 0.16f))
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AppButton(
                    onClick = onRestore,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 9.dp),
                ) {
                    AppText("恢复", style = styles.button)
                }
                AppButton(
                    onClick = onDelete,
                    danger = true,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 9.dp),
                ) {
                    AppText("彻底删除", style = styles.button)
                }
            }
        }
    }
}

@Composable
private fun EmptyState(
    tab: Int,
    hasQuery: Boolean,
    hasTagFilter: Boolean,
    onNewNote: () -> Unit,
    onClearSearch: () -> Unit,
    onClearTag: () -> Unit,
) {
    val palette = appColors()
    val styles = appTextStyles()
    val title: String
    val message: String
    val icon: androidx.compose.ui.graphics.vector.ImageVector
    when {
        hasQuery -> {
            title = "没有找到相关笔记"
            message = "换一个关键词试试，或清空搜索条件。"
            icon = AppIcons.Search
        }
        hasTagFilter -> {
            title = "该标签下暂无笔记"
            message = "试试其他标签，或清除标签筛选查看全部笔记。"
            icon = AppIcons.Tags
        }
        tab == 1 -> {
            title = "还没有收藏"
            message = "编辑笔记时点亮星标，重要的内容会出现在这里。"
            icon = AppIcons.Favorite
        }
        tab == 2 -> {
            title = "回收站是空的"
            message = "删除的笔记会暂时保存在这里，直到你手动清空。"
            icon = AppIcons.Delete
        }
        else -> {
            title = "开始记录第一件事"
            message = "灵感、待办、Word 文档、Excel 表格与 PPT 演示，都可以安静地保存在本机。"
            icon = AppIcons.NotesFill
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 88.dp, start = 20.dp, end = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(92.dp)
                .clip(CircleShape)
                .background(palette.primary.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center,
        ) {
            AppIcon(imageVector = icon, contentDescription = null, tint = palette.primary, modifier = Modifier.size(42.dp))
        }
        Spacer(Modifier.height(22.dp))
        AppText(text = title, style = styles.title2, color = palette.onBackground, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        AppText(text = message, style = styles.body2, color = palette.onSurfaceVariant, textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        when {
            hasQuery -> AppButton(onClick = onClearSearch, primary = true) { AppText("清空搜索") }
            hasTagFilter -> AppButton(onClick = onClearTag, primary = true) { AppText("清除标签筛选") }
            tab == 0 -> AppButton(onClick = onNewNote, primary = true) { AppText("新建第一篇内容") }
        }
    }
}
