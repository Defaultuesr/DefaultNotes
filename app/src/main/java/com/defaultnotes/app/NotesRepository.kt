package com.defaultnotes.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** 一条笔记。id 为 0L 表示尚未保存的新笔记。 */
data class Note(
    val id: Long,
    val title: String,
    val content: String,
    val updatedAt: Long
)

/** 使用 SharedPreferences + JSON 做本地持久化，避免引入数据库依赖。 */
class NotesRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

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
                    updatedAt = obj.optLong("updatedAt", 0L)
                )
            }.sortedByDescending { it.updatedAt }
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
            array.put(obj)
        }
        prefs.edit().putString(KEY_NOTES, array.toString()).apply()
    }

    private companion object {
        const val PREFS_NAME = "default_notes_prefs"
        const val KEY_NOTES = "notes"
    }
}
