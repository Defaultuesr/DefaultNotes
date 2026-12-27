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
    val Focus: ImageVector = ImageVector.Builder(
        name = "Focus",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 2f)
            arcToRelative(10f, 10f, 0f, isMoreThanHalf = true, isPositiveArc = false, 2f, 20f)
            arcToRelative(10f, 10f, 0f, isMoreThanHalf = true, isPositiveArc = false, -2f, -20f)
            close()
            moveTo(12f, 4.2f)
            arcToRelative(7.8f, 7.8f, 0f, isMoreThanHalf = true, isPositiveArc = false, 7.8f, 7.8f)
            arcToRelative(7.8f, 7.8f, 0f, isMoreThanHalf = true, isPositiveArc = false, -7.8f, -7.8f)
            close()
            moveTo(12f, 8f)
            arcToRelative(4f, 4f, 0f, isMoreThanHalf = true, isPositiveArc = false, 4f, 4f)
            arcToRelative(4f, 4f, 0f, isMoreThanHalf = true, isPositiveArc = false, -4f, -4f)
            close()
        }
    }.build()
    val Snippet: ImageVector = ImageVector.Builder(
        name = "Snippet",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(4f, 5f)
            lineTo(20f, 5f)
            lineTo(20f, 7f)
            lineTo(4f, 7f)
            close()
            moveTo(4f, 10f)
            lineTo(16f, 10f)
            lineTo(16f, 12f)
            lineTo(4f, 12f)
            close()
            moveTo(4f, 15f)
            lineTo(18f, 15f)
            lineTo(18f, 17f)
            lineTo(4f, 17f)
            close()
        }
    }.build()
    val Graph: ImageVector = ImageVector.Builder(
        name = "Graph",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(5f, 4f)
            arcToRelative(3f, 3f, 0f, isMoreThanHalf = true, isPositiveArc = false, 5f, 4f)
            arcToRelative(3f, 3f, 0f, isMoreThanHalf = true, isPositiveArc = false, -5f, -4f)
            close()
            moveTo(16f, 3f)
            arcToRelative(3f, 3f, 0f, isMoreThanHalf = true, isPositiveArc = false, 5f, 6f)
            arcToRelative(3f, 3f, 0f, isMoreThanHalf = true, isPositiveArc = false, -5f, -6f)
            close()
            moveTo(11f, 14f)
            arcToRelative(3.5f, 3.5f, 0f, isMoreThanHalf = true, isPositiveArc = false, 7f, 7f)
            arcToRelative(3.5f, 3.5f, 0f, isMoreThanHalf = true, isPositiveArc = false, -7f, -7f)
            close()
            moveTo(8.5f, 9.5f)
            lineTo(13f, 15.5f)
            lineTo(14.5f, 14.5f)
            lineTo(10f, 8.5f)
            close()
            moveTo(10f, 7f)
            lineTo(15f, 7f)
            lineTo(15f, 8.5f)
            lineTo(10f, 8.5f)
            close()
        }
    }.build()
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
    val Calendar: ImageVector = ImageVector.Builder(
        name = "Calendar",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(6f, 2f)
            lineTo(8f, 2f)
            lineTo(8f, 4.5f)
            lineTo(16f, 4.5f)
            lineTo(16f, 2f)
            lineTo(18f, 2f)
            lineTo(18f, 4.5f)
            lineTo(20f, 4.5f)
            lineTo(20f, 20f)
            lineTo(4f, 20f)
            lineTo(4f, 4.5f)
            lineTo(6f, 4.5f)
            close()
            moveTo(6f, 7f)
            lineTo(6f, 9f)
            lineTo(18f, 9f)
            lineTo(18f, 7f)
            close()
            moveTo(7f, 11f)
            lineTo(10f, 11f)
            lineTo(10f, 14f)
            lineTo(7f, 14f)
            close()
            moveTo(11.5f, 11f)
            lineTo(14.5f, 11f)
            lineTo(14.5f, 14f)
            lineTo(11.5f, 14f)
            close()
            moveTo(16f, 11f)
            lineTo(18f, 11f)
            lineTo(18f, 14f)
            lineTo(16f, 14f)
            close()
        }
    }.build()
    val Journal: ImageVector = ImageVector.Builder(
        name = "Journal",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(5f, 3f)
            lineTo(19f, 3f)
            lineTo(19f, 21f)
            lineTo(5f, 21f)
            close()
            moveTo(7.2f, 5.2f)
            lineTo(7.2f, 18.8f)
            lineTo(16.8f, 18.8f)
            lineTo(16.8f, 5.2f)
            close()
            moveTo(9f, 8f)
            lineTo(15f, 8f)
            lineTo(15f, 9.8f)
            lineTo(9f, 9.8f)
            close()
            moveTo(9f, 11.5f)
            lineTo(15f, 11.5f)
            lineTo(15f, 13.3f)
            lineTo(9f, 13.3f)
            close()
            moveTo(9f, 15f)
            lineTo(13f, 15f)
            lineTo(13f, 16.8f)
            lineTo(9f, 16.8f)
            close()
        }
    }.build()
    val Ai: ImageVector = ImageVector.Builder(
        name = "Ai",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 2f)
            lineTo(13.8f, 8.2f)
            lineTo(20f, 10f)
            lineTo(13.8f, 11.8f)
            lineTo(12f, 18f)
            lineTo(10.2f, 11.8f)
            lineTo(4f, 10f)
            lineTo(10.2f, 8.2f)
            close()
            moveTo(18.5f, 16f)
            lineTo(19.4f, 18.6f)
            lineTo(22f, 19.5f)
            lineTo(19.4f, 20.4f)
            lineTo(18.5f, 23f)
            lineTo(17.6f, 20.4f)
            lineTo(15f, 19.5f)
            lineTo(17.6f, 18.6f)
            close()
        }
    }.build()
    val Link: ImageVector = ImageVector.Builder(
        name = "Link",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(10.6f, 13.4f)
            lineTo(13.4f, 10.6f)
            lineTo(12f, 9.2f)
            arcToRelative(3.5f, 3.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 5f, 5f)
            lineTo(15.6f, 15.6f)
            lineTo(17f, 17f)
            arcToRelative(5.5f, 5.5f, 0f, isMoreThanHalf = true, isPositiveArc = false, -7.8f, -7.8f)
            close()
            moveTo(7f, 9.2f)
            lineTo(8.4f, 10.6f)
            arcToRelative(3.5f, 3.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 5f, 5f)
            lineTo(13.4f, 13.4f)
            lineTo(12f, 14.8f)
            arcToRelative(5.5f, 5.5f, 0f, isMoreThanHalf = true, isPositiveArc = false, -7.8f, -7.8f)
            close()
        }
    }.build()
}
