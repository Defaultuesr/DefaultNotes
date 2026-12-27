package com.defaultnotes.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Material UI (MUI) design system adapted to Compose Multiplatform, following the
 * getting-started / installation / usage / customization guidance at mui.org.cn:
 *
 * - Design tokens: palette (primary / secondary / error / background / paper / text / divider),
 *   Roboto-oriented typography weights 300/400/500/700, 8dp spacing grid, shape & elevation.
 * - Component variants: Button (contained / outlined / text), Card (elevation), Chip, AppBar,
 *   Tabs and outlined TextField.
 * - Global theme overrides: [muiColorScheme] + [muiTypography] feed MaterialTheme, so every
 *   shared component is restyled consistently without one-off overrides.
 */
val LocalMuiStyle = staticCompositionLocalOf { false }

@Composable
fun isMuiStyle(): Boolean = LocalMuiStyle.current

object MuiTokens {
    val spacingXs = 4.dp
    val spacingSm = 8.dp
    val spacingMd = 16.dp
    val spacingLg = 24.dp
    val spacingXl = 32.dp

    val borderRadius = 8.dp
    val pillRadius = 20.dp
    val elevationLow = 1.dp
    val elevationMedium = 4.dp
    val elevationDialog = 24.dp

    val fontFamily = FontFamily.SansSerif // Roboto on Android, system sans on iOS/Desktop
    val light = FontWeight.Light   // 300
    val regular = FontWeight.Normal // 400
    val medium = FontWeight.Medium  // 500
    val bold = FontWeight.Bold      // 700

    val primaryLight = Color(0xFF1976D2)
    val primaryDark = Color(0xFF90CAF9)
    val secondaryLight = Color(0xFF9C27B0)
    val secondaryDark = Color(0xFFCE93D8)
    val errorLight = Color(0xFFD32F2F)
    val errorDark = Color(0xFFF44336)
    val backgroundLight = Color(0xFFF5F5F5)
    val backgroundDark = Color(0xFF121212)
    val paperLight = Color(0xFFFFFFFF)
    val paperDark = Color(0xFF1E1E1E)
}

/** MUI accent shades matching the six DefaultNotes preset accents. */
private val MuiAccentLight = listOf(
    Color(0xFF1976D2), // MUI Blue (default)
    Color(0xFF1565C0), // Ocean
    Color(0xFF2E7D32), // Forest
    Color(0xFF7B1FA2), // Purple
    Color(0xFFC2185B), // Rose
    Color(0xFFED6C02), // Orange
)

private val MuiAccentDark = listOf(
    Color(0xFF90CAF9), // MUI Blue 200 (default)
    Color(0xFF64B5F6),
    Color(0xFF81C784),
    Color(0xFFCE93D8),
    Color(0xFFF48FB1),
    Color(0xFFFFB74D),
)

fun muiColors(isDark: Boolean, accentIndex: Int = 0): MuiPalette {
    val safeIndex = accentIndex.coerceIn(0, MuiAccentLight.size - 1)
    val primary = if (isDark) MuiAccentDark[safeIndex] else MuiAccentLight[safeIndex]
    val background = if (isDark) MuiTokens.backgroundDark else MuiTokens.backgroundLight
    val paper = if (isDark) MuiTokens.paperDark else MuiTokens.paperLight
    val textPrimary = if (isDark) Color(0xDEFFFFFF) else Color(0xDE000000)
    val textSecondary = if (isDark) Color(0xB3FFFFFF) else Color(0x99000000)
    val divider = if (isDark) Color(0x1FFFFFFF) else Color(0x1F000000)
    return MuiPalette(
        primary = primary,
        onPrimary = if (isDark) Color(0xFF101820) else Color.White,
        primaryContainer = primary.copy(alpha = if (isDark) 0.20f else 0.12f).compositeOver(paper),
        onPrimaryContainer = if (isDark) Color(0xFFE3F2FD) else primary,
        secondary = if (isDark) MuiTokens.secondaryDark else MuiTokens.secondaryLight,
        error = if (isDark) MuiTokens.errorDark else MuiTokens.errorLight,
        background = background,
        paper = paper,
        textPrimary = textPrimary,
        textSecondary = textSecondary,
        divider = divider,
        isDark = isDark,
    )
}

data class MuiPalette(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val error: Color,
    val background: Color,
    val paper: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val divider: Color,
    val isDark: Boolean,
)

