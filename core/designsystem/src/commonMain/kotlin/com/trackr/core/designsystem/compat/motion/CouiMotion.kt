package com.trackr.core.designsystem.compat.motion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

/**
 * 兼容旧 COUI 按压跟手动效：保留可读状态字段（`scaleX` / `scaleY` / `translationX` / `translationY`），
 * Miuix 路径下不做着色器 / 橡皮筋拉伸，仅作为轻量状态容器。
 */
@Stable
class CouiTouchMotion {
    val scaleX = mutableFloatStateOf(1f)
    val scaleY = mutableFloatStateOf(1f)
    val translationX = mutableFloatStateOf(0f)
    val translationY = mutableFloatStateOf(0f)

    fun reset() {
        scaleX.floatValue = 1f
        scaleY.floatValue = 1f
        translationX.floatValue = 0f
        translationY.floatValue = 0f
    }
}

@Stable
class CouiPressMotion {
    val scale = mutableFloatStateOf(1f)
}

@Composable
fun rememberCouiTouchMotion(enabled: Boolean): CouiTouchMotion =
    remember(enabled) { CouiTouchMotion() }

@Composable
fun rememberCouiPressMotion(): CouiPressMotion = remember { CouiPressMotion() }

fun Modifier.couiTouchMotion(
    motion: CouiTouchMotion,
    enabled: Boolean,
    onTap: (() -> Unit)?,
): Modifier = this

fun Modifier.couiPressMotion(
    motion: CouiPressMotion,
    enabled: Boolean,
    cancelOnConsumedMove: Boolean = false,
): Modifier = this
