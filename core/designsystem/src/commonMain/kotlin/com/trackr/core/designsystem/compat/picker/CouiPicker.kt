package com.trackr.core.designsystem.compat.picker

import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trackr.core.designsystem.compat.theme.CouiTheme
import kotlin.math.abs
import kotlin.math.roundToInt

object CouiPickerDefaults {
    val height: Dp = 168.dp
}

/** 选择带上下分隔线（兼容旧 COUI 时间选择器装饰）。 */
fun Modifier.couiPickerSelectionLines(color: Color): Modifier = drawBehind {
    val centerY = size.height / 2f
    val halfBand = 24.dp.toPx()
    val stroke = 1.dp.toPx()
    drawLine(color, Offset(0f, centerY - halfBand), Offset(size.width, centerY - halfBand), strokeWidth = stroke)
    drawLine(color, Offset(0f, centerY + halfBand), Offset(size.width, centerY + halfBand), strokeWidth = stroke)
}

/**
 * 兼容旧 COUI `WheelPicker`：支持上下拖动步进与无障碍 `SetProgress`，
 * Miuix 路径下使用简洁三行居中滚轮外观（无 Android Scroller 依赖）。
 */
@Composable
fun WheelPicker(
    modifier: Modifier = Modifier,
    value: Int,
    onValueChange: (Int) -> Unit,
    valueRange: IntRange = 0..10,
    label: String = "",
    textSize: Dp = 18.dp,
    focusTextSize: Dp = 26.dp,
    clockTypeface: Boolean = false,
    repeatIntervalMillis: Int = 100,
    formatter: (Int) -> String = { it.toString() },
    visualWidth: Dp = 68.dp,
    visualAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
) {
    val safeValue = value.coerceIn(valueRange)
    val scheme = CouiTheme.colorScheme
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val density = LocalDensity.current
    val valueState = remember { mutableIntStateOf(safeValue) }
    SideEffect {
        if (valueState.intValue != safeValue) valueState.intValue = safeValue
    }
    val stepPx = with(density) { 32.dp.toPx() }
    val dragAccum = remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .clipToBounds()
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = safeValue.toFloat(),
                    range = valueRange.first.toFloat()..valueRange.last.toFloat(),
                )
                setProgress { target ->
                    val next = target.roundToInt()
                    if (next in valueRange) {
                        if (next != valueState.intValue) {
                            valueState.intValue = next
                            currentOnValueChange(next)
                        }
                        true
                    } else {
                        false
                    }
                }
            }
            .pointerInput(valueRange) {
                detectVerticalDragGestures(
                    onDragStart = { dragAccum.floatValue = 0f },
                    onDragEnd = { dragAccum.floatValue = 0f },
                    onDragCancel = { dragAccum.floatValue = 0f },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        dragAccum.floatValue += dragAmount
                        while (dragAccum.floatValue <= -stepPx) {
                            dragAccum.floatValue += stepPx
                            val next = (valueState.intValue + 1).coerceAtMost(valueRange.last)
                            if (next != valueState.intValue) {
                                valueState.intValue = next
                                currentOnValueChange(next)
                            }
                        }
                        while (dragAccum.floatValue >= stepPx) {
                            dragAccum.floatValue -= stepPx
                            val next = (valueState.intValue - 1).coerceAtLeast(valueRange.first)
                            if (next != valueState.intValue) {
                                valueState.intValue = next
                                currentOnValueChange(next)
                            }
                        }
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                if (safeValue > valueRange.first) {
                    Text(
                        text = formatter(safeValue - 1),
                        color = scheme.onSurfaceVariant.copy(alpha = 0.55f),
                        fontSize = textSize.value.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                }
            }
            Text(
                text = formatter(safeValue),
                color = scheme.onSurface,
                fontSize = focusTextSize.value.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                if (safeValue < valueRange.last) {
                    Text(
                        text = formatter(safeValue + 1),
                        color = scheme.onSurfaceVariant.copy(alpha = 0.55f),
                        fontSize = textSize.value.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
