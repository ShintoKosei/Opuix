package com.nl8526.opuix.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import com.nl8526.opuix.theme.OpuixMotion
import com.nl8526.opuix.theme.OpuixTheme
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

@Immutable
private data class SnowflakeSpec(
    val baseX: Float,
    val initialY: Float,
    val speedY: Float,
    val radiusDp: Float,
    val aspectY: Float,
    val tiltDeg: Float,
    val spinDegPerSec: Float,
    val colorMix: Float,
    val driftAmpDp: Float,
    val driftFreq: Float,
    val phase: Float,
    val alpha: Float,
)

private class FlakeImpulse(
    var offsetX: Float = 0f,
    var offsetY: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
)

private class SnowSimClock(
    var canvasW: Float = 0f,
    var canvasH: Float = 0f,
    var timeSec: Float = 0f,
    var fallTimeSec: Float = 0f,
    var windOffsetX: Float = 0f,
    var overlayOriginInRoot: Offset = Offset.Zero,
)

/**
 * Shared touch controller for interactive snowfall swirl.
 * Attach [Modifier.observeSnowfallTouch] to a **parent** container wrapping both content and
 * [OpuixSnowfallOverlay] so touches pass through to descendants without sibling interception.
 */
@Stable
class SnowfallState {
    internal var touchActive by mutableStateOf(false)
    internal var touchPos by mutableStateOf(Offset.Zero)
    internal var touchPosInRoot by mutableStateOf(Offset.Zero)
    internal var containerOriginInRoot by mutableStateOf(Offset.Zero)
    internal var touchVel by mutableStateOf(Offset.Zero)
}

@Composable
fun rememberSnowfallState(): SnowfallState = remember { SnowfallState() }

/**
 * Strictly passive `PointerEventPass.Initial` observer for parent containers.
 * Consumes ZERO events so 100% of clicks, scrolls, composer inputs, and drawer gestures pass
 * through untouched. NEVER place this on a sibling overlay `Box` above interactive content.
 */
fun Modifier.observeSnowfallTouch(state: SnowfallState): Modifier =
    this
        .onGloballyPositioned { coords ->
            state.containerOriginInRoot = coords.positionInRoot()
        }
        .pointerInput(state) {
            awaitPointerEventScope {
                var prevPos: Offset? = null
                var prevTime = 0L
                var smoothedVel = Offset.Zero
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val active = event.changes.firstOrNull { it.pressed }
                    if (active != null) {
                        val dt = ((active.uptimeMillis - prevTime).coerceAtLeast(6L)) / 1000f
                        smoothedVel = if (prevPos != null) {
                            val rawVx = ((active.position.x - prevPos.x) / dt).coerceIn(-3400f, 3400f)
                            val rawVy = ((active.position.y - prevPos.y) / dt).coerceIn(-3400f, 3400f)
                            Offset(
                                x = smoothedVel.x * 0.35f + rawVx * 0.65f,
                                y = smoothedVel.y * 0.35f + rawVy * 0.65f,
                            )
                        } else {
                            Offset.Zero
                        }
                        state.touchPos = active.position
                        state.touchPosInRoot = state.containerOriginInRoot + active.position
                        state.touchVel = smoothedVel
                        state.touchActive = true
                        prevPos = active.position
                        prevTime = active.uptimeMillis
                    } else {
                        state.touchActive = false
                        state.touchVel = Offset.Zero
                        smoothedVel = Offset.Zero
                        prevPos = null
                    }
                }
            }
        }

/**
 * Convenience host that places passive touch observation on the **parent** `Box` wrapping
 * [content] and draws the zero-pointer [OpuixSnowfallOverlay] cleanly above it.
 */
@Composable
fun OpuixSnowfallHost(
    visible: Boolean,
    modifier: Modifier = Modifier,
    flakeCount: Int = 32,
    state: SnowfallState = rememberSnowfallState(),
    tilt: Offset = Offset(0f, 1f),
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .then(if (visible) Modifier.observeSnowfallTouch(state) else Modifier),
    ) {
        content()
        OpuixSnowfallOverlay(
            visible = visible,
            flakeCount = flakeCount,
            state = state,
            tilt = tilt,
        )
    }
}

/**
 * Non-touch-blocking holiday snowfall overlay.
 *
 * Draws on a pure [Canvas] with **ZERO `pointerInput` modifiers**, so when placed as a sibling
 * overlay above interactive UI it NEVER intercepts or blocks touches. Pass a [SnowfallState]
 * driven by [Modifier.observeSnowfallTouch] on a parent container (or use [OpuixSnowfallHost])
 * to enable silky touch swirl physics.
 */
