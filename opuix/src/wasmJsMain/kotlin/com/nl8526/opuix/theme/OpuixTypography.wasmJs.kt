package com.nl8526.opuix.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.async
import kotlinx.coroutines.await
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlin.js.JsString
import kotlin.js.Promise

private const val CjkSansUiPath = "./font/opuix_web_cjk_sans_ui.woff2"
private const val CjkSansFullPath = "./font/opuix_web_cjk_sans_full.woff2"

private const val SansVarPath = "./font/opuix_web_sans_var.woff2"
private const val SansItalicVarPath = "./font/opuix_web_sans_italic_var.woff2"

private const val Serif430Path = "./font/opuix_web_serif_430.woff2"
private const val Serif550Path = "./font/opuix_web_serif_550.woff2"
private const val SerifItalic430Path = "./font/opuix_web_serif_italic_430.woff2"

private const val MonoVarPath = "./font/opuix_web_mono_var.woff2"

@JsFun(
    """(url) => fetch(url).then((r) => {
        if (!r.ok) throw new Error('HTTP ' + r.status);
        return r.arrayBuffer();
    }).then((buf) => {
        var bytes = new Uint8Array(buf);
        var chunks = [];
        var step = 0x8000;
        for (var i = 0; i < bytes.length; i += step) {
            chunks.push(String.fromCharCode.apply(null, bytes.subarray(i, i + step)));
        }
        return btoa(chunks.join(''));
    })""",
)
private external fun fetchBytesAsBase64(url: String): Promise<JsString>

@OptIn(ExperimentalEncodingApi::class)
private suspend fun loadFontBytes(url: String): ByteArray {
    val b64 = fetchBytesAsBase64(url).await<JsString>().toString()
    return Base64.decode(b64)
}

private var cachedWasmFonts by mutableStateOf<OpuixFontFamilies?>(null)
private var webTypographyReady by mutableStateOf(false)
private var loadingStarted = false

/**
 * Becomes `true` once the Tier-1 WebAssembly WOFF2 font bundle (variable Latin Sans/Mono,
 * merged Editorial Serif, and UI CJK fallback) has been fetched and preloaded into Skiko's
 * `FontFamily.Resolver`.
 */
val isOpuixWebTypographyReady: Boolean
    get() = webTypographyReady

