package com.nl8526.opuix.gallery

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.nl8526.opuix.components.Chip
import com.nl8526.opuix.components.ChromeTopBar
import com.nl8526.opuix.components.ConnectedIconButtonAction
import com.nl8526.opuix.components.Scaffold
import com.nl8526.opuix.components.SnackbarHost
import com.nl8526.opuix.components.SnackbarHostState
import com.nl8526.opuix.components.Text
import com.nl8526.opuix.components.OpuixImageCarousel
import com.nl8526.opuix.components.OpuixLargeMediaCard
import com.nl8526.opuix.components.OpuixSmallMediaCard
import com.nl8526.opuix.components.rememberCollapsingHeaderState
import com.nl8526.opuix.icons.OpuixIcons
import com.nl8526.opuix.theme.OpuixTheme

@Composable
internal fun ExploreMediaGalleryPage(
    onBack: () -> Unit,
    onSelectMediaItem: (GalleryMediaSlideItem) -> Unit,
    onShowToast: (String) -> Unit,
    snackbarState: SnackbarHostState,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val (collapseProgress, nestedScrollConnection) = rememberCollapsingHeaderState()
    var selectedCategory by remember { mutableStateOf(GalleryMediaCategory.All) }
    var aspectRatioIndex by remember { mutableIntStateOf(0) } // 0 = 16:10, 1 = 4:3, 2 = 1:1

    val categories = remember(s) {
        listOf(
            GalleryMediaCategory.All to s.exploreCatAll,
            GalleryMediaCategory.Visuals to s.exploreCatVisuals,
            GalleryMediaCategory.LargeCards to s.exploreCatLargeCards,
            GalleryMediaCategory.SmallCards to s.exploreCatSmallCards,
            GalleryMediaCategory.Productivity to s.exploreCatProductivity,
            GalleryMediaCategory.Data to s.exploreCatData,
        )
    }

    val aspectRatioOptions = remember {
        listOf(
            "16:10" to (16f / 10f),
            "4:3" to (4f / 3f),
            "1:1" to 1f,
        )
    }
    val activeAspectRatio = aspectRatioOptions[aspectRatioIndex].second

    val filteredCarouselItems = remember(selectedCategory) {
        when (selectedCategory) {
            GalleryMediaCategory.All,
            GalleryMediaCategory.LargeCards,
            GalleryMediaCategory.SmallCards,
            -> SampleMediaSlides
            else -> SampleMediaSlides.filter { it.category == selectedCategory }.ifEmpty { SampleMediaSlides }
        }
    }
    val carouselSlides = remember(filteredCarouselItems, s.isZh) {
        filteredCarouselItems.map { it.toOpuixSlide(s.isZh) }
    }

    val filteredLargeCards = remember(selectedCategory) {
        when (selectedCategory) {
            GalleryMediaCategory.All,
            GalleryMediaCategory.LargeCards,
            -> SampleLargeCards
            GalleryMediaCategory.SmallCards -> emptyList()
            else -> SampleLargeCards.filter { it.category == selectedCategory }.ifEmpty { SampleLargeCards.take(2) }
        }
    }

    val filteredSmallCards = remember(selectedCategory) {
        when (selectedCategory) {
            GalleryMediaCategory.All,
            GalleryMediaCategory.SmallCards,
            -> SampleSmallCards
            GalleryMediaCategory.LargeCards -> emptyList()
            else -> SampleSmallCards.filter { it.category == selectedCategory }.ifEmpty { SampleSmallCards.take(4) }
        }
    }

    val showCarouselSection = selectedCategory != GalleryMediaCategory.LargeCards &&
        selectedCategory != GalleryMediaCategory.SmallCards
    val showLargeSection = filteredLargeCards.isNotEmpty()
    val showSmallSection = filteredSmallCards.isNotEmpty()
    val hasActiveFilter = selectedCategory != GalleryMediaCategory.All

    Scaffold(
        modifier = Modifier.nestedScroll(nestedScrollConnection),
        backgroundColor = colors.bg,
        contentHorizontalPadding = 0.dp,
        topBar = {
            ChromeTopBar(
                title = s.exploreMediaTitle,
                largeTitle = true,
                collapseProgress = collapseProgress,
                navigationIcon = OpuixIcons.ArrowBack,
                navigationDescription = s.cdGoBack,
                onNavigationClick = onBack,
                actions = listOf(
                    ConnectedIconButtonAction(
                        icon = OpuixIcons.FilterLines,
                        contentDescription = s.exploreMediaResetFilter,
                        active = hasActiveFilter,
                        solidActive = hasActiveFilter,
                        onClick = {
                            if (hasActiveFilter) {
                                selectedCategory = GalleryMediaCategory.All
                                onShowToast(s.resetFilter)
                            } else {
                                selectedCategory = GalleryMediaCategory.Visuals
                            }
                        },
                    ),
                ),
            )
        },
        snackbarHost = { SnackbarHost(state = snackbarState) },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .navigationBarsPadding()
                .padding(bottom = 40.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 728.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
            // Horizontal category filter chip row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                categories.forEach { (cat, label) ->
                    Chip(
                        label = label,
                        selected = selectedCategory == cat,
                        showCheckmarkWhenSelected = true,
                        onClick = { selectedCategory = cat },
                    )
                }
            }

            // Section 1 — Scrolling Image Gallery
            if (showCarouselSection) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = s.exploreCarouselSection,
                                style = OpuixTheme.typography.headline,
                                color = colors.textPrimary,
                            )
                        }
                        Text(
                            text = s.exploreCarouselDesc,
                            style = OpuixTheme.typography.bodySmall,
                            color = colors.textTertiary,
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        aspectRatioOptions.forEachIndexed { idx, (label, _) ->
                            Chip(
                                label = label,
                                selected = aspectRatioIndex == idx,
                                onClick = { aspectRatioIndex = idx },
                            )
                        }
                    }

                    OpuixImageCarousel(
                        slides = carouselSlides,
                        modifier = Modifier.fillMaxWidth(),
                        aspectRatio = activeAspectRatio,
                        showCounterBadge = true,
                        onSlideClick = { slide ->
                            val item = findSampleMediaById(slide.id)
                            if (item != null) {
                                onSelectMediaItem(item)
                            } else {
                                onShowToast(slide.title)
                            }
                        },
                    )
                }
            }

            // Section 2 — Large Feature Cards
            if (showLargeSection) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = s.exploreLargeSection,
                            style = OpuixTheme.typography.headline,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = s.exploreLargeDesc,
                            style = OpuixTheme.typography.bodySmall,
                            color = colors.textTertiary,
                        )
                    }

                    filteredLargeCards.forEach { card ->
                        OpuixLargeMediaCard(
                            title = card.displayTitle(s.isZh),
                            subtitle = card.displaySubtitle(s.isZh),
                            preset = card.preset,
                            modifier = Modifier.fillMaxWidth(),
                            badge = card.displayBadge(s.isZh),
                            metaText = card.displayMeta(s.isZh),
                            leadingIcon = card.icon,
                            bannerHeight = 196.dp,
                            onClick = { onSelectMediaItem(card) },
                        )
                    }
                }
            }

            // Section 3 — Small Compact Cards (2-column grid + horizontal LazyRow strip)
            if (showSmallSection) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = s.exploreSmallGridSection,
                        style = OpuixTheme.typography.headline,
                        color = colors.textPrimary,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )

                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        filteredSmallCards.chunked(2).forEach { rowCards ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                rowCards.forEach { card ->
                                    OpuixSmallMediaCard(
                                        title = card.displayTitle(s.isZh),
                                        subtitle = card.displaySubtitle(s.isZh),
                                        preset = card.preset,
                                        modifier = Modifier.weight(1f),
                                        icon = card.icon,
                                        thumbnailHeight = 108.dp,
                                        onClick = { onSelectMediaItem(card) },
                                    )
                                }
                                if (rowCards.size == 1) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = s.exploreSmallStripSection,
                        style = OpuixTheme.typography.bodyMediumEmphasized,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(
                            items = SampleSmallCards,
                            key = { "strip-${it.id}" },
                        ) { card ->
                            OpuixSmallMediaCard(
                                title = card.displayTitle(s.isZh),
                                subtitle = card.displaySubtitle(s.isZh),
                                preset = card.preset,
                                modifier = Modifier.width(164.dp),
                                icon = card.icon,
                                thumbnailHeight = 100.dp,
                                onClick = { onSelectMediaItem(card) },
                            )
                        }
                    }
                }
            }
            }
        }
    }
}
