package com.nl8526.opuix.gallery

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.nl8526.opuix.components.AnimatedCheckmark
import com.nl8526.opuix.components.Banner
import com.nl8526.opuix.components.BannerTone
import com.nl8526.opuix.components.Button
import com.nl8526.opuix.components.ButtonSize
import com.nl8526.opuix.components.ButtonVariant
import com.nl8526.opuix.components.Card
import com.nl8526.opuix.components.Checkbox
import com.nl8526.opuix.components.ChecklistRing
import com.nl8526.opuix.components.Chip
import com.nl8526.opuix.components.ChromeTopBar
import com.nl8526.opuix.components.CircularIconButton
import com.nl8526.opuix.components.CodeBlock
import com.nl8526.opuix.components.ColorModeSelector
import com.nl8526.opuix.components.ComposerBar
import com.nl8526.opuix.components.ConnectedIconButtonAction
import com.nl8526.opuix.components.ConnectedIconButtonGroup
import com.nl8526.opuix.components.DropdownMenu
import com.nl8526.opuix.components.DropdownOption
import com.nl8526.opuix.components.ExtendedFab
import com.nl8526.opuix.components.Icon
import com.nl8526.opuix.components.IconButton
import com.nl8526.opuix.components.InlineCode
import com.nl8526.opuix.components.LoadingSpinner
import com.nl8526.opuix.components.MeterBar
import com.nl8526.opuix.components.NavigationBar
import com.nl8526.opuix.components.NavigationBarItem
import com.nl8526.opuix.components.NavigationBarStyle
import com.nl8526.opuix.components.OpuixBrandMark
import com.nl8526.opuix.components.OpuixCircularProgress
import com.nl8526.opuix.components.OpuixExpandingTextArea
import com.nl8526.opuix.components.OpuixFanCardCarousel
import com.nl8526.opuix.components.OpuixImageCarousel
import com.nl8526.opuix.components.OpuixLargeMediaCard
import com.nl8526.opuix.components.OpuixLinearProgress
import com.nl8526.opuix.components.OpuixMarkdown
import com.nl8526.opuix.components.OpuixNavigationRail
import com.nl8526.opuix.components.OpuixQuotaProgressBar
import com.nl8526.opuix.components.OpuixRangeSlider
import com.nl8526.opuix.components.OpuixSearchCapsuleField
import com.nl8526.opuix.components.OpuixSlider
import com.nl8526.opuix.components.OpuixSmallMediaCard
import com.nl8526.opuix.components.OpuixSnowfallOverlay
import com.nl8526.opuix.components.OpuixVerticalProgress
import com.nl8526.opuix.components.OpuixVerticalSlider
import com.nl8526.opuix.components.RadioButton
import com.nl8526.opuix.components.Scaffold
import com.nl8526.opuix.components.SearchTopBar
import com.nl8526.opuix.components.SegmentedCardGroup
import com.nl8526.opuix.components.SegmentedControl
import com.nl8526.opuix.components.SegmentedItemPosition
import com.nl8526.opuix.components.SegmentedTabRow
import com.nl8526.opuix.components.SnackbarHost
import com.nl8526.opuix.components.SnackbarHostState
import com.nl8526.opuix.components.SnackbarPosition
import com.nl8526.opuix.components.StatusDot
import com.nl8526.opuix.components.StatusTone
import com.nl8526.opuix.components.SuperArrow
import com.nl8526.opuix.components.SuperBottomSheet
import com.nl8526.opuix.components.SuperDialog
import com.nl8526.opuix.components.SuperDropdown
import com.nl8526.opuix.components.SuperInputDialog
import com.nl8526.opuix.components.SuperSelectionRow
import com.nl8526.opuix.components.SuperSwitch
import com.nl8526.opuix.components.Tag
import com.nl8526.opuix.components.Text
import com.nl8526.opuix.components.TextField
import com.nl8526.opuix.components.TopSnackbarHost
import com.nl8526.opuix.components.VoiceDockControls
import com.nl8526.opuix.components.opuixScrollEdgeFade
import com.nl8526.opuix.components.rememberSnowfallState
import com.nl8526.opuix.icons.OpuixIcons
import com.nl8526.opuix.theme.OpuixFontWeights
import com.nl8526.opuix.theme.OpuixTheme
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ComponentPreviewPage(
    component: ShowcaseComponentId,
    colorMode: Int,
    onColorModeChange: (Int, Offset?) -> Unit,
    isDark: Boolean,
    onOpenVoiceMode: () -> Unit,
    onOpenExploreMedia: () -> Unit,
    onOpenAddTextContent: () -> Unit,
    onToggleTheme: (Offset?) -> Unit,
    onBack: () -> Unit,
    onShowToast: (String, String?) -> Unit,
    snackbarState: SnackbarHostState,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val isZh = s.isZh
    var themeBtnOrigin by remember { mutableStateOf<Offset?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            backgroundColor = colors.bg,
            contentHorizontalPadding = OpuixTheme.spacing.settingsHorizontal,
            topBar = {
                ChromeTopBar(
                    title = component.displayTitle(isZh),
                    largeTitle = false,
                    navigationIcon = OpuixIcons.ArrowBack,
                    navigationDescription = s.cdGoBack,
                    onNavigationClick = onBack,
                    actions = listOf(
                        ConnectedIconButtonAction(
                            icon = if (isDark) OpuixIcons.Sun else OpuixIcons.Moon,
                            contentDescription = if (isDark) s.moreSwitchLight else s.moreSwitchDark,
                            active = false,
                            onClickWithOrigin = { tapOrigin -> onToggleTheme(tapOrigin) },
                            onClick = { onToggleTheme(themeBtnOrigin) },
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
                    .imePadding()
                    .navigationBarsPadding()
                    .padding(bottom = 40.dp),
                contentAlignment = Alignment.TopCenter,
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 728.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(OpuixTheme.spacing.segmentedSectionGap),
                ) {
                    // Concise component header card (full-width title/subtitle, badge on top meta row)
                    Card(bordered = false, color = colors.surface, shape = RoundedCornerShape(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(colors.surfaceAlt),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(component.icon, size = 18.dp, tint = colors.accent)
                                }
                                Text(
                                    text = component.titleEn,
                                    style = OpuixTheme.typography.code.copy(fontSize = 12.sp),
                                    color = colors.textTertiary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Tag(
                                label = s.catTitles[component.category] ?: component.category.title,
                                tone = StatusTone.Neutral,
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = component.displayTitle(isZh),
                            style = OpuixTheme.typography.bodyLargeEmphasized,
                            color = colors.textPrimary,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = component.displaySummary(isZh),
                            style = OpuixTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }

                    when (component) {
                        ShowcaseComponentId.ChromeTopBar -> PreviewChromeTopBar(isZh)
                        ShowcaseComponentId.NavigationBar -> PreviewNavigationBar(isZh)
                        ShowcaseComponentId.NavigationRail -> PreviewNavigationRail(isZh)
                        ShowcaseComponentId.DepthDrawer -> PreviewDepthDrawer(isZh)
                        ShowcaseComponentId.SearchBars -> PreviewSearchBars(isZh, onShowToast)
                        ShowcaseComponentId.Button -> PreviewButton(isZh, onShowToast)
                        ShowcaseComponentId.CircularAndIconButton -> PreviewCircularAndIconButton(isZh, onShowToast)
                        ShowcaseComponentId.ConnectedButtonGroup -> PreviewConnectedButtonGroup(isZh)
                        ShowcaseComponentId.ExtendedFab -> PreviewExtendedFab(isZh, onShowToast)
                        ShowcaseComponentId.TextField -> PreviewTextField(isZh)
                        ShowcaseComponentId.ExpandingWideTextArea -> PreviewExpandingWideTextArea(
                            isZh = isZh,
                            onOpenFullScreenEditor = onOpenAddTextContent,
                            onShowToast = onShowToast,
                        )
                        ShowcaseComponentId.ComposerBar -> PreviewComposerBar(isZh, onShowToast)
                        ShowcaseComponentId.VoiceDock -> PreviewVoiceDock(isZh, onOpenVoiceMode, onShowToast)
                        ShowcaseComponentId.Slider -> PreviewSlider(isZh)
                        ShowcaseComponentId.RangeSlider -> PreviewRangeSlider(isZh)
                        ShowcaseComponentId.VerticalSlider -> PreviewVerticalSlider(isZh)
                        ShowcaseComponentId.SurfaceCards -> PreviewSurfaceCards(isZh)
                        ShowcaseComponentId.SelectionControls -> PreviewSelectionControls(isZh)
                        ShowcaseComponentId.PreferenceRows -> PreviewPreferenceRows(
                            isZh = isZh,
                            colorMode = colorMode,
                            onColorModeChange = onColorModeChange,
                            onShowToast = onShowToast,
                        )
                        ShowcaseComponentId.DropdownMenus -> PreviewDropdownMenus(isZh, onShowToast)
                        ShowcaseComponentId.MediaCardsAndCarousels -> PreviewMediaCardsAndCarousels(
                            isZh = isZh,
                            onOpenExploreMedia = onOpenExploreMedia,
                        )
                        ShowcaseComponentId.ChipsAndTags -> PreviewChipsAndTags(isZh)
                        ShowcaseComponentId.SegmentedControls -> PreviewSegmentedControls(isZh)
                        ShowcaseComponentId.LinearAndQuotaProgress -> PreviewLinearAndQuotaProgress(isZh)
                        ShowcaseComponentId.VerticalAndAutoProgress -> PreviewVerticalAndAutoProgress(isZh)
                        ShowcaseComponentId.CircularSpinners -> PreviewCircularSpinners(isZh)
                        ShowcaseComponentId.ModalDialog -> PreviewModalDialog(isZh, onShowToast)
                        ShowcaseComponentId.InputDialog -> PreviewInputDialog(isZh, onShowToast)
                        ShowcaseComponentId.Snackbars -> PreviewSnackbars(isZh, snackbarState, onShowToast)
                        ShowcaseComponentId.HalfScreenActionSheet -> PreviewHalfScreenActionSheet(isZh, onShowToast)
                        ShowcaseComponentId.InlineBanners -> PreviewInlineBanners(isZh)
                        ShowcaseComponentId.TypographyScale -> PreviewTypographyScale(isZh)
                        ShowcaseComponentId.CodeAndMarkdown -> PreviewCodeAndMarkdown(isZh, onShowToast)
                        ShowcaseComponentId.BrandAndSnowfall -> PreviewBrandAndSnowfall(isZh)
                        ShowcaseComponentId.CircularThemeReveal -> PreviewCircularThemeReveal(isZh, isDark, onToggleTheme)
                    }
                }
            }
        }

        TopSnackbarHost(
            state = snackbarState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 64.dp, start = 16.dp, end = 16.dp)
                .zIndex(8f),
        )
    }
}

@Composable
private fun PreviewChromeTopBar(isZh: Boolean) {
    val colors = OpuixTheme.colors
    var collapse by remember { mutableFloatStateOf(0f) }
    var searchOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    Card(bordered = true) {
        Text(
            if (isZh) "实时顶栏与折叠标题预览" else "Live ChromeTopBar & Collapsing Title",
            style = OpuixTheme.typography.bodyMediumEmphasized,
            color = colors.textPrimary,
        )
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.bg)
                .border(1.dp, colors.borderSubtle, RoundedCornerShape(16.dp)),
        ) {
            ChromeTopBar(
                title = if (isZh) "组件标题" else "Components",
                largeTitle = true,
                collapseProgress = collapse,
                navigationIcon = OpuixIcons.MenuAsymmetric,
                onNavigationClick = {},
                searchActive = searchOpen,
                searchQuery = query,
                onSearchQueryChange = { query = it },
                onSearchClose = { searchOpen = false; query = "" },
                actions = listOf(
                    ConnectedIconButtonAction(OpuixIcons.Search, contentDescription = "Search", onClick = { searchOpen = true }),
                    ConnectedIconButtonAction(OpuixIcons.MoreVertical, contentDescription = "More", onClick = {}),
                ),
            )
        }
        Spacer(Modifier.height(14.dp))
        PreviewSliderRow(
            label = if (isZh) "折叠进度" else "Collapse progress",
            valueText = "${(collapse * 100f).roundToInt()}%",
            value = collapse,
            onValueChange = { collapse = it },
        )
    }
}

