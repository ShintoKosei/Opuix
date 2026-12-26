// SPDX-License-Identifier: Apache-2.0
package com.nl8526.opuix.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.geometry.Offset

/**
 * Observes a smoothed device tilt vector `(x in [-1f, 1f], y in [0.25f, 1.25f])` aligned to the
 * current display orientation. Neutral upright resting value is `Offset(0f, 1f)`.
 */
@Composable
expect fun rememberDeviceTiltVector(enabled: Boolean = true): State<Offset>
