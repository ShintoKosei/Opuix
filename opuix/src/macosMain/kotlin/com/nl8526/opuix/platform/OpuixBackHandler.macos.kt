package com.nl8526.opuix.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import platform.AppKit.NSEvent
import platform.AppKit.NSEventMaskKeyDown

private class MacosBackEntry(
    var enabled: Boolean,
    var onBack: () -> Unit,
)

private object MacosEscapeBackRegistry {
    private val entries = mutableListOf<MacosBackEntry>()
    private var monitor: Any? = null

    fun register(entry: MacosBackEntry) {
        if (monitor == null) {
            monitor = NSEvent.addLocalMonitorForEventsMatchingMask(NSEventMaskKeyDown) { event ->
                if (event?.keyCode?.toInt() == 53) {
                    val target = entries.lastOrNull { it.enabled }?.onBack
                    if (target != null) {
                        target()
                        null
                    } else {
                        event
                    }
                } else {
                    event
                }
            }
        }
        entries.add(entry)
    }

    fun update(entry: MacosBackEntry, enabled: Boolean, onBack: () -> Unit) {
        entry.enabled = enabled
        entry.onBack = onBack
    }

    fun unregister(entry: MacosBackEntry) {
        entries.remove(entry)
        if (entries.isEmpty()) {
            monitor?.let { NSEvent.removeMonitor(it) }
            monitor = null
        }
    }
}

@Composable
actual fun OpuixBackHandler(
    enabled: Boolean,
    onBack: () -> Unit,
) {
    val currentOnBack by rememberUpdatedState(onBack)
    val entry = remember { MacosBackEntry(enabled = enabled, onBack = { currentOnBack() }) }

    SideEffect {
        MacosEscapeBackRegistry.update(entry, enabled) { currentOnBack() }
    }

    DisposableEffect(entry) {
        MacosEscapeBackRegistry.register(entry)
        onDispose {
            MacosEscapeBackRegistry.unregister(entry)
        }
    }
}
