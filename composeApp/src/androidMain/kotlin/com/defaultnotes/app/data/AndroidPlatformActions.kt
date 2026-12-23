package com.defaultnotes.app.data

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import java.io.File

class AndroidPlatformActions(
    context: Context,
    private val launchDocumentPicker: (() -> Unit)? = null,
) : PlatformActions {
    private val appContext = context.applicationContext
    private var pendingPickCallback: ((PickedFile?) -> Unit)? = null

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

    override fun shareFile(fileName: String, bytes: ByteArray, mimeType: String): String? {
        return try {
            val dir = File(appContext.cacheDir, "exports").apply { mkdirs() }
            val file = File(dir, fileName).apply { writeBytes(bytes) }
            val uri = FileProvider.getUriForFile(
                appContext,
                "${appContext.packageName}.fileprovider",
                file,
            )
            val send = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, fileName)
                clipData = ClipData.newRawUri(fileName, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(send, "导出 $fileName").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            appContext.startActivity(chooser)
            null
        } catch (_: ActivityNotFoundException) {
            "没有找到可打开或分享该文件的应用"
        } catch (e: Exception) {
            "分享文件失败：${e.message ?: "未知错误"}"
        }
    }

    override fun saveFile(fileName: String, bytes: ByteArray, mimeType: String): String {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, mimeType)
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val resolver = appContext.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: return "无法创建下载目录中的文件"
                try {
                    resolver.openOutputStream(uri)?.use { stream ->
                        stream.write(bytes)
                        stream.flush()
                    } ?: throw IllegalStateException("无法写入文件")
                } catch (e: Exception) {
                    resolver.delete(uri, null, null)
                    throw e
                }
                "已保存到系统「下载」目录：$fileName"
            } else {
                val dir = appContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                    ?: appContext.filesDir
                dir.mkdirs()
                val file = File(dir, fileName).apply { writeBytes(bytes) }
                "已保存文件：${file.absolutePath}"
            }
        } catch (e: Exception) {
            "保存失败：${e.message ?: "未知错误"}"
        }
    }

    override fun pickOfficeFile(onResult: (PickedFile?) -> Unit) {
        val launcher = launchDocumentPicker
        if (launcher == null) {
            onResult(null)
            return
        }
        pendingPickCallback = onResult
        try {
            launcher()
        } catch (_: Exception) {
            pendingPickCallback = null
            onResult(null)
        }
    }

    fun onDocumentPicked(uri: Uri?) {
        val callback = pendingPickCallback
        pendingPickCallback = null
        if (callback == null) return
        if (uri == null) {
            callback(null)
            return
        }
        callback(readUri(uri))
    }

    private fun readUri(uri: Uri): PickedFile? {
        val resolver = appContext.contentResolver
        var name: String? = null
        var cursor: Cursor? = null
        try {
            cursor = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            if (cursor != null && cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) name = cursor.getString(index)
            }
        } catch (_: Throwable) {
            // Fall back to the URI's last path segment below.
        } finally {
            cursor?.close()
        }
        if (name.isNullOrBlank()) {
            name = uri.lastPathSegment?.substringAfterLast(':') ?: "document"
        }
        return try {
            val stream = resolver.openInputStream(uri) ?: return null
            val bytes = stream.use { it.readBytes() }
            PickedFile(name = name, bytes = bytes)
        } catch (_: Throwable) {
            null
        }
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
