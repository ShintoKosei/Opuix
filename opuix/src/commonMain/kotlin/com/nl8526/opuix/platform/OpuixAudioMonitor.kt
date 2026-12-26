package com.nl8526.opuix.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@Stable
class MicrophoneMonitorState internal constructor(
    private val startImpl: (onGranted: () -> Unit, onDenied: () -> Unit) -> Unit,
    private val stopImpl: () -> Unit,
) {
    var hasPermission by mutableStateOf(false)
        internal set
    var isRecording by mutableStateOf(false)
        internal set
    var level by mutableFloatStateOf(0f)
        internal set
    var sampleSeq by mutableIntStateOf(0)
        internal set

    fun start(onGranted: () -> Unit = {}, onDenied: () -> Unit = {}) = startImpl(onGranted, onDenied)
    fun stop() = stopImpl()
}

@Composable
expect fun rememberMicrophoneMonitorState(): MicrophoneMonitorState
