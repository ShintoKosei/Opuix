package com.nl8526.opuix.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.nl8526.opuix.theme.OpuixMotion
import com.nl8526.opuix.theme.OpuixTheme
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val QuotaTerracotta = Color(0xFFD97757)
private val QuotaAmber = Color(0xFFC98500)
private val QuotaRed = Color(0xFFD03B3B)
private val ThumbSurfaceLight = Color(0xFFFFFFFF)
private val ThumbSurfaceDark = Color(0xFFFDFCFB)
private val IndeterminateSweepEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

private val SliderDraggingProgressSpec = spring<Float>(
    dampingRatio = 0.9f,
    stiffness = 1755f,
    visibilityThreshold = 0.0001f,
)
private val SliderSettlingProgressSpec = spring<Float>(
    dampingRatio = 0.96f,
    stiffness = 322f,
    visibilityThreshold = 0.0001f,
)
private val SliderThumbScaleSpec = spring<Float>(
    dampingRatio = 0.6f,
    stiffness = 987f,
    visibilityThreshold = 0.0001f,
)

internal fun snapSliderFraction(fraction: Float, steps: Int): Float {
    val clamped = fraction.coerceIn(0f, 1f)
    if (steps <= 0) return clamped
    val intervals = steps + 1
    return (clamped * intervals).roundToInt().toFloat() / intervals.toFloat()
}

internal fun quotaTierColor(progress: Float): Color {
    val clamped = progress.coerceIn(0f, 1f)
    return when {
        clamped >= 0.85f -> QuotaRed
        clamped >= 0.65f -> QuotaAmber
        else -> QuotaTerracotta
    }
}

private fun valueToFraction(value: Float, valueRange: ClosedFloatingPointRange<Float>): Float {
    val span = valueRange.endInclusive - valueRange.start
    if (span <= 0f) return 0f
    return ((value - valueRange.start) / span).coerceIn(0f, 1f)
}

private fun fractionToValue(fraction: Float, valueRange: ClosedFloatingPointRange<Float>): Float {
    val span = valueRange.endInclusive - valueRange.start
    if (span <= 0f) return valueRange.start
    return valueRange.start + fraction.coerceIn(0f, 1f) * span
}

private fun DrawScope.drawEditorialSliderThumb(
    center: Offset,
    thumbRadius: Float,
    thumbScale: Float,
    haloProgress: Float,
    haloRadius: Float,
    fillColor: Color,
    thumbColor: Color,
    isDark: Boolean,
) {
    val scaledRadius = thumbRadius * thumbScale
    if (haloProgress > 0.005f) {
        drawCircle(
            color = fillColor.copy(alpha = 0.14f * haloProgress),
            radius = haloRadius,
            center = center,
        )
    }

    val shadowBlurPx = 2.dp.toPx()
    val shadowCenter = Offset(center.x, center.y + 0.9.dp.toPx())
    val shadowOuterRadius = (scaledRadius + shadowBlurPx).coerceAtLeast(1f)
    val shadowPeakAlpha = if (isDark) 0.34f else 0.18f
    drawCircle(
        brush = Brush.radialGradient(
            0.0f to Color.Black.copy(alpha = shadowPeakAlpha),
            0.68f to Color.Black.copy(alpha = shadowPeakAlpha * 0.52f),
            1.0f to Color.Transparent,
            center = shadowCenter,
            radius = shadowOuterRadius,
        ),
        radius = shadowOuterRadius,
        center = shadowCenter,
    )

    drawCircle(
        color = thumbColor,
        radius = scaledRadius,
        center = center,
    )

    val ringStroke = 1.5.dp.toPx()
    drawCircle(
        color = fillColor,
        radius = (scaledRadius - ringStroke * 0.5f).coerceAtLeast(1f),
        center = center,
        style = Stroke(width = ringStroke),
    )
}

/**
 * Editorial slim-track slider (`8.dp` rounded pill inside a `36.dp` touch target) styled with
 * Opuix design tokens (terracotta active fill, `0.75.dp` hairline track border, `3.dp` step dots,
 * `22.dp` accent-ringed thumb with press halo) paired with tactile spring physics (`1755f`/`322f`
 * dual-spring tracking, `987f` thumb pop, zero-jump relative grab offset, and boundary/step haptics).
 */
