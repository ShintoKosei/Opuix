package com.nl8526.opuix.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.nl8526.opuix.theme.OpuixMotion
import com.nl8526.opuix.theme.OpuixTheme
import com.nl8526.opuix.theme.OpuixTintIndication

enum class ButtonVariant {
    /** Solid monochrome inverse pill (`#181818` light / `#F0EFEC` dark) for primary CTAs. */
    Primary,

    /** Brand terracotta `#D97757` (`#BA5B3C` pressed) pill for explicit warm-accent emphasis. */
    Accent,

    /** Warm `surface` pill with 1dp `border`. */
    Secondary,

    /** Transparent pill with subtle tint feedback on press. */
    Ghost,

    /** Solid `error` pill for destructive actions. */
    Destructive,
}

enum class ButtonSize {
    Compact,
    Regular,
    Large,
}

@Composable
fun Button(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Primary,
    size: ButtonSize = ButtonSize.Regular,
    enabled: Boolean = true,
    loading: Boolean = false,
    fullWidth: Boolean = false,
    leadingIcon: ImageVector? = null,
    ghostAccentText: Boolean = false,
    trailingIcon: ImageVector? = null,
    onClickWithOrigin: ((Offset) -> Unit)? = null,
) {
    val colors = OpuixTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val interactive = enabled && !loading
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

    val targetBg = when (variant) {
        ButtonVariant.Primary -> when {
            !enabled -> colors.surfaceInverse.copy(alpha = 0.38f)
            isPressed -> colors.surfaceInverse.copy(alpha = 0.94f)
            else -> colors.surfaceInverse
        }
        ButtonVariant.Accent -> when {
            !enabled -> colors.accent.copy(alpha = 0.38f)
            isPressed -> colors.accentPressed
            else -> colors.accent
        }
        ButtonVariant.Secondary -> when {
            !enabled -> colors.surface.copy(alpha = 0.6f)
            isPressed -> colors.surfaceAlt
            else -> colors.surface
        }
        ButtonVariant.Ghost -> when {
            !enabled -> Color.Transparent
            isPressed -> colors.surfacePill
            else -> Color.Transparent
        }
        ButtonVariant.Destructive -> when {
            !enabled -> colors.error.copy(alpha = 0.38f)
            isPressed -> colors.errorText
            else -> colors.error
        }
    }

    val contentColor = when (variant) {
        ButtonVariant.Primary ->
            if (enabled) colors.textOnInverse else colors.textOnInverse.copy(alpha = 0.72f)
        ButtonVariant.Accent, ButtonVariant.Destructive ->
            if (enabled) colors.textOnAccent else colors.textOnAccent.copy(alpha = 0.75f)
        ButtonVariant.Secondary ->
            if (enabled) colors.textPrimary else colors.textDisabled
        ButtonVariant.Ghost -> when {
            !enabled -> colors.textDisabled
            ghostAccentText -> colors.accent
            else -> colors.textPrimary
        }
    }

    val targetBorderColor = when (variant) {
        ButtonVariant.Secondary -> when {
            !enabled -> colors.borderSubtle
            isPressed -> colors.borderStrong
            else -> colors.border
        }
        else -> Color.Transparent
    }

    val animatedBg by animateColorAsState(
        targetValue = targetBg,
        animationSpec = OpuixMotion.springFastEffects(),
        label = "ButtonBg",
    )
    val animatedBorder by animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = OpuixMotion.springFastEffects(),
        label = "ButtonBorder",
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && interactive) 0.97f else 1f,
        animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
        label = "ButtonScale",
    )
    val pressAlpha by animateFloatAsState(
        targetValue = if (isPressed && interactive) 0.92f else 1f,
        animationSpec = OpuixMotion.springFastEffects(OpuixMotion.FineVisibilityThreshold),
        label = "ButtonAlpha",
    )

    val height = when (size) {
        ButtonSize.Compact -> 40.dp
        ButtonSize.Regular -> OpuixTheme.spacing.buttonHeight
        ButtonSize.Large -> OpuixTheme.spacing.buttonHeightLarge
    }

    val horizontalPadding = when (variant) {
        ButtonVariant.Primary, ButtonVariant.Accent, ButtonVariant.Destructive -> 24.dp
        ButtonVariant.Secondary -> 20.dp
        ButtonVariant.Ghost -> 16.dp
    }
    val iconSize = if (size == ButtonSize.Compact) 16.dp else 18.dp

    val rippleAlpha = when (variant) {
        ButtonVariant.Primary, ButtonVariant.Accent, ButtonVariant.Destructive -> 0.20f
        ButtonVariant.Secondary, ButtonVariant.Ghost -> 0.10f
    }
    val buttonIndication = remember(contentColor, rippleAlpha) {
        OpuixTintIndication(contentColor.copy(alpha = rippleAlpha))
    }

    Surface(
        modifier = modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
            .height(height)
            .defaultMinSize(minWidth = OpuixTheme.spacing.minTouchTarget)
            .onGloballyPositioned { coords ->
                boxOriginInRoot = coords.positionInRoot()
                boxSize = coords.size
            }
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                alpha = pressAlpha
            },
        shape = OpuixTheme.shapes.pill,
        color = animatedBg,
        contentColor = contentColor,
        borderWidth = if (variant == ButtonVariant.Secondary) 1.dp else 0.dp,
        borderColor = animatedBorder,
        onClick = {
            if (onClickWithOrigin != null) {
                val tapLocal = lastPressLocal ?: Offset(boxSize.width / 2f, boxSize.height / 2f)
                onClickWithOrigin(boxOriginInRoot + tapLocal)
            } else {
                onClick()
            }
        },
        enabled = interactive,
        role = Role.Button,
        interactionSource = interactionSource,
        indication = buttonIndication,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = horizontalPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (loading) {
                LoadingSpinner(
                    size = iconSize,
                    strokeWidth = 2.dp,
                    color = contentColor,
                )
                Spacer(Modifier.width(8.dp))
            } else if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    size = iconSize,
                    tint = contentColor,
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = OpuixTheme.typography.button,
                color = contentColor,
                maxLines = 1,
            )
            if (!loading && trailingIcon != null) {
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = trailingIcon,
                    size = iconSize,
                    tint = contentColor,
                )
            }
        }
    }
}

