// SPDX-License-Identifier: Apache-2.0
package com.nl8526.opuix.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset

@Composable
actual fun rememberDeviceTiltVector(enabled: Boolean): State<Offset> =
    remember { mutableStateOf(Offset(0f, 1f)) }
