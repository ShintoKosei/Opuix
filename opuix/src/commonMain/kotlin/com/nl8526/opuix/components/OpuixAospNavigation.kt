package com.nl8526.opuix.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.nl8526.opuix.platform.OpuixBackEvent
import com.nl8526.opuix.platform.OpuixBackHandler
import com.nl8526.opuix.platform.OpuixPredictiveBackHandler
import com.nl8526.opuix.theme.OpuixMotion
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield

@Stable
enum class OpuixAospTransitionStyle {
    /** Calibrated AOSP inward-shrink card (1.0 -> 0.88 predictive, seamless commit pop). */
    InwardShrink,
    /** AOSP WM Shell Cross-Activity (96dp dual-layer FastOutExtraSlowIn + predictive edge-hug card). */
    CrossActivity,
    /** Full-width horizontal Shared-Axis X slide with -25% covered parallax. */
    SharedAxisSlide,
    /** Shared-Axis Z depth zoom (0.86 <-> 1.0 <-> 1.08). */
    SharedAxisZ,
    /** Bottom-up vertical modal sheet page transition over a 0.95 recessed base layer. */
    BottomUpModal,
}

private enum class NavTransitionMode {
    Idle,
    PredictiveSwipe,
    PredictiveCancel,
    SwipeCommitPop,
    ButtonPop,
    Push,
}

internal data class AospTransitionFrame(
    val overScale: Float = 1f,
    val overAlpha: Float = 1f,
    val overCornerDp: Float = 0f,
    val overOffsetXDp: Float = 0f,
    val overOffsetXFraction: Float = 0f,
    val overOffsetYFraction: Float = 0f,
    val overShadowDp: Float = 0f,
    val overPivotX: Float = 0.5f,
    val underScale: Float = 1f,
    val underAlpha: Float = 1f,
    val underOffsetXDp: Float = 0f,
    val underOffsetXFraction: Float = 0f,
    val underScrimAlpha: Float = 0f,
)

internal data class PredictiveSwipeSnapshot(
    val startScale: Float = 1f,
    val startCornerDp: Float = 0f,
    val startOffsetXDp: Float = 0f,
    val startOffsetXFraction: Float = 0f,
    val startOffsetYFraction: Float = 0f,
    val startShadowDp: Float = 0f,
    val startUnderScale: Float = 0.94f,
    val startUnderOffsetXDp: Float = 0f,
    val startUnderOffsetXFraction: Float = 0f,
    val startUnderScrimAlpha: Float = 0.24f,
)

internal const val AospSwipeCommitPopDurationMs = 200
internal const val AospButtonPopDurationMs = 230
internal const val AospPushDurationMs = 250
internal const val AospPredictiveCancelDurationMs = 180

private const val CrossActivityDurationMs = 450
private const val CrossActivityDriftDp = 96f
private const val SharedAxisXDriftDp = 30f
private val SharedAxisXEasing: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

private val FastOutExtraSlowIn: Easing = run {
    val knotX = 0.166666f
    val knotY = 0.4f
    val first = CubicBezierEasing(0.05f / knotX, 0f, 0.133333f / knotX, 0.06f / knotY)
    val second = CubicBezierEasing(
        (0.208333f - knotX) / (1f - knotX),
        (0.82f - knotY) / (1f - knotY),
        (0.25f - knotX) / (1f - knotX),
        (1f - knotY) / (1f - knotY),
    )
    Easing { fraction ->
        val f = fraction.coerceIn(0f, 1f)
        if (f < knotX) {
            knotY * first.transform(f / knotX)
        } else {
            knotY + (1f - knotY) * second.transform((f - knotX) / (1f - knotX))
        }
    }
}

private val BackGestureEasing: Easing = CubicBezierEasing(0.1f, 0.1f, 0f, 1f)

