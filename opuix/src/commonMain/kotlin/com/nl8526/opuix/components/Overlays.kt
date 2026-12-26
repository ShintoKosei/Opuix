package com.nl8526.opuix.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.mandatorySystemGestures
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.zIndex
import com.nl8526.opuix.platform.OpuixBackHandler
import com.nl8526.opuix.theme.OpuixFontWeights
import com.nl8526.opuix.theme.OpuixMotion
import com.nl8526.opuix.theme.OpuixTheme
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

internal class OverlayPortalEntry(
    val key: String,
    val content: @Composable () -> Unit,
)

@Stable
internal class OpuixOverlayPortalState {
    private var nextId = 0L
    val entries = mutableStateListOf<OverlayPortalEntry>()

    fun allocateKey(prefix: String): String {
        nextId += 1L
        return "${prefix}_$nextId"
    }

    fun register(entry: OverlayPortalEntry) {
        entries.removeAll { it.key == entry.key }
        entries.add(entry)
    }

    fun unregister(key: String) {
        entries.removeAll { it.key == key }
    }
}

internal val LocalOpuixOverlayPortal = staticCompositionLocalOf<OpuixOverlayPortalState?> { null }

/**
 * Root edge-to-edge overlay portal mounted inside [OpuixTheme] so [SuperDialog] and
 * [SuperBottomSheet] dim 100% of the physical window including the status bar and gesture bar.
 */
@Composable
internal fun OpuixOverlayHost(content: @Composable () -> Unit) {
    if (LocalOpuixOverlayPortal.current != null) {
        content()
        return
    }
    val portal = remember { OpuixOverlayPortalState() }
    CompositionLocalProvider(LocalOpuixOverlayPortal provides portal) {
        Box(modifier = Modifier.fillMaxSize()) {
            content()
            if (portal.entries.isNotEmpty()) {
                Box(modifier = Modifier.fillMaxSize().zIndex(100f)) {
                    portal.entries.forEach { entry ->
                        key(entry.key) {
                            entry.content()
                        }
                    }
                }
            }
        }
    }
}

/**
 * Modal dialog (`28.dp` radius, `24.dp` padding, IME-aware shifting, equal-width `46.dp`
 * stadium action pills when [equalWidthActions] is `true`, and muted disabled confirm state).
 * Uses `rgba(11,11,11,0.33)` scrim (`200ms`) and `100ms EaseExit` `1 -> 0.98` scale exit.
 */
