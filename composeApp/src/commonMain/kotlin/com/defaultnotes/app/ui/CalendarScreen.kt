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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.defaultnotes.app.data.currentTimeMillis
import com.defaultnotes.app.data.platformFormatTime
import com.defaultnotes.app.i18n.appStrings
import com.defaultnotes.app.i18n.tr
import com.defaultnotes.app.model.CALENDAR_COUNT_CREATED
import com.defaultnotes.app.model.CALENDAR_COUNT_UPDATED
import com.defaultnotes.app.model.CalendarCell
import com.defaultnotes.app.model.Note
import com.defaultnotes.app.model.buildCalendarCells
import com.defaultnotes.app.model.calendarActivityCounts
import com.defaultnotes.app.model.calendarCellActivityLevel
import com.defaultnotes.app.model.datePartsOfEpochDay
import com.defaultnotes.app.model.epochDayOf
import com.defaultnotes.app.model.formatDateKey
import com.defaultnotes.app.model.monthActivityTotal
import com.defaultnotes.app.model.notesForDateKey
import com.defaultnotes.app.model.shiftMonth
import com.defaultnotes.app.model.writingStreak

@Composable
fun CalendarScreen(
    notes: List<Note>,
    onOpenNote: (String) -> Unit,
    onOpenDailyJournal: () -> Unit,
    onBack: () -> Unit,
) {
    val strings = appStrings()
    val palette = appColors()
    val styles = appTextStyles()
    val now = currentTimeMillis()
    val (todayYear, todayMonth, todayDay) = datePartsOfEpochDay(epochDayOf(now))
    val todayKey = formatDateKey(now)

    var year by rememberSaveable { mutableIntStateOf(todayYear) }
    var month by rememberSaveable { mutableIntStateOf(todayMonth) }
    var selectedKey by rememberSaveable { mutableStateOf(todayKey) }
    var countMode by rememberSaveable { mutableIntStateOf(CALENDAR_COUNT_CREATED) }

    val counts = remember(notes, countMode) { calendarActivityCounts(notes, countMode) }
    val cells = remember(year, month, counts, todayKey) { buildCalendarCells(year, month, counts, now) }
    val dayNotes = remember(notes, selectedKey, countMode) { notesForDateKey(notes, selectedKey, countMode) }
    val monthTotal = remember(notes, year, month, countMode) { monthActivityTotal(notes, year, month, countMode) }
    val streak = remember(notes, now) { writingStreak(notes, now) }

    val navEventState = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(state = navEventState, isBackEnabled = true, onBackCompleted = onBack)

    fun jumpToToday() {
        year = todayYear
        month = todayMonth
        selectedKey = todayKey
    }

    AppScaffold(
        topBar = {
            AppSmallTopBar(
                title = strings.calendarTitle,
                navigationIcon = {
                    AppIconButton(onClick = onBack) {
                        AppIcon(imageVector = AppIcons.Back, contentDescription = strings.back)
                    }
                },
                actions = {
                    AppTextButton(text = strings.calendarToday, onClick = { jumpToToday() })
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                AppText(text = strings.calendarSummary, style = styles.body2, color = palette.onSurfaceVariant)
            }

            item(key = "journal-banner") {
                AppCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    colors = appCardColors(color = palette.primary.copy(alpha = 0.10f)),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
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
                        AppButton(
                            onClick = onOpenDailyJournal,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                        ) {
                            AppText(strings.journalCreateBtn, style = styles.footnote1)
                        }
                    }
                }
            }

            item(key = "calendar-grid") {
                AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AppTextButton(
                            text = "<",
                            onClick = {
                                val next = shiftMonth(year, month, -1)
                                year = next.first
                                month = next.second
                            },
                        )
                        AppText(
                            text = tr(strings.calendarMonthLabel, year.toString(), month.toString()),
                            style = styles.title3,
                            color = palette.onSurface,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                        )
                        AppTextButton(
                            text = ">",
                            onClick = {
                                val next = shiftMonth(year, month, 1)
                                year = next.first
                                month = next.second
                            },
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    AppText(
                        text = tr(strings.calendarMonthTotal, monthTotal),
                        style = styles.footnote2,
                        color = palette.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        strings.calendarWeekdays.forEach { label ->
                            AppText(
                                text = label,
                                style = styles.footnote2,
                                color = palette.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    for (row in 0 until 6) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            for (col in 0 until 7) {
                                val cell = cells.getOrNull(row * 7 + col)
                                if (cell != null) {
                                    CalendarDayCell(
                                        cell = cell,
                                        selected = cell.dateKey == selectedKey,
                                        isToday = cell.dateKey == todayKey,
                                        onClick = { selectedKey = cell.dateKey },
                                        modifier = Modifier.weight(1f),
                                    )
                                } else {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AppTextButton(
                            text = strings.calendarCreated,
                            onClick = { countMode = CALENDAR_COUNT_CREATED },
                            modifier = Modifier.weight(1f),
                        )
                        AppTextButton(
                            text = strings.calendarUpdated,
                            onClick = { countMode = CALENDAR_COUNT_UPDATED },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            item(key = "day-header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AppText(
                        text = selectedKey,
                        style = styles.title3,
                        color = palette.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    AppText(
                        text = tr(strings.calendarDayNotes, dayNotes.size),
                        style = styles.footnote2,
                        color = palette.onSurfaceVariant,
                    )
                }
            }

            if (dayNotes.isEmpty()) {
                item(key = "day-empty") {
                    AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                        AppText(
                            text = strings.calendarEmptyDay,
                            style = styles.body2,
                            color = palette.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 18.dp),
                        )
                    }
                }
            }

            items(items = dayNotes, key = { it.id }) { note ->
                AppCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    onClick = { onOpenNote(note.id) },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(NotePapers[note.colorIndex.coerceIn(0, NotePapers.lastIndex)].accentLight),
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            AppText(
                                text = note.displayTitle,
                                style = styles.title4,
                                color = palette.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(3.dp))
                            AppText(
                                text = note.preview,
                                style = styles.footnote2,
                                color = palette.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(3.dp))
                            AppText(
                                text = platformFormatTime(if (countMode == CALENDAR_COUNT_CREATED) note.createdAt else note.updatedAt),
                                style = styles.footnote2,
                                color = palette.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    cell: CalendarCell,
    selected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = appColors()
    val styles = appTextStyles()
    val level = calendarCellActivityLevel(cell.count)
    val dotColor = when (level) {
        3 -> palette.primary
        2 -> palette.primary.copy(alpha = 0.65f)
        1 -> palette.primary.copy(alpha = 0.35f)
        else -> palette.outline.copy(alpha = 0.25f)
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .background(
                when {
                    selected -> palette.primary.copy(alpha = 0.16f)
                    else -> Color.Transparent
                },
            )
            .then(
                if (isToday && !selected) Modifier.border(1.dp, palette.primary.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                else Modifier,
            )
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AppText(
            text = cell.day.toString(),
            style = styles.footnote1.copy(fontWeight = if (isToday || selected) FontWeight.Bold else FontWeight.Normal),
            color = if (!cell.inMonth) palette.onSurfaceVariant.copy(alpha = 0.35f)
            else if (selected || isToday) palette.primary else palette.onSurface,
            maxLines = 1,
        )
        Spacer(Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .size(if (level > 0) 6.dp else 4.dp)
                .clip(CircleShape)
                .background(if (cell.inMonth) dotColor else dotColor.copy(alpha = 0.25f)),
        )
    }
}
