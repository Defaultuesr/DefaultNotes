package com.defaultnotes.app.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.ChevronBackward
import top.yukonga.miuix.kmp.icon.symbol.Clear
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.Copy
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.Download
import top.yukonga.miuix.kmp.icon.symbol.Edit
import top.yukonga.miuix.kmp.icon.symbol.EyeProtection
import top.yukonga.miuix.kmp.icon.symbol.Favorites
import top.yukonga.miuix.kmp.icon.symbol.FavoritesFill
import top.yukonga.miuix.kmp.icon.symbol.Import
import top.yukonga.miuix.kmp.icon.symbol.Info
import top.yukonga.miuix.kmp.icon.symbol.More
import top.yukonga.miuix.kmp.icon.symbol.Notes
import top.yukonga.miuix.kmp.icon.symbol.NotesFill
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.icon.symbol.Pin
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.icon.symbol.Share
import top.yukonga.miuix.kmp.icon.symbol.Sort1
import top.yukonga.miuix.kmp.icon.symbol.Tags
import top.yukonga.miuix.kmp.icon.symbol.Tasks
import top.yukonga.miuix.kmp.icon.symbol.Undo
import top.yukonga.miuix.kmp.icon.symbol.Unpin
import top.yukonga.miuix.kmp.symbol.toImageVector

/** Miuix symbol icons materialized once for use with the ImageVector based Icon API. */
object AppIcons {
    val Add: ImageVector by lazy { MiuixIcons.Symbol.Add.toImageVector() }
    val Back: ImageVector by lazy { MiuixIcons.Symbol.ChevronBackward.toImageVector() }
    val Check: ImageVector by lazy { MiuixIcons.Symbol.Ok.toImageVector() }
    val Clear: ImageVector by lazy { MiuixIcons.Symbol.Clear.toImageVector() }
    val Close: ImageVector by lazy { MiuixIcons.Symbol.Close1.toImageVector() }
    val Copy: ImageVector by lazy { MiuixIcons.Symbol.Copy.toImageVector() }
    val Delete: ImageVector by lazy { MiuixIcons.Symbol.Delete.toImageVector() }
    val Edit: ImageVector by lazy { MiuixIcons.Symbol.Edit.toImageVector() }
    val Export: ImageVector by lazy { MiuixIcons.Symbol.Download.toImageVector() }
    val Favorite: ImageVector by lazy { MiuixIcons.Symbol.Favorites.toImageVector() }
    val FavoriteFill: ImageVector by lazy { MiuixIcons.Symbol.FavoritesFill.toImageVector() }
    val Import: ImageVector by lazy { MiuixIcons.Symbol.Import.toImageVector() }
    val Info: ImageVector by lazy { MiuixIcons.Symbol.Info.toImageVector() }
    val More: ImageVector by lazy { MiuixIcons.Symbol.More.toImageVector() }
    val Notes: ImageVector by lazy { MiuixIcons.Symbol.Notes.toImageVector() }
    val NotesFill: ImageVector by lazy { MiuixIcons.Symbol.NotesFill.toImageVector() }
    val Pin: ImageVector by lazy { MiuixIcons.Symbol.Pin.toImageVector() }
    val Preview: ImageVector by lazy { MiuixIcons.Symbol.EyeProtection.toImageVector() }
    val Search: ImageVector by lazy { MiuixIcons.Symbol.Search.toImageVector() }
    val Settings: ImageVector by lazy { MiuixIcons.Symbol.Settings.toImageVector() }
    val Share: ImageVector by lazy { MiuixIcons.Symbol.Share.toImageVector() }
    val Sort: ImageVector by lazy { MiuixIcons.Symbol.Sort1.toImageVector() }
    val Tags: ImageVector by lazy { MiuixIcons.Symbol.Tags.toImageVector() }
    val Tasks: ImageVector by lazy { MiuixIcons.Symbol.Tasks.toImageVector() }
    val Undo: ImageVector by lazy { MiuixIcons.Symbol.Undo.toImageVector() }
    val Unpin: ImageVector by lazy { MiuixIcons.Symbol.Unpin.toImageVector() }
    val Stats: ImageVector = ImageVector.Builder(
        name = "Stats",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(3f, 13f)
            lineTo(6.5f, 13f)
            lineTo(6.5f, 20f)
            lineTo(3f, 20f)
            close()
            moveTo(10f, 8f)
            lineTo(13.5f, 8f)
            lineTo(13.5f, 20f)
            lineTo(10f, 20f)
            close()
            moveTo(17f, 4f)
            lineTo(20.5f, 4f)
            lineTo(20.5f, 20f)
            lineTo(17f, 20f)
            close()
        }
    }.build()
}
