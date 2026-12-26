package com.nl8526.opuix.theme

import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin

@Stable
enum class OpuixPaletteStyle {
    TonalSpot,
    Neutral,
    Vibrant,
    Expressive,
    Rainbow,
    FruitSalad,
    Monochrome,
    Fidelity,
    Content,
    ;

    fun supportsSpec2025(): Boolean = when (this) {
        TonalSpot, Neutral, Vibrant, Expressive -> true
        else -> false
    }
}

@Stable
enum class OpuixColorSpec {
    Spec2021,
    Spec2025,
}

val OpuixPresetKeyColors: List<Pair<String, Color>> = listOf(
    "Blue" to Color(0xFF3482FF),
    "Terracotta" to Color(0xFFD97757),
    "Green" to Color(0xFF36D167),
    "Purple" to Color(0xFF7C4DFF),
    "Yellow" to Color(0xFFFFB21D),
    "Orange" to Color(0xFFFF5722),
    "Pink" to Color(0xFFE91E63),
    "Teal" to Color(0xFF00BCD4),
)

private data class OklchTonePalette(
    val hueDeg: Double,
    val chroma: Double,
) {
    fun pick(darkTheme: Boolean, lightTone: Int, darkTone: Int): Color =
        oklchToneToColor(hueDeg, chroma, if (darkTheme) darkTone else lightTone)
}

private fun srgbToLinear(c: Double): Double =
    if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)

private fun linearToSrgb(c: Double): Double =
    if (c <= 0.0031308) 12.92 * c else 1.055 * c.pow(1.0 / 2.4) - 0.055

private fun colorToOklch(color: Color): Triple<Double, Double, Double> {
    val r = srgbToLinear(color.red.toDouble())
    val g = srgbToLinear(color.green.toDouble())
    val b = srgbToLinear(color.blue.toDouble())

    val l = cbrt(0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b)
    val m = cbrt(0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b)
    val s = cbrt(0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b)

    val okL = 0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s
    val okA = 1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s
    val okB = 0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s

    val chroma = hypot(okA, okB)
    var hueDeg = atan2(okB, okA) * (180.0 / PI)
    if (hueDeg < 0.0) hueDeg += 360.0
    return Triple(okL, chroma, hueDeg)
}

private fun oklchToLinearRgb(okL: Double, chroma: Double, hueRad: Double): Triple<Double, Double, Double> {
    val a = chroma * cos(hueRad)
    val b = chroma * sin(hueRad)
    val l_ = okL + 0.3963377774 * a + 0.2158037573 * b
    val m_ = okL - 0.1055613458 * a - 0.0638541728 * b
    val s_ = okL - 0.0894841775 * a - 1.2914855480 * b

    val l = l_ * l_ * l_
    val m = m_ * m_ * m_
    val s = s_ * s_ * s_

    val r = +4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s
    val g = -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s
    val bl = -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s
    return Triple(r, g, bl)
}

private fun isInSrgbGamut(r: Double, g: Double, b: Double): Boolean =
    r in -0.0005..1.0005 && g in -0.0005..1.0005 && b in -0.0005..1.0005

private fun oklchToneToColor(hueDeg: Double, targetChroma: Double, tone: Int): Color {
    val clampedTone = tone.coerceIn(0, 100)
    if (clampedTone == 0) return Color(0xFF000000)
    if (clampedTone == 100) return Color(0xFFFFFFFF)

    // Smooth perceptual mapping from tone 0..100 into OKLab L in (0, 1)
    val t = clampedTone / 100.0
    val okL = (0.04 + 0.955 * t.pow(0.92)).coerceIn(0.01, 0.995)

    if (targetChroma <= 0.0002) {
        val grey = linearToSrgb(okL.pow(3.0)).coerceIn(0.0, 1.0).toFloat()
        return Color(red = grey, green = grey, blue = grey, alpha = 1f)
    }

    // Taper chroma gently near extremes (near-black / near-white) to keep surfaces crisp
    val envelope = (4.0 * t * (1.0 - t)).pow(0.45).coerceIn(0.18, 1.0)
    val desiredC = targetChroma * envelope
    val hueRad = ((hueDeg % 360.0 + 360.0) % 360.0) * (PI / 180.0)

    var rgb = oklchToLinearRgb(okL, desiredC, hueRad)
    if (!isInSrgbGamut(rgb.first, rgb.second, rgb.third)) {
        var lo = 0.0
        var hi = desiredC
        repeat(14) {
            val mid = (lo + hi) * 0.5
            val probe = oklchToLinearRgb(okL, mid, hueRad)
            if (isInSrgbGamut(probe.first, probe.second, probe.third)) {
                lo = mid
            } else {
                hi = mid
            }
        }
        rgb = oklchToLinearRgb(okL, lo, hueRad)
    }

    val sr = linearToSrgb(rgb.first.coerceIn(0.0, 1.0)).coerceIn(0.0, 1.0).toFloat()
    val sg = linearToSrgb(rgb.second.coerceIn(0.0, 1.0)).coerceIn(0.0, 1.0).toFloat()
    val sb = linearToSrgb(rgb.third.coerceIn(0.0, 1.0)).coerceIn(0.0, 1.0).toFloat()
    return Color(red = sr, green = sg, blue = sb, alpha = 1f)
}

