package com.nl8526.opuix.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.MutableTransitionState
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
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.zIndex
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.mutableFloatStateOf
import com.nl8526.opuix.icons.OpuixIcons
import com.nl8526.opuix.theme.OpuixFontWeights
import com.nl8526.opuix.theme.OpuixMotion
import com.nl8526.opuix.theme.OpuixTheme
import com.nl8526.opuix.theme.OpuixTintIndication
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Soft alpha-mask fade at the top and bottom edges of a vertically scrollable container.
 * Scales smoothly from `0f` (when non-scrollable or at the respective scroll end) to `1f`.
 */
fun Modifier.opuixScrollEdgeFade(
    scrollState: ScrollState,
    topFadeHeight: Dp = 24.dp,
    bottomFadeHeight: Dp = 28.dp,
): Modifier = this
    .graphicsLayer {
        val maxScroll = scrollState.maxValue
        val scrollable = maxScroll > 0 && maxScroll != Int.MAX_VALUE
        val hasFade = scrollable && (scrollState.value > 0 || scrollState.value < maxScroll)
        compositingStrategy = if (hasFade) CompositingStrategy.Offscreen else CompositingStrategy.Auto
    }
    .drawWithContent {
        drawContent()
        val w = size.width
        val h = size.height
        val maxScroll = scrollState.maxValue
        if (w <= 0f || h <= 0f || maxScroll <= 0 || maxScroll == Int.MAX_VALUE) {
            return@drawWithContent
        }
        val topPx = topFadeHeight.toPx().coerceIn(0f, h * 0.45f)
        val bottomPx = bottomFadeHeight.toPx().coerceIn(0f, h * 0.45f)
        val topFactor = if (topPx > 0.5f) {
            (scrollState.value.toFloat() / topPx).coerceIn(0f, 1f)
        } else {
            0f
        }
        val remaining = (maxScroll - scrollState.value).coerceAtLeast(0)
        val bottomFactor = if (bottomPx > 0.5f) {
            (remaining.toFloat() / bottomPx).coerceIn(0f, 1f)
        } else {
            0f
        }
        if (topFactor <= 0.001f && bottomFactor <= 0.001f) {
            return@drawWithContent
        }

        val topStop = (topPx / h).coerceIn(0f, 0.45f)
        val bottomStart = (1f - bottomPx / h).coerceIn(0.55f, 1f)
        val maskBrush = Brush.verticalGradient(
            0.0f to Color.Black.copy(alpha = 1f - topFactor),
            (topStop * 0.45f) to Color.Black.copy(alpha = 1f - topFactor * 0.42f),
            topStop to Color.Black,
            bottomStart to Color.Black,
            (bottomStart + (1f - bottomStart) * 0.55f) to Color.Black.copy(alpha = 1f - bottomFactor * 0.42f),
            1.0f to Color.Black.copy(alpha = 1f - bottomFactor),
        )
        drawRect(
            brush = maskBrush,
            topLeft = Offset.Zero,
            size = Size(w, h),
            blendMode = BlendMode.DstIn,
        )
    }

@Composable
fun Scaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    backgroundColor: Color = OpuixTheme.colors.bg,
    contentHorizontalPadding: Dp = OpuixTheme.spacing.pageHorizontal,
    clipContentTopCorners: Boolean = true,
    topCornerRadius: Dp = 16.dp,
    initialTopGap: Dp = 13.dp,
    content: @Composable (PaddingValues) -> Unit,
) {
    val density = LocalDensity.current
    var bottomBarHeightPx by remember { mutableIntStateOf(0) }
    val bottomBarHeight = with(density) { bottomBarHeightPx.toDp() }
    val contentTopShape = RoundedCornerShape(topStart = topCornerRadius, topEnd = topCornerRadius)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            topBar()
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = contentHorizontalPadding)
                    .then(
                        if (clipContentTopCorners) {
                            Modifier.clip(contentTopShape)
                        } else {
                            Modifier
                        },
                    ),
            ) {
                content(
                    PaddingValues(
                        start = 0.dp,
                        end = 0.dp,
                        top = initialTopGap,
                        bottom = bottomBarHeight,
                    ),
                )
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .onSizeChanged { bottomBarHeightPx = it.height },
        ) {
            bottomBar()
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .imePadding()
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    bottom = (bottomBarHeight + 12.dp).coerceAtLeast(24.dp),
                ),
        ) {
            snackbarHost()
        }
    }
}

/**
 * Black capsule tooltip (`h = 32dp`, `RoundedCornerShape(50)`, NO arrow) positioned `8dp` directly
 * below a long-pressed top-bar button with `100ms` fade + `-4dp -> 0dp` micro-drop and automatic
 * `1400ms` / outside-tap dismissal.
 */
