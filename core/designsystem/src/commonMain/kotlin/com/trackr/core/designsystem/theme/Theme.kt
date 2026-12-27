package com.trackr.core.designsystem.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.trackr.core.designsystem.compat.effect.LocalCouiContourGlowEnabled
import com.trackr.core.designsystem.compat.theme.CouiColorScheme
import com.trackr.core.designsystem.compat.theme.CouiPresets
import com.trackr.core.designsystem.compat.theme.CouiTheme
import com.trackr.core.designsystem.compat.theme.LocalCouiDarkTheme
import com.trackr.core.designsystem.compat.theme.ProvideCouiThemeScope
import com.trackr.core.designsystem.compat.theme.miuixColorsFor
import com.trackr.core.designsystem.compat.topappbar.ProvideCouiTopAppBarBlur
import com.trackr.core.designsystem.coui.CouiRuntime
import com.trackr.core.model.ThemeMode
import com.trackr.core.model.ThemeColors
import com.trackr.core.model.UiMode
import top.yukonga.miuix.kmp.theme.MiuixTheme as MiuixThemeProvider

private val LocalDarkTheme = staticCompositionLocalOf { false }

/** 当前是否启用了「使用 Material 主题配色」（自定义取色）；底栏悬浮按钮等据此跟随主题取色。 */
val LocalUseMaterialColors = staticCompositionLocalOf { false }

/**
 * 应用主题（Miuix）：MiuixTheme 提供 HyperOS 风格配色与文字层级，MaterialTheme 继续提供
 * 既有设计 Token（自绘组件读 `MaterialTheme.colorScheme` / [TrackrTheme.colors]）。
 * 默认使用兼容预设配色（中性表面 + 蓝色强调色），只有开启「使用 Material 主题配色」后
 * 才按种子色 / 系统方案生成 Material 配色；长辈版继续使用已有高对比配色。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackrTheme(
    uiMode: UiMode = UiMode.Standard,
    themeMode: ThemeMode = ThemeMode.System,
    darkTheme: Boolean = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    },
    themeColors: ThemeColors? = null,
    content: @Composable () -> Unit,
) {
    CouiSupport.initialize()
    val tokens = tokensFor(uiMode)
    val standard = uiMode == UiMode.Standard && themeColors != null
    val useMaterial = standard && themeColors.useMaterialColors
    val nativeCoui = standard && !themeColors.useMaterialColors
    val colorScheme = when {
        useMaterial -> rememberThemeColorScheme(themeColors, darkTheme)
        nativeCoui -> remember(darkTheme) { couiNativeColorScheme(darkTheme) }
        else -> tokens.colorScheme(darkTheme)
    }
    val trackrColors = tokens.colors(darkTheme)
    val busColors = remember(trackrColors, colorScheme) { legacyBusColors(trackrColors, colorScheme) }
    val extendedColors = remember(trackrColors, colorScheme) { legacyExtendedColors(trackrColors, colorScheme) }
    // 切换原生预设配色 / Material 配色时移动同一内容树，保留页面状态（导航栈、滚动位置等）。
    val currentContent by rememberUpdatedState(content)
    val scopedContent = remember { movableContentOf { currentContent() } }
    val miuixColors = remember(darkTheme, colorScheme) { miuixColorsFor(colorScheme, darkTheme) }

    CompositionLocalProvider(
        LocalDarkTheme provides darkTheme,
        LocalUiMode provides uiMode,
        LocalTrackrColors provides trackrColors,
        LocalTrackrDimens provides tokens.dimens,
        LocalTrackrTypography provides tokens.trackrTypography,
        LocalBusSemanticColors provides busColors,
        LocalExtendedColors provides extendedColors,
        LocalUseMaterialColors provides useMaterial,
    ) {
        MiuixThemeProvider(colors = miuixColors) {
            MaterialTheme(
                colorScheme = colorScheme,
                shapes = tokens.shapes,
                typography = tokens.typography,
            ) {
                ProvideCouiTopAppBarBlur(useComposeBlur = true) {
                    CompositionLocalProvider(
                        LocalCouiDarkTheme provides darkTheme,
                        LocalCouiContourGlowEnabled provides !CouiRuntime.isRobolectric,
                        LocalContentColor provides colorScheme.onBackground,
                        LocalMinimumInteractiveComponentSize provides tokens.dimens.minTouchTarget,
                    ) {
                        if (nativeCoui) {
                            CouiTheme(darkTheme = darkTheme, content = scopedContent)
                        } else {
                            ProvideCouiThemeScope(
                                dark = darkTheme,
                                colors = couiSchemeFromMaterial(colorScheme, darkTheme),
                                content = scopedContent,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Material 配色 → 兼容色板映射：强调色 / 页面 / 卡片等跟随当前主题取色。 */
