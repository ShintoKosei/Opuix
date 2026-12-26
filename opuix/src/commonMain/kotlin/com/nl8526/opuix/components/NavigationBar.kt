package com.nl8526.opuix.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sign

@Immutable
data class NavigationBarItem(
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
    val showDot: Boolean = false,
)

@Immutable
data class NavTabQuickAction(
    val label: String,
    val icon: ImageVector? = null,
    val showUnreadDot: Boolean = false,
    val dividerBefore: Boolean = false,
    val onClick: () -> Unit,
)

@Immutable
data class NavigationBarScrubState(
    val isActive: Boolean = false,
    val startedOnSelectedTab: Boolean = false,
    val hasDraggedOffOrigin: Boolean = false,
    val originIndex: Int = 0,
    val scrubPosition: Float = 0f,
    val hoveredIndex: Int = 0,
)

enum class NavigationBarStyle {
    /**
     * Sheet-integrated bottom bar: fixed `290dp` safe width (`72.5dp` cell), `12dp` top breathing
     * space above icons, `60x44dp` flat pill, zero-latency tap micro-glide + two-layer elastic
     * drag/long-press scrub across tabs.
     */
    Minimal,

    /**
     * Floating capsule pill bar with vertical fade scrim (`0 -> 0.65 -> 0.93 -> 1.0`), soft shadow,
     * `44dp` inner pill, and zero-latency tap / drag / long-press scrub.
     */
    FloatingPill,

    /**
     * Docked bottom strip with a `1dp` top hairline divider, fixed-height sliding pill,
     * and zero-latency tap / drag / long-press scrub.
     */
    Docked,
}

@Composable
fun NavigationBar(
    items: List<NavigationBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    style: NavigationBarStyle = NavigationBarStyle.Minimal,
    showLabels: Boolean = (style == NavigationBarStyle.Docked),
    onScrubStateChanged: ((isActive: Boolean, isHoldPreview: Boolean, hoveredIndex: Int?) -> Unit)? = null,
    onScrubProgressChanged: ((NavigationBarScrubState) -> Unit)? = null,
    tabLongPressActions: ((tabIndex: Int) -> List<NavTabQuickAction>)? = null,
) {
    when (style) {
        NavigationBarStyle.Minimal -> MinimalNavigationBar(
            items = items,
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            modifier = modifier,
            showLabels = showLabels,
            onScrubStateChanged = onScrubStateChanged,
            onScrubProgressChanged = onScrubProgressChanged,
            tabLongPressActions = tabLongPressActions,
        )
        NavigationBarStyle.FloatingPill -> FloatingPillNavigationBar(
            items = items,
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            modifier = modifier,
            showLabels = showLabels,
            onScrubStateChanged = onScrubStateChanged,
            onScrubProgressChanged = onScrubProgressChanged,
            tabLongPressActions = tabLongPressActions,
        )
        NavigationBarStyle.Docked -> DockedNavigationBar(
            items = items,
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            modifier = modifier,
            showLabels = showLabels,
            onScrubStateChanged = onScrubStateChanged,
            onScrubProgressChanged = onScrubProgressChanged,
            tabLongPressActions = tabLongPressActions,
        )
    }
}