@Composable
private fun TopBarActionTooltipPopup(
    visible: Boolean,
    text: String,
    onDismiss: () -> Unit,
) {
    val transitionState = remember { MutableTransitionState(false) }
    transitionState.targetState = visible
    if (!visible && !transitionState.currentState && transitionState.isIdle) return
    if (text.isBlank()) return

    LaunchedEffect(visible, text) {
        if (visible) {
            delay(1400L)
            onDismiss()
        }
    }

    val colors = OpuixTheme.colors
    val density = LocalDensity.current
    val gapBelowPx = with(density) { 8.dp.roundToPx() }
    val dropPx = with(density) { 4.dp.roundToPx() }
    val edgeMarginPx = with(density) { 12.dp.roundToPx() }
    val tooltipBg = if (colors.isDark) Color(0xFFF5F5F2) else Color(0xFF141413)
    val tooltipFg = if (colors.isDark) Color(0xFF141413) else Color(0xFFFFFFFF)

    val positionProvider = remember(gapBelowPx, dropPx, edgeMarginPx) {
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize,
            ): IntOffset {
                val desiredX = anchorBounds.left + (anchorBounds.width - popupContentSize.width) / 2
                val maxLeft = (windowSize.width - popupContentSize.width - edgeMarginPx).coerceAtLeast(edgeMarginPx)
                val x = desiredX.coerceIn(edgeMarginPx, maxLeft)
                val belowY = anchorBounds.bottom + gapBelowPx - dropPx
                val maxY = (windowSize.height - popupContentSize.height - edgeMarginPx).coerceAtLeast(0)
                val y = belowY.coerceIn(0, maxY)
                return IntOffset(x, y)
            }
        }
    }

    Popup(
        popupPositionProvider = positionProvider,
        onDismissRequest = onDismiss,
        properties = PopupProperties(
            focusable = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
        ),
    ) {
        Box(modifier = Modifier.padding(top = 4.dp)) {
            AnimatedVisibility(
                visibleState = transitionState,
                enter = fadeIn(tween(100, easing = OpuixMotion.EaseOut)) +
                    slideInVertically(tween(100, easing = OpuixMotion.EaseOut)) { -dropPx },
                exit = fadeOut(tween(100, easing = OpuixMotion.EaseExit)),
            ) {
                Box(
                    modifier = Modifier
                        .heightIn(min = 32.dp)
                        .clip(RoundedCornerShape(50))
                        .background(tooltipBg, RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = text,
                        style = OpuixTheme.typography.bodySmall.copy(
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 18.sp,
                        ),
                        color = tooltipFg,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/**
 * Circular top-bar button (`44dp` borderless/shadowless circle inside `48dp`
 * touch target) with crisp press feedback, haptic long-press tooltip, and scale spring.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CircularIconButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    backgroundColor: Color = OpuixTheme.colors.surfaceTopButton,
    iconTint: Color = OpuixTheme.colors.textPrimary,
    iconSize: Dp = 22.dp,
    active: Boolean = false,
    onClickWithOrigin: ((Offset) -> Unit)? = null,
) {
    val colors = OpuixTheme.colors
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var showTooltip by remember { mutableStateOf(false) }
    var boxOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    var lastPressLocal by remember { mutableStateOf<Offset?>(null) }
    if (onClickWithOrigin != null) {
        LaunchedEffect(interactionSource) {
            interactionSource.interactions.collect { interaction ->
                if (interaction is PressInteraction.Press) {
                    lastPressLocal = interaction.pressPosition
                }
            }
        }
    }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) OpuixMotion.PressScaleIcon else 1f,
        animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
    )
    val pressedBg = if (colors.isDark) Color(0xFF2E2E2C) else Color(0xFFD8D8D6)
    val depressedActiveBg = if (colors.isDark) Color(0xFF595959) else Color(0xFFCECECE)
    val circleBg by animateColorAsState(
        targetValue = when {
            active -> depressedActiveBg
            isPressed -> pressedBg
            else -> backgroundColor
        },
        animationSpec = OpuixMotion.springFastEffects(),
        label = "circularBtnBg",
    )
    val corner by animateDpAsState(
        targetValue = if (active || isPressed) 12.dp else 22.dp,
        animationSpec = OpuixMotion.springFastSpatial(0.1.dp),
        label = "circularBtnCorner",
    )
    val buttonShape = RoundedCornerShape(corner)

    Box(
        modifier = modifier
            .size(48.dp)
            .then(
                if (onClickWithOrigin != null) {
                    Modifier.onGloballyPositioned { coords ->
                        boxOriginInRoot = coords.positionInRoot()
                        boxSize = coords.size
                    }
                } else {
                    Modifier
                },
            )
            .clip(buttonShape)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = {
                    showTooltip = false
                    if (onClickWithOrigin != null) {
                        val tapLocal = lastPressLocal ?: Offset(boxSize.width / 2f, boxSize.height / 2f)
                        onClickWithOrigin(boxOriginInRoot + tapLocal)
                    } else {
                        onClick()
                    }
                },
                onLongClick = if (!contentDescription.isNullOrBlank()) {
                    {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        showTooltip = true
                    }
                } else {
                    null
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(OpuixTheme.spacing.topButtonSize)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(buttonShape)
                .background(circleBg, buttonShape)
                .indication(interactionSource, LocalIndication.current),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                size = iconSize,
                tint = iconTint,
            )
        }
        if (!contentDescription.isNullOrBlank()) {
            TopBarActionTooltipPopup(
                visible = showTooltip,
                text = contentDescription,
                onDismiss = { showTooltip = false },
            )
        }
    }
}

@Immutable
data class ConnectedIconButtonAction(
    val icon: ImageVector,
    val contentDescription: String?,
    val active: Boolean = false,
    val iconTint: Color? = null,
    val solidActive: Boolean = false,
    val iconAlpha: Float = 1f,
    val showPlaceholderCircle: Boolean = false,
    val onBoundsInRoot: ((Offset) -> Unit)? = null,
    val key: String? = null,
    val visible: Boolean = true,
    val iconRotationDeg: Float = 0f,
    val onClickWithOrigin: ((Offset) -> Unit)? = null,
    val onClick: () -> Unit,
)

/**
 * Persistent connected segmented top-bar button cluster (`44dp` segments, animated `22dp`/`6dp`
 * resting corners morphing to equal 4-corner rounded squares on active/press, `2dp` gap revealing
 * chrome behind, borderless & shadowless), with non-remounting per-segment visibility transitions,
 * haptic long-press tooltip bubble, and icon rotation support.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ConnectedIconButtonGroup(
    actions: List<ConnectedIconButtonAction>,
    modifier: Modifier = Modifier,
    backgroundColor: Color = OpuixTheme.colors.surfaceTopButton,
) {
    if (actions.isEmpty()) return
    val colors = OpuixTheme.colors
    val shapes = OpuixTheme.shapes
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val pressedBg = if (colors.isDark) Color(0xFF2E2E2C) else Color(0xFFD8D8D6)
    val depressedActiveBg = if (colors.isDark) Color(0xFF595959) else Color(0xFFCECECE)
    val solidActivePressedBg = Color(0xFF2164B8)
    val visibleIndices = actions.indices.filter { actions[it].visible }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        actions.forEachIndexed { index, action ->
            key(action.key ?: "${index}_${action.contentDescription.orEmpty()}") {
                var lastVisIdx by remember { mutableIntStateOf(0) }
                var lastVisCount by remember { mutableIntStateOf(1) }
                if (action.visible) {
                    val liveVisIdx = visibleIndices.indexOf(index)
                    if (liveVisIdx >= 0) {
                        lastVisIdx = liveVisIdx
                        lastVisCount = visibleIndices.size
                    }
                }
                val effVisIdx = lastVisIdx
                val effVisCount = lastVisCount

                AnimatedVisibility(
                    visible = action.visible,
                    enter = expandHorizontally(
                        animationSpec = tween(130, easing = OpuixMotion.EaseOut),
                        expandFrom = Alignment.CenterHorizontally,
                    ) + fadeIn(tween(110)),
                    exit = shrinkHorizontally(
                        animationSpec = tween(120, easing = OpuixMotion.EaseExit),
                        shrinkTowards = Alignment.CenterHorizontally,
                    ) + fadeOut(tween(90)),
                ) {
                    val interactionSource = remember { MutableInteractionSource() }
                    val isPressed by interactionSource.collectIsPressedAsState()
                    var showTooltip by remember { mutableStateOf(false) }
                    var segOriginInRoot by remember { mutableStateOf(Offset.Zero) }
                    var segSize by remember { mutableStateOf(IntSize.Zero) }
                    var segLastPressLocal by remember { mutableStateOf<Offset?>(null) }
                    if (action.onClickWithOrigin != null) {
                        LaunchedEffect(interactionSource) {
                            interactionSource.interactions.collect { interaction ->
                                if (interaction is PressInteraction.Press) {
                                    segLastPressLocal = interaction.pressPosition
                                }
                            }
                        }
                    }
                    val morphed = action.active || isPressed

                    val targetTopStart: Dp
                    val targetTopEnd: Dp
                    val targetBottomEnd: Dp
                    val targetBottomStart: Dp
                    when {
                        effVisCount <= 1 -> {
                            val r = if (morphed) 12.dp else 22.dp
                            targetTopStart = r
                            targetTopEnd = r
                            targetBottomEnd = r
                            targetBottomStart = r
                        }
                        effVisIdx == 0 -> {
                            if (morphed) {
                                targetTopStart = 13.dp
                                targetTopEnd = 13.dp
                                targetBottomEnd = 13.dp
                                targetBottomStart = 13.dp
                            } else {
                                targetTopStart = 22.dp
                                targetTopEnd = 6.dp
                                targetBottomEnd = 6.dp
                                targetBottomStart = 22.dp
                            }
                        }
                        effVisIdx == effVisCount - 1 -> {
                            if (morphed) {
                                targetTopStart = 13.dp
                                targetTopEnd = 13.dp
                                targetBottomEnd = 13.dp
                                targetBottomStart = 13.dp
                            } else {
                                targetTopStart = 6.dp
                                targetTopEnd = 22.dp
                                targetBottomEnd = 22.dp
                                targetBottomStart = 6.dp
                            }
                        }
                        else -> {
                            val r = if (morphed) 11.dp else 6.dp
                            targetTopStart = r
                            targetTopEnd = r
                            targetBottomEnd = r
                            targetBottomStart = r
                        }
                    }

                    val topStart by animateDpAsState(
                        targetValue = targetTopStart,
                        animationSpec = OpuixMotion.springFastSpatial(0.1.dp),
                        label = "segTopStart",
                    )
                    val topEnd by animateDpAsState(
                        targetValue = targetTopEnd,
                        animationSpec = OpuixMotion.springFastSpatial(0.1.dp),
                        label = "segTopEnd",
                    )
                    val bottomEnd by animateDpAsState(
                        targetValue = targetBottomEnd,
                        animationSpec = OpuixMotion.springFastSpatial(0.1.dp),
                        label = "segBottomEnd",
                    )
                    val bottomStart by animateDpAsState(
                        targetValue = targetBottomStart,
                        animationSpec = OpuixMotion.springFastSpatial(0.1.dp),
                        label = "segBottomStart",
                    )
                    val shape = RoundedCornerShape(
                        topStart = topStart,
                        topEnd = topEnd,
                        bottomEnd = bottomEnd,
                        bottomStart = bottomStart,
                    )
                    val startGap by animateDpAsState(
                        targetValue = if (effVisIdx > 0) 2.dp else 0.dp,
                        animationSpec = OpuixMotion.springFastSpatial(0.1.dp),
                        label = "segStartGap",
                    )

                    val scale by animateFloatAsState(
                        targetValue = if (isPressed) 0.94f else 1f,
                        animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
                    )
                    val toggleScale = remember { Animatable(1f) }
                    var previousActive by remember { mutableStateOf(action.active) }
                    LaunchedEffect(action.active) {
                        if (action.active != previousActive) {
                            previousActive = action.active
                            toggleScale.snapTo(0.86f)
                            toggleScale.animateTo(
                                targetValue = 1f,
                                animationSpec = OpuixMotion.springExpressiveFastSpatial(OpuixMotion.FineVisibilityThreshold),
                            )
                        }
                    }
                    val resolvedTint = action.iconTint ?: when {
                        action.active && action.solidActive -> colors.white
                        else -> colors.textPrimary
                    }
                    val iconTint by animateColorAsState(
                        targetValue = resolvedTint,
                        animationSpec = OpuixMotion.springFastEffects(),
                    )
                    val segBg by animateColorAsState(
                        targetValue = when {
                            isPressed && action.active && action.solidActive -> solidActivePressedBg
                            action.active && action.solidActive -> colors.interactive
                            action.active -> depressedActiveBg
                            isPressed -> pressedBg
                            else -> backgroundColor
                        },
                        animationSpec = OpuixMotion.springFastEffects(),
                    )
                    val targetOpticalOffsetPx = with(density) {
                        when {
                            effVisCount <= 1 || morphed -> 0f
                            effVisIdx == 0 -> 1.75.dp.toPx()
                            effVisIdx == effVisCount - 1 -> (-1.75).dp.toPx()
                            else -> 0f
                        }
                    }
                    val opticalOffsetPx by animateFloatAsState(
                        targetValue = targetOpticalOffsetPx,
                        animationSpec = OpuixMotion.springFastSpatial(0.1f),
                        label = "segOpticalOffset",
                    )

                    val segIndication = if (action.active && action.solidActive) {
                        remember { OpuixTintIndication(Color.White.copy(alpha = 0.22f)) }
                    } else {
                        LocalIndication.current
                    }

                    Box(
                        modifier = Modifier
                            .padding(start = startGap)
                            .size(width = OpuixTheme.spacing.topButtonSize, height = OpuixTheme.spacing.topButtonSize)
                            .then(
                                if (action.onBoundsInRoot != null || action.onClickWithOrigin != null) {
                                    Modifier.onGloballyPositioned { coords ->
                                        val pos = coords.positionInRoot()
                                        segOriginInRoot = pos
                                        segSize = coords.size
                                        action.onBoundsInRoot?.invoke(
                                            Offset(
                                                x = pos.x + coords.size.width / 2f,
                                                y = pos.y + coords.size.height / 2f,
                                            ),
                                        )
                                    }
                                } else {
                                    Modifier
                                },
                            )
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                            .clip(shape)
                            .background(segBg, shape)
                            .combinedClickable(
                                interactionSource = interactionSource,
                                indication = segIndication,
                                role = Role.Button,
                                onClick = {
                                    showTooltip = false
                                    if (action.onClickWithOrigin != null) {
                                        val tapLocal = segLastPressLocal
                                            ?: Offset(segSize.width / 2f, segSize.height / 2f)
                                        action.onClickWithOrigin.invoke(segOriginInRoot + tapLocal)
                                    } else {
                                        action.onClick()
                                    }
                                },
                                onLongClick = if (!action.contentDescription.isNullOrBlank()) {
                                    {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        showTooltip = true
                                    }
                                } else {
                                    null
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (action.showPlaceholderCircle) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .graphicsLayer {
                                        translationX = opticalOffsetPx
                                    }
                                    .clip(shapes.circle)
                                    .background(
                                        if (colors.isDark) Color(0xFF3C3C3A) else Color(0xFFD8D8D6),
                                        shapes.circle,
                                    ),
                            )
                        }
                        val iconScale = toggleScale.value
                        Icon(
                            imageVector = action.icon,
                            contentDescription = action.contentDescription,
                            size = 22.dp,
                            tint = iconTint,
                            modifier = Modifier.graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                                translationX = opticalOffsetPx
                                rotationZ = action.iconRotationDeg
                                alpha = action.iconAlpha.coerceIn(0f, 1f)
                            },
                        )
                        if (!action.contentDescription.isNullOrBlank()) {
                            TopBarActionTooltipPopup(
                                visible = showTooltip,
                                text = action.contentDescription,
                                onDismiss = { showTooltip = false },
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Top-bar search input matching `ChromeTopBar` geometry (`48dp` row height,
 * `44dp` circular back button, `44dp` pill input with auto-focus, animated clear button,
 * and `ImeAction.Search`).
 */
@Composable
fun SearchTopBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search...",
    onSearchSubmit: (() -> Unit)? = null,
    autoFocus: Boolean = true,
    backgroundColor: Color = OpuixTheme.colors.bg,
    animateReveal: Boolean = true,
) {
    val colors = OpuixTheme.colors
    val focusRequester = remember { FocusRequester() }
    var revealed by remember { mutableStateOf(!animateReveal) }
    LaunchedEffect(Unit) {
        if (animateReveal) revealed = true
    }
    val expandProgress by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
        label = "searchBarExpand",
    )
    LaunchedEffect(autoFocus) {
        if (autoFocus) {
            focusRequester.requestFocus()
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .statusBarsPadding()
            .padding(
                start = OpuixTheme.spacing.chromeHorizontal,
                end = OpuixTheme.spacing.chromeHorizontal,
                top = 8.dp,
                bottom = 10.dp,
            )
            .height(48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier.graphicsLayer {
                alpha = expandProgress
                scaleX = 0.78f + 0.22f * expandProgress
                scaleY = 0.78f + 0.22f * expandProgress
                translationX = -(1f - expandProgress) * 12f
            },
        ) {
            CircularIconButton(
                icon = OpuixIcons.ArrowBack,
                contentDescription = "Back",
                onClick = onBackClick,
            )
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .graphicsLayer {
                    scaleX = 0.88f + 0.12f * expandProgress
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(1f, 0.5f)
                    alpha = 0.4f + 0.6f * expandProgress
                }
                .height(OpuixTheme.spacing.topButtonSize)
                .clip(OpuixTheme.shapes.pill)
                .background(colors.surfaceTopButton, OpuixTheme.shapes.pill)
                .border(1.dp, colors.borderSubtle, OpuixTheme.shapes.pill)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = OpuixIcons.Search,
                contentDescription = null,
                size = 18.dp,
                tint = colors.textTertiary,
            )
            Spacer(Modifier.width(8.dp))
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = OpuixTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                cursorBrush = SolidColor(colors.accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearchSubmit?.invoke() }),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = OpuixTheme.typography.bodyLarge,
                                color = colors.textTertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        inner()
                    }
                },
            )
            AnimatedVisibility(
                visible = query.isNotEmpty(),
                enter = fadeIn(tween(OpuixMotion.DurationShort, easing = OpuixMotion.EaseOut)) +
                    scaleIn(OpuixMotion.springFastSpatial(), initialScale = 0.7f),
                exit = fadeOut(tween(OpuixMotion.DurationExitFast, easing = OpuixMotion.EaseExit)) +
                    scaleOut(tween(OpuixMotion.DurationExitFast, easing = OpuixMotion.EaseExit), targetScale = 0.7f),
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(OpuixTheme.shapes.circle)
                        .clickable(role = Role.Button, onClick = { onQueryChange("") }),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = OpuixIcons.Close,
                        contentDescription = "Clear search",
                        size = 16.dp,
                        tint = colors.textTertiary,
                    )
                }
            }
        }
    }
}