@Composable
fun OpuixSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    activeColor: Color = Color.Unspecified,
    trackHeight: Dp = 8.dp,
    trackColor: Color = Color.Unspecified,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val colors = OpuixTheme.colors
    val currentHaptic by rememberUpdatedState(LocalHapticFeedback.current)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnValueChangeFinished by rememberUpdatedState(onValueChangeFinished)
    val currentValueRange by rememberUpdatedState(valueRange)
    val currentSteps by rememberUpdatedState(steps)

    val targetFraction = snapSliderFraction(valueToFraction(value, valueRange), steps)
    val currentFractionState by rememberUpdatedState(targetFraction)
    var isPressed by remember { mutableStateOf(false) }
    var isDragging by remember { mutableStateOf(false) }
    val displayFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = if (isDragging) SliderDraggingProgressSpec else SliderSettlingProgressSpec,
        label = "OpuixSliderFraction",
    )
    val isInteracting = enabled && (isDragging || isPressed)
    val thumbScale by animateFloatAsState(
        targetValue = if (isInteracting) 1.10f else 1f,
        animationSpec = SliderThumbScaleSpec,
        label = "OpuixSliderThumbScale",
    )
    val haloProgress by animateFloatAsState(
        targetValue = if (isInteracting) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (isInteracting) 110 else 160,
            easing = if (isInteracting) OpuixMotion.EaseOut else OpuixMotion.EaseExit,
        ),
        label = "OpuixSliderHalo",
    )

    val resolvedActive = activeColor.takeOrElse { colors.accent }
    val resolvedTrack = trackColor.takeOrElse {
        if (colors.isDark) colors.surfaceControl else colors.surfaceSunken
    }
    val fillColor = if (enabled) resolvedActive else resolvedActive.copy(alpha = 0.38f)
    val baseThumbSurface = if (colors.isDark) ThumbSurfaceDark else ThumbSurfaceLight
    val thumbColor = if (enabled) baseThumbSurface else baseThumbSurface.copy(alpha = 0.72f)
    val dotActiveColor = Color.White.copy(alpha = if (enabled) 0.82f else 0.45f)
    val dotInactiveColor = colors.textTertiary.copy(alpha = if (enabled) 0.35f else 0.22f)
    val trackOutlineColor = colors.borderSubtle

    val touchTargetHeight = maxOf(36.dp, trackHeight + 16.dp)
    val thumbDiameter = 22.dp
    val haloDiameter = 32.dp

    val gestureModifier = if (enabled) {
        Modifier.pointerInput(enabled) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val pointerId = down.id
                val widthPx = size.width.toFloat()
                val thumbRadiusPx = (thumbDiameter * 0.5f).toPx()
                val minCenterX = thumbRadiusPx
                val maxCenterX = (widthPx - thumbRadiusPx).coerceAtLeast(minCenterX + 1f)
                val spanX = (maxCenterX - minCenterX).coerceAtLeast(1f)
                val touchSlop = viewConfiguration.touchSlop
                val lockSlop = touchSlop * 0.4f

                val initialThumbCx = minCenterX + currentFractionState * spanX
                val grabOffset = if (abs(down.position.x - initialThumbCx) <= thumbRadiusPx * 1.65f) {
                    down.position.x - initialThumbCx
                } else {
                    0f
                }

                fun xToSnappedFraction(x: Float): Float =
                    snapSliderFraction(((x - minCenterX) / spanX).coerceIn(0f, 1f), currentSteps)

                isPressed = true
                var dragLocked = false
                var cancelledByVerticalScroll = false
                var lastStep = if (currentSteps > 0) {
                    (currentFractionState * (currentSteps + 1)).roundToInt()
                } else {
                    -1
                }
                var boundaryHapticEdge = when {
                    currentFractionState <= 0.0005f -> 0
                    currentFractionState >= 0.9995f -> 1
                    else -> -1
                }

                fun fireHapticsForFraction(snapped: Float) {
                    if (currentSteps > 0) {
                        val stepIdx = (snapped * (currentSteps + 1)).roundToInt()
                        if (stepIdx != lastStep) {
                            lastStep = stepIdx
                            currentHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    } else {
                        val edge = when {
                            snapped <= 0.0005f -> 0
                            snapped >= 0.9995f -> 1
                            else -> -1
                        }
                        if (edge != -1 && edge != boundaryHapticEdge) {
                            currentHaptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        boundaryHapticEdge = edge
                    }
                }

                try {
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                        if (change.changedToUpIgnoreConsumed() || !change.pressed) {
                            if (!dragLocked && !cancelledByVerticalScroll) {
                                val tappedFraction = xToSnappedFraction(down.position.x)
                                fireHapticsForFraction(tappedFraction)
                                currentOnValueChange(fractionToValue(tappedFraction, currentValueRange))
                            }
                            if (!cancelledByVerticalScroll) {
                                currentOnValueChangeFinished?.invoke()
                            }
                            break
                        }
                        if (change.positionChanged()) {
                            val totalDx = change.position.x - down.position.x
                            val totalDy = change.position.y - down.position.y
                            if (!dragLocked) {
                                if (abs(totalDy) > touchSlop && abs(totalDy) > abs(totalDx) * 1.25f) {
                                    cancelledByVerticalScroll = true
                                    break
                                }
                                if (abs(totalDx) >= lockSlop && abs(totalDx) >= abs(totalDy)) {
                                    dragLocked = true
                                    isDragging = true
                                }
                            }
                            if (dragLocked) {
                                change.consume()
                                val snapped = xToSnappedFraction(change.position.x - grabOffset)
                                fireHapticsForFraction(snapped)
                                currentOnValueChange(fractionToValue(snapped, currentValueRange))
                            }
                        }
                    }
                } finally {
                    isDragging = false
                    isPressed = false
                }
            }
        }
    } else {
        Modifier
    }

    val semanticsModifier = Modifier.semantics(mergeDescendants = true) {
        if (!enabled) disabled()
        progressBarRangeInfo = ProgressBarRangeInfo(
            current = value.coerceIn(valueRange.start, valueRange.endInclusive),
            range = valueRange,
            steps = steps.coerceAtLeast(0),
        )
        if (enabled) {
            setProgress { target ->
                val snapped = snapSliderFraction(valueToFraction(target, valueRange), steps)
                val next = fractionToValue(snapped, valueRange)
                if (next != value) {
                    currentOnValueChange(next)
                    currentOnValueChangeFinished?.invoke()
                    true
                } else {
                    false
                }
            }
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(touchTargetHeight)
            .then(semanticsModifier)
            .then(gestureModifier),
    ) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val cy = size.height * 0.5f
        val trackH = trackHeight.toPx().coerceAtMost(size.height)
        val trackR = trackH * 0.5f
        val trackTop = cy - trackR
        val trackCorner = CornerRadius(trackR, trackR)
        val thumbRadiusPx = (thumbDiameter * 0.5f).toPx()
        val haloRadiusPx = (haloDiameter * 0.5f).toPx()
        val minCenterX = thumbRadiusPx
        val maxCenterX = (size.width - thumbRadiusPx).coerceAtLeast(minCenterX)
        val thumbCx = minCenterX + displayFraction * (maxCenterX - minCenterX)

        // Editorial slim inactive track pill + subtle 0.75.dp outline
        drawRoundRect(
            color = resolvedTrack,
            topLeft = Offset(0f, trackTop),
            size = Size(size.width, trackH),
            cornerRadius = trackCorner,
        )
        drawRoundRect(
            color = trackOutlineColor,
            topLeft = Offset(0f, trackTop),
            size = Size(size.width, trackH),
            cornerRadius = trackCorner,
            style = Stroke(width = 0.75.dp.toPx()),
        )

        // Active terracotta/token fill pill
        val activeWidth = thumbCx.coerceIn(minOf(trackH, size.width), size.width)
        drawRoundRect(
            color = fillColor,
            topLeft = Offset(0f, trackTop),
            size = Size(activeWidth, trackH),
            cornerRadius = trackCorner,
        )

        // Discrete step dots (3.dp diameter)
        if (steps > 0) {
            val intervals = steps + 1
            val dotRadius = 1.5.dp.toPx()
            val clearance = thumbRadiusPx + dotRadius + 1.dp.toPx()
            for (i in 0..intervals) {
                val frac = i.toFloat() / intervals.toFloat()
                val dotX = minCenterX + frac * (maxCenterX - minCenterX)
                if (abs(dotX - thumbCx) > clearance) {
                    drawCircle(
                        color = if (dotX < thumbCx) dotActiveColor else dotInactiveColor,
                        radius = dotRadius,
                        center = Offset(dotX, cy),
                    )
                }
            }
        }

        // Editorial circular thumb with soft shadow, active accent ring, 1.10x spring pop, and press halo
        drawEditorialSliderThumb(
            center = Offset(thumbCx, cy),
            thumbRadius = thumbRadiusPx,
            thumbScale = thumbScale,
            haloProgress = haloProgress,
            haloRadius = haloRadiusPx,
            fillColor = fillColor,
            thumbColor = thumbColor,
            isDark = colors.isDark,
        )
    }
}

