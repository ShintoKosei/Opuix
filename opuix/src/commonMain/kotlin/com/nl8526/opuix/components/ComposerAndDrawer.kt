package com.nl8526.opuix.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import com.nl8526.opuix.icons.OpuixIcons
import com.nl8526.opuix.platform.OpuixPredictiveBackHandler
import com.nl8526.opuix.theme.OpuixFontWeights
import com.nl8526.opuix.theme.OpuixMotion
import com.nl8526.opuix.theme.OpuixTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private enum class ComposerPrimaryMode { Voice, Send, Stop }

private class SnowPuffParticle(
    var x: Float = 0f,
    var y: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var life: Float = 0f,
    var radius: Float = 2f,
)

/**
 * Floating capsule composer bar (`54dp+` pill):
 * - Compact 1-row capsule when unfocused & empty (`+`, `Ask Opuix`, `Mic`, `VoiceWaveform`).
 * - Smoothly morphs via a SINGLE persistent custom [Layout] into a 2-row active composer when
 *   focused, non-empty, generating, or [isFocusedExpanded] is `true`, keeping `BasicTextField`
 *   permanently mounted so focus, cursor, and IME NEVER drop.
 * - Focused 2-row layout renders one borderless merged `[modelLabel]` pill (no chevron) matching
 *   modern mobile ergonomics; optional [onThinkingToggle] remains backward-compatible.
 * - Primary inverse monochrome action circle smoothly morphs `VoiceWaveform -> ArrowUp -> StopFilled`.
 * - When [snowfallEnabled] is `true`, renders an organic undulating snowdrift cap **behind** the
 *   capsule rim with interactive swipe-to-brush-off mounds and tiny puff particles (non-consuming).
 */
