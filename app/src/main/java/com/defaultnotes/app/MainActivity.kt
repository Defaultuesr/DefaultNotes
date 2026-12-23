package com.defaultnotes.app

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.FloatingActionButton
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.SnackbarHost
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButton
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.utils.PressFeedbackType

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NotesApp()
        }
    }
}

/** 应用顶层：持有全局状态，负责主题、路由与数据持久化。 */
@Composable
fun NotesApp() {
    val context = LocalContext.current
    val repository = remember { NotesRepository(context) }
    var notes by remember { mutableStateOf(repository.loadNotes()) }
    var themeMode by remember { mutableStateOf(repository.themeMode) }
    var screen by remember { mutableStateOf(AppScreen.LIST) }
    var editingNote by remember { mutableStateOf<Note?>(null) }
    var activeCategory by remember { mutableStateOf("全部") }
    var searchExpanded by remember { mutableStateOf(false) }
    val searchState = rememberTextFieldState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val systemDark = isSystemInDarkTheme()

    val isDark = when (themeMode) {
        "light" -> false
        "dark" -> true
        else -> systemDark
    }

    val controller = remember(themeMode) {
        ThemeController(
            when (themeMode) {
                "light" -> ColorSchemeMode.Light
                "dark" -> ColorSchemeMode.Dark
                else -> ColorSchemeMode.System
            }
        )
    }

    // 状态栏与导航栏图标明暗必须跟随应用主题，否则深色模式下图标变成深黑色看不清。
    DisposableEffect(context, isDark) {
        val activity = context.findActivity()
        if (activity != null) {
            val insetsController = WindowInsetsControllerCompat(activity.window, activity.window.decorView)
            insetsController.isAppearanceLightStatusBars = !isDark
            insetsController.isAppearanceLightNavigationBars = !isDark
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                activity.window.isNavigationBarContrastEnforced = false
            }
        }
        onDispose { }
    }

    fun persist(list: List<Note>) {
        notes = list
        repository.saveNotes(list)
    }

    fun message(text: String) {
        scope.launch { snackbarHostState.showSnackbar(text) }
    }

    fun setTheme(mode: String) {
        themeMode = mode
        repository.themeMode = mode
        message("主题已切换")
    }

    MiuixTheme(controller = controller) {
        editingNote?.let { note ->
            NoteEditorScreen(
                note = note,
                onBack = { editingNote = null },
                onSave = { updated ->
                    val isNew = updated.id == 0L
                    val saved = if (isNew) {
                        updated.copy(id = System.currentTimeMillis(), createdAt = System.currentTimeMillis(), updatedAt = System.currentTimeMillis())
                    } else {
                        updated.copy(updatedAt = System.currentTimeMillis())
                    }
                    persist(if (isNew) listOf(saved) + notes else notes.map { if (it.id == saved.id) saved else it })
                    editingNote = null
                    message(if (isNew) "笔记已创建" else "笔记已保存")
                },
                onDelete = {
                    persist(notes.map { if (it.id == note.id) it.copy(deleted = true, updatedAt = System.currentTimeMillis()) else it })
                    editingNote = null
                    message("笔记已移入回收站")
                },
                onTogglePin = {
                    persist(notes.map { if (it.id == note.id) it.copy(pinned = !it.pinned, updatedAt = System.currentTimeMillis()) else it })
                    editingNote = null
                }
            )
            return@MiuixTheme
        }

        when (screen) {
            AppScreen.LIST -> NotesListScreen(
                notes = notes,
                activeCategory = activeCategory,
                onCategoryChange = { activeCategory = it },
                searchExpanded = searchExpanded,
                searchState = searchState,
                onSearchToggle = { searchExpanded = !searchExpanded },
                onOpenNote = { editingNote = it },
                onNewNote = {
                    editingNote = Note(id = 0L, title = "", content = "", updatedAt = System.currentTimeMillis())
                },
                onTogglePin = { note ->
                    persist(notes.map { if (it.id == note.id) it.copy(pinned = !it.pinned, updatedAt = System.currentTimeMillis()) else it })
                    message(if (note.pinned) "已取消置顶" else "已置顶")
                },
                onOpenTrash = { screen = AppScreen.TRASH },
                onOpenSettings = { screen = AppScreen.SETTINGS },
                snackbarHostState = snackbarHostState
            )
            AppScreen.TRASH -> TrashScreen(
                notes = notes,
                onBack = { screen = AppScreen.LIST },
                onRestore = { note ->
                    persist(notes.map { if (it.id == note.id) it.copy(deleted = false, updatedAt = System.currentTimeMillis()) else it })
                    message("笔记已恢复")
                },
                onPermanentDelete = { note ->
                    persist(notes.filter { it.id != note.id })
                    message("笔记已永久删除")
                },
                snackbarHostState = snackbarHostState
            )
            AppScreen.SETTINGS -> SettingsScreen(
                themeMode = themeMode,
                onThemeChange = { setTheme(it) },
                onBack = { screen = AppScreen.LIST },
                noteCount = notes.count { !it.deleted },
                snackbarHostState = snackbarHostState
            )
        }
    }
}