/**
 * Editorial dual-thumb range slider (`8.dp` slim token track + dual `22.dp` accent-ringed thumbs
 * with press halo) paired with tactile spring physics (`1755f`/`322f` tracking, zero-jump grab,
 * seamless thumb crossover/role-swap, and boundary/step haptics).
 */
@Composable
fun OpuixRangeSlider(
    value: ClosedFloatingPointRange<Float>,
    onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    activeColor: Color = Color.Unspecified,
    trackHeight: Dp = 8.dp,
    trackColor: Color = Color.Unspecified,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val colors = OpuixTheme.colors
    val currentHaptic by rememberUpdatedState(LocalHapticFeedback.current)
    val currentValue by rememberUpdatedState(value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnValueChangeFinished by rememberUpdatedState(onValueChangeFinished)
    val currentValueRange by rememberUpdatedState(valueRange)
    val currentSteps by rememberUpdatedState(steps)

    val rawStartFrac = snapSliderFraction(valueToFraction(value.start, valueRange), steps)
    val rawEndFrac = snapSliderFraction(valueToFraction(value.endInclusive, valueRange), steps)
    val targetStartFrac = minOf(rawStartFrac, rawEndFrac)
    val targetEndFrac = maxOf(rawStartFrac, rawEndFrac)

    var isDragging by remember { mutableStateOf(false) }
    var activeThumbIndex by remember { mutableIntStateOf(-1) }
    val animSpec = if (isDragging) SliderDraggingProgressSpec else SliderSettlingProgressSpec
    val displayStartFrac by animateFloatAsState(
        targetValue = targetStartFrac,
        animationSpec = animSpec,
        label = "OpuixRangeStart",
    )
    val displayEndFrac by animateFloatAsState(
        targetValue = targetEndFrac,
        animationSpec = animSpec,
        label = "OpuixRangeEnd",
    )

    val startActive = enabled && activeThumbIndex == 0
    val endActive = enabled && activeThumbIndex == 1
    val startThumbScale by animateFloatAsState(
        targetValue = if (startActive) 1.10f else 1f,
        animationSpec = SliderThumbScaleSpec,
        label = "OpuixRangeStartScale",
    )
    val endThumbScale by animateFloatAsState(
        targetValue = if (endActive) 1.10f else 1f,
        animationSpec = SliderThumbScaleSpec,
        label = "OpuixRangeEndScale",
    )
    val startHaloProgress by animateFloatAsState(
        targetValue = if (startActive) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (startActive) 110 else 160,
            easing = if (startActive) OpuixMotion.EaseOut else OpuixMotion.EaseExit,
        ),
        label = "OpuixRangeStartHalo",
    )
    val endHaloProgress by animateFloatAsState(
        targetValue = if (endActive) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (endActive) 110 else 160,
            easing = if (endActive) OpuixMotion.EaseOut else OpuixMotion.EaseExit,
        ),
        label = "OpuixRangeEndHalo",
    )

    val resolvedActive = activeColor.takeOrElse { colors.accent }
    val resolvedTrack = trackColor.takeOrElse {
        if (colors.isDark) colors.surfaceControl else colors.surfaceSunken
    }
    val fillColor = if (enabled) resolvedActive else resolvedActive.copy(alpha = 0.38f)
    val baseThumbSurface = if (colors.isDark) ThumbSurfaceDark else ThumbSurfaceLight
    val thumbColor = if (enabled) baseThumbSurface else baseThumbSurface.copy(alpha = 0.72f)
    val dotActiveColor = Color.White.copy(alpha = if (enabled) 0.82f else 0.45f)
    val dotInactiveColor = colors.textTertiary.copy(alpha = if (enabled) 0.35f else 0.22f)
    val trackOutlineColor = colors.borderSubtle

    val touchTargetHeight = maxOf(36.dp, trackHeight + 16.dp)
    val thumbDiameter = 22.dp
    val haloDiameter = 32.dp

    val gestureModifier = if (enabled) {
        Modifier.pointerInput(enabled) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val pointerId = down.id
                val widthPx = size.width.toFloat()
                val thumbRadiusPx = (thumbDiameter * 0.5f).toPx()
                val minCenterX = thumbRadiusPx
                val maxCenterX = (widthPx - thumbRadiusPx).coerceAtLeast(minCenterX + 1f)
                val spanX = (maxCenterX - minCenterX).coerceAtLeast(1f)
                val touchSlop = viewConfiguration.touchSlop
                val lockSlop = touchSlop * 0.4f

                fun xToSnappedFraction(x: Float): Float =
                    snapSliderFraction(((x - minCenterX) / spanX).coerceIn(0f, 1f), currentSteps)

                val initialStartFrac = snapSliderFraction(
                    valueToFraction(currentValue.start, currentValueRange),
                    currentSteps,
                )
                val initialEndFrac = snapSliderFraction(
                    valueToFraction(currentValue.endInclusive, currentValueRange),
                    currentSteps,
                )
                val startCx = minCenterX + initialStartFrac * spanX
                val endCx = minCenterX + initialEndFrac * spanX
                val distStart = abs(down.position.x - startCx)
                val distEnd = abs(down.position.x - endCx)
                val overlapping = abs(distStart - distEnd) < 1f
                var activeThumbIsEnd = if (overlapping) {
                    down.position.x >= endCx
                } else {
                    distEnd < distStart
                }
                var thumbChosen = !overlapping
                var anchorFrac = if (activeThumbIsEnd) initialStartFrac else initialEndFrac
                val activeInitialCx = if (activeThumbIsEnd) endCx else startCx
                val grabOffset = if (abs(down.position.x - activeInitialCx) <= thumbRadiusPx * 1.65f) {
                    down.position.x - activeInitialCx
                } else {
                    0f
                }
                activeThumbIndex = if (activeThumbIsEnd) 1 else 0

                var dragLocked = false
                var cancelledByVerticalScroll = false
                var lastStep = -1
                var boundaryHapticEdge = -1

                fun emitCrossoverRange(fraction: Float) {
                    val crossedToEnd = fraction >= anchorFrac
                    activeThumbIsEnd = crossedToEnd
                    activeThumbIndex = if (crossedToEnd) 1 else 0
                    val lo = minOf(anchorFrac, fraction)
                    val hi = maxOf(anchorFrac, fraction)
                    currentOnValueChange(
                        fractionToValue(lo, currentValueRange)..fractionToValue(hi, currentValueRange),
                    )
                }

                fun fireHapticsForFraction(snapped: Float) {
                    if (currentSteps > 0) {
                        val stepIdx = (snapped * (currentSteps + 1)).roundToInt()
                        if (stepIdx != lastStep) {
                            lastStep = stepIdx
                            currentHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    } else {
                        val edge = when {
                            snapped <= 0.0005f -> 0
                            snapped >= 0.9995f -> 1
                            else -> -1
                        }
                        if (edge != -1 && edge != boundaryHapticEdge) {
                            currentHaptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        boundaryHapticEdge = edge
                    }
                }

                try {
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                        if (change.changedToUpIgnoreConsumed() || !change.pressed) {
                            if (!dragLocked && !cancelledByVerticalScroll) {
                                val tapped = xToSnappedFraction(down.position.x)
                                fireHapticsForFraction(tapped)
                                emitCrossoverRange(tapped)
                            }
                            if (!cancelledByVerticalScroll) {
                                currentOnValueChangeFinished?.invoke()
                            }
                            break
                        }
                        if (change.positionChanged()) {
                            val totalDx = change.position.x - down.position.x
                            val totalDy = change.position.y - down.position.y
                            if (!dragLocked) {
                                if (abs(totalDy) > touchSlop && abs(totalDy) > abs(totalDx) * 1.25f) {
                                    cancelledByVerticalScroll = true
                                    break
                                }
                                if (abs(totalDx) >= lockSlop && abs(totalDx) >= abs(totalDy)) {
                                    dragLocked = true
                                    isDragging = true
                                    if (!thumbChosen) {
                                        activeThumbIsEnd = totalDx >= 0f
                                        anchorFrac = if (activeThumbIsEnd) initialStartFrac else initialEndFrac
                                        thumbChosen = true
                                        activeThumbIndex = if (activeThumbIsEnd) 1 else 0
                                    }
                                }
                            }
                            if (dragLocked) {
                                change.consume()
                                val snapped = xToSnappedFraction(change.position.x - grabOffset)
                                fireHapticsForFraction(snapped)
                                emitCrossoverRange(snapped)
                            }
                        }
                    }
                } finally {
                    isDragging = false
                    activeThumbIndex = -1
                }
            }
        }
    } else {
        Modifier
    }

    val semanticsModifier = Modifier.semantics(mergeDescendants = true) {
        if (!enabled) disabled()
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(touchTargetHeight)
            .then(semanticsModifier)
            .then(gestureModifier),
    ) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val cy = size.height * 0.5f
        val trackH = trackHeight.toPx().coerceAtMost(size.height)
        val trackR = trackH * 0.5f
        val trackTop = cy - trackR
        val trackCorner = CornerRadius(trackR, trackR)
        val thumbRadiusPx = (thumbDiameter * 0.5f).toPx()
        val haloRadiusPx = (haloDiameter * 0.5f).toPx()
        val minCenterX = thumbRadiusPx
        val maxCenterX = (size.width - thumbRadiusPx).coerceAtLeast(minCenterX)
        val spanX = maxCenterX - minCenterX
        val startCx = minCenterX + displayStartFrac * spanX
        val endCx = minCenterX + displayEndFrac * spanX

        // Editorial slim track pill + subtle 0.75.dp outline
        drawRoundRect(
            color = resolvedTrack,
            topLeft = Offset(0f, trackTop),
            size = Size(size.width, trackH),
            cornerRadius = trackCorner,
        )
        drawRoundRect(
            color = trackOutlineColor,
            topLeft = Offset(0f, trackTop),
            size = Size(size.width, trackH),
            cornerRadius = trackCorner,
            style = Stroke(width = 0.75.dp.toPx()),
        )

        // Active terracotta/token span between thumbs
        val activeSpanWidth = (endCx - startCx).coerceAtLeast(0f)
        if (activeSpanWidth > 0.5f) {
            drawRoundRect(
                color = fillColor,
                topLeft = Offset(startCx, trackTop),
                size = Size(activeSpanWidth, trackH),
                cornerRadius = trackCorner,
            )
        }

        // Discrete step dots (3.dp diameter)
        if (steps > 0) {
            val intervals = steps + 1
            val dotRadius = 1.5.dp.toPx()
            val clearance = thumbRadiusPx + dotRadius + 1.dp.toPx()
            for (i in 0..intervals) {
                val frac = i.toFloat() / intervals.toFloat()
                val dotX = minCenterX + frac * spanX
                val clearOfStart = abs(dotX - startCx) > clearance
                val clearOfEnd = abs(dotX - endCx) > clearance
                if (clearOfStart && clearOfEnd) {
                    val insideRange = dotX in startCx..endCx
                    drawCircle(
                        color = if (insideRange) dotActiveColor else dotInactiveColor,
                        radius = dotRadius,
                        center = Offset(dotX, cy),
                    )
                }
            }
        }

        // Render non-active thumb first so actively dragged thumb stays on top when overlapping
        if (activeThumbIndex == 0) {
            drawEditorialSliderThumb(
                center = Offset(endCx, cy),
                thumbRadius = thumbRadiusPx,
                thumbScale = endThumbScale,
                haloProgress = endHaloProgress,
                haloRadius = haloRadiusPx,
                fillColor = fillColor,
                thumbColor = thumbColor,
                isDark = colors.isDark,
            )
            drawEditorialSliderThumb(
                center = Offset(startCx, cy),
                thumbRadius = thumbRadiusPx,
                thumbScale = startThumbScale,
                haloProgress = startHaloProgress,
                haloRadius = haloRadiusPx,
                fillColor = fillColor,
                thumbColor = thumbColor,
                isDark = colors.isDark,
            )
        } else {
            drawEditorialSliderThumb(
                center = Offset(startCx, cy),
                thumbRadius = thumbRadiusPx,
                thumbScale = startThumbScale,
                haloProgress = startHaloProgress,
                haloRadius = haloRadiusPx,
                fillColor = fillColor,
                thumbColor = thumbColor,
                isDark = colors.isDark,
            )
            drawEditorialSliderThumb(
                center = Offset(endCx, cy),
                thumbRadius = thumbRadiusPx,
                thumbScale = endThumbScale,
                haloProgress = endHaloProgress,
                haloRadius = haloRadiusPx,
                fillColor = fillColor,
                thumbColor = thumbColor,
                isDark = colors.isDark,
            )
        }
    }
}