@Composable
private fun PreviewNavigationBar(isZh: Boolean) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    var styleIdx by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(0) }
    var showLabels by remember { mutableStateOf(false) }
    val items = remember(s) {
        listOf(
            NavigationBarItem(s.tabChat, OpuixIcons.Chats, OpuixIcons.ChatsFilled),
            NavigationBarItem(s.tabProjects, OpuixIcons.Projects, OpuixIcons.ProjectsFilled, showDot = true),
            NavigationBarItem(s.tabCode, OpuixIcons.Code, OpuixIcons.CodeFilled),
            NavigationBarItem(s.tabArtifacts, OpuixIcons.Artifacts, OpuixIcons.ArtifactsFilled),
        )
    }
    Card(bordered = true) {
        SegmentedControl(
            options = listOf(s.showcase.navStyleMinimalShort, s.showcase.navStylePillShort, s.showcase.navStyleDockedShort),
            selectedIndex = styleIdx,
            onSelect = { styleIdx = it },
        )
        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.bg)
                .border(1.dp, colors.borderSubtle, RoundedCornerShape(16.dp)),
        ) {
            NavigationBar(
                items = items,
                selectedIndex = selected,
                onSelect = { selected = it },
                style = when (styleIdx) {
                    1 -> NavigationBarStyle.FloatingPill
                    2 -> NavigationBarStyle.Docked
                    else -> NavigationBarStyle.Minimal
                },
                showLabels = showLabels || styleIdx == 2,
            )
        }
    }
    SegmentedCardGroup {
        SuperSwitch(
            title = if (isZh) "显示标签文字" else "Show labels",
            checked = showLabels,
            onCheckedChange = { showLabels = it },
            position = SegmentedItemPosition.Single,
        )
    }
}

@Composable
private fun PreviewNavigationRail(isZh: Boolean) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    var selected by remember { mutableIntStateOf(1) }
    val items = remember(s) {
        listOf(
            NavigationBarItem(s.tabChat, OpuixIcons.Chats, OpuixIcons.ChatsFilled),
            NavigationBarItem(s.tabProjects, OpuixIcons.Projects, OpuixIcons.ProjectsFilled),
            NavigationBarItem(s.tabCode, OpuixIcons.Code, OpuixIcons.CodeFilled),
            NavigationBarItem(s.tabArtifacts, OpuixIcons.Artifacts, OpuixIcons.ArtifactsFilled),
        )
    }
    Card(bordered = true) {
        Text(
            if (isZh) "中/宽屏侧边导航栏预览" else "Medium / Expanded Navigation Rail",
            style = OpuixTheme.typography.bodyMediumEmphasized,
            color = colors.textPrimary,
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(colors.bg)
                .border(1.dp, colors.borderSubtle, RoundedCornerShape(18.dp)),
        ) {
            OpuixNavigationRail(
                items = items,
                selectedIndex = selected,
                onSelect = { selected = it },
                primaryActionIcon = OpuixIcons.ComposeEdit,
                onPrimaryActionClick = {},
                showSearchAction = true,
                onSearchClick = {},
                onSettingsClick = {},
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .padding(12.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surfaceSheet),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = items[selected].label,
                    style = OpuixTheme.typography.headline,
                    color = colors.textPrimary,
                )
            }
        }
    }
}

@Composable
private fun PreviewDepthDrawer(isZh: Boolean) {
    val colors = OpuixTheme.colors
    var open by remember { mutableStateOf(false) }
    val progress by animateFloatAsState(
        targetValue = if (open) 1f else 0f,
        animationSpec = tween(260),
        label = "previewDrawerDepth",
    )
    Card(bordered = true) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (isZh) "景深缩放侧滑抽屉" else "Depth Scaling Drawer",
                style = OpuixTheme.typography.bodyMediumEmphasized,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            Button(
                text = if (open) (if (isZh) "收起抽屉" else "Close") else (if (isZh) "展开抽屉" else "Open"),
                onClick = { open = !open },
                variant = ButtonVariant.Primary,
                size = ButtonSize.Compact,
            )
        }
        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(128.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (colors.isDark) Color.Black else colors.surfaceDrawer),
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("Opuix", style = OpuixTheme.typography.headline, color = colors.textPrimary)
                Text(if (isZh) "最近对话" else "Recents", style = OpuixTheme.typography.bodySmall, color = colors.textTertiary)
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val scale = 1f - 0.08f * progress
                        scaleX = scale
                        scaleY = scale
                        translationX = size.width * 0.44f * progress
                    }
                    .clip(RoundedCornerShape((22f * progress).dp))
                    .background(colors.surfaceSheet)
                    .border(1.dp, colors.borderSubtle, RoundedCornerShape((22f * progress).dp))
                    .padding(16.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = "${if (isZh) "主画布偏移" else "Sheet progress"} ${(progress * 100f).roundToInt()}%",
                    style = OpuixTheme.typography.bodyMediumEmphasized,
                    color = colors.textPrimary,
                )
            }
        }
    }
}

