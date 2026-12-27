package com.defaultnotes.app.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.intl.Locale

enum class AppLanguage(val code: String, val nativeName: String, val englishName: String) {
    SYSTEM("system", "跟随系统", "System default"),
    SIMPLIFIED_CHINESE("zh-CN", "简体中文", "Simplified Chinese"),
    TRADITIONAL_CHINESE("zh-TW", "繁體中文", "Traditional Chinese"),
    ENGLISH("en", "English", "English"),
    JAPANESE("ja", "日本語", "Japanese"),
    KOREAN("ko", "한국어", "Korean"),
    SPANISH("es", "Español", "Spanish"),
}

fun systemLanguageCode(): String {
    val locale = Locale.current
    val lang = locale.language.lowercase()
    val region = locale.region.uppercase()
    return when (lang) {
        "zh" -> if (region in listOf("TW", "HK", "MO")) "zh-TW" else "zh-CN"
        "ja" -> "ja"
        "ko" -> "ko"
        "es" -> "es"
        "en" -> "en"
        else -> "en"
    }
}

val LocalAppStrings = staticCompositionLocalOf<AppStrings> { StringsEn }

@Composable
fun appStrings(): AppStrings = LocalAppStrings.current

data class AppStringsA(
    val navNotes: String,
    val navFavorites: String,
    val navTrash: String,
    val all: String,
    val search: String,
    val closeSearch: String,
    val sort: String,
    val clearTrash: String,
    val settings: String,
    val back: String,
    val cancel: String,
    val confirm: String,
    val delete: String,
    val clear: String,
    val add: String,
    val done: String,
    val copy: String,
    val share: String,
    val restore: String,
    val deleteForever: String,
    val moveToTrash: String,
    val moreActions: String,
    val saveAsCopy: String,
    val exportAndShare: String,
    val preview: String,
    val backToEdit: String,
    val favorite: String,
    val unfavorite: String,
    val pin: String,
    val unpin: String,
    val untitledNote: String,
    val emptyPreview: String,
    val favoritesTitle: String,
    val trashTitle: String,
    val newLabel: String,
    val trashCountSummary: String,
    val searchResultSummary: String,
    val tagFilterSummary: String,
    val favoriteCountSummary: String,
    val homeSubtitle: String,
    val searchFieldLabel: String,
    val pinnedFavorites: String,
    val pinned: String,
    val deletedSection: String,
    val notesSection: String,
    val restoredMessage: String,
    val deletedForeverMessage: String,
    val trashClearedMessage: String,
    val createDialogTitle: String,
    val createDialogSummary: String,
    val importLocalOfficeBtn: String,
    val fromTemplateBtn: String,
    val templatesTitle: String,
    val templatesSummary: String,
    val deleteForeverDialogTitle: String,
    val deleteForeverDialogSummary: String,
    val clearTrashDialogSummary: String,
    val sortDialogTitle: String,
    val sortDialogSummary: String,
    val sortLabels: List<String>,
    val filterText: String,
    val formatPlainLabel: String,
    val formatChecklistLabel: String,
    val formatWordLabel: String,
    val formatExcelLabel: String,
    val formatPowerpointLabel: String,
    val checklistBadge: String,
    val deletedAtPrefix: String,
    val updatedAtPrefix: String,
    val emptyNoResultsTitle: String,
    val emptyNoResultsMsg: String,
    val emptyTagTitle: String,
    val emptyTagMsg: String,
    val emptyFavTitle: String,
    val emptyFavMsg: String,
    val emptyTrashTitle: String,
    val emptyTrashMsg: String,
    val emptyDefaultTitle: String,
    val emptyDefaultMsg: String,
    val clearSearchBtn: String,
    val clearTagFilterBtn: String,
    val newFirstItemBtn: String,
    val pinnedDesc: String,
    val favoriteDesc: String,
    val categories: List<String>,
    val fontScaleLabels: List<String>,
    val timeJustNow: String,
    val timeMinutesAgo: String,
    val timeHoursAgo: String,
    val timeYesterday: String,
    val newNoteTitle: String,
    val editNoteTitle: String,
    val titleLabel: String,
    val formatLabel: String,
    val categoryLabel: String,
    val tagsLabel: String,
    val addTagShort: String,
    val paperLabel: String,
    val charCountSuffix: String,
    val toolBold: String,
    val toolItalic: String,
    val toolStrike: String,
    val toolBullet: String,
    val toolTodo: String,
    val toolQuote: String,
    val toolCode: String,
    val toolCodeBlock: String,
    val toolDivider: String,
    val toolLink: String,
    val addTodoBtn: String,
    val clearDoneBtn: String,
    val todoProgress: String,
    val noTodos: String,
    val plainModeHint: String,
    val editorLabelMarkdown: String,
    val editorLabelPlain: String,
    val editorLabelChecklist: String,
    val autoSavedAt: String,
    val previewHint: String,
    val autosaveHint: String,
    val trashDialogTitle: String,
    val trashDialogSummary: String,
    val thisNote: String,
    val addTagTitle: String,
    val addTagSummary: String,
    val tagNameLabel: String,
    val maxTagsMsg: String,
    val tagExistsMsg: String,
    val duplicateSuffix: String,
    val titleHintWord: String,
    val titleHintExcel: String,
    val titleHintPpt: String,
    val untitledWord: String,
    val untitledExcel: String,
    val untitledPpt: String,
    val exportNativeDesc: String,
    val previewLayoutDesc: String,
    val officeAutoSaved: String,
    val officeAutosaveHint: String,
)

