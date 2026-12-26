package com.nl8526.opuix.gallery

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import kotlinx.cinterop.ExperimentalForeignApi
import platform.AppKit.NSApplication
import platform.AppKit.NSApplicationActivationPolicy
import platform.AppKit.NSApplicationDelegateProtocol
import platform.CoreGraphics.CGSizeMake
import platform.darwin.NSObject

@OptIn(ExperimentalForeignApi::class)
fun main() {
    val nsApplication = NSApplication.sharedApplication()
    nsApplication.setActivationPolicy(NSApplicationActivationPolicy.NSApplicationActivationPolicyRegular)
    nsApplication.delegate = object : NSObject(), NSApplicationDelegateProtocol {
        override fun applicationShouldTerminateAfterLastWindowClosed(sender: NSApplication): Boolean = true
    }
    Window(
        title = "Opuix Gallery",
        size = DpSize(1280.dp, 800.dp),
    ) {
        window.minSize = CGSizeMake(380.0, 520.0)
        OpuixGalleryApp()
    }
    nsApplication.run()
}
