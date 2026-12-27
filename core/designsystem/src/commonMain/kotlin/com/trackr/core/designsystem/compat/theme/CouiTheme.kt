package com.trackr.core.designsystem.compat.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.theme.Colors as MiuixColors
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

/**
 * 本地 COUI-Kit 兼容主题：旧代码里的 `CouiTheme.colorScheme` / `CouiPresets` 继续可用，
 * 色值改为 Miuix（HyperOS）默认配色，由 [com.trackr.core.designsystem.theme.TrackrTheme] 提供。
 */
@Immutable
data class CouiColorScheme(
    val accent: Color,
    val onAccent: Color,
    val surface: Color,
    val container: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val outlineVariant: Color,
    val accentOnSurface: Color = accent,
    val menuSurface: Color = container,
    val checkboxAccent: Color = accent,
    val menuCheckboxAccent: Color = accentOnSurface,
    val background: Color = surface,
    val card: Color = container,
    private val controlAccentOverride: Color = Color.Unspecified,
    val barMaterialBase: Color = Color.Unspecified,
) {
    /** 与白色文字、图标或标记搭配的强调填色。 */
    val controlAccent: Color get() = controlAccentOverride.takeOrElse { accent }
}

/** HyperOS / Miuix 语义色板。 */
object CouiColor {
    object Day {
        val BLUE = Color(0xFF3482FF)
        val CYAN_BLUE = Color(0xFF00A1FF)
        val HOME_BLUE = BLUE
    }

    object Night {
        val BLUE = Color(0xFF277AF7)
        val CYAN_BLUE = Day.CYAN_BLUE
        val HOME_BLUE = BLUE
    }
}

/** Miuix 默认明暗配色（页面底色取 Miuix `surface`，卡片取 `surfaceContainer`）。 */
object CouiPresets {
    val Light = CouiColorScheme(
        accent = CouiColor.Day.BLUE,
        onAccent = Color.White,
        surface = Color(0xFFF7F7F7),
        container = Color(0xFFF0F0F0),
        onSurface = Color.Black,
        onSurfaceVariant = Color(0x99000000),
        outlineVariant = Color(0xFFE0E0E0),
        accentOnSurface = CouiColor.Day.BLUE,
        menuSurface = Color.White,
        background = Color(0xFFF7F7F7),
        card = Color.White,
        controlAccentOverride = CouiColor.Day.BLUE,
        barMaterialBase = Color.White,
    )

    val Dark = CouiColorScheme(
        accent = CouiColor.Night.BLUE,
        onAccent = Color.White,
        surface = Color.Black,
        container = Color(0xFF292929),
        onSurface = Color(0xFFF2F2F2),
        onSurfaceVariant = Color(0x80FFFFFF),
        outlineVariant = Color(0xFF393939),
        accentOnSurface = Color(0xFF5DAAFF),
        menuSurface = Color(0xFF292929),
        background = Color.Black,
        card = Color(0xFF242424),
        controlAccentOverride = CouiColor.Night.BLUE,
        barMaterialBase = Color(0xFF242424),
    )
}

@Immutable
data class CouiTypography(
    val body: TextStyle = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 16.sp, fontWeight = FontWeight.Normal),
    val label: TextStyle = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 12.sp, fontWeight = FontWeight.Normal, lineHeight = 16.sp, letterSpacing = 0.4.sp),
    val menuItem: TextStyle = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 14.sp, fontWeight = FontWeight.Medium, lineHeight = 20.sp),
    val chipLabelFontFamily: FontFamily? = null,
    val dialogTitleFontFamily: FontFamily? = null,
    val dialogMessageFontFamily: FontFamily? = null,
    val dialogButtonFontFamily: FontFamily? = null,
    val dialogInputFontFamily: FontFamily? = null,
    val dialogCounterFontFamily: FontFamily? = null,
)

private data class CouiThemeValues(
    val dark: Boolean,
    val colors: CouiColorScheme,
    val typography: CouiTypography,
    val materialTint: Color,
)

