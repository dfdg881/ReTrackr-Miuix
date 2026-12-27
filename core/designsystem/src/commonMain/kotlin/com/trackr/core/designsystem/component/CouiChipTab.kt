package com.trackr.core.designsystem.component

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.trackr.core.designsystem.compat.theme.CouiTheme
import com.trackr.core.designsystem.coui.FilterChip

/** 分类胶囊项：key 为选中值，tag 用于测试与自动化定位（低版本回退时保留）。 */
data class TrackrChipTabItem(
    val key: Any?,
    val label: String,
    val tag: String? = null,
    val leadingIcon: (@Composable () -> Unit)? = null,
)

/**
 * COUI-Kit Demo 默认风格的分类 ChipTab 行（Demo `ChipTabSample` 同款 `ChipTabRow`）：
 * - API 34+ 且非主机测试：COUI `ChipTabRow`（浮动玻璃材质、轮廓光、按压形变、边缘渐隐与横向惯性物理动画）；
 *   `provideBackdrop = true` 时自己录制不透明页面底色作为采样源（必须与胶囊是兄弟节点，避免自采样），
 *   在 COUI BottomSheet 内则传 `provideBackdrop = false`，由面板自动提供底图；
 * - 低版本 / 主机测试：退回 COUI 胶囊筛选块（同色系，并保留每项 testTag）。
 */
/**
 * COUI-Kit Demo 风格的分类 ChipTab 行：Miuix 路径不再引入 COUI 的玻璃 / 轮廓光材质，
 * 统一使用可横向滚动的胶囊筛选行（保留每项 testTag，兼容旧的 `TrackrChipTabItem` 调用）。
 */
@Composable
fun TrackrChipTabRow(
    items: List<TrackrChipTabItem>,
    selectedKey: Any?,
    onSelect: (Any?) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    provideBackdrop: Boolean = true,
    backdropColor: Color = CouiTheme.colorScheme.background,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp),
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { item ->
            FilterChip(
                selected = item.key == selectedKey,
                onClick = { if (item.key != selectedKey) onSelect(item.key) },
                label = { Text(item.label) },
                leadingIcon = item.leadingIcon,
                enabled = enabled,
                modifier = if (item.tag != null) Modifier.testTag(item.tag) else Modifier,
            )
        }
    }
}
