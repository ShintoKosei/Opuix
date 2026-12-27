// SPDX-License-Identifier: Apache-2.0
package com.nl8526.opuix.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.CoreMotion.CMMotionManager
import platform.Foundation.NSOperationQueue

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun rememberDeviceTiltVector(enabled: Boolean): State<Offset> {
    val tiltState = remember { mutableStateOf(Offset(0f, 1f)) }

    DisposableEffect(enabled) {
        if (!enabled) {
            tiltState.value = Offset(0f, 1f)
            return@DisposableEffect onDispose {}
        }

        val manager = CMMotionManager()
        if (!manager.isDeviceMotionAvailable()) {
            tiltState.value = Offset(0f, 1f)
            return@DisposableEffect onDispose {}
        }

        manager.deviceMotionUpdateInterval = 1.0 / 60.0
        var filteredX = 0f
        var filteredY = 1f

        manager.startDeviceMotionUpdatesToQueue(NSOperationQueue.mainQueue) { motion, _ ->
            val gravity = motion?.gravity?.useContents { x to y } ?: return@startDeviceMotionUpdatesToQueue
            val targetX = gravity.first.toFloat().coerceIn(-1f, 1f)
            val targetY = (-gravity.second).toFloat().coerceIn(0.25f, 1.25f)
            filteredX += (targetX - filteredX) * 0.18f
            filteredY += (targetY - filteredY) * 0.18f
            tiltState.value = Offset(
                x = filteredX.coerceIn(-1f, 1f),
                y = filteredY.coerceIn(0.25f, 1.25f),
            )
        }

        onDispose {
            manager.stopDeviceMotionUpdates()
            tiltState.value = Offset(0f, 1f)
        }
    }

    return tiltState
}
