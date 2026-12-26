package com.nl8526.opuix.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import kotlinx.coroutines.async
import kotlinx.coroutines.await
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlin.js.JsString
import kotlin.js.Promise

private const val CjkSansUiPath = "./font/opuix_web_cjk_sans_ui.ttf"
private const val CjkSansFullPath = "./font/opuix_web_cjk_sans_full.ttf"

private const val Sans400Path = "./font/opuix_web_sans_400.ttf"
private const val Sans500Path = "./font/opuix_web_sans_500.ttf"
private const val Sans550Path = "./font/opuix_web_sans_550.ttf"
private const val Sans650Path = "./font/opuix_web_sans_650.ttf"
private const val SansItalic400Path = "./font/opuix_web_sans_italic_400.ttf"
private const val SansItalic550Path = "./font/opuix_web_sans_italic_550.ttf"

private const val Serif430Path = "./font/opuix_web_serif_430.ttf"
private const val Serif550Path = "./font/opuix_web_serif_550.ttf"
private const val SerifItalic430Path = "./font/opuix_web_serif_italic_430.ttf"

private const val Mono400Path = "./font/opuix_web_mono_400.ttf"
private const val Mono600Path = "./font/opuix_web_mono_600.ttf"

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
 * Becomes `true` once the Tier-1 WebAssembly font bundle (Latin Sans/Serif/Mono + UI CJK fallback)
 * has been fetched and preloaded into Skiko's `FontFamily.Resolver`.
 */
val isOpuixWebTypographyReady: Boolean
    get() = webTypographyReady

private fun buildWasmSansFamily(
    prefix: String,
    w400: ByteArray,
    w500: ByteArray,
    w550: ByteArray,
    w650: ByteArray,
    italic400: ByteArray,
    italic550: ByteArray,
): FontFamily = FontFamily(
    listOf(
        Font(identity = "${prefix}_n_300", data = w400, weight = FontWeight(300), style = FontStyle.Normal),
        Font(identity = "${prefix}_n_400", data = w400, weight = FontWeight(400), style = FontStyle.Normal),
        Font(identity = "${prefix}_n_500", data = w500, weight = FontWeight(500), style = FontStyle.Normal),
        Font(identity = "${prefix}_n_550", data = w550, weight = FontWeight(550), style = FontStyle.Normal),
        Font(identity = "${prefix}_n_600", data = w650, weight = FontWeight(600), style = FontStyle.Normal),
        Font(identity = "${prefix}_n_700", data = w650, weight = FontWeight(700), style = FontStyle.Normal),
        Font(identity = "${prefix}_i_400", data = italic400, weight = FontWeight(400), style = FontStyle.Italic),
        Font(identity = "${prefix}_i_500", data = italic550, weight = FontWeight(500), style = FontStyle.Italic),
        Font(identity = "${prefix}_i_550", data = italic550, weight = FontWeight(550), style = FontStyle.Italic),
        Font(identity = "${prefix}_i_600", data = italic550, weight = FontWeight(600), style = FontStyle.Italic),
    ),
)

private fun buildWasmSerifFamily(
    w430: ByteArray,
    w550: ByteArray,
    italic430: ByteArray,
): FontFamily = FontFamily(
    listOf(
        Font(identity = "opuix_web_serif_n_400", data = w430, weight = FontWeight(400), style = FontStyle.Normal),
        Font(identity = "opuix_web_serif_n_420", data = w430, weight = FontWeight(420), style = FontStyle.Normal),
        Font(identity = "opuix_web_serif_n_430", data = w430, weight = FontWeight(430), style = FontStyle.Normal),
        Font(identity = "opuix_web_serif_n_500", data = w430, weight = FontWeight(500), style = FontStyle.Normal),
        Font(identity = "opuix_web_serif_n_550", data = w550, weight = FontWeight(550), style = FontStyle.Normal),
        Font(identity = "opuix_web_serif_n_600", data = w550, weight = FontWeight(600), style = FontStyle.Normal),
        Font(identity = "opuix_web_serif_n_700", data = w550, weight = FontWeight(700), style = FontStyle.Normal),
        Font(identity = "opuix_web_serif_i_400", data = italic430, weight = FontWeight(400), style = FontStyle.Italic),
        Font(identity = "opuix_web_serif_i_420", data = italic430, weight = FontWeight(420), style = FontStyle.Italic),
        Font(identity = "opuix_web_serif_i_430", data = italic430, weight = FontWeight(430), style = FontStyle.Italic),
        Font(identity = "opuix_web_serif_i_500", data = italic430, weight = FontWeight(500), style = FontStyle.Italic),
    ),
)

