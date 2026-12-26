package com.nl8526.opuix.platform

import androidx.compose.runtime.Composable

@Composable
actual fun OpuixPredictiveBackHandler(
    enabled: Boolean,
    onProgress: (OpuixBackEvent?) -> Unit,
    onBack: () -> Unit,
) {
    OpuixBackHandler(enabled = enabled, onBack = onBack)
}
