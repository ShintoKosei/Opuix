package com.nl8526.opuix.gallery

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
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
import com.nl8526.opuix.components.ChecklistRing
import com.nl8526.opuix.components.Chip
import com.nl8526.opuix.components.ChromeTopBar
import com.nl8526.opuix.components.CircularIconButton
import com.nl8526.opuix.components.ColorModeSelector
import com.nl8526.opuix.components.ComposerBar
import com.nl8526.opuix.components.ConnectedIconButtonAction
import com.nl8526.opuix.components.ConnectedIconButtonGroup
import com.nl8526.opuix.components.DropdownMenu
import com.nl8526.opuix.components.DropdownOption
import com.nl8526.opuix.components.ExtendedFab
import com.nl8526.opuix.components.Icon
import com.nl8526.opuix.components.IconButton
import com.nl8526.opuix.components.LoadingSpinner
import com.nl8526.opuix.components.MeterBar
import com.nl8526.opuix.components.NavigationBar
import com.nl8526.opuix.components.NavigationBarItem
import com.nl8526.opuix.components.NavigationBarStyle
import com.nl8526.opuix.components.Scaffold
import com.nl8526.opuix.components.SegmentedCardGroup
import com.nl8526.opuix.components.SegmentedControl
import com.nl8526.opuix.components.SegmentedItemPosition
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
import com.nl8526.opuix.components.OpuixCircularProgress
import com.nl8526.opuix.components.OpuixImageCarousel
import com.nl8526.opuix.components.OpuixLargeMediaCard
import com.nl8526.opuix.components.OpuixLinearProgress
import com.nl8526.opuix.components.OpuixQuotaProgressBar
import com.nl8526.opuix.components.OpuixRangeSlider
import com.nl8526.opuix.components.OpuixSearchCapsuleField
import com.nl8526.opuix.components.OpuixSlider
import com.nl8526.opuix.components.OpuixSmallMediaCard
import com.nl8526.opuix.components.OpuixVerticalProgress
import com.nl8526.opuix.components.OpuixVerticalSlider
import com.nl8526.opuix.icons.OpuixIcons
import com.nl8526.opuix.theme.OpuixFontWeights
import com.nl8526.opuix.theme.OpuixMotion
import com.nl8526.opuix.theme.OpuixTheme
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun ComponentShowcasePage(
    category: ShowcaseCategory,
    colorMode: Int,
    onColorModeChange: (Int, Offset?) -> Unit,
    isDark: Boolean,
    onOpenVoiceMode: () -> Unit,
    onOpenExploreMedia: () -> Unit,
    onOpenCategory: (ShowcaseCategory) -> Unit,
    onOpenComponentPreview: (ShowcaseComponentId) -> Unit = {},
    onToggleTheme: (Offset?) -> Unit,
    onBack: () -> Unit,
    onShowToast: (String, String?) -> Unit,
    snackbarState: SnackbarHostState,
    embeddedInSplitPane: Boolean = false,
    onOpenAddTextContent: () -> Unit = {},
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val catTitle = s.catTitles[category] ?: category.title
    var themeBtnOrigin by remember { mutableStateOf<Offset?>(null) }
    val pageBackground = if (embeddedInSplitPane) {
        if (colors.isDark) colors.surfaceSheet else colors.surfaceAlt
    } else {
        colors.bg
    }

    Box(modifier = Modifier.fillMaxSize()) {
    Scaffold(
        backgroundColor = pageBackground,
        contentHorizontalPadding = OpuixTheme.spacing.settingsHorizontal,
        topBar = {
            if (embeddedInSplitPane) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(pageBackground)
                        .padding(
                            horizontal = OpuixTheme.spacing.chromeHorizontal,
                            vertical = 10.dp,
                        )
                        .heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = catTitle,
                        style = OpuixTheme.typography.headline.copy(fontWeight = OpuixFontWeights.SemiBold),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 4.dp, end = 12.dp),
                    )
                    ConnectedIconButtonGroup(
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
                }
            } else {
                ChromeTopBar(
                    title = catTitle,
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
            }
        },
        snackbarHost = { SnackbarHost(state = snackbarState) },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .then(if (embeddedInSplitPane) Modifier else Modifier.navigationBarsPadding())
                .padding(bottom = 36.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 728.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(OpuixTheme.spacing.segmentedSectionGap),
            ) {
                val categoryComponents = remember(category) {
                    ShowcaseComponentId.entries.filter { it.category == category }
                }
                if (categoryComponents.isNotEmpty()) {
                    SegmentedCardGroup(
                        title = if (s.isZh) "独立组件预览（点按单项拉出预览）" else "Standalone Component Previews",
                    ) {
                        categoryComponents.forEachIndexed { idx, comp ->
                            val pos = when {
                                categoryComponents.size == 1 -> SegmentedItemPosition.Single
                                idx == 0 -> SegmentedItemPosition.First
                                idx == categoryComponents.lastIndex -> SegmentedItemPosition.Last
                                else -> SegmentedItemPosition.Middle
                            }
                            SuperArrow(
                                title = comp.displayTitle(s.isZh),
                                summary = comp.displaySummary(s.isZh),
                                leadingIcon = comp.icon,
                                position = pos,
                                onClick = { onOpenComponentPreview(comp) },
                            )
                        }
                    }
                }
                when (category) {
                    ShowcaseCategory.NavigationChrome -> NavigationChromeShowcase(onShowToast)
                    ShowcaseCategory.ButtonsActions -> ButtonsActionsShowcase(onShowToast)
                    ShowcaseCategory.InputsComposer -> InputsComposerShowcase(
                        onShowToast = onShowToast,
                        onOpenAddTextContent = onOpenAddTextContent,
                    )
                    ShowcaseCategory.CardsPreferences -> CardsPreferencesShowcase(
                        colorMode = colorMode,
                        onColorModeChange = onColorModeChange,
                        onOpenExploreMedia = onOpenExploreMedia,
                        onShowToast = onShowToast,
                    )
                    ShowcaseCategory.ChipsTagsProgress -> ChipsTagsProgressShowcase(
                        onOpenSliders = { onOpenCategory(ShowcaseCategory.InputsComposer) },
                        onShowToast = onShowToast,
                    )
                    ShowcaseCategory.OverlaysFeedback -> OverlaysFeedbackShowcase(
                        snackbarState = snackbarState,
                        onShowToast = onShowToast,
                    )
                    ShowcaseCategory.TypographySurfaces -> TypographySurfacesShowcase(onShowToast)
                    ShowcaseCategory.MotionLab -> MotionLabShowcase(
                        isDark = isDark,
                        onToggleTheme = onToggleTheme,
                        onOpenVoiceMode = onOpenVoiceMode,
                        onShowToast = onShowToast,
                    )
                }
            }
        }
    }

    TopSnackbarHost(
        state = snackbarState,
        modifier = Modifier
            .align(Alignment.TopCenter)
            .then(if (embeddedInSplitPane) Modifier else Modifier.statusBarsPadding())
            .padding(top = 64.dp, start = 16.dp, end = 16.dp)
            .zIndex(8f),
    )
    }
}

