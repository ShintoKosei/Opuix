package com.nl8526.opuix.theme

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.dp

/**
 * 120Hz-tuned Opuix motion system.
 * Combines expressive and standard springs with cubic-bezier curves and staggered transitions.
 */
object OpuixMotion {
    // Curves (`Lk42/cr;`, `Lk42/cq;`)
    /** Emphasized decelerate (`cr.P / cr.Q / cr.T`): `cubic-bezier(0.2, 0, 0, 1)`. */
    val EaseEmphasizedDecelerate = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    /** Strong deceleration curve for appearing / expanding elements (`cr.R`): `cubic-bezier(0, 0, 0, 1)`. */
    val EaseOut = CubicBezierEasing(0f, 0f, 0f, 1f)

    /** Fast acceleration curve for dismissing / collapsing elements (`cr.S`): `cubic-bezier(0.3, 0, 1, 1)`. */
    val EaseExit = CubicBezierEasing(0.3f, 0f, 1f, 1f)

    /** Gentle settle curve (`cr.V`): `cubic-bezier(0.1, 0.1, 0, 1)`. */
    val EaseGentle = CubicBezierEasing(0.1f, 0.1f, 0f, 1f)

    /** Quartic ease-out curve (`cq.B / g.D`): `cubic-bezier(0.165, 0.84, 0.44, 1)`. */
    val EaseOutQuart = CubicBezierEasing(0.165f, 0.84f, 0.44f, 1f)

    // Durations (ms) & geometry constants
    const val DurationInstant = 50
    const val DurationExitStagger = 87
    const val DurationExitFast = 100
    const val DurationTab = 110
    const val DurationShort = 150
    const val DurationEnterStagger = 163
    const val DurationOverlay = 200
    const val DurationEnter = 220
    const val DurationScreen = 250
    const val DurationSlow = 350
    const val DurationEmphasized = 400

    const val SubtleScale = 0.98f
    const val PopoverInitialScale = 0.8f
    const val FineVisibilityThreshold = 0.001f

    val ScreenSlideDistance = 30.dp

    // Generic spring factories (`Lk42/cr;`, `Lh2/fh;`, `Lh2/fj;`)
    /** Expressive fast spatial (`Lh2/fh;.B` / `Lk42/cr;.D`): damping=0.6, stiffness=800. */
    fun <T> springExpressiveFastSpatial(visibilityThreshold: T? = null): SpringSpec<T> =
        spring(dampingRatio = 0.6f, stiffness = 800f, visibilityThreshold = visibilityThreshold)

    /** Expressive default spatial (`Lh2/fh;`): damping=0.8, stiffness=380. */
    fun <T> springExpressiveDefaultSpatial(visibilityThreshold: T? = null): SpringSpec<T> =
        spring(dampingRatio = 0.8f, stiffness = 380f, visibilityThreshold = visibilityThreshold)

    /** Expressive slow spatial (`Lh2/fh;`): damping=0.8, stiffness=200. */
    fun <T> springExpressiveSlowSpatial(visibilityThreshold: T? = null): SpringSpec<T> =
        spring(dampingRatio = 0.8f, stiffness = 200f, visibilityThreshold = visibilityThreshold)

    /** Standard fast spatial (`Lh2/fj;.D` / `Lk42/cr;.H`): damping=0.9, stiffness=1400. */
    fun <T> springFastSpatial(visibilityThreshold: T? = null): SpringSpec<T> =
        spring(dampingRatio = 0.9f, stiffness = 1400f, visibilityThreshold = visibilityThreshold)

    /** Standard default spatial (`Lh2/fj;.C`): damping=0.9, stiffness=700. */
    fun <T> springDefaultSpatial(visibilityThreshold: T? = null): SpringSpec<T> =
        spring(dampingRatio = 0.9f, stiffness = 700f, visibilityThreshold = visibilityThreshold)

