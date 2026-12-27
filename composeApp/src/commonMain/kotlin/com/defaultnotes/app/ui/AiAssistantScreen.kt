package com.defaultnotes.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.defaultnotes.app.data.PlatformActions
import com.defaultnotes.app.i18n.appStrings
import com.defaultnotes.app.i18n.tr
import com.defaultnotes.app.model.AiAction
import com.defaultnotes.app.model.AiGenerated
import com.defaultnotes.app.model.Note
import com.defaultnotes.app.model.aiApplyAction
import com.defaultnotes.app.model.aiDailyRecap
import com.defaultnotes.app.model.aiOverview
import com.defaultnotes.app.model.aiRelatedNotes
import com.defaultnotes.app.model.aiSearchNotes
import com.defaultnotes.app.model.aiTopicClusters
import com.defaultnotes.app.model.formatSimilarityPercent

private val AiActions = listOf(
    AiAction.SUMMARIZE, AiAction.POLISH, AiAction.EXPAND, AiAction.SHORTEN,
    AiAction.CHECKLIST, AiAction.CONTINUE, AiAction.TITLE, AiAction.KEYWORDS,
    AiAction.FORMAL, AiAction.FRIENDLY,
)

@Composable
private fun aiActionLabel(action: AiAction): String {
    val s = appStrings()
    return when (action) {
        AiAction.SUMMARIZE -> s.aiSummarize
        AiAction.POLISH -> s.aiPolish
        AiAction.EXPAND -> s.aiExpand
        AiAction.SHORTEN -> s.aiShorten
        AiAction.CHECKLIST -> s.aiChecklist
        AiAction.CONTINUE -> s.aiContinue
        AiAction.TITLE -> s.aiTitleAction
        AiAction.KEYWORDS -> s.aiKeywords
        AiAction.FORMAL -> s.aiFormal
        AiAction.FRIENDLY -> s.aiFriendly
    }
}