@Composable
private fun NavigationChromeShowcase(onShowToast: (String, String?) -> Unit) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val sh = s.showcase
    var styleIdx by remember { mutableIntStateOf(0) }
    var showLabels by remember { mutableStateOf(false) }
    var showDot by remember { mutableStateOf(true) }
    var previewTab by remember { mutableIntStateOf(0) }
    var activeFilter by remember { mutableStateOf(false) }
    var showThreeActions by remember { mutableStateOf(true) }

    val previewItems = remember(showDot, s) {
        listOf(
            NavigationBarItem(s.tabChat, OpuixIcons.Chats, OpuixIcons.ChatsFilled),
            NavigationBarItem(s.tabProjects, OpuixIcons.Projects, OpuixIcons.ProjectsFilled, showDot = showDot),
            NavigationBarItem(s.tabCode, OpuixIcons.Code, OpuixIcons.CodeFilled),
            NavigationBarItem(s.tabArtifacts, OpuixIcons.Artifacts, OpuixIcons.ArtifactsFilled),
        )
    }

    val barStyle = when (styleIdx) {
        1 -> NavigationBarStyle.FloatingPill
        2 -> NavigationBarStyle.Docked
        else -> NavigationBarStyle.Minimal
    }

    Card(bordered = true) {
        Text(sh.navPreviewTitle, style = OpuixTheme.typography.bodyMediumEmphasized)
        Spacer(Modifier.height(10.dp))
        SegmentedControl(
            options = listOf(sh.navStyleMinimalShort, sh.navStylePillShort, sh.navStyleDockedShort),
            selectedIndex = styleIdx,
            onSelect = { styleIdx = it },
        )
        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(OpuixTheme.shapes.sm)
                .background(colors.bg)
                .border(1.dp, colors.borderSubtle, OpuixTheme.shapes.sm)
                .padding(vertical = 8.dp),
        ) {
            NavigationBar(
                items = previewItems,
                selectedIndex = previewTab,
                onSelect = { previewTab = it },
                style = barStyle,
                showLabels = showLabels,
            )
        }
    }

    SegmentedCardGroup(title = sh.navOptionsTitle) {
        SuperSwitch(
            title = sh.navShowLabelsTitle,
            summary = sh.navShowLabelsSummary,
            checked = showLabels,
            onCheckedChange = { showLabels = it },
            position = SegmentedItemPosition.First,
        )
        SuperSwitch(
            title = sh.navShowDotTitle,
            summary = sh.navShowDotSummary,
            checked = showDot,
            onCheckedChange = { showDot = it },
            position = SegmentedItemPosition.Last,
        )
    }

    Card(bordered = true) {
        Text(sh.navClusterTitle, style = OpuixTheme.typography.bodyMediumEmphasized)
        Spacer(Modifier.height(10.dp))
        val clusterActions = buildList {
            add(ConnectedIconButtonAction(OpuixIcons.Search, s.cdSearch) { onShowToast(sh.navToastSearch, null) })
            add(
                ConnectedIconButtonAction(
                    icon = OpuixIcons.FilterLines,
                    contentDescription = s.cdFilterProjects,
                    active = activeFilter,
                    onClick = { activeFilter = !activeFilter },
                ),
            )
            if (showThreeActions) {
                add(ConnectedIconButtonAction(OpuixIcons.Ghost, s.cdIncognito) { onShowToast(sh.navToastGhost, null) })
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(OpuixTheme.shapes.sm)
                .background(colors.bg)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircularIconButton(
                icon = OpuixIcons.MenuAsymmetric,
                contentDescription = s.cdOpenMenu,
                onClick = { onShowToast(sh.navToastMenu, null) },
            )
            ConnectedIconButtonGroup(actions = clusterActions)
        }
        Spacer(Modifier.height(8.dp))
        SuperSwitch(
            title = sh.navThreeBtnTitle,
            summary = sh.navThreeBtnSummary,
            checked = showThreeActions,
            onCheckedChange = { showThreeActions = it },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ButtonsActionsShowcase(onShowToast: (String, String?) -> Unit) {
    val s = LocalGalleryStrings.current
    val sh = s.showcase
    var enabled by remember { mutableStateOf(true) }
    var loading by remember { mutableStateOf(false) }
    var sizeIdx by remember { mutableIntStateOf(1) }
    val size = when (sizeIdx) {
        0 -> ButtonSize.Compact
        2 -> ButtonSize.Large
        else -> ButtonSize.Regular
    }

    Card(bordered = true) {
        Text(sh.btnVariantsTitle, style = OpuixTheme.typography.bodyMediumEmphasized)
        Spacer(Modifier.height(10.dp))
        SegmentedControl(
            options = listOf(sh.btnSizeCompact, sh.btnSizeRegular, sh.btnSizeLarge),
            selectedIndex = sizeIdx,
            onSelect = { sizeIdx = it },
        )
        Spacer(Modifier.height(14.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Button(sh.btnPrimary, { onShowToast("${sh.btnPrimary} ${sh.btnClickedSuffix}", null) }, variant = ButtonVariant.Primary, size = size, enabled = enabled, loading = loading)
            Button(sh.btnAccent, { onShowToast("${sh.btnAccent} ${sh.btnClickedSuffix}", null) }, variant = ButtonVariant.Accent, size = size, enabled = enabled, loading = loading, trailingIcon = OpuixIcons.CaretRight)
            Button(sh.btnSecondary, { onShowToast("${sh.btnSecondary} ${sh.btnClickedSuffix}", null) }, variant = ButtonVariant.Secondary, size = size, enabled = enabled, loading = loading)
            Button(sh.btnGhost, { onShowToast("${sh.btnGhost} ${sh.btnClickedSuffix}", null) }, variant = ButtonVariant.Ghost, size = size, enabled = enabled, loading = loading)
            Button(sh.btnDestructive, { onShowToast("${sh.btnDestructive} ${sh.btnClickedSuffix}", null) }, variant = ButtonVariant.Destructive, size = size, enabled = enabled, loading = loading)
        }
    }

    SegmentedCardGroup(title = sh.btnStatesTitle) {
        SuperSwitch(
            title = sh.btnEnabledTitle,
            summary = sh.btnEnabledSummary,
            checked = enabled,
            onCheckedChange = { enabled = it },
            position = SegmentedItemPosition.First,
        )
        SuperSwitch(
            title = sh.btnLoadingTitle,
            summary = sh.btnLoadingSummary,
            checked = loading,
            onCheckedChange = { loading = it },
            position = SegmentedItemPosition.Last,
        )
    }

    Card(bordered = true) {
        Text(sh.btnFabSectionTitle, style = OpuixTheme.typography.bodyMediumEmphasized)
        Spacer(Modifier.height(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ExtendedFab(
                text = s.newProjectFab,
                icon = OpuixIcons.Add,
                onClick = { onShowToast(sh.btnToastFab, null) },
            )
            CircularIconButton(
                icon = OpuixIcons.Search,
                contentDescription = s.cdSearch,
                onClick = { onShowToast(sh.btnToastCircle, null) },
            )
            IconButton(
                icon = OpuixIcons.SettingsGear,
                contentDescription = s.cdSettings,
                onClick = { onShowToast(sh.btnToastIcon, null) },
            )
        }
    }
}

@Composable
private fun InputsComposerShowcase(
    onShowToast: (String, String?) -> Unit,
    onOpenAddTextContent: () -> Unit,
) {
    val s = LocalGalleryStrings.current
    val sh = s.showcase
    var normalText by remember { mutableStateOf("") }
    var multilineText by remember(s.isZh) { mutableStateOf(sh.inputNotesDefault) }
    var composerText by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var fieldEnabled by remember { mutableStateOf(true) }
    var attachOpen by remember { mutableStateOf(false) }
    var searchCapsuleQuery by remember { mutableStateOf("") }
    var savedRenameTitle by remember(s.isZh) { mutableStateOf(if (s.isZh) "Opuix 设计系统" else "Opuix Design System") }
    var renameDialogOpen by remember { mutableStateOf(false) }
    var renameDraft by remember { mutableStateOf("") }
    var instructionsDialogOpen by remember { mutableStateOf(false) }
    var instructionsDraft by remember(s.isZh) { mutableStateOf(sh.inputNotesDefault) }

    Card(bordered = true) {
        Text(sh.inputStatesTitle, style = OpuixTheme.typography.bodyMediumEmphasized)
        Spacer(Modifier.height(12.dp))
        TextField(
            value = normalText,
            onValueChange = { normalText = it },
            label = sh.inputWorkspaceLabel,
            placeholder = sh.inputWorkspacePlaceholder,
            helperText = if (showError) null else sh.inputWorkspaceHelper,
            errorText = if (showError) sh.inputWorkspaceError else null,
            enabled = fieldEnabled,
            clearable = true,
            leadingIcon = OpuixIcons.Search,
        )
        Spacer(Modifier.height(12.dp))
        TextField(
            value = multilineText,
            onValueChange = { multilineText = it },
            label = sh.inputNotesLabel,
            singleLine = false,
            minLines = 2,
            maxLines = 4,
            enabled = fieldEnabled,
        )
    }

    SegmentedCardGroup(title = sh.inputTogglesTitle) {
        SuperSwitch(
            title = sh.inputErrorStateTitle,
            summary = sh.inputErrorStateSummary,
            checked = showError,
            onCheckedChange = { showError = it },
            position = SegmentedItemPosition.First,
        )
        SuperSwitch(
            title = sh.btnEnabledTitle,
            summary = sh.inputEnabledSummary,
            checked = fieldEnabled,
            onCheckedChange = { fieldEnabled = it },
            position = SegmentedItemPosition.Last,
        )
    }

    Card(bordered = true) {
        Text(sh.inputComposerTitle, style = OpuixTheme.typography.bodyMediumEmphasized)
        Text(
            sh.inputComposerDesc,
            style = OpuixTheme.typography.bodySmall,
            color = OpuixTheme.colors.textTertiary,
        )
        Spacer(Modifier.height(8.dp))
        val options = remember(s) {
            listOf(
                DropdownOption(s.attachCamera, icon = OpuixIcons.Camera),
                DropdownOption(s.attachFiles, icon = OpuixIcons.Paperclip),
                DropdownOption(sh.inputPhotos, icon = OpuixIcons.Image),
            )
        }
        ComposerBar(
            value = composerText,
            onValueChange = { composerText = it },
            placeholder = sh.inputComposerPlaceholder,
            onAttachClick = { attachOpen = !attachOpen },
            onMicClick = { onShowToast(sh.inputToastMic, null) },
            onPrimaryActionClick = {
                if (composerText.isNotBlank()) {
                    onShowToast("${sh.inputToastSentPrefix} $composerText", null)
                    composerText = ""
                } else {
                    onShowToast(s.voiceModeTitle, null)
                }
            },
            attachMenuExpanded = attachOpen,
            attachMenuContent = {
                DropdownMenu(
                    expanded = attachOpen,
                    onDismissRequest = { attachOpen = false },
                    options = options,
                    alignment = Alignment.BottomStart,
                    offsetDp = DpOffset(2.dp, (-52).dp),
                    transformOrigin = TransformOrigin(0f, 1f),
                    onOptionSelected = { idx ->
                        onShowToast("${sh.inputToastPickedPrefix} ${options[idx].label}", null)
                    },
                )
            },
        )
    }

    Card(bordered = true) {
        Text(sh.inputExtendedTitle, style = OpuixTheme.typography.bodyMediumEmphasized)
        Spacer(Modifier.height(10.dp))
        OpuixSearchCapsuleField(
            value = searchCapsuleQuery,
            onValueChange = { searchCapsuleQuery = it },
            placeholder = sh.inputSearchCapsulePlaceholder,
            onClear = { searchCapsuleQuery = "" },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                text = sh.inputRenameDialogBtn,
                onClick = {
                    renameDraft = savedRenameTitle
                    renameDialogOpen = true
                },
                variant = ButtonVariant.Secondary,
                leadingIcon = OpuixIcons.ComposeEdit,
                fullWidth = true,
            )
            Button(
                text = sh.inputInstructionsDialogBtn,
                onClick = { instructionsDialogOpen = true },
                variant = ButtonVariant.Secondary,
                leadingIcon = OpuixIcons.Scroll,
                fullWidth = true,
            )
            Button(
                text = sh.inputOpenAddTextEditorBtn,
                onClick = onOpenAddTextContent,
                variant = ButtonVariant.Primary,
                leadingIcon = OpuixIcons.File,
                fullWidth = true,
            )
        }
    }

    SuperInputDialog(
        visible = renameDialogOpen,
        onDismissRequest = { renameDialogOpen = false },
        title = s.renameChatTitle,
        value = renameDraft,
        onValueChange = { renameDraft = it },
        placeholder = s.renameChatPlaceholder,
        confirmText = s.saveBtn,
        dismissText = s.cancelBtn,
        confirmEnabled = renameDraft.trim().isNotEmpty() && renameDraft.trim() != savedRenameTitle,
        singleLine = true,
        autoSelectAllOnOpen = true,
        onConfirm = {
            savedRenameTitle = renameDraft.trim()
            renameDialogOpen = false
            onShowToast(s.chatRenamedToast, null)
        },
    )

    SuperInputDialog(
        visible = instructionsDialogOpen,
        onDismissRequest = { instructionsDialogOpen = false },
        title = s.projectInstructions,
        value = instructionsDraft,
        onValueChange = { instructionsDraft = it },
        placeholder = s.projectInstructionsPlaceholder,
        confirmText = s.saveBtn,
        dismissText = s.cancelBtn,
        confirmEnabled = true,
        singleLine = false,
        minHeight = 136.dp,
        onConfirm = {
            instructionsDialogOpen = false
            onShowToast(s.projectInstructionsSavedToast, null)
        },
    )

    SlidersShowcaseSection()
}

@Composable
private fun SlidersShowcaseSection() {
    val colors = OpuixTheme.colors
    val sh = LocalGalleryStrings.current.showcase
    val cardShape = remember { RoundedCornerShape(16.dp) }

    var sliderValue by remember { mutableFloatStateOf(0.45f) }
    var sliderStepsValue by remember { mutableFloatStateOf(5f / 8f) }

    var rangeValue by remember { mutableStateOf(0.25f..0.75f) }
    var rangeStepsValue by remember { mutableStateOf((1f / 6f)..(5f / 6f)) }

    var vNormal by remember { mutableFloatStateOf(0.30f) }
    var vSteps by remember { mutableFloatStateOf(5f / 6f) }
    var vPoints by remember { mutableFloatStateOf(5f / 6f) }
    var vCustom by remember { mutableFloatStateOf(0.50f) }

    // 1. Grouped Slider card (Value / Steps / Disabled)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = sh.sliderSectionTitle,
            style = OpuixTheme.typography.bodySmall.copy(
                fontSize = 13.sp,
                fontWeight = OpuixFontWeights.Medium,
            ),
            color = colors.textTertiary,
            modifier = Modifier.padding(start = 6.dp),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(colors.surface, cardShape),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(sh.sliderValueLabel, style = OpuixTheme.typography.bodyMediumEmphasized, color = colors.textPrimary)
                    Text("${(sliderValue * 100f).roundToInt()}%", style = OpuixTheme.typography.numeric, color = colors.textSecondary)
                }
                OpuixSlider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                )
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(colors.divider))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(sh.sliderStepsLabel, style = OpuixTheme.typography.bodyMediumEmphasized, color = colors.textPrimary)
                    Text("${(sliderStepsValue * 8f).roundToInt()}/8", style = OpuixTheme.typography.numeric, color = colors.textSecondary)
                }
                OpuixSlider(
                    value = sliderStepsValue,
                    onValueChange = { sliderStepsValue = it },
                    steps = 7,
                )
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(colors.divider))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(sh.sliderDisabledLabel, style = OpuixTheme.typography.bodyMediumEmphasized, color = colors.textTertiary)
                    Text("50%", style = OpuixTheme.typography.numeric, color = colors.textTertiary)
                }
                OpuixSlider(
                    value = 0.5f,
                    onValueChange = {},
                    enabled = false,
                    steps = 7,
                )
            }
        }
    }

    // 2. Grouped Range Slider card (Range / Steps / Disabled)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = sh.rangeSliderSectionTitle,
            style = OpuixTheme.typography.bodySmall.copy(
                fontSize = 13.sp,
                fontWeight = OpuixFontWeights.Medium,
            ),
            color = colors.textTertiary,
            modifier = Modifier.padding(start = 6.dp),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(colors.surface, cardShape),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(sh.rangeSliderLabel, style = OpuixTheme.typography.bodyMediumEmphasized, color = colors.textPrimary)
                    Text(
                        "${(rangeValue.start * 100f).roundToInt()}% – ${(rangeValue.endInclusive * 100f).roundToInt()}%",
                        style = OpuixTheme.typography.numeric,
                        color = colors.textSecondary,
                    )
                }
                OpuixRangeSlider(
                    value = rangeValue,
                    onValueChange = { rangeValue = it },
                )
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(colors.divider))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(sh.sliderStepsLabel, style = OpuixTheme.typography.bodyMediumEmphasized, color = colors.textPrimary)
                    Text(
                        "${(rangeStepsValue.start * 6f).roundToInt()}/6 – ${(rangeStepsValue.endInclusive * 6f).roundToInt()}/6",
                        style = OpuixTheme.typography.numeric,
                        color = colors.textSecondary,
                    )
                }
                OpuixRangeSlider(
                    value = rangeStepsValue,
                    onValueChange = { rangeStepsValue = it },
                    steps = 5,
                )
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(colors.divider))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(sh.sliderDisabledLabel, style = OpuixTheme.typography.bodyMediumEmphasized, color = colors.textTertiary)
                    Text("20% – 70%", style = OpuixTheme.typography.numeric, color = colors.textTertiary)
                }
                OpuixRangeSlider(
                    value = 0.2f..0.7f,
                    onValueChange = {},
                    enabled = false,
                )
            }
        }
    }

    // 3. Grouped Vertical Slider card (5 columns: Normal 30%, Steps 5/6, Points 5/6, Custom 50%, Disabled 70%)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = sh.verticalSliderSectionTitle,
            style = OpuixTheme.typography.bodySmall.copy(
                fontSize = 13.sp,
                fontWeight = OpuixFontWeights.Medium,
            ),
            color = colors.textTertiary,
            modifier = Modifier.padding(start = 6.dp),
        )
        Card(
            bordered = false,
            color = colors.surface,
            shape = cardShape,
            padding = PaddingValues(horizontal = 12.dp, vertical = 18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom,
            ) {
                VerticalSliderColumn(
                    label = sh.vSliderNormal,
                    valueText = "${(vNormal * 100f).roundToInt()}%",
                    enabled = true,
                ) {
                    OpuixVerticalSlider(
                        value = vNormal,
                        onValueChange = { vNormal = it },
                    )
                }
                VerticalSliderColumn(
                    label = sh.vSliderSteps,
                    valueText = "${(vSteps * 6f).roundToInt()}/6",
                    enabled = true,
                ) {
                    OpuixVerticalSlider(
                        value = vSteps,
                        onValueChange = { vSteps = it },
                        steps = 5,
                    )
                }
                VerticalSliderColumn(
                    label = sh.vSliderPoints,
                    valueText = "${(vPoints * 6f).roundToInt()}/6",
                    enabled = true,
                ) {
                    OpuixVerticalSlider(
                        value = vPoints,
                        onValueChange = { vPoints = it },
                        steps = 5,
                        showPoints = true,
                    )
                }
                VerticalSliderColumn(
                    label = sh.vSliderCustom,
                    valueText = "${(vCustom * 100f).roundToInt()}%",
                    enabled = true,
                ) {
                    OpuixVerticalSlider(
                        value = vCustom,
                        onValueChange = { vCustom = it },
                        activeColor = colors.accent,
                    )
                }
                VerticalSliderColumn(
                    label = sh.vSliderDisabled,
                    valueText = "70%",
                    enabled = false,
                ) {
                    OpuixVerticalSlider(
                        value = 0.70f,
                        onValueChange = {},
                        enabled = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun VerticalSliderColumn(
    label: String,
    valueText: String,
    enabled: Boolean,
    slider: @Composable () -> Unit,
) {
    val colors = OpuixTheme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        slider()
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = OpuixTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                color = if (enabled) colors.textPrimary else colors.textTertiary,
            )
            Text(
                text = valueText,
                style = OpuixTheme.typography.numeric.copy(fontSize = 11.sp),
                color = colors.textTertiary,
            )
        }
    }
}

@Composable
private fun CardsPreferencesShowcase(
    colorMode: Int,
    onColorModeChange: (Int, Offset?) -> Unit,
    onOpenExploreMedia: () -> Unit,
    onShowToast: (String, String?) -> Unit,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val sh = s.showcase
    var sw1 by remember { mutableStateOf(true) }
    var sw2 by remember { mutableStateOf(false) }
    var ddIdx by remember { mutableIntStateOf(0) }
    var selIdx by remember { mutableIntStateOf(0) }
    val ddOptions = remember(s) {
        listOf(
            DropdownOption(sh.prefDensityStandard),
            DropdownOption(sh.prefDensityCompact),
            DropdownOption(sh.prefDensityRelaxed),
        )
    }
    val featuredLarge = SampleLargeCards.first()
    val featuredSmallPair = remember { SampleSmallCards.take(2) }
    val previewSlides = remember(s.isZh) {
        SampleMediaSlides.take(4).map { it.toOpuixSlide(s.isZh) }
    }

    Card(bordered = true) {
        Text(sh.cardBorderedTitle, style = OpuixTheme.typography.bodyMediumEmphasized)
        Text(sh.cardBorderedDesc, style = OpuixTheme.typography.bodySmall, color = OpuixTheme.colors.textTertiary)
    }
    Card(bordered = false, color = OpuixTheme.colors.surfaceAlt) {
        Text(sh.cardTonalTitle, style = OpuixTheme.typography.bodyMediumEmphasized)
        Text(sh.cardTonalDesc, style = OpuixTheme.typography.bodySmall, color = OpuixTheme.colors.textTertiary)
    }

    SegmentedCardGroup(title = sh.prefGroupTitle) {
        ColorModeSelector(
            selectedMode = colorMode,
            title = s.colorModeTitle,
            onModeSelected = { onColorModeChange(it, null) },
            onModeSelectedWithOrigin = { mode, origin -> onColorModeChange(mode, origin) },
            position = SegmentedItemPosition.First,
        )
        SuperSwitch(
            title = sh.prefBlueSwitchTitle,
            summary = sh.prefBlueSwitchSummary,
            checked = sw1,
            onCheckedChange = { sw1 = it },
            position = SegmentedItemPosition.Middle,
        )
        SuperSwitch(
            title = sh.prefSecondarySwitchTitle,
            summary = sh.prefSecondarySwitchSummary,
            checked = sw2,
            onCheckedChange = { sw2 = it },
            position = SegmentedItemPosition.Middle,
        )
        SuperDropdown(
            title = sh.prefDensityTitle,
            options = ddOptions,
            selectedIndex = ddIdx,
            onSelectedIndexChange = { ddIdx = it },
            position = SegmentedItemPosition.Middle,
        )
        SuperSelectionRow(
            title = sh.prefRadioATitle,
            summary = sh.prefRadioASummary,
            selected = selIdx == 0,
            onClick = { selIdx = 0 },
            position = SegmentedItemPosition.Middle,
        )
        SuperSelectionRow(
            title = sh.prefRadioBTitle,
            summary = sh.prefRadioBSummary,
            selected = selIdx == 1,
            onClick = { selIdx = 1 },
            position = SegmentedItemPosition.Middle,
        )
        SuperArrow(
            title = sh.prefArrowTitle,
            rightText = sh.prefArrowRight,
            leadingIcon = OpuixIcons.InfoCircle,
            showChevron = true,
            position = SegmentedItemPosition.Last,
            onClick = { onShowToast(sh.prefArrowToast, null) },
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = sh.mediaCardsShowcaseTitle,
            style = OpuixTheme.typography.headline,
            color = colors.textPrimary,
        )
        Text(
            text = sh.mediaCardsShowcaseDesc,
            style = OpuixTheme.typography.bodySmall,
            color = colors.textTertiary,
        )
        OpuixLargeMediaCard(
            title = featuredLarge.displayTitle(s.isZh),
            subtitle = featuredLarge.displaySubtitle(s.isZh),
            preset = featuredLarge.preset,
            modifier = Modifier.fillMaxWidth(),
            badge = featuredLarge.displayBadge(s.isZh),
            metaText = featuredLarge.displayMeta(s.isZh),
            leadingIcon = featuredLarge.icon,
            bannerHeight = 176.dp,
            onClick = { onShowToast(featuredLarge.displayTitle(s.isZh), null) },
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            featuredSmallPair.forEach { card ->
                OpuixSmallMediaCard(
                    title = card.displayTitle(s.isZh),
                    subtitle = card.displaySubtitle(s.isZh),
                    preset = card.preset,
                    modifier = Modifier.weight(1f),
                    icon = card.icon,
                    thumbnailHeight = 104.dp,
                    onClick = { onShowToast(card.displayTitle(s.isZh), null) },
                )
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = sh.mediaCarouselShowcaseTitle,
            style = OpuixTheme.typography.headline,
            color = colors.textPrimary,
        )
        OpuixImageCarousel(
            slides = previewSlides,
            modifier = Modifier.fillMaxWidth(),
            aspectRatio = 16f / 10f,
            showCounterBadge = true,
            onSlideClick = { slide -> onShowToast(slide.title, null) },
        )
        Button(
            text = sh.mediaOpenGalleryBtn,
            onClick = onOpenExploreMedia,
            variant = ButtonVariant.Primary,
            fullWidth = true,
            leadingIcon = OpuixIcons.Sparkles,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipsTagsProgressShowcase(
    onOpenSliders: () -> Unit,
    onShowToast: (String, String?) -> Unit,
) {
    val colors = OpuixTheme.colors
    val sh = LocalGalleryStrings.current.showcase
    val selected = remember { mutableStateListOf(0, 2) }
    var progress by remember { mutableFloatStateOf(0.65f) }
    var checked by remember { mutableStateOf(false) }
    var quotaInteractive by remember { mutableFloatStateOf(0.64f) }
    var coupledH by remember { mutableFloatStateOf(0.58f) }
    var coupledV by remember { mutableFloatStateOf(0.68f) }

    val autoTransition = rememberInfiniteTransition(label = "autoProgressOsc")
    val autoProgress by autoTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "autoProgressValue",
    )

    // 1. Static & Standard Linear + Circular Progress
    Card(bordered = false, color = colors.surface, shape = RoundedCornerShape(16.dp)) {
        Text(sh.progressStaticTitle, style = OpuixTheme.typography.bodyMediumEmphasized, color = colors.textPrimary)
        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf(0.40f, 0.01f, 0.25f, 0.50f, 0.75f, 1.0f).forEach { value ->
                OpuixLinearProgress(progress = value)
            }
            OpuixLinearProgress(progress = null)
        }
        Spacer(Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(0.02f, 0.15f, 0.35f, 0.55f, 0.78f, 1.0f).forEach { value ->
                OpuixCircularProgress(progress = value, size = 26.dp, strokeWidth = 2.8.dp)
            }
            OpuixCircularProgress(progress = null, size = 26.dp, strokeWidth = 2.8.dp)
            OpuixCircularProgress(progress = null, size = 26.dp, strokeWidth = 2.8.dp, color = colors.textTertiary)
        }
    }

    // 2. Quota Tier Color-Shifting Progress Bars (<60% Blue -> 60..85% Amber -> >=85% Red)
    Card(bordered = false, color = colors.surface, shape = RoundedCornerShape(16.dp)) {
        Text(sh.progressQuotaTitle, style = OpuixTheme.typography.bodyMediumEmphasized, color = colors.textPrimary)
        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            OpuixQuotaProgressBar(progress = 0.36f, label = sh.progressQuotaLow)
            OpuixQuotaProgressBar(progress = 0.72f, label = sh.progressQuotaMid)
            OpuixQuotaProgressBar(progress = 0.93f, label = sh.progressQuotaHigh)
            Box(Modifier.fillMaxWidth().height(1.dp).background(colors.divider))
            OpuixQuotaProgressBar(progress = quotaInteractive, label = sh.progressQuotaInteractive)
            OpuixSlider(
                value = quotaInteractive,
                onValueChange = { quotaInteractive = it },
            )
        }
    }

    // 3. Auto-Oscillating Horizontal & Vertical Progress Bars
    Card(bordered = false, color = colors.surface, shape = RoundedCornerShape(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = sh.progressAutoTitle,
                style = OpuixTheme.typography.bodyMediumEmphasized,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = "${(autoProgress * 100f).roundToInt()}%",
                style = OpuixTheme.typography.numeric,
                color = colors.textSecondary,
                maxLines = 1,
            )
        }
        Spacer(Modifier.height(12.dp))
        OpuixLinearProgress(progress = autoProgress, height = 8.dp, animate = false)
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom,
        ) {
            OpuixVerticalProgress(progress = autoProgress, animate = false)
            OpuixVerticalProgress(progress = 1f - autoProgress, color = colors.accent, animate = false)
            OpuixVerticalProgress(
                progress = (autoProgress * 0.75f + 0.15f).coerceIn(0f, 1f),
                color = Color(0xFF2E7D32),
                animate = false,
            )
            OpuixVerticalProgress(
                progress = (1f - autoProgress * 0.65f).coerceIn(0f, 1f),
                color = Color(0xFFE59400),
                animate = false,
            )
        }
    }

    // 4. Live Slider-Coupled Horizontal, Vertical, Circular & Quota Progress
    Card(bordered = false, color = colors.surface, shape = RoundedCornerShape(16.dp)) {
        Text(sh.progressSliderSyncTitle, style = OpuixTheme.typography.bodyMediumEmphasized, color = colors.textPrimary)
        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OpuixQuotaProgressBar(progress = coupledH, label = sh.progressSliderHorizontal)
                    OpuixLinearProgress(progress = coupledH, height = 7.dp, animate = false)
                }
                OpuixCircularProgress(progress = coupledH, size = 38.dp, strokeWidth = 4.dp)
            }
            OpuixSlider(
                value = coupledH,
                onValueChange = { coupledH = it },
            )
            Box(Modifier.fillMaxWidth().height(1.dp).background(colors.divider))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OpuixVerticalSlider(
                    value = coupledV,
                    onValueChange = { coupledV = it },
                    trackHeight = 124.dp,
                )
                OpuixVerticalProgress(
                    progress = coupledV,
                    width = 14.dp,
                    height = 124.dp,
                    animate = false,
                )
                Column(
                    modifier = Modifier.weight(1f).padding(start = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    OpuixCircularProgress(
                        progress = coupledV,
                        size = 44.dp,
                        strokeWidth = 4.5.dp,
                        color = colors.accent,
                    )
                    OpuixQuotaProgressBar(
                        progress = coupledV,
                        label = sh.progressSliderVertical,
                    )
                }
            }
        }
    }

    SegmentedCardGroup {
        SuperArrow(
            title = sh.openSlidersShowcaseTitle,
            summary = sh.openSlidersShowcaseSummary,
            leadingIcon = OpuixIcons.Sliders,
            showChevron = true,
            position = SegmentedItemPosition.Single,
            onClick = onOpenSliders,
        )
    }

    Card(bordered = true) {
        Text(sh.chipsSectionTitle, style = OpuixTheme.typography.bodyMediumEmphasized)
        Spacer(Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(sh.chipVerified, sh.chipFoundation, sh.chipTokens, sh.chipKmp).forEachIndexed { i, label ->
                val isSel = selected.contains(i)
                Chip(
                    label = label,
                    selected = isSel,
                    showCheckmarkWhenSelected = true,
                    onClick = { if (isSel) selected.remove(i) else selected.add(i) },
                )
            }
            Chip(label = sh.chipDisabled, enabled = false, onClick = {})
        }
        Spacer(Modifier.height(14.dp))
        Text(sh.tagsSectionTitle, style = OpuixTheme.typography.bodyMediumEmphasized)
        Spacer(Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Tag(sh.tagSuccess, tone = StatusTone.Success, leadingDot = true)
            Tag(sh.tagWarning, tone = StatusTone.Warning, leadingDot = true)
            Tag(sh.tagError, tone = StatusTone.Error, leadingDot = true)
            Tag(sh.tagInfo, tone = StatusTone.Info)
            Tag(sh.tagAccent, tone = StatusTone.Accent)
            Tag(sh.tagNeutral, tone = StatusTone.Neutral)
        }
    }

    Card(bordered = true) {
        Text(sh.progressSectionTitle, style = OpuixTheme.typography.bodyMediumEmphasized)
        Spacer(Modifier.height(10.dp))
        MeterBar(
            label = sh.meterLabel,
            progress = progress,
            valueText = "${(progress * 100).toInt()}%",
            tone = when {
                progress >= 0.8f -> StatusTone.Success
                progress >= 0.4f -> StatusTone.Info
                else -> StatusTone.Warning
            },
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button("-15%", { progress = (progress - 0.15f).coerceIn(0f, 1f) }, variant = ButtonVariant.Secondary, size = ButtonSize.Compact)
            Button("+15%", { progress = (progress + 0.15f).coerceIn(0f, 1f) }, variant = ButtonVariant.Primary, size = ButtonSize.Compact)
            Button(if (checked) sh.uncheckBtn else sh.checkRingBtn, { checked = !checked }, variant = ButtonVariant.Ghost, size = ButtonSize.Compact)
        }
        Spacer(Modifier.height(14.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LoadingSpinner(size = 22.dp)
            ChecklistRing(checked = checked, progress = progress)
            ChecklistRing(checked = true)
            StatusDot(StatusTone.Success)
            StatusDot(StatusTone.Warning)
            StatusDot(StatusTone.Error)
            StatusDot(StatusTone.Info)
            StatusDot(StatusTone.Accent)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Banner(title = sh.bannerInfoTitle, message = sh.bannerInfoMsg, tone = BannerTone.Info, leadingIcon = OpuixIcons.InfoCircle)
        Banner(title = sh.bannerAccentTitle, message = sh.bannerAccentMsg, tone = BannerTone.Accent, leadingIcon = OpuixIcons.OpuixSpark, actionText = sh.bannerAccentAction, onAction = { onShowToast(sh.bannerAccentToast, null) })
        Banner(title = sh.bannerWarningTitle, message = sh.bannerWarningMsg, tone = BannerTone.Warning, leadingIcon = OpuixIcons.Warning)
        Banner(title = sh.bannerErrorTitle, message = sh.bannerErrorMsg, tone = BannerTone.Error, leadingIcon = OpuixIcons.Warning)
    }
}

@Composable
private fun OverlaysFeedbackShowcase(
    snackbarState: SnackbarHostState,
    onShowToast: (String, String?) -> Unit,
) {
    val s = LocalGalleryStrings.current
    val sh = s.showcase
    val scope = rememberCoroutineScope()
    var stackCounter by remember { mutableIntStateOf(0) }
    var dialogOpen by remember { mutableStateOf(false) }
    var destructiveDialogOpen by remember { mutableStateOf(false) }
    var sheetStandardOpen by remember { mutableStateOf(false) }
    var sheetHeroOpen by remember { mutableStateOf(false) }
    var dropdownOpen by remember { mutableStateOf(false) }

    fun showFeedbackBottomToast() {
        val id = snackbarState.show(
            message = s.feedbackThanksToast,
            position = SnackbarPosition.Bottom,
            leadingIcon = OpuixIcons.Check,
            showDismissIcon = true,
            persistent = false,
        )
        scope.launch {
            delay(3000L)
            snackbarState.requestDismiss(id)
            delay(220L)
            snackbarState.dismiss(id)
        }
    }

    val menuOptions = remember(s) {
        listOf(
            DropdownOption(sh.overlayMenuDuplicate, icon = OpuixIcons.Copy),
            DropdownOption(sh.overlayMenuShare, icon = OpuixIcons.Share),
            DropdownOption(sh.overlayMenuDelete, icon = OpuixIcons.Trash, dividerBefore = true),
        )
    }

    SegmentedCardGroup(title = sh.overlayTriggerTitle) {
        SuperArrow(
            title = sh.overlayStdDialogTitle,
            summary = sh.overlayStdDialogSummary,
            leadingIcon = OpuixIcons.Chat,
            position = SegmentedItemPosition.First,
            onClick = { dialogOpen = true },
        )
        SuperArrow(
            title = sh.overlayDestDialogTitle,
            summary = sh.overlayDestDialogSummary,
            leadingIcon = OpuixIcons.Warning,
            destructive = true,
            position = SegmentedItemPosition.Middle,
            onClick = { destructiveDialogOpen = true },
        )
        SuperArrow(
            title = sh.overlayStdSheetTitle,
            summary = sh.overlayStdSheetSummary,
            leadingIcon = OpuixIcons.Scroll,
            position = SegmentedItemPosition.Middle,
            onClick = { sheetStandardOpen = true },
        )
        SuperArrow(
            title = sh.overlayHeroSheetTitle,
            summary = sh.overlayHeroSheetSummary,
            leadingIcon = OpuixIcons.Shapes,
            position = SegmentedItemPosition.Middle,
            onClick = { sheetHeroOpen = true },
        )
        SuperArrow(
            title = sh.overlayTopErrorTitle,
            summary = sh.overlayTopErrorSummary,
            leadingIcon = OpuixIcons.Warning,
            position = SegmentedItemPosition.Middle,
            onClick = {
                val id = snackbarState.show(
                    message = s.connectionErrorTitle,
                    subtitle = s.connectionErrorSubtitle,
                    action = s.retryBtn,
                    onAction = { onShowToast(s.retryBtn, null) },
                    position = SnackbarPosition.Top,
                    leadingIcon = OpuixIcons.Warning,
                    showDismissIcon = true,
                    persistent = false,
                )
                scope.launch {
                    delay(4200L)
                    snackbarState.requestDismiss(id)
                    delay(220L)
                    snackbarState.dismiss(id)
                }
            },
        )
        SuperArrow(
            title = sh.overlayTopVoiceEndedTitle,
            summary = sh.overlayTopVoiceEndedSummary,
            leadingIcon = OpuixIcons.VoiceWaveform,
            position = SegmentedItemPosition.Middle,
            onClick = {
                snackbarState.show(
                    message = s.voiceEndedToast,
                    subtitle = "37s",
                    position = SnackbarPosition.Top,
                    leadingIcon = OpuixIcons.VoiceWaveform,
                    showDismissIcon = true,
                    showFeedbackThumbs = true,
                    persistent = true,
                    onThumbFeedback = { showFeedbackBottomToast() },
                )
            },
        )
        SuperArrow(
            title = sh.overlayBottomFeedbackTitle,
            summary = sh.overlayBottomFeedbackSummary,
            leadingIcon = OpuixIcons.Check,
            position = SegmentedItemPosition.Middle,
            onClick = { showFeedbackBottomToast() },
        )
        SuperArrow(
            title = sh.overlaySnackbarTitle,
            summary = sh.overlaySnackbarSummary,
            leadingIcon = OpuixIcons.Bell,
            position = SegmentedItemPosition.Middle,
            onClick = { onShowToast(sh.overlaySnackbarToast, s.undoLabel) },
        )
        SuperArrow(
            title = sh.overlayMultiSnackbarTitle,
            summary = sh.overlayMultiSnackbarSummary,
            leadingIcon = OpuixIcons.Layers,
            position = SegmentedItemPosition.Last,
            onClick = {
                scope.launch {
                    repeat(3) { step ->
                        stackCounter += 1
                        onShowToast("${sh.overlayMultiSnackbarPrefix} #$stackCounter", null)
                        if (step < 2) delay(220L)
                    }
                }
            },
        )
    }

    Card(bordered = true) {
        Text(sh.overlayDropdownTitle, style = OpuixTheme.typography.bodyMediumEmphasized)
        Spacer(Modifier.height(10.dp))
        Box {
            Button(
                text = if (dropdownOpen) sh.overlayCloseMenu else sh.overlayOpenMenu,
                onClick = { dropdownOpen = !dropdownOpen },
                variant = ButtonVariant.Secondary,
                leadingIcon = OpuixIcons.MoreVertical,
            )
            DropdownMenu(
                expanded = dropdownOpen,
                onDismissRequest = { dropdownOpen = false },
                options = menuOptions,
                alignment = Alignment.TopStart,
                offsetDp = DpOffset(0.dp, 48.dp),
                onOptionSelected = { idx -> onShowToast("${sh.overlaySelectedPrefix} ${menuOptions[idx].label}", null) },
            )
        }
    }

    SuperDialog(
        visible = dialogOpen,
        onDismissRequest = { dialogOpen = false },
        title = sh.overlayDialogApplyTitle,
        description = sh.overlayDialogApplyDesc,
        confirmText = s.applyBtn,
        dismissText = s.cancelBtn,
        onConfirm = {
            dialogOpen = false
            onShowToast(sh.overlayDialogAppliedToast, null)
        },
    )
    SuperDialog(
        visible = destructiveDialogOpen,
        onDismissRequest = { destructiveDialogOpen = false },
        title = sh.overlayDialogDeleteTitle,
        description = sh.overlayDialogDeleteDesc,
        confirmText = s.cdDelete,
        dismissText = sh.overlayDialogKeepBtn,
        destructive = true,
        onConfirm = {
            destructiveDialogOpen = false
            onShowToast(sh.overlayDialogDeletedToast, s.undoLabel)
        },
    )
    SuperBottomSheet(
        visible = sheetStandardOpen,
        onDismissRequest = { sheetStandardOpen = false },
        title = sh.overlaySheetStdTitle,
        description = sh.overlaySheetStdDesc,
        primaryActionText = s.confirmBtn,
        onPrimaryAction = {
            sheetStandardOpen = false
            onShowToast(sh.overlaySheetStdToast, null)
        },
        secondaryActionText = s.closeBtn,
    )
    SuperBottomSheet(
        visible = sheetHeroOpen,
        onDismissRequest = { sheetHeroOpen = false },
        title = sh.overlaySheetHeroTitle,
        description = sh.overlaySheetHeroDesc,
        heroTopRadius = true,
        primaryActionText = sh.overlaySheetHeroBtn,
        onPrimaryAction = { sheetHeroOpen = false },
    )
}

@Composable
private fun TypographySurfacesShowcase(onShowToast: (String, String?) -> Unit) {
    val colors = OpuixTheme.colors
    val typography = OpuixTheme.typography
    val s = LocalGalleryStrings.current
    val sh = s.showcase

    TypographySpecimenCard(
        title = sh.typeHeaderTitle,
        entries = listOf(
            "title1" to typography.titleLarge,
            "title2" to typography.titleMedium,
            "title3" to typography.headline,
            "title4" to typography.bodyLargeEmphasized,
        ),
    )

    TypographySpecimenCard(
        title = sh.typeBodySectionTitle,
        entries = listOf(
            "display" to typography.displaySerif,
            "headline1" to typography.headline,
            "body1" to typography.bodyLarge,
            "body2" to typography.bodyMedium,
            "footnote1" to typography.bodySmall,
            "caption" to typography.caption,
        ),
    )

    Card(bordered = false, color = colors.surface, shape = RoundedCornerShape(16.dp)) {
        Text(sh.typeWeightTitle, style = typography.bodyMediumEmphasized, color = colors.textPrimary)
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(sh.typeWeight400, style = typography.bodyLarge.copy(fontWeight = FontWeight.Normal), color = colors.textPrimary)
            Text(sh.typeWeight550, style = typography.bodyLarge.copy(fontWeight = OpuixFontWeights.Emphasized), color = colors.textPrimary)
            Text(sh.typeWeight600, style = typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
        }
    }

    SegmentedCardGroup(title = sh.typeSwatchesTitle) {
        VerifiedTokenSwatches.forEachIndexed { idx, swatch ->
            val pos = when (idx) {
                0 -> SegmentedItemPosition.First
                VerifiedTokenSwatches.lastIndex -> SegmentedItemPosition.Last
                else -> SegmentedItemPosition.Middle
            }
            val hex = if (colors.isDark) swatch.hexDark else swatch.hexLight
            val colorValue = parseSwatchColor(swatch.name, colors)
            val shape = OpuixTheme.shapes.segmentedShape(pos)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(colors.surface, shape)
                    .clickable { onShowToast("${swatch.name} = $hex", null) }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(OpuixTheme.shapes.xs)
                        .background(colorValue)
                        .border(1.dp, colors.borderSubtle, OpuixTheme.shapes.xs),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(swatch.name, style = typography.bodyMediumEmphasized, color = colors.textPrimary)
                    Text(swatch.displayRole(s.isZh), style = typography.caption, color = colors.textTertiary)
                }
                Text(hex, style = typography.code, color = colors.textSecondary)
            }
        }
    }
}

