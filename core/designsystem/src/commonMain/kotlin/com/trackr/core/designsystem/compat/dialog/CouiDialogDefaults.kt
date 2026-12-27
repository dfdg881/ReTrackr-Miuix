package com.trackr.core.designsystem.compat.dialog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.trackr.core.designsystem.compat.shape.CouiShape
import com.trackr.core.designsystem.compat.theme.CouiPresets

@Immutable
data class CouiDialogColors(
    val surface: Color,
    val title: Color,
    val message: Color,
    val action: Color,
    val destructive: Color,
    val disabledAction: Color = action.copy(alpha = 0.38f),
    val dimAmount: Float = 0.3f,
)

object CouiDialogDefaults {
    val shape: Shape = CouiShape(32.dp, 3f)
    val cornerRadius: Dp = 32.dp
    val buttonHeight: Dp = 44.dp
    val buttonHorizontalPadding: Dp = 12.dp
    val contentPadding: Dp = 20.dp
    val titleTop: Dp = 16.dp
    val titleBottom: Dp = 8.dp
    val messageTopWithoutTitle: Dp = 16.dp
    val messageBottom: Dp = 16.dp
    val messageBottomWithoutTitle: Dp = 20.dp
    val buttonEdgePadding: Dp = 16.dp
    val buttonTopPadding: Dp = 8.dp
    val buttonBottomPadding: Dp = 16.dp
    val buttonInsidePadding: Dp = 4.dp

    fun colors(dark: Boolean = false): CouiDialogColors {
        val scheme = if (dark) CouiPresets.Dark else CouiPresets.Light
        return CouiDialogColors(
            surface = scheme.card,
            title = scheme.onSurface,
            message = scheme.onSurfaceVariant,
            action = scheme.accentOnSurface,
            destructive = if (dark) Color(0xFFFF6B5A) else Color(0xFFE94634),
            disabledAction = scheme.onSurfaceVariant.copy(alpha = 0.38f),
            dimAmount = if (dark) 0.6f else 0.3f,
        )
    }

    fun themeColors(dark: Boolean = false): CouiDialogColors = colors(dark)

    fun isMaterialSupported(): Boolean = false

    @Composable
    fun material(dark: Boolean): CouiDialogMaterial? = null
}

class CouiDialogMaterial