@Composable
fun OpuixSnowfallOverlay(
    visible: Boolean,
    modifier: Modifier = Modifier,
    flakeCount: Int = 32,
    state: SnowfallState? = null,
    tilt: Offset = Offset(0f, 1f),
) {
    val colors = OpuixTheme.colors
    val densityPx = LocalDensity.current.density
    val currentTilt by rememberUpdatedState(tilt)
    val overlayAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (visible) 600 else 800,
            easing = if (visible) OpuixMotion.EaseOut else OpuixMotion.EaseExit,
        ),
        label = "snowfallAlpha",
    )

    if (!visible && overlayAlpha <= 0.005f) return

    val flakes = remember(flakeCount) {
        val rng = Random(1225L)
        List(flakeCount.coerceIn(8, 160)) { i ->
            val depth = i.toFloat() / flakeCount.coerceAtLeast(1)
            SnowflakeSpec(
                baseX = rng.nextFloat(),
                initialY = rng.nextFloat(),
                speedY = 0.028f + depth * 0.068f + rng.nextFloat() * 0.020f,
                radiusDp = 1.1f + depth * 1.0f,
                aspectY = 0.68f + rng.nextFloat() * 0.24f,
                tiltDeg = rng.nextFloat() * 180f,
                spinDegPerSec = (rng.nextFloat() - 0.5f) * 28f,
                colorMix = rng.nextFloat(),
                driftAmpDp = 6f + depth * 11f,
                driftFreq = 0.32f + rng.nextFloat() * 0.50f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                alpha = 0.34f + depth * 0.44f,
            )
        }
    }
    val impulses = remember(flakeCount) { Array(flakes.size) { FlakeImpulse() } }
    val sim = remember { SnowSimClock() }
    var frameTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(state, densityPx) {
        var lastNanos = 0L
        var hasActiveImpulses = false
        while (true) {
            withFrameNanos { now ->
                val touchActive = state?.touchActive == true
                // Pace untouched ambient drift to ~60fps so 120-240Hz desktop browsers save idle GPU/Wasm time,
                // while keeping touch-swirl bursts completely uncapped.
                if (lastNanos != 0L && !touchActive && !hasActiveImpulses && (now - lastNanos) < 16_000_000L) {
                    return@withFrameNanos
                }
                if (lastNanos != 0L) {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    sim.timeSec += dt
                    sim.fallTimeSec += dt * currentTilt.y.coerceIn(0.35f, 1.15f)
                    sim.windOffsetX += currentTilt.x * 165f * densityPx * dt

                    val cw = sim.canvasW
                    val ch = sim.canvasH
                    val marginX = 12f * densityPx
                    val verticalMargin = 16f * densityPx
                    val wrapSpanX = (cw + marginX * 2f).coerceAtLeast(1f)
                    val spanY = (ch + verticalMargin * 2f).coerceAtLeast(1f)
                    if (cw > 0f) {
                        sim.windOffsetX %= wrapSpanX
                    }
                    val reachPx = 125f * densityPx
                    val maxBurstPx = 920f * densityPx
                    val velDamp = exp(-dt * 2.15f)

                    // Apply finger swipe/touch wake + radial swirl impulse when touching
                    if (state != null && touchActive && cw > 0f && ch > 0f) {
                        val tx = state.touchPosInRoot.x - sim.overlayOriginInRoot.x
                        val ty = state.touchPosInRoot.y - sim.overlayOriginInRoot.y
                        val tvx = state.touchVel.x
                        val tvy = state.touchVel.y
                        val swipeSpeed = hypot(tvx, tvy)

                        for (i in flakes.indices) {
                            val f = flakes[i]
                            val imp = impulses[i]

                            val sway = sin(sim.timeSec * f.driftFreq + f.phase) * f.driftAmpDp * densityPx
                            val shiftedX = (f.baseX * cw + sway + sim.windOffsetX + imp.offsetX + marginX) % wrapSpanX
                            val x = (if (shiftedX < 0f) shiftedX + wrapSpanX else shiftedX) - marginX
                            val rawY = ((f.initialY + sim.fallTimeSec * f.speedY) * spanY + imp.offsetY) % spanY
                            val wrappedY = if (rawY < 0f) rawY + spanY else rawY
                            val y = -verticalMargin + wrappedY

                            val dx = x - tx
                            val dy = y - ty
                            val dist = hypot(dx, dy)
                            if (dist < reachPx) {
                                val normDist = (dist / reachPx).coerceIn(0f, 1f)
                                val invDist = 1f - normDist
                                val strength = invDist * (0.35f + 0.65f * invDist)
                                val safeDist = dist.coerceAtLeast(1f)
                                val nx = dx / safeDist
                                val ny = dy / safeDist

                                // 1. Radial push away from fingertip
                                val pushAccel = (360f * densityPx + swipeSpeed * 0.45f) * strength * dt
                                imp.vx += nx * pushAccel
                                imp.vy += ny * pushAccel

                                // 2. Silky drag entrainment along swipe trajectory
                                val dragBlend = (dt * 15f * strength).coerceAtMost(0.68f)
                                imp.vx += (tvx * 0.78f - imp.vx) * dragBlend
                                imp.vy += (tvy * 0.62f - imp.vy) * dragBlend

                                // 3. Subtle perpendicular swirl curl around the wake
                                if (swipeSpeed > 40f * densityPx) {
                                    val crossSign = if (dx * tvy - dy * tvx >= 0f) 1f else -1f
                                    val curlAccel = (swipeSpeed * 0.30f) * strength * invDist * dt
                                    imp.vx += (-ny * crossSign) * curlAccel
                                    imp.vy += (nx * crossSign) * curlAccel
                                }

                                // 4. Radial speed clamp so burst motion remains graceful
                                val speed = hypot(imp.vx, imp.vy)
                                if (speed > maxBurstPx) {
                                    val scale = maxBurstPx / speed
                                    imp.vx *= scale
                                    imp.vy *= scale
                                }
                            }
                        }

                        // Gently decay finger velocity when pointer pauses without firing new move events
                        val velFade = exp(-dt * 10f)
                        state.touchVel = Offset(tvx * velFade, tvy * velFade)
                    }

                    // Integrate & smoothly decay burst velocities back to ambient snowfall
                    var activeImp = false
                    for (i in impulses.indices) {
                        val imp = impulses[i]
                        imp.offsetX += imp.vx * dt
                        imp.offsetY += imp.vy * dt
                        imp.vx *= velDamp
                        imp.vy *= velDamp
                        if (abs(imp.vx) > 1.5f || abs(imp.vy) > 1.5f) {
                            activeImp = true
                        }
                        if (cw > 0f) {
                            if (imp.offsetX > wrapSpanX) imp.offsetX -= wrapSpanX
                            else if (imp.offsetX < -wrapSpanX) imp.offsetX += wrapSpanX
                        }
                        if (ch > 0f) {
                            if (imp.offsetY > spanY) imp.offsetY -= spanY
                            else if (imp.offsetY < -spanY) imp.offsetY += spanY
                        }
                    }
                    hasActiveImpulses = activeImp
                    frameTick++
                }
                lastNanos = now
            }
        }
    }

    val flakeColorStart = if (colors.isDark) {
        Color(0xFFBBD6F4)
    } else {
        Color(0xFF9CBBE3)
    }
    val flakeColorEnd = if (colors.isDark) {
        Color(0xFFCFE2F8)
    } else {
        Color(0xFFB8CFE8)
    }
    val baseFlakeColors = remember(flakes, colors.isDark) {
        Array(flakes.size) { idx -> lerp(flakeColorStart, flakeColorEnd, flakes[idx].colorMix) }
    }

    // Pure Canvas with NO pointerInput modifier so touches always pass through cleanly
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged {
                sim.canvasW = it.width.toFloat()
                sim.canvasH = it.height.toFloat()
            }
            .onGloballyPositioned { coords ->
                sim.overlayOriginInRoot = coords.positionInRoot()
            },
    ) {
        @Suppress("UNUSED_EXPRESSION")
        frameTick
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val drawDensity = density
        val marginX = 12f * drawDensity
        val wrapSpanX = w + marginX * 2f
        val verticalMargin = 16f * drawDensity
        val spanY = h + verticalMargin * 2f
        val windTiltDeg = -currentTilt.x * 28f
        val curTime = sim.timeSec
        val curFallTime = sim.fallTimeSec
        val curWindX = sim.windOffsetX

        for (i in flakes.indices) {
            val f = flakes[i]
            val imp = impulses[i]
            val rawY = ((f.initialY + curFallTime * f.speedY) * spanY + imp.offsetY) % spanY
            val wrappedY = if (rawY < 0f) rawY + spanY else rawY
            val y = -verticalMargin + wrappedY
            val sway = sin(curTime * f.driftFreq + f.phase) * f.driftAmpDp * drawDensity
            val shiftedX = (f.baseX * w + sway + curWindX + imp.offsetX + marginX) % wrapSpanX
            val x = (if (shiftedX < 0f) shiftedX + wrapSpanX else shiftedX) - marginX
            val rx = f.radiusDp * drawDensity
            val ry = rx * f.aspectY
            val angle = f.tiltDeg + curTime * f.spinDegPerSec + windTiltDeg
            val flakeColor = baseFlakeColors[i].copy(alpha = f.alpha * overlayAlpha)
            rotate(degrees = angle, pivot = Offset(x, y)) {
                drawOval(
                    color = flakeColor,
                    topLeft = Offset(x - rx, y - ry),
                    size = Size(rx * 2f, ry * 2f),
                )
            }
        }
    }
}
