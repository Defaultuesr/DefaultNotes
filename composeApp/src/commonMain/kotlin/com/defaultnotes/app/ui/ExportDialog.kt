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
import com.defaultnotes.app.model.AppData
import com.defaultnotes.app.model.AppSettings
import com.defaultnotes.app.model.Note
import com.defaultnotes.app.model.NoteFormat
import com.defaultnotes.app.model.backupToJson
import com.defaultnotes.app.model.detectNoteFormat
import com.defaultnotes.app.model.noteToHtml
import com.defaultnotes.app.model.noteToJson
import com.defaultnotes.app.model.noteToMarkdown
import com.defaultnotes.app.model.noteToPlainText
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
private fun OptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        minHeight = 34.dp,
        cornerRadius = 17.dp,
        insideMargin = PaddingValues(horizontal = 13.dp, vertical = 6.dp),
        colors = if (selected) {
            ButtonDefaults.buttonColorsPrimary()
        } else {
            ButtonDefaults.buttonColors()
        },
    ) {
        Text(
            text = label,
            style = MiuixTheme.textStyles.footnote1,
            maxLines = 1,
        )
    }
}

@Composable
private fun PreviewBox(text: String, height: Int = 190) {
    val scheme = MiuixTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(scheme.surfaceVariant)
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
    ) {
        Text(
            text = text,
            style = MiuixTheme.textStyles.footnote2.copy(
                fontFamily = FontFamily.Monospace,
                lineHeight = 18.sp,
            ),
            color = scheme.onSurfaceContainer,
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
    var selectedFormat by remember { mutableIntStateOf(0) }
    val formatLabels = listOf("Markdown", "纯文本", "HTML", "JSON")
    val text = remember(note, selectedFormat) {
        when (selectedFormat) {
            0 -> noteToMarkdown(note)
            1 -> noteToPlainText(note)
            2 -> noteToHtml(note)
            else -> noteToJson(note)
        }
    }

    OverlayDialog(
        show = true,
        title = "导出与分享",
        summary = "选择格式后复制到剪贴板，或通过系统分享发送。",
        onDismissRequest = onDismiss,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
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
                TextButton(
                    text = "复制",
                    onClick = {
                        actions.copyText(text)
                        onMessage("已复制 ${formatLabels[selectedFormat]} 内容")
                    },
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = { actions.shareText(note.displayTitle, text) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColorsPrimary(),
                ) {
                    Text("分享")
                }
            }
        }
    }
}

@Composable
fun ExportBackupDialog(
    settings: AppSettings,
    notes: List<Note>,
    actions: PlatformActions,
    onDismiss: () -> Unit,
    onMessage: (String) -> Unit,
) {
    val text = remember(settings, notes) {
        backupToJson(AppData(notes = notes, settings = settings))
    }
    OverlayDialog(
        show = true,
        title = "导出全部备份",
        summary = "JSON 备份包含全部笔记、回收站与设置，可用于恢复或迁移。",
        onDismissRequest = onDismiss,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            PreviewBox(text = text)
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TextButton(
                    text = "复制",
                    onClick = {
                        actions.copyText(text)
                        onMessage("已复制 JSON 备份")
                    },
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = { actions.shareText("DefaultNotes 备份", text) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColorsPrimary(),
                ) {
                    Text("分享")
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
    onMessage: (String) -> Unit,
) {
    var text by remember { mutableStateOf("") }
    var formatChoice by remember { mutableIntStateOf(-1) }
    val formatOptions = listOf("自动识别", "纯文本", "Markdown", "待办清单")

    OverlayDialog(
        show = true,
        title = "导入笔记",
        summary = "粘贴 Markdown、纯文本，或 JSON 备份后导入。",
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TextButton(
                    text = "从剪贴板粘贴",
                    onClick = {
                        val clip = actions.readClipboard()
                        if (clip.isNullOrBlank()) {
                            onMessage("剪贴板中没有文本")
                        } else {
                            text = clip
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
                if (text.isNotEmpty()) {
                    TextButton(
                        text = "清空",
                        onClick = { text = "" },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            TextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.fillMaxWidth(),
                label = "粘贴要导入的内容…",
                useLabelAsPlaceholder = true,
                minLines = 4,
                maxLines = 6,
                textStyle = MiuixTheme.textStyles.body2,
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
                TextButton(
                    text = "恢复 JSON 备份",
                    onClick = {
                        val trimmed = text.trim()
                        if (!trimmed.startsWith("{")) {
                            onMessage("JSON 备份应以 { 开头")
                        } else {
                            onImportBackup(trimmed)
                            onDismiss()
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = {
                        val format = if (formatChoice < 0) {
                            detectNoteFormat(text)
                        } else {
                            NoteFormat.entries.getOrElse(formatChoice) { NoteFormat.MARKDOWN }
                        }
                        onImportText(text, format)
                        onDismiss()
                    },
                    enabled = text.isNotBlank(),
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColorsPrimary(),
                ) {
                    Text("导入为笔记")
                }
            }
        }
    }
}