private fun wrapHue(deg: Double): Double = ((deg % 360.0) + 360.0) % 360.0

/**
 * Pure-Kotlin OKLCH + sRGB gamut-clipped Monet dynamic [OpuixColors] generator supporting
 * all 9 [OpuixPaletteStyle] profiles and [OpuixColorSpec] (`Spec2021` & `Spec2025`),
 * preserving Opuix's 4-tier surface hierarchy with zero external UI dependencies.
 */
@Stable
fun opuixMonetColors(
    seedColor: Color,
    darkTheme: Boolean,
    highContrast: Boolean = false,
    paletteStyle: OpuixPaletteStyle = OpuixPaletteStyle.TonalSpot,
    colorSpec: OpuixColorSpec = OpuixColorSpec.Spec2021,
): OpuixColors {
    val (_, rawChroma, seedHue) = colorToOklch(seedColor)
    val effectiveSpec2025 = colorSpec == OpuixColorSpec.Spec2025 && paletteStyle.supportsSpec2025()
    val chromaBoost = if (effectiveSpec2025) 1.18 else 1.0
    val contrastShift = if (highContrast) 5 else 0

    val primary: OklchTonePalette
    val secondary: OklchTonePalette
    val tertiary: OklchTonePalette
    val neutral: OklchTonePalette
    val neutralVar: OklchTonePalette

    when (paletteStyle) {
        OpuixPaletteStyle.TonalSpot -> {
            primary = OklchTonePalette(seedHue, 0.135 * chromaBoost)
            secondary = OklchTonePalette(seedHue, 0.048 * chromaBoost)
            tertiary = OklchTonePalette(wrapHue(seedHue + 60.0), 0.082 * chromaBoost)
            neutral = OklchTonePalette(seedHue, 0.013 * (if (effectiveSpec2025) 1.25 else 1.0))
            neutralVar = OklchTonePalette(seedHue, 0.022 * (if (effectiveSpec2025) 1.25 else 1.0))
        }
        OpuixPaletteStyle.Neutral -> {
            primary = OklchTonePalette(seedHue, 0.044 * chromaBoost)
            secondary = OklchTonePalette(seedHue, 0.024 * chromaBoost)
            tertiary = OklchTonePalette(wrapHue(seedHue + 20.0), 0.036 * chromaBoost)
            neutral = OklchTonePalette(seedHue, 0.006 * chromaBoost)
            neutralVar = OklchTonePalette(seedHue, 0.010 * chromaBoost)
        }
        OpuixPaletteStyle.Vibrant -> {
            primary = OklchTonePalette(seedHue, 0.215 * chromaBoost)
            secondary = OklchTonePalette(wrapHue(seedHue + 18.0), 0.072 * chromaBoost)
            tertiary = OklchTonePalette(wrapHue(seedHue + 34.0), 0.105 * chromaBoost)
            neutral = OklchTonePalette(seedHue, 0.024 * chromaBoost)
            neutralVar = OklchTonePalette(seedHue, 0.034 * chromaBoost)
        }
        OpuixPaletteStyle.Expressive -> {
            primary = OklchTonePalette(wrapHue(seedHue + 240.0), 0.150 * chromaBoost)
            secondary = OklchTonePalette(wrapHue(seedHue + 45.0), 0.070 * chromaBoost)
            tertiary = OklchTonePalette(wrapHue(seedHue + 120.0), 0.108 * chromaBoost)
            neutral = OklchTonePalette(wrapHue(seedHue + 15.0), 0.020 * chromaBoost)
            neutralVar = OklchTonePalette(wrapHue(seedHue + 15.0), 0.030 * chromaBoost)
        }
        OpuixPaletteStyle.Rainbow -> {
            primary = OklchTonePalette(seedHue, 0.165)
            secondary = OklchTonePalette(seedHue, 0.052)
            tertiary = OklchTonePalette(wrapHue(seedHue + 60.0), 0.088)
            neutral = OklchTonePalette(seedHue, 0.0)
            neutralVar = OklchTonePalette(seedHue, 0.0)
        }
        OpuixPaletteStyle.FruitSalad -> {
            primary = OklchTonePalette(wrapHue(seedHue - 50.0), 0.165)
            secondary = OklchTonePalette(wrapHue(seedHue - 50.0), 0.105)
            tertiary = OklchTonePalette(seedHue, 0.115)
            neutral = OklchTonePalette(seedHue, 0.022)
            neutralVar = OklchTonePalette(seedHue, 0.034)
        }
        OpuixPaletteStyle.Monochrome -> {
            primary = OklchTonePalette(seedHue, 0.0)
            secondary = OklchTonePalette(seedHue, 0.0)
            tertiary = OklchTonePalette(seedHue, 0.0)
            neutral = OklchTonePalette(seedHue, 0.0)
            neutralVar = OklchTonePalette(seedHue, 0.0)
        }
        OpuixPaletteStyle.Fidelity -> {
            val c = rawChroma.coerceIn(0.06, 0.24)
            primary = OklchTonePalette(seedHue, c)
            secondary = OklchTonePalette(seedHue, (c * 0.45).coerceAtLeast(0.03))
            tertiary = OklchTonePalette(wrapHue(seedHue + 60.0), (c * 0.72).coerceAtLeast(0.05))
            neutral = OklchTonePalette(seedHue, (c * 0.12).coerceAtMost(0.020))
            neutralVar = OklchTonePalette(seedHue, (c * 0.19).coerceAtMost(0.030))
        }
        OpuixPaletteStyle.Content -> {
            val c = rawChroma.coerceIn(0.05, 0.22)
            primary = OklchTonePalette(seedHue, c)
            secondary = OklchTonePalette(seedHue, (c * 0.36).coerceAtLeast(0.025))
            tertiary = OklchTonePalette(wrapHue(seedHue + 35.0), (c * 0.56).coerceAtLeast(0.04))
            neutral = OklchTonePalette(seedHue, (c * 0.11).coerceAtMost(0.018))
            neutralVar = OklchTonePalette(seedHue, (c * 0.18).coerceAtMost(0.028))
        }
    }

    val errorPal = if (paletteStyle == OpuixPaletteStyle.Monochrome) {
        OklchTonePalette(28.0, 0.0)
    } else {
        OklchTonePalette(28.0, 0.185)
    }

    val base = if (darkTheme) opuixDarkColors(highContrast) else opuixLightColors(highContrast)
    val inkPrimary = neutral.pick(darkTheme, 11, 94)
    val inkSecondary = neutralVar.pick(darkTheme, 32 - contrastShift, 79 + contrastShift)
    val inkTertiary = neutralVar.pick(darkTheme, 46 - contrastShift, 64 + contrastShift)
    val inkDisabled = neutralVar.pick(darkTheme, 62, 46)

    val specSurfaceLift = if (effectiveSpec2025) 2 else 0
    val brandAccent = primary.pick(darkTheme, 48 - contrastShift, 73 + contrastShift)
    val brandPressed = primary.pick(darkTheme, 39 - contrastShift, 81 + contrastShift)
    val brandSoft = primary.pick(darkTheme, 74, 84)
    val brandContainer = primary.pick(darkTheme, 91 - specSurfaceLift, 26 + specSurfaceLift)
    val onBrand = primary.pick(darkTheme, 100, 14)

    val interactiveMain = primary.pick(darkTheme, 45 - contrastShift, 72 + contrastShift)
    val interactiveText = primary.pick(darkTheme, 34 - contrastShift, 82 + contrastShift)
    val interactiveBg = interactiveMain.copy(alpha = if (darkTheme) 0.22f else 0.14f)

    val linkMain = tertiary.pick(darkTheme, 44 - contrastShift, 75 + contrastShift)
    val linkStrong = tertiary.pick(darkTheme, 32 - contrastShift, 85 + contrastShift)
    val linkBg = tertiary.pick(darkTheme, 92, 24)

    val borderBase = neutralVar.pick(darkTheme, 50, 56)
    val bgTone = neutral.pick(darkTheme, 93 + (if (effectiveSpec2025) 1 else 0), 7)
    val surfaceTone = neutral.pick(darkTheme, 99, 13 + specSurfaceLift)
    val surfaceAltTone = neutral.pick(darkTheme, 96, 16 + specSurfaceLift)
    val surfaceSunkenTone = neutral.pick(darkTheme, 89, 10)
    val surfaceSheetTone = neutral.pick(darkTheme, 99, 11 + (if (effectiveSpec2025) 1 else 0))
    val surfaceComposerTone = neutral.pick(darkTheme, 100, 15 + specSurfaceLift)
    val surfaceControlTone = neutralVar.pick(darkTheme, 92, 20 + specSurfaceLift)
    val surfaceTopBtnTone = neutral.pick(darkTheme, 100, 19 + specSurfaceLift)
    val surfaceDrawerTone = neutral.pick(darkTheme, 95, 9 + (if (effectiveSpec2025) 1 else 0))

    return base.copy(
        isDark = darkTheme,
        isHighContrast = highContrast,
        bg = bgTone,
        surface = surfaceTone,
        surfaceAlt = surfaceAltTone,
        surfaceSunken = surfaceSunkenTone,
        surfaceFrame = bgTone,
        surfaceInverse = neutral.pick(darkTheme, 12, 93),
        surfaceSheet = surfaceSheetTone,
        surfaceComposer = surfaceComposerTone,
        surfacePill = secondary.pick(darkTheme, 52, 70).copy(alpha = if (darkTheme) 0.17f else 0.11f),
        surfacePillPressed = secondary.pick(darkTheme, 52, 70).copy(alpha = if (darkTheme) 0.29f else 0.19f),
        surfaceControl = surfaceControlTone,
        surfaceTopButton = surfaceTopBtnTone,
        surfaceDrawer = surfaceDrawerTone,
        sheetTopHairline = borderBase.copy(alpha = if (darkTheme) 0.18f else 0.14f),
        textPrimary = inkPrimary,
        textSecondary = inkSecondary,
        textTertiary = inkTertiary,
        textDisabled = inkDisabled,
        textOnAccent = onBrand,
        textOnInverse = neutral.pick(darkTheme, 99, 12),
        accent = brandAccent,
        accentPressed = brandPressed,
        accentSoft = brandSoft,
        accentContainer = brandContainer,
        interactive = interactiveMain,
        interactiveText = interactiveText,
        interactiveContainer = interactiveBg,
        switchOffTrack = neutralVar.pick(darkTheme, 81, 29),
        border = borderBase.copy(alpha = if (highContrast) 0.36f else if (darkTheme) 0.22f else 0.18f),
        borderSubtle = borderBase.copy(alpha = if (darkTheme) 0.14f else 0.11f),
        borderStrong = borderBase.copy(alpha = if (darkTheme) 0.34f else 0.28f),
        divider = borderBase.copy(alpha = if (darkTheme) 0.16f else 0.14f),
        link = linkMain,
        linkStrong = linkStrong,
        linkBg = linkBg,
        focusRing = interactiveMain,
        info = interactiveMain,
        error = errorPal.pick(darkTheme, 46, 74),
        errorText = errorPal.pick(darkTheme, 38, 79),
        errorContainer = errorPal.pick(darkTheme, 92, 26),
        terracottaDeep = primary.pick(darkTheme, 38, 68),
        selection = primary.pick(darkTheme, 52, 70).copy(alpha = 0.22f),
        selectionHandle = interactiveMain,
    )
}
