package com.nl8526.opuix.gallery

import androidx.compose.ui.window.ComposeUIViewController
import com.nl8526.opuix.theme.getIosOpuixFontFamilies
import com.nl8526.opuix.theme.loadOpuixIosBundledFontSizes
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController = ComposeUIViewController {
    OpuixGalleryApp()
}

fun verifyIosRuntimeAndFonts(): String {
    val sizes = loadOpuixIosBundledFontSizes()
    val missing = sizes.filterValues { it <= 0 }.keys
    if (missing.isNotEmpty()) {
        throw IllegalStateException("Missing bundled iOS font(s): ${missing.joinToString(", ")}")
    }
    val families = getIosOpuixFontFamilies()
    checkNotNull(families.editorialSerif) { "editorialSerif font family failed to initialize" }
    checkNotNull(families.ui) { "ui font family failed to initialize" }
    checkNotNull(families.mono) { "mono font family failed to initialize" }
    val zh = isSystemLocaleChinese()
    currentLocalHour()
    check(hasSoftwareIme()) { "iOS must report hasSoftwareIme() == true" }
    return "OK|fonts=${sizes.size}|serifBytes=${sizes["opuix_serif_var"]}|zh=$zh"
}

@OptIn(kotlin.experimental.ExperimentalObjCName::class)
@kotlin.native.ObjCName("OpuixIosBridge", exact = true)
object OpuixIosBridge {
    @kotlin.native.ObjCName("createMainViewController")
    fun createMainViewController(): UIViewController = MainViewController()

    @kotlin.native.ObjCName("verifyRuntimeAndFonts")
    fun verifyRuntimeAndFonts(): String = verifyIosRuntimeAndFonts()
}