    /** Standard slow spatial (`Lh2/fj;.F`): damping=0.9, stiffness=300. */
    fun <T> springSlowSpatial(visibilityThreshold: T? = null): SpringSpec<T> =
        spring(dampingRatio = 0.9f, stiffness = 300f, visibilityThreshold = visibilityThreshold)

    /** Critically damped fast spatial (`Lk42/cr;.F`): damping=1.0, stiffness=1400. */
    fun <T> springFastSpatialNoBounce(visibilityThreshold: T? = null): SpringSpec<T> =
        spring(dampingRatio = 1.0f, stiffness = 1400f, visibilityThreshold = visibilityThreshold)

    /** Standard default effects (`Lh2/fj;.G` / `Lk42/cr;.J`): damping=1.0, stiffness=1600. */
    fun <T> springDefaultEffects(visibilityThreshold: T? = null): SpringSpec<T> =
        spring(dampingRatio = 1.0f, stiffness = 1600f, visibilityThreshold = visibilityThreshold)

    /** Standard fast effects (`Lh2/fj;.H` / `Lk42/cr;.B3`): damping=1.0, stiffness=3800. */
    fun <T> springFastEffects(visibilityThreshold: T? = null): SpringSpec<T> =
        spring(dampingRatio = 1.0f, stiffness = 3800f, visibilityThreshold = visibilityThreshold)

    /** Standard slow effects (`Lh2/fj;.J` / `Lk42/cr;.C`): damping=1.0, stiffness=800. */
    fun <T> springSlowEffects(visibilityThreshold: T? = null): SpringSpec<T> =
        spring(dampingRatio = 1.0f, stiffness = 800f, visibilityThreshold = visibilityThreshold)

    /** Critically damped calm spring (`Lk42/cr;.B`): damping=1.0, stiffness=400. */
    fun <T> springCalm(visibilityThreshold: T? = null): SpringSpec<T> =
        spring(dampingRatio = 1.0f, stiffness = 400f, visibilityThreshold = visibilityThreshold)

    /** Smooth float spring (`Lk42/cr;.G`): damping=0.9, stiffness=400, threshold=0.001. */
    fun springSmoothFloat(): SpringSpec<Float> =
        spring(dampingRatio = 0.9f, stiffness = 400f, visibilityThreshold = FineVisibilityThreshold)

    /** Sliding bottom-bar indicator pill spring (elastic damped settle). */
    fun springTabIndicator(): SpringSpec<Float> =
        spring(dampingRatio = 0.78f, stiffness = 520f, visibilityThreshold = FineVisibilityThreshold)

    // Tactile press & reveal scales (`Ld62/p2;.B`/`.H`)
    const val PressScaleDefault = 0.96f
    const val PressScaleIcon = 0.92f
    const val PressScaleTab = 0.92f
    const val TabIndicatorRevealScale = 0.7f

    fun dialogEnter(): EnterTransition =
        fadeIn(tween(DurationOverlay, easing = EaseOut)) +
            scaleIn(
                animationSpec = tween(DurationOverlay, easing = EaseOut),
                initialScale = SubtleScale,
                transformOrigin = TransformOrigin.Center,
            )

    /** Dialog exit: 100ms EaseExit, alpha 1->0 + scale 1->0.98 around center. */
    fun dialogExit(): ExitTransition =
        fadeOut(tween(DurationExitFast, easing = EaseExit)) +
            scaleOut(
                animationSpec = tween(DurationExitFast, easing = EaseExit),
                targetScale = SubtleScale,
                transformOrigin = TransformOrigin.Center,
            )

    /** Overlay / Scrim enter & exit: 240ms fade-in, 220ms fade-out. */
    fun scrimEnter(): EnterTransition =
        fadeIn(tween(240, easing = EaseOut))

    fun scrimExit(): ExitTransition =
        fadeOut(tween(220, easing = EaseExit))