private val LocalCouiTheme = staticCompositionLocalOf<CouiThemeValues?> { null }

val LocalCouiDarkTheme = staticCompositionLocalOf<Boolean?> { null }
val LocalCouiContentColor = staticCompositionLocalOf { Color.Unspecified }
val LocalCouiTextStyle = staticCompositionLocalOf { CouiTypography().body }

object CouiTheme {
    val isDark: Boolean
        @Composable get() = LocalCouiDarkTheme.current ?: isSystemInDarkTheme()

    val colorScheme: CouiColorScheme
        @Composable get() = colorSchemeFor(isDark)

    val contentColor: Color
        @Composable get() = LocalCouiContentColor.current.takeOrElse { colorScheme.onSurface }

    val typography: CouiTypography
        @Composable get() = LocalCouiTheme.current?.typography ?: CouiTypography()

    @Composable
    fun colorSchemeFor(dark: Boolean): CouiColorScheme {
        val local = LocalCouiTheme.current
        if (local != null) {
            return if (local.dark == dark) local.colors else if (dark) CouiPresets.Dark else CouiPresets.Light
        }
        return if (dark) CouiPresets.Dark else CouiPresets.Light
    }

    @Composable
    fun materialTintFor(dark: Boolean): Color {
        val local = LocalCouiTheme.current
        return if (local != null && local.dark == dark) local.materialTint else Color.Transparent
    }
}

/** 兼容旧的主题包裹调用；实际明暗色由 TrackrTheme 的 MiuixTheme 提供。 */
@Composable
fun CouiTheme(
    darkTheme: Boolean = CouiTheme.isDark,
    colorScheme: CouiColorScheme = if (darkTheme) CouiPresets.Dark else CouiPresets.Light,
    typography: CouiTypography = CouiTypography(),
    materialTint: Color = Color.Transparent,
    content: @Composable () -> Unit,
) {
    val values = CouiThemeValues(darkTheme, colorScheme, typography, materialTint)
    CompositionLocalProvider(
        LocalCouiTheme provides values,
        LocalCouiDarkTheme provides darkTheme,
        LocalCouiContentColor provides colorScheme.onSurface,
        LocalCouiTextStyle provides typography.body,
        content = content,
    )
}

/** 把外部提供的色板包进兼容主题作用域（TrackrTheme 在 MiuixTheme 内调用）。 */
@Composable
fun ProvideCouiThemeScope(
    dark: Boolean,
    colors: CouiColorScheme,
    content: @Composable () -> Unit,
) {
    val typography = rememberTypography()
    val values = CouiThemeValues(dark, colors, typography, Color.Transparent)
    CompositionLocalProvider(
        LocalCouiTheme provides values,
        LocalCouiDarkTheme provides dark,
        LocalCouiContentColor provides colors.onSurface,
        LocalCouiTextStyle provides typography.body,
        content = content,
    )
}

@Composable
private fun rememberTypography(): CouiTypography = CouiTypography()

/** 从实际 Miuix 配色推导兼容色板，保证组件跟随用户选择的主题色。 */
fun couiSchemeFromMiuix(colors: MiuixColors, dark: Boolean): CouiColorScheme {
    val fallback = if (dark) CouiPresets.Dark else CouiPresets.Light
    return CouiColorScheme(
        accent = colors.primary,
        onAccent = colors.onPrimary,
        surface = colors.surface,
        container = colors.surfaceContainerHigh,
        onSurface = colors.onSurface,
        onSurfaceVariant = colors.onSurfaceVariantSummary,
        outlineVariant = colors.dividerLine,
        accentOnSurface = if (dark) colors.onPrimaryVariant else colors.primary,
        menuSurface = colors.surfaceContainer,
        background = colors.surface,
        card = colors.surfaceContainer,
        controlAccentOverride = colors.primary,
        barMaterialBase = colors.surfaceContainer,
    ).let { if (dark) it else it.copy(surface = fallback.surface) }
}

