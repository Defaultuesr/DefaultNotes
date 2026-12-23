package com.defaultnotes.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.defaultnotes.app.data.currentTimeMillis
import com.defaultnotes.app.data.newId
import com.defaultnotes.app.model.Note
import com.defaultnotes.app.model.NoteCategories
import kotlinx.coroutines.delay
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun EditorScreen(
    existing: Note?,
    showCharCount: Boolean,
    onSave: (Note) -> Unit,
    onDelete: (Note) -> Unit,
    onBack: () -> Unit,
) {
    val scheme = MiuixTheme.colorScheme
    val noteId = rememberSaveable { existing?.id ?: newId() }
    val createdAt = rememberSaveable { existing?.createdAt ?: currentTimeMillis() }

    val titleState = rememberTextFieldState(initialText = existing?.title.orEmpty())
    val contentState = rememberTextFieldState(initialText = existing?.content.orEmpty())

    var isFavorite by rememberSaveable { mutableStateOf(existing?.isFavorite ?: false) }
    var isPinned by rememberSaveable { mutableStateOf(existing?.isPinned ?: false) }
    var colorIndex by rememberSaveable { mutableIntStateOf((existing?.colorIndex ?: 1).coerceIn(0, NotePapers.lastIndex)) }
    var category by rememberSaveable { mutableStateOf(existing?.category ?: NoteCategories.first()) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val title = titleState.text.toString()
    val content = contentState.text.toString()
    val charCount = remember(content) { content.count { !it.isWhitespace() } }

    fun buildNote(): Note = Note(
        id = noteId,
        title = title.trim(),
        content = content.trimEnd(),
        createdAt = createdAt,
        updatedAt = currentTimeMillis(),
        deletedAt = null,
        isFavorite = isFavorite,
        isPinned = isPinned,
        colorIndex = colorIndex,
        category = category,
    )

    fun finish() {
        if (existing != null || title.isNotBlank() || content.isNotBlank()) {
            onSave(buildNote())
        }
        onBack()
    }

    LaunchedEffect(title, content, isFavorite, isPinned, colorIndex, category) {
        if (title.isBlank() && content.isBlank()) return@LaunchedEffect
        delay(700)
        onSave(buildNote())
    }

    val navEventState = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(
        state = navEventState,
        isBackEnabled = true,
        onBackCompleted = { finish() },
    )

    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = if (existing == null) "新建笔记" else "编辑笔记",
                navigationIcon = {
                    IconButton(onClick = { finish() }) {
                        Icon(imageVector = AppIcons.Back, contentDescription = "返回")
                    }
                },
                actions = {
                    if (existing == null) {
                        TextButton(
                            text = "完成",
                            onClick = { finish() },
                        )
                    } else {
                        IconButton(onClick = { isFavorite = !isFavorite }) {
                            Icon(
                                imageVector = if (isFavorite) AppIcons.FavoriteFill else AppIcons.Favorite,
                                contentDescription = if (isFavorite) "取消收藏" else "收藏",
                                tint = if (isFavorite) scheme.primary else scheme.onSurface,
                            )
                        }
                        IconButton(onClick = { isPinned = !isPinned }) {
                            Icon(
                                imageVector = if (isPinned) AppIcons.Pin else AppIcons.Unpin,
                                contentDescription = if (isPinned) "取消置顶" else "置顶",
                                tint = if (isPinned) scheme.primary else scheme.onSurface,
                            )
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                imageVector = AppIcons.Delete,
                                contentDescription = "移到回收站",
                                tint = scheme.onSurface,
                            )
                        }
                    }
                },
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = paddingValues.calculateTopPadding())
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Spacer(Modifier.height(10.dp))
            TextField(
                state = titleState,
                modifier = Modifier.fillMaxWidth(),
                insideMargin = DpSize(16.dp, 14.dp),
                cornerRadius = 18.dp,
                label = "标题",
                useLabelAsPlaceholder = true,
                lineLimits = TextFieldLineLimits.SingleLine,
                textStyle = MiuixTheme.textStyles.headline2,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            )

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "分类",
                    style = MiuixTheme.textStyles.footnote1,
                    color = scheme.onSurfaceVariantSummary,
                    modifier = Modifier.width(34.dp),
                )
                NoteCategories.forEach { item ->
                    val selected = category == item
                    Button(
                        onClick = { category = item },
                        minHeight = 36.dp,
                        cornerRadius = 18.dp,
                        insideMargin = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        colors = if (selected) {
                            ButtonDefaults.buttonColorsPrimary()
                        } else {
                            ButtonDefaults.buttonColors()
                        },
                    ) {
                        Text(
                            text = item,
                            style = MiuixTheme.textStyles.footnote1,
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "纸张",
                    style = MiuixTheme.textStyles.footnote1,
                    color = scheme.onSurfaceVariantSummary,
                    modifier = Modifier.width(34.dp),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    NotePapers.forEachIndexed { index, _ ->
                        val paper = rememberResolvedPaper(index)
                        val selected = index == colorIndex
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(paper.background)
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) scheme.primary else scheme.outline.copy(alpha = 0.35f),
                                    shape = CircleShape,
                                )
                                .clickable { colorIndex = index },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(paper.accent),
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                if (showCharCount) {
                    Text(
                        text = "$charCount 字",
                        style = MiuixTheme.textStyles.footnote2,
                        color = scheme.onSurfaceVariantSummary,
                        textAlign = TextAlign.End,
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            TextField(
                state = contentState,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 380.dp),
                insideMargin = DpSize(16.dp, 16.dp),
                cornerRadius = 20.dp,
                label = "开始书写…",
                useLabelAsPlaceholder = true,
                lineLimits = TextFieldLineLimits.MultiLine(
                    minHeightInLines = 12,
                    maxHeightInLines = 40,
                ),
                textStyle = MiuixTheme.textStyles.paragraph,
            )

            Spacer(Modifier.height(24.dp))
            Text(
                text = "内容会自动保存在本机，返回列表后仍可继续编辑。",
                style = MiuixTheme.textStyles.footnote2,
                color = scheme.onSurfaceVariantSummary,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(28.dp))
        }

        OverlayDialog(
            show = showDeleteDialog,
            title = "移到回收站？",
            summary = "「${existing?.displayTitle ?: "这篇笔记"}」会移到回收站，可随时恢复。",
            onDismissRequest = { showDeleteDialog = false },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TextButton(
                    text = "取消",
                    onClick = { showDeleteDialog = false },
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = {
                        showDeleteDialog = false
                        existing?.let(onDelete)
                        onBack()
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColorsPrimary(),
                ) {
                    Text("移到回收站")
                }
            }
        }
    }
}
