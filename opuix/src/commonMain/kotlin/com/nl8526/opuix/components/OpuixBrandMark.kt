// SPDX-License-Identifier: Apache-2.0
package com.nl8526.opuix.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nl8526.opuix.theme.OpuixMotion

private object OpuixBrandMarkGeometry {
    const val ViewMin = 68.74f
    const val ViewSpan = 102.52f
    const val Center = 120f
    const val PaddedSpan = 150f

    val PaddedBackgroundColor = Color(0xFFF3F3F0)
    val TopConnColor = Color(0xFF6C3924)

    private fun parsePath(pathData: String, evenOdd: Boolean = false): Path =
        PathParser().parsePathString(pathData).toPath().apply {
            fillType = if (evenOdd) PathFillType.EvenOdd else PathFillType.NonZero
        }

    // 1. Center core (nonZero)
    val centerHexPath: Path by lazy {
        parsePath(
            "M101.5,111.6284v16.7432c0,1.4291,0.7624,2.7496,2,3.4641l14.5,8.3716c1.2376,0.7145,2.7624,0.7145,4,0l14.5,-8.3716c1.2376,-0.7145,2,-2.035,2,-3.4641v-16.7432c0,-1.4291,-0.7624,-2.7496,-2,-3.4641l-14.5,-8.3716c-1.2376,-0.7145,-2.7624,-0.7145,-4,0l-14.5,8.3716c-1.2376,0.7145,-2,2.035,-2,3.4641Z",
        )
    }

    // 2. Outer Top / Base (evenOdd)
    val st4Path: Path by lazy {
        parsePath(
            "M80,89.9778l34,-19.6299c3.7128,-2.1436,8.2872,-2.1436,12,0l34,19.6299c3.7128,2.1436,6,6.1051,6,10.3923v39.2598c0,4.2872,-2.2872,8.2487,-6,10.3923l-34,19.6299c-3.7128,2.1436,-8.2872,2.1436,-12,0l-34,-19.6299c-3.7128,-2.1436,-6,-6.1051,-6,-10.3923v-39.2598c0,-4.2872,2.2872,-8.2487,6,-10.3923ZM92,108.453v23.094c0,2.8581,1.5248,5.4991,4,6.9282l20,11.547c2.4752,1.4291,5.5248,1.4291,8,0l20,-11.547c2.4752,-1.4291,4,-4.0701,4,-6.9282v-23.094c0,-2.8581,-1.5248,-5.4991,-4,-6.9282l-20,-11.547c-2.4752,-1.4291,-5.5248,-1.4291,-8,0l-20,11.547c-2.4752,1.4291,-4,4.0701,-4,6.9282Z",
            evenOdd = true,
        )
    }

    // 3. Outer Bottom-Left + Bottom-Right (nonZero)
    val st3Path: Path by lazy {
        parsePath(
            "M166.005,100.375v39.25c0,4.29,-2.29,8.25,-6,10.4l-34,19.63c-3.72,2.14,-8.29,2.14,-12.01,0l-33.99,-19.63c-3.72,-2.15,-6,-6.11,-6,-10.4v-39.25c0,-2.15,0.57,-4.21,1.6,-6l17.47,10.08c-0.69,1.19,-1.07,2.57,-1.07,4v23.09c0,2.86,1.52,5.5,4,6.93l20,11.55c2.47,1.43,5.52,1.43,8,0l20,-11.55c2.47,-1.43,4,-4.0699,4,-6.93v-23.09c0,-1.43,-0.39,-2.81,-1.08,-4l17.47,-10.08c1.03,1.79,1.61,3.85,1.61,6Z",
        )
    }

    // 4. Outer Bottom-Right (nonZero)
    val st2Path: Path by lazy {
        parsePath(
            "M164.395,94.375l-17.47,10.08c0.69,1.19,1.08,2.57,1.08,4v23.09c0,2.86,-1.53,5.5,-4,6.93l-20,11.55c-1.2404,0.7152,-2.6233,1.0727,-4.005,1.0724v20.1625c2.0724,0,4.145,-0.535,6.005,-1.605l34,-19.63c3.71,-2.15,6,-6.11,6,-10.4v-39.25c0,-2.15,-0.58,-4.21,-1.61,-6Z",
        )
    }

