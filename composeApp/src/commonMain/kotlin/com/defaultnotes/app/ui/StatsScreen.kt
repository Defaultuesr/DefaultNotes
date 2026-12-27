package com.defaultnotes.app.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.defaultnotes.app.data.currentTimeMillis
import com.defaultnotes.app.i18n.appStrings
import com.defaultnotes.app.i18n.categoryLabel
import com.defaultnotes.app.i18n.tr
import com.defaultnotes.app.model.Note
import com.defaultnotes.app.model.computeWritingStats
import com.defaultnotes.app.model.datePartsOfEpochDay
import com.defaultnotes.app.model.epochDayOf
import com.defaultnotes.app.model.writingStreak
import com.defaultnotes.app.model.longestWritingStreak

@Composable
fun StatsScreen(
    notes: List<Note>,
    onBack: () -> Unit,
) {
    val palette = appColors()
    val styles = appTextStyles()
    val strings = appStrings()
    val stats = computeWritingStats(notes, currentTimeMillis())
    val navEventState = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(
        state = navEventState,
        isBackEnabled = true,
        onBackCompleted = onBack,
    )

    AppScaffold(
        topBar = {
            AppSmallTopBar(
                title = strings.statsTitle,
                navigationIcon = {
                    AppIconButton(onClick = onBack) {
                        AppIcon(AppIcons.Back, contentDescription = strings.back)
                    }
                },
            )
        },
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
                text = strings.statsSummary,
                style = styles.body2,
                color = palette.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatMetricCell(
                    value = stats.activeNotes.toString(),
                    label = strings.statsTotalNotes,
                    modifier = Modifier.weight(1f),
                )
                StatMetricCell(
                    value = stats.totalWords.toString(),
                    label = strings.statsTotalWords,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatMetricCell(
                    value = "${stats.taskDone}/${stats.taskTotal}",
                    label = strings.statsTasksDone,
                    modifier = Modifier.weight(1f),
                )
                StatMetricCell(
                    value = stats.tagCount.toString(),
                    label = strings.statsTagsCount,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(10.dp))
            StatMetricCell(
                value = stats.avgWords.toString(),
                label = strings.statsAvgWords,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(10.dp))
            AppCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            ) {
                AppText(
                    text = tr(strings.journalStreak, writingStreak(notes, currentTimeMillis())) +
                        "  ·  " + tr(strings.journalLongestStreak, longestWritingStreak(notes)),
                    style = styles.title4,
                    color = palette.onSurface,
                    maxLines = 2,
                )
            }

            Spacer(Modifier.height(18.dp))
            AppSectionTitle(text = strings.statsActivityTitle)
            AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, contentPadding = PaddingValues(16.dp)) {
                AppText(
                    text = strings.statsActivityHint,
                    style = styles.footnote2,
                    color = palette.onSurfaceVariant,
                )
                Spacer(Modifier.height(14.dp))
                val maxCount = (stats.dailyCounts.maxOrNull() ?: 0).coerceAtLeast(1)
                val today = datePartsOfEpochDay(epochDayOf(currentTimeMillis()))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    stats.dailyCounts.forEachIndexed { index, count ->
                        val dayNumber = datePartsOfEpochDay(epochDayOf(currentTimeMillis()) - (13 - index)).third
                        val isToday = index == 13
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(76.dp),
                                contentAlignment = Alignment.BottomCenter,
                            ) {
                                val barHeight = if (count == 0) 4.dp else (12 + count * 60 / maxCount).dp
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(barHeight)
                                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                                        .background(
                                            if (count == 0) palette.surfaceVariant
                                            else if (isToday) palette.primary
                                            else palette.primary.copy(alpha = 0.55f),
                                        ),
                                )
                            }
                            Spacer(Modifier.height(5.dp))
                            AppText(
                                text = dayNumber.toString(),
                                style = styles.footnote2,
                                color = if (isToday) palette.primary else palette.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
                if (stats.dailyCounts.sum() == 0) {
                    Spacer(Modifier.height(8.dp))
                    AppText(
                        text = strings.statsEmptyActivity,
                        style = styles.footnote2,
                        color = palette.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(2.dp))
                AppText(
                    text = "${today.first}-${today.second}-${today.third}",
                    style = styles.footnote2,
                    color = palette.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(Modifier.height(18.dp))
            AppSectionTitle(text = strings.statsTopTagsTitle)
            AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, contentPadding = PaddingValues(16.dp)) {
                if (stats.topTags.isEmpty()) {
                    AppText(text = strings.noTagsYet, style = styles.body2, color = palette.onSurfaceVariant)
                } else {
                    stats.topTags.forEachIndexed { index, (tag, count) ->
                        if (index > 0) Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            AppText(
                                text = "#$tag",
                                style = styles.body2,
                                color = palette.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            AppText(
                                text = tr(strings.tagCountLabel, count),
                                style = styles.footnote2,
                                color = palette.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            AppSectionTitle(text = strings.statsCategoriesTitle)
            AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, contentPadding = PaddingValues(16.dp)) {
                if (stats.categoryCounts.isEmpty()) {
                    AppText(text = strings.statsEmptyActivity, style = styles.body2, color = palette.onSurfaceVariant)
                } else {
                    stats.categoryCounts.forEachIndexed { index, (category, count) ->
                        if (index > 0) Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            AppText(
                                text = categoryLabel(category, strings),
                                style = styles.body2,
                                color = palette.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            AppText(
                                text = tr(strings.tagCountLabel, count),
                                style = styles.footnote2,
                                color = palette.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun StatMetricCell(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    val palette = appColors()
    val styles = appTextStyles()
    AppCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        colors = appCardColors(color = palette.surfaceVariant.copy(alpha = 0.55f)),
    ) {
        AppText(text = value, style = styles.title2, color = palette.primary)
        Spacer(Modifier.height(4.dp))
        AppText(text = label, style = styles.footnote2, color = palette.onSurfaceVariant)
    }
}
