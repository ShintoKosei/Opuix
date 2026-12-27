package com.nl8526.opuix.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState

private class IosBackEntry(
    var enabled: Boolean,
    var onBack: () -> Unit,
)

private object IosBackHandlerRegistry {
    private val entries = mutableListOf<IosBackEntry>()

    fun register(entry: IosBackEntry) {
        entries.add(entry)
    }

    fun update(entry: IosBackEntry, enabled: Boolean, onBack: () -> Unit) {
        entry.enabled = enabled
        entry.onBack = onBack
    }

    fun unregister(entry: IosBackEntry) {
        entries.remove(entry)
    }

    fun dispatchBack(): Boolean {
        val target = entries.lastOrNull { it.enabled }?.onBack ?: return false
        target()
        return true
    }
}

fun dispatchOpuixIosBack(): Boolean = IosBackHandlerRegistry.dispatchBack()

@Composable
actual fun OpuixBackHandler(
    enabled: Boolean,
    onBack: () -> Unit,
) {
    val currentOnBack by rememberUpdatedState(onBack)
    val entry = remember { IosBackEntry(enabled = enabled, onBack = { currentOnBack() }) }

    SideEffect {
        IosBackHandlerRegistry.update(entry, enabled) { currentOnBack() }
    }

    DisposableEffect(entry) {
        IosBackHandlerRegistry.register(entry)
        onDispose {
            IosBackHandlerRegistry.unregister(entry)
        }
    }
}