    /** Bottom sheet enter: pure full-height vertical slide up from bottom edge (no card alpha fade). */
    fun sheetEnter(): EnterTransition =
        slideInVertically(
            animationSpec = tween(300, easing = EaseEmphasizedDecelerate),
            initialOffsetY = { it },
        )

    /** Bottom sheet exit: pure full-height vertical slide down off bottom edge (no card alpha fade). */
    fun sheetExit(): ExitTransition =
        slideOutVertically(
            animationSpec = tween(240, easing = EaseExit),
            targetOffsetY = { it },
        )

    /** Drag-dismissed bottom sheet exit: pure full-height vertical slide down off bottom edge. */
    fun slideDownSheetExit(): ExitTransition =
        slideOutVertically(
            animationSpec = tween(240, easing = EaseExit),
            targetOffsetY = { it },
        )

    /** Anchored popover enter: non-bouncy 150ms fade + 170ms emphasized scale from 0.90f. */
    fun popoverEnter(origin: TransformOrigin = TransformOrigin(0f, 1f)): EnterTransition =
        fadeIn(tween(150, easing = EaseOut)) +
            scaleIn(
                animationSpec = tween(170, easing = EaseEmphasizedDecelerate),
                initialScale = 0.90f,
                transformOrigin = origin,
            )

    /** Anchored popover exit: 130ms fade + 150ms scale down to 0.92f. */
    fun popoverExit(origin: TransformOrigin = TransformOrigin(0f, 1f)): ExitTransition =
        fadeOut(tween(130, easing = EaseExit)) +
            scaleOut(
                animationSpec = tween(150, easing = EaseExit),
                targetScale = 0.92f,
                transformOrigin = origin,
            )

    /** Screen push transition (`Lk42/b2;.D(forward = true)`): `±30dp` `250ms` + `87ms/163ms` staggered crossfade. */
    fun screenPushTransform(slidePx: Int): ContentTransform =
        (
            slideInHorizontally(tween(DurationScreen, easing = EaseEmphasizedDecelerate)) { slidePx } +
                fadeIn(tween(DurationEnterStagger, delayMillis = DurationExitStagger, easing = EaseOut), initialAlpha = 0.01f)
            ) togetherWith (
            slideOutHorizontally(tween(DurationScreen, easing = EaseEmphasizedDecelerate)) { -slidePx } +
                fadeOut(tween(DurationExitStagger, easing = LinearEasing))
            )

    /** Screen pop transition (`Lk42/b2;.D(forward = false)`). */
    fun screenPopTransform(slidePx: Int): ContentTransform =
        (
            slideInHorizontally(tween(DurationScreen, easing = EaseEmphasizedDecelerate)) { -slidePx } +
                fadeIn(tween(DurationEnterStagger, delayMillis = DurationExitStagger, easing = EaseOut), initialAlpha = 0.01f)
            ) togetherWith (
            slideOutHorizontally(tween(DurationScreen, easing = EaseEmphasizedDecelerate)) { slidePx } +
                fadeOut(tween(DurationExitStagger, easing = LinearEasing))
            )

    /** In-place tab content crossfade (`Lk42/b2;.L` + `M`). */
    fun tabContentTransform(): ContentTransform =
        fadeIn(springDefaultEffects(), initialAlpha = 0.01f) togetherWith
            fadeOut(springFastEffects())

    /**
     * Directional left/right tab switch transition. When [direction] is `0`, falls back to an
     * in-place crossfade; otherwise slides gently in the navigation direction with crisp easing.
     */
    fun tabContentDirectionalTransform(direction: Int): ContentTransform {
        if (direction == 0) {
            return fadeIn(tween(180, easing = EaseOut), initialAlpha = 0.01f) togetherWith
                fadeOut(tween(130, easing = EaseExit))
        }
        val dirSign = if (direction > 0) 1 else -1
        return (
            fadeIn(tween(190, easing = EaseOut), initialAlpha = 0.01f) +
                slideInHorizontally(tween(220, easing = EaseEmphasizedDecelerate)) { fullWidth ->
                    dirSign * (fullWidth / 15).coerceIn(18, 28)
                }
            ) togetherWith (
            fadeOut(tween(130, easing = EaseExit)) +
                slideOutHorizontally(tween(180, easing = EaseExit)) { fullWidth ->
                    -dirSign * (fullWidth / 18).coerceIn(14, 24)
                }
            )
    }

