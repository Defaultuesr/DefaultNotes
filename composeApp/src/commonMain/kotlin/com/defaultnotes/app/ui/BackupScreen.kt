package com.defaultnotes.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.defaultnotes.app.data.PlatformActions
import com.defaultnotes.app.data.currentTimeMillis
import com.defaultnotes.app.i18n.appStrings
import com.defaultnotes.app.i18n.tr
import com.defaultnotes.app.model.AppData
import com.defaultnotes.app.model.parseFullBackup
import com.defaultnotes.app.model.serializeFullBackup
import com.defaultnotes.app.model.summarizeFullBackup

@Composable
fun BackupScreen(
    data: AppData,
    actions: PlatformActions,
    canUndo: Boolean,
    onMerge: (AppData) -> Unit,
    onReplace: (AppData) -> Unit,
    onUndo: () -> Unit,
    onBack: () -> Unit,
) {
    val strings = appStrings()
    val palette = appColors()
    val styles = appTextStyles()
    val exportText = remember(data) { serializeFullBackup(data, APP_VERSION, currentTimeMillis()) }
    var importText by remember { mutableStateOf("") }
    var notice by remember { mutableStateOf<String?>(null) }
    val parsed = remember(importText) { if (importText.isBlank()) null else parseFullBackup(importText) }
    val summary = remember(parsed) { summarizeFullBackup(parsed) }

    val navEventState = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(state = navEventState, isBackEnabled = true, onBackCompleted = onBack)

    AppScaffold(
        topBar = {
            AppSmallTopBar(
                title = strings.backupTitle,
                navigationIcon = {
                    AppIconButton(onClick = onBack) {
                        AppIcon(imageVector = AppIcons.Back, contentDescription = strings.back)
                    }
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
                AppText(text = strings.backupSummary, style = styles.body2, color = palette.onSurfaceVariant)
            }

            if (notice != null) {
                item(key = "notice") {
                    AppCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 16.dp,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        colors = appCardColors(color = palette.primary.copy(alpha = 0.12f)),
                    ) {
                        AppText(
                            text = notice!!,
                            style = styles.footnote1,
                            color = palette.primary,
                            maxLines = 2,
                        )
                    }
                }
            }

            if (canUndo) {
                item(key = "undo") {
                    AppCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 18.dp,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        colors = appCardColors(color = palette.primary.copy(alpha = 0.12f)),
                    ) {
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            AppText(
                                text = strings.backupReplaceHint,
                                style = styles.footnote2,
                                color = palette.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(8.dp))
                            AppTextButton(
                            text = strings.backupUndoBtn,
                            onClick = {
                                onUndo()
                                notice = strings.backupUndoMsg
                            },
                        )
                        }
                    }
                }
            }

            item(key = "export") {
                AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, contentPadding = PaddingValues(16.dp)) {
                    AppText(text = strings.backupExportSection, style = styles.title3, color = palette.onSurface)
                    Spacer(Modifier.height(6.dp))
                    AppText(
                        text = tr(
                            strings.backupSummaryNotes,
                            data.notes.count { !it.isDeleted },
                            data.notes.count { it.isDeleted },
                        ),
                        style = styles.footnote2,
                        color = palette.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    AppText(
                        text = tr(
                            strings.backupSummaryExtras,
                            data.customCategories.size,
                            data.customTemplates.size,
                            data.snippets.size,
                        ),
                        style = styles.footnote2,
                        color = palette.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(12.dp))
                    AppText(
                        text = exportText,
                        style = styles.footnote2,
                        color = palette.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 130.dp)
                            .verticalScroll(rememberScrollState()),
                        maxLines = 6,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AppButton(
                            onClick = { actions.copyText(exportText) },
                            modifier = Modifier.weight(1f),
                        ) {
                            AppText(strings.backupExportBtn, style = styles.footnote1, maxLines = 1)
                        }
                        AppButton(
                            onClick = { actions.shareText(strings.backupTitle, exportText) },
                            primary = true,
                            modifier = Modifier.weight(1f),
                        ) {
                            AppText(strings.backupShareBtn, style = styles.footnote1, maxLines = 1)
                        }
                    }
                }
            }

            item(key = "restore") {
                AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, contentPadding = PaddingValues(16.dp)) {
                    AppText(text = strings.backupRestoreSection, style = styles.title3, color = palette.onSurface)
                    Spacer(Modifier.height(10.dp))
                    AppTextField(
                        value = importText,
                        onValueChange = { importText = it },
                        label = strings.backupPasteLabel,
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4,
                        maxLines = 8,
                    )
                    Spacer(Modifier.height(8.dp))
                    AppTextButton(
                        text = strings.backupPasteClipboardBtn,
                        onClick = { actions.readClipboard()?.let { importText = it } },
                    )
                    Spacer(Modifier.height(6.dp))
                    if (importText.isNotBlank()) {
                        AppText(
                            text = if (summary.valid) tr(strings.backupValidateOk, summary.activeNotes)
                            else strings.backupValidateFail,
                            style = styles.footnote2,
                            color = if (summary.valid) palette.primary else palette.error,
                            maxLines = 2,
                        )
                        if (summary.valid) {
                            AppText(
                                text = tr(
                                    strings.backupSummaryExtras,
                                    summary.categories,
                                    summary.templates,
                                    summary.snippets,
                                ),
                                style = styles.footnote2,
                                color = palette.onSurfaceVariant,
                                maxLines = 2,
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AppButton(
                            onClick = {
                                val incoming = parsed?.data ?: return@AppButton
                                val added = incoming.notes.count { inc -> data.notes.none { it.id == inc.id } }
                                val updated = incoming.notes.count { inc ->
                                    data.notes.firstOrNull { it.id == inc.id }?.let { inc.updatedAt > it.updatedAt } == true
                                }
                                onMerge(incoming)
                                notice = tr(strings.backupMergedMsg, added, updated)
                                importText = ""
                            },
                            enabled = parsed != null,
                            modifier = Modifier.weight(1f),
                        ) {
                            AppText(strings.backupMergeBtn, style = styles.footnote1, maxLines = 1)
                        }
                        AppButton(
                            onClick = {
                                val incoming = parsed?.data ?: return@AppButton
                                onReplace(incoming)
                                notice = tr(strings.backupReplacedMsg, incoming.notes.count { !it.isDeleted })
                                importText = ""
                            },
                            enabled = parsed != null,
                            danger = true,
                            modifier = Modifier.weight(1f),
                        ) {
                            AppText(strings.backupReplaceBtn, style = styles.footnote1, maxLines = 1)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    AppText(
                        text = strings.backupReplaceHint,
                        style = styles.footnote2,
                        color = palette.onSurfaceVariant,
                        maxLines = 2,
                    )
                }
            }
        }
    }
}
