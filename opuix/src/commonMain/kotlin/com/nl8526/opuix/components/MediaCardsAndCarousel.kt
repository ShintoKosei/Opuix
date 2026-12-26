package com.nl8526.opuix.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.nl8526.opuix.icons.OpuixIcons
import com.nl8526.opuix.theme.OpuixMotion
import com.nl8526.opuix.theme.OpuixTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

enum class OpuixCardArtworkPreset {
    AuroraHorizon,
    EditorialDeck,
    PastelPalette,
    AnalyticsPulse,
    ArchitecturalGrid,
    BotanicalMist,
    CodeTerminal,
    OceanicWave,
}

@Immutable
data class OpuixMediaSlide(
    val id: String,
    val title: String,
    val subtitle: String = "",
    val badge: String? = null,
    val icon: ImageVector? = null,
    val preset: OpuixCardArtworkPreset = OpuixCardArtworkPreset.AuroraHorizon,
)

/**
 * Pure vector editorial artwork canvas with subtle multi-layer parallax driven by
 * [parallaxFraction] (typically normalized pager page offset in `[-1f, 1f]`).
 */
@Composable
fun OpuixArtworkCanvas(
    preset: OpuixCardArtworkPreset,
    modifier: Modifier = Modifier,
    parallaxFraction: Float = 0f,
) {
    val clampedParallax = parallaxFraction.coerceIn(-1.5f, 1.5f)
    Canvas(modifier = modifier) {
        clipRect {
            val pxShift = clampedParallax * size.width * 0.08f
            when (preset) {
                OpuixCardArtworkPreset.AuroraHorizon -> drawAuroraHorizon(pxShift)
                OpuixCardArtworkPreset.EditorialDeck -> drawEditorialDeck(pxShift)
                OpuixCardArtworkPreset.PastelPalette -> drawPastelPalette(pxShift)
                OpuixCardArtworkPreset.AnalyticsPulse -> drawAnalyticsPulse(pxShift)
                OpuixCardArtworkPreset.ArchitecturalGrid -> drawArchitecturalGrid(pxShift)
                OpuixCardArtworkPreset.BotanicalMist -> drawBotanicalMist(pxShift)
                OpuixCardArtworkPreset.CodeTerminal -> drawCodeTerminal(pxShift)
                OpuixCardArtworkPreset.OceanicWave -> drawOceanicWave(pxShift)
            }
        }
    }
}

/**
 * Large editorial media showcase card with a full-bleed artwork banner (or custom [visual]),
 * optional frosted badge pill, icon + title/subtitle body, and subtle metadata footer.
 */
