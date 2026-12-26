// SPDX-License-Identifier: Apache-2.0
package com.nl8526.opuix.platform

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.view.Surface
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView

@Composable
actual fun rememberDeviceTiltVector(enabled: Boolean): State<Offset> {
    val context = LocalContext.current
    val view = LocalView.current
    val tiltState = remember { mutableStateOf(Offset(0f, 1f)) }

    DisposableEffect(context, view, enabled) {
        if (!enabled || view.isInEditMode) {
            tiltState.value = Offset(0f, 1f)
            return@DisposableEffect onDispose {}
        }

        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        if (sensorManager == null) {
            tiltState.value = Offset(0f, 1f)
            return@DisposableEffect onDispose {}
        }

        val gravitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val gyroSensor = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        if (gravitySensor == null && gyroSensor == null) {
            tiltState.value = Offset(0f, 1f)
            return@DisposableEffect onDispose {}
        }

        fun currentDisplayRotation(): Int {
            view.display?.let { return it.rotation }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                runCatching { context.display?.rotation }.getOrNull()?.let { return it }
            }
            val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
            @Suppress("DEPRECATION")
            return windowManager?.defaultDisplay?.rotation ?: Surface.ROTATION_0
        }

        var gravX = 0f
        var gravY = 1f
        var gyroImpulseX = 0f
        var filteredX = 0f
        var filteredY = 1f

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val values = event.values
                if (values.size < 2) return
                val rotation = currentDisplayRotation()
                when (event.sensor.type) {
                    Sensor.TYPE_GRAVITY,
                    Sensor.TYPE_ACCELEROMETER,
                    -> {
                        val gx = values[0]
                        val gy = values[1]
                        val sx: Float
                        val sy: Float
                        when (rotation) {
                            Surface.ROTATION_90 -> {
                                sx = gy
                                sy = gx
                            }
                            Surface.ROTATION_180 -> {
                                sx = gx
                                sy = -gy
                            }
                            Surface.ROTATION_270 -> {
                                sx = -gy
                                sy = -gx
                            }
                            else -> {
                                sx = -gx
                                sy = gy
                            }
                        }
                        gravX = (sx / 9.81f).coerceIn(-1f, 1f)
                        gravY = (sy / 9.81f).coerceIn(0.25f, 1.25f)
                        gyroImpulseX *= 0.82f
                        val targetX = (gravX + gyroImpulseX).coerceIn(-1f, 1f)
                        val targetY = gravY.coerceIn(0.25f, 1.25f)
                        filteredX += (targetX - filteredX) * 0.18f
                        filteredY += (targetY - filteredY) * 0.18f
                        tiltState.value = Offset(
                            x = filteredX.coerceIn(-1f, 1f),
                            y = filteredY.coerceIn(0.25f, 1.25f),
                        )
                    }
                    Sensor.TYPE_GYROSCOPE -> {
                        val omegaY = when (rotation) {
                            Surface.ROTATION_90 -> values[0]
                            Surface.ROTATION_180 -> -values[1]
                            Surface.ROTATION_270 -> -values[0]
                            else -> values[1]
                        }
                        val rawImpulse = (-omegaY * 0.22f).coerceIn(-0.6f, 0.6f)
                        gyroImpulseX = gyroImpulseX * 0.70f + rawImpulse * 0.30f
                        val targetX = (gravX + gyroImpulseX).coerceIn(-1f, 1f)
                        filteredX += (targetX - filteredX) * 0.18f
                        tiltState.value = Offset(
                            x = filteredX.coerceIn(-1f, 1f),
                            y = filteredY.coerceIn(0.25f, 1.25f),
                        )
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (gravitySensor != null) {
            sensorManager.registerListener(listener, gravitySensor, SensorManager.SENSOR_DELAY_GAME)
        }
        if (gyroSensor != null) {
            sensorManager.registerListener(listener, gyroSensor, SensorManager.SENSOR_DELAY_GAME)
        }

        onDispose {
            sensorManager.unregisterListener(listener)
            tiltState.value = Offset(0f, 1f)
        }
    }

    return tiltState
}
