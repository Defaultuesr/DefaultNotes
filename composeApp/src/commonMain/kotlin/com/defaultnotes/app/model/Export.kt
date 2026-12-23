package com.defaultnotes.app.model

import com.defaultnotes.app.data.platformFormatTime
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement

val ExportJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
    prettyPrint = true
}

fun noteToMarkdown(note: Note): String = buildString {
    append("# ").append(note.displayTitle).append("\n\n")
    if (note.content.isNotBlank()) {
        append(note.content.trim()).append("\n")
    }
    if (note.tags.isNotEmpty()) {
        append("\n**标签：** ")
        append(note.tags.joinToString(" ") { "#$it" })
        append("\n")
    }
    append("\n---\n\n")
    append("分类：").append(note.category)
    append(" · 更新于 ").append(platformFormatTime(note.updatedAt)).append("\n")
}

fun noteToPlainText(note: Note): String = buildString {
    append(note.displayTitle).append("\n")
    append("=".repeat(note.displayTitle.length.coerceIn(4, 32))).append("\n\n")
    if (note.content.isNotBlank()) {
        append(note.content.trim()).append("\n\n")
    }
    append("分类：").append(note.category)
    if (note.tags.isNotEmpty()) {
        append(" · 标签：").append(note.tags.joinToString("、"))
    }
    append(" · 更新于 ").append(platformFormatTime(note.updatedAt)).append("\n")
}

fun noteToJson(note: Note): String = ExportJson.encodeToString(note)

fun backupToJson(data: AppData): String = ExportJson.encodeToString(data)

fun parseBackup(text: String): AppData? {
    val trimmed = text.trim()
    if (!trimmed.startsWith("{")) return null
    val element = runCatching { ExportJson.parseToJsonElement(trimmed) }.getOrNull() as? JsonObject ?: return null
    return if ("notes" in element) {
        runCatching { ExportJson.decodeFromJsonElement<AppData>(element) }.getOrNull()
    } else {
        runCatching { ExportJson.decodeFromJsonElement<Note>(element) }.getOrNull()?.let { AppData(notes = listOf(it)) }
    }
}

fun escapeHtml(text: String): String = text
    .replace("&", "&amp;")
    .replace("<", "&lt;")
    .replace(">", "&gt;")
    .replace("\"", "&quot;")

private fun inlineToHtml(text: String): String {
    var result = escapeHtml(text)
    result = Regex("""`([^`]+)`""").replace(result) { "<code>${it.groupValues[1]}</code>" }
    result = Regex("""\[([^\]]+)]\(([^)\s]+)\)""").replace(result) { match ->
        "<a href=\"${match.groupValues[2]}\">${match.groupValues[1]}</a>"
    }
    result = Regex("""\*\*([^*]+)\*\*""").replace(result) { "<strong>${it.groupValues[1]}</strong>" }
    result = Regex("""__([^_]+)__""").replace(result) { "<strong>${it.groupValues[1]}</strong>" }
    result = Regex("""~~([^~]+)~~""").replace(result) { "<del>${it.groupValues[1]}</del>" }
    result = Regex("""\*([^*\n]+)\*""").replace(result) { "<em>${it.groupValues[1]}</em>" }
    result = Regex("""_([^_\n]+)_""").replace(result) { "<em>${it.groupValues[1]}</em>" }
    return result
}

fun markdownToHtml(content: String): String = buildString {
    parseMarkdown(content).forEach { block ->
        when (block) {
            is MdBlock.Heading ->
                append("<h${block.level}>").append(inlineToHtml(block.text)).append("</h${block.level}>\n")
            is MdBlock.Paragraph ->
                append("<p>").append(inlineToHtml(block.text).replace("\n", "<br>\n")).append("</p>\n")
            is MdBlock.Bullet ->
                append("<div class=\"bullet\" style=\"margin-left:${block.depth * 18}px\">• ")
                    .append(inlineToHtml(block.text)).append("</div>\n")
            is MdBlock.Numbered ->
                append("<div class=\"numbered\" style=\"margin-left:${block.depth * 18}px\">${block.number}. ")
                    .append(inlineToHtml(block.text)).append("</div>\n")
            is MdBlock.Task -> {
                append("<div class=\"task\"><input type=\"checkbox\" disabled")
                if (block.checked) append(" checked")
                append("> <span")
                if (block.checked) append(" style=\"text-decoration:line-through;opacity:.65\"")
                append(">").append(inlineToHtml(block.text)).append("</span></div>\n")
            }
            is MdBlock.Quote ->
                append("<blockquote>").append(inlineToHtml(block.text).replace("\n", "<br>\n")).append("</blockquote>\n")
            is MdBlock.Code ->
                append("<pre><code>").append(escapeHtml(block.code)).append("</code></pre>\n")
            MdBlock.Divider -> append("<hr>\n")
        }
    }
}

fun noteToHtml(note: Note): String {
    val body = if (note.format == NoteFormat.PLAIN) {
        "<p>" + escapeHtml(note.content.trim()).replace("\n", "<br>\n") + "</p>"
    } else {
        markdownToHtml(note.content.trim())
    }
    val meta = buildString {
        append(escapeHtml(note.category))
        if (note.tags.isNotEmpty()) {
            append(" · ").append(note.tags.joinToString(" ") { "#${escapeHtml(it)}" })
        }
        append(" · 更新于 ").append(escapeHtml(platformFormatTime(note.updatedAt)))
    }
    return """
        <!DOCTYPE html>
        <html lang="zh-CN">
        <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>${escapeHtml(note.displayTitle)}</title>
        <style>
        :root { color-scheme: light dark; }
        body { font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", "PingFang SC", "Microsoft YaHei", sans-serif; max-width: 760px; margin: 0 auto; padding: 40px 22px; line-height: 1.75; color: #2a241e; background: #ffffff; }
        @media (prefers-color-scheme: dark) { body { color: #f5eee5; background: #1c1c1e; } a { color: #ffb454; } }
        h1, h2, h3 { line-height: 1.3; margin: 1.2em 0 .6em; }
        .meta { color: #8a8178; font-size: 14px; margin-bottom: 28px; }
        blockquote { margin: 1em 0; padding: .2em 1em; border-left: 3px solid #ff9a2e; color: #6b6259; }
        code { font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace; background: rgba(128,128,128,.16); padding: 2px 6px; border-radius: 5px; font-size: .92em; }
        pre { background: rgba(128,128,128,.12); padding: 16px; border-radius: 12px; overflow: auto; }
        pre code { background: none; padding: 0; }
        hr { border: none; border-top: 1px solid rgba(128,128,128,.3); margin: 2em 0; }
        .task { display: flex; gap: 8px; align-items: flex-start; margin: .35em 0; }
        .bullet, .numbered { margin: .3em 0; }
        a { color: #c96a00; }
        </style>
        </head>
        <body>
        <h1>${escapeHtml(note.displayTitle)}</h1>
        <div class="meta">$meta</div>
        $body
        </body>
        </html>
    """.trimIndent()
}
