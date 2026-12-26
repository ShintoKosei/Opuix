package com.nl8526.opuix.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.nl8526.opuix.icons.OpuixIcons
import com.nl8526.opuix.theme.OpuixFontWeights
import com.nl8526.opuix.theme.OpuixMotion
import com.nl8526.opuix.theme.OpuixTheme
import com.nl8526.opuix.theme.OpuixTintIndication
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Base list/preference row with airy grouped proportions:
 * `60dp` single-line / `76dp` two-line min height, `22dp` crisp `textPrimary` leading icon,
 * `16dp` icon-to-text gap, `16sp` primary title, `13sp` tertiary summary, and `18x16dp` padding.
 */
@Composable
fun BasicComponent(
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    leadingIcon: ImageVector? = null,
    leadingTint: Color = OpuixTheme.colors.textPrimary,
    destructive: Boolean = false,
    enabled: Boolean = true,
    showDivider: Boolean = false,
    position: SegmentedItemPosition? = null,
    horizontalPadding: Dp = 18.dp,
    onClick: (() -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
    endActions: (@Composable RowScope.() -> Unit)? = null,
) {
    val colors = OpuixTheme.colors
    val typography = OpuixTheme.typography
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val minHeight = if (summary.isNullOrBlank()) {
        OpuixTheme.spacing.listItemMinHeight
    } else {
        OpuixTheme.spacing.listItemTwoLineHeight
    }
    val resolvedTitleColor = when {
        !enabled -> colors.textDisabled
        destructive -> colors.error
        else -> colors.textPrimary
    }
    val resolvedIconTint = when {
        !enabled -> colors.textDisabled
        destructive -> colors.error
        else -> leadingTint
    }

    val clickMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = resolvedInteraction,
            indication = LocalIndication.current,
            enabled = enabled,
            onClick = onClick,
        )
    } else {
        Modifier
    }

    val inner: @Composable () -> Unit = {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = minHeight)
                    .then(clickMod)
                    .then(
                        if (position != null) {
                            Modifier.padding(horizontal = 18.dp, vertical = 16.dp)
                        } else {
                            Modifier.padding(horizontal = horizontalPadding, vertical = 16.dp)
                        },
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        size = 22.dp,
                        tint = resolvedIconTint,
                    )
                    Spacer(Modifier.width(16.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = typography.bodyLarge.copy(fontSize = 16.sp),
                        color = resolvedTitleColor,
                    )
                    if (!summary.isNullOrBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = summary,
                            style = typography.bodySmall,
                            color = if (enabled) colors.textTertiary else colors.textDisabled,
                        )
                    }
                }
                if (endActions != null) {
                    Spacer(Modifier.width(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        content = endActions,
                    )
                }
            }
            if (showDivider && position == null) {
                val indent = if (leadingIcon != null) horizontalPadding + 36.dp else horizontalPadding
                HorizontalDivider(startIndent = indent, endIndent = horizontalPadding)
            }
        }
    }

    if (position != null) {
        val shape = OpuixTheme.shapes.forSegmentedPosition(position)
        Box(
            modifier = modifier
                .fillMaxWidth()
                .clip(shape)
                .background(colors.surface, shape),
        ) {
            inner()
        }
    } else {
        Box(modifier = modifier.fillMaxWidth()) {
            inner()
        }
    }
}

@Composable
fun SuperArrow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    rightText: String? = null,
    leadingIcon: ImageVector? = null,
    destructive: Boolean = false,
    showChevron: Boolean = false,
    position: SegmentedItemPosition? = null,
    enabled: Boolean = true,
    showDivider: Boolean = false,
    onClickWithOrigin: ((Offset) -> Unit)? = null,
) {
    val colors = OpuixTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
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

    BasicComponent(
        title = title,
        summary = summary,
        leadingIcon = leadingIcon,
        destructive = destructive,
        position = position,
        enabled = enabled,
        showDivider = showDivider,
        onClick = {
            if (onClickWithOrigin != null) {
                val tapLocal = lastPressLocal ?: Offset(boxSize.width / 2f, boxSize.height / 2f)
                onClickWithOrigin(boxOriginInRoot + tapLocal)
            } else {
                onClick()
            }
        },
        interactionSource = interactionSource,
        modifier = modifier.then(
            if (onClickWithOrigin != null) {
                Modifier.onGloballyPositioned { coords ->
                    boxOriginInRoot = coords.positionInRoot()
                    boxSize = coords.size
                }
            } else {
                Modifier
            },
        ),
        endActions = if (!rightText.isNullOrBlank() || showChevron) {
            {
                if (!rightText.isNullOrBlank()) {
                    Text(
                        text = rightText,
                        style = OpuixTheme.typography.bodySmall,
                        color = if (enabled) colors.textTertiary else colors.textDisabled,
                    )
                }
                if (showChevron) {
                    Icon(
                        imageVector = OpuixIcons.CaretRight,
                        size = 18.dp,
                        tint = if (enabled) colors.textTertiary else colors.textDisabled,
                    )
                }
            }
        } else {
            null
        },
    )
}