private fun buildWasmMonoFamily(
    w400: ByteArray,
    w600: ByteArray,
): FontFamily = FontFamily(
    listOf(
        Font(identity = "opuix_web_mono_n_400", data = w400, weight = FontWeight(400), style = FontStyle.Normal),
        Font(identity = "opuix_web_mono_n_500", data = w400, weight = FontWeight(500), style = FontStyle.Normal),
        Font(identity = "opuix_web_mono_n_600", data = w600, weight = FontWeight(600), style = FontStyle.Normal),
        Font(identity = "opuix_web_mono_n_700", data = w600, weight = FontWeight(700), style = FontStyle.Normal),
    ),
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
                val s400 = async { loadFontBytes(Sans400Path) }
                val s500 = async { loadFontBytes(Sans500Path) }
                val s550 = async { loadFontBytes(Sans550Path) }
                val s650 = async { loadFontBytes(Sans650Path) }
                val si400 = async { loadFontBytes(SansItalic400Path) }
                val si550 = async { loadFontBytes(SansItalic550Path) }
                val sf430 = async { loadFontBytes(Serif430Path) }
                val sf550 = async { loadFontBytes(Serif550Path) }
                val sfi430 = async { loadFontBytes(SerifItalic430Path) }
                val m400 = async { loadFontBytes(Mono400Path) }
                val m600 = async { loadFontBytes(Mono600Path) }

                val cjkSansUiFamily = FontFamily(
                    listOf(
                        Font(
                            identity = "opuix_web_cjk_sans_ui",
                            data = cjkUi.await(),
                            weight = FontWeight.Normal,
                            style = FontStyle.Normal,
                        ),
                    ),
                )
                val ui = buildWasmSansFamily(
                    prefix = "opuix_web_sans",
                    w400 = s400.await(),
                    w500 = s500.await(),
                    w550 = s550.await(),
                    w650 = s650.await(),
                    italic400 = si400.await(),
                    italic550 = si550.await(),
                )
                val editorialSerif = buildWasmSerifFamily(
                    w430 = sf430.await(),
                    w550 = sf550.await(),
                    italic430 = sfi430.await(),
                )
                val mono = buildWasmMonoFamily(
                    w400 = m400.await(),
                    w600 = m600.await(),
                )

                // Preload UI CJK Sans first so Skiko's TypefaceFontProviderWithFallback registers
                // Noto Sans SC as the primary global CJK fallback for UI/mono families, while
                // editorialSerif resolves CJK directly from its merged Newsreader + Noto Serif SC cmap.
                fontFamilyResolver.preload(cjkSansUiFamily)
                fontFamilyResolver.preload(ui)
                fontFamilyResolver.preload(editorialSerif)
                fontFamilyResolver.preload(mono)

                OpuixFontFamilies(
                    ui = ui,
                    display = ui,
                    editorialSerif = editorialSerif,
                    mono = mono,
                    uiLabel = ui,
                    displayMedium = ui,
                    editorialWordmark = editorialSerif,
                    editorialBody = editorialSerif,
                )
            }
            cachedWasmFonts = loaded
            webTypographyReady = true
        }.onFailure {
            webTypographyReady = true
        }

        // Tier-2 background load: silently register all 6,941 GB2312 glyphs into Skiko's fallback
        // provider for arbitrary user input without invalidating existing paragraph layout caches.
        launch {
            runCatching {
                val fullBytes = loadFontBytes(CjkSansFullPath)
                val cjkSansFullFamily = FontFamily(
                    listOf(
                        Font(
                            identity = "opuix_web_cjk_sans_full",
                            data = fullBytes,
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
