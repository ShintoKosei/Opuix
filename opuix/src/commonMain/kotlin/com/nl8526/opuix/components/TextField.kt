package com.nl8526.opuix.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.nl8526.opuix.icons.OpuixIcons
import com.nl8526.opuix.theme.OpuixMotion
import com.nl8526.opuix.theme.OpuixTheme

internal fun opuixFocusRingBlue(isDark: Boolean): Color =
    if (isDark) Color(0xFF5B9BF8) else Color(0xFF3A83D2)

internal val OpuixFieldCornerShape = RoundedCornerShape(15.dp)
internal val OpuixFocusBorderWidth = 1.75.dp

/**
 * Hairline-bordered warm surface text input (`15.dp` corner radius) with
 * `12dp x 14dp` inner padding, `4dp` label/supporting gap, and `200ms EaseOut` animated
 * blue focus ring (`#5B9BF8` dark / `#3A83D2` light, `1.75.dp` width) with zero underline.
 */
@Composable
fun TextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "",
    helperText: String? = null,
    errorText: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 6,
    useAccentFocus: Boolean = false,
    clearable: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val colors = OpuixTheme.colors
    val typography = OpuixTheme.typography
    val spacing = OpuixTheme.spacing
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isError = !errorText.isNullOrBlank()

    val activeFocusColor = if (useAccentFocus) colors.accent else opuixFocusRingBlue(colors.isDark)
    val targetBorderColor = when {
        !enabled -> colors.borderSubtle
        isError -> colors.error
        isFocused -> activeFocusColor
        else -> colors.border
    }
    val targetBorderWidth = if (isFocused || isError) OpuixFocusBorderWidth else spacing.hairline

    val borderColor by animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = tween(OpuixMotion.DurationOverlay, easing = OpuixMotion.EaseOut),
        label = "OpuixAnimatedBorder",
    )
    val borderWidth by animateDpAsState(
        targetValue = targetBorderWidth,
        animationSpec = tween(OpuixMotion.DurationOverlay, easing = OpuixMotion.EaseOut),
        label = "OpuixAnimatedBorderWidth",
    )

    val labelColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.textDisabled
            isError -> colors.error
            isFocused -> activeFocusColor
            else -> colors.textSecondary
        },
        animationSpec = tween(OpuixMotion.DurationOverlay, easing = OpuixMotion.EaseOut),
        label = "OpuixFormFieldLabel",
    )

    val leadingTint by animateColorAsState(
        targetValue = when {
            !enabled -> colors.textDisabled
            isError -> colors.error
            isFocused -> activeFocusColor
            else -> colors.textTertiary
        },
        animationSpec = tween(OpuixMotion.DurationOverlay, easing = OpuixMotion.EaseOut),
        label = "OpuixFormFieldLeading",
    )

    val shape = OpuixFieldCornerShape
    val showClear = clearable && value.isNotEmpty() && enabled && !readOnly

    Column(modifier = modifier.fillMaxWidth()) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = typography.label,
                color = labelColor,
                modifier = Modifier.padding(start = 4.dp, bottom = spacing.fieldSupportingGap),
            )
        }

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            readOnly = readOnly,
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            textStyle = typography.bodyMedium.copy(
                color = if (enabled) colors.textPrimary else colors.textDisabled,
            ),
            cursorBrush = SolidColor(if (isError) colors.error else colors.accent),
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = interactionSource,
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(shape)
                        .background(if (enabled) colors.surface else colors.surfaceAlt, shape)
                        .border(borderWidth, borderColor, shape)
                        .padding(
                            horizontal = spacing.fieldHorizontalPadding,
                            vertical = spacing.fieldVerticalPadding,
                        ),
                    verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
                ) {
                    if (leadingIcon != null) {
                        Icon(
                            imageVector = leadingIcon,
                            size = 20.dp,
                            tint = leadingTint,
                        )
                        Spacer(Modifier.width(10.dp))
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty() && placeholder.isNotEmpty()) {
                            Text(
                                text = placeholder,
                                style = typography.bodyMedium,
                                color = colors.textTertiary,
                            )
                        }
                        innerTextField()
                    }
                    if (showClear) {
                        Spacer(Modifier.width(8.dp))
                        IconButton(
                            icon = OpuixIcons.Close,
                            contentDescription = "Clear",
                            onClick = { onValueChange("") },
                            size = 24.dp,
                            iconSize = 14.dp,
                            containerColor = colors.surfaceSunken,
                            contentColor = colors.textSecondary,
                        )
                    }
                    if (trailingContent != null) {
                        Spacer(Modifier.width(8.dp))
                        trailingContent()
                    }
                }
            },
        )

        val supporting = errorText ?: helperText
        AnimatedVisibility(
            visible = !supporting.isNullOrBlank(),
            enter = fadeIn(tween(OpuixMotion.DurationShort, easing = OpuixMotion.EaseOut)) +
                expandVertically(tween(OpuixMotion.DurationShort, easing = OpuixMotion.EaseOut)),
            exit = fadeOut(tween(OpuixMotion.DurationExitFast, easing = OpuixMotion.EaseExit)) +
                shrinkVertically(tween(OpuixMotion.DurationExitFast, easing = OpuixMotion.EaseExit)),
        ) {
            if (!supporting.isNullOrBlank()) {
                Text(
                    text = supporting,
                    style = typography.bodySmall,
                    color = if (isError) colors.errorText else colors.textTertiary,
                    modifier = Modifier.padding(start = 4.dp, top = spacing.fieldSupportingGap),
                )
            }
        }
    }
}

