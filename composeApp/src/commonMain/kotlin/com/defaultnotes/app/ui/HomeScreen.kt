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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.defaultnotes.app.data.currentTimeMillis
import com.defaultnotes.app.data.platformFormatTime
import com.defaultnotes.app.i18n.appStrings
import com.defaultnotes.app.i18n.categoryLabel
import com.defaultnotes.app.i18n.localizedRelativeTime
import com.defaultnotes.app.i18n.noteFormatLabel
import com.defaultnotes.app.i18n.resolveAppLanguage
import com.defaultnotes.app.i18n.tr
import com.defaultnotes.app.model.AppSettings
import com.defaultnotes.app.model.Note
import com.defaultnotes.app.model.NoteFormat
import com.defaultnotes.app.model.NoteTemplate
import com.defaultnotes.app.model.builtInTemplates
import com.defaultnotes.app.model.SortModeLabels
import com.defaultnotes.app.model.TextNoteFormats
import com.defaultnotes.app.model.officeToPlainText
import com.defaultnotes.app.model.sortNotes
import com.defaultnotes.app.model.batchAddTag
import com.defaultnotes.app.model.batchDeleteForever
import com.defaultnotes.app.model.batchMoveToTrash
import com.defaultnotes.app.model.batchRestoreNotes
import com.defaultnotes.app.model.batchSetCategory
import com.defaultnotes.app.model.batchSetFavorite
import com.defaultnotes.app.model.mergeNotesForShare
import com.defaultnotes.app.model.shouldFavoriteSelection
import com.defaultnotes.app.model.NoteCategories
import com.defaultnotes.app.model.CustomTemplate
import com.defaultnotes.app.model.allCategories
import com.defaultnotes.app.model.parseAdvancedQuery
import com.defaultnotes.app.model.isOnThisDayNote
import com.defaultnotes.app.model.reviewPool
import com.defaultnotes.app.model.searchNotesAdvanced
import com.defaultnotes.app.model.taskProgress
import com.defaultnotes.app.model.writingStreak
import com.defaultnotes.app.model.longestWritingStreak
import com.defaultnotes.app.model.hasDailyJournalToday
import com.defaultnotes.app.model.aiDailyRecap
import com.defaultnotes.app.model.filterNotesByColor
import com.defaultnotes.app.model.noteColorCounts
import com.defaultnotes.app.model.NOTE_COLOR_COUNT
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
    onCreateTemplate: (NoteTemplate) -> Unit = {},
    onImportOffice: (onMessage: (String) -> Unit) -> Unit,
    onOpenSettings: () -> Unit,
    onRestore: (Note) -> Unit,
    onDeletePermanently: (Note) -> Unit,
    onEmptyTrash: () -> Unit,
    onSortModeChange: (Int) -> Unit,
    onBatchNotesChange: (List<Note>) -> Unit = {},
    onBatchShare: (String) -> Unit = {},
    onOpenTasks: () -> Unit = {},
    onMergeSelected: (List<Note>) -> Unit = {},
    customTemplates: List<CustomTemplate> = emptyList(),
    onCreateCustomTemplate: (CustomTemplate) -> Unit = {},
    onDeleteCustomTemplate: (String) -> Unit = {},
    categories: List<String> = NoteCategories,
    onOpenStats: () -> Unit = {},
    onOpenGraph: () -> Unit = {},
    onOpenCalendar: () -> Unit = {},
    onOpenDailyJournal: () -> Unit = {},
    onOpenAi: () -> Unit = {},
    onOpenReview: () -> Unit = {},
    onOpenTimeline: () -> Unit = {},
    onOpenDigest: () -> Unit = {},
    initialQuery: String = "",
    initialSemantic: Boolean = false,
) {
    val palette = appColors()
    val styles = appTextStyles()
    val snackbarHostState = rememberAppSnackbarHostState()
    val scope = rememberCoroutineScope()
    val strings = appStrings()
    val langCode = resolveAppLanguage(settings)

    var searchActive by rememberSaveable { mutableStateOf(initialQuery.isNotEmpty()) }
    var queryText by rememberSaveable { mutableStateOf(initialQuery) }
    var semanticMode by rememberSaveable { mutableStateOf(initialSemantic) }
    val query = queryText.trim()

    LaunchedEffect(initialQuery, initialSemantic) {
        if (initialQuery.isNotEmpty()) {
            queryText = initialQuery
            searchActive = true
        }
        if (initialSemantic) semanticMode = true
    }

    var selectedTag by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedCategory by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedColor by rememberSaveable { mutableIntStateOf(-1) }
    var reviewSeed by rememberSaveable { mutableIntStateOf(0) }
    var reviewExcludeId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingDelete by remember { mutableStateOf<Note?>(null) }
    var showClearTrashDialog by remember { mutableStateOf(false) }
    var showSortDialog by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showTemplateDialog by remember { mutableStateOf(false) }
    var formatFilter by rememberSaveable { mutableIntStateOf(0) }
    var selectionMode by rememberSaveable { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<String>()) }
    var showBatchTagDialog by remember { mutableStateOf(false) }
    var batchTagInput by remember { mutableStateOf("") }
    var showBatchCategoryDialog by remember { mutableStateOf(false) }
    var showBatchDeleteConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(selectedTab) {
        selectionMode = false
        selectedIds = emptySet()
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

    LaunchedEffect(selectedCategory, categories) {
        if (selectedCategory != null && selectedCategory !in categories) {
            selectedCategory = null
        }
    }

    val parsedQuery = remember(query) { parseAdvancedQuery(query) }
    val highlightQuery = if (parsedQuery.isStructured) parsedQuery.terms.joinToString(" ") else query
    val sourceNotes = when (selectedTab) {
        1 -> activeNotes.filter { it.isFavorite }
        2 -> trashNotes
        else -> activeNotes
    }
    val formatFilteredNotes = when {
        selectedTab == 2 || formatFilter == 0 -> sourceNotes
        formatFilter == 1 -> sourceNotes.filter { !it.format.isOffice }
        formatFilter == 2 -> sourceNotes.filter { it.format == NoteFormat.WORD }
        formatFilter == 3 -> sourceNotes.filter { it.format == NoteFormat.EXCEL }
        formatFilter == 4 -> sourceNotes.filter { it.format == NoteFormat.POWERPOINT }
        else -> sourceNotes
    }
    val tagFilteredNotes = if (selectedTag != null && selectedTab != 2) {
        formatFilteredNotes.filter { selectedTag in it.tags }
    } else {
        formatFilteredNotes
    }
    val categoryFilteredNotes = if (selectedCategory != null && selectedTab != 2) {
        tagFilteredNotes.filter { it.category == selectedCategory }
    } else {
        tagFilteredNotes
    }
    val colorFilteredNotes = if (selectedColor in 0 until NOTE_COLOR_COUNT && selectedTab != 2) {
        filterNotesByColor(categoryFilteredNotes, selectedColor)
    } else {
        categoryFilteredNotes
    }
    val semanticHits = remember(colorFilteredNotes, query, semanticMode, selectedTab) {
        if (semanticMode && query.isNotEmpty() && selectedTab != 2) {
            com.defaultnotes.app.model.semanticSearch(colorFilteredNotes, query, 10)
        } else {
            emptyList()
        }
    }
    val filteredNotes = if (selectedTab != 2 && query.isNotEmpty()) {
        if (semanticMode) {
            semanticHits.map { it.note }
        } else if (parsedQuery.isStructured) {
            colorFilteredNotes.filter { note ->
                searchNotesAdvanced(listOf(note), query, strings.untitledNote).isNotEmpty()
            }
        } else {
            colorFilteredNotes.filter { note ->
                val searchable = if (note.office != null && note.format.isOffice) {
                    note.content + "\n" + officeToPlainText(note.format, note.office)
                } else {
                    note.content
                }
                note.title.ifBlank { strings.untitledNote }.contains(query, ignoreCase = true) ||
                    searchable.contains(query, ignoreCase = true) ||
                    note.category.contains(query, ignoreCase = true) ||
                    note.tags.any { it.contains(query, ignoreCase = true) }
            }
        }
    } else {
        colorFilteredNotes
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
        1 -> strings.favoritesTitle
        2 -> strings.trashTitle
        else -> "DefaultNotes"
    }
    val subtitle = when {
        selectedTab == 2 -> tr(strings.trashCountSummary, trashNotes.size)
        query.isNotEmpty() -> tr(strings.searchResultSummary, filteredNotes.size)
        selectedTag != null -> tr(strings.tagFilterSummary, selectedTag!!, filteredNotes.size)
        selectedTab == 1 -> tr(strings.favoriteCountSummary, favoriteCount)
        else -> tr(strings.homeSubtitle, activeNotes.size)
    }

    fun showMessage(message: String) {
        scope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    val visibleIds = (pinnedNotes + regularNotes).map { it.id }.toSet()
    val taskStats = remember(notes) { taskProgress(notes) }
    val reviewNow = currentTimeMillis()
    val reviewDay = reviewNow / 86_400_000L
    val reviewCandidates = remember(notes, reviewDay) { reviewPool(notes, reviewNow) }
    val reviewNote = if (reviewCandidates.isEmpty()) null else {
        val candidates = reviewCandidates.filter { it.id != reviewExcludeId }.ifEmpty { reviewCandidates }
        candidates[((reviewSeed % candidates.size) + candidates.size) % candidates.size]
    }
    fun toggleSelect(id: String) {
        selectedIds = if (id in selectedIds) selectedIds - id else selectedIds + id
    }

    AppScaffold(
        topBar = {
            AppHomeTopBar(
                title = if (selectionMode) tr(strings.selectedCountLabel, selectedIds.size) else pageTitle,
                subtitle = if (selectionMode) " " else subtitle,
                actions = {
                    if (selectionMode) {
                        AppTextButton(
                            text = strings.selectAllLabel,
                            onClick = {
                                selectedIds = if (selectedIds.containsAll(visibleIds)) emptySet() else visibleIds
                            },
                        )
                        AppIconButton(onClick = { selectionMode = false; selectedIds = emptySet() }) {
                            AppIcon(imageVector = AppIcons.Close, contentDescription = strings.cancel)
                        }
                    } else {
                    if (selectedTab != 2) {
                        AppIconButton(
                            onClick = {
                                searchActive = !searchActive
                                if (!searchActive) queryText = ""
                            },
                        ) {
                            AppIcon(
                                imageVector = if (searchActive) AppIcons.Close else AppIcons.Search,
                                contentDescription = if (searchActive) strings.closeSearch else strings.search,
                            )
                        }
                        if (!isMuiStyle()) {
                            AppIconButton(onClick = { showSortDialog = true }) {
                                AppIcon(imageVector = AppIcons.Sort, contentDescription = strings.sort)
                            }
                            AppIconButton(onClick = onOpenCalendar) {
                                AppIcon(imageVector = AppIcons.Calendar, contentDescription = strings.calendarTitle)
                            }
                            AppIconButton(onClick = onOpenGraph) {
                                AppIcon(imageVector = AppIcons.Graph, contentDescription = strings.graphTitle)
                            }
                            AppIconButton(onClick = onOpenStats) {
                                AppIcon(imageVector = AppIcons.Stats, contentDescription = strings.statsTitle)
                            }
                        }
                        AppIconButton(onClick = onOpenAi) {
                            AppIcon(imageVector = AppIcons.Ai, contentDescription = strings.aiTitle)
                        }
                    }
                    if (selectedTab == 2 && trashNotes.isNotEmpty()) {
                        AppIconButton(onClick = { showClearTrashDialog = true }) {
                            AppIcon(imageVector = AppIcons.Delete, contentDescription = strings.clearTrash)
                        }
                    }
                    if (filteredNotes.isNotEmpty()) {
                        AppIconButton(onClick = { selectionMode = true; selectedIds = emptySet() }) {
                            AppIcon(imageVector = AppIcons.Check, contentDescription = strings.selectModeLabel)
                        }
                    }
                    AppIconButton(onClick = onOpenSettings) {
                        AppIcon(imageVector = AppIcons.Settings, contentDescription = strings.settings)
                    }
                    }
                },
            )
        },
        bottomBar = {
            if (selectionMode) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.surface)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    val favTarget = !shouldFavoriteSelection(notes, selectedIds)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (selectedTab != 2) {
                            AppTextButton(
                                text = if (favTarget) strings.favorite else strings.unfavorite,
                                onClick = {
                                    onBatchNotesChange(batchSetFavorite(notes, selectedIds, favTarget, currentTimeMillis()))
                                },
                            )
                            AppTextButton(text = strings.batchTagBtn, onClick = { batchTagInput = ""; showBatchTagDialog = true })
                            AppTextButton(text = strings.batchCategoryBtn, onClick = { showBatchCategoryDialog = true })
                            AppTextButton(
                                text = strings.batchShareBtn,
                                onClick = {
                                    val selectedNotes = notes.filter { it.id in selectedIds }
                                    if (selectedNotes.isNotEmpty()) onBatchShare(mergeNotesForShare(selectedNotes, strings.untitledNote))
                                },
                            )
                            if (selectedIds.size >= 2) {
                                AppTextButton(
                                    text = strings.mergeSelectedBtn,
                                    onClick = {
                                        val selected = notes.filter { it.id in selectedIds }
                                        onMergeSelected(selected)
                                        selectedIds = emptySet()
                                    },
                                )
                            }
                            AppTextButton(
                                text = strings.moveToTrash,
                                onClick = {
                                    onBatchNotesChange(batchMoveToTrash(notes, selectedIds, currentTimeMillis()))
                                    selectedIds = emptySet()
                                },
                            )
                        } else {
                            AppTextButton(
                                text = strings.restore,
                                onClick = {
                                    onBatchNotesChange(batchRestoreNotes(notes, selectedIds, currentTimeMillis()))
                                    selectedIds = emptySet()
                                },
                            )
                            AppTextButton(
                                text = strings.deleteForever,
                                onClick = { showBatchDeleteConfirm = true },
                            )
                        }
                    }
                }
            } else {
            AppNavigationBar {
                AppNavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { onTabSelected(0) },
                    icon = if (selectedTab == 0) AppIcons.NotesFill else AppIcons.Notes,
                    label = strings.navNotes,
                )
                AppNavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { onTabSelected(1) },
                    icon = if (selectedTab == 1) AppIcons.FavoriteFill else AppIcons.Favorite,
                    label = strings.navFavorites,
                    badgeCount = favoriteCount,
                )
                AppNavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { onTabSelected(2) },
                    icon = AppIcons.Delete,
                    label = strings.navTrash,
                    badgeCount = trashNotes.size,
                )
            }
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
                            tint = if (isMaterialUi() && !isMuiStyle()) palette.onPrimaryContainer else palette.onPrimary,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        AppText(
                            text = strings.newLabel,
                            style = styles.button,
                            color = if (isMaterialUi() && !isMuiStyle()) palette.onPrimaryContainer else palette.onPrimary,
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
                    Column(modifier = Modifier.fillMaxWidth()) {
                        AppTextField(
                            value = queryText,
                            onValueChange = { queryText = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = strings.searchFieldLabel,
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
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MuiChip(
                                text = strings.searchSemanticBtn,
                                selected = semanticMode,
                                onClick = { semanticMode = true },
                            )
                            MuiChip(
                                text = strings.searchKeywordBtn,
                                selected = !semanticMode,
                                onClick = { semanticMode = false },
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        if (semanticMode) {
                            AppText(
                                text = strings.semanticHint,
                                style = styles.footnote2,
                                color = palette.onSurfaceVariant,
                                maxLines = 2,
                            )
                            if (query.isNotEmpty()) {
                                Spacer(Modifier.height(6.dp))
                                AppText(
                                    text = tr(strings.semanticResults, semanticHits.size),
                                    style = styles.footnote2,
                                    color = palette.primary,
                                )
                                semanticHits.take(3).forEach { hit ->
                                    AppCard(
                                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                        cornerRadius = 12.dp,
                                        contentPadding = PaddingValues(10.dp),
                                        onClick = { onOpenNote(hit.note) },
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            AppText(
                                                text = hit.note.displayTitle,
                                                style = styles.body2,
                                                modifier = Modifier.weight(1f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            AppText(
                                                text = tr(strings.semanticScore, hit.scorePercent),
                                                style = styles.footnote2,
                                                color = palette.primary,
                                            )
                                        }
                                        if (hit.matchedTerms.isNotEmpty()) {
                                            AppText(
                                                text = tr(strings.semanticMatched, hit.matchedTerms.joinToString("、")),
                                                style = styles.footnote2,
                                                color = palette.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                                if (semanticHits.isEmpty()) {
                                    Spacer(Modifier.height(4.dp))
                                    AppText(
                                        text = strings.semanticEmpty,
                                        style = styles.footnote2,
                                        color = palette.onSurfaceVariant,
                                    )
                                }
                            }
                        } else {
                            AppText(
                                text = strings.searchSyntaxHint,
                                style = styles.footnote2,
                                color = palette.onSurfaceVariant,
                                maxLines = 2,
                            )
                        }
                    }
                }
            }

            if (selectedTab != 2 && !selectionMode) {
                item(key = "daily-journal-entry") {
                    val journalNow = currentTimeMillis()
                    val streak = remember(notes, journalNow / 86_400_000L) { writingStreak(notes, journalNow) }
                    val hasToday = remember(notes, journalNow / 86_400_000L) { hasDailyJournalToday(notes, journalNow) }
                    AppCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onOpenCalendar,
                        cornerRadius = 20.dp,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        colors = appCardColors(color = palette.primary.copy(alpha = 0.10f)),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(palette.primary.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                AppIcon(
                                    imageVector = AppIcons.Journal,
                                    contentDescription = null,
                                    tint = palette.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                AppText(
                                    text = strings.journalTitle,
                                    style = styles.title4,
                                    color = palette.onSurface,
                                    maxLines = 1,
                                )
                                Spacer(Modifier.height(2.dp))
                                AppText(
                                    text = tr(strings.journalStreak, streak),
                                    style = styles.footnote2,
                                    color = palette.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            AppButton(
                                onClick = onOpenDailyJournal,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                            ) {
                                AppText(
                                    if (hasToday) strings.journalOpenBtn else strings.journalCreateBtn,
                                    style = styles.footnote1,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            if (selectedTab != 2 && !selectionMode) {
                item(key = "v20-knowledge-entries") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val entries = listOf(
                            Triple(strings.homeReviewEntry, AppIcons.Stats, onOpenReview),
                            Triple(strings.homeTimelineEntry, AppIcons.Calendar, onOpenTimeline),
                            Triple(strings.homeDigestEntry, AppIcons.Ai, onOpenDigest),
                        )
                        entries.forEach { (label, icon, action) ->
                            AppCard(
                                modifier = Modifier.weight(1f),
                                onClick = action,
                                cornerRadius = 16.dp,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                                colors = appCardColors(color = palette.primary.copy(alpha = 0.07f)),
                            ) {
                                AppIcon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = palette.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.height(6.dp))
                                AppText(text = label, style = styles.footnote1, maxLines = 1)
                                AppText(text = strings.v20Badge, style = styles.footnote2, color = palette.primary)
                            }
                        }
                    }
                }
            }

            if (selectedTab != 2 && !selectionMode) {
                item(key = "ai-daily-recap") {
                    val aiNow = currentTimeMillis()
                    val recap = remember(notes, aiNow / 86_400_000L) { aiDailyRecap(notes, aiNow) }
                    AppCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onOpenAi,
                        cornerRadius = 20.dp,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        colors = appCardColors(color = palette.secondary.copy(alpha = 0.08f)),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(palette.secondary.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                AppIcon(
                                    imageVector = AppIcons.Ai,
                                    contentDescription = null,
                                    tint = palette.secondary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AppText(
                                        text = strings.aiDailyRecapTitle,
                                        style = styles.title4,
                                        color = palette.onSurface,
                                        maxLines = 1,
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    AppText(
                                        text = strings.aiDailyRecapHint,
                                        style = styles.footnote2,
                                        color = palette.secondary,
                                        maxLines = 1,
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                AppText(
                                    text = recap.suggestion,
                                    style = styles.footnote2,
                                    color = palette.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            AppButton(
                                onClick = onOpenAi,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
                            ) {
                                AppText(strings.aiDailyRecapOpen, style = styles.footnote1, maxLines = 1)
                            }
                        }
                    }
                }
                item(key = "task-center-entry") {
                    AppCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onOpenTasks,
                        cornerRadius = 20.dp,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        colors = appCardColors(color = palette.surfaceVariant.copy(alpha = 0.55f)),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(palette.primary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                AppIcon(
                                    imageVector = AppIcons.Tasks,
                                    contentDescription = null,
                                    tint = palette.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                AppText(
                                    text = strings.tasksCenterTitle,
                                    style = styles.title4,
                                    color = palette.onSurface,
                                    maxLines = 1,
                                )
                                Spacer(Modifier.height(2.dp))
                                AppText(
                                    text = tr(strings.tasksProgressSummary, taskStats.first, taskStats.second, taskStats.third),
                                    style = styles.footnote2,
                                    color = palette.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            AppIcon(
                                imageVector = AppIcons.Back,
                                contentDescription = null,
                                tint = palette.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            if (selectedTab != 2 && !selectionMode && reviewNote != null) {
                item(key = "daily-review") {
                    AppCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 20.dp,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        colors = appCardColors(color = palette.surfaceVariant.copy(alpha = 0.35f)),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(palette.primary.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                AppIcon(
                                    imageVector = AppIcons.Stats,
                                    contentDescription = null,
                                    tint = palette.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                AppText(
                                    text = strings.reviewTitle,
                                    style = styles.title4,
                                    color = palette.onSurface,
                                    maxLines = 1,
                                )
                                Spacer(Modifier.height(2.dp))
                                AppText(
                                    text = localizedTitle(reviewNote, strings),
                                    style = styles.footnote2,
                                    color = palette.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                AppText(
                                    text = if (isOnThisDayNote(reviewNote, reviewNow)) strings.reviewOnThisDay else strings.reviewRandomPick,
                                    style = styles.footnote2,
                                    color = palette.primary,
                                    maxLines = 1,
                                )
                            }
                            AppTextButton(
                                text = strings.reviewShuffleBtn,
                                onClick = {
                                    reviewExcludeId = reviewNote.id
                                    reviewSeed += 1
                                },
                            )
                            Spacer(Modifier.width(4.dp))
                            AppButton(
                                onClick = { onOpenNote(reviewNote) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                            ) {
                                AppText(strings.reviewOpenBtn, style = styles.footnote1)
                            }
                        }
                    }
                }
            }

            if (selectedTab != 2) {
                item(key = "format-filter") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val formatOptions = listOf(strings.all, strings.filterText, "Word", "Excel", "PPT")
                        formatOptions.forEachIndexed { index, label ->
                            TagChip(
                                label = label,
                                selected = formatFilter == index,
                                onClick = { formatFilter = index },
                            )
                        }
                    }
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
                            label = strings.all,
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

            if (selectedTab != 2 && categories.size > 1) {
                item(key = "category-filter") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TagChip(
                            label = strings.all,
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                        )
                        categories.forEach { cat ->
                            TagChip(
                                label = categoryLabel(cat, strings),
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            )
                        }
                    }
                }
            }

            if (selectedTab != 2) {
                item(key = "color-filter") {
                    val colorCounts = remember(activeNotes) { noteColorCounts(activeNotes) }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TagChip(
                            label = strings.all,
                            selected = selectedColor == -1,
                            onClick = { selectedColor = -1 },
                        )
                        strings.colorNames.forEachIndexed { index, name ->
                            val color = NotePapers[index.coerceIn(0, NotePapers.lastIndex)].accentLight
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (selectedColor == index) palette.primary.copy(alpha = 0.16f)
                                        else palette.surfaceVariant.copy(alpha = 0.5f),
                                    )
                                    .clickable { selectedColor = if (selectedColor == index) -1 else index }
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(color),
                                )
                                Spacer(Modifier.width(6.dp))
                                AppText(
                                    text = name,
                                    style = styles.footnote2,
                                    color = if (selectedColor == index) palette.primary else palette.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            if (filteredNotes.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        tab = selectedTab,
                        hasQuery = query.isNotEmpty(),
                        hasTagFilter = (selectedTag != null && selectedTab != 2) ||
                            (selectedCategory != null && selectedTab != 2) ||
                            (selectedColor >= 0 && selectedTab != 2) ||
                            (formatFilter != 0 && selectedTab != 2),
                        onNewNote = { showCreateDialog = true },
                        onClearSearch = {
                            queryText = ""
                            searchActive = false
                        },
                        onClearTag = {
                            selectedTag = null
                            selectedCategory = null
                            selectedColor = -1
                            formatFilter = 0
                        },
                    )
                }
            } else {
                if (pinnedNotes.isNotEmpty()) {
                    item(key = "pinned-header") {
                        AppSectionTitle(
                            text = if (selectedTab == 1) strings.pinnedFavorites else strings.pinned,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                    items(items = pinnedNotes, key = { "pinned-${it.id}" }) { note ->
                        NoteCard(
                            note = note,
                            onClick = { if (selectionMode) toggleSelect(note.id) else onOpenNote(note) },
                            highlightQuery = highlightQuery,
                            strings = strings,
                            selectionMode = selectionMode,
                            selected = note.id in selectedIds,
                        )
                    }
                }
                if (regularNotes.isNotEmpty()) {
                    if (pinnedNotes.isNotEmpty()) {
                        item(key = "regular-header") {
                            AppSectionTitle(
                                text = if (selectedTab == 2) strings.deletedSection else strings.notesSection,
                                modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                    }
                    items(items = regularNotes, key = { "${selectedTab}-${it.id}" }) { note ->
                        if (selectedTab == 2) {
                            NoteCard(
                                note = note,
                                onClick = if (selectionMode) ({ toggleSelect(note.id) }) else null,
                                onRestore = if (selectionMode) null else ({
                                    onRestore(note)
                                    showMessage(tr(strings.restoredMessage, localizedTitle(note, strings)))
                                }),
                                onDelete = if (selectionMode) null else ({ pendingDelete = note }),
                                highlightQuery = "",
                                strings = strings,
                                selectionMode = selectionMode,
                                selected = note.id in selectedIds,
                            )
                        } else {
                            NoteCard(
                            note = note,
                            onClick = { if (selectionMode) toggleSelect(note.id) else onOpenNote(note) },
                            highlightQuery = highlightQuery,
                            strings = strings,
                            selectionMode = selectionMode,
                            selected = note.id in selectedIds,
                        )
                        }
                    }
                }
            }
        }

        AppDialog(
            show = showCreateDialog,
            title = strings.createDialogTitle,
            summary = strings.createDialogSummary,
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
                        AppText(text = noteFormatLabel(format.label, strings) + if (format.extension == "md") "（.md）" else "（.txt）")
                    }
                }
                Spacer(Modifier.height(2.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OfficeCreateCard(
                        title = "Word",
                        subtitle = ".docx",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            showCreateDialog = false
                            onCreateFormat(NoteFormat.WORD)
                        },
                    )
                    OfficeCreateCard(
                        title = "Excel",
                        subtitle = ".xlsx",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            showCreateDialog = false
                            onCreateFormat(NoteFormat.EXCEL)
                        },
                    )
                    OfficeCreateCard(
                        title = "PPT",
                        subtitle = ".pptx",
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
                        showTemplateDialog = true
                    },
                    primary = true,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AppText(strings.fromTemplateBtn)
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
                    AppText(strings.importLocalOfficeBtn, style = styles.footnote1)
                }
            }
        }

        AppDialog(
            show = showTemplateDialog,
            title = strings.templatesTitle,
            summary = strings.templatesSummary,
            onDismissRequest = { showTemplateDialog = false },
        ) {
            val templates = remember(langCode) { builtInTemplates(langCode) }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(440.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (customTemplates.isNotEmpty()) {
                    AppText(
                        text = strings.customTemplatesTitle,
                        style = styles.title4,
                        color = palette.onSurface,
                    )
                    customTemplates.asReversed().forEach { tpl ->
                        AppCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                showTemplateDialog = false
                                onCreateCustomTemplate(tpl)
                            },
                            cornerRadius = 16.dp,
                            contentPadding = PaddingValues(12.dp),
                            colors = appCardColors(color = palette.surfaceVariant),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    AppText(
                                        text = tpl.title.ifBlank { strings.untitledNote },
                                        style = styles.title4,
                                        color = palette.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    AppText(
                                        text = tpl.content.lineSequence().firstOrNull { it.isNotBlank() }.orEmpty().take(40),
                                        style = styles.footnote2,
                                        color = palette.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                AppTextButton(
                                    text = strings.delete,
                                    onClick = { onDeleteCustomTemplate(tpl.id) },
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }
                templates.forEach { template ->
                    AppCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            showTemplateDialog = false
                            onCreateTemplate(template)
                        },
                        cornerRadius = 16.dp,
                        contentPadding = PaddingValues(12.dp),
                        colors = appCardColors(color = palette.surfaceVariant),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                AppText(text = template.title, style = styles.title4, color = palette.onSurface)
                                Spacer(Modifier.height(2.dp))
                                AppText(text = template.subtitle, style = styles.footnote2, color = palette.onSurfaceVariant)
                            }
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(palette.primary.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                AppText(text = template.format.shortLabel, style = styles.footnote2, color = palette.primary)
                            }
                        }
                    }
                }
            }
        }

        AppDialog(
            show = pendingDelete != null,
            title = strings.deleteForeverDialogTitle,
            summary = tr(strings.deleteForeverDialogSummary, pendingDelete?.let { localizedTitle(it, strings) }.orEmpty()),
            onDismissRequest = { pendingDelete = null },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AppTextButton(
                    text = strings.cancel,
                    onClick = { pendingDelete = null },
                    modifier = Modifier.weight(1f),
                )
                AppButton(
                    onClick = {
                        pendingDelete?.let {
                            onDeletePermanently(it)
                            showMessage(strings.deletedForeverMessage)
                        }
                        pendingDelete = null
                    },
                    primary = true,
                    modifier = Modifier.weight(1f),
                ) {
                    AppText(strings.deleteForever)
                }
            }
        }

        AppDialog(
            show = showClearTrashDialog,
            title = strings.clearTrash,
            summary = tr(strings.clearTrashDialogSummary, trashNotes.size),
            onDismissRequest = { showClearTrashDialog = false },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AppTextButton(
                    text = strings.cancel,
                    onClick = { showClearTrashDialog = false },
                    modifier = Modifier.weight(1f),
                )
                AppButton(
                    onClick = {
                        onEmptyTrash()
                        showClearTrashDialog = false
                        showMessage(strings.trashClearedMessage)
                    },
                    primary = true,
                    modifier = Modifier.weight(1f),
                ) {
                    AppText(strings.clear)
                }
            }
        }

        AppDialog(
            show = showSortDialog,
            title = strings.sortDialogTitle,
            summary = strings.sortDialogSummary,
            onDismissRequest = { showSortDialog = false },
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                strings.sortLabels.forEachIndexed { index, label ->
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
    AppDialog(
        show = showBatchTagDialog,
        title = strings.batchTagTitle,
        onDismissRequest = { showBatchTagDialog = false },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            AppTextField(
                value = batchTagInput,
                onValueChange = { batchTagInput = it.take(16) },
                modifier = Modifier.fillMaxWidth(),
                label = strings.tagNameLabel,
                singleLine = true,
            )
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AppTextButton(text = strings.cancel, onClick = { showBatchTagDialog = false }, modifier = Modifier.weight(1f))
                AppButton(
                    onClick = {
                        onBatchNotesChange(batchAddTag(notes, selectedIds, batchTagInput, currentTimeMillis()))
                        showBatchTagDialog = false
                        showMessage(tr(strings.batchUpdatedMsg, selectedIds.size))
                    },
                    primary = true,
                    enabled = batchTagInput.isNotBlank(),
                    modifier = Modifier.weight(1f),
                ) { AppText(strings.add) }
            }
        }
    }

    AppDialog(
        show = showBatchCategoryDialog,
        title = strings.chooseCategoryTitle,
        onDismissRequest = { showBatchCategoryDialog = false },
    ) {
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            categories.forEach { cat ->
                AppButton(
                    onClick = {
                        onBatchNotesChange(batchSetCategory(notes, selectedIds, cat, currentTimeMillis()))
                        showBatchCategoryDialog = false
                        showMessage(tr(strings.batchUpdatedMsg, selectedIds.size))
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { AppText(categoryLabel(cat, strings)) }
            }
        }
    }

    AppDialog(
        show = showBatchDeleteConfirm,
        title = strings.deleteForever,
        summary = tr(strings.selectedCountLabel, selectedIds.size),
        onDismissRequest = { showBatchDeleteConfirm = false },
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppTextButton(text = strings.cancel, onClick = { showBatchDeleteConfirm = false }, modifier = Modifier.weight(1f))
            AppButton(
                onClick = {
                    onBatchNotesChange(batchDeleteForever(notes, selectedIds))
                    selectedIds = emptySet()
                    showBatchDeleteConfirm = false
                },
                danger = true,
                modifier = Modifier.weight(1f),
            ) { AppText(strings.deleteForever) }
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
    highlightQuery: String = "",
    strings: com.defaultnotes.app.i18n.AppStrings,
    selectionMode: Boolean = false,
    selected: Boolean = false,
) {
    val paper = rememberResolvedPaper(note.colorIndex)
    val styles = appTextStyles()
    val formatBadge = when {
        note.format.isOffice -> note.format.shortLabel
        note.format == NoteFormat.CHECKLIST && note.checklistTotal > 0 -> tr(strings.checklistBadge, note.checklistDone, note.checklistTotal)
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
            if (selectionMode) {
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp, end = 12.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (selected) paper.accent else androidx.compose.ui.graphics.Color.Transparent)
                        .border(2.dp, if (selected) paper.accent else paper.secondary.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        AppIcon(imageVector = AppIcons.Check, contentDescription = null, tint = paper.background, modifier = Modifier.size(14.dp))
                    }
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (note.isPinned && !note.isDeleted) {
                        AppIcon(
                            imageVector = AppIcons.Pin,
                            contentDescription = strings.pinnedDesc,
                            tint = paper.accent,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    AppText(
                        text = highlightedText(localizedTitle(note, strings), highlightQuery, paper.accent),
                        style = styles.title3,
                        color = paper.content,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(8.dp))
                AppText(
                    text = highlightedText(localizedPreview(note, strings), highlightQuery, paper.accent),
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
                    contentDescription = strings.favoriteDesc,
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
                AppText(text = categoryLabel(note.category, strings), style = styles.footnote2, color = paper.accent)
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
                text = {
                    val ts = note.deletedAt ?: note.updatedAt
                    val rel = localizedRelativeTime(currentTimeMillis() - ts, platformFormatTime(ts), strings)
                    if (note.isDeleted) tr(strings.deletedAtPrefix, rel) else tr(strings.updatedAtPrefix, rel)
                }(),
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
                    AppText(strings.restore, style = styles.button)
                }
                AppButton(
                    onClick = onDelete,
                    danger = true,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 9.dp),
                ) {
                    AppText(strings.deleteForever, style = styles.button)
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
    val strings = appStrings()
    val title: String
    val message: String
    val icon: androidx.compose.ui.graphics.vector.ImageVector
    when {
        hasQuery -> {
            title = strings.emptyNoResultsTitle
            message = strings.emptyNoResultsMsg
            icon = AppIcons.Search
        }
        hasTagFilter -> {
            title = strings.emptyTagTitle
            message = strings.emptyTagMsg
            icon = AppIcons.Tags
        }
        tab == 1 -> {
            title = strings.emptyFavTitle
            message = strings.emptyFavMsg
            icon = AppIcons.Favorite
        }
        tab == 2 -> {
            title = strings.emptyTrashTitle
            message = strings.emptyTrashMsg
            icon = AppIcons.Delete
        }
        else -> {
            title = strings.emptyDefaultTitle
            message = strings.emptyDefaultMsg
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
            hasQuery -> AppButton(onClick = onClearSearch, primary = true) { AppText(strings.clearSearchBtn) }
            hasTagFilter -> AppButton(onClick = onClearTag, primary = true) { AppText(strings.clearTagFilterBtn) }
            tab == 0 -> AppButton(onClick = onNewNote, primary = true) { AppText(strings.newFirstItemBtn) }
        }
    }
}


private fun localizedTitle(note: Note, strings: com.defaultnotes.app.i18n.AppStrings): String =
    note.title.trim().ifEmpty { strings.untitledNote }

private fun localizedPreview(note: Note, strings: com.defaultnotes.app.i18n.AppStrings): String {
    val raw = note.preview
    return if (raw == "暂无正文，点击继续书写" || raw == "空白文档，点击开始编辑") strings.emptyPreview else raw
}

private fun highlightedText(text: String, query: String, accent: androidx.compose.ui.graphics.Color): AnnotatedString {
    if (query.isBlank() || text.isEmpty()) return AnnotatedString(text)
    return buildAnnotatedString {
        append(text)
        var start = 0
        while (start <= text.length - query.length) {
            val idx = text.indexOf(query, startIndex = start, ignoreCase = true)
            if (idx < 0) break
            addStyle(
                SpanStyle(
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    background = accent.copy(alpha = 0.18f),
                ),
                idx,
                idx + query.length,
            )
            start = idx + query.length
        }
    }
}
