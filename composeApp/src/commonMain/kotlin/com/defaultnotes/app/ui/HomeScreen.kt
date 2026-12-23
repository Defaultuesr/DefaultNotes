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
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.defaultnotes.app.data.formatRelativeTime
import com.defaultnotes.app.model.AppSettings
import com.defaultnotes.app.model.Note
import com.defaultnotes.app.model.NoteFormat
import com.defaultnotes.app.model.SortModeLabels
import com.defaultnotes.app.model.sortNotes
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Badge
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.FabPosition
import top.yukonga.miuix.kmp.basic.FloatingActionButton
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.SnackbarDuration
import top.yukonga.miuix.kmp.basic.SnackbarHost
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.basic.rememberTopAppBarState
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

@Composable
fun HomeScreen(
    notes: List<Note>,
    settings: AppSettings,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onOpenNote: (Note) -> Unit,
    onNewNote: () -> Unit,
    onOpenSettings: () -> Unit,
    onRestore: (Note) -> Unit,
    onDeletePermanently: (Note) -> Unit,
    onEmptyTrash: () -> Unit,
    onSortModeChange: (Int) -> Unit,
) {
    val scheme = MiuixTheme.colorScheme
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val scrollBehavior = MiuixScrollBehavior(rememberTopAppBarState())

    var searchActive by rememberSaveable { mutableStateOf(false) }
    val searchState = rememberTextFieldState()
    val query = searchState.text.toString().trim()

    var selectedTag by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingDelete by remember { mutableStateOf<Note?>(null) }
    var showClearTrashDialog by remember { mutableStateOf(false) }
    var showSortDialog by remember { mutableStateOf(false) }

    LaunchedEffect(selectedTab) {
        if (selectedTab == 2) {
            searchActive = false
            searchState.clearText()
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
            note.displayTitle.contains(query, ignoreCase = true) ||
                note.content.contains(query, ignoreCase = true) ||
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
        else -> "记录每一个灵感"
    }

    fun showMessage(message: String) {
        scope.launch {
            snackbarHostState.showSnackbar(message = message, duration = SnackbarDuration.Short)
        }
    }

    val favoriteBadge: (@Composable () -> Unit)? = if (favoriteCount > 0) {
        { Badge { Text(if (favoriteCount > 99) "99+" else "$favoriteCount") } }
    } else {
        null
    }
    val trashBadge: (@Composable () -> Unit)? = if (trashNotes.isNotEmpty()) {
        { Badge { Text(if (trashNotes.size > 99) "99+" else "${trashNotes.size}") } }
    } else {
        null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = pageTitle,
                largeTitle = pageTitle,
                subtitle = subtitle,
                scrollBehavior = scrollBehavior,
                actions = {
                    if (selectedTab != 2) {
                        IconButton(
                            onClick = {
                                searchActive = !searchActive
                                if (!searchActive) searchState.clearText()
                            },
                        ) {
                            Icon(
                                imageVector = if (searchActive) AppIcons.Close else AppIcons.Search,
                                contentDescription = if (searchActive) "关闭搜索" else "搜索",
                            )
                        }
                        IconButton(onClick = { showSortDialog = true }) {
                            Icon(imageVector = AppIcons.Sort, contentDescription = "排序")
                        }
                    }
                    if (selectedTab == 2 && trashNotes.isNotEmpty()) {
                        IconButton(onClick = { showClearTrashDialog = true }) {
                            Icon(imageVector = AppIcons.Delete, contentDescription = "清空回收站")
                        }
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(imageVector = AppIcons.Settings, contentDescription = "设置")
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { onTabSelected(0) },
                    icon = if (selectedTab == 0) AppIcons.NotesFill else AppIcons.Notes,
                    label = "笔记",
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { onTabSelected(1) },
                    icon = if (selectedTab == 1) AppIcons.FavoriteFill else AppIcons.Favorite,
                    label = "收藏",
                    badge = favoriteBadge,
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { onTabSelected(2) },
                    icon = AppIcons.Delete,
                    label = "回收站",
                    badge = trashBadge,
                )
            }
        },
        floatingActionButton = {
            if (selectedTab != 2) {
                FloatingActionButton(
                    onClick = onNewNote,
                    shape = RoundedCornerShape(22.dp),
                    minWidth = 138.dp,
                    minHeight = 58.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = AppIcons.Add,
                            contentDescription = null,
                            tint = scheme.onPrimary,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "新建笔记",
                            style = MiuixTheme.textStyles.button,
                            color = scheme.onPrimary,
                        )
                    }
                }
            }
        },
        floatingActionButtonPosition = FabPosition.End,
        snackbarHost = { SnackbarHost(state = snackbarHostState) },
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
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
                    TextField(
                        state = searchState,
                        modifier = Modifier.fillMaxWidth(),
                        label = "搜索标题、正文、分类或标签",
                        useLabelAsPlaceholder = true,
                        lineLimits = TextFieldLineLimits.SingleLine,
                        leadingIcon = {
                            Icon(
                                imageVector = AppIcons.Search,
                                contentDescription = null,
                                tint = scheme.onSurfaceVariantSummary,
                                modifier = Modifier
                                    .padding(start = 14.dp)
                                    .size(21.dp),
                            )
                        },
                        trailingIcon = if (query.isNotEmpty()) {
                            {
                                IconButton(
                                    onClick = { searchState.clearText() },
                                    minWidth = 42.dp,
                                    minHeight = 42.dp,
                                ) {
                                    Icon(
                                        imageVector = AppIcons.Close,
                                        contentDescription = "清除搜索",
                                        modifier = Modifier.size(19.dp),
                                    )
                                }
                            }
                        } else {
                            null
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
                        FilterChip(
                            label = "全部",
                            selected = selectedTag == null,
                            onClick = { selectedTag = null },
                        )
                        allTags.forEach { tag ->
                            FilterChip(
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
                        onNewNote = onNewNote,
                        onClearSearch = {
                            searchState.clearText()
                            searchActive = false
                        },
                        onClearTag = { selectedTag = null },
                    )
                }
            } else {
                if (pinnedNotes.isNotEmpty()) {
                    item(key = "pinned-header") {
                        SmallTitle(
                            text = if (selectedTab == 1) "置顶收藏" else "置顶",
                            insideMargin = PaddingValues(start = 6.dp, top = 6.dp, bottom = 0.dp),
                        )
                    }
                    items(items = pinnedNotes, key = { "pinned-${it.id}" }) { note ->
                        NoteCard(
                            note = note,
                            onClick = { onOpenNote(note) },
                        )
                    }
                }
                if (regularNotes.isNotEmpty()) {
                    if (pinnedNotes.isNotEmpty()) {
                        item(key = "regular-header") {
                            SmallTitle(
                                text = if (selectedTab == 2) "已删除" else "笔记",
                                insideMargin = PaddingValues(start = 6.dp, top = 6.dp, bottom = 0.dp),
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
                            NoteCard(
                                note = note,
                                onClick = { onOpenNote(note) },
                            )
                        }
                    }
                }
            }
        }

        OverlayDialog(
            show = pendingDelete != null,
            title = "彻底删除？",
            summary = "「${pendingDelete?.displayTitle.orEmpty()}」将被永久删除，无法恢复。",
            onDismissRequest = { pendingDelete = null },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TextButton(
                    text = "取消",
                    onClick = { pendingDelete = null },
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = {
                        pendingDelete?.let {
                            onDeletePermanently(it)
                            showMessage("已彻底删除")
                        }
                        pendingDelete = null
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColorsPrimary(),
                ) {
                    Text("彻底删除")
                }
            }
        }

        OverlayDialog(
            show = showClearTrashDialog,
            title = "清空回收站？",
            summary = "回收站中的 ${trashNotes.size} 篇笔记将被彻底删除，且无法恢复。",
            onDismissRequest = { showClearTrashDialog = false },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TextButton(
                    text = "取消",
                    onClick = { showClearTrashDialog = false },
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = {
                        onEmptyTrash()
                        showClearTrashDialog = false
                        showMessage("回收站已清空")
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColorsPrimary(),
                ) {
                    Text("清空")
                }
            }
        }

        OverlayDialog(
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
                    Button(
                        onClick = {
                            onSortModeChange(index)
                            showSortDialog = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minHeight = 42.dp,
                        insideMargin = PaddingValues(vertical = 10.dp),
                        colors = if (settings.sortMode == index) {
                            ButtonDefaults.buttonColorsPrimary()
                        } else {
                            ButtonDefaults.buttonColors()
                        },
                    ) {
                        Text(label)
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        minHeight = 34.dp,
        cornerRadius = 17.dp,
        insideMargin = PaddingValues(horizontal = 13.dp, vertical = 6.dp),
        colors = if (selected) {
            ButtonDefaults.buttonColorsPrimary()
        } else {
            ButtonDefaults.buttonColors()
        },
    ) {
        Text(
            text = label,
            style = MiuixTheme.textStyles.footnote1,
            maxLines = 1,
        )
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
    val formatBadge = if (note.format == NoteFormat.CHECKLIST && note.checklistTotal > 0) {
        "待办 ${note.checklistDone}/${note.checklistTotal}"
    } else {
        note.format.shortLabel
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        insideMargin = PaddingValues(18.dp),
        colors = CardDefaults.defaultColors(
            color = paper.background,
            contentColor = paper.content,
        ),
        pressFeedbackType = if (onClick != null) PressFeedbackType.Sink else PressFeedbackType.None,
        onClick = onClick,
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (note.isPinned && !note.isDeleted) {
                        Icon(
                            imageVector = AppIcons.Pin,
                            contentDescription = "已置顶",
                            tint = paper.accent,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        text = note.displayTitle,
                        style = MiuixTheme.textStyles.title3,
                        color = paper.content,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = note.preview,
                    style = MiuixTheme.textStyles.body2,
                    color = paper.secondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                if (note.tags.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = note.tags.take(4).joinToString("  ") { "#$it" } +
                            if (note.tags.size > 4) "  +${note.tags.size - 4}" else "",
                        style = MiuixTheme.textStyles.footnote2,
                        color = paper.accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (note.isFavorite && !note.isDeleted) {
                Spacer(Modifier.width(10.dp))
                Icon(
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
                Text(
                    text = note.category,
                    style = MiuixTheme.textStyles.footnote2,
                    color = paper.accent,
                )
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(paper.accent.copy(alpha = 0.09f))
                    .padding(horizontal = 9.dp, vertical = 4.dp),
            ) {
                Text(
                    text = formatBadge,
                    style = MiuixTheme.textStyles.footnote2,
                    color = paper.accent,
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = if (note.isDeleted) {
                    "删除于 ${formatRelativeTime(note.deletedAt ?: note.updatedAt)}"
                } else {
                    "编辑于 ${formatRelativeTime(note.updatedAt)}"
                },
                style = MiuixTheme.textStyles.footnote2,
                color = paper.secondary,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!note.isDeleted) {
                Icon(
                    imageVector = AppIcons.Edit,
                    contentDescription = null,
                    tint = paper.secondary,
                    modifier = Modifier.size(15.dp),
                )
            }
        }

        if (note.isDeleted && onRestore != null && onDelete != null) {
            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = paper.secondary.copy(alpha = 0.16f))
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onRestore,
                    modifier = Modifier.weight(1f),
                    minHeight = 40.dp,
                    insideMargin = PaddingValues(vertical = 9.dp),
                    colors = ButtonDefaults.buttonColors(
                        color = paper.accent.copy(alpha = 0.16f),
                        contentColor = paper.accent,
                    ),
                ) {
                    Icon(
                        imageVector = AppIcons.Undo,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("恢复", style = MiuixTheme.textStyles.button)
                }
                Button(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f),
                    minHeight = 40.dp,
                    insideMargin = PaddingValues(vertical = 9.dp),
                    colors = ButtonDefaults.buttonColors(
                        color = paper.secondary.copy(alpha = 0.12f),
                        contentColor = paper.content,
                    ),
                ) {
                    Icon(
                        imageVector = AppIcons.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("彻底删除", style = MiuixTheme.textStyles.button)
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
    val scheme = MiuixTheme.colorScheme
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
            message = "灵感、待办、心情，都可以安静地写在这里。所有内容只保存在本机。"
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
                .background(scheme.primary.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = scheme.primary,
                modifier = Modifier.size(42.dp),
            )
        }
        Spacer(Modifier.height(22.dp))
        Text(
            text = title,
            style = MiuixTheme.textStyles.title2,
            color = scheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = message,
            style = MiuixTheme.textStyles.body2,
            color = scheme.onSurfaceVariantSummary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        when {
            hasQuery -> {
                Button(
                    onClick = onClearSearch,
                    colors = ButtonDefaults.buttonColorsPrimary(),
                ) {
                    Text("清空搜索")
                }
            }
            hasTagFilter -> {
                Button(
                    onClick = onClearTag,
                    colors = ButtonDefaults.buttonColorsPrimary(),
                ) {
                    Text("清除标签筛选")
                }
            }
            tab == 0 -> {
                Button(
                    onClick = onNewNote,
                    colors = ButtonDefaults.buttonColorsPrimary(),
                ) {
                    Icon(
                        imageVector = AppIcons.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("新建第一篇笔记")
                }
            }
        }
    }
}
