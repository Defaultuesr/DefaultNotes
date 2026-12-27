package com.defaultnotes.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.defaultnotes.app.i18n.appStrings
import com.defaultnotes.app.model.AppSettings
import com.defaultnotes.app.model.FontScaleLabels
import com.defaultnotes.app.model.Note
import kotlinx.collections.immutable.persistentListOf
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiSegmentedControl
import ui.feice.mochi.basic.MochiSwitch
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.list.MochiListSection
import ui.feice.mochi.navigation.MochiBackButton
import ui.feice.mochi.navigation.MochiCompactTitleScaffold
import ui.feice.mochi.theme.MochiColorScheme
import ui.feice.mochi.theme.MochiHostTheme
import ui.feice.mochi.theme.MochiMaterials
import ui.feice.mochi.theme.MochiShadows
import ui.feice.mochi.theme.defaultShapes
import ui.feice.mochi.theme.defaultTextStyles

/** Build Mochi tokens directly so we never call materialkolor's version-specific scheme generator. */
private fun buildMochiScheme(accent: Color, isDark: Boolean): MochiColorScheme {
    val p = mochiAppPalette(isDark, accent)
    return MochiColorScheme(
        isDark = isDark,
        primary = p.primary,
        onPrimary = p.onPrimary,
        primaryContainer = p.primaryContainer,
        onPrimaryContainer = p.onPrimaryContainer,
        inversePrimary = p.primaryContainer,
        secondary = p.onSurfaceVariant,
        onSecondary = p.onPrimary,
        secondaryContainer = p.surfaceVariant,
        onSecondaryContainer = p.onSurface,
        tertiary = p.primary,
        onTertiary = p.onPrimary,
        tertiaryContainer = p.primaryContainer,
        onTertiaryContainer = p.onPrimaryContainer,
        background = p.background,
        onBackground = p.onBackground,
        surface = p.surface,
        onSurface = p.onSurface,
        surfaceVariant = p.surfaceVariant,
        onSurfaceVariant = p.onSurfaceVariant,
        surfaceTint = p.primary,
        inverseSurface = p.onSurface,
        inverseOnSurface = p.surface,
        error = p.error,
        onError = Color.White,
        errorContainer = p.error.copy(alpha = 0.14f).compositeOver(p.surface),
        onErrorContainer = p.error,
        outline = p.outline,
        outlineVariant = p.outline.copy(alpha = 0.5f),
        scrim = Color.Black.copy(alpha = 0.35f),
        shadow = Color.Black,
        surfaceBright = p.surface,
        surfaceDim = p.surfaceVariant,
        surfaceContainerLowest = p.background,
        surfaceContainerLow = p.surface,
        surfaceContainer = p.surface,
        surfaceContainerHigh = p.surfaceVariant,
        surfaceContainerHighest = p.surfaceVariant,
    )
}


/** Host controls prevent MochiHostTheme from eagerly resolving its default materialkolor scheme. */
private object DefaultNotesMochiHostControls : ui.feice.mochi.basic.MochiHostControls {
    @Composable
    override fun Button(
        onClick: () -> Unit,
        modifier: androidx.compose.ui.Modifier,
        enabled: Boolean,
        style: ui.feice.mochi.basic.MochiButtonStyle,
        colors: ui.feice.mochi.basic.MochiButtonColors?,
        cornerRadius: androidx.compose.ui.unit.Dp?,
        contentPadding: androidx.compose.foundation.layout.PaddingValues?,
        content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit,
    ) {
        androidx.compose.material3.Button(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            content = content,
        )
    }

    @Composable
    override fun IconButton(
        onClick: () -> Unit,
        modifier: androidx.compose.ui.Modifier,
        enabled: Boolean,
        style: ui.feice.mochi.basic.MochiButtonStyle,
        colors: ui.feice.mochi.basic.MochiButtonColors?,
        cornerRadius: androidx.compose.ui.unit.Dp?,
        content: @Composable () -> Unit,
    ) {
        androidx.compose.material3.IconButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            content = content,
        )
    }

    @Composable
    override fun Switch(
        checked: Boolean,
        onCheckedChange: ((Boolean) -> Unit)?,
        modifier: androidx.compose.ui.Modifier,
        enabled: Boolean,
        colors: ui.feice.mochi.basic.MochiSwitchColors?,
    ) {
        androidx.compose.material3.Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            enabled = enabled,
        )
    }

    @Composable
    override fun Slider(
        value: Float,
        onValueChange: (Float) -> Unit,
        modifier: androidx.compose.ui.Modifier,
        enabled: Boolean,
        valueRange: ClosedFloatingPointRange<Float>,
        steps: Int,
        onValueChangeFinished: (() -> Unit)?,
        colors: ui.feice.mochi.basic.MochiSliderColors?,
    ) {
        androidx.compose.material3.Slider(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            enabled = enabled,
            valueRange = valueRange,
            steps = steps,
            onValueChangeFinished = onValueChangeFinished,
        )
    }
}

