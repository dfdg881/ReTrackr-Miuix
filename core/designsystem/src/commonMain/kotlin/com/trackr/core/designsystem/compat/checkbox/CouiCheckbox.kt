package com.trackr.core.designsystem.compat.checkbox

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.trackr.core.designsystem.compat.theme.CouiTheme

object CouiCheckboxDefaults {
    val shape: Shape = RoundedCornerShape(6.dp)
    val borderShape: Shape = RoundedCornerShape(6.dp)
}

/** 兼容旧 COUI `Checkbox`（纯绘制）：交互语义由外层 Row / triStateToggleable 提供。 */
@Composable
fun Checkbox(
    modifier: Modifier = Modifier,
    checked: Boolean,
    enabled: Boolean = true,
    shape: Shape = CouiCheckboxDefaults.shape,
    borderShape: Shape = CouiCheckboxDefaults.borderShape,
) {
    val scheme = CouiTheme.colorScheme
    val accent = if (enabled) scheme.controlAccent else scheme.controlAccent.copy(alpha = 0.38f)
    val borderColor = if (enabled) scheme.onSurfaceVariant.copy(alpha = 0.55f) else scheme.onSurfaceVariant.copy(alpha = 0.25f)
    Box(
        modifier = modifier
            .clip(borderShape)
            .background(if (checked) accent else Color.Transparent, shape)
            .then(if (!checked) Modifier.border(1.5.dp, borderColor, borderShape) else Modifier),
    ) {
        if (checked) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val path = Path().apply {
                    moveTo(w * 0.22f, h * 0.52f)
                    lineTo(w * 0.43f, h * 0.72f)
                    lineTo(w * 0.79f, h * 0.30f)
                }
                drawPath(
                    path = path,
                    color = Color.White,
                    style = Stroke(
                        width = w * 0.12f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }
        }
    }
}