@Composable
private fun TypographySpecimenCard(
    title: String,
    entries: List<Pair<String, TextStyle>>,
) {
    val colors = OpuixTheme.colors
    val cardShape = remember { RoundedCornerShape(16.dp) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = OpuixTheme.typography.bodySmall.copy(
                fontSize = 13.sp,
                fontWeight = OpuixFontWeights.Medium,
            ),
            color = colors.textTertiary,
            modifier = Modifier.padding(start = 6.dp),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(colors.surface, cardShape),
        ) {
            entries.forEachIndexed { idx, (tokenName, style) ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = tokenName,
                        style = OpuixTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = colors.textTertiary,
                    )
                    Text(
                        text = "您的账户已被禁用。",
                        style = style,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "Your account has been disabled.",
                        style = style,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "0123456789 !@#$%&",
                        style = style,
                        color = colors.textTertiary,
                    )
                }
                if (idx != entries.lastIndex) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(colors.divider),
                    )
                }
            }
        }
    }
}

private fun parseSwatchColor(name: String, colors: com.nl8526.opuix.theme.OpuixColors): Color =
    when (name) {
        "bg" -> colors.bg
        "surfaceSheet" -> colors.surfaceSheet
        "surface" -> colors.surface
        "surfaceComposer" -> colors.surfaceComposer
        "surfaceAlt" -> colors.surfaceAlt
        "surfacePill" -> colors.surfacePill
        "surfaceControl" -> colors.surfaceControl
        "surfaceTopButton" -> colors.surfaceTopButton
        "interactive" -> colors.interactive
        "accent" -> colors.accent
        "surfaceInverse" -> colors.surfaceInverse
        else -> colors.surface
    }

