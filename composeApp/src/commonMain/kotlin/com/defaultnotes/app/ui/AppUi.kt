package com.defaultnotes.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Badge
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.NavigationBarItem as MiuixNavigationBarItem
import androidx.compose.material3.NavigationBarItem as M3NavigationBarItem
import top.yukonga.miuix.kmp.basic.SnackbarDuration
import top.yukonga.miuix.kmp.basic.rememberTopAppBarState
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

val LocalUseMaterial3 = staticCompositionLocalOf { false }
val LocalUiStyle = staticCompositionLocalOf { 0 }
val LocalAccentColor = staticCompositionLocalOf { 0 }

@Composable
fun isMaterialUi(): Boolean = LocalUseMaterial3.current

@Composable
fun isMochiUi(): Boolean = LocalUiStyle.current == 2

@Composable
fun currentUiStyle(): Int = LocalUiStyle.current

private val M3LightColors = lightColorScheme(
    primary = Color(0xFFB56700),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDCB8),
    onPrimaryContainer = Color(0xFF3D2300),
    secondary = Color(0xFF755943),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDCC1),
    onSecondaryContainer = Color(0xFF2B1709),
    tertiaryContainer = Color(0xFFE8E2D5),
    background = Color(0xFFFFFBFF),
    onBackground = Color(0xFF201A17),
    surface = Color(0xFFFFFBFF),
    onSurface = Color(0xFF201A17),
    surfaceVariant = Color(0xFFF5E6DA),
    onSurfaceVariant = Color(0xFF52443B),
    outline = Color(0xFF84746B),
    outlineVariant = Color(0xFFD7C2B6),
    error = Color(0xFFBA1A1A),
)

private val M3DarkColors = darkColorScheme(
    primary = Color(0xFFFFB870),
    onPrimary = Color(0xFF452B00),
    primaryContainer = Color(0xFF5F4100),
    onPrimaryContainer = Color(0xFFFFDCB8),
    secondary = Color(0xFFE5BFA4),
    onSecondary = Color(0xFF422B1B),
    secondaryContainer = Color(0xFF5B412D),
    onSecondaryContainer = Color(0xFFFFDCC1),
    tertiaryContainer = Color(0xFF4B463C),
    background = Color(0xFF19120D),
    onBackground = Color(0xFFF2DFD6),
    surface = Color(0xFF19120D),
    onSurface = Color(0xFFF2DFD6),
    surfaceVariant = Color(0xFF52443B),
    onSurfaceVariant = Color(0xFFD7C2B6),
    outline = Color(0xFF9F8D84),
    outlineVariant = Color(0xFF52443B),
    error = Color(0xFFFFB4AB),
)

fun appM3ColorScheme(isDark: Boolean): ColorScheme = if (isDark) M3DarkColors else M3LightColors

// Accent presets shared by the Miuix and Material 3 themes. Index 0 = default warm orange.
val AccentColors: List<Color> = listOf(
    Color(0xFFB56700), // Sunset Orange (default)
    Color(0xFF1F6FEB), // Ocean Blue
    Color(0xFF2E7D32), // Forest Green
    Color(0xFF7B4FCF), // Lavender
    Color(0xFFC2185B), // Rose Red
    Color(0xFFB8860B), // Amber Gold
)

fun accentColorAt(index: Int): Color = AccentColors.getOrElse(index) { AccentColors[0] }