@Composable
fun ComposerBar(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Ask Opuix",
    onAttachClick: (() -> Unit)? = null,
    onMicClick: (() -> Unit)? = null,
    onPrimaryActionClick: (() -> Unit)? = null,
    showMic: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    attachMenuContent: (@Composable () -> Unit)? = null,
    attachMenuExpanded: Boolean = false,
    onFocusChange: ((Boolean) -> Unit)? = null,
    isFocusedExpanded: Boolean = false,
    modelLabel: String? = null,
    onModelClick: (() -> Unit)? = null,
    modelMenuContent: (@Composable () -> Unit)? = null,
    thinkingEnabled: Boolean = false,
    onThinkingToggle: (() -> Unit)? = null,
    thinkingLabel: String = "Thinking",
    isGenerating: Boolean = false,
    onStopClick: (() -> Unit)? = null,
    incognito: Boolean = false,
    snowfallEnabled: Boolean = false,
    effortLabel: String? = null,
    snowfallState: SnowfallState? = null,
    snowTiltX: Float = 0f,
    onVoiceClick: (() -> Unit)? = null,
    showVoiceShortcutWhenTyped: Boolean = true,
    isDictating: Boolean = false,
    dictationLevel: Float = 0f,
    dictationSampleSeq: Int = 0,
    isTranscribing: Boolean = false,
    transcribingTitle: String = "Transcribing your words...",
    transcribingSubtitle: String = "They'll be added if you wait here.",
    onCancelDictation: (() -> Unit)? = null,
    onFinishDictation: (() -> Unit)? = null,
    onSendDictation: (() -> Unit)? = null,
    onTextFieldOriginInRootChanged: ((Offset) -> Unit)? = null,
    editingBannerLabel: String? = null,
    onCancelEdit: (() -> Unit)? = null,
) {
    val colors = OpuixTheme.colors
    val density = LocalDensity.current
    val densityPx = density.density
    val hasText = value.isNotBlank()

    val fieldInteraction = remember { MutableInteractionSource() }
    val isFocused by fieldInteraction.collectIsFocusedAsState()
    LaunchedEffect(isFocused) {
        onFocusChange?.invoke(isFocused)
    }

    val imeOpen = WindowInsets.ime.getBottom(density) > WindowInsets.navigationBars.getBottom(density)
    val isEditingMessage = !editingBannerLabel.isNullOrBlank()
    val expanded = if (isDictating) {
        value.isNotEmpty()
    } else {
        isFocusedExpanded || imeOpen || isEditingMessage
    }
    val dictationFraction by animateFloatAsState(
        targetValue = if (isDictating) 1f else 0f,
        animationSpec = tween(180, easing = OpuixMotion.EaseOut),
        label = "composerDictation",
    )
    val currentIsDictating by rememberUpdatedState(isDictating)

    val primaryMode = when {
        isGenerating -> ComposerPrimaryMode.Stop
        hasText -> ComposerPrimaryMode.Send
        else -> ComposerPrimaryMode.Voice
    }

    val shadowElevation by animateDpAsState(
        targetValue = when {
            colors.isDark -> 0.dp
            expanded -> 14.dp
            else -> 10.dp
        },
        animationSpec = OpuixMotion.springFastEffects(),
    )
    val composerFillAlpha by animateFloatAsState(
        targetValue = if (expanded || isFocused) 0.90f else 0.82f,
        animationSpec = tween(180, easing = OpuixMotion.EaseOut),
        label = "composerFillAlpha",
    )
    val composerFill = (if (colors.isDark) Color(0xFF212120) else colors.surface)
        .copy(alpha = composerFillAlpha)
    val borderColor by animateColorAsState(
        targetValue = when {
            colors.isDark && expanded -> Color(0x42FFFFFF)
            colors.isDark -> Color(0x2BFFFFFF)
            expanded -> colors.borderStrong
            else -> colors.borderSubtle
        },
        animationSpec = OpuixMotion.springFastEffects(),
    )
    val incognitoBorderProgress = remember { Animatable(if (incognito) 1f else 0f) }
    LaunchedEffect(incognito) {
        if (incognito) {
            if (incognitoBorderProgress.value < 0.999f) {
                if (incognitoBorderProgress.value <= 0.01f) {
                    delay(150L)
                    incognitoBorderProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(230, easing = OpuixMotion.EaseOut),
                    )
                } else {
                    val dur = (230f * (1f - incognitoBorderProgress.value)).roundToInt().coerceAtLeast(50)
                    incognitoBorderProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(dur, easing = OpuixMotion.EaseOut),
                    )
                }
            }
        } else {
            if (incognitoBorderProgress.value > 0.001f) {
                val dur = (240f * incognitoBorderProgress.value).roundToInt().coerceAtLeast(50)
                incognitoBorderProgress.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(dur, easing = OpuixMotion.EaseExit),
                )
            }
        }
    }
    val leftHalfBorderPath = remember { Path() }
    val rightHalfBorderPath = remember { Path() }
    val leftTrimmedBorderPath = remember { Path() }
    val rightTrimmedBorderPath = remember { Path() }
    val borderPathMeasure = remember { PathMeasure() }

    val attachInteraction = remember { MutableInteractionSource() }
    val attachPressed by attachInteraction.collectIsPressedAsState()
    val attachScale by animateFloatAsState(
        targetValue = if (attachPressed) OpuixMotion.PressScaleIcon else 1f,
        animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
    )
    val attachRotation by animateFloatAsState(
        targetValue = if (attachMenuExpanded || isDictating) 45f else 0f,
        animationSpec = if (isDictating || dictationFraction > 0.01f) {
            tween(180, easing = OpuixMotion.EaseOut)
        } else {
            OpuixMotion.springExpressiveFastSpatial()
        },
        label = "composerAttachRotation",
    )

    val micInteraction = remember { MutableInteractionSource() }
    val micPressed by micInteraction.collectIsPressedAsState()
    val micScale by animateFloatAsState(
        targetValue = if (micPressed) OpuixMotion.PressScaleIcon else 1f,
        animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
    )

    val primaryInteraction = remember { MutableInteractionSource() }
    val primaryPressed by primaryInteraction.collectIsPressedAsState()
    val primaryScale by animateFloatAsState(
        targetValue = if (primaryPressed) 0.90f else 1f,
        animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
    )

    val handlePrimaryClick: () -> Unit = {
        if (isGenerating && onStopClick != null) {
            onStopClick()
        } else {
            onPrimaryActionClick?.invoke()
        }
    }

    val expandFraction by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = if (isDictating) {
            tween(200, easing = OpuixMotion.EaseEmphasizedDecelerate)
        } else {
            spring(
                dampingRatio = 0.88f,
                stiffness = 520f,
                visibilityThreshold = OpuixMotion.FineVisibilityThreshold,
            )
        },
        label = "composerExpand",
    )
    val cornerRadius = lerp(27.dp, 24.dp, expandFraction)
    val capsuleShape = RoundedCornerShape(cornerRadius)
    val hasChips = !modelLabel.isNullOrBlank() || onThinkingToggle != null
    val showVoiceShortcut = expanded &&
        hasText &&
        !isGenerating &&
        showVoiceShortcutWhenTyped &&
        (onVoiceClick != null || onMicClick != null)

    // Interactive swipe-to-brush-off snowdrift profile (48 columns):
    // Full-width undulating 3-mound bank (~18dp left / ~22dp mid / ~26dp right peeking ABOVE rim)
    val snowSamples = 48
    val snowTarget = remember {
        FloatArray(snowSamples) { i ->
            val t = i.toFloat() / (snowSamples - 1)
            val shoulderFade = sin(t * PI.toFloat()).coerceAtLeast(0f).pow(0.42f)
            val baseDrift = 0.38f
            val leftMound = 0.34f * exp(-((t - 0.19f) * (t - 0.19f)) / 0.022f)
            val midMound = 0.46f * exp(-((t - 0.50f) * (t - 0.50f)) / 0.030f)
            val rightPeak = 0.62f * exp(-((t - 0.80f) * (t - 0.80f)) / 0.026f)
            ((baseDrift + leftMound + midMound + rightPeak).coerceIn(0f, 1f)) * shoulderFade
        }
    }
    val snowHeights = remember { FloatArray(snowSamples) { 0f } }
    val snowCooldown = remember { FloatArray(snowSamples) { 0f } }
    val snowPuffs = remember { Array(44) { SnowPuffParticle() } }
    val brushRng = remember { Random(99L) }
    val stippleCoords = remember {
        val rng = Random(20261225L)
        List(72) { Triple(rng.nextFloat(), rng.nextFloat(), 0.7f + rng.nextFloat() * 1.1f) }
    }
    var snowTick by remember { mutableIntStateOf(0) }
    var prevBrushNormX by remember { mutableFloatStateOf(Float.NaN) }
    var capsuleLeftInRoot by remember { mutableFloatStateOf(0f) }
    var capsuleTopInRoot by remember { mutableFloatStateOf(0f) }
    var capsuleWidthPx by remember { mutableFloatStateOf(0f) }
    var capsuleHeightPx by remember { mutableFloatStateOf(0f) }
    val currentSnowfallState by rememberUpdatedState(snowfallState)
    val currentSnowTiltX by rememberUpdatedState(snowTiltX)

    fun brushSnowAt(
        normX: Float,
        vxPx: Float,
        densityPxLocal: Float,
        usableW: Float,
        padX: Float,
        crestFloor: Float,
    ): Boolean {
        val clampedNorm = normX.coerceIn(0f, 1f)
        val startNorm = if (prevBrushNormX.isNaN()) clampedNorm else prevBrushNormX
        val steps = if (prevBrushNormX.isNaN()) 1 else 10
        var brushed = false
        var peakPreHeight = 0f
        for (s in 1..steps) {
            val frac = (startNorm + (clampedNorm - startNorm) * (s.toFloat() / steps)).coerceIn(0f, 1f)
            val centerIdx = frac * (snowSamples - 1)
            for (i in 0 until snowSamples) {
                val d = abs(i - centerIdx)
                if (d < 5.5f) {
                    val cut = (1f - d / 5.5f) * 0.96f
                    val prevH = snowHeights[i]
                    if (prevH > 0.005f) {
                        if (prevH > peakPreHeight) peakPreHeight = prevH
                        snowHeights[i] = (prevH - cut).coerceAtLeast(0f)
                        brushed = true
                    }
                    snowCooldown[i] = 2.8f
                }
            }
        }
        prevBrushNormX = clampedNorm
        if (brushed) {
            val maxPeakPx = 24f * densityPxLocal
            val spawnCenterX = padX + clampedNorm * usableW
            var emitted = 0
            for (p in snowPuffs) {
                if (p.life <= 0f && emitted < 5) {
                    p.x = spawnCenterX + (brushRng.nextFloat() - 0.5f) * 20f * densityPxLocal
                    p.y = crestFloor - peakPreHeight * maxPeakPx * (0.25f + brushRng.nextFloat() * 0.75f)
                    p.vx = vxPx * 0.30f + (brushRng.nextFloat() - 0.5f) * 115f * densityPxLocal
                    p.vy = -(85f + brushRng.nextFloat() * 115f) * densityPxLocal
                    p.radius = (1.6f + brushRng.nextFloat() * 1.9f) * densityPxLocal
                    p.life = 1f
                    emitted++
                }
            }
        }
        return brushed
    }

    val snowCapAlpha by animateFloatAsState(
        targetValue = if (snowfallEnabled && !isDictating) 1f else 0f,
        animationSpec = tween(if (snowfallEnabled && !isDictating) 500 else 250, easing = OpuixMotion.EaseOut),
        label = "snowdriftAlpha",
    )

    LaunchedEffect(snowfallEnabled) {
        if (!snowfallEnabled) return@LaunchedEffect
        // Reset to 0.0f on every OFF -> ON transition (zero instant snowbank) and accumulate
        // organically across ~25-30s (+0.035f/s avg, slightly faster toward the right peak).
        snowHeights.fill(0f)
        snowCooldown.fill(0f)
        prevBrushNormX = Float.NaN
        for (p in snowPuffs) p.life = 0f
        snowTick++
        var lastNanos = 0L
        var passiveRedrawAccumSec = 0f
        var pendingPassiveChange = false
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    var changed = false
                    var touchOrPuffActive = false

                    val sf = currentSnowfallState
                    if (sf != null && sf.touchActive && !currentIsDictating && capsuleWidthPx > 0f) {
                        val tx = sf.touchPosInRoot.x
                        val ty = sf.touchPosInRoot.y
                        val inY = ty in (capsuleTopInRoot - 34f * densityPx)..(capsuleTopInRoot + 28f * densityPx)
                        val inX = tx in (capsuleLeftInRoot - 12f * densityPx)..(capsuleLeftInRoot + capsuleWidthPx + 12f * densityPx)
                        if (inY && inX) {
                            val padX = 12f * densityPx
                            val usableW = (capsuleWidthPx - padX * 2f).coerceAtLeast(1f)
                            val normX = ((tx - capsuleLeftInRoot - padX) / usableW).coerceIn(0f, 1f)
                            val crestFloor = 46f * densityPx - 18f * densityPx
                            if (prevBrushNormX.isNaN() || abs(normX - prevBrushNormX) > 0.001f) {
                                if (brushSnowAt(normX, sf.touchVel.x, densityPx, usableW, padX, crestFloor)) {
                                    changed = true
                                    touchOrPuffActive = true
                                }
                            }
                        } else {
                            prevBrushNormX = Float.NaN
                        }
                    } else if (sf != null) {
                        prevBrushNormX = Float.NaN
                    }

                    for (i in 0 until snowSamples) {
                        if (snowCooldown[i] > 0f) {
                            snowCooldown[i] = (snowCooldown[i] - dt).coerceAtLeast(0f)
                            continue
                        }
                        val t = i.toFloat() / (snowSamples - 1)
                        val tiltBias = (1f + currentSnowTiltX * (t - 0.5f) * 0.45f).coerceIn(0.45f, 1.35f)
                        val target = (snowTarget[i] * tiltBias).coerceIn(0f, 1f)
                        if (snowHeights[i] < target - 0.001f) {
                            val colRate = dt * (0.032f + 0.008f * t)
                            val step = (target - snowHeights[i]).coerceAtMost(colRate)
                            snowHeights[i] = (snowHeights[i] + step).coerceIn(0f, 1f)
                            changed = true
                        }
                    }
                    for (p in snowPuffs) {
                        if (p.life > 0f) {
                            p.x += p.vx * dt
                            p.y += p.vy * dt
                            p.vy += 260f * densityPx * dt
                            p.life = (p.life - dt * 1.5f).coerceAtLeast(0f)
                            changed = true
                            touchOrPuffActive = true
                        }
                    }
                    if (changed) {
                        if (touchOrPuffActive) {
                            passiveRedrawAccumSec = 0f
                            pendingPassiveChange = false
                            snowTick++
                        } else {
                            pendingPassiveChange = true
                            passiveRedrawAccumSec += dt
                            if (passiveRedrawAccumSec >= 0.066f) {
                                passiveRedrawAccumSec = 0f
                                pendingPassiveChange = false
                                snowTick++
                            }
                        }
                    } else if (pendingPassiveChange) {
                        passiveRedrawAccumSec = 0f
                        pendingPassiveChange = false
                        snowTick++
                    }
                }
                lastNanos = now
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (snowfallEnabled && snowfallState == null && !isDictating) {
                    // Local PointerEventPass.Initial fallback when no shared SnowfallState is passed.
                    Modifier.pointerInput(snowfallEnabled, densityPx) {
                        var prevLocalX = Float.NaN
                        var prevLocalTime = 0L
                        awaitPointerEventScope {
                            while (true) {
                                val ev = awaitPointerEvent(PointerEventPass.Initial)
                                val drag = ev.changes.firstOrNull { it.pressed }
                                if (drag != null && size.width > 0) {
                                    val rimTopPx = -34f * densityPx
                                    val rimBottomPx = 34f * densityPx
                                    if (drag.position.y in rimTopPx..rimBottomPx) {
                                        val padX = 12f * densityPx
                                        val effectiveW = if (capsuleWidthPx > 0f) capsuleWidthPx else size.width.toFloat()
                                        val chromeInset = ((size.width.toFloat() - effectiveW) * 0.5f).coerceAtLeast(0f)
                                        val usableW = (effectiveW - padX * 2f).coerceAtLeast(1f)
                                        val normX = ((drag.position.x - chromeInset - padX) / usableW).coerceIn(0f, 1f)
                                        val vxPx = if (!prevLocalX.isNaN()) {
                                            val dtSec = ((drag.uptimeMillis - prevLocalTime).coerceAtLeast(6L)) / 1000f
                                            ((drag.position.x - prevLocalX) / dtSec).coerceIn(-3400f, 3400f)
                                        } else {
                                            0f
                                        }
                                        prevLocalX = drag.position.x
                                        prevLocalTime = drag.uptimeMillis
                                        val crestFloor = 46f * densityPx - 18f * densityPx
                                        if (brushSnowAt(normX, vxPx, densityPx, usableW, padX, crestFloor)) {
                                            snowTick++
                                        }
                                    } else {
                                        prevBrushNormX = Float.NaN
                                        prevLocalX = Float.NaN
                                    }
                                } else {
                                    prevBrushNormX = Float.NaN
                                    prevLocalX = Float.NaN
                                }
                            }
                        }
                    }
                } else {
                    Modifier
                },
            )
            .padding(
                start = OpuixTheme.spacing.chromeHorizontal,
                end = OpuixTheme.spacing.chromeHorizontal,
                top = 6.dp,
                bottom = 14.dp,
            ),
    ) {
        // Zero-shift unclipped snowdrift cap drawn BEHIND Composer capsule Z-order (pure Canvas)
        if (snowCapAlpha > 0.01f) {
            val snowPath = remember { Path() }
            val capsuleMaskPath = remember { Path() }
            val snowLight = if (colors.isDark) Color(0xFF3A4B60) else Color(0xFFECF4FD)
            val snowShadow = if (colors.isDark) Color(0xFF253040) else Color(0xFFCFE0F6)
            val stippleColor = if (colors.isDark) Color(0x48E0EEFF) else Color(0x75FFFFFF)
            val puffColor = if (colors.isDark) Color(0xFFEAF2FC) else Color(0xFFC8DCF4)

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .align(Alignment.TopCenter)
                    .offset(y = (-26).dp)
                    .graphicsLayer {
                        clip = false
                        alpha = snowCapAlpha
                    },
            ) {
                @Suppress("UNUSED_EXPRESSION")
                snowTick
                var maxSnow = 0f
                for (i in 0 until snowSamples) {
                    if (snowHeights[i] > maxSnow) maxSnow = snowHeights[i]
                }
                val hasPuffs = snowPuffs.any { it.life > 0f }
                if (maxSnow <= 0.002f && !hasPuffs) return@Canvas

                val w = size.width
                val h = size.height
                val padX = 12.dp.toPx()
                val usableW = (w - padX * 2f).coerceAtLeast(1f)
                val maxPeakPx = 24.dp.toPx()
                val crestFloor = h - 18.dp.toPx() // sits flush along capsule top rim
                val baseLine = h + 6.dp.toPx()

                // Cut out the semi-translucent composer capsule interior so zero snow bleeds behind it
                val capTop = 26.dp.toPx() + 0.5f
                val capH = (if (capsuleHeightPx > 0f) capsuleHeightPx else 56.dp.toPx()) + 40f
                val capR = cornerRadius.toPx().coerceAtMost(minOf(w, capH) * 0.5f)
                capsuleMaskPath.reset()
                capsuleMaskPath.addRoundRect(
                    RoundRect(
                        rect = Rect(0f, capTop, w, capTop + capH),
                        cornerRadius = CornerRadius(capR, capR),
                    ),
                )

                if (maxSnow > 0.002f) {
                    snowPath.reset()
                    snowPath.moveTo(padX, baseLine)
                    var prevX = padX
                    var prevY = crestFloor - snowHeights[0] * maxPeakPx
                    snowPath.lineTo(prevX, prevY)
                    for (i in 1 until snowSamples) {
                        val x = padX + (i.toFloat() / (snowSamples - 1)) * usableW
                        val y = crestFloor - snowHeights[i] * maxPeakPx
                        val midX = (prevX + x) * 0.5f
                        val midY = (prevY + y) * 0.5f
                        snowPath.quadraticTo(prevX, prevY, midX, midY)
                        prevX = x
                        prevY = y
                    }
                    snowPath.lineTo(padX + usableW, prevY)
                    snowPath.lineTo(padX + usableW, baseLine)
                    snowPath.close()

                    clipPath(path = capsuleMaskPath, clipOp = ClipOp.Difference) {
                        drawPath(
                            path = snowPath,
                            brush = Brush.verticalGradient(
                                0f to snowLight,
                                0.62f to snowLight,
                                1f to snowShadow,
                            ),
                        )
                        // Fine powder stipple texture across mounds
                        for ((sx, sy, r) in stippleCoords) {
                            val idx = (sx * (snowSamples - 1)).toInt().coerceIn(0, snowSamples - 1)
                            val moundTop = crestFloor - snowHeights[idx] * maxPeakPx
                            val px = padX + sx * usableW
                            val py = moundTop + sy * (crestFloor + 4.dp.toPx() - moundTop).coerceAtLeast(0f)
                            if (snowHeights[idx] > 0.08f) {
                                drawCircle(
                                    color = stippleColor,
                                    radius = r * this.density,
                                    center = Offset(px, py),
                                )
                            }
                        }
                    }
                }
                // Brushed puff particles
                for (p in snowPuffs) {
                    if (p.life > 0f) {
                        drawCircle(
                            color = puffColor.copy(alpha = p.life * 0.85f),
                            radius = p.radius * (0.6f + p.life * 0.4f),
                            center = Offset(p.x, p.y),
                        )
                    }
                }
            }
        }

        // Composer capsule (sits IN FRONT of snowdrift cap base)
        val transcribingBg = if (colors.isDark) Color(0xFF2A2A29) else Color(0xFFF5F5F3)
        val nonDictatingAlpha = (1f - dictationFraction).coerceIn(0f, 1f)
        val fieldAlpha = (1f - dictationFraction + expandFraction * dictationFraction).coerceIn(0f, 1f)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = if (isDictating) 56.dp else 54.dp)
                .onGloballyPositioned { coords ->
                    val p = coords.positionInRoot()
                    capsuleLeftInRoot = p.x
                    capsuleTopInRoot = p.y
                    capsuleWidthPx = coords.size.width.toFloat()
                    capsuleHeightPx = coords.size.height.toFloat()
                }
                .graphicsLayer {
                    val dashP = incognitoBorderProgress.value.coerceIn(0f, 1f)
                    val settleScale = 1f - 0.008f * sin(dashP * PI).toFloat()
                    scaleX = settleScale
                    scaleY = settleScale
                }
                .shadow(
                    elevation = shadowElevation,
                    shape = capsuleShape,
                    ambientColor = colors.shadow,
                    spotColor = colors.shadow,
                )
                .clip(capsuleShape)
                .background(composerFill, capsuleShape)
                .drawWithContent {
                    drawContent()
                    val dashP = incognitoBorderProgress.value.coerceIn(0f, 1f)
                    if (dashP < 0.995f) {
                        val solidStrokePx = 1.dp.toPx()
                        val solidInset = solidStrokePx / 2f
                        val solidR = (cornerRadius.toPx() - solidInset).coerceAtLeast(0f)
                        drawRoundRect(
                            color = borderColor.copy(alpha = borderColor.alpha * (1f - dashP)),
                            topLeft = Offset(solidInset, solidInset),
                            size = Size(size.width - solidStrokePx, size.height - solidStrokePx),
                            cornerRadius = CornerRadius(solidR, solidR),
                            style = Stroke(width = solidStrokePx),
                        )
                    }
                    if (dashP > 0.005f) {
                        val strokePx = 1.35.dp.toPx()
                        val inset = strokePx / 2f
                        val left = inset
                        val top = inset
                        val right = size.width - inset
                        val bottom = size.height - inset
                        val maxR = minOf((right - left) / 2f, (bottom - top) / 2f).coerceAtLeast(0f)
                        val r = (cornerRadius.toPx() - inset).coerceIn(0f, maxR)
                        val cx = size.width / 2f

                        leftHalfBorderPath.reset()
                        leftHalfBorderPath.moveTo(cx, top)
                        leftHalfBorderPath.lineTo(left + r, top)
                        leftHalfBorderPath.arcTo(
                            rect = Rect(left, top, left + 2f * r, top + 2f * r),
                            startAngleDegrees = 270f,
                            sweepAngleDegrees = -90f,
                            forceMoveTo = false,
                        )
                        leftHalfBorderPath.lineTo(left, bottom - r)
                        leftHalfBorderPath.arcTo(
                            rect = Rect(left, bottom - 2f * r, left + 2f * r, bottom),
                            startAngleDegrees = 180f,
                            sweepAngleDegrees = -90f,
                            forceMoveTo = false,
                        )
                        leftHalfBorderPath.lineTo(cx, bottom)

                        rightHalfBorderPath.reset()
                        rightHalfBorderPath.moveTo(cx, top)
                        rightHalfBorderPath.lineTo(right - r, top)
                        rightHalfBorderPath.arcTo(
                            rect = Rect(right - 2f * r, top, right, top + 2f * r),
                            startAngleDegrees = 270f,
                            sweepAngleDegrees = 90f,
                            forceMoveTo = false,
                        )
                        rightHalfBorderPath.lineTo(right, bottom - r)
                        rightHalfBorderPath.arcTo(
                            rect = Rect(right - 2f * r, bottom - 2f * r, right, bottom),
                            startAngleDegrees = 0f,
                            sweepAngleDegrees = 90f,
                            forceMoveTo = false,
                        )
                        rightHalfBorderPath.lineTo(cx, bottom)

                        borderPathMeasure.setPath(leftHalfBorderPath, false)
                        val leftLen = borderPathMeasure.length
                        leftTrimmedBorderPath.reset()
                        borderPathMeasure.getSegment(0f, leftLen * dashP, leftTrimmedBorderPath, true)

                        borderPathMeasure.setPath(rightHalfBorderPath, false)
                        val rightLen = borderPathMeasure.length
                        rightTrimmedBorderPath.reset()
                        borderPathMeasure.getSegment(0f, rightLen * dashP, rightTrimmedBorderPath, true)

                        val dashColor = if (colors.isDark) Color(0xFF72716C) else Color(0xFF969590)
                        val targetPeriodPx = 11.6.dp.toPx()
                        val halfLen = leftLen.coerceAtLeast(1f)
                        val halfCycles = (halfLen / targetPeriodPx).roundToInt().coerceAtLeast(6)
                        val period = halfLen / halfCycles.toFloat()
                        // Compensate StrokeCap.Round (+0.5 * strokePx per cap) so visual dash == visual gap == 0.5 * period
                        // and start halfway into dashOff so top-center & bottom-center seams each sum 0.5 + 0.5 = 1.0 full gap.
                        val dashOn = (period * 0.5f - strokePx).coerceAtLeast(period * 0.24f)
                        val dashOff = period - dashOn
                        val dashStroke = Stroke(
                            width = strokePx,
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(
                                intervals = floatArrayOf(dashOn, dashOff),
                                phase = dashOn + dashOff * 0.5f,
                            ),
                        )
                        drawPath(path = leftTrimmedBorderPath, color = dashColor, style = dashStroke)
                        drawPath(path = rightTrimmedBorderPath, color = dashColor, style = dashStroke)
                    }
                }
                .padding(horizontal = 8.dp, vertical = 7.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                AnimatedVisibility(
                    visible = isEditingMessage,
                    enter = expandVertically(
                        animationSpec = tween(200, easing = OpuixMotion.EaseEmphasizedDecelerate),
                    ) + fadeIn(tween(160, easing = OpuixMotion.EaseOut)),
                    exit = shrinkVertically(
                        animationSpec = tween(170, easing = OpuixMotion.EaseExit),
                    ) + fadeOut(tween(130, easing = OpuixMotion.EaseExit)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .heightIn(min = 40.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(transcribingBg, RoundedCornerShape(14.dp))
                            .padding(start = 14.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = OpuixIcons.ComposeEdit,
                            contentDescription = null,
                            size = 15.dp,
                            tint = colors.textSecondary,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = editingBannerLabel.orEmpty(),
                            style = OpuixTheme.typography.bodySmall.copy(
                                fontSize = 13.5.sp,
                                fontWeight = OpuixFontWeights.Medium,
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (onCancelEdit != null) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(OpuixTheme.shapes.circle)
                                    .clickable(role = Role.Button, onClick = onCancelEdit),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = OpuixIcons.Close,
                                    contentDescription = "Cancel edit",
                                    size = 14.dp,
                                    tint = colors.textPrimary,
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = isTranscribing,
                    enter = expandVertically(
                        animationSpec = tween(200, easing = OpuixMotion.EaseEmphasizedDecelerate),
                    ) + fadeIn(tween(180, easing = OpuixMotion.EaseOut)),
                    exit = shrinkVertically(
                        animationSpec = tween(180, easing = OpuixMotion.EaseExit),
                    ) + fadeOut(tween(140, easing = OpuixMotion.EaseExit)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(transcribingBg, RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = transcribingTitle,
                            style = OpuixTheme.typography.bodyMedium.copy(
                                fontSize = 14.sp,
                                fontWeight = OpuixFontWeights.Medium,
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (transcribingSubtitle.isNotBlank()) {
                            Text(
                                text = transcribingSubtitle,
                                style = OpuixTheme.typography.bodySmall.copy(
                                    fontSize = 12.5.sp,
                                ),
                                color = colors.textTertiary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                // Single persistent Layout keeping BasicTextField permanently mounted across
                // 1-row <-> 2-row morph and dictation toggles so focus and IME NEVER drop.
                Layout(
                    modifier = Modifier.fillMaxWidth(),
                    content = {
                        // [0] Leading `+` button (rotates smoothly 0° -> 45° into `×` when dictating)
                        Box {
                            ComposerAttachButton(
                                attachMenuExpanded = attachMenuExpanded,
                                isDictating = isDictating,
                                dictationFraction = dictationFraction,
                                expandFraction = expandFraction,
                                attachScale = attachScale,
                                attachRotation = attachRotation,
                                attachInteraction = attachInteraction,
                                onAttachClick = if (isDictating) onCancelDictation else onAttachClick,
                                attachMenuContent = if (isDictating) null else attachMenuContent,
                            )
                        }

                        // [1] Persistent text field (NEVER unmounted!)
                        BasicTextField(
                            value = value,
                            onValueChange = onValueChange,
                            interactionSource = fieldInteraction,
                            modifier = Modifier
                                .onGloballyPositioned { coords ->
                                    onTextFieldOriginInRootChanged?.invoke(coords.positionInRoot())
                                }
                                .graphicsLayer { alpha = fieldAlpha }
                                .padding(vertical = 4.dp),
                            textStyle = OpuixTheme.typography.bodyLarge.copy(
                                color = colors.textPrimary,
                            ),
                            cursorBrush = SolidColor(colors.accent),
                            maxLines = if (expanded) 5 else 1,
                            keyboardOptions = keyboardOptions,
                            keyboardActions = keyboardActions,
                            decorationBox = { innerTextField ->
                                Box(contentAlignment = Alignment.CenterStart) {
                                    if (value.isEmpty()) {
                                        AnimatedContent(
                                            targetState = placeholder,
                                            transitionSpec = {
                                                fadeIn(
                                                    tween(
                                                        durationMillis = 90,
                                                        delayMillis = 55,
                                                        easing = OpuixMotion.EaseOut,
                                                    ),
                                                ) togetherWith fadeOut(
                                                    tween(
                                                        durationMillis = 55,
                                                        easing = OpuixMotion.EaseExit,
                                                    ),
                                                )
                                            },
                                            label = "composerPlaceholder",
                                        ) { animatedPlaceholder ->
                                            Text(
                                                text = animatedPlaceholder,
                                                style = OpuixTheme.typography.bodyLarge,
                                                color = colors.textTertiary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                    innerTextField()
                                }
                            },
                        )

                        // [2] Merged borderless Model/Effort pill (no chevron) + optional Thinking toggle
                        val chipFadeAlpha = ((expandFraction - 0.35f) / 0.65f).coerceIn(0f, 1f)
                        Row(
                            modifier = Modifier.graphicsLayer {
                                alpha = chipFadeAlpha * nonDictatingAlpha
                                val s = 0.92f + 0.08f * expandFraction
                                scaleX = s
                                scaleY = s
                                transformOrigin = TransformOrigin(0f, 0.5f)
                            },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            if (hasChips && expandFraction > 0.01f) {
                                if (!modelLabel.isNullOrBlank()) {
                                    Box {
                                        val pillBg = if (colors.isDark) Color(0xFF2A2A29) else Color(0xFFF6F6F6)
                                        Row(
                                            modifier = Modifier
                                                .height(34.dp)
                                                .clip(OpuixTheme.shapes.pill)
                                                .background(pillBg, OpuixTheme.shapes.pill)
                                                .clickable(
                                                    enabled = onModelClick != null,
                                                    role = Role.Button,
                                                    onClick = { onModelClick?.invoke() },
                                                )
                                                .animateContentSize(animationSpec = OpuixMotion.springDefaultSpatial())
                                                .padding(horizontal = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            AnimatedContent(
                                                targetState = modelLabel,
                                                transitionSpec = {
                                                    (
                                                        slideInVertically(
                                                            animationSpec = tween(260, easing = OpuixMotion.EaseEmphasizedDecelerate),
                                                        ) { it } + fadeIn(tween(200))
                                                        ) togetherWith (
                                                        slideOutVertically(
                                                            animationSpec = tween(240, easing = OpuixMotion.EaseEmphasizedDecelerate),
                                                        ) { -it } + fadeOut(tween(160))
                                                        ) using SizeTransform(clip = false)
                                                },
                                                label = "composerModelLabel",
                                            ) { animatedModel ->
                                                Text(
                                                    text = animatedModel,
                                                    style = OpuixTheme.typography.bodySmall.copy(
                                                        fontSize = 13.5.sp,
                                                        fontWeight = OpuixFontWeights.Medium,
                                                    ),
                                                    color = colors.textPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                            if (!effortLabel.isNullOrBlank()) {
                                                Spacer(Modifier.width(6.dp))
                                                AnimatedContent(
                                                    targetState = effortLabel,
                                                    transitionSpec = {
                                                        (
                                                            slideInVertically(
                                                                animationSpec = tween(260, easing = OpuixMotion.EaseEmphasizedDecelerate),
                                                            ) { it } + fadeIn(tween(200))
                                                            ) togetherWith (
                                                            slideOutVertically(
                                                                animationSpec = tween(240, easing = OpuixMotion.EaseEmphasizedDecelerate),
                                                            ) { -it } + fadeOut(tween(160))
                                                            ) using SizeTransform(clip = false)
                                                    },
                                                    label = "composerEffortLabel",
                                                ) { animatedEffort ->
                                                    Text(
                                                        text = animatedEffort,
                                                        style = OpuixTheme.typography.bodySmall.copy(
                                                            fontSize = 13.5.sp,
                                                            fontWeight = OpuixFontWeights.Regular,
                                                        ),
                                                        color = colors.textSecondary,
                                                        maxLines = 1,
                                                    )
                                                }
                                            }
                                        }
                                        modelMenuContent?.invoke()
                                    }
                                }

                                if (onThinkingToggle != null) {
                                    val chipBg by animateColorAsState(
                                        targetValue = if (thinkingEnabled) colors.interactiveContainer else colors.surfaceControl,
                                        animationSpec = OpuixMotion.springFastEffects(),
                                    )
                                    val chipBorder by animateColorAsState(
                                        targetValue = if (thinkingEnabled) colors.interactive else colors.borderSubtle,
                                        animationSpec = OpuixMotion.springFastEffects(),
                                    )
                                    val chipFg by animateColorAsState(
                                        targetValue = if (thinkingEnabled) colors.interactiveText else colors.textSecondary,
                                        animationSpec = OpuixMotion.springFastEffects(),
                                    )
                                    Row(
                                        modifier = Modifier
                                            .height(34.dp)
                                            .clip(OpuixTheme.shapes.pill)
                                            .background(chipBg, OpuixTheme.shapes.pill)
                                            .border(1.dp, chipBorder, OpuixTheme.shapes.pill)
                                            .clickable(role = Role.Switch, onClick = onThinkingToggle)
                                            .padding(horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        Icon(
                                            imageVector = OpuixIcons.Sparkles,
                                            contentDescription = null,
                                            size = 14.dp,
                                            tint = chipFg,
                                        )
                                        Text(
                                            text = thinkingLabel,
                                            style = OpuixTheme.typography.bodySmallEmphasized,
                                            color = chipFg,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }

                        // [3] Trailing controls (`VoiceShortcut` + `Mic` + `Voice/Send/Stop`)
                        Row(
                            modifier = Modifier.graphicsLayer { alpha = nonDictatingAlpha },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            AnimatedVisibility(
                                visible = showVoiceShortcut,
                                enter = fadeIn(tween(150, easing = OpuixMotion.EaseOut)) +
                                    scaleIn(OpuixMotion.springFastSpatial(), initialScale = 0.8f) +
                                    expandHorizontally(OpuixMotion.springFastSpatial()),
                                exit = fadeOut(tween(120, easing = OpuixMotion.EaseExit)) +
                                    scaleOut(tween(120, easing = OpuixMotion.EaseExit), targetScale = 0.8f) +
                                    shrinkHorizontally(tween(140, easing = OpuixMotion.EaseExit)),
                            ) {
                                ComposerVoiceShortcutButton(
                                    onClick = { (onVoiceClick ?: onMicClick)?.invoke() },
                                )
                            }
                            if (showMic && !isGenerating) {
                                ComposerMicButton(
                                    expandFraction = expandFraction,
                                    micScale = micScale,
                                    micInteraction = micInteraction,
                                    onMicClick = onMicClick,
                                )
                            }
                            ComposerPrimaryButton(
                                mode = primaryMode,
                                scale = primaryScale,
                                interactionSource = primaryInteraction,
                                enabled = (isGenerating && onStopClick != null) || onPrimaryActionClick != null,
                                onClick = handlePrimaryClick,
                            )
                        }

                        // [4] In-place voice dictation bar (sits right of the rotating `+ -> ×` leading button)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer { alpha = dictationFraction },
                        ) {
                            if (isDictating || dictationFraction > 0.01f) {
                                ComposerDictationRow(
                                    isDictating = isDictating,
                                    dictationLevel = dictationLevel,
                                    dictationSampleSeq = dictationSampleSeq,
                                    onFinishDictation = onFinishDictation,
                                    onSendDictation = onSendDictation,
                                )
                            }
                        }
                    },
                ) { measurables, constraints ->
                    val maxW = constraints.maxWidth
                    val gapAttach = 10.dp.roundToPx()
                    val gapDict = 8.dp.roundToPx()
                    val gapTrail = 8.dp.roundToPx()
                    val gapChips = 5.dp.roundToPx()
                    val rowGap = 8.dp.roundToPx()
                    val fieldPadHExpanded = 8.dp.roundToPx()
                    val fieldTopPadExpanded = 2.dp.roundToPx()

                    val loose = Constraints(minWidth = 0, maxWidth = maxW, minHeight = 0, maxHeight = Constraints.Infinity)
                    val attachPlaceable = measurables[0].measure(loose)
                    val trailPlaceable = measurables[3].measure(loose)

                    val compactFieldMaxW = (maxW - attachPlaceable.width - gapAttach - trailPlaceable.width - gapTrail)
                        .coerceAtLeast(1)
                    val expandedFieldMaxW = (maxW - fieldPadHExpanded * 2).coerceAtLeast(1)
                    val fieldTargetW = (compactFieldMaxW + (expandedFieldMaxW - compactFieldMaxW) * expandFraction)
                        .roundToInt()
                        .coerceIn(1, maxW)

                    val fieldPlaceable = measurables[1].measure(
                        Constraints(minWidth = fieldTargetW, maxWidth = fieldTargetW, minHeight = 0, maxHeight = Constraints.Infinity),
                    )

                    val chipsMaxW = (maxW - attachPlaceable.width - gapChips - trailPlaceable.width - gapChips)
                        .coerceAtLeast(0)
                    val chipsPlaceable = measurables[2].measure(
                        Constraints(minWidth = 0, maxWidth = chipsMaxW, minHeight = 0, maxHeight = Constraints.Infinity),
                    )

                    val dictStartX = attachPlaceable.width + gapDict
                    val dictW = (maxW - dictStartX).coerceAtLeast(1)
                    val dictPlaceable = measurables[4].measure(
                        Constraints(minWidth = dictW, maxWidth = dictW, minHeight = 0, maxHeight = Constraints.Infinity),
                    )

                    val showDictLayer = isDictating || dictationFraction > 0.01f
                    val minDictCompactH = if (showDictLayer) max(dictPlaceable.height, 42.dp.roundToPx()) else 0
                    val compactRowH = max(
                        max(attachPlaceable.height, max(fieldPlaceable.height, trailPlaceable.height)),
                        minDictCompactH,
                    )
                    val bottomRowH = max(
                        max(attachPlaceable.height, max(chipsPlaceable.height, trailPlaceable.height)),
                        if (showDictLayer) dictPlaceable.height else 0,
                    )
                    val expandedH = fieldTopPadExpanded + fieldPlaceable.height + rowGap + bottomRowH

                    val totalH = (compactRowH + (expandedH - compactRowH) * expandFraction).roundToInt()

                    val compactFieldX = attachPlaceable.width + gapAttach
                    val fieldX = (compactFieldX + (fieldPadHExpanded - compactFieldX) * expandFraction).roundToInt()
                    val compactFieldY = (compactRowH - fieldPlaceable.height) / 2
                    val fieldY = (compactFieldY + (fieldTopPadExpanded - compactFieldY) * expandFraction).roundToInt()

                    val bottomRowStartY = expandedH - bottomRowH
                    val compactAttachY = (compactRowH - attachPlaceable.height) / 2
                    val expandedAttachY = bottomRowStartY + (bottomRowH - attachPlaceable.height) / 2
                    val attachY = (compactAttachY + (expandedAttachY - compactAttachY) * expandFraction).roundToInt()

                    val compactTrailY = (compactRowH - trailPlaceable.height) / 2
                    val expandedTrailY = bottomRowStartY + (bottomRowH - trailPlaceable.height) / 2
                    val trailY = (compactTrailY + (expandedTrailY - compactTrailY) * expandFraction).roundToInt()
                    val trailX = maxW - trailPlaceable.width

                    val chipsX = attachPlaceable.width + gapChips
                    val chipsY = (bottomRowStartY + (bottomRowH - chipsPlaceable.height) / 2)
                        .coerceAtMost(totalH - chipsPlaceable.height)

                    val compactDictY = (compactRowH - dictPlaceable.height) / 2
                    val expandedDictY = bottomRowStartY + (bottomRowH - dictPlaceable.height) / 2
                    val dictY = (compactDictY + (expandedDictY - compactDictY) * expandFraction).roundToInt()

                    layout(maxW, totalH) {
                        fieldPlaceable.placeRelative(fieldX, fieldY)
                        if (nonDictatingAlpha > 0.01f) {
                            if (expandFraction > 0.01f && hasChips) {
                                chipsPlaceable.placeRelative(chipsX, chipsY)
                            }
                            trailPlaceable.placeRelative(trailX, trailY)
                        }
                        if (showDictLayer) {
                            dictPlaceable.placeRelative(dictStartX, dictY)
                        }
                        attachPlaceable.placeRelative(0, attachY)
                    }
                }
            }
        }
    }
}

@Composable
private fun ComposerDictationRow(
    isDictating: Boolean,
    dictationLevel: Float,
    dictationSampleSeq: Int,
    onFinishDictation: (() -> Unit)?,
    onSendDictation: (() -> Unit)?,
) {
    val colors = OpuixTheme.colors
    val subtleCircleBg = if (colors.isDark) Color(0xFF2C2C2A) else Color(0xFFF5F7F4)
    val sendBg = if (colors.isDark) Color(0xFFF0EFEC) else Color(0xFF141413)
    val sendFg = if (colors.isDark) Color(0xFF141413) else Color(0xFFFFFFFF)
    val speechBarColor = if (colors.isDark) Color(0xFFF5F4F0) else Color(0xFF141413)

    val stopInteraction = remember { MutableInteractionSource() }
    val stopPressed by stopInteraction.collectIsPressedAsState()
    val stopScale by animateFloatAsState(
        targetValue = if (stopPressed) 0.90f else 1f,
        animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
        label = "dictationStopScale",
    )

    val sendInteraction = remember { MutableInteractionSource() }
    val sendPressed by sendInteraction.collectIsPressedAsState()
    val sendScale by animateFloatAsState(
        targetValue = if (sendPressed) 0.90f else 1f,
        animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
        label = "dictationSendScale",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 38.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        DictationScrollingWaveform(
            active = isDictating,
            level = dictationLevel,
            sampleSeq = dictationSampleSeq,
            speechBarColor = speechBarColor,
            modifier = Modifier
                .weight(1f)
                .height(28.dp),
        )

        Box(
            modifier = Modifier
                .size(34.dp)
                .graphicsLayer {
                    scaleX = stopScale
                    scaleY = stopScale
                }
                .clip(OpuixTheme.shapes.circle)
                .background(subtleCircleBg, OpuixTheme.shapes.circle)
                .clickable(
                    interactionSource = stopInteraction,
                    indication = null,
                    enabled = onFinishDictation != null,
                    role = Role.Button,
                    onClick = { onFinishDictation?.invoke() },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = OpuixIcons.StopFilled,
                contentDescription = "Stop dictation",
                size = 12.dp,
                tint = colors.textPrimary,
            )
        }

        Box(
            modifier = Modifier
                .size(36.dp)
                .graphicsLayer {
                    scaleX = sendScale
                    scaleY = sendScale
                }
                .clip(OpuixTheme.shapes.circle)
                .background(sendBg, OpuixTheme.shapes.circle)
                .clickable(
                    interactionSource = sendInteraction,
                    indication = null,
                    enabled = onSendDictation != null,
                    role = Role.Button,
                    onClick = { onSendDictation?.invoke() },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = OpuixIcons.ArrowUp,
                contentDescription = "Send dictation",
                size = 18.dp,
                tint = sendFg,
            )
        }
    }
}

@Composable
private fun DictationScrollingWaveform(
    active: Boolean,
    level: Float,
    sampleSeq: Int,
    speechBarColor: Color,
    modifier: Modifier = Modifier,
) {
    val currentLevel by rememberUpdatedState(level.coerceIn(0f, 1f))
    val bars = remember { ArrayDeque<Float>(120) }
    var phaseSec by remember { mutableFloatStateOf(0f) }
    var frameTick by remember { mutableIntStateOf(0) }
    var pendingPeak by remember { mutableFloatStateOf(0f) }
    val barPeriodSec = 0.0625f // 16 bars/sec (62.5ms cadence)
    val silenceDotColor = Color(0xFF8E8D89)

    LaunchedEffect(sampleSeq, level) {
        val lv = level.coerceIn(0f, 1f)
        if (lv > pendingPeak) {
            pendingPeak = lv
        }
    }

    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        bars.clear()
        bars.addLast(0f)
        phaseSec = 0f
        pendingPeak = 0f
        frameTick++
        var lastNanos = 0L
        var smoothedLevel = 0f
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    val liveSample = max(currentLevel, pendingPeak).coerceIn(0f, 1f)
                    pendingPeak = 0f
                    val alpha = if (liveSample > smoothedLevel) 0.62f else 0.28f
                    smoothedLevel += (liveSample - smoothedLevel) * alpha

                    phaseSec += dt
                    while (phaseSec >= barPeriodSec) {
                        phaseSec -= barPeriodSec
                        bars.addLast(smoothedLevel.coerceIn(0f, 1f))
                        if (bars.size > 120) {
                            bars.removeFirst()
                        }
                    }
                    frameTick++
                }
                lastNanos = now
            }
        }
    }

    Canvas(modifier = modifier.clipToBounds()) {
        @Suppress("UNUSED_EXPRESSION")
        frameTick
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f || bars.isEmpty()) return@Canvas

        val dotDiameterPx = 2.6.dp.toPx()
        val barWidthPx = 2.6.dp.toPx()
        val pitchPx = 5.6.dp.toPx()
        val subStepPx = (phaseSec / barPeriodSec).coerceIn(0f, 1f) * pitchPx
        val minSpeechHPx = 4.dp.toPx()
        val maxSpeechHPx = 23.dp.toPx().coerceAtMost(h)
        val silenceThreshold = 0.06f
        val centerY = h / 2f
        val cornerR = barWidthPx / 2f
        val count = bars.size

        for (offsetFromRight in 0 until count) {
            val barLevel = bars[count - 1 - offsetFromRight]
            val barCenterX = (w - barWidthPx * 0.5f) - subStepPx - offsetFromRight * pitchPx
            if (barCenterX + barWidthPx * 0.5f < 0f) break
            if (barCenterX - barWidthPx * 0.5f > w) continue

            // Taper outermost 1 bar at both left & right viewport edges
            val edgeDist = minOf(barCenterX, w - barCenterX)
            val edgeTaper = (edgeDist / (pitchPx * 1.15f)).coerceIn(0.38f, 1f)
            val edgeAlpha = (edgeDist / (pitchPx * 0.90f)).coerceIn(0.35f, 1f)

            if (barLevel < silenceThreshold) {
                drawCircle(
                    color = silenceDotColor.copy(alpha = edgeAlpha),
                    radius = (dotDiameterPx * 0.5f),
                    center = Offset(barCenterX, centerY),
                )
            } else {
                val speechNorm = ((barLevel - silenceThreshold) / (1f - silenceThreshold))
                    .coerceIn(0f, 1f)
                    .pow(0.75f)
                val rawH = minSpeechHPx + (maxSpeechHPx - minSpeechHPx) * speechNorm
                val barH = (rawH * edgeTaper).coerceIn(minSpeechHPx, maxSpeechHPx)
                drawRoundRect(
                    color = speechBarColor.copy(alpha = edgeAlpha),
                    topLeft = Offset(barCenterX - barWidthPx * 0.5f, centerY - barH * 0.5f),
                    size = Size(barWidthPx, barH),
                    cornerRadius = CornerRadius(cornerR, cornerR),
                )
            }
        }
    }
}

@Composable
private fun ComposerAttachButton(
    attachMenuExpanded: Boolean,
    isDictating: Boolean,
    dictationFraction: Float,
    expandFraction: Float,
    attachScale: Float,
    attachRotation: Float,
    attachInteraction: MutableInteractionSource,
    onAttachClick: (() -> Unit)?,
    attachMenuContent: (@Composable () -> Unit)?,
) {
    val colors = OpuixTheme.colors
    val controlPillBg = if (colors.isDark) Color(0xFF2A2A29) else Color(0xFFF5F7F4)
    val pillAlpha = max(expandFraction.coerceIn(0f, 1f), dictationFraction.coerceIn(0f, 1f))
    val pillBg = if (attachMenuExpanded && !isDictating) {
        colors.surfacePillPressed
    } else {
        controlPillBg.copy(alpha = pillAlpha)
    }
    Box {
        Box(
            modifier = Modifier
                .size(36.dp)
                .graphicsLayer {
                    scaleX = attachScale
                    scaleY = attachScale
                }
                .clip(OpuixTheme.shapes.circle)
                .clickable(
                    interactionSource = attachInteraction,
                    indication = null,
                    enabled = onAttachClick != null,
                    role = Role.Button,
                    onClick = { onAttachClick?.invoke() },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(OpuixTheme.shapes.circle)
                    .background(pillBg, OpuixTheme.shapes.circle),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = OpuixIcons.Add,
                    contentDescription = when {
                        isDictating -> "Cancel dictation"
                        attachMenuExpanded -> "Close menu"
                        else -> "Add"
                    },
                    size = 20.dp,
                    tint = colors.textPrimary,
                    modifier = Modifier.graphicsLayer {
                        rotationZ = attachRotation
                    },
                )
            }
        }
        attachMenuContent?.invoke()
    }
}

@Composable
private fun ComposerVoiceShortcutButton(
    onClick: () -> Unit,
) {
    val colors = OpuixTheme.colors
    val controlPillBg = if (colors.isDark) Color(0xFF2A2A29) else Color(0xFFF5F7F4)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) OpuixMotion.PressScaleIcon else 1f,
        animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
    )
    Box(
        modifier = Modifier
            .size(36.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(OpuixTheme.shapes.circle)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(OpuixTheme.shapes.circle)
                .background(controlPillBg, OpuixTheme.shapes.circle),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = OpuixIcons.VoiceWaveform,
                contentDescription = "Voice mode",
                size = 18.dp,
                tint = colors.textPrimary,
            )
        }
    }
}

@Composable
private fun ComposerMicButton(
    expandFraction: Float,
    micScale: Float,
    micInteraction: MutableInteractionSource,
    onMicClick: (() -> Unit)?,
) {
    val colors = OpuixTheme.colors
    val controlPillBg = if (colors.isDark) Color(0xFF2A2A29) else Color(0xFFF5F7F4)
    Box(
        modifier = Modifier
            .size(36.dp)
            .graphicsLayer {
                scaleX = micScale
                scaleY = micScale
            }
            .clip(OpuixTheme.shapes.circle)
            .clickable(
                interactionSource = micInteraction,
                indication = null,
                enabled = onMicClick != null,
                role = Role.Button,
                onClick = { onMicClick?.invoke() },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(OpuixTheme.shapes.circle)
                .background(
                    controlPillBg.copy(alpha = expandFraction.coerceIn(0f, 1f)),
                    OpuixTheme.shapes.circle,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = OpuixIcons.Microphone,
                contentDescription = "Speech input",
                size = 19.dp,
                tint = colors.textPrimary,
            )
        }
    }
}

@Composable
private fun ComposerPrimaryButton(
    mode: ComposerPrimaryMode,
    scale: Float,
    interactionSource: MutableInteractionSource,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = OpuixTheme.colors
    Box(
        modifier = Modifier
            .size(36.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(OpuixTheme.shapes.circle)
            .background(colors.surfaceInverse, OpuixTheme.shapes.circle)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = mode,
            transitionSpec = { OpuixMotion.expressivePopTransform() },
            label = "composerActionIcon",
        ) { currentMode ->
            when (currentMode) {
                ComposerPrimaryMode.Stop -> Icon(
                    imageVector = OpuixIcons.StopFilled,
                    contentDescription = "Stop generating",
                    size = 14.dp,
                    tint = colors.textOnInverse,
                )
                ComposerPrimaryMode.Send -> Icon(
                    imageVector = OpuixIcons.ArrowUp,
                    contentDescription = "Send",
                    size = 20.dp,
                    tint = colors.textOnInverse,
                )
                ComposerPrimaryMode.Voice -> Icon(
                    imageVector = OpuixIcons.VoiceWaveform,
                    contentDescription = "Voice mode",
                    size = 20.dp,
                    tint = colors.textOnInverse,
                )
            }
        }
    }
}

/**
 * Wide radial Gaussian elliptical ambient glow dome + lower vertical edge glows rising from
 * the bottom edge of a sheet during Live Voice mode.
 * - Fades smoothly to `0%` when [isMuted] is `true`.
 * - Morphs smoothly from cool slate-blue (`#4A7EC7`) while listening to warm terracotta
 *   (`#C96A42`) bottom + lower vertical edge glows when [isAssistantSpeaking] is `true`.
 */
@Composable
fun VoiceAmbientGlowOverlay(
    visible: Boolean,
    audioLevel: Float,
    isMuted: Boolean = false,
    modifier: Modifier = Modifier,
    isAssistantSpeaking: Boolean = false,
) {
    val colors = OpuixTheme.colors
    val visibilityAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(320, easing = OpuixMotion.EaseOut),
        label = "voiceAmbientVisibility",
    )
    if (!visible && visibilityAlpha <= 0.005f) return

    val smoothedLevel by animateFloatAsState(
        targetValue = if (isMuted || !visible) 0f else audioLevel.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = 0.85f,
            stiffness = 260f,
            visibilityThreshold = OpuixMotion.FineVisibilityThreshold,
        ),
        label = "voiceAmbientLevel",
    )
    val muteOpacity by animateFloatAsState(
        targetValue = if (isMuted) 0f else 1f,
        animationSpec = tween(260, easing = OpuixMotion.EaseOut),
        label = "voiceAmbientMuteAlpha",
    )
    val speakingBlend by animateFloatAsState(
        targetValue = if (isAssistantSpeaking && !isMuted) 1f else 0f,
        animationSpec = tween(420, easing = OpuixMotion.EaseOut),
        label = "voiceAssistantSpeakingBlend",
    )
    val breathTransition = rememberInfiniteTransition(label = "voiceAmbientBreath")
    val idleBreath by breathTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "voiceAmbientBreathPhase",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val totalAlpha = (visibilityAlpha * muteOpacity).coerceIn(0f, 1f)
        if (totalAlpha <= 0.005f) return@Canvas

        val level = smoothedLevel.coerceIn(0f, 1f)
        val speakingLift = speakingBlend * (0.18f + 0.14f * idleBreath)
        val effectiveEnergy = (level + speakingLift).coerceIn(0f, 1f)
        val breathBonus = idleBreath

        // Cool slate-blue (#4A7EC7) <-> Warm terracotta (#C96A42) morph
        val blueCore = Color(0xFF4A7EC7)
        val terraCore = Color(0xFFC96A42)
        val coreColor = lerpColor(blueCore, terraCore, speakingBlend)

        val midColor = if (colors.isDark) {
            lerpColor(Color(0xFF28558F), Color(0xFF8B4326), speakingBlend)
        } else {
            lerpColor(Color(0xFF93B8E0), Color(0xFFE09F81), speakingBlend)
        }
        val outerColor = lerpColor(Color(0xFFD2E2F3), Color(0xFFF3D5C6), speakingBlend)

        // 1. Bottom elliptical dome
        val cx = 0.50f * w
        val cy = h + 16.dp.toPx()
        val rx = (w * 0.80f).coerceAtLeast(1f)
        val ryDp = 175f + 108f * effectiveEnergy + 16f * breathBonus
        val ry = ryDp.dp.toPx().coerceAtLeast(1f)
        val center = Offset(cx, cy)

        val bottomBrush = if (colors.isDark) {
            Brush.radialGradient(
                colorStops = arrayOf(
                    0.00f to coreColor.copy(
                        alpha = ((0.44f + 0.32f * effectiveEnergy + 0.05f * breathBonus) * totalAlpha).coerceIn(0f, 1f),
                    ),
                    0.50f to midColor.copy(
                        alpha = ((0.24f + 0.10f * speakingBlend) * totalAlpha).coerceIn(0f, 1f),
                    ),
                    1.00f to Color.Transparent,
                ),
                center = center,
                radius = rx,
            )
        } else {
            Brush.radialGradient(
                colorStops = arrayOf(
                    0.00f to coreColor.copy(
                        alpha = ((0.48f + 0.30f * effectiveEnergy + 0.05f * breathBonus) * totalAlpha).coerceIn(0f, 1f),
                    ),
                    0.44f to midColor.copy(
                        alpha = ((0.34f + 0.20f * effectiveEnergy) * totalAlpha).coerceIn(0f, 1f),
                    ),
                    0.76f to outerColor.copy(
                        alpha = (0.16f * totalAlpha).coerceIn(0f, 1f),
                    ),
                    1.00f to Color.Transparent,
                ),
                center = center,
                radius = rx,
            )
        }

        scale(scaleX = 1f, scaleY = ry / rx, pivot = center) {
            drawCircle(
                brush = bottomBrush,
                radius = rx,
                center = center,
            )
        }

        // 2. Lower vertical edge glows (left & right sheet edges, enriched when assistant speaks)
        val edgeRadiusX = (w * 0.26f).coerceAtLeast(1f)
        val edgeRadiusY = (h * (0.34f + 0.12f * speakingBlend + 0.06f * effectiveEnergy)).coerceAtLeast(1f)
        val edgeY = h * 0.84f
        val edgePeakAlpha = ((0.14f + 0.22f * speakingBlend + 0.10f * effectiveEnergy) * totalAlpha)
            .coerceIn(0f, 0.55f)
        if (edgePeakAlpha > 0.005f) {
            val leftCenter = Offset(0f, edgeY)
            val leftBrush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.00f to coreColor.copy(alpha = edgePeakAlpha),
                    0.55f to midColor.copy(alpha = edgePeakAlpha * 0.45f),
                    1.00f to Color.Transparent,
                ),
                center = leftCenter,
                radius = edgeRadiusX,
            )
            scale(scaleX = 1f, scaleY = edgeRadiusY / edgeRadiusX, pivot = leftCenter) {
                drawCircle(brush = leftBrush, radius = edgeRadiusX, center = leftCenter)
            }

            val rightCenter = Offset(w, edgeY)
            val rightBrush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.00f to coreColor.copy(alpha = edgePeakAlpha),
                    0.55f to midColor.copy(alpha = edgePeakAlpha * 0.45f),
                    1.00f to Color.Transparent,
                ),
                center = rightCenter,
                radius = edgeRadiusX,
            )
            scale(scaleX = 1f, scaleY = edgeRadiusY / edgeRadiusX, pivot = rightCenter) {
                drawCircle(brush = rightBrush, radius = edgeRadiusX, center = rightCenter)
            }
        }
    }
}

/**
 * Two-tier in-place Voice Mode bottom dock designed for seamless `ComposerBar <-> VoiceDockControls`
 * morphing inside [RaisedSheetScaffold]'s `floatingOverlay` slot:
 * - Frosted translucent glass non-destructive controls (`Mic`, `+`, `Model`, `Speaker`) letting
 *   [VoiceAmbientGlowOverlay] shine gently through behind them.
 * - Optional italic [interimCaption] live STT line above the center orb.
 * - Upper centered `64dp` Mic orb (solid coral-red `#D9534F` with white `MicOff` when muted,
 *   rotating `90°` `20dp` arc spinner when [isConnecting], fades to `0f` when [hideCenterMic]).
 * - Lower row: `[ 48dp + | Model ⌄⌃ pill ]` on the left and `[ 48dp Speaker | Solid #141413 × ]`
 *   on the right (speaker muted tints ONLY the icon `#E05A55` on neutral container).
 */
@Composable
fun VoiceDockControls(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    isMuted: Boolean = false,
    onMuteToggle: (() -> Unit)? = null,
    modelLabel: String? = null,
    onModelClick: (() -> Unit)? = null,
    onAttachClick: (() -> Unit)? = null,
    isSpeakerMuted: Boolean = false,
    onSpeakerToggle: (() -> Unit)? = null,
    isConnecting: Boolean = false,
    hideCenterMic: Boolean = false,
    interimCaption: String? = null,
) {
    val colors = OpuixTheme.colors
    val controlBg = if (colors.isDark) {
        Color(0xFF2A2A2C).copy(alpha = 0.76f)
    } else {
        Color.White.copy(alpha = 0.72f)
    }
    val controlBorder = if (colors.isDark) Color(0x38FFFFFF) else Color(0x22141413)
    val closeFill = if (colors.isDark) colors.surfaceInverse else Color(0xFF141413)
    val coralMutedFill = Color(0xFFD9534F)
    val speakerMutedIconTint = Color(0xFFE05A55)

    val centerMicAlpha by animateFloatAsState(
        targetValue = if (hideCenterMic) 0f else 1f,
        animationSpec = tween(160, easing = OpuixMotion.EaseOut),
        label = "voiceCenterMicAlpha",
    )

    val micInteraction = remember { MutableInteractionSource() }
    val micPressed by micInteraction.collectIsPressedAsState()
    val micScale by animateFloatAsState(
        targetValue = if (micPressed && !hideCenterMic) OpuixMotion.PressScaleIcon else 1f,
        animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
    )
    val showMutedRedOrb = isMuted && !isConnecting
    val micBg by animateColorAsState(
        targetValue = if (showMutedRedOrb) coralMutedFill else controlBg,
        animationSpec = OpuixMotion.springFastEffects(),
    )
    val micBorder by animateColorAsState(
        targetValue = if (showMutedRedOrb) Color.Transparent else controlBorder,
        animationSpec = OpuixMotion.springFastEffects(),
    )
    val micTint by animateColorAsState(
        targetValue = if (showMutedRedOrb) Color.White else colors.textPrimary,
        animationSpec = OpuixMotion.springFastEffects(),
    )

    val attachInteraction = remember { MutableInteractionSource() }
    val attachPressed by attachInteraction.collectIsPressedAsState()
    val attachScale by animateFloatAsState(
        targetValue = if (attachPressed) OpuixMotion.PressScaleIcon else 1f,
        animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
    )

    val speakerInteraction = remember { MutableInteractionSource() }
    val speakerPressed by speakerInteraction.collectIsPressedAsState()
    val speakerScale by animateFloatAsState(
        targetValue = if (speakerPressed) OpuixMotion.PressScaleIcon else 1f,
        animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
    )
    val speakerTint by animateColorAsState(
        targetValue = if (isSpeakerMuted) speakerMutedIconTint else colors.textPrimary,
        animationSpec = OpuixMotion.springFastEffects(),
        label = "voiceSpeakerTint",
    )

    val closeInteraction = remember { MutableInteractionSource() }
    val closePressed by closeInteraction.collectIsPressedAsState()
    val closeScale by animateFloatAsState(
        targetValue = if (closePressed) 0.90f else 1f,
        animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
    )

    Box(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Optional live italic interim STT caption above the center orb
            AnimatedVisibility(
                visible = !interimCaption.isNullOrBlank() && !hideCenterMic,
                enter = fadeIn(tween(160, easing = OpuixMotion.EaseOut)),
                exit = fadeOut(tween(140, easing = OpuixMotion.EaseExit)),
            ) {
                if (!interimCaption.isNullOrBlank()) {
                    Text(
                        text = interimCaption,
                        style = OpuixTheme.typography.bodyMedium.copy(
                            fontSize = 15.sp,
                            fontStyle = FontStyle.Italic,
                        ),
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    )
                }
            }

            // Upper centered 64dp orb (solid #D9534F coral-red with white MicOff when muted,
            // rotating 90° 20dp arc spinner when connecting, fades to 0 when hideCenterMic)
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .graphicsLayer {
                        scaleX = micScale
                        scaleY = micScale
                        alpha = centerMicAlpha
                    }
                    .clip(OpuixTheme.shapes.circle)
                    .background(micBg, OpuixTheme.shapes.circle)
                    .border(1.dp, micBorder, OpuixTheme.shapes.circle)
                    .clickable(
                        interactionSource = micInteraction,
                        indication = null,
                        enabled = !hideCenterMic && !isConnecting && onMuteToggle != null,
                        role = Role.Button,
                        onClick = { onMuteToggle?.invoke() },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (isConnecting) {
                    val spinTransition = rememberInfiniteTransition(label = "voiceOrbConnectingSpin")
                    val spinAngle by spinTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = 360f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 850, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart,
                        ),
                        label = "voiceOrbConnectingAngle",
                    )
                    Canvas(modifier = Modifier.size(20.dp)) {
                        drawArc(
                            color = micTint,
                            startAngle = spinAngle,
                            sweepAngle = 90f,
                            useCenter = false,
                            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }
                } else {
                    Icon(
                        imageVector = if (isMuted) OpuixIcons.MicrophoneSlash else OpuixIcons.Microphone,
                        contentDescription = if (isMuted) "Unmute microphone" else "Mute microphone",
                        size = 26.dp,
                        tint = micTint,
                    )
                }
            }

            // Lower row: [ 48dp + | Model ⌄⌃ pill ] left and [ 48dp Speaker | Solid #141413 × ] right
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .graphicsLayer {
                                scaleX = attachScale
                                scaleY = attachScale
                            }
                            .clip(OpuixTheme.shapes.circle)
                            .background(controlBg, OpuixTheme.shapes.circle)
                            .border(1.dp, controlBorder, OpuixTheme.shapes.circle)
                            .clickable(
                                interactionSource = attachInteraction,
                                indication = null,
                                enabled = onAttachClick != null,
                                role = Role.Button,
                                onClick = { onAttachClick?.invoke() },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = OpuixIcons.Add,
                            contentDescription = "Add",
                            size = 20.dp,
                            tint = colors.textPrimary,
                        )
                    }
                    if (!modelLabel.isNullOrBlank()) {
                        val chevronTint = colors.textTertiary
                        Row(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(OpuixTheme.shapes.pill)
                                .background(controlBg, OpuixTheme.shapes.pill)
                                .border(1.dp, controlBorder, OpuixTheme.shapes.pill)
                                .clickable(
                                    enabled = onModelClick != null,
                                    role = Role.Button,
                                    onClick = { onModelClick?.invoke() },
                                )
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = modelLabel,
                                style = OpuixTheme.typography.button,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            // Crisp dual up/down chevron (`⌃⌄`)
                            Canvas(modifier = Modifier.size(width = 10.dp, height = 14.dp)) {
                                val stroke = Stroke(
                                    width = 1.4.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round,
                                )
                                val cx = size.width / 2f
                                val halfW = size.width * 0.34f
                                val upPath = Path().apply {
                                    moveTo(cx - halfW, size.height * 0.38f)
                                    lineTo(cx, size.height * 0.16f)
                                    lineTo(cx + halfW, size.height * 0.38f)
                                }
                                val downPath = Path().apply {
                                    moveTo(cx - halfW, size.height * 0.62f)
                                    lineTo(cx, size.height * 0.84f)
                                    lineTo(cx + halfW, size.height * 0.62f)
                                }
                                drawPath(upPath, color = chevronTint, style = stroke)
                                drawPath(downPath, color = chevronTint, style = stroke)
                            }
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .graphicsLayer {
                                scaleX = speakerScale
                                scaleY = speakerScale
                            }
                            .clip(OpuixTheme.shapes.circle)
                            .background(controlBg, OpuixTheme.shapes.circle)
                            .border(1.dp, controlBorder, OpuixTheme.shapes.circle)
                            .clickable(
                                interactionSource = speakerInteraction,
                                indication = null,
                                enabled = onSpeakerToggle != null,
                                role = Role.Button,
                                onClick = { onSpeakerToggle?.invoke() },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isSpeakerMuted) OpuixIcons.VolumeSlash else OpuixIcons.VolumeHigh,
                            contentDescription = if (isSpeakerMuted) "Unmute speaker" else "Mute speaker",
                            size = 20.dp,
                            tint = speakerTint,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .graphicsLayer {
                                scaleX = closeScale
                                scaleY = closeScale
                            }
                            .clip(OpuixTheme.shapes.circle)
                            .background(closeFill, OpuixTheme.shapes.circle)
                            .clickable(
                                interactionSource = closeInteraction,
                                indication = null,
                                role = Role.Button,
                                onClick = onClose,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = OpuixIcons.Close,
                            contentDescription = "End voice mode",
                            size = 20.dp,
                            tint = colors.textOnInverse,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Full-screen theme-matched Voice Mode screen built on the signature `#EFEFEF` / `#0B0B0B` frame
 * + pinned `28dp` rounded-top `RaisedSheet`:
 * - Top-right single circular Settings gear (`⚙`).
 * - Centered terracotta [OpuixIcons.OpuixSpark] (`52dp`) + editorial serif status headline.
 * - Soft pulsing pale-blue ambient mist rising along the sheet bottom.
 * - 2-tier bottom dock: centered `64dp` Mic circle above `[ + | Model ] ... [ Speaker | Close × ]`.
 */
@Composable
fun VoiceModeOverlay(
    visible: Boolean,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    statusText: String = "Hold tight, connecting...",
    isMuted: Boolean = false,
    onMuteToggle: (() -> Unit)? = null,
    isSpeaking: Boolean = false,
    onSettingsClick: (() -> Unit)? = null,
    modelLabel: String? = null,
    onModelClick: (() -> Unit)? = null,
    onAttachClick: (() -> Unit)? = null,
    onSpeakerToggle: (() -> Unit)? = null,
    isSpeakerMuted: Boolean = false,
) {
    val colors = OpuixTheme.colors
    val sheetShape = OpuixTheme.shapes.raisedSheetTop
    val topHairline = colors.sheetTopHairline

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(OpuixMotion.DurationEnter, easing = OpuixMotion.EaseOut)) +
            slideInVertically(tween(OpuixMotion.DurationScreen, easing = OpuixMotion.EaseEmphasizedDecelerate)) { it / 16 },
        exit = fadeOut(tween(OpuixMotion.DurationShort, easing = OpuixMotion.EaseExit)) +
            slideOutVertically(tween(OpuixMotion.DurationShort, easing = OpuixMotion.EaseExit)) { it / 20 },
        modifier = modifier,
    ) {
        val transition = rememberInfiniteTransition(label = "voiceAmbient")
        val sparkScale by transition.animateFloat(
            initialValue = 0.96f,
            targetValue = if (isMuted) 0.98f else if (isSpeaking) 1.09f else 1.04f,
            animationSpec = infiniteRepeatable(
                animation = tween(if (isSpeaking) 750 else 1500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "sparkScale",
        )
        val mistAlpha by transition.animateFloat(
            initialValue = 0.25f,
            targetValue = if (isMuted) 0.14f else if (isSpeaking) 0.62f else 0.44f,
            animationSpec = infiniteRepeatable(
                animation = tween(if (isSpeaking) 900 else 1700, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "mistAlpha",
        )
        val glowColor = if (colors.isDark) Color(0xFF3E6C9E) else Color(0xFF9EC5EE)
        val controlBg = if (colors.isDark) Color(0xFF212120) else colors.white
        val controlBorder = if (colors.isDark) Color(0x28FFFFFF) else colors.border

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.bg)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
        ) {
            // Top chrome bar matching exact Chat/Projects pinned seam
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = OpuixTheme.spacing.chromeHorizontal, vertical = 10.dp)
                    .height(48.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(Modifier.weight(1f))
                if (onSettingsClick != null) {
                    CircularIconButton(
                        icon = OpuixIcons.SettingsGear,
                        contentDescription = "Settings",
                        onClick = onSettingsClick,
                    )
                }
            }

            // Pinned 28dp rounded RaisedSheet
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(sheetShape)
                    .background(colors.surfaceSheet, sheetShape)
                    .drawWithContent {
                        drawContent()
                        val r = 28.dp.toPx()
                        val strokePx = 0.75.dp.toPx()
                        val half = strokePx / 2f
                        val path = Path().apply {
                            moveTo(half, r)
                            arcTo(
                                rect = Rect(half, half, r * 2f - half, r * 2f - half),
                                startAngleDegrees = 180f,
                                sweepAngleDegrees = 90f,
                                forceMoveTo = false,
                            )
                            lineTo(size.width - r, half)
                            arcTo(
                                rect = Rect(size.width - r * 2f + half, half, size.width - half, r * 2f - half),
                                startAngleDegrees = 270f,
                                sweepAngleDegrees = 90f,
                                forceMoveTo = false,
                            )
                        }
                        drawPath(path = path, color = topHairline, style = Stroke(width = strokePx))
                    },
            ) {
                // Soft pulsing ambient glow mist along sheet bottom
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(220.dp)
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                1f to glowColor.copy(alpha = mistAlpha),
                            ),
                        ),
                )

                // Center brand spark & editorial serif status
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 32.dp)
                        .padding(bottom = 110.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = OpuixIcons.OpuixSpark,
                        contentDescription = null,
                        size = 52.dp,
                        tint = colors.accent,
                        modifier = Modifier.graphicsLayer {
                            scaleX = sparkScale
                            scaleY = sparkScale
                        },
                    )
                    Spacer(Modifier.height(22.dp))
                    Text(
                        text = statusText,
                        style = OpuixTheme.typography.displaySerif,
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                    )
                }

                // 2-tier Voice dock at bottom
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    // Upper centered 64dp white hairline-bordered Mic circle
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .shadow(elevation = if (colors.isDark) 4.dp else 10.dp, shape = OpuixTheme.shapes.circle, ambientColor = colors.shadow, spotColor = colors.shadow)
                            .clip(OpuixTheme.shapes.circle)
                            .background(if (isMuted) colors.errorContainer else controlBg, OpuixTheme.shapes.circle)
                            .border(1.dp, if (isMuted) colors.error.copy(alpha = 0.4f) else controlBorder, OpuixTheme.shapes.circle)
                            .clickable(
                                enabled = onMuteToggle != null,
                                role = Role.Button,
                                onClick = { onMuteToggle?.invoke() },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isMuted) OpuixIcons.MicrophoneSlash else OpuixIcons.Microphone,
                            contentDescription = if (isMuted) "Unmute microphone" else "Mute microphone",
                            size = 26.dp,
                            tint = if (isMuted) colors.error else colors.textPrimary,
                        )
                    }

                    // Lower row: [ + | Model ] left and [ Speaker | Solid Close × ] right
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(OpuixTheme.shapes.circle)
                                    .background(controlBg, OpuixTheme.shapes.circle)
                                    .border(1.dp, controlBorder, OpuixTheme.shapes.circle)
                                    .clickable(
                                        enabled = onAttachClick != null,
                                        role = Role.Button,
                                        onClick = { onAttachClick?.invoke() },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = OpuixIcons.Add,
                                    contentDescription = "Add",
                                    size = 20.dp,
                                    tint = colors.textPrimary,
                                )
                            }
                            if (!modelLabel.isNullOrBlank()) {
                                Row(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(OpuixTheme.shapes.pill)
                                        .background(controlBg, OpuixTheme.shapes.pill)
                                        .border(1.dp, controlBorder, OpuixTheme.shapes.pill)
                                        .clickable(
                                            enabled = onModelClick != null,
                                            role = Role.Button,
                                            onClick = { onModelClick?.invoke() },
                                        )
                                        .padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = modelLabel,
                                        style = OpuixTheme.typography.button,
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                    )
                                    Icon(
                                        imageVector = OpuixIcons.CaretDown,
                                        contentDescription = null,
                                        size = 14.dp,
                                        tint = colors.textTertiary,
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.weight(1f))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(OpuixTheme.shapes.circle)
                                    .background(controlBg, OpuixTheme.shapes.circle)
                                    .border(1.dp, controlBorder, OpuixTheme.shapes.circle)
                                    .clickable(
                                        enabled = onSpeakerToggle != null,
                                        role = Role.Button,
                                        onClick = { onSpeakerToggle?.invoke() },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (isSpeakerMuted) OpuixIcons.VolumeSlash else OpuixIcons.VolumeHigh,
                                    contentDescription = if (isSpeakerMuted) "Unmute speaker" else "Mute speaker",
                                    size = 20.dp,
                                    tint = colors.textPrimary,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(OpuixTheme.shapes.circle)
                                    .background(colors.surfaceInverse, OpuixTheme.shapes.circle)
                                    .clickable(role = Role.Button, onClick = onClose),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = OpuixIcons.Close,
                                    contentDescription = "End voice mode",
                                    size = 20.dp,
                                    tint = colors.textOnInverse,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Extended pill FAB (`44dp` high, inverse solid monochrome `#181818` / `#F0EFEC`).
 */
@Composable
fun ExtendedFab(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpuixTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) OpuixMotion.PressScaleDefault else 1f,
        animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
    )

    Surface(
        modifier = modifier
            .height(44.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = OpuixTheme.shapes.pill,
        color = colors.surfaceInverse,
        contentColor = colors.textOnInverse,
        onClick = onClick,
        interactionSource = interactionSource,
        role = Role.Button,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = icon,
                size = 18.dp,
                tint = colors.textOnInverse,
            )
            Text(
                text = text,
                style = OpuixTheme.typography.button.copy(fontWeight = OpuixFontWeights.Emphasized),
                color = colors.textOnInverse,
                maxLines = 1,
            )
        }
    }
}

