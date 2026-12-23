package com.defaultnotes.app.data

/**
 * Platform services used by the shared UI: sharing text through the system share sheet
 * and reading/writing the system clipboard.
 */
interface PlatformActions {
    fun shareText(subject: String, text: String)
    fun copyText(text: String)
    fun readClipboard(): String?
}

object NoopPlatformActions : PlatformActions {
    override fun shareText(subject: String, text: String) = Unit
    override fun copyText(text: String) = Unit
    override fun readClipboard(): String? = null
}