    // 5. Inner Ring Base / Left (evenOdd)
    val st0Path: Path by lazy {
        parsePath(
            "M96,101.5248l20,-11.547c2.4752,-1.4291,5.5248,-1.4291,8,0l20,11.547c2.4752,1.4291,4,4.0701,4,6.9282v23.094c0,2.8581,-1.5248,5.4991,-4,6.9282l-20,11.547c-2.4752,1.4291,-5.5248,1.4291,-8,0l-20,-11.547c-2.4752,-1.4291,-4,-4.0701,-4,-6.9282v-23.094c0,-2.8581,1.5248,-5.4991,4,-6.9282ZM101.5,111.6284v16.7432c0,1.4291,0.7624,2.7496,2,3.4641l14.5,8.3716c1.2376,0.7145,2.7624,0.7145,4,0l14.5,-8.3716c1.2376,-0.7145,2,-2.035,2,-3.4641v-16.7432c0,-1.4291,-0.7624,-2.7496,-2,-3.4641l-14.5,-8.3716c-1.2376,-0.7145,-2.7624,-0.7145,-4,0l-14.5,8.3716c-1.2376,0.7145,-2,2.035,-2,3.4641Z",
            evenOdd = true,
        )
    }

    // 6. Inner Ring Right (nonZero)
    val st1Path: Path by lazy {
        parsePath(
            "M144,101.5248l-20,-11.547c-1.2376,-0.7145,-2.6188,-1.0718,-4,-1.0718v10.3509c0.6906,0,1.3812,0.1786,2,0.5359l14.5,8.3716c1.2376,0.7145,2,2.035,2,3.4641v16.7432c0,1.4291,-0.7624,2.7496,-2,3.4641l-14.5,8.3716c-0.6188,0.3572,-1.3094,0.5359,-2,0.5359v10.3508c1.3812,0,2.7624,-0.3572,4,-1.0718l20,-11.547c2.4752,-1.4291,4,-4.0701,4,-6.9282v-23.094c0,-2.8582,-1.5248,-5.4991,-4,-6.9282Z",
        )
    }

    // 7. Inner Ring Top Connector (nonZero)
    val topConnPath: Path by lazy {
        parsePath(
            "M146.925,104.455l-8.96,5.17c-0.35,-0.59,-0.85,-1.1,-1.46,-1.46l-6.43,-3.71l-8.07,-4.66c-1.24,-0.72,-2.77,-0.72,-4,0l-8.07,4.66l-6.43,3.71c-0.62,0.36,-1.12,0.87,-1.47,1.46l-8.96,-5.17c0.69,-1.2,1.69,-2.22,2.93,-2.93l20,-11.55c2.47,-1.43,5.52,-1.43,8,0l20,11.55c1.23,0.71,2.23,1.73,2.92,2.93Z",
        )
    }

    val centerHexBrush: Brush by lazy {
        Brush.linearGradient(
            colors = listOf(Color(0xFFFAF6F0), Color(0xFFF8F4EC)),
            start = Offset(120f, 99.8f),
            end = Offset(120f, 140.2f),
        )
    }
    val st4Brush: Brush by lazy {
        Brush.linearGradient(
            colors = listOf(Color(0xFFED9766), Color(0xFFDF7D54)),
            start = Offset(120f, 68.74f),
            end = Offset(120f, 108.45f),
        )
    }
    val st3Brush: Brush by lazy {
        Brush.linearGradient(
            colors = listOf(Color(0xFFDC7756), Color(0xFFD97555)),
            start = Offset(92f, 94.375f),
            end = Offset(112f, 171.26f),
        )
    }
    val st2Brush: Brush by lazy {
        Brush.linearGradient(
            colors = listOf(Color(0xFFBD5C3B), Color(0xFFB85A3A)),
            start = Offset(143f, 94.375f),
            end = Offset(143f, 171.26f),
        )
    }
    val st0Brush: Brush by lazy {
        Brush.linearGradient(
            colors = listOf(Color(0xFF723D27), Color(0xFF6E3B26)),
            start = Offset(104f, 88.91f),
            end = Offset(104f, 151.09f),
        )
    }
    val st1Brush: Brush by lazy {
        Brush.linearGradient(
            colors = listOf(Color(0xFF78412B), Color(0xFF723A26)),
            start = Offset(134f, 88.91f),
            end = Offset(134f, 151.09f),
        )
    }

