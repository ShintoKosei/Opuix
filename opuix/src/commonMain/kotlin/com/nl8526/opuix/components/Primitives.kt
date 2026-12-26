package com.nl8526.opuix.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.nl8526.opuix.theme.LocalOpuixContentColor
import com.nl8526.opuix.theme.OpuixMotion
import com.nl8526.opuix.theme.OpuixTheme
import kotlinx.coroutines.launch

@Composable
fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign = TextAlign.Unspecified,
    lineHeight: TextUnit = TextUnit.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Clip,
    tabularNums: Boolean = false,
    style: TextStyle = OpuixTheme.typography.bodyMedium,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
) {
    val resolvedColor = color.takeOrElse { LocalOpuixContentColor.current }
    val mergedStyle = style.merge(
        TextStyle(
            color = resolvedColor,
            fontSize = fontSize,
            fontWeight = fontWeight,
            textAlign = textAlign,
            lineHeight = lineHeight,
            fontFeatureSettings = if (tabularNums) "tnum" else style.fontFeatureSettings,
        ),
    )
    BasicText(
        text = text,
        modifier = modifier,
        style = mergedStyle,
        onTextLayout = onTextLayout,
        overflow = overflow,
        maxLines = maxLines,
        minLines = minLines,
    )
}

@Composable
fun Text(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    style: TextStyle = OpuixTheme.typography.bodyMedium,
) {
    val resolvedColor = color.takeOrElse { LocalOpuixContentColor.current }
    BasicText(
        text = text,
        modifier = modifier,
        style = style.copy(color = resolvedColor),
        overflow = overflow,
        maxLines = maxLines,
    )
}

@Composable
fun Icon(
    imageVector: ImageVector,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = Color.Unspecified,
) {
    val resolvedTint = tint.takeOrElse { LocalOpuixContentColor.current }
    val painter = rememberVectorPainter(imageVector)
    val semanticsModifier = if (contentDescription != null) {
        Modifier.semantics {
            this.contentDescription = contentDescription
            this.role = Role.Image
        }
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .size(size)
            .then(semanticsModifier)
            .paint(
                painter = painter,
                colorFilter = ColorFilter.tint(resolvedTint),
                contentScale = ContentScale.Fit,
            ),
    )
}

@Composable
fun HorizontalDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = OpuixTheme.spacing.hairline,
    startIndent: Dp = 0.dp,
    endIndent: Dp = 0.dp,
    color: Color = OpuixTheme.colors.divider,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = startIndent, end = endIndent)
            .height(thickness)
            .background(color),
    )
}

/**
 * Progressive path-drawn checkmark with rounded-cap stroke geometry
 * with a subtle `0.85 -> 1.04 -> 1.0` scale pop on check.
 *
 * When [animateOnFirstCompose] is `false` (default), an already-checked checkmark
 * renders immediately at full stroke to avoid flicker on initial layout.
 */
@Composable
fun AnimatedCheckmark(
    checked: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    color: Color = Color.Unspecified,
    strokeWidth: Dp = 2.dp,
    animateOnFirstCompose: Boolean = false,
) {
    val resolvedColor = color.takeOrElse { LocalOpuixContentColor.current }
    val progress = remember { Animatable(if (checked && !animateOnFirstCompose) 1f else 0f) }
    val scale = remember { Animatable(if (checked && !animateOnFirstCompose) 1f else 0.85f) }
    val path = remember { Path() }

    LaunchedEffect(checked) {
        if (checked) {
            launch {
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = OpuixMotion.DurationEnter,
                        easing = OpuixMotion.EaseEmphasizedDecelerate,
                    ),
                )
            }
            launch {
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = keyframes {
                        durationMillis = OpuixMotion.DurationEnter
                        0.85f at 0
                        1.04f at 140
                        1.0f at OpuixMotion.DurationEnter
                    },
                )
            }
        } else {
            launch {
                progress.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(
                        durationMillis = OpuixMotion.DurationExitFast,
                        easing = OpuixMotion.EaseExit,
                    ),
                )
            }
            launch {
                scale.animateTo(
                    targetValue = 0.85f,
                    animationSpec = tween(
                        durationMillis = OpuixMotion.DurationExitFast,
                        easing = OpuixMotion.EaseExit,
                    ),
                )
            }
        }
    }

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            },
    ) {
        val p = progress.value
        if (p <= 0.001f) return@Canvas
        val w = this.size.width
        val h = this.size.height
        val x0 = w * 0.20f
        val y0 = h * 0.52f
        val x1 = w * 0.41f
        val y1 = h * 0.73f
        val x2 = w * 0.81f
        val y2 = h * 0.29f
        val split = 0.34f

        path.reset()
        path.moveTo(x0, y0)
        if (p <= split) {
            val t = (p / split).coerceIn(0f, 1f)
            path.lineTo(x0 + (x1 - x0) * t, y0 + (y1 - y0) * t)
        } else {
            val t = ((p - split) / (1f - split)).coerceIn(0f, 1f)
            path.lineTo(x1, y1)
            path.lineTo(x1 + (x2 - x1) * t, y1 + (y2 - y1) * t)
        }

        drawPath(
            path = path,
            color = resolvedColor,
            style = Stroke(
                width = strokeWidth.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}
