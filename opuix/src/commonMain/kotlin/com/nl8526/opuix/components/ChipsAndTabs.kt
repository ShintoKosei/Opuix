package com.nl8526.opuix.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nl8526.opuix.theme.OpuixFontWeights
import com.nl8526.opuix.theme.OpuixMotion
import com.nl8526.opuix.theme.OpuixTheme
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

enum class StatusTone {
    Success,
    Warning,
    Error,
    Info,
    Accent,
    Neutral,
}

@Composable
fun StatusDot(
    tone: StatusTone,
    modifier: Modifier = Modifier,
    size: Dp = 8.dp,
) {
    val colors = OpuixTheme.colors
    val dotColor = when (tone) {
        StatusTone.Success -> colors.success
        StatusTone.Warning -> colors.warning
        StatusTone.Error -> colors.error
        StatusTone.Info -> colors.info
        StatusTone.Accent -> colors.accent
        StatusTone.Neutral -> colors.textTertiary
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(OpuixTheme.shapes.circle)
            .background(dotColor),
    )
}

/**
 * 1000dp pill chip (32dp height, 12dp horizontal padding, 13sp Medium).
 * Default: `surfaceAlt` + 1dp `border` + `textSecondary`.
 * Selected: `accentContainer` + 1dp `accent` + `accent`.
 */
@Composable
fun Chip(
    label: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    leadingIcon: ImageVector? = null,
    statusDot: StatusTone? = null,
    enabled: Boolean = true,
    showCheckmarkWhenSelected: Boolean = false,
) {
    val colors = OpuixTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val interactive = onClick != null && enabled

    val bg by animateColorAsState(
        targetValue = when {
            selected && isPressed && interactive -> colors.accentContainer.copy(alpha = 0.86f)
            selected -> colors.accentContainer
            isPressed && interactive -> colors.surfaceSunken
            else -> colors.surfaceAlt
        },
        animationSpec = OpuixMotion.springFastEffects(),
        label = "ChipBg",
    )
    val border by animateColorAsState(
        targetValue = when {
            !enabled -> colors.borderSubtle
            selected -> colors.accent
            isPressed && interactive -> colors.borderStrong
            else -> colors.border
        },
        animationSpec = OpuixMotion.springFastEffects(),
        label = "ChipBorder",
    )
    val fg by animateColorAsState(
        targetValue = when {
            !enabled -> colors.textDisabled
            selected -> if (colors.isDark) colors.accentSoft else colors.accent
            else -> colors.textSecondary
        },
        animationSpec = OpuixMotion.springFastEffects(),
        label = "ChipFg",
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed && interactive) 0.96f else 1f,
        animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
        label = "ChipScale",
    )

    Surface(
        modifier = modifier
            .height(OpuixTheme.spacing.chipHeight)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = OpuixTheme.shapes.pill,
        color = bg,
        contentColor = fg,
        borderWidth = 1.dp,
        borderColor = border,
        onClick = onClick,
        enabled = enabled,
        role = if (onClick != null) Role.Button else null,
        interactionSource = interactionSource,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (statusDot != null) {
                StatusDot(tone = statusDot)
                Spacer(Modifier.width(6.dp))
            } else if (leadingIcon != null) {
                Icon(imageVector = leadingIcon, size = 15.dp, tint = fg)
                Spacer(Modifier.width(6.dp))
            } else if (showCheckmarkWhenSelected) {
                AnimatedVisibility(
                    visible = selected,
                    enter = expandHorizontally(OpuixMotion.springFastSpatial()) + fadeIn(OpuixMotion.springFastEffects()),
                    exit = shrinkHorizontally(OpuixMotion.springFastSpatial()) + fadeOut(OpuixMotion.springFastEffects()),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AnimatedCheckmark(
                            checked = true,
                            size = 14.dp,
                            strokeWidth = 1.8.dp,
                            color = fg,
                            animateOnFirstCompose = true,
                        )
                        Spacer(Modifier.width(5.dp))
                    }
                }
            }
            Text(
                text = label,
                style = OpuixTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = fg,
                maxLines = 1,
            )
        }
    }
}

/**
 * Compact 12dp rounded badge / widget tag (10–11sp, weight 550).
 */
@Composable
fun Tag(
    label: String,
    modifier: Modifier = Modifier,
    tone: StatusTone = StatusTone.Neutral,
    leadingDot: Boolean = false,
) {
    val colors = OpuixTheme.colors
    val (bg, fg) = when (tone) {
        StatusTone.Success -> colors.successContainer to colors.success
        StatusTone.Warning -> colors.warningContainer to colors.warning
        StatusTone.Error -> colors.errorContainer to colors.errorText
        StatusTone.Info -> colors.linkBg to colors.link
        StatusTone.Accent -> colors.accentContainer to (if (colors.isDark) colors.accentSoft else colors.accent)
        StatusTone.Neutral -> colors.surfaceSunken to colors.textSecondary
    }

    Row(
        modifier = modifier
            .clip(OpuixTheme.shapes.xs)
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (leadingDot) {
            StatusDot(tone = tone, size = 6.dp)
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = label,
            style = OpuixTheme.typography.label.copy(fontWeight = OpuixFontWeights.Emphasized),
            color = fg,
            maxLines = 1,
        )
    }
}

/**
 * Warm sunken-track capsule segmented control with a single sliding pill indicator
 * driven by `OpuixMotion.springDefaultSpatial`, instant zero-lag tap, and smooth
 * horizontal drag-and-release scrubbing across segments.
 */