/**
 * Compact capsule switch (`44x24dp` borderless track, `#2A78D6` blue ON / `#CECECE` light or
 * `#383835` dark OFF, `19dp` pure white thumb that stretches smoothly to `23dp` while pressed or dragged).
 * Backed by a single [Animatable] so sliding and releasing commits seamlessly with zero replay.
 */
@Composable
fun Switch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = OpuixTheme.colors
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val sourcePressed by resolvedInteraction.collectIsPressedAsState()
    var gesturePressed by remember { mutableStateOf(false) }
    var isDragging by remember { mutableStateOf(false) }

    val fraction = remember { Animatable(if (checked) 1f else 0f) }
    val settleSpec = remember { spring<Float>(dampingRatio = 0.85f, stiffness = 700f, visibilityThreshold = 0.005f) }

    val currentChecked by rememberUpdatedState(checked)
    val currentOnCheckedChange by rememberUpdatedState(onCheckedChange)

    LaunchedEffect(checked) {
        if (!isDragging) {
            val target = if (checked) 1f else 0f
            if (abs(fraction.value - target) > 0.005f) {
                fraction.animateTo(target, settleSpec)
            }
        }
    }

    val trackWidth = 44.dp
    val trackHeight = 24.dp
    val inset = 2.5.dp
    val thumbSize = 19.dp
    val stretchedWidth = 23.dp
    val isPressed = sourcePressed || gesturePressed || isDragging
    val targetThumbWidth = if (isPressed && enabled) stretchedWidth else thumbSize

    val thumbWidth by animateDpAsState(
        targetValue = targetThumbWidth,
        animationSpec = OpuixMotion.springFastSpatial(0.1.dp),
        label = "SwitchThumbWidth",
    )
    val displayFraction = fraction.value.coerceIn(0f, 1f)

    val offTrackColor = if (!enabled) colors.switchOffTrack.copy(alpha = 0.45f) else colors.switchOffTrack
    val onTrackColor = if (!enabled) colors.interactive.copy(alpha = 0.38f) else colors.interactive
    val trackColor = lerp(offTrackColor, onTrackColor, displayFraction)
    val thumbOffset = inset + (trackWidth - inset * 2 - thumbWidth) * displayFraction
    val dragRangePx = with(density) { (trackWidth - inset * 2 - stretchedWidth).toPx() }.coerceAtLeast(1f)

    val gestureMod = if (onCheckedChange != null && enabled) {
        Modifier
            .semantics {
                role = Role.Switch
                toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
            }
            .pointerInput(enabled, dragRangePx) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val press = PressInteraction.Press(down.position)
                    resolvedInteraction.tryEmit(press)
                    gesturePressed = true
                    val startFraction = fraction.value
                    var totalDx = 0f
                    var dragging = false
                    val velocityTracker = VelocityTracker()
                    velocityTracker.addPosition(down.uptimeMillis, down.position)
                    var cancelled = false

                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                change.consume()
                                break
                            }
                            velocityTracker.addPosition(change.uptimeMillis, change.position)
                            val dx = change.positionChange().x
                            totalDx += dx
                            if (!dragging && abs(totalDx) > viewConfiguration.touchSlop * 0.6f) {
                                dragging = true
                                isDragging = true
                            }
                            if (dragging) {
                                change.consume()
                                val nextFrac = (startFraction + totalDx / dragRangePx).coerceIn(0f, 1f)
                                scope.launch { fraction.snapTo(nextFrac) }
                            }
                        }
                    } catch (_: Throwable) {
                        cancelled = true
                    } finally {
                        val callback = currentOnCheckedChange
                        val vx = velocityTracker.calculateVelocity().x
                        val targetChecked = if (cancelled) {
                            currentChecked
                        } else if (!dragging) {
                            !currentChecked
                        } else {
                            when {
                                vx > 250f -> true
                                vx < -250f -> false
                                else -> fraction.value > 0.5f
                            }
                        }
                        val targetFrac = if (targetChecked) 1f else 0f
                        isDragging = false
                        gesturePressed = false
                        scope.launch {
                            fraction.animateTo(
                                targetValue = targetFrac,
                                animationSpec = settleSpec,
                                initialVelocity = if (dragging) vx / dragRangePx else 0f,
                            )
                        }
                        if (!cancelled && callback != null && targetChecked != currentChecked) {
                            callback(targetChecked)
                        }
                        resolvedInteraction.tryEmit(
                            if (cancelled) PressInteraction.Cancel(press) else PressInteraction.Release(press),
                        )
                    }
                }
            }
    } else {
        Modifier
    }

    val switchIndication = remember(displayFraction > 0.5f, colors.isDark) {
        val tint = if (displayFraction > 0.5f || colors.isDark) {
            Color.White.copy(alpha = 0.22f)
        } else {
            Color.Black.copy(alpha = 0.10f)
        }
        OpuixTintIndication(tint)
    }

    Box(
        modifier = modifier
            .size(width = trackWidth, height = trackHeight)
            .clip(OpuixTheme.shapes.pill)
            .background(trackColor, OpuixTheme.shapes.pill)
            .indication(resolvedInteraction, switchIndication)
            .then(gestureMod),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(width = thumbWidth, height = thumbSize)
                .shadow(elevation = if (displayFraction > 0.5f) 1.dp else 1.5.dp, shape = OpuixTheme.shapes.pill)
                .clip(OpuixTheme.shapes.pill)
                .background(if (enabled) colors.white else colors.white.copy(alpha = 0.78f)),
        )
    }
}

