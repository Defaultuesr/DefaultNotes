package com.defaultnotes.app.model

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

const val DEEP_LINK_SCHEME = "defaultnotes"
const val DEEP_LINK_WEB_HOST = "defaultnotes.app"

private const val HEX = "0123456789ABCDEF"

/** UTF-8 percent encoding without relying on java.net / Foundation APIs. */
fun urlEncode(value: String): String = buildString {
    for (byte in value.encodeToByteArray()) {
        val c = byte.toInt() and 0xFF
        if ((c in 0x41..0x5A) || (c in 0x61..0x7A) || (c in 0x30..0x39) ||
            c == '-'.code || c == '_'.code || c == '.'.code || c == '~'.code
        ) {
            append(c.toChar())
        } else {
            append('%').append(HEX[c shr 4]).append(HEX[c and 0x0F])
        }
    }
}

private fun hexDigit(ch: Char): Int = when (ch) {
    in '0'..'9' -> ch - '0'
    in 'a'..'f' -> ch - 'a' + 10
    in 'A'..'F' -> ch - 'A' + 10
    else -> -1
}

fun urlDecode(value: String): String {
    val bytes = ArrayList<Byte>(value.length)
    var i = 0
    while (i < value.length) {
        val ch = value[i]
        when {
            ch == '%' && i + 2 < value.length -> {
                val hi = hexDigit(value[i + 1])
                val lo = hexDigit(value[i + 2])
                if (hi >= 0 && lo >= 0) {
                    bytes.add(((hi shl 4) or lo).toByte())
                    i += 3
                    continue
                }
                bytes.add('%'.code.toByte())
                i++
            }

            ch == '+' -> {
                bytes.add(' '.code.toByte())
                i++
            }

            ch.code < 128 -> {
                bytes.add(ch.code.toByte())
                i++
            }

            else -> {
                for (b in ch.toString().encodeToByteArray()) bytes.add(b)
                i++
            }
        }
    }
    return bytes.toByteArray().decodeToString()
}

sealed interface DeepLinkAction {
    data object Home : DeepLinkAction
    data object Unsupported : DeepLinkAction
    data class NewNote(val format: NoteFormat?, val title: String?, val body: String?) : DeepLinkAction
    data class OpenNote(val id: String?, val title: String?) : DeepLinkAction
    data class Search(val query: String) : DeepLinkAction
    data class AskAi(val query: String) : DeepLinkAction
    data class Semantic(val query: String) : DeepLinkAction
    data class Route(val route: String) : DeepLinkAction
    data class ChangeUiStyle(val style: Int) : DeepLinkAction
}

private fun parseQuery(query: String): Map<String, String> {
    if (query.isBlank()) return emptyMap()
    val map = HashMap<String, String>()
    for (part in query.split('&')) {
        if (part.isEmpty()) continue
        val eq = part.indexOf('=')
        val key = if (eq < 0) part else part.substring(0, eq)
        val value = if (eq < 0) "" else part.substring(eq + 1)
        map[urlDecode(key).lowercase()] = urlDecode(value)
    }
    return map
}

/**
 * Parses `defaultnotes://...` (and `https://defaultnotes.app/...`) deep links.
 *
 * Examples:
 * - defaultnotes://
 * - defaultnotes://new?format=markdown&title=Idea&body=Hello
 * - defaultnotes://note/<id>  or  defaultnotes://note?title=My%20Note
 * - defaultnotes://search?q=keyword
 * - defaultnotes://ai?q=summary
 * - defaultnotes://calendar | tasks | settings | graph | duplicates | snippets | backup | diary | stats
 * - defaultnotes://theme?style=material|miuix|mochi
 */