@Composable
fun SegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (options.isEmpty()) return
    val colors = OpuixTheme.colors
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val count = options.size
    val safeIndex = selectedIndex.coerceIn(0, options.lastIndex)
    val trackPadding = 3.dp
    val itemGap = 3.dp

    val currentOnSelect by rememberUpdatedState(onSelect)
    val currentSafeIndex by rememberUpdatedState(safeIndex)
    var isDragging by remember { mutableStateOf(false) }
    var pressedIndex by remember { mutableIntStateOf(-1) }
    val pillPos = remember { Animatable(safeIndex.toFloat()) }
    val settleSpec = remember { spring<Float>(dampingRatio = 0.85f, stiffness = 700f, visibilityThreshold = 0.005f) }

    LaunchedEffect(safeIndex) {
        if (!isDragging && abs(pillPos.value - safeIndex.toFloat()) > 0.005f) {
            pillPos.animateTo(safeIndex.toFloat(), settleSpec)
        }
    }
    val displayPos = pillPos.value

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(OpuixTheme.shapes.pill)
            .background(colors.surfaceSunken)
            .padding(trackPadding),
    ) {
        val slotWidth = ((maxWidth - itemGap * (count - 1)) / count).coerceAtLeast(0.dp)
        val slotWidthPx = with(density) { slotWidth.toPx() }.coerceAtLeast(1f)
        val itemGapPx = with(density) { itemGap.toPx() }
        val stepPx = (slotWidthPx + itemGapPx).coerceAtLeast(1f)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .pointerInput(count, slotWidthPx, itemGapPx) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val startIdx = (down.position.x / stepPx).toInt().coerceIn(0, count - 1)
                        pressedIndex = startIdx
                        var dragging = false
                        var totalDx = 0f
                        val velocityTracker = VelocityTracker()
                        velocityTracker.addPosition(down.uptimeMillis, down.position)
                        var lastX = down.position.x
                        var cancelled = false

                        try {
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) break
                                velocityTracker.addPosition(change.uptimeMillis, change.position)
                                totalDx += change.positionChange().x
                                lastX = change.position.x
                                if (!dragging && abs(totalDx) > viewConfiguration.touchSlop * 0.6f) {
                                    dragging = true
                                    isDragging = true
                                }
                                if (dragging) {
                                    change.consume()
                                    val nextPos = ((lastX - slotWidthPx / 2f) / stepPx)
                                        .coerceIn(0f, (count - 1).toFloat())
                                    scope.launch { pillPos.snapTo(nextPos) }
                                    pressedIndex = nextPos.roundToInt().coerceIn(0, count - 1)
                                }
                            }
                        } catch (_: Throwable) {
                            cancelled = true
                        } finally {
                            val vx = velocityTracker.calculateVelocity().x
                            val targetIdx = if (cancelled) {
                                currentSafeIndex
                            } else if (!dragging) {
                                startIdx
                            } else {
                                val bias = (vx / 2400f).coerceIn(-0.45f, 0.45f)
                                (pillPos.value + bias).roundToInt().coerceIn(0, count - 1)
                            }
                            isDragging = false
                            pressedIndex = -1
                            scope.launch {
                                pillPos.animateTo(
                                    targetValue = targetIdx.toFloat(),
                                    animationSpec = settleSpec,
                                    initialVelocity = if (dragging) vx / stepPx else 0f,
                                )
                            }
                            if (!cancelled && targetIdx != currentSafeIndex) {
                                currentOnSelect(targetIdx)
                            }
                        }
                    }
                },
        ) {
            // Single GPU-translated sliding pill indicator
            Box(
                modifier = Modifier
                    .width(slotWidth)
                    .fillMaxHeight()
                    .graphicsLayer {
                        translationX = displayPos * stepPx
                    }
                    .shadow(
                        elevation = if (colors.isDark) 0.dp else 2.dp,
                        shape = OpuixTheme.shapes.pill,
                        ambientColor = colors.shadow,
                        spotColor = colors.shadow,
                    )
                    .clip(OpuixTheme.shapes.pill)
                    .background(colors.surface, OpuixTheme.shapes.pill)
                    .border(1.dp, colors.border, OpuixTheme.shapes.pill),
            )

            Row(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                horizontalArrangement = Arrangement.spacedBy(itemGap),
            ) {
                options.forEachIndexed { index, title ->
                    val isActive = if (isDragging) index == displayPos.roundToInt().coerceIn(0, count - 1) else index == safeIndex
                    val isPressed = index == pressedIndex
                    val textColor by animateColorAsState(
                        targetValue = if (isActive) colors.textPrimary else colors.textTertiary,
                        animationSpec = OpuixMotion.springFastEffects(),
                        label = "SegmentedTabColor",
                    )
                    val pressScale by animateFloatAsState(
                        targetValue = if (isPressed && !isActive) 0.96f else 1f,
                        animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
                        label = "SegmentedTabScale",
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .semantics {
                                role = Role.Tab
                                selected = index == safeIndex
                            }
                            .graphicsLayer {
                                scaleX = pressScale
                                scaleY = pressScale
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = title,
                            style = OpuixTheme.typography.bodySmall.copy(
                                fontWeight = if (isActive) OpuixFontWeights.Emphasized else FontWeight.Normal,
                            ),
                            color = textColor,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Semantic alias for [SegmentedControl] styled as a pill tab row for view switching.
 */
@Composable
fun SegmentedTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) = SegmentedControl(
    options = tabs,
    selectedIndex = selectedIndex,
    onSelect = onTabSelected,
    modifier = modifier,
)