fun mochiAppPalette(isDark: Boolean, accent: Color): AppPalette = if (isDark) {
    AppPalette(
        primary = lerp(accent, Color.White, 0.35f),
        onPrimary = Color(0xFF140E08),
        primaryContainer = accent.copy(alpha = 0.22f).compositeOver(Color(0xFF1C1C1E)),
        onPrimaryContainer = lerp(accent, Color.White, 0.45f),
        background = Color(0xFF000000),
        onBackground = Color(0xFFF2F2F7),
        surface = Color(0xFF1C1C1E),
        onSurface = Color(0xFFF2F2F7),
        surfaceVariant = Color(0xFF2C2C2E),
        onSurfaceVariant = Color(0xFFAEAEB2),
        outline = Color(0xFF48484A),
        error = Color(0xFFFF453A),
    )
} else {
    AppPalette(
        primary = accent,
        onPrimary = Color.White,
        primaryContainer = accent.copy(alpha = 0.12f).compositeOver(Color.White),
        onPrimaryContainer = accent,
        background = Color(0xFFF2F2F7),
        onBackground = Color(0xFF1C1C1E),
        surface = Color.White,
        onSurface = Color(0xFF1C1C1E),
        surfaceVariant = Color(0xFFE5E5EA),
        onSurfaceVariant = Color(0xFF6E6E73),
        outline = Color(0xFFC7C7CC),
        error = Color(0xFFFF3B30),
    )
}

@Composable
fun AppTheme(
    themeMode: Int,
    useMaterial3: Boolean,
    accentColor: Int = 0,
    uiStyle: Int = 0,
    content: @Composable () -> Unit,
) {
    val custom = accentColor in 1 until AccentColors.size
    val accent = accentColorAt(accentColor)
    val controller = remember(themeMode, accentColor) {
        ThemeController(
            colorSchemeMode = when (themeMode) {
                1 -> ColorSchemeMode.Light
                2 -> ColorSchemeMode.Dark
                else -> ColorSchemeMode.System
            },
            keyColor = if (custom) accent else null,
        )
    }
    MiuixTheme(controller = controller) {
        val isDark = MiuixTheme.colorScheme.background.luminance() < 0.5f
        val base = appM3ColorScheme(isDark)
        val scheme = if (custom) {
            val p = if (isDark) lerp(accent, Color.White, 0.35f) else accent
            base.copy(
                primary = p,
                onPrimary = if (isDark) Color(0xFF1A1200) else Color.White,
                primaryContainer = p.copy(alpha = 0.18f).compositeOver(base.surface),
                onPrimaryContainer = p,
            )
        } else {
            base
        }
        val isMui = uiStyle.coerceIn(0, 2) == 1
        val materialScheme = if (isMui) muiColorScheme(isDark, accentColor) else scheme
        val materialTypography = if (isMui) muiComposeTypography() else androidx.compose.material3.Typography()
        MaterialTheme(colorScheme = materialScheme, typography = materialTypography) {
            val wrapped: @Composable () -> Unit = {
                CompositionLocalProvider(
                    LocalUseMaterial3 provides useMaterial3,
                    LocalUiStyle provides uiStyle.coerceIn(0, 2),
                    LocalAccentColor provides accentColor,
                    LocalMuiStyle provides isMui,
                ) {
                    content()
                }
            }
            if (uiStyle == 2) {
                MochiThemeShell(accentArgb = accent.toArgb(), isDark = isDark, content = wrapped)
            } else {
                wrapped()
            }
        }
    }
}

data class AppPalette(
    val primary: Color,
    val secondary: Color = primary,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val error: Color,
)

@Composable
fun appColors(): AppPalette = when {
    isMochiUi() -> {
        val s = MiuixTheme.colorScheme
        mochiAppPalette(s.background.luminance() < 0.5f, accentColorAt(LocalAccentColor.current))
    }
    isMaterialUi() -> {
        val s = MaterialTheme.colorScheme
        AppPalette(
            primary = s.primary,
            secondary = s.secondary,
            onPrimary = s.onPrimary,
            primaryContainer = s.primaryContainer,
            onPrimaryContainer = s.onPrimaryContainer,
            background = s.background,
            onBackground = s.onBackground,
            surface = s.surface,
            onSurface = s.onSurface,
            surfaceVariant = s.surfaceVariant,
            onSurfaceVariant = s.onSurfaceVariant,
            outline = s.outline,
            error = s.error,
        )
    }
    else -> {
        val s = MiuixTheme.colorScheme
        AppPalette(
            primary = s.primary,
            secondary = s.secondary,
            onPrimary = s.onPrimary,
            primaryContainer = s.primary.copy(alpha = 0.14f),
            onPrimaryContainer = s.primary,
            background = s.background,
            onBackground = s.onBackground,
            surface = s.surface,
            onSurface = s.onSurface,
            surfaceVariant = s.surfaceVariant,
            onSurfaceVariant = s.onSurfaceVariantSummary,
            outline = s.outline,
            error = s.error,
        )
    }
}

