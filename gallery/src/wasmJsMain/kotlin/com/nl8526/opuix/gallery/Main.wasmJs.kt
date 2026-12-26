package com.nl8526.opuix.gallery

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.nl8526.opuix.theme.isOpuixWebTypographyReady
import com.nl8526.opuix.theme.rememberOpuixFontFamilies
import kotlinx.coroutines.delay

@JsFun(
    """() => {
        var el = document.getElementById('loading');
        if (!el) return;
        el.classList.add('hidden');
        setTimeout(function() { if (el && el.parentNode) el.parentNode.removeChild(el); }, 360);
    }""",
)
private external fun hideLoadingOverlay()

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    ComposeViewport(viewportContainerId = "composeApp") {
        // Trigger parallel Tier-1 font fetch and Skiko preload before mounting the app tree so the
        // very first frame measures and paints with complete CJK + Latin glyphs.
        rememberOpuixFontFamilies()
        var timedOut by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            delay(4500L)
            timedOut = true
        }
        val ready = isOpuixWebTypographyReady || timedOut
        LaunchedEffect(ready) {
            if (ready) {
                withFrameNanos {}
                hideLoadingOverlay()
            }
        }
        if (ready) {
            OpuixGalleryApp()
        }
    }
}
