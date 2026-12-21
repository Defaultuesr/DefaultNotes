package com.defaultnotes.app

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.Edit
import top.yukonga.miuix.kmp.icon.symbol.Favorites
import top.yukonga.miuix.kmp.icon.symbol.FavoritesFill
import top.yukonga.miuix.kmp.icon.symbol.Notes
import top.yukonga.miuix.kmp.icon.symbol.Pin
import top.yukonga.miuix.kmp.icon.symbol.Save
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.icon.symbol.Share
import top.yukonga.miuix.kmp.icon.symbol.Theme
import top.yukonga.miuix.kmp.icon.symbol.Unpin
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter

/** 统一用 Miuix Symbol 图标渲染，tint 默认继承内容色。 */
@Composable
fun SymbolIcon(
    symbol: VariableSymbol,
    description: String,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified
) {
    Icon(
        painter = rememberSymbolPainter(symbol),
        contentDescription = description,
        modifier = modifier,
        tint = tint
    )
}

object AppSymbol {
    val ADD get() = MiuixIcons.Symbol.Add
    val BACK get() = MiuixIcons.Symbol.Back
    val DELETE get() = MiuixIcons.Symbol.Delete
    val EDIT get() = MiuixIcons.Symbol.Edit
    val SEARCH get() = MiuixIcons.Symbol.Search
    val SAVE get() = MiuixIcons.Symbol.Save
    val SHARE get() = MiuixIcons.Symbol.Share
    val PIN get() = MiuixIcons.Symbol.Pin
    val UNPIN get() = MiuixIcons.Symbol.Unpin
    val SETTINGS get() = MiuixIcons.Symbol.Settings
    val THEME get() = MiuixIcons.Symbol.Theme
    val NOTES get() = MiuixIcons.Symbol.Notes
    val FAVORITES get() = MiuixIcons.Symbol.Favorites
    val FAVORITES_FILL get() = MiuixIcons.Symbol.FavoritesFill
}
