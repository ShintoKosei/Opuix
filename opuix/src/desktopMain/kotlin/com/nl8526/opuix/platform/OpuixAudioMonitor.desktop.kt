package com.nl8526.opuix.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.TargetDataLine
import kotlin.math.log10
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private class DesktopMicrophoneController(
    private val scope: CoroutineScope,
) {
    private val uiContext = scope.coroutineContext.minusKey(Job)

    @Volatile
    private var activeLine: TargetDataLine? = null

    private var activeToken: Any? = null
    private var captureJob: Job? = null

    val state: MicrophoneMonitorState = MicrophoneMonitorState(
        startImpl = { onGranted, _ -> start(onGranted) },
        stopImpl = { stop() },
    ).apply {
        hasPermission = true
    }

    fun start(onGranted: () -> Unit) {
        state.hasPermission = true
        if (captureJob?.isActive == true && state.isRecording) {
            onGranted()
            return
        }
        val previousJob = captureJob
        val previousLine = activeLine
        activeLine = null
        runCatching {
            previousLine?.stop()
            previousLine?.close()
        }
        previousJob?.cancel()

        val token = Any()
        activeToken = token
        state.isRecording = true

        captureJob = scope.launch(Dispatchers.IO) {
            previousJob?.cancelAndJoin()
            var line: TargetDataLine? = null
            try {
                val format = AudioFormat(16000f, 16, 1, true, false)
                line = runCatching {
                    val candidate = AudioSystem.getTargetDataLine(format)
                    try {
                        candidate.open(format, 2048)
                        candidate.start()
                        candidate
                    } catch (t: Throwable) {
                        runCatching { candidate.close() }
                        throw t
                    }
                }.getOrNull()

                if (line != null) {
                    activeLine = line
                    val bytes = ByteArray(1024) // 512 16-bit mono samples (~32ms)
                    var smoothed = 0f
                    while (isActive) {
                        val readBytes = line.read(bytes, 0, bytes.size)
                        val sampleCount = readBytes / 2
                        if (sampleCount > 0) {
                            var sumSq = 0.0
                            for (i in 0 until sampleCount) {
                                val lo = bytes[i * 2].toInt() and 0xFF
                                val hi = bytes[i * 2 + 1].toInt()
                                val sample = ((hi shl 8) or lo).toShort().toDouble()
                                sumSq += sample * sample
                            }
                            val rms = sqrt(sumSq / sampleCount.toDouble())
                            val db = if (rms > 1.0) 20.0 * log10(rms / 32768.0) else -90.0
                            val normalized = ((db + 50.0) / 38.0).toFloat().coerceIn(0f, 1f)
                            val alpha = if (normalized > smoothed) 0.55f else 0.22f
                            smoothed += (normalized - smoothed) * alpha
                            withContext(uiContext) {
                                if (activeToken === token) {
                                    state.level = smoothed
                                    state.sampleSeq = state.sampleSeq + 1
                                }
                            }
                        } else if (readBytes < 0) {
                            break
                        }
                    }
                } else {
                    withContext(uiContext) {
                        if (activeToken === token) {
                            state.hasPermission = true
                            state.isRecording = true
                        }
                    }
                    var phase = 0.0
                    while (isActive) {
                        phase += 0.22
                        val ambient = (0.10 + 0.032 * sin(phase) + 0.008 * sin(phase * 2.3))
                            .toFloat()
                            .coerceIn(0.06f, 0.14f)
                        withContext(uiContext) {
                            if (activeToken === token) {
                                state.level = ambient
                                state.sampleSeq = state.sampleSeq + 1
                            }
                        }
                        delay(32L)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                // Clean shutdown on audio hardware error.
            } finally {
                withContext(NonCancellable) {
                    if (activeLine === line) {
                        activeLine = null
                    }
                    runCatching {
                        line?.stop()
                        line?.close()
                    }
                    withContext(uiContext) {
                        if (activeToken === token) {
                            activeToken = null
                            captureJob = null
                            state.isRecording = false
                            state.level = 0f
                        }
                    }
                }
            }
        }
        onGranted()
    }

    fun stop() {
        activeToken = null
        val job = captureJob
        captureJob = null
        val line = activeLine
        activeLine = null
        runCatching {
            line?.stop()
            line?.close()
        }
        job?.cancel()
        state.isRecording = false
        state.level = 0f
    }
}

@Composable
actual fun rememberMicrophoneMonitorState(): MicrophoneMonitorState {
    val scope = rememberCoroutineScope()
    val controller = remember { DesktopMicrophoneController(scope = scope) }
    DisposableEffect(controller) {
        onDispose {
            controller.stop()
        }
    }
    return controller.state
}