/** Miuix 默认色板（供 Theme.kt 构造 MiuixTheme 使用）。 */
fun defaultMiuixColors(dark: Boolean): MiuixColors = if (dark) darkColorScheme() else lightColorScheme()

/**
 * 当前 Material 配色 → Miuix 配色：让 Miuix 组件（Scaffold、原生控件等）的强调色、页面底色、
 * 卡片/容器色、文字与描边都跟随 TrackrTheme 当前选择的配色（预设 / 自定义种子 / Material）。
 */
fun miuixColorsFor(scheme: ColorScheme, dark: Boolean): MiuixColors {
    val accent = scheme.primary
    val onAccent = scheme.onPrimary
    val container = scheme.surfaceContainer
    val outline = scheme.outlineVariant
    return if (dark) {
        darkColorScheme(
            primary = accent,
            onPrimary = onAccent,
            disabledPrimary = accent.copy(alpha = 0.38f),
            disabledOnPrimary = onAccent.copy(alpha = 0.5f),
            disabledPrimaryButton = accent.copy(alpha = 0.38f),
            disabledOnPrimaryButton = onAccent.copy(alpha = 0.5f),
            secondary = container,
            onSecondary = scheme.onSurface,
            secondaryVariant = container,
            onSecondaryVariant = scheme.onSurfaceVariant,
            secondaryContainer = container,
            onSecondaryContainer = scheme.onSurfaceVariant,
            background = scheme.background,
            onBackground = scheme.onBackground,
            onBackgroundVariant = scheme.onSurfaceVariant,
            surface = scheme.surface,
            onSurface = scheme.onSurface,
            surfaceVariant = scheme.surfaceVariant,
            onSurfaceSecondary = scheme.onSurfaceVariant,
            onSurfaceVariantSummary = scheme.onSurfaceVariant,
            onSurfaceVariantActions = scheme.onSurfaceVariant.copy(alpha = 0.6f),
            disabledOnSurface = scheme.onSurface.copy(alpha = 0.38f),
            surfaceContainer = scheme.surfaceContainer,
            onSurfaceContainer = scheme.onSurface,
            surfaceContainerHigh = scheme.surfaceContainerHigh,
            onSurfaceContainerHigh = scheme.onSurfaceVariant,
            surfaceContainerHighest = scheme.surfaceContainerHighest,
            onSurfaceContainerHighest = scheme.onSurface,
            outline = outline,
            dividerLine = outline,
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = onAccent,
            disabledPrimary = accent.copy(alpha = 0.38f),
            disabledOnPrimary = onAccent.copy(alpha = 0.5f),
            disabledPrimaryButton = accent.copy(alpha = 0.38f),
            disabledOnPrimaryButton = onAccent.copy(alpha = 0.5f),
            secondary = container,
            onSecondary = scheme.onSurface,
            secondaryVariant = container,
            onSecondaryVariant = scheme.onSurfaceVariant,
            secondaryContainer = container,
            onSecondaryContainer = scheme.onSurfaceVariant,
            background = scheme.background,
            onBackground = scheme.onBackground,
            onBackgroundVariant = scheme.onSurfaceVariant,
            surface = scheme.surface,
            onSurface = scheme.onSurface,
            surfaceVariant = scheme.surfaceVariant,
            onSurfaceSecondary = scheme.onSurfaceVariant,
            onSurfaceVariantSummary = scheme.onSurfaceVariant,
            onSurfaceVariantActions = scheme.onSurfaceVariant.copy(alpha = 0.6f),
            disabledOnSurface = scheme.onSurface.copy(alpha = 0.38f),
            surfaceContainer = scheme.surfaceContainer,
            onSurfaceContainer = scheme.onSurface,
            surfaceContainerHigh = scheme.surfaceContainerHigh,
            onSurfaceContainerHigh = scheme.onSurfaceVariant,
            surfaceContainerHighest = scheme.surfaceContainerHighest,
            onSurfaceContainerHighest = scheme.onSurface,
            outline = outline,
            dividerLine = outline,
        )
    }
}
