package com.nl8526.opuix.platform

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.CancellationException

@Composable
actual fun OpuixPredictiveBackHandler(
    enabled: Boolean,
    onProgress: (OpuixBackEvent?) -> Unit,
    onBack: () -> Unit,
) {
    val currentOnProgress by rememberUpdatedState(onProgress)
    val currentOnBack by rememberUpdatedState(onBack)

    PredictiveBackHandler(enabled = enabled) { progressFlow ->
        try {
            progressFlow.collect { event ->
                currentOnProgress(
                    OpuixBackEvent(
                        progress = event.progress.coerceIn(0f, 1f),
                        swipeEdge = event.swipeEdge,
                        touchY = event.touchY,
                    ),
                )
            }
            currentOnBack()
        } catch (_: CancellationException) {
            currentOnProgress(null)
        }
    }
}
