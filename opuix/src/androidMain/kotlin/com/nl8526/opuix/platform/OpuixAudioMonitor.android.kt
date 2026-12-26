package com.nl8526.opuix.platform

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import kotlin.math.log10
import kotlin.math.sqrt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private class AndroidMicrophoneController(
    private val context: Context,
    private val scope: CoroutineScope,
) {
    @Volatile
    private var activeRecorder: AudioRecord? = null

    private var activeToken: Any? = null
    private var captureJob: Job? = null
    private var pendingOnGranted: (() -> Unit)? = null
    private var pendingOnDenied: (() -> Unit)? = null
    internal var launchPermissionRequest: ((String) -> Unit)? = null

    val state: MicrophoneMonitorState = MicrophoneMonitorState(
        startImpl = { onGranted, onDenied -> start(onGranted, onDenied) },
        stopImpl = { stop() },
    ).apply {
        hasPermission = hasRecordAudioPermission()
    }

    private fun hasRecordAudioPermission(): Boolean =
        runCatching {
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        }.getOrDefault(false)

    fun onPermissionResult(granted: Boolean) {
        val onGranted = pendingOnGranted
        val onDenied = pendingOnDenied
        pendingOnGranted = null
        pendingOnDenied = null
        state.hasPermission = granted
        if (granted) {
            startCapture()
            onGranted?.invoke()
        } else {
            stop()
            onDenied?.invoke()
        }
    }

    fun start(onGranted: () -> Unit, onDenied: () -> Unit) {
        val granted = hasRecordAudioPermission()
        state.hasPermission = granted
        if (granted) {
            startCapture()
            onGranted()
            return
        }
        pendingOnGranted = onGranted
        pendingOnDenied = onDenied
        val requester = launchPermissionRequest
        if (requester == null) {
            pendingOnGranted = null
            pendingOnDenied = null
            onDenied()
            return
        }
        val launched = runCatching {
            requester(Manifest.permission.RECORD_AUDIO)
        }.isSuccess
        if (!launched) {
            pendingOnGranted = null
            pendingOnDenied = null
            onDenied()
        }
    }

    fun stop() {
        pendingOnGranted = null
        pendingOnDenied = null
        activeToken = null
        val job = captureJob
        captureJob = null
        val recorder = activeRecorder
        activeRecorder = null
        runCatching {
            if (recorder != null && recorder.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                recorder.stop()
            }
        }
        job?.cancel()
        state.isRecording = false
        state.level = 0f
    }

    private fun startCapture() {
        if (captureJob?.isActive == true && state.isRecording) return
        val previousJob = captureJob
        val previousRecorder = activeRecorder
        activeRecorder = null
        runCatching {
            if (previousRecorder != null && previousRecorder.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                previousRecorder.stop()
            }
        }
        previousJob?.cancel()

        val token = Any()
        activeToken = token
        state.isRecording = true

        captureJob = scope.launch(Dispatchers.Default) {
            previousJob?.cancelAndJoin()
            var recorder: AudioRecord? = null
            try {
                recorder = createAudioRecorder()
                if (recorder == null) {
                    return@launch
                }
                activeRecorder = recorder
                recorder.startRecording()
                if (recorder.recordingState != AudioRecord.RECORDSTATE_RECORDING) {
                    return@launch
                }
                withContext(Dispatchers.Main.immediate) {
                    if (activeToken === token) {
                        state.isRecording = true
                    }
                }
                val buffer = ShortArray(512)
                var smoothed = 0f
                while (isActive) {
                    val read = recorder.read(buffer, 0, buffer.size)
                    if (read > 0) {
                        var sumSq = 0.0
                        for (i in 0 until read) {
                            val sample = buffer[i].toDouble()
                            sumSq += sample * sample
                        }
                        val rms = sqrt(sumSq / read.toDouble())
                        val db = if (rms > 1.0) 20.0 * log10(rms / 32768.0) else -90.0
                        val normalized = ((db + 50.0) / 38.0).toFloat().coerceIn(0f, 1f)
                        val alpha = if (normalized > smoothed) 0.55f else 0.22f
                        smoothed += (normalized - smoothed) * alpha
                        withContext(Dispatchers.Main.immediate) {
                            if (activeToken === token) {
                                state.level = smoothed
                                state.sampleSeq = state.sampleSeq + 1
                            }
                        }
                    } else if (read < 0) {
                        break
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: SecurityException) {
                withContext(NonCancellable + Dispatchers.Main.immediate) {
                    state.hasPermission = false
                }
            } catch (_: Throwable) {
                // Emulator or audio hardware init failure; degrade cleanly without crashing.
            } finally {
                withContext(NonCancellable) {
                    if (activeRecorder === recorder) {
                        activeRecorder = null
                    }
                    runCatching {
                        if (recorder != null) {
                            if (recorder.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                                recorder.stop()
                            }
                            recorder.release()
                        }
                    }
                    withContext(Dispatchers.Main.immediate) {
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
    }

    @SuppressLint("MissingPermission")
    private fun createAudioRecorder(): AudioRecord? {
        val sampleRate = 16000
        val channelConfig = AudioFormat.CHANNEL_IN_MONO
        val audioFormat = AudioFormat.ENCODING_PCM_16BIT
        val minBuf = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)
        val bufferBytes = maxOf(if (minBuf > 0) minBuf else 0, 2048)

        fun trySource(source: Int): AudioRecord? {
            val rec = try {
                AudioRecord(source, sampleRate, channelConfig, audioFormat, bufferBytes)
            } catch (e: SecurityException) {
                throw e
            } catch (_: Throwable) {
                return null
            }
            if (rec.state == AudioRecord.STATE_INITIALIZED) {
                return rec
            }
            runCatching { rec.release() }
            return null
        }

        return trySource(MediaRecorder.AudioSource.VOICE_RECOGNITION)
            ?: trySource(MediaRecorder.AudioSource.MIC)
    }
}

@Composable
actual fun rememberMicrophoneMonitorState(): MicrophoneMonitorState {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val controller = remember(context) {
        AndroidMicrophoneController(context = context, scope = scope)
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        controller.onPermissionResult(granted)
    }
    SideEffect {
        controller.launchPermissionRequest = { permission ->
            permissionLauncher.launch(permission)
        }
    }
    DisposableEffect(controller) {
        onDispose {
            controller.stop()
        }
    }
    return controller.state
}