/**
 * Top chrome bar (`#EFEFEF` light / `#0B0B0B` dark) with left circular button, right connected
 * button cluster, and either a standard inline title (`largeTitle = false`) or a single persistent
 * large title (`28sp`) that continuously moves along a circle-clearing curved path and scales down
 * to `20sp` inline at solid opacity (`alpha = 1f`, zero crossfade) as [collapseProgress] advances
 * `0f -> 1f`. When [inlineTitleOverride] is non-blank (e.g. multi-select counter), it occupies the
 * inline slot while the below-row title fades out if scrolled.
 */
@Composable
fun ChromeTopBar(
    modifier: Modifier = Modifier,
    title: String? = null,
    largeTitle: Boolean = false,
    navigationIcon: ImageVector? = OpuixIcons.MenuAsymmetric,
    navigationDescription: String? = "Menu",
    onNavigationClick: (() -> Unit)? = null,
    actions: List<ConnectedIconButtonAction> = emptyList(),
    backgroundColor: Color = OpuixTheme.colors.bg,
    collapseProgress: Float = 0f,
    inlineTitleOverride: String? = null,
    searchActive: Boolean = false,
    searchQuery: String = "",
    onSearchQueryChange: ((String) -> Unit)? = null,
    onSearchClose: (() -> Unit)? = null,
    onSearchSubmit: (() -> Unit)? = null,
    searchPlaceholder: String = "Search",
) {
    val colors = OpuixTheme.colors
    val topButtonSize = OpuixTheme.spacing.topButtonSize
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    var wasSearchActive by remember { mutableStateOf(false) }
    val searchExpandProgress by animateFloatAsState(
        targetValue = if (searchActive) 1f else 0f,
        animationSpec = if (searchActive) {
            spring(
                dampingRatio = 0.88f,
                stiffness = 560f,
                visibilityThreshold = 0.002f,
            )
        } else {
            tween(
                durationMillis = 180,
                easing = OpuixMotion.EaseEmphasizedDecelerate,
            )
        },
        label = "chromeTopBarSearchExpand",
    )
    LaunchedEffect(searchActive) {
        if (searchActive) {
            focusRequester.requestFocus()
        } else if (wasSearchActive && onSearchClose == null) {
            focusManager.clearFocus()
        }
        wasSearchActive = searchActive
    }

    val isSearchMorphing = searchActive || searchExpandProgress > 0.005f
    val searchTitleFade = (1f - searchExpandProgress * 2.5f).coerceIn(0f, 1f)
    val lastActionsWidthPx = remember { intArrayOf(0) }

    val p = collapseProgress.coerceIn(0f, 1f)
    val hasTitle = !title.isNullOrBlank()
    var lastTitle by remember { mutableStateOf("") }
    if (hasTitle) lastTitle = title!!
    val wantLargeSlot = largeTitle && hasTitle
    var lastActiveP by remember { mutableFloatStateOf(p) }
    if (wantLargeSlot) lastActiveP = p
    val effectiveP = if (wantLargeSlot) p else lastActiveP
    val largePresence by animateFloatAsState(
        targetValue = if (wantLargeSlot) 1f else 0f,
        animationSpec = tween(200, easing = OpuixMotion.EaseEmphasizedDecelerate),
        label = "chromeLargeTitlePresence",
    )
    val hasNav = navigationIcon != null && onNavigationClick != null
    val showNavSlot = hasNav || isSearchMorphing
    val hasOverride = !inlineTitleOverride.isNullOrBlank()
    val showLargeTitle = (largeTitle || largePresence > 0.005f) && lastTitle.isNotEmpty()
    val showRegularInline = !largeTitle && largePresence <= 0.005f && !hasOverride && hasTitle

    Layout(
        modifier = modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .statusBarsPadding()
            .padding(
                start = OpuixTheme.spacing.chromeHorizontal,
                end = OpuixTheme.spacing.chromeHorizontal,
                top = 10.dp,
                bottom = 10.dp,
            ),
        content = {
            if (showNavSlot) {
                ChromeTopBarNavButton(
                    icon = navigationIcon ?: OpuixIcons.ArrowBack,
                    searchActive = searchActive,
                    contentDescription = if (searchActive) "Close search" else navigationDescription,
                    onClick = {
                        if (searchActive) {
                            onSearchClose?.invoke()
                        } else {
                            onNavigationClick?.invoke()
                        }
                    },
                    modifier = Modifier
                        .layoutId("nav")
                        .graphicsLayer {
                            alpha = if (hasNav) 1f else searchExpandProgress.coerceIn(0f, 1f)
                        },
                )
            }
            if (!isSearchMorphing) {
                if (actions.isNotEmpty()) {
                    ConnectedIconButtonGroup(
                        actions = actions,
                        modifier = Modifier.layoutId("actions"),
                    )
                }
            } else {
                val actionsFadeOut = (1f - searchExpandProgress * 2.85f).coerceIn(0f, 1f)
                val searchFadeIn = if (searchActive) {
                    ((searchExpandProgress - 0.22f) / 0.78f).coerceIn(0f, 1f)
                } else {
                    ((searchExpandProgress - 0.68f) / 0.32f).coerceIn(0f, 1f)
                }
                Box(
                    modifier = Modifier
                        .layoutId("searchPill")
                        .clip(OpuixTheme.shapes.pill)
                        .background(colors.surfaceTopButton, OpuixTheme.shapes.pill)
                        .border(
                            width = 0.75.dp,
                            color = colors.borderSubtle.copy(
                                alpha = colors.borderSubtle.alpha * searchExpandProgress.coerceIn(0f, 1f),
                            ),
                            shape = OpuixTheme.shapes.pill,
                        ),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (actions.isNotEmpty() && actionsFadeOut > 0.005f) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .graphicsLayer { alpha = actionsFadeOut },
                        ) {
                            ConnectedIconButtonGroup(actions = actions)
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .clipToBounds()
                            .graphicsLayer { alpha = searchFadeIn }
                            .padding(start = 14.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = OpuixIcons.Search,
                            contentDescription = null,
                            size = 18.dp,
                            tint = colors.textTertiary,
                        )
                        Spacer(Modifier.width(10.dp))
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { onSearchQueryChange?.invoke(it) },
                            singleLine = true,
                            textStyle = OpuixTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                            cursorBrush = SolidColor(colors.accent),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { onSearchSubmit?.invoke() }),
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(focusRequester),
                            decorationBox = { inner ->
                                Box(contentAlignment = Alignment.CenterStart) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = searchPlaceholder,
                                            style = OpuixTheme.typography.bodyLarge,
                                            color = colors.textTertiary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    inner()
                                }
                            },
                        )
                        AnimatedVisibility(
                            visible = searchQuery.isNotEmpty(),
                            enter = fadeIn(tween(OpuixMotion.DurationShort, easing = OpuixMotion.EaseOut)) +
                                scaleIn(OpuixMotion.springFastSpatial(), initialScale = 0.7f),
                            exit = fadeOut(tween(OpuixMotion.DurationExitFast, easing = OpuixMotion.EaseExit)) +
                                scaleOut(
                                    tween(OpuixMotion.DurationExitFast, easing = OpuixMotion.EaseExit),
                                    targetScale = 0.7f,
                                ),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(OpuixTheme.shapes.circle)
                                    .clickable(role = Role.Button, onClick = { onSearchQueryChange?.invoke("") }),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = OpuixIcons.Close,
                                    contentDescription = "Clear search",
                                    size = 16.dp,
                                    tint = colors.textTertiary,
                                )
                            }
                        }
                    }
                }
            }
            if (showLargeTitle) {
                Text(
                    text = lastTitle,
                    style = OpuixTheme.typography.titleLarge.copy(fontWeight = OpuixFontWeights.SemiBold),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.layoutId("mainTitle"),
                )
            }
            if (showRegularInline) {
                Text(
                    text = title!!,
                    style = OpuixTheme.typography.headline.copy(fontWeight = OpuixFontWeights.SemiBold),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.layoutId("regularInline"),
                )
            }
            if (hasOverride) {
                Text(
                    text = inlineTitleOverride!!,
                    style = OpuixTheme.typography.headline.copy(fontWeight = OpuixFontWeights.SemiBold),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.layoutId("overrideTitle"),
                )
            }
        },
    ) { measurables, constraints ->
        val rowHeightPx = 48.dp.roundToPx()
        val expandedExtraPx = 48.6.dp.toPx()
        val currentExtraPx = (expandedExtraPx * (1f - effectiveP) * largePresence).roundToInt()
        val totalHeightPx = rowHeightPx + currentExtraPx

        val looseConstraints = constraints.copy(minWidth = 0, minHeight = 0)
        val navPlaceable = measurables
            .firstOrNull { it.layoutId == "nav" }
            ?.measure(looseConstraints)
        val actionsPlaceable = measurables
            .firstOrNull { it.layoutId == "actions" }
            ?.measure(looseConstraints)

        val navW = navPlaceable?.width ?: 0
        val navH = navPlaceable?.height ?: 0
        val defaultActionsW = if (actions.isNotEmpty()) {
            val segW = topButtonSize.roundToPx()
            val segGap = 2.dp.roundToPx()
            actions.size * segW + (actions.size - 1) * segGap
        } else {
            44.dp.roundToPx()
        }
        val actionsWidth = when {
            actionsPlaceable != null -> actionsPlaceable.width.also { lastActionsWidthPx[0] = it }
            lastActionsWidthPx[0] > 0 -> lastActionsWidthPx[0]
            else -> defaultActionsW
        }
        val actionsW = actionsPlaceable?.width ?: if (actions.isNotEmpty()) actionsWidth else 0
        val actionsH = actionsPlaceable?.height ?: 0
        val maxWidth = if (constraints.hasBoundedWidth) {
            constraints.maxWidth
        } else {
            (navW + actionsW + 120.dp.roundToPx()).coerceAtLeast(constraints.minWidth)
        }

        val targetSearchPillW = (maxWidth - navW - 10.dp.roundToPx()).coerceAtLeast(actionsWidth)
        val currentSearchPillW = (actionsWidth + (targetSearchPillW - actionsWidth) * searchExpandProgress)
            .roundToInt()
            .coerceIn(1, maxWidth)
        val searchPillPlaceable = measurables
            .firstOrNull { it.layoutId == "searchPill" }
            ?.measure(Constraints.fixed(currentSearchPillW, 44.dp.roundToPx()))

        val startXPx = 2.dp.toPx()
        val endXPx = if (hasNav) (navW + 9.dp.toPx()) else 2.dp.toPx()
        val inlineAvailPx = (
            maxWidth -
                endXPx.roundToInt() -
                (if (actionsW > 0) actionsW + 12.dp.roundToPx() else 4.dp.roundToPx())
            ).coerceAtLeast(1)

        val collapsedScale = 20f / 28f
        val scale = 1f - (1f - collapsedScale) * effectiveP
        val fullAvailPx = (maxWidth - 4.dp.roundToPx()).coerceAtLeast(1)
        val mainTitlePlaceable = measurables
            .firstOrNull { it.layoutId == "mainTitle" }
            ?.let { measurable ->
                val intrinsicW = measurable.maxIntrinsicWidth(Constraints.Infinity)
                val mainMaxW = if (intrinsicW * collapsedScale > inlineAvailPx) {
                    (inlineAvailPx / collapsedScale).roundToInt().coerceIn(1, fullAvailPx)
                } else {
                    fullAvailPx
                }
                measurable.measure(
                    Constraints(
                        minWidth = 0,
                        maxWidth = mainMaxW,
                        minHeight = 0,
                        maxHeight = Constraints.Infinity,
                    ),
                )
            }

        val inlineConstraints = Constraints(
            minWidth = 0,
            maxWidth = inlineAvailPx,
            minHeight = 0,
            maxHeight = Constraints.Infinity,
        )
        val regularInlinePlaceable = measurables
            .firstOrNull { it.layoutId == "regularInline" }
            ?.measure(inlineConstraints)
        val overrideTitlePlaceable = measurables
            .firstOrNull { it.layoutId == "overrideTitle" }
            ?.measure(inlineConstraints)

        val xProgress = if (hasNav) (1f - (1f - effectiveP).pow(2.2f)) else effectiveP
        val currentXPx = if (!hasOverride) {
            startXPx + (endXPx - startXPx) * xProgress
        } else {
            startXPx
        }
        val startCenterYPx = rowHeightPx + (expandedExtraPx * largePresence) * 0.52f
        val endCenterYPx = rowHeightPx / 2f
        val currentCenterYPx = startCenterYPx + (endCenterYPx - startCenterYPx) * effectiveP
        val titleAlpha = (
            if (!hasOverride) {
                largePresence
            } else {
                largePresence * (1f - effectiveP * 1.6f).coerceIn(0f, 1f)
            }
            ) * searchTitleFade

        layout(maxWidth, totalHeightPx) {
            navPlaceable?.place(0, (rowHeightPx - navH) / 2)
            actionsPlaceable?.place(maxWidth - actionsW, (rowHeightPx - actionsH) / 2)
            searchPillPlaceable?.place(
                maxWidth - searchPillPlaceable.width,
                (rowHeightPx - searchPillPlaceable.height) / 2,
            )
            mainTitlePlaceable?.placeWithLayer(0, 0) {
                transformOrigin = TransformOrigin(0f, 0.5f)
                scaleX = scale
                scaleY = scale
                translationX = currentXPx
                translationY = currentCenterYPx - mainTitlePlaceable.height / 2f
                this.alpha = titleAlpha
            }
            regularInlinePlaceable?.placeWithLayer(
                endXPx.roundToInt(),
                (rowHeightPx - regularInlinePlaceable.height) / 2,
            ) {
                this.alpha = searchTitleFade
            }
            overrideTitlePlaceable?.placeWithLayer(
                endXPx.roundToInt(),
                (rowHeightPx - overrideTitlePlaceable.height) / 2,
            ) {
                this.alpha = searchTitleFade
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChromeTopBarNavButton(
    icon: ImageVector,
    searchActive: Boolean,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpuixTheme.colors
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var showTooltip by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) OpuixMotion.PressScaleIcon else 1f,
        animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
    )
    val pressedBg = if (colors.isDark) Color(0xFF2E2E2C) else Color(0xFFD8D8D6)
    val circleBg by animateColorAsState(
        targetValue = if (isPressed) pressedBg else colors.surfaceTopButton,
        animationSpec = OpuixMotion.springFastEffects(),
        label = "chromeNavBtnBg",
    )
    val corner by animateDpAsState(
        targetValue = if (isPressed) 12.dp else 22.dp,
        animationSpec = OpuixMotion.springFastSpatial(0.1.dp),
        label = "chromeNavBtnCorner",
    )
    val buttonShape = RoundedCornerShape(corner)

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(buttonShape)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = {
                    showTooltip = false
                    onClick()
                },
                onLongClick = if (!contentDescription.isNullOrBlank()) {
                    {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        showTooltip = true
                    }
                } else {
                    null
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(OpuixTheme.spacing.topButtonSize)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(buttonShape)
                .background(circleBg, buttonShape),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = searchActive,
                transitionSpec = {
                    fadeIn(tween(150, easing = OpuixMotion.EaseOut)) togetherWith
                        fadeOut(tween(120, easing = OpuixMotion.EaseExit))
                },
                label = "chromeNavIconSwap",
            ) { inSearch ->
                Icon(
                    imageVector = if (inSearch) OpuixIcons.ArrowBack else icon,
                    contentDescription = contentDescription,
                    size = 22.dp,
                    tint = colors.textPrimary,
                )
            }
        }
        if (!contentDescription.isNullOrBlank()) {
            TopBarActionTooltipPopup(
                visible = showTooltip,
                text = contentDescription,
                onDismiss = { showTooltip = false },
            )
        }
    }
}

