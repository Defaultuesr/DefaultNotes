package com.defaultnotes.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import top.yukonga.miuix.kmp.theme.MiuixTheme

data class NotePaper(
    val name: String,
    val light: Color,
    val dark: Color,
    val accentLight: Color,
    val accentDark: Color,
)

val NotePapers: List<NotePaper> = listOf(
    NotePaper("纸白", Color(0xFFFFFFFF), Color(0xFF2B2B2E), Color(0xFF6B6B70), Color(0xFFC9C9CE)),
    NotePaper("暖阳", Color(0xFFFFF4D9), Color(0xFF3A3121), Color(0xFFD98A12), Color(0xFFFFC45C)),
    NotePaper("薄荷", Color(0xFFE4F5EB), Color(0xFF1F382C), Color(0xFF2F9468), Color(0xFF72D6A6)),
    NotePaper("晴空", Color(0xFFE6F1FF), Color(0xFF1F3047), Color(0xFF3276E8), Color(0xFF7FB2FF)),
    NotePaper("薰衣草", Color(0xFFF0E8FF), Color(0xFF312A45), Color(0xFF7D5FE0), Color(0xFFB8A1FF)),
    NotePaper("蜜桃", Color(0xFFFFE9E2), Color(0xFF442A24), Color(0xFFD96A4A), Color(0xFFFFA58C)),
)

data class ResolvedPaper(
    val name: String,
    val background: Color,
    val content: Color,
    val secondary: Color,
    val accent: Color,
)

@Composable
fun rememberResolvedPaper(index: Int): ResolvedPaper {
    val scheme = MiuixTheme.colorScheme
    val isDark = scheme.background.luminance() < 0.5f
    val paper = NotePapers[index.coerceIn(0, NotePapers.lastIndex)]
    return remember(index, isDark, paper) {
        if (isDark) {
            ResolvedPaper(
                name = paper.name,
                background = paper.dark,
                content = Color(0xFFF5EEE5),
                secondary = Color(0xFFF5EEE5).copy(alpha = 0.62f),
                accent = paper.accentDark,
            )
        } else {
            ResolvedPaper(
                name = paper.name,
                background = paper.light,
                content = Color(0xFF2A241E),
                secondary = Color(0xFF2A241E).copy(alpha = 0.58f),
                accent = paper.accentLight,
            )
        }
    }
}