@Composable
fun SuperDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    description: String? = null,
    confirmText: String = "Confirm",
    dismissText: String? = "Cancel",
    destructive: Boolean = false,
    onConfirm: () -> Unit,
    dismissOnBackPress: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    confirmEnabled: Boolean = true,
    equalWidthActions: Boolean = true,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val transitionState = remember { MutableTransitionState(false) }
    transitionState.targetState = visible
    val portal = LocalOpuixOverlayPortal.current
    val isMounted = visible || transitionState.currentState || !transitionState.isIdle
    val currentOnDismissRequest by rememberUpdatedState(onDismissRequest)
    val hostImeBottom = WindowInsets.ime.asPaddingValues().calculateBottomPadding()

    val dialogOverlay: @Composable () -> Unit = {
        val colors = OpuixTheme.colors
        val dialogShape = RoundedCornerShape(28.dp)
        val localImeBottom = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
        val fallbackExtraImeBottom = (hostImeBottom - localImeBottom).coerceAtLeast(0.dp)

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedVisibility(
                visibleState = transitionState,
                enter = OpuixMotion.scrimEnter(),
                exit = OpuixMotion.scrimExit(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.scrim)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                if (visible && dismissOnClickOutside) onDismissRequest()
                            },
                        ),
                )
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .padding(bottom = fallbackExtraImeBottom),
                contentAlignment = Alignment.Center,
            ) {
                val dialogMaxHeight = (maxHeight - 24.dp).coerceAtLeast(180.dp)
                AnimatedVisibility(
                    visibleState = transitionState,
                    enter = OpuixMotion.dialogEnter(),
                    exit = OpuixMotion.dialogExit(),
                ) {
                    Column(
                        modifier = Modifier
                            .padding(horizontal = 24.dp)
                            .widthIn(max = 340.dp)
                            .fillMaxWidth()
                            .heightIn(max = dialogMaxHeight)
                            .shadow(
                                elevation = if (colors.isDark) 4.dp else 12.dp,
                                shape = dialogShape,
                                ambientColor = colors.shadow,
                                spotColor = colors.shadow,
                            )
                            .clip(dialogShape)
                            .background(colors.surface, dialogShape)
                            .border(1.dp, colors.borderSubtle, dialogShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {},
                            )
                            .padding(24.dp),
                    ) {
                        Text(
                            text = title,
                            style = OpuixTheme.typography.headline,
                            color = colors.textPrimary,
                        )
                        if (!description.isNullOrBlank() || content != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f, fill = false),
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    if (!description.isNullOrBlank()) {
                                        Spacer(Modifier.height(10.dp))
                                        Text(
                                            text = description,
                                            style = OpuixTheme.typography.bodyMedium,
                                            color = colors.textSecondary,
                                        )
                                    }
                                    if (content != null) {
                                        Spacer(Modifier.height(16.dp))
                                        content()
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(22.dp))
                        if (equalWidthActions) {
                            val stadiumShape = RoundedCornerShape(23.dp)
                            val cancelBg = if (colors.isDark) Color(0xFF2D2D30) else Color(0xFFF2F1EC)
                            val cancelInteraction = remember { MutableInteractionSource() }
                            val cancelPressed by cancelInteraction.collectIsPressedAsState()
                            val cancelScale by animateFloatAsState(
                                targetValue = if (cancelPressed) 0.97f else 1f,
                                animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
                                label = "dialogCancelScale",
                            )
                            val confirmInteraction = remember { MutableInteractionSource() }
                            val confirmPressed by confirmInteraction.collectIsPressedAsState()
                            val confirmScale by animateFloatAsState(
                                targetValue = if (confirmPressed && confirmEnabled) 0.97f else 1f,
                                animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
                                label = "dialogConfirmScale",
                            )
                            val confirmAlpha by animateFloatAsState(
                                targetValue = if (confirmEnabled) 1f else 0.38f,
                                animationSpec = tween(150, easing = OpuixMotion.EaseOut),
                                label = "dialogConfirmAlpha",
                            )
                            val confirmBg = if (destructive) colors.error else colors.surfaceInverse
                            val confirmFg = if (destructive) colors.textOnAccent else colors.textOnInverse

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (!dismissText.isNullOrBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(46.dp)
                                            .graphicsLayer {
                                                scaleX = cancelScale
                                                scaleY = cancelScale
                                            }
                                            .clip(stadiumShape)
                                            .background(cancelBg, stadiumShape)
                                            .border(1.dp, colors.borderSubtle, stadiumShape)
                                            .clickable(
                                                interactionSource = cancelInteraction,
                                                indication = null,
                                                role = Role.Button,
                                                onClick = onDismissRequest,
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = dismissText,
                                            style = OpuixTheme.typography.button.copy(
                                                fontSize = 15.sp,
                                                fontWeight = OpuixFontWeights.SemiBold,
                                            ),
                                            color = colors.textPrimary,
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .graphicsLayer {
                                            scaleX = confirmScale
                                            scaleY = confirmScale
                                            alpha = confirmAlpha
                                        }
                                        .clip(stadiumShape)
                                        .background(confirmBg, stadiumShape)
                                        .clickable(
                                            interactionSource = confirmInteraction,
                                            indication = null,
                                            enabled = confirmEnabled,
                                            role = Role.Button,
                                            onClick = onConfirm,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = confirmText,
                                        style = OpuixTheme.typography.button.copy(
                                            fontSize = 15.sp,
                                            fontWeight = OpuixFontWeights.SemiBold,
                                        ),
                                        color = confirmFg,
                                    )
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (!dismissText.isNullOrBlank()) {
                                    Button(
                                        text = dismissText,
                                        onClick = onDismissRequest,
                                        variant = ButtonVariant.Ghost,
                                    )
                                }
                                Button(
                                    text = confirmText,
                                    onClick = onConfirm,
                                    enabled = confirmEnabled,
                                    variant = if (destructive) ButtonVariant.Destructive else ButtonVariant.Primary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (portal != null) {
        val entryKey = remember(portal) { portal.allocateKey("super_dialog") }
        val portalContentState = remember { mutableStateOf<@Composable () -> Unit>({}) }
        if (isMounted) {
            portalContentState.value = dialogOverlay
        }
        OpuixBackHandler(enabled = visible && dismissOnBackPress) {
            currentOnDismissRequest()
        }
        DisposableEffect(portal, isMounted) {
            if (isMounted) {
                portal.register(
                    OverlayPortalEntry(key = entryKey) {
                        portalContentState.value.invoke()
                    },
                )
            }
            onDispose {
                portal.unregister(entryKey)
                portalContentState.value = {}
            }
        }
    } else if (isMounted) {
        Popup(
            alignment = Alignment.Center,
            onDismissRequest = onDismissRequest,
            properties = PopupProperties(
                focusable = true,
                clippingEnabled = false,
                dismissOnBackPress = dismissOnBackPress,
                dismissOnClickOutside = dismissOnClickOutside,
            ),
        ) {
            dialogOverlay()
        }
    }
}

/**
 * Input modal dialog wrapping [SuperDialog] with an auto-focused `15.dp`-radius bordered
 * [BasicTextField] featuring the `#5B9BF8` / `#3A83D2` `1.75.dp` focus ring.
 * When [autoSelectAllOnOpen] is `true`, opening automatically highlights `0..value.length`.
 */
@Composable
fun SuperInputDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    value: String,
    onValueChange: (String) -> Unit,
    onConfirm: () -> Unit,
    description: String? = null,
    placeholder: String = "",
    confirmText: String = "Save",
    dismissText: String = "Cancel",
    confirmEnabled: Boolean = true,
    singleLine: Boolean = true,
    autoSelectAllOnOpen: Boolean = singleLine,
    minHeight: Dp = if (singleLine) 52.dp else 136.dp,
) {
    var fieldValue by remember {
        mutableStateOf(
            TextFieldValue(
                text = value,
                selection = if (autoSelectAllOnOpen) {
                    TextRange(0, value.length)
                } else {
                    TextRange(value.length)
                },
            ),
        )
    }

    LaunchedEffect(value) {
        if (fieldValue.text != value) {
            fieldValue = fieldValue.copy(
                text = value,
                selection = TextRange(value.length),
            )
        }
    }

    LaunchedEffect(visible) {
        if (visible) {
            fieldValue = TextFieldValue(
                text = value,
                selection = if (autoSelectAllOnOpen) {
                    TextRange(0, value.length)
                } else {
                    TextRange(value.length)
                },
            )
        }
    }

    SuperDialog(
        visible = visible,
        onDismissRequest = onDismissRequest,
        title = title,
        description = description,
        confirmText = confirmText,
        dismissText = dismissText,
        onConfirm = onConfirm,
        confirmEnabled = confirmEnabled,
        equalWidthActions = true,
    ) {
        val colors = OpuixTheme.colors
        val typography = OpuixTheme.typography
        val focusRequester = remember { FocusRequester() }
        val interactionSource = remember { MutableInteractionSource() }
        val isFocused by interactionSource.collectIsFocusedAsState()
        val focusColor = opuixFocusRingBlue(colors.isDark)
        val fieldBg = if (colors.isDark) Color(0xFF18181A) else Color(0xFFFAFAFA)
        val scrollState = rememberScrollState()

        val borderColor by animateColorAsState(
            targetValue = if (isFocused) focusColor else colors.border,
            animationSpec = tween(OpuixMotion.DurationOverlay, easing = OpuixMotion.EaseOut),
            label = "SuperInputDialogBorder",
        )
        val borderWidth by animateDpAsState(
            targetValue = if (isFocused) OpuixFocusBorderWidth else OpuixTheme.spacing.hairline,
            animationSpec = tween(OpuixMotion.DurationOverlay, easing = OpuixMotion.EaseOut),
            label = "SuperInputDialogBorderWidth",
        )

        LaunchedEffect(visible) {
            if (visible) {
                if (autoSelectAllOnOpen) {
                    fieldValue = fieldValue.copy(selection = TextRange(0, fieldValue.text.length))
                }
                delay(50L)
                runCatching { focusRequester.requestFocus() }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight, max = if (singleLine) 72.dp else 210.dp)
                .clip(OpuixFieldCornerShape)
                .background(fieldBg, OpuixFieldCornerShape)
                .border(borderWidth, borderColor, OpuixFieldCornerShape),
            contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart,
        ) {
            val contentModifier = if (singleLine) {
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            } else {
                Modifier
                    .fillMaxWidth()
                    .opuixScrollEdgeFade(
                        scrollState = scrollState,
                        topFadeHeight = 14.dp,
                        bottomFadeHeight = 16.dp,
                    )
                    .verticalScroll(scrollState)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            }

            Box(
                modifier = contentModifier,
                contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart,
            ) {
                BasicTextField(
                    value = fieldValue,
                    onValueChange = { updated ->
                        fieldValue = updated
                        if (updated.text != value) {
                            onValueChange(updated.text)
                        }
                    },
                    singleLine = singleLine,
                    textStyle = typography.bodyMedium.copy(color = colors.textPrimary),
                    cursorBrush = SolidColor(focusColor),
                    interactionSource = interactionSource,
                    keyboardOptions = if (singleLine) {
                        KeyboardOptions(imeAction = ImeAction.Done)
                    } else {
                        KeyboardOptions.Default
                    },
                    keyboardActions = if (singleLine) {
                        KeyboardActions(
                            onDone = {
                                if (confirmEnabled) onConfirm()
                            },
                        )
                    } else {
                        KeyboardActions.Default
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = (minHeight - 24.dp).coerceAtLeast(24.dp))
                        .focusRequester(focusRequester),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart,
                        ) {
                            if (fieldValue.text.isEmpty() && placeholder.isNotEmpty()) {
                                Text(
                                    text = placeholder,
                                    style = typography.bodyMedium,
                                    color = colors.textTertiary,
                                )
                            }
                            innerTextField()
                        }
                    },
                )
            }
        }
    }
}

/**
 * Modal bottom sheet with `24.dp` standard top corners (or `42.dp` hero corners),
 * `32x4.dp` drag pill, velocity-aware vertical drag-to-dismiss with spring rebound,
 * full-width stacked pill actions, sub-view header crossfade, and full-height opaque
 * slide enter/exit transitions with an [onExitComplete] callback.
 */
@Composable
fun SuperBottomSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String? = null,
    description: String? = null,
    heroTopRadius: Boolean = false,
    primaryActionText: String? = null,
    onPrimaryAction: (() -> Unit)? = null,
    secondaryActionText: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    dismissOnBackPress: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    containerColor: Color = OpuixTheme.colors.surface,
    showDragHandle: Boolean = true,
    centerTitle: Boolean = false,
    headerLeading: (@Composable () -> Unit)? = null,
    topCornerShape: Shape? = null,
    maxHeightFraction: Float = 0.90f,
    topClearance: Dp = 24.dp,
    fillMaxHeight: Boolean = false,
    scrollableContent: Boolean = false,
    onExitComplete: (() -> Unit)? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val transitionState = remember { MutableTransitionState(false) }
    transitionState.targetState = visible
    val density = LocalDensity.current
    val dismissThresholdPx = with(density) { 96.dp.toPx() }
    val dismissVelocityPx = with(density) { 720.dp.toPx() }
    val maxUpwardStretchPx = with(density) { 16.dp.toPx() }
    val dragState = remember { SuperBottomSheetDragState() }
    var wasVisible by remember { mutableStateOf(visible) }
    var lastTitle by remember { mutableStateOf<String?>(null) }
    var lastDescription by remember { mutableStateOf<String?>(null) }
    var lastPrimaryActionText by remember { mutableStateOf<String?>(null) }
    var lastSecondaryActionText by remember { mutableStateOf<String?>(null) }
    var hadPrimaryAction by remember { mutableStateOf(false) }
    if (visible) {
        if (!title.isNullOrBlank()) lastTitle = title
        if (!description.isNullOrBlank()) lastDescription = description
        if (!primaryActionText.isNullOrBlank()) lastPrimaryActionText = primaryActionText
        if (!secondaryActionText.isNullOrBlank()) lastSecondaryActionText = secondaryActionText
        if (onPrimaryAction != null) hadPrimaryAction = true
    }
    val effectiveTitle = if (visible) title else (if (!title.isNullOrBlank()) title else lastTitle)
    val effectiveDescription = if (visible) description else (if (!description.isNullOrBlank()) description else lastDescription)
    val effectivePrimaryActionText = if (visible) {
        primaryActionText
    } else {
        if (!primaryActionText.isNullOrBlank()) primaryActionText else lastPrimaryActionText
    }
    val effectiveSecondaryActionText = if (visible) {
        secondaryActionText
    } else {
        if (!secondaryActionText.isNullOrBlank()) secondaryActionText else lastSecondaryActionText
    }
    val resolvedPrimaryActionText = effectivePrimaryActionText?.takeIf {
        it.isNotBlank() && (onPrimaryAction != null || (!visible && hadPrimaryAction))
    }
    val currentOnDismissRequest by rememberUpdatedState(onDismissRequest)
    val currentOnExitComplete by rememberUpdatedState(onExitComplete)
    val animatedDragOffsetPx by animateFloatAsState(
        targetValue = dragState.dragOffsetPx,
        animationSpec = if (dragState.isDragging || !visible || dragState.dismissedByDrag) {
            snap()
        } else {
            OpuixMotion.springDefaultSpatial(0.5f)
        },
        label = "SheetDragOffset",
    )

    LaunchedEffect(visible) {
        if (visible) {
            wasVisible = true
            dragState.reset()
        }
    }

    LaunchedEffect(visible, transitionState.isIdle, transitionState.currentState) {
        if (visible) {
            wasVisible = true
        } else if (wasVisible && transitionState.isIdle && !transitionState.currentState) {
            currentOnExitComplete?.invoke()
            lastTitle = null
            lastDescription = null
            lastPrimaryActionText = null
            lastSecondaryActionText = null
            hadPrimaryAction = false
            wasVisible = false
        }
    }

    val portal = LocalOpuixOverlayPortal.current
    val isMounted = visible || transitionState.currentState || !transitionState.isIdle
    // Capture insets from the host window because Android Popup windows often report 0.dp
    // for navigationBars / mandatorySystemGestures / ime on edge-to-edge gesture devices.
    val hostNavBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val hostMandatoryBottom = WindowInsets.mandatorySystemGestures.asPaddingValues().calculateBottomPadding()
    val hostImeBottom = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    val hostStatusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    val sheetOverlay: @Composable () -> Unit = {
        SuperBottomSheetOverlay(
            visible = visible,
            transitionState = transitionState,
            dragState = dragState,
            animatedDragOffsetPx = animatedDragOffsetPx,
            dismissThresholdPx = dismissThresholdPx,
            dismissVelocityPx = dismissVelocityPx,
            maxUpwardStretchPx = maxUpwardStretchPx,
            hostNavBarBottom = hostNavBarBottom,
            hostMandatoryBottom = hostMandatoryBottom,
            hostImeBottom = hostImeBottom,
            hostStatusTop = hostStatusTop,
            onDismissRequest = onDismissRequest,
            dismissOnClickOutside = dismissOnClickOutside,
            heroTopRadius = heroTopRadius,
            topCornerShape = topCornerShape,
            containerColor = containerColor,
            showDragHandle = showDragHandle,
            centerTitle = centerTitle,
            headerLeading = headerLeading,
            effectiveTitle = effectiveTitle,
            effectiveDescription = effectiveDescription,
            resolvedPrimaryActionText = resolvedPrimaryActionText,
            onPrimaryAction = onPrimaryAction,
            effectiveSecondaryActionText = effectiveSecondaryActionText,
            onSecondaryAction = onSecondaryAction,
            maxHeightFraction = maxHeightFraction,
            topClearance = topClearance,
            fillMaxHeight = fillMaxHeight,
            scrollableContent = scrollableContent,
            content = content,
        )
    }

    if (portal != null) {
        val entryKey = remember(portal) { portal.allocateKey("super_bottom_sheet") }
        val portalContentState = remember { mutableStateOf<@Composable () -> Unit>({}) }
        if (isMounted) {
            portalContentState.value = sheetOverlay
        }
        OpuixBackHandler(enabled = visible && dismissOnBackPress) {
            currentOnDismissRequest()
        }
        DisposableEffect(portal, isMounted) {
            if (isMounted) {
                portal.register(
                    OverlayPortalEntry(key = entryKey) {
                        portalContentState.value.invoke()
                    },
                )
            }
            onDispose {
                portal.unregister(entryKey)
                portalContentState.value = {}
            }
        }
    } else if (isMounted) {
        Popup(
            alignment = Alignment.BottomCenter,
            onDismissRequest = onDismissRequest,
            properties = PopupProperties(
                focusable = true,
                clippingEnabled = false,
                dismissOnBackPress = dismissOnBackPress,
                dismissOnClickOutside = dismissOnClickOutside,
            ),
        ) {
            sheetOverlay()
        }
    }
}

private class SuperBottomSheetDragState {
    var dragOffsetPx by mutableFloatStateOf(0f)
    var isDragging by mutableStateOf(false)
    var dismissedByDrag by mutableStateOf(false)

    fun reset() {
        dragOffsetPx = 0f
        isDragging = false
        dismissedByDrag = false
    }
}

@Composable
private fun SuperBottomSheetOverlay(
    visible: Boolean,
    transitionState: MutableTransitionState<Boolean>,
    dragState: SuperBottomSheetDragState,
    animatedDragOffsetPx: Float,
    dismissThresholdPx: Float,
    dismissVelocityPx: Float,
    maxUpwardStretchPx: Float,
    hostNavBarBottom: Dp,
    hostMandatoryBottom: Dp,
    hostImeBottom: Dp,
    hostStatusTop: Dp,
    onDismissRequest: () -> Unit,
    dismissOnClickOutside: Boolean,
    heroTopRadius: Boolean,
    topCornerShape: Shape?,
    containerColor: Color,
    showDragHandle: Boolean,
    centerTitle: Boolean,
    headerLeading: (@Composable () -> Unit)?,
    effectiveTitle: String?,
    effectiveDescription: String?,
    resolvedPrimaryActionText: String?,
    onPrimaryAction: (() -> Unit)?,
    effectiveSecondaryActionText: String?,
    onSecondaryAction: (() -> Unit)?,
    maxHeightFraction: Float,
    topClearance: Dp,
    fillMaxHeight: Boolean,
    scrollableContent: Boolean,
    content: (@Composable ColumnScope.() -> Unit)?,
) {
    val colors = OpuixTheme.colors
    val currentVisible by rememberUpdatedState(visible)
    val currentOnDismissRequest by rememberUpdatedState(onDismissRequest)
    val sheetShape = topCornerShape
        ?: if (heroTopRadius) OpuixTheme.shapes.sheetHeroTop else OpuixTheme.shapes.sheetTop
    val effectiveNavBarBottom = maxOf(
        hostNavBarBottom,
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
    )
    val effectiveGestureBottom = maxOf(
        hostMandatoryBottom,
        WindowInsets.mandatorySystemGestures.asPaddingValues().calculateBottomPadding(),
    )
    val effectiveImeBottom = maxOf(
        hostImeBottom,
        WindowInsets.ime.asPaddingValues().calculateBottomPadding(),
    )
    val isImeOpen = effectiveImeBottom > effectiveNavBarBottom + 24.dp
    val sysBottom = maxOf(effectiveNavBarBottom, effectiveGestureBottom)
    val bottomContentPadding = when {
        isImeOpen -> 14.dp
        sysBottom > 0.dp -> sysBottom + 16.dp
        else -> 20.dp
    }
    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visibleState = transitionState,
            enter = OpuixMotion.scrimEnter(),
            exit = OpuixMotion.scrimExit(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val dragOff = animatedDragOffsetPx
                        alpha = if (dragOff > 0f) {
                            (1f - dragOff / (dismissThresholdPx * 2.5f)).coerceIn(0.15f, 1f)
                        } else {
                            1f
                        }
                    }
                    .background(colors.scrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            if (visible && dismissOnClickOutside) onDismissRequest()
                        },
                    ),
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (isImeOpen) effectiveImeBottom else 0.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            val statusTop = maxOf(
                hostStatusTop,
                WindowInsets.statusBars.asPaddingValues().calculateTopPadding(),
            )
            val effectiveTopClearance = if (isImeOpen) maxOf(topClearance, 56.dp) else topClearance
            val sheetMaxHeight = minOf(
                maxHeight * maxHeightFraction.coerceIn(0.35f, 0.96f),
                maxHeight - statusTop - effectiveTopClearance,
            ).coerceAtLeast(180.dp)

            AnimatedVisibility(
                visibleState = transitionState,
                enter = OpuixMotion.sheetEnter(),
                exit = slideOutVertically(
                    animationSpec = tween(
                        durationMillis = 250,
                        easing = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f),
                    ),
                    targetOffsetY = { it },
                ),
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 540.dp)
                        .fillMaxWidth()
                        .then(
                            if (fillMaxHeight) {
                                Modifier.height(sheetMaxHeight)
                            } else {
                                Modifier.heightIn(max = sheetMaxHeight)
                            },
                        )
                        .animateContentSize(
                            animationSpec = spring(dampingRatio = 0.92f, stiffness = 680f),
                        )
                        .offset { IntOffset(0, animatedDragOffsetPx.roundToInt()) }
                        .pointerInput(dismissThresholdPx, dismissVelocityPx) {
                            val velocityTracker = VelocityTracker()
                            detectVerticalDragGestures(
                                onDragStart = {
                                    if (!currentVisible || dragState.dismissedByDrag) return@detectVerticalDragGestures
                                    dragState.isDragging = true
                                    velocityTracker.resetTracking()
                                },
                                onDragEnd = {
                                    if (!currentVisible || dragState.dismissedByDrag) {
                                        dragState.isDragging = false
                                        return@detectVerticalDragGestures
                                    }
                                    dragState.isDragging = false
                                    val velocityY = velocityTracker.calculateVelocity().y
                                    if (dragState.dragOffsetPx > dismissThresholdPx || velocityY > dismissVelocityPx) {
                                        dragState.dismissedByDrag = true
                                        currentOnDismissRequest()
                                    } else {
                                        dragState.dragOffsetPx = 0f
                                    }
                                },
                                onDragCancel = {
                                    dragState.isDragging = false
                                    if (currentVisible && !dragState.dismissedByDrag) {
                                        dragState.dragOffsetPx = 0f
                                    }
                                },
                                onVerticalDrag = { change, dragAmount ->
                                    if (!currentVisible || dragState.dismissedByDrag) return@detectVerticalDragGestures
                                    change.consume()
                                    velocityTracker.addPosition(change.uptimeMillis, change.position)
                                    val next = dragState.dragOffsetPx + dragAmount
                                    dragState.dragOffsetPx = if (next < 0f) {
                                        // Gentle damped upward rubber-band resistance
                                        (next * 0.25f).coerceAtLeast(-maxUpwardStretchPx)
                                    } else {
                                        next
                                    }
                                },
                            )
                        }
                        .clip(sheetShape)
                        .background(containerColor, sheetShape)
                        .then(
                            if (colors.isDark) {
                                Modifier.border(1.dp, colors.borderSubtle, sheetShape)
                            } else {
                                Modifier
                            },
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        )
                        .padding(
                            start = 20.dp,
                            end = 20.dp,
                            top = if (showDragHandle) 8.dp else 18.dp,
                            bottom = bottomContentPadding,
                        ),
                ) {
                    SuperBottomSheetBody(
                        showDragHandle = showDragHandle,
                        headerLeading = headerLeading,
                        centerTitle = centerTitle,
                        effectiveTitle = effectiveTitle,
                        effectiveDescription = effectiveDescription,
                        isImeOpen = isImeOpen,
                        scrollableContent = scrollableContent,
                        fillMaxHeight = fillMaxHeight,
                        content = content,
                        resolvedPrimaryActionText = resolvedPrimaryActionText,
                        onPrimaryAction = onPrimaryAction,
                        effectiveSecondaryActionText = effectiveSecondaryActionText,
                        onSecondaryAction = onSecondaryAction,
                        onDismissRequest = onDismissRequest,
                    )
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.SuperBottomSheetBody(
    showDragHandle: Boolean,
    headerLeading: (@Composable () -> Unit)?,
    centerTitle: Boolean,
    effectiveTitle: String?,
    effectiveDescription: String?,
    isImeOpen: Boolean,
    scrollableContent: Boolean,
    fillMaxHeight: Boolean,
    content: (@Composable ColumnScope.() -> Unit)?,
    resolvedPrimaryActionText: String?,
    onPrimaryAction: (() -> Unit)?,
    effectiveSecondaryActionText: String?,
    onSecondaryAction: (() -> Unit)?,
    onDismissRequest: () -> Unit,
) {
    val colors = OpuixTheme.colors
    if (showDragHandle) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(width = 32.dp, height = 4.dp)
                    .clip(OpuixTheme.shapes.pill)
                    .background(colors.borderStrong),
            )
        }
    }

    if (headerLeading != null || !effectiveTitle.isNullOrBlank()) {
        AnimatedContent(
            targetState = effectiveTitle,
            transitionSpec = {
                fadeIn(tween(160)) togetherWith fadeOut(tween(110))
            },
            label = "sheetHeader",
        ) { animatedTitle ->
            if (headerLeading != null || centerTitle) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = if (!effectiveDescription.isNullOrBlank() || content != null) 8.dp else 0.dp),
                ) {
                    if (headerLeading != null) {
                        Box(modifier = Modifier.align(Alignment.CenterStart)) {
                            headerLeading()
                        }
                    }
                    if (!animatedTitle.isNullOrBlank()) {
                        Text(
                            text = animatedTitle,
                            style = OpuixTheme.typography.headline,
                            color = colors.textPrimary,
                            modifier = Modifier.align(
                                if (centerTitle) Alignment.Center else Alignment.CenterStart,
                            ),
                        )
                    }
                }
            } else if (!animatedTitle.isNullOrBlank()) {
                Text(
                    text = animatedTitle,
                    style = OpuixTheme.typography.headline,
                    color = colors.textPrimary,
                )
            }
        }
    }
    if (!effectiveDescription.isNullOrBlank()) {
        Spacer(Modifier.height(8.dp))
        Text(
            text = effectiveDescription,
            style = OpuixTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )
    }
    if (content != null) {
        Spacer(Modifier.height(if (isImeOpen) 12.dp else 16.dp))
        if (scrollableContent) {
            val bodyScrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = fillMaxHeight)
                    .verticalScroll(bodyScrollState),
            ) {
                content()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = fillMaxHeight),
            ) {
                content()
            }
        }
    }
    if (resolvedPrimaryActionText != null || !effectiveSecondaryActionText.isNullOrBlank()) {
        Spacer(Modifier.height(if (isImeOpen) 16.dp else 22.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (resolvedPrimaryActionText != null) {
                Button(
                    text = resolvedPrimaryActionText,
                    onClick = { onPrimaryAction?.invoke() },
                    variant = ButtonVariant.Primary,
                    fullWidth = true,
                )
            }
            if (!effectiveSecondaryActionText.isNullOrBlank()) {
                Button(
                    text = effectiveSecondaryActionText,
                    onClick = onSecondaryAction ?: onDismissRequest,
                    variant = ButtonVariant.Ghost,
                    fullWidth = true,
                )
            }
        }
    }
}
