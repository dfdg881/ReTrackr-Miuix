package com.trackr.core.designsystem.compat.button

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.trackr.core.designsystem.compat.shape.CouiCapsuleShape
import com.trackr.core.designsystem.compat.theme.CouiTheme
import com.trackr.core.designsystem.compat.theme.LocalCouiContentColor

enum class CouiButtonStyle { Primary, Secondary, Transparent }

@Immutable
data class CouiButtonColors(
    val surface: Color,
    val content: Color,
    val disabledSurface: Color,
    val disabledContent: Color,
)

object CouiButtonDefaults {
    val contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 8.dp)

    @Composable
    fun primaryColors(dark: Boolean = CouiTheme.isDark): CouiButtonColors {
        val scheme = CouiTheme.colorSchemeFor(dark)
        return CouiButtonColors(
            surface = scheme.controlAccent,
            content = scheme.onAccent,
            disabledSurface = scheme.controlAccent.copy(alpha = 0.38f),
            disabledContent = scheme.onAccent.copy(alpha = 0.6f),
        )
    }

    @Composable
    fun secondaryColors(dark: Boolean = CouiTheme.isDark): CouiButtonColors {
        val scheme = CouiTheme.colorSchemeFor(dark)
        return CouiButtonColors(
            surface = scheme.container,
            content = scheme.onSurface,
            disabledSurface = scheme.container.copy(alpha = 0.5f),
            disabledContent = scheme.onSurface.copy(alpha = 0.38f),
        )
    }

    @Composable
    fun transparentColors(dark: Boolean = CouiTheme.isDark): CouiButtonColors {
        val scheme = CouiTheme.colorSchemeFor(dark)
        return CouiButtonColors(
            surface = Color.Transparent,
            content = scheme.accentOnSurface,
            disabledSurface = Color.Transparent,
            disabledContent = scheme.onSurface.copy(alpha = 0.38f),
        )
    }
}

@Composable
fun Button(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    enabled: Boolean = true,
    style: CouiButtonStyle = CouiButtonStyle.Primary,
    colors: CouiButtonColors = when (style) {
        CouiButtonStyle.Primary -> CouiButtonDefaults.primaryColors()
        CouiButtonStyle.Secondary -> CouiButtonDefaults.secondaryColors()
        CouiButtonStyle.Transparent -> CouiButtonDefaults.transparentColors()
    },
    contentPadding: PaddingValues = CouiButtonDefaults.contentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    val surface = if (enabled) colors.surface else colors.disabledSurface
    val contentColor = if (enabled) colors.content else colors.disabledContent
    Row(
        modifier = modifier
            .clip(CouiCapsuleShape)
            .background(surface, CouiCapsuleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .defaultMinSize(minHeight = 40.dp)
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        val scope = this
        CompositionLocalProvider(
            LocalContentColor provides contentColor,
            LocalCouiContentColor provides contentColor,
        ) {
            scope.content()
        }
    }
}
