package com.nl8526.opuix.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt

private const val MaxConcurrentRevealWaves = 4
internal const val DefaultCircularRevealDurationMillis = 370
internal val RevealWaveEasing = CubicBezierEasing(0.38f, 0.32f, 0.64f, 0.96f)

private class RevealWave(
    val id: Long,
    val outgoingBitmap: ImageBitmap,
    val targetDark: Boolean,
    val origin: Offset,
    val progress: Animatable<Float, AnimationVector1D> = Animatable(0f),
    val path: Path = Path(),
    var statusBarNotified: Boolean = false,
)

private fun DrawScope.drawRevealWaveAt(
    waves: List<RevealWave>,
    idx: Int,
    w: Float,
    h: Float,
    dstSize: IntSize,
) {
    val wave = waves[idx]
    val p = wave.progress.value
    if (p >= 1f) return
    if (p <= 0.001f) {
        drawImage(
            image = wave.outgoingBitmap,
            dstSize = dstSize,
        )
        if (idx > 0) {
            drawRevealWaveAt(waves, idx - 1, w, h, dstSize)
        }
        return
    }
    val ox = wave.origin.x.coerceIn(0f, w)
    val oy = wave.origin.y.coerceIn(0f, h)
    val maxRadius = max(
        max(hypot(ox, oy), hypot(w - ox, oy)),
        max(hypot(ox, h - oy), hypot(w - ox, h - oy)),
    )
    val radius = (maxRadius * p).coerceAtLeast(1f)
    wave.path.reset()
    wave.path.addOval(
        Rect(
            left = ox - radius,
            top = oy - radius,
            right = ox + radius,
            bottom = oy + radius,
        ),
    )
    clipPath(path = wave.path, clipOp = ClipOp.Difference) {
        drawImage(
            image = wave.outgoingBitmap,
            dstSize = dstSize,
        )
        if (idx > 0) {
            drawRevealWaveAt(waves, idx - 1, w, h, dstSize)
        }
    }
}

/**
 * Cross-platform, 1-frame pre-warmed, multi-ring interruptible circular reveal host for
 * Light <-> Dark theme transitions.
 *
 * Keeps `content` in a SINGLE composition slot so scroll positions, text input, and back stack
 * state are 100% preserved across theme switches:
 * - Captures the outgoing theme frame via [rememberGraphicsLayer] + `toImageBitmap()`.
 * - Appends a new [RevealWave] at `progress = 0f` (holding the outgoing snapshot cleanly for
 *   one pre-warm frame while the new theme finishes recomposing underneath) and launches an
 *   independent coroutine so rapid toggles stack smoothly up to 4 concentric rings.
 * - Fires [onStatusBarWaveCrossed] as each expanding ring approaches the top edge (`0.85 * origin.y`)
 *   so system status-bar icons flip in sync with the visual wavefront.
 *
 * Gracefully falls back to an instant swap if snapshot capture fails on any headless/legacy backend.
 */
@Composable
fun OpuixCircularRevealHost(
    isDark: Boolean,
    revealOrigin: Offset? = null,
    modifier: Modifier = Modifier,
    durationMillis: Int = DefaultCircularRevealDurationMillis,
    onRevealFinished: () -> Unit = {},
    onStatusBarWaveCrossed: ((Boolean) -> Unit)? = null,
    content: @Composable (isDark: Boolean) -> Unit,
) {
    val contentLayer = rememberGraphicsLayer()
    val scope = rememberCoroutineScope()
    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    var displayedDark by remember { mutableStateOf(isDark) }
    var capturingCount by remember { mutableIntStateOf(0) }
    val activeWaves = remember { mutableStateListOf<RevealWave>() }
    var nextWaveId by remember { mutableLongStateOf(0L) }
    val currentDurationMillis by rememberUpdatedState(durationMillis)
    val currentOnRevealFinished by rememberUpdatedState(onRevealFinished)
    val currentOnStatusBarWaveCrossed by rememberUpdatedState(onStatusBarWaveCrossed)

    LaunchedEffect(isDark) {
        if (isDark == displayedDark) return@LaunchedEffect
        val w = containerSize.width
        val h = containerSize.height
        if (w <= 0 || h <= 0) {
            displayedDark = isDark
            currentOnStatusBarWaveCrossed?.invoke(isDark)
            currentOnRevealFinished()
            return@LaunchedEffect
        }

        val captured = try {
            capturingCount++
            withFrameNanos { }
            contentLayer.toImageBitmap()
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Throwable) {
            null
        } finally {
            capturingCount = (capturingCount - 1).coerceAtLeast(0)
        }

        if (captured == null) {
            activeWaves.clear()
            displayedDark = isDark
            currentOnStatusBarWaveCrossed?.invoke(isDark)
            currentOnRevealFinished()
            return@LaunchedEffect
        }

        val origin = revealOrigin ?: Offset(w / 2f, h / 2f)
        val wave = RevealWave(
            id = ++nextWaveId,
            outgoingBitmap = captured,
            targetDark = isDark,
            origin = origin,
        )
        activeWaves.add(wave)
        while (activeWaves.size > MaxConcurrentRevealWaves) {
            val dropped = activeWaves.removeAt(0)
            dropped.statusBarNotified = true
        }
        displayedDark = isDark

        val waveWidth = w.toFloat()
        val waveHeight = h.toFloat()
        scope.launch {
            try {
                // Allow full-tree recomposition & first draw of the new theme before expanding
                withFrameNanos { }
                val ox = wave.origin.x.coerceIn(0f, waveWidth)
                val oy = wave.origin.y.coerceIn(0f, waveHeight)
                val maxRadius = max(
                    max(hypot(ox, oy), hypot(waveWidth - ox, oy)),
                    max(hypot(ox, waveHeight - oy), hypot(waveWidth - ox, waveHeight - oy)),
                )
                val statusBarThreshold = oy * 0.85f
                wave.progress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = currentDurationMillis,
                        easing = RevealWaveEasing,
                    ),
                ) {
                    val currentRadius = maxRadius * value
                    if (!wave.statusBarNotified && currentRadius >= statusBarThreshold) {
                        wave.statusBarNotified = true
                        currentOnStatusBarWaveCrossed?.invoke(wave.targetDark)
                    }
                }
            } finally {
                if (!wave.statusBarNotified) {
                    wave.statusBarNotified = true
                    currentOnStatusBarWaveCrossed?.invoke(wave.targetDark)
                }
                activeWaves.remove(wave)
                if (activeWaves.isEmpty()) {
                    currentOnRevealFinished()
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { containerSize = it }
            .drawWithContent {
                if (capturingCount > 0) {
                    contentLayer.record {
                        this@drawWithContent.drawContent()
                    }
                    drawLayer(contentLayer)
                } else {
                    drawContent()
                }

                if (activeWaves.isNotEmpty()) {
                    val w = size.width
                    val h = size.height
                    val dstSize = IntSize(
                        w.roundToInt().coerceAtLeast(1),
                        h.roundToInt().coerceAtLeast(1),
                    )
                    drawRevealWaveAt(
                        waves = activeWaves,
                        idx = activeWaves.lastIndex,
                        w = w,
                        h = h,
                        dstSize = dstSize,
                    )
                }
            },
    ) {
        content(displayedDark)
    }
}
