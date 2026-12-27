package com.trackr.core.designsystem.compat.sheet

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.trackr.core.designsystem.compat.dialog.CouiDialogColors
import com.trackr.core.designsystem.compat.dialog.CouiDialogDefaults
import com.trackr.core.designsystem.compat.text.CouiTextKind
import com.trackr.core.designsystem.compat.text.Text
import com.trackr.core.designsystem.compat.theme.CouiTheme
import com.trackr.core.designsystem.compat.theme.LocalCouiContentColor

/** 底部面板工具栏按钮（兼容旧 COUI `CouiSheetButton`）。 */
@Immutable
class CouiSheetButton(
    val label: String? = null,
    val icon: (@Composable () -> Unit)? = null,
    val onClick: () -> Unit,
    val modifier: Modifier = Modifier,
    val enabled: Boolean = true,
    val popupContent: (@Composable () -> Unit)? = null,
)

object CouiSheetDefaults {
    val maxWidth = 640.dp
}

@Composable
private fun SheetButtonContent(
    button: CouiSheetButton,
    contentColor: Color,
    disabledColor: Color,
) {
    val color = if (button.enabled) contentColor else disabledColor
    Box(
        modifier = button.modifier
            .heightIn(min = 40.dp)
            .clickable(enabled = button.enabled, role = Role.Button, onClick = button.onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        val icon = button.icon
        val label = button.label
        if (icon != null) {
            CompositionLocalProvider(
                LocalContentColor provides color,
                LocalCouiContentColor provides color,
            ) { icon() }
        } else if (label != null) {
            Text(
                text = label,
                kind = CouiTextKind.Button,
                color = color,
                maxLines = 1,
            )
        }
        button.popupContent?.invoke()
    }
}

/**
 * 兼容旧 COUI `BottomSheet`：全屏遮罩 + 底部圆角面板 + 可选拖动条与工具栏。
 * Miuix 路径下无模糊材质 / 着色器，使用不透明面板底色，Android 10（API 29）完全可用。
 */
@Composable
fun BottomSheet(
    visible: MutableState<Boolean>,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    dark: Boolean = CouiTheme.isDark,
    draggable: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    colors: CouiDialogColors = CouiDialogDefaults.themeColors(dark),
    material: Any? = null,
    showDragHandle: Boolean = true,
    scrollableContent: Boolean = false,
    leadingButton: CouiSheetButton? = null,
    titleContent: (@Composable () -> Unit)? = null,
    trailingButton: CouiSheetButton? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!visible.value) return
    val scrimColor = Color.Black.copy(alpha = if (dark) 0.55f else 0.35f)
    val shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            // 与原版 COUI 一致：Dialog 窗口铺满全屏（含状态栏 / 导航栏区域），
            // 否则窗口会被系统栏内缩，再叠加 navigationBarsPadding 会在面板底部出现一条空白，
            // 并露出底下 Activity 的底栏。
            decorFitsSystemWindows = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
        ),
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(scrimColor)
                    .then(
                        if (dismissOnClickOutside) {
                            Modifier.clickable(
                                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                indication = null,
                                onClick = onDismissRequest,
                            )
                        } else Modifier
                    ),
            )
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .widthIn(max = CouiSheetDefaults.maxWidth)
                    .clip(shape)
                    .background(colors.surface, shape)
                    // 与原版 COUI 一致：取导航栏与输入法底部 inset 的并集（不是相加），
                    // 避免软键盘弹出时导航栏高度被重复计算，面板底部多出一条空白。
                    .windowInsetsPadding(
                        WindowInsets.navigationBars
                            .union(WindowInsets.ime)
                            .only(WindowInsetsSides.Bottom)
                    ),
            ) {
                if (showDragHandle) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 36.dp, height = 4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(CouiTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
                        )
                    }
                }
                val hasToolbar = leadingButton != null || titleContent != null || trailingButton != null
                if (hasToolbar) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(modifier = Modifier.widthIn(min = 64.dp), contentAlignment = Alignment.CenterStart) {
                            if (leadingButton != null) {
                                SheetButtonContent(leadingButton, colors.action, colors.disabledAction)
                            }
                        }
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (titleContent != null) {
                                CompositionLocalProvider(
                                    LocalContentColor provides colors.title,
                                    LocalCouiContentColor provides colors.title,
                                ) { titleContent() }
                            }
                        }
                        Box(modifier = Modifier.widthIn(min = 64.dp), contentAlignment = Alignment.CenterEnd) {
                            if (trailingButton != null) {
                                SheetButtonContent(trailingButton, colors.action, colors.disabledAction)
                            }
                        }
                    }
                }
                CompositionLocalProvider(
                    LocalContentColor provides colors.title,
                    LocalCouiContentColor provides colors.title,
                ) {
                    content()
                }
            }
        }
    }
}
