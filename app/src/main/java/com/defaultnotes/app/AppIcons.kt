package com.defaultnotes.app

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 统一用 Miuix Symbol 图标渲染。
 * 采用官方推荐的 toImageVector() + Icon(imageVector) 方式，并始终指定明确的尺寸与 tint，
 * 避免 VariableSymbolPainter 在部分机型上 tint 失效或深色模式下变成黑色不可见。
 */
@Composable
fun SymbolIcon(
    symbol: VariableSymbol,
    description: String,
    modifier: Modifier = Modifier,
    tint: Color = MiuixTheme.colorScheme.onSurface,
    size: Dp = 24.dp
) {
    Icon(
        imageVector = symbol.toImageVector(),
        contentDescription = description,
        modifier = modifier.then(Modifier.size(size)),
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
