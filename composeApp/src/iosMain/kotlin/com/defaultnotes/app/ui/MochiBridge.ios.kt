package com.defaultnotes.app.ui

import androidx.compose.runtime.Composable
import com.defaultnotes.app.model.AppSettings
import com.defaultnotes.app.model.Note

/**
 * mochi-compose publishes Android/JVM variants only; iOS renders the shared
 * Mochi-style grouped layout with Compose Multiplatform primitives so the
 * third UI style stays consistent across both platforms.
 */
@Composable
actual fun MochiThemeShell(accentArgb: Int, isDark: Boolean, content: @Composable () -> Unit) {
    content()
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
    MochiFallbackSettings(
        settings = settings,
        notes = notes,
        onSettingsChange = onSettingsChange,
        onOpenStats = onOpenStats,
        onOpenGraph = onOpenGraph,
        onOpenDuplicates = onOpenDuplicates,
        onOpenSnippets = onOpenSnippets,
        onOpenCalendar = onOpenCalendar,
        onOpenBackup = onOpenBackup,
        onOpenDailyJournal = onOpenDailyJournal,
        onOpenAi = onOpenAi,
        onBack = onBack,
    )
}