data class AppTextStyles(
    val title2: TextStyle,
    val title3: TextStyle,
    val title4: TextStyle,
    val headline1: TextStyle,
    val headline2: TextStyle,
    val main: TextStyle,
    val body2: TextStyle,
    val footnote1: TextStyle,
    val footnote2: TextStyle,
    val paragraph: TextStyle,
    val button: TextStyle,
)

@Composable
fun appTextStyles(): AppTextStyles = if (isMuiStyle()) {
    val t = muiTypography()
    AppTextStyles(
        title2 = t.h5,
        title3 = t.h6,
        title4 = t.subtitle1.copy(fontWeight = MuiTokens.medium),
        headline1 = t.h5.copy(fontWeight = MuiTokens.bold),
        headline2 = t.h6.copy(fontWeight = MuiTokens.bold),
        main = t.body1,
        body2 = t.body2,
        footnote1 = t.button,
        footnote2 = t.caption,
        paragraph = t.body1,
        button = t.button,
    )
} else if (isMaterialUi()) {
    val t = MaterialTheme.typography
    AppTextStyles(
        title2 = t.headlineSmall.copy(fontWeight = FontWeight.Bold),
        title3 = t.titleLarge.copy(fontWeight = FontWeight.SemiBold),
        title4 = t.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        headline1 = t.headlineMedium.copy(fontWeight = FontWeight.Bold),
        headline2 = t.headlineSmall.copy(fontWeight = FontWeight.Bold),
        main = t.bodyLarge,
        body2 = t.bodyMedium,
        footnote1 = t.labelLarge.copy(fontWeight = FontWeight.Medium),
        footnote2 = t.bodySmall,
        paragraph = t.bodyLarge,
        button = t.labelLarge.copy(fontWeight = FontWeight.Medium),
    )
} else {
    val t = MiuixTheme.textStyles
    AppTextStyles(
        title2 = t.title2,
        title3 = t.title3,
        title4 = t.title4,
        headline1 = t.headline1,
        headline2 = t.headline2,
        main = t.main,
        body2 = t.body2,
        footnote1 = t.footnote1,
        footnote2 = t.footnote2,
        paragraph = t.paragraph,
        button = t.button,
    )
}

@Composable
fun AppText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = appTextStyles().main,
    color: Color = Color.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    textAlign: TextAlign? = null,
) {
    if (isMaterialUi()) {
        androidx.compose.material3.Text(
            text = text,
            modifier = modifier,
            style = style,
            color = color,
            maxLines = maxLines,
            overflow = overflow,
            textAlign = textAlign,
        )
    } else {
        top.yukonga.miuix.kmp.basic.Text(
            text = text,
            modifier = modifier,
            style = style,
            color = color,
            maxLines = maxLines,
            overflow = overflow,
            textAlign = textAlign ?: TextAlign.Unspecified,
        )
    }
}

@Composable
fun AppText(
    text: androidx.compose.ui.text.AnnotatedString,
    modifier: Modifier = Modifier,
    style: TextStyle = appTextStyles().main,
    color: Color = Color.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    textAlign: TextAlign? = null,
) {
    if (isMaterialUi()) {
        androidx.compose.material3.Text(
            text = text,
            modifier = modifier,
            style = style,
            color = color,
            maxLines = maxLines,
            overflow = overflow,
            textAlign = textAlign,
        )
    } else {
        top.yukonga.miuix.kmp.basic.Text(
            text = text,
            modifier = modifier,
            style = style,
            color = color,
            maxLines = maxLines,
            overflow = overflow,
            textAlign = textAlign ?: TextAlign.Unspecified,
        )
    }
}