/**
 * Helper returning `(collapseProgress, nestedScrollConnection)` so collapsing headers and rising
 * pinned sheets work smoothly on BOTH long scrolling lists and short 1-item lists.
 */
@Composable
fun rememberCollapsingHeaderState(collapseRange: Dp = 48.6.dp): Pair<Float, NestedScrollConnection> {
    val density = LocalDensity.current
    val rangePx = with(density) { collapseRange.toPx().coerceAtLeast(1f) }
    val offsetPxState = rememberSaveable { mutableFloatStateOf(0f) }
    val connection = remember(rangePx, offsetPxState) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val dy = available.y
                val currentOffset = offsetPxState.floatValue
                // Dragging up (dy < 0) collapses header BEFORE scrolling list
                if (dy < 0f && currentOffset < rangePx) {
                    val newOffset = (currentOffset - dy).coerceIn(0f, rangePx)
                    val consumed = currentOffset - newOffset
                    offsetPxState.floatValue = newOffset
                    return Offset(0f, consumed)
                }
                return Offset.Zero
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                val dy = available.y
                val currentOffset = offsetPxState.floatValue
                // Pulling down (dy > 0) at list top expands header back open
                if (dy > 0f && currentOffset > 0f) {
                    val newOffset = (currentOffset - dy).coerceIn(0f, rangePx)
                    val used = currentOffset - newOffset
                    offsetPxState.floatValue = newOffset
                    return Offset(0f, used)
                }
                return Offset.Zero
            }
        }
    }
    return (offsetPxState.floatValue / rangePx).coerceIn(0f, 1f) to connection
}

