package com.trackr.core.designsystem.compat.icon

import androidx.compose.material3.Icon as MaterialIcon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import com.trackr.core.designsystem.compat.theme.CouiTheme

/** 兼容旧 `Icon` 调用：默认着色取当前主题内容色。 */
@Composable
fun Icon(
    modifier: Modifier = Modifier,
    imageVector: ImageVector,
    contentDescription: String?,
    tint: Color = CouiTheme.contentColor,
) {
    MaterialIcon(
        painter = rememberVectorPainter(imageVector),
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint,
    )
}