@Composable
fun AppIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = appColors().onSurface,
) {
    if (isMaterialUi()) {
        androidx.compose.material3.Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            modifier = modifier,
            tint = tint,
        )
    } else {
        top.yukonga.miuix.kmp.basic.Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            modifier = modifier,
            tint = tint,
        )
    }
}

@Composable
fun AppIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    if (isMaterialUi()) {
        androidx.compose.material3.IconButton(onClick = onClick, modifier = modifier, content = content)
    } else {
        top.yukonga.miuix.kmp.basic.IconButton(onClick = onClick, modifier = modifier) {
            content()
        }
    }
}

@Composable
fun AppScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    if (isMaterialUi()) {
        androidx.compose.material3.Scaffold(
            modifier = modifier,
            topBar = topBar,
            bottomBar = bottomBar,
            floatingActionButton = floatingActionButton,
            snackbarHost = snackbarHost,
            containerColor = MaterialTheme.colorScheme.background,
            content = content,
        )
    } else {
        top.yukonga.miuix.kmp.basic.Scaffold(
            modifier = modifier,
            topBar = topBar,
            bottomBar = bottomBar,
            floatingActionButton = floatingActionButton,
            snackbarHost = snackbarHost,
            content = content,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppSmallTopBar(
    title: String,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    if (isMuiStyle()) {
        MuiAppBar(
            title = title,
            navigationIcon = navigationIcon,
            actions = actions,
        )
    } else if (isMaterialUi()) {
        androidx.compose.material3.TopAppBar(
            title = {
                androidx.compose.material3.Text(
                    text = title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            navigationIcon = { navigationIcon?.invoke() },
            actions = actions,
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
            ),
        )
    } else {
        top.yukonga.miuix.kmp.basic.SmallTopAppBar(
            title = title,
            navigationIcon = navigationIcon ?: {},
            actions = actions,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppHomeTopBar(
    title: String,
    subtitle: String,
    actions: @Composable RowScope.() -> Unit = {},
) {
    if (isMuiStyle()) {
        MuiAppBar(
            title = title,
            subtitle = subtitle,
            actions = actions,
        )
    } else if (isMaterialUi()) {
        androidx.compose.material3.LargeTopAppBar(
            title = {
                Column {
                    androidx.compose.material3.Text(
                        text = title,
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                    if (subtitle.isNotEmpty()) {
                        androidx.compose.material3.Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            },
            actions = actions,
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
                scrolledContainerColor = MaterialTheme.colorScheme.surface,
            ),
        )
    } else {
        val scrollBehavior = MiuixScrollBehavior(rememberTopAppBarState())
        top.yukonga.miuix.kmp.basic.TopAppBar(
            title = title,
            largeTitle = title,
            subtitle = subtitle,
            scrollBehavior = scrollBehavior,
            actions = actions,
        )
    }
}

class AppCardColors(val background: Color, val content: Color)

@Composable
fun appCardColors(color: Color? = null, contentColor: Color? = null): AppCardColors {
    val palette = appColors()
    return if (isMaterialUi()) {
        AppCardColors(
            color ?: MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor ?: MaterialTheme.colorScheme.onSurface,
        )
    } else {
        AppCardColors(
            color ?: MiuixTheme.colorScheme.surfaceContainer,
            contentColor ?: MiuixTheme.colorScheme.onSurfaceContainer,
        )
    }
}

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    cornerRadius: Dp = 22.dp,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    colors: AppCardColors = appCardColors(),
    content: @Composable ColumnScope.() -> Unit,
) {
    if (isMuiStyle()) {
        MuiCard(
            modifier = modifier,
            onClick = onClick,
            elevation = MuiTokens.elevationLow,
            cornerRadius = MuiTokens.borderRadius,
            contentPadding = PaddingValues(MuiTokens.spacingMd),
            containerColor = colors.background,
            content = content,
        )
    } else if (isMaterialUi()) {
        val cardColors = CardDefaults.cardColors(
            containerColor = colors.background,
            contentColor = colors.content,
        )
        val shape: Shape = RoundedCornerShape(cornerRadius)
        if (onClick != null) {
            androidx.compose.material3.Card(
                onClick = onClick,
                modifier = modifier,
                shape = shape,
                colors = cardColors,
            ) {
                Column(modifier = Modifier.padding(contentPadding), content = content)
            }
        } else {
            androidx.compose.material3.Card(
                modifier = modifier,
                shape = shape,
                colors = cardColors,
            ) {
                Column(modifier = Modifier.padding(contentPadding), content = content)
            }
        }
    } else {
        top.yukonga.miuix.kmp.basic.Card(
            modifier = modifier,
            cornerRadius = cornerRadius,
            insideMargin = contentPadding,
            colors = top.yukonga.miuix.kmp.basic.CardDefaults.defaultColors(
                color = colors.background,
                contentColor = colors.content,
            ),
            onClick = onClick,
        ) {
            content()
        }
    }
}

@Composable
fun AppButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    primary: Boolean = false,
    danger: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val palette = appColors()
    if (isMuiStyle()) {
        MuiButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            variant = if (primary || danger) MuiButtonVariant.CONTAINED else MuiButtonVariant.OUTLINED,
            tone = when {
                danger -> MuiButtonTone.ERROR
                primary -> MuiButtonTone.PRIMARY
                else -> MuiButtonTone.PRIMARY
            },
            contentPadding = contentPadding,
            content = content,
        )
    } else if (isMaterialUi()) {
        val colors = when {
            danger -> ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            )

            primary -> ButtonDefaults.buttonColors()
            else -> ButtonDefaults.filledTonalButtonColors()
        }
        if (danger) {
            androidx.compose.material3.Button(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                shape = RoundedCornerShape(18.dp),
                colors = colors,
                contentPadding = contentPadding,
                content = content,
            )
        } else if (primary) {
            androidx.compose.material3.Button(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                shape = RoundedCornerShape(18.dp),
                colors = colors,
                contentPadding = contentPadding,
                content = content,
            )
        } else {
            androidx.compose.material3.FilledTonalButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                shape = RoundedCornerShape(18.dp),
                colors = colors,
                contentPadding = contentPadding,
                content = content,
            )
        }
    } else {
        val colors = when {
            danger -> top.yukonga.miuix.kmp.basic.ButtonDefaults.buttonColors(
                color = palette.error.copy(alpha = 0.12f),
                contentColor = palette.error,
            )

            primary -> top.yukonga.miuix.kmp.basic.ButtonDefaults.buttonColorsPrimary()
            else -> top.yukonga.miuix.kmp.basic.ButtonDefaults.buttonColors()
        }
        top.yukonga.miuix.kmp.basic.Button(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            cornerRadius = 20.dp,
            insideMargin = contentPadding,
            colors = colors,
            content = content,
        )
    }
}

@Composable
fun AppTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    if (isMuiStyle()) {
        MuiButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            variant = MuiButtonVariant.TEXT,
            tone = MuiButtonTone.PRIMARY,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        ) {
            AppText(text = text, style = muiTypography().button, maxLines = 1)
        }
    } else if (isMaterialUi()) {
        androidx.compose.material3.TextButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
        ) {
            androidx.compose.material3.Text(text, maxLines = 1)
        }
    } else {
        top.yukonga.miuix.kmp.basic.TextButton(
            text = text,
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
        )
    }
}

