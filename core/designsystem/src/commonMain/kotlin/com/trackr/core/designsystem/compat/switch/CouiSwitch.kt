package com.trackr.core.designsystem.compat.switch

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.trackr.core.designsystem.compat.theme.CouiTheme
import kotlin.math.abs

/**
 * 兼容旧 COUI `Switch`：胶囊轨道 + 圆形滑块，支持点击切换与横向拖动切换（行内开关）。
 */
@Composable
fun Switch(
    modifier: Modifier = Modifier,
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    dark: Boolean = CouiTheme.isDark,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    onDragCheckedChange: ((Boolean) -> Unit)? = null,
) {
    val scheme = CouiTheme.colorSchemeFor(dark)
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val progress by animateFloatAsState(targetValue = if (checked) 1f else 0f, label = "couiSwitch")
    val trackColor = when {
        !enabled -> scheme.outlineVariant.copy(alpha = 0.6f)
        checked -> scheme.controlAccent
        else -> scheme.outlineVariant
    }
    val thumbColor = if (enabled) Color.White else Color.White.copy(alpha = 0.8f)
    val density = LocalDensity.current
    val dragState = remember { mutableFloatStateOf(0f) }

    val clickModifier = if (onCheckedChange != null) {
        Modifier.toggleable(
            value = checked,
            interactionSource = source,
            indication = null,
            enabled = enabled,
            role = Role.Switch,
            onValueChange = { onCheckedChange(it) },
        )
    } else Modifier

    val dragModifier = if (onDragCheckedChange != null && enabled) {
        Modifier.pointerInput(checked, enabled) {
            val threshold = with(density) { 16.dp.toPx() }
            detectHorizontalDragGestures(
                onDragStart = { dragState.floatValue = 0f },
                onDragEnd = {
                    val drag = dragState.floatValue
                    dragState.floatValue = 0f
                    val target = when {
                        drag > threshold -> true
                        drag < -threshold -> false
                        else -> null
                    }
                    if (target != null && target != checked) onDragCheckedChange(target)
                },
                onDragCancel = { dragState.floatValue = 0f },
                onHorizontalDrag = { change, dragAmount ->
                    change.consume()
                    dragState.floatValue += dragAmount
                },
            )
        }
    } else Modifier

    Box(
        modifier = modifier
            .size(width = 52.dp, height = 32.dp)
            .then(clickModifier)
            .then(dragModifier),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val h = size.height
            val w = size.width
            drawRoundRect(
                color = trackColor,
                cornerRadius = CornerRadius(h / 2f, h / 2f),
            )
            val radius = h / 2f - 3.dp.toPx()
            val minCenter = h / 2f
            val maxCenter = w - h / 2f
            val cx = minCenter + (maxCenter - minCenter) * progress
            drawCircle(
                color = thumbColor,
                radius = radius,
                center = Offset(cx, h / 2f),
            )
        }
    }
}