/**
 * Editorial bottom-to-top vertical slider (`10.dp` slim token track + `22.dp` accent-ringed thumb
 * with press halo) paired with tactile spring physics (`1755f`/`322f` tracking, zero-jump grab,
 * `987f` thumb pop, and boundary/step haptics).
 */
@Composable
fun OpuixVerticalSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    steps: Int = 0,
    showPoints: Boolean = false,
    activeColor: Color = Color.Unspecified,
    trackWidth: Dp = 10.dp,
    trackHeight: Dp = 136.dp,
    trackColor: Color = Color.Unspecified,
) {
    val colors = OpuixTheme.colors
    val currentHaptic by rememberUpdatedState(LocalHapticFeedback.current)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentSteps by rememberUpdatedState(steps)

    val targetFraction = snapSliderFraction(value.coerceIn(0f, 1f), steps)
    val currentFractionState by rememberUpdatedState(targetFraction)
    var isPressed by remember { mutableStateOf(false) }
    var isDragging by remember { mutableStateOf(false) }
    val displayFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = if (isDragging) SliderDraggingProgressSpec else SliderSettlingProgressSpec,
        label = "OpuixVerticalSliderFraction",
    )
    val isInteracting = enabled && (isDragging || isPressed)
    val thumbScale by animateFloatAsState(
        targetValue = if (isInteracting) 1.10f else 1f,
        animationSpec = SliderThumbScaleSpec,
        label = "OpuixVerticalThumbScale",
    )
    val haloProgress by animateFloatAsState(
        targetValue = if (isInteracting) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (isInteracting) 110 else 160,
            easing = if (isInteracting) OpuixMotion.EaseOut else OpuixMotion.EaseExit,
        ),
        label = "OpuixVerticalHalo",
    )

    val resolvedActive = activeColor.takeOrElse { colors.accent }
    val resolvedTrack = trackColor.takeOrElse {
        if (colors.isDark) colors.surfaceControl else colors.surfaceSunken
    }
    val fillColor = if (enabled) resolvedActive else resolvedActive.copy(alpha = 0.38f)
    val baseThumbSurface = if (colors.isDark) ThumbSurfaceDark else ThumbSurfaceLight
    val thumbColor = if (enabled) baseThumbSurface else baseThumbSurface.copy(alpha = 0.72f)
    val dotActiveColor = Color.White.copy(alpha = if (enabled) 0.82f else 0.45f)
    val dotInactiveColor = colors.textTertiary.copy(alpha = if (enabled) 0.35f else 0.22f)
    val trackOutlineColor = colors.borderSubtle

    val touchTargetWidth = maxOf(40.dp, trackWidth + 16.dp)
    val thumbDiameter = 22.dp
    val haloDiameter = 32.dp

    val gestureModifier = if (enabled) {
        Modifier.pointerInput(enabled) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val pointerId = down.id
                val h = size.height.toFloat()
                val thumbRadiusPx = (thumbDiameter * 0.5f).toPx()
                val topCenterY = thumbRadiusPx
                val bottomCenterY = (h - thumbRadiusPx).coerceAtLeast(topCenterY + 1f)
                val spanY = (bottomCenterY - topCenterY).coerceAtLeast(1f)

                val initialThumbCy = bottomCenterY - currentFractionState * spanY
                val onThumb = abs(down.position.y - initialThumbCy) <= thumbRadiusPx * 1.65f
                val grabOffsetY = if (onThumb) down.position.y - initialThumbCy else 0f

                fun yToSnappedFraction(y: Float): Float {
                    val raw = ((bottomCenterY - y) / spanY).coerceIn(0f, 1f)
                    return snapSliderFraction(raw, currentSteps)
                }

                isPressed = true
                down.consume()
                var lastStep = if (currentSteps > 0) {
                    (currentFractionState * (currentSteps + 1)).roundToInt()
                } else {
                    -1
                }
                var boundaryHapticEdge = when {
                    currentFractionState <= 0.0005f -> 0
                    currentFractionState >= 0.9995f -> 1
                    else -> -1
                }

                fun fireHapticsForFraction(snapped: Float) {
                    if (currentSteps > 0) {
                        val stepIdx = (snapped * (currentSteps + 1)).roundToInt()
                        if (stepIdx != lastStep) {
                            lastStep = stepIdx
                            currentHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    } else {
                        val edge = when {
                            snapped <= 0.0005f -> 0
                            snapped >= 0.9995f -> 1
                            else -> -1
                        }
                        if (edge != -1 && edge != boundaryHapticEdge) {
                            currentHaptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        boundaryHapticEdge = edge
                    }
                }

                if (!onThumb) {
                    val initialSnapped = yToSnappedFraction(down.position.y)
                    fireHapticsForFraction(initialSnapped)
                    currentOnValueChange(initialSnapped)
                }

                try {
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                        if (change.changedToUpIgnoreConsumed() || !change.pressed) {
                            break
                        }
                        if (change.positionChanged()) {
                            if (!isDragging) {
                                isDragging = true
                            }
                            change.consume()
                            val snapped = yToSnappedFraction(change.position.y - grabOffsetY)
                            fireHapticsForFraction(snapped)
                            currentOnValueChange(snapped)
                        }
                    }
                } finally {
                    isDragging = false
                    isPressed = false
                }
            }
        }
    } else {
        Modifier
    }

    val semanticsModifier = Modifier.semantics(mergeDescendants = true) {
        if (!enabled) disabled()
        progressBarRangeInfo = ProgressBarRangeInfo(
            current = value.coerceIn(0f, 1f),
            range = 0f..1f,
            steps = steps.coerceAtLeast(0),
        )
        if (enabled) {
            setProgress { target ->
                val snapped = snapSliderFraction(target, steps)
                if (snapped != value) {
                    currentOnValueChange(snapped)
                    true
                } else {
                    false
                }
            }
        }
    }

    Canvas(
        modifier = modifier
            .width(touchTargetWidth)
            .height(trackHeight)
            .then(semanticsModifier)
            .then(gestureModifier),
    ) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val cx = size.width * 0.5f
        val h = size.height
        val trackW = trackWidth.toPx().coerceAtMost(size.width)
        val trackR = trackW * 0.5f
        val trackLeft = cx - trackR
        val trackCorner = CornerRadius(trackR, trackR)
        val thumbRadiusPx = (thumbDiameter * 0.5f).toPx()
        val haloRadiusPx = (haloDiameter * 0.5f).toPx()
        val topCenterY = thumbRadiusPx
        val bottomCenterY = (h - thumbRadiusPx).coerceAtLeast(topCenterY)
        val spanY = bottomCenterY - topCenterY
        val thumbCy = bottomCenterY - displayFraction * spanY

        // Editorial vertical slim track pill + subtle 0.75.dp outline
        drawRoundRect(
            color = resolvedTrack,
            topLeft = Offset(trackLeft, 0f),
            size = Size(trackW, h),
            cornerRadius = trackCorner,
        )
        drawRoundRect(
            color = trackOutlineColor,
            topLeft = Offset(trackLeft, 0f),
            size = Size(trackW, h),
            cornerRadius = trackCorner,
            style = Stroke(width = 0.75.dp.toPx()),
        )

        // Bottom-to-top active terracotta/token fill pill
        val activeHeight = (h - thumbCy).coerceIn(minOf(trackW, h), h)
        drawRoundRect(
            color = fillColor,
            topLeft = Offset(trackLeft, h - activeHeight),
            size = Size(trackW, activeHeight),
            cornerRadius = trackCorner,
        )

        // Optional step / guide dots (3.dp diameter)
        if (showPoints) {
            val intervals = if (steps > 0) steps + 1 else 4
            val dotRadius = 1.5.dp.toPx()
            val clearance = thumbRadiusPx + dotRadius + 1.dp.toPx()
            for (i in 0..intervals) {
                val frac = i.toFloat() / intervals.toFloat()
                val dotY = bottomCenterY - frac * spanY
                if (abs(dotY - thumbCy) > clearance) {
                    val insideActive = dotY > thumbCy
                    drawCircle(
                        color = if (insideActive) dotActiveColor else dotInactiveColor,
                        radius = dotRadius,
                        center = Offset(cx, dotY),
                    )
                }
            }
        }

        // Editorial circular thumb with soft shadow, active accent ring, 1.10x spring pop, and press halo
        drawEditorialSliderThumb(
            center = Offset(cx, thumbCy),
            thumbRadius = thumbRadiusPx,
            thumbScale = thumbScale,
            haloProgress = haloProgress,
            haloRadius = haloRadiusPx,
            fillColor = fillColor,
            thumbColor = thumbColor,
            isDark = colors.isDark,
        )
    }
}