/**
 * 1000dp pill search bar (46dp height, `surfaceAlt` fill, 20dp search icon).
 */
@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search...",
    enabled: Boolean = true,
    useAccentFocus: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val colors = OpuixTheme.colors
    val typography = OpuixTheme.typography
    val spacing = OpuixTheme.spacing
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val focusRingColor = if (useAccentFocus) colors.accent else opuixFocusRingBlue(colors.isDark)
    val borderColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.borderSubtle
            isFocused -> focusRingColor
            else -> colors.borderStrong.copy(alpha = 0f)
        },
        animationSpec = tween(OpuixMotion.DurationOverlay, easing = OpuixMotion.EaseOut),
        label = "SearchBarBorder",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isFocused) OpuixFocusBorderWidth else spacing.hairline,
        animationSpec = tween(OpuixMotion.DurationOverlay, easing = OpuixMotion.EaseOut),
        label = "SearchBarBorderWidth",
    )

    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        enabled = enabled,
        singleLine = true,
        textStyle = typography.bodyMedium.copy(
            color = if (enabled) colors.textPrimary else colors.textDisabled,
        ),
        cursorBrush = SolidColor(colors.accent),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        interactionSource = interactionSource,
        modifier = modifier.fillMaxWidth(),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(OpuixTheme.shapes.pill)
                    .background(colors.surfaceAlt, OpuixTheme.shapes.pill)
                    .border(borderWidth, borderColor, OpuixTheme.shapes.pill)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = OpuixIcons.Search,
                    size = 20.dp,
                    tint = if (isFocused && useAccentFocus) colors.accent else colors.textTertiary,
                )
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = typography.bodyMedium,
                            color = colors.textTertiary,
                        )
                    }
                    innerTextField()
                }
                if (query.isNotEmpty() && enabled) {
                    IconButton(
                        icon = OpuixIcons.Close,
                        contentDescription = "Clear search",
                        onClick = { onQueryChange("") },
                        size = 28.dp,
                        iconSize = 15.dp,
                        containerColor = colors.surfaceSunken,
                        contentColor = colors.textSecondary,
                    )
                }
            }
        },
    )
}

/**
 * Multi-line bordered text area (`15.dp` radius, `#5B9BF8`/`#3A83D2` `1.75.dp` focus ring,
 * top-start alignment, scrollable when overflowing). Supports caller `Modifier.weight(1f)`
 * for full-height content editors such as "Add text content".
 */
