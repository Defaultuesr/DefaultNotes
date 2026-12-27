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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.defaultnotes.app.data.PlatformActions
import com.defaultnotes.app.data.currentTimeMillis
import com.defaultnotes.app.i18n.AppLanguage
import com.defaultnotes.app.i18n.appStrings
import com.defaultnotes.app.i18n.categoryLabel
import com.defaultnotes.app.i18n.languageNativeLabel
import com.defaultnotes.app.i18n.noteFormatLabel
import com.defaultnotes.app.i18n.resolveAppLanguage
import com.defaultnotes.app.i18n.resolveLanguageCode
import com.defaultnotes.app.i18n.systemLanguageCode
import com.defaultnotes.app.i18n.tr
import com.defaultnotes.app.model.AppSettings
import com.defaultnotes.app.model.DEEP_LINK_SCHEME
import com.defaultnotes.app.model.FontScaleLabels
import com.defaultnotes.app.model.ImportResult
import com.defaultnotes.app.model.Note
import com.defaultnotes.app.model.NoteFormat
import com.defaultnotes.app.model.TextNoteFormats
import com.defaultnotes.app.model.allCategories
import com.defaultnotes.app.model.categoryCounts
import com.defaultnotes.app.model.addCustomCategory
import com.defaultnotes.app.model.deleteCategoryInNotes
import com.defaultnotes.app.model.deleteCustomCategory
import com.defaultnotes.app.model.deleteTagFromNotes
import com.defaultnotes.app.model.collectTagCounts
import com.defaultnotes.app.model.clampFocusGoal
import com.defaultnotes.app.model.clampFocusMinutes
import com.defaultnotes.app.model.normalizeCategoryName
import com.defaultnotes.app.model.renameCategoryInNotes
import com.defaultnotes.app.model.renameCustomCategory
import com.defaultnotes.app.model.renameTagInNotes
import kotlinx.coroutines.launch

const val APP_VERSION = "2.0.0"
const val MIUIX_VERSION = "0.9.5-rc06"

