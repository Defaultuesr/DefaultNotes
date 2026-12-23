package com.defaultnotes.app.data

import android.content.Context

class AndroidNoteStorage(context: Context) : NoteStorage {
    private val preferences = context.applicationContext
        .getSharedPreferences("defaultnotes_store", Context.MODE_PRIVATE)

    override fun load(): String? = preferences.getString(KEY_DATA, null)

    override fun save(data: String) {
        preferences.edit().putString(KEY_DATA, data).apply()
    }

    private companion object {
        const val KEY_DATA = "app_data_v1"
    }
}
