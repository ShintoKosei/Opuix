package com.nl8526.opuix.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import androidx.compose.ui.unit.sp
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSBundle
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.dataWithContentsOfFile
import platform.posix.memcpy

@OptIn(ExperimentalForeignApi::class)
private fun loadBundledFontBytes(stem: String): ByteArray? {
    val bundle = NSBundle.mainBundle
    val candidates = buildList {
        bundle.pathForResource(name = stem, ofType = "ttf", inDirectory = "font")?.let(::add)
        bundle.resourcePath?.let { add("$it/font/$stem.ttf") }
        bundle.executablePath?.substringBeforeLast('/')?.let { add("$it/../Resources/font/$stem.ttf") }
        add("opuix/src/desktopMain/resources/font/$stem.ttf")
    }
    val fm = NSFileManager.defaultManager
    val path = candidates.firstOrNull { fm.fileExistsAtPath(it) } ?: return null
    val data = NSData.dataWithContentsOfFile(path) ?: return null
    val len = data.length.toInt()
    if (len <= 0) return null
    val bytes = ByteArray(len)
    val ptr = data.bytes ?: return null
    bytes.usePinned { pinned ->
        memcpy(pinned.addressOf(0), ptr, data.length)
    }
    return bytes
}

private fun buildMacosVariableDualAxisFamily(
    prefix: String,
    opszSp: Float,
    romanBytes: ByteArray,
    italicBytes: ByteArray,
    weights: List<Int>,
    italicWeights: List<Int> = emptyList(),
): FontFamily = FontFamily(
    buildList {
        for (w in weights) {
            add(
                Font(
                    identity = "${prefix}_n_$w",
                    getData = { romanBytes },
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
                    identity = "${prefix}_i_$w",
                    getData = { italicBytes },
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

private fun buildMacosVariableMonoFamily(monoBytes: ByteArray): FontFamily = FontFamily(
    listOf(400, 500, 600, 700).map { w ->
        Font(
            identity = "opuix_macos_mono_n_$w",
            getData = { monoBytes },
            weight = FontWeight(w),
            style = FontStyle.Normal,
            variationSettings = FontVariation.Settings(FontVariation.weight(w)),
        )
    },
)

private data class MacosLoadedFonts(
    val families: OpuixFontFamilies,
    val cjkFallback: FontFamily?,
)

private val MacosOpuixFonts: MacosLoadedFonts by lazy {
    val sansRoman = loadBundledFontBytes("opuix_sans_var")
    val sansItalic = loadBundledFontBytes("opuix_sans_italic_var") ?: sansRoman
    val serifRoman = loadBundledFontBytes("opuix_serif_var")
    val serifItalic = loadBundledFontBytes("opuix_serif_italic_var") ?: serifRoman
    val monoRoman = loadBundledFontBytes("opuix_mono_var")
    val cjkDisplay = loadBundledFontBytes("opuix_cjk_serif_display")

    val defaultFamilies = OpuixFontFamilies()
    val ui = if (sansRoman != null && sansItalic != null) {
        buildMacosVariableDualAxisFamily(
            prefix = "opuix_macos_sans_ui",
            opszSp = 16f,
            romanBytes = sansRoman,
            italicBytes = sansItalic,
            weights = listOf(300, 400, 500, 550, 600, 700),
            italicWeights = listOf(400, 500, 550, 600),
        )
    } else {
        defaultFamilies.ui
    }
    val uiLabel = if (sansRoman != null && sansItalic != null) {
        buildMacosVariableDualAxisFamily(
            prefix = "opuix_macos_sans_label",
            opszSp = 14f,
            romanBytes = sansRoman,
            italicBytes = sansItalic,
            weights = listOf(400, 500, 550, 600),
            italicWeights = listOf(400, 500, 550),
        )
    } else {
        defaultFamilies.uiLabel
    }
    val displayMedium = if (sansRoman != null && sansItalic != null) {
        buildMacosVariableDualAxisFamily(
            prefix = "opuix_macos_sans_display_md",
            opszSp = 20f,
            romanBytes = sansRoman,
            italicBytes = sansItalic,
            weights = listOf(400, 500, 550, 600, 700),
        )
    } else {
        defaultFamilies.displayMedium
    }
    val display = if (sansRoman != null && sansItalic != null) {
        buildMacosVariableDualAxisFamily(
            prefix = "opuix_macos_sans_display",
            opszSp = 28f,
            romanBytes = sansRoman,
            italicBytes = sansItalic,
            weights = listOf(500, 550, 600, 700),
        )
    } else {
        defaultFamilies.display
    }
    val editorialSerif = if (serifRoman != null && serifItalic != null) {
        buildMacosVariableDualAxisFamily(
            prefix = "opuix_macos_serif",
            opszSp = 20f,
            romanBytes = serifRoman,
            italicBytes = serifItalic,
            weights = listOf(400, 430, 500, 550, 600),
            italicWeights = listOf(430),
        )
    } else {
        defaultFamilies.editorialSerif
    }
    val editorialWordmark = if (serifRoman != null && serifItalic != null) {
        buildMacosVariableDualAxisFamily(
            prefix = "opuix_macos_serif_wordmark",
            opszSp = 28f,
            romanBytes = serifRoman,
            italicBytes = serifItalic,
            weights = listOf(500, 550, 600, 700),
        )
    } else {
        defaultFamilies.editorialWordmark
    }
    val editorialBody = if (serifRoman != null && serifItalic != null) {
        buildMacosVariableDualAxisFamily(
            prefix = "opuix_macos_serif_body",
            opszSp = 18f,
            romanBytes = serifRoman,
            italicBytes = serifItalic,
            weights = listOf(400, 420, 500, 550, 600),
            italicWeights = listOf(400, 420, 500, 600),
        )
    } else {
        defaultFamilies.editorialBody
    }
    val mono = if (monoRoman != null) {
        buildMacosVariableMonoFamily(monoRoman)
    } else {
        defaultFamilies.mono
    }
    val cjkFallback = cjkDisplay?.let { bytes ->
        FontFamily(
            Font(
                identity = "opuix_macos_cjk_serif_display",
                getData = { bytes },
                weight = FontWeight.Normal,
                style = FontStyle.Normal,
            ),
        )
    }
    MacosLoadedFonts(
        families = OpuixFontFamilies(
            ui = ui,
            display = display,
            editorialSerif = editorialSerif,
            mono = mono,
            uiLabel = uiLabel,
            displayMedium = displayMedium,
            editorialWordmark = editorialWordmark,
            editorialBody = editorialBody,
        ),
        cjkFallback = cjkFallback,
    )
}

@Composable
actual fun rememberOpuixFontFamilies(): OpuixFontFamilies {
    val resolver = LocalFontFamilyResolver.current
    LaunchedEffect(resolver) {
        MacosOpuixFonts.cjkFallback?.let { fallback ->
            runCatching { resolver.preload(fallback) }
        }
    }
    return MacosOpuixFonts.families
}
