package com.nl8526.opuix.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.unit.dp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.time.TimeMark
import kotlin.time.TimeSource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Press-anchored soft-feathered radial expanding ripple wave with concurrent overlap support,
 * smooth hold settle, minimum 100ms expansion before 190ms release decay, and a gentle
 * hover/focus flat wash.
 */
class OpuixTintIndication(
    private val overlayColor: Color,
) : IndicationNodeFactory {

    override fun create(interactionSource: InteractionSource): DelegatableNode =
        OpuixTintIndicationNode(interactionSource, overlayColor)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is OpuixTintIndication) return false
        return overlayColor == other.overlayColor
    }

    override fun hashCode(): Int = overlayColor.hashCode()

    private class ActiveRipple(
        val press: PressInteraction.Press,
        val origin: Offset,
        val startMark: TimeMark,
    ) {
        val radiusProgress = Animatable(0.15f)
        val alphaProgress = Animatable(0f)
        var alphaJob: Job? = null
        var releasing: Boolean = false
    }

    private class OpuixTintIndicationNode(
        private val interactionSource: InteractionSource,
        private val overlayColor: Color,
    ) : Modifier.Node(), DrawModifierNode {
        private val activeRipples = mutableListOf<ActiveRipple>()
        private val hoverFocusAlpha = Animatable(0f)
        private var hoverFocusJob: Job? = null

        override fun onAttach() {
            coroutineScope.launch {
                var hoverCount = 0
                var focusCount = 0
                var currentHoverTarget = 0f

                interactionSource.interactions.collect { interaction ->
                    when (interaction) {
                        is PressInteraction.Press -> {
                            val ripple = ActiveRipple(
                                press = interaction,
                                origin = interaction.pressPosition,
                                startMark = TimeSource.Monotonic.markNow(),
                            )
                            if (activeRipples.size >= 8) {
                                activeRipples.removeAt(0)
                            }
                            activeRipples.add(ripple)
                            invalidateDraw()

                            coroutineScope.launch {
                                ripple.radiusProgress.animateTo(
                                    targetValue = 1.05f,
                                    animationSpec = tween(
                                        durationMillis = 200,
                                        easing = OpuixMotion.EaseOut,
                                    ),
                                ) {
                                    invalidateDraw()
                                }
                                invalidateDraw()
                            }
                            ripple.alphaJob = coroutineScope.launch {
                                ripple.alphaProgress.animateTo(
                                    targetValue = 1f,
                                    animationSpec = tween(
                                        durationMillis = 65,
                                        easing = OpuixMotion.EaseOut,
                                    ),
                                ) {
                                    invalidateDraw()
                                }
                                invalidateDraw()
                            }
                        }

                        is PressInteraction.Release -> {
                            releaseRipple(interaction.press)
                        }

                        is PressInteraction.Cancel -> {
                            releaseRipple(interaction.press)
                        }

                        is HoverInteraction.Enter -> {
                            hoverCount++
                            currentHoverTarget = updateHoverFocus(hoverCount, focusCount, currentHoverTarget)
                        }

                        is HoverInteraction.Exit -> {
                            hoverCount = (hoverCount - 1).coerceAtLeast(0)
                            currentHoverTarget = updateHoverFocus(hoverCount, focusCount, currentHoverTarget)
                        }

                        is FocusInteraction.Focus -> {
                            focusCount++
                            currentHoverTarget = updateHoverFocus(hoverCount, focusCount, currentHoverTarget)
                        }

                        is FocusInteraction.Unfocus -> {
                            focusCount = (focusCount - 1).coerceAtLeast(0)
                            currentHoverTarget = updateHoverFocus(hoverCount, focusCount, currentHoverTarget)
                        }
                    }
                }
            }
        }

        override fun onDetach() {
            activeRipples.clear()
            hoverFocusJob?.cancel()
            hoverFocusJob = null
        }

        private fun releaseRipple(press: PressInteraction.Press) {
            val ripple = activeRipples.firstOrNull { it.press === press && !it.releasing }
                ?: activeRipples.lastOrNull { !it.releasing }
                ?: return
            ripple.releasing = true
            coroutineScope.launch {
                val elapsedMs = ripple.startMark.elapsedNow().inWholeMilliseconds
                val remainingMinMs = (100L - elapsedMs).coerceAtLeast(0L)
                if (remainingMinMs > 0L) {
                    delay(remainingMinMs)
                }
                ripple.alphaJob?.cancel()
                ripple.alphaProgress.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(
                        durationMillis = 190,
                        easing = OpuixMotion.EaseExit,
                    ),
                ) {
                    invalidateDraw()
                }
                activeRipples.remove(ripple)
                invalidateDraw()
            }
        }

        private fun updateHoverFocus(
            hoverCount: Int,
            focusCount: Int,
            previousTarget: Float,
        ): Float {
            val target = if (hoverCount > 0 || focusCount > 0) 0.55f else 0f
            if (target == previousTarget) return previousTarget
            val isAppearing = target > previousTarget
            hoverFocusJob?.cancel()
            hoverFocusJob = coroutineScope.launch {
                hoverFocusAlpha.animateTo(
                    targetValue = target,
                    animationSpec = tween(
                        durationMillis = if (isAppearing) 130 else 150,
                        easing = if (isAppearing) OpuixMotion.EaseOut else OpuixMotion.EaseExit,
                    ),
                ) {
                    invalidateDraw()
                }
                invalidateDraw()
            }
            invalidateDraw()
            return target
        }

        override fun ContentDrawScope.draw() {
            drawContent()

            var maxRippleAlpha = 0f
            for (i in activeRipples.indices) {
                val a = activeRipples[i].alphaProgress.value
                if (a > maxRippleAlpha) maxRippleAlpha = a
            }

            // Smooth hover/focus flat wash, gracefully attenuated while a press ripple is active
            val hoverFactor = hoverFocusAlpha.value * (1f - maxRippleAlpha).coerceIn(0f, 1f)
            if (hoverFactor > 0.001f) {
                drawRect(color = overlayColor.copy(alpha = overlayColor.alpha * hoverFactor))
            }

            // Concurrent press-anchored soft-feathered radial expanding ripple waves
            val edgePaddingPx = 20.dp.toPx()
            for (i in activeRipples.indices) {
                val ripple = activeRipples[i]
                val alphaFactor = ripple.alphaProgress.value
                if (alphaFactor <= 0.001f) continue

                val c = overlayColor.copy(alpha = overlayColor.alpha * alphaFactor)
                val rp = ripple.radiusProgress.value
                if (rp >= 1.049f) {
                    drawRect(color = c)
                    continue
                }

                val rawOrigin = ripple.origin
                val origin = if (rawOrigin.isSpecified) {
                    Offset(
                        x = rawOrigin.x.coerceIn(0f, size.width),
                        y = rawOrigin.y.coerceIn(0f, size.height),
                    )
                } else {
                    Offset(size.width * 0.5f, size.height * 0.5f)
                }

                val maxDx = max(origin.x, size.width - origin.x)
                val maxDy = max(origin.y, size.height - origin.y)
                val maxRadius = hypot(maxDx, maxDy) + edgePaddingPx
                val currentRadius = (maxRadius * rp).coerceAtLeast(1f)

                val edgeColor = if (rp >= 1.0f) {
                    val settleBlend = ((rp - 1.0f) / 0.05f).coerceIn(0f, 1f)
                    c.copy(alpha = c.alpha * settleBlend)
                } else {
                    Color.Transparent
                }

                drawRect(
                    brush = Brush.radialGradient(
                        0.0f to c,
                        0.78f to c,
                        1.0f to edgeColor,
                        center = origin,
                        radius = currentRadius,
                    ),
                )
            }
        }
    }
}