/**
 * Rounded horizontal linear progress indicator defaulting to warm terracotta [OpuixTheme.colors.accent].
 * Pass `progress = null` for a smooth indeterminate sliding pill bar, or `0f..1f` for determinate
 * progress (tiny `0.005f..0.03f` values render cleanly as a circular dot of diameter [height]).
 */
@Composable
fun OpuixLinearProgress(
    progress: Float? = null,
    modifier: Modifier = Modifier,
    height: Dp = 7.dp,
    color: Color = Color.Unspecified,
    trackColor: Color = Color.Unspecified,
    animate: Boolean = true,
) {
    val colors = OpuixTheme.colors
    val resolvedColor = color.takeOrElse { colors.accent }
    val resolvedTrack = trackColor.takeOrElse {
        if (colors.isDark) colors.surfaceControl else colors.surfaceSunken
    }

    if (progress == null) {
        val transition = rememberInfiniteTransition(label = "OpuixLinearIndeterminate")
        val sweepProgress by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1350, easing = IndeterminateSweepEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "sweepProgress",
        )
        Canvas(
            modifier = modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(50))
                .semantics { progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate },
        ) {
            if (size.width <= 0f || size.height <= 0f) return@Canvas
            val h = size.height
            val r = h * 0.5f
            val corner = CornerRadius(r, r)
            drawRoundRect(
                color = resolvedTrack,
                topLeft = Offset.Zero,
                size = size,
                cornerRadius = corner,
            )
            // Single-phase smooth sliding pill with gentle mid-track expansion (zero drift)
            val baseSpan = (size.width * 0.28f).coerceAtLeast(h * 2f)
            val extraSpan = (sin(sweepProgress * PI).toFloat() * size.width * 0.16f).coerceAtLeast(0f)
            val pillSpan = baseSpan + extraSpan
            val travel = size.width + baseSpan
            val rawLeft = sweepProgress * travel - baseSpan
            val startX = rawLeft.coerceIn(0f, size.width)
            val endX = (rawLeft + pillSpan).coerceIn(startX, size.width)
            val barWidth = endX - startX
            if (barWidth > 0.5f) {
                drawRoundRect(
                    color = resolvedColor,
                    topLeft = Offset(startX, 0f),
                    size = Size(barWidth, h),
                    cornerRadius = corner,
                )
            }
        }
    } else {
        val clamped = progress.coerceIn(0f, 1f)
        val displayed = if (animate) {
            animateFloatAsState(
                targetValue = clamped,
                animationSpec = OpuixMotion.springDefaultSpatial(OpuixMotion.FineVisibilityThreshold),
                label = "OpuixLinearProgress",
            ).value
        } else {
            clamped
        }
        Canvas(
            modifier = modifier
                .fillMaxWidth()
                .height(height)
                .semantics { progressBarRangeInfo = ProgressBarRangeInfo(clamped, 0f..1f) },
        ) {
            if (size.width <= 0f || size.height <= 0f) return@Canvas
            val h = size.height
            val r = h * 0.5f
            val corner = CornerRadius(r, r)
            drawRoundRect(
                color = resolvedTrack,
                topLeft = Offset.Zero,
                size = size,
                cornerRadius = corner,
            )
            when {
                displayed < 0.005f -> Unit
                displayed <= 0.03f -> {
                    drawCircle(
                        color = resolvedColor,
                        radius = r,
                        center = Offset(r, r),
                    )
                }
                else -> {
                    val fillWidth = (size.width * displayed).coerceIn(minOf(h, size.width), size.width)
                    drawRoundRect(
                        color = resolvedColor,
                        topLeft = Offset.Zero,
                        size = Size(fillWidth, h),
                        cornerRadius = corner,
                    )
                }
            }
        }
    }
}