@Composable
private fun PreviewSearchBars(isZh: Boolean, onShowToast: (String, String?) -> Unit) {
    val colors = OpuixTheme.colors
    var topQuery by remember { mutableStateOf("") }
    var capsuleQuery by remember { mutableStateOf("") }
    Card(bordered = true) {
        Text(
            text = if (isZh) "搜索顶栏 SearchTopBar" else "SearchTopBar",
            style = OpuixTheme.typography.bodyMediumEmphasized,
            color = colors.textPrimary,
        )
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(colors.bg),
        ) {
            SearchTopBar(
                query = topQuery,
                onQueryChange = { topQuery = it },
                onBackClick = { topQuery = "" },
                placeholder = if (isZh) "搜索组件、图标或设置…" else "Search components, icons...",
                autoFocus = false,
                animateReveal = false,
                onSearchSubmit = { onShowToast(topQuery.ifBlank { "Search" }, null) },
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = if (isZh) "胶囊搜索框 OpuixSearchCapsuleField" else "OpuixSearchCapsuleField",
            style = OpuixTheme.typography.bodyMediumEmphasized,
            color = colors.textPrimary,
        )
        Spacer(Modifier.height(10.dp))
        OpuixSearchCapsuleField(
            value = capsuleQuery,
            onValueChange = { capsuleQuery = it },
            placeholder = if (isZh) "页内查找内容…" else "Find in conversation...",
            onClear = { capsuleQuery = "" },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PreviewButton(isZh: Boolean, onShowToast: (String, String?) -> Unit) {
    var loading by remember { mutableStateOf(false) }
    var enabled by remember { mutableStateOf(true) }
    Card(bordered = true) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(if (isZh) "主按钮" else "Primary", { onShowToast("Primary", null) }, variant = ButtonVariant.Primary, enabled = enabled, loading = loading)
            Button(if (isZh) "强调按钮" else "Accent", { onShowToast("Accent", null) }, variant = ButtonVariant.Accent, enabled = enabled, loading = loading)
            Button(if (isZh) "次按钮" else "Secondary", { onShowToast("Secondary", null) }, variant = ButtonVariant.Secondary, enabled = enabled)
            Button(if (isZh) "幽灵按钮" else "Ghost", { onShowToast("Ghost", null) }, variant = ButtonVariant.Ghost, enabled = enabled)
            Button(if (isZh) "危险按钮" else "Destructive", { onShowToast("Destructive", null) }, variant = ButtonVariant.Destructive, enabled = enabled)
        }
        Spacer(Modifier.height(12.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button("Compact", {}, size = ButtonSize.Compact, enabled = enabled)
            Button("Regular", {}, size = ButtonSize.Regular, enabled = enabled)
            Button("Large", {}, size = ButtonSize.Large, enabled = enabled)
        }
    }
    SegmentedCardGroup {
        SuperSwitch(if (isZh) "加载中状态" else "Loading state", checked = loading, onCheckedChange = { loading = it }, position = SegmentedItemPosition.First)
        SuperSwitch(if (isZh) "启用交互" else "Enabled", checked = enabled, onCheckedChange = { enabled = it }, position = SegmentedItemPosition.Last)
    }
}

@Composable
private fun PreviewCircularAndIconButton(isZh: Boolean, onShowToast: (String, String?) -> Unit) {
    val colors = OpuixTheme.colors
    Card(bordered = true) {
        Text(
            if (isZh) "长按顶栏圆形按钮可显示黑色气泡提示" else "Long-press circular buttons to preview tooltip pill",
            style = OpuixTheme.typography.bodySmall,
            color = colors.textSecondary,
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            CircularIconButton(OpuixIcons.ArrowBack, onClick = { onShowToast("Back", null) }, contentDescription = if (isZh) "返回" else "Back")
            CircularIconButton(OpuixIcons.Search, onClick = { onShowToast("Search", null) }, contentDescription = if (isZh) "搜索" else "Search")
            CircularIconButton(OpuixIcons.Snowflake, onClick = { onShowToast("Snow", null) }, contentDescription = if (isZh) "飘雪" else "Snowfall")
            CircularIconButton(OpuixIcons.SnowflakeSlash, onClick = { onShowToast("Snow off", null) }, contentDescription = if (isZh) "关闭飘雪" else "Snow off")
            IconButton(OpuixIcons.Heart, onClick = { onShowToast("Like", null) }, contentDescription = if (isZh) "喜欢" else "Favorite")
        }
    }
}

@Composable
private fun PreviewConnectedButtonGroup(isZh: Boolean) {
    var activeFilter by remember { mutableStateOf(false) }
    var activeMenu by remember { mutableStateOf(false) }
    var snowOn by remember { mutableStateOf(true) }
    Card(bordered = true) {
        Text(
            if (isZh) "点击激活后从非对称圆角平滑展开为等四边圆角矩形" else "Active buttons morph smoothly from asymmetric to uniform corners",
            style = OpuixTheme.typography.bodySmall,
            color = OpuixTheme.colors.textSecondary,
        )
        Spacer(Modifier.height(12.dp))
        ConnectedIconButtonGroup(
            actions = listOf(
                ConnectedIconButtonAction(
                    icon = OpuixIcons.FilterLines,
                    contentDescription = if (isZh) "筛选" else "Filter",
                    active = activeFilter,
                    solidActive = activeFilter,
                    onClick = { activeFilter = !activeFilter },
                ),
                ConnectedIconButtonAction(
                    icon = if (snowOn) OpuixIcons.Snowflake else OpuixIcons.SnowflakeSlash,
                    contentDescription = if (isZh) "冬日飘雪" else "Snowfall",
                    active = false,
                    onClick = { snowOn = !snowOn },
                ),
                ConnectedIconButtonAction(
                    icon = OpuixIcons.MoreVertical,
                    contentDescription = if (isZh) "更多选项" else "More",
                    active = activeMenu,
                    onClick = { activeMenu = !activeMenu },
                ),
            ),
        )
    }
}

@Composable
private fun PreviewExtendedFab(isZh: Boolean, onShowToast: (String, String?) -> Unit) {
    Card(bordered = true) {
        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
            ExtendedFab(
                text = if (isZh) "新建项目" else "New project",
                icon = OpuixIcons.Add,
                onClick = { onShowToast(if (isZh) "已点击悬浮按钮" else "ExtendedFab tapped", null) },
            )
        }
    }
}

@Composable
private fun PreviewTextField(isZh: Boolean) {
    var single by remember { mutableStateOf("") }
    var multi by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    Card(bordered = true) {
        TextField(
            value = single,
            onValueChange = { single = it },
            label = if (isZh) "单行输入框" else "Single-line TextField",
            placeholder = if (isZh) "输入名称或关键字…" else "Enter title or keyword...",
            errorText = if (isError) (if (isZh) "请输入有效内容" else "Validation error state") else null,
            leadingIcon = OpuixIcons.ComposeEdit,
        )
        Spacer(Modifier.height(12.dp))
        TextField(
            value = multi,
            onValueChange = { multi = it },
            label = if (isZh) "多行输入框" else "Multi-line TextField",
            placeholder = if (isZh) "输入多行说明文本…" else "Write multi-line instructions...",
            singleLine = false,
            minLines = 3,
            maxLines = 6,
        )
    }
    SegmentedCardGroup {
        SuperSwitch(
            title = if (isZh) "显示错误态边框" else "Error border state",
            checked = isError,
            onCheckedChange = { isError = it },
            position = SegmentedItemPosition.Single,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PreviewExpandingWideTextArea(
    isZh: Boolean,
    onOpenFullScreenEditor: () -> Unit,
    onShowToast: (String, String?) -> Unit,
) {
    val colors = OpuixTheme.colors
    var draft by remember {
        mutableStateOf(
            if (isZh) {
                "这是一个可独立预览的宽编辑框（OpuixExpandingTextArea）。\n支持多行自由输入、聚焦高亮边框，以及全屏模式下随输入法自适应抬升底部边距。"
            } else {
                "Standalone preview for OpuixExpandingTextArea.\nSupports full-width multi-line editing, live focus ring, and IME-synchronized bottom inset clearance."
            },
        )
    }
    var enabled by remember { mutableStateOf(true) }
    val lineCount = draft.lines().size

    Card(bordered = true) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (isZh) "宽编辑框实时交互" else "Wide Expanding Text Area",
                style = OpuixTheme.typography.bodyMediumEmphasized,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "${draft.length} ${if (isZh) "字" else "chars"} · $lineCount ${if (isZh) "行" else "lines"}",
                style = OpuixTheme.typography.numeric,
                color = colors.textTertiary,
                maxLines = 1,
            )
        }
        Spacer(Modifier.height(12.dp))
        OpuixExpandingTextArea(
            value = draft,
            onValueChange = { draft = it },
            placeholder = if (isZh) "在此输入或粘贴长段文本内容…" else "Type or paste long-form content here...",
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 180.dp, max = 280.dp),
        )
        Spacer(Modifier.height(12.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                text = if (isZh) "全屏自适应编辑页" else "Full-Screen IME Editor",
                onClick = onOpenFullScreenEditor,
                variant = ButtonVariant.Primary,
                size = ButtonSize.Compact,
                leadingIcon = OpuixIcons.ExternalLink,
            )
            Button(
                text = if (isZh) "清空内容" else "Clear",
                onClick = {
                    draft = ""
                    onShowToast(if (isZh) "已清空编辑框" else "Cleared editor", null)
                },
                variant = ButtonVariant.Secondary,
                size = ButtonSize.Compact,
            )
        }
    }
    SegmentedCardGroup {
        SuperSwitch(
            title = if (isZh) "允许编辑" else "Editable",
            checked = enabled,
            onCheckedChange = { enabled = it },
            position = SegmentedItemPosition.Single,
        )
    }
}