/**
 * Adaptive vertical navigation rail (`80.dp` content width + left display cutout inset) for
 * landscape phones, foldables, tablets, and desktop shells.
 *
 * Adapts smoothly to compact landscape heights (`maxHeight < 420.dp`) by hiding the secondary
 * search action, tightening spacing, and allowing the destination group to scroll independently
 * while keeping top primary action and bottom settings pinned with zero overlap.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OpuixNavigationRail(
    items: List<NavigationBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onPrimaryActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    primaryActionIcon: ImageVector = OpuixIcons.Add,
    primaryActionDescription: String? = "New",
    showSearchAction: Boolean = true,
    searchActive: Boolean = false,
    onSearchClick: (() -> Unit)? = null,
    searchDescription: String? = "Search",
    onSettingsClick: (() -> Unit)? = null,
    settingsDescription: String? = "Settings",
    settingsContent: (@Composable () -> Unit)? = null,
    tabLongPressActions: ((tabIndex: Int) -> List<NavTabQuickAction>)? = null,
) {
    val colors = OpuixTheme.colors
    val haptic = LocalHapticFeedback.current
    val currentOnSelect by rememberUpdatedState(onSelect)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxHeight()
            .background(colors.bg)
            .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Start))
            .statusBarsPadding()
            .navigationBarsPadding()
            .width(80.dp),
    ) {
        val compact = maxHeight < 420.dp

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top action cluster
            Column(
                modifier = Modifier.padding(top = if (compact) 4.dp else 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                RailCircleActionButton(
                    onClick = onPrimaryActionClick,
                    contentDescription = primaryActionDescription,
                ) {
                    Icon(
                        imageVector = primaryActionIcon,
                        contentDescription = primaryActionDescription,
                        size = 22.dp,
                        tint = colors.textPrimary,
                    )
                }

                if (showSearchAction && !compact && onSearchClick != null) {
                    RailCircleActionButton(
                        onClick = onSearchClick,
                        contentDescription = searchDescription,
                        active = searchActive,
                    ) {
                        Icon(
                            imageVector = OpuixIcons.Search,
                            contentDescription = searchDescription,
                            size = 21.dp,
                            tint = colors.textPrimary,
                        )
                    }
                }
            }

            // Middle scrollable destination stack
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = if (compact) Alignment.Center else Alignment.TopCenter,
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = if (compact) 2.dp else 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 8.dp),
                ) {
                    items.forEachIndexed { index, item ->
                        val isSelected = index == selectedIndex
                        var menuExpanded by remember { mutableStateOf(false) }
                        var cachedQuickActions by remember {
                            mutableStateOf<List<NavTabQuickAction>>(emptyList())
                        }
                        val interactionSource = remember { MutableInteractionSource() }
                        val isPressed by interactionSource.collectIsPressedAsState()
                        val pressScale by animateFloatAsState(
                            targetValue = if (isPressed) OpuixMotion.PressScaleIcon else 1f,
                            animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
                            label = "railTabScale",
                        )
                        val pillBg by animateColorAsState(
                            targetValue = if (isSelected) colors.surfacePill else Color.Transparent,
                            animationSpec = OpuixMotion.springFastEffects(),
                            label = "railTabBg",
                        )
                        val iconTint by animateColorAsState(
                            targetValue = if (isSelected) colors.textPrimary else colors.textSecondary,
                            animationSpec = OpuixMotion.springFastEffects(),
                            label = "railTabTint",
                        )
                        val tabShape = RoundedCornerShape(14.dp)

                        Box(contentAlignment = Alignment.Center) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .graphicsLayer {
                                        scaleX = pressScale
                                        scaleY = pressScale
                                    }
                                    .clip(tabShape)
                                    .background(pillBg, tabShape)
                                    .combinedClickable(
                                        interactionSource = interactionSource,
                                        indication = LocalIndication.current,
                                        role = Role.Tab,
                                        onClick = { currentOnSelect(index) },
                                        onLongClick = if (tabLongPressActions != null) {
                                            {
                                                val actions = tabLongPressActions(index)
                                                if (actions.isNotEmpty()) {
                                                    cachedQuickActions = actions
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    menuExpanded = true
                                                }
                                            }
                                        } else {
                                            null
                                        },
                                    )
                                    .semantics {
                                        selected = isSelected
                                        contentDescription = item.label
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                TabAnimatedIcon(
                                    item = item,
                                    isSelected = isSelected,
                                    tint = iconTint,
                                    contentDescription = item.label,
                                )
                                if (item.showDot) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(top = 7.dp, end = 7.dp),
                                    ) {
                                        TabDotBadge(visible = true)
                                    }
                                }
                            }

                            if (tabLongPressActions != null) {
                                DropdownMenu(
                                    expanded = menuExpanded && cachedQuickActions.isNotEmpty(),
                                    onDismissRequest = { menuExpanded = false },
                                    options = cachedQuickActions.map { action ->
                                        DropdownOption(
                                            label = action.label,
                                            icon = action.icon,
                                            dividerBefore = action.dividerBefore,
                                        )
                                    },
                                    onOptionSelected = { actionIdx ->
                                        menuExpanded = false
                                        cachedQuickActions.getOrNull(actionIdx)?.onClick?.invoke()
                                    },
                                    alignment = Alignment.TopStart,
                                    offsetDp = DpOffset(52.dp, 0.dp),
                                    transformOrigin = TransformOrigin(0f, 0f),
                                )
                            }
                        }
                    }
                }
            }

            // Bottom pinned Settings button
            if (onSettingsClick != null) {
                Box(modifier = Modifier.padding(bottom = if (compact) 4.dp else 12.dp)) {
                    RailCircleActionButton(
                        onClick = onSettingsClick,
                        contentDescription = settingsDescription,
                    ) {
                        if (settingsContent != null) {
                            settingsContent()
                        } else {
                            Icon(
                                imageVector = OpuixIcons.SettingsGear,
                                contentDescription = settingsDescription,
                                size = 21.dp,
                                tint = colors.textPrimary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RailCircleActionButton(
    onClick: () -> Unit,
    contentDescription: String?,
    active: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = OpuixTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) OpuixMotion.PressScaleIcon else 1f,
        animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
        label = "railActionScale",
    )
    val pressedBg = if (colors.isDark) Color(0xFF2E2E2C) else Color(0xFFD8D8D6)
    val activeBg = if (colors.isDark) Color(0xFF595959) else Color(0xFFCECECE)
    val circleBg by animateColorAsState(
        targetValue = when {
            active -> activeBg
            isPressed -> pressedBg
            else -> colors.surfaceTopButton
        },
        animationSpec = OpuixMotion.springFastEffects(),
        label = "railActionBg",
    )
    val corner by animateDpAsState(
        targetValue = if (active || isPressed) 12.dp else 22.dp,
        animationSpec = OpuixMotion.springFastSpatial(0.1.dp),
        label = "railActionCorner",
    )
    val buttonShape = RoundedCornerShape(corner)

    Box(
        modifier = modifier
            .size(44.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(buttonShape)
            .background(circleBg, buttonShape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics {
                if (!contentDescription.isNullOrBlank()) {
                    this.contentDescription = contentDescription
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun MinimalNavigationBar(
    items: List<NavigationBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    showLabels: Boolean = false,
    onScrubStateChanged: ((isActive: Boolean, isHoldPreview: Boolean, hoveredIndex: Int?) -> Unit)? = null,
    onScrubProgressChanged: ((NavigationBarScrubState) -> Unit)? = null,
    tabLongPressActions: ((tabIndex: Int) -> List<NavTabQuickAction>)? = null,
) {
    if (items.isEmpty()) return
    val colors = OpuixTheme.colors
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val safeIndex = selectedIndex.coerceIn(0, items.lastIndex)
    val currentSafeIndex by rememberUpdatedState(safeIndex)
    val currentOnSelect by rememberUpdatedState(onSelect)
    val currentOnScrubStateChanged by rememberUpdatedState(onScrubStateChanged)
    val currentOnScrubProgressChanged by rememberUpdatedState(onScrubProgressChanged)
    val currentTabLongPressActions by rememberUpdatedState(tabLongPressActions)

    var pressedIndex by remember { mutableIntStateOf(-1) }
    var isScrubbing by remember { mutableStateOf(false) }
    var isHoldPreview by remember { mutableStateOf(false) }
    var scrubOriginIndex by remember { mutableIntStateOf(safeIndex) }
    var scrubStartedOnSelected by remember { mutableStateOf(false) }
    var hasDraggedOffOrigin by remember { mutableStateOf(false) }
    var scrubHoverIndex by remember { mutableIntStateOf(-1) }
    var lastHapticHoverIndex by remember { mutableIntStateOf(-1) }
    var barLeftInWindowPx by remember { mutableFloatStateOf(0f) }
    var longPressMenuTab by remember { mutableIntStateOf(-1) }
    var longPressDragActive by remember { mutableStateOf(false) }
    var longPressHoveredActionIdx by remember { mutableIntStateOf(-1) }
    val longPressGeometry = remember { NavTabLongPressGeometry() }
    val activeLongPressActions = if (longPressMenuTab in items.indices) {
        currentTabLongPressActions?.invoke(longPressMenuTab).orEmpty()
    } else {
        emptyList()
    }

    DisposableEffect(Unit) {
        onDispose {
            longPressMenuTab = -1
            longPressDragActive = false
            longPressHoveredActionIdx = -1
            currentOnScrubStateChanged?.invoke(false, false, null)
            currentOnScrubProgressChanged?.invoke(
                NavigationBarScrubState(
                    isActive = false,
                    startedOnSelectedTab = false,
                    hasDraggedOffOrigin = false,
                    originIndex = currentSafeIndex,
                    scrubPosition = currentSafeIndex.toFloat(),
                    hoveredIndex = currentSafeIndex,
                ),
            )
        }
    }

    // True two-edge elastic capsule: leadingEdge tracks pointer/target tightly while trailingEdge
    // follows on a softer spring (stiffness = 320f, dampingRatio = 0.72f), physically stretching
    // the capsule span during both drag scrubbing and direct tap transitions.
    val leadingEdge = remember { Animatable(safeIndex.toFloat()) }
    val trailingEdge = remember { Animatable(safeIndex.toFloat()) }
    val scrubPlump = remember { Animatable(0f) }
    val scrubSessionAlpha = remember { Animatable(0f) }
    val dragSpeedAnim = remember { Animatable(0f) }
    var speedDecayJob by remember { mutableStateOf<Job?>(null) }

    val pressShrink by animateFloatAsState(
        targetValue = if (pressedIndex == safeIndex && !isScrubbing && longPressMenuTab < 0) 1f else 0f,
        animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
        label = "minimalPillPressShrink",
    )

    val leadingTapSpec = remember {
        spring<Float>(
            dampingRatio = 0.76f,
            stiffness = 520f,
            visibilityThreshold = OpuixMotion.FineVisibilityThreshold,
        )
    }
    val trailingElasticSpec = remember {
        spring<Float>(
            dampingRatio = 0.72f,
            stiffness = 320f,
            visibilityThreshold = OpuixMotion.FineVisibilityThreshold,
        )
    }

    LaunchedEffect(safeIndex, items.size) {
        if (!isScrubbing) {
            val target = safeIndex.toFloat()
            launch {
                leadingEdge.animateTo(targetValue = target, animationSpec = leadingTapSpec)
            }
            launch {
                trailingEdge.animateTo(targetValue = target, animationSpec = trailingElasticSpec)
            }
        }
    }

    // Fixed 290dp safe width centered, explicit 12dp top breathing space ABOVE icons/pill +
    // 18dp bottom clearance after navigationBarsPadding() (~78dp reserved total).
    val fixedBarWidth = (items.size * 72.5f).dp.coerceAtLeast(220.dp)
    val visualSelected = if (isScrubbing && scrubHoverIndex >= 0) scrubHoverIndex else safeIndex

    Box(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val fadePx = 10.dp.toPx().coerceAtMost(size.height)
                if (fadePx > 0f) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            0f to colors.surfaceSheet.copy(alpha = 0f),
                            1f to colors.surfaceSheet,
                            startY = 0f,
                            endY = fadePx,
                        ),
                        topLeft = Offset.Zero,
                        size = Size(size.width, fadePx),
                    )
                }
                if (size.height > fadePx) {
                    drawRect(
                        color = colors.surfaceSheet,
                        topLeft = Offset(0f, fadePx),
                        size = Size(size.width, size.height - fadePx),
                    )
                }
            }
            .navigationBarsPadding()
            .padding(top = 12.dp, bottom = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .widthIn(max = fixedBarWidth)
                .fillMaxWidth()
                .height(if (showLabels) 60.dp else 48.dp)
                .onGloballyPositioned { coords ->
                    barLeftInWindowPx = coords.positionInWindow().x
                },
        ) {
            val cellWidth = maxWidth / items.size
            val cellWidthPx = with(density) { cellWidth.toPx() }
            val pillWidth = if (showLabels) {
                (cellWidth - 4.dp).coerceIn(56.dp, 72.dp).coerceAtMost(cellWidth)
            } else {
                58.dp.coerceAtMost(cellWidth - 4.dp)
            }
            val pillHeight = if (showLabels) 52.dp else 42.dp
            val baseWPx = with(density) { pillWidth.toPx() }
            val pillHeightPx = with(density) { pillHeight.roundToPx() }

            val unifiedPointer = Modifier.tabUnifiedPointer(
                itemCount = items.size,
                cellWidthPx = cellWidthPx,
                onPressChange = { pressedIndex = it },
                hasLongPressMenu = { idx ->
                    !currentTabLongPressActions?.invoke(idx).isNullOrEmpty()
                },
                onLongPressMenuOpen = { tabIdx ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    longPressMenuTab = tabIdx
                    longPressDragActive = true
                    longPressHoveredActionIdx = -1
                },
                onLongPressMenuDrag = { localPos ->
                    val actions = if (longPressMenuTab in items.indices) {
                        currentTabLongPressActions?.invoke(longPressMenuTab).orEmpty()
                    } else {
                        emptyList()
                    }
                    val hit = longPressGeometry.hitTestAction(localPos, actions.size)
                    if (hit != longPressHoveredActionIdx) {
                        longPressHoveredActionIdx = hit
                        if (hit >= 0) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    }
                },
                onLongPressMenuRelease = { localPos ->
                    val actions = if (longPressMenuTab in items.indices) {
                        currentTabLongPressActions?.invoke(longPressMenuTab).orEmpty()
                    } else {
                        emptyList()
                    }
                    val hit = longPressGeometry.hitTestAction(localPos, actions.size)
                    val chosenIdx = if (hit >= 0) hit else longPressHoveredActionIdx
                    longPressDragActive = false
                    if (chosenIdx in actions.indices) {
                        val action = actions[chosenIdx]
                        longPressMenuTab = -1
                        longPressHoveredActionIdx = -1
                        action.onClick()
                    }
                },
                onLongPressMenuSwitchToScrub = {
                    longPressDragActive = false
                    longPressMenuTab = -1
                    longPressHoveredActionIdx = -1
                },
                onLongPressMenuCancel = {
                    longPressDragActive = false
                    longPressMenuTab = -1
                    longPressHoveredActionIdx = -1
                },
                onScrubStart = { startIdx, fromLongPress ->
                    longPressMenuTab = -1
                    longPressDragActive = false
                    longPressHoveredActionIdx = -1
                    scrubOriginIndex = safeIndex
                    scrubStartedOnSelected = (startIdx == safeIndex)
                    hasDraggedOffOrigin = (startIdx != safeIndex)
                    isScrubbing = true
                    isHoldPreview = false
                    scrubHoverIndex = startIdx
                    lastHapticHoverIndex = startIdx
                    if (fromLongPress) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    currentOnScrubStateChanged?.invoke(true, false, startIdx)
                    currentOnScrubProgressChanged?.invoke(
                        NavigationBarScrubState(
                            isActive = true,
                            startedOnSelectedTab = scrubStartedOnSelected,
                            hasDraggedOffOrigin = hasDraggedOffOrigin,
                            originIndex = scrubOriginIndex,
                            scrubPosition = startIdx.toFloat(),
                            hoveredIndex = startIdx,
                        ),
                    )
                    speedDecayJob?.cancel()
                    scope.launch {
                        dragSpeedAnim.snapTo(0f)
                    }
                    scope.launch {
                        scrubSessionAlpha.snapTo(1f)
                    }
                    scope.launch {
                        scrubPlump.animateTo(
                            targetValue = 1f,
                            animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
                        )
                    }
                    scope.launch {
                        leadingEdge.animateTo(
                            targetValue = startIdx.toFloat(),
                            animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
                        )
                    }
                    scope.launch {
                        trailingEdge.animateTo(
                            targetValue = startIdx.toFloat(),
                            animationSpec = trailingElasticSpec,
                        )
                    }
                },
                onHoldPreviewStart = { hoverIdx ->
                    isHoldPreview = true
                    currentOnScrubStateChanged?.invoke(true, true, hoverIdx)
                },
                onScrubMove = { rawPosFloat, hoverIdx, vxCellsPerSec ->
                    scrubHoverIndex = hoverIdx
                    if (hoverIdx != lastHapticHoverIndex) {
                        lastHapticHoverIndex = hoverIdx
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        currentOnScrubStateChanged?.invoke(true, isHoldPreview, hoverIdx)
                    }
                    if (!hasDraggedOffOrigin && abs(rawPosFloat - scrubOriginIndex) > 0.10f) {
                        hasDraggedOffOrigin = true
                    }
                    val targetPos = applyTabRubberBand(rawPosFloat, items.lastIndex)
                    currentOnScrubProgressChanged?.invoke(
                        NavigationBarScrubState(
                            isActive = true,
                            startedOnSelectedTab = scrubStartedOnSelected,
                            hasDraggedOffOrigin = hasDraggedOffOrigin,
                            originIndex = scrubOriginIndex,
                            scrubPosition = targetPos,
                            hoveredIndex = hoverIdx,
                        ),
                    )
                    val instantSpeed = abs(vxCellsPerSec).coerceIn(0f, 14f)
                    speedDecayJob?.cancel()
                    speedDecayJob = scope.launch {
                        dragSpeedAnim.animateTo(
                            targetValue = instantSpeed,
                            animationSpec = tween(
                                durationMillis = if (instantSpeed > dragSpeedAnim.value) 50 else 110,
                                easing = OpuixMotion.EaseOut,
                            ),
                        )
                        delay(45L)
                        dragSpeedAnim.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(160, easing = OpuixMotion.EaseOut),
                        )
                    }
                    scope.launch {
                        leadingEdge.snapTo(targetPos)
                    }
                    scope.launch {
                        trailingEdge.animateTo(
                            targetValue = targetPos,
                            animationSpec = trailingElasticSpec,
                        )
                    }
                },
                onScrubEnd = { targetIdx, velocityCellsPerSec ->
                    isScrubbing = false
                    isHoldPreview = false
                    scrubStartedOnSelected = false
                    hasDraggedOffOrigin = false
                    scrubHoverIndex = -1
                    lastHapticHoverIndex = -1
                    currentOnScrubStateChanged?.invoke(false, false, null)
                    currentOnScrubProgressChanged?.invoke(
                        NavigationBarScrubState(
                            isActive = false,
                            startedOnSelectedTab = false,
                            hasDraggedOffOrigin = false,
                            originIndex = targetIdx,
                            scrubPosition = targetIdx.toFloat(),
                            hoveredIndex = targetIdx,
                        ),
                    )
                    currentOnSelect(targetIdx)
                    val targetF = targetIdx.toFloat()
                    val clampedVel = velocityCellsPerSec.coerceIn(-12f, 12f)
                    speedDecayJob?.cancel()
                    scope.launch {
                        dragSpeedAnim.animateTo(0f, leadingTapSpec)
                    }
                    scope.launch {
                        scrubSessionAlpha.animateTo(0f, tween(130, easing = OpuixMotion.EaseExit))
                    }
                    scope.launch {
                        scrubPlump.animateTo(0f, leadingTapSpec)
                    }
                    scope.launch {
                        leadingEdge.animateTo(
                            targetValue = targetF,
                            animationSpec = leadingTapSpec,
                            initialVelocity = clampedVel,
                        )
                    }
                    scope.launch {
                        trailingEdge.animateTo(
                            targetValue = targetF,
                            animationSpec = trailingElasticSpec,
                            initialVelocity = clampedVel * 0.55f,
                        )
                    }
                },
                onScrubCancel = {
                    isScrubbing = false
                    isHoldPreview = false
                    scrubStartedOnSelected = false
                    hasDraggedOffOrigin = false
                    scrubHoverIndex = -1
                    lastHapticHoverIndex = -1
                    currentOnScrubStateChanged?.invoke(false, false, null)
                    currentOnScrubProgressChanged?.invoke(
                        NavigationBarScrubState(
                            isActive = false,
                            startedOnSelectedTab = false,
                            hasDraggedOffOrigin = false,
                            originIndex = safeIndex,
                            scrubPosition = safeIndex.toFloat(),
                            hoveredIndex = safeIndex,
                        ),
                    )
                    val targetF = safeIndex.toFloat()
                    speedDecayJob?.cancel()
                    scope.launch {
                        dragSpeedAnim.animateTo(0f, leadingTapSpec)
                    }
                    scope.launch {
                        scrubSessionAlpha.animateTo(0f, tween(130, easing = OpuixMotion.EaseExit))
                    }
                    scope.launch {
                        scrubPlump.animateTo(0f, leadingTapSpec)
                    }
                    scope.launch {
                        leadingEdge.animateTo(targetValue = targetF, animationSpec = leadingTapSpec)
                    }
                    scope.launch {
                        trailingEdge.animateTo(targetValue = targetF, animationSpec = trailingElasticSpec)
                    }
                },
                onTapImmediate = { idx ->
                    longPressMenuTab = -1
                    longPressDragActive = false
                    longPressHoveredActionIdx = -1
                    currentOnSelect(idx)
                    val targetF = idx.toFloat()
                    scope.launch {
                        leadingEdge.animateTo(targetValue = targetF, animationSpec = leadingTapSpec)
                    }
                    scope.launch {
                        trailingEdge.animateTo(targetValue = targetF, animationSpec = trailingElasticSpec)
                    }
                },
            )

            // Pure draw-phase two-layer elastic capsule (zero layout re-measure, circular endcaps)
            val restingPillColor = if (colors.isDark) colors.surfacePill else Color(0xFFF1F3F0)
            val activePillColor by animateColorAsState(
                targetValue = if (pressedIndex == visualSelected || isScrubbing) {
                    colors.surfacePillPressed
                } else {
                    restingPillColor
                },
                animationSpec = OpuixMotion.springFastEffects(),
                label = "minimalPillTint",
            )
            val originHaloColor = restingPillColor

            Canvas(modifier = Modifier.fillMaxSize()) {
                val restW = pillWidth.toPx()
                val restH = pillHeight.toPx()
                val scrubBaseW = restW
                val scrubBaseH = restH
                val pressedW = if (showLabels) {
                    (restW - 8.dp.toPx()).coerceAtLeast(44.dp.toPx())
                } else {
                    50.dp.toPx().coerceAtMost(restW)
                }
                val pressedH = if (showLabels) {
                    (restH - 8.dp.toPx()).coerceAtLeast(32.dp.toPx())
                } else {
                    32.dp.toPx()
                }
                val centerY = size.height / 2f

                val plump = scrubPlump.value.coerceIn(0f, 1f)
                val shrink = pressShrink * (1f - plump)
                val baseW = restW + (scrubBaseW - restW) * plump - (restW - pressedW) * shrink
                val baseH = restH + (scrubBaseH - restH) * plump - (restH - pressedH) * shrink

                // Compact fast-drag vertical squash WITHOUT horizontal elongation:
                // subtle ~8dp max lag, further counter-clamped as drag speed rises.
                val lead = leadingEdge.value
                val trail = trailingEdge.value
                val maxExtraPx = restW * 0.14f
                val effectiveTrail = computeEffectiveTrailingCell(lead, trail, maxExtraPx, cellWidthPx)
                val leftCell = minOf(lead, effectiveTrail)
                val rightCell = maxOf(lead, effectiveTrail)

                val halfW = baseW / 2f
                val rawLeftPx = (leftCell + 0.5f) * cellWidthPx - halfW
                val rawRightPx = (rightCell + 0.5f) * cellWidthPx + halfW
                val rawCapsuleW = (rawRightPx - rawLeftPx).coerceAtLeast(baseW)
                val dragCenterX = (rawLeftPx + rawRightPx) * 0.5f

                val speedFrac = (dragSpeedAnim.value / 8.5f).coerceIn(0f, 1f)
                val maxAllowedW = baseW + restW * 0.14f * (1f - 0.65f * speedFrac)
                val capsuleW = rawCapsuleW.coerceIn(baseW, maxAllowedW)
                val clampedLeftPx = dragCenterX - capsuleW / 2f

                // Layer 1: Distance-gated origin halo — invisible at drag onset and when returning
                // over the origin tab so two capsules never cross/overlap.
                val originTabX = (scrubOriginIndex + 0.5f) * cellWidthPx
                val haloA = computeOriginHaloAlpha(dragCenterX, originTabX, cellWidthPx) *
                    scrubSessionAlpha.value
                if (haloA > 0.01f) {
                    drawRoundRect(
                        color = originHaloColor.copy(alpha = originHaloColor.alpha * 0.85f * haloA),
                        topLeft = Offset(originTabX - restW / 2f, centerY - restH / 2f),
                        size = Size(restW, restH),
                        cornerRadius = CornerRadius(restH / 2f, restH / 2f),
                    )
                }

                // Layer 2: Compact velocity-squashed active capsule (`0.70f..1.0f` height)
                val stretchFrac = ((capsuleW - baseW) / (restW * 0.14f).coerceAtLeast(1f))
                    .coerceIn(0f, 1f)
                val heightScale = (1f - 0.06f * stretchFrac - 0.28f * speedFrac).coerceIn(0.70f, 1.0f)
                val capsuleH = baseH * heightScale
                val cornerR = capsuleH / 2f

                drawRoundRect(
                    color = activePillColor,
                    topLeft = Offset(clampedLeftPx, centerY - capsuleH / 2f),
                    size = Size(capsuleW, capsuleH),
                    cornerRadius = CornerRadius(cornerR, cornerR),
                )
            }

            // Unclipped black rounded tooltip pill floating 19dp above the moving elastic pill
            val tooltipHoverIdx = if (scrubHoverIndex in items.indices) scrubHoverIndex else safeIndex
            TabScrubTooltipPopup(
                visible = isScrubbing,
                label = items[tooltipHoverIdx].label,
                barLeftInWindowPx = barLeftInWindowPx,
                pillCenterXPxProvider = {
                    val lead = leadingEdge.value
                    val maxExtraPx = baseWPx * 0.14f
                    val trail = computeEffectiveTrailingCell(
                        lead = lead,
                        trail = trailingEdge.value,
                        maxExtraPx = maxExtraPx,
                        cellWidthPx = cellWidthPx,
                    )
                    ((lead + trail) * 0.5f + 0.5f) * cellWidthPx
                },
                pillHeightPx = pillHeightPx,
            )

            NavTabQuickPopover(
                visible = longPressMenuTab in items.indices && activeLongPressActions.isNotEmpty(),
                tabIndex = longPressMenuTab.coerceAtLeast(0),
                headerLabel = items.getOrNull(longPressMenuTab)?.label.orEmpty(),
                actions = activeLongPressActions,
                dragHoveredIndex = longPressHoveredActionIdx,
                isLongPressDragActive = longPressDragActive,
                geometry = longPressGeometry,
                onDismissRequest = {
                    if (!longPressDragActive) {
                        longPressMenuTab = -1
                        longPressHoveredActionIdx = -1
                    }
                },
                onActionClick = { action ->
                    longPressMenuTab = -1
                    longPressDragActive = false
                    longPressHoveredActionIdx = -1
                    action.onClick()
                },
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .then(unifiedPointer),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { index, item ->
                    val isSelected = index == visualSelected
                    val isPressed = index == pressedIndex
                    val iconTint by animateColorAsState(
                        targetValue = if (isSelected) colors.textPrimary else colors.textTertiary,
                        animationSpec = OpuixMotion.springFastEffects(),
                    )
                    val pressScale by animateFloatAsState(
                        targetValue = if (isPressed) OpuixMotion.PressScaleTab else 1f,
                        animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
                    )
                    // DEX `Ld62/p2;.B`: 48dp press halo scaling 0.7 -> 1.0 on inactive tap
                    val haloProgress by animateFloatAsState(
                        targetValue = if (!isSelected && isPressed && !isScrubbing) 1f else 0f,
                        animationSpec = OpuixMotion.springFastEffects(OpuixMotion.FineVisibilityThreshold),
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .semantics {
                                contentDescription = item.label
                                this.selected = isSelected
                                this.role = Role.Tab
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (haloProgress > 0.01f) {
                            val haloScale = OpuixMotion.TabIndicatorRevealScale +
                                (1f - OpuixMotion.TabIndicatorRevealScale) * haloProgress
                            Box(
                                modifier = Modifier
                                    .size(48.dp.coerceAtMost(cellWidth))
                                    .graphicsLayer {
                                        scaleX = haloScale
                                        scaleY = haloScale
                                    }
                                    .clip(OpuixTheme.shapes.circle)
                                    .background(colors.surfacePill.copy(alpha = colors.surfacePill.alpha * haloProgress)),
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Box(
                                modifier = Modifier.graphicsLayer {
                                    scaleX = pressScale
                                    scaleY = pressScale
                                },
                                contentAlignment = Alignment.TopEnd,
                            ) {
                                TabAnimatedIcon(
                                    item = item,
                                    isSelected = isSelected,
                                    tint = iconTint,
                                )
                                TabDotBadge(visible = item.showDot)
                            }
                            if (showLabels) {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = item.label,
                                    style = OpuixTheme.typography.bodySmallEmphasized.copy(
                                        fontWeight = if (isSelected) {
                                            OpuixFontWeights.Emphasized
                                        } else {
                                            FontWeight.Normal
                                        },
                                    ),
                                    color = iconTint,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingPillNavigationBar(
    items: List<NavigationBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    showLabels: Boolean = false,
    onScrubStateChanged: ((isActive: Boolean, isHoldPreview: Boolean, hoveredIndex: Int?) -> Unit)? = null,
    onScrubProgressChanged: ((NavigationBarScrubState) -> Unit)? = null,
    tabLongPressActions: ((tabIndex: Int) -> List<NavTabQuickAction>)? = null,
) {
    if (items.isEmpty()) return
    val colors = OpuixTheme.colors
    val shapes = OpuixTheme.shapes
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val safeIndex = selectedIndex.coerceIn(0, items.lastIndex)
    val currentSafeIndex by rememberUpdatedState(safeIndex)
    val currentOnSelect by rememberUpdatedState(onSelect)
    val currentOnScrubStateChanged by rememberUpdatedState(onScrubStateChanged)
    val currentOnScrubProgressChanged by rememberUpdatedState(onScrubProgressChanged)
    val currentTabLongPressActions by rememberUpdatedState(tabLongPressActions)

    var pressedIndex by remember { mutableIntStateOf(-1) }
    var isScrubbing by remember { mutableStateOf(false) }
    var isHoldPreview by remember { mutableStateOf(false) }
    var scrubOriginIndex by remember { mutableIntStateOf(safeIndex) }
    var scrubStartedOnSelected by remember { mutableStateOf(false) }
    var hasDraggedOffOrigin by remember { mutableStateOf(false) }
    var scrubHoverIndex by remember { mutableIntStateOf(-1) }
    var lastHapticHoverIndex by remember { mutableIntStateOf(-1) }
    var barLeftInWindowPx by remember { mutableFloatStateOf(0f) }
    var longPressMenuTab by remember { mutableIntStateOf(-1) }
    var longPressDragActive by remember { mutableStateOf(false) }
    var longPressHoveredActionIdx by remember { mutableIntStateOf(-1) }
    val longPressGeometry = remember { NavTabLongPressGeometry() }
    val activeLongPressActions = if (longPressMenuTab in items.indices) {
        currentTabLongPressActions?.invoke(longPressMenuTab).orEmpty()
    } else {
        emptyList()
    }
    val pillPosition = remember { Animatable(safeIndex.toFloat()) }
    val dragStretch = remember { Animatable(0f) }
    var speedDecayJob by remember { mutableStateOf<Job?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            longPressMenuTab = -1
            longPressDragActive = false
            longPressHoveredActionIdx = -1
            currentOnScrubStateChanged?.invoke(false, false, null)
            currentOnScrubProgressChanged?.invoke(
                NavigationBarScrubState(
                    isActive = false,
                    startedOnSelectedTab = false,
                    hasDraggedOffOrigin = false,
                    originIndex = currentSafeIndex,
                    scrubPosition = currentSafeIndex.toFloat(),
                    hoveredIndex = currentSafeIndex,
                ),
            )
        }
    }

    LaunchedEffect(safeIndex, items.size) {
        if (!isScrubbing) {
            pillPosition.animateTo(
                targetValue = safeIndex.toFloat(),
                animationSpec = OpuixMotion.springTabIndicator(),
            )
        }
    }

    val capsuleHeight = if (showLabels) 62.dp else 52.dp
    val pillHeight = if (showLabels) 54.dp else 44.dp
    val shadowElevation = if (colors.isDark) 4.dp else 10.dp
    val visualSelected = if (isScrubbing && scrubHoverIndex >= 0) scrubHoverIndex else safeIndex

    // DEX `Ld62/p0;` vertical gradient scrim stops: 0.0 -> 0.0, 0.25 -> 0.65, 0.60 -> 0.93, 1.0 -> 1.0
    val scrimBrush = Brush.verticalGradient(
        0.0f to colors.surfaceSheet.copy(alpha = 0f),
        0.25f to colors.surfaceSheet.copy(alpha = 0.65f),
        0.60f to colors.surfaceSheet.copy(alpha = 0.93f),
        1.0f to colors.surfaceSheet,
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(scrimBrush)
            .navigationBarsPadding()
            .padding(start = 21.dp, end = 21.dp, top = 12.dp, bottom = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .height(capsuleHeight)
                .shadow(
                    elevation = shadowElevation,
                    shape = shapes.pill,
                    ambientColor = colors.shadow,
                    spotColor = colors.shadow,
                )
                .clip(shapes.pill)
                .background(colors.surfaceSheet.copy(alpha = 0.96f), shapes.pill)
                .border(1.dp, colors.border, shapes.pill)
                .padding(horizontal = 4.dp, vertical = 4.dp)
                .onGloballyPositioned { coords ->
                    barLeftInWindowPx = coords.positionInWindow().x
                },
        ) {
            val cellWidth = maxWidth / items.size
            val cellWidthPx = with(density) { cellWidth.toPx() }
            val pillHeightPx = with(density) { pillHeight.roundToPx() }
            val visualIndex = pillPosition.value.coerceIn(0f, items.lastIndex.toFloat())

            val unifiedPointer = Modifier.tabUnifiedPointer(
                itemCount = items.size,
                cellWidthPx = cellWidthPx,
                onPressChange = { pressedIndex = it },
                hasLongPressMenu = { idx ->
                    !currentTabLongPressActions?.invoke(idx).isNullOrEmpty()
                },
                onLongPressMenuOpen = { tabIdx ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    longPressMenuTab = tabIdx
                    longPressDragActive = true
                    longPressHoveredActionIdx = -1
                },
                onLongPressMenuDrag = { localPos ->
                    val actions = if (longPressMenuTab in items.indices) {
                        currentTabLongPressActions?.invoke(longPressMenuTab).orEmpty()
                    } else {
                        emptyList()
                    }
                    val hit = longPressGeometry.hitTestAction(localPos, actions.size)
                    if (hit != longPressHoveredActionIdx) {
                        longPressHoveredActionIdx = hit
                        if (hit >= 0) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    }
                },
                onLongPressMenuRelease = { localPos ->
                    val actions = if (longPressMenuTab in items.indices) {
                        currentTabLongPressActions?.invoke(longPressMenuTab).orEmpty()
                    } else {
                        emptyList()
                    }
                    val hit = longPressGeometry.hitTestAction(localPos, actions.size)
                    val chosenIdx = if (hit >= 0) hit else longPressHoveredActionIdx
                    longPressDragActive = false
                    if (chosenIdx in actions.indices) {
                        val action = actions[chosenIdx]
                        longPressMenuTab = -1
                        longPressHoveredActionIdx = -1
                        action.onClick()
                    }
                },
                onLongPressMenuSwitchToScrub = {
                    longPressDragActive = false
                    longPressMenuTab = -1
                    longPressHoveredActionIdx = -1
                },
                onLongPressMenuCancel = {
                    longPressDragActive = false
                    longPressMenuTab = -1
                    longPressHoveredActionIdx = -1
                },
                onScrubStart = { startIdx, fromLongPress ->
                    longPressMenuTab = -1
                    longPressDragActive = false
                    longPressHoveredActionIdx = -1
                    scrubOriginIndex = safeIndex
                    scrubStartedOnSelected = (startIdx == safeIndex)
                    hasDraggedOffOrigin = (startIdx != safeIndex)
                    isScrubbing = true
                    isHoldPreview = false
                    scrubHoverIndex = startIdx
                    lastHapticHoverIndex = startIdx
                    if (fromLongPress) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    currentOnScrubStateChanged?.invoke(true, false, startIdx)
                    currentOnScrubProgressChanged?.invoke(
                        NavigationBarScrubState(
                            isActive = true,
                            startedOnSelectedTab = scrubStartedOnSelected,
                            hasDraggedOffOrigin = hasDraggedOffOrigin,
                            originIndex = scrubOriginIndex,
                            scrubPosition = startIdx.toFloat(),
                            hoveredIndex = startIdx,
                        ),
                    )
                    scope.launch {
                        pillPosition.snapTo(startIdx.toFloat())
                        dragStretch.animateTo(0.08f, OpuixMotion.springFastSpatial())
                    }
                },
                onHoldPreviewStart = { hoverIdx ->
                    isHoldPreview = true
                    currentOnScrubStateChanged?.invoke(true, true, hoverIdx)
                },
                onScrubMove = { rawPosFloat, hoverIdx, vxCells ->
                    scrubHoverIndex = hoverIdx
                    if (hoverIdx != lastHapticHoverIndex) {
                        lastHapticHoverIndex = hoverIdx
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        currentOnScrubStateChanged?.invoke(true, isHoldPreview, hoverIdx)
                    }
                    if (!hasDraggedOffOrigin && abs(rawPosFloat - scrubOriginIndex) > 0.10f) {
                        hasDraggedOffOrigin = true
                    }
                    val targetPos = rawPosFloat.coerceIn(0f, items.lastIndex.toFloat())
                    currentOnScrubProgressChanged?.invoke(
                        NavigationBarScrubState(
                            isActive = true,
                            startedOnSelectedTab = scrubStartedOnSelected,
                            hasDraggedOffOrigin = hasDraggedOffOrigin,
                            originIndex = scrubOriginIndex,
                            scrubPosition = targetPos,
                            hoveredIndex = hoverIdx,
                        ),
                    )
                    val speedFrac = (abs(vxCells) / 8.5f).coerceIn(0f, 1f)
                    scope.launch { pillPosition.snapTo(targetPos) }
                    speedDecayJob?.cancel()
                    speedDecayJob = scope.launch {
                        dragStretch.animateTo(
                            targetValue = speedFrac,
                            animationSpec = tween(
                                durationMillis = if (speedFrac > dragStretch.value) 50 else 110,
                                easing = OpuixMotion.EaseOut,
                            ),
                        )
                        delay(45L)
                        dragStretch.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(160, easing = OpuixMotion.EaseOut),
                        )
                    }
                },
                onScrubEnd = { targetIdx, velocity ->
                    isScrubbing = false
                    isHoldPreview = false
                    scrubStartedOnSelected = false
                    hasDraggedOffOrigin = false
                    scrubHoverIndex = -1
                    lastHapticHoverIndex = -1
                    currentOnScrubStateChanged?.invoke(false, false, null)
                    currentOnScrubProgressChanged?.invoke(
                        NavigationBarScrubState(
                            isActive = false,
                            startedOnSelectedTab = false,
                            hasDraggedOffOrigin = false,
                            originIndex = targetIdx,
                            scrubPosition = targetIdx.toFloat(),
                            hoveredIndex = targetIdx,
                        ),
                    )
                    currentOnSelect(targetIdx)
                    speedDecayJob?.cancel()
                    scope.launch { dragStretch.animateTo(0f, OpuixMotion.springTabIndicator()) }
                    scope.launch {
                        pillPosition.animateTo(
                            targetValue = targetIdx.toFloat(),
                            animationSpec = OpuixMotion.springTabIndicator(),
                            initialVelocity = velocity,
                        )
                    }
                },
                onScrubCancel = {
                    isScrubbing = false
                    isHoldPreview = false
                    scrubStartedOnSelected = false
                    hasDraggedOffOrigin = false
                    scrubHoverIndex = -1
                    lastHapticHoverIndex = -1
                    currentOnScrubStateChanged?.invoke(false, false, null)
                    currentOnScrubProgressChanged?.invoke(
                        NavigationBarScrubState(
                            isActive = false,
                            startedOnSelectedTab = false,
                            hasDraggedOffOrigin = false,
                            originIndex = safeIndex,
                            scrubPosition = safeIndex.toFloat(),
                            hoveredIndex = safeIndex,
                        ),
                    )
                    speedDecayJob?.cancel()
                    scope.launch { dragStretch.animateTo(0f, OpuixMotion.springTabIndicator()) }
                    scope.launch {
                        pillPosition.animateTo(
                            targetValue = safeIndex.toFloat(),
                            animationSpec = OpuixMotion.springTabIndicator(),
                        )
                    }
                },
                onTapImmediate = { idx ->
                    longPressMenuTab = -1
                    longPressDragActive = false
                    longPressHoveredActionIdx = -1
                    currentOnSelect(idx)
                },
            )

            Box(
                modifier = Modifier
                    .graphicsLayer {
                        val speedFrac = dragStretch.value.coerceIn(0f, 1f)
                        val heightScale = (1f - 0.30f * speedFrac).coerceIn(0.70f, 1.0f)
                        val widthScale = 1f + 0.04f * speedFrac * (1f - 0.65f * speedFrac)
                        translationX = cellWidthPx * visualIndex
                        scaleX = widthScale
                        scaleY = heightScale
                    }
                    .width(cellWidth)
                    .height(pillHeight)
                    .clip(shapes.pill)
                    .background(colors.surfacePillPressed, shapes.pill),
            )

            val tooltipHoverIdx = if (scrubHoverIndex in items.indices) scrubHoverIndex else safeIndex
            TabScrubTooltipPopup(
                visible = isScrubbing,
                label = items[tooltipHoverIdx].label,
                barLeftInWindowPx = barLeftInWindowPx,
                pillCenterXPxProvider = {
                    (pillPosition.value.coerceIn(0f, items.lastIndex.toFloat()) + 0.5f) * cellWidthPx
                },
                pillHeightPx = pillHeightPx,
            )

            NavTabQuickPopover(
                visible = longPressMenuTab in items.indices && activeLongPressActions.isNotEmpty(),
                tabIndex = longPressMenuTab.coerceAtLeast(0),
                headerLabel = items.getOrNull(longPressMenuTab)?.label.orEmpty(),
                actions = activeLongPressActions,
                dragHoveredIndex = longPressHoveredActionIdx,
                isLongPressDragActive = longPressDragActive,
                geometry = longPressGeometry,
                onDismissRequest = {
                    if (!longPressDragActive) {
                        longPressMenuTab = -1
                        longPressHoveredActionIdx = -1
                    }
                },
                onActionClick = { action ->
                    longPressMenuTab = -1
                    longPressDragActive = false
                    longPressHoveredActionIdx = -1
                    action.onClick()
                },
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .then(unifiedPointer),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { index, item ->
                    val isSelected = index == visualSelected
                    val isPressed = index == pressedIndex
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) colors.textPrimary else colors.textTertiary,
                        animationSpec = OpuixMotion.springFastEffects(),
                    )
                    val pressScale by animateFloatAsState(
                        targetValue = if (isPressed) OpuixMotion.PressScaleTab else 1f,
                        animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .semantics {
                                contentDescription = item.label
                                this.selected = isSelected
                                this.role = Role.Tab
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Box(
                                modifier = Modifier.graphicsLayer {
                                    scaleX = pressScale
                                    scaleY = pressScale
                                },
                                contentAlignment = Alignment.TopEnd,
                            ) {
                                TabAnimatedIcon(
                                    item = item,
                                    isSelected = isSelected,
                                    tint = contentColor,
                                )
                                TabDotBadge(visible = item.showDot)
                            }
                            if (showLabels) {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = item.label,
                                    style = OpuixTheme.typography.caption.copy(
                                        fontWeight = if (isSelected) {
                                            OpuixFontWeights.SemiBold
                                        } else {
                                            FontWeight.Normal
                                        },
                                    ),
                                    color = contentColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DockedNavigationBar(
    items: List<NavigationBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    showLabels: Boolean = true,
    onScrubStateChanged: ((isActive: Boolean, isHoldPreview: Boolean, hoveredIndex: Int?) -> Unit)? = null,
    onScrubProgressChanged: ((NavigationBarScrubState) -> Unit)? = null,
    tabLongPressActions: ((tabIndex: Int) -> List<NavTabQuickAction>)? = null,
) {
    if (items.isEmpty()) return
    val colors = OpuixTheme.colors
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val safeIndex = selectedIndex.coerceIn(0, items.lastIndex)
    val currentSafeIndex by rememberUpdatedState(safeIndex)
    val currentOnSelect by rememberUpdatedState(onSelect)
    val currentOnScrubStateChanged by rememberUpdatedState(onScrubStateChanged)
    val currentOnScrubProgressChanged by rememberUpdatedState(onScrubProgressChanged)
    val currentTabLongPressActions by rememberUpdatedState(tabLongPressActions)

    var pressedIndex by remember { mutableIntStateOf(-1) }
    var isScrubbing by remember { mutableStateOf(false) }
    var isHoldPreview by remember { mutableStateOf(false) }
    var scrubOriginIndex by remember { mutableIntStateOf(safeIndex) }
    var scrubStartedOnSelected by remember { mutableStateOf(false) }
    var hasDraggedOffOrigin by remember { mutableStateOf(false) }
    var scrubHoverIndex by remember { mutableIntStateOf(-1) }
    var lastHapticHoverIndex by remember { mutableIntStateOf(-1) }
    var barLeftInWindowPx by remember { mutableFloatStateOf(0f) }
    var longPressMenuTab by remember { mutableIntStateOf(-1) }
    var longPressDragActive by remember { mutableStateOf(false) }
    var longPressHoveredActionIdx by remember { mutableIntStateOf(-1) }
    val longPressGeometry = remember { NavTabLongPressGeometry() }
    val activeLongPressActions = if (longPressMenuTab in items.indices) {
        currentTabLongPressActions?.invoke(longPressMenuTab).orEmpty()
    } else {
        emptyList()
    }
    val pillPosition = remember { Animatable(safeIndex.toFloat()) }
    val dragStretch = remember { Animatable(0f) }
    var speedDecayJob by remember { mutableStateOf<Job?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            longPressMenuTab = -1
            longPressDragActive = false
            longPressHoveredActionIdx = -1
            currentOnScrubStateChanged?.invoke(false, false, null)
            currentOnScrubProgressChanged?.invoke(
                NavigationBarScrubState(
                    isActive = false,
                    startedOnSelectedTab = false,
                    hasDraggedOffOrigin = false,
                    originIndex = currentSafeIndex,
                    scrubPosition = currentSafeIndex.toFloat(),
                    hoveredIndex = currentSafeIndex,
                ),
            )
        }
    }

    LaunchedEffect(safeIndex, items.size) {
        if (!isScrubbing) {
            pillPosition.animateTo(
                targetValue = safeIndex.toFloat(),
                animationSpec = OpuixMotion.springTabIndicator(),
            )
        }
    }

    val visualSelected = if (isScrubbing && scrubHoverIndex >= 0) scrubHoverIndex else safeIndex

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surfaceSheet)
            .navigationBarsPadding()
            .padding(bottom = 10.dp),
    ) {
        HorizontalDivider(color = colors.borderSubtle)
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .height(60.dp)
                .padding(horizontal = 8.dp)
                .onGloballyPositioned { coords ->
                    barLeftInWindowPx = coords.positionInWindow().x
                },
            contentAlignment = if (showLabels) Alignment.TopStart else Alignment.CenterStart,
        ) {
            val cellWidth = maxWidth / items.size
            val cellWidthPx = with(density) { cellWidth.toPx() }
            val pillWidth = (cellWidth - 12.dp).coerceIn(48.dp, 68.dp).coerceAtMost(cellWidth)
            val pillHeight = if (showLabels) 32.dp else 40.dp
            val pillHeightPx = with(density) { pillHeight.roundToPx() }
            val topPad = if (showLabels) 6.dp else 0.dp
            val visualIndex = pillPosition.value.coerceIn(0f, items.lastIndex.toFloat())

            val unifiedPointer = Modifier.tabUnifiedPointer(
                itemCount = items.size,
                cellWidthPx = cellWidthPx,
                onPressChange = { pressedIndex = it },
                hasLongPressMenu = { idx ->
                    !currentTabLongPressActions?.invoke(idx).isNullOrEmpty()
                },
                onLongPressMenuOpen = { tabIdx ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    longPressMenuTab = tabIdx
                    longPressDragActive = true
                    longPressHoveredActionIdx = -1
                },
                onLongPressMenuDrag = { localPos ->
                    val actions = if (longPressMenuTab in items.indices) {
                        currentTabLongPressActions?.invoke(longPressMenuTab).orEmpty()
                    } else {
                        emptyList()
                    }
                    val hit = longPressGeometry.hitTestAction(localPos, actions.size)
                    if (hit != longPressHoveredActionIdx) {
                        longPressHoveredActionIdx = hit
                        if (hit >= 0) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    }
                },
                onLongPressMenuRelease = { localPos ->
                    val actions = if (longPressMenuTab in items.indices) {
                        currentTabLongPressActions?.invoke(longPressMenuTab).orEmpty()
                    } else {
                        emptyList()
                    }
                    val hit = longPressGeometry.hitTestAction(localPos, actions.size)
                    val chosenIdx = if (hit >= 0) hit else longPressHoveredActionIdx
                    longPressDragActive = false
                    if (chosenIdx in actions.indices) {
                        val action = actions[chosenIdx]
                        longPressMenuTab = -1
                        longPressHoveredActionIdx = -1
                        action.onClick()
                    }
                },
                onLongPressMenuSwitchToScrub = {
                    longPressDragActive = false
                    longPressMenuTab = -1
                    longPressHoveredActionIdx = -1
                },
                onLongPressMenuCancel = {
                    longPressDragActive = false
                    longPressMenuTab = -1
                    longPressHoveredActionIdx = -1
                },
                onScrubStart = { startIdx, fromLongPress ->
                    longPressMenuTab = -1
                    longPressDragActive = false
                    longPressHoveredActionIdx = -1
                    scrubOriginIndex = safeIndex
                    scrubStartedOnSelected = (startIdx == safeIndex)
                    hasDraggedOffOrigin = (startIdx != safeIndex)
                    isScrubbing = true
                    isHoldPreview = false
                    scrubHoverIndex = startIdx
                    lastHapticHoverIndex = startIdx
                    if (fromLongPress) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    currentOnScrubStateChanged?.invoke(true, false, startIdx)
                    currentOnScrubProgressChanged?.invoke(
                        NavigationBarScrubState(
                            isActive = true,
                            startedOnSelectedTab = scrubStartedOnSelected,
                            hasDraggedOffOrigin = hasDraggedOffOrigin,
                            originIndex = scrubOriginIndex,
                            scrubPosition = startIdx.toFloat(),
                            hoveredIndex = startIdx,
                        ),
                    )
                    scope.launch {
                        pillPosition.snapTo(startIdx.toFloat())
                        dragStretch.animateTo(0.08f, OpuixMotion.springFastSpatial())
                    }
                },
                onHoldPreviewStart = { hoverIdx ->
                    isHoldPreview = true
                    currentOnScrubStateChanged?.invoke(true, true, hoverIdx)
                },
                onScrubMove = { rawPosFloat, hoverIdx, vxCells ->
                    scrubHoverIndex = hoverIdx
                    if (hoverIdx != lastHapticHoverIndex) {
                        lastHapticHoverIndex = hoverIdx
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        currentOnScrubStateChanged?.invoke(true, isHoldPreview, hoverIdx)
                    }
                    if (!hasDraggedOffOrigin && abs(rawPosFloat - scrubOriginIndex) > 0.10f) {
                        hasDraggedOffOrigin = true
                    }
                    val targetPos = rawPosFloat.coerceIn(0f, items.lastIndex.toFloat())
                    currentOnScrubProgressChanged?.invoke(
                        NavigationBarScrubState(
                            isActive = true,
                            startedOnSelectedTab = scrubStartedOnSelected,
                            hasDraggedOffOrigin = hasDraggedOffOrigin,
                            originIndex = scrubOriginIndex,
                            scrubPosition = targetPos,
                            hoveredIndex = hoverIdx,
                        ),
                    )
                    val speedFrac = (abs(vxCells) / 8.5f).coerceIn(0f, 1f)
                    scope.launch { pillPosition.snapTo(targetPos) }
                    speedDecayJob?.cancel()
                    speedDecayJob = scope.launch {
                        dragStretch.animateTo(
                            targetValue = speedFrac,
                            animationSpec = tween(
                                durationMillis = if (speedFrac > dragStretch.value) 50 else 110,
                                easing = OpuixMotion.EaseOut,
                            ),
                        )
                        delay(45L)
                        dragStretch.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(160, easing = OpuixMotion.EaseOut),
                        )
                    }
                },
                onScrubEnd = { targetIdx, velocity ->
                    isScrubbing = false
                    isHoldPreview = false
                    scrubStartedOnSelected = false
                    hasDraggedOffOrigin = false
                    scrubHoverIndex = -1
                    lastHapticHoverIndex = -1
                    currentOnScrubStateChanged?.invoke(false, false, null)
                    currentOnScrubProgressChanged?.invoke(
                        NavigationBarScrubState(
                            isActive = false,
                            startedOnSelectedTab = false,
                            hasDraggedOffOrigin = false,
                            originIndex = targetIdx,
                            scrubPosition = targetIdx.toFloat(),
                            hoveredIndex = targetIdx,
                        ),
                    )
                    currentOnSelect(targetIdx)
                    speedDecayJob?.cancel()
                    scope.launch { dragStretch.animateTo(0f, OpuixMotion.springTabIndicator()) }
                    scope.launch {
                        pillPosition.animateTo(
                            targetValue = targetIdx.toFloat(),
                            animationSpec = OpuixMotion.springTabIndicator(),
                            initialVelocity = velocity,
                        )
                    }
                },
                onScrubCancel = {
                    isScrubbing = false
                    isHoldPreview = false
                    scrubStartedOnSelected = false
                    hasDraggedOffOrigin = false
                    scrubHoverIndex = -1
                    lastHapticHoverIndex = -1
                    currentOnScrubStateChanged?.invoke(false, false, null)
                    currentOnScrubProgressChanged?.invoke(
                        NavigationBarScrubState(
                            isActive = false,
                            startedOnSelectedTab = false,
                            hasDraggedOffOrigin = false,
                            originIndex = safeIndex,
                            scrubPosition = safeIndex.toFloat(),
                            hoveredIndex = safeIndex,
                        ),
                    )
                    speedDecayJob?.cancel()
                    scope.launch { dragStretch.animateTo(0f, OpuixMotion.springTabIndicator()) }
                    scope.launch {
                        pillPosition.animateTo(
                            targetValue = safeIndex.toFloat(),
                            animationSpec = OpuixMotion.springTabIndicator(),
                        )
                    }
                },
                onTapImmediate = { idx ->
                    longPressMenuTab = -1
                    longPressDragActive = false
                    longPressHoveredActionIdx = -1
                    currentOnSelect(idx)
                },
            )

            Box(
                modifier = Modifier
                    .padding(top = topPad)
                    .graphicsLayer {
                        val speedFrac = dragStretch.value.coerceIn(0f, 1f)
                        val heightScale = (1f - 0.30f * speedFrac).coerceIn(0.70f, 1.0f)
                        val widthScale = 1f + 0.04f * speedFrac * (1f - 0.65f * speedFrac)
                        translationX = cellWidthPx * visualIndex + (cellWidthPx - pillWidth.toPx()) / 2f
                        scaleX = widthScale
                        scaleY = heightScale
                    }
                    .width(pillWidth)
                    .height(pillHeight)
                    .clip(OpuixTheme.shapes.pill)
                    .background(colors.surfacePill, OpuixTheme.shapes.pill),
            )

            val tooltipHoverIdx = if (scrubHoverIndex in items.indices) scrubHoverIndex else safeIndex
            TabScrubTooltipPopup(
                visible = isScrubbing,
                label = items[tooltipHoverIdx].label,
                barLeftInWindowPx = barLeftInWindowPx,
                pillCenterXPxProvider = {
                    (pillPosition.value.coerceIn(0f, items.lastIndex.toFloat()) + 0.5f) * cellWidthPx
                },
                pillHeightPx = pillHeightPx,
            )

            NavTabQuickPopover(
                visible = longPressMenuTab in items.indices && activeLongPressActions.isNotEmpty(),
                tabIndex = longPressMenuTab.coerceAtLeast(0),
                headerLabel = items.getOrNull(longPressMenuTab)?.label.orEmpty(),
                actions = activeLongPressActions,
                dragHoveredIndex = longPressHoveredActionIdx,
                isLongPressDragActive = longPressDragActive,
                geometry = longPressGeometry,
                onDismissRequest = {
                    if (!longPressDragActive) {
                        longPressMenuTab = -1
                        longPressHoveredActionIdx = -1
                    }
                },
                onActionClick = { action ->
                    longPressMenuTab = -1
                    longPressDragActive = false
                    longPressHoveredActionIdx = -1
                    action.onClick()
                },
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .then(unifiedPointer)
                    .padding(top = topPad),
                verticalAlignment = if (showLabels) Alignment.Top else Alignment.CenterVertically,
            ) {
                items.forEachIndexed { index, item ->
                    val isSelected = index == visualSelected
                    val isPressed = index == pressedIndex
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) colors.textPrimary else colors.textTertiary,
                        animationSpec = OpuixMotion.springFastEffects(),
                    )
                    val pressScale by animateFloatAsState(
                        targetValue = if (isPressed) OpuixMotion.PressScaleTab else 1f,
                        animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .semantics {
                                contentDescription = item.label
                                this.selected = isSelected
                                this.role = Role.Tab
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = if (showLabels) Arrangement.Top else Arrangement.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .height(pillHeight)
                                .graphicsLayer {
                                    scaleX = pressScale
                                    scaleY = pressScale
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                TabAnimatedIcon(
                                    item = item,
                                    isSelected = isSelected,
                                    tint = contentColor,
                                )
                                TabDotBadge(visible = item.showDot)
                            }
                        }
                        if (showLabels) {
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = item.label,
                                style = OpuixTheme.typography.caption.copy(
                                    fontWeight = if (isSelected) OpuixFontWeights.Emphasized else FontWeight.Normal,
                                ),
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

internal const val TabIconPopInitialScale = 0.84f
internal const val TabIconPopPeakScale = 1.12f
internal const val TabIconPopLiftDp = -1.5f
internal const val TabIconPopSpringStiffness = 650f

internal fun shouldPlayTabSelectionPop(
    wasSelected: Boolean,
    isSelected: Boolean,
): Boolean = !wasSelected && isSelected

@Composable
private fun TabAnimatedIcon(
    item: NavigationBarItem,
    isSelected: Boolean,
    tint: Color,
    contentDescription: String? = null,
) {
    val scaleAnim = remember { Animatable(1f) }
    val liftDpAnim = remember { Animatable(0f) }
    var prevSelected by remember { mutableStateOf(isSelected) }

    LaunchedEffect(isSelected) {
        val playPop = shouldPlayTabSelectionPop(wasSelected = prevSelected, isSelected = isSelected)
        prevSelected = isSelected
        if (playPop) {
            scaleAnim.snapTo(TabIconPopInitialScale)
            liftDpAnim.snapTo(0f)
            launch {
                scaleAnim.animateTo(
                    targetValue = TabIconPopPeakScale,
                    animationSpec = tween(durationMillis = 75, easing = OpuixMotion.EaseOut),
                )
                scaleAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = TabIconPopSpringStiffness,
                    ),
                )
            }
            launch {
                liftDpAnim.animateTo(
                    targetValue = TabIconPopLiftDp,
                    animationSpec = tween(durationMillis = 75, easing = OpuixMotion.EaseOut),
                )
                liftDpAnim.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = TabIconPopSpringStiffness,
                    ),
                )
            }
        } else if (!isSelected) {
            launch {
                if (scaleAnim.value != 1f) {
                    scaleAnim.animateTo(1f, OpuixMotion.springFastSpatialNoBounce())
                }
            }
            launch {
                if (liftDpAnim.value != 0f) {
                    liftDpAnim.animateTo(0f, OpuixMotion.springFastSpatialNoBounce())
                }
            }
        }
    }

    Box(
        modifier = Modifier.graphicsLayer {
            scaleX = scaleAnim.value
            scaleY = scaleAnim.value
            translationY = liftDpAnim.value.dp.toPx()
        },
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = isSelected,
            transitionSpec = { OpuixMotion.tabContentTransform() },
            label = "tabIconSwap",
        ) { selectedState ->
            Icon(
                imageVector = if (selectedState) item.selectedIcon else item.icon,
                contentDescription = contentDescription,
                size = 24.dp,
                tint = tint,
            )
        }
    }
}

internal fun computeOriginHaloAlpha(
    dragCenterX: Float,
    originTabX: Float,
    tabPitch: Float,
): Float {
    if (tabPitch <= 0f) return 0f
    return ((abs(dragCenterX - originTabX) / tabPitch - 0.35f) / 0.25f).coerceIn(0f, 1f)
}

private fun computeEffectiveTrailingCell(
    lead: Float,
    trail: Float,
    maxExtraPx: Float,
    cellWidthPx: Float,
): Float {
    val rawDelta = trail - lead
    if (abs(rawDelta) < 0.0001f) return lead
    val maxLagCells = (maxExtraPx / cellWidthPx.coerceAtLeast(1f)).coerceAtLeast(0.05f)
    val clampedDelta = sign(rawDelta) * maxLagCells * (1f - exp(-abs(rawDelta) / maxLagCells))
    return lead + clampedDelta
}

private class NavTabLongPressGeometry {
    var popupOffsetFromAnchorPx: Offset = Offset.Zero
    var popupSizePx: IntSize = IntSize.Zero
    val rowBoundsInPopup = mutableMapOf<Int, Pair<Float, Float>>()

    fun hitTestAction(localPosInAnchor: Offset, actionCount: Int): Int {
        if (popupSizePx.width <= 0 || popupSizePx.height <= 0 || actionCount <= 0) return -1
        val xInPopup = localPosInAnchor.x - popupOffsetFromAnchorPx.x
        val yInPopup = localPosInAnchor.y - popupOffsetFromAnchorPx.y
        if (xInPopup < -12f || xInPopup > popupSizePx.width + 12f) return -1
        for ((idx, range) in rowBoundsInPopup) {
            if (idx in 0 until actionCount && yInPopup >= range.first && yInPopup <= range.second) {
                return idx
            }
        }
        return -1
    }
}

@Composable
private fun NavTabQuickPopover(
    visible: Boolean,
    tabIndex: Int,
    headerLabel: String,
    actions: List<NavTabQuickAction>,
    dragHoveredIndex: Int,
    isLongPressDragActive: Boolean,
    geometry: NavTabLongPressGeometry,
    onDismissRequest: () -> Unit,
    onActionClick: (NavTabQuickAction) -> Unit,
) {
    val transitionState = remember { MutableTransitionState(false) }
    transitionState.targetState = visible

    var cachedTabIndex by remember { mutableIntStateOf(tabIndex) }
    var cachedHeaderLabel by remember { mutableStateOf(headerLabel) }
    var cachedActions by remember { mutableStateOf(actions) }
    if (visible && actions.isNotEmpty()) {
        cachedTabIndex = tabIndex
        cachedHeaderLabel = headerLabel
        cachedActions = actions
    }

    LaunchedEffect(visible, transitionState.isIdle, transitionState.currentState) {
        if (!visible && transitionState.isIdle && !transitionState.currentState) {
            geometry.rowBoundsInPopup.clear()
            geometry.popupSizePx = IntSize.Zero
        }
    }

    if ((visible || transitionState.currentState || !transitionState.isIdle) && cachedActions.isNotEmpty()) {
        val colors = OpuixTheme.colors
        val density = LocalDensity.current
        val gapAboveBarPx = with(density) { 12.dp.roundToPx() }
        val edgeMarginPx = with(density) { 8.dp.roundToPx() }
        val popoverShape = RoundedCornerShape(20.dp)
        val itemShape = RoundedCornerShape(12.dp)
        val menuBg = if (colors.isDark) Color(0xFF303030) else Color(0xFFFFFFFF)
        val menuBorder = if (colors.isDark) Color(0xFF404040) else Color(0xFFE8EAE9)
        val dividerColor = if (colors.isDark) Color(0xFF424242) else Color(0xFFEEEEEE)
        val headerColor = if (colors.isDark) Color(0xFF9E9E9C) else Color(0xFF626461)
        val rowTextColor = if (colors.isDark) Color(0xFFF5F5F5) else Color(0xFF141413)
        val rowHighlightBg = if (colors.isDark) Color(0xFF424242) else Color(0xFFE8E8E8)
        val unreadDotColor = Color(0xFF1D7CF4)
        val origin = TransformOrigin(if (cachedTabIndex <= 1) 0.15f else 0.85f, 1f)

        LaunchedEffect(cachedActions.size) {
            geometry.rowBoundsInPopup.keys.retainAll { it in cachedActions.indices }
        }

        val positionProvider = remember(cachedTabIndex, gapAboveBarPx, edgeMarginPx) {
            object : PopupPositionProvider {
                override fun calculatePosition(
                    anchorBounds: IntRect,
                    windowSize: IntSize,
                    layoutDirection: LayoutDirection,
                    popupContentSize: IntSize,
                ): IntOffset {
                    val x = if (cachedTabIndex <= 1) {
                        edgeMarginPx
                    } else {
                        (windowSize.width - popupContentSize.width - edgeMarginPx).coerceAtLeast(edgeMarginPx)
                    }
                    val y = (anchorBounds.top - gapAboveBarPx - popupContentSize.height)
                        .coerceAtLeast(edgeMarginPx)
                    geometry.popupOffsetFromAnchorPx = Offset(
                        x = (x - anchorBounds.left).toFloat(),
                        y = (y - anchorBounds.top).toFloat(),
                    )
                    geometry.popupSizePx = popupContentSize
                    return IntOffset(x = x, y = y)
                }
            }
        }

        Popup(
            popupPositionProvider = positionProvider,
            onDismissRequest = onDismissRequest,
            properties = PopupProperties(
                focusable = !isLongPressDragActive,
                dismissOnBackPress = true,
                dismissOnClickOutside = !isLongPressDragActive,
            ),
        ) {
            AnimatedVisibility(
                visibleState = transitionState,
                enter = OpuixMotion.popoverEnter(origin),
                exit = OpuixMotion.popoverExit(origin),
            ) {
                Column(
                    modifier = Modifier
                        .width(276.dp)
                        .shadow(
                            elevation = if (colors.isDark) 8.dp else 12.dp,
                            shape = popoverShape,
                            ambientColor = colors.shadow,
                            spotColor = colors.shadow,
                        )
                        .clip(popoverShape)
                        .background(menuBg, popoverShape)
                        .border(1.dp, menuBorder, popoverShape)
                        .padding(bottom = 8.dp),
                ) {
                    if (cachedHeaderLabel.isNotBlank()) {
                        Text(
                            text = cachedHeaderLabel,
                            style = OpuixTheme.typography.label.copy(
                                fontSize = 12.sp,
                                fontWeight = OpuixFontWeights.Medium,
                            ),
                            color = headerColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(
                                start = 16.dp,
                                end = 16.dp,
                                top = 12.dp,
                                bottom = 6.dp,
                            ),
                        )
                    } else {
                        Spacer(Modifier.height(8.dp))
                    }

                    cachedActions.forEachIndexed { idx, action ->
                        if (action.dividerBefore) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 4.dp),
                                thickness = 1.dp,
                                startIndent = 16.dp,
                                endIndent = 16.dp,
                                color = dividerColor,
                            )
                        }
                        val rowInteraction = remember(cachedTabIndex, idx) { MutableInteractionSource() }
                        val isPressed by rowInteraction.collectIsPressedAsState()
                        val isHovered by rowInteraction.collectIsHoveredAsState()
                        val isDragHovered = dragHoveredIndex == idx
                        val rowBg by animateColorAsState(
                            targetValue = if (isDragHovered || isPressed || isHovered) {
                                rowHighlightBg
                            } else {
                                Color.Transparent
                            },
                            animationSpec = tween(100, easing = OpuixMotion.EaseOut),
                            label = "navQuickActionRowBg",
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp)
                                .defaultMinSize(minHeight = 48.dp)
                                .onGloballyPositioned { coords ->
                                    val top = coords.positionInRoot().y
                                    geometry.rowBoundsInPopup[idx] = top to (top + coords.size.height)
                                }
                                .clip(itemShape)
                                .background(rowBg, itemShape)
                                .hoverable(interactionSource = rowInteraction)
                                .clickable(
                                    interactionSource = rowInteraction,
                                    indication = null,
                                    role = Role.Button,
                                    onClick = { onActionClick(action) },
                                ),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (action.icon != null) {
                                    Icon(
                                        imageVector = action.icon,
                                        contentDescription = null,
                                        size = 18.dp,
                                        tint = rowTextColor,
                                    )
                                    Spacer(Modifier.width(14.dp))
                                }
                                Text(
                                    text = action.label,
                                    style = OpuixTheme.typography.bodyMedium.copy(
                                        fontSize = 15.sp,
                                    ),
                                    color = rowTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                if (action.showUnreadDot) {
                                    Spacer(Modifier.width(10.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(OpuixTheme.shapes.circle)
                                            .background(unreadDotColor, OpuixTheme.shapes.circle),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Unclipped black capsule tooltip pill (`32dp` tall, `RoundedCornerShape(50)`, NO arrow)
 * floating `19dp` above the moving bottom-bar pill with `110ms` fade + `+6dp -> 0dp` micro-lift
 * and smooth `animateContentSize` width morphing across tab labels.
 */