/**
 * Bottom-to-top rounded vertical fill progress bar defaulting to warm terracotta [OpuixTheme.colors.accent].
 */
@Composable
fun OpuixVerticalProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    width: Dp = 10.dp,
    height: Dp = 112.dp,
    color: Color = Color.Unspecified,
    trackColor: Color = Color.Unspecified,
    animate: Boolean = true,
) {
    val colors = OpuixTheme.colors
    val resolvedColor = color.takeOrElse { colors.accent }
    val resolvedTrack = trackColor.takeOrElse {
        if (colors.isDark) colors.surfaceControl else colors.surfaceSunken
    }
    val clamped = progress.coerceIn(0f, 1f)
    val displayed = if (animate) {
        animateFloatAsState(
            targetValue = clamped,
            animationSpec = OpuixMotion.springDefaultSpatial(OpuixMotion.FineVisibilityThreshold),
            label = "OpuixVerticalProgress",
        ).value
    } else {
        clamped
    }

    Canvas(
        modifier = modifier
            .width(width)
            .height(height)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(clamped, 0f..1f) },
    ) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val w = size.width
        val h = size.height
        val r = w * 0.5f
        val corner = CornerRadius(r, r)
        drawRoundRect(
            color = resolvedTrack,
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = corner,
        )
        if (displayed >= 0.005f) {
            val fillHeight = (h * displayed).coerceIn(minOf(w, h), h)
            drawRoundRect(
                color = resolvedColor,
                topLeft = Offset(0f, h - fillHeight),
                size = Size(w, fillHeight),
                cornerRadius = corner,
            )
        }
    }
}