data class AppStringsB(
    val shareOpenedMsg: String,
    val maxTagsShortSummary: String,
    val tagsShort: String,
    val addParagraphBtn: String,
    val styleNormal: String,
    val styleH1: String,
    val styleH2: String,
    val styleBullet: String,
    val styleNumbered: String,
    val moveUp: String,
    val headingPlaceholder: String,
    val subheadingPlaceholder: String,
    val bulletLabel: String,
    val numberedLabel: String,
    val paragraphInputLabel: String,
    val paragraphStyleTitle: String,
    val paragraphStyleSummary: String,
    val alignLeft: String,
    val alignCenter: String,
    val alignRight: String,
    val addSheet: String,
    val renameSheet: String,
    val deleteSheet: String,
    val addRow: String,
    val addCol: String,
    val deleteSelectedRow: String,
    val deleteSelectedCol: String,
    val currentCellLabel: String,
    val cellInputLabel: String,
    val pasteTableBtn: String,
    val exportCsvText: String,
    val clipboardEmptyTable: String,
    val pasteTableFailed: String,
    val pasteSuccessMsg: String,
    val renameSheetTitle: String,
    val renameSheetSummary: String,
    val sheetNameLabel: String,
    val formulaHint: String,
    val slidePageChip: String,
    val newSlideBtn: String,
    val newSlideDefaultTitle: String,
    val slideTitleLabel: String,
    val slideBodyLabel: String,
    val slideNotesLabel: String,
    val duplicateSlide: String,
    val moveForward: String,
    val moveBackward: String,
    val deleteSlide: String,
    val layoutLabel: String,
    val layoutStandard: String,
    val layoutCover: String,
    val layoutSection: String,
    val themeColorLabel: String,
    val slideTitlePlaceholder: String,
    val slideBodyPlaceholder: String,
    val settingsTitle: String,
    val appTagline: String,
    val appearanceSection: String,
    val uiStyleTitle: String,
    val uiStyleM3Summary: String,
    val uiStyleMiuixSummary: String,
    val miuixStyleLabel: String,
    val themeModeTitle: String,
    val themeModeSummary: String,
    val themeSystem: String,
    val themeLight: String,
    val themeDark: String,
    val fontSizeTitle: String,
    val fontSizeSummary: String,
    val showCharCountTitle: String,
    val showCharCountSummary: String,
    val languageTitle: String,
    val languageSummary: String,
    val languageDialogSummary: String,
    val editSection: String,
    val defaultFormatTitle: String,
    val defaultFormatSummary: String,
    val dataSection: String,
    val totalCharsSummary: String,
    val importOfficeRowTitle: String,
    val importOfficeRowSubtitle: String,
    val chooseFileBtn: String,
    val importTextRowTitle: String,
    val importTextRowSubtitle: String,
    val importBtn: String,
    val exportBackupRowTitle: String,
    val exportBackupRowSubtitle: String,
    val exportBtn: String,
    val clearTrashSubtitleEmpty: String,
    val clearTrashSubtitleCount: String,
    val aboutSection: String,
    val versionLabel: String,
    val supportedFormatsLabel: String,
    val uiComponentsLabel: String,
    val dataStorageLabel: String,
    val localOnlyValue: String,
    val viewMiuixBtn: String,
    val settingsFooter: String,
    val plainTextLabel: String,
    val exportDialogTitle: String,
    val exportOfficeSummary: String,
    val exportTextSummary: String,
    val copiedFormatMsg: String,
    val shareTextBtn: String,
    val nativeFileLabel: String,
    val nativeFileHint: String,
    val saveFileBtn: String,
    val shareFileBtn: String,
    val shareFileOpenedMsg: String,
    val exportBackupSummary: String,
    val copiedBackupMsg: String,
    val backupShareTitle: String,
    val shareBtn: String,
    val importDialogTitle: String,
    val importDialogSummary: String,
    val chooseLocalOfficeBtn: String,
    val pasteFromClipboardBtn: String,
    val clipboardEmptyText: String,
    val importTextFieldLabel: String,
    val formatAuto: String,
    val restoreJsonBtn: String,
    val jsonStartBraceMsg: String,
    val importAsNoteBtn: String,
    val noContentToImport: String,
    val importedNoteFallbackTitle: String,
    val importTag: String,
    val officeTag: String,
    val backupInvalidMsg: String,
    val backupEmptyMsg: String,
    val importResultAddedUpdated: String,
    val importResultAdded: String,
    val importResultUpdated: String,
    val importResultNone: String,
    val officeImportedMsg: String,
    val officeImportFailed: String,
    val officeInvalidFileHint: String,
    val exportLabelTags: String,
    val exportLabelCategory: String,
    val exportLabelUpdated: String,
    val tableToolLabel: String,
    val linkToolLabel: String,
    val insertTableTitle: String,
    val tableColsLabel: String,
    val tableRowsLabel: String,
    val insertBtn: String,
    val backlinksTitle: String,
    val backlinksEmpty: String,
    val backlinksCountSummary: String,
    val historyTitle: String,
    val historyEmpty: String,
    val historyRestoreBtn: String,
    val historyRestoredMsg: String,
    val versionItemSummary: String,
    val saveSnapshotBtn: String,
    val snapshotSavedMsg: String,
    val selectModeLabel: String,
    val selectedCountLabel: String,
    val selectAllLabel: String,
    val batchFavorite: String,
    val batchTagBtn: String,
    val batchCategoryBtn: String,
    val batchShareBtn: String,
    val batchUpdatedMsg: String,
    val batchTagTitle: String,
    val chooseCategoryTitle: String,
    val pinLockSection: String,
    val pinLockTitle: String,
    val pinLockEnabledSummary: String,
    val pinLockDisabledSummary: String,
    val pinSetBtn: String,
    val pinChangeBtn: String,
    val pinDisableBtn: String,
    val pinInputLabel: String,
    val pinConfirmLabel: String,
    val pinOldLabel: String,
    val pinMismatchMsg: String,
    val pinWrongMsg: String,
    val pinEnabledMsg: String,
    val pinChangedMsg: String,
    val pinDisabledMsg: String,
    val unlockTitle: String,
    val unlockHint: String,
    val unlockBtn: String,
    val autoCleanTrashTitle: String,
    val autoCleanTrashSummary: String,
    val sheetSummaryLabel: String,
    val newFormulaHint: String,
    val linkInsertSummary: String,
    val tasksCenterTitle: String,
    val tasksCenterSummary: String,
    val tasksProgressSummary: String,
    val tasksFilterOpen: String,
    val tasksFilterDone: String,
    val tasksEmpty: String,
    val taskToggledMsg: String,
    val taskOpenNoteBtn: String,
    val findToolLabel: String,
    val findReplaceTitle: String,
    val findLabel: String,
    val replaceLabel: String,
    val findPrevBtn: String,
    val findNextBtn: String,
    val replaceBtn: String,
    val replaceAllBtn: String,
    val findNoMatch: String,
    val findMatchCounter: String,
    val replacedCountMsg: String,
    val replaceDoneMsg: String,
    val mergeSelectedBtn: String,
    val splitByDividerBtn: String,
    val mergeDoneMsg: String,
    val splitDoneMsg: String,
    val splitNoDividerMsg: String,
    val accentColorTitle: String,
    val accentColorSummary: String,
    val accentNames: List<String>,
    val saveAsTemplateBtn: String,
    val templateSavedMsg: String,
    val customTemplatesTitle: String,
    val tagManageTitle: String,
    val tagManageSummary: String,
    val tagCountLabel: String,
    val renameTagTitle: String,
    val tagNewNameLabel: String,
    val tagRenamedMsg: String,
    val tagDeletedMsg: String,
    val noTagsYet: String,
)

data class AppStringsC(
    val statsTitle: String,
    val statsSummary: String,
    val statsTotalNotes: String,
    val statsTotalWords: String,
    val statsTasksDone: String,
    val statsTagsCount: String,
    val statsAvgWords: String,
    val statsActivityTitle: String,
    val statsActivityHint: String,
    val statsTopTagsTitle: String,
    val statsCategoriesTitle: String,
    val statsEmptyActivity: String,
    val categoryManageTitle: String,
    val categoryManageSummary: String,
    val categoryAddBtn: String,
    val categoryRenameBtn: String,
    val categoryNameLabel: String,
    val categoryAddDialogTitle: String,
    val categoryRenameDialogTitle: String,
    val categoryDeleteDialogSummary: String,
    val categoryRenamedMsg: String,
    val categoryDeletedMsg: String,
    val categoryAddedMsg: String,
    val categoryBuiltinHint: String,
    val categoryExistsMsg: String,
    val searchSyntaxHint: String,
    val outlineTitle: String,
    val outlineEmpty: String,
    val outlineToolLabel: String,
    val reviewTitle: String,
    val reviewOnThisDay: String,
    val reviewRandomPick: String,
    val reviewShuffleBtn: String,
    val reviewOpenBtn: String,
    val reviewHint: String,
)

data class AppStringsD(
    val uiStyleSummary: String,
    val uiStyleMiuix: String,
    val uiStyleM3: String,
    val uiStyleMochi: String,
    val mochiSectionLook: String,
    val mochiSectionWriting: String,
    val mochiSectionData: String,
    val mochiMoreSettings: String,
    val mochiAbout: String,
    val mochiAboutValue: String,
    val focusTitle: String,
    val focusSubtitle: String,
    val focusToolLabel: String,
    val focusStart: String,
    val focusPause: String,
    val focusResume: String,
    val focusReset: String,
    val focusExit: String,
    val focusGoalLabel: String,
    val focusTimerLabel: String,
    val focusWordsDone: String,
    val focusGoalReached: String,
    val focusTimeUp: String,
    val focusWordsUnit: String,
    val focusMinutesUnit: String,
    val graphTitle: String,
    val graphSummary: String,
    val graphOpenBtn: String,
    val graphLinkedCount: String,
    val graphOrphanCount: String,
    val graphHubsTitle: String,
    val graphOrphansTitle: String,
    val graphEmpty: String,
    val graphBacklinks: String,
    val graphOutgoing: String,
    val dupTitle: String,
    val dupSummary: String,
    val dupEmpty: String,
    val dupMergeBtn: String,
    val dupDeleteBtn: String,
    val dupSimilarity: String,
    val dupKeepOne: String,
    val dupMergedMsg: String,
    val dupDeletedMsg: String,
    val snippetTitle: String,
    val snippetSummary: String,
    val snippetToolLabel: String,
    val snippetEmpty: String,
    val snippetAddBtn: String,
    val snippetTitleLabel: String,
    val snippetBodyLabel: String,
    val snippetAddDialog: String,
    val snippetEditDialog: String,
    val snippetInsertedMsg: String,
    val snippetSavedMsg: String,
    val snippetDeletedMsg: String,
    val snippetLimitMsg: String,
    val snippetEditBtn: String,
)

