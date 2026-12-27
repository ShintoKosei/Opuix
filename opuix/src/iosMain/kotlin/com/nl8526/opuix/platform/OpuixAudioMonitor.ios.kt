package com.nl8526.opuix.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

@Composable
actual fun rememberMicrophoneMonitorState(): MicrophoneMonitorState {
    val scope = rememberCoroutineScope()
    val state = remember(scope) {
        var job: Job? = null
        lateinit var monitor: MicrophoneMonitorState
        monitor = MicrophoneMonitorState(
            startImpl = { onGranted, _ ->
                monitor.hasPermission = true
                if (monitor.isRecording && job?.isActive == true) {
                    onGranted()
                } else {
                    job?.cancel()
                    monitor.isRecording = true
                    onGranted()
                    job = scope.launch {
                        var phase = 0.0
                        while (isActive && monitor.isRecording) {
                            phase += 0.24
                            val wave = 0.22 + 0.42 * abs(sin(phase)) + 0.26 * abs(sin(phase * 1.9 + PI * 0.25))
                            monitor.level = wave.toFloat().coerceIn(0.08f, 0.94f)
                            monitor.sampleSeq++
                            delay(50L)
                        }
                    }
                }
            },
            stopImpl = {
                job?.cancel()
                job = null
                monitor.isRecording = false
                monitor.level = 0f
            },
        ).apply {
            hasPermission = true
        }
        monitor
    }
    DisposableEffect(state) {
        onDispose { state.stop() }
    }
    return state
}