@Composable
fun AppSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (isMaterialUi()) {
        androidx.compose.material3.Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
        )
    } else {
        top.yukonga.miuix.kmp.basic.Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
        )
    }
}

@Composable
fun AppDivider(
    modifier: Modifier = Modifier,
    color: Color = appColors().outline.copy(alpha = 0.25f),
) {
    if (isMaterialUi()) {
        androidx.compose.material3.HorizontalDivider(modifier = modifier, color = color)
    } else {
        top.yukonga.miuix.kmp.basic.HorizontalDivider(modifier = modifier, color = color)
    }
}

@Composable
fun AppSectionTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    val palette = appColors()
    val styles = appTextStyles()
    if (isMaterialUi()) {
        AppText(
            text = text,
            style = styles.title4,
            color = palette.primary,
            modifier = modifier.padding(start = 8.dp, bottom = 6.dp),
        )
    } else {
        top.yukonga.miuix.kmp.basic.SmallTitle(
            text = text,
            insideMargin = PaddingValues(start = 6.dp, bottom = 6.dp),
            modifier = modifier,
        )
    }
}

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "",
    singleLine: Boolean = false,
    minLines: Int = 1,
    maxLines: Int = Int.MAX_VALUE,
    textStyle: TextStyle = appTextStyles().main,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val palette = appColors()
    if (isMaterialUi()) {
        androidx.compose.material3.OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            label = if (label.isNotEmpty()) {
                { androidx.compose.material3.Text(label, style = appTextStyles().body2) }
            } else {
                null
            },
            singleLine = singleLine,
            minLines = if (singleLine) 1 else minLines,
            maxLines = maxLines,
            textStyle = textStyle,
            keyboardOptions = keyboardOptions,
            shape = RoundedCornerShape(if (isMuiStyle()) MuiTokens.borderRadius else 16.dp),
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                focusedBorderColor = palette.primary,
                unfocusedBorderColor = palette.outline.copy(alpha = 0.45f),
                focusedLabelColor = palette.primary,
            ),
            leadingIcon = leadingIcon?.let { { it() } },
            trailingIcon = trailingIcon?.let { { it() } },
        )
    } else {
        top.yukonga.miuix.kmp.basic.TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            label = label,
            useLabelAsPlaceholder = label.isNotEmpty(),
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            textStyle = textStyle,
            keyboardOptions = keyboardOptions,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
        )
    }
}

