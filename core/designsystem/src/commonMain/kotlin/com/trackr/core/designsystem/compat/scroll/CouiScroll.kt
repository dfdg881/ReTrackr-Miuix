package com.trackr.core.designsystem.compat.scroll

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

/** 兼容旧 COUI 越界回弹修饰器类型；Miuix 路径下滚动使用 Compose 原生实现。 */
@Stable
class CouiOverscrollEffect

@Composable
fun rememberCouiOverscrollEffect(): CouiOverscrollEffect = remember { CouiOverscrollEffect() }

fun Modifier.couiVerticalScroll(
    state: ScrollState,
    overscrollEffect: CouiOverscrollEffect? = null,
): Modifier = this.verticalScroll(state)