/** Global theme override: translates MUI palette tokens into Compose MaterialTheme ColorScheme. */
fun muiColorScheme(isDark: Boolean, accentIndex: Int = 0): ColorScheme {
    val p = muiColors(isDark, accentIndex)
    return if (isDark) {
        darkColorScheme(
            primary = p.primary,
            onPrimary = p.onPrimary,
            primaryContainer = p.primaryContainer,
            onPrimaryContainer = p.onPrimaryContainer,
            secondary = p.secondary,
            onSecondary = Color(0xFF1A1020),
            secondaryContainer = p.secondary.copy(alpha = 0.22f).compositeOver(p.paper),
            onSecondaryContainer = p.secondary,
            background = p.background,
            onBackground = p.textPrimary,
            surface = p.paper,
            onSurface = p.textPrimary,
            surfaceVariant = Color(0xFF2C2C2E),
            onSurfaceVariant = p.textSecondary,
            surfaceContainerLow = Color(0xFF232323),
            surfaceContainer = Color(0xFF282828),
            surfaceContainerHigh = Color(0xFF303030),
            outline = p.divider.copy(alpha = 0.9f),
            outlineVariant = p.divider,
            error = p.error,
            onError = Color.White,
            errorContainer = p.error.copy(alpha = 0.20f).compositeOver(p.paper),
            onErrorContainer = Color(0xFFFFCDD2),
        )
    } else {
        lightColorScheme(
            primary = p.primary,
            onPrimary = p.onPrimary,
            primaryContainer = p.primaryContainer,
            onPrimaryContainer = p.onPrimaryContainer,
            secondary = p.secondary,
            onSecondary = Color.White,
            secondaryContainer = p.secondary.copy(alpha = 0.12f).compositeOver(p.paper),
            onSecondaryContainer = p.secondary,
            background = p.background,
            onBackground = p.textPrimary,
            surface = p.paper,
            onSurface = p.textPrimary,
            surfaceVariant = Color(0xFFF0F2F5),
            onSurfaceVariant = p.textSecondary,
            surfaceContainerLow = Color(0xFFFAFAFA),
            surfaceContainer = Color(0xFFF3F5F8),
            surfaceContainerHigh = p.paper,
            outline = p.divider.copy(alpha = 0.9f),
            outlineVariant = p.divider,
            error = p.error,
            onError = Color.White,
            errorContainer = p.error.copy(alpha = 0.10f).compositeOver(p.paper),
            onErrorContainer = p.error,
        )
    }
}

/** MUI typography scale (h4..caption) with 300/400/500/700 Roboto-oriented weights. */
data class MuiTypography(
    val h5: TextStyle,
    val h6: TextStyle,
    val subtitle1: TextStyle,
    val subtitle2: TextStyle,
    val body1: TextStyle,
    val body2: TextStyle,
    val button: TextStyle,
    val caption: TextStyle,
)

fun muiTypography(): MuiTypography {
    val f = MuiTokens.fontFamily
    return MuiTypography(
        h5 = TextStyle(fontFamily = f, fontSize = 24.sp, fontWeight = MuiTokens.regular, lineHeight = 32.sp),
        h6 = TextStyle(fontFamily = f, fontSize = 20.sp, fontWeight = MuiTokens.medium, lineHeight = 28.sp),
        subtitle1 = TextStyle(fontFamily = f, fontSize = 16.sp, fontWeight = MuiTokens.regular, lineHeight = 24.sp),
        subtitle2 = TextStyle(fontFamily = f, fontSize = 14.sp, fontWeight = MuiTokens.medium, lineHeight = 20.sp),
        body1 = TextStyle(fontFamily = f, fontSize = 16.sp, fontWeight = MuiTokens.regular, lineHeight = 24.sp),
        body2 = TextStyle(fontFamily = f, fontSize = 14.sp, fontWeight = MuiTokens.regular, lineHeight = 20.sp),
        button = TextStyle(fontFamily = f, fontSize = 14.sp, fontWeight = MuiTokens.medium, lineHeight = 20.sp),
        caption = TextStyle(fontFamily = f, fontSize = 12.sp, fontWeight = MuiTokens.regular, lineHeight = 16.sp),
    )
}

fun muiComposeTypography(): Typography {
    val t = muiTypography()
    return Typography(
        headlineSmall = t.h5,
        titleLarge = t.h6,
        titleMedium = t.subtitle1,
        titleSmall = t.subtitle2,
        bodyLarge = t.body1,
        bodyMedium = t.body2,
        labelLarge = t.button,
        bodySmall = t.caption,
        labelSmall = t.caption.copy(fontWeight = MuiTokens.medium),
        displaySmall = t.h5.copy(fontSize = 34.sp, fontWeight = MuiTokens.light),
    )
}

