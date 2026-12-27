package com.trackr.core.designsystem.compat.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.trackr.core.designsystem.compat.text.CouiTextKind
import com.trackr.core.designsystem.compat.text.Text
import com.trackr.core.designsystem.compat.theme.CouiPresets
import com.trackr.core.designsystem.compat.theme.CouiTheme
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold

/** 页面配色值。 */
@Immutable
data class CouiPageColors(
    val background: Color,
    val card: Color,
    val title: Color,
    val summary: Color,
    val disabled: Color,
    val accent: Color,
    val divider: Color = title.copy(alpha = .12f),
)

object CouiPageDefaults {
    val horizontalMargin = 16.dp
    val rowPadding = 16.dp
    val rowMinHeight = 48.dp
    val iconSize = 24.dp
    val iconSpacing = 16.dp
    val contentPadding = 10.dp
    val summarySpacing = 2.dp
    val groupSpacing = 16.dp
    val categoryTopSpacing = 12.dp
    val shape = RoundedCornerShape(24.dp)
    val toolbarHeight = 52.dp
    val dividerHeight = 0.5.dp

    @Composable
    fun themeColors(dark: Boolean = CouiTheme.isDark): CouiPageColors =
        CouiTheme.colorSchemeFor(dark).let { scheme ->
            CouiPageColors(
                background = scheme.background,
                card = scheme.card,
                title = scheme.onSurface,
                summary = scheme.onSurfaceVariant,
                disabled = scheme.onSurface.copy(alpha = 0.3f),
                accent = scheme.accent,
                divider = scheme.outlineVariant,
            )
        }

    fun colors(accent: Color, dark: Boolean): CouiPageColors {
        val scheme = if (dark) CouiPresets.Dark else CouiPresets.Light
        return CouiPageColors(
            background = scheme.background,
            card = scheme.card,
            title = scheme.onSurface,
            summary = scheme.onSurfaceVariant,
            disabled = scheme.onSurface.copy(alpha = 0.3f),
            accent = accent,
            divider = scheme.outlineVariant,
        )
    }
}

/** 设置分组卡片（Miuix 风格：圆角白卡 / 深色卡片）。 */
@Composable
fun Group(
    modifier: Modifier = Modifier,
    title: String? = null,
    footer: String? = null,
    headerActions: @Composable RowScope.() -> Unit = {},
    colors: CouiPageColors = CouiPageDefaults.themeColors(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val topSpacing = if (title.isNullOrEmpty()) CouiPageDefaults.groupSpacing else CouiPageDefaults.categoryTopSpacing
    Column(modifier.fillMaxWidth().padding(top = topSpacing)) {
        if (!title.isNullOrEmpty()) {
            Row(
                Modifier.padding(horizontal = 32.dp, vertical = 8.dp).heightIn(min = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    kind = CouiTextKind.GroupTitle,
                    color = colors.summary,
                    modifier = Modifier.weight(1f).semantics { heading() },
                    textAlign = TextAlign.Start,
                )
                headerActions()
            }
        }
        Column(
            modifier = Modifier
                .padding(horizontal = CouiPageDefaults.horizontalMargin)
                .fillMaxWidth()
                .clip(CouiPageDefaults.shape)
                .background(colors.card),
            content = content,
        )
        if (!footer.isNullOrEmpty()) Footer(text = footer, color = colors.summary)
    }
}

@Composable
fun Divider(
    modifier: Modifier = Modifier,
    startIndent: Dp = CouiPageDefaults.rowPadding,
    endIndent: Dp = CouiPageDefaults.rowPadding,
    color: Color = CouiTheme.colorScheme.outlineVariant,
) {
    val thickness = with(LocalDensity.current) {
        CouiPageDefaults.dividerHeight.roundToPx().coerceAtLeast(1).toDp()
    }
    Box(
        modifier.fillMaxWidth()
            .padding(start = startIndent, end = endIndent)
            .height(thickness)
            .background(color),
    )
}

@Composable
fun Footer(
    modifier: Modifier = Modifier,
    text: String,
    color: Color = CouiTheme.colorScheme.onSurfaceVariant,
) {
    Text(
        text = text,
        kind = CouiTextKind.GroupFooter,
        color = color,
        modifier = modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 8.dp),
        textAlign = TextAlign.Start,
    )
}

@Composable
fun Item(
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    iconSize: Dp = CouiPageDefaults.iconSize,
    summary: (@Composable () -> Unit)? = null,
    trailing: @Composable () -> Unit = {},
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    dark: Boolean = CouiTheme.isDark,
    contentPadding: PaddingValues = PaddingValues(
        horizontal = CouiPageDefaults.rowPadding,
        vertical = CouiPageDefaults.contentPadding,
    ),
    title: @Composable () -> Unit,
) {
    val interaction = if (onClick != null) {
        Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick)
    } else Modifier
    Row(
        modifier.fillMaxWidth()
            .defaultMinSize(minHeight = CouiPageDefaults.rowMinHeight)
            .then(interaction)
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Box(
                Modifier.padding(end = CouiPageDefaults.iconSpacing).size(iconSize),
                contentAlignment = Alignment.Center,
            ) { icon() }
        }
        Column(
            Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(CouiPageDefaults.summarySpacing),
        ) {
            title()
            summary?.invoke()
        }
        trailing()
    }
}

/** 兼容旧 Scaffold 调用：直接委托 Miuix `Scaffold`。 */
@Composable
fun Scaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    containerColor: Color = CouiTheme.colorScheme.background,
    windowInsets: WindowInsets = WindowInsets(0, 0, 0, 0),
    floatingActionButton: (@Composable () -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    MiuixScaffold(
        modifier = modifier,
        topBar = topBar,
        bottomBar = bottomBar,
        floatingActionButton = floatingActionButton ?: {},
        containerColor = containerColor,
        contentWindowInsets = windowInsets,
        content = content,
    )
}