@Composable
fun IconButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    size: Dp = 48.dp,
    iconSize: Dp = 22.dp,
    containerColor: Color = Color.Transparent,
    contentColor: Color = OpuixTheme.colors.textSecondary,
    bordered: Boolean = false,
    enabled: Boolean = true,
) {
    val colors = OpuixTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val resolvedBg by animateColorAsState(
        targetValue = when {
            !enabled -> containerColor.copy(alpha = containerColor.alpha * 0.6f)
            isPressed && containerColor == Color.Transparent -> colors.surfacePill
            isPressed -> containerColor.copy(alpha = (containerColor.alpha * 0.85f).coerceAtLeast(0.75f))
            else -> containerColor
        },
        animationSpec = OpuixMotion.springFastEffects(),
        label = "IconButtonBg",
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.92f else 1f,
        animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
        label = "IconButtonScale",
    )

    Surface(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            },
        shape = OpuixTheme.shapes.circle,
        color = resolvedBg,
        contentColor = if (enabled) contentColor else colors.textDisabled,
        borderWidth = if (bordered) 1.dp else 0.dp,
        borderColor = if (bordered) {
            if (isPressed && enabled) colors.borderStrong else colors.border
        } else {
            Color.Transparent
        },
        onClick = onClick,
        enabled = enabled,
        role = Role.Button,
        interactionSource = interactionSource,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                size = iconSize,
                tint = if (enabled) contentColor else colors.textDisabled,
            )
        }
    }
}