/**
 * Depth navigation drawer: slides an `86.8%`-wide panel (`#F3F3F0` / `#151515`) with `24dp`
 * rounded right corners from the start edge while uniformly center-scaling (`0.921f` phone /
 * `0.96f` tablet) and rounding (`26dp` reaching full at `33%` progress) the main screen into a
 * floating card against a `#9C9E9B` (light) / `#000000` (dark) recessed depth backdrop, with
 * quadratic `0.21f` light / `0.32f` dark scrim, live predictive-back retreat, and velocity-aware fling.
 */
@Composable
fun DepthNavigationDrawer(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    drawerContent: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    gesturesEnabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colors = OpuixTheme.colors
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val progressAnim = remember { Animatable(if (isOpen) 1f else 0f) }
    var predictiveActive by remember { mutableStateOf(false) }
    var skipNextCloseAnim by remember { mutableStateOf(false) }
    var cancelRecoveryJob by remember { mutableStateOf<Job?>(null) }

    OpuixPredictiveBackHandler(
        enabled = isOpen && gesturesEnabled,
        onProgress = { event ->
            if (event != null) {
                cancelRecoveryJob?.cancel()
                predictiveActive = true
                skipNextCloseAnim = false
                val scrubbedProgress = (1f - event.progress * 0.88f).coerceIn(0.06f, 1f)
                scope.launch {
                    progressAnim.snapTo(scrubbedProgress)
                }
            } else {
                val wasActive = predictiveActive
                predictiveActive = false
                if (wasActive && isOpen) {
                    cancelRecoveryJob?.cancel()
                    cancelRecoveryJob = scope.launch {
                        progressAnim.animateTo(
                            targetValue = 1f,
                            animationSpec = OpuixMotion.springFastSpatialNoBounce(
                                OpuixMotion.FineVisibilityThreshold,
                            ),
                        )
                    }
                }
            }
        },
        onBack = {
            predictiveActive = false
            skipNextCloseAnim = true
            cancelRecoveryJob?.cancel()
            onDismiss()
            scope.launch {
                progressAnim.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(
                        durationMillis = 180,
                        easing = OpuixMotion.EaseEmphasizedDecelerate,
                    ),
                )
            }
        },
    )

    LaunchedEffect(isOpen) {
        if (predictiveActive) return@LaunchedEffect
        if (!isOpen && skipNextCloseAnim) {
            skipNextCloseAnim = false
            return@LaunchedEffect
        }
        skipNextCloseAnim = false
        progressAnim.animateTo(
            targetValue = if (isOpen) 1f else 0f,
            animationSpec = tween(
                durationMillis = if (isOpen) 280 else 240,
                easing = OpuixMotion.EaseEmphasizedDecelerate,
            ),
        )
    }
    val progress = progressAnim.value
    val recessedBackdrop = if (colors.isDark) Color(0xFF000000) else Color(0xFF9C9E9B)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(if (progress > 0.005f) recessedBackdrop else colors.bg),
    ) {
        val drawerWidthDp = if (maxWidth >= 600.dp) 360.dp else (maxWidth * 0.87f).coerceAtMost(320.dp)
        val drawerWidthPx = with(density) { drawerWidthDp.toPx() }
        val flingVelocityPx = with(density) { 450.dp.toPx() }
        val targetScale = if (maxWidth >= 600.dp) 0.970f else 0.915f
        val cardScale = 1f - (1f - targetScale) * progress
        val cardRadius = (26f * (3f * progress).coerceAtMost(1f)).dp
        val cardShape = RoundedCornerShape(cardRadius)
        val maxScrimAlpha = if (colors.isDark) 0.32f else 0.21f
        val scrimAlpha = (1f - (1f - progress) * (1f - progress)) * maxScrimAlpha

        val dragToCloseMod = if (gesturesEnabled && isOpen && drawerWidthPx > 0f) {
            Modifier.pointerInput(drawerWidthPx, isOpen) {
                val velocityTracker = VelocityTracker()
                detectHorizontalDragGestures(
                    onDragStart = {
                        velocityTracker.resetTracking()
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        velocityTracker.addPosition(change.uptimeMillis, change.position)
                        scope.launch {
                            progressAnim.snapTo(
                                (progressAnim.value + dragAmount / drawerWidthPx).coerceIn(0f, 1f),
                            )
                        }
                    },
                    onDragEnd = {
                        val vx = velocityTracker.calculateVelocity().x
                        val shouldClose = when {
                            vx < -flingVelocityPx -> true
                            vx > flingVelocityPx -> false
                            else -> progressAnim.value < 0.62f
                        }
                        if (shouldClose) {
                            onDismiss()
                        }
                        scope.launch {
                            progressAnim.animateTo(
                                targetValue = if (shouldClose) 0f else 1f,
                                animationSpec = OpuixMotion.springFastSpatialNoBounce(
                                    OpuixMotion.FineVisibilityThreshold,
                                ),
                                initialVelocity = vx / drawerWidthPx,
                            )
                        }
                    },
                    onDragCancel = {
                        scope.launch {
                            progressAnim.animateTo(
                                targetValue = 1f,
                                animationSpec = OpuixMotion.springFastSpatialNoBounce(
                                    OpuixMotion.FineVisibilityThreshold,
                                ),
                            )
                        }
                    },
                )
            }
        } else {
            Modifier
        }

        // Main screen scaled into a floating rounded card when drawer opens
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = cardScale
                    scaleY = cardScale
                    translationX = 0f
                    transformOrigin = TransformOrigin(0.5f, 0.5f)
                    shape = cardShape
                    clip = progress > 0.005f
                }
                .then(
                    if (progress > 0.005f) {
                        if (colors.isDark) {
                            Modifier.border(
                                1.dp,
                                colors.border.copy(alpha = colors.border.alpha * progress),
                                cardShape,
                            )
                        } else {
                            Modifier.border(
                                0.5.dp,
                                Color.Black.copy(alpha = 0.06f * progress),
                                cardShape,
                            )
                        }
                    } else {
                        Modifier
                    },
                ),
        ) {
            content()
            if (progress > 0.005f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = scrimAlpha))
                        .then(dragToCloseMod)
                        .then(
                            if (isOpen) {
                                Modifier.clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = onDismiss,
                                )
                            } else {
                                Modifier
                            },
                        ),
                )
            }
        }

        // Slide-over drawer panel with rounded right corners
        if (progress > 0.005f) {
            val drawerShape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp)
            Column(
                modifier = Modifier
                    .width(drawerWidthDp)
                    .fillMaxHeight()
                    .offset { IntOffset((-drawerWidthPx * (1f - progress)).roundToInt(), 0) }
                    .shadow(
                        elevation = if (colors.isDark) 4.dp else 8.dp,
                        shape = drawerShape,
                        ambientColor = colors.shadow,
                        spotColor = colors.shadow,
                    )
                    .clip(drawerShape)
                    .background(colors.surfaceDrawer, drawerShape)
                    .then(dragToCloseMod)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Start))
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                content = drawerContent,
            )
        }
    }
}
