package com.defaultnotes.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.defaultnotes.app.data.PlatformActions
import com.defaultnotes.app.i18n.appStrings
import com.defaultnotes.app.i18n.tr
import com.defaultnotes.app.model.AppData
import com.defaultnotes.app.model.AppSettings
import com.defaultnotes.app.model.CustomTemplate
import com.defaultnotes.app.model.Note
import com.defaultnotes.app.model.Snippet
import com.defaultnotes.app.model.NoteFormat
import com.defaultnotes.app.model.serializeFullBackup
import com.defaultnotes.app.model.detectNoteFormat
import com.defaultnotes.app.model.exportOffice
import com.defaultnotes.app.model.noteToHtml
import com.defaultnotes.app.model.noteToJson
import com.defaultnotes.app.model.noteToMarkdown
import com.defaultnotes.app.model.noteToPlainText
import com.defaultnotes.app.model.officeFileName
import com.defaultnotes.app.model.officeToCsv
import com.defaultnotes.app.model.officeToPlainText

@Composable
private fun OptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    AppButton(
        onClick = onClick,
        primary = selected,
        contentPadding = PaddingValues(horizontal = 13.dp, vertical = 7.dp),
    ) {
        AppText(
            text = label,
            style = appTextStyles().footnote1,
            maxLines = 1,
        )
    }
}

@Composable
private fun PreviewBox(text: String, height: Int = 180) {
    val palette = appColors()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(palette.surfaceVariant)
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
    ) {
        AppText(
            text = text,
            style = appTextStyles().footnote2.copy(
                fontFamily = FontFamily.Monospace,
                lineHeight = 18.sp,
            ),
            color = palette.onSurface,
        )
    }
}

@Composable
fun ExportNoteDialog(
    note: Note,
    actions: PlatformActions,
    onDismiss: () -> Unit,
    onMessage: (String) -> Unit,
) {
    val strings = appStrings()
    val office = note.office
    val isOffice = note.format.isOffice && office != null
    var selectedFormat by remember { mutableIntStateOf(0) }

    val formatLabels = if (isOffice && note.format == NoteFormat.EXCEL) {
        listOf("CSV", strings.plainTextLabel, "HTML", "JSON")
    } else {
        listOf("Markdown", strings.plainTextLabel, "HTML", "JSON")
    }
    val text = remember(note, selectedFormat) {
        when (selectedFormat) {
            0 -> if (isOffice && note.format == NoteFormat.EXCEL) officeToCsv(office!!) else noteToMarkdown(note, strings.exportLabelTags, strings.exportLabelCategory, strings.exportLabelUpdated)
            1 -> noteToPlainText(note, strings.exportLabelCategory, strings.exportLabelTags, strings.exportLabelUpdated)
            2 -> noteToHtml(note)
            else -> noteToJson(note)
        }
    }

    AppDialog(
        show = true,
        title = strings.exportAndShare,
        summary = if (isOffice) strings.exportOfficeSummary else strings.exportTextSummary,
        onDismissRequest = onDismiss,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (isOffice && office != null) {
                NativeFileButtons(note, office, actions, onMessage)
                Spacer(Modifier.height(14.dp))
                AppDivider()
                Spacer(Modifier.height(12.dp))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                formatLabels.forEachIndexed { index, label ->
                    OptionChip(
                        label = label,
                        selected = selectedFormat == index,
                        onClick = { selectedFormat = index },
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            PreviewBox(text = text)
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AppTextButton(
                    text = "复制",
                    onClick = {
                        actions.copyText(text)
                        onMessage(tr(strings.copiedFormatMsg, formatLabels[selectedFormat]))
                    },
                    modifier = Modifier.weight(1f),
                )
                AppButton(
                    onClick = { actions.shareText(note.displayTitle, text) },
                    primary = true,
                    modifier = Modifier.weight(1f),
                ) {
                    AppText(strings.shareTextBtn)
                }
            }
        }
    }
}

@Composable
private fun NativeFileButtons(
    note: Note,
    office: com.defaultnotes.app.model.OfficeDocument,
    actions: PlatformActions,
    onMessage: (String) -> Unit,
) {
    val palette = appColors()
    val styles = appTextStyles()
    val strings = appStrings()
    val nativeName = officeFileName(note.title.ifBlank { note.displayTitle }, note.format)
    val nativeBytes = remember(note, office) { exportOffice(note.format, note.title, office) }
    val kb = nativeBytes.size / 1024.0
    val sizeText = if (kb < 10) "${(kb * 10).toInt() / 10.0} KB" else "${kb.toInt()} KB"
    Column(modifier = Modifier.fillMaxWidth()) {
        AppText(
            text = tr(strings.nativeFileLabel, nativeName, sizeText),
            style = styles.title4,
            color = palette.onSurface,
        )
        AppText(
            text = strings.nativeFileHint,
            style = styles.footnote2,
            color = palette.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 10.dp),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AppButton(
                onClick = {
                    val message = actions.saveFile(nativeName, nativeBytes, note.format.mimeType)
                    onMessage(message)
                },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
            ) {
                AppText(strings.saveFileBtn, style = styles.footnote1)
            }
            AppButton(
                onClick = {
                    val error = actions.shareFile(nativeName, nativeBytes, note.format.mimeType)
                    onMessage(error ?: strings.shareFileOpenedMsg)
                },
                primary = true,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
            ) {
                AppText(strings.shareFileBtn, style = styles.footnote1)
            }
        }
    }
}