@Composable
private fun MotionLabShowcase(
    isDark: Boolean,
    onToggleTheme: (Offset?) -> Unit,
    onOpenVoiceMode: () -> Unit,
    onShowToast: (String, String?) -> Unit,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val sh = s.showcase
    var drawerPreviewOpen by remember { mutableStateOf(false) }
    var popoverPreviewOpen by remember { mutableStateOf(false) }
    var popToggle by remember { mutableStateOf(false) }
    var switchToggle by remember { mutableStateOf(true) }
    var checkDemo by remember { mutableStateOf(true) }
    var revealBtnOrigin by remember { mutableStateOf<Offset?>(null) }
    var screenStep by remember { mutableIntStateOf(0) }
    var pillTab by remember { mutableIntStateOf(0) }

    val drawerProgress by animateFloatAsState(
        targetValue = if (drawerPreviewOpen) 1f else 0f,
        animationSpec = OpuixMotion.springSmoothFloat(),
    )
    val slidePx = with(LocalDensity.current) { OpuixMotion.ScreenSlideDistance.roundToPx() }

    // 1. Tab pill spring
    Card(bordered = true) {
        Text(sh.motion1Title, style = OpuixTheme.typography.bodyMediumEmphasized)
        Text(sh.motion1Spec, style = OpuixTheme.typography.caption, color = colors.textTertiary)
        Spacer(Modifier.height(10.dp))
        NavigationBar(
            items = listOf(
                NavigationBarItem(s.tabChat, OpuixIcons.Chats, OpuixIcons.ChatsFilled),
                NavigationBarItem(s.tabProjects, OpuixIcons.Projects, OpuixIcons.ProjectsFilled),
                NavigationBarItem(s.tabCode, OpuixIcons.Code, OpuixIcons.CodeFilled),
            ),
            selectedIndex = pillTab,
            onSelect = { pillTab = it },
            style = NavigationBarStyle.FloatingPill,
        )
    }

    // 2. Drawer depth scale
    Card(bordered = true) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(sh.motion2Title, style = OpuixTheme.typography.bodyMediumEmphasized)
                Text(sh.motion2Spec, style = OpuixTheme.typography.caption, color = colors.textTertiary)
            }
            Button(
                text = if (drawerPreviewOpen) s.closeBtn else sh.motion2Open,
                onClick = { drawerPreviewOpen = !drawerPreviewOpen },
                variant = ButtonVariant.Secondary,
                size = ButtonSize.Compact,
            )
        }
        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .clip(OpuixTheme.shapes.sm)
                .background(if (colors.isDark) Color.Black else colors.surfaceDrawer),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val scale = 1f - 0.07f * drawerProgress
                        scaleX = scale
                        scaleY = scale
                        translationX = size.width * 0.42f * drawerProgress
                    }
                    .clip(RoundedCornerShape((20f * drawerProgress).dp))
                    .background(colors.surfaceSheet)
                    .border(1.dp, colors.border.copy(alpha = drawerProgress), RoundedCornerShape((20f * drawerProgress).dp))
                    .padding(14.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = "${sh.motion2SheetPrefix} ${(drawerProgress * 100).toInt()}%",
                    style = OpuixTheme.typography.bodyMediumEmphasized,
                    color = colors.textPrimary,
                )
            }
        }
    }

    // 3. Popover origin scale
    Card(bordered = true) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(sh.motion3Title, style = OpuixTheme.typography.bodyMediumEmphasized)
                Text(sh.motion3Spec, style = OpuixTheme.typography.caption, color = colors.textTertiary)
            }
            Box {
                Button(
                    text = if (popoverPreviewOpen) sh.motion3Hide else sh.motion3Trigger,
                    onClick = { popoverPreviewOpen = !popoverPreviewOpen },
                    variant = ButtonVariant.Secondary,
                    size = ButtonSize.Compact,
                )
                DropdownMenu(
                    expanded = popoverPreviewOpen,
                    onDismissRequest = { popoverPreviewOpen = false },
                    options = listOf(
                        DropdownOption(sh.motion3OptSpring, icon = OpuixIcons.OpuixSpark),
                        DropdownOption(sh.motion3OptExit, icon = OpuixIcons.ArrowClockwise),
                    ),
                    alignment = Alignment.BottomEnd,
                    offsetDp = DpOffset(0.dp, (-44).dp),
                    transformOrigin = TransformOrigin(1f, 1f),
                    onOptionSelected = {},
                )
            }
        }
    }

    // 4. Screen push / pop
    Card(bordered = true) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(sh.motion4Title, style = OpuixTheme.typography.bodyMediumEmphasized)
                Text(sh.motion4Spec, style = OpuixTheme.typography.caption, color = colors.textTertiary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(sh.motion4Pop, { if (screenStep > 0) screenStep-- }, variant = ButtonVariant.Ghost, size = ButtonSize.Compact, enabled = screenStep > 0)
                Button(sh.motion4Push, { screenStep++ }, variant = ButtonVariant.Primary, size = ButtonSize.Compact)
            }
        }
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(OpuixTheme.shapes.xs)
                .background(colors.surfaceAlt)
                .border(1.dp, colors.borderSubtle, OpuixTheme.shapes.xs),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = screenStep,
                transitionSpec = {
                    if (targetState > initialState) {
                        OpuixMotion.screenPushTransform(slidePx)
                    } else {
                        OpuixMotion.screenPopTransform(slidePx)
                    }
                },
                label = "motionLabScreen",
            ) { step ->
                Text(
                    text = "${sh.motion4DepthPrefix} $step",
                    style = OpuixTheme.typography.headline,
                    color = colors.textPrimary,
                )
            }
        }
    }

    // 5. Expressive icon pop & switch spring
    Card(bordered = true) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(sh.motion5Title, style = OpuixTheme.typography.bodyMediumEmphasized)
                Text(sh.motion5Spec, style = OpuixTheme.typography.caption, color = colors.textTertiary)
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(OpuixTheme.shapes.circle)
                    .background(colors.surfaceInverse)
                    .clickable { popToggle = !popToggle },
                contentAlignment = Alignment.Center,
            ) {
                AnimatedContent(
                    targetState = popToggle,
                    transitionSpec = { OpuixMotion.expressivePopTransform() },
                    label = "motionLabPop",
                ) { showSend ->
                    Icon(
                        imageVector = if (showSend) OpuixIcons.ArrowUp else OpuixIcons.VoiceWaveform,
                        size = 20.dp,
                        tint = colors.textOnInverse,
                    )
                }
            }
        }
    }

    SegmentedCardGroup(title = sh.motion6Title) {
        SuperSwitch(
            title = sh.motion6RowTitle,
            summary = sh.motion6RowSummary,
            checked = switchToggle,
            onCheckedChange = { switchToggle = it },
            position = SegmentedItemPosition.Single,
        )
    }

    SegmentedCardGroup(title = s.motionLabExtrasTitle) {
        SuperArrow(
            title = s.triggerCircularReveal,
            summary = if (isDark) s.moreSwitchLight else s.moreSwitchDark,
            leadingIcon = if (isDark) OpuixIcons.Sun else OpuixIcons.Moon,
            position = SegmentedItemPosition.First,
            onClickWithOrigin = { tapOrigin -> onToggleTheme(tapOrigin) },
            onClick = { onToggleTheme(revealBtnOrigin) },
        )
        SuperArrow(
            title = s.triggerVoiceMode,
            leadingIcon = OpuixIcons.VoiceWaveform,
            position = SegmentedItemPosition.Middle,
            onClick = onOpenVoiceMode,
        )
        SuperArrow(
            title = s.triggerSnackbar,
            leadingIcon = OpuixIcons.Bell,
            position = SegmentedItemPosition.Middle,
            onClick = { onShowToast(sh.motionSnackbarToast, s.undoLabel) },
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(OpuixTheme.shapes.segmentedLast)
                .background(colors.surface, OpuixTheme.shapes.segmentedLast)
                .clickable { checkDemo = !checkDemo }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(s.triggerCheckmarkAnim, style = OpuixTheme.typography.bodyMedium, color = colors.textPrimary)
            AnimatedCheckmark(
                checked = checkDemo,
                size = 22.dp,
                color = colors.interactive,
                animateOnFirstCompose = true,
            )
        }
    }
}
