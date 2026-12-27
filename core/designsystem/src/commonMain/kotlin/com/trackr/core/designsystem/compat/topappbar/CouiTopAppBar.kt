package com.trackr.core.designsystem.compat.topappbar

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trackr.core.designsystem.compat.text.CouiTextKind
import com.trackr.core.designsystem.compat.text.Text
import com.trackr.core.designsystem.compat.theme.CouiTheme
import com.trackr.core.designsystem.compat.theme.LocalCouiContentColor

/** 旧 COUI 顶栏模糊开关：Miuix 路径下无着色器实现，直接透传内容。 */
@Composable
fun ProvideCouiTopAppBarBlur(
    useComposeBlur: Boolean = true,
    content: @Composable () -> Unit,
) {
    content()
}

@Immutable
data class CouiTopAppBarColors(
    val backgroundColor: Color = Color.Unspecified,
    val titleColor: Color = Color.Unspecified,
    val navigationIconColor: Color = Color.Unspecified,
    val actionIconColor: Color = Color.Unspecified,
)

/** 大标题折叠状态：通过嵌套滚动累积折叠进度（0 = 展开，1 = 完全收起）。 */
@Stable
class CouiCollapsingAppBarState internal constructor(
    private val canScroll: () -> Boolean = { true },
) {
    private var progress by mutableFloatStateOf(0f)

    val collapsedFraction: Float
        get() = progress.coerceIn(0f, 1f)

    val nestedScrollConnection: NestedScrollConnection = object : NestedScrollConnection {
        override fun onPostScroll(
            consumed: androidx.compose.ui.geometry.Offset,
            available: androidx.compose.ui.geometry.Offset,
            source: NestedScrollSource,
        ): androidx.compose.ui.geometry.Offset {
            if (!canScroll()) return androidx.compose.ui.geometry.Offset.Zero
            if (available.y < 0f) {
                progress = (progress + (-available.y) / 240f).coerceIn(0f, 1f)
            } else if (available.y > 0f) {
                progress = (progress - available.y / 240f).coerceIn(0f, 1f)
            }
            return androidx.compose.ui.geometry.Offset.Zero
        }
    }

    fun contentPadding(padding: PaddingValues, density: Density): PaddingValues = padding
}

@Stable
class CouiTopAppBarScrollBehavior internal constructor(
    val state: CouiCollapsingAppBarState,
) {
    val nestedScrollConnection: NestedScrollConnection
        get() = state.nestedScrollConnection
}

object CouiTopAppBarDefaults {
    val height: Dp = 64.dp
    val expandedHeight: Dp = 112.dp
    val collapsedHeight: Dp = 64.dp

    val windowInsets: WindowInsets
        @Composable get() = WindowInsets.statusBars

    @Composable
    fun colors(
        backgroundColor: Color = Color.Unspecified,
        titleColor: Color = Color.Unspecified,
        navigationIconColor: Color = Color.Unspecified,
        actionIconColor: Color = Color.Unspecified,
        scrolledBackgroundColor: Color = backgroundColor,
        dark: Boolean = CouiTheme.isDark,
    ): CouiTopAppBarColors = CouiTopAppBarColors(
        backgroundColor = backgroundColor,
        titleColor = titleColor,
        navigationIconColor = navigationIconColor,
        actionIconColor = actionIconColor,
    )

    @Composable
    fun exitUntilCollapsedScrollBehavior(
        canScroll: () -> Boolean = { true },
    ): CouiTopAppBarScrollBehavior {
        val state = remember { CouiCollapsingAppBarState(canScroll) }
        return remember(state) { CouiTopAppBarScrollBehavior(state) }
    }

    @Composable
    fun exitUntilCollapsedScrollBehavior(
        scrollState: ScrollableState,
    ): CouiTopAppBarScrollBehavior {
        val state = remember { CouiCollapsingAppBarState { scrollState.canScrollBackward } }
        return remember(state) { CouiTopAppBarScrollBehavior(state) }
    }

    @Composable
    fun exitUntilCollapsedScrollBehavior(
        scrollState: ScrollState,
    ): CouiTopAppBarScrollBehavior {
        val state = remember(scrollState) {
            CouiCollapsingAppBarState { scrollState.value > 0 }
        }
        return remember(state) { CouiTopAppBarScrollBehavior(state) }
    }

    @Composable
    fun pinnedScrollBehavior(): CouiTopAppBarScrollBehavior {
        val state = remember { CouiCollapsingAppBarState() }
        return remember(state) { CouiTopAppBarScrollBehavior(state) }
    }
}

/** 折叠大标题顶栏的尺寸常量（兼容旧 `CouiCollapsingAppBarDefaults.xxx` 静态访问）。 */
object CouiCollapsingAppBarDefaults {
    val titleHeight: Dp = 96.dp
    val collapsedTitleHeight: Dp = 56.dp
    val titleBottom: Dp = 12.dp
    val titleStart: Dp = 20.dp
    val resultsStartOffset: Dp = 12.dp
}