@Composable
private fun PreviewComposerBar(isZh: Boolean, onShowToast: (String, String?) -> Unit) {
    var text by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(true) }
    var incognito by remember { mutableStateOf(false) }
    var snowOn by remember { mutableStateOf(false) }
    val snowfallState = rememberSnowfallState()
    Card(bordered = true) {
        ComposerBar(
            value = text,
            onValueChange = { text = it },
            placeholder = if (incognito) {
                if (isZh) "无痕提问" else "Ask in Incognito"
            } else {
                if (isZh) "向 Opuix 提问" else "Ask Opuix"
            },
            isFocusedExpanded = expanded,
            incognito = incognito,
            snowfallEnabled = snowOn,
            snowfallState = snowfallState,
            modelLabel = "Opns 5.6",
            effortLabel = if (isZh) "最大" else "Max",
            onModelClick = { onShowToast("Opns 5.6 Max", null) },
            onPrimaryActionClick = {
                if (text.isNotBlank()) {
                    onShowToast(text, null)
                    text = ""
                }
            },
        )
    }
    SegmentedCardGroup {
        SuperSwitch(if (isZh) "2 行展开模式（显示模型栏）" else "2-row expanded state", checked = expanded, onCheckedChange = { expanded = it }, position = SegmentedItemPosition.First)
        SuperSwitch(if (isZh) "无痕模式均分虚线边框" else "Incognito dashed border", checked = incognito, onCheckedChange = { incognito = it }, position = SegmentedItemPosition.Middle)
        SuperSwitch(if (isZh) "顶部冬日积雪效果" else "Winter snowdrift cap", checked = snowOn, onCheckedChange = { snowOn = it }, position = SegmentedItemPosition.Last)
    }
}

@Composable
private fun PreviewVoiceDock(
    isZh: Boolean,
    onOpenVoiceMode: () -> Unit,
    onShowToast: (String, String?) -> Unit,
) {
    var muted by remember { mutableStateOf(false) }
    var speakerMuted by remember { mutableStateOf(false) }
    var connecting by remember { mutableStateOf(false) }
    Card(bordered = true) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(OpuixTheme.colors.surfaceSheet)
                .padding(vertical = 12.dp),
        ) {
            VoiceDockControls(
                onClose = { onShowToast(if (isZh) "结束语音演示" else "Closed voice dock", null) },
                isMuted = muted,
                onMuteToggle = { muted = !muted },
                modelLabel = "Opns 5.6",
                onModelClick = { onShowToast("Opns 5.6", null) },
                onAttachClick = { onShowToast(if (isZh) "添加附件" else "Attach", null) },
                isSpeakerMuted = speakerMuted,
                onSpeakerToggle = { speakerMuted = !speakerMuted },
                isConnecting = connecting,
                interimCaption = if (muted) null else (if (isZh) "正在聆听您的实时语音…" else "Listening to live audio..."),
            )
        }
        Spacer(Modifier.height(12.dp))
        Button(
            text = if (isZh) "进入完整实时语音体验" else "Launch Full Live Voice",
            onClick = onOpenVoiceMode,
            variant = ButtonVariant.Primary,
            fullWidth = true,
            leadingIcon = OpuixIcons.VoiceWaveform,
        )
    }
    SegmentedCardGroup {
        SuperSwitch(if (isZh) "连接中转圈态" else "Connecting state", checked = connecting, onCheckedChange = { connecting = it }, position = SegmentedItemPosition.First)
        SuperSwitch(if (isZh) "麦克风静音" else "Mic muted", checked = muted, onCheckedChange = { muted = it }, position = SegmentedItemPosition.Middle)
        SuperSwitch(if (isZh) "扬声器静音" else "Speaker muted", checked = speakerMuted, onCheckedChange = { speakerMuted = it }, position = SegmentedItemPosition.Last)
    }
}

@Composable
private fun PreviewSlider(isZh: Boolean) {
    var continuous by remember { mutableFloatStateOf(0.48f) }
    var stepped by remember { mutableFloatStateOf(5f / 8f) }
    Card(bordered = true) {
        PreviewSliderRow(
            label = if (isZh) "连续滑块" else "Continuous slider",
            valueText = "${(continuous * 100f).roundToInt()}%",
            value = continuous,
            onValueChange = { continuous = it },
        )
        Spacer(Modifier.height(16.dp))
        PreviewSliderRow(
            label = if (isZh) "步进吸附滑块 (8 档)" else "Stepped slider (8 intervals)",
            valueText = "${(stepped * 8f).roundToInt()}/8",
            value = stepped,
            steps = 7,
            onValueChange = { stepped = it },
        )
        Spacer(Modifier.height(16.dp))
        PreviewSliderRow(
            label = if (isZh) "禁用态" else "Disabled",
            valueText = "50%",
            value = 0.5f,
            steps = 7,
            enabled = false,
            onValueChange = {},
        )
    }
}

@Composable
private fun PreviewRangeSlider(isZh: Boolean) {
    val colors = OpuixTheme.colors
    var range by remember { mutableStateOf(0.24f..0.76f) }
    var stepped by remember { mutableStateOf((1f / 6f)..(5f / 6f)) }
    Card(bordered = true) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(if (isZh) "连续范围（支持双滑块交叉互换）" else "Continuous range (crossover supported)", style = OpuixTheme.typography.bodyMediumEmphasized, color = colors.textPrimary, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(12.dp))
            Text("${(range.start * 100f).roundToInt()}% – ${(range.endInclusive * 100f).roundToInt()}%", style = OpuixTheme.typography.numeric, color = colors.textSecondary, maxLines = 1)
        }
        Spacer(Modifier.height(10.dp))
        OpuixRangeSlider(value = range, onValueChange = { range = it })
        Spacer(Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(if (isZh) "步进范围 (6 档)" else "Stepped range (6 intervals)", style = OpuixTheme.typography.bodyMediumEmphasized, color = colors.textPrimary, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(12.dp))
            Text("${(stepped.start * 6f).roundToInt()}/6 – ${(stepped.endInclusive * 6f).roundToInt()}/6", style = OpuixTheme.typography.numeric, color = colors.textSecondary, maxLines = 1)
        }
        Spacer(Modifier.height(10.dp))
        OpuixRangeSlider(value = stepped, onValueChange = { stepped = it }, steps = 5)
    }
}