private fun couiSchemeFromMaterial(scheme: ColorScheme, dark: Boolean): CouiColorScheme = CouiColorScheme(
    accent = scheme.primary,
    onAccent = scheme.onPrimary,
    surface = scheme.surface,
    container = scheme.surfaceVariant,
    onSurface = scheme.onSurface,
    onSurfaceVariant = scheme.onSurfaceVariant,
    outlineVariant = scheme.outlineVariant,
    accentOnSurface = scheme.primary,
    menuSurface = scheme.surfaceContainer,
    background = scheme.background,
    card = scheme.surfaceBright,
    controlAccentOverride = scheme.primary,
    barMaterialBase = scheme.surfaceContainer,
)

/**
 * 兼容预设 → Material 角色映射（与旧 COUI 原生模式一致）：
 * 页面/卡片/表面/文字/描边取 `CouiPresets`，强调色取蓝色。
 */
private fun couiNativeColorScheme(dark: Boolean): ColorScheme {
    val native = if (dark) CouiPresets.Dark else CouiPresets.Light
    val inverse = if (dark) CouiPresets.Light else CouiPresets.Dark
    return (if (dark) darkColorScheme() else lightColorScheme()).copy(
        primary = native.accent,
        onPrimary = native.onAccent,
        primaryContainer = native.container,
        onPrimaryContainer = native.onSurface,
        inversePrimary = inverse.accent,
        secondary = native.onSurfaceVariant,
        onSecondary = native.surface,
        secondaryContainer = native.container,
        onSecondaryContainer = native.onSurface,
        tertiary = native.accentOnSurface,
        onTertiary = native.onAccent,
        tertiaryContainer = native.surface,
        onTertiaryContainer = native.onSurface,
        background = native.background,
        onBackground = native.onSurface,
        surface = native.surface,
        onSurface = native.onSurface,
        surfaceVariant = native.container,
        onSurfaceVariant = native.onSurfaceVariant,
        surfaceTint = Color.Transparent,
        inverseSurface = inverse.surface,
        inverseOnSurface = inverse.onSurface,
        outline = native.onSurfaceVariant,
        outlineVariant = native.outlineVariant,
        surfaceBright = native.container,
        surfaceDim = native.background,
        surfaceContainer = native.background,
        surfaceContainerLow = native.surface,
        surfaceContainerLowest = native.background,
        surfaceContainerHigh = native.container,
        surfaceContainerHighest = native.container,
    )
}

/** 主题 Token 读取入口。 */
object TrackrTheme {
    val cardContainer: Color
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.surfaceBright

    val bottomBarContainer: Color
        @Composable
        @ReadOnlyComposable
        get() = if (LocalDarkTheme.current) {
            MaterialTheme.colorScheme.surfaceContainerLow
        } else {
            MaterialTheme.colorScheme.surfaceContainerHighest
        }

    val isDark: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalDarkTheme.current

    val colors: TrackrColors
        @Composable
        @ReadOnlyComposable
        get() = LocalTrackrColors.current

    val dimens: TrackrDimens
        @Composable
        @ReadOnlyComposable
        get() = LocalTrackrDimens.current

    val uiMode: UiMode
        @Composable
        @ReadOnlyComposable
        get() = LocalUiMode.current
}

/** 一种界面模式的全部 Token。 */
internal interface ThemeTokens {
    fun colorScheme(darkTheme: Boolean): ColorScheme
    fun colors(darkTheme: Boolean): TrackrColors
    val typography: Typography
    val trackrTypography: TrackrTypography
    val shapes: Shapes
    val dimens: TrackrDimens
}

internal object StandardTokens : ThemeTokens {
    override fun colorScheme(darkTheme: Boolean) =
        (if (darkTheme) DarkColorScheme else LightColorScheme).withCardSurfaces(darkTheme)
    override fun colors(darkTheme: Boolean) = if (darkTheme) DarkTrackrColors else LightTrackrColors
    override val typography = StandardTypography
    override val trackrTypography = StandardTrackrTypography
    override val shapes = StandardShapes
    override val dimens = StandardDimens
}

/** 长辈版 Token 见 ElderTokens.kt（高对比、eta 56sp、触控 64dp） */
internal fun tokensFor(uiMode: UiMode): ThemeTokens = when (uiMode) {
    UiMode.Standard -> StandardTokens
    UiMode.Elder -> ElderTokens
}

/** 通用弹性物理动画规格辅助函数 */
fun <T> expressiveSpringSpec(
    dampingRatio: Float = Spring.DampingRatioMediumBouncy,
    stiffness: Float = Spring.StiffnessMediumLow
): SpringSpec<T> = spring(
    dampingRatio = dampingRatio,
    stiffness = stiffness
)

/** 公交车徽标两站之间平滑物理推进动画规格 */
fun <T> busChipSpringSpec(): SpringSpec<T> = spring(
    dampingRatio = Spring.DampingRatioLowBouncy,
    stiffness = Spring.StiffnessLow
)

/** 换向 180° 旋转弹簧动画规格 */
fun <T> expressiveRotateSpringSpec(): SpringSpec<T> = spring(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessLow
)