fun parseDeepLink(raw: String?): DeepLinkAction {
    if (raw.isNullOrBlank()) return DeepLinkAction.Unsupported
    val trimmed = raw.trim()
    val withoutScheme = when {
        trimmed.startsWith("$DEEP_LINK_SCHEME://", ignoreCase = true) -> trimmed.substring(DEEP_LINK_SCHEME.length + 3)
        trimmed.startsWith("$DEEP_LINK_SCHEME:", ignoreCase = true) -> trimmed.substring(DEEP_LINK_SCHEME.length + 1).trimStart('/')
        trimmed.startsWith("https://$DEEP_LINK_WEB_HOST/", ignoreCase = true) ->
            trimmed.substring("https://$DEEP_LINK_WEB_HOST/".length)
        trimmed.startsWith("http://$DEEP_LINK_WEB_HOST/", ignoreCase = true) ->
            trimmed.substring("http://$DEEP_LINK_WEB_HOST/".length)
        else -> return DeepLinkAction.Unsupported
    }
    val qIndex = withoutScheme.indexOf('?')
    val pathPart = if (qIndex >= 0) withoutScheme.substring(0, qIndex) else withoutScheme
    val queryPart = if (qIndex >= 0) withoutScheme.substring(qIndex + 1) else ""
    val params = parseQuery(queryPart)
    val segments = pathPart.trim('/').split('/').filter { it.isNotEmpty() }.map { urlDecode(it) }
    val head = segments.firstOrNull()?.lowercase() ?: "home"

    return when (head) {
        "home", "" -> DeepLinkAction.Home
        "new", "create" -> {
            val fmt = params["format"]?.let { key ->
                NoteFormat.entries.firstOrNull { it.name.equals(key, ignoreCase = true) }
            }
            DeepLinkAction.NewNote(format = fmt, title = params["title"], body = params["body"])
        }

        "note", "notes", "open" -> {
            val id = segments.getOrNull(1) ?: params["id"]
            val title = params["title"]
            if (id.isNullOrBlank() && title.isNullOrBlank()) DeepLinkAction.Home
            else DeepLinkAction.OpenNote(id = id?.takeIf { it.isNotBlank() }, title = title?.takeIf { it.isNotBlank() })
        }

        "search", "find" -> DeepLinkAction.Search(params["q"] ?: params["query"] ?: segments.getOrNull(1) ?: "")
        "semantic", "meaning" -> DeepLinkAction.Semantic(params["q"] ?: params["query"] ?: segments.getOrNull(1) ?: "")
        "ai", "assistant" -> DeepLinkAction.AskAi(params["q"] ?: params["query"] ?: "")
        "theme", "style" -> {
            val style = when (params["style"]?.lowercase()) {
                "miuix", "0" -> 0
                "material", "mui", "material-ui", "material3", "1" -> 1
                "mochi", "2" -> 2
                else -> -1
            }
            if (style < 0) DeepLinkAction.Route("settings") else DeepLinkAction.ChangeUiStyle(style)
        }

        "calendar", "tasks", "settings", "graph", "duplicates", "snippets", "backup", "diary", "stats",
        "review", "cards", "timeline", "digest" ->
            DeepLinkAction.Route(when (head) {
                "cards" -> "review"
                else -> head
            })

        else -> DeepLinkAction.Unsupported
    }
}

fun buildNoteDeepLink(noteId: String): String = "$DEEP_LINK_SCHEME://note/${urlEncode(noteId)}"

fun buildNewNoteDeepLink(title: String, body: String = "", format: NoteFormat = NoteFormat.MARKDOWN): String =
    "$DEEP_LINK_SCHEME://new?format=${format.name.lowercase()}&title=${urlEncode(title)}&body=${urlEncode(body)}"

fun buildSearchDeepLink(query: String): String = "$DEEP_LINK_SCHEME://search?q=${urlEncode(query)}"

fun buildSemanticDeepLink(query: String): String = "$DEEP_LINK_SCHEME://semantic?q=${urlEncode(query)}"

/** Emits incoming deep links from platform entry points to the shared Compose root. */
object DeepLinkBus {
    private val _links = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val links: SharedFlow<String> = _links.asSharedFlow()

    fun emit(uri: String) {
        _links.tryEmit(uri)
    }
}
