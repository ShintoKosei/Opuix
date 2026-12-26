package com.nl8526.opuix.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState

private class WebBackEntry(
    var enabled: Boolean,
    var onBack: () -> Unit,
)

@JsFun(
    """(onEscape) => {
        if (typeof window === 'undefined') return;
        window.addEventListener('keydown', function(e) {
            if (e.key === 'Escape' && !e.defaultPrevented) {
                if (onEscape()) {
                    e.preventDefault();
                }
            }
        }, false);
    }""",
)
private external fun installWebEscapeListener(onEscape: () -> Boolean)

private object WebEscapeBackRegistry {
    private val entries = mutableListOf<WebBackEntry>()
    private var installed = false

    fun register(entry: WebBackEntry) {
        if (!installed) {
            installed = true
            installWebEscapeListener {
                val target = entries.lastOrNull { it.enabled }?.onBack
                if (target != null) {
                    target()
                    true
                } else {
                    false
                }
            }
        }
        entries.add(entry)
    }

    fun update(entry: WebBackEntry, enabled: Boolean, onBack: () -> Unit) {
        entry.enabled = enabled
        entry.onBack = onBack
    }

    fun unregister(entry: WebBackEntry) {
        entries.remove(entry)
    }
}

@Composable
actual fun OpuixBackHandler(
    enabled: Boolean,
    onBack: () -> Unit,
) {
    val currentOnBack by rememberUpdatedState(onBack)
    val entry = remember { WebBackEntry(enabled = enabled, onBack = { currentOnBack() }) }

    SideEffect {
        WebEscapeBackRegistry.update(entry, enabled) { currentOnBack() }
    }

    DisposableEffect(entry) {
        WebEscapeBackRegistry.register(entry)
        onDispose {
            WebEscapeBackRegistry.unregister(entry)
        }
    }
}
