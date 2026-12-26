package com.nl8526.opuix.theme

import android.content.Context
import android.graphics.Typeface
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.AndroidFont
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontLoadingStrategy
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.nl8526.opuix.R

/**
 * Custom [AndroidFont] that pairs the dual-axis Newsreader variable resource with the bundled CJK
 * serif display fallback via [Typeface.CustomFallbackBuilder] on API 29+, so Latin glyphs render
 * with exact `[opsz, wght]` settings while CJK glyphs seamlessly fall back to the bundled CJK
 * serif display font (and system `"serif"` for any uncovered characters).
 */
@OptIn(ExperimentalTextApi::class)
private class FallbackSerifFont(
    val primaryResId: Int,
    val fallbackResId: Int,
    override val weight: FontWeight,
    override val style: FontStyle,
    val opszSp: Float,
) : AndroidFont(
    loadingStrategy = FontLoadingStrategy.Blocking,
    typefaceLoader = FallbackSerifTypefaceLoader,
    variationSettings = FontVariation.Settings(
        FontVariation.weight(weight.weight),
        FontVariation.opticalSizing(opszSp.sp),
    ),
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is FallbackSerifFont) return false
        return primaryResId == other.primaryResId &&
            fallbackResId == other.fallbackResId &&
            weight == other.weight &&
            style == other.style &&
            opszSp == other.opszSp
    }

    override fun hashCode(): Int {
        var result = primaryResId
        result = 31 * result + fallbackResId
        result = 31 * result + weight.hashCode()
        result = 31 * result + style.hashCode()
        result = 31 * result + opszSp.hashCode()
        return result
    }
}

private object FallbackSerifTypefaceLoader : AndroidFont.TypefaceLoader {
    override fun loadBlocking(context: Context, font: AndroidFont): Typeface? {
        if (font !is FallbackSerifFont) return null
        val resources = context.resources
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return runCatching {
                val slant = if (font.style == FontStyle.Italic) {
                    android.graphics.fonts.FontStyle.FONT_SLANT_ITALIC
                } else {
                    android.graphics.fonts.FontStyle.FONT_SLANT_UPRIGHT
                }
                val primaryFont = android.graphics.fonts.Font.Builder(resources, font.primaryResId)
                    .setFontVariationSettings("'wght' ${font.weight.weight}, 'opsz' ${font.opszSp}")
                    .setWeight(font.weight.weight)
                    .setSlant(slant)
                    .build()
                val primaryFamily = android.graphics.fonts.FontFamily.Builder(primaryFont).build()

                val cjkFont = android.graphics.fonts.Font.Builder(resources, font.fallbackResId)
                    .setWeight(font.weight.weight)
                    .setSlant(slant)
                    .build()
                val cjkFamily = android.graphics.fonts.FontFamily.Builder(cjkFont).build()

                Typeface.CustomFallbackBuilder(primaryFamily)
                    .addCustomFallback(cjkFamily)
                    .setStyle(android.graphics.fonts.FontStyle(font.weight.weight, slant))
                    .setSystemFallback("serif")
                    .build()
            }.getOrElse {
                resources.getFont(font.primaryResId)
            }
        }
        return resources.getFont(font.primaryResId)
    }

    override suspend fun awaitLoad(context: Context, font: AndroidFont): Typeface? =
        loadBlocking(context, font)
}

@OptIn(ExperimentalTextApi::class)
private fun buildInterFamily(
    opszSp: Float,
    weights: List<Int>,
    italicWeights: List<Int> = emptyList(),
): FontFamily = FontFamily(
    buildList {
        for (w in weights) {
            add(
                Font(
                    resId = R.font.opuix_sans_var,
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
                    resId = R.font.opuix_sans_italic_var,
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

@OptIn(ExperimentalTextApi::class)
private fun buildSerifFamily(
    opszSp: Float,
    weights: List<Int>,
    italicWeights: List<Int> = emptyList(),
): FontFamily = FontFamily(
    buildList {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            for (w in weights) {
                add(
                    FallbackSerifFont(
                        primaryResId = R.font.opuix_serif_var,
                        fallbackResId = R.font.opuix_cjk_serif_display,
                        weight = FontWeight(w),
                        style = FontStyle.Normal,
                        opszSp = opszSp,
                    ),
                )
            }
            for (w in italicWeights) {
                add(
                    FallbackSerifFont(
                        primaryResId = R.font.opuix_serif_italic_var,
                        fallbackResId = R.font.opuix_cjk_serif_display,
                        weight = FontWeight(w),
                        style = FontStyle.Italic,
                        opszSp = opszSp,
                    ),
                )
            }
        } else {
            for (w in weights) {
                add(
                    Font(
                        resId = R.font.opuix_serif_var,
                        weight = FontWeight(w),
                        style = FontStyle.Normal,
                        variationSettings = FontVariation.Settings(
                            FontVariation.weight(w),
                            FontVariation.opticalSizing(opszSp.sp),
                        ),
                    ),
                )
                add(
                    Font(
                        resId = R.font.opuix_cjk_serif_display,
                        weight = FontWeight(w),
                        style = FontStyle.Normal,
                    ),
                )
            }
            for (w in italicWeights) {
                add(
                    Font(
                        resId = R.font.opuix_serif_italic_var,
                        weight = FontWeight(w),
                        style = FontStyle.Italic,
                        variationSettings = FontVariation.Settings(
                            FontVariation.weight(w),
                            FontVariation.opticalSizing(opszSp.sp),
                        ),
                    ),
                )
                add(
                    Font(
                        resId = R.font.opuix_cjk_serif_display,
                        weight = FontWeight(w),
                        style = FontStyle.Italic,
                    ),
                )
            }
        }
    },
)

@OptIn(ExperimentalTextApi::class)
private fun buildMonoFamily(weights: List<Int>): FontFamily = FontFamily(
    weights.map { w ->
        Font(
            resId = R.font.opuix_mono_var,
            weight = FontWeight(w),
            style = FontStyle.Normal,
            variationSettings = FontVariation.Settings(
                FontVariation.weight(w),
            ),
        )
    },
)

private val AndroidOpuixFontFamilies: OpuixFontFamilies by lazy {
    val ui = buildInterFamily(
        opszSp = 15f,
        weights = listOf(300, 400, 500, 550, 600, 700),
        italicWeights = listOf(400, 500, 550, 600),
    )
    val uiLabel = buildInterFamily(
        opszSp = 14f,
        weights = listOf(400, 500, 550, 600),
        italicWeights = listOf(400, 500, 550),
    )
    val displayMedium = buildInterFamily(
        opszSp = 24f,
        weights = listOf(400, 500, 550, 600, 700),
    )
    val display = buildInterFamily(
        opszSp = 30f,
        weights = listOf(500, 550, 600, 700),
    )
    val editorialSerif = buildSerifFamily(
        opszSp = 32f,
        weights = listOf(400, 430, 500, 550, 600),
        italicWeights = listOf(430),
    )
    val editorialWordmark = buildSerifFamily(
        opszSp = 28f,
        weights = listOf(500, 550, 600, 700),
    )
    val editorialBody = buildSerifFamily(
        opszSp = 16f,
        weights = listOf(400, 420, 500, 550, 600),
        italicWeights = listOf(400, 420, 500, 600),
    )
    val mono = buildMonoFamily(listOf(400, 500, 600, 700))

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
actual fun rememberOpuixFontFamilies(): OpuixFontFamilies = AndroidOpuixFontFamilies
