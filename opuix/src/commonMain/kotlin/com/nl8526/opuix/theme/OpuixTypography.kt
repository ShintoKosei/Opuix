package com.nl8526.opuix.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * Characteristic font weights. Emphasis consistently uses `550` (between Medium 500 and SemiBold 600)
 * rather than heavy 700 bolding, while editorial serif slots use `420` (body) and `430` (display).
 */
object OpuixFontWeights {
    val Light = FontWeight.Light
    val Regular = FontWeight.Normal
    val EditorialBody = FontWeight(420)
    val EditorialDisplay = FontWeight(430)
    val Medium = FontWeight.Medium
    val Emphasized = FontWeight(550)
    val SemiBold = FontWeight.SemiBold
    val Bold = FontWeight.Bold
}

/**
 * Optical-size-bound font family slots for Opuix typography.
 *
 * Defaults for [uiLabel], [displayMedium], [editorialWordmark], and [editorialBody] cascade from
 * the four base families ([ui], [display], [editorialSerif], [mono]) so custom overrides remain
 * source-compatible.
 */
@Immutable
data class OpuixFontFamilies(
    val ui: FontFamily = FontFamily.SansSerif,
    val display: FontFamily = FontFamily.SansSerif,
    val editorialSerif: FontFamily = FontFamily.Serif,
    val mono: FontFamily = FontFamily.Monospace,
    val uiLabel: FontFamily = ui,
    val displayMedium: FontFamily = display,
    val editorialWordmark: FontFamily = editorialSerif,
    val editorialBody: FontFamily = editorialSerif,
)

/**
 * Loads the bundled dual-axis variable font families (Inter v4, Newsreader, JetBrains Mono,
 * and CJK serif display fallback) on Android and Desktop.
 */
@Composable
expect fun rememberOpuixFontFamilies(): OpuixFontFamilies

@Composable
fun rememberOpuixTypography(): OpuixTypography {
    val families = rememberOpuixFontFamilies()
    return remember(families) { opuixTypography(families) }
}

@Immutable
data class OpuixTypography(
    val display: TextStyle,
    val displaySerif: TextStyle,
    val titleLarge: TextStyle,
    val titleMedium: TextStyle,
    val headline: TextStyle,
    val bodyLarge: TextStyle,
    val bodyLargeEmphasized: TextStyle,
    val bodyMedium: TextStyle,
    val bodyMediumEmphasized: TextStyle,
    val bodySmall: TextStyle,
    val bodySmallEmphasized: TextStyle,
    val label: TextStyle,
    val caption: TextStyle,
    val button: TextStyle,
    val code: TextStyle,
    val numeric: TextStyle,
    val drawerWordmark: TextStyle = displaySerif.copy(
        fontSize = 29.sp,
        lineHeight = 36.sp,
        fontWeight = OpuixFontWeights.Medium,
    ),
    val serifBody: TextStyle = bodyLarge.copy(
        fontFamily = displaySerif.fontFamily,
        fontWeight = OpuixFontWeights.EditorialBody,
        fontSize = 16.5.sp,
        lineHeight = 26.sp,
    ),
)

/**
 * Opuix dual-axis optical-size typography scale with `550` UI emphasis,
 * `430` editorial display serif, `420` serif body, and tabular monospace numerics.
 */
fun opuixTypography(
    families: OpuixFontFamilies = OpuixFontFamilies(),
): OpuixTypography = OpuixTypography(
    display = TextStyle(
        fontFamily = families.display,
        fontWeight = OpuixFontWeights.SemiBold,
        fontSize = 34.sp,
        lineHeight = 1.3.em,
    ),
    displaySerif = TextStyle(
        fontFamily = families.editorialSerif,
        fontWeight = OpuixFontWeights.EditorialDisplay,
        fontSize = 30.sp,
        lineHeight = 1.3.em,
    ),
    drawerWordmark = TextStyle(
        fontFamily = families.editorialWordmark,
        fontWeight = OpuixFontWeights.Medium,
        fontSize = 29.sp,
        lineHeight = 36.sp,
    ),
    serifBody = TextStyle(
        fontFamily = families.editorialBody,
        fontWeight = OpuixFontWeights.EditorialBody,
        fontSize = 16.5.sp,
        lineHeight = 26.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = families.display,
        fontWeight = OpuixFontWeights.Emphasized,
        fontSize = 28.sp,
        lineHeight = 1.3.em,
    ),
    titleMedium = TextStyle(
        fontFamily = families.displayMedium,
        fontWeight = OpuixFontWeights.Emphasized,
        fontSize = 22.sp,
        lineHeight = 1.3.em,
    ),
    headline = TextStyle(
        fontFamily = families.displayMedium,
        fontWeight = OpuixFontWeights.Emphasized,
        fontSize = 20.sp,
        lineHeight = 1.4.em,
    ),
    bodyLarge = TextStyle(
        fontFamily = families.ui,
        fontWeight = OpuixFontWeights.Regular,
        fontSize = 17.sp,
        lineHeight = 1.4.em,
    ),
    bodyLargeEmphasized = TextStyle(
        fontFamily = families.ui,
        fontWeight = OpuixFontWeights.Emphasized,
        fontSize = 17.sp,
        lineHeight = 1.4.em,
    ),
    bodyMedium = TextStyle(
        fontFamily = families.ui,
        fontWeight = OpuixFontWeights.Regular,
        fontSize = 15.sp,
        lineHeight = 1.4.em,
    ),
    bodyMediumEmphasized = TextStyle(
        fontFamily = families.ui,
        fontWeight = OpuixFontWeights.Emphasized,
        fontSize = 15.sp,
        lineHeight = 1.4.em,
    ),
    bodySmall = TextStyle(
        fontFamily = families.ui,
        fontWeight = OpuixFontWeights.Regular,
        fontSize = 13.sp,
        lineHeight = 1.4.em,
    ),
    bodySmallEmphasized = TextStyle(
        fontFamily = families.ui,
        fontWeight = OpuixFontWeights.Emphasized,
        fontSize = 13.sp,
        lineHeight = 1.4.em,
    ),
    label = TextStyle(
        fontFamily = families.uiLabel,
        fontWeight = OpuixFontWeights.Medium,
        fontSize = 11.sp,
        lineHeight = 1.5.em,
    ),
    caption = TextStyle(
        fontFamily = families.ui,
        fontWeight = OpuixFontWeights.Emphasized,
        fontSize = 10.sp,
        lineHeight = 1.5.em,
    ),
    button = TextStyle(
        fontFamily = families.ui,
        fontWeight = OpuixFontWeights.Emphasized,
        fontSize = 15.sp,
        lineHeight = 1.4.em,
    ),
    code = TextStyle(
        fontFamily = families.mono,
        fontWeight = OpuixFontWeights.Regular,
        fontSize = 13.sp,
        lineHeight = 1.5.em,
    ),
    numeric = TextStyle(
        fontFamily = families.mono,
        fontWeight = OpuixFontWeights.Medium,
        fontSize = 15.sp,
        lineHeight = 1.4.em,
        fontFeatureSettings = "tnum",
    ),
)

val LocalOpuixTypography = staticCompositionLocalOf { opuixTypography() }