    fun DrawScope.drawEmblemLayers(
        alpha: Float = 1f,
        colorFilter: ColorFilter? = null,
    ) {
        // Strict painter's superset-to-subset order
        drawPath(path = centerHexPath, brush = centerHexBrush, alpha = alpha, colorFilter = colorFilter)
        drawPath(path = st4Path, brush = st4Brush, alpha = alpha, colorFilter = colorFilter)
        drawPath(path = st3Path, brush = st3Brush, alpha = alpha, colorFilter = colorFilter)
        drawPath(path = st2Path, brush = st2Brush, alpha = alpha, colorFilter = colorFilter)
        drawPath(path = st0Path, brush = st0Brush, alpha = alpha, colorFilter = colorFilter)
        drawPath(path = st1Path, brush = st1Brush, alpha = alpha, colorFilter = colorFilter)
        drawPath(path = topConnPath, color = TopConnColor, alpha = alpha, colorFilter = colorFilter)
    }

    val santaCapBrush: Brush by lazy {
        Brush.linearGradient(
            colors = listOf(Color(0xFFE53935), Color(0xFFB71C1C)),
            start = Offset(14f, -34f),
            end = Offset(-28f, -2f),
        )
    }

    val santaCapPath: Path by lazy {
        Path().apply {
            moveTo(-18.5f, -1.5f)
            lineTo(19f, -1.5f)
            cubicTo(17f, -22f, 2f, -35f, -14f, -30f)
            cubicTo(-24f, -27f, -29f, -21f, -30f, -13.5f)
            cubicTo(-26f, -13.5f, -22f, -16f, -18f, -14.5f)
            cubicTo(-17.5f, -10f, -18f, -5.5f, -18.5f, -1.5f)
            close()
        }
    }

    val santaBrimPath: Path by lazy {
        Path().apply {
            moveTo(-19.5f, -4.2f)
            cubicTo(-9f, -7.2f, 9f, -7.2f, 19.5f, -4.2f)
            cubicTo(24.2f, -2.8f, 24.4f, 3.4f, 19.2f, 4.6f)
            cubicTo(8.5f, 2.2f, -8.5f, 2.2f, -19.2f, 4.6f)
            cubicTo(-24.4f, 3.4f, -24.2f, -2.8f, -19.5f, -4.2f)
            close()
        }
    }

    val santaBrimBottomEdgePath: Path by lazy {
        Path().apply {
            moveTo(-21.2f, 3.4f)
            cubicTo(-20.4f, 4.2f, -19.8f, 4.5f, -19.2f, 4.6f)
            cubicTo(-8.5f, 2.2f, 8.5f, 2.2f, 19.2f, 4.6f)
            cubicTo(19.8f, 4.5f, 20.4f, 4.2f, 21.2f, 3.4f)
        }
    }

    val SantaBrimFill = Color(0xFFFAF8F5)
    val SantaBrimStroke = Color(0xFFDDD7CE)
    val SantaPomPomFill = Color(0xFFFFFFFF)
    val SantaPomPomShadow = Color(0xFFE4DED5)