@Composable
fun SettingsScreen(
    settings: AppSettings,
    notes: List<Note>,
    actions: PlatformActions,
    onSettingsChange: (AppSettings) -> Unit,
    onEmptyTrash: () -> Unit,
    onImportText: (String, NoteFormat) -> ImportResult,
    onImportBackup: (String) -> ImportResult,
    onImportOffice: (onMessage: (String) -> Unit) -> Unit,
    onNotesChange: (List<Note>) -> Unit = {},
    customCategories: List<String> = emptyList(),
    customTemplates: List<com.defaultnotes.app.model.CustomTemplate> = emptyList(),
    snippets: List<com.defaultnotes.app.model.Snippet> = emptyList(),
    reviewCards: List<com.defaultnotes.app.model.ReviewCard> = emptyList(),
    reviewLogs: List<com.defaultnotes.app.model.ReviewLog> = emptyList(),
    onCustomCategoriesChange: (List<String>) -> Unit = {},
    onOpenStats: () -> Unit = {},
    onOpenGraph: () -> Unit = {},
    onOpenDuplicates: () -> Unit = {},
    onOpenSnippets: () -> Unit = {},
    onOpenCalendar: () -> Unit = {},
    onOpenBackup: () -> Unit = {},
    onOpenDailyJournal: () -> Unit = {},
    onOpenAi: () -> Unit = {},
    onOpenReview: () -> Unit = {},
    onOpenTimeline: () -> Unit = {},
    onOpenDigest: () -> Unit = {},
    onBack: () -> Unit,
) {
    val palette = appColors()
    val styles = appTextStyles()
    val uriHandler = LocalUriHandler.current
    val snackbarHostState = rememberAppSnackbarHostState()
    val scope = rememberCoroutineScope()
    val strings = appStrings()
    val resolvedLang = resolveAppLanguage(settings)
    var showLanguageDialog by remember { mutableStateOf(false) }
    var pinDialogMode by remember { mutableStateOf<String?>(null) }
    var showTagDialog by remember { mutableStateOf(false) }
    var renameTagTarget by remember { mutableStateOf<String?>(null) }
    var tagInput by remember { mutableStateOf("") }
    val trashCount = remember(notes) { notes.count { it.isDeleted } }
    val activeCount = notes.size - trashCount
    val favoriteCount = remember(notes) { notes.count { !it.isDeleted && it.isFavorite } }
    val officeCount = remember(notes) { notes.count { !it.isDeleted && it.format.isOffice } }
    val totalChars = remember(notes) { notes.filter { !it.isDeleted }.sumOf { it.wordCount } }
    var showClearTrashDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var categoryInput by remember { mutableStateOf("") }
    var renameCategoryTarget by remember { mutableStateOf<String?>(null) }
    var pendingDeleteCategory by remember { mutableStateOf<String?>(null) }
    val categories = remember(customCategories) { allCategories(customCategories) }
    val catCountMap = remember(notes) { categoryCounts(notes).toMap() }

    fun showMessage(message: String) {
        scope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    val navEventState = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(
        state = navEventState,
        isBackEnabled = true,
        onBackCompleted = onBack,
    )

    AppScaffold(
        topBar = {
            AppSmallTopBar(
                title = strings.settingsTitle,
                navigationIcon = {
                    AppIconButton(onClick = onBack) {
                        AppIcon(AppIcons.Back, contentDescription = strings.back)
                    }
                },
            )
        },
        snackbarHost = { AppSnackbarHost(state = snackbarHostState) },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = paddingValues.calculateTopPadding())
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Spacer(Modifier.height(10.dp))

            AppCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(22.dp),
                colors = appCardColors(color = palette.primary, contentColor = palette.onPrimary),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(palette.onPrimary.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        AppIcon(
                            imageVector = AppIcons.NotesFill,
                            contentDescription = null,
                            tint = palette.onPrimary,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        AppText(
                            text = "DefaultNotes",
                            style = styles.title2,
                            color = palette.onPrimary,
                        )
                        Spacer(Modifier.height(4.dp))
                        AppText(
                            text = strings.appTagline,
                            style = styles.body2,
                            color = palette.onPrimary.copy(alpha = 0.88f),
                        )
                    }
                    AppText(
                        text = "v$APP_VERSION",
                        style = styles.footnote1,
                        color = palette.onPrimary.copy(alpha = 0.88f),
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            AppSectionTitle(text = strings.appearanceSection)
            AppCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(18.dp),
            ) {
                AppText(
                    text = strings.uiStyleTitle,
                    style = styles.title4,
                    color = palette.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                AppText(
                    text = when (settings.uiStyle) {
                        1 -> strings.uiStyleM3Summary
                        2 -> strings.uiStyleSummary
                        else -> strings.uiStyleMiuixSummary
                    },
                    style = styles.body2,
                    color = palette.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ThemeOption(
                        label = strings.miuixStyleLabel,
                        selected = settings.uiStyle == 0,
                        onClick = { onSettingsChange(settings.copy(uiStyle = 0)) },
                        modifier = Modifier.weight(1f),
                    )
                    ThemeOption(
                        label = "Material UI",
                        selected = settings.uiStyle == 1,
                        onClick = { onSettingsChange(settings.copy(uiStyle = 1)) },
                        modifier = Modifier.weight(1f),
                    )
                    ThemeOption(
                        label = strings.uiStyleMochi,
                        selected = settings.uiStyle == 2,
                        onClick = { onSettingsChange(settings.copy(uiStyle = 2)) },
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(Modifier.height(16.dp))
                AppDivider()
                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        AppText(text = strings.languageTitle, style = styles.title4, color = palette.onSurface)
                        Spacer(Modifier.height(4.dp))
                        AppText(text = strings.languageSummary, style = styles.body2, color = palette.onSurfaceVariant)
                    }
                    Spacer(Modifier.width(12.dp))
                    AppButton(
                        onClick = { showLanguageDialog = true },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                    ) {
                        AppText(
                            text = languageNativeLabel(settings.language, resolvedLang),
                            style = styles.footnote1,
                            maxLines = 1,
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                AppDivider()
                Spacer(Modifier.height(14.dp))

                AppText(
                    text = strings.themeModeTitle,
                    style = styles.title4,
                    color = palette.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                AppText(
                    text = strings.themeModeSummary,
                    style = styles.body2,
                    color = palette.onSurfaceVariant,
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ThemeOption(
                        label = strings.themeSystem,
                        selected = settings.themeMode == 0,
                        onClick = { onSettingsChange(settings.copy(themeMode = 0)) },
                        modifier = Modifier.weight(1f),
                    )
                    ThemeOption(
                        label = strings.themeLight,
                        selected = settings.themeMode == 1,
                        onClick = { onSettingsChange(settings.copy(themeMode = 1)) },
                        modifier = Modifier.weight(1f),
                    )
                    ThemeOption(
                        label = strings.themeDark,
                        selected = settings.themeMode == 2,
                        onClick = { onSettingsChange(settings.copy(themeMode = 2)) },
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(Modifier.height(16.dp))
                AppDivider()
                Spacer(Modifier.height(14.dp))
                AppText(text = strings.accentColorTitle, style = styles.title4, color = palette.onSurface)
                Spacer(Modifier.height(4.dp))
                AppText(text = strings.accentColorSummary, style = styles.body2, color = palette.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    strings.accentNames.forEachIndexed { index, label ->
                        val swatch = accentColorAt(index)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .border(
                                        width = if (settings.accentColor == index) 3.dp else 0.dp,
                                        color = if (settings.accentColor == index) palette.onSurface else androidx.compose.ui.graphics.Color.Transparent,
                                        shape = CircleShape,
                                    )
                                    .clickable { onSettingsChange(settings.copy(accentColor = index)) },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (settings.accentColor == index) {
                                    AppIcon(
                                        imageVector = AppIcons.Check,
                                        contentDescription = null,
                                        tint = androidx.compose.ui.graphics.Color.White,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            AppText(
                                text = label,
                                style = styles.footnote2,
                                color = if (settings.accentColor == index) palette.primary else palette.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                AppDivider()
                Spacer(Modifier.height(14.dp))

                AppText(
                    text = strings.fontSizeTitle,
                    style = styles.title4,
                    color = palette.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                AppText(
                    text = strings.fontSizeSummary,
                    style = styles.body2,
                    color = palette.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    strings.fontScaleLabels.forEachIndexed { index, label ->
                        ThemeOption(
                            label = label,
                            selected = settings.fontScale == index,
                            onClick = { onSettingsChange(settings.copy(fontScale = index)) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                AppDivider()
                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        AppText(
                            text = strings.showCharCountTitle,
                            style = styles.title4,
                            color = palette.onSurface,
                        )
                        Spacer(Modifier.height(4.dp))
                        AppText(
                            text = strings.showCharCountSummary,
                            style = styles.body2,
                            color = palette.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    AppSwitch(
                        checked = settings.showCharCount,
                        onCheckedChange = { onSettingsChange(settings.copy(showCharCount = it)) },
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            AppSectionTitle(text = strings.editSection)
            AppCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(18.dp),
            ) {
                AppText(
                    text = strings.defaultFormatTitle,
                    style = styles.title4,
                    color = palette.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                AppText(
                    text = strings.defaultFormatSummary,
                    style = styles.body2,
                    color = palette.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TextNoteFormats.forEach { format ->
                        ThemeOption(
                            label = noteFormatLabel(format.label, strings),
                            selected = settings.defaultFormat == format,
                            onClick = { onSettingsChange(settings.copy(defaultFormat = format)) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            AppSectionTitle(text = strings.categoryManageTitle)
            AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, contentPadding = PaddingValues(18.dp)) {
                AppText(text = strings.categoryManageSummary, style = styles.body2, color = palette.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                categories.forEach { cat ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AppText(
                            text = categoryLabel(cat, strings),
                            style = styles.body2,
                            color = palette.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        AppText(
                            text = tr(strings.tagCountLabel, catCountMap[cat] ?: 0),
                            style = styles.footnote2,
                            color = palette.onSurfaceVariant,
                        )
                        Spacer(Modifier.width(6.dp))
                        AppTextButton(
                            text = strings.categoryRenameBtn,
                            onClick = {
                                renameCategoryTarget = cat
                                categoryInput = cat
                                showCategoryDialog = true
                            },
                        )
                        if (cat in customCategories) {
                            AppTextButton(
                                text = strings.delete,
                                onClick = { pendingDeleteCategory = cat },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                AppButton(
                    onClick = {
                        renameCategoryTarget = null
                        categoryInput = ""
                        showCategoryDialog = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AppIcon(AppIcons.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    AppText(strings.categoryAddBtn)
                }
                Spacer(Modifier.height(6.dp))
                AppText(text = strings.categoryBuiltinHint, style = styles.footnote2, color = palette.onSurfaceVariant)
            }

            Spacer(Modifier.height(14.dp))
            AppSectionTitle(text = strings.tagManageTitle)
            AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, contentPadding = PaddingValues(18.dp)) {
                AppText(text = strings.tagManageSummary, style = styles.body2, color = palette.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                AppButton(onClick = { showTagDialog = true }, modifier = Modifier.fillMaxWidth()) {
                    AppText(strings.tagManageTitle)
                }
            }

            Spacer(Modifier.height(14.dp))
            AppSectionTitle(text = strings.pinLockSection)
            AppCard(modifier = Modifier.fillMaxWidth()) {
                AppText(text = strings.pinLockTitle, style = styles.title4, color = palette.onSurface)
                Spacer(Modifier.height(4.dp))
                AppText(
                    text = if (settings.pinHash.isNotEmpty()) strings.pinLockEnabledSummary else strings.pinLockDisabledSummary,
                    style = styles.body2,
                    color = palette.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (settings.pinHash.isEmpty()) {
                        AppButton(onClick = { pinDialogMode = "set" }, primary = true) {
                            AppText(strings.pinSetBtn)
                        }
                    } else {
                        AppButton(onClick = { pinDialogMode = "change" }, primary = true) {
                            AppText(strings.pinChangeBtn)
                        }
                        AppTextButton(text = strings.pinDisableBtn, onClick = { pinDialogMode = "disable" })
                    }
                }
                Spacer(Modifier.height(12.dp))
                AppDivider()
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        AppText(text = strings.autoCleanTrashTitle, style = styles.title4, color = palette.onSurface)
                        AppText(text = strings.autoCleanTrashSummary, style = styles.body2, color = palette.onSurfaceVariant)
                    }
                    AppSwitch(
                        checked = settings.autoCleanTrash,
                        onCheckedChange = { onSettingsChange(settings.copy(autoCleanTrash = it)) },
                    )
                }
            }

            AppSectionTitle(text = strings.dataSection)
            AppCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    StatCell(value = activeCount, label = strings.navNotes, modifier = Modifier.weight(1f))
                    StatCell(value = officeCount, label = "Office", modifier = Modifier.weight(1f))
                    StatCell(value = favoriteCount, label = strings.navFavorites, modifier = Modifier.weight(1f))
                    StatCell(value = trashCount, label = strings.navTrash, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
                AppText(
                    text = tr(strings.totalCharsSummary, totalChars),
                    style = styles.footnote2,
                    color = palette.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(16.dp))
                AppDivider()
                Spacer(Modifier.height(14.dp))

                ActionRow(
                    title = strings.focusTitle,
                    subtitle = strings.focusSubtitle,
                    buttonText = tr(strings.focusWordsDone, settings.focusGoalWords, strings.focusWordsUnit),
                    onClick = {
                        val next = when {
                            settings.focusGoalWords < 300 -> 300
                            settings.focusGoalWords < 600 -> 600
                            settings.focusGoalWords < 1000 -> 1000
                            else -> 200
                        }
                        onSettingsChange(settings.copy(focusGoalWords = clampFocusGoal(next)))
                    },
                )
                Spacer(Modifier.height(14.dp))
                AppDivider()
                Spacer(Modifier.height(14.dp))
                ActionRow(
                    title = strings.focusTimerLabel,
                    subtitle = strings.focusTitle,
                    buttonText = "${settings.focusMinutes} ${strings.focusMinutesUnit}",
                    onClick = {
                        val next = when {
                            settings.focusMinutes < 25 -> 25
                            settings.focusMinutes < 45 -> 45
                            else -> 15
                        }
                        onSettingsChange(settings.copy(focusMinutes = clampFocusMinutes(next)))
                    },
                )
                Spacer(Modifier.height(14.dp))
                AppDivider()
                Spacer(Modifier.height(14.dp))
                ActionRow(
                    title = strings.graphTitle,
                    subtitle = strings.graphSummary,
                    buttonText = strings.graphOpenBtn,
                    onClick = onOpenGraph,
                )
                Spacer(Modifier.height(14.dp))
                AppDivider()
                Spacer(Modifier.height(14.dp))
                ActionRow(
                    title = strings.dupTitle,
                    subtitle = strings.dupSummary,
                    buttonText = strings.graphOpenBtn,
                    onClick = onOpenDuplicates,
                )
                Spacer(Modifier.height(14.dp))
                AppDivider()
                Spacer(Modifier.height(14.dp))
                ActionRow(
                    title = strings.snippetTitle,
                    subtitle = strings.snippetSummary,
                    buttonText = strings.snippetAddBtn,
                    onClick = onOpenSnippets,
                )
                Spacer(Modifier.height(14.dp))
                AppDivider()
                Spacer(Modifier.height(14.dp))
                ActionRow(
                    title = strings.aiTitle,
                    subtitle = strings.aiSummary,
                    buttonText = strings.aiDailyRecapOpen,
                    onClick = onOpenAi,
                )
                Spacer(Modifier.height(14.dp))
                AppDivider()
                Spacer(Modifier.height(14.dp))
                ActionRow(
                    title = strings.statsTitle,
                    subtitle = strings.statsSummary,
                    buttonText = strings.statsTitle,
                    onClick = onOpenStats,
                )
                Spacer(Modifier.height(14.dp))
                AppDivider()
                Spacer(Modifier.height(14.dp))
                ActionRow(
                    title = strings.calendarTitle,
                    subtitle = strings.calendarSummary,
                    buttonText = strings.calendarToday,
                    onClick = onOpenCalendar,
                )
                Spacer(Modifier.height(14.dp))
                AppDivider()
                Spacer(Modifier.height(14.dp))
                ActionRow(
                    title = strings.journalTitle,
                    subtitle = strings.journalSummary,
                    buttonText = strings.journalCreateBtn,
                    onClick = onOpenDailyJournal,
                )
                Spacer(Modifier.height(14.dp))
                AppDivider()
                Spacer(Modifier.height(14.dp))
                ActionRow(
                    title = strings.backupTitle,
                    subtitle = strings.backupSummary,
                    buttonText = strings.backupMergeBtn,
                    onClick = onOpenBackup,
                )
                Spacer(Modifier.height(14.dp))
                AppDivider()
                Spacer(Modifier.height(14.dp))
                ActionRow(
                    title = strings.importOfficeRowTitle,
                    subtitle = strings.importOfficeRowSubtitle,
                    buttonText = strings.chooseFileBtn,
                    primary = true,
                    onClick = { onImportOffice { message -> showMessage(message) } },
                )
                Spacer(Modifier.height(14.dp))
                AppDivider()
                Spacer(Modifier.height(14.dp))
                ActionRow(
                    title = strings.importTextRowTitle,
                    subtitle = strings.importTextRowSubtitle,
                    buttonText = strings.importBtn,
                    onClick = { showImportDialog = true },
                )
                Spacer(Modifier.height(14.dp))
                AppDivider()
                Spacer(Modifier.height(14.dp))
                ActionRow(
                    title = strings.exportBackupRowTitle,
                    subtitle = strings.exportBackupRowSubtitle,
                    buttonText = strings.exportBtn,
                    onClick = { showBackupDialog = true },
                )
                Spacer(Modifier.height(14.dp))
                AppDivider()
                Spacer(Modifier.height(14.dp))
                ActionRow(
                    title = strings.clearTrash,
                    subtitle = if (trashCount == 0) strings.clearTrashSubtitleEmpty else tr(strings.clearTrashSubtitleCount, trashCount),
                    buttonText = strings.clear,
                    danger = true,
                    enabled = trashCount > 0,
                    onClick = { showClearTrashDialog = true },
                )
            }

            Spacer(Modifier.height(18.dp))
            AppSectionTitle(text = strings.v20SectionTitle)
            AppCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(18.dp),
            ) {
                AppText(text = strings.v20SectionSummary, style = styles.body2, color = palette.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                ActionRow(
                    title = strings.cardsTitle,
                    subtitle = strings.reviewSummary,
                    buttonText = strings.v20Badge,
                    onClick = onOpenReview,
                )
                Spacer(Modifier.height(12.dp))
                AppDivider()
                Spacer(Modifier.height(12.dp))
                ActionRow(
                    title = strings.timelineTitle,
                    subtitle = strings.timelineSummary,
                    buttonText = strings.v20Badge,
                    onClick = onOpenTimeline,
                )
                Spacer(Modifier.height(12.dp))
                AppDivider()
                Spacer(Modifier.height(12.dp))
                ActionRow(
                    title = strings.digestTitle,
                    subtitle = strings.digestSummary,
                    buttonText = strings.v20Badge,
                    onClick = onOpenDigest,
                )
                Spacer(Modifier.height(12.dp))
                AppDivider()
                Spacer(Modifier.height(12.dp))
                AppText(
                    text = strings.v20UrlExamples,
                    style = styles.footnote2,
                    color = palette.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.height(18.dp))
            AppSectionTitle(text = strings.aiUrlTitle)
            AppCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(18.dp),
            ) {
                AppText(text = strings.aiUrlSummary, style = styles.body2, color = palette.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                listOf(
                    strings.aiUrlExampleNote,
                    strings.aiUrlExampleNew,
                    strings.aiUrlExampleSearch,
                    strings.aiUrlExampleAi,
                ).forEach { example ->
                    AppText(
                        text = example,
                        style = styles.footnote2,
                        color = palette.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    )
                }
                Spacer(Modifier.height(8.dp))
                AppButton(
                    onClick = {
                        actions.copyText("$DEEP_LINK_SCHEME://")
                        showMessage(strings.aiUrlCopied)
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AppIcon(AppIcons.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    AppText(strings.aiUrlCopyScheme, style = styles.button)
                }
            }

            Spacer(Modifier.height(14.dp))
            AppSectionTitle(text = strings.aboutSection)
            AppCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(18.dp),
            ) {
                InfoRow(label = strings.versionLabel, value = APP_VERSION)
                Spacer(Modifier.height(12.dp))
                AppDivider()
                Spacer(Modifier.height(12.dp))
                InfoRow(label = strings.supportedFormatsLabel, value = "MD / TXT / 待办 / DOCX / XLSX / CSV / PPTX")
                Spacer(Modifier.height(12.dp))
                AppDivider()
                Spacer(Modifier.height(12.dp))
                InfoRow(
                    label = strings.uiComponentsLabel,
                    value = when (settings.uiStyle) {
                        1 -> "Material UI (mui.org.cn / Compose 1.13.0)"
                        2 -> "Mochi 0.7.0"
                        else -> "Miuix $MIUIX_VERSION"
                    },
                )
                Spacer(Modifier.height(12.dp))
                AppDivider()
                Spacer(Modifier.height(12.dp))
                InfoRow(label = strings.dataStorageLabel, value = strings.localOnlyValue)
                Spacer(Modifier.height(14.dp))
                AppTextButton(
                    text = strings.viewMiuixBtn,
                    onClick = {
                        try {
                            uriHandler.openUri("https://compose-miuix-ui.github.io/miuix/zh_CN/components/")
                        } catch (_: Throwable) {
                            // Ignore browsers that cannot handle the link.
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(Modifier.height(20.dp))
            AppText(
                text = strings.settingsFooter,
                style = styles.footnote2,
                color = palette.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(32.dp))
        }

        AppDialog(
            show = showClearTrashDialog,
            title = strings.clearTrash,
            summary = tr(strings.clearTrashDialogSummary, trashCount),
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
                    },
                    primary = true,
                    modifier = Modifier.weight(1f),
                ) {
                    AppText(strings.clear)
                }
            }
        }

        AppDialog(
            show = showLanguageDialog,
            title = strings.languageTitle,
            summary = strings.languageDialogSummary,
            onDismissRequest = { showLanguageDialog = false },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AppLanguage.entries.forEach { lang ->
                    AppButton(
                        onClick = {
                            onSettingsChange(settings.copy(language = lang.code))
                            showLanguageDialog = false
                        },
                        primary = settings.language == lang.code,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        AppText(
                            text = if (lang == AppLanguage.SYSTEM) {
                                val sysResolved = resolveLanguageCode("system")
                                val name = AppLanguage.entries.firstOrNull { it.code == sysResolved }?.nativeName ?: "English"
                                "${strings.themeSystem} / System ($name)"
                            } else {
                                lang.nativeName + "  ·  " + lang.englishName
                            },
                            style = styles.footnote1,
                        )
                    }
                }
            }
        }

        if (showImportDialog) {
            ImportDialog(
                actions = actions,
                onDismiss = { showImportDialog = false },
                onImportText = { text, format ->
                    val result = onImportText(text, format)
                    showMessage(com.defaultnotes.app.i18n.localizedImportMessage(result, strings))
                },
                onImportBackup = { text ->
                    val result = onImportBackup(text)
                    showMessage(com.defaultnotes.app.i18n.localizedImportMessage(result, strings))
                },
                onImportOffice = {
                    onImportOffice { message -> showMessage(message) }
                },
                onMessage = { showMessage(it) },
            )
        }

        if (showBackupDialog) {
            ExportBackupDialog(
                settings = settings,
                notes = notes,
                actions = actions,
                customCategories = customCategories,
                customTemplates = customTemplates,
                snippets = snippets,
                reviewCards = reviewCards,
                reviewLogs = reviewLogs,
                onDismiss = { showBackupDialog = false },
                onMessage = { showMessage(it) },
            )
        }
    }
    AppDialog(
        show = showTagDialog,
        title = strings.tagManageTitle,
        summary = strings.tagManageSummary,
        onDismissRequest = { showTagDialog = false },
    ) {
        val tagCounts = remember(notes) { collectTagCounts(notes) }
        Column(modifier = Modifier.fillMaxWidth()) {
            if (tagCounts.isEmpty()) {
                AppText(text = strings.noTagsYet, style = styles.body2, color = palette.onSurfaceVariant)
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    tagCounts.forEach { (tag, count) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AppText(
                                text = "#" + tag + " · " + tr(strings.tagCountLabel, count),
                                style = styles.body2,
                                color = palette.onSurface,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                            )
                            AppTextButton(
                                text = strings.renameTagTitle,
                                onClick = {
                                    renameTagTarget = tag
                                    tagInput = tag
                                },
                            )
                            AppTextButton(
                                text = strings.delete,
                                onClick = {
                                    onNotesChange(deleteTagFromNotes(notes, tag, currentTimeMillis()))
                                    showMessage(strings.tagDeletedMsg)
                                },
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            AppTextButton(
                text = strings.back,
                onClick = { showTagDialog = false },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    AppDialog(
        show = renameTagTarget != null,
        title = strings.renameTagTitle,
        summary = renameTagTarget?.let { "#$it" },
        onDismissRequest = { renameTagTarget = null },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            AppTextField(
                value = tagInput,
                onValueChange = { tagInput = it.take(16) },
                modifier = Modifier.fillMaxWidth(),
                label = strings.tagNewNameLabel,
                singleLine = true,
            )
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AppTextButton(
                    text = strings.cancel,
                    onClick = { renameTagTarget = null },
                    modifier = Modifier.weight(1f),
                )
                AppButton(
                    onClick = {
                        val old = renameTagTarget
                        if (old != null) {
                            onNotesChange(renameTagInNotes(notes, old, tagInput, currentTimeMillis()))
                            showMessage(strings.tagRenamedMsg)
                        }
                        renameTagTarget = null
                    },
                    primary = true,
                    enabled = tagInput.isNotBlank(),
                    modifier = Modifier.weight(1f),
                ) {
                    AppText(strings.confirm)
                }
            }
        }
    }

    AppDialog(
        show = showCategoryDialog,
        title = if (renameCategoryTarget == null) strings.categoryAddDialogTitle else strings.categoryRenameDialogTitle,
        summary = renameCategoryTarget,
        onDismissRequest = { showCategoryDialog = false },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            AppTextField(
                value = categoryInput,
                onValueChange = { categoryInput = it.take(20) },
                modifier = Modifier.fillMaxWidth(),
                label = strings.categoryNameLabel,
                singleLine = true,
            )
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AppTextButton(
                    text = strings.cancel,
                    onClick = { showCategoryDialog = false },
                    modifier = Modifier.weight(1f),
                )
                AppButton(
                    onClick = {
                        val clean = normalizeCategoryName(categoryInput)
                        val old = renameCategoryTarget
                        if (clean.isEmpty()) {
                            showCategoryDialog = false
                        } else if (old == null) {
                            val next = addCustomCategory(customCategories, clean)
                            if (next.size == customCategories.size) {
                                showMessage(strings.categoryExistsMsg)
                            } else {
                                onCustomCategoriesChange(next)
                                showMessage(strings.categoryAddedMsg)
                            }
                            showCategoryDialog = false
                        } else {
                            onNotesChange(renameCategoryInNotes(notes, old, clean, currentTimeMillis()))
                            val nextCustom = renameCustomCategory(customCategories, old, clean)
                            if (nextCustom != customCategories) onCustomCategoriesChange(nextCustom)
                            showMessage(strings.categoryRenamedMsg)
                            showCategoryDialog = false
                        }
                    },
                    primary = true,
                    enabled = normalizeCategoryName(categoryInput).isNotEmpty(),
                    modifier = Modifier.weight(1f),
                ) {
                    AppText(strings.confirm)
                }
            }
        }
    }

    AppDialog(
        show = pendingDeleteCategory != null,
        title = strings.delete,
        summary = pendingDeleteCategory?.let { cat ->
            tr(strings.categoryDeleteDialogSummary, categoryLabel(cat, strings), catCountMap[cat] ?: 0)
        },
        onDismissRequest = { pendingDeleteCategory = null },
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AppTextButton(
                text = strings.cancel,
                onClick = { pendingDeleteCategory = null },
                modifier = Modifier.weight(1f),
            )
            AppButton(
                onClick = {
                    pendingDeleteCategory?.let { cat ->
                        onNotesChange(deleteCategoryInNotes(notes, cat, currentTimeMillis()))
                        onCustomCategoriesChange(deleteCustomCategory(customCategories, cat))
                        showMessage(strings.categoryDeletedMsg)
                    }
                    pendingDeleteCategory = null
                },
                danger = true,
                modifier = Modifier.weight(1f),
            ) {
                AppText(strings.delete)
            }
        }
    }

    PinManageDialog(
        show = pinDialogMode != null,
        mode = pinDialogMode ?: "set",
        currentHash = settings.pinHash,
        currentSalt = settings.pinSalt,
        onDismiss = { pinDialogMode = null },
        onApply = { hash, salt ->
            onSettingsChange(settings.copy(pinHash = hash, pinSalt = salt))
        },
        onMessage = { msg -> showMessage(msg) },
    )
}

@Composable
private fun ActionRow(
    title: String,
    subtitle: String,
    buttonText: String,
    primary: Boolean = false,
    danger: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val palette = appColors()
    val styles = appTextStyles()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            AppText(text = title, style = styles.title4, color = palette.onSurface)
            Spacer(Modifier.height(4.dp))
            AppText(text = subtitle, style = styles.body2, color = palette.onSurfaceVariant)
        }
        Spacer(Modifier.width(12.dp))
        AppButton(
            onClick = onClick,
            enabled = enabled,
            primary = primary,
            danger = danger,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
        ) {
            AppText(text = buttonText, style = styles.button)
        }
    }
}

@Composable
private fun ThemeOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppButton(
        onClick = onClick,
        modifier = modifier,
        primary = selected,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
    ) {
        AppText(
            text = label,
            style = appTextStyles().footnote1,
            maxLines = 1,
        )
    }
}

@Composable
private fun StatCell(
    value: Int,
    label: String,
    modifier: Modifier = Modifier,
) {
    val palette = appColors()
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AppText(
            text = value.toString(),
            style = appTextStyles().headline1,
            color = palette.primary,
            maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        AppText(
            text = label,
            style = appTextStyles().footnote2,
            color = palette.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    val palette = appColors()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppText(
            text = label,
            style = appTextStyles().main,
            color = palette.onSurface,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        AppText(
            text = value,
            style = appTextStyles().body2,
            color = palette.onSurfaceVariant,
        )
    }
}