    /** Expressive pop swap (`Lk42/b2;.C`), e.g. Composer voice <-> send icon. */
    fun expressivePopTransform(): ContentTransform =
        (
            scaleIn(springExpressiveFastSpatial(), initialScale = 0.6f) +
                fadeIn(springDefaultEffects(), initialAlpha = 0.01f)
            ) togetherWith (
            scaleOut(springFastSpatial(), targetScale = 0.6f) +
                fadeOut(springDefaultEffects())
            )

    /** Snackbar enter: crisp fade + upward rise + subtle scale pop. */
    fun snackbarEnter(): EnterTransition =
        fadeIn(tween(DurationShort, easing = EaseOut)) +
            scaleIn(
                animationSpec = springFastSpatial(FineVisibilityThreshold),
                initialScale = 0.92f,
                transformOrigin = TransformOrigin(0.5f, 1f),
            ) +
            slideInVertically(tween(DurationEnter, easing = EaseEmphasizedDecelerate)) { it / 2 }

    /** Snackbar exit: fast fade + subtle downward settle + scale shrink. */
    fun snackbarExit(): ExitTransition =
        fadeOut(tween(DurationExitFast, easing = EaseExit)) +
            scaleOut(
                animationSpec = tween(DurationExitFast, easing = EaseExit),
                targetScale = 0.96f,
                transformOrigin = TransformOrigin(0.5f, 1f),
            ) +
            slideOutVertically(tween(DurationExitFast, easing = EaseExit)) { it / 3 }

    /** Expandable top Search bar enter/exit transition (origin-anchored from top-right Search icon). */
    fun searchBarEnter(): EnterTransition =
        fadeIn(tween(DurationShort, easing = EaseOut)) +
            scaleIn(
                animationSpec = springFastSpatial(FineVisibilityThreshold),
                initialScale = 0.88f,
                transformOrigin = TransformOrigin(0.92f, 0.5f),
            ) +
            slideInHorizontally(tween(DurationEnter, easing = EaseEmphasizedDecelerate)) { it / 12 }

    fun searchBarExit(): ExitTransition =
        fadeOut(tween(DurationExitFast, easing = EaseExit)) +
            scaleOut(
                animationSpec = tween(DurationExitFast, easing = EaseOutQuart),
                targetScale = 0.90f,
                transformOrigin = TransformOrigin(0.92f, 0.5f),
            ) +
            slideOutHorizontally(tween(DurationExitFast, easing = EaseExit)) { it / 16 }

    /** Incognito banner / status strip enter & exit transition. */
    fun incognitoBannerEnter(): EnterTransition =
        fadeIn(tween(DurationEnter, easing = EaseOut)) +
            scaleIn(
                animationSpec = springExpressiveFastSpatial(FineVisibilityThreshold),
                initialScale = 0.94f,
                transformOrigin = TransformOrigin(0.5f, 0f),
            ) +
            slideInVertically(tween(DurationEnter, easing = EaseEmphasizedDecelerate)) { -it / 3 }

    fun incognitoBannerExit(): ExitTransition =
        fadeOut(tween(DurationExitFast, easing = EaseExit)) +
            scaleOut(
                animationSpec = tween(DurationExitFast, easing = EaseExit),
                targetScale = 0.96f,
                transformOrigin = TransformOrigin(0.5f, 0f),
            ) +
            slideOutVertically(tween(DurationExitFast, easing = EaseExit)) { -it / 4 }
}