/**
 * Main-tab shell (`#EFEFEF` / `#0B0B0B` chrome + raised `28dp` rounded-top `#FFFFFF` / `#181817`
 * sheet merging seamlessly into the bottom navigation bar).
 *
 * When [collapsingTitle] is non-null, it sits **outside** the white sheet on `#EFEFEF` at
 * `collapseProgress = 0f`; as [collapseProgress] advances `0f -> 1f`, the `28dp`-rounded sheet
 * rises smoothly by `48.6dp` and pins cleanly at the exact top-bar seam while preserving its
 * rounded top corners and curved `0.75dp` hairline.
 */
@Composable
fun RaisedSheetScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingOverlay: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    hideBottomBarOnIme: Boolean = true,
    collapsingTitle: String? = null,
    collapseProgress: Float = 0f,
    sheetBackgroundOverlay: (@Composable BoxScope.() -> Unit)? = null,
    hideBottomBar: Boolean = false,
    overlayAlpha: Float = 1f,
    sheetForegroundOverlay: (@Composable BoxScope.() -> Unit)? = null,
    allCornersRounded: Boolean = false,
    sheetEndMargin: Dp = 0.dp,
    sheetVerticalMargin: Dp = 0.dp,
    overlayMaxWidth: Dp = Dp.Unspecified,
    showOverlayBackdropFade: Boolean = true,
    content: @Composable (PaddingValues) -> Unit,
) {
    val colors = OpuixTheme.colors
    val density = LocalDensity.current
    var overlayHeightPx by remember { mutableIntStateOf(0) }
    var bottomBarHeightPx by remember { mutableIntStateOf(0) }
    val overlayHeight = with(density) { overlayHeightPx.toDp() }
    val bottomBarHeight = with(density) { bottomBarHeightPx.toDp() }
    val sheetShape = if (allCornersRounded) RoundedCornerShape(24.dp) else OpuixTheme.shapes.raisedSheetTop
    val topHairline = colors.sheetTopHairline
    val imeBottomPx = WindowInsets.ime.getBottom(density)
    val navBottomPx = WindowInsets.navigationBars.getBottom(density)
    val imeVisible = imeBottomPx > navBottomPx
    val p = collapseProgress.coerceIn(0f, 1f)
    val showHeaderSlot = !collapsingTitle.isNullOrBlank()
    var lastHeaderTitle by remember { mutableStateOf("") }
    if (!collapsingTitle.isNullOrBlank()) {
        lastHeaderTitle = collapsingTitle
    }
    var lastHeaderP by remember { mutableFloatStateOf(p) }
    if (showHeaderSlot) lastHeaderP = p
    val effectiveHeaderP = if (showHeaderSlot) p else lastHeaderP
    val headerPresence by animateFloatAsState(
        targetValue = if (showHeaderSlot) 1f else 0f,
        animationSpec = tween(200, easing = OpuixMotion.EaseEmphasizedDecelerate),
        label = "raisedSheetHeaderPresence",
    )
    val headerSlotHeight = (48.6f * (1f - effectiveHeaderP) * headerPresence).dp
    val headerTitleAlpha = headerPresence * (1f - effectiveHeaderP * 2f).coerceIn(0f, 1f)
    val animatedOverlayAlpha by animateFloatAsState(
        targetValue = overlayAlpha.coerceIn(0f, 1f),
        animationSpec = tween(120, easing = OpuixMotion.EaseOut),
        label = "raisedSheetOverlayAlpha",
    )
    val bottomBarVisible = !hideBottomBar && !(hideBottomBarOnIme && imeVisible)
    val bottomBarOverlap = if (bottomBarHeight > 0.dp) minOf(10.dp, bottomBarHeight) else 0.dp
    val sheetBottomMargin = (bottomBarHeight - bottomBarOverlap).coerceAtLeast(0.dp)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            topBar()
            if (headerSlotHeight > 0.5.dp) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(headerSlotHeight)
                        .padding(horizontal = OpuixTheme.spacing.chromeHorizontal + 4.dp),
                    contentAlignment = Alignment.TopStart,
                ) {
                    AnimatedContent(
                        targetState = lastHeaderTitle,
                        transitionSpec = {
                            fadeIn(tween(150, easing = OpuixMotion.EaseOut)) togetherWith
                                fadeOut(tween(100, easing = OpuixMotion.EaseExit))
                        },
                        label = "raisedSheetHeaderTitle",
                    ) { titleText ->
                        Text(
                            text = titleText,
                            style = OpuixTheme.typography.titleLarge.copy(fontWeight = OpuixFontWeights.SemiBold),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.graphicsLayer {
                                alpha = headerTitleAlpha
                                translationY = -effectiveHeaderP * 14.dp.toPx()
                            },
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                if (!allCornersRounded && sheetBottomMargin > 0.dp) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(sheetBottomMargin)
                            .background(colors.surfaceSheet),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            end = sheetEndMargin,
                            top = sheetVerticalMargin,
                            bottom = sheetBottomMargin + sheetVerticalMargin,
                        )
                        .clip(sheetShape)
                        .background(colors.surfaceSheet, sheetShape)
                        .then(
                            if (allCornersRounded) {
                                Modifier.border(0.75.dp, topHairline, sheetShape)
                            } else {
                                Modifier.drawWithContent {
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
                                    drawPath(
                                        path = path,
                                        color = topHairline,
                                        style = Stroke(width = strokePx),
                                    )
                                }
                            },
                        ),
                ) {
                    // Sheet-clipped ambient overlay (e.g. snowfall strictly confined inside the 28dp sheet)
                    sheetBackgroundOverlay?.invoke(this)
                    val imeExtraBottom = with(density) { (imeBottomPx - navBottomPx).coerceAtLeast(0).toDp() }
                    val belowOverlayDp = bottomBarOverlap + if (hideBottomBarOnIme) imeExtraBottom else 0.dp
                    content(
                        PaddingValues(
                            bottom = overlayHeight + belowOverlayDp,
                        ),
                    )
                    if (showOverlayBackdropFade) {
                        if (overlayHeightPx > 0 && animatedOverlayAlpha > 0.01f) {
                            val zone1Height = 36.dp
                            val totalFadeHeight = zone1Height + overlayHeight + belowOverlayDp
                            Canvas(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(totalFadeHeight)
                                    .graphicsLayer { alpha = animatedOverlayAlpha },
                            ) {
                                val h = size.height
                                if (h <= 0f) return@Canvas
                                val zone1Px = zone1Height.toPx().coerceAtMost(h)
                                val overlayPx = overlayHeightPx.toFloat().coerceAtLeast(0f)
                                // Reach solid 1.0 alpha right at the bottom border of the overlay capsule
                                // (accounting for ComposerBar's 14dp lower outer margin) so zero text ever
                                // leaks underneath the composer.
                                val capsuleMarginPx = 14.dp.toPx()
                                val zone2SpanPx = (overlayPx - capsuleMarginPx)
                                    .coerceAtLeast(overlayPx * 0.72f)
                                val solidYPx = (zone1Px + zone2SpanPx).coerceAtMost(h)

                                val z1End = (zone1Px / h).coerceIn(0f, 1f)
                                val solidFrac = (solidYPx / h).coerceIn(z1End, 1f)
                                val z1Mid = (z1End * 0.52f).coerceIn(0f, z1End)
                                val z2Mid = (z1End + (solidFrac - z1End) * 0.48f).coerceIn(z1End, solidFrac)
                                val z2Late = (z1End + (solidFrac - z1End) * 0.82f).coerceIn(z2Mid, solidFrac)

                                val sheetColor = colors.surfaceSheet
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        0.00f to sheetColor.copy(alpha = 0.00f),
                                        z1Mid to sheetColor.copy(alpha = 0.16f),
                                        z1End to sheetColor.copy(alpha = 0.44f),
                                        z2Mid to sheetColor.copy(alpha = 0.72f),
                                        z2Late to sheetColor.copy(alpha = 0.94f),
                                        solidFrac to sheetColor.copy(alpha = 1.00f),
                                        1.00f to sheetColor.copy(alpha = 1.00f),
                                    ),
                                )
                            }
                        } else if (bottomBarVisible && bottomBarHeightPx > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(20.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            0.00f to colors.surfaceSheet.copy(alpha = 0.00f),
                                            0.25f to colors.surfaceSheet.copy(alpha = 0.06f),
                                            0.50f to colors.surfaceSheet.copy(alpha = 0.22f),
                                            0.72f to colors.surfaceSheet.copy(alpha = 0.50f),
                                            0.88f to colors.surfaceSheet.copy(alpha = 0.80f),
                                            1.00f to colors.surfaceSheet.copy(alpha = 1.00f),
                                        ),
                                    ),
                            )
                        }
                    }
                    sheetForegroundOverlay?.invoke(this)
                    // No outer animateContentSize: ComposerBar owns its own 1<->2 row morph and
                    // Projects FAB crossfades cleanly at final size with zero bounce (`r4_09`).
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(bottom = bottomBarOverlap)
                            .graphicsLayer { alpha = animatedOverlayAlpha }
                            .then(if (hideBottomBarOnIme) Modifier.imePadding() else Modifier)
                            .onSizeChanged { overlayHeightPx = it.height },
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Box(
                            modifier = if (overlayMaxWidth != Dp.Unspecified) {
                                Modifier.widthIn(max = overlayMaxWidth)
                            } else {
                                Modifier.fillMaxWidth()
                            },
                        ) {
                            floatingOverlay()
                        }
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .then(if (hideBottomBarOnIme) Modifier.imePadding() else Modifier)
                            .padding(
                                start = 16.dp,
                                end = 16.dp,
                                bottom = (overlayHeight + bottomBarOverlap + 12.dp).coerceAtLeast(bottomBarOverlap + 16.dp),
                            ),
                    ) {
                        snackbarHost()
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .onSizeChanged { bottomBarHeightPx = it.height },
                ) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = bottomBarVisible,
                        enter = expandVertically(
                            animationSpec = tween(220, easing = OpuixMotion.EaseEmphasizedDecelerate),
                            expandFrom = Alignment.Top,
                        ) + fadeIn(tween(200, easing = OpuixMotion.EaseOut)),
                        exit = shrinkVertically(
                            animationSpec = tween(220, easing = OpuixMotion.EaseEmphasizedDecelerate),
                            shrinkTowards = Alignment.Top,
                        ) + fadeOut(tween(180, easing = OpuixMotion.EaseExit)),
                    ) {
                        bottomBar()
                    }
                }
            }
        }
    }
}