@Suppress("DEPRECATION")
@Composable
fun AppTextFieldValue(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "",
    minLines: Int = 1,
    maxLines: Int = Int.MAX_VALUE,
    textStyle: TextStyle = appTextStyles().paragraph,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    val palette = appColors()
    if (isMaterialUi()) {
        androidx.compose.material3.OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            label = if (label.isNotEmpty()) {
                { androidx.compose.material3.Text(label, style = appTextStyles().body2) }
            } else {
                null
            },
            minLines = minLines,
            maxLines = maxLines,
            textStyle = textStyle,
            keyboardOptions = keyboardOptions,
            shape = RoundedCornerShape(if (isMuiStyle()) MuiTokens.borderRadius else 16.dp),
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                focusedBorderColor = palette.primary,
                unfocusedBorderColor = palette.outline.copy(alpha = 0.45f),
                focusedLabelColor = palette.primary,
            ),
        )
    } else {
        top.yukonga.miuix.kmp.basic.TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            insideMargin = DpSize(16.dp, 16.dp),
            cornerRadius = 20.dp,
            label = label,
            useLabelAsPlaceholder = label.isNotEmpty(),
            minLines = minLines,
            maxLines = maxLines,
            textStyle = textStyle,
            keyboardOptions = keyboardOptions,
        )
    }
}

class AppSnackbarHostState(
    val miuix: top.yukonga.miuix.kmp.basic.SnackbarHostState,
    val material: androidx.compose.material3.SnackbarHostState,
) {
    suspend fun showSnackbar(message: String) {
        if (materialSnackbarActive) {
            material.showSnackbar(message = message, duration = androidx.compose.material3.SnackbarDuration.Short)
        } else {
            miuix.showSnackbar(message = message, duration = SnackbarDuration.Short)
        }
    }

    internal var materialSnackbarActive: Boolean = false
}

@Composable
fun rememberAppSnackbarHostState(): AppSnackbarHostState {
    val m3 = isMaterialUi()
    val state = remember {
        AppSnackbarHostState(
            miuix = top.yukonga.miuix.kmp.basic.SnackbarHostState(),
            material = androidx.compose.material3.SnackbarHostState(),
        )
    }
    state.materialSnackbarActive = m3
    return state
}

