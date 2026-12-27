package com.defaultnotes.app.ui

import androidx.compose.runtime.Composable
import com.defaultnotes.app.model.AppSettings
import com.defaultnotes.app.model.Note

/**
 * Platform bridge for the Mochi UI style (uiStyle = 2).
 * Android uses the real io.github.feice11:mochi-compose library; iOS renders
 * the equivalent grouped iOS-style layout with shared Compose primitives
 * because mochi-compose currently publishes Android/JVM targets only.
 */
@Composable
expect fun MochiThemeShell(accentArgb: Int, isDark: Boolean, content: @Composable () -> Unit)

@Composable
expect fun MochiSettingsScreen(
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
)
