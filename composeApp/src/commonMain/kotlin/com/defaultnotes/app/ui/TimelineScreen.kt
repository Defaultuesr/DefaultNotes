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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.defaultnotes.app.data.platformFormatTime
import com.defaultnotes.app.i18n.appStrings
import com.defaultnotes.app.i18n.tr
import com.defaultnotes.app.model.Note
import com.defaultnotes.app.model.TimelineEventType
import com.defaultnotes.app.model.buildTimeline
import com.defaultnotes.app.model.formatDateKey
import com.defaultnotes.app.data.currentTimeMillis

@Composable
fun TimelineScreen(
    notes: List<Note>,
    onOpenNote: (String) -> Unit,
    onBack: () -> Unit,
) {
    val strings = appStrings()
    val palette = appColors()
    val styles = appTextStyles()
    var filter by remember { mutableStateOf<TimelineEventType?>(null) }

    val days = remember(notes, filter) {
        buildTimeline(notes, filter?.let { setOf(it) } ?: TimelineEventType.entries.toSet())
    }
    val todayKey = formatDateKey(currentTimeMillis())

    val navEventState = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(state = navEventState, isBackEnabled = true, onBackCompleted = onBack)

    val filters = listOf<TimelineEventType?>(null) + TimelineEventType.entries
    fun typeLabel(type: TimelineEventType?): String = when (type) {
        null -> strings.timelineFilterAll
        TimelineEventType.CREATED -> strings.timelineFilterCreated
        TimelineEventType.EDITED -> strings.timelineFilterEdited
        TimelineEventType.JOURNAL -> strings.timelineFilterJournal
        TimelineEventType.TASKS -> strings.timelineFilterTasks
    }

    AppScaffold(
        topBar = {
            Column {
                AppSmallTopBar(
                    title = strings.timelineTitle + " · " + strings.v20Badge,
                    navigationIcon = {
                        AppIconButton(onClick = onBack) {
                            AppIcon(imageVector = AppIcons.Back, contentDescription = strings.back)
                        }
                    },
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    filters.forEach { type ->
                        MuiChip(
                            text = typeLabel(type),
                            selected = filter == type,
                            onClick = { filter = type },
                        )
                    }
                }
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (days.isEmpty()) {
                item {
                    AppCard(modifier = Modifier.fillMaxWidth()) {
                        AppText(text = strings.timelineEmpty, style = styles.body2, color = palette.onSurfaceVariant)
                    }
                }
            } else {
                days.forEach { day ->
                    item {
                        Row(modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)) {
                            AppText(
                                text = when (day.dateKey) {
                                    todayKey -> strings.timelineToday
                                    else -> day.dateKey
                                },
                                style = styles.title4,
                                color = palette.primary,
                            )
                        }
                    }
                    items(day.events, key = { it.id }) { event ->
                        AppCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 14.dp,
                            onClick = { onOpenNote(event.noteId) },
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                AppIcon(
                                    imageVector = when (event.type) {
                                        TimelineEventType.CREATED -> AppIcons.Add
                                        TimelineEventType.EDITED -> AppIcons.Edit
                                        TimelineEventType.JOURNAL -> AppIcons.Journal
                                        TimelineEventType.TASKS -> AppIcons.Check
                                    },
                                    contentDescription = null,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    AppText(
                                        text = event.noteTitle,
                                        style = styles.title4,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    val verb = when (event.type) {
                                        TimelineEventType.CREATED -> strings.timelineCreatedEvent
                                        TimelineEventType.EDITED -> strings.timelineEditedEvent
                                        TimelineEventType.JOURNAL -> strings.timelineJournalEvent
                                        TimelineEventType.TASKS -> tr(strings.timelineTaskEvent, event.detail)
                                    }
                                    AppText(
                                        text = platformFormatTime(event.at) + " · " + verb,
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