@Composable
fun OpuixLargeMediaCard(
    title: String,
    subtitle: String,
    preset: OpuixCardArtworkPreset,
    modifier: Modifier = Modifier,
    badge: String? = null,
    metaText: String? = null,
    leadingIcon: ImageVector? = null,
    bannerHeight: Dp = 196.dp,
    onClick: (() -> Unit)? = null,
    visual: (@Composable BoxScope.() -> Unit)? = null,
) {
    val colors = OpuixTheme.colors
    val typography = OpuixTheme.typography
    val shape = OpuixTheme.shapes.lg
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val interactive = onClick != null

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && interactive) 0.985f else 1f,
        animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
        label = "LargeMediaCardScale",
    )
    val borderColor = when {
        isPressed && interactive -> colors.borderStrong
        colors.isDark -> colors.borderSubtle
        else -> colors.border
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            },
        shape = shape,
        color = colors.surface,
        contentColor = colors.textPrimary,
        borderWidth = OpuixTheme.spacing.hairline,
        borderColor = borderColor,
        onClick = onClick,
        role = if (interactive) Role.Button else null,
        interactionSource = interactionSource,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(bannerHeight),
            ) {
                if (visual != null) {
                    visual()
                } else {
                    OpuixArtworkCanvas(
                        preset = preset,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                if (!badge.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp)
                            .clip(OpuixTheme.shapes.pill)
                            .background(Color(0x99141414))
                            .border(0.5.dp, Color.White.copy(alpha = 0.22f), OpuixTheme.shapes.pill)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = badge,
                            style = typography.label,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            HorizontalDivider(color = colors.divider)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (leadingIcon != null) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.surfaceAlt)
                                .border(0.5.dp, colors.borderSubtle, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = leadingIcon,
                                size = 19.dp,
                                tint = colors.textPrimary,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = typography.bodyLargeEmphasized,
                            color = colors.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (subtitle.isNotBlank()) {
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = subtitle,
                                style = typography.bodySmall,
                                color = colors.textSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                if (!metaText.isNullOrBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = metaText,
                            style = typography.label,
                            color = colors.textTertiary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (interactive) {
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = OpuixIcons.ChevronRight,
                                size = 14.dp,
                                tint = colors.textTertiary,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact editorial media card suited for 2-column grids and horizontal rails, pairing an
 * artwork thumbnail (or custom [visual]) and optional circular icon badge with concise text.
 */
@Composable
fun OpuixSmallMediaCard(
    title: String,
    subtitle: String,
    preset: OpuixCardArtworkPreset,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    thumbnailHeight: Dp = 108.dp,
    onClick: (() -> Unit)? = null,
    visual: (@Composable BoxScope.() -> Unit)? = null,
) {
    val colors = OpuixTheme.colors
    val typography = OpuixTheme.typography
    val shape = OpuixTheme.shapes.md
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val interactive = onClick != null

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && interactive) 0.975f else 1f,
        animationSpec = OpuixMotion.springFastSpatial(OpuixMotion.FineVisibilityThreshold),
        label = "SmallMediaCardScale",
    )
    val borderColor = when {
        isPressed && interactive -> colors.borderStrong
        colors.isDark -> colors.borderSubtle
        else -> colors.border
    }

    Surface(
        modifier = modifier.graphicsLayer {
            scaleX = pressScale
            scaleY = pressScale
        },
        shape = shape,
        color = colors.surface,
        contentColor = colors.textPrimary,
        borderWidth = OpuixTheme.spacing.hairline,
        borderColor = borderColor,
        onClick = onClick,
        role = if (interactive) Role.Button else null,
        interactionSource = interactionSource,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(thumbnailHeight),
            ) {
                if (visual != null) {
                    visual()
                } else {
                    OpuixArtworkCanvas(
                        preset = preset,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                if (icon != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                            .size(28.dp)
                            .shadow(3.dp, CircleShape, ambientColor = colors.shadow, spotColor = colors.shadow)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            size = 15.dp,
                            tint = Color(0xFF181818),
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 13.dp, vertical = 11.dp),
            ) {
                Text(
                    text = title,
                    style = typography.bodyMediumEmphasized,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = typography.bodySmall,
                        color = colors.textTertiary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

internal const val FanCarouselVirtualCount = 10_000
internal const val FanCardWheelRadiusDp = 410f
internal const val FanCardTiltPerPageDeg = 15f
internal const val FanCardMaxTiltDeg = 30f
internal const val FanCardExtraQuadraticDropDp = 20.5f
internal const val FanCarouselBottomPaddingDp = 28f
internal const val FanCarouselPageSpacingDp = 40f
internal const val DefaultFanCarouselAutoAdvanceMillis = 3200L
internal const val DefaultImageCarouselAutoAdvanceMillis = 3600L

internal data class FanCardWheelTransform(
    val rotationDeg: Float,
    val dropDp: Float,
    val scale: Float,
)

internal fun fanCarouselVirtualPageCount(itemCount: Int): Int =
    if (itemCount > 1) FanCarouselVirtualCount else itemCount.coerceAtLeast(0)

internal fun fanCarouselInitialPage(itemCount: Int): Int =
    if (itemCount > 1) (5000 / itemCount) * itemCount else 0

internal fun fanCarouselRealIndex(virtualPage: Int, itemCount: Int): Int {
    if (itemCount <= 0) return 0
    val mod = virtualPage % itemCount
    return if (mod < 0) mod + itemCount else mod
}

internal fun fanCarouselNearestTargetPage(
    currentVirtualPage: Int,
    targetRealIndex: Int,
    itemCount: Int,
): Int {
    if (itemCount <= 1) return 0
    val currentReal = fanCarouselRealIndex(currentVirtualPage, itemCount)
    val safeTarget = fanCarouselRealIndex(targetRealIndex, itemCount)
    var delta = safeTarget - currentReal
    val half = itemCount / 2
    if (delta > half) {
        delta -= itemCount
    } else if (delta < -half) {
        delta += itemCount
    }
    return (currentVirtualPage + delta).coerceIn(0, FanCarouselVirtualCount - 1)
}

internal fun computeFanCardWheelTransform(pageOffset: Float): FanCardWheelTransform {
    val clamped = pageOffset.coerceIn(-2.2f, 2.2f)
    val rotationDeg = (-clamped * FanCardTiltPerPageDeg).coerceIn(-FanCardMaxTiltDeg, FanCardMaxTiltDeg)
    val thetaRad = abs(rotationDeg) * (PI / 180.0)
    val circularDropDp = (FanCardWheelRadiusDp * (1.0 - cos(thetaRad))).toFloat()
    val quadraticDropDp = clamped * clamped * FanCardExtraQuadraticDropDp
    val dropDp = circularDropDp + quadraticDropDp
    return FanCardWheelTransform(
        rotationDeg = rotationDeg,
        dropDp = dropDp,
        scale = 1f,
    )
}

/**
 * Peeking horizontal image carousel built on `HorizontalPager` with subtle side-page scaling,
 * inner artwork parallax, top-end translucent `1 / N` counter pill, auto-advance with drag pause,
 * and animated expanding-pill page indicators below.
 */
@Composable
fun OpuixImageCarousel(
    slides: List<OpuixMediaSlide>,
    modifier: Modifier = Modifier,
    aspectRatio: Float = 16f / 10f,
    showCounterBadge: Boolean = true,
    onSlideClick: ((OpuixMediaSlide) -> Unit)? = null,
    autoAdvanceMillis: Long = DefaultImageCarouselAutoAdvanceMillis,
) {
    if (slides.isEmpty()) return
    val colors = OpuixTheme.colors
    val typography = OpuixTheme.typography
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(initialPage = 0) { slides.size }
    val isDragged by pagerState.interactionSource.collectIsDraggedAsState()
    var userInteractionTick by remember { mutableIntStateOf(0) }
    val cardShape = OpuixTheme.shapes.lg

    LaunchedEffect(pagerState, slides.size, autoAdvanceMillis, isDragged, userInteractionTick) {
        if (autoAdvanceMillis <= 0L || slides.size <= 1 || isDragged) return@LaunchedEffect
        snapshotFlow { pagerState.isScrollInProgress }.first { !it }
        while (true) {
            delay(autoAdvanceMillis)
            if (pagerState.isScrollInProgress) {
                snapshotFlow { pagerState.isScrollInProgress }.first { !it }
                continue
            }
            val nextPage = (pagerState.currentPage + 1) % slides.size
            try {
                pagerState.animateScrollToPage(
                    page = nextPage,
                    animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
                )
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                // Ignore transient scroll interruption on immediate user grab
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 24.dp),
                pageSpacing = 12.dp,
                key = { index -> "${slides[index].id}_$index" },
                verticalAlignment = Alignment.CenterVertically,
            ) { page ->
                val slide = slides[page]
                val pageOffset = (page - pagerState.currentPage) - pagerState.currentPageOffsetFraction
                val absOffset = abs(pageOffset).coerceIn(0f, 1f)
                val pageScale = 1f - absOffset * 0.04f
                val interactionSource = remember(slide.id, page) { MutableInteractionSource() }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(aspectRatio)
                        .graphicsLayer {
                            scaleX = pageScale
                            scaleY = pageScale
                        }
                        .shadow(
                            elevation = if (colors.isDark) 3.dp else 6.dp,
                            shape = cardShape,
                            ambientColor = colors.shadow,
                            spotColor = colors.shadow,
                        )
                        .clip(cardShape)
                        .border(
                            width = 0.5.dp,
                            color = if (colors.isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f),
                            shape = cardShape,
                        )
                        .then(
                            if (onSlideClick != null) {
                                Modifier.clickable(
                                    interactionSource = interactionSource,
                                    indication = LocalIndication.current,
                                    role = Role.Button,
                                    onClick = { onSlideClick(slide) },
                                )
                            } else {
                                Modifier
                            },
                        ),
                ) {
                    OpuixArtworkCanvas(
                        preset = slide.preset,
                        modifier = Modifier.fillMaxSize(),
                        parallaxFraction = pageOffset,
                    )

                    if (slide.title.isNotBlank() || slide.subtitle.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color(0x660B0B0B),
                                            Color(0xB80B0B0B),
                                        ),
                                    ),
                                )
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                if (slide.icon != null) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.18f))
                                            .border(0.5.dp, Color.White.copy(alpha = 0.28f), CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = slide.icon,
                                            size = 15.dp,
                                            tint = Color.White,
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    if (slide.title.isNotBlank()) {
                                        Text(
                                            text = slide.title,
                                            style = typography.bodyMediumEmphasized,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    if (slide.subtitle.isNotBlank()) {
                                        Text(
                                            text = slide.subtitle,
                                            style = typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.84f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (!slide.badge.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                                .clip(OpuixTheme.shapes.pill)
                                .background(Color(0x99141414))
                                .border(0.5.dp, Color.White.copy(alpha = 0.22f), OpuixTheme.shapes.pill)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = slide.badge,
                                style = typography.label,
                                color = Color.White,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            if (showCounterBadge && slides.isNotEmpty()) {
                val activeNum = (pagerState.currentPage + 1).coerceIn(1, slides.size)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 12.dp, end = 36.dp)
                        .clip(OpuixTheme.shapes.pill)
                        .background(Color(0x99141414))
                        .border(0.5.dp, Color.White.copy(alpha = 0.22f), OpuixTheme.shapes.pill)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "$activeNum / ${slides.size}",
                        style = typography.label,
                        color = Color.White,
                        tabularNums = true,
                    )
                }
            }
        }

        if (slides.size > 1) {
            Spacer(Modifier.height(12.dp))
            CarouselPillIndicator(
                pageCount = slides.size,
                currentPage = pagerState.currentPage.coerceIn(0, slides.lastIndex),
                onSelectPage = { target ->
                    userInteractionTick++
                    scope.launch { pagerState.animateScrollToPage(target) }
                },
            )
        }
    }
}

/**
 * Fanned circular-wheel card carousel built on virtual-infinite `HorizontalPager`: centers a
 * `28dp`-rounded [cardSize] square artwork card along a `410dp` wheel arc (`±15°` tilt per page
 * offset with `40dp` unrotated page spacing, full `1.0x` side-card scale, and `~34.5dp` vertical
 * drop), auto-advancing cleanly while pausing immediately on user drag.
 */
@Composable
fun OpuixFanCardCarousel(
    slides: List<OpuixMediaSlide>,
    modifier: Modifier = Modifier,
    cardSize: Dp = 196.dp,
    onSlideClick: ((OpuixMediaSlide) -> Unit)? = null,
    autoAdvanceMillis: Long = DefaultFanCarouselAutoAdvanceMillis,
    showCaption: Boolean = true,
    showIndicator: Boolean = true,
) {
    if (slides.isEmpty()) return
    val colors = OpuixTheme.colors
    val typography = OpuixTheme.typography
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val virtualCount = fanCarouselVirtualPageCount(slides.size)
    val initialPage = fanCarouselInitialPage(slides.size)
    val pagerState = rememberPagerState(initialPage = initialPage) { virtualCount }
    val isDragged by pagerState.interactionSource.collectIsDraggedAsState()
    var userInteractionTick by remember { mutableIntStateOf(0) }
    val cardShape = RoundedCornerShape(28.dp)

    LaunchedEffect(pagerState, slides.size, autoAdvanceMillis, isDragged, userInteractionTick) {
        if (autoAdvanceMillis <= 0L || slides.size <= 1 || isDragged) return@LaunchedEffect
        snapshotFlow { pagerState.isScrollInProgress }.first { !it }
        while (true) {
            delay(autoAdvanceMillis)
            if (pagerState.isScrollInProgress) {
                snapshotFlow { pagerState.isScrollInProgress }.first { !it }
                continue
            }
            val nextPage = if (pagerState.currentPage + 1 < virtualCount) {
                pagerState.currentPage + 1
            } else {
                initialPage + fanCarouselRealIndex(pagerState.currentPage + 1, slides.size)
            }
            try {
                pagerState.animateScrollToPage(
                    page = nextPage,
                    animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
                )
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                // Ignore transient scroll interruption on immediate user grab
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val horizontalPadding = ((maxWidth - cardSize) / 2f).coerceAtLeast(16.dp)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(
                    start = horizontalPadding,
                    end = horizontalPadding,
                    top = 10.dp,
                    bottom = FanCarouselBottomPaddingDp.dp,
                ),
                pageSize = PageSize.Fixed(cardSize),
                pageSpacing = FanCarouselPageSpacingDp.dp,
                key = { page -> "${slides[fanCarouselRealIndex(page, slides.size)].id}_$page" },
                verticalAlignment = Alignment.Top,
            ) { page ->
                val realIndex = fanCarouselRealIndex(page, slides.size)
                val slide = slides[realIndex]
                val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                val wheel = computeFanCardWheelTransform(pageOffset)
                val absOffset = abs(pageOffset).coerceIn(0f, 1.5f)
                val translateYPx = with(density) { wheel.dropDp.dp.toPx() }
                val interactionSource = remember(slide.id, page) { MutableInteractionSource() }

                Box(
                    modifier = Modifier
                        .size(cardSize)
                        .zIndex(1f - absOffset.coerceAtMost(1f))
                        .graphicsLayer {
                            scaleX = wheel.scale
                            scaleY = wheel.scale
                            rotationZ = wheel.rotationDeg
                            translationY = translateYPx
                        }
                        .shadow(
                            elevation = if (colors.isDark) 6.dp else 10.dp,
                            shape = cardShape,
                            ambientColor = colors.shadow,
                            spotColor = colors.shadow,
                        )
                        .clip(cardShape)
                        .border(
                            width = 0.5.dp,
                            color = if (colors.isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.45f),
                            shape = cardShape,
                        )
                        .clickable(
                            interactionSource = interactionSource,
                            indication = LocalIndication.current,
                            role = Role.Button,
                            onClick = {
                                userInteractionTick++
                                if (page != pagerState.currentPage) {
                                    scope.launch { pagerState.animateScrollToPage(page) }
                                }
                                onSlideClick?.invoke(slide)
                            },
                        ),
                ) {
                    OpuixArtworkCanvas(
                        preset = slide.preset,
                        modifier = Modifier.fillMaxSize(),
                        parallaxFraction = (-pageOffset).coerceIn(-1.5f, 1.5f),
                    )

                    if (!slide.badge.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .clip(OpuixTheme.shapes.pill)
                                .background(Color(0x99141414))
                                .border(0.5.dp, Color.White.copy(alpha = 0.22f), OpuixTheme.shapes.pill)
                                .padding(horizontal = 9.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = slide.badge,
                                style = typography.label,
                                color = Color.White,
                                maxLines = 1,
                            )
                        }
                    }

                    // Crisp bottom-left 30dp white circular icon badge
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp)
                            .size(30.dp)
                            .shadow(4.dp, CircleShape, ambientColor = colors.shadow, spotColor = colors.shadow)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = slide.icon ?: OpuixIcons.OpuixSpark,
                            size = 16.dp,
                            tint = Color(0xFF181818),
                        )
                    }
                }
            }
        }

        val activeIndex = fanCarouselRealIndex(pagerState.currentPage, slides.size)
        val activeSlide = slides[activeIndex]
        if (showCaption && (activeSlide.title.isNotBlank() || activeSlide.subtitle.isNotBlank())) {
            AnimatedContent(
                targetState = activeSlide,
                contentKey = { "${it.id}_${it.title}" },
                transitionSpec = {
                    fadeIn(tween(OpuixMotion.DurationShort, easing = OpuixMotion.EaseOut)) togetherWith
                        fadeOut(tween(OpuixMotion.DurationExitFast, easing = OpuixMotion.EaseExit))
                },
                label = "FanCarouselCaption",
            ) { current ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (current.title.isNotBlank()) {
                        Text(
                            text = current.title,
                            style = typography.bodyMediumEmphasized,
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (current.subtitle.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = current.subtitle,
                            style = typography.bodySmall,
                            color = colors.textTertiary,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        if (showIndicator && slides.size > 1) {
            Spacer(Modifier.height(10.dp))
            CarouselPillIndicator(
                pageCount = slides.size,
                currentPage = activeIndex,
                onSelectPage = { target ->
                    userInteractionTick++
                    val nearestPage = fanCarouselNearestTargetPage(
                        currentVirtualPage = pagerState.currentPage,
                        targetRealIndex = target,
                        itemCount = slides.size,
                    )
                    scope.launch { pagerState.animateScrollToPage(nearestPage) }
                },
            )
        }
    }
}

@Composable
private fun CarouselPillIndicator(
    pageCount: Int,
    currentPage: Int,
    onSelectPage: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpuixTheme.colors
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pageCount) { index ->
            val selected = index == currentPage
            val pillWidth by animateDpAsState(
                targetValue = if (selected) 20.dp else 6.dp,
                animationSpec = OpuixMotion.springFastSpatial(),
                label = "IndicatorWidth",
            )
            val pillColor by animateColorAsState(
                targetValue = if (selected) colors.textPrimary else colors.borderStrong,
                animationSpec = OpuixMotion.springFastEffects(),
                label = "IndicatorColor",
            )
            Box(
                modifier = Modifier
                    .height(6.dp)
                    .width(pillWidth)
                    .clip(CircleShape)
                    .background(pillColor)
                    .clickable(
                        interactionSource = remember(index) { MutableInteractionSource() },
                        indication = null,
                        onClick = { onSelectPage(index) },
                    ),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Crafted Vector Artwork Presets
// ---------------------------------------------------------------------------

private fun DrawScope.drawAuroraHorizon(pxShift: Float) {
    val w = size.width
    val h = size.height

    // Warm dusk-to-apricot editorial sky gradient
    drawRect(
        brush = Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFF1F2740),
                0.34f to Color(0xFF534572),
                0.66f to Color(0xFFC86D51),
                0.88f to Color(0xFFF3B391),
                1.00f to Color(0xFFFCE2CD),
            ),
        ),
    )

    // Luminous sun halo
    val sunCenter = Offset(w * 0.68f - pxShift * 0.45f, h * 0.44f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFF3DD).copy(alpha = 0.92f),
                Color(0xFFF6B48F).copy(alpha = 0.42f),
                Color.Transparent,
            ),
            center = sunCenter,
            radius = w * 0.36f,
        ),
        radius = w * 0.36f,
        center = sunCenter,
    )
    drawCircle(
        color = Color(0xFFFFF7E8).copy(alpha = 0.92f),
        radius = minOf(w, h) * 0.11f,
        center = sunCenter,
    )

    // Flowing atmospheric aurora ribbon
    val ribbon = Path().apply {
        moveTo(-w * 0.12f, h * 0.34f)
        cubicTo(
            w * 0.24f - pxShift * 0.6f,
            h * 0.16f,
            w * 0.56f - pxShift * 0.6f,
            h * 0.50f,
            w * 1.12f,
            h * 0.24f,
        )
        lineTo(w * 1.12f, h * 0.42f)
        cubicTo(
            w * 0.58f - pxShift * 0.6f,
            h * 0.62f,
            w * 0.22f - pxShift * 0.6f,
            h * 0.30f,
            -w * 0.12f,
            h * 0.48f,
        )
        close()
    }
    drawPath(
        path = ribbon,
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color(0xFF7FA6E8).copy(alpha = 0.20f),
                Color(0xFFF5B796).copy(alpha = 0.36f),
                Color(0xFFE78365).copy(alpha = 0.24f),
            ),
        ),
    )

    // Delicate twilight stars
    val stars = listOf(
        Offset(0.14f, 0.18f) to 2.2f,
        Offset(0.27f, 0.12f) to 1.6f,
        Offset(0.41f, 0.22f) to 1.8f,
        Offset(0.84f, 0.16f) to 2.0f,
        Offset(0.91f, 0.28f) to 1.4f,
    )
    stars.forEach { (pos, r) ->
        drawCircle(
            color = Color.White.copy(alpha = 0.65f),
            radius = r.dp.toPx() * 0.6f,
            center = Offset(w * pos.x - pxShift * 0.25f, h * pos.y),
        )
    }

    // Distant ridge
    val backRidge = Path().apply {
        moveTo(-w * 0.15f, h)
        lineTo(-w * 0.15f, h * 0.72f)
        cubicTo(
            w * 0.20f - pxShift * 0.75f,
            h * 0.58f,
            w * 0.52f - pxShift * 0.75f,
            h * 0.80f,
            w * 1.15f,
            h * 0.64f,
        )
        lineTo(w * 1.15f, h)
        close()
    }
    drawPath(
        path = backRidge,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF4F3E5D), Color(0xFF2D243C)),
            startY = h * 0.56f,
            endY = h,
        ),
    )

    // Foreground ridge
    val frontRidge = Path().apply {
        moveTo(-w * 0.15f, h)
        lineTo(-w * 0.15f, h * 0.80f)
        cubicTo(
            w * 0.28f - pxShift * 1.2f,
            h * 0.72f,
            w * 0.66f - pxShift * 1.2f,
            h * 0.90f,
            w * 1.15f,
            h * 0.76f,
        )
        lineTo(w * 1.15f, h)
        close()
    }
    drawPath(path = frontRidge, color = Color(0xFF1E1A2C))
}

