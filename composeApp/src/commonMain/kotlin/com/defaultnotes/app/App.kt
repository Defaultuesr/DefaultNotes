package com.defaultnotes.app

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.defaultnotes.app.data.NoopPlatformActions
import com.defaultnotes.app.data.NoteStorage
import com.defaultnotes.app.data.PlatformActions
import com.defaultnotes.app.data.currentTimeMillis
import com.defaultnotes.app.data.newId
import com.defaultnotes.app.i18n.LocalAppStrings
import com.defaultnotes.app.i18n.appStrings
import com.defaultnotes.app.i18n.resolveAppLanguage
import com.defaultnotes.app.i18n.stringsFor
import com.defaultnotes.app.i18n.tr
import com.defaultnotes.app.model.AppData
import com.defaultnotes.app.model.AppSettings
import com.defaultnotes.app.model.ImportResult
import com.defaultnotes.app.model.Note
import com.defaultnotes.app.model.NoteFormat
import com.defaultnotes.app.model.NoteTemplate
import com.defaultnotes.app.model.importOfficeOrCsv
import com.defaultnotes.app.model.isTaskLine
import com.defaultnotes.app.model.normalizeOfficeDocument
import com.defaultnotes.app.model.officeToPlainText
import com.defaultnotes.app.model.parseBackup
import com.defaultnotes.app.model.findNoteByWikiTitle
import com.defaultnotes.app.model.purgeExpiredTrash
import com.defaultnotes.app.model.mergeNotesIntoSingle
import com.defaultnotes.app.model.splitNoteByDivider
import com.defaultnotes.app.model.toggleTaskInNote
import com.defaultnotes.app.model.allCategories
import com.defaultnotes.app.model.MAX_SNIPPETS
import com.defaultnotes.app.model.removeSnippet
import com.defaultnotes.app.model.replaceSnippet
import com.defaultnotes.app.model.dailyJournalBody
import com.defaultnotes.app.model.dailyJournalTitle
import com.defaultnotes.app.model.findDailyJournal
import com.defaultnotes.app.model.mergeFullBackup
import com.defaultnotes.app.model.parseFullBackup
import com.defaultnotes.app.model.DeepLinkAction
import com.defaultnotes.app.model.DeepLinkBus
import com.defaultnotes.app.model.REVIEW_LOG_LIMIT
import com.defaultnotes.app.model.ReviewGrade
import com.defaultnotes.app.model.ReviewLog
import com.defaultnotes.app.model.generateReviewCards
import com.defaultnotes.app.model.parseDeepLink
import com.defaultnotes.app.model.scheduleCard
import com.defaultnotes.app.ui.AiAssistantScreen
import com.defaultnotes.app.ui.DigestScreen
import com.defaultnotes.app.ui.AppTheme
import com.defaultnotes.app.ui.BackupScreen
import com.defaultnotes.app.ui.CalendarScreen
import com.defaultnotes.app.ui.DuplicatesScreen
import com.defaultnotes.app.ui.LinkGraphScreen
import com.defaultnotes.app.ui.MochiSettingsScreen
import com.defaultnotes.app.ui.SnippetsScreen
import com.defaultnotes.app.ui.StatsScreen
import com.defaultnotes.app.ui.EditorScreen
import com.defaultnotes.app.ui.HomeScreen
import com.defaultnotes.app.ui.TasksScreen
import com.defaultnotes.app.ui.PinUnlockScreen
import com.defaultnotes.app.ui.OfficeEditorScreen
import com.defaultnotes.app.ui.ReviewScreen
import com.defaultnotes.app.ui.SettingsScreen
import com.defaultnotes.app.ui.TimelineScreen
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val AppJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