@Composable
private fun PreviewVerticalSlider(isZh: Boolean) {
    val colors = OpuixTheme.colors
    var v1 by remember { mutableFloatStateOf(0.32f) }
    var v2 by remember { mutableFloatStateOf(5f / 6f) }
    var v3 by remember { mutableFloatStateOf(4f / 6f) }
    var v4 by remember { mutableFloatStateOf(0.55f) }
    Card(bordered = true) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OpuixVerticalSlider(value = v1, onValueChange = { v1 = it })
                Text(if (isZh) "连续" else "Normal", style = OpuixTheme.typography.caption, color = colors.textPrimary)
                Text("${(v1 * 100f).roundToInt()}%", style = OpuixTheme.typography.numeric, color = colors.textTertiary)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OpuixVerticalSlider(value = v2, onValueChange = { v2 = it }, steps = 5)
                Text(if (isZh) "步进" else "Steps", style = OpuixTheme.typography.caption, color = colors.textPrimary)
                Text("${(v2 * 6f).roundToInt()}/6", style = OpuixTheme.typography.numeric, color = colors.textTertiary)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OpuixVerticalSlider(value = v3, onValueChange = { v3 = it }, steps = 5, showPoints = true)
                Text(if (isZh) "节点" else "Points", style = OpuixTheme.typography.caption, color = colors.textPrimary)
                Text("${(v3 * 6f).roundToInt()}/6", style = OpuixTheme.typography.numeric, color = colors.textTertiary)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OpuixVerticalSlider(value = v4, onValueChange = { v4 = it }, activeColor = colors.interactive)
                Text(if (isZh) "强调" else "Accent", style = OpuixTheme.typography.caption, color = colors.textPrimary)
                Text("${(v4 * 100f).roundToInt()}%", style = OpuixTheme.typography.numeric, color = colors.textTertiary)
            }
        }
    }
}

@Composable
private fun PreviewSurfaceCards(isZh: Boolean) {
    val colors = OpuixTheme.colors
    Card(bordered = false, color = colors.surface) {
        Text(if (isZh) "无边框纯表面卡片" else "Borderless Surface Card", style = OpuixTheme.typography.bodyMediumEmphasized, color = colors.textPrimary)
        Spacer(Modifier.height(4.dp))
        Text(if (isZh) "以表面明度分层代替重投影，呈现克制纸面层次。" else "Uses subtle surface luminance separation instead of heavy shadows.", style = OpuixTheme.typography.bodySmall, color = colors.textSecondary)
    }
    Card(bordered = true) {
        Text(if (isZh) "细边框结构卡片" else "Hairline Bordered Card", style = OpuixTheme.typography.bodyMediumEmphasized, color = colors.textPrimary)
    }
    SegmentedCardGroup(title = if (isZh) "分段圆角卡片组" else "SegmentedCardGroup") {
        SuperArrow(title = if (isZh) "首行（上大圆角）" else "First segment", position = SegmentedItemPosition.First, onClick = {})
        SuperArrow(title = if (isZh) "中间行（4dp 衔接角）" else "Middle segment", position = SegmentedItemPosition.Middle, onClick = {})
        SuperArrow(title = if (isZh) "末行（下大圆角）" else "Last segment", position = SegmentedItemPosition.Last, onClick = {})
    }
}

@Composable
private fun PreviewSelectionControls(isZh: Boolean) {
    var sw by remember { mutableStateOf(true) }
    var cb by remember { mutableStateOf(true) }
    var radio by remember { mutableIntStateOf(0) }
    var checkAnim by remember { mutableStateOf(true) }
    SegmentedCardGroup {
        SuperSwitch(
            title = if (isZh) "支持滑动与松手吸附的开关" else "Draggable SuperSwitch",
            summary = if (isZh) "拖动滑块超过中线即吸附切换" else "Drag thumb past midpoint to toggle",
            checked = sw,
            onCheckedChange = { sw = it },
            position = SegmentedItemPosition.Single,
        )
    }
    Card(bordered = true) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = cb, onCheckedChange = { cb = it })
            RadioButton(selected = radio == 0, onClick = { radio = 0 })
            RadioButton(selected = radio == 1, onClick = { radio = 1 })
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(OpuixTheme.shapes.circle)
                    .background(OpuixTheme.colors.surfaceAlt)
                    .clickable { checkAnim = !checkAnim },
                contentAlignment = Alignment.Center,
            ) {
                AnimatedCheckmark(checked = checkAnim, size = 20.dp, color = OpuixTheme.colors.interactive, animateOnFirstCompose = true)
            }
        }
    }
}

@Composable
private fun PreviewPreferenceRows(
    isZh: Boolean,
    colorMode: Int,
    onColorModeChange: (Int, Offset?) -> Unit,
    onShowToast: (String, String?) -> Unit,
) {
    var selectedRow by remember { mutableIntStateOf(0) }
    SegmentedCardGroup {
        ColorModeSelector(
            selectedMode = colorMode,
            title = if (isZh) "颜色模式" else "Color mode",
            onModeSelected = { onColorModeChange(it, null) },
            onModeSelectedWithOrigin = { m, o -> onColorModeChange(m, o) },
            position = SegmentedItemPosition.First,
        )
        SuperArrow(
            title = if (isZh) "带右值的跳转行" else "SuperArrow with trailing text",
            rightText = "v1.0",
            leadingIcon = OpuixIcons.SettingsGear,
            position = SegmentedItemPosition.Middle,
            onClick = { onShowToast("SuperArrow", null) },
        )
        SuperSelectionRow(
            title = if (isZh) "单选行 · 自动模式" else "SuperSelectionRow · Auto",
            selected = selectedRow == 0,
            onClick = { selectedRow = 0 },
            position = SegmentedItemPosition.Middle,
        )
        SuperSelectionRow(
            title = if (isZh) "单选行 · 按需触发" else "SuperSelectionRow · On demand",
            selected = selectedRow == 1,
            onClick = { selectedRow = 1 },
            position = SegmentedItemPosition.Last,
        )
    }
}

@Composable
private fun PreviewDropdownMenus(isZh: Boolean, onShowToast: (String, String?) -> Unit) {
    var menuOpen by remember { mutableStateOf(false) }
    var selectedDrop by remember { mutableIntStateOf(0) }
    val options = remember(isZh) {
        listOf(
            DropdownOption(if (isZh) "新建对话" else "New chat", icon = OpuixIcons.ComposeEdit),
            DropdownOption(if (isZh) "置顶项目" else "Pin project", icon = OpuixIcons.Pin),
            DropdownOption(if (isZh) "导出 Markdown" else "Export Markdown", icon = OpuixIcons.Share),
            DropdownOption(if (isZh) "归档会话" else "Archive", icon = OpuixIcons.Archive, dividerBefore = true),
            DropdownOption(if (isZh) "删除" else "Delete", icon = OpuixIcons.Trash, destructive = true),
        )
    }
    val longOptions = remember(isZh) {
        (1..10).map { i -> DropdownOption(if (isZh) "长列表选项 #$i" else "Scrollable Option #$i") }
    }
    Card(bordered = true) {
        Box {
            Button(
                text = if (menuOpen) (if (isZh) "关闭下拉菜单" else "Close Dropdown") else (if (isZh) "展开下拉菜单" else "Open DropdownMenu"),
                onClick = { menuOpen = !menuOpen },
                variant = ButtonVariant.Secondary,
                leadingIcon = OpuixIcons.MoreVertical,
            )
            DropdownMenu(
                expanded = menuOpen,
                onDismissRequest = { menuOpen = false },
                options = options,
                alignment = Alignment.TopStart,
                offsetDp = DpOffset(0.dp, 48.dp),
                onOptionSelected = { idx -> onShowToast(options[idx].label, null) },
            )
        }
    }
    SegmentedCardGroup(title = if (isZh) "带上下渐变遮罩的长列表下拉" else "Scrollable SuperDropdown") {
        SuperDropdown(
            title = if (isZh) "滚动选择项" else "Scrollable picker",
            options = longOptions,
            selectedIndex = selectedDrop,
            onSelectedIndexChange = { selectedDrop = it },
            position = SegmentedItemPosition.Single,
            showValueRight = true,
        )
    }
}