private fun DrawScope.drawEditorialDeck(pxShift: Float) {
    val w = size.width
    val h = size.height

    // Warm studio paper backdrop
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFF6EFE5), Color(0xFFE7D9C6)),
            start = Offset.Zero,
            end = Offset(w, h),
        ),
    )

    // Soft terracotta radial wash
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFD97757).copy(alpha = 0.24f), Color.Transparent),
            center = Offset(w * 0.82f - pxShift * 0.35f, h * 0.22f),
            radius = w * 0.52f,
        ),
        radius = w * 0.52f,
        center = Offset(w * 0.82f - pxShift * 0.35f, h * 0.22f),
    )

    // Back tilted deck card
    val backW = w * 0.48f
    val backH = h * 0.62f
    val backLeft = w * 0.10f - pxShift * 0.45f
    val backTop = h * 0.20f
    rotate(degrees = -7f, pivot = Offset(backLeft + backW * 0.5f, backTop + backH * 0.5f)) {
        drawRoundRect(
            color = Color(0xFFFAF7F2),
            topLeft = Offset(backLeft, backTop),
            size = Size(backW, backH),
            cornerRadius = CornerRadius(14.dp.toPx()),
        )
        drawRoundRect(
            color = Color(0xFFD97757).copy(alpha = 0.22f),
            topLeft = Offset(backLeft + backW * 0.12f, backTop + backH * 0.16f),
            size = Size(backW * 0.42f, backH * 0.10f),
            cornerRadius = CornerRadius(4.dp.toPx()),
        )
        drawRoundRect(
            color = Color(0xFF181818).copy(alpha = 0.12f),
            topLeft = Offset(backLeft + backW * 0.12f, backTop + backH * 0.34f),
            size = Size(backW * 0.70f, backH * 0.07f),
            cornerRadius = CornerRadius(4.dp.toPx()),
        )
    }

    // Middle tilted terracotta accent slide
    val midW = w * 0.46f
    val midH = h * 0.60f
    val midLeft = w * 0.46f - pxShift * 0.75f
    val midTop = h * 0.16f
    rotate(degrees = 8f, pivot = Offset(midLeft + midW * 0.5f, midTop + midH * 0.5f)) {
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFDF8565), Color(0xFFC25C3C)),
                start = Offset(midLeft, midTop),
                end = Offset(midLeft + midW, midTop + midH),
            ),
            topLeft = Offset(midLeft, midTop),
            size = Size(midW, midH),
            cornerRadius = CornerRadius(14.dp.toPx()),
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.24f),
            radius = minOf(midW, midH) * 0.20f,
            center = Offset(midLeft + midW * 0.72f, midTop + midH * 0.32f),
        )
    }

    // Foreground hero editorial slide card
    val frontW = w * 0.56f
    val frontH = h * 0.64f
    val frontLeft = w * 0.22f - pxShift * 1.15f
    val frontTop = h * 0.23f
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.08f),
        topLeft = Offset(frontLeft + 2.dp.toPx(), frontTop + 5.dp.toPx()),
        size = Size(frontW, frontH),
        cornerRadius = CornerRadius(16.dp.toPx()),
    )
    drawRoundRect(
        color = Color(0xFFFFFFFF),
        topLeft = Offset(frontLeft, frontTop),
        size = Size(frontW, frontH),
        cornerRadius = CornerRadius(16.dp.toPx()),
    )
    drawRoundRect(
        color = Color(0xFF2A78D6),
        topLeft = Offset(frontLeft + frontW * 0.10f, frontTop + frontH * 0.15f),
        size = Size(frontW * 0.24f, frontH * 0.09f),
        cornerRadius = CornerRadius(10.dp.toPx()),
    )
    drawRoundRect(
        color = Color(0xFF1D1D1C),
        topLeft = Offset(frontLeft + frontW * 0.10f, frontTop + frontH * 0.33f),
        size = Size(frontW * 0.68f, frontH * 0.10f),
        cornerRadius = CornerRadius(4.dp.toPx()),
    )
    drawRoundRect(
        color = Color(0xFF8C8982).copy(alpha = 0.45f),
        topLeft = Offset(frontLeft + frontW * 0.10f, frontTop + frontH * 0.51f),
        size = Size(frontW * 0.80f, frontH * 0.06f),
        cornerRadius = CornerRadius(3.dp.toPx()),
    )
    drawRoundRect(
        color = Color(0xFF8C8982).copy(alpha = 0.30f),
        topLeft = Offset(frontLeft + frontW * 0.10f, frontTop + frontH * 0.63f),
        size = Size(frontW * 0.56f, frontH * 0.06f),
        cornerRadius = CornerRadius(3.dp.toPx()),
    )
    drawCircle(
        color = Color(0xFFD97757),
        radius = minOf(frontW, frontH) * 0.09f,
        center = Offset(frontLeft + frontW * 0.82f, frontTop + frontH * 0.78f),
    )
}