@Composable
fun AppSnackbarHost(state: AppSnackbarHostState) {
    if (isMaterialUi()) {
        androidx.compose.material3.SnackbarHost(hostState = state.material)
    } else {
        top.yukonga.miuix.kmp.basic.SnackbarHost(state = state.miuix)
    }
}

@Composable
fun AppDialog(
    show: Boolean,
    title: String,
    summary: String? = null,
    onDismissRequest: () -> Unit,
    content: @Composable () -> Unit,
) {
    if (!show) return
    if (isMaterialUi()) {
        val palette = appColors()
        val styles = appTextStyles()
        Dialog(onDismissRequest = onDismissRequest) {
            androidx.compose.material3.Surface(
                shape = RoundedCornerShape(if (isMuiStyle()) 8.dp else 28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shadowElevation = if (isMuiStyle()) 24.dp else 0.dp,
                tonalElevation = if (isMuiStyle()) 0.dp else 6.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 22.dp),
                ) {
                    AppText(
                        text = title,
                        style = styles.title2,
                        color = palette.onSurface,
                    )
                    if (!summary.isNullOrEmpty()) {
                        AppText(
                            text = summary,
                            style = styles.body2,
                            color = palette.onSurfaceVariant,
                            modifier = Modifier.padding(top = 10.dp),
                        )
                    }
                    androidx.compose.foundation.layout.Spacer(Modifier.padding(top = 14.dp))
                    content()
                }
            }
        }
    } else {
        top.yukonga.miuix.kmp.overlay.OverlayDialog(
            show = true,
            title = title,
            summary = summary,
            onDismissRequest = onDismissRequest,
        ) {
            content()
        }
    }
}

@Composable
fun AppNavigationBar(content: @Composable RowScope.() -> Unit) {
    if (isMaterialUi()) {
        androidx.compose.material3.NavigationBar(
            containerColor = if (isMuiStyle()) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceContainer,
        ) {
            content()
        }
    } else {
        top.yukonga.miuix.kmp.basic.NavigationBar { content() }
    }
}

@Composable
fun RowScope.AppNavigationBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    label: String,
    badgeCount: Int = 0,
) {
    if (isMaterialUi()) {
        this.M3NavigationBarItem(
            selected = selected,
            onClick = onClick,
            icon = {
                if (badgeCount > 0) {
                    androidx.compose.material3.BadgedBox(
                        badge = {
                            Badge { androidx.compose.material3.Text(if (badgeCount > 99) "99+" else "$badgeCount") }
                        },
                    ) {
                        androidx.compose.material3.Icon(icon, contentDescription = label)
                    }
                } else {
                    androidx.compose.material3.Icon(icon, contentDescription = label)
                }
            },
            label = { androidx.compose.material3.Text(label, maxLines = 1) },
        )
    } else {
        this.MiuixNavigationBarItem(
            selected = selected,
            onClick = onClick,
            icon = icon,
            label = label,
            badge = if (badgeCount > 0) {
                {
                    top.yukonga.miuix.kmp.basic.Badge {
                        top.yukonga.miuix.kmp.basic.Text(if (badgeCount > 99) "99+" else "$badgeCount")
                    }
                }
            } else {
                null
            },
        )
    }
}

@Composable
fun AppFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    if (isMuiStyle()) {
        MuiButton(
            onClick = onClick,
            modifier = modifier,
            variant = MuiButtonVariant.CONTAINED,
            tone = MuiButtonTone.PRIMARY,
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            content = { content() },
        )
    } else if (isMaterialUi()) {
        androidx.compose.material3.ExtendedFloatingActionButton(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(18.dp),
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ) {
            content()
        }
    } else {
        top.yukonga.miuix.kmp.basic.FloatingActionButton(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(22.dp),
            minWidth = 138.dp,
            minHeight = 58.dp,
        ) {
            content()
        }
    }
}