@Composable
private fun PreviewMediaCardsAndCarousels(
    isZh: Boolean,
    onOpenExploreMedia: () -> Unit,
) {
    val slides = remember(isZh) { SampleMediaSlides.map { it.toOpuixSlide(isZh) } }
    val largeItem = SampleLargeCards.first()
    val small1 = SampleSmallCards[0]
    val small2 = SampleSmallCards[1]
    OpuixFanCardCarousel(
        slides = slides.take(5),
        onSlideClick = { onOpenExploreMedia() },
    )
    OpuixImageCarousel(
        slides = slides.take(4),
        onSlideClick = { onOpenExploreMedia() },
    )
    OpuixLargeMediaCard(
        title = largeItem.displayTitle(isZh),
        subtitle = largeItem.displaySubtitle(isZh),
        preset = largeItem.preset,
        badge = largeItem.displayBadge(isZh),
        onClick = onOpenExploreMedia,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OpuixSmallMediaCard(
            title = small1.displayTitle(isZh),
            subtitle = small1.displaySubtitle(isZh),
            preset = small1.preset,
            onClick = onOpenExploreMedia,
            modifier = Modifier.weight(1f),
        )
        OpuixSmallMediaCard(
            title = small2.displayTitle(isZh),
            subtitle = small2.displaySubtitle(isZh),
            preset = small2.preset,
            onClick = onOpenExploreMedia,
            modifier = Modifier.weight(1f),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PreviewChipsAndTags(isZh: Boolean) {
    var selectedChip by remember { mutableIntStateOf(0) }
    val labels = if (isZh) listOf("全部", "交互组件", "排版令牌", "动效") else listOf("All", "Interactive", "Tokens", "Motion")
    Card(bordered = true) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            labels.forEachIndexed { idx, label ->
                Chip(label = label, selected = selectedChip == idx, onClick = { selectedChip = idx })
            }
        }
        Spacer(Modifier.height(14.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Tag("Neutral", tone = StatusTone.Neutral)
            Tag("Info", tone = StatusTone.Info)
            Tag("Success", tone = StatusTone.Success)
            Tag("Warning", tone = StatusTone.Warning)
            Tag("Error", tone = StatusTone.Error)
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            StatusDot(StatusTone.Info)
            StatusDot(StatusTone.Success)
            StatusDot(StatusTone.Warning)
            StatusDot(StatusTone.Error)
        }
    }
}

@Composable
private fun PreviewSegmentedControls(isZh: Boolean) {
    var segIdx by remember { mutableIntStateOf(0) }
    var tabIdx by remember { mutableIntStateOf(1) }
    Card(bordered = true) {
        SegmentedControl(
            options = if (isZh) listOf("浅色", "深色", "跟随系统") else listOf("Light", "Dark", "System"),
            selectedIndex = segIdx,
            onSelect = { segIdx = it },
        )
        Spacer(Modifier.height(14.dp))
        SegmentedTabRow(
            tabs = if (isZh) listOf("概览", "参数", "动效") else listOf("Overview", "Props", "Motion"),
            selectedIndex = tabIdx,
            onTabSelected = { tabIdx = it },
        )
    }
}

@Composable
private fun PreviewLinearAndQuotaProgress(isZh: Boolean) {
    var progress by remember { mutableFloatStateOf(0.68f) }
    Card(bordered = true) {
        OpuixQuotaProgressBar(
            progress = progress,
            label = if (isZh) "实时额度阈值变色进度条" else "Quota tier color-shifting bar",
        )
        Spacer(Modifier.height(12.dp))
        OpuixLinearProgress(progress = progress, height = 8.dp)
        Spacer(Modifier.height(10.dp))
        OpuixLinearProgress(progress = null, height = 6.dp)
        Spacer(Modifier.height(10.dp))
        MeterBar(
            progress = progress,
            label = if (isZh) "计量条 MeterBar" else "MeterBar",
            valueText = "${(progress * 100f).roundToInt()}%",
        )
        Spacer(Modifier.height(12.dp))
        OpuixSlider(value = progress, onValueChange = { progress = it })
    }
}

@Composable
private fun PreviewVerticalAndAutoProgress(isZh: Boolean) {
    val colors = OpuixTheme.colors
    val transition = rememberInfiniteTransition(label = "previewAutoProg")
    val auto by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "autoVal",
    )
    Card(bordered = true) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (isZh) "自动往复横向与纵向进度条" else "Auto-Oscillating Linear & Vertical",
                style = OpuixTheme.typography.bodyMediumEmphasized,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = "${(auto * 100f).roundToInt()}%",
                style = OpuixTheme.typography.numeric,
                color = colors.textSecondary,
                maxLines = 1,
            )
        }
        Spacer(Modifier.height(12.dp))
        OpuixLinearProgress(progress = auto, height = 8.dp, animate = false)
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom,
        ) {
            OpuixVerticalProgress(progress = auto, animate = false)
            OpuixVerticalProgress(progress = 1f - auto, color = colors.accent, animate = false)
            OpuixVerticalProgress(progress = 0.72f, color = Color(0xFF2E7D32), animate = false)
            OpuixVerticalProgress(progress = 0.42f, color = Color(0xFFE59400), animate = false)
        }
    }
}

@Composable
private fun PreviewCircularSpinners(isZh: Boolean) {
    var determinate by remember { mutableFloatStateOf(0.62f) }
    var checked by remember { mutableStateOf(true) }
    Card(bordered = true) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OpuixCircularProgress(progress = null, size = 34.dp, strokeWidth = 3.2.dp)
            LoadingSpinner(size = 34.dp, strokeWidth = 3.dp)
            OpuixCircularProgress(progress = determinate, size = 34.dp, strokeWidth = 3.2.dp)
            Box(modifier = Modifier.clickable { checked = !checked }) {
                ChecklistRing(checked = checked)
            }
        }
        Spacer(Modifier.height(12.dp))
        PreviewSliderRow(
            label = if (isZh) "确定态环形进度" else "Determinate ring",
            valueText = "${(determinate * 100f).roundToInt()}%",
            value = determinate,
            onValueChange = { determinate = it },
        )
    }
}

@Composable
private fun PreviewModalDialog(isZh: Boolean, onShowToast: (String, String?) -> Unit) {
    var standardOpen by remember { mutableStateOf(false) }
    var destructiveOpen by remember { mutableStateOf(false) }
    var equalWidth by remember { mutableStateOf(true) }

    SegmentedCardGroup(title = if (isZh) "弹出 Dialog 实时触发" else "Live SuperDialog Triggers") {
        SuperArrow(
            title = if (isZh) "弹出标准模态弹窗" else "Open Standard SuperDialog",
            summary = if (isZh) "居中纸面浮层、平滑缩放与主/次按钮操作" else "Centered modal surface with primary & secondary actions",
            leadingIcon = OpuixIcons.Chat,
            position = SegmentedItemPosition.First,
            onClick = { standardOpen = true },
        )
        SuperArrow(
            title = if (isZh) "弹出危险操作确认弹窗" else "Open Destructive SuperDialog",
            summary = if (isZh) "珊瑚红高对比度危险确认按钮" else "High-contrast destructive confirmation styling",
            leadingIcon = OpuixIcons.Trash,
            position = SegmentedItemPosition.Last,
            onClick = { destructiveOpen = true },
        )
    }
    SegmentedCardGroup {
        SuperSwitch(
            title = if (isZh) "底部双按钮等宽排布" else "Equal-width action buttons",
            checked = equalWidth,
            onCheckedChange = { equalWidth = it },
            position = SegmentedItemPosition.Single,
        )
    }

    SuperDialog(
        visible = standardOpen,
        onDismissRequest = { standardOpen = false },
        title = if (isZh) "应用当前组件配置？" else "Apply component preset?",
        description = if (isZh) "此预览弹窗支持点击外部遮罩关闭、系统返回键取消与平滑缩放退场。" else "Supports scrim dismissal, back navigation, and smooth spring exit.",
        confirmText = if (isZh) "确认应用" else "Apply",
        dismissText = if (isZh) "取消" else "Cancel",
        equalWidthActions = equalWidth,
        onConfirm = {
            standardOpen = false
            onShowToast(if (isZh) "已确认标准弹窗" else "Standard dialog confirmed", null)
        },
    )
    SuperDialog(
        visible = destructiveOpen,
        onDismissRequest = { destructiveOpen = false },
        title = if (isZh) "删除此预览记录？" else "Delete preview item?",
        description = if (isZh) "删除后该演示条目将从列表移除，可随时通过撤销恢复。" else "Removes the sample entry immediately. You can undo from the snackbar.",
        confirmText = if (isZh) "删除" else "Delete",
        dismissText = if (isZh) "保留" else "Keep",
        destructive = true,
        equalWidthActions = equalWidth,
        onConfirm = {
            destructiveOpen = false
            onShowToast(if (isZh) "已删除示例记录" else "Deleted sample item", if (isZh) "撤销" else "Undo")
        },
    )
}