@Composable
fun AiAssistantScreen(
    notes: List<Note>,
    actions: PlatformActions,
    initialTab: Int = 0,
    initialQuery: String = "",
    initialText: String = "",
    initialTitle: String = "",
    initialNoteId: String? = null,
    onOpenNote: (String) -> Unit,
    onSaveNewNote: (String, String) -> Unit,
    onApplyToNote: (String, String, Boolean) -> Unit = { _, _, _ -> },
    onBack: () -> Unit,
) {
    val strings = appStrings()
    val palette = appColors()
    val styles = appTextStyles()
    var tab by remember { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    var text by remember { mutableStateOf(initialText) }
    var noteTitle by remember { mutableStateOf(initialTitle) }
    var result by remember { mutableStateOf<AiGenerated?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var askQuery by remember { mutableStateOf(initialQuery) }
    var askSubmitted by remember { mutableStateOf(initialQuery.isNotBlank()) }
    val askHits = remember(notes, askQuery, askSubmitted) {
        if (askSubmitted) aiSearchNotes(notes, askQuery) else emptyList()
    }
    val overview = remember(notes) { aiOverview(notes) }
    val recap = remember(notes) { aiDailyRecap(notes, com.defaultnotes.app.data.currentTimeMillis()) }
    val clusters = remember(notes) { aiTopicClusters(notes) }
    val pairs = remember(notes) { aiRelatedNotes(notes) }

    val navEventState = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(state = navEventState, isBackEnabled = true, onBackCompleted = onBack)

    val tabs = listOf(strings.aiTabWrite, strings.aiTabAsk, strings.aiTabDiscover)

    AppScaffold(
        topBar = {
            Column {
                AppSmallTopBar(
                    title = strings.aiTitle,
                    navigationIcon = {
                        AppIconButton(onClick = onBack) {
                            AppIcon(imageVector = AppIcons.Back, contentDescription = strings.back)
                        }
                    },
                )
                if (isMuiStyle()) {
                    MuiTabs(tabs = tabs, selectedTabIndex = tab, onTabSelected = { tab = it })
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        tabs.forEachIndexed { index, label ->
                            AppButton(
                                onClick = { tab = index },
                                primary = tab == index,
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            ) {
                                AppText(text = label, style = styles.footnote1, maxLines = 1)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 28.dp, top = 12.dp),
        ) {
            if (tab == 0) {
                item {
                    AppText(
                        text = strings.aiSummary,
                        style = styles.body2,
                        color = palette.onSurfaceVariant,
                    )
                }
                item {
                    AppCard {
                        AppSectionTitle(text = strings.aiInputLabel)
                        Spacer(Modifier.height(6.dp))
                        AppTextField(
                            value = text,
                            onValueChange = { text = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = strings.aiInputLabel,
                            minLines = 4,
                            maxLines = 10,
                        )
                        Spacer(Modifier.height(10.dp))
                        AppText(
                            text = strings.aiActionRowLabel,
                            style = styles.footnote1,
                            color = palette.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(8.dp))
                        AiActions.chunked(3).forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                row.forEach { action ->
                                    MuiChip(
                                        text = aiActionLabel(action),
                                        modifier = Modifier.weight(1f),
                                        selected = result?.action == action,
                                        outlined = result?.action != action,
                                        onClick = {
                                            val generated = aiApplyAction(text, action, noteTitle)
                                            result = generated
                                            notice = if (generated.isEmpty) strings.aiEmptyInput else null
                                        },
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AppButton(
                                onClick = {
                                    val action = result?.action ?: AiAction.SUMMARIZE
                                    val generated = aiApplyAction(text, action, noteTitle)
                                    result = generated
                                    notice = if (generated.isEmpty) strings.aiEmptyInput else null
                                },
                                primary = true,
                                modifier = Modifier.weight(1f),
                            ) {
                                AppText(strings.aiRunBtn, style = styles.button)
                            }
                            if (initialNoteId != null) {
                                AppButton(
                                    onClick = {
                                        val title = aiApplyAction(text, AiAction.TITLE, noteTitle).output
                                        onSaveNewNote(title, text)
                                        notice = strings.aiSavedAsNote
                                    },
                                    enabled = text.isNotBlank(),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    AppText(strings.aiSaveAsNote, style = styles.button, maxLines = 1)
                                }
                            }
                        }
                    }
                }
                if (notice != null) {
                    item {
                        AppText(text = notice!!, style = styles.body2, color = palette.error)
                    }
                }
                if (result != null && result!!.output.isNotEmpty()) {
                    item {
                        AppCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AppSectionTitle(
                                    text = "${aiActionLabel(result!!.action)} · ${strings.aiResultLabel}",
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            AppText(text = result!!.output, style = styles.paragraph)
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                AppButton(
                                    onClick = {
                                        actions.copyText(result!!.output)
                                        notice = strings.aiResultCopied
                                    },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                ) {
                                    AppText(strings.aiCopyResult, style = styles.footnote1, maxLines = 1)
                                }
                                if (initialNoteId != null) {
                                    AppButton(
                                        onClick = {
                                            onApplyToNote(initialNoteId, result!!.output, false)
                                            notice = strings.aiResultApplied
                                        },
                                        primary = true,
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    ) {
                                        AppText(strings.aiAppendNote, style = styles.footnote1, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (tab == 1) {
                item {
                    AppText(text = strings.aiAskHint, style = styles.body2, color = palette.onSurfaceVariant)
                }
                item {
                    AppCard {
                        AppTextField(
                            value = askQuery,
                            onValueChange = { askQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = strings.aiAskPlaceholder,
                            singleLine = true,
                        )
                        Spacer(Modifier.height(10.dp))
                        AppButton(
                            onClick = { askSubmitted = askQuery.isNotBlank() },
                            primary = true,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            AppText(strings.aiAskBtn, style = styles.button)
                        }
                    }
                }
                if (askSubmitted) {
                    item {
                        AppText(
                            text = if (askHits.isEmpty()) strings.aiAskNoHits else tr(strings.aiAskHits, askHits.size),
                            style = styles.footnote1,
                            color = palette.onSurfaceVariant,
                        )
                    }
                }
                items(askHits, key = { it.noteId }) { hit ->
                    AppCard(onClick = { onOpenNote(hit.noteId) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AppText(
                                text = hit.title,
                                style = styles.title4,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.width(8.dp))
                            AppText(
                                text = tr(strings.aiAskMatchScore, formatSimilarityPercent(hit.score / 16f)),
                                style = styles.footnote2,
                                color = palette.primary,
                                maxLines = 1,
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        AppText(
                            text = hit.snippet,
                            style = styles.body2,
                            color = palette.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (hit.matchedTerms.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                hit.matchedTerms.take(4).forEach { term ->
                                    MuiChip(text = term, outlined = true)
                                }
                            }
                        }
                    }
                }
            }

            if (tab == 2) {
                item {
                    AppSectionTitle(text = strings.aiDiscoverOverview)
                    Spacer(Modifier.height(4.dp))
                    AppCard {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricCell(tr(strings.aiDiscoverNotes, overview.activeNotes), strings.navNotes, Modifier.weight(1f))
                            MetricCell(tr(strings.aiDiscoverWords, overview.totalWords), strings.aiResultLabel, Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricCell(tr(strings.aiDiscoverTopics, overview.topicCount), strings.aiDiscoverTopicsTitle, Modifier.weight(1f))
                            MetricCell(tr(strings.aiDiscoverPairs, overview.relatedPairCount), strings.aiDiscoverPairsTitle, Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(10.dp))
                        AppText(text = strings.aiDailyRecapTitle, style = styles.title4, color = palette.primary)
                        Spacer(Modifier.height(4.dp))
                        AppText(text = recap.suggestion, style = styles.body2)
                    }
                }
                if (overview.topKeywords.isNotEmpty()) {
                    item {
                        AppSectionTitle(text = strings.aiDiscoverKeywords)
                        AppCard {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                overview.topKeywords.take(8).forEach { kw -> MuiChip(text = kw) }
                            }
                        }
                    }
                }
                if (clusters.isNotEmpty()) {
                    item { AppSectionTitle(text = strings.aiDiscoverTopicsTitle) }
                    items(clusters.take(5), key = { it.label }) { cluster ->
                        AppCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AppText(text = cluster.label, style = styles.title4, modifier = Modifier.weight(1f))
                                AppText(text = "${cluster.noteIds.size}", style = styles.footnote1, color = palette.primary)
                            }
                            Spacer(Modifier.height(6.dp))
                            AppText(
                                text = cluster.titles.take(3).joinToString(" · "),
                                style = styles.body2,
                                color = palette.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                item { AppSectionTitle(text = strings.aiDiscoverPairsTitle) }
                if (pairs.isEmpty()) {
                    item {
                        AppText(text = strings.aiDiscoverNoPairs, style = styles.body2, color = palette.onSurfaceVariant)
                    }
                } else {
                    items(pairs.take(10)) { pair ->
                        AppCard(onClick = { onOpenNote(pair.firstId) }) {
                            AppText(
                                text = "${pair.firstTitle} ↔ ${pair.secondTitle}",
                                style = styles.title4,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AppText(
                                    text = formatSimilarityPercent(pair.score),
                                    style = styles.footnote1,
                                    color = palette.primary,
                                )
                                if (pair.sharedKeywords.isNotEmpty()) {
                                    Spacer(Modifier.width(8.dp))
                                    AppText(
                                        text = tr(strings.aiDiscoverShared, pair.sharedKeywords.joinToString("、")),
                                        style = styles.footnote2,
                                        color = palette.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCell(value: String, label: String, modifier: Modifier = Modifier) {
    val styles = appTextStyles()
    val palette = appColors()
    AppCard(modifier = modifier, contentPadding = PaddingValues(12.dp)) {
        AppText(text = value, style = styles.title3, color = palette.primary, maxLines = 1)
        Spacer(Modifier.height(2.dp))
        AppText(text = label, style = styles.footnote2, color = palette.onSurfaceVariant, maxLines = 1)
    }
}
