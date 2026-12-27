package com.trackr.core.designsystem.compat.shape

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/** 兼容旧调用的圆角形状；底层使用 Compose 圆角（Miuix 组件内部自行绘制平滑圆角）。 */
data class CouiShape(
    val radius: Dp = 24.dp,
    val cornerWeight: Float = 3f,
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        RoundedCornerShape(radius).createOutline(size, layoutDirection, density)
}

/** 胶囊形状。 */
val CouiCapsuleShape: Shape = RoundedCornerShape(percent = 50)
