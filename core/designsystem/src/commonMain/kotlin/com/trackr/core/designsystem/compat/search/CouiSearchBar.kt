package com.trackr.core.designsystem.compat.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trackr.core.designsystem.compat.icon.Icon
import com.trackr.core.designsystem.compat.icons.CouiIcons
import com.trackr.core.designsystem.compat.shape.CouiCapsuleShape
import com.trackr.core.designsystem.compat.theme.CouiTheme

object CouiSearchBarDefaults {
    val height: Dp = 64.dp
    val surfaceHeight: Dp = 40.dp
    val horizontalMargin: Dp = 16.dp
    val cancelGap: Dp = 8.dp
    val cancelPadding: Dp = 12.dp
}

@Stable
class CouiSearchBarState internal constructor(initialExpanded: Boolean) {
    var expanded: Boolean by mutableStateOf(initialExpanded)
        internal set

    val active: Boolean get() = expanded
    val contentAlpha: Float get() = if (expanded) 0f else 1f
    val resultsAlpha: Float get() = if (expanded) 1f else 0f
}

@Composable
fun rememberCouiSearchBarState(expanded: Boolean): CouiSearchBarState {
    val state = remember { CouiSearchBarState(expanded) }
    state.expanded = expanded
    return state
}

/** 兼容旧 COUI 搜索栏：胶囊底 + 图标 + 占位符 / 输入框 + 取消按钮（Miuix 配色）。 */
@Composable
fun SearchBar(
    modifier: Modifier = Modifier,
    state: CouiSearchBarState,
    query: String,
    onQueryChange: (String) -> Unit,
    onExpandedChange: (Boolean) -> Unit,
    onSearch: () -> Unit = {},
    placeholder: String = "",
    cancelText: String = "",
    clearDescription: String = "",
    dark: Boolean = CouiTheme.isDark,
    shadowProgress: Float = 0f,
) {
    val scheme = CouiTheme.colorSchemeFor(dark)
    val textStyle = TextStyle(fontSize = 15.sp, color = scheme.onSurface)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(CouiSearchBarDefaults.height)
            .padding(horizontal = CouiSearchBarDefaults.horizontalMargin),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!state.expanded) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(CouiSearchBarDefaults.surfaceHeight)
                    .clip(CouiCapsuleShape)
                    .background(scheme.container, CouiCapsuleShape)
                    .clickable(role = Role.Button) { onExpandedChange(true) }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    modifier = Modifier.width(20.dp).height(20.dp),
                    imageVector = CouiIcons.Outlined.Search,
                    contentDescription = null,
                    tint = scheme.onSurfaceVariant,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = placeholder,
                    style = textStyle.copy(color = scheme.onSurfaceVariant),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        } else {
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .weight(1f)
                    .height(CouiSearchBarDefaults.surfaceHeight)
                    .clip(CouiCapsuleShape)
                    .background(scheme.container, CouiCapsuleShape)
                    .padding(horizontal = 12.dp),
                textStyle = textStyle,
                singleLine = true,
                cursorBrush = SolidColor(scheme.accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                decorationBox = { innerTextField ->
                    Row(
                        modifier = Modifier.fillMaxWidth().height(CouiSearchBarDefaults.surfaceHeight),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            modifier = Modifier.width(20.dp).height(20.dp),
                            imageVector = CouiIcons.Outlined.Search,
                            contentDescription = null,
                            tint = scheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                            if (query.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    style = textStyle.copy(color = scheme.onSurfaceVariant),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            innerTextField()
                        }
                        if (query.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .width(28.dp)
                                    .height(28.dp)
                                    .clickable(role = Role.Button) { onQueryChange("") },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "×",
                                    color = scheme.onSurfaceVariant,
                                    fontSize = 18.sp,
                                )
                            }
                        }
                    }
                },
            )
            Spacer(Modifier.width(CouiSearchBarDefaults.cancelGap))
            Box(
                modifier = Modifier
                    .height(CouiSearchBarDefaults.surfaceHeight)
                    .clip(CouiCapsuleShape)
                    .background(scheme.container, CouiCapsuleShape)
                    .clickable(role = Role.Button) { onExpandedChange(false) }
                    .padding(horizontal = CouiSearchBarDefaults.cancelPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = cancelText,
                    color = scheme.onSurface,
                    fontSize = 14.sp,
                    maxLines = 1,
                )
            }
        }
    }
}
