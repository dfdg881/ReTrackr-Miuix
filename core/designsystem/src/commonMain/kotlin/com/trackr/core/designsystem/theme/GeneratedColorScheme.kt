package com.trackr.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.dynamiccolor.DynamicScheme
import com.materialkolor.hct.Hct
import com.materialkolor.scheme.SchemeContent
import com.materialkolor.scheme.SchemeExpressive
import com.materialkolor.scheme.SchemeFidelity
import com.materialkolor.scheme.SchemeFruitSalad
import com.materialkolor.scheme.SchemeMonochrome
import com.materialkolor.scheme.SchemeNeutral
import com.materialkolor.scheme.SchemeRainbow
import com.materialkolor.scheme.SchemeTonalSpot
import com.materialkolor.scheme.SchemeVibrant
import com.trackr.core.model.ThemeColorStyle

/**
 * 用 material-color-utilities 6.x（Miuix 0.9.5 传递的版本）直接生成 Material 3 配色。
 *
 * 原来依赖的 `com.materialkolor:material-kolor` 5.0.1 仍按 5.x 的
 * `com.materialkolor.scheme.DynamicScheme` API 编译，而 6.x 已把 DynamicScheme 移到
 * `com.materialkolor.dynamiccolor`，二者同时存在会在运行时抛 `NoClassDefFoundError`。
 * 这里直接调用 6.x 的 scheme 构造器与 `DynamicScheme` 的 ARGB getter，结果与之前
 * `dynamicColorScheme(spec = SPEC_2021)` 完全一致。
 */
private fun buildDynamicScheme(
    seed: Color,
    style: ThemeColorStyle,
    dark: Boolean,
): DynamicScheme {
    val hct = Hct.fromInt(seed.toArgb())
    val contrastLevel = 0.0
    val specVersion = ColorSpec.SpecVersion.SPEC_2021
    return when (style) {
        ThemeColorStyle.TonalSpot -> SchemeTonalSpot(hct, dark, contrastLevel, specVersion)
        ThemeColorStyle.Neutral -> SchemeNeutral(hct, dark, contrastLevel, specVersion)
        ThemeColorStyle.Vibrant -> SchemeVibrant(hct, dark, contrastLevel, specVersion)
        ThemeColorStyle.Expressive -> SchemeExpressive(hct, dark, contrastLevel, specVersion)
        ThemeColorStyle.Fidelity -> SchemeFidelity(hct, dark, contrastLevel, specVersion)
        ThemeColorStyle.Content -> SchemeContent(hct, dark, contrastLevel, specVersion)
        ThemeColorStyle.Monochrome -> SchemeMonochrome(hct, dark, contrastLevel, specVersion)
        ThemeColorStyle.Rainbow -> SchemeRainbow(hct, dark, contrastLevel, specVersion)
        ThemeColorStyle.FruitSalad -> SchemeFruitSalad(hct, dark, contrastLevel, specVersion)
    }
}

internal fun generatedColorScheme(
    seed: Color,
    style: ThemeColorStyle,
    dark: Boolean,
): ColorScheme {
    val scheme = buildDynamicScheme(seed, style, dark)
    return ColorScheme(
        background = Color(scheme.background),
        error = Color(scheme.error),
        errorContainer = Color(scheme.errorContainer),
        inverseOnSurface = Color(scheme.inverseOnSurface),
        inversePrimary = Color(scheme.inversePrimary),
        inverseSurface = Color(scheme.inverseSurface),
        onBackground = Color(scheme.onBackground),
        onError = Color(scheme.onError),
        onErrorContainer = Color(scheme.onErrorContainer),
        onPrimary = Color(scheme.onPrimary),
        onPrimaryContainer = Color(scheme.onPrimaryContainer),
        onSecondary = Color(scheme.onSecondary),
        onSecondaryContainer = Color(scheme.onSecondaryContainer),
        onSurface = Color(scheme.onSurface),
        onSurfaceVariant = Color(scheme.onSurfaceVariant),
        onTertiary = Color(scheme.onTertiary),
        onTertiaryContainer = Color(scheme.onTertiaryContainer),
        outline = Color(scheme.outline),
        outlineVariant = Color(scheme.outlineVariant),
        primary = Color(scheme.primary),
        primaryContainer = Color(scheme.primaryContainer),
        scrim = Color(scheme.scrim),
        secondary = Color(scheme.secondary),
        secondaryContainer = Color(scheme.secondaryContainer),
        surface = Color(scheme.surface),
        surfaceTint = Color(scheme.surfaceTint),
        surfaceBright = Color(scheme.surfaceBright),
        surfaceDim = Color(scheme.surfaceDim),
        surfaceContainer = Color(scheme.surfaceContainer),
        surfaceContainerHigh = Color(scheme.surfaceContainerHigh),
        surfaceContainerHighest = Color(scheme.surfaceContainerHighest),
        surfaceContainerLow = Color(scheme.surfaceContainerLow),
        surfaceContainerLowest = Color(scheme.surfaceContainerLowest),
        surfaceVariant = Color(scheme.surfaceVariant),
        tertiary = Color(scheme.tertiary),
        tertiaryContainer = Color(scheme.tertiaryContainer),
        primaryFixed = Color(scheme.primaryFixed),
        primaryFixedDim = Color(scheme.primaryFixedDim),
        onPrimaryFixed = Color(scheme.onPrimaryFixed),
        onPrimaryFixedVariant = Color(scheme.onPrimaryFixedVariant),
        secondaryFixed = Color(scheme.secondaryFixed),
        secondaryFixedDim = Color(scheme.secondaryFixedDim),
        onSecondaryFixed = Color(scheme.onSecondaryFixed),
        onSecondaryFixedVariant = Color(scheme.onSecondaryFixedVariant),
        tertiaryFixed = Color(scheme.tertiaryFixed),
        tertiaryFixedDim = Color(scheme.tertiaryFixedDim),
        onTertiaryFixed = Color(scheme.onTertiaryFixed),
        onTertiaryFixedVariant = Color(scheme.onTertiaryFixedVariant),
    )
}
