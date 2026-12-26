package com.nl8526.opuix.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nl8526.opuix.theme.LocalOpuixContentColor
import com.nl8526.opuix.theme.OpuixFontWeights
import com.nl8526.opuix.theme.OpuixMotion
import com.nl8526.opuix.theme.OpuixShapes
import com.nl8526.opuix.theme.OpuixTheme
import com.nl8526.opuix.theme.OpuixTintIndication

@Composable
fun Surface(
    modifier: Modifier = Modifier,
    shape: Shape = OpuixTheme.shapes.md,
    color: Color = OpuixTheme.colors.surface,
    contentColor: Color = OpuixTheme.colors.textPrimary,
    borderWidth: Dp = 0.dp,
    borderColor: Color = Color.Transparent,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    role: Role? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = null,
    content: @Composable () -> Unit,
) {
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val resolvedIndication = indication ?: if (
        color.alpha > 0.5f && color.luminance() < 0.35f && contentColor.luminance() > 0.55f
    ) {
        remember(contentColor) { OpuixTintIndication(contentColor.copy(alpha = 0.18f)) }
    } else {
        LocalIndication.current
    }
    val borderMod = if (borderWidth > 0.dp && borderColor != Color.Transparent) {
        Modifier.border(borderWidth, borderColor, shape)
    } else {
        Modifier
    }
    val clickMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = resolvedInteraction,
            indication = resolvedIndication,
            enabled = enabled,
            role = role,
            onClick = onClick,
        )
    } else {
        Modifier
    }

    CompositionLocalProvider(LocalOpuixContentColor provides contentColor) {
        Box(
            modifier = modifier
                .clip(shape)
                .background(color, shape)
                .then(borderMod)
                .then(clickMod),
            propagateMinConstraints = true,
        ) {
            content()
        }
    }
}

/**
 * Standard 20dp rounded card. Uses a 1dp warm border in light mode and a subtle 15% hairline
 * (or clean tonal contrast when [bordered] is false) in dark mode, with zero elevation bounce.
 */
@Composable
fun Card(
    modifier: Modifier = Modifier,
    shape: Shape = OpuixTheme.shapes.md,
    color: Color = OpuixTheme.colors.surface,
    bordered: Boolean = true,
    padding: PaddingValues = PaddingValues(OpuixTheme.spacing.cardPadding),
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = OpuixTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val interactive = onClick != null && enabled
    val strokeColor = when {
        !bordered -> Color.Transparent
        isPressed && interactive -> colors.borderStrong
        colors.isDark -> colors.borderSubtle
        else -> colors.border
    }
    val cardColor by animateColorAsState(
        targetValue = if (isPressed && interactive && color == colors.surface) colors.surfaceAlt else color,
        animationSpec = OpuixMotion.springFastEffects(),
        label = "CardBg",
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && interactive) 0.985f else 1f,
        animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
        label = "CardScale",
    )
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            },
        shape = shape,
        color = cardColor,
        contentColor = colors.textPrimary,
        borderWidth = if (bordered) OpuixTheme.spacing.hairline else 0.dp,
        borderColor = strokeColor,
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
    ) {
        Column(modifier = Modifier.padding(padding), content = content)
    }
}

/**
 * Grouped settings / preference container with optional 11sp section header and 13sp footer caption.
 */
@Composable
fun CardGroup(
    modifier: Modifier = Modifier,
    title: String? = null,
    footer: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = OpuixTheme.colors
    val typography = OpuixTheme.typography
    Column(modifier = modifier.fillMaxWidth()) {
        if (!title.isNullOrBlank()) {
            Text(
                text = title.uppercase(),
                style = typography.label,
                color = colors.textTertiary,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
            )
        }
        Card(
            padding = PaddingValues(vertical = 4.dp),
            content = content,
        )
        if (!footer.isNullOrBlank()) {
            Text(
                text = footer,
                style = typography.bodySmall,
                color = colors.textTertiary,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
            )
        }
    }
}

enum class SegmentedItemPosition {
    Single,
    First,
    Middle,
    Last,
}

fun OpuixShapes.forSegmentedPosition(position: SegmentedItemPosition): RoundedCornerShape =
    when (position) {
        SegmentedItemPosition.Single -> segmentedSingle
        SegmentedItemPosition.First -> segmentedFirst
        SegmentedItemPosition.Middle -> segmentedMiddle
        SegmentedItemPosition.Last -> segmentedLast
    }

/**
 * Segmented settings card group: borderless & shadowless `#FFFFFF` / `#1A1A19` rows separated by
 * `2dp` gaps showing the `#EFEFEF` / `#0B0B0B` page background behind (`20dp` outer / `2dp` inner corners).
 */
@Composable
fun SegmentedCardGroup(
    modifier: Modifier = Modifier,
    title: String? = null,
    footer: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = OpuixTheme.colors
    val typography = OpuixTheme.typography
    Column(modifier = modifier.fillMaxWidth()) {
        if (!title.isNullOrBlank()) {
            Text(
                text = title,
                style = typography.bodySmall.copy(fontWeight = OpuixFontWeights.Medium),
                color = colors.textTertiary,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 10.dp),
            )
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(OpuixTheme.spacing.segmentedRowGap),
            content = content,
        )
        if (!footer.isNullOrBlank()) {
            Text(
                text = footer,
                style = typography.bodySmall,
                color = colors.textTertiary,
                modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 8.dp),
            )
        }
    }
}

/**
 * Single borderless, shadowless card segment inside a [SegmentedCardGroup].
 */
@Composable
fun SegmentedCardRow(
    position: SegmentedItemPosition,
    modifier: Modifier = Modifier,
    color: Color = OpuixTheme.colors.surface,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = OpuixTheme.shapes.forSegmentedPosition(position)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = color,
        contentColor = OpuixTheme.colors.textPrimary,
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
    ) {
        Column(content = content)
    }
}

/**
 * Characteristic asymmetric container (`top = 42.dp`, `bottom = 24.dp`) used for hero headers,
 * status cards, and widget frames.
 */
@Composable
fun AsymmetricFrame(
    modifier: Modifier = Modifier,
    color: Color = OpuixTheme.colors.surfaceFrame,
    bordered: Boolean = true,
    padding: PaddingValues = PaddingValues(20.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = OpuixTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = OpuixTheme.shapes.asymmetricFrame,
        color = color,
        borderWidth = if (bordered) 1.dp else 0.dp,
        borderColor = colors.border,
    ) {
        Column(modifier = Modifier.padding(padding), content = content)
    }
}