@Composable
private fun TabScrubTooltipPopup(
    visible: Boolean,
    label: String,
    barLeftInWindowPx: Float,
    pillCenterXPxProvider: () -> Float,
    pillHeightPx: Int,
) {
    var displayedLabel by remember { mutableStateOf(label) }
    var displayedCenterX by remember { mutableFloatStateOf(0f) }
    if (visible && label.isNotEmpty()) {
        displayedLabel = label
    }

    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(
            durationMillis = 110,
            easing = if (visible) OpuixMotion.EaseOut else OpuixMotion.EaseExit,
        ),
        label = "tabScrubTooltipProgress",
    )
    if (!visible && progress <= 0.005f) return
    if (displayedLabel.isEmpty()) return

    val colors = OpuixTheme.colors
    val density = LocalDensity.current
    val gapAbovePillPx = with(density) { 19.dp.roundToPx() }
    val bottomLiftBufferPx = with(density) { 8.dp.roundToPx() }
    val edgeMarginPx = with(density) { 12.dp.roundToPx() }
    val liftDistancePx = with(density) { 6.dp.toPx() }
    val tooltipBg = if (colors.isDark) Color(0xFFF5F5F2) else Color(0xFF141413)
    val tooltipFg = if (colors.isDark) Color(0xFF141413) else Color(0xFFFFFFFF)

    val positionProvider = remember(pillHeightPx, gapAbovePillPx, bottomLiftBufferPx) {
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize,
            ): IntOffset {
                val pillTopY = anchorBounds.top + ((anchorBounds.height - pillHeightPx) / 2).coerceAtLeast(0)
                val y = (pillTopY - gapAbovePillPx + bottomLiftBufferPx - popupContentSize.height)
                    .coerceAtLeast(0)
                return IntOffset(x = 0, y = y)
            }
        }
    }

    Popup(
        popupPositionProvider = positionProvider,
        properties = PopupProperties(
            focusable = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
        ),
    ) {
        Layout(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(bottom = 8.dp),
            content = {
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            translationY = if (visible) (1f - progress) * liftDistancePx else 0f
                            alpha = progress
                        }
                        .heightIn(min = 32.dp)
                        .clip(RoundedCornerShape(50))
                        .background(tooltipBg, RoundedCornerShape(50))
                        .animateContentSize(
                            animationSpec = tween(120, easing = OpuixMotion.EaseOut),
                        )
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = displayedLabel,
                        style = OpuixTheme.typography.bodySmall.copy(
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 18.sp,
                        ),
                        color = tooltipFg,
                        maxLines = 1,
                    )
                }
            },
        ) { measurables, constraints ->
            val loose = constraints.copy(minWidth = 0, minHeight = 0)
            val placeable = measurables[0].measure(loose)
            val w = constraints.maxWidth
            val h = constraints.maxHeight
            val liveCenter = if (visible) {
                pillCenterXPxProvider().also { displayedCenterX = it }
            } else {
                displayedCenterX
            }
            val centerX = (barLeftInWindowPx + liveCenter).roundToInt()
            val maxLeft = (w - placeable.width - edgeMarginPx).coerceAtLeast(edgeMarginPx)
            val x = (centerX - placeable.width / 2).coerceIn(edgeMarginPx, maxLeft)
            val y = (h - placeable.height).coerceAtLeast(0)
            layout(w, h) {
                placeable.placeRelative(x, y)
            }
        }
    }
}

