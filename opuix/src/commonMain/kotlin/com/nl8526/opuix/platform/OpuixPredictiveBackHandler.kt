package com.nl8526.opuix.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable

/**
 * Cross-platform representation of an Android predictive back gesture event.
 */
@Immutable
data class OpuixBackEvent(
    /** Normalized swipe progress in `[0f, 1f]`. */
    val progress: Float,
    /** Edge from which the gesture started: [EDGE_LEFT] or [EDGE_RIGHT]. */
    val swipeEdge: Int = EDGE_LEFT,
    /** Vertical touch coordinate in pixels supplied by the platform back event. */
    val touchY: Float = 0f,
) {
    companion object {
        const val EDGE_LEFT: Int = 0
        const val EDGE_RIGHT: Int = 1
    }
}

/**
 * Cross-platform predictive back gesture handler.
 *
 * - On Android, delegates to `androidx.activity.compose.PredictiveBackHandler`, emitting live
 *   [OpuixBackEvent] updates during edge-swipes, resetting with `onProgress(null)` on cancel,
 *   and invoking [onBack] on commit.
 * - On Desktop, this is a no-op.
 */
@Composable
expect fun OpuixPredictiveBackHandler(
    enabled: Boolean = true,
    onProgress: (OpuixBackEvent?) -> Unit,
    onBack: () -> Unit,
)
