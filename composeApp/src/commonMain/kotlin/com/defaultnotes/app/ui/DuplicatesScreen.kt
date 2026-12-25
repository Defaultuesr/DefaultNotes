package com.defaultnotes.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.defaultnotes.app.i18n.appStrings
import com.defaultnotes.app.i18n.tr
import com.defaultnotes.app.model.Note
import com.defaultnotes.app.model.SimilarNoteGroup
import com.defaultnotes.app.model.findSimilarNoteGroups
import com.defaultnotes.app.model.formatSimilarityPercent
import com.defaultnotes.app.model.similarityLabel

@Composable
fun DuplicatesScreen(
    notes: List<Note>,
    onMergeGroup: (List<String>) -> Unit,
    onTrashNotes: (List<String>) -> Unit,
    onOpenNote: (String) -> Unit,
    onBack: () -> Unit,
) {
    val strings = appStrings()
    val palette = appColors()
    val styles = appTextStyles()
    val groups = remember(notes) { findSimilarNoteGroups(notes) }
    val byId = remember(notes) { notes.associateBy { it.id } }
    var excluded by remember { mutableStateOf<Set<String>>(emptySet()) }

    AppScaffold(
        topBar = {
            AppSmallTopBar(
                title = strings.dupTitle,
                navigationIcon = {
                    AppIconButton(onClick = onBack) {
                        AppIcon(imageVector = AppIcons.Back, contentDescription = strings.back)
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                AppText(text = strings.dupSummary, style = styles.body2, color = palette.onSurfaceVariant)
            }
            if (groups.isEmpty()) {
                item {
                    AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                        AppText(
                            text = strings.dupEmpty,
                            style = styles.main,
                            color = palette.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 22.dp),
                        )
                    }
                }
            }
            groups.forEachIndexed { gi, group ->
                item(key = "group-$gi") {
                    DuplicateGroupCard(
                        group = group,
                        byId = byId,
                        excluded = excluded,
                        onToggle = { id ->
                            excluded = if (id in excluded) excluded - id else excluded + id
                        },
                        onOpenNote = onOpenNote,
                        onMerge = {
                            val keep = group.noteIds.filter { it !in excluded }
                            if (keep.size >= 2) onMergeGroup(keep)
                        },
                        onTrash = {
                            val drop = group.noteIds.filter { it !in excluded }
                            if (drop.isNotEmpty()) onTrashNotes(drop)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun DuplicateGroupCard(
    group: SimilarNoteGroup,
    byId: Map<String, Note>,
    excluded: Set<String>,
    onToggle: (String) -> Unit,
    onOpenNote: (String) -> Unit,
    onMerge: () -> Unit,
    onTrash: () -> Unit,
) {
    val strings = appStrings()
    val palette = appColors()
    val styles = appTextStyles()
    val selectedCount = group.noteIds.count { it !in excluded }
    AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppText(
                text = tr(strings.dupSimilarity, formatSimilarityPercent(group.maxSimilarity)),
                style = styles.title4.copy(fontWeight = FontWeight.Bold),
                color = palette.primary,
                modifier = Modifier.weight(1f),
            )
            AppText(
                text = similarityLabel(group.maxSimilarity),
                style = styles.body2,
                color = palette.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(10.dp))
        group.noteIds.forEach { id ->
            val note = byId[id] ?: return@forEach
            val checked = id !in excluded
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle(id) }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppSwitch(checked = checked, onCheckedChange = { onToggle(id) })
                Spacer(Modifier.height(4.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpenNote(id) }
                        .padding(start = 10.dp),
                ) {
                    AppText(text = note.displayTitle, style = styles.main, color = palette.onSurface, maxLines = 1)
                    AppText(
                        text = note.preview,
                        style = styles.body2,
                        color = palette.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }
        AppDivider()
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppButton(
                onClick = onMerge,
                enabled = selectedCount >= 2,
                primary = true,
                modifier = Modifier.weight(1f),
            ) {
                AppText(text = strings.dupMergeBtn, color = palette.onPrimary, maxLines = 1)
            }
            AppButton(
                onClick = onTrash,
                enabled = selectedCount >= 1 && selectedCount < group.noteIds.size,
                modifier = Modifier.weight(1f),
            ) {
                AppText(text = strings.dupDeleteBtn, color = palette.onSurface, maxLines = 1)
            }
        }
    }
}