private fun DrawScope.drawPastelPalette(pxShift: Float) {
    val w = size.width
    val h = size.height
    val gap = 4.dp.toPx()
    val halfW = (w - gap) / 2f
    val halfH = (h - gap) / 2f

    drawRect(color = Color(0xFFFBF9F6))

    // 4-quadrant curated pastel swatch board
    // Top-left: Terracotta Blush
    drawRect(
        color = Color(0xFFF6D4C6),
        topLeft = Offset.Zero,
        size = Size(halfW, halfH),
    )
    drawCircle(
        color = Color(0xFFD97757).copy(alpha = 0.55f),
        radius = minOf(halfW, halfH) * 0.34f,
        center = Offset(halfW * 0.46f - pxShift * 0.45f, halfH * 0.52f),
    )

    // Top-right: Soft Ice Sky
    drawRect(
        color = Color(0xFFD5E6FB),
        topLeft = Offset(halfW + gap, 0f),
        size = Size(halfW, halfH),
    )
    drawRoundRect(
        color = Color(0xFF2A78D6).copy(alpha = 0.42f),
        topLeft = Offset(halfW + gap + halfW * 0.24f - pxShift * 0.55f, halfH * 0.34f),
        size = Size(halfW * 0.52f, halfH * 0.30f),
        cornerRadius = CornerRadius(14.dp.toPx()),
    )

    // Bottom-left: Sage Linen
    drawRect(
        color = Color(0xFFD7EAE0),
        topLeft = Offset(0f, halfH + gap),
        size = Size(halfW, halfH),
    )
    drawCircle(
        color = Color(0xFF3E8464).copy(alpha = 0.38f),
        radius = minOf(halfW, halfH) * 0.36f,
        center = Offset(halfW * 0.56f - pxShift * 0.6f, halfH + gap + halfH * 0.52f),
    )

    // Bottom-right: Lavender Mist
    drawRect(
        color = Color(0xFFE3DDF8),
        topLeft = Offset(halfW + gap, halfH + gap),
        size = Size(halfW, halfH),
    )
    drawCircle(
        color = Color(0xFF7161E0).copy(alpha = 0.42f),
        radius = minOf(halfW, halfH) * 0.30f,
        center = Offset(halfW + gap + halfW * 0.50f - pxShift * 0.5f, halfH + gap + halfH * 0.50f),
        style = Stroke(width = 7.dp.toPx()),
    )

    // Floating center frosted swatch ring
    val lensCenter = Offset(w * 0.5f - pxShift * 0.95f, h * 0.5f)
    val lensRadius = minOf(w, h) * 0.16f
    drawCircle(
        color = Color.White.copy(alpha = 0.92f),
        radius = lensRadius,
        center = lensCenter,
    )
    drawCircle(
        brush = Brush.sweepGradient(
            colors = listOf(
                Color(0xFFD97757),
                Color(0xFF2A78D6),
                Color(0xFF3E8464),
                Color(0xFF7161E0),
                Color(0xFFD97757),
            ),
            center = lensCenter,
        ),
        radius = lensRadius * 0.66f,
        center = lensCenter,
        style = Stroke(width = 3.5.dp.toPx()),
    )
}