@Composable
fun TopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    navigationIcon: ImageVector? = null,
    onNavigationClick: (() -> Unit)? = null,
    showDivider: Boolean = false,
    respectStatusBar: Boolean = true,
    backgroundColor: Color = OpuixTheme.colors.bg,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = OpuixTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .then(if (respectStatusBar) Modifier.statusBarsPadding() else Modifier),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(OpuixTheme.spacing.topBarHeight)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (navigationIcon != null && onNavigationClick != null) {
                IconButton(
                    icon = navigationIcon,
                    onClick = onNavigationClick,
                    size = 44.dp,
                    iconSize = 22.dp,
                )
                Spacer(Modifier.width(4.dp))
            } else {
                Spacer(Modifier.width(8.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = OpuixTheme.typography.headline,
                    color = colors.textPrimary,
                    maxLines = 1,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = OpuixTheme.typography.caption,
                        color = colors.textTertiary,
                        maxLines = 1,
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                content = actions,
            )
        }
        AnimatedVisibility(
            visible = showDivider,
            enter = fadeIn(tween(OpuixMotion.DurationShort, easing = OpuixMotion.EaseOut)),
            exit = fadeOut(tween(OpuixMotion.DurationExitFast, easing = OpuixMotion.EaseExit)),
        ) {
            HorizontalDivider()
        }
    }
}

enum class BannerTone {
    Info,
    Warning,
    Error,
    Accent,
}

