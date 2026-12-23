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
import com.defaultnotes.app.model.TextNoteFormats
import kotlinx.coroutines.launch

const val APP_VERSION = "1.2.0"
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
    onImportOffice: (onMessage: (String) -> Unit) -> Unit,
    onBack: () -> Unit,
) {
    val palette = appColors()
    val styles = appTextStyles()
    val uriHandler = LocalUriHandler.current
    val snackbarHostState = rememberAppSnackbarHostState()
    val scope = rememberCoroutineScope()
    val trashCount = remember(notes) { notes.count { it.isDeleted } }
    val activeCount = notes.size - trashCount
    val favoriteCount = remember(notes) { notes.count { !it.isDeleted && it.isFavorite } }
    val officeCount = remember(notes) { notes.count { !it.isDeleted && it.format.isOffice } }
    val totalChars = remember(notes) { notes.filter { !it.isDeleted }.sumOf { it.wordCount } }
    var showClearTrashDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }

    fun showMessage(message: String) {
        scope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    val navEventState = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(
        state = navEventState,
        isBackEnabled = true,
        onBackCompleted = onBack,
    )

    AppScaffold(
        topBar = {
            AppSmallTopBar(
                title = "设置",
                navigationIcon = {
                    AppIconButton(onClick = onBack) {
                        AppIcon(AppIcons.Back, contentDescription = "返回")
                    }
                },
            )
        },
        snackbarHost = { AppSnackbarHost(state = snackbarHostState) },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = paddingValues.calculateTopPadding())
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Spacer(Modifier.height(10.dp))

            AppCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(22.dp),
                colors = appCardColors(color = palette.primary, contentColor = palette.onPrimary),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(palette.onPrimary.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        AppIcon(
                            imageVector = AppIcons.NotesFill,
                            contentDescription = null,
                            tint = palette.onPrimary,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        AppText(
                            text = "DefaultNotes",
                            style = styles.title2,
                            color = palette.onPrimary,
                        )
                        Spacer(Modifier.height(4.dp))
                        AppText(
                            text = "笔记 · Word · Excel · PowerPoint 本地编辑",
                            style = styles.body2,
                            color = palette.onPrimary.copy(alpha = 0.88f),
                        )
                    }
                    AppText(
                        text = "v$APP_VERSION",
                        style = styles.footnote1,
                        color = palette.onPrimary.copy(alpha = 0.88f),
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            AppSectionTitle(text = "外观")
            AppCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(18.dp),
            ) {
                AppText(
                    text = "界面风格",
                    style = styles.title4,
                    color = palette.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                AppText(
                    text = if (settings.uiStyle == 1) {
                        "当前为 Material 3（Material You）风格，选择后立即切换全应用组件。"
                    } else {
                        "当前为 Miuix 风格（澎湃 OS 质感圆角卡片与滑块），选择后立即生效。"
                    },
                    style = styles.body2,
                    color = palette.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ThemeOption(
                        label = "Miuix 风格",
                        selected = settings.uiStyle == 0,
                        onClick = { onSettingsChange(settings.copy(uiStyle = 0)) },
                        modifier = Modifier.weight(1f),
                    )
                    ThemeOption(
                        label = "Material 3",
                        selected = settings.uiStyle == 1,
                        onClick = { onSettingsChange(settings.copy(uiStyle = 1)) },
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(Modifier.height(16.dp))
                AppDivider()
                Spacer(Modifier.height(14.dp))

                AppText(
                    text = "主题模式",
                    style = styles.title4,
                    color = palette.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                AppText(
                    text = "跟随系统，或固定使用浅色 / 深色外观。",
                    style = styles.body2,
                    color = palette.onSurfaceVariant,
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
                AppDivider()
                Spacer(Modifier.height(14.dp))

                AppText(
                    text = "正文字号",
                    style = styles.title4,
                    color = palette.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                AppText(
                    text = "调整编辑与预览时的文字大小。",
                    style = styles.body2,
                    color = palette.onSurfaceVariant,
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
                AppDivider()
                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        AppText(
                            text = "显示字数统计",
                            style = styles.title4,
                            color = palette.onSurface,
                        )
                        Spacer(Modifier.height(4.dp))
                        AppText(
                            text = "在编辑页实时统计正文中的非空白字符。",
                            style = styles.body2,
                            color = palette.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    AppSwitch(
                        checked = settings.showCharCount,
                        onCheckedChange = { onSettingsChange(settings.copy(showCharCount = it)) },
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            AppSectionTitle(text = "编辑")
            AppCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(18.dp),
            ) {
                AppText(
                    text = "新建文本笔记的默认格式",
                    style = styles.title4,
                    color = palette.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                AppText(
                    text = "Word、Excel、PPT 文档可在首页点击「新建」单独创建。",
                    style = styles.body2,
                    color = palette.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TextNoteFormats.forEach { format ->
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
            AppSectionTitle(text = "数据")
            AppCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    StatCell(value = activeCount, label = "笔记", modifier = Modifier.weight(1f))
                    StatCell(value = officeCount, label = "Office", modifier = Modifier.weight(1f))
                    StatCell(value = favoriteCount, label = "收藏", modifier = Modifier.weight(1f))
                    StatCell(value = trashCount, label = "回收站", modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
                AppText(
                    text = "非空白字符合计 $totalChars 字",
                    style = styles.footnote2,
                    color = palette.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(16.dp))
                AppDivider()
                Spacer(Modifier.height(14.dp))

                ActionRow(
                    title = "导入本地 Office 文件",
                    subtitle = "打开本机 .docx / .xlsx / .pptx 文件进行编辑。",
                    buttonText = "选择文件",
                    primary = true,
                    onClick = { onImportOffice { message -> showMessage(message) } },
                )
                Spacer(Modifier.height(14.dp))
                AppDivider()
                Spacer(Modifier.height(14.dp))
                ActionRow(
                    title = "导入文本或备份",
                    subtitle = "粘贴 Markdown、纯文本，或恢复 JSON 备份。",
                    buttonText = "导入",
                    onClick = { showImportDialog = true },
                )
                Spacer(Modifier.height(14.dp))
                AppDivider()
                Spacer(Modifier.height(14.dp))
                ActionRow(
                    title = "导出全部备份",
                    subtitle = "生成包含全部笔记（含 Office 内容）与设置的 JSON 备份。",
                    buttonText = "导出",
                    onClick = { showBackupDialog = true },
                )
                Spacer(Modifier.height(14.dp))
                AppDivider()
                Spacer(Modifier.height(14.dp))
                ActionRow(
                    title = "清空回收站",
                    subtitle = if (trashCount == 0) "回收站当前为空。" else "彻底删除回收站中的 $trashCount 篇笔记。",
                    buttonText = "清空",
                    danger = true,
                    enabled = trashCount > 0,
                    onClick = { showClearTrashDialog = true },
                )
            }

            Spacer(Modifier.height(14.dp))
            AppSectionTitle(text = "关于")
            AppCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(18.dp),
            ) {
                InfoRow(label = "版本", value = APP_VERSION)
                Spacer(Modifier.height(12.dp))
                AppDivider()
                Spacer(Modifier.height(12.dp))
                InfoRow(label = "支持格式", value = "MD / TXT / 待办 / DOCX / XLSX / PPTX")
                Spacer(Modifier.height(12.dp))
                AppDivider()
                Spacer(Modifier.height(12.dp))
                InfoRow(
                    label = "界面组件",
                    value = if (settings.uiStyle == 1) "Material 3 (1.13.0)" else "Miuix $MIUIX_VERSION",
                )
                Spacer(Modifier.height(12.dp))
                AppDivider()
                Spacer(Modifier.height(12.dp))
                InfoRow(label = "数据存储", value = "仅保存在本机")
                Spacer(Modifier.height(14.dp))
                AppTextButton(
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
            AppText(
                text = "DefaultNotes · Miuix 与 Material 3 双主题构建",
                style = styles.footnote2,
                color = palette.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(32.dp))
        }

        AppDialog(
            show = showClearTrashDialog,
            title = "清空回收站？",
            summary = "回收站中的 $trashCount 篇笔记将被彻底删除，且无法恢复。",
            onDismissRequest = { showClearTrashDialog = false },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AppTextButton(
                    text = "取消",
                    onClick = { showClearTrashDialog = false },
                    modifier = Modifier.weight(1f),
                )
                AppButton(
                    onClick = {
                        onEmptyTrash()
                        showClearTrashDialog = false
                    },
                    primary = true,
                    modifier = Modifier.weight(1f),
                ) {
                    AppText("清空")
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
                onImportOffice = {
                    onImportOffice { message -> showMessage(message) }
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
private fun ActionRow(
    title: String,
    subtitle: String,
    buttonText: String,
    primary: Boolean = false,
    danger: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val palette = appColors()
    val styles = appTextStyles()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            AppText(text = title, style = styles.title4, color = palette.onSurface)
            Spacer(Modifier.height(4.dp))
            AppText(text = subtitle, style = styles.body2, color = palette.onSurfaceVariant)
        }
        Spacer(Modifier.width(12.dp))
        AppButton(
            onClick = onClick,
            enabled = enabled,
            primary = primary,
            danger = danger,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
        ) {
            AppText(text = buttonText, style = styles.button)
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
    AppButton(
        onClick = onClick,
        modifier = modifier,
        primary = selected,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
    ) {
        AppText(
            text = label,
            style = appTextStyles().footnote1,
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
    val palette = appColors()
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AppText(
            text = value.toString(),
            style = appTextStyles().headline1,
            color = palette.primary,
            maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        AppText(
            text = label,
            style = appTextStyles().footnote2,
            color = palette.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    val palette = appColors()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppText(
            text = label,
            style = appTextStyles().main,
            color = palette.onSurface,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        AppText(
            text = value,
            style = appTextStyles().body2,
            color = palette.onSurfaceVariant,
        )
    }
}
