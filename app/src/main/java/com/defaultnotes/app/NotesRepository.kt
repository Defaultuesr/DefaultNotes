package com.defaultnotes.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** 笔记正文支持的格式标记（以行首标记识别） */
object NoteFormats {
    const val HEADING = "# "
    const val CHECKBOX = "- [ ] "
    const val CHECKED = "- [x] "
    const val QUOTE = "> "
    const val DIVIDER = "---"

    /** 统计正文中各类格式标记的数量 */
    fun stats(content: String): FormatStats {
        var headings = 0
        var checkboxes = 0
        var checked = 0
        var quotes = 0
        content.lines().forEach { line ->
            when {
                line.startsWith(HEADING) -> headings++
                line.startsWith(CHECKED) -> { checkboxes++; checked++ }
                line.startsWith(CHECKBOX) -> checkboxes++
                line.startsWith(QUOTE) -> quotes++
                line.trim() == DIVIDER -> Unit
            }
        }
        return FormatStats(headings, checkboxes, checked, quotes)
    }
}

data class FormatStats(
    val headings: Int,
    val checkboxes: Int,
    val checked: Int,
    val quotes: Int
)

/** 预设笔记配色（ARGB 长整型，便于 JSON 持久化） */
object NotePalette {
    val COLORS = listOf(
        0xFF3482FFL.toInt(), // 蓝
        0xFFFF7043L.toInt(), // 橙
        0xFF43A047L.toInt(), // 绿
        0xFF8E24AAL.toInt(), // 紫
        0xFF00897BL.toInt(), // 青
        0xFFD81B60L.toInt()  // 粉
    )
    val NAMES = listOf("蓝色", "橙色", "绿色", "紫色", "青色", "粉色")
}

/** 一条笔记。id 为 0L 表示尚未保存的新笔记。 */
data class Note(
    val id: Long,
    val title: String,
    val content: String,
    val updatedAt: Long,
    val createdAt: Long = updatedAt,
    val pinned: Boolean = false,
    val color: Int = NotePalette.COLORS[0],
    val category: String = "默认",
    val deleted: Boolean = false,
    val fontSize: Int = 16
)

/** 使用 SharedPreferences + JSON 做本地持久化，避免引入数据库依赖。 */
class NotesRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** 主题模式：system / light / dark */
    var themeMode: String
        get() = prefs.getString(KEY_THEME, "system") ?: "system"
        set(value) { prefs.edit().putString(KEY_THEME, value).apply() }

    fun loadNotes(): List<Note> {
        val raw = prefs.getString(KEY_NOTES, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val obj = array.optJSONObject(index) ?: return@mapNotNull null
                Note(
                    id = obj.optLong("id", 0L),
                    title = obj.optString("title", ""),
                    content = obj.optString("content", ""),
                    updatedAt = obj.optLong("updatedAt", 0L),
                    createdAt = obj.optLong("createdAt", obj.optLong("updatedAt", 0L)),
                    pinned = obj.optBoolean("pinned", false),
                    color = obj.optInt("color", NotePalette.COLORS[0]),
                    category = obj.optString("category", "默认"),
                    deleted = obj.optBoolean("deleted", false),
                    fontSize = obj.optInt("fontSize", 16)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveNotes(notes: List<Note>) {
        val array = JSONArray()
        notes.forEach { note ->
            val obj = JSONObject()
            obj.put("id", note.id)
            obj.put("title", note.title)
            obj.put("content", note.content)
            obj.put("updatedAt", note.updatedAt)
            obj.put("createdAt", note.createdAt)
            obj.put("pinned", note.pinned)
            obj.put("color", note.color)
            obj.put("category", note.category)
            obj.put("deleted", note.deleted)
            obj.put("fontSize", note.fontSize)
            array.put(obj)
        }
        prefs.edit().putString(KEY_NOTES, array.toString()).apply()
    }

    private companion object {
        const val PREFS_NAME = "default_notes_prefs"
        const val KEY_NOTES = "notes"
        const val KEY_THEME = "theme_mode"
    }
}
