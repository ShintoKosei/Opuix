package com.nl8526.opuix.gallery

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.nl8526.opuix.components.rememberOpuixBrandPainter
import java.awt.Dimension

fun main() = application {
    val windowState = rememberWindowState(
        size = DpSize(1280.dp, 800.dp),
        position = WindowPosition.Aligned(Alignment.Center),
    )
    Window(
        onCloseRequest = ::exitApplication,
        state = windowState,
        title = "Opuix Gallery",
        icon = rememberOpuixBrandPainter(padded = true),
    ) {
        LaunchedEffect(window) {
            window.minimumSize = Dimension(380, 520)
        }
        OpuixGalleryApp()
    }
}