private fun DrawScope.drawAnalyticsPulse(pxShift: Float) {
    val w = size.width
    val h = size.height

    // Deep editorial navy surface
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF101D30), Color(0xFF1B304D), Color(0xFF122136)),
            start = Offset.Zero,
            end = Offset(w, h),
        ),
    )

    // Dashed horizontal guide lines
    val dash = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx()), 0f)
    listOf(0.24f, 0.46f, 0.68f, 0.86f).forEach { yFrac ->
        drawLine(
            color = Color.White.copy(alpha = 0.10f),
            start = Offset(w * 0.06f, h * yFrac),
            end = Offset(w * 0.94f, h * yFrac),
            strokeWidth = 1.dp.toPx(),
            pathEffect = dash,
        )
    }

    // Subtle background vertical metric bars
    val barHeights = listOf(0.22f, 0.34f, 0.28f, 0.44f, 0.58f, 0.48f, 0.66f, 0.54f)
    val barWidth = w * 0.055f
    barHeights.forEachIndexed { idx, frac ->
        val bx = w * (0.10f + idx * 0.108f) - pxShift * 0.35f
        val bh = h * frac * 0.65f
        drawRoundRect(
            color = Color(0xFF5598E7).copy(alpha = 0.14f),
            topLeft = Offset(bx, h * 0.86f - bh),
            size = Size(barWidth, bh),
            cornerRadius = CornerRadius(4.dp.toPx()),
        )
    }

    // Primary smooth sparkline + area fill
    val pts = listOf(
        Offset(w * 0.04f, h * 0.74f),
        Offset(w * 0.20f, h * 0.62f),
        Offset(w * 0.36f, h * 0.68f),
        Offset(w * 0.52f, h * 0.42f),
        Offset(w * 0.68f, h * 0.30f),
        Offset(w * 0.82f, h * 0.38f),
        Offset(w * 0.98f, h * 0.22f),
    ).map { Offset(it.x - pxShift * 0.75f, it.y) }

    val linePath = Path().apply {
        moveTo(pts.first().x, pts.first().y)
        for (i in 0 until pts.lastIndex) {
            val p0 = pts[i]
            val p1 = pts[i + 1]
            val midX = (p0.x + p1.x) / 2f
            cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
        }
    }
    val fillPath = Path().apply {
        addPath(linePath)
        lineTo(pts.last().x, h)
        lineTo(pts.first().x, h)
        close()
    }
    drawPath(
        path = fillPath,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF3E8FF7).copy(alpha = 0.40f),
                Color(0xFF3E8FF7).copy(alpha = 0.04f),
            ),
            startY = h * 0.22f,
            endY = h,
        ),
    )
    drawPath(
        path = linePath,
        color = Color(0xFF5DA9FF),
        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
    )

    // Secondary terracotta reference trend line
    val refPath = Path().apply {
        moveTo(w * 0.04f - pxShift * 0.55f, h * 0.80f)
        cubicTo(
            w * 0.34f - pxShift * 0.55f,
            h * 0.74f,
            w * 0.62f - pxShift * 0.55f,
            h * 0.56f,
            w * 0.96f - pxShift * 0.55f,
            h * 0.48f,
        )
    }
    drawPath(
        path = refPath,
        color = Color(0xFFE78A6B).copy(alpha = 0.82f),
        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
    )

    // Highlighted peak node with glowing halo
    val peak = pts[4]
    drawCircle(
        color = Color(0xFF5DA9FF).copy(alpha = 0.28f),
        radius = 13.dp.toPx(),
        center = peak,
    )
    drawCircle(
        color = Color.White,
        radius = 5.dp.toPx(),
        center = peak,
    )
    drawCircle(
        color = Color(0xFF2A78D6),
        radius = 2.6.dp.toPx(),
        center = peak,
    )
}

