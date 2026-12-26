package com.nl8526.opuix.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import java.awt.KeyEventPostProcessor
import java.awt.KeyboardFocusManager
import java.awt.event.KeyEvent

private class DesktopBackEntry(
    var enabled: Boolean,
    var onBack: () -> Unit,
)

private object DesktopEscapeBackRegistry {
    private val entries = mutableListOf<DesktopBackEntry>()
    private var installed = false

    // KeyEventPostProcessor runs AFTER focused Compose Popup/DropdownMenu handlers so popups
    // can consume Escape first before page-level back navigation fires.
    private val postProcessor = KeyEventPostProcessor { event ->
        if (event.id == KeyEvent.KEY_PRESSED && event.keyCode == KeyEvent.VK_ESCAPE && !event.isConsumed) {
            val target = synchronized(entries) {
                entries.lastOrNull { it.enabled }?.onBack
            }
            if (target != null) {
                event.consume()
                target()
                true
            } else {
                false
            }
        } else {
            false
        }
    }

    fun register(entry: DesktopBackEntry) {
        synchronized(entries) {
            if (!installed) {
                KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventPostProcessor(postProcessor)
                installed = true
            }
            entries.add(entry)
        }
    }

    fun update(entry: DesktopBackEntry, enabled: Boolean, onBack: () -> Unit) {
        synchronized(entries) {
            entry.enabled = enabled
            entry.onBack = onBack
        }
    }

    fun unregister(entry: DesktopBackEntry) {
        synchronized(entries) {
            entries.remove(entry)
            if (entries.isEmpty() && installed) {
                KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventPostProcessor(postProcessor)
                installed = false
            }
        }
    }
}

@Composable
actual fun OpuixBackHandler(
    enabled: Boolean,
    onBack: () -> Unit,
) {
    val currentOnBack by rememberUpdatedState(onBack)
    val entry = remember { DesktopBackEntry(enabled = enabled, onBack = { currentOnBack() }) }

    SideEffect {
        DesktopEscapeBackRegistry.update(entry, enabled) { currentOnBack() }
    }

    DisposableEffect(entry) {
        DesktopEscapeBackRegistry.register(entry)
        onDispose {
            DesktopEscapeBackRegistry.unregister(entry)
        }
    }
}