@Composable
fun SuperSwitch(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    leadingIcon: ImageVector? = null,
    position: SegmentedItemPosition? = null,
    enabled: Boolean = true,
    showDivider: Boolean = false,
) {
    val rowInteractionSource = remember { MutableInteractionSource() }
    val switchInteractionSource = remember { MutableInteractionSource() }
    BasicComponent(
        title = title,
        summary = summary,
        leadingIcon = leadingIcon,
        position = position,
        enabled = enabled,
        showDivider = showDivider,
        onClick = { onCheckedChange(!checked) },
        interactionSource = rowInteractionSource,
        modifier = modifier,
        endActions = {
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled,
                interactionSource = switchInteractionSource,
            )
        },
    )
}

/**
 * Checkmark selection row (e.g. `Tool access`: Auto / On demand).
 * When [selected], title, summary, and trailing checkmark tint in [OpuixColors.interactiveText].
 */
@Composable
fun SuperSelectionRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    position: SegmentedItemPosition? = null,
    enabled: Boolean = true,
) {
    val colors = OpuixTheme.colors
    val typography = OpuixTheme.typography
    val interactionSource = remember { MutableInteractionSource() }
    val selectionIndication = remember(colors.interactive, colors.isDark) {
        OpuixTintIndication(colors.interactive.copy(alpha = if (colors.isDark) 0.16f else 0.10f))
    }
    val titleColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.textDisabled
            selected -> colors.interactiveText
            else -> colors.textPrimary
        },
        animationSpec = OpuixMotion.springFastEffects(),
        label = "SelectionRowTitle",
    )
    val summaryColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.textDisabled
            selected -> colors.interactiveText.copy(alpha = 0.85f)
            else -> colors.textTertiary
        },
        animationSpec = OpuixMotion.springFastEffects(),
        label = "SelectionRowSummary",
    )
    val shape = position?.let { OpuixTheme.shapes.forSegmentedPosition(it) } ?: RoundedCornerShape(0.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (position != null) {
                    Modifier.clip(shape).background(colors.surface, shape)
                } else {
                    Modifier
                },
            )
            .clickable(
                interactionSource = interactionSource,
                indication = selectionIndication,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .defaultMinSize(
                minHeight = if (summary.isNullOrBlank()) {
                    OpuixTheme.spacing.listItemMinHeight
                } else {
                    OpuixTheme.spacing.listItemTwoLineHeight
                },
            )
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = (if (selected) typography.bodyLargeEmphasized else typography.bodyLarge)
                    .copy(fontSize = 16.sp),
                color = titleColor,
            )
            if (!summary.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = summary,
                    style = typography.bodySmall,
                    color = summaryColor,
                )
            }
        }
        AnimatedVisibility(
            visible = selected,
            enter = expandHorizontally(OpuixMotion.springFastSpatial()) + fadeIn(OpuixMotion.springFastEffects()),
            exit = shrinkHorizontally(OpuixMotion.springFastSpatial()) + fadeOut(OpuixMotion.springFastEffects()),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.width(12.dp))
                AnimatedCheckmark(
                    checked = true,
                    size = 18.dp,
                    strokeWidth = 2.dp,
                    color = colors.interactiveText,
                    animateOnFirstCompose = true,
                )
            }
        }
    }
}

/**
 * `Color mode` segmented row featuring 3 mini phone-frame thumbnails
 * (`0 = Light`, `1 = Dark`, `2 = System` diagonal split) with terracotta dots and a crisp
 * `2dp` `#3A83D2` / `#2F74BF` active selection ring over sleek `48x28dp` thumbnails.
 */
