package com.defaultnotes.app.data

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import platform.posix.memcpy
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.darwin.NSObject
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.dataWithBytes
import platform.Foundation.dataWithContentsOfURL
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIPasteboard
import platform.UIKit.popoverPresentationController
import platform.UniformTypeIdentifiers.UTType

@OptIn(ExperimentalForeignApi::class)
private fun ByteArray.toNSData(): NSData = usePinned { pinned ->
    NSData.dataWithBytes(bytes = pinned.addressOf(0), length = size.toULong())
}

@OptIn(ExperimentalForeignApi::class)
private fun NSData.toByteArray(): ByteArray {
    val result = ByteArray(length.toInt())
    if (result.isNotEmpty()) {
        result.usePinned { pinned ->
            memcpy(pinned.addressOf(0), this.bytes, length)
        }
    }
    return result
}

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private class OfficePickerDelegate(
    private val onResult: (PickedFile?) -> Unit,
) : NSObject(), UIDocumentPickerDelegateProtocol {

    override fun documentPicker(
        controller: UIDocumentPickerViewController,
        didPickDocumentsAtURLs: List<*>,
    ) {
        val url = didPickDocumentsAtURLs.firstOrNull() as? NSURL
        val picked = url?.let { readUrl(it) }
        onResult(picked)
    }

    override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) {
        onResult(null)
    }

    private fun readUrl(url: NSURL): PickedFile? {
        val accessing = url.startAccessingSecurityScopedResource()
        try {
            val data = NSData.dataWithContentsOfURL(url) ?: return null
            val name = url.lastPathComponent ?: "document"
            return PickedFile(name = name, bytes = data.toByteArray())
        } finally {
            if (accessing) url.stopAccessingSecurityScopedResource()
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
class IosPlatformActions : PlatformActions {
    private var pickerDelegate: OfficePickerDelegate? = null

    override fun shareText(subject: String, text: String) {
        val root = topViewController() ?: return
        val controller = UIActivityViewController(
            activityItems = listOf(text),
            applicationActivities = null,
        )
        controller.popoverPresentationController?.sourceView = root.view
        root.presentViewController(controller, animated = true, completion = null)
    }

    override fun shareFile(fileName: String, bytes: ByteArray, mimeType: String): String? {
        return try {
            val safeName = fileName.replace("/", "_").replace(":", "_")
            val path = NSTemporaryDirectory() + "defaultnotes_$safeName"
            NSFileManager.defaultManager.removeItemAtPath(path, error = null)
            val created = NSFileManager.defaultManager.createFileAtPath(
                path = path,
                contents = bytes.toNSData(),
                attributes = null,
            )
            if (!created) return "写入临时文件失败"
            val url = NSURL.fileURLWithPath(path)
            val root = topViewController() ?: return "无法打开分享面板"
            val controller = UIActivityViewController(
                activityItems = listOf(url),
                applicationActivities = null,
            )
            controller.popoverPresentationController?.sourceView = root.view
            root.presentViewController(controller, animated = true, completion = null)
            null
        } catch (e: Throwable) {
            "分享失败：${e.message ?: "未知错误"}"
        }
    }

    override fun saveFile(fileName: String, bytes: ByteArray, mimeType: String): String {
        val error = shareFile(fileName, bytes, mimeType)
        return error ?: "已打开系统分享面板，可选择「存储到文件」保存到本机"
    }

    override fun pickOfficeFile(onResult: (PickedFile?) -> Unit) {
        val root = topViewController() ?: run {
            onResult(null)
            return
        }
        val delegate = OfficePickerDelegate(onResult)
        pickerDelegate = delegate
        val types = listOfNotNull(
            UTType.typeWithFilenameExtension("docx"),
            UTType.typeWithFilenameExtension("xlsx"),
            UTType.typeWithFilenameExtension("pptx"),
            UTType.typeWithFilenameExtension("csv"),
        )
        val picker = UIDocumentPickerViewController(
            forOpeningContentTypes = types,
        )
        picker.delegate = delegate
        picker.allowsMultipleSelection = false
        root.presentViewController(picker, animated = true, completion = null)
    }

    private fun topViewController() = UIApplication.sharedApplication.keyWindow?.rootViewController

    override fun copyText(text: String) {
        UIPasteboard.generalPasteboard.string = text
    }

    override fun readClipboard(): String? = UIPasteboard.generalPasteboard.string
}