private fun DrawScope.drawArchitecturalGrid(pxShift: Float) {
    val w = size.width
    val h = size.height

    // Warm travertine background
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFEEE8DF), Color(0xFFDCD2C4)),
            start = Offset.Zero,
            end = Offset(w, h),
        ),
    )

    // Subtle architectural grid
    val step = minOf(w, h) / 6f
    val gridColor = Color(0xFF6B6257).copy(alpha = 0.10f)
    var x = -step
    while (x < w + step) {
        drawLine(
            color = gridColor,
            start = Offset(x - pxShift * 0.2f, 0f),
            end = Offset(x - pxShift * 0.2f, h),
            strokeWidth = 0.8.dp.toPx(),
        )
        x += step
    }
    var y = 0f
    while (y < h) {
        drawLine(
            color = gridColor,
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = 0.8.dp.toPx(),
        )
        y += step
    }

    // Three stepped modernist vaulted arches
    fun drawArch(centerX: Float, topY: Float, archW: Float, archH: Float, fill: Color, stroke: Color) {
        val r = archW / 2f
        val left = centerX - r
        val path = Path().apply {
            moveTo(left, topY + archH)
            lineTo(left, topY + r)
            cubicTo(left, topY + r * 0.44f, left + r * 0.44f, topY, centerX, topY)
            cubicTo(centerX + r * 0.56f, topY, left + archW, topY + r * 0.44f, left + archW, topY + r)
            lineTo(left + archW, topY + archH)
            close()
        }
        drawPath(path = path, color = fill)
        drawPath(path = path, color = stroke, style = Stroke(width = 1.dp.toPx()))
    }

    drawArch(
        centerX = w * 0.26f - pxShift * 0.5f,
        topY = h * 0.24f,
        archW = w * 0.34f,
        archH = h * 0.82f,
        fill = Color(0xFFCBBFAF),
        stroke = Color(0xFF9C8F7F).copy(alpha = 0.35f),
    )
    drawArch(
        centerX = w * 0.74f - pxShift * 0.65f,
        topY = h * 0.28f,
        archW = w * 0.32f,
        archH = h * 0.78f,
        fill = Color(0xFFD9C0A6),
        stroke = Color(0xFFB39476).copy(alpha = 0.35f),
    )
    drawArch(
        centerX = w * 0.50f - pxShift * 1.0f,
        topY = h * 0.18f,
        archW = w * 0.38f,
        archH = h * 0.86f,
        fill = Color(0xFF3E3833),
        stroke = Color(0xFF282420).copy(alpha = 0.35f),
    )
    // Inner glowing sunlit portal inside central arch
    drawArch(
        centerX = w * 0.53f - pxShift * 1.15f,
        topY = h * 0.32f,
        archW = w * 0.24f,
        archH = h * 0.72f,
        fill = Color(0xFFF2D4B7),
        stroke = Color.Transparent,
    )

    // Warm slanted golden-hour light beam
    val lightBeam = Path().apply {
        moveTo(w * 0.64f - pxShift * 0.35f, 0f)
        lineTo(w * 0.92f - pxShift * 0.35f, 0f)
        lineTo(w * 0.42f - pxShift * 0.35f, h)
        lineTo(w * 0.14f - pxShift * 0.35f, h)
        close()
    }
    drawPath(
        path = lightBeam,
        brush = Brush.verticalGradient(
            colors = listOf(Color.White.copy(alpha = 0.24f), Color.Transparent),
        ),
    )
}

