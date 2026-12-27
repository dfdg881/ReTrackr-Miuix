package com.trackr.core.designsystem.compat.radiobutton

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.trackr.core.designsystem.compat.theme.CouiTheme

/** 兼容旧 COUI `RadioButton`（纯绘制）：圆环 + 选中内点。 */
@Composable
fun RadioButton(
    modifier: Modifier = Modifier,
    selected: Boolean,
    enabled: Boolean = true,
) {
    val scheme = CouiTheme.colorScheme
    val accent = if (enabled) scheme.controlAccent else scheme.controlAccent.copy(alpha = 0.38f)
    val ring = if (selected) accent else if (enabled) scheme.onSurfaceVariant.copy(alpha = 0.5f) else scheme.onSurfaceVariant.copy(alpha = 0.25f)
    Canvas(modifier = modifier.then(Modifier.fillMaxSize())) {
        val radius = size.minDimension / 2f - 2.dp.toPx()
        val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
        drawCircle(color = ring, radius = radius, center = center, style = Stroke(width = 1.8.dp.toPx()))
        if (selected) {
            drawCircle(color = accent, radius = radius * 0.5f, center = center)
        }
    }
}