@Composable
fun App(
    storage: NoteStorage,
    actions: PlatformActions = NoopPlatformActions,
    onDarkThemeChanged: ((Boolean) -> Unit)? = null,
    initialDeepLink: String? = null,
) {
    var data by remember {
        val persisted = runCatching {
            storage.load()?.let { AppJson.decodeFromString<AppData>(it) }
        }.getOrNull()
        mutableStateOf(persisted ?: createWelcomeData(resolveAppLanguage(AppSettings())))
    }

    LaunchedEffect(data) {
        try {
            storage.save(AppJson.encodeToString(data))
        } catch (_: Throwable) {
            // Keep the in-memory session usable even if persistence is unavailable.
        }
    }

    val settings = data.settings
    val isDark = when (settings.themeMode) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }
    val currentOnDarkThemeChanged by rememberUpdatedState(onDarkThemeChanged)
    LaunchedEffect(isDark) {
        currentOnDarkThemeChanged?.invoke(isDark)
    }

    AppTheme(
        themeMode = settings.themeMode,
        useMaterial3 = settings.uiStyle == 1,
        accentColor = settings.accentColor,
        uiStyle = settings.uiStyle,
    ) {
        val localizedStrings = stringsFor(settings)
        CompositionLocalProvider(LocalAppStrings provides localizedStrings) {
            var unlocked by rememberSaveable { mutableStateOf(data.settings.pinHash.isEmpty()) }
            if (!unlocked && data.settings.pinHash.isNotEmpty()) {
                PinUnlockScreen(
                    expectedHash = data.settings.pinHash,
                    salt = data.settings.pinSalt,
                    onUnlocked = { unlocked = true },
                )
            } else {
                DefaultNotesRoot(
                    data = data,
                    actions = actions,
                    onDataChange = { data = it },
                    initialDeepLink = initialDeepLink,
                )
            }
        }
    }
}