enum class MuiButtonVariant { CONTAINED, OUTLINED, TEXT }
enum class MuiButtonTone { PRIMARY, SECONDARY, ERROR, NEUTRAL }

@Composable
fun MuiButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    variant: MuiButtonVariant = MuiButtonVariant.CONTAINED,
    tone: MuiButtonTone = MuiButtonTone.PRIMARY,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val scheme = androidx.compose.material3.MaterialTheme.colorScheme
    val container = when (tone) {
        MuiButtonTone.PRIMARY -> scheme.primary
        MuiButtonTone.SECONDARY -> scheme.secondary
        MuiButtonTone.ERROR -> scheme.error
        MuiButtonTone.NEUTRAL -> scheme.surfaceVariant
    }
    val onContainer = when (tone) {
        MuiButtonTone.PRIMARY -> scheme.onPrimary
        MuiButtonTone.SECONDARY -> scheme.onSecondary
        MuiButtonTone.ERROR -> scheme.onError
        MuiButtonTone.NEUTRAL -> scheme.onSurface
    }
    val shape = RoundedCornerShape(MuiTokens.borderRadius)
    val alpha = if (enabled) 1f else 0.38f
    val bg = when (variant) {
        MuiButtonVariant.CONTAINED -> container.copy(alpha = alpha)
        else -> Color.Transparent
    }
    val fg = when (variant) {
        MuiButtonVariant.CONTAINED -> onContainer.copy(alpha = alpha)
        MuiButtonVariant.OUTLINED -> container.copy(alpha = alpha)
        MuiButtonVariant.TEXT -> container.copy(alpha = alpha)
    }
    Row(
        modifier = modifier
            .background(bg, shape)
            .let {
                if (variant == MuiButtonVariant.OUTLINED) {
                    it.border(1.dp, container.copy(alpha = if (enabled) 0.55f else 0.2f), shape)
                } else it
            }
            .padding(contentPadding)
            .clickable(enabled = enabled, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
fun MuiCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    elevation: androidx.compose.ui.unit.Dp = MuiTokens.elevationLow,
    cornerRadius: androidx.compose.ui.unit.Dp = MuiTokens.borderRadius,
    contentPadding: PaddingValues = PaddingValues(MuiTokens.spacingMd),
    containerColor: Color = androidx.compose.material3.MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val shadow = if (elevation > 0.dp) Modifier.shadow(elevation, shape, clip = false) else Modifier
    val clickable = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Column(
        modifier = modifier
            .then(shadow)
            .background(containerColor, shape)
            .then(clickable)
            .padding(contentPadding),
        content = content,
    )
}

@Composable
fun MuiChip(
    text: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    outlined: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val scheme = androidx.compose.material3.MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    val bg = when {
        selected -> scheme.primaryContainer
        outlined -> Color.Transparent
        else -> scheme.surfaceVariant
    }
    val fg = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant
    androidx.compose.material3.Text(
        text = text,
        style = muiTypography().caption.copy(fontWeight = MuiTokens.medium),
        color = fg,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .background(bg, shape)
            .let {
                if (outlined && !selected) it.border(1.dp, scheme.outline.copy(alpha = 0.5f), shape) else it
            }
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

@Composable
fun MuiAppBar(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val scheme = androidx.compose.material3.MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(MuiTokens.elevationLow)
            .background(scheme.surface)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (navigationIcon != null) navigationIcon()
        Column(modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
            androidx.compose.material3.Text(
                text = title,
                style = muiTypography().h6,
                color = scheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrEmpty()) {
                androidx.compose.material3.Text(
                    text = subtitle,
                    style = muiTypography().body2,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}

@Composable
fun MuiTabs(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = androidx.compose.material3.MaterialTheme.colorScheme
    Row(modifier = modifier.fillMaxWidth().background(scheme.surface)) {
        tabs.forEachIndexed { index, label ->
            val selected = index == selectedTabIndex
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onTabSelected(index) }
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                androidx.compose.material3.Text(
                    text = label,
                    style = muiTypography().subtitle2,
                    color = if (selected) scheme.primary else scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                androidx.compose.foundation.layout.Spacer(Modifier.height(8.dp))
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .fillMaxWidth(0.45f)
                        .height(if (selected) 2.dp else 0.dp)
                        .background(scheme.primary),
                )
            }
        }
    }
}