private fun android.content.Context.findActivity(): android.app.Activity? {
    var current = this
    while (current is android.content.ContextWrapper) {
        if (current is android.app.Activity) return current
        current = current.baseContext
    }
    return null
}

enum class AppScreen { LIST, TRASH, SETTINGS }

/** 液态玻璃仅在支持 RuntimeShader 的设备（Android 13+）启用，其余设备自动退化为普通 Miuix 组件。 */
private val UseGlass: Boolean
    @Composable get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

/** 笔记列表页：液态玻璃顶栏、悬浮按钮与图标按钮。 */
@Composable
fun NotesListScreen(
    notes: List<Note>,
    activeCategory: String,
    onCategoryChange: (String) -> Unit,
    searchExpanded: Boolean,
    searchState: TextFieldState,
    onSearchToggle: () -> Unit,
    onOpenNote: (Note) -> Unit,
    onNewNote: () -> Unit,
    onTogglePin: (Note) -> Unit,
    onOpenTrash: () -> Unit,
    onOpenSettings: () -> Unit,
    snackbarHostState: SnackbarHostState
) {
    val glass = UseGlass
    val backdrop = rememberLayerBackdrop()
    val listState = rememberLazyListState()
    val scrollBehavior = MiuixScrollBehavior()

    val liveNotes = notes.filter { !it.deleted }
    val keyword = searchState.text.toString()
    val categories = listOf("全部") + liveNotes.map { it.category }.distinct().sorted()
    val filtered = liveNotes
        .filter { activeCategory == "全部" || it.category == activeCategory }
        .filter { keyword.isBlank() || it.title.contains(keyword, true) || it.content.contains(keyword, true) }
        .sortedWith(compareByDescending<Note> { it.pinned }.thenByDescending { it.updatedAt })

    Scaffold(
        snackbarHost = { SnackbarHost(state = snackbarHostState) },
        topBar = {
            if (glass) {
                GlassTopAppBar(
                    title = "DefaultNotes",
                    subtitle = "${liveNotes.size} 条笔记",
                    isContentScrolled = listState.canScrollBackward,
                    backdrop = backdrop,
                    scrollBehavior = scrollBehavior,
                    expandable = false,
                    navigationIcon = {
                        GlassIconButton(onClick = onOpenSettings) {
                            SymbolIcon(AppSymbol.SETTINGS, "设置")
                        }
                    },
                    actions = {
                        GlassIconButton(onClick = onSearchToggle) {
                            SymbolIcon(AppSymbol.SEARCH, "搜索")
                        }
                        GlassIconButton(onClick = onOpenTrash) {
                            SymbolIcon(AppSymbol.DELETE, "回收站")
                        }
                    }
                )
            } else {
                SmallTopAppBar(
                    title = "DefaultNotes",
                    subtitle = "${liveNotes.size} 条笔记",
                    scrollBehavior = scrollBehavior,
                    navigationIcon = {
                        IconButton(onClick = onOpenSettings) {
                            SymbolIcon(AppSymbol.SETTINGS, "设置")
                        }
                    },
                    actions = {
                        IconButton(onClick = onSearchToggle) {
                            SymbolIcon(AppSymbol.SEARCH, "搜索")
                        }
                        IconButton(onClick = onOpenTrash) {
                            SymbolIcon(AppSymbol.DELETE, "回收站")
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            if (glass) {
                GlassFloatingActionButton(onClick = onNewNote, backdrop = backdrop) {
                    SymbolIcon(
                        AppSymbol.ADD,
                        "新建笔记",
                        tint = MiuixTheme.colorScheme.onPrimary,
                        size = 28.dp
                    )
                }
            } else {
                FloatingActionButton(onClick = onNewNote) {
                    SymbolIcon(
                        AppSymbol.ADD,
                        "新建笔记",
                        tint = MiuixTheme.colorScheme.onPrimary,
                        size = 28.dp
                    )
                }
            }
        }
    ) { paddingValues ->
        // layerBackdrop 必须包住真正需要被采样为背景的容器（背景色 + 列表内容），
        // 且不能与 Glass 组件处于同一录制层，否则玻璃会采样到自身导致发黑/不透明。
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (glass) Modifier.layerBackdrop(backdrop) else Modifier)
                .background(MiuixTheme.colorScheme.background)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(scrollBehavior.nestedScrollConnection),
                contentPadding = PaddingValues(
                    top = paddingValues.calculateTopPadding() + 8.dp,
                    bottom = paddingValues.calculateBottomPadding() + 88.dp,
                    start = 16.dp,
                    end = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (searchExpanded) {
                    item {
                        TextField(
                            state = searchState,
                            label = "搜索标题或正文",
                            useLabelAsPlaceholder = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        categories.forEach { category ->
                            TextButton(
                                text = category,
                                onClick = { onCategoryChange(category) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                if (filtered.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 64.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            SymbolIcon(
                                AppSymbol.NOTES,
                                "空状态",
                                tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                size = 48.dp
                            )
                            Text(
                                text = if (keyword.isBlank()) "还没有笔记" else "没有找到匹配的笔记",
                                style = MiuixTheme.textStyles.title2,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                            Text(
                                text = "点击右下角的 + 新建一条笔记",
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
                items(items = filtered, key = { it.id }) { note ->
                    NoteCard(note = note, onClick = { onOpenNote(note) }, onTogglePin = { onTogglePin(note) })
                }
            }
        }
    }
}

/** 笔记卡片：颜色标识、置顶标记、格式标记摘要。 */
@Composable
fun NoteCard(note: Note, onClick: () -> Unit, onTogglePin: () -> Unit) {
    val stats = NoteFormats.stats(note.content)
    Card(
        modifier = Modifier.fillMaxWidth(),
        insideMargin = PaddingValues(16.dp),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = onClick,
        onLongPress = onTogglePin
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(androidx.compose.ui.graphics.Color(note.color), androidx.compose.foundation.shape.CircleShape)
            )
            Text(
                text = note.title.ifBlank { "无标题" },
                style = MiuixTheme.textStyles.title2,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 10.dp).weight(1f)
            )
            if (note.pinned) {
                SymbolIcon(AppSymbol.PIN, "已置顶", tint = MiuixTheme.colorScheme.primary)
            }
        }
        Text(
            text = note.content.replace(Regex("^[#>\\-]+ ?"), "").ifBlank { "（空笔记）" },
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 8.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = note.category,
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.primary
            )
            val tags = buildList {
                if (stats.headings > 0) add("${stats.headings} 标题")
                if (stats.checkboxes > 0) add("${stats.checked}/${stats.checkboxes} 待办")
                if (stats.quotes > 0) add("${stats.quotes} 引用")
            }
            if (tags.isNotEmpty()) {
                Text(
                    text = tags.joinToString(" · "),
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.padding(start = 12.dp).weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = formatTime(note.updatedAt),
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

fun formatTime(timestamp: Long): String {
    val formatter = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
    return formatter.format(java.util.Date(timestamp))
}
