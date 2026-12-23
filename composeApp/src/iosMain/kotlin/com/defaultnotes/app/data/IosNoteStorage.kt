package com.defaultnotes.app.data

import platform.Foundation.NSUserDefaults

class IosNoteStorage : NoteStorage {
    override fun load(): String? =
        NSUserDefaults.standardUserDefaults.stringForKey(KEY_DATA)

    override fun save(data: String) {
        NSUserDefaults.standardUserDefaults.setObject(data, forKey = KEY_DATA)
    }

    private companion object {
        const val KEY_DATA = "defaultnotes_app_data_v1"
    }
}
