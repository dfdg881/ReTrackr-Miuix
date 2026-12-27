package com.trackr.core.designsystem.compat.navigation3

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SinglePaneSceneStrategy
import androidx.navigation3.ui.NavDisplay

/**
 * 兼容旧 COUI 的预测性返回预设。Miuix 路径下统一使用 Navigation 3 自带的预测性返回转场，
 * 保留枚举只为兼容调用方（`preset = CouiBackPreset.CHATGPT`）。
 */
enum class CouiBackPreset {
    CHATGPT,
}

/**
 * 兼容旧 COUI 的导航容器：把调用转发给 Navigation 3 的 [NavDisplay]。
 *
 * - 页面转场由 entry 上的 metadata（`TrackrTransitions.tabMetadata`）和 NavDisplay 默认转场决定；
 * - `onBack` 仅在返回栈可退时由 NavDisplay 的返回处理接管，单页时自动交给系统；
 * - `backHandlerEnabled = false` 时不触发业务返回回调（兼容旧二级页单页交给 ROM 的逻辑）。
 */
@Composable
fun <T : Any> PredictiveBackNavDisplay(
    entries: List<NavEntry<T>>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    preset: CouiBackPreset = CouiBackPreset.CHATGPT,
    backHandlerEnabled: Boolean = true,
    sceneStrategies: List<SceneStrategy<T>> = listOf(SinglePaneSceneStrategy()),
) {
    val effectiveOnBack: () -> Unit = if (backHandlerEnabled) onBack else ({})
    NavDisplay(
        entries = entries,
        modifier = modifier,
        sceneStrategies = sceneStrategies,
        onBack = effectiveOnBack,
    )
}