private fun DrawScope.drawBotanicalMist(pxShift: Float) {
    val w = size.width
    val h = size.height

    // Soft sage mist gradient
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFE3EFE6), Color(0xFFC1D8CA), Color(0xFF91B3A3)),
            start = Offset(0f, 0f),
            end = Offset(w, h),
        ),
    )

    // Morning mist glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.62f), Color.Transparent),
            center = Offset(w * 0.28f - pxShift * 0.35f, h * 0.26f),
            radius = w * 0.46f,
        ),
        radius = w * 0.46f,
        center = Offset(w * 0.28f - pxShift * 0.35f, h * 0.26f),
    )

    fun drawLeaf(base: Offset, tip: Offset, spread: Float, fill: Color, veinColor: Color) {
        val mid = Offset((base.x + tip.x) / 2f, (base.y + tip.y) / 2f)
        val dx = tip.x - base.x
        val dy = tip.y - base.y
        val perpX = -dy * spread
        val perpY = dx * spread
        val path = Path().apply {
            moveTo(base.x, base.y)
            quadraticTo(mid.x + perpX, mid.y + perpY, tip.x, tip.y)
            quadraticTo(mid.x - perpX, mid.y - perpY, base.x, base.y)
            close()
        }
        drawPath(path = path, color = fill)
        drawLine(
            color = veinColor,
            start = base,
            end = Offset(base.x + dx * 0.82f, base.y + dy * 0.82f),
            strokeWidth = 1.1.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }

    // Background translucent fronds
    drawLeaf(
        base = Offset(w * 0.16f - pxShift * 0.5f, h * 1.04f),
        tip = Offset(w * 0.42f - pxShift * 0.5f, h * 0.22f),
        spread = 0.30f,
        fill = Color(0xFF6B9A84).copy(alpha = 0.50f),
        veinColor = Color.White.copy(alpha = 0.24f),
    )
    drawLeaf(
        base = Offset(w * 0.84f - pxShift * 0.55f, h * 1.06f),
        tip = Offset(w * 0.56f - pxShift * 0.55f, h * 0.18f),
        spread = 0.28f,
        fill = Color(0xFF568570).copy(alpha = 0.52f),
        veinColor = Color.White.copy(alpha = 0.24f),
    )

    // Mid-layer eucalyptus cluster
    drawLeaf(
        base = Offset(w * 0.34f - pxShift * 0.85f, h * 1.02f),
        tip = Offset(w * 0.14f - pxShift * 0.85f, h * 0.38f),
        spread = 0.34f,
        fill = Color(0xFF3E6F5B),
        veinColor = Color(0xFFC5DFD2).copy(alpha = 0.40f),
    )
    drawLeaf(
        base = Offset(w * 0.64f - pxShift * 0.95f, h * 1.02f),
        tip = Offset(w * 0.88f - pxShift * 0.95f, h * 0.36f),
        spread = 0.32f,
        fill = Color(0xFF356350),
        veinColor = Color(0xFFC5DFD2).copy(alpha = 0.38f),
    )

    // Foreground hero leaf
    drawLeaf(
        base = Offset(w * 0.50f - pxShift * 1.2f, h * 1.05f),
        tip = Offset(w * 0.52f - pxShift * 1.2f, h * 0.28f),
        spread = 0.32f,
        fill = Color(0xFF254C3D),
        veinColor = Color(0xFFD5EBE0).copy(alpha = 0.45f),
    )
}