private fun lerpF(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction

private fun crossActivityBounceMultiplier(linearT: Float): Float {
    val elapsedSec = linearT.coerceIn(0f, 1f) * (CrossActivityDurationMs / 1000f)
    val stiffness = 200f
    val damping = 0.75f
    val omega = sqrt(stiffness)
    val omegaD = omega * sqrt(1f - damping * damping)
    val overlay = -(180f / omegaD) * exp(-damping * omega * elapsedSec) * sin(omegaD * elapsedSec)
    return ((100f + overlay) / 100f).coerceIn(0.95f, 1f)
}

internal fun computePredictiveSwipeFrame(
    progress: Float,
    edgeSign: Float,
    style: OpuixAospTransitionStyle = OpuixAospTransitionStyle.InwardShrink,
): AospTransitionFrame {
    val p = progress.coerceIn(0f, 1f)
    return when (style) {
        OpuixAospTransitionStyle.InwardShrink -> {
            val eased = BackGestureEasing.transform(p)
            AospTransitionFrame(
                overScale = lerpF(1.0f, 0.90f, eased),
                overAlpha = 1f,
                overCornerDp = lerpF(0f, 28f, eased),
                overOffsetXDp = lerpF(0f, 16f, eased) * edgeSign,
                overShadowDp = lerpF(0f, 12f, eased),
                overPivotX = if (edgeSign >= 0f) 0.88f else 0.12f,
                underScale = lerpF(0.96f, 1.0f, eased),
                underScrimAlpha = lerpF(0.22f, 0.04f, eased),
            )
        }
        OpuixAospTransitionStyle.CrossActivity -> {
            val eased = BackGestureEasing.transform(p)
            val cardScale = lerpF(1.0f, 0.90f, eased)
            AospTransitionFrame(
                overScale = cardScale,
                overAlpha = 1f,
                overCornerDp = lerpF(0f, 28f, eased),
                overOffsetXDp = lerpF(0f, 16f, eased) * edgeSign,
                overShadowDp = lerpF(0f, 10f, eased),
                underScale = cardScale,
                underOffsetXDp = -CrossActivityDriftDp * (1f - eased * 0.2f),
                underScrimAlpha = lerpF(0.28f, 0.08f, eased),
            )
        }
        OpuixAospTransitionStyle.SharedAxisSlide -> AospTransitionFrame(
            overScale = 1f,
            overAlpha = 1f,
            overCornerDp = lerpF(0f, 28f, p),
            overOffsetXFraction = p * edgeSign,
            overShadowDp = lerpF(0f, 12f, p),
            underScale = 1f,
            underOffsetXFraction = -0.25f * (1f - p) * edgeSign,
            underAlpha = lerpF(0.92f, 1f, p),
            underScrimAlpha = lerpF(0.26f, 0f, p),
        )
        OpuixAospTransitionStyle.SharedAxisZ -> AospTransitionFrame(
            overScale = lerpF(1.0f, 0.88f, p),
            overAlpha = lerpF(1f, 0.72f, p),
            overCornerDp = lerpF(0f, 24f, p),
            overOffsetXDp = lerpF(0f, 12f, p) * edgeSign,
            overShadowDp = lerpF(0f, 10f, p),
            underScale = lerpF(1.06f, 1.0f, p),
            underScrimAlpha = lerpF(0.22f, 0f, p),
        )
        OpuixAospTransitionStyle.BottomUpModal -> AospTransitionFrame(
            overScale = lerpF(1.0f, 0.94f, p),
            overAlpha = 1f,
            overCornerDp = lerpF(0f, 28f, p),
            overOffsetYFraction = p * 0.28f,
            overShadowDp = lerpF(0f, 14f, p),
            underScale = lerpF(0.95f, 1.0f, p),
            underScrimAlpha = lerpF(0.28f, 0f, p),
        )
    }
}

internal fun capturePredictiveSwipeSnapshot(
    progress: Float,
    edgeSign: Float,
    style: OpuixAospTransitionStyle = OpuixAospTransitionStyle.InwardShrink,
): PredictiveSwipeSnapshot {
    val frame = computePredictiveSwipeFrame(progress = progress, edgeSign = edgeSign, style = style)
    return PredictiveSwipeSnapshot(
        startScale = frame.overScale,
        startCornerDp = frame.overCornerDp,
        startOffsetXDp = frame.overOffsetXDp,
        startOffsetXFraction = frame.overOffsetXFraction,
        startOffsetYFraction = frame.overOffsetYFraction,
        startShadowDp = frame.overShadowDp,
        startUnderScale = frame.underScale,
        startUnderOffsetXDp = frame.underOffsetXDp,
        startUnderOffsetXFraction = frame.underOffsetXFraction,
        startUnderScrimAlpha = frame.underScrimAlpha,
    )
}

internal fun computeSwipeCommitPopFrame(
    progress: Float,
    snapshot: PredictiveSwipeSnapshot,
    style: OpuixAospTransitionStyle = OpuixAospTransitionStyle.InwardShrink,
    edgeSign: Float = 1f,
): AospTransitionFrame {
    val t = progress.coerceIn(0f, 1f)
    return when (style) {
        OpuixAospTransitionStyle.InwardShrink -> AospTransitionFrame(
            overScale = lerpF(snapshot.startScale, 0.86f, t),
            overAlpha = (1f - t * 1.15f).coerceIn(0f, 1f),
            overCornerDp = lerpF(snapshot.startCornerDp, maxOf(snapshot.startCornerDp, 28f), t),
            overOffsetXDp = snapshot.startOffsetXDp + t * 36f * edgeSign,
            overShadowDp = lerpF(snapshot.startShadowDp, 0f, t),
            overPivotX = if (edgeSign >= 0f) 0.88f else 0.12f,
            underScale = lerpF(snapshot.startUnderScale, 1.0f, t),
            underScrimAlpha = lerpF(snapshot.startUnderScrimAlpha, 0f, t),
        )
        OpuixAospTransitionStyle.CrossActivity -> {
            val eased = FastOutExtraSlowIn.transform(t)
            val bounce = crossActivityBounceMultiplier(t)
            val grownOver = lerpF(snapshot.startScale, 1.0f, eased) * bounce
            val grownUnder = lerpF(snapshot.startUnderScale, 1.0f, eased) * bounce
            AospTransitionFrame(
                overScale = grownOver,
                overAlpha = (1f - t * 5f).coerceIn(0f, 1f),
                overCornerDp = maxOf(snapshot.startCornerDp, 28f),
                overOffsetXDp = snapshot.startOffsetXDp + eased * CrossActivityDriftDp * edgeSign,
                overShadowDp = lerpF(snapshot.startShadowDp, 0f, t),
                underScale = grownUnder,
                underOffsetXDp = lerpF(snapshot.startUnderOffsetXDp, 0f, eased),
                underScrimAlpha = lerpF(snapshot.startUnderScrimAlpha, 0f, t),
            )
        }
        OpuixAospTransitionStyle.SharedAxisSlide -> AospTransitionFrame(
            overScale = 1f,
            overAlpha = 1f,
            overCornerDp = maxOf(snapshot.startCornerDp, 28f),
            overOffsetXFraction = lerpF(snapshot.startOffsetXFraction, 1f * edgeSign, t),
            overShadowDp = lerpF(snapshot.startShadowDp, 0f, t),
            underScale = 1f,
            underOffsetXFraction = lerpF(snapshot.startUnderOffsetXFraction, 0f, t),
            underScrimAlpha = lerpF(snapshot.startUnderScrimAlpha, 0f, t),
        )
        OpuixAospTransitionStyle.SharedAxisZ -> AospTransitionFrame(
            overScale = lerpF(snapshot.startScale, 0.84f, t),
            overAlpha = lerpF(0.75f, 0f, t),
            overCornerDp = maxOf(snapshot.startCornerDp, 24f),
            overOffsetXDp = snapshot.startOffsetXDp,
            overShadowDp = lerpF(snapshot.startShadowDp, 0f, t),
            underScale = lerpF(snapshot.startUnderScale, 1.0f, t),
            underScrimAlpha = lerpF(snapshot.startUnderScrimAlpha, 0f, t),
        )
        OpuixAospTransitionStyle.BottomUpModal -> AospTransitionFrame(
            overScale = lerpF(snapshot.startScale, 1.0f, t),
            overAlpha = lerpF(1f, 0.9f, t),
            overCornerDp = maxOf(snapshot.startCornerDp, 28f),
            overOffsetYFraction = lerpF(snapshot.startOffsetYFraction, 1f, t),
            overShadowDp = lerpF(snapshot.startShadowDp, 0f, t),
            underScale = lerpF(snapshot.startUnderScale, 1.0f, t),
            underScrimAlpha = lerpF(snapshot.startUnderScrimAlpha, 0f, t),
        )
    }
}

internal fun computeButtonPopFrame(
    progress: Float,
    style: OpuixAospTransitionStyle = OpuixAospTransitionStyle.InwardShrink,
): AospTransitionFrame {
    val t = progress.coerceIn(0f, 1f)
    return when (style) {
        OpuixAospTransitionStyle.InwardShrink -> {
            val eased = SharedAxisXEasing.transform(t)
            AospTransitionFrame(
                overScale = 1f,
                overAlpha = (1f - t / 0.35f).coerceIn(0f, 1f),
                overCornerDp = 0f,
                overOffsetXDp = eased * SharedAxisXDriftDp,
                overShadowDp = 0f,
                underScale = 1f,
                underAlpha = ((t - 0.16f) / 0.74f).coerceIn(0f, 1f),
                underOffsetXDp = -(1f - eased) * SharedAxisXDriftDp,
                underScrimAlpha = 0f,
            )
        }
        OpuixAospTransitionStyle.CrossActivity -> {
            val eased = FastOutExtraSlowIn.transform(t)
            val alphaRamp = (1f - (t - 0.08f) / 0.19f).coerceIn(0f, 1f)
            AospTransitionFrame(
                overScale = 1f,
                overAlpha = alphaRamp,
                overCornerDp = 0f,
                overOffsetXDp = eased * CrossActivityDriftDp,
                overShadowDp = 0f,
                underScale = 1f,
                underOffsetXDp = -(1f - eased) * CrossActivityDriftDp,
                underScrimAlpha = 0f,
            )
        }
        OpuixAospTransitionStyle.SharedAxisSlide -> AospTransitionFrame(
            overScale = 1f,
            overAlpha = 1f,
            overCornerDp = 28f,
            overOffsetXFraction = t,
            overShadowDp = 10f * (1f - t),
            underScale = 1f,
            underOffsetXFraction = -0.25f * (1f - t),
            underAlpha = lerpF(0.92f, 1f, t),
            underScrimAlpha = lerpF(0.24f, 0f, t),
        )
        OpuixAospTransitionStyle.SharedAxisZ -> AospTransitionFrame(
            overScale = lerpF(1.0f, 0.86f, t),
            overAlpha = lerpF(1f, 0f, t),
            overCornerDp = lerpF(0f, 24f, t),
            overShadowDp = 8f * (1f - t),
            underScale = lerpF(1.08f, 1.0f, t),
            underScrimAlpha = lerpF(0.20f, 0f, t),
        )
        OpuixAospTransitionStyle.BottomUpModal -> AospTransitionFrame(
            overScale = 1f,
            overAlpha = 1f,
            overCornerDp = 28f,
            overOffsetYFraction = t,
            overShadowDp = 12f * (1f - t),
            underScale = lerpF(0.95f, 1.0f, t),
            underScrimAlpha = lerpF(0.26f, 0f, t),
        )
    }
}

internal fun computePushFrame(
    progress: Float,
    style: OpuixAospTransitionStyle = OpuixAospTransitionStyle.InwardShrink,
): AospTransitionFrame {
    val t = progress.coerceIn(0f, 1f)
    return when (style) {
        OpuixAospTransitionStyle.InwardShrink -> {
            val eased = SharedAxisXEasing.transform(t)
            AospTransitionFrame(
                overScale = 1f,
                overAlpha = ((t - 0.16f) / 0.72f).coerceIn(0f, 1f),
                overCornerDp = 0f,
                overOffsetXDp = (1f - eased) * SharedAxisXDriftDp,
                overShadowDp = 0f,
                underScale = 1f,
                underAlpha = (1f - t / 0.34f).coerceIn(0f, 1f),
                underOffsetXDp = -eased * SharedAxisXDriftDp,
                underScrimAlpha = 0f,
            )
        }
        OpuixAospTransitionStyle.CrossActivity -> {
            val eased = FastOutExtraSlowIn.transform(t)
            val alphaRamp = ((t - 0.11f) / 0.19f).coerceIn(0f, 1f)
            AospTransitionFrame(
                overScale = 1f,
                overAlpha = alphaRamp,
                overCornerDp = 0f,
                overOffsetXDp = (1f - eased) * CrossActivityDriftDp,
                overShadowDp = 0f,
                underScale = 1f,
                underOffsetXDp = -eased * CrossActivityDriftDp,
                underScrimAlpha = 0f,
            )
        }
        OpuixAospTransitionStyle.SharedAxisSlide -> AospTransitionFrame(
            overScale = 1f,
            overAlpha = 1f,
            overCornerDp = lerpF(28f, 0f, t),
            overOffsetXFraction = 1f - t,
            overShadowDp = 10f * (1f - t),
            underScale = 1f,
            underOffsetXFraction = -0.25f * t,
            underAlpha = lerpF(1f, 0.92f, t),
            underScrimAlpha = lerpF(0f, 0.24f, t),
        )
        OpuixAospTransitionStyle.SharedAxisZ -> AospTransitionFrame(
            overScale = lerpF(0.86f, 1.0f, t),
            overAlpha = lerpF(0f, 1f, t),
            overCornerDp = lerpF(24f, 0f, t),
            overShadowDp = 8f * t * (1f - t),
            underScale = lerpF(1.0f, 1.08f, t),
            underScrimAlpha = lerpF(0f, 0.20f, t),
        )
        OpuixAospTransitionStyle.BottomUpModal -> AospTransitionFrame(
            overScale = 1f,
            overAlpha = 1f,
            overCornerDp = lerpF(28f, 0f, t),
            overOffsetYFraction = 1f - t,
            overShadowDp = 12f * (1f - t),
            underScale = lerpF(1.0f, 0.95f, t),
            underScrimAlpha = lerpF(0f, 0.26f, t),
        )
    }
}

/**
 * Multi-style AOSP Android navigation host with toggleable transitions, selectable AOSP motion
 * profiles ([OpuixAospTransitionStyle]), corner clip / dim toggles, and seamless Predictive Back.
 */
@Composable
fun <T : Any> OpuixAospNavHost(
    backStack: List<T>,
    onPop: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = backStack.size > 1,
    aospEffectsEnabled: Boolean = true,
    transitionStyle: OpuixAospTransitionStyle = OpuixAospTransitionStyle.InwardShrink,
    enableCornerClip: Boolean = true,
    enableBackdropDim: Boolean = true,
    key: (T) -> Any = { it.toString() },
    content: @Composable (T) -> Unit,
) {
    if (backStack.isEmpty()) return

    val stateHolder = rememberSaveableStateHolder()
    val scope = rememberCoroutineScope()
    val seenKeys = remember { mutableSetOf<Any>() }

    var mode by remember { mutableStateOf(NavTransitionMode.Idle) }
    var lastCommittedStack by remember { mutableStateOf(backStack.toList()) }
    var underRoute by remember { mutableStateOf<T?>(null) }
    var overRoute by remember { mutableStateOf<T>(backStack.last()) }
    var swipeEdge by remember { mutableIntStateOf(OpuixBackEvent.EDGE_LEFT) }
    var hadLiveSwipeGesture by remember { mutableStateOf(false) }
    var pendingSwipeCommitPop by remember { mutableStateOf(false) }
    var liveSwipeProgress by remember { mutableFloatStateOf(0f) }
    var swipeCommitSnapshot by remember { mutableStateOf(PredictiveSwipeSnapshot()) }
    var cancelJob by remember { mutableStateOf<Job?>(null) }

    val animProgress = remember { Animatable(0f) }

    LaunchedEffect(backStack.toList(), aospEffectsEnabled, transitionStyle) {
        val prevStack = lastCommittedStack
        val nextStack = backStack.toList()
        if (prevStack == nextStack) return@LaunchedEffect

        cancelJob?.cancel()
        cancelJob = null

        val prevTop = prevStack.lastOrNull()
        val nextTop = nextStack.lastOrNull() ?: return@LaunchedEffect
        lastCommittedStack = nextStack

        if (!aospEffectsEnabled || prevTop == null || prevTop == nextTop) {
            pendingSwipeCommitPop = false
            hadLiveSwipeGesture = false
            liveSwipeProgress = 0f
            mode = NavTransitionMode.Idle
            underRoute = null
            overRoute = nextTop
            return@LaunchedEffect
        }

        val isCross = transitionStyle == OpuixAospTransitionStyle.CrossActivity
        val usesInternalPushPopEasing = isCross || transitionStyle == OpuixAospTransitionStyle.InwardShrink
        val linearEasing = Easing { it }

        if (pendingSwipeCommitPop) {
            pendingSwipeCommitPop = false
            hadLiveSwipeGesture = false
            underRoute = nextTop
            overRoute = prevTop
            animProgress.snapTo(0f)
            mode = NavTransitionMode.SwipeCommitPop
            animProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = if (isCross) CrossActivityDurationMs else AospSwipeCommitPopDurationMs,
                    easing = if (isCross) linearEasing else OpuixMotion.EaseEmphasizedDecelerate,
                ),
            )
            mode = NavTransitionMode.Idle
            underRoute = null
            overRoute = nextTop
            liveSwipeProgress = 0f
            return@LaunchedEffect
        }

        pendingSwipeCommitPop = false
        hadLiveSwipeGesture = false
        liveSwipeProgress = 0f

        val isPush = nextStack.size >= prevStack.size
        if (isPush) {
            underRoute = prevTop
            overRoute = nextTop
            animProgress.snapTo(0f)
            mode = NavTransitionMode.Push
            animProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = if (isCross) CrossActivityDurationMs else AospPushDurationMs,
                    easing = if (usesInternalPushPopEasing) linearEasing else OpuixMotion.EaseEmphasizedDecelerate,
                ),
            )
        } else {
            underRoute = nextTop
            overRoute = prevTop
            animProgress.snapTo(0f)
            mode = NavTransitionMode.ButtonPop
            animProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = if (isCross) CrossActivityDurationMs else AospButtonPopDurationMs,
                    easing = if (usesInternalPushPopEasing) linearEasing else OpuixMotion.EaseEmphasizedDecelerate,
                ),
            )
        }
        mode = NavTransitionMode.Idle
        underRoute = null
        overRoute = nextTop
    }

    LaunchedEffect(mode, backStack.toList()) {
        val currentStack = backStack.toList()
        val currentKeys = currentStack.mapTo(HashSet()) { key(it) }
        seenKeys.addAll(currentKeys)
        if (mode == NavTransitionMode.Idle && lastCommittedStack == currentStack) {
            val activeOverKey = key(overRoute)
            val activeUnderKey = underRoute?.let(key)
            val iterator = seenKeys.iterator()
            while (iterator.hasNext()) {
                val poppedKey = iterator.next()
                if (poppedKey !in currentKeys && poppedKey != activeOverKey && poppedKey != activeUnderKey) {
                    stateHolder.removeState(poppedKey)
                    iterator.remove()
                }
            }
        }
    }

    if (aospEffectsEnabled) {
        OpuixPredictiveBackHandler(
            enabled = enabled && backStack.size > 1,
            onProgress = { event ->
                if (event == null) {
                    if (mode == NavTransitionMode.PredictiveSwipe && !pendingSwipeCommitPop) {
                        val cancelFrom = liveSwipeProgress
                        val targetRoute = backStack.last()
                        cancelJob?.cancel()
                        cancelJob = scope.launch {
                            yield()
                            if (pendingSwipeCommitPop) return@launch
                            animProgress.snapTo(cancelFrom)
                            mode = NavTransitionMode.PredictiveCancel
                            animProgress.animateTo(
                                targetValue = 0f,
                                animationSpec = tween(
                                    durationMillis = AospPredictiveCancelDurationMs,
                                    easing = OpuixMotion.EaseEmphasizedDecelerate,
                                ),
                            )
                            if (!pendingSwipeCommitPop) {
                                mode = NavTransitionMode.Idle
                                underRoute = null
                                overRoute = targetRoute
                                liveSwipeProgress = 0f
                                hadLiveSwipeGesture = false
                            }
                        }
                    }
                } else if (backStack.size > 1) {
                    cancelJob?.cancel()
                    cancelJob = null
                    pendingSwipeCommitPop = false
                    hadLiveSwipeGesture = true
                    swipeEdge = event.swipeEdge
                    liveSwipeProgress = event.progress.coerceIn(0f, 1f)
                    underRoute = backStack[backStack.lastIndex - 1]
                    overRoute = backStack.last()
                    mode = NavTransitionMode.PredictiveSwipe
                }
            },
            onBack = {
                if (backStack.size > 1) {
                    cancelJob?.cancel()
                    cancelJob = null
                    val edgeSign = if (swipeEdge == OpuixBackEvent.EDGE_RIGHT) -1f else 1f
                    if (hadLiveSwipeGesture && mode == NavTransitionMode.PredictiveSwipe && liveSwipeProgress > 0.001f) {
                        swipeCommitSnapshot = capturePredictiveSwipeSnapshot(
                            progress = liveSwipeProgress,
                            edgeSign = edgeSign,
                            style = transitionStyle,
                        )
                        pendingSwipeCommitPop = true
                    } else {
                        pendingSwipeCommitPop = false
                        hadLiveSwipeGesture = false
                        liveSwipeProgress = 0f
                    }
                    onPop()
                }
            },
        )
    } else {
        OpuixBackHandler(
            enabled = enabled && backStack.size > 1,
            onBack = onPop,
        )
    }

    val activeOver = overRoute
    val activeUnder = underRoute
    val activeOverKey = key(activeOver)
    val edgeSign = if (swipeEdge == OpuixBackEvent.EDGE_RIGHT) -1f else 1f

    val rawFrame = if (!aospEffectsEnabled) {
        AospTransitionFrame()
    } else {
        when (mode) {
            NavTransitionMode.Idle -> AospTransitionFrame()
            NavTransitionMode.PredictiveSwipe -> computePredictiveSwipeFrame(
                progress = liveSwipeProgress,
                edgeSign = edgeSign,
                style = transitionStyle,
            )
            NavTransitionMode.PredictiveCancel -> computePredictiveSwipeFrame(
                progress = animProgress.value,
                edgeSign = edgeSign,
                style = transitionStyle,
            )
            NavTransitionMode.SwipeCommitPop -> computeSwipeCommitPopFrame(
                progress = animProgress.value,
                snapshot = swipeCommitSnapshot,
                style = transitionStyle,
                edgeSign = edgeSign,
            )
            NavTransitionMode.ButtonPop -> computeButtonPopFrame(
                progress = animProgress.value,
                style = transitionStyle,
            )
            NavTransitionMode.Push -> computePushFrame(
                progress = animProgress.value,
                style = transitionStyle,
            )
        }
    }

    val frame = rawFrame.copy(
        overCornerDp = if (enableCornerClip) rawFrame.overCornerDp else 0f,
        underScrimAlpha = if (enableBackdropDim) rawFrame.underScrimAlpha else 0f,
    )

    val visibleRoutes = listOfNotNull(
        if (mode != NavTransitionMode.Idle && aospEffectsEnabled) activeUnder else null,
        activeOver,
    ).distinctBy { key(it) }

    Box(modifier = modifier.fillMaxSize()) {
        for (routeEntry in visibleRoutes) {
            val entryKey = key(routeEntry)
            val isOver = entryKey == activeOverKey
            key(entryKey) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(if (isOver) 1f else 0f)
                        .graphicsLayer {
                            transformOrigin = if (isOver) TransformOrigin(frame.overPivotX, 0.5f) else TransformOrigin.Center
                            if (isOver) {
                                scaleX = frame.overScale
                                scaleY = frame.overScale
                                alpha = frame.overAlpha
                                translationX = frame.overOffsetXDp.dp.toPx() + frame.overOffsetXFraction * size.width
                                translationY = frame.overOffsetYFraction * size.height
                                shadowElevation = if (frame.overShadowDp > 0.05f) {
                                    frame.overShadowDp.dp.toPx()
                                } else {
                                    0f
                                }
                                if (frame.overCornerDp > 0.1f) {
                                    shape = RoundedCornerShape(frame.overCornerDp.dp)
                                    clip = true
                                } else {
                                    shape = RectangleShape
                                    clip = false
                                }
                            } else {
                                scaleX = frame.underScale
                                scaleY = frame.underScale
                                alpha = frame.underAlpha
                                translationX = frame.underOffsetXDp.dp.toPx() + frame.underOffsetXFraction * size.width
                                translationY = 0f
                                shadowElevation = 0f
                                shape = RectangleShape
                                clip = false
                            }
                        },
                ) {
                    stateHolder.SaveableStateProvider(key = entryKey) {
                        content(routeEntry)
                    }
                    if (!isOver && frame.underScrimAlpha > 0.002f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = frame.underScrimAlpha)),
                        )
                    }
                }
            }
        }
    }
}