    fun DrawScope.drawSantaHat(
        hatScale: Float,
        alpha: Float = 1f,
        colorFilter: ColorFilter? = null,
    ) {
        val clampedScale = hatScale.coerceAtLeast(0f)
        if (clampedScale <= 0.005f) return
        val hatAlpha = (clampedScale * 1.35f).coerceIn(0f, 1f) * alpha
        val tiltPopDeg = (1f - clampedScale.coerceIn(0f, 1f)) * -14f
        val liftY = (1f - clampedScale.coerceIn(0f, 1f)) * -7f
        withTransform({
            scale(scaleX = clampedScale, scaleY = clampedScale, pivot = Offset(82f, 89f))
            translate(left = 91f, top = 83.5f + liftY)
            rotate(degrees = -24f + tiltPopDeg, pivot = Offset.Zero)
        }) {
            // 1. Curved crimson cap arching above the top-left slope and drooping leftward
            drawPath(
                path = santaCapPath,
                brush = santaCapBrush,
                alpha = hatAlpha,
                colorFilter = colorFilter,
            )
            // 2. Fluffy warm-white pom-pom with subtle bottom crescent shadow at drooping left tip
            drawCircle(
                color = SantaPomPomShadow,
                radius = 6.2f,
                center = Offset(-30.2f, -12.5f),
                alpha = hatAlpha,
                colorFilter = colorFilter,
            )
            drawCircle(
                color = SantaPomPomFill,
                radius = 5.7f,
                center = Offset(-30.8f, -13.3f),
                alpha = hatAlpha,
                colorFilter = colorFilter,
            )
            // 3. Plush curved white fleece brim hugging the cube's top-left facet edge
            drawPath(
                path = santaBrimPath,
                color = SantaBrimFill,
                alpha = hatAlpha,
                colorFilter = colorFilter,
            )
            drawPath(
                path = santaBrimBottomEdgePath,
                color = SantaBrimStroke,
                alpha = hatAlpha,
                style = Stroke(width = 1.4f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                colorFilter = colorFilter,
            )
        }
    }

    fun DrawScope.drawTightEmblem(
        alpha: Float = 1f,
        colorFilter: ColorFilter? = null,
        hatScale: Float = 0f,
    ) {
        val minDim = minOf(size.width, size.height)
        if (minDim <= 0f) return
        val offsetX = (size.width - minDim) * 0.5f
        val offsetY = (size.height - minDim) * 0.5f
        val s = minDim / ViewSpan
        withTransform({
            translate(left = offsetX, top = offsetY)
            scale(scaleX = s, scaleY = s, pivot = Offset.Zero)
            translate(left = -ViewMin, top = -ViewMin)
        }) {
            drawEmblemLayers(alpha = alpha, colorFilter = colorFilter)
            if (hatScale > 0.005f) {
                drawSantaHat(hatScale = hatScale, alpha = alpha, colorFilter = colorFilter)
            }
        }
    }

    fun DrawScope.drawPaddedEmblem(
        alpha: Float = 1f,
        colorFilter: ColorFilter? = null,
    ) {
        val minDim = minOf(size.width, size.height)
        if (minDim <= 0f) return
        val offsetX = (size.width - minDim) * 0.5f
        val offsetY = (size.height - minDim) * 0.5f
        val radius = minDim * 0.22f
        drawRoundRect(
            color = PaddedBackgroundColor,
            topLeft = Offset(offsetX, offsetY),
            size = Size(minDim, minDim),
            cornerRadius = CornerRadius(radius, radius),
            alpha = alpha,
            colorFilter = colorFilter,
        )
        val s = minDim / PaddedSpan
        withTransform({
            translate(left = size.width * 0.5f, top = size.height * 0.5f)
            scale(scaleX = s, scaleY = s, pivot = Offset.Zero)
            translate(left = -Center, top = -Center)
        }) {
            drawEmblemLayers(alpha = alpha, colorFilter = colorFilter)
        }
    }
}

private class OpuixBrandPainter(
    private val padded: Boolean,
) : Painter() {
    override val intrinsicSize: Size = Size(256f, 256f)

    private var currentAlpha: Float = 1f
    private var currentColorFilter: ColorFilter? = null

    override fun applyAlpha(alpha: Float): Boolean {
        currentAlpha = alpha
        return true
    }

    override fun applyColorFilter(colorFilter: ColorFilter?): Boolean {
        currentColorFilter = colorFilter
        return true
    }

    override fun DrawScope.onDraw() {
        with(OpuixBrandMarkGeometry) {
            if (padded) {
                drawPaddedEmblem(alpha = currentAlpha, colorFilter = currentColorFilter)
            } else {
                drawTightEmblem(alpha = currentAlpha, colorFilter = currentColorFilter)
            }
        }
    }
}

/**
 * Pure-vector terracotta isometric cube brand emblem rendered cleanly at any size.
 */
@Composable
fun OpuixBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    contentDescription: String? = null,
    showSantaHat: Boolean = false,
) {
    val hatScale by animateFloatAsState(
        targetValue = if (showSantaHat) 1f else 0f,
        animationSpec = OpuixMotion.springExpressiveFastSpatial(OpuixMotion.FineVisibilityThreshold),
        label = "santaHatScale",
    )
    val semanticsModifier = if (contentDescription != null) {
        Modifier.semantics {
            this.contentDescription = contentDescription
            this.role = Role.Image
        }
    } else {
        Modifier
    }
    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer { clip = false }
            .then(semanticsModifier),
    ) {
        with(OpuixBrandMarkGeometry) {
            drawTightEmblem(hatScale = hatScale)
        }
    }
}

/**
 * Returns a pure-vector [Painter] rendering the Opuix terracotta cube emblem.
 * When [padded] is `true`, draws a rounded `#F3F3F0` app-icon backdrop behind the emblem.
 */
@Composable
fun rememberOpuixBrandPainter(padded: Boolean = false): Painter =
    remember(padded) { OpuixBrandPainter(padded = padded) }
