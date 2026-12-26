package com.nl8526.opuix.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font

private const val SansRomanRes = "font/opuix_sans_var.ttf"
private const val SansItalicRes = "font/opuix_sans_italic_var.ttf"
private const val SerifRomanRes = "font/opuix_serif_var.ttf"
private const val SerifItalicRes = "font/opuix_serif_italic_var.ttf"
private const val MonoRomanRes = "font/opuix_mono_var.ttf"
private const val CjkSerifDisplayRes = "font/opuix_cjk_serif_display.ttf"

private fun buildDesktopSansFamily(
    weights: List<Int>,
    italicWeights: List<Int> = emptyList(),
): FontFamily = FontFamily(
    buildList {
        for (w in weights) {
            add(Font(resource = SansRomanRes, weight = FontWeight(w), style = FontStyle.Normal))
        }
        for (w in italicWeights) {
            add(Font(resource = SansItalicRes, weight = FontWeight(w), style = FontStyle.Italic))
        }
    },
)

private fun buildDesktopSerifFamily(
    weights: List<Int>,
    italicWeights: List<Int> = emptyList(),
): FontFamily = FontFamily(
    buildList {
        for (w in weights) {
            add(Font(resource = SerifRomanRes, weight = FontWeight(w), style = FontStyle.Normal))
        }
        for (w in italicWeights) {
            add(Font(resource = SerifItalicRes, weight = FontWeight(w), style = FontStyle.Italic))
        }
    },
)

private val DesktopOpuixFontFamilies: OpuixFontFamilies by lazy {
    val ui = buildDesktopSansFamily(
        weights = listOf(300, 400, 500, 550, 600, 700),
        italicWeights = listOf(400, 500, 550, 600),
    )
    val uiLabel = buildDesktopSansFamily(
        weights = listOf(400, 500, 550, 600),
        italicWeights = listOf(400, 500, 550),
    )
    val displayMedium = buildDesktopSansFamily(
        weights = listOf(400, 500, 550, 600, 700),
    )
    val display = buildDesktopSansFamily(
        weights = listOf(500, 550, 600, 700),
    )
    val editorialSerif = buildDesktopSerifFamily(
        weights = listOf(400, 430, 500, 550, 600),
        italicWeights = listOf(430),
    )
    val editorialWordmark = buildDesktopSerifFamily(
        weights = listOf(500, 550, 600, 700),
    )
    val editorialBody = buildDesktopSerifFamily(
        weights = listOf(400, 420, 500, 550, 600),
        italicWeights = listOf(400, 420, 500, 600),
    )
    val mono = FontFamily(
        listOf(400, 500, 600, 700).map { w ->
            Font(resource = MonoRomanRes, weight = FontWeight(w), style = FontStyle.Normal)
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

private val DesktopCjkFallbackFamily: FontFamily by lazy {
    FontFamily(Font(resource = CjkSerifDisplayRes, weight = FontWeight.Normal, style = FontStyle.Normal))
}

@Composable
actual fun rememberOpuixFontFamilies(): OpuixFontFamilies {
    val resolver = LocalFontFamilyResolver.current
    LaunchedEffect(resolver) {
        runCatching { resolver.preload(DesktopCjkFallbackFamily) }
    }
    return DesktopOpuixFontFamilies
}
