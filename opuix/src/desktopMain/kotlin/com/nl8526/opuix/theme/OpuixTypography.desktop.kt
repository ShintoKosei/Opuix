package com.nl8526.opuix.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import androidx.compose.ui.unit.sp

private const val SansRomanRes = "font/opuix_sans_var.ttf"
private const val SansItalicRes = "font/opuix_sans_italic_var.ttf"
private const val SerifRomanRes = "font/opuix_serif_var.ttf"
private const val SerifItalicRes = "font/opuix_serif_italic_var.ttf"
private const val MonoRomanRes = "font/opuix_mono_var.ttf"

private fun buildDesktopSansFamily(
    opszSp: Float,
    weights: List<Int>,
    italicWeights: List<Int> = emptyList(),
): FontFamily = FontFamily(
    buildList {
        for (w in weights) {
            add(
                Font(
                    resource = SansRomanRes,
                    weight = FontWeight(w),
                    style = FontStyle.Normal,
                    variationSettings = FontVariation.Settings(
                        FontVariation.weight(w),
                        FontVariation.opticalSizing(opszSp.sp),
                    ),
                ),
            )
        }
        for (w in italicWeights) {
            add(
                Font(
                    resource = SansItalicRes,
                    weight = FontWeight(w),
                    style = FontStyle.Italic,
                    variationSettings = FontVariation.Settings(
                        FontVariation.weight(w),
                        FontVariation.opticalSizing(opszSp.sp),
                    ),
                ),
            )
        }
    },
)

private fun buildDesktopSerifFamily(
    opszSp: Float,
    weights: List<Int>,
    italicWeights: List<Int> = emptyList(),
): FontFamily = FontFamily(
    buildList {
        for (w in weights) {
            add(
                Font(
                    resource = SerifRomanRes,
                    weight = FontWeight(w),
                    style = FontStyle.Normal,
                    variationSettings = FontVariation.Settings(
                        FontVariation.weight(w),
                        FontVariation.opticalSizing(opszSp.sp),
                    ),
                ),
            )
        }
        for (w in italicWeights) {
            add(
                Font(
                    resource = SerifItalicRes,
                    weight = FontWeight(w),
                    style = FontStyle.Italic,
                    variationSettings = FontVariation.Settings(
                        FontVariation.weight(w),
                        FontVariation.opticalSizing(opszSp.sp),
                    ),
                ),
            )
        }
    },
)

private val DesktopOpuixFontFamilies: OpuixFontFamilies by lazy {
    val ui = buildDesktopSansFamily(
        opszSp = 16f,
        weights = listOf(300, 400, 500, 550, 600, 700),
        italicWeights = listOf(400, 500, 550, 600),
    )
    val uiLabel = buildDesktopSansFamily(
        opszSp = 14f,
        weights = listOf(400, 500, 550, 600),
        italicWeights = listOf(400, 500, 550),
    )
    val displayMedium = buildDesktopSansFamily(
        opszSp = 20f,
        weights = listOf(400, 500, 550, 600, 700),
    )
    val display = buildDesktopSansFamily(
        opszSp = 28f,
        weights = listOf(500, 550, 600, 700),
    )
    val editorialSerif = buildDesktopSerifFamily(
        opszSp = 20f,
        weights = listOf(400, 430, 500, 550, 600),
        italicWeights = listOf(430),
    )
    val editorialWordmark = buildDesktopSerifFamily(
        opszSp = 28f,
        weights = listOf(500, 550, 600, 700),
    )
    val editorialBody = buildDesktopSerifFamily(
        opszSp = 18f,
        weights = listOf(400, 420, 500, 550, 600),
        italicWeights = listOf(400, 420, 500, 600),
    )
    val mono = FontFamily(
        listOf(400, 500, 600, 700).map { w ->
            Font(
                resource = MonoRomanRes,
                weight = FontWeight(w),
                style = FontStyle.Normal,
                variationSettings = FontVariation.Settings(FontVariation.weight(w)),
            )
        },
    )

    OpuixFontFamilies(
        ui = ui,
        display = display,
        editorialSerif = editorialSerif,
        mono = mono,
        uiLabel = uiLabel,
        displayMedium = displayMedium,
        editorialWordmark = editorialWordmark,
        editorialBody = editorialBody,
    )
}

@Composable
actual fun rememberOpuixFontFamilies(): OpuixFontFamilies = DesktopOpuixFontFamilies