@Composable
fun ColorModeSelector(
    selectedMode: Int,
    onModeSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Color mode",
    position: SegmentedItemPosition? = SegmentedItemPosition.First,
    onModeSelectedWithOrigin: ((Int, Offset) -> Unit)? = null,
) {
    val colors = OpuixTheme.colors
    val shape = position?.let { OpuixTheme.shapes.forSegmentedPosition(it) } ?: RoundedCornerShape(0.dp)
    val activeBorderColor = if (colors.isDark) Color(0xFF2F74BF) else Color(0xFF3A83D2)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (position != null) {
                    Modifier.clip(shape).background(colors.surface, shape)
                } else {
                    Modifier
                },
            )
            .defaultMinSize(minHeight = OpuixTheme.spacing.listItemTwoLineHeight)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = OpuixTheme.typography.bodyLarge.copy(fontSize = 16.sp),
            color = colors.textPrimary,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Light", "Dark", "System").forEachIndexed { idx, _ ->
                val isSelected = selectedMode == idx
                val interactionSource = remember { MutableInteractionSource() }
                val isPressed by interactionSource.collectIsPressedAsState()
                var boxOriginInRoot by remember { mutableStateOf(Offset.Zero) }
                var boxSize by remember { mutableStateOf(IntSize.Zero) }
                var lastPressLocal by remember { mutableStateOf<Offset?>(null) }
                LaunchedEffect(interactionSource) {
                    interactionSource.interactions.collect { interaction ->
                        if (interaction is PressInteraction.Press) {
                            lastPressLocal = interaction.pressPosition
                        }
                    }
                }
                val outerShape = RoundedCornerShape(8.dp)
                val ringColor by animateColorAsState(
                    targetValue = if (isSelected) activeBorderColor else colors.borderStrong.copy(alpha = 0.7f),
                    animationSpec = OpuixMotion.springFastEffects(),
                    label = "ColorModeRingColor",
                )
                val ringWidth by animateDpAsState(
                    targetValue = if (isSelected) 2.dp else 1.dp,
                    animationSpec = OpuixMotion.springFastSpatial(0.1.dp),
                    label = "ColorModeRingWidth",
                )
                val thumbScale by animateFloatAsState(
                    targetValue = if (isPressed) 0.94f else 1f,
                    animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
                    label = "ColorModeScale",
                )

                Box(
                    modifier = Modifier
                        .size(width = 48.dp, height = 28.dp)
                        .onGloballyPositioned { coords ->
                            boxOriginInRoot = coords.positionInRoot()
                            boxSize = coords.size
                        }
                        .graphicsLayer {
                            scaleX = thumbScale
                            scaleY = thumbScale
                        }
                        .clip(outerShape)
                        .border(ringWidth, ringColor, outerShape)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = LocalIndication.current,
                            role = Role.RadioButton,
                            onClick = {
                                if (onModeSelectedWithOrigin != null) {
                                    val tapLocal = lastPressLocal ?: Offset(boxSize.width / 2f, boxSize.height / 2f)
                                    onModeSelectedWithOrigin(idx, boxOriginInRoot + tapLocal)
                                } else {
                                    onModeSelected(idx)
                                }
                            },
                        ),
                ) {
                    Canvas(
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        val w = size.width
                        val h = size.height
                        val barColor: Color
                        when (idx) {
                            0 -> {
                                drawRect(Color(0xFFFFFFFF))
                                barColor = Color(0xFFD0CFC9)
                            }
                            1 -> {
                                drawRect(Color(0xFF1F1F1F))
                                barColor = Color(0xFF5A5A57)
                            }
                            else -> {
                                drawRect(Color(0xFFFFFFFF))
                                val darkTri = Path().apply {
                                    moveTo(w, 0f)
                                    lineTo(w, h)
                                    lineTo(0f, h)
                                    close()
                                }
                                drawPath(darkTri, Color(0xFF1F1F1F))
                                barColor = Color(0xFFD0CFC9)
                            }
                        }
                        // Two mini top-left horizontal UI skeleton bars
                        drawLine(
                            color = barColor,
                            start = Offset(w * 0.14f, h * 0.30f),
                            end = Offset(w * 0.50f, h * 0.30f),
                            strokeWidth = 1.8.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            color = barColor,
                            start = Offset(w * 0.14f, h * 0.54f),
                            end = Offset(w * 0.36f, h * 0.54f),
                            strokeWidth = 1.8.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                        // Signature terracotta dot in bottom-right corner
                        drawCircle(
                            color = Color(0xFFD97757),
                            radius = 2.6.dp.toPx(),
                            center = Offset(w * 0.78f, h * 0.68f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Checkbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = OpuixTheme.colors
    val shape = RoundedCornerShape(6.dp)
    val fill by animateColorAsState(
        targetValue = when {
            !checked -> colors.accent.copy(alpha = 0f)
            !enabled -> colors.accent.copy(alpha = 0.38f)
            else -> colors.accent
        },
        animationSpec = OpuixMotion.springDefaultEffects(),
    )
    val stroke by animateColorAsState(
        targetValue = when {
            checked -> colors.borderStrong.copy(alpha = 0f)
            !enabled -> colors.borderSubtle
            else -> colors.borderStrong
        },
        animationSpec = OpuixMotion.springDefaultEffects(),
    )

    val clickMod = if (onCheckedChange != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = LocalIndication.current,
            enabled = enabled,
            role = Role.Checkbox,
            onClick = { onCheckedChange(!checked) },
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .size(20.dp)
            .clip(shape)
            .background(fill, shape)
            .then(if (!checked) Modifier.border(1.5.dp, stroke, shape) else Modifier)
            .then(clickMod),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(
            visible = checked,
            enter = fadeIn(OpuixMotion.springFastEffects()),
            exit = scaleOut(OpuixMotion.springFastSpatial(), targetScale = 0.7f) +
                fadeOut(OpuixMotion.springFastEffects()),
        ) {
            AnimatedCheckmark(
                checked = true,
                size = 14.dp,
                strokeWidth = 2.dp,
                color = colors.white,
                animateOnFirstCompose = true,
            )
        }
    }
}

@Composable
fun RadioButton(
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = OpuixTheme.colors
    val ringColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.borderSubtle
            selected -> colors.accent
            else -> colors.borderStrong
        },
        animationSpec = OpuixMotion.springDefaultEffects(),
    )
    val dotSize by animateDpAsState(
        targetValue = if (selected) 10.dp else 0.dp,
        animationSpec = OpuixMotion.springFastSpatial(0.1.dp),
    )
    val clickMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = LocalIndication.current,
            enabled = enabled,
            role = Role.RadioButton,
            onClick = onClick,
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .size(20.dp)
            .clip(OpuixTheme.shapes.circle)
            .border(1.5.dp, ringColor, OpuixTheme.shapes.circle)
            .then(clickMod),
        contentAlignment = Alignment.Center,
    ) {
        if (dotSize > 0.dp) {
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .clip(OpuixTheme.shapes.circle)
                    .background(ringColor),
            )
        }
    }
}

