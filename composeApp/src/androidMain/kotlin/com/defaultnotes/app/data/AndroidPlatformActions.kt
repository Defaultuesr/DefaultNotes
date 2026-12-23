package com.defaultnotes.app.data

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent

class AndroidPlatformActions(context: Context) : PlatformActions {
    private val appContext = context.applicationContext

    override fun shareText(subject: String, text: String) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(send, subject).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        appContext.startActivity(chooser)
    }

    override fun copyText(text: String) {
        val manager = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        manager.setPrimaryClip(ClipData.newPlainText("DefaultNotes", text))
    }

    override fun readClipboard(): String? {
        val manager = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = manager.primaryClip ?: return null
        if (clip.itemCount == 0) return null
        return clip.getItemAt(0).coerceToText(appContext)?.toString()
    }
}
