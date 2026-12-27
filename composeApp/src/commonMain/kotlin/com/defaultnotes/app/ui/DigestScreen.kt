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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.defaultnotes.app.data.currentTimeMillis
import com.defaultnotes.app.i18n.appStrings
import com.defaultnotes.app.i18n.tr
import com.defaultnotes.app.model.DigestReport
import com.defaultnotes.app.model.Note
import com.defaultnotes.app.model.buildDigest
import com.defaultnotes.app.model.buildDigest
import com.defaultnotes.app.model.collectTagCounts

@Composable
fun DigestScreen(
    notes: List<Note>,
    actions: PlatformActions,
    onSaveNote: (String, String) -> Unit,
    onBack: () -> Unit,
    initialSelected: Set<String> = emptySet(),
    initialReport: DigestReport? = null,
) {
    val strings = appStrings()
    val palette = appColors()
    val styles = appTextStyles()
    var tagFilter by remember { mutableStateOf<String?>(null) }
    var selected by remember { mutableStateOf(initialSelected) }
    var report by remember { mutableStateOf<DigestReport?>(initialReport) }

    val active = remember(notes) { notes.filter { !it.isDeleted } }
    val tagCounts = remember(active) { collectTagCounts(active) }
    val visible = remember(active, tagFilter) {
        if (tagFilter == null) active
        else active.filter { note -> note.tags.any { it.equals(tagFilter, ignoreCase = true) } }
    }
    val selectedNotes = remember(active, selected) { active.filter { it.id in selected } }

    val navEventState = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(state = navEventState, isBackEnabled = true, onBackCompleted = onBack)

    AppScaffold(
        topBar = {
            AppSmallTopBar(
                title = strings.digestTitle + " · " + strings.v20Badge,
                navigationIcon = {
                    AppIconButton(onClick = onBack) {
                        AppIcon(imageVector = AppIcons.Back, contentDescription = strings.back)
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (report != null) {
                val value = report!!
                item {
                    AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                        AppText(text = strings.digestOverview, style = styles.footnote2, color = palette.primary)
                        Spacer(Modifier.height(4.dp))
                        AppText(
                            text = tr(strings.digestSelected, value.noteCount) + " · " + tr(strings.charCountSuffix, value.totalChars)
                                + " · " + tr(strings.digestSpan, value.spanDays),
                            style = styles.body2,
                            color = palette.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppButton(
                                onClick = {
                                    onSaveNote(strings.digestTitle, value.markdown)
                                    report = null
                                    selected = emptySet()
                                },
                                primary = true,
                                modifier = Modifier.weight(1f),
                            ) {
                                AppText(text = strings.digestSaveNote, style = styles.button)
                            }
                            AppButton(
                                onClick = {
                                    actions.copyText(value.markdown)
                                    report = null
                                },
                                modifier = Modifier.weight(1f),
                            ) {
                                AppText(text = strings.digestCopy, style = styles.button)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        AppTextButton(text = strings.back, onClick = { report = null })
                    }
                }
                if (value.points.isNotEmpty()) {
                    item { AppSectionTitle(text = strings.digestKeyPoints) }
                    items(value.points, key = { it.noteId }) { point ->
                        AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 14.dp) {
                            AppText(text = point.title, style = styles.title4)
                            Spacer(Modifier.height(4.dp))
                            AppText(text = point.summary, style = styles.body2, color = palette.onSurfaceVariant)
                        }
                    }
                }
                if (value.keywords.isNotEmpty()) {
                    item {
                        AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 14.dp) {
                            AppText(text = strings.digestKeywords, style = styles.title4)
                            Spacer(Modifier.height(6.dp))
                            AppText(text = value.keywords.joinToString(" · "), style = styles.body2, color = palette.primary)
                        }
                    }
                }
                if (value.topics.isNotEmpty()) {
                    item { AppSectionTitle(text = strings.digestTopics) }
                    items(value.topics, key = { it.label }) { cluster ->
                        AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 14.dp) {
                            AppText(text = cluster.label, style = styles.title4)
                            Spacer(Modifier.height(4.dp))
                            AppText(
                                text = cluster.titles.joinToString("、"),
                                style = styles.body2,
                                color = palette.onSurfaceVariant,
                            )
                        }
                    }
                }
                item { AppSectionTitle(text = strings.digestOpenTasks) }
                if (value.openTasks.isEmpty()) {
                    item {
                        AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 14.dp) {
                            AppText(text = strings.digestNoTasks, style = styles.body2, color = palette.onSurfaceVariant)
                        }
                    }
                } else {
                    items(value.openTasks.take(10), key = { "${it.noteId}|${it.text}" }) { task ->
                        AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 14.dp) {
                            AppText(text = "☐ " + task.text, style = styles.body2)
                            Spacer(Modifier.height(2.dp))
                            AppText(text = task.title, style = styles.footnote2, color = palette.onSurfaceVariant)
                        }
                    }
                }
                item { AppSectionTitle(text = strings.digestTimeline) }
                items(value.timeline.take(8), key = { "${it.noteId}|${it.at}|${it.created}" }) { entry ->
                    AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 14.dp) {
                        AppText(
                            text = entry.at.let { com.defaultnotes.app.data.platformFormatTime(it) } + " · " + entry.title,
                            style = styles.body2,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            } else {
                item {
                    AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                        AppText(text = strings.digestSummary, style = styles.body2, color = palette.onSurfaceVariant)
                        Spacer(Modifier.height(6.dp))
                        AppText(text = strings.digestSelectHint, style = styles.footnote2, color = palette.onSurfaceVariant)
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppButton(
                                onClick = { selected = visible.map { it.id }.toSet() },
                                modifier = Modifier.weight(1f),
                            ) {
                                AppText(text = strings.digestSelectAll, style = styles.button)
                            }
                            AppButton(
                                onClick = {
                                    if (selectedNotes.isNotEmpty()) report = buildDigest(selectedNotes, currentTimeMillis())
                                },
                                enabled = selectedNotes.isNotEmpty(),
                                primary = true,
                                modifier = Modifier.weight(1f),
                            ) {
                                AppText(text = strings.digestGenerateBtn + " (" + selectedNotes.size + ")", style = styles.button)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        AppText(
                            text = tr(strings.digestSelected, selectedNotes.size),
                            style = styles.footnote2,
                            color = palette.primary,
                        )
                    }
                }
                item {
                    val options = listOf<String?>(null) + tagCounts.take(8).map { it.first }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        options.forEach { tag ->
                            val label = tag ?: strings.digestScopeAll
                            MuiChip(
                                text = label,
                                selected = tagFilter == tag,
                                onClick = { tagFilter = tag },
                            )
                        }
                    }
                }
                items(visible, key = { it.id }) { note ->
                    val isSelected = note.id in selected
                    AppCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 14.dp,
                        onClick = {
                            selected = if (isSelected) selected - note.id else selected + note.id
                        },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            AppIcon(
                                imageVector = if (isSelected) AppIcons.Check else AppIcons.Add,
                                contentDescription = null,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                AppText(text = note.displayTitle, style = styles.title4, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Spacer(Modifier.height(2.dp))
                                AppText(
                                    text = note.preview,
                                    style = styles.footnote2,
                                    color = palette.onSurfaceVariant,
                                    maxLines = 2,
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
