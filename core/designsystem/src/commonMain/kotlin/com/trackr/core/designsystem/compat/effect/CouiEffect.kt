package com.trackr.core.designsystem.compat.effect

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer

/** 是否启用轮廓光（兼容旧开关；Miuix 路径下仅作为占位，不做着色器绘制）。 */
val LocalCouiContourGlowEnabled = compositionLocalOf { true }

/**
 * 按压反馈：旧 COUI 的材质按压动画在 Miuix 主题下简化为轻微缩放 / 变暗，
 * 使用方式保持不变（配合 `clickable(interactionSource = source, indication = null)`）。
 */
fun Modifier.couiButtonFeedback(
    dark: Boolean = false,
    source: MutableInteractionSource? = null,
    enabled: Boolean = true,
    list: Boolean = false,
    hoverLocked: Boolean = false,
): Modifier = composed {
    val interaction = source ?: remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.98f else 1f,
        label = "couiPress",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
        alpha = if (pressed && enabled) 0.94f else 1f
    }
}
