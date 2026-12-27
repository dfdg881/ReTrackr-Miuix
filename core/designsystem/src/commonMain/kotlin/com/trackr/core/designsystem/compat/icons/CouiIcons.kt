package com.trackr.core.designsystem.compat.icons

import androidx.compose.ui.graphics.vector.ImageVector
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.ArrowDown
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.Edit
import top.yukonga.miuix.kmp.icon.symbol.GridView
import top.yukonga.miuix.kmp.icon.symbol.Location
import top.yukonga.miuix.kmp.icon.symbol.More
import top.yukonga.miuix.kmp.icon.symbol.Next
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.symbol.toImageVector

/** 兼容旧图标入口：映射到 Miuix 内置可变符号图标（HyperOS 风格）。 */
object CouiIcons {
    object Filled {
        val Add: ImageVector by lazy { MiuixIcons.Symbol.Add.toImageVector() }
        val Back: ImageVector by lazy { MiuixIcons.Symbol.Back.toImageVector() }
        val Location: ImageVector by lazy { MiuixIcons.Symbol.Location.toImageVector() }
        val Next: ImageVector by lazy { MiuixIcons.Symbol.Next.toImageVector() }
        val Setting: ImageVector by lazy { MiuixIcons.Symbol.Settings.toImageVector() }
    }

    object Outlined {
        val Delete: ImageVector by lazy { MiuixIcons.Symbol.Delete.toImageVector() }
        val LayoutSpliced: ImageVector by lazy { MiuixIcons.Symbol.GridView.toImageVector() }
        val More: ImageVector by lazy { MiuixIcons.Symbol.More.toImageVector() }
        val Next: ImageVector by lazy { MiuixIcons.Symbol.Next.toImageVector() }
        val Pen: ImageVector by lazy { MiuixIcons.Symbol.Edit.toImageVector() }
        val Popup: ImageVector by lazy { MiuixIcons.Symbol.ArrowDown.toImageVector() }
        val Search: ImageVector by lazy { MiuixIcons.Symbol.Search.toImageVector() }
        val Setting: ImageVector by lazy { MiuixIcons.Symbol.Settings.toImageVector() }
    }
}