@Composable
fun Banner(
    message: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    tone: BannerTone = BannerTone.Info,
    leadingIcon: ImageVector? = null,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = OpuixTheme.colors
    val (bg, fg) = when (tone) {
        BannerTone.Info -> colors.linkBg to colors.link
        BannerTone.Warning -> colors.warningContainer to colors.warning
        BannerTone.Error -> colors.errorContainer to colors.errorText
        BannerTone.Accent -> colors.accentContainer to (if (colors.isDark) colors.accentSoft else colors.accent)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(OpuixTheme.shapes.sm)
            .background(bg)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            Icon(imageVector = leadingIcon, size = 20.dp, tint = fg)
            Spacer(Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            if (!title.isNullOrBlank()) {
                Text(
                    text = title,
                    style = OpuixTheme.typography.bodySmall.copy(fontWeight = OpuixFontWeights.Emphasized),
                    color = fg,
                )
                Spacer(Modifier.height(2.dp))
            }
            Text(
                text = message,
                style = OpuixTheme.typography.bodySmall,
                color = fg,
            )
        }
        if (!actionText.isNullOrBlank() && onAction != null) {
            Spacer(Modifier.width(12.dp))
            Text(
                text = actionText,
                style = OpuixTheme.typography.bodySmall.copy(fontWeight = OpuixFontWeights.Emphasized),
                color = fg,
                modifier = Modifier
                    .clip(OpuixTheme.shapes.pill)
                    .clickable(onClick = onAction)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

enum class SnackbarPosition { Bottom, Top }

@Immutable
data class SnackbarData(
    val id: Long,
    val message: String,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null,
    val visible: Boolean = true,
    val position: SnackbarPosition = SnackbarPosition.Bottom,
    val subtitle: String? = null,
    val leadingIcon: ImageVector? = null,
    val showDismissIcon: Boolean = true,
    val showFeedbackThumbs: Boolean = false,
    val onThumbFeedback: ((Boolean) -> Unit)? = null,
    val persistent: Boolean = false,
)

@Stable
class SnackbarHostState {
    private var nextId = 0L

    val items = mutableStateListOf<SnackbarData>()

    val currentData: SnackbarData?
        get() = items.lastOrNull { it.visible } ?: items.lastOrNull()

    val currentMessage: String?
        get() = currentData?.message

    val actionLabel: String?
        get() = currentData?.actionLabel

    val onActionCallback: (() -> Unit)?
        get() = currentData?.onAction

    fun show(
        message: String,
        action: String? = null,
        onAction: (() -> Unit)? = null,
        position: SnackbarPosition = SnackbarPosition.Bottom,
        subtitle: String? = null,
        leadingIcon: ImageVector? = null,
        showDismissIcon: Boolean = true,
        showFeedbackThumbs: Boolean = false,
        onThumbFeedback: ((Boolean) -> Unit)? = null,
        persistent: Boolean = false,
    ): Long {
        nextId += 1L
        val data = SnackbarData(
            id = nextId,
            message = message,
            actionLabel = action,
            onAction = onAction,
            visible = true,
            position = position,
            subtitle = subtitle,
            leadingIcon = leadingIcon,
            showDismissIcon = showDismissIcon,
            showFeedbackThumbs = showFeedbackThumbs,
            onThumbFeedback = onThumbFeedback,
            persistent = persistent,
        )
        items.add(data)
        val maxVisibleForPosition = if (position == SnackbarPosition.Top) 1 else 4
        while (items.count { it.visible && it.position == position } > maxVisibleForPosition) {
            val oldestVisible = items.firstOrNull { it.visible && it.position == position } ?: break
            requestDismiss(oldestVisible.id)
        }
        while (items.count { !it.visible } > 8) {
            val oldestHiddenIdx = items.indexOfFirst { !it.visible }
            if (oldestHiddenIdx >= 0) items.removeAt(oldestHiddenIdx) else break
        }
        return data.id
    }

    fun requestDismiss(id: Long) {
        val index = items.indexOfFirst { it.id == id }
        if (index >= 0 && items[index].visible) {
            items[index] = items[index].copy(visible = false)
        }
    }

    fun dismiss(id: Long) {
        items.removeAll { it.id == id }
    }

    fun dismiss() {
        items.clear()
    }
}

@Composable
fun rememberSnackbarController(): Pair<SnackbarHostState, (String, String?, (() -> Unit)?) -> Unit> {
    val state = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val trigger: (String, String?, (() -> Unit)?) -> Unit = { msg, action, cb ->
        val id = state.show(msg, action, cb)
        val overflowExitingIds = state.items.filter { !it.visible }.map { it.id }
        overflowExitingIds.forEach { exitingId ->
            scope.launch {
                delay(240L)
                state.dismiss(exitingId)
            }
        }
        scope.launch {
            delay(3800L)
            state.requestDismiss(id)
            delay(240L)
            state.dismiss(id)
        }
    }
    return state to trigger
}

/**
 * Top-anchored snackbar banner (`8.dp` below top chrome, `16.dp` radius, `#242426` dark / `#FFFFFF`
 * light card with crisp `1.dp` border & elevation). Supports optional leading icon, primary +
 * subtitle copy, feedback thumbs (`👍`/`👎` + divider + `✕`), tonal action pill, and smooth
 * top-down slide enter (`240ms`) / slide-up exit (`180ms`).
 */
@Composable
fun TopSnackbarHost(
    state: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val colors = OpuixTheme.colors
    val density = LocalDensity.current
    val slideDistancePx = with(density) { 36.dp.toPx() }
    val cardShape = RoundedCornerShape(16.dp)
    val cardBg = if (colors.isDark) Color(0xFF242426) else Color(0xFFFFFFFF)
    val cardBorder = if (colors.isDark) Color(0x28FFFFFF) else Color(0x1A181818)
    val dividerColor = if (colors.isDark) Color(0x26FFFFFF) else Color(0x1A181818)
    val pillBg = if (colors.isDark) Color(0xFF343438) else Color(0xFFF0EFEA)

    val topItems = state.items.filter { it.position == SnackbarPosition.Top }
    if (topItems.isEmpty()) return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        topItems.forEach { data ->
            key(data.id) {
                val enterExitProgress = remember { Animatable(0f) }

                LaunchedEffect(data.id, data.persistent) {
                    if (!data.persistent) {
                        delay(3800L)
                        state.requestDismiss(data.id)
                    }
                }

                LaunchedEffect(data.visible) {
                    if (data.visible) {
                        enterExitProgress.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(240, easing = OpuixMotion.EaseOut),
                        )
                    } else {
                        enterExitProgress.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(180, easing = OpuixMotion.EaseExit),
                        )
                        state.dismiss(data.id)
                    }
                }

                val progress = enterExitProgress.value.coerceIn(0f, 1f)

                Row(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                        .graphicsLayer {
                            translationY = -(1f - progress) * slideDistancePx
                            alpha = progress
                        }
                        .shadow(
                            elevation = if (colors.isDark) 8.dp else 10.dp,
                            shape = cardShape,
                            ambientColor = colors.shadow,
                            spotColor = colors.shadow,
                        )
                        .clip(cardShape)
                        .background(cardBg, cardShape)
                        .border(1.dp, cardBorder, cardShape)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (data.leadingIcon != null) {
                        Icon(
                            imageVector = data.leadingIcon,
                            size = 20.dp,
                            tint = colors.textPrimary,
                        )
                        Spacer(Modifier.width(12.dp))
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = data.message,
                            style = OpuixTheme.typography.bodyMedium.copy(
                                fontSize = 15.sp,
                                fontWeight = OpuixFontWeights.SemiBold,
                            ),
                            color = colors.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!data.subtitle.isNullOrBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = data.subtitle,
                                style = OpuixTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                color = colors.textSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Spacer(Modifier.width(10.dp))

                    when {
                        data.showFeedbackThumbs -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .clickable(
                                            enabled = data.visible,
                                            role = Role.Button,
                                            onClick = {
                                                data.onThumbFeedback?.invoke(true)
                                                state.requestDismiss(data.id)
                                            },
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = OpuixIcons.ThumbsUp,
                                        contentDescription = "Thumbs up",
                                        size = 18.dp,
                                        tint = colors.textPrimary,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .clickable(
                                            enabled = data.visible,
                                            role = Role.Button,
                                            onClick = {
                                                data.onThumbFeedback?.invoke(false)
                                                state.requestDismiss(data.id)
                                            },
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = OpuixIcons.ThumbsDown,
                                        contentDescription = "Thumbs down",
                                        size = 18.dp,
                                        tint = colors.textPrimary,
                                    )
                                }
                                if (data.showDismissIcon) {
                                    Spacer(Modifier.width(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(24.dp)
                                            .background(dividerColor),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .clickable(
                                                enabled = data.visible,
                                                role = Role.Button,
                                                onClick = { state.requestDismiss(data.id) },
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = OpuixIcons.Close,
                                            contentDescription = "Dismiss",
                                            size = 16.dp,
                                            tint = colors.textSecondary,
                                        )
                                    }
                                }
                            }
                        }

                        !data.actionLabel.isNullOrBlank() -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .height(34.dp)
                                        .clip(RoundedCornerShape(17.dp))
                                        .background(pillBg, RoundedCornerShape(17.dp))
                                        .clickable(
                                            enabled = data.visible,
                                            role = Role.Button,
                                            onClick = {
                                                data.onAction?.invoke()
                                                state.requestDismiss(data.id)
                                            },
                                        )
                                        .padding(horizontal = 14.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = data.actionLabel,
                                        style = OpuixTheme.typography.bodySmall.copy(
                                            fontSize = 13.5.sp,
                                            fontWeight = OpuixFontWeights.SemiBold,
                                        ),
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                    )
                                }
                                if (data.showDismissIcon) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .clickable(
                                                enabled = data.visible,
                                                role = Role.Button,
                                                onClick = { state.requestDismiss(data.id) },
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = OpuixIcons.Close,
                                            contentDescription = "Dismiss",
                                            size = 16.dp,
                                            tint = colors.textSecondary,
                                        )
                                    }
                                }
                            }
                        }

                        data.showDismissIcon -> {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .clickable(
                                        enabled = data.visible,
                                        role = Role.Button,
                                        onClick = { state.requestDismiss(data.id) },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = OpuixIcons.Close,
                                    contentDescription = "Dismiss",
                                    size = 16.dp,
                                    tint = colors.textSecondary,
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
 * Bottom-anchored upward-stacking charcoal Snackbar host (`14.dp` radius, `#232326` dark /
 * `#1F1F22` light card with subtle border, leading icon defaulting to [OpuixIcons.Check],
 * optional tonal action pill, and optional trailing `✕` dismiss button).
 */
@Composable
fun SnackbarHost(
    state: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val colors = OpuixTheme.colors
    val density = LocalDensity.current
    val gapPx = with(density) { 8.dp.toPx() }
    val enterSlidePx = with(density) { 20.dp.toPx() }
    val exitSlidePx = with(density) { 10.dp.toPx() }
    val fallbackHeightPx = with(density) { 48.dp.roundToPx() }
    val heights = remember { mutableStateMapOf<Long, Int>() }

    val bottomItems = state.items.filter { it.position == SnackbarPosition.Bottom }
    val activeIds = bottomItems.map { it.id }
    LaunchedEffect(activeIds) {
        heights.keys.retainAll(activeIds.toSet())
    }

    val visibleItems = bottomItems.filter { it.visible }
    val cardShape = RoundedCornerShape(14.dp)
    val cardBg = if (colors.isDark) Color(0xFF232326) else Color(0xFF1F1F22)
    val cardBorder = Color(0x22FFFFFF)
    val cardTextColor = Color(0xFFF5F5F2)
    val cardMutedColor = Color(0xFFB4B4B0)
    val actionPillBg = Color(0xFF343438)

    Box(
        modifier = modifier,
        contentAlignment = Alignment.BottomCenter,
    ) {
        bottomItems.forEach { data ->
            key(data.id) {
                var lastAgeIndex by remember { mutableIntStateOf(0) }
                var lastTargetOffsetY by remember { mutableFloatStateOf(0f) }

                if (data.visible) {
                    val visPos = visibleItems.indexOfFirst { it.id == data.id }
                    if (visPos >= 0) {
                        val age = visibleItems.lastIndex - visPos
                        var offset = 0f
                        for (newerIdx in (visPos + 1)..visibleItems.lastIndex) {
                            val newerId = visibleItems[newerIdx].id
                            offset -= (heights[newerId] ?: fallbackHeightPx) + gapPx
                        }
                        lastAgeIndex = age
                        lastTargetOffsetY = offset
                    }
                }

                val ageIndex = lastAgeIndex
                val targetOffsetY = lastTargetOffsetY
                val offsetY by animateFloatAsState(
                    targetValue = targetOffsetY,
                    animationSpec = spring(
                        dampingRatio = 0.84f,
                        stiffness = 440f,
                        visibilityThreshold = 0.5f,
                    ),
                    label = "snackbarOffsetY",
                )
                val targetDepthScale = (1f - ageIndex * 0.025f).coerceAtLeast(0.92f)
                val targetDepthAlpha = (1f - ageIndex * 0.05f).coerceAtLeast(0.82f)
                val depthScale by animateFloatAsState(
                    targetValue = targetDepthScale,
                    animationSpec = spring(
                        dampingRatio = 0.84f,
                        stiffness = 440f,
                        visibilityThreshold = OpuixMotion.FineVisibilityThreshold,
                    ),
                    label = "snackbarDepthScale",
                )
                val depthAlpha by animateFloatAsState(
                    targetValue = targetDepthAlpha,
                    animationSpec = spring(
                        dampingRatio = 0.84f,
                        stiffness = 440f,
                        visibilityThreshold = OpuixMotion.FineVisibilityThreshold,
                    ),
                    label = "snackbarDepthAlpha",
                )
                val enterExitProgress = remember { Animatable(0f) }

                LaunchedEffect(data.id, data.persistent) {
                    if (!data.persistent) {
                        delay(3800L)
                        state.requestDismiss(data.id)
                    }
                }

                LaunchedEffect(data.visible) {
                    if (data.visible) {
                        enterExitProgress.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(220, easing = OpuixMotion.EaseOut),
                        )
                    } else {
                        enterExitProgress.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(180, easing = OpuixMotion.EaseExit),
                        )
                        state.dismiss(data.id)
                    }
                }

                val enterExit = enterExitProgress.value.coerceIn(0f, 1f)
                val slideDelta = if (data.visible) enterSlidePx else exitSlidePx
                val leading = data.leadingIcon ?: OpuixIcons.Check

                Row(
                    modifier = Modifier
                        .zIndex(if (data.visible) (100 - ageIndex).toFloat() else (50 - ageIndex).toFloat())
                        .onSizeChanged { heights[data.id] = it.height }
                        .graphicsLayer {
                            translationY = offsetY + (1f - enterExit) * slideDelta
                            val s = depthScale * (0.95f + 0.05f * enterExit)
                            scaleX = s
                            scaleY = s
                            alpha = depthAlpha * enterExit
                        }
                        .shadow(
                            elevation = 6.dp,
                            shape = cardShape,
                            ambientColor = colors.shadow,
                            spotColor = colors.shadow,
                        )
                        .clip(cardShape)
                        .background(cardBg, cardShape)
                        .border(1.dp, cardBorder, cardShape)
                        .padding(
                            start = 14.dp,
                            end = if (data.showDismissIcon) 10.dp else 14.dp,
                            top = 11.dp,
                            bottom = 11.dp,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = leading,
                        size = 18.dp,
                        tint = cardTextColor,
                    )
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = data.message,
                            style = OpuixTheme.typography.bodyMedium.copy(
                                fontSize = 14.5.sp,
                                fontWeight = OpuixFontWeights.Medium,
                            ),
                            color = cardTextColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!data.subtitle.isNullOrBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = data.subtitle,
                                style = OpuixTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                                color = cardMutedColor,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    val action = data.actionLabel
                    if (!action.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .height(30.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(actionPillBg, RoundedCornerShape(15.dp))
                                .clickable(
                                    enabled = data.visible,
                                    role = Role.Button,
                                    onClick = {
                                        data.onAction?.invoke()
                                        state.requestDismiss(data.id)
                                    },
                                )
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = action,
                                style = OpuixTheme.typography.bodySmall.copy(
                                    fontSize = 13.sp,
                                    fontWeight = OpuixFontWeights.SemiBold,
                                ),
                                color = cardTextColor,
                                maxLines = 1,
                            )
                        }
                    }
                    if (data.showDismissIcon) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable(
                                    enabled = data.visible,
                                    role = Role.Button,
                                    onClick = { state.requestDismiss(data.id) },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = OpuixIcons.Close,
                                contentDescription = "Dismiss",
                                size = 15.dp,
                                tint = cardMutedColor,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Usage / quota / telemetry fill meter with tabular monospace value readout.
 */
@Composable
fun MeterBar(
    label: String,
    progress: Float,
    valueText: String,
    modifier: Modifier = Modifier,
    tone: StatusTone = StatusTone.Accent,
) {
    val colors = OpuixTheme.colors
    val clamped by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = OpuixMotion.springDefaultSpatial(OpuixMotion.FineVisibilityThreshold),
    )
    val fillColor = when (tone) {
        StatusTone.Success -> colors.success
        StatusTone.Warning -> colors.warning
        StatusTone.Error -> colors.error
        StatusTone.Info -> colors.info
        StatusTone.Accent -> colors.accent
        StatusTone.Neutral -> colors.textSecondary
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = OpuixTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
            Text(
                text = valueText,
                style = OpuixTheme.typography.numeric.copy(fontSize = OpuixTheme.typography.bodySmall.fontSize),
                color = colors.textPrimary,
                tabularNums = true,
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(OpuixTheme.shapes.pill)
                .background(colors.surfaceSunken),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .fillMaxHeight()
                    .clip(OpuixTheme.shapes.pill)
                    .background(fillColor),
            )
        }
    }
}

@Composable
fun LoadingSpinner(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    strokeWidth: Dp = 2.2.dp,
    color: Color = OpuixTheme.colors.accent,
) {
    val transition = rememberInfiniteTransition(label = "LoadingSpinner")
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
    val trackColor = OpuixTheme.colors.borderSubtle
    Canvas(modifier = modifier.size(size)) {
        val strokePx = strokeWidth.toPx()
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
        drawCircle(
            color = trackColor,
            style = Stroke(width = strokePx),
        )
        drawArc(
            color = color,
            startAngle = startAngle,
            sweepAngle = sweepAngle,
            useCenter = false,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
    }
}