@Composable
private fun PreviewInputDialog(isZh: Boolean, onShowToast: (String, String?) -> Unit) {
    var singleOpen by remember { mutableStateOf(false) }
    var multiOpen by remember { mutableStateOf(false) }
    var savedTitle by remember { mutableStateOf(if (isZh) "Opuix 设计规范草稿" else "Opuix Design Spec") }
    var titleDraft by remember { mutableStateOf(savedTitle) }
    var multiDraft by remember { mutableStateOf(if (isZh) "使用简洁、克制、富有呼吸感的排版节奏。" else "Keep spacing generous and typography calm.") }

    SegmentedCardGroup(title = if (isZh) "带编辑框弹窗预览" else "SuperInputDialog Previews") {
        SuperArrow(
            title = if (isZh) "单行重命名弹窗" else "Single-line Rename Dialog",
            summary = savedTitle,
            leadingIcon = OpuixIcons.ComposeEdit,
            position = SegmentedItemPosition.First,
            onClick = {
                titleDraft = savedTitle
                singleOpen = true
            },
        )
        SuperArrow(
            title = if (isZh) "多行宽编辑框弹窗" else "Multi-line Wide Input Dialog",
            summary = multiDraft,
            leadingIcon = OpuixIcons.File,
            position = SegmentedItemPosition.Last,
            onClick = { multiOpen = true },
        )
    }

    SuperInputDialog(
        visible = singleOpen,
        onDismissRequest = { singleOpen = false },
        title = if (isZh) "重命名会话" else "Rename conversation",
        value = titleDraft,
        onValueChange = { titleDraft = it },
        placeholder = if (isZh) "输入新名称" else "Enter a new title",
        confirmText = if (isZh) "保存" else "Save",
        dismissText = if (isZh) "取消" else "Cancel",
        confirmEnabled = titleDraft.trim().isNotEmpty(),
        singleLine = true,
        autoSelectAllOnOpen = true,
        onConfirm = {
            savedTitle = titleDraft.trim()
            singleOpen = false
            onShowToast(if (isZh) "已更新标题" else "Title updated", null)
        },
    )
    SuperInputDialog(
        visible = multiOpen,
        onDismissRequest = { multiOpen = false },
        title = if (isZh) "编辑项目说明" else "Project instructions",
        value = multiDraft,
        onValueChange = { multiDraft = it },
        placeholder = if (isZh) "输入多行说明文本…" else "Write instructions...",
        confirmText = if (isZh) "保存" else "Save",
        dismissText = if (isZh) "取消" else "Cancel",
        confirmEnabled = true,
        singleLine = false,
        minHeight = 148.dp,
        onConfirm = {
            multiOpen = false
            onShowToast(if (isZh) "已保存多行说明" else "Instructions saved", null)
        },
    )
}

@Composable
private fun PreviewSnackbars(
    isZh: Boolean,
    snackbarState: SnackbarHostState,
    onShowToast: (String, String?) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var stackCount by remember { mutableIntStateOf(0) }

    SegmentedCardGroup(title = if (isZh) "顶部下滑 & 底部上滑 Snackbar 实时预览" else "Top-Down & Bottom-Up Snackbar Previews") {
        SuperArrow(
            title = if (isZh) "顶部下滑错误横幅（含重试按钮）" else "Top-Down Error Banner (Retry)",
            summary = if (isZh) "从顶栏下方柔和滑入，支持重试与手动关闭" else "Slides down below top bar with Retry & Dismiss",
            leadingIcon = OpuixIcons.Warning,
            position = SegmentedItemPosition.First,
            onClick = {
                snackbarState.show(
                    message = if (isZh) "网络连接异常" else "Connection error",
                    subtitle = if (isZh) "无法连接到服务，请点击重试" else "Unable to reach service",
                    position = SnackbarPosition.Top,
                    action = if (isZh) "重试" else "Retry",
                    showDismissIcon = true,
                    persistent = true,
                    onAction = { onShowToast(if (isZh) "已触发重试" else "Retry triggered", null) },
                )
            },
        )
        SuperArrow(
            title = if (isZh) "顶部下滑语音结束横幅（含赞/踩）" else "Top-Down Voice Ended Banner",
            summary = if (isZh) "点击赞/踩后联动弹出底部确认提示" else "Tapping thumbs transitions cleanly to bottom toast",
            leadingIcon = OpuixIcons.VoiceWaveform,
            position = SegmentedItemPosition.Middle,
            onClick = {
                snackbarState.show(
                    message = if (isZh) "语音对话已结束" else "Voice chat ended",
                    subtitle = "37s",
                    position = SnackbarPosition.Top,
                    leadingIcon = OpuixIcons.VoiceWaveform,
                    showDismissIcon = true,
                    showFeedbackThumbs = true,
                    persistent = true,
                    onThumbFeedback = {
                        onShowToast(if (isZh) "感谢您的反馈。" else "Thanks for the feedback.", null)
                    },
                )
            },
        )
        SuperArrow(
            title = if (isZh) "底部上滑带操作 Snackbar" else "Bottom-Up Action Snackbar",
            summary = if (isZh) "带撤销操作胶囊的经典底部提示条" else "Bottom toast pill with Undo action",
            leadingIcon = OpuixIcons.Bell,
            position = SegmentedItemPosition.Middle,
            onClick = {
                onShowToast(
                    if (isZh) "设置已保存到本地预览" else "Changes saved to local preview",
                    if (isZh) "撤销" else "Undo",
                )
            },
        )
        SuperArrow(
            title = if (isZh) "连续触发 3 条向上堆叠 Snackbar" else "Trigger 3× Stacked Snackbars",
            summary = if (isZh) "验证多条提示流畅上推堆叠与独立淡出" else "Verifies multi-snackbar upward stacking & exit",
            leadingIcon = OpuixIcons.Layers,
            position = SegmentedItemPosition.Last,
            onClick = {
                scope.launch {
                    repeat(3) { step ->
                        stackCount += 1
                        onShowToast("${if (isZh) "堆叠通知" else "Stacked notice"} #$stackCount", null)
                        if (step < 2) delay(220L)
                    }
                }
            },
        )
    }
}

@Composable
private fun PreviewHalfScreenActionSheet(isZh: Boolean, onShowToast: (String, String?) -> Unit) {
    val colors = OpuixTheme.colors
    var actionSheetOpen by remember { mutableStateOf(false) }
    var heroSheetOpen by remember { mutableStateOf(false) }
    var tallSheetOpen by remember { mutableStateOf(false) }
    var showHandle by remember { mutableStateOf(true) }
    var centerTitle by remember { mutableStateOf(true) }

    SegmentedCardGroup(title = if (isZh) "弹出半屏操作栏实时预览" else "Half-Screen Action Sheet Previews") {
        SuperArrow(
            title = if (isZh) "弹出标准半屏操作栏" else "Open Half-Screen Action Sheet",
            summary = if (isZh) "含分组操作列表、手势拖拽收起与阻尼回弹" else "Action list sheet with velocity-aware drag-to-dismiss",
            leadingIcon = OpuixIcons.Scroll,
            position = SegmentedItemPosition.First,
            onClick = { actionSheetOpen = true },
        )
        SuperArrow(
            title = if (isZh) "弹出大圆角引导半屏面板 (42dp)" else "Open Hero Bottom Sheet (42dp)",
            summary = if (isZh) "大圆角顶部与全宽主/次胶囊按钮" else "42dp hero top radius with full-width pill buttons",
            leadingIcon = OpuixIcons.Sparkles,
            position = SegmentedItemPosition.Middle,
            onClick = { heroSheetOpen = true },
        )
        SuperArrow(
            title = if (isZh) "弹出非顶格长滚动选项卡 (84%)" else "Open Tall Non-Fullscreen Sheet (84%)",
            summary = if (isZh) "高比例滚动内容 + 上下渐变遮罩，不贴顶栏" else "84% height scrollable sheet with top scrim clearance",
            leadingIcon = OpuixIcons.Layers,
            position = SegmentedItemPosition.Last,
            onClick = { tallSheetOpen = true },
        )
    }
    SegmentedCardGroup {
        SuperSwitch(if (isZh) "显示顶部拖拽横条" else "Show drag handle", checked = showHandle, onCheckedChange = { showHandle = it }, position = SegmentedItemPosition.First)
        SuperSwitch(if (isZh) "标题居中" else "Center sheet title", checked = centerTitle, onCheckedChange = { centerTitle = it }, position = SegmentedItemPosition.Last)
    }

    // 1. Standard Half-Screen Action Bar with actionable rows
    SuperBottomSheet(
        visible = actionSheetOpen,
        onDismissRequest = { actionSheetOpen = false },
        title = if (isZh) "快捷操作栏" else "Quick Actions",
        showDragHandle = showHandle,
        centerTitle = centerTitle,
        containerColor = colors.bg,
    ) {
        val actionRows = listOf(
            Triple(if (isZh) "分享对话快照" else "Share snapshot", OpuixIcons.Share, false),
            Triple(if (isZh) "置顶当前会话" else "Pin conversation", OpuixIcons.Pin, false),
            Triple(if (isZh) "导出为 Markdown" else "Export Markdown", OpuixIcons.Copy, false),
            Triple(if (isZh) "归档会话" else "Archive chat", OpuixIcons.Archive, false),
            Triple(if (isZh) "删除会话" else "Delete chat", OpuixIcons.Trash, true),
        )
        SegmentedCardGroup {
            actionRows.forEachIndexed { idx, (label, icon, destructive) ->
                val pos = when (idx) {
                    0 -> SegmentedItemPosition.First
                    actionRows.lastIndex -> SegmentedItemPosition.Last
                    else -> SegmentedItemPosition.Middle
                }
                SuperArrow(
                    title = label,
                    leadingIcon = icon,
                    destructive = destructive,
                    showChevron = false,
                    position = pos,
                    onClick = {
                        actionSheetOpen = false
                        onShowToast(label, null)
                    },
                )
            }
        }
    }

    // 2. Hero Rounded Half-Screen Sheet
    SuperBottomSheet(
        visible = heroSheetOpen,
        onDismissRequest = { heroSheetOpen = false },
        title = if (isZh) "探索 Opuix 动效规范" else "Explore Opuix Motion",
        description = if (isZh) "顶部 42dp 柔和大圆角半屏卡片，支持下滑关闭与上拉阻尼拉伸。" else "Hero 42dp top-radius half-screen sheet with damped upward over-stretch.",
        heroTopRadius = true,
        showDragHandle = showHandle,
        centerTitle = centerTitle,
        primaryActionText = if (isZh) "立即体验" else "Get started",
        onPrimaryAction = {
            heroSheetOpen = false
            onShowToast(if (isZh) "已确认半屏操作" else "Hero sheet confirmed", null)
        },
        secondaryActionText = if (isZh) "稍后再看" else "Not now",
    )

    // 3. Tall Non-Fullscreen Scrollable Sheet (84% max height, 68dp top clearance)
    SuperBottomSheet(
        visible = tallSheetOpen,
        onDismissRequest = { tallSheetOpen = false },
        title = if (isZh) "扩展模型与配置列表" else "Extended Configuration List",
        showDragHandle = showHandle,
        centerTitle = centerTitle,
        containerColor = colors.bg,
        maxHeightFraction = 0.84f,
        topClearance = 68.dp,
    ) {
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 580.dp)
                .opuixScrollEdgeFade(scrollState)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            MoreOpuixModels.forEachIndexed { idx, model ->
                val pos = when (idx) {
                    0 -> SegmentedItemPosition.First
                    MoreOpuixModels.lastIndex -> SegmentedItemPosition.Last
                    else -> SegmentedItemPosition.Middle
                }
                SuperArrow(
                    title = model.name,
                    summary = if (isZh) model.descZh else model.descEn,
                    showChevron = false,
                    position = pos,
                    onClick = {
                        tallSheetOpen = false
                        onShowToast(model.name, null)
                    },
                )
            }
        }
    }
}