@Composable
fun OpuixExpandingTextArea(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
) {
    val colors = OpuixTheme.colors
    val typography = OpuixTheme.typography
    val spacing = OpuixTheme.spacing
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val focusColor = opuixFocusRingBlue(colors.isDark)
    val scrollState = rememberScrollState()

    val borderColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.borderSubtle
            isFocused -> focusColor
            else -> colors.border
        },
        animationSpec = tween(OpuixMotion.DurationOverlay, easing = OpuixMotion.EaseOut),
        label = "OpuixExpandingTextAreaBorder",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isFocused) OpuixFocusBorderWidth else spacing.hairline,
        animationSpec = tween(OpuixMotion.DurationOverlay, easing = OpuixMotion.EaseOut),
        label = "OpuixExpandingTextAreaBorderWidth",
    )

    val containerBg = if (enabled) colors.surface else colors.surfaceAlt

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 140.dp)
            .clip(OpuixFieldCornerShape)
            .background(containerBg, OpuixFieldCornerShape)
            .border(borderWidth, borderColor, OpuixFieldCornerShape),
    ) {
        val boundedHeight = constraints.hasBoundedHeight
        val innerScrollModifier = if (boundedHeight) {
            Modifier
                .fillMaxSize()
                .opuixScrollEdgeFade(
                    scrollState = scrollState,
                    topFadeHeight = 14.dp,
                    bottomFadeHeight = 16.dp,
                )
                .verticalScroll(scrollState)
        } else {
            Modifier.fillMaxWidth()
        }
        val fieldMinHeight = if (boundedHeight) {
            (maxHeight - 28.dp).coerceAtLeast(112.dp)
        } else {
            112.dp
        }

        Box(
            modifier = innerScrollModifier.padding(horizontal = 14.dp, vertical = 14.dp),
            contentAlignment = Alignment.TopStart,
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                singleLine = false,
                textStyle = typography.bodyMedium.copy(
                    color = if (enabled) colors.textPrimary else colors.textDisabled,
                ),
                cursorBrush = SolidColor(focusColor),
                interactionSource = interactionSource,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = fieldMinHeight),
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.TopStart,
                    ) {
                        if (value.isEmpty() && placeholder.isNotEmpty()) {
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

/**
 * `48.dp` capsule search field (`24.dp` corner radius) with leading [OpuixIcons.Search],
 * clean [BasicTextField], blue focus ring (`#5B9BF8`/`#3A83D2`, `1.75.dp`), and trailing
 * clear `✕` icon when non-empty.
 */
@Composable
fun OpuixSearchCapsuleField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search",
    onClear: (() -> Unit)? = null,
) {
    val colors = OpuixTheme.colors
    val typography = OpuixTheme.typography
    val spacing = OpuixTheme.spacing
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val focusColor = opuixFocusRingBlue(colors.isDark)
    val capsuleShape = RoundedCornerShape(24.dp)

    val borderColor by animateColorAsState(
        targetValue = if (isFocused) focusColor else colors.borderSubtle,
        animationSpec = tween(OpuixMotion.DurationOverlay, easing = OpuixMotion.EaseOut),
        label = "OpuixSearchCapsuleBorder",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isFocused) OpuixFocusBorderWidth else spacing.hairline,
        animationSpec = tween(OpuixMotion.DurationOverlay, easing = OpuixMotion.EaseOut),
        label = "OpuixSearchCapsuleBorderWidth",
    )
    val leadingTint by animateColorAsState(
        targetValue = if (isFocused) focusColor else colors.textTertiary,
        animationSpec = tween(OpuixMotion.DurationOverlay, easing = OpuixMotion.EaseOut),
        label = "OpuixSearchCapsuleLeading",
    )

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = typography.bodyMedium.copy(color = colors.textPrimary),
        cursorBrush = SolidColor(focusColor),
        interactionSource = interactionSource,
        modifier = modifier.fillMaxWidth(),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(capsuleShape)
                    .background(colors.surfaceControl, capsuleShape)
                    .border(borderWidth, borderColor, capsuleShape)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = OpuixIcons.Search,
                    size = 20.dp,
                    tint = leadingTint,
                )
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (value.isEmpty() && placeholder.isNotEmpty()) {
                        Text(
                            text = placeholder,
                            style = typography.bodyMedium,
                            color = colors.textTertiary,
                        )
                    }
                    innerTextField()
                }
                if (value.isNotEmpty()) {
                    IconButton(
                        icon = OpuixIcons.Close,
                        contentDescription = "Clear search",
                        onClick = {
                            onValueChange("")
                            onClear?.invoke()
                        },
                        size = 28.dp,
                        iconSize = 15.dp,
                        containerColor = colors.surfaceSunken,
                        contentColor = colors.textSecondary,
                    )
                }
            }
        },
    )
}
