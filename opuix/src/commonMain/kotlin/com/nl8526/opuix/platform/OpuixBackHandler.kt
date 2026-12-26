package com.nl8526.opuix.platform

import androidx.compose.runtime.Composable

/**
 * Cross-platform back press handler.
 * On Android, delegates to `androidx.activity.compose.BackHandler`.
 * On Desktop and WebAssembly, intercepts the Escape key in LIFO order.
 */
@Composable
expect fun OpuixBackHandler(
    enabled: Boolean = true,
    onBack: () -> Unit,
)