data class AppStringsE(
    val calendarTitle: String,
    val calendarSummary: String,
    val calendarToday: String,
    val calendarCreated: String,
    val calendarUpdated: String,
    val calendarMonthLabel: String,
    val calendarWeekdays: List<String>,
    val calendarDayNotes: String,
    val calendarEmptyDay: String,
    val calendarJournalBtn: String,
    val calendarJournalOpenBtn: String,
    val calendarMonthTotal: String,
    val calendarPrevMonth: String,
    val calendarNextMonth: String,
    val journalTitle: String,
    val journalSummary: String,
    val journalStreak: String,
    val journalLongestStreak: String,
    val journalCreateBtn: String,
    val journalOpenBtn: String,
    val journalTag: String,
    val journalCreatedMsg: String,
    val backupTitle: String,
    val backupSummary: String,
    val backupExportSection: String,
    val backupRestoreSection: String,
    val backupExportBtn: String,
    val backupShareBtn: String,
    val backupPasteLabel: String,
    val backupPasteClipboardBtn: String,
    val backupValidateOk: String,
    val backupValidateFail: String,
    val backupMergeBtn: String,
    val backupReplaceBtn: String,
    val backupReplaceHint: String,
    val backupMergedMsg: String,
    val backupReplacedMsg: String,
    val backupUndoBtn: String,
    val backupUndoMsg: String,
    val backupSummaryNotes: String,
    val backupSummaryExtras: String,
    val colorFilterTitle: String,
    val colorNames: List<String>,
    val colorFilterSummary: String,
    val smartTagsTitle: String,
    val smartTagsHint: String,
)

data class AppStringsF(
    val aiTitle: String,
    val aiSummary: String,
    val aiTabWrite: String,
    val aiTabAsk: String,
    val aiTabDiscover: String,
    val aiInputLabel: String,
    val aiActionRowLabel: String,
    val aiRunBtn: String,
    val aiSaveAsNote: String,
    val aiEmptyInput: String,
    val aiResultLabel: String,
    val aiResultCopied: String,
    val aiResultApplied: String,
    val aiSavedAsNote: String,
    val aiCopyResult: String,
    val aiAppendNote: String,
    val aiReplaceNote: String,
    val aiSummarize: String,
    val aiPolish: String,
    val aiExpand: String,
    val aiShorten: String,
    val aiChecklist: String,
    val aiContinue: String,
    val aiTitleAction: String,
    val aiKeywords: String,
    val aiFormal: String,
    val aiFriendly: String,
    val aiAskHint: String,
    val aiAskPlaceholder: String,
    val aiAskBtn: String,
    val aiAskNoHits: String,
    val aiAskHits: String,
    val aiAskMatchScore: String,
    val aiDiscoverOverview: String,
    val aiDiscoverNotes: String,
    val aiDiscoverWords: String,
    val aiDiscoverTopics: String,
    val aiDiscoverPairs: String,
    val aiDailyRecapTitle: String,
    val aiDailyRecapHint: String,
    val aiDailyRecapOpen: String,
    val aiDiscoverKeywords: String,
    val aiDiscoverTopicsTitle: String,
    val aiDiscoverPairsTitle: String,
    val aiDiscoverNoPairs: String,
    val aiDiscoverShared: String,
    val aiEditorEntry: String,
    val aiEditorSheetTitle: String,
    val aiUrlTitle: String,
    val aiUrlSummary: String,
    val aiUrlExampleNote: String,
    val aiUrlExampleNew: String,
    val aiUrlExampleSearch: String,
    val aiUrlExampleAi: String,
    val aiUrlCopyScheme: String,
    val aiUrlCopied: String,
    val aiShareLink: String,
    val aiShareLinkCopied: String,
    val aiUnsupportedLink: String,
    val aiDeepLinkOpened: String,
)

data class AppStringsG(
    val v20SectionTitle: String,
    val v20SectionSummary: String,
    val v20Badge: String,
    val homeReviewEntry: String,
    val homeTimelineEntry: String,
    val homeDigestEntry: String,
    val searchSemanticBtn: String,
    val searchKeywordBtn: String,
    val semanticHint: String,
    val semanticResults: String,
    val semanticScore: String,
    val semanticMatched: String,
    val semanticEmpty: String,
    val cardsTitle: String,
    val reviewSummary: String,
    val reviewTabStudy: String,
    val reviewTabCards: String,
    val reviewDue: String,
    val reviewTodayDone: String,
    val reviewMastered: String,
    val reviewNewCards: String,
    val reviewGenerateBtn: String,
    val reviewGenerated: String,
    val reviewNoCards: String,
    val reviewNoDue: String,
    val reviewFrontLabel: String,
    val reviewBackLabel: String,
    val reviewFlipBtn: String,
    val reviewSourceLabel: String,
    val reviewGradeAgain: String,
    val reviewGradeHard: String,
    val reviewGradeGood: String,
    val reviewGradeEasy: String,
    val reviewNextInterval: String,
    val reviewDeleteCard: String,
    val reviewStreak: String,
    val reviewAllCaughtUp: String,
    val reviewCardCount: String,
    val reviewGenerateHint: String,
    val digestTitle: String,
    val digestSummary: String,
    val digestSelectHint: String,
    val digestSelectAll: String,
    val digestSelected: String,
    val digestGenerateBtn: String,
    val digestEmpty: String,
    val digestOverview: String,
    val digestKeyPoints: String,
    val digestTopics: String,
    val digestKeywords: String,
    val digestOpenTasks: String,
    val digestTimeline: String,
    val digestNoTasks: String,
    val digestSaveNote: String,
    val digestSaved: String,
    val digestCopied: String,
    val digestCopy: String,
    val digestScopeTag: String,
    val digestScopeAll: String,
    val digestSpan: String,
    val timelineTitle: String,
    val timelineSummary: String,
    val timelineFilterAll: String,
    val timelineFilterCreated: String,
    val timelineFilterEdited: String,
    val timelineFilterJournal: String,
    val timelineFilterTasks: String,
    val timelineCreatedEvent: String,
    val timelineEditedEvent: String,
    val timelineJournalEvent: String,
    val timelineTaskEvent: String,
    val timelineToday: String,
    val timelineEmpty: String,
    val v20UrlExamples: String,
)