private fun DrawScope.drawCodeTerminal(pxShift: Float) {
    val w = size.width
    val h = size.height

    // Obsidian IDE backdrop
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF14161B), Color(0xFF1E222B)),
            start = Offset.Zero,
            end = Offset(w, h),
        ),
    )

    // Ambient indigo-blue glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF2A78D6).copy(alpha = 0.26f), Color.Transparent),
            center = Offset(w * 0.84f - pxShift * 0.4f, h * 0.22f),
            radius = w * 0.50f,
        ),
        radius = w * 0.50f,
        center = Offset(w * 0.84f - pxShift * 0.4f, h * 0.22f),
    )

    // Inner terminal card frame
    val padX = w * 0.08f
    val padY = h * 0.12f
    val frameLeft = padX - pxShift * 0.65f
    val frameW = w - padX * 2f
    val frameH = h - padY * 2f
    drawRoundRect(
        color = Color(0xFF1A1D24),
        topLeft = Offset(frameLeft, padY),
        size = Size(frameW, frameH),
        cornerRadius = CornerRadius(14.dp.toPx()),
    )
    drawRoundRect(
        color = Color.White.copy(alpha = 0.09f),
        topLeft = Offset(frameLeft, padY),
        size = Size(frameW, frameH),
        cornerRadius = CornerRadius(14.dp.toPx()),
        style = Stroke(width = 1.dp.toPx()),
    )

    // Top bar window controls
    val dotY = padY + frameH * 0.13f
    val dotR = 3.2.dp.toPx()
    listOf(Color(0xFFE07A5F), Color(0xFFE9BC72), Color(0xFF69B58C)).forEachIndexed { idx, c ->
        drawCircle(
            color = c,
            radius = dotR,
            center = Offset(frameLeft + 14.dp.toPx() + idx * 11.dp.toPx(), dotY),
        )
    }
    drawLine(
        color = Color.White.copy(alpha = 0.08f),
        start = Offset(frameLeft, padY + frameH * 0.24f),
        end = Offset(frameLeft + frameW, padY + frameH * 0.24f),
        strokeWidth = 1.dp.toPx(),
    )

    // Syntax-highlighted code token bars
    val lineH = (frameH * 0.068f).coerceAtLeast(4.dp.toPx())
    val radius = CornerRadius(lineH / 2f)
    val startX = frameLeft + 14.dp.toPx()
    val rows: List<List<Pair<Float, Color>>> = listOf(
        listOf(0.16f to Color(0xFFA696F5), 0.24f to Color(0xFF68B0FF), 0.14f to Color(0xFFE69173)),
        listOf(0.06f to Color.Transparent, 0.20f to Color(0xFF72C594), 0.34f to Color(0xFFD6D5CE)),
        listOf(0.06f to Color.Transparent, 0.14f to Color(0xFFA696F5), 0.28f to Color(0xFFE69173), 0.16f to Color(0xFF68B0FF)),
        listOf(0.12f to Color.Transparent, 0.38f to Color(0xFFD6D5CE), 0.18f to Color(0xFF72C594)),
        listOf(0.06f to Color.Transparent, 0.22f to Color(0xFF68B0FF), 0.10f to Color(0xFFE9BC72)),
    )
    rows.forEachIndexed { rowIdx, tokens ->
        val y = padY + frameH * (0.34f + rowIdx * 0.125f)
        var cursorX = startX
        tokens.forEach { (widthFrac, tokenColor) ->
            val segW = frameW * widthFrac
            if (tokenColor != Color.Transparent) {
                drawRoundRect(
                    color = tokenColor.copy(alpha = 0.90f),
                    topLeft = Offset(cursorX, y),
                    size = Size(segW, lineH),
                    cornerRadius = radius,
                )
            }
            cursorX += segW + 6.dp.toPx()
        }
        if (rowIdx == rows.lastIndex) {
            // Crisp accent terminal cursor block
            drawRoundRect(
                color = Color(0xFFD97757),
                topLeft = Offset(cursorX, y - 1.dp.toPx()),
                size = Size(6.dp.toPx(), lineH + 2.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx()),
            )
        }
    }
}

private fun DrawScope.drawOceanicWave(pxShift: Float) {
    val w = size.width
    val h = size.height

    // Luminous coastal sky
    drawRect(
        brush = Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFFE2F1F9),
                0.42f to Color(0xFFA7D3EA),
                1.00f to Color(0xFF4F8FC0),
            ),
        ),
    )

    // Pale coastal sun disc
    val sunCenter = Offset(w * 0.76f - pxShift * 0.3f, h * 0.26f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.88f), Color.White.copy(alpha = 0f)),
            center = sunCenter,
            radius = minOf(w, h) * 0.24f,
        ),
        radius = minOf(w, h) * 0.24f,
        center = sunCenter,
    )

    // Four layered sinusoidal ocean waves with foam crest highlights
    fun drawWaveLayer(
        baseYFrac: Float,
        amplitudeFrac: Float,
        phase: Float,
        layerShift: Float,
        fillTop: Color,
        fillBottom: Color,
    ) {
        val baseY = h * baseYFrac
        val amp = h * amplitudeFrac
        val steps = 24
        val wavePath = Path()
        val crestPath = Path()
        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val x = -w * 0.14f + t * w * 1.28f
            val angle = t * (2.0 * PI) * 1.35 + phase + (layerShift / w.coerceAtLeast(1f)) * 4.2
            val y = baseY + (sin(angle) * amp).toFloat()
            if (i == 0) {
                wavePath.moveTo(x, y)
                crestPath.moveTo(x, y)
            } else {
                wavePath.lineTo(x, y)
                crestPath.lineTo(x, y)
            }
        }
        wavePath.lineTo(w * 1.15f, h)
        wavePath.lineTo(-w * 0.15f, h)
        wavePath.close()

        drawPath(
            path = wavePath,
            brush = Brush.verticalGradient(
                colors = listOf(fillTop, fillBottom),
                startY = baseY - amp,
                endY = h,
            ),
        )
        drawPath(
            path = crestPath,
            color = Color.White.copy(alpha = 0.28f),
            style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round),
        )
    }

    drawWaveLayer(0.46f, 0.055f, 0.4f, -pxShift * 0.35f, Color(0xFF7CB7DB), Color(0xFF4F8EBE))
    drawWaveLayer(0.60f, 0.065f, 1.9f, -pxShift * 0.65f, Color(0xFF4384B8), Color(0xFF285F91))
    drawWaveLayer(0.74f, 0.060f, 3.4f, -pxShift * 0.95f, Color(0xFF255B8E), Color(0xFF173D64))
    drawWaveLayer(0.87f, 0.050f, 5.0f, -pxShift * 1.30f, Color(0xFF153A60), Color(0xFF0E2642))
}