/**
 * Circular progress indicator with rounded stroke caps defaulting to warm terracotta [OpuixTheme.colors.accent].
 * Pass `progress = null` for a smooth indeterminate rotating/sweeping arc, or `0f..1f` for a
 * determinate clockwise arc starting at `-90°` over a subtle warm track.
 */
@Composable
fun OpuixCircularProgress(
    progress: Float? = null,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    strokeWidth: Dp = 2.8.dp,
    color: Color = Color.Unspecified,
    trackColor: Color = Color.Unspecified,
) {
    val colors = OpuixTheme.colors
    val resolvedColor = color.takeOrElse { colors.accent }
    val resolvedTrack = trackColor.takeOrElse {
        if (colors.isDark) colors.surfaceControl else colors.surfaceSunken
    }

    if (progress == null) {
        val transition = rememberInfiniteTransition(label = "OpuixCircularIndeterminate")
        val spin by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "spin",
        )
        val cycle by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1332, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "cycle",
        )
        Canvas(
            modifier = modifier
                .size(size)
                .semantics { progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate },
        ) {
            val strokePx = strokeWidth.toPx()
            val diameter = (minOf(this.size.width, this.size.height) - strokePx).coerceAtLeast(0f)
            val topLeft = Offset(
                (this.size.width - diameter) * 0.5f,
                (this.size.height - diameter) * 0.5f,
            )
            val arcSize = Size(diameter, diameter)
            if (diameter > 0f) {
                // C1-continuous mod-360° head-tail chase (zero seam snap at cycle 0.5 or 1.0 -> 0.0)
                val tail: Float
                val sweepAngle: Float
                if (cycle < 0.5f) {
                    val t = cycle * 2f
                    val e = FastOutSlowInEasing.transform(t)
                    tail = 90f * t
                    sweepAngle = 28f + 190f * e
                } else {
                    val t = (cycle - 0.5f) * 2f
                    val e = FastOutSlowInEasing.transform(t)
                    tail = 90f + 80f * t + 190f * e
                    sweepAngle = 28f + 190f * (1f - e)
                }
                val startAngle = ((spin + tail) % 360f) - 90f
                drawArc(
                    color = resolvedTrack,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx),
                )
                drawArc(
                    color = resolvedColor,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }
        }
    } else {
        val clamped = progress.coerceIn(0f, 1f)
        val displayed by animateFloatAsState(
            targetValue = clamped,
            animationSpec = OpuixMotion.springDefaultSpatial(OpuixMotion.FineVisibilityThreshold),
            label = "OpuixCircularProgress",
        )
        Canvas(
            modifier = modifier
                .size(size)
                .semantics { progressBarRangeInfo = ProgressBarRangeInfo(clamped, 0f..1f) },
        ) {
            val strokePx = strokeWidth.toPx()
            val diameter = (minOf(this.size.width, this.size.height) - strokePx).coerceAtLeast(0f)
            val topLeft = Offset(
                (this.size.width - diameter) * 0.5f,
                (this.size.height - diameter) * 0.5f,
            )
            val arcSize = Size(diameter, diameter)
            if (diameter > 0f) {
                drawArc(
                    color = resolvedTrack,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx),
                )
                if (displayed > 0.002f) {
                    drawArc(
                        color = resolvedColor,
                        startAngle = -90f,
                        sweepAngle = 360f * displayed,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                    )
                }
            }
        }
    }
}

/**
 * Quota progress indicator that smoothly animates bar and percentage color across usage tiers
 * (`< 65%` terracotta -> `65%..85%` amber -> `>= 85%` red) using Opuix theme status tokens,
 * with a right-aligned tabular percentage readout and an `8.dp` rounded bar.
 */
@Composable
fun OpuixQuotaProgressBar(
    progress: Float,
    label: String,
    modifier: Modifier = Modifier,
) {
    val colors = OpuixTheme.colors
    val typography = OpuixTheme.typography
    val clamped = progress.coerceIn(0f, 1f)
    val targetTierColor = when {
        clamped >= 0.85f -> colors.error
        clamped >= 0.65f -> colors.warning
        else -> colors.accent
    }
    val tierColor by animateColorAsState(
        targetValue = targetTierColor,
        animationSpec = tween(durationMillis = OpuixMotion.DurationEnter, easing = OpuixMotion.EaseOut),
        label = "OpuixQuotaColor",
    )
    val percentText = "${(clamped * 100f).roundToInt()}%"

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = typography.bodySmallEmphasized,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = percentText,
                style = typography.numeric.copy(fontSize = typography.bodySmall.fontSize),
                color = tierColor,
                tabularNums = true,
            )
        }
        Spacer(Modifier.height(8.dp))
        OpuixLinearProgress(
            progress = clamped,
            modifier = Modifier.fillMaxWidth(),
            height = 8.dp,
            color = tierColor,
            animate = true,
        )
    }
}

