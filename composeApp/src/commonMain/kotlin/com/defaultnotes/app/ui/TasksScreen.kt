package com.defaultnotes.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.defaultnotes.app.i18n.appStrings
import com.defaultnotes.app.i18n.tr
import com.defaultnotes.app.model.Note
import com.defaultnotes.app.model.collectTasks
import com.defaultnotes.app.model.taskProgress
import kotlinx.coroutines.launch

/**
 * Cross-note task center: aggregates all checklist items from notes,
 * allows toggling directly (writes back to the source note) and jumping to it.
 */
@Composable
fun TasksScreen(
    notes: List<Note>,
    onToggleTask: (noteId: String, lineIndex: Int) -> Unit,
    onOpenNote: (String) -> Unit,
    onBack: () -> Unit,
) {
    val strings = appStrings()
    val palette = appColors()
    val styles = appTextStyles()
    var filter by rememberSaveable { mutableIntStateOf(0) }
    val snackbarHostState = rememberAppSnackbarHostState()
    val scope = rememberCoroutineScope()

    val navEventState = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(
        state = navEventState,
        isBackEnabled = true,
        onBackCompleted = onBack,
    )

    val tasks = remember(notes, filter) { collectTasks(notes, filter) }
    val progress = remember(notes) { taskProgress(notes) }

    AppScaffold(
        topBar = {
            AppSmallTopBar(
                title = strings.tasksCenterTitle,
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
            AppText(
                text = strings.tasksCenterSummary,
                style = styles.footnote2,
                color = palette.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))

            AppCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(18.dp),
            ) {
                AppText(
                    text = tr(strings.tasksProgressSummary, progress.first, progress.second, progress.third),
                    style = styles.title4,
                    color = palette.onSurface,
                )
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(palette.surfaceVariant.copy(alpha = 0.6f)),
                ) {
                    if (progress.third > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress.third / 100f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(50))
                                .background(palette.primary),
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TaskFilterChip(
                    label = strings.all,
                    selected = filter == 0,
                    onClick = { filter = 0 },
                    modifier = Modifier.weight(1f),
                )
                TaskFilterChip(
                    label = strings.tasksFilterOpen,
                    selected = filter == 1,
                    onClick = { filter = 1 },
                    modifier = Modifier.weight(1f),
                )
                TaskFilterChip(
                    label = strings.tasksFilterDone,
                    selected = filter == 2,
                    onClick = { filter = 2 },
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(12.dp))
            if (tasks.isEmpty()) {
                AppCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp,
                    contentPadding = PaddingValues(20.dp),
                ) {
                    AppText(text = strings.tasksEmpty, style = styles.body2, color = palette.onSurfaceVariant)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    tasks.forEach { item ->
                        AppCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 16.dp,
                            contentPadding = PaddingValues(12.dp),
                        ) {
                            Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(if (item.checked) palette.primary else androidx.compose.ui.graphics.Color.Transparent)
                                        .border(
                                            width = 2.dp,
                                            color = if (item.checked) palette.primary else palette.outline.copy(alpha = 0.6f),
                                            shape = CircleShape,
                                        )
                                        .clickable {
                                            onToggleTask(item.noteId, item.lineIndex)
                                            scope.launch { snackbarHostState.showSnackbar(strings.taskToggledMsg) }
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (item.checked) {
                                        AppIcon(
                                            imageVector = AppIcons.Check,
                                            contentDescription = null,
                                            tint = palette.onPrimary,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    AppText(
                                        text = item.text.ifBlank { item.noteTitle },
                                        style = if (item.checked) styles.main.copy(textDecoration = TextDecoration.LineThrough) else styles.main,
                                        color = if (item.checked) palette.onSurfaceVariant else palette.onSurface,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    AppText(
                                        text = "↗ " + item.noteTitle + " · " + strings.taskOpenNoteBtn,
                                        style = styles.footnote2,
                                        color = palette.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.clickable { onOpenNote(item.noteId) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun TaskFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = appColors()
    val styles = appTextStyles()
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) palette.primary else palette.surfaceVariant.copy(alpha = 0.55f))
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        AppText(
            text = label,
            style = styles.footnote1,
            color = if (selected) palette.onPrimary else palette.onSurfaceVariant,
            maxLines = 1,
        )
    }
}