@Composable
private fun DefaultNotesRoot(
    data: AppData,
    actions: PlatformActions,
    onDataChange: (AppData) -> Unit,
    initialDeepLink: String? = null,
) {
    val strings = appStrings()
    LaunchedEffect(Unit) {
        if (data.settings.autoCleanTrash) {
            val cleaned = purgeExpiredTrash(data.notes, currentTimeMillis())
            if (cleaned.size != data.notes.size) onDataChange(data.copy(notes = cleaned))
        }
    }
    var route by rememberSaveable { mutableStateOf("home") }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var rollbackSnapshot by remember { mutableStateOf<AppData?>(null) }
    var homeInitialQuery by rememberSaveable { mutableStateOf("") }
    var homeSemanticMode by rememberSaveable { mutableStateOf(false) }
    var aiInitialTab by rememberSaveable { mutableIntStateOf(0) }
    var aiInitialQuery by rememberSaveable { mutableStateOf("") }

    fun upsertNote(note: Note) {
        val exists = data.notes.any { it.id == note.id }
        val notes = if (exists) {
            data.notes.map { if (it.id == note.id) note else it }
        } else {
            data.notes + note
        }
        onDataChange(data.copy(notes = notes))
    }

    fun handleDeepLink(raw: String) {
        if (raw.isBlank()) return
        when (val link = parseDeepLink(raw)) {
            DeepLinkAction.Home -> {
                selectedTab = 0
                route = "home"
            }

            is DeepLinkAction.NewNote -> {
                val defaultTextFormat = data.settings.defaultFormat.let {
                    if (it.isOffice) NoteFormat.MARKDOWN else it
                }
                val format = link.format ?: defaultTextFormat
                if (link.title != null || link.body != null) {
                    val now = currentTimeMillis()
                    val note = Note(
                        id = newId(),
                        title = link.title?.take(80)?.ifEmpty { strings.untitledNote } ?: strings.untitledNote,
                        content = link.body.orEmpty(),
                        createdAt = now,
                        updatedAt = now,
                        colorIndex = 1,
                        category = "未分类",
                        format = if (format.isOffice) NoteFormat.MARKDOWN else format,
                    )
                    upsertNote(note)
                    route = "editor:${note.id}"
                } else {
                    route = "new:${format.name}"
                }
            }

            is DeepLinkAction.OpenNote -> {
                val target = link.id?.let { id -> data.notes.firstOrNull { it.id == id && !it.isDeleted } }
                    ?: link.title?.let { title -> findNoteByWikiTitle(data.notes, title) }
                if (target != null) {
                    route = "editor:${target.id}"
                } else if (link.title != null) {
                    val now = currentTimeMillis()
                    val note = Note(
                        id = newId(),
                        title = link.title.take(80),
                        content = "",
                        createdAt = now,
                        updatedAt = now,
                        colorIndex = 1,
                        category = "未分类",
                        format = NoteFormat.MARKDOWN,
                    )
                    upsertNote(note)
                    route = "editor:${note.id}"
                }
            }

            is DeepLinkAction.Search -> {
                homeInitialQuery = link.query
                homeSemanticMode = false
                selectedTab = 0
                route = "home"
            }

            is DeepLinkAction.Semantic -> {
                homeInitialQuery = link.query
                homeSemanticMode = true
                selectedTab = 0
                route = "home"
            }

            is DeepLinkAction.AskAi -> {
                aiInitialTab = if (link.query.isBlank()) 0 else 1
                aiInitialQuery = link.query
                route = "ai"
            }

            is DeepLinkAction.Route -> route = link.route
            is DeepLinkAction.ChangeUiStyle -> {
                onDataChange(data.copy(settings = data.settings.copy(uiStyle = link.style)))
            }

            DeepLinkAction.Unsupported -> Unit
        }
    }

    val currentDeepLinkHandler by rememberUpdatedState(::handleDeepLink)
    LaunchedEffect(Unit) {
        DeepLinkBus.links.collect { currentDeepLinkHandler(it) }
    }
    LaunchedEffect(initialDeepLink) {
        if (!initialDeepLink.isNullOrBlank()) handleDeepLink(initialDeepLink)
    }

    fun moveToTrash(note: Note) {
        val now = currentTimeMillis()
        onDataChange(
            data.copy(
                notes = data.notes.map {
                    if (it.id == note.id) it.copy(deletedAt = now, isPinned = false) else it
                },
            ),
        )
    }

    fun restoreNote(note: Note) {
        val now = currentTimeMillis()
        onDataChange(
            data.copy(
                notes = data.notes.map {
                    if (it.id == note.id) it.copy(deletedAt = null, updatedAt = now) else it
                },
            ),
        )
    }

    fun deleteNotePermanently(note: Note) {
        onDataChange(data.copy(notes = data.notes.filterNot { it.id == note.id }))
    }

    fun emptyTrash() {
        onDataChange(data.copy(notes = data.notes.filter { it.deletedAt == null }))
    }

    fun duplicateNote(note: Note) {
        val now = currentTimeMillis()
        val baseTitle = note.title.trim().ifEmpty { strings.untitledNote }
        val copy = note.copy(
            id = newId(),
            title = baseTitle + strings.duplicateSuffix,
            createdAt = now,
            updatedAt = now,
            deletedAt = null,
            isPinned = false,
        )
        onDataChange(data.copy(notes = data.notes + copy))
    }

    fun mergeImported(imported: List<Note>): ImportResult {
        val current = data.notes.toMutableList()
        var added = 0
        var updated = 0
        imported.forEach { raw ->
            val note = if (raw.id.isBlank()) raw.copy(id = newId()) else raw
            val index = current.indexOfFirst { it.id == note.id }
            when {
                index == -1 -> {
                    current.add(note)
                    added++
                }

                note.updatedAt > current[index].updatedAt -> {
                    current[index] = note
                    updated++
                }
            }
        }
        if (added > 0 || updated > 0) {
            onDataChange(data.copy(notes = current))
        }
        return ImportResult(added = added, updated = updated)
    }

    fun importText(text: String, format: NoteFormat): ImportResult {
        val targetFormat = if (format.isOffice) NoteFormat.PLAIN else format
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return ImportResult(error = strings.noContentToImport)
        val lines = trimmed.lines()
        val firstLine = lines.firstOrNull()?.trim().orEmpty()
        val title = firstLine.removePrefix("#").trim().take(48).ifEmpty { strings.importedNoteFallbackTitle }
        val body = if (lines.size > 1) lines.drop(1).joinToString("\n").trim() else trimmed
        val content = if (targetFormat == NoteFormat.CHECKLIST && body.lines().none { isTaskLine(it) }) {
            body.lines().joinToString("\n") { line ->
                if (line.isBlank()) line else "- [ ] ${line.trim()}"
            }
        } else {
            body
        }
        val now = currentTimeMillis()
        val note = Note(
            id = newId(),
            title = title,
            content = content,
            createdAt = now,
            updatedAt = now,
            colorIndex = 1,
            category = "未分类",
            format = targetFormat,
            tags = listOf(strings.importTag),
        )
        onDataChange(data.copy(notes = data.notes + note))
        return ImportResult(added = 1)
    }

    fun importBackup(text: String): ImportResult {
        val parsed = parseBackup(text) ?: return ImportResult(error = strings.backupInvalidMsg)
        val notes = parseFullBackup(text)?.data?.notes ?: parsed.notes
        if (notes.isEmpty()) return ImportResult(error = strings.backupEmptyMsg)
        return mergeImported(notes)
    }

    fun openDailyJournal() {
        val now = currentTimeMillis()
        val existing = findDailyJournal(data.notes, now)
        if (existing != null) {
            route = "editor:${existing.id}"
            return
        }
        val note = Note(
            id = newId(),
            title = dailyJournalTitle(now),
            content = dailyJournalBody(now),
            createdAt = now,
            updatedAt = now,
            colorIndex = 3,
            category = allCategories(data.customCategories).firstOrNull { it == "生活" } ?: "未分类",
            format = NoteFormat.MARKDOWN,
            tags = listOf(strings.journalTag),
        )
        upsertNote(note)
        route = "editor:${note.id}"
    }

    fun launchOfficeImport(onMessage: (String) -> Unit) {
        actions.pickOfficeFile { file ->
            if (file == null) return@pickOfficeFile
            try {
                val imported = importOfficeOrCsv(file.name, file.bytes)
                val now = currentTimeMillis()
                val normalized = normalizeOfficeDocument(imported.format, imported.document)
                val note = Note(
                    id = newId(),
                    title = imported.title,
                    content = officeToPlainText(imported.format, normalized),
                    createdAt = now,
                    updatedAt = now,
                    colorIndex = 3,
                    category = "未分类",
                    format = imported.format,
                    tags = listOf(strings.officeTag),
                    office = normalized,
                )
                upsertNote(note)
                route = "editor:${note.id}"
                onMessage(tr(strings.officeImportedMsg, note.title))
            } catch (e: Throwable) {
                val detail = if (strings.exportLabelCategory.startsWith("分")) {
                    e.message ?: strings.officeInvalidFileHint
                } else {
                    strings.officeInvalidFileHint
                }
                onMessage(tr(strings.officeImportFailed, detail))
            }
        }
    }

    fun openOrCreateWikiLink(linkTitle: String) {
        val clean = linkTitle.trim()
        if (clean.isEmpty()) return
        val existingNote = findNoteByWikiTitle(data.notes, clean)
        if (existingNote != null) {
            route = "editor:${existingNote.id}"
        } else {
            val now = currentTimeMillis()
            val note = Note(
                id = newId(),
                title = clean,
                content = "",
                createdAt = now,
                updatedAt = now,
                colorIndex = 1,
                category = "未分类",
                format = NoteFormat.MARKDOWN,
            )
            onDataChange(data.copy(notes = data.notes + note))
            route = "editor:${note.id}"
        }
    }

    fun createFromTemplate(template: NoteTemplate) {
        val now = currentTimeMillis()
        val note = Note(
            id = newId(),
            title = template.title,
            content = template.content,
            createdAt = now,
            updatedAt = now,
            colorIndex = template.colorIndex,
            category = template.category,
            format = template.format,
            tags = template.tags,
            office = template.office,
        )
        upsertNote(note)
        route = "editor:${note.id}"
    }

    when {
        route == "ai" -> {
            AiAssistantScreen(
                notes = data.notes,
                actions = actions,
                initialTab = aiInitialTab,
                initialQuery = aiInitialQuery,
                onOpenNote = { id -> route = "editor:$id" },
                onSaveNewNote = { title, body ->
                    val now = currentTimeMillis()
                    val note = Note(
                        id = newId(),
                        title = title.ifBlank { strings.untitledNote },
                        content = body,
                        createdAt = now,
                        updatedAt = now,
                        colorIndex = 1,
                        category = "未分类",
                        format = NoteFormat.MARKDOWN,
                    )
                    upsertNote(note)
                    route = "editor:${note.id}"
                },
                onApplyToNote = { id, generated, replace ->
                    val target = data.notes.firstOrNull { it.id == id } ?: return@AiAssistantScreen
                    val now = currentTimeMillis()
                    val nextContent = if (replace) {
                        generated
                    } else {
                        target.content + (if (target.content.isBlank()) "" else "\n\n") + generated
                    }
                    upsertNote(target.copy(content = nextContent, updatedAt = now))
                },
                onBack = { route = "home" },
            )
        }

        route == "review" -> {
            ReviewScreen(
                cards = data.reviewCards,
                logs = data.reviewLogs,
                notes = data.notes,
                onGrade = { card, grade ->
                    val now = currentTimeMillis()
                    val updated = scheduleCard(card, grade, now)
                    onDataChange(
                        data.copy(
                            reviewCards = data.reviewCards.map { if (it.id == card.id) updated else it },
                            reviewLogs = (data.reviewLogs + ReviewLog(card.id, now, grade.code)).takeLast(REVIEW_LOG_LIMIT),
                        ),
                    )
                },
                onGenerate = {
                    val now = currentTimeMillis()
                    val generated = generateReviewCards(data.notes, data.reviewCards, now) { newId() }
                    onDataChange(data.copy(reviewCards = generated))
                },
                onDeleteCard = { id ->
                    onDataChange(data.copy(reviewCards = data.reviewCards.filterNot { it.id == id }))
                },
                onOpenNote = { id -> route = "editor:$id" },
                onBack = { route = "home" },
            )
        }

        route == "digest" -> {
            DigestScreen(
                notes = data.notes,
                actions = actions,
                onSaveNote = { title, body ->
                    val now = currentTimeMillis()
                    val note = Note(
                        id = newId(),
                        title = title,
                        content = body,
                        createdAt = now,
                        updatedAt = now,
                        colorIndex = 1,
                        category = "未分类",
                        format = NoteFormat.MARKDOWN,
                        tags = listOf("汇编"),
                    )
                    upsertNote(note)
                    route = "editor:${note.id}"
                },
                onBack = { route = "home" },
            )
        }

        route == "timeline" -> {
            TimelineScreen(
                notes = data.notes,
                onOpenNote = { id -> route = "editor:$id" },
                onBack = { route = "home" },
            )
        }

        route == "stats" -> {
            StatsScreen(
                notes = data.notes,
                onBack = { route = "home" },
            )
        }

        route == "calendar" -> {
            CalendarScreen(
                notes = data.notes,
                onOpenNote = { id -> route = "editor:$id" },
                onOpenDailyJournal = { openDailyJournal() },
                onBack = { route = "home" },
            )
        }

        route == "backup" -> {
            BackupScreen(
                data = data,
                actions = actions,
                canUndo = rollbackSnapshot != null,
                onMerge = { incoming ->
                    onDataChange(mergeFullBackup(data, incoming))
                    rollbackSnapshot = null
                },
                onReplace = { incoming ->
                    rollbackSnapshot = data
                    onDataChange(incoming.copy())
                },
                onUndo = {
                    rollbackSnapshot?.let { snapshot ->
                        onDataChange(snapshot)
                        rollbackSnapshot = null
                    }
                },
                onBack = { route = "home" },
            )
        }

        route == "settings" && data.settings.uiStyle == 2 -> {
            MochiSettingsScreen(
                settings = data.settings,
                notes = data.notes,
                customCategories = data.customCategories,
                onSettingsChange = { onDataChange(data.copy(settings = it)) },
                onCustomCategoriesChange = { onDataChange(data.copy(customCategories = it)) },
                onOpenStats = { route = "stats" },
                onOpenGraph = { route = "graph" },
                onOpenDuplicates = { route = "duplicates" },
                onOpenSnippets = { route = "snippets" },
                onOpenCalendar = { route = "calendar" },
                onOpenBackup = { route = "backup" },
                onOpenDailyJournal = { openDailyJournal() },
                onOpenAi = { aiInitialTab = 0; aiInitialQuery = ""; route = "ai" },
                onBack = { route = "home" },
            )
        }

        route == "settings" -> {
            SettingsScreen(
                settings = data.settings,
                notes = data.notes,
                actions = actions,
                onSettingsChange = { onDataChange(data.copy(settings = it)) },
                onEmptyTrash = { emptyTrash() },
                onImportText = { text, format -> importText(text, format) },
                onImportBackup = { text -> importBackup(text) },
                onImportOffice = { callback -> launchOfficeImport(callback) },
                onNotesChange = { onDataChange(data.copy(notes = it)) },
                customCategories = data.customCategories,
                customTemplates = data.customTemplates,
                snippets = data.snippets,
                reviewCards = data.reviewCards,
                reviewLogs = data.reviewLogs,
                onCustomCategoriesChange = { onDataChange(data.copy(customCategories = it)) },
                onOpenStats = { route = "stats" },
                onOpenGraph = { route = "graph" },
                onOpenDuplicates = { route = "duplicates" },
                onOpenSnippets = { route = "snippets" },
                onOpenCalendar = { route = "calendar" },
                onOpenBackup = { route = "backup" },
                onOpenDailyJournal = { openDailyJournal() },
                onOpenAi = { aiInitialTab = 0; aiInitialQuery = ""; route = "ai" },
                onOpenReview = { route = "review" },
                onOpenTimeline = { route = "timeline" },
                onOpenDigest = { route = "digest" },
                onBack = { route = "home" },
            )
        }

        route == "graph" -> {
            LinkGraphScreen(
                notes = data.notes,
                onOpenNote = { id -> route = "editor:$id" },
                onBack = { route = "home" },
            )
        }

        route == "duplicates" -> {
            DuplicatesScreen(
                notes = data.notes,
                onMergeGroup = { ids ->
                    val selected = ids.mapNotNull { id -> data.notes.firstOrNull { it.id == id } }
                    val merged = mergeNotesIntoSingle(selected, currentTimeMillis(), newId(), strings.untitledNote)
                    if (merged != null) {
                        onDataChange(data.copy(notes = data.notes.filterNot { it.id in ids } + merged))
                    }
                },
                onTrashNotes = { ids ->
                    val now = currentTimeMillis()
                    onDataChange(data.copy(notes = data.notes.map {
                        if (it.id in ids) it.copy(deletedAt = now, updatedAt = now) else it
                    }))
                },
                onOpenNote = { id -> route = "editor:$id" },
                onBack = { route = "home" },
            )
        }

        route == "snippets" -> {
            SnippetsScreen(
                snippets = data.snippets,
                onSaveSnippet = { snippet ->
                    val exists = data.snippets.any { it.id == snippet.id }
                    val updated = if (exists) replaceSnippet(data.snippets, snippet) else data.snippets + snippet
                    onDataChange(data.copy(snippets = updated.takeLast(MAX_SNIPPETS)))
                },
                onDeleteSnippet = { id ->
                    onDataChange(data.copy(snippets = removeSnippet(data.snippets, id)))
                },
                onBack = { route = "home" },
            )
        }

        route == "tasks" -> {
            TasksScreen(
                notes = data.notes,
                onToggleTask = { noteId, lineIndex ->
                    val target = data.notes.firstOrNull { it.id == noteId }
                    if (target != null) {
                        val updated = toggleTaskInNote(target, lineIndex, currentTimeMillis())
                        if (updated != target) {
                            onDataChange(data.copy(notes = data.notes.map { if (it.id == noteId) updated else it }))
                        }
                    }
                },
                onOpenNote = { id -> route = "editor:$id" },
                onBack = { route = "home" },
            )
        }

        route.startsWith("editor:") || route.startsWith("new:") -> {
            val isNew = route.startsWith("new:")
            val rawId = if (isNew) route.removePrefix("new:") else route.removePrefix("editor:")
            val existing = if (isNew) null else data.notes.firstOrNull { it.id == rawId }
            if (!isNew && existing == null) {
                LaunchedEffect(rawId) { route = "home" }
            } else {
                key(route) {
                val initialFormat = if (isNew) {
                    runCatching { NoteFormat.valueOf(rawId) }.getOrNull()
                } else {
                    existing?.format
                }
                val defaultTextFormat = data.settings.defaultFormat.let {
                    if (it.isOffice) NoteFormat.MARKDOWN else it
                }
                val safeFormat = initialFormat ?: defaultTextFormat
                if (safeFormat.isOffice) {
                    OfficeEditorScreen(
                        existing = existing,
                        format = safeFormat,
                        showCharCount = data.settings.showCharCount,
                        fontScale = data.settings.fontScale,
                        actions = actions,
                        onSave = { upsertNote(it) },
                        onDelete = { moveToTrash(it) },
                        onDuplicate = { duplicateNote(it) },
                        onBack = { route = "home" },
                    )
                } else {
                    EditorScreen(
                        existing = existing,
                        defaultFormat = safeFormat,
                        showCharCount = data.settings.showCharCount,
                        fontScale = data.settings.fontScale,
                        actions = actions,
                        onSave = { upsertNote(it) },
                        onDelete = { moveToTrash(it) },
                        onDuplicate = { duplicateNote(it) },
                        onBack = { route = "home" },
                        allNotes = data.notes,
                        onOpenNoteById = { id -> route = "editor:$id" },
                        onOpenWikiLink = { link -> openOrCreateWikiLink(link) },
                        onSaveCustomTemplate = { tpl ->
                            onDataChange(data.copy(customTemplates = (data.customTemplates + tpl).takeLast(20)))
                        },
                            onSplitCurrentNote = { note ->
                                val now = currentTimeMillis()
                                val ids = List(16) { newId() }
                                val parts = splitNoteByDivider(note, now, ids, strings.untitledNote)
                                if (parts.isEmpty()) {
                                    false
                                } else {
                                    onDataChange(data.copy(notes = data.notes + parts))
                                    route = "editor:${parts.first().id}"
                                    true
                                }
                            },
                            categories = allCategories(data.customCategories),
                            snippets = data.snippets,
                            focusGoalWords = data.settings.focusGoalWords,
                            focusMinutes = data.settings.focusMinutes,
                            onManageSnippets = { route = "snippets" },
                        )
                }
                }
            }
        }

        else -> {
            HomeScreen(
                notes = data.notes,
                settings = data.settings,
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
                onOpenNote = { route = "editor:${it.id}" },
                onNewNote = { route = "new:${data.settings.defaultFormat.name}" },
                onCreateFormat = { format -> route = "new:${format.name}" },
                onCreateTemplate = { template -> createFromTemplate(template) },
                onImportOffice = { callback -> launchOfficeImport(callback) },
                onOpenSettings = { route = "settings" },
                onRestore = { restoreNote(it) },
                onDeletePermanently = { deleteNotePermanently(it) },
                onEmptyTrash = { emptyTrash() },
                onSortModeChange = { onDataChange(data.copy(settings = data.settings.copy(sortMode = it))) },
                onBatchNotesChange = { updated -> onDataChange(data.copy(notes = updated)) },
                onBatchShare = { text -> actions.shareText("DefaultNotes", text) },
                onOpenTasks = { route = "tasks" },
                onMergeSelected = { selected ->
                    val merged = mergeNotesIntoSingle(selected, currentTimeMillis(), newId(), strings.untitledNote)
                    if (merged != null) {
                        onDataChange(data.copy(notes = data.notes + merged))
                        route = "editor:${merged.id}"
                    }
                },
                customTemplates = data.customTemplates,
                onCreateCustomTemplate = { tpl ->
                    val now = currentTimeMillis()
                    val note = Note(
                        id = newId(),
                        title = tpl.title,
                        content = tpl.content,
                        createdAt = now,
                        updatedAt = now,
                        colorIndex = 1,
                        category = tpl.category,
                        format = tpl.format,
                    )
                    upsertNote(note)
                    route = "editor:${note.id}"
                },
                onDeleteCustomTemplate = { id ->
                    onDataChange(data.copy(customTemplates = data.customTemplates.filterNot { it.id == id }))
                },
                categories = allCategories(data.customCategories),
                onOpenStats = { route = "stats" },
                onOpenGraph = { route = "graph" },
                onOpenCalendar = { route = "calendar" },
                onOpenDailyJournal = { openDailyJournal() },
                onOpenAi = { aiInitialTab = 0; aiInitialQuery = ""; route = "ai" },
                onOpenReview = { route = "review" },
                onOpenTimeline = { route = "timeline" },
                onOpenDigest = { route = "digest" },
                initialQuery = homeInitialQuery,
                initialSemantic = homeSemanticMode,
            )
        }
    }
}