/**
 * Pure-Foundation pull-to-refresh container powered by [NestedScrollConnection].
 * Tracks downward overscroll (`0.48f` damping, `64.dp` trigger threshold) at scroll top, dropping
 * an elevated `38.dp` circular spinner pill from `-42.dp` to `+14.dp` (`zIndex = 2f`) with
 * warm terracotta [OpuixTheme.colors.accent] active spinner & release-ready arc.
 */
@Composable
fun OpuixPullToRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = OpuixTheme.colors
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val currentIsRefreshing by rememberUpdatedState(isRefreshing)
    val currentOnRefresh by rememberUpdatedState(onRefresh)

    val damping = 0.48f
    val thresholdPx = with(density) { 64.dp.toPx() }
    val maxPullPx = with(density) { 108.dp.toPx() }
    val hiddenTopPx = with(density) { (-42).dp.toPx() }
    val restingTopPx = with(density) { 14.dp.toPx() }
    val overPullTravelPx = with(density) { 18.dp.toPx() }

    val animatedPullPx = remember { Animatable(if (isRefreshing) thresholdPx else 0f) }
    var dragPullPx by remember { mutableFloatStateOf(0f) }
    var isPulling by remember { mutableStateOf(false) }

    LaunchedEffect(isRefreshing, thresholdPx) {
        if (!isPulling) {
            animatedPullPx.animateTo(
                targetValue = if (isRefreshing) thresholdPx else 0f,
                animationSpec = OpuixMotion.springDefaultSpatial(OpuixMotion.FineVisibilityThreshold),
            )
        }
    }

    val nestedScrollConnection = remember(thresholdPx, maxPullPx, haptic) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput || currentIsRefreshing) {
                    return Offset.Zero
                }
                if (available.y < 0f && isPulling && dragPullPx > 0f) {
                    val consumedY = maxOf(available.y, -dragPullPx / damping)
                    dragPullPx = (dragPullPx + consumedY * damping).coerceAtLeast(0f)
                    if (dragPullPx <= 0.5f) {
                        dragPullPx = 0f
                        isPulling = false
                        scope.launch { animatedPullPx.snapTo(0f) }
                    }
                    return Offset(0f, consumedY)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (source != NestedScrollSource.UserInput || currentIsRefreshing) {
                    return Offset.Zero
                }
                if (available.y > 0f) {
                    if (!isPulling) {
                        isPulling = true
                        dragPullPx = animatedPullPx.value
                        scope.launch { animatedPullPx.stop() }
                    }
                    val previous = dragPullPx
                    val next = (previous + available.y * damping).coerceIn(0f, maxPullPx)
                    if (previous < thresholdPx && next >= thresholdPx) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    dragPullPx = next
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (!isPulling) return Velocity.Zero
                val releasedPull = dragPullPx
                animatedPullPx.snapTo(releasedPull)
                isPulling = false
                dragPullPx = 0f
                if (!currentIsRefreshing && releasedPull >= thresholdPx) {
                    currentOnRefresh()
                    scope.launch {
                        animatedPullPx.animateTo(
                            targetValue = thresholdPx,
                            animationSpec = OpuixMotion.springDefaultSpatial(OpuixMotion.FineVisibilityThreshold),
                        )
                        delay(16L)
                        if (!currentIsRefreshing && !isPulling) {
                            animatedPullPx.animateTo(
                                targetValue = 0f,
                                animationSpec = OpuixMotion.springDefaultSpatial(OpuixMotion.FineVisibilityThreshold),
                            )
                        }
                    }
                } else {
                    scope.launch {
                        animatedPullPx.animateTo(
                            targetValue = if (currentIsRefreshing) thresholdPx else 0f,
                            animationSpec = OpuixMotion.springDefaultSpatial(OpuixMotion.FineVisibilityThreshold),
                        )
                    }
                }
                return Velocity(0f, available.y)
            }
        }
    }

    val effectivePullPx = if (isPulling) dragPullPx else animatedPullPx.value
    val pullProgress = (effectivePullPx / thresholdPx).coerceIn(0f, 1.5f)
    val indicatorOffsetYPx = if (pullProgress <= 1f) {
        hiddenTopPx + (restingTopPx - hiddenTopPx) * pullProgress
    } else {
        restingTopPx + (pullProgress - 1f) * overPullTravelPx
    }
    val indicatorVisible = isRefreshing || effectivePullPx > 0.5f
    val pillBg = if (colors.isDark) Color(0xFF303030) else Color(0xFFFFFFFF)

    Box(
        modifier = modifier
            .clipToBounds()
            .nestedScroll(nestedScrollConnection),
    ) {
        content()

        if (indicatorVisible) {
            val pillAlpha = if (isRefreshing) 1f else (pullProgress * 2.2f).coerceIn(0f, 1f)
            val pillScale = if (isRefreshing) 1f else (0.78f + 0.22f * pullProgress.coerceAtMost(1f))
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(2f)
                    .offset { IntOffset(0, indicatorOffsetYPx.roundToInt()) }
                    .graphicsLayer {
                        alpha = pillAlpha
                        scaleX = pillScale
                        scaleY = pillScale
                    }
                    .size(38.dp)
                    .shadow(
                        elevation = 6.dp,
                        shape = CircleShape,
                        ambientColor = colors.shadow,
                        spotColor = colors.shadow,
                    )
                    .clip(CircleShape)
                    .background(pillBg, CircleShape)
                    .border(OpuixTheme.spacing.hairline, colors.borderSubtle, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (isRefreshing) {
                    OpuixCircularProgress(
                        progress = null,
                        size = 20.dp,
                        strokeWidth = 2.4.dp,
                        color = colors.accent,
                    )
                } else {
                    val arcColor = if (pullProgress >= 1f) colors.accent else colors.textSecondary
                    val trackTint = if (colors.isDark) colors.surfaceControl else colors.surfaceSunken
                    Canvas(modifier = Modifier.size(20.dp)) {
                        val strokePx = 2.4.dp.toPx()
                        val diameter = (minOf(size.width, size.height) - strokePx).coerceAtLeast(0f)
                        val topLeft = Offset(
                            (size.width - diameter) * 0.5f,
                            (size.height - diameter) * 0.5f,
                        )
                        val arcSize = Size(diameter, diameter)
                        if (diameter > 0f) {
                            drawArc(
                                color = trackTint,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokePx),
                            )
                            val clampedPull = pullProgress.coerceIn(0f, 1f)
                            drawArc(
                                color = arcColor,
                                startAngle = -90f + pullProgress * 220f,
                                sweepAngle = 36f + clampedPull * 244f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round),
                            )
                        }
                    }
                }
            }
        }
    }
}
