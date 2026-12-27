package com.defaultnotes.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.defaultnotes.app.i18n.appStrings
import com.defaultnotes.app.model.AppSettings
import com.defaultnotes.app.model.FontScaleLabels
import com.defaultnotes.app.model.Note

private val MochiChevronRight: ImageVector = ImageVector.Builder(
    name = "MochiChevronRight",
    defaultWidth = 16.dp,
    defaultHeight = 16.dp,
    viewportWidth = 16f,
    viewportHeight = 16f,
).apply {
    path(fill = SolidColor(Color.Black)) {
        moveTo(5.5f, 3f)
        lineTo(7f, 3f)
        lineTo(11f, 8f)
        lineTo(7f, 13f)
        lineTo(5.5f, 13f)
        lineTo(9.5f, 8f)
        close()
    }
}.build()

@Composable
internal fun MochiGroup(
    header: String? = null,
    footer: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = appColors()
    val styles = appTextStyles()
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        if (header != null) {
            AppText(
                text = header,
                style = styles.main.copy(fontWeight = FontWeight.SemiBold),
                color = palette.onSurfaceVariant,
                modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 6.dp),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(palette.surface),
            content = content,
        )
        if (footer != null) {
            AppText(
                text = footer,
                style = styles.body2,
                color = palette.onSurfaceVariant,
                modifier = Modifier.padding(start = 12.dp, top = 6.dp),
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
internal fun MochiRow(
    title: String,
    subtitle: String? = null,
    value: String? = null,
    chevron: Boolean = false,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    divider: Boolean = true,
    destructive: Boolean = false,
) {
    val palette = appColors()
    val styles = appTextStyles()
    var mod = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 14.dp)
    if (onClick != null) mod = mod.clickable(onClick = onClick)
    Row(modifier = mod, verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            AppText(
                text = title,
                style = styles.main.copy(fontWeight = FontWeight.Medium),
                color = if (destructive) palette.error else palette.onSurface,
            )
            if (subtitle != null) {
                AppText(
                    text = subtitle,
                    style = styles.body2,
                    color = palette.onSurfaceVariant,
                )
            }
        }
        if (value != null) {
            Spacer(Modifier.width(8.dp))
            AppText(text = value, style = styles.body2, color = palette.onSurfaceVariant)
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
        if (chevron) {
            Spacer(Modifier.width(6.dp))
            AppIcon(
                imageVector = MochiChevronRight,
                contentDescription = null,
                tint = palette.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
    if (divider) {
        Box(
            Modifier
                .fillMaxWidth()
                .padding(start = 16.dp)
                .height(0.5.dp)
                .background(palette.outline.copy(alpha = 0.45f)),
        )
    }
}

@Composable
internal fun MochiAccentPicker(
    accent: Int,
    onSelect: (Int) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AccentColors.forEachIndexed { index, color ->
            val selected = accent == index
            Box(
                modifier = Modifier
                    .size(if (selected) 32.dp else 26.dp)
                    .clip(CircleShape)
                    .background(color)
                    .clickable { onSelect(index) },
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Box(
                        Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                    )
                }
            }
        }
    }
}

@Composable
internal fun MochiSegmentedRow(
    labels: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    val palette = appColors()
    val styles = appTextStyles()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        labels.forEachIndexed { index, label ->
            val active = selected == index
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (active) palette.primary else palette.surfaceVariant)
                    .clickable { onSelect(index) }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                AppText(
                    text = label,
                    style = styles.body2.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Normal),
                    color = if (active) palette.onPrimary else palette.onSurface,
                    maxLines = 1,
                )
            }
        }
    }
}