data class AppStrings(
    val a: AppStringsA,
    val b: AppStringsB,
    val c: AppStringsC,
    val d: AppStringsD,
    val e: AppStringsE,
    val f: AppStringsF,
    val g: AppStringsG,
) {
    val navNotes: String get() = a.navNotes
    val navFavorites: String get() = a.navFavorites
    val navTrash: String get() = a.navTrash
    val all: String get() = a.all
    val search: String get() = a.search
    val closeSearch: String get() = a.closeSearch
    val sort: String get() = a.sort
    val clearTrash: String get() = a.clearTrash
    val settings: String get() = a.settings
    val back: String get() = a.back
    val cancel: String get() = a.cancel
    val confirm: String get() = a.confirm
    val delete: String get() = a.delete
    val clear: String get() = a.clear
    val add: String get() = a.add
    val done: String get() = a.done
    val copy: String get() = a.copy
    val share: String get() = a.share
    val restore: String get() = a.restore
    val deleteForever: String get() = a.deleteForever
    val moveToTrash: String get() = a.moveToTrash
    val moreActions: String get() = a.moreActions
    val saveAsCopy: String get() = a.saveAsCopy
    val exportAndShare: String get() = a.exportAndShare
    val preview: String get() = a.preview
    val backToEdit: String get() = a.backToEdit
    val favorite: String get() = a.favorite
    val unfavorite: String get() = a.unfavorite
    val pin: String get() = a.pin
    val unpin: String get() = a.unpin
    val untitledNote: String get() = a.untitledNote
    val emptyPreview: String get() = a.emptyPreview
    val favoritesTitle: String get() = a.favoritesTitle
    val trashTitle: String get() = a.trashTitle
    val newLabel: String get() = a.newLabel
    val trashCountSummary: String get() = a.trashCountSummary
    val searchResultSummary: String get() = a.searchResultSummary
    val tagFilterSummary: String get() = a.tagFilterSummary
    val favoriteCountSummary: String get() = a.favoriteCountSummary
    val homeSubtitle: String get() = a.homeSubtitle
    val searchFieldLabel: String get() = a.searchFieldLabel
    val pinnedFavorites: String get() = a.pinnedFavorites
    val pinned: String get() = a.pinned
    val deletedSection: String get() = a.deletedSection
    val notesSection: String get() = a.notesSection
    val restoredMessage: String get() = a.restoredMessage
    val deletedForeverMessage: String get() = a.deletedForeverMessage
    val trashClearedMessage: String get() = a.trashClearedMessage
    val createDialogTitle: String get() = a.createDialogTitle
    val createDialogSummary: String get() = a.createDialogSummary
    val importLocalOfficeBtn: String get() = a.importLocalOfficeBtn
    val fromTemplateBtn: String get() = a.fromTemplateBtn
    val templatesTitle: String get() = a.templatesTitle
    val templatesSummary: String get() = a.templatesSummary
    val deleteForeverDialogTitle: String get() = a.deleteForeverDialogTitle
    val deleteForeverDialogSummary: String get() = a.deleteForeverDialogSummary
    val clearTrashDialogSummary: String get() = a.clearTrashDialogSummary
    val sortDialogTitle: String get() = a.sortDialogTitle
    val sortDialogSummary: String get() = a.sortDialogSummary
    val sortLabels: List<String> get() = a.sortLabels
    val filterText: String get() = a.filterText
    val formatPlainLabel: String get() = a.formatPlainLabel
    val formatChecklistLabel: String get() = a.formatChecklistLabel
    val formatWordLabel: String get() = a.formatWordLabel
    val formatExcelLabel: String get() = a.formatExcelLabel
    val formatPowerpointLabel: String get() = a.formatPowerpointLabel
    val checklistBadge: String get() = a.checklistBadge
    val deletedAtPrefix: String get() = a.deletedAtPrefix
    val updatedAtPrefix: String get() = a.updatedAtPrefix
    val emptyNoResultsTitle: String get() = a.emptyNoResultsTitle
    val emptyNoResultsMsg: String get() = a.emptyNoResultsMsg
    val emptyTagTitle: String get() = a.emptyTagTitle
    val emptyTagMsg: String get() = a.emptyTagMsg
    val emptyFavTitle: String get() = a.emptyFavTitle
    val emptyFavMsg: String get() = a.emptyFavMsg
    val emptyTrashTitle: String get() = a.emptyTrashTitle
    val emptyTrashMsg: String get() = a.emptyTrashMsg
    val emptyDefaultTitle: String get() = a.emptyDefaultTitle
    val emptyDefaultMsg: String get() = a.emptyDefaultMsg
    val clearSearchBtn: String get() = a.clearSearchBtn
    val clearTagFilterBtn: String get() = a.clearTagFilterBtn
    val newFirstItemBtn: String get() = a.newFirstItemBtn
    val pinnedDesc: String get() = a.pinnedDesc
    val favoriteDesc: String get() = a.favoriteDesc
    val categories: List<String> get() = a.categories
    val fontScaleLabels: List<String> get() = a.fontScaleLabels
    val timeJustNow: String get() = a.timeJustNow
    val timeMinutesAgo: String get() = a.timeMinutesAgo
    val timeHoursAgo: String get() = a.timeHoursAgo
    val timeYesterday: String get() = a.timeYesterday
    val newNoteTitle: String get() = a.newNoteTitle
    val editNoteTitle: String get() = a.editNoteTitle
    val titleLabel: String get() = a.titleLabel
    val formatLabel: String get() = a.formatLabel
    val categoryLabel: String get() = a.categoryLabel
    val tagsLabel: String get() = a.tagsLabel
    val addTagShort: String get() = a.addTagShort
    val paperLabel: String get() = a.paperLabel
    val charCountSuffix: String get() = a.charCountSuffix
    val toolBold: String get() = a.toolBold
    val toolItalic: String get() = a.toolItalic
    val toolStrike: String get() = a.toolStrike
    val toolBullet: String get() = a.toolBullet
    val toolTodo: String get() = a.toolTodo
    val toolQuote: String get() = a.toolQuote
    val toolCode: String get() = a.toolCode
    val toolCodeBlock: String get() = a.toolCodeBlock
    val toolDivider: String get() = a.toolDivider
    val toolLink: String get() = a.toolLink
    val addTodoBtn: String get() = a.addTodoBtn
    val clearDoneBtn: String get() = a.clearDoneBtn
    val todoProgress: String get() = a.todoProgress
    val noTodos: String get() = a.noTodos
    val plainModeHint: String get() = a.plainModeHint
    val editorLabelMarkdown: String get() = a.editorLabelMarkdown
    val editorLabelPlain: String get() = a.editorLabelPlain
    val editorLabelChecklist: String get() = a.editorLabelChecklist
    val autoSavedAt: String get() = a.autoSavedAt
    val previewHint: String get() = a.previewHint
    val autosaveHint: String get() = a.autosaveHint
    val trashDialogTitle: String get() = a.trashDialogTitle
    val trashDialogSummary: String get() = a.trashDialogSummary
    val thisNote: String get() = a.thisNote
    val addTagTitle: String get() = a.addTagTitle
    val addTagSummary: String get() = a.addTagSummary
    val tagNameLabel: String get() = a.tagNameLabel
    val maxTagsMsg: String get() = a.maxTagsMsg
    val tagExistsMsg: String get() = a.tagExistsMsg
    val duplicateSuffix: String get() = a.duplicateSuffix
    val titleHintWord: String get() = a.titleHintWord
    val titleHintExcel: String get() = a.titleHintExcel
    val titleHintPpt: String get() = a.titleHintPpt
    val untitledWord: String get() = a.untitledWord
    val untitledExcel: String get() = a.untitledExcel
    val untitledPpt: String get() = a.untitledPpt
    val exportNativeDesc: String get() = a.exportNativeDesc
    val previewLayoutDesc: String get() = a.previewLayoutDesc
    val officeAutoSaved: String get() = a.officeAutoSaved
    val officeAutosaveHint: String get() = a.officeAutosaveHint
    val shareOpenedMsg: String get() = b.shareOpenedMsg
    val maxTagsShortSummary: String get() = b.maxTagsShortSummary
    val tagsShort: String get() = b.tagsShort
    val addParagraphBtn: String get() = b.addParagraphBtn
    val styleNormal: String get() = b.styleNormal
    val styleH1: String get() = b.styleH1
    val styleH2: String get() = b.styleH2
    val styleBullet: String get() = b.styleBullet
    val styleNumbered: String get() = b.styleNumbered
    val moveUp: String get() = b.moveUp
    val headingPlaceholder: String get() = b.headingPlaceholder
    val subheadingPlaceholder: String get() = b.subheadingPlaceholder
    val bulletLabel: String get() = b.bulletLabel
    val numberedLabel: String get() = b.numberedLabel
    val paragraphInputLabel: String get() = b.paragraphInputLabel
    val paragraphStyleTitle: String get() = b.paragraphStyleTitle
    val paragraphStyleSummary: String get() = b.paragraphStyleSummary
    val alignLeft: String get() = b.alignLeft
    val alignCenter: String get() = b.alignCenter
    val alignRight: String get() = b.alignRight
    val addSheet: String get() = b.addSheet
    val renameSheet: String get() = b.renameSheet
    val deleteSheet: String get() = b.deleteSheet
    val addRow: String get() = b.addRow
    val addCol: String get() = b.addCol
    val deleteSelectedRow: String get() = b.deleteSelectedRow
    val deleteSelectedCol: String get() = b.deleteSelectedCol
    val currentCellLabel: String get() = b.currentCellLabel
    val cellInputLabel: String get() = b.cellInputLabel
    val pasteTableBtn: String get() = b.pasteTableBtn
    val exportCsvText: String get() = b.exportCsvText
    val clipboardEmptyTable: String get() = b.clipboardEmptyTable
    val pasteTableFailed: String get() = b.pasteTableFailed
    val pasteSuccessMsg: String get() = b.pasteSuccessMsg
    val renameSheetTitle: String get() = b.renameSheetTitle
    val renameSheetSummary: String get() = b.renameSheetSummary
    val sheetNameLabel: String get() = b.sheetNameLabel
    val formulaHint: String get() = b.formulaHint
    val slidePageChip: String get() = b.slidePageChip
    val newSlideBtn: String get() = b.newSlideBtn
    val newSlideDefaultTitle: String get() = b.newSlideDefaultTitle
    val slideTitleLabel: String get() = b.slideTitleLabel
    val slideBodyLabel: String get() = b.slideBodyLabel
    val slideNotesLabel: String get() = b.slideNotesLabel
    val duplicateSlide: String get() = b.duplicateSlide
    val moveForward: String get() = b.moveForward
    val moveBackward: String get() = b.moveBackward
    val deleteSlide: String get() = b.deleteSlide
    val layoutLabel: String get() = b.layoutLabel
    val layoutStandard: String get() = b.layoutStandard
    val layoutCover: String get() = b.layoutCover
    val layoutSection: String get() = b.layoutSection
    val themeColorLabel: String get() = b.themeColorLabel
    val slideTitlePlaceholder: String get() = b.slideTitlePlaceholder
    val slideBodyPlaceholder: String get() = b.slideBodyPlaceholder
    val settingsTitle: String get() = b.settingsTitle
    val appTagline: String get() = b.appTagline
    val appearanceSection: String get() = b.appearanceSection
    val uiStyleTitle: String get() = b.uiStyleTitle
    val uiStyleM3Summary: String get() = b.uiStyleM3Summary
    val uiStyleMiuixSummary: String get() = b.uiStyleMiuixSummary
    val miuixStyleLabel: String get() = b.miuixStyleLabel
    val themeModeTitle: String get() = b.themeModeTitle
    val themeModeSummary: String get() = b.themeModeSummary
    val themeSystem: String get() = b.themeSystem
    val themeLight: String get() = b.themeLight
    val themeDark: String get() = b.themeDark
    val fontSizeTitle: String get() = b.fontSizeTitle
    val fontSizeSummary: String get() = b.fontSizeSummary
    val showCharCountTitle: String get() = b.showCharCountTitle
    val showCharCountSummary: String get() = b.showCharCountSummary
    val languageTitle: String get() = b.languageTitle
    val languageSummary: String get() = b.languageSummary
    val languageDialogSummary: String get() = b.languageDialogSummary
    val editSection: String get() = b.editSection
    val defaultFormatTitle: String get() = b.defaultFormatTitle
    val defaultFormatSummary: String get() = b.defaultFormatSummary
    val dataSection: String get() = b.dataSection
    val totalCharsSummary: String get() = b.totalCharsSummary
    val importOfficeRowTitle: String get() = b.importOfficeRowTitle
    val importOfficeRowSubtitle: String get() = b.importOfficeRowSubtitle
    val chooseFileBtn: String get() = b.chooseFileBtn
    val importTextRowTitle: String get() = b.importTextRowTitle
    val importTextRowSubtitle: String get() = b.importTextRowSubtitle
    val importBtn: String get() = b.importBtn
    val exportBackupRowTitle: String get() = b.exportBackupRowTitle
    val exportBackupRowSubtitle: String get() = b.exportBackupRowSubtitle
    val exportBtn: String get() = b.exportBtn
    val clearTrashSubtitleEmpty: String get() = b.clearTrashSubtitleEmpty
    val clearTrashSubtitleCount: String get() = b.clearTrashSubtitleCount
    val aboutSection: String get() = b.aboutSection
    val versionLabel: String get() = b.versionLabel
    val supportedFormatsLabel: String get() = b.supportedFormatsLabel
    val uiComponentsLabel: String get() = b.uiComponentsLabel
    val dataStorageLabel: String get() = b.dataStorageLabel
    val localOnlyValue: String get() = b.localOnlyValue
    val viewMiuixBtn: String get() = b.viewMiuixBtn
    val settingsFooter: String get() = b.settingsFooter
    val plainTextLabel: String get() = b.plainTextLabel
    val exportDialogTitle: String get() = b.exportDialogTitle
    val exportOfficeSummary: String get() = b.exportOfficeSummary
    val exportTextSummary: String get() = b.exportTextSummary
    val copiedFormatMsg: String get() = b.copiedFormatMsg
    val shareTextBtn: String get() = b.shareTextBtn
    val nativeFileLabel: String get() = b.nativeFileLabel
    val nativeFileHint: String get() = b.nativeFileHint
    val saveFileBtn: String get() = b.saveFileBtn
    val shareFileBtn: String get() = b.shareFileBtn
    val shareFileOpenedMsg: String get() = b.shareFileOpenedMsg
    val exportBackupSummary: String get() = b.exportBackupSummary
    val copiedBackupMsg: String get() = b.copiedBackupMsg
    val backupShareTitle: String get() = b.backupShareTitle
    val shareBtn: String get() = b.shareBtn
    val importDialogTitle: String get() = b.importDialogTitle
    val importDialogSummary: String get() = b.importDialogSummary
    val chooseLocalOfficeBtn: String get() = b.chooseLocalOfficeBtn
    val pasteFromClipboardBtn: String get() = b.pasteFromClipboardBtn
    val clipboardEmptyText: String get() = b.clipboardEmptyText
    val importTextFieldLabel: String get() = b.importTextFieldLabel
    val formatAuto: String get() = b.formatAuto
    val restoreJsonBtn: String get() = b.restoreJsonBtn
    val jsonStartBraceMsg: String get() = b.jsonStartBraceMsg
    val importAsNoteBtn: String get() = b.importAsNoteBtn
    val noContentToImport: String get() = b.noContentToImport
    val importedNoteFallbackTitle: String get() = b.importedNoteFallbackTitle
    val importTag: String get() = b.importTag
    val officeTag: String get() = b.officeTag
    val backupInvalidMsg: String get() = b.backupInvalidMsg
    val backupEmptyMsg: String get() = b.backupEmptyMsg
    val importResultAddedUpdated: String get() = b.importResultAddedUpdated
    val importResultAdded: String get() = b.importResultAdded
    val importResultUpdated: String get() = b.importResultUpdated
    val importResultNone: String get() = b.importResultNone
    val officeImportedMsg: String get() = b.officeImportedMsg
    val officeImportFailed: String get() = b.officeImportFailed
    val officeInvalidFileHint: String get() = b.officeInvalidFileHint
    val exportLabelTags: String get() = b.exportLabelTags
    val exportLabelCategory: String get() = b.exportLabelCategory
    val exportLabelUpdated: String get() = b.exportLabelUpdated

    val tableToolLabel: String get() = b.tableToolLabel
    val linkToolLabel: String get() = b.linkToolLabel
    val insertTableTitle: String get() = b.insertTableTitle
    val tableColsLabel: String get() = b.tableColsLabel
    val tableRowsLabel: String get() = b.tableRowsLabel
    val insertBtn: String get() = b.insertBtn
    val backlinksTitle: String get() = b.backlinksTitle
    val backlinksEmpty: String get() = b.backlinksEmpty
    val backlinksCountSummary: String get() = b.backlinksCountSummary
    val historyTitle: String get() = b.historyTitle
    val historyEmpty: String get() = b.historyEmpty
    val historyRestoreBtn: String get() = b.historyRestoreBtn
    val historyRestoredMsg: String get() = b.historyRestoredMsg
    val versionItemSummary: String get() = b.versionItemSummary
    val saveSnapshotBtn: String get() = b.saveSnapshotBtn
    val snapshotSavedMsg: String get() = b.snapshotSavedMsg
    val selectModeLabel: String get() = b.selectModeLabel
    val selectedCountLabel: String get() = b.selectedCountLabel
    val selectAllLabel: String get() = b.selectAllLabel
    val batchFavorite: String get() = b.batchFavorite
    val batchTagBtn: String get() = b.batchTagBtn
    val batchCategoryBtn: String get() = b.batchCategoryBtn
    val batchShareBtn: String get() = b.batchShareBtn
    val batchUpdatedMsg: String get() = b.batchUpdatedMsg
    val batchTagTitle: String get() = b.batchTagTitle
    val chooseCategoryTitle: String get() = b.chooseCategoryTitle
    val pinLockSection: String get() = b.pinLockSection
    val pinLockTitle: String get() = b.pinLockTitle
    val pinLockEnabledSummary: String get() = b.pinLockEnabledSummary
    val pinLockDisabledSummary: String get() = b.pinLockDisabledSummary
    val pinSetBtn: String get() = b.pinSetBtn
    val pinChangeBtn: String get() = b.pinChangeBtn
    val pinDisableBtn: String get() = b.pinDisableBtn
    val pinInputLabel: String get() = b.pinInputLabel
    val pinConfirmLabel: String get() = b.pinConfirmLabel
    val pinOldLabel: String get() = b.pinOldLabel
    val pinMismatchMsg: String get() = b.pinMismatchMsg
    val pinWrongMsg: String get() = b.pinWrongMsg
    val pinEnabledMsg: String get() = b.pinEnabledMsg
    val pinChangedMsg: String get() = b.pinChangedMsg
    val pinDisabledMsg: String get() = b.pinDisabledMsg
    val unlockTitle: String get() = b.unlockTitle
    val unlockHint: String get() = b.unlockHint
    val unlockBtn: String get() = b.unlockBtn
    val autoCleanTrashTitle: String get() = b.autoCleanTrashTitle
    val autoCleanTrashSummary: String get() = b.autoCleanTrashSummary
    val sheetSummaryLabel: String get() = b.sheetSummaryLabel
    val newFormulaHint: String get() = b.newFormulaHint
    val linkInsertSummary: String get() = b.linkInsertSummary
    val tasksCenterTitle: String get() = b.tasksCenterTitle
    val tasksCenterSummary: String get() = b.tasksCenterSummary
    val tasksProgressSummary: String get() = b.tasksProgressSummary
    val tasksFilterOpen: String get() = b.tasksFilterOpen
    val tasksFilterDone: String get() = b.tasksFilterDone
    val tasksEmpty: String get() = b.tasksEmpty
    val taskToggledMsg: String get() = b.taskToggledMsg
    val taskOpenNoteBtn: String get() = b.taskOpenNoteBtn
    val findToolLabel: String get() = b.findToolLabel
    val findReplaceTitle: String get() = b.findReplaceTitle
    val findLabel: String get() = b.findLabel
    val replaceLabel: String get() = b.replaceLabel
    val findPrevBtn: String get() = b.findPrevBtn
    val findNextBtn: String get() = b.findNextBtn
    val replaceBtn: String get() = b.replaceBtn
    val replaceAllBtn: String get() = b.replaceAllBtn
    val findNoMatch: String get() = b.findNoMatch
    val findMatchCounter: String get() = b.findMatchCounter
    val replacedCountMsg: String get() = b.replacedCountMsg
    val replaceDoneMsg: String get() = b.replaceDoneMsg
    val mergeSelectedBtn: String get() = b.mergeSelectedBtn
    val splitByDividerBtn: String get() = b.splitByDividerBtn
    val mergeDoneMsg: String get() = b.mergeDoneMsg
    val splitDoneMsg: String get() = b.splitDoneMsg
    val splitNoDividerMsg: String get() = b.splitNoDividerMsg
    val accentColorTitle: String get() = b.accentColorTitle
    val accentColorSummary: String get() = b.accentColorSummary
    val accentNames: List<String> get() = b.accentNames
    val saveAsTemplateBtn: String get() = b.saveAsTemplateBtn
    val templateSavedMsg: String get() = b.templateSavedMsg
    val customTemplatesTitle: String get() = b.customTemplatesTitle
    val tagManageTitle: String get() = b.tagManageTitle
    val tagManageSummary: String get() = b.tagManageSummary
    val tagCountLabel: String get() = b.tagCountLabel
    val renameTagTitle: String get() = b.renameTagTitle
    val tagNewNameLabel: String get() = b.tagNewNameLabel
    val tagRenamedMsg: String get() = b.tagRenamedMsg
    val tagDeletedMsg: String get() = b.tagDeletedMsg
    val noTagsYet: String get() = b.noTagsYet
    val statsTitle: String get() = c.statsTitle
    val statsSummary: String get() = c.statsSummary
    val statsTotalNotes: String get() = c.statsTotalNotes
    val statsTotalWords: String get() = c.statsTotalWords
    val statsTasksDone: String get() = c.statsTasksDone
    val statsTagsCount: String get() = c.statsTagsCount
    val statsAvgWords: String get() = c.statsAvgWords
    val statsActivityTitle: String get() = c.statsActivityTitle
    val statsActivityHint: String get() = c.statsActivityHint
    val statsTopTagsTitle: String get() = c.statsTopTagsTitle
    val statsCategoriesTitle: String get() = c.statsCategoriesTitle
    val statsEmptyActivity: String get() = c.statsEmptyActivity
    val categoryManageTitle: String get() = c.categoryManageTitle
    val categoryManageSummary: String get() = c.categoryManageSummary
    val categoryAddBtn: String get() = c.categoryAddBtn
    val categoryRenameBtn: String get() = c.categoryRenameBtn
    val categoryNameLabel: String get() = c.categoryNameLabel
    val categoryAddDialogTitle: String get() = c.categoryAddDialogTitle
    val categoryRenameDialogTitle: String get() = c.categoryRenameDialogTitle
    val categoryDeleteDialogSummary: String get() = c.categoryDeleteDialogSummary
    val categoryRenamedMsg: String get() = c.categoryRenamedMsg
    val categoryDeletedMsg: String get() = c.categoryDeletedMsg
    val categoryAddedMsg: String get() = c.categoryAddedMsg
    val categoryBuiltinHint: String get() = c.categoryBuiltinHint
    val categoryExistsMsg: String get() = c.categoryExistsMsg
    val searchSyntaxHint: String get() = c.searchSyntaxHint
    val outlineTitle: String get() = c.outlineTitle
    val outlineEmpty: String get() = c.outlineEmpty
    val outlineToolLabel: String get() = c.outlineToolLabel
    val reviewTitle: String get() = c.reviewTitle
    val reviewOnThisDay: String get() = c.reviewOnThisDay
    val reviewRandomPick: String get() = c.reviewRandomPick
    val reviewShuffleBtn: String get() = c.reviewShuffleBtn
    val reviewOpenBtn: String get() = c.reviewOpenBtn
    val reviewHint: String get() = c.reviewHint
    val uiStyleSummary: String get() = d.uiStyleSummary
    val uiStyleMiuix: String get() = d.uiStyleMiuix
    val uiStyleM3: String get() = d.uiStyleM3
    val uiStyleMochi: String get() = d.uiStyleMochi
    val mochiSectionLook: String get() = d.mochiSectionLook
    val mochiSectionWriting: String get() = d.mochiSectionWriting
    val mochiSectionData: String get() = d.mochiSectionData
    val mochiMoreSettings: String get() = d.mochiMoreSettings
    val mochiAbout: String get() = d.mochiAbout
    val mochiAboutValue: String get() = d.mochiAboutValue
    val focusTitle: String get() = d.focusTitle
    val focusSubtitle: String get() = d.focusSubtitle
    val focusToolLabel: String get() = d.focusToolLabel
    val focusStart: String get() = d.focusStart
    val focusPause: String get() = d.focusPause
    val focusResume: String get() = d.focusResume
    val focusReset: String get() = d.focusReset
    val focusExit: String get() = d.focusExit
    val focusGoalLabel: String get() = d.focusGoalLabel
    val focusTimerLabel: String get() = d.focusTimerLabel
    val focusWordsDone: String get() = d.focusWordsDone
    val focusGoalReached: String get() = d.focusGoalReached
    val focusTimeUp: String get() = d.focusTimeUp
    val focusWordsUnit: String get() = d.focusWordsUnit
    val focusMinutesUnit: String get() = d.focusMinutesUnit
    val graphTitle: String get() = d.graphTitle
    val graphSummary: String get() = d.graphSummary
    val graphOpenBtn: String get() = d.graphOpenBtn
    val graphLinkedCount: String get() = d.graphLinkedCount
    val graphOrphanCount: String get() = d.graphOrphanCount
    val graphHubsTitle: String get() = d.graphHubsTitle
    val graphOrphansTitle: String get() = d.graphOrphansTitle
    val graphEmpty: String get() = d.graphEmpty
    val graphBacklinks: String get() = d.graphBacklinks
    val graphOutgoing: String get() = d.graphOutgoing
    val dupTitle: String get() = d.dupTitle
    val dupSummary: String get() = d.dupSummary
    val dupEmpty: String get() = d.dupEmpty
    val dupMergeBtn: String get() = d.dupMergeBtn
    val dupDeleteBtn: String get() = d.dupDeleteBtn
    val dupSimilarity: String get() = d.dupSimilarity
    val dupKeepOne: String get() = d.dupKeepOne
    val dupMergedMsg: String get() = d.dupMergedMsg
    val dupDeletedMsg: String get() = d.dupDeletedMsg
    val snippetTitle: String get() = d.snippetTitle
    val snippetSummary: String get() = d.snippetSummary
    val snippetToolLabel: String get() = d.snippetToolLabel
    val snippetEmpty: String get() = d.snippetEmpty
    val snippetAddBtn: String get() = d.snippetAddBtn
    val snippetTitleLabel: String get() = d.snippetTitleLabel
    val snippetBodyLabel: String get() = d.snippetBodyLabel
    val snippetAddDialog: String get() = d.snippetAddDialog
    val snippetEditDialog: String get() = d.snippetEditDialog
    val snippetInsertedMsg: String get() = d.snippetInsertedMsg
    val snippetSavedMsg: String get() = d.snippetSavedMsg
    val snippetDeletedMsg: String get() = d.snippetDeletedMsg
    val snippetLimitMsg: String get() = d.snippetLimitMsg
    val snippetEditBtn: String get() = d.snippetEditBtn
    val calendarTitle: String get() = e.calendarTitle
    val calendarSummary: String get() = e.calendarSummary
    val calendarToday: String get() = e.calendarToday
    val calendarCreated: String get() = e.calendarCreated
    val calendarUpdated: String get() = e.calendarUpdated
    val calendarMonthLabel: String get() = e.calendarMonthLabel
    val calendarWeekdays: List<String> get() = e.calendarWeekdays
    val calendarDayNotes: String get() = e.calendarDayNotes
    val calendarEmptyDay: String get() = e.calendarEmptyDay
    val calendarJournalBtn: String get() = e.calendarJournalBtn
    val calendarJournalOpenBtn: String get() = e.calendarJournalOpenBtn
    val calendarMonthTotal: String get() = e.calendarMonthTotal
    val calendarPrevMonth: String get() = e.calendarPrevMonth
    val calendarNextMonth: String get() = e.calendarNextMonth
    val journalTitle: String get() = e.journalTitle
    val journalSummary: String get() = e.journalSummary
    val journalStreak: String get() = e.journalStreak
    val journalLongestStreak: String get() = e.journalLongestStreak
    val journalCreateBtn: String get() = e.journalCreateBtn
    val journalOpenBtn: String get() = e.journalOpenBtn
    val journalTag: String get() = e.journalTag
    val journalCreatedMsg: String get() = e.journalCreatedMsg
    val backupTitle: String get() = e.backupTitle
    val backupSummary: String get() = e.backupSummary
    val backupExportSection: String get() = e.backupExportSection
    val backupRestoreSection: String get() = e.backupRestoreSection
    val backupExportBtn: String get() = e.backupExportBtn
    val backupShareBtn: String get() = e.backupShareBtn
    val backupPasteLabel: String get() = e.backupPasteLabel
    val backupPasteClipboardBtn: String get() = e.backupPasteClipboardBtn
    val backupValidateOk: String get() = e.backupValidateOk
    val backupValidateFail: String get() = e.backupValidateFail
    val backupMergeBtn: String get() = e.backupMergeBtn
    val backupReplaceBtn: String get() = e.backupReplaceBtn
    val backupReplaceHint: String get() = e.backupReplaceHint
    val backupMergedMsg: String get() = e.backupMergedMsg
    val backupReplacedMsg: String get() = e.backupReplacedMsg
    val backupUndoBtn: String get() = e.backupUndoBtn
    val backupUndoMsg: String get() = e.backupUndoMsg
    val backupSummaryNotes: String get() = e.backupSummaryNotes
    val backupSummaryExtras: String get() = e.backupSummaryExtras
    val colorFilterTitle: String get() = e.colorFilterTitle
    val colorNames: List<String> get() = e.colorNames
    val colorFilterSummary: String get() = e.colorFilterSummary
    val smartTagsTitle: String get() = e.smartTagsTitle
    val smartTagsHint: String get() = e.smartTagsHint
    val aiTitle: String get() = f.aiTitle
    val aiSummary: String get() = f.aiSummary
    val aiTabWrite: String get() = f.aiTabWrite
    val aiTabAsk: String get() = f.aiTabAsk
    val aiTabDiscover: String get() = f.aiTabDiscover
    val aiInputLabel: String get() = f.aiInputLabel
    val aiActionRowLabel: String get() = f.aiActionRowLabel
    val aiRunBtn: String get() = f.aiRunBtn
    val aiSaveAsNote: String get() = f.aiSaveAsNote
    val aiEmptyInput: String get() = f.aiEmptyInput
    val aiResultLabel: String get() = f.aiResultLabel
    val aiResultCopied: String get() = f.aiResultCopied
    val aiResultApplied: String get() = f.aiResultApplied
    val aiSavedAsNote: String get() = f.aiSavedAsNote
    val aiCopyResult: String get() = f.aiCopyResult
    val aiAppendNote: String get() = f.aiAppendNote
    val aiReplaceNote: String get() = f.aiReplaceNote
    val aiSummarize: String get() = f.aiSummarize
    val aiPolish: String get() = f.aiPolish
    val aiExpand: String get() = f.aiExpand
    val aiShorten: String get() = f.aiShorten
    val aiChecklist: String get() = f.aiChecklist
    val aiContinue: String get() = f.aiContinue
    val aiTitleAction: String get() = f.aiTitleAction
    val aiKeywords: String get() = f.aiKeywords
    val aiFormal: String get() = f.aiFormal
    val aiFriendly: String get() = f.aiFriendly
    val aiAskHint: String get() = f.aiAskHint
    val aiAskPlaceholder: String get() = f.aiAskPlaceholder
    val aiAskBtn: String get() = f.aiAskBtn
    val aiAskNoHits: String get() = f.aiAskNoHits
    val aiAskHits: String get() = f.aiAskHits
    val aiAskMatchScore: String get() = f.aiAskMatchScore
    val aiDiscoverOverview: String get() = f.aiDiscoverOverview
    val aiDiscoverNotes: String get() = f.aiDiscoverNotes
    val aiDiscoverWords: String get() = f.aiDiscoverWords
    val aiDiscoverTopics: String get() = f.aiDiscoverTopics
    val aiDiscoverPairs: String get() = f.aiDiscoverPairs
    val aiDailyRecapTitle: String get() = f.aiDailyRecapTitle
    val aiDailyRecapHint: String get() = f.aiDailyRecapHint
    val aiDailyRecapOpen: String get() = f.aiDailyRecapOpen
    val aiDiscoverKeywords: String get() = f.aiDiscoverKeywords
    val aiDiscoverTopicsTitle: String get() = f.aiDiscoverTopicsTitle
    val aiDiscoverPairsTitle: String get() = f.aiDiscoverPairsTitle
    val aiDiscoverNoPairs: String get() = f.aiDiscoverNoPairs
    val aiDiscoverShared: String get() = f.aiDiscoverShared
    val aiEditorEntry: String get() = f.aiEditorEntry
    val aiEditorSheetTitle: String get() = f.aiEditorSheetTitle
    val aiUrlTitle: String get() = f.aiUrlTitle
    val aiUrlSummary: String get() = f.aiUrlSummary
    val aiUrlExampleNote: String get() = f.aiUrlExampleNote
    val aiUrlExampleNew: String get() = f.aiUrlExampleNew
    val aiUrlExampleSearch: String get() = f.aiUrlExampleSearch
    val aiUrlExampleAi: String get() = f.aiUrlExampleAi
    val aiUrlCopyScheme: String get() = f.aiUrlCopyScheme
    val aiUrlCopied: String get() = f.aiUrlCopied
    val aiShareLink: String get() = f.aiShareLink
    val aiShareLinkCopied: String get() = f.aiShareLinkCopied
    val aiUnsupportedLink: String get() = f.aiUnsupportedLink
    val aiDeepLinkOpened: String get() = f.aiDeepLinkOpened

    val v20SectionTitle: String get() = g.v20SectionTitle
    val v20SectionSummary: String get() = g.v20SectionSummary
    val v20Badge: String get() = g.v20Badge
    val homeReviewEntry: String get() = g.homeReviewEntry
    val homeTimelineEntry: String get() = g.homeTimelineEntry
    val homeDigestEntry: String get() = g.homeDigestEntry
    val searchSemanticBtn: String get() = g.searchSemanticBtn
    val searchKeywordBtn: String get() = g.searchKeywordBtn
    val semanticHint: String get() = g.semanticHint
    val semanticResults: String get() = g.semanticResults
    val semanticScore: String get() = g.semanticScore
    val semanticMatched: String get() = g.semanticMatched
    val semanticEmpty: String get() = g.semanticEmpty
    val cardsTitle: String get() = g.cardsTitle
    val reviewSummary: String get() = g.reviewSummary
    val reviewTabStudy: String get() = g.reviewTabStudy
    val reviewTabCards: String get() = g.reviewTabCards
    val reviewDue: String get() = g.reviewDue
    val reviewTodayDone: String get() = g.reviewTodayDone
    val reviewMastered: String get() = g.reviewMastered
    val reviewNewCards: String get() = g.reviewNewCards
    val reviewGenerateBtn: String get() = g.reviewGenerateBtn
    val reviewGenerated: String get() = g.reviewGenerated
    val reviewNoCards: String get() = g.reviewNoCards
    val reviewNoDue: String get() = g.reviewNoDue
    val reviewFrontLabel: String get() = g.reviewFrontLabel
    val reviewBackLabel: String get() = g.reviewBackLabel
    val reviewFlipBtn: String get() = g.reviewFlipBtn
    val reviewSourceLabel: String get() = g.reviewSourceLabel
    val reviewGradeAgain: String get() = g.reviewGradeAgain
    val reviewGradeHard: String get() = g.reviewGradeHard
    val reviewGradeGood: String get() = g.reviewGradeGood
    val reviewGradeEasy: String get() = g.reviewGradeEasy
    val reviewNextInterval: String get() = g.reviewNextInterval
    val reviewDeleteCard: String get() = g.reviewDeleteCard
    val reviewStreak: String get() = g.reviewStreak
    val reviewAllCaughtUp: String get() = g.reviewAllCaughtUp
    val reviewCardCount: String get() = g.reviewCardCount
    val reviewGenerateHint: String get() = g.reviewGenerateHint
    val digestTitle: String get() = g.digestTitle
    val digestSummary: String get() = g.digestSummary
    val digestSelectHint: String get() = g.digestSelectHint
    val digestSelectAll: String get() = g.digestSelectAll
    val digestSelected: String get() = g.digestSelected
    val digestGenerateBtn: String get() = g.digestGenerateBtn
    val digestEmpty: String get() = g.digestEmpty
    val digestOverview: String get() = g.digestOverview
    val digestKeyPoints: String get() = g.digestKeyPoints
    val digestTopics: String get() = g.digestTopics
    val digestKeywords: String get() = g.digestKeywords
    val digestOpenTasks: String get() = g.digestOpenTasks
    val digestTimeline: String get() = g.digestTimeline
    val digestNoTasks: String get() = g.digestNoTasks
    val digestSaveNote: String get() = g.digestSaveNote
    val digestSaved: String get() = g.digestSaved
    val digestCopied: String get() = g.digestCopied
    val digestCopy: String get() = g.digestCopy
    val digestScopeTag: String get() = g.digestScopeTag
    val digestScopeAll: String get() = g.digestScopeAll
    val digestSpan: String get() = g.digestSpan
    val timelineTitle: String get() = g.timelineTitle
    val timelineSummary: String get() = g.timelineSummary
    val timelineFilterAll: String get() = g.timelineFilterAll
    val timelineFilterCreated: String get() = g.timelineFilterCreated
    val timelineFilterEdited: String get() = g.timelineFilterEdited
    val timelineFilterJournal: String get() = g.timelineFilterJournal
    val timelineFilterTasks: String get() = g.timelineFilterTasks
    val timelineCreatedEvent: String get() = g.timelineCreatedEvent
    val timelineEditedEvent: String get() = g.timelineEditedEvent
    val timelineJournalEvent: String get() = g.timelineJournalEvent
    val timelineTaskEvent: String get() = g.timelineTaskEvent
    val timelineToday: String get() = g.timelineToday
    val timelineEmpty: String get() = g.timelineEmpty
    val v20UrlExamples: String get() = g.v20UrlExamples
}

