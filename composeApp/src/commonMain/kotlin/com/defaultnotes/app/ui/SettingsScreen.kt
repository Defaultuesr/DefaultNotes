package com.defaultnotes.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.defaultnotes.app.data.PlatformActions
import com.defaultnotes.app.model.AppSettings
import com.defaultnotes.app.model.FontScaleLabels
import com.defaultnotes.app.model.ImportResult
import com.defaultnotes.app.model.Note
import com.defaultnotes.app.model.NoteFormat
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.SnackbarDuration
import top.yukonga.miuix.kmp.basic.SnackbarHost
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme

const val APP_VERSION = "1.1.0"
const val MIUIX_VERSION = "0.9.5-rc06"

@Composable
fun SettingsScreen(
    settings: AppSettings,
    notes: List<Note>,
    actions: PlatformActions,
    onSettingsChange: (AppSettings) -> Unit,
    onEmptyTrash: () -> Unit,
    onImportText: (String, NoteFormat) -> ImportResult,
    onImportBackup: (String) -> ImportResult,
    onBack: () -> Unit,
) {
    val scheme = MiuixTheme.colorScheme
    val uriHandler = LocalUriHandler.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val trashCount = remember(notes) { notes.count { it.isDeleted } }
    val activeCount = notes.size - trashCount
    val favoriteCount = remember(notes) { notes.count { !it.isDeleted && it.isFavorite } }
    val totalChars = remember(notes) { notes.filter { !it.isDeleted }.sumOf { it.wordCount } }
    var showClearTrashDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }

    fun showMessage(message: String) {
        scope.launch {
            snackbarHostState.showSnackbar(message = message, duration = SnackbarDuration.Short)
        }
    }

    val navEventState = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(
        state = navEventState,
        isBackEnabled = true,
        onBackCompleted = onBack,
    )

    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = "设置",
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = AppIcons.Back, contentDescription = "返回")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(state = snackbarHostState) },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = paddingValues.calculateTopPadding())
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Spacer(Modifier.height(10.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                insideMargin = PaddingValues(22.dp),
                colors = CardDefaults.defaultColors(
                    color = scheme.primary,
                    contentColor = scheme.onPrimary,
                ),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(scheme.onPrimary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = AppIcons.NotesFill,
                            contentDescription = null,
                            tint = scheme.onPrimary,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "DefaultNotes",
                            style = MiuixTheme.textStyles.title2,
                            color = scheme.onPrimary,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "简洁、安静的本地记事本",
                            style = MiuixTheme.textStyles.body2,
                            color = scheme.onPrimary.copy(alpha = 0.86f),
                        )
                    }
                    Text(
                        text = "v$APP_VERSION",
                        style = MiuixTheme.textStyles.footnote1,
                        color = scheme.onPrimary.copy(alpha = 0.86f),
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            SmallTitle(
                text = "外观",
                insideMargin = PaddingValues(start = 6.dp, bottom = 6.dp),
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                insideMargin = PaddingValues(18.dp),
            ) {
                Text(
                    text = "主题模式",
                    style = MiuixTheme.textStyles.title4,
                    color = scheme.onSurfaceContainer,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "跟随系统，或固定使用浅色 / 深色外观。",
                    style = MiuixTheme.textStyles.body2,
                    color = scheme.onSurfaceVariantSummary,
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ThemeOption(
                        label = "跟随系统",
                        selected = settings.themeMode == 0,
                        onClick = { onSettingsChange(settings.copy(themeMode = 0)) },
                        modifier = Modifier.weight(1f),
                    )
                    ThemeOption(
                        label = "浅色",
                        selected = settings.themeMode == 1,
                        onClick = { onSettingsChange(settings.copy(themeMode = 1)) },
                        modifier = Modifier.weight(1f),
                    )
                    ThemeOption(
                        label = "深色",
                        selected = settings.themeMode == 2,
                        onClick = { onSettingsChange(settings.copy(themeMode = 2)) },
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = scheme.outline.copy(alpha = 0.18f))
                Spacer(Modifier.height(14.dp))

                Text(
                    text = "正文字号",
                    style = MiuixTheme.textStyles.title4,
                    color = scheme.onSurfaceContainer,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "调整编辑与预览时的文字大小。",
                    style = MiuixTheme.textStyles.body2,
                    color = scheme.onSurfaceVariantSummary,
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FontScaleLabels.forEachIndexed { index, label ->
                        ThemeOption(
                            label = label,
                            selected = settings.fontScale == index,
                            onClick = { onSettingsChange(settings.copy(fontScale = index)) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = scheme.outline.copy(alpha = 0.18f))
                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "显示字数统计",
                            style = MiuixTheme.textStyles.title4,
                            color = scheme.onSurfaceContainer,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "在编辑页实时统计正文中的非空白字符。",
                            style = MiuixTheme.textStyles.body2,
                            color = scheme.onSurfaceVariantSummary,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Switch(
                        checked = settings.showCharCount,
                        onCheckedChange = { onSettingsChange(settings.copy(showCharCount = it)) },
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            SmallTitle(
                text = "编辑",
                insideMargin = PaddingValues(start = 6.dp, bottom = 6.dp),
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                insideMargin = PaddingValues(18.dp),
            ) {
                Text(
                    text = "新建笔记的默认格式",
                    style = MiuixTheme.textStyles.title4,
                    color = scheme.onSurfaceContainer,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "可在编辑页随时切换。待办清单支持直接勾选完成状态。",
                    style = MiuixTheme.textStyles.body2,
                    color = scheme.onSurfaceVariantSummary,
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    NoteFormat.entries.forEach { format ->
                        ThemeOption(
                            label = format.label,
                            selected = settings.defaultFormat == format,
                            onClick = { onSettingsChange(settings.copy(defaultFormat = format)) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            SmallTitle(
                text = "数据",
                insideMargin = PaddingValues(start = 6.dp, bottom = 6.dp),
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                insideMargin = PaddingValues(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    StatCell(
                        value = activeCount,
                        label = "笔记",
                        modifier = Modifier.weight(1f),
                    )
                    StatCell(
                        value = favoriteCount,
                        label = "收藏",
                        modifier = Modifier.weight(1f),
                    )
                    StatCell(
                        value = trashCount,
                        label = "回收站",
                        modifier = Modifier.weight(1f),
                    )
                    StatCell(
                        value = totalChars,
                        label = "总字数",
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = scheme.outline.copy(alpha = 0.18f))
                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "导入笔记",
                            style = MiuixTheme.textStyles.title4,
                            color = scheme.onSurfaceContainer,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "粘贴 Markdown、纯文本或 JSON 备份。",
                            style = MiuixTheme.textStyles.body2,
                            color = scheme.onSurfaceVariantSummary,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Button(
                        onClick = { showImportDialog = true },
                        minWidth = 76.dp,
                        minHeight = 38.dp,
                        insideMargin = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        colors = ButtonDefaults.buttonColorsPrimary(),
                    ) {
                        Text("导入", style = MiuixTheme.textStyles.button)
                    }
                }

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = scheme.outline.copy(alpha = 0.18f))
                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "导出全部备份",
                            style = MiuixTheme.textStyles.title4,
                            color = scheme.onSurfaceContainer,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "生成包含全部笔记与设置的 JSON 备份。",
                            style = MiuixTheme.textStyles.body2,
                            color = scheme.onSurfaceVariantSummary,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Button(
                        onClick = { showBackupDialog = true },
                        minWidth = 76.dp,
                        minHeight = 38.dp,
                        insideMargin = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text("导出", style = MiuixTheme.textStyles.button)
                    }
                }

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = scheme.outline.copy(alpha = 0.18f))
                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "清空回收站",
                            style = MiuixTheme.textStyles.title4,
                            color = scheme.onSurfaceContainer,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (trashCount == 0) "回收站当前为空。" else "彻底删除回收站中的 $trashCount 篇笔记。",
                            style = MiuixTheme.textStyles.body2,
                            color = scheme.onSurfaceVariantSummary,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Button(
                        onClick = { showClearTrashDialog = true },
                        enabled = trashCount > 0,
                        minWidth = 76.dp,
                        minHeight = 38.dp,
                        insideMargin = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            color = scheme.error.copy(alpha = 0.12f),
                            contentColor = scheme.error,
                            disabledColor = scheme.disabledSecondaryVariant,
                            disabledContentColor = scheme.disabledOnSecondaryVariant,
                        ),
                    ) {
                        Text("清空", style = MiuixTheme.textStyles.button)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            SmallTitle(
                text = "关于",
                insideMargin = PaddingValues(start = 6.dp, bottom = 6.dp),
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                insideMargin = PaddingValues(18.dp),
            ) {
                InfoRow(label = "版本", value = APP_VERSION)
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = scheme.outline.copy(alpha = 0.18f))
                Spacer(Modifier.height(12.dp))
                InfoRow(label = "笔记格式", value = "Markdown / 纯文本 / 待办")
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = scheme.outline.copy(alpha = 0.18f))
                Spacer(Modifier.height(12.dp))
                InfoRow(label = "界面组件", value = "Miuix $MIUIX_VERSION")
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = scheme.outline.copy(alpha = 0.18f))
                Spacer(Modifier.height(12.dp))
                InfoRow(label = "数据存储", value = "仅保存在本机")
                Spacer(Modifier.height(14.dp))
                TextButton(
                    text = "查看 Miuix 组件库",
                    onClick = {
                        try {
                            uriHandler.openUri("https://compose-miuix-ui.github.io/miuix/zh_CN/components/")
                        } catch (_: Throwable) {
                            // Ignore browsers that cannot handle the link.
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(Modifier.height(20.dp))
            Text(
                text = "DefaultNotes · 用 Miuix 构建",
                style = MiuixTheme.textStyles.footnote2,
                color = scheme.onSurfaceVariantSummary,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(32.dp))
        }

        OverlayDialog(
            show = showClearTrashDialog,
            title = "清空回收站？",
            summary = "回收站中的 $trashCount 篇笔记将被彻底删除，且无法恢复。",
            onDismissRequest = { showClearTrashDialog = false },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TextButton(
                    text = "取消",
                    onClick = { showClearTrashDialog = false },
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = {
                        onEmptyTrash()
                        showClearTrashDialog = false
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColorsPrimary(),
                ) {
                    Text("清空")
                }
            }
        }

        if (showImportDialog) {
            ImportDialog(
                actions = actions,
                onDismiss = { showImportDialog = false },
                onImportText = { text, format ->
                    val result = onImportText(text, format)
                    showMessage(result.message)
                },
                onImportBackup = { text ->
                    val result = onImportBackup(text)
                    showMessage(result.message)
                },
                onMessage = { showMessage(it) },
            )
        }

        if (showBackupDialog) {
            ExportBackupDialog(
                settings = settings,
                notes = notes,
                actions = actions,
                onDismiss = { showBackupDialog = false },
                onMessage = { showMessage(it) },
            )
        }
    }
}

@Composable
private fun ThemeOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        minHeight = 40.dp,
        cornerRadius = 20.dp,
        insideMargin = PaddingValues(horizontal = 8.dp, vertical = 9.dp),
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
private fun StatCell(
    value: Int,
    label: String,
    modifier: Modifier = Modifier,
) {
    val scheme = MiuixTheme.colorScheme
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value.toString(),
            style = MiuixTheme.textStyles.headline1,
            color = scheme.primary,
            maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MiuixTheme.textStyles.footnote2,
            color = scheme.onSurfaceVariantSummary,
            maxLines = 1,
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    val scheme = MiuixTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MiuixTheme.textStyles.main,
            color = scheme.onSurfaceContainer,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MiuixTheme.textStyles.body2,
            color = scheme.onSurfaceVariantSummary,
        )
    }
}