/** Cross-platform Mochi-styled settings (used on iOS; Android uses real mochi-compose). */
@Composable
internal fun MochiFallbackSettings(
    settings: AppSettings,
    notes: List<Note>,
    onSettingsChange: (AppSettings) -> Unit,
    onOpenStats: () -> Unit,
    onOpenGraph: () -> Unit,
    onOpenDuplicates: () -> Unit,
    onOpenSnippets: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenDailyJournal: () -> Unit,
    onOpenAi: () -> Unit,
    onBack: () -> Unit,
) {
    val strings = appStrings()
    val palette = appColors()
    val styles = appTextStyles()
    AppScaffold(
        topBar = {
            AppSmallTopBar(
                title = strings.settings,
                navigationIcon = {
                    AppIconButton(onClick = onBack) {
                        AppIcon(
                            imageVector = AppIcons.Back,
                            contentDescription = strings.back,
                        )
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(padding),
            contentPadding = PaddingValues(bottom = 28.dp),
        ) {
            item {
                AppText(
                    text = strings.settings,
                    style = styles.title2,
                    color = palette.onBackground,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                )
                Spacer(Modifier.height(4.dp))
            }
            item {
                MochiGroup(header = strings.mochiSectionLook) {
                    AppText(
                        text = strings.uiStyleTitle,
                        style = styles.main,
                        color = palette.onSurface,
                        modifier = Modifier.padding(start = 16.dp, top = 12.dp),
                    )
                    MochiSegmentedRow(
                        labels = listOf(strings.uiStyleMiuix, strings.uiStyleM3, strings.uiStyleMochi),
                        selected = settings.uiStyle.coerceIn(0, 2),
                        onSelect = { onSettingsChange(settings.copy(uiStyle = it)) },
                    )
                    MochiSegmentedRow(
                        labels = listOf(strings.themeSystem, strings.themeLight, strings.themeDark),
                        selected = settings.themeMode.coerceIn(0, 2),
                        onSelect = { onSettingsChange(settings.copy(themeMode = it)) },
                    )
                    MochiAccentPicker(
                        accent = settings.accentColor,
                        onSelect = { onSettingsChange(settings.copy(accentColor = it)) },
                    )
                }
            }
            item {
                MochiGroup(header = strings.mochiSectionWriting) {
                    MochiRow(
                        title = strings.showCharCountTitle,
                        trailing = {
                            AppSwitch(
                                checked = settings.showCharCount,
                                onCheckedChange = { onSettingsChange(settings.copy(showCharCount = it)) },
                            )
                        },
                    )
                    MochiRow(
                        title = strings.fontSizeTitle,
                        value = FontScaleLabels.getOrElse(settings.fontScale) { FontScaleLabels[1] },
                        onClick = {
                            val next = (settings.fontScale + 1) % FontScaleLabels.size
                            onSettingsChange(settings.copy(fontScale = next))
                        },
                    )
                    MochiRow(
                        title = strings.focusGoalLabel,
                        value = "${settings.focusGoalWords} ${strings.focusWordsUnit}",
                        onClick = {
                            val next = when {
                                settings.focusGoalWords < 300 -> 300
                                settings.focusGoalWords < 600 -> 600
                                settings.focusGoalWords < 1000 -> 1000
                                else -> 200
                            }
                            onSettingsChange(settings.copy(focusGoalWords = next))
                        },
                    )
                    MochiRow(
                        title = strings.focusTimerLabel,
                        value = "${settings.focusMinutes} ${strings.focusMinutesUnit}",
                        divider = false,
                        onClick = {
                            val next = when {
                                settings.focusMinutes < 25 -> 25
                                settings.focusMinutes < 45 -> 45
                                else -> 15
                            }
                            onSettingsChange(settings.copy(focusMinutes = next))
                        },
                    )
                }
            }
            item {
                MochiGroup(header = strings.mochiSectionData) {
                    MochiRow(title = strings.statsTitle, chevron = true, onClick = onOpenStats)
                    MochiRow(title = strings.calendarTitle, chevron = true, onClick = onOpenCalendar)
                    MochiRow(title = strings.journalTitle, value = strings.journalCreateBtn, onClick = onOpenDailyJournal)
                    MochiRow(title = strings.graphTitle, chevron = true, onClick = onOpenGraph)
                    MochiRow(title = strings.dupTitle, chevron = true, onClick = onOpenDuplicates)
                    MochiRow(title = strings.snippetTitle, chevron = true, onClick = onOpenSnippets)
                    MochiRow(title = strings.backupTitle, chevron = true, divider = false, onClick = onOpenBackup)
                }
            }
            item {
                MochiGroup(header = strings.mochiAbout) {
                    MochiRow(
                        title = "DefaultNotes",
                        value = APP_VERSION,
                        subtitle = strings.mochiAboutValue,
                        divider = false,
                    )
                }
            }
        }
    }
}
