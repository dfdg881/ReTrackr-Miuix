package com.trackr.core.designsystem.compat.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.trackr.core.designsystem.compat.theme.CouiTheme
import com.trackr.core.designsystem.compat.theme.LocalCouiContentColor
import kotlin.math.roundToInt

/** 菜单项（兼容旧 COUI `CouiMenuItem` 数据形态，支持选中 / 勾选 / 二级子菜单 / 分隔线）。 */
@Immutable
data class CouiMenuItem<T>(
    val value: T,
    val text: String,
    val selected: Boolean = false,
    val checked: Boolean? = null,
    val enabled: Boolean = true,
    val dividerBefore: Boolean = false,
    val children: List<CouiMenuItem<T>> = emptyList(),
)

@Immutable
data class CouiMenuStyle(
    val containerColor: Color = Color.Unspecified,
    val contentColor: Color = Color.Unspecified,
    val selectedContainerColor: Color = Color.Unspecified,
    val selectedContentColor: Color = Color.Unspecified,
    val dividerColor: Color = Color.Unspecified,
    val cornerRadius: androidx.compose.ui.unit.Dp = 20.dp,
)

object CouiMenuDefaults {
    @Composable
    fun style(dark: Boolean = CouiTheme.isDark): CouiMenuStyle {
        val scheme = CouiTheme.colorSchemeFor(dark)
        return CouiMenuStyle(
            containerColor = scheme.menuSurface,
            contentColor = scheme.onSurface,
            selectedContainerColor = scheme.accentOnSurface.copy(alpha = 0.12f),
            selectedContentColor = scheme.accentOnSurface,
            dividerColor = scheme.outlineVariant,
        )
    }
}

/** 菜单锚点：记录触发控件的窗口坐标，供 [Menu] 贴附着弹出。 */
@Stable
class CouiMenuAnchor {
    internal var boundsInWindow by mutableStateOf<Rect?>(null)

    /** 兼容旧 `anchor.open { ... }` 调用：直接执行打开动作。 */
    fun open(onOpen: () -> Unit) = onOpen()
}

@Composable
fun rememberCouiMenuAnchor(): CouiMenuAnchor = remember { CouiMenuAnchor() }

fun Modifier.couiMenuAnchor(anchor: CouiMenuAnchor): Modifier =
    onGloballyPositioned { anchor.boundsInWindow = it.boundsInWindow() }

/** 旧根部背景采样入口：Miuix 路径不做窗口模糊，直接透传 `windowSource` 修饰符（空）。 */
@Composable
fun ProvideCouiMenuBackdrop(
    isolateContent: Boolean = false,
    content: @Composable (Modifier) -> Unit,
) {
    content(Modifier)
}

@Composable
fun rememberCouiWindowBackdrop(): Any? = null

@Composable
fun rememberCouiMenuBlur(backdrop: Any?, containerColor: Color): Any? = null

private class CouiMenuPositionProvider(
    private val anchor: CouiMenuAnchor?,
    private val offset: DpOffset,
    private val density: Density,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val bounds = anchor?.boundsInWindow
        val gap = with(density) { 4.dp.roundToPx() }
        val dx = with(density) { offset.x.roundToPx() }
        val dy = with(density) { offset.y.roundToPx() }
        val left = bounds?.left?.roundToInt() ?: anchorBounds.left
        val top = bounds?.top?.roundToInt() ?: anchorBounds.top
        val bottom = bounds?.bottom?.roundToInt() ?: anchorBounds.bottom
        val maxX = (windowSize.width - popupContentSize.width).coerceAtLeast(0)
        val maxY = (windowSize.height - popupContentSize.height).coerceAtLeast(0)
        val x = (left + dx).coerceIn(0, maxX)
        val below = bottom + gap + dy
        val above = top - gap - popupContentSize.height + dy
        val y = if (below <= maxY) below.coerceIn(0, maxY) else above.coerceIn(0, maxY)
        return IntOffset(x, y)
    }
}