private fun applyTabRubberBand(rawPos: Float, maxIdx: Int): Float {
    val maxF = maxIdx.toFloat()
    val maxOver = 0.22f
    val decay = 0.34f
    return when {
        rawPos < 0f -> -maxOver * (1f - exp(rawPos / decay))
        rawPos > maxF -> maxF + maxOver * (1f - exp(-(rawPos - maxF) / decay))
        else -> rawPos
    }
}

/**
 * Unified zero-latency pointer gesture handler for bottom navigation bars:
 * - Immediate press feedback on frame 0 (`onPressChange`).
 * - Instant `onTapImmediate(index)` on clean pointer-up (zero drag-slop delay).
 * - Seamless horizontal drag on touch slop (`6dp`) OR stationary long-press (`~240ms`) drag
 *   scrubbing across tabs with live velocity tracking, hold-preview escalation (`>= 320ms`
 *   stationary before scrubbing), and outer-bound rubber-band resistance.
 */
@Composable
private fun Modifier.tabUnifiedPointer(
    itemCount: Int,
    cellWidthPx: Float,
    onPressChange: (Int) -> Unit,
    onScrubStart: (startIdx: Int, fromLongPress: Boolean) -> Unit,
    onHoldPreviewStart: (hoverIdx: Int) -> Unit,
    onScrubMove: (posFloat: Float, hoverIdx: Int, vxCellsPerSec: Float) -> Unit,
    onScrubEnd: (targetIdx: Int, velocityCellsPerSec: Float) -> Unit,
    onScrubCancel: () -> Unit,
    onTapImmediate: (Int) -> Unit,
    hasLongPressMenu: (Int) -> Boolean = { false },
    onLongPressMenuOpen: ((tabIdx: Int) -> Unit)? = null,
    onLongPressMenuDrag: ((localPos: Offset) -> Unit)? = null,
    onLongPressMenuRelease: ((localPos: Offset) -> Unit)? = null,
    onLongPressMenuSwitchToScrub: (() -> Unit)? = null,
    onLongPressMenuCancel: (() -> Unit)? = null,
): Modifier {
    if (itemCount <= 0 || cellWidthPx <= 0f) return this
    val currentOnPress by rememberUpdatedState(onPressChange)
    val currentOnScrubStart by rememberUpdatedState(onScrubStart)
    val currentOnHoldPreviewStart by rememberUpdatedState(onHoldPreviewStart)
    val currentOnScrubMove by rememberUpdatedState(onScrubMove)
    val currentOnScrubEnd by rememberUpdatedState(onScrubEnd)
    val currentOnScrubCancel by rememberUpdatedState(onScrubCancel)
    val currentOnTap by rememberUpdatedState(onTapImmediate)
    val currentHasLongPressMenu by rememberUpdatedState(hasLongPressMenu)
    val currentOnLongPressMenuOpen by rememberUpdatedState(onLongPressMenuOpen)
    val currentOnLongPressMenuDrag by rememberUpdatedState(onLongPressMenuDrag)
    val currentOnLongPressMenuRelease by rememberUpdatedState(onLongPressMenuRelease)
    val currentOnLongPressMenuSwitchToScrub by rememberUpdatedState(onLongPressMenuSwitchToScrub)
    val currentOnLongPressMenuCancel by rememberUpdatedState(onLongPressMenuCancel)
    val density = LocalDensity.current
    val slopPx = with(density) { 6.dp.toPx() }
    val horizontalSwitchSlopPx = with(density) { 16.dp.toPx() }
    val bottomBarDragMarginPx = with(density) { 8.dp.toPx() }
    val cancelDragAbovePx = with(density) { 56.dp.toPx() }
    val cancelDragBelowPx = with(density) { 40.dp.toPx() }
    val tapBoundsPadPx = with(density) { 18.dp.toPx() }

    return this.pointerInput(itemCount, cellWidthPx) {
        val scrubLongPressMs = 240L
        val menuLongPressMs = 400L
        val holdPreviewMs = 320L
        val maxIdx = itemCount - 1
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val downIdx = (down.position.x / cellWidthPx).toInt().coerceIn(0, maxIdx)
            val downTime = down.uptimeMillis
            val tabHasMenu = currentHasLongPressMenu(downIdx)
            val longPressMs = if (tabHasMenu) menuLongPressMs else scrubLongPressMs
            var lastEventTime = downTime
            currentOnPress(downIdx)

            val velocityTracker = VelocityTracker()
            velocityTracker.addPosition(down.uptimeMillis, down.position)
            var scrubbing = false
            var holdPreview = false
            var menuOpen = false
            var movedBeyondSlop = false
            var lastPosFloat = downIdx.toFloat()
            var lastHoverIdx = downIdx
            var finishedCleanly = false

            try {
                while (true) {
                    val event = when {
                        !scrubbing && !menuOpen && !movedBeyondSlop -> {
                            val remaining = (longPressMs - (lastEventTime - downTime)).coerceAtLeast(1L)
                            withTimeoutOrNull(remaining) { awaitPointerEvent() }
                        }
                        scrubbing && !holdPreview && !movedBeyondSlop -> {
                            val remaining = (holdPreviewMs - (lastEventTime - downTime)).coerceAtLeast(1L)
                            withTimeoutOrNull(remaining) { awaitPointerEvent() }
                        }
                        else -> awaitPointerEvent()
                    }

                    if (event == null) {
                        if (!scrubbing && !menuOpen && !movedBeyondSlop) {
                            lastEventTime = downTime + longPressMs
                            if (tabHasMenu) {
                                menuOpen = true
                                currentOnLongPressMenuOpen?.invoke(downIdx)
                            } else {
                                scrubbing = true
                                currentOnScrubStart(downIdx, true)
                            }
                        } else if (scrubbing && !holdPreview && !movedBeyondSlop) {
                            holdPreview = true
                            lastEventTime = downTime + holdPreviewMs
                            currentOnHoldPreviewStart(lastHoverIdx)
                        }
                        continue
                    }

                    val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull()
                    if (change == null) {
                        currentOnPress(-1)
                        finishedCleanly = true
                        if (menuOpen) {
                            currentOnLongPressMenuCancel?.invoke()
                        } else if (scrubbing) {
                            currentOnScrubCancel()
                        }
                        break
                    }

                    lastEventTime = change.uptimeMillis
                    velocityTracker.addPosition(change.uptimeMillis, change.position)

                    if (!change.pressed) {
                        currentOnPress(-1)
                        finishedCleanly = true
                        when {
                            menuOpen -> {
                                change.consume()
                                currentOnLongPressMenuRelease?.invoke(change.position)
                            }
                            scrubbing -> {
                                change.consume()
                                if (change.position.y < -cancelDragAbovePx || change.position.y > size.height + cancelDragBelowPx) {
                                    currentOnScrubCancel()
                                } else {
                                    val vx = velocityTracker.calculateVelocity().x / cellWidthPx
                                    val elapsedMs = change.uptimeMillis - downTime
                                    val targetIdx = if (elapsedMs >= 115L) {
                                        lastHoverIdx.coerceIn(0, maxIdx)
                                    } else {
                                        val clampedLast = lastPosFloat.coerceIn(0f, maxIdx.toFloat())
                                        (clampedLast + (vx * 0.018f).coerceIn(-0.45f, 0.45f))
                                            .roundToInt()
                                            .coerceIn(0, maxIdx)
                                    }
                                    currentOnScrubEnd(targetIdx, vx)
                                }
                            }
                            else -> {
                                if (
                                    !movedBeyondSlop &&
                                    change.position.x in -tapBoundsPadPx..(size.width + tapBoundsPadPx) &&
                                    change.position.y in -tapBoundsPadPx..(size.height + tapBoundsPadPx)
                                ) {
                                    val upIdx = (change.position.x / cellWidthPx).toInt().coerceIn(0, maxIdx)
                                    currentOnTap(upIdx)
                                }
                            }
                        }
                        break
                    }

                    val dx = abs(change.position.x - down.position.x)
                    val dy = abs(change.position.y - down.position.y)
                    val elapsed = change.uptimeMillis - downTime
                    if (dx > slopPx || dy > slopPx * 2f) {
                        movedBeyondSlop = true
                    }

                    if (menuOpen) {
                        change.consume()
                        if (change.position.y >= -bottomBarDragMarginPx && dx > horizontalSwitchSlopPx) {
                            menuOpen = false
                            currentOnLongPressMenuSwitchToScrub?.invoke()
                            scrubbing = true
                            movedBeyondSlop = true
                            currentOnScrubStart(downIdx, false)
                            val rawPosFloat = (change.position.x / cellWidthPx) - 0.5f
                            val hoverIdx = (change.position.x / cellWidthPx).toInt().coerceIn(0, maxIdx)
                            val vx = velocityTracker.calculateVelocity().x / cellWidthPx
                            lastPosFloat = rawPosFloat
                            lastHoverIdx = hoverIdx
                            currentOnPress(hoverIdx)
                            currentOnScrubMove(rawPosFloat, hoverIdx, vx)
                        } else {
                            currentOnLongPressMenuDrag?.invoke(change.position)
                        }
                        continue
                    }

                    if (!scrubbing) {
                        if (dx > slopPx) {
                            scrubbing = true
                            currentOnScrubStart(downIdx, false)
                        } else if (elapsed >= longPressMs && !movedBeyondSlop) {
                            if (tabHasMenu) {
                                menuOpen = true
                                currentOnLongPressMenuOpen?.invoke(downIdx)
                                change.consume()
                                continue
                            } else {
                                scrubbing = true
                                currentOnScrubStart(downIdx, true)
                            }
                        }
                    }

                    if (scrubbing && !holdPreview && !movedBeyondSlop && elapsed >= holdPreviewMs) {
                        holdPreview = true
                        currentOnHoldPreviewStart(lastHoverIdx)
                    }

                    if (scrubbing) {
                        change.consume()
                        if (change.position.y < -cancelDragAbovePx || change.position.y > size.height + cancelDragBelowPx) {
                            scrubbing = false
                            finishedCleanly = true
                            currentOnPress(-1)
                            currentOnScrubCancel()
                            break
                        }
                        if (movedBeyondSlop) {
                            val rawPosFloat = (change.position.x / cellWidthPx) - 0.5f
                            val hoverIdx = (change.position.x / cellWidthPx).toInt().coerceIn(0, maxIdx)
                            val vx = velocityTracker.calculateVelocity().x / cellWidthPx
                            lastPosFloat = rawPosFloat
                            lastHoverIdx = hoverIdx
                            currentOnPress(hoverIdx)
                            currentOnScrubMove(rawPosFloat, hoverIdx, vx)
                        }
                    }
                }
            } finally {
                if (!finishedCleanly) {
                    currentOnPress(-1)
                    if (menuOpen) {
                        currentOnLongPressMenuCancel?.invoke()
                    } else if (scrubbing) {
                        currentOnScrubCancel()
                    }
                }
            }
        }
    }
}

@Composable
private fun TabDotBadge(visible: Boolean) {
    val colors = OpuixTheme.colors
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(OpuixMotion.springSlowEffects()) +
            scaleIn(OpuixMotion.springSlowEffects(), initialScale = 0.4f),
        exit = fadeOut(OpuixMotion.springSlowEffects()) +
            scaleOut(OpuixMotion.springSlowEffects(), targetScale = 0.4f),
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(OpuixTheme.shapes.circle)
                .background(colors.accent),
        )
    }
}
