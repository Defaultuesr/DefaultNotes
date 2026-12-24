package com.defaultnotes.app.i18n

import com.defaultnotes.app.model.AppSettings
import com.defaultnotes.app.model.NoteCategories
import com.defaultnotes.app.model.ParagraphStyle

fun resolveLanguageCode(settingCode: String): String {
    val effective = if (settingCode == "system" || settingCode.isBlank()) systemLanguageCode() else settingCode
    return when (effective.lowercase()) {
        "zh-cn", "zh", "zh-hans" -> "zh-CN"
        "zh-tw", "zh-hant", "zh-hk", "zh-mo" -> "zh-TW"
        "ja", "ja-jp" -> "ja"
        "ko", "ko-kr" -> "ko"
        "es", "es-es", "es-mx" -> "es"
        else -> "en"
    }
}

fun resolveAppLanguage(settings: AppSettings): String = resolveLanguageCode(settings.language)

fun languageNativeLabel(code: String, resolvedCode: String): String {
    if (code != "system") return AppLanguage.entries.firstOrNull { it.code == code }?.nativeName ?: code
    val resolvedName = AppLanguage.entries.firstOrNull { it.code == resolvedCode }?.nativeName ?: "English"
    val systemLabel = AppLanguage.SYSTEM.nativeName
    return if (resolvedCode.startsWith("zh")) "$systemLabel（$resolvedName）" else "System ($resolvedName)"
}

fun tr(template: String, vararg args: Any): String {
    var result = template
    args.forEachIndexed { index, value ->
        result = result.replace("{$index}", value.toString())
    }
    return result
}

fun categoryLabel(stored: String, s: AppStrings): String {
    val index = NoteCategories.indexOf(stored)
    return if (index in s.categories.indices) s.categories[index] else stored
}

fun noteFormatLabel(formatLabel: String, s: AppStrings): String = when (formatLabel) {
    "Markdown" -> "Markdown"
    "纯文本" -> s.formatPlainLabel
    "待办清单" -> s.formatChecklistLabel
    "Word 文档" -> s.formatWordLabel
    "PowerPoint 演示" -> s.formatPowerpointLabel
    "Excel 表格" -> s.formatExcelLabel
    else -> formatLabel
}

fun paragraphStyleLabel(style: ParagraphStyle, s: AppStrings): String = when (style) {
    ParagraphStyle.NORMAL -> s.styleNormal
    ParagraphStyle.HEADING1 -> s.styleH1
    ParagraphStyle.HEADING2 -> s.styleH2
    ParagraphStyle.BULLET -> s.styleBullet
    ParagraphStyle.NUMBERED -> s.styleNumbered
}

fun stringsForCode(resolvedCode: String): AppStrings = when (resolvedCode) {
    "zh-CN" -> StringsZhCn
    "zh-TW" -> StringsZhTw
    "ja" -> StringsJa
    "ko" -> StringsKo
    "es" -> StringsEs
    else -> StringsEn
}

fun stringsFor(settings: AppSettings): AppStrings = stringsForCode(resolveAppLanguage(settings))

fun localizedRelativeTime(diffMillis: Long, formattedDate: String, s: AppStrings): String = when {
    diffMillis in 0 until 60_000L -> s.timeJustNow
    diffMillis in 60_000L until 3_600_000L -> tr(s.timeMinutesAgo, diffMillis / 60_000L)
    diffMillis in 3_600_000L until 86_400_000L -> tr(s.timeHoursAgo, diffMillis / 3_600_000L)
    diffMillis in 86_400_000L until 172_800_000L -> s.timeYesterday
    else -> formattedDate
}

fun localizedImportMessage(result: com.defaultnotes.app.model.ImportResult, s: AppStrings): String = when {
    result.error != null -> result.error
    result.added > 0 && result.updated > 0 -> tr(s.importResultAddedUpdated, result.added, result.updated)
    result.added > 0 -> tr(s.importResultAdded, result.added)
    result.updated > 0 -> tr(s.importResultUpdated, result.updated)
    else -> s.importResultNone
}