private fun buildWasmVariableSansFamily(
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

private fun buildWasmSerifFamily(
    w430: ByteArray,
    w550: ByteArray,
    italic430: ByteArray,
): FontFamily = FontFamily(
    listOf(
        Font(identity = "opuix_web_serif_n_400", getData = { w430 }, weight = FontWeight(400), style = FontStyle.Normal),
        Font(identity = "opuix_web_serif_n_420", getData = { w430 }, weight = FontWeight(420), style = FontStyle.Normal),
        Font(identity = "opuix_web_serif_n_430", getData = { w430 }, weight = FontWeight(430), style = FontStyle.Normal),
        Font(identity = "opuix_web_serif_n_500", getData = { w430 }, weight = FontWeight(500), style = FontStyle.Normal),
        Font(identity = "opuix_web_serif_n_550", getData = { w550 }, weight = FontWeight(550), style = FontStyle.Normal),
        Font(identity = "opuix_web_serif_n_600", getData = { w550 }, weight = FontWeight(600), style = FontStyle.Normal),
        Font(identity = "opuix_web_serif_n_700", getData = { w550 }, weight = FontWeight(700), style = FontStyle.Normal),
        Font(identity = "opuix_web_serif_i_400", getData = { italic430 }, weight = FontWeight(400), style = FontStyle.Italic),
        Font(identity = "opuix_web_serif_i_420", getData = { italic430 }, weight = FontWeight(420), style = FontStyle.Italic),
        Font(identity = "opuix_web_serif_i_430", getData = { italic430 }, weight = FontWeight(430), style = FontStyle.Italic),
        Font(identity = "opuix_web_serif_i_500", getData = { italic430 }, weight = FontWeight(500), style = FontStyle.Italic),
    ),
)

private fun buildWasmVariableMonoFamily(
    monoBytes: ByteArray,
): FontFamily = FontFamily(
    listOf(400, 500, 600, 700).map { w ->
        Font(
            identity = "opuix_web_mono_n_$w",
            getData = { monoBytes },
            weight = FontWeight(w),
            style = FontStyle.Normal,
            variationSettings = FontVariation.Settings(FontVariation.weight(w)),
        )
    },
)

@Composable
actual fun rememberOpuixFontFamilies(): OpuixFontFamilies {
    val fontFamilyResolver = LocalFontFamilyResolver.current
    LaunchedEffect(fontFamilyResolver) {
        if (loadingStarted || cachedWasmFonts != null) return@LaunchedEffect
        loadingStarted = true

        runCatching {
            val loaded = coroutineScope {
                val cjkUi = async { loadFontBytes(CjkSansUiPath) }
                val sansVar = async { loadFontBytes(SansVarPath) }
                val sansItalicVar = async { loadFontBytes(SansItalicVarPath) }
                val sf430 = async { loadFontBytes(Serif430Path) }
                val sf550 = async { loadFontBytes(Serif550Path) }
                val sfi430 = async { loadFontBytes(SerifItalic430Path) }
                val monoVar = async { loadFontBytes(MonoVarPath) }

                val cjkUiBytes = cjkUi.await()
                val sansBytes = sansVar.await()
                val sansItalicBytes = sansItalicVar.await()

                val cjkSansUiFamily = FontFamily(
                    listOf(
                        Font(
                            identity = "opuix_web_cjk_sans_ui",
                            getData = { cjkUiBytes },
                            weight = FontWeight.Normal,
                            style = FontStyle.Normal,
                        ),
                    ),
                )
                val ui = buildWasmVariableSansFamily(
                    prefix = "opuix_web_sans_ui",
                    opszSp = 16f,
                    romanBytes = sansBytes,
                    italicBytes = sansItalicBytes,
                    weights = listOf(300, 400, 500, 550, 600, 700),
                    italicWeights = listOf(400, 500, 550, 600),
                )
                val uiLabel = buildWasmVariableSansFamily(
                    prefix = "opuix_web_sans_label",
                    opszSp = 14f,
                    romanBytes = sansBytes,
                    italicBytes = sansItalicBytes,
                    weights = listOf(400, 500, 550, 600),
                    italicWeights = listOf(400, 500, 550),
                )
                val displayMedium = buildWasmVariableSansFamily(
                    prefix = "opuix_web_sans_display_md",
                    opszSp = 20f,
                    romanBytes = sansBytes,
                    italicBytes = sansItalicBytes,
                    weights = listOf(400, 500, 550, 600, 700),
                )
                val display = buildWasmVariableSansFamily(
                    prefix = "opuix_web_sans_display",
                    opszSp = 28f,
                    romanBytes = sansBytes,
                    italicBytes = sansItalicBytes,
                    weights = listOf(500, 550, 600, 700),
                )
                val editorialSerif = buildWasmSerifFamily(
                    w430 = sf430.await(),
                    w550 = sf550.await(),
                    italic430 = sfi430.await(),
                )
                val mono = buildWasmVariableMonoFamily(monoVar.await())

                // Preload UI CJK Sans first so Skiko's TypefaceFontProviderWithFallback registers
                // Noto Sans SC as the primary global CJK fallback for UI/mono families, while
                // editorialSerif resolves CJK directly from its merged Newsreader + Noto Serif SC cmap.
                fontFamilyResolver.preload(cjkSansUiFamily)
                fontFamilyResolver.preload(ui)
                fontFamilyResolver.preload(uiLabel)
                fontFamilyResolver.preload(displayMedium)
                fontFamilyResolver.preload(display)
                fontFamilyResolver.preload(editorialSerif)
                fontFamilyResolver.preload(mono)

                OpuixFontFamilies(
                    ui = ui,
                    display = display,
                    editorialSerif = editorialSerif,
                    mono = mono,
                    uiLabel = uiLabel,
                    displayMedium = displayMedium,
                    editorialWordmark = editorialSerif,
                    editorialBody = editorialSerif,
                )
            }
            cachedWasmFonts = loaded
            webTypographyReady = true
        }.onFailure {
            webTypographyReady = true
        }

        // Tier-2 background load (optional; shipped by :gallery): silently register GB2312 Level-1
        // glyphs into Skiko's fallback provider for arbitrary user input.
        launch {
            runCatching {
                val fullBytes = loadFontBytes(CjkSansFullPath)
                val cjkSansFullFamily = FontFamily(
                    listOf(
                        Font(
                            identity = "opuix_web_cjk_sans_full",
                            getData = { fullBytes },
                            weight = FontWeight.Normal,
                            style = FontStyle.Normal,
                        ),
                    ),
                )
                fontFamilyResolver.preload(cjkSansFullFamily)
            }
        }
    }
    return cachedWasmFonts ?: OpuixFontFamilies()
}