@Composable
private fun PreviewInlineBanners(isZh: Boolean) {
    Banner(title = if (isZh) "提示信息 Info" else "Info Banner", message = if (isZh) "用于说明当前上下文或轻提示。" else "Informational context callout.", tone = BannerTone.Info)
    Banner(title = if (isZh) "主题强调 Accent" else "Accent Banner", message = if (isZh) "配置已校验并通过全部检查。" else "Verification passed cleanly.", tone = BannerTone.Accent)
    Banner(title = if (isZh) "注意事项 Warning" else "Warning Banner", message = if (isZh) "高思考强度会消耗更多计算额度。" else "Max effort consumes more quota.", tone = BannerTone.Warning)
    Banner(title = if (isZh) "错误告警 Error" else "Error Banner", message = if (isZh) "该操作不可撤销，请先确认。" else "Destructive action requires confirmation.", tone = BannerTone.Error)
}

@Composable
private fun PreviewTypographyScale(isZh: Boolean) {
    val colors = OpuixTheme.colors
    val typography = OpuixTheme.typography
    val specimen = "您的账户已被禁用。Your account has been disabled. 0123456789 !@#\$%&"
    Card(bordered = false, color = colors.surface, shape = RoundedCornerShape(16.dp)) {
        Text(if (isZh) "衬线展示标题 Display Serif" else "Display Serif", style = typography.caption, color = colors.textTertiary)
        Text(specimen, style = typography.displaySerif.copy(fontSize = 24.sp, lineHeight = 32.sp), color = colors.textPrimary)
        Spacer(Modifier.height(12.dp))
        Text(if (isZh) "正文大号 Body Large (550)" else "Body Large Emphasized", style = typography.caption, color = colors.textTertiary)
        Text(specimen, style = typography.bodyLarge.copy(fontWeight = OpuixFontWeights.Emphasized), color = colors.textPrimary)
        Spacer(Modifier.height(12.dp))
        Text(if (isZh) "等宽代码 Code Mono" else "Code Mono", style = typography.caption, color = colors.textTertiary)
        Text(specimen, style = typography.code, color = colors.textSecondary)
    }
}

@Composable
private fun PreviewCodeAndMarkdown(isZh: Boolean, onShowToast: (String, String?) -> Unit) {
    CodeBlock(
        code = "val slider = OpuixSlider(\n    value = 0.68f,\n    steps = 7,\n    onValueChange = { /* tactile snap */ },\n)",
        language = "kotlin",
        onCopy = { onShowToast(if (isZh) "已复制代码" else "Code copied", null) },
    )
    Card(bordered = true) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (isZh) "内联代码：" else "Inline code:", style = OpuixTheme.typography.bodyMedium, color = OpuixTheme.colors.textPrimary)
            InlineCode("SuperBottomSheet")
        }
        Spacer(Modifier.height(12.dp))
        OpuixMarkdown(
            markdown = if (isZh) {
                "### Markdown 实时渲染\n- 支持**粗体强调**与 `行内代码`\n- 干净无冗余边框的排版呼吸感"
            } else {
                "### Live Markdown Preview\n- Supports **bold emphasis** and `inline code`\n- Calm, airy editorial vertical rhythm"
            },
        )
    }
}

@Composable
private fun PreviewBrandAndSnowfall(isZh: Boolean) {
    var snowOn by remember { mutableStateOf(true) }
    val snowfallState = rememberSnowfallState()
    Card(bordered = true) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(OpuixTheme.colors.surfaceSheet),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OpuixBrandMark(size = 54.dp, showSantaHat = snowOn)
                Text(
                    text = if (isZh) "Opuix 徽标与冬日飘雪层" else "Opuix Mark & Snowfall Layer",
                    style = OpuixTheme.typography.bodyMedium,
                    color = OpuixTheme.colors.textPrimary,
                )
            }
            OpuixSnowfallOverlay(
                visible = snowOn,
                state = snowfallState,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
    SegmentedCardGroup {
        SuperSwitch(
            title = if (isZh) "开启飘雪与圣诞帽" else "Enable Snowfall & Santa Hat",
            checked = snowOn,
            onCheckedChange = { snowOn = it },
            position = SegmentedItemPosition.Single,
        )
    }
}

@Composable
private fun PreviewCircularThemeReveal(
    isZh: Boolean,
    isDark: Boolean,
    onToggleTheme: (Offset?) -> Unit,
) {
    var btnOrigin by remember { mutableStateOf<Offset?>(null) }
    Card(bordered = true) {
        Text(
            text = if (isZh) "点击下方按钮将从点击坐标发起平滑圆形遮罩，切换全局明暗主题。" else "Tap below to trigger a smooth circular reveal theme transition from the button coordinates.",
            style = OpuixTheme.typography.bodySmall,
            color = OpuixTheme.colors.textSecondary,
        )
        Spacer(Modifier.height(14.dp))
        Button(
            text = if (isDark) (if (isZh) "圆形遮罩切换至浅色模式" else "Reveal Light Theme") else (if (isZh) "圆形遮罩切换至深色模式" else "Reveal Dark Theme"),
            onClick = { onToggleTheme(btnOrigin) },
            onClickWithOrigin = { tapOrigin -> onToggleTheme(tapOrigin) },
            variant = ButtonVariant.Primary,
            fullWidth = true,
            leadingIcon = if (isDark) OpuixIcons.Sun else OpuixIcons.Moon,
        )
    }
}

@Composable
private fun PreviewSliderRow(
    label: String,
    valueText: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    steps: Int = 0,
    enabled: Boolean = true,
) {
    val colors = OpuixTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = OpuixTheme.typography.bodyMediumEmphasized,
                color = if (enabled) colors.textPrimary else colors.textTertiary,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = valueText,
                style = OpuixTheme.typography.numeric,
                color = if (enabled) colors.textSecondary else colors.textTertiary,
                maxLines = 1,
            )
        }
        OpuixSlider(
            value = value,
            onValueChange = onValueChange,
            steps = steps,
            enabled = enabled,
        )
    }
}