@Composable
actual fun MochiThemeShell(accentArgb: Int, isDark: Boolean, content: @Composable () -> Unit) {
    MochiHostTheme(
        colors = buildMochiScheme(Color(accentArgb), isDark),
        textStyles = defaultTextStyles(),
        shapes = defaultShapes(),
        materials = MochiMaterials(scrollEdge = null),
        shadows = MochiShadows.None,
        controls = DefaultNotesMochiHostControls,
        content = content,
    )
}

@Composable
actual fun MochiSettingsScreen(
    settings: AppSettings,
    notes: List<Note>,
    customCategories: List<String>,
    onSettingsChange: (AppSettings) -> Unit,
    onCustomCategoriesChange: (List<String>) -> Unit,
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
    MochiCompactTitleScaffold(
        title = strings.settings,
        navigationIcon = { MochiBackButton(onClick = onBack) },
    ) {
        MochiListSection(header = strings.mochiSectionLook) {
            MochiListRow(
                title = strings.uiStyleTitle,
                subtitle = strings.uiStyleSummary,
            )
            MochiSegmentedControl(
                selectedIndex = settings.uiStyle.coerceIn(0, 2),
                onSelect = { onSettingsChange(settings.copy(uiStyle = it)) },
                items = persistentListOf(strings.uiStyleMiuix, strings.uiStyleM3, strings.uiStyleMochi),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            )
            MochiSegmentedControl(
                selectedIndex = settings.themeMode.coerceIn(0, 2),
                onSelect = { onSettingsChange(settings.copy(themeMode = it)) },
                items = persistentListOf(strings.themeSystem, strings.themeLight, strings.themeDark),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            )
            MochiListRow(
                title = strings.accentColorTitle,
                trailing = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AccentColors.forEachIndexed { index, color ->
                            val active = settings.accentColor == index
                            Box(
                                modifier = Modifier
                                    .size(if (active) 28.dp else 22.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .clickable { onSettingsChange(settings.copy(accentColor = index)) },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (active) {
                                    Box(Modifier.size(8.dp).clip(CircleShape).background(Color.White))
                                }
                            }
                        }
                    }
                },
            )
        }
        MochiListSection(header = strings.mochiSectionWriting) {
            MochiListRow(
                title = strings.showCharCountTitle,
                trailing = {
                    MochiSwitch(
                        checked = settings.showCharCount,
                        onCheckedChange = { onSettingsChange(settings.copy(showCharCount = it)) },
                    )
                },
            )
            MochiListRow(
                title = strings.fontSizeTitle,
                value = FontScaleLabels.getOrElse(settings.fontScale) { FontScaleLabels[1] },
                onClick = {
                    onSettingsChange(settings.copy(fontScale = (settings.fontScale + 1) % FontScaleLabels.size))
                },
            )
            MochiListRow(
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
            MochiListRow(
                title = strings.focusTimerLabel,
                value = "${settings.focusMinutes} ${strings.focusMinutesUnit}",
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
        MochiListSection(header = strings.mochiSectionData) {
            MochiListRow(title = strings.statsTitle, chevron = true, onClick = onOpenStats)
            MochiListRow(title = strings.calendarTitle, chevron = true, onClick = onOpenCalendar)
            MochiListRow(title = strings.journalTitle, value = strings.journalCreateBtn, onClick = onOpenDailyJournal)
            MochiListRow(title = strings.graphTitle, chevron = true, onClick = onOpenGraph)
            MochiListRow(title = strings.dupTitle, chevron = true, onClick = onOpenDuplicates)
            MochiListRow(title = strings.snippetTitle, chevron = true, onClick = onOpenSnippets)
            MochiListRow(title = strings.aiTitle, chevron = true, onClick = onOpenAi)
            MochiListRow(title = strings.backupTitle, chevron = true, onClick = onOpenBackup)
        }
        MochiListSection(header = strings.mochiAbout) {
            MochiListRow(
                title = "DefaultNotes",
                value = APP_VERSION,
                subtitle = strings.mochiAboutValue,
            )
            MochiButton(onClick = onBack, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(strings.mochiMoreSettings, fontWeight = FontWeight.Medium)
            }
        }
    }
}