@Composable
fun ExportBackupDialog(
    settings: AppSettings,
    notes: List<Note>,
    actions: PlatformActions,
    customCategories: List<String> = emptyList(),
    customTemplates: List<CustomTemplate> = emptyList(),
    snippets: List<Snippet> = emptyList(),
    reviewCards: List<com.defaultnotes.app.model.ReviewCard> = emptyList(),
    reviewLogs: List<com.defaultnotes.app.model.ReviewLog> = emptyList(),
    onDismiss: () -> Unit,
    onMessage: (String) -> Unit,
) {
    val text = remember(settings, notes, customCategories, customTemplates, snippets, reviewCards, reviewLogs) {
        serializeFullBackup(
            AppData(
                notes = notes,
                settings = settings,
                customCategories = customCategories,
                customTemplates = customTemplates,
                snippets = snippets,
                reviewCards = reviewCards,
                reviewLogs = reviewLogs,
            ),
            APP_VERSION,
        )
    }
    val strings = appStrings()
    AppDialog(
        show = true,
        title = strings.exportBackupRowTitle,
        summary = strings.exportBackupSummary,
        onDismissRequest = onDismiss,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            PreviewBox(text = text)
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AppTextButton(
                    text = "复制",
                    onClick = {
                        actions.copyText(text)
                        onMessage(strings.copiedBackupMsg)
                    },
                    modifier = Modifier.weight(1f),
                )
                AppButton(
                    onClick = { actions.shareText(strings.backupShareTitle, text) },
                    primary = true,
                    modifier = Modifier.weight(1f),
                ) {
                    AppText(strings.shareBtn)
                }
            }
        }
    }
}

@Composable
fun ImportDialog(
    actions: PlatformActions,
    onDismiss: () -> Unit,
    onImportText: (String, NoteFormat) -> Unit,
    onImportBackup: (String) -> Unit,
    onImportOffice: () -> Unit,
    onMessage: (String) -> Unit,
) {
    val strings = appStrings()
    var text by remember { mutableStateOf("") }
    var formatChoice by remember { mutableIntStateOf(-1) }
    val formatOptions = listOf(strings.formatAuto, strings.formatPlainLabel, "Markdown", strings.formatChecklistLabel)

    AppDialog(
        show = true,
        title = strings.importDialogTitle,
        summary = strings.importDialogSummary,
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            AppButton(
                onClick = {
                    onDismiss()
                    onImportOffice()
                },
                primary = true,
                modifier = Modifier.fillMaxWidth(),
            ) {
                AppText(strings.chooseLocalOfficeBtn, style = appTextStyles().footnote1)
            }
            Spacer(Modifier.height(14.dp))
            AppDivider()
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AppTextButton(
                    text = strings.pasteFromClipboardBtn,
                    onClick = {
                        val clip = actions.readClipboard()
                        if (clip.isNullOrBlank()) {
                            onMessage(strings.clipboardEmptyText)
                        } else {
                            text = clip
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
                if (text.isNotEmpty()) {
                    AppTextButton(
                        text = strings.clear,
                        onClick = { text = "" },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            AppTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.fillMaxWidth(),
                label = strings.importTextFieldLabel,
                minLines = 4,
                maxLines = 6,
                textStyle = appTextStyles().body2,
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                formatOptions.forEachIndexed { index, label ->
                    OptionChip(
                        label = label,
                        selected = formatChoice == index - 1,
                        onClick = { formatChoice = index - 1 },
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AppTextButton(
                    text = strings.restoreJsonBtn,
                    onClick = {
                        val trimmed = text.trim()
                        if (!trimmed.startsWith("{")) {
                            onMessage(strings.jsonStartBraceMsg)
                        } else {
                            onImportBackup(trimmed)
                            onDismiss()
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
                AppButton(
                    onClick = {
                        val format = when (formatChoice) {
                            0 -> NoteFormat.PLAIN
                            1 -> NoteFormat.MARKDOWN
                            2 -> NoteFormat.CHECKLIST
                            else -> detectNoteFormat(text)
                        }
                        onImportText(text, format)
                        onDismiss()
                    },
                    enabled = text.isNotBlank(),
                    primary = true,
                    modifier = Modifier.weight(1f),
                ) {
                    AppText(strings.importAsNoteBtn)
                }
            }
        }
    }
}