/**
 * Circular checklist / progress ring indicator (`ChecklistRing`).
 * Supports partial progress (`0f..1f`) or completed terracotta fill with checkmark.
 */
@Composable
fun ChecklistRing(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier,
    progress: Float = if (checked) 1f else 0f,
    enabled: Boolean = true,
) {
    val colors = OpuixTheme.colors
    val animatedProgress by animateFloatAsState(
        targetValue = if (checked) 1f else progress.coerceIn(0f, 1f),
        animationSpec = OpuixMotion.springDefaultSpatial(OpuixMotion.FineVisibilityThreshold),
    )
    val fillAlpha by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = OpuixMotion.springDefaultEffects(OpuixMotion.FineVisibilityThreshold),
    )

    val clickMod = if (onCheckedChange != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = LocalIndication.current,
            enabled = enabled,
            role = Role.Checkbox,
            onClick = { onCheckedChange(!checked) },
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .size(22.dp)
            .clip(OpuixTheme.shapes.circle)
            .then(clickMod),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(20.dp)) {
            val strokePx = 1.8.dp.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            drawCircle(
                color = colors.borderStrong,
                radius = (size.minDimension - strokePx) / 2f,
                style = Stroke(width = strokePx),
            )
            if (animatedProgress > 0f) {
                drawArc(
                    color = colors.accent,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }
            if (fillAlpha > 0.01f) {
                drawCircle(
                    color = colors.accent.copy(alpha = fillAlpha),
                    radius = size.minDimension / 2f,
                )
            }
        }
        if (checked) {
            AnimatedCheckmark(
                checked = true,
                size = 13.dp,
                strokeWidth = 1.9.dp,
                color = colors.white,
                animateOnFirstCompose = true,
            )
        }
    }
}

@Composable
fun SuperCheckbox(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    leadingIcon: ImageVector? = null,
    useRingStyle: Boolean = false,
    enabled: Boolean = true,
    showDivider: Boolean = false,
) {
    BasicComponent(
        title = title,
        summary = summary,
        leadingIcon = leadingIcon,
        enabled = enabled,
        showDivider = showDivider,
        onClick = { onCheckedChange(!checked) },
        modifier = modifier,
        endActions = {
            if (useRingStyle) {
                ChecklistRing(checked = checked, onCheckedChange = null, enabled = enabled)
            } else {
                Checkbox(checked = checked, onCheckedChange = null, enabled = enabled)
            }
        },
    )
}