/** 兼容旧顶栏：固定高度标题栏，颜色 / 安全区跟随参数。 */
@Composable
fun TopAppBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    dark: Boolean = CouiTheme.isDark,
    colors: CouiTopAppBarColors = CouiTopAppBarDefaults.colors(dark = dark),
    windowInsets: WindowInsets = CouiTopAppBarDefaults.windowInsets,
    expandedHeight: Dp = CouiTopAppBarDefaults.height,
) {
    val container = colors.backgroundColor.takeIf { it.isSpecified } ?: CouiTheme.colorSchemeFor(dark).background
    val titleColor = colors.titleColor.takeIf { it.isSpecified } ?: CouiTheme.colorSchemeFor(dark).onSurface
    val navColor = colors.navigationIconColor.takeIf { it.isSpecified } ?: titleColor
    val actionColor = colors.actionIconColor.takeIf { it.isSpecified } ?: titleColor
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(container)
            .windowInsetsPadding(windowInsets),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(expandedHeight)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompositionLocalProvider(
                LocalContentColor provides navColor,
                LocalCouiContentColor provides navColor,
            ) { navigationIcon() }
            Box(
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides titleColor,
                    LocalCouiContentColor provides titleColor,
                ) {
                    ProvideTextStyle(MaterialTheme.typography.titleLarge) { title() }
                }
            }
            CompositionLocalProvider(
                LocalContentColor provides actionColor,
                LocalCouiContentColor provides actionColor,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, content = actions)
            }
        }
    }
}

/** 兼容旧大标题顶栏：随折叠状态收敛标题区高度。 */
@Composable
fun LargeTopAppBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: CouiTopAppBarScrollBehavior? = null,
    dark: Boolean = CouiTheme.isDark,
    colors: CouiTopAppBarColors = CouiTopAppBarDefaults.colors(dark = dark),
    windowInsets: WindowInsets = CouiTopAppBarDefaults.windowInsets,
    expandedHeight: Dp = CouiTopAppBarDefaults.expandedHeight,
    collapsedHeight: Dp = CouiTopAppBarDefaults.collapsedHeight,
) {
    val container = colors.backgroundColor.takeIf { it.isSpecified } ?: CouiTheme.colorSchemeFor(dark).background
    val titleColor = colors.titleColor.takeIf { it.isSpecified } ?: CouiTheme.colorSchemeFor(dark).onSurface
    val navColor = colors.navigationIconColor.takeIf { it.isSpecified } ?: titleColor
    val actionColor = colors.actionIconColor.takeIf { it.isSpecified } ?: titleColor
    val fraction = scrollBehavior?.state?.collapsedFraction ?: 0f
    val barHeight = collapsedHeight + (expandedHeight - collapsedHeight) * (1f - fraction)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(container)
            .windowInsetsPadding(windowInsets),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .padding(horizontal = 4.dp),
            verticalAlignment = if (fraction < 0.5f) Alignment.Bottom else Alignment.CenterVertically,
        ) {
            CompositionLocalProvider(
                LocalContentColor provides navColor,
                LocalCouiContentColor provides navColor,
            ) { navigationIcon() }
            Box(
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                contentAlignment = if (fraction < 0.5f) Alignment.BottomStart else Alignment.CenterStart,
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides titleColor,
                    LocalCouiContentColor provides titleColor,
                ) {
                    ProvideTextStyle(MaterialTheme.typography.headlineSmall) { title() }
                }
            }
            CompositionLocalProvider(
                LocalContentColor provides actionColor,
                LocalCouiContentColor provides actionColor,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, content = actions)
            }
        }
    }
}

/** 兼容旧 CollapsingTopAppBar 调用：标题 + 搜索栏内容的纵向布局。 */
@Composable
fun CollapsingTopAppBar(
    state: CouiCollapsingAppBarState,
    searchState: com.trackr.core.designsystem.compat.search.CouiSearchBarState? = null,
    title: String,
    color: Color,
    backgroundColor: Color,
    dark: Boolean = CouiTheme.isDark,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val fraction = state.collapsedFraction
    val titleHeight = CouiCollapsingAppBarDefaults.titleHeight
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        // 始终为折叠大标题预留高度：首页把 title 传空、由外层 CityTitleOverlay 一体化绘制标题与箭头，
        // 这里若不留白，顶栏高度只剩搜索栏 64dp，标题会压住搜索栏和列表第一行（收藏栏）。
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(titleHeight * (1f - fraction)),
            contentAlignment = Alignment.BottomStart,
        ) {
            if (title.isNotEmpty() && fraction < 1f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = CouiCollapsingAppBarDefaults.titleStart)
                        .padding(bottom = CouiCollapsingAppBarDefaults.titleBottom),
                    contentAlignment = Alignment.BottomStart,
                ) {
                    Text(
                        text = title,
                        kind = CouiTextKind.HomeTitle,
                        color = color,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        content()
    }
}
