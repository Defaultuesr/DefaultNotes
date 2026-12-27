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
import com.defaultnotes.app.data.currentTimeMillis
import com.defaultnotes.app.i18n.appStrings
import com.defaultnotes.app.i18n.tr
import com.defaultnotes.app.model.Note
import com.defaultnotes.app.model.ReviewCard
import com.defaultnotes.app.model.ReviewGrade
import com.defaultnotes.app.model.ReviewLog
import com.defaultnotes.app.model.dueCards
import com.defaultnotes.app.model.reviewStats

@Composable
fun ReviewScreen(
    cards: List<ReviewCard>,
    logs: List<ReviewLog>,
    notes: List<Note>,
    onGrade: (ReviewCard, ReviewGrade) -> Unit,
    onGenerate: () -> Unit,
    onDeleteCard: (String) -> Unit,
    onOpenNote: (String) -> Unit,
    onBack: () -> Unit,
    initialTab: Int = 0,
) {
    val strings = appStrings()
    val palette = appColors()
    val styles = appTextStyles()
    var tab by remember { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    var flipped by remember { mutableStateOf(false) }

    val now = currentTimeMillis()
    val stats = remember(cards, logs, now) { reviewStats(cards, logs, now) }
    val queue = remember(cards, now) { dueCards(cards, now) }
    val sourceTitles = remember(notes) { notes.associateBy { it.id } }
    val current = queue.firstOrNull()

    val navEventState = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(state = navEventState, isBackEnabled = true, onBackCompleted = onBack)

    AppScaffold(
        topBar = {
            Column {
                AppSmallTopBar(
                    title = strings.cardsTitle + " · " + strings.v20Badge,
                    navigationIcon = {
                        AppIconButton(onClick = onBack) {
                            AppIcon(imageVector = AppIcons.Back, contentDescription = strings.back)
                        }
                    },
                )
                val tabs = listOf(strings.reviewTabStudy, strings.reviewTabCards)
                if (isMuiStyle()) {
                    MuiTabs(tabs = tabs, selectedTabIndex = tab, onTabSelected = { tab = it })
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        tabs.forEachIndexed { index, label ->
                            AppButton(
                                onClick = { tab = index; flipped = false },
                                primary = tab == index,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 7.dp),
                            ) {
                                AppText(text = label, style = styles.footnote1)
                            }
                        }
                    }
                }
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    fun shortLabel(template: String): String =
                        template.substringBefore("{0}").trim().trim('：', ' ', '·')
                    val metrics = listOf(
                        shortLabel(strings.reviewDue) to stats.due.toString(),
                        shortLabel(strings.reviewTodayDone) to stats.todayDone.toString(),
                        shortLabel(strings.reviewMastered) to stats.mastered.toString(),
                        shortLabel(strings.reviewStreak) to stats.streakDays.toString(),
                    )
                    metrics.forEach { (label, value) ->
                        AppCard(
                            modifier = Modifier.weight(1f),
                            cornerRadius = 16.dp,
                            contentPadding = PaddingValues(10.dp),
                        ) {
                            AppText(text = value, style = styles.title3, color = palette.primary)
                            Spacer(Modifier.height(2.dp))
                            AppText(
                                text = label,
                                style = styles.footnote2,
                                color = palette.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
            item {
                AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                    AppText(text = strings.reviewGenerateHint, style = styles.body2, color = palette.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))
                    AppButton(
                        onClick = onGenerate,
                        primary = true,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        AppText(text = strings.reviewGenerateBtn, style = styles.button)
                    }
                }
            }
            if (tab == 0) {
                if (current == null) {
                    item {
                        AppCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(24.dp)) {
                            AppText(
                                text = if (cards.isEmpty()) strings.reviewNoCards else strings.reviewNoDue,
                                style = styles.paragraph,
                                color = palette.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    item {
                        AppCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(20.dp)) {
                            AppText(
                                text = strings.reviewFrontLabel,
                                style = styles.footnote2,
                                color = palette.primary,
                            )
                            Spacer(Modifier.height(6.dp))
                            AppText(text = current.front, style = styles.title3)
                            Spacer(Modifier.height(14.dp))
                            if (flipped) {
                                AppDivider()
                                Spacer(Modifier.height(14.dp))
                                AppText(
                                    text = strings.reviewBackLabel,
                                    style = styles.footnote2,
                                    color = palette.primary,
                                )
                                Spacer(Modifier.height(6.dp))
                                AppText(text = current.back, style = styles.paragraph)
                                Spacer(Modifier.height(12.dp))
                                val source = sourceTitles[current.noteId]
                                if (source != null) {
                                    AppTextButton(
                                        text = strings.reviewSourceLabel + "：" + source.displayTitle,
                                        onClick = { onOpenNote(source.id) },
                                    )
                                }
                            } else {
                                AppButton(
                                    onClick = { flipped = true },
                                    primary = true,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    AppText(text = strings.reviewFlipBtn, style = styles.button)
                                }
                            }
                        }
                    }
                    if (flipped) {
                        item {
                            val grades = listOf(
                                ReviewGrade.AGAIN to strings.reviewGradeAgain,
                                ReviewGrade.HARD to strings.reviewGradeHard,
                                ReviewGrade.GOOD to strings.reviewGradeGood,
                                ReviewGrade.EASY to strings.reviewGradeEasy,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                grades.forEach { (grade, label) ->
                                    AppButton(
                                        onClick = {
                                            onGrade(current, grade)
                                            flipped = false
                                        },
                                        primary = grade == ReviewGrade.GOOD,
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 9.dp),
                                    ) {
                                        AppText(text = label, style = styles.footnote1)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    AppText(
                        text = tr(strings.reviewCardCount, cards.size),
                        style = styles.footnote2,
                        color = palette.onSurfaceVariant,
                    )
                }
                if (cards.isEmpty()) {
                    item {
                        AppCard(modifier = Modifier.fillMaxWidth()) {
                            AppText(text = strings.reviewNoCards, style = styles.body2, color = palette.onSurfaceVariant)
                        }
                    }
                } else {
                    items(cards.sortedBy { it.dueAt }, key = { it.id }) { card ->
                        AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    AppText(text = card.front, style = styles.paragraph, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Spacer(Modifier.height(4.dp))
                                    AppText(
                                        text = card.back,
                                        style = styles.footnote2,
                                        color = palette.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    val source = sourceTitles[card.noteId]
                                    AppText(
                                        text = if (source != null) strings.reviewSourceLabel + "：" + source.displayTitle
                                        else tr(strings.reviewNextInterval, card.intervalDays),
                                        style = styles.footnote2,
                                        color = palette.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                AppIconButton(onClick = { onDeleteCard(card.id) }) {
                                    AppIcon(imageVector = AppIcons.Delete, contentDescription = strings.reviewDeleteCard)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