@Immutable
data class DropdownOption(
    val label: String,
    val subtitle: String? = null,
    val icon: ImageVector? = null,
    val destructive: Boolean = false,
    val dividerBefore: Boolean = false,
    val enabled: Boolean = true,
    val trailingIcon: ImageVector? = null,
    val sectionHeaderBefore: String? = null,
    val selected: Boolean? = null,
    val fontFamily: FontFamily? = null,
    val keepOpenOnSelect: Boolean = false,
    val isHeader: Boolean = false,
)

@Composable
fun DropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    options: List<DropdownOption>,
    selectedIndex: Int = -1,
    onOptionSelected: (Int) -> Unit,
    alignment: Alignment = Alignment.TopStart,
    offsetDp: DpOffset = DpOffset(0.dp, 6.dp),
    transformOrigin: TransformOrigin = TransformOrigin(0f, 0f),
    minWidth: Dp = 124.dp,
    maxWidth: Dp = 260.dp,
    maxHeight: Dp = 520.dp,
    cornerRadius: Dp = 18.dp,
    anchorBelowEnd: Boolean = false,
    onOptionSelectedWithOrigin: ((Int, Offset) -> Unit)? = null,
) {
    val transitionState = remember { MutableTransitionState(false) }
    transitionState.targetState = expanded

    if (expanded || transitionState.currentState || !transitionState.isIdle) {
        val colors = OpuixTheme.colors
        val spacing = OpuixTheme.spacing
        val density = LocalDensity.current
        val popupOffset = with(density) { IntOffset(offsetDp.x.roundToPx(), offsetDp.y.roundToPx()) }
        val popoverShape = RoundedCornerShape(cornerRadius)
        val itemShape = RoundedCornerShape(14.dp)
        val menuBg = if (colors.isDark) Color(0xFF303030) else Color(0xFFFFFFFF)
        val menuBorder = if (colors.isDark) Color(0xFF404040) else Color(0xFFEAEAEA)
        val dividerColor = if (colors.isDark) Color(0xFF424242) else Color(0xFFEAEAEA)
        val sectionHeaderColor = if (colors.isDark) Color(0xFF9EA09D) else Color(0xFF757774)
        val scrollbarThumbColor = if (colors.isDark) Color(0xFF5C5C60) else Color(0xFFB8BABA)
        val selectedBg = if (colors.isDark) Color(0xFF2D3A43) else Color(0xFFE8F3FC)
        val selectedTint = if (colors.isDark) Color(0xFF78AFE5) else Color(0xFF1D5296)
        val unselectedIconTint = if (colors.isDark) Color(0xFFF5F5F5) else Color(0xFF141413)
        val unselectedLabelColor = if (colors.isDark) Color(0xFFF5F5F5) else Color(0xFF141413)
        val disabledLabelColor = if (colors.isDark) colors.textSecondary else Color(0xFF6A6A6A)
        val selectedIndication = remember(selectedTint) {
            OpuixTintIndication(selectedTint.copy(alpha = 0.14f))
        }
        val scrollState = rememberScrollState()
        val edgeMarginPx = with(density) { 12.dp.roundToPx() }
        val belowEndPositionProvider = remember(popupOffset, edgeMarginPx) {
            object : PopupPositionProvider {
                override fun calculatePosition(
                    anchorBounds: IntRect,
                    windowSize: IntSize,
                    layoutDirection: LayoutDirection,
                    popupContentSize: IntSize,
                ): IntOffset {
                    val maxX = (windowSize.width - popupContentSize.width - edgeMarginPx).coerceAtLeast(edgeMarginPx)
                    val x = (anchorBounds.right - popupContentSize.width + popupOffset.x)
                        .coerceIn(edgeMarginPx, maxX)
                    val belowY = anchorBounds.bottom + popupOffset.y
                    val y = if (belowY + popupContentSize.height <= windowSize.height - edgeMarginPx) {
                        belowY
                    } else {
                        (anchorBounds.top - popupContentSize.height - popupOffset.y).coerceAtLeast(edgeMarginPx)
                    }
                    return IntOffset(x, y)
                }
            }
        }

        val popupProperties = PopupProperties(
            focusable = true,
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
        )
        val popupBody: @Composable () -> Unit = {
            AnimatedVisibility(
                visibleState = transitionState,
                enter = fadeIn(tween(160, easing = OpuixMotion.EaseOut)) +
                    scaleIn(
                        animationSpec = tween(160, easing = OpuixMotion.EaseOut),
                        initialScale = 0.85f,
                        transformOrigin = transformOrigin,
                    ),
                exit = fadeOut(tween(150, easing = OpuixMotion.EaseExit)) +
                    scaleOut(
                        animationSpec = tween(150, easing = OpuixMotion.EaseExit),
                        targetScale = 0.85f,
                        transformOrigin = transformOrigin,
                    ),
            ) {
                Box(
                    modifier = Modifier
                        .width(IntrinsicSize.Max)
                        .widthIn(min = minWidth, max = maxWidth)
                        .heightIn(max = maxHeight)
                        .shadow(
                            elevation = if (colors.isDark) 8.dp else 10.dp,
                            shape = popoverShape,
                            ambientColor = colors.shadow,
                            spotColor = colors.shadow,
                        )
                        .clip(popoverShape)
                        .background(menuBg, popoverShape)
                        .border(1.dp, menuBorder, popoverShape)
                        .drawWithContent {
                            drawContent()
                            val maxScroll = scrollState.maxValue
                            if (maxScroll > 0) {
                                val viewportH = size.height
                                val totalH = viewportH + maxScroll
                                val vInset = 12.dp.toPx()
                                val trackH = (viewportH - vInset * 2f).coerceAtLeast(0f)
                                if (trackH > 0f && totalH > 0f) {
                                    val thumbW = 2.5.dp.toPx()
                                    val minThumbH = 24.dp.toPx().coerceAtMost(trackH)
                                    val thumbH = (trackH * (viewportH / totalH))
                                        .coerceIn(minThumbH, trackH)
                                    val fraction = (scrollState.value.toFloat() / maxScroll.toFloat())
                                        .coerceIn(0f, 1f)
                                    val thumbTop = vInset + (trackH - thumbH) * fraction
                                    val thumbLeft = size.width - 3.dp.toPx() - thumbW
                                    val corner = thumbW / 2f
                                    drawRoundRect(
                                        color = scrollbarThumbColor,
                                        topLeft = Offset(thumbLeft, thumbTop),
                                        size = Size(thumbW, thumbH),
                                        cornerRadius = CornerRadius(corner, corner),
                                    )
                                }
                            }
                        },
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .opuixScrollEdgeFade(
                                scrollState = scrollState,
                                topFadeHeight = 22.dp,
                                bottomFadeHeight = 26.dp,
                            )
                            .verticalScroll(scrollState)
                            .padding(vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(spacing.popoverItemGap),
                    ) {
                        options.forEachIndexed { index, option ->
                            if (option.dividerBefore) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    thickness = 1.dp,
                                    startIndent = 16.dp,
                                    endIndent = 16.dp,
                                    color = dividerColor,
                                )
                            }
                            if (!option.sectionHeaderBefore.isNullOrBlank()) {
                                Text(
                                    text = option.sectionHeaderBefore,
                                    style = OpuixTheme.typography.label.copy(
                                        fontSize = 12.sp,
                                        fontWeight = OpuixFontWeights.Medium,
                                    ),
                                    color = sectionHeaderColor,
                                    modifier = Modifier.padding(
                                        start = 17.dp,
                                        end = 17.dp,
                                        top = 6.dp,
                                        bottom = 4.dp,
                                    ),
                                )
                            }
                            val isSelected = !option.isHeader && (option.selected ?: (index == selectedIndex))
                            val itemInteraction = remember { MutableInteractionSource() }
                            var itemOriginInRoot by remember { mutableStateOf(Offset.Zero) }
                            var itemSize by remember { mutableStateOf(IntSize.Zero) }
                            var itemLastPressLocal by remember { mutableStateOf<Offset?>(null) }
                            if (onOptionSelectedWithOrigin != null && option.enabled && !option.isHeader) {
                                LaunchedEffect(itemInteraction) {
                                    itemInteraction.interactions.collect { interaction ->
                                        if (interaction is PressInteraction.Press) {
                                            itemLastPressLocal = interaction.pressPosition
                                        }
                                    }
                                }
                            }
                            val itemIndication = if (isSelected) selectedIndication else LocalIndication.current
                            val labelColor = when {
                                option.isHeader -> sectionHeaderColor
                                !option.enabled -> disabledLabelColor
                                option.destructive -> colors.error
                                isSelected -> selectedTint
                                else -> unselectedLabelColor
                            }
                            val iconColor = when {
                                !option.enabled -> disabledLabelColor
                                option.destructive -> colors.error
                                isSelected -> selectedTint
                                else -> unselectedIconTint
                            }
                            val baseLabelStyle = OpuixTheme.typography.bodyLarge.copy(
                                fontSize = when {
                                    option.isHeader -> 12.5.sp
                                    option.enabled -> 16.sp
                                    else -> 14.sp
                                },
                                fontWeight = when {
                                    option.isHeader -> OpuixFontWeights.Medium
                                    isSelected && option.enabled -> OpuixFontWeights.Medium
                                    else -> OpuixFontWeights.Regular
                                },
                            )
                            val resolvedLabelStyle = if (option.fontFamily != null) {
                                baseLabelStyle.copy(fontFamily = option.fontFamily)
                            } else {
                                baseLabelStyle
                            }
                            val isRowInteractive = option.enabled && !option.isHeader
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 5.dp)
                                    .defaultMinSize(minHeight = if (option.isHeader) 36.dp else 46.dp)
                                    .then(
                                        if (onOptionSelectedWithOrigin != null && isRowInteractive) {
                                            Modifier.onGloballyPositioned { coords ->
                                                itemOriginInRoot = coords.positionInRoot()
                                                itemSize = coords.size
                                            }
                                        } else {
                                            Modifier
                                        },
                                    )
                                    .clip(itemShape)
                                    .background(if (isSelected) selectedBg else Color.Transparent, itemShape)
                                    .then(
                                        if (isRowInteractive) {
                                            Modifier
                                                .hoverable(
                                                    interactionSource = itemInteraction,
                                                    enabled = true,
                                                )
                                                .clickable(
                                                    interactionSource = itemInteraction,
                                                    indication = itemIndication,
                                                    enabled = true,
                                                    role = Role.Button,
                                                    onClick = {
                                                        if (onOptionSelectedWithOrigin != null) {
                                                            val tapLocal = itemLastPressLocal
                                                                ?: Offset(itemSize.width / 2f, itemSize.height / 2f)
                                                            onOptionSelectedWithOrigin(index, itemOriginInRoot + tapLocal)
                                                        } else {
                                                            onOptionSelected(index)
                                                        }
                                                        if (!option.keepOpenOnSelect) {
                                                            onDismissRequest()
                                                        }
                                                    },
                                                )
                                        } else {
                                            Modifier
                                        },
                                    ),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (option.icon != null) {
                                        Icon(
                                            imageVector = option.icon,
                                            size = 20.dp,
                                            tint = iconColor,
                                        )
                                        Spacer(Modifier.width(14.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = option.label,
                                            style = resolvedLabelStyle,
                                            color = labelColor,
                                        )
                                        if (!option.subtitle.isNullOrBlank()) {
                                            Text(
                                                text = option.subtitle,
                                                style = OpuixTheme.typography.caption,
                                                color = when {
                                                    !option.enabled -> disabledLabelColor
                                                    isSelected -> selectedTint.copy(alpha = 0.8f)
                                                    else -> colors.textTertiary
                                                },
                                            )
                                        }
                                    }
                                    if (isSelected) {
                                        Spacer(Modifier.width(10.dp))
                                        AnimatedCheckmark(
                                            checked = true,
                                            size = 16.dp,
                                            strokeWidth = 1.75.dp,
                                            color = if (option.enabled) selectedTint else disabledLabelColor,
                                            animateOnFirstCompose = false,
                                        )
                                    } else if (option.trailingIcon != null) {
                                        Spacer(Modifier.width(10.dp))
                                        Icon(
                                            imageVector = option.trailingIcon,
                                            size = 16.dp,
                                            tint = iconColor,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (anchorBelowEnd) {
            Popup(
                popupPositionProvider = belowEndPositionProvider,
                onDismissRequest = onDismissRequest,
                properties = popupProperties,
                content = popupBody,
            )
        } else {
            Popup(
                alignment = alignment,
                offset = popupOffset,
                onDismissRequest = onDismissRequest,
                properties = popupProperties,
                content = popupBody,
            )
        }
    }
}

@Composable
fun SuperDropdown(
    title: String,
    options: List<DropdownOption>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    leadingIcon: ImageVector? = null,
    position: SegmentedItemPosition? = null,
    showValueRight: Boolean = false,
    enabled: Boolean = true,
    showDivider: Boolean = false,
) {
    var expanded by remember { mutableStateOf(false) }
    val colors = OpuixTheme.colors
    val currentLabel = options.getOrNull(selectedIndex)?.label ?: ""

    Column(modifier = modifier.fillMaxWidth()) {
        BasicComponent(
            title = title,
            summary = if (showValueRight) summary else (summary ?: currentLabel),
            leadingIcon = leadingIcon,
            position = position,
            enabled = enabled,
            showDivider = showDivider,
            onClick = { expanded = true },
            endActions = if (showValueRight) {
                {
                    if (currentLabel.isNotEmpty()) {
                        Text(
                            text = currentLabel,
                            style = OpuixTheme.typography.bodySmall,
                            color = if (enabled) colors.textSecondary else colors.textDisabled,
                        )
                    }
                    Icon(
                        imageVector = OpuixIcons.CaretDown,
                        size = 16.dp,
                        tint = if (enabled) colors.textTertiary else colors.textDisabled,
                    )
                }
            } else {
                null
            },
        )
        Box {
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                options = options,
                selectedIndex = selectedIndex,
                onOptionSelected = onSelectedIndexChange,
                alignment = Alignment.TopStart,
                offsetDp = DpOffset(12.dp, (-4).dp),
                transformOrigin = TransformOrigin(0f, 0f),
            )
        }
    }
}