@Composable
private fun <T> MenuRow(
    item: CouiMenuItem<T>,
    style: CouiMenuStyle,
    container: Color,
    content: Color,
    selectedContainer: Color,
    selectedContent: Color,
    showSelectionCheckmark: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val isSelected = item.selected || item.checked == true
    val rowContainer = when {
        !item.enabled -> Color.Transparent
        isSelected -> selectedContainer
        else -> Color.Transparent
    }
    val rowContent = when {
        !item.enabled -> content.copy(alpha = 0.38f)
        isSelected -> selectedContent
        else -> content
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 44.dp)
            .padding(horizontal = 2.dp, vertical = 1.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(rowContainer)
            .clickable(enabled = item.enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (item.checked != null) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(if (item.checked) selectedContent else Color.Transparent)
                    .border(1.5.dp, if (item.checked) selectedContent else content.copy(alpha = 0.5f), RoundedCornerShape(5.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (item.checked) {
                    Text(
                        text = "✓",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        Box(modifier = Modifier.weight(1f)) {
            CompositionLocalProvider(
                LocalContentColor provides rowContent,
                LocalCouiContentColor provides rowContent,
            ) {
                Text(
                    text = item.text,
                    color = rowContent,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (item.children.isNotEmpty()) {
            Text(text = "›", color = rowContent.copy(alpha = 0.6f), fontSize = 18.sp)
        } else if (showSelectionCheckmark && isSelected && item.checked == null) {
            Text(text = "✓", color = selectedContent, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}

/**
 * 兼容旧 COUI `Menu`：锚点下方弹出圆角卡片列表，支持选中勾选与内联二级子菜单（Miuix 风格配色）。
 */
@Composable
fun <T> Menu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    items: List<CouiMenuItem<T>>,
    onItemClick: (CouiMenuItem<T>) -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(0.dp, 0.dp),
    style: CouiMenuStyle = CouiMenuDefaults.style(CouiTheme.isDark),
    showSelectionCheckmark: Boolean = true,
    anchor: CouiMenuAnchor? = null,
    headerText: String? = null,
    itemModifier: (CouiMenuItem<T>) -> Modifier = { Modifier },
) {
    if (!expanded) return
    val density = LocalDensity.current
    val positionProvider = remember(anchor, offset, density) {
        CouiMenuPositionProvider(anchor, offset, density)
    }
    var submenu by remember(expanded, items) { mutableStateOf<CouiMenuItem<T>?>(null) }
    val scheme = CouiTheme.colorScheme
    val container = style.containerColor.takeIf { it.isSpecified } ?: scheme.menuSurface
    val content = style.contentColor.takeIf { it.isSpecified } ?: scheme.onSurface
    val selectedContainer = style.selectedContainerColor.takeIf { it.isSpecified }
        ?: scheme.accentOnSurface.copy(alpha = 0.12f)
    val selectedContent = style.selectedContentColor.takeIf { it.isSpecified } ?: scheme.accentOnSurface
    val dividerColor = style.dividerColor.takeIf { it.isSpecified } ?: scheme.outlineVariant

    Popup(
        popupPositionProvider = positionProvider,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true),
    ) {
        Column(
            modifier = modifier
                .widthIn(min = 180.dp, max = 320.dp)
                .shadow(10.dp, RoundedCornerShape(style.cornerRadius), clip = false)
                .clip(RoundedCornerShape(style.cornerRadius))
                .background(container),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 6.dp, vertical = 6.dp),
            ) {
                val activeSubmenu = submenu
                if (activeSubmenu != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 40.dp)
                            .clickable(role = Role.Button) { submenu = null }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(text = "‹", color = content.copy(alpha = 0.7f), fontSize = 20.sp)
                        Spacer(Modifier.size(6.dp))
                        Text(
                            text = activeSubmenu.text,
                            color = content.copy(alpha = 0.7f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(0.5.dp)
                            .padding(horizontal = 8.dp)
                            .background(dividerColor),
                    )
                    activeSubmenu.children.forEach { child ->
                        MenuRow(
                            item = child,
                            style = style,
                            container = container,
                            content = content,
                            selectedContainer = selectedContainer,
                            selectedContent = selectedContent,
                            showSelectionCheckmark = showSelectionCheckmark,
                            modifier = itemModifier(child),
                            onClick = { onItemClick(child) },
                        )
                    }
                } else {
                    if (!headerText.isNullOrEmpty()) {
                        Text(
                            text = headerText,
                            color = content.copy(alpha = 0.6f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                    items.forEachIndexed { index, item ->
                        if (item.dividerBefore && index > 0) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .height(0.5.dp)
                                    .background(dividerColor),
                            )
                        }
                        MenuRow(
                            item = item,
                            style = style,
                            container = container,
                            content = content,
                            selectedContainer = selectedContainer,
                            selectedContent = selectedContent,
                            showSelectionCheckmark = showSelectionCheckmark,
                            modifier = itemModifier(item),
                            onClick = {
                                if (item.children.isNotEmpty()) {
                                    submenu = item
                                } else {
                                    onItemClick(item)
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}
