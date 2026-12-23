package com.defaultnotes.app.data

data class PickedFile(
    val name: String,
    val bytes: ByteArray,
)

/**
 * Platform services used by the shared UI: sharing text and files through the system
 * share sheet, saving binary Office documents locally, picking Office files from local
 * storage, and reading/writing the system clipboard.
 */
interface PlatformActions {
    fun shareText(subject: String, text: String)
    fun copyText(text: String)
    fun readClipboard(): String?

    /** Shares a binary file (e.g. .docx/.xlsx/.pptx). Returns an error message or null on success. */
    fun shareFile(fileName: String, bytes: ByteArray, mimeType: String): String? = "当前环境不支持直接分享文件，请使用系统导出功能"

    /** Saves a binary file locally and returns a user-facing result message. */
    fun saveFile(fileName: String, bytes: ByteArray, mimeType: String): String = "请使用系统分享面板保存文件"

    /** Opens the system file picker for Office documents. */
    fun pickOfficeFile(onResult: (PickedFile?) -> Unit) {
        onResult(null)
    }
}

object NoopPlatformActions : PlatformActions {
    override fun shareText(subject: String, text: String) = Unit
    override fun copyText(text: String) = Unit
    override fun readClipboard(): String? = null
    override fun shareFile(fileName: String, bytes: ByteArray, mimeType: String): String? = null
}
