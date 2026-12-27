package com.trackr.core.designsystem.compat.floatingactionbutton

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.trackr.core.designsystem.compat.theme.CouiTheme

/** 兼容旧 COUI 的 FAB 配色枚举；Miuix 路径仅保留底栏等少量配色引用。 */
enum class CouiFabColor {
    Notes,
    Accent,
    Neutral,
}

object CouiFabDefaults {
    val contentColor: Color
        @Composable get() = Color.White

    @Composable
    fun containerColor(
        color: CouiFabColor,
        dark: Boolean = CouiTheme.isDark,
    ): Color {
        val scheme = CouiTheme.colorSchemeFor(dark)
        return when (color) {
            CouiFabColor.Notes -> if (dark) Color(0xFFFF9F0A) else Color(0xFFFF9500)
            CouiFabColor.Accent -> scheme.controlAccent
            CouiFabColor.Neutral -> scheme.container
        }
    }
}
