package com.nl8526.opuix.gallery

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nl8526.opuix.components.Banner
import com.nl8526.opuix.components.BannerTone
import com.nl8526.opuix.components.Button
import com.nl8526.opuix.components.ButtonSize
import com.nl8526.opuix.components.ButtonVariant
import com.nl8526.opuix.components.Card
import com.nl8526.opuix.components.ChromeTopBar
import com.nl8526.opuix.components.CircularIconButton
import com.nl8526.opuix.components.ColorModeSelector
import com.nl8526.opuix.components.ConnectedIconButtonAction
import com.nl8526.opuix.components.ConnectedIconButtonGroup
import com.nl8526.opuix.components.DropdownMenu
import com.nl8526.opuix.components.DropdownOption
import com.nl8526.opuix.components.Icon
import com.nl8526.opuix.components.Scaffold
import com.nl8526.opuix.components.SegmentedCardGroup
import com.nl8526.opuix.components.SegmentedItemPosition
import com.nl8526.opuix.components.SnackbarHost
import com.nl8526.opuix.components.SnackbarHostState
import com.nl8526.opuix.components.StatusTone
import com.nl8526.opuix.components.SuperArrow
import com.nl8526.opuix.components.SuperBottomSheet
import com.nl8526.opuix.components.SuperDropdown
import com.nl8526.opuix.components.SuperSelectionRow
import com.nl8526.opuix.components.SuperSwitch
import com.nl8526.opuix.components.Tag
import com.nl8526.opuix.components.Text
import com.nl8526.opuix.components.OpuixAospTransitionStyle
import com.nl8526.opuix.components.OpuixBrandMark
import com.nl8526.opuix.components.OpuixSlider
import com.nl8526.opuix.components.OpuixSnowfallOverlay
import com.nl8526.opuix.components.forSegmentedPosition
import com.nl8526.opuix.components.observeSnowfallTouch
import com.nl8526.opuix.components.rememberCollapsingHeaderState
import com.nl8526.opuix.components.rememberSnowfallState
import com.nl8526.opuix.icons.OpuixIcons
import com.nl8526.opuix.platform.rememberDeviceTiltVector
import com.nl8526.opuix.theme.OpuixColorSpec
import com.nl8526.opuix.theme.OpuixFontWeights
import com.nl8526.opuix.theme.OpuixMotion
import com.nl8526.opuix.theme.OpuixPaletteStyle
import com.nl8526.opuix.theme.OpuixPresetKeyColors
import com.nl8526.opuix.theme.OpuixTheme
import kotlin.math.roundToInt

@Composable
private fun EmbeddedSettingsTopBar(
    title: String,
    navigationIcon: ImageVector? = null,
    navigationDescription: String? = null,
    onNavigationClick: (() -> Unit)? = null,
    actions: List<ConnectedIconButtonAction> = emptyList(),
) {
    val colors = OpuixTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.bg)
            .padding(
                horizontal = OpuixTheme.spacing.chromeHorizontal,
                vertical = 10.dp,
            )
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (navigationIcon != null && onNavigationClick != null) {
            CircularIconButton(
                icon = navigationIcon,
                contentDescription = navigationDescription,
                onClick = onNavigationClick,
                backgroundColor = colors.surfaceTopButton,
                iconTint = colors.textPrimary,
                modifier = Modifier.size(OpuixTheme.spacing.topButtonSize),
            )
            Spacer(Modifier.width(10.dp))
        }
        Text(
            text = title,
            style = OpuixTheme.typography.headline.copy(fontWeight = OpuixFontWeights.SemiBold),
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(start = if (navigationIcon == null) 4.dp else 0.dp, end = 8.dp),
        )
        if (actions.isNotEmpty()) {
            ConnectedIconButtonGroup(actions = actions)
        }
    }
}

@Composable
private fun Modifier.masterPaneRowHighlight(
    active: Boolean,
    position: SegmentedItemPosition,
): Modifier {
    if (!active) return this
    val colors = OpuixTheme.colors
    val shape = OpuixTheme.shapes.forSegmentedPosition(position)
    val overlayColor = colors.interactive.copy(alpha = if (colors.isDark) 0.16f else 0.09f)
    val barColor = colors.interactive
    return this
        .clip(shape)
        .drawWithContent {
            drawContent()
            drawRect(color = overlayColor)
            val barWidth = 3.dp.toPx()
            val barHeight = (size.height * 0.44f).coerceAtLeast(18.dp.toPx())
            val barTop = (size.height - barHeight) / 2f
            drawRoundRect(
                color = barColor,
                topLeft = Offset(0f, barTop),
                size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth, barWidth),
            )
        }
}

/**
 * 1:1 airy Opuix `Settings` hub:
 * - Large bold `Settings` title BELOW top circular buttons (`←` / `ⓘ`)
 * - Pure-white borderless Profile card (`OpuixBrandMark` 44dp emblem)
 * - Pure-white borderless Showcase Promo card
 * - Group 1 (clean 2-row card): `Appearance`, `Language`
 * - Group 2 (clean 4-row card): `Capabilities`, `Navigation & Motion`, `Overlays & Feedback`, `About & Licenses`
 * - Group 3: `Reset demo state` (single destructive row)
 */
@Composable
internal fun SettingsPage(
    language: GalleryLanguage,
    onLanguageChange: (GalleryLanguage) -> Unit,
    onBack: () -> Unit,
    onOpenShowcaseHub: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenCapabilities: () -> Unit,
    onOpenNavigation: () -> Unit,
    onOpenOverlays: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenLicenses: () -> Unit,
    onOpenTypographyShowcase: () -> Unit,
    onShowToast: (String) -> Unit,
    onReset: () -> Unit,
    snackbarState: SnackbarHostState,
    isMasterPane: Boolean = false,
    activeSubRoute: GalleryRoute? = null,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val scrollState = rememberScrollState()
    val (collapseProgress, settingsCollapseNested) = rememberCollapsingHeaderState()
    var infoMenuOpen by remember { mutableStateOf(false) }
    var policySheetKind by remember { mutableStateOf<Int?>(null) }

    val languageOptions = remember(s) {
        listOf(
            DropdownOption(s.langSystem),
            DropdownOption(s.langZhCn),
            DropdownOption(s.langEn),
        )
    }

    val infoMenuOptions = remember(s) {
        listOf(
            DropdownOption(label = s.settingsInfoVersion, enabled = false),
            DropdownOption(
                label = s.settingsInfoGuidelines,
                icon = OpuixIcons.ExternalLink,
                dividerBefore = true,
            ),
            DropdownOption(
                label = s.settingsInfoTerms,
                icon = OpuixIcons.ExternalLink,
            ),
            DropdownOption(
                label = s.settingsInfoPrivacy,
                icon = OpuixIcons.ExternalLink,
            ),
            DropdownOption(
                label = s.settingsInfoLicenses,
                icon = OpuixIcons.File,
            ),
            DropdownOption(
                label = s.settingsInfoAbout,
                icon = OpuixIcons.ExternalLink,
                dividerBefore = true,
            ),
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.nestedScroll(settingsCollapseNested),
            backgroundColor = colors.bg,
            contentHorizontalPadding = OpuixTheme.spacing.settingsHorizontal,
            topBar = {
                val infoAction = ConnectedIconButtonAction(
                    icon = OpuixIcons.InfoCircle,
                    contentDescription = s.aboutLicensesTitle,
                    active = infoMenuOpen,
                    onClick = { infoMenuOpen = !infoMenuOpen },
                )
                if (isMasterPane) {
                    EmbeddedSettingsTopBar(
                        title = s.settingsTitle,
                        navigationIcon = OpuixIcons.Close,
                        navigationDescription = s.closeBtn,
                        onNavigationClick = onBack,
                        actions = listOf(infoAction),
                    )
                } else {
                    ChromeTopBar(
                        title = s.settingsTitle,
                        largeTitle = true,
                        collapseProgress = collapseProgress,
                        navigationIcon = OpuixIcons.ArrowBack,
                        navigationDescription = s.cdGoBack,
                        onNavigationClick = onBack,
                        actions = listOf(infoAction),
                    )
                }
            },
            snackbarHost = { SnackbarHost(state = snackbarState) },
        ) { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(contentPadding)
                .then(if (isMasterPane) Modifier else Modifier.navigationBarsPadding())
                .padding(bottom = if (isMasterPane) 24.dp else 40.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            SettingsHubCards(
                language = language,
                languageOptions = languageOptions,
                onLanguageChange = onLanguageChange,
                onOpenShowcaseHub = onOpenShowcaseHub,
                onOpenAppearance = onOpenAppearance,
                onOpenCapabilities = onOpenCapabilities,
                onOpenNavigation = onOpenNavigation,
                onOpenOverlays = onOpenOverlays,
                onOpenAbout = onOpenAbout,
                onReset = onReset,
                isMasterPane = isMasterPane,
                activeSubRoute = activeSubRoute,
            )
        }
        }

        SettingsInfoMenuAndPolicySheet(
            infoMenuOpen = infoMenuOpen,
            onInfoMenuDismiss = { infoMenuOpen = false },
            infoMenuOptions = infoMenuOptions,
            policySheetKind = policySheetKind,
            onPolicySheetKindChange = { policySheetKind = it },
            onOpenLicenses = onOpenLicenses,
            onOpenAbout = onOpenAbout,
            onOpenTypographyShowcase = onOpenTypographyShowcase,
            menuModifier = Modifier
                .align(Alignment.TopEnd)
                .then(if (isMasterPane) Modifier else Modifier.statusBarsPadding())
                .padding(top = 56.dp, end = 16.dp),
        )
    }
}

@Composable
private fun SettingsHubCards(
    language: GalleryLanguage,
    languageOptions: List<DropdownOption>,
    onLanguageChange: (GalleryLanguage) -> Unit,
    onOpenShowcaseHub: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenCapabilities: () -> Unit,
    onOpenNavigation: () -> Unit,
    onOpenOverlays: () -> Unit,
    onOpenAbout: () -> Unit,
    onReset: () -> Unit,
    isMasterPane: Boolean,
    activeSubRoute: GalleryRoute?,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    Column(
        modifier = Modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(OpuixTheme.spacing.segmentedSectionGap),
    ) {
        // Card 1: Profile card (pure-white, borderless, airy)
        Card(
            bordered = false,
            color = colors.surface,
            shape = OpuixTheme.shapes.segmentedSingle,
            padding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                OpuixBrandMark(
                    size = 44.dp,
                    contentDescription = s.cdOpuixMark,
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = s.settingsProfileTitle,
                        style = OpuixTheme.typography.bodyLarge.copy(fontWeight = OpuixFontWeights.Emphasized),
                        color = colors.textPrimary,
                    )
                    Text(
                        text = s.settingsProfileSubtitle,
                        style = OpuixTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                }
            }
        }

        // Card 2: Showcase Promo card
        Card(
            bordered = false,
            color = colors.surface,
            shape = OpuixTheme.shapes.segmentedSingle,
            padding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = s.settingsPromoTitle,
                    style = OpuixTheme.typography.bodyLarge.copy(fontWeight = OpuixFontWeights.Emphasized),
                    color = colors.textPrimary,
                )
                Text(
                    text = s.settingsPromoSubtitle,
                    style = OpuixTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
                Spacer(Modifier.height(6.dp))
                Button(
                    text = s.settingsPromoCta,
                    onClick = onOpenShowcaseHub,
                    variant = ButtonVariant.Primary,
                    size = ButtonSize.Compact,
                )
            }
        }

        // Group 1: Clean 2-row card (Appearance / Language)
        SegmentedCardGroup {
            SuperArrow(
                title = s.settingsAppearanceShort,
                leadingIcon = OpuixIcons.Palette,
                onClick = onOpenAppearance,
                position = SegmentedItemPosition.First,
                modifier = Modifier.masterPaneRowHighlight(
                    active = isMasterPane && (activeSubRoute == GalleryRoute.SettingsAppearance || activeSubRoute == GalleryRoute.Settings),
                    position = SegmentedItemPosition.First,
                ),
            )
            SuperDropdown(
                title = s.settingsLanguageShort,
                leadingIcon = OpuixIcons.Translate,
                options = languageOptions,
                selectedIndex = language.ordinal,
                onSelectedIndexChange = { idx ->
                    onLanguageChange(GalleryLanguage.entries.getOrElse(idx) { GalleryLanguage.System })
                },
                position = SegmentedItemPosition.Last,
            )
        }

        // Group 2: Clean 4-row card (zero subtitle clutter, crisp textPrimary icons)
        SegmentedCardGroup {
            SuperArrow(
                title = s.settingsCapabilitiesTitle,
                leadingIcon = OpuixIcons.Briefcase,
                onClick = onOpenCapabilities,
                position = SegmentedItemPosition.First,
                modifier = Modifier.masterPaneRowHighlight(
                    active = isMasterPane && activeSubRoute == GalleryRoute.SettingsCapabilities,
                    position = SegmentedItemPosition.First,
                ),
            )
            SuperArrow(
                title = s.settingsNavMotionTitle,
                leadingIcon = OpuixIcons.Sliders,
                onClick = onOpenNavigation,
                position = SegmentedItemPosition.Middle,
                modifier = Modifier.masterPaneRowHighlight(
                    active = isMasterPane && activeSubRoute == GalleryRoute.SettingsNavigation,
                    position = SegmentedItemPosition.Middle,
                ),
            )
            SuperArrow(
                title = s.settingsOverlaysTitle,
                leadingIcon = OpuixIcons.Bell,
                onClick = onOpenOverlays,
                position = SegmentedItemPosition.Middle,
                modifier = Modifier.masterPaneRowHighlight(
                    active = isMasterPane && activeSubRoute == GalleryRoute.SettingsOverlays,
                    position = SegmentedItemPosition.Middle,
                ),
            )
            SuperArrow(
                title = s.aboutLicensesTitle,
                leadingIcon = OpuixIcons.InfoCircle,
                onClick = onOpenAbout,
                position = SegmentedItemPosition.Last,
                modifier = Modifier.masterPaneRowHighlight(
                    active = isMasterPane && (activeSubRoute == GalleryRoute.SettingsAbout || activeSubRoute == GalleryRoute.SettingsLicenses),
                    position = SegmentedItemPosition.Last,
                ),
            )
        }

        // Group 3: Destructive reset
        SegmentedCardGroup {
            SuperArrow(
                title = s.resetDemoTitle,
                leadingIcon = OpuixIcons.SignOut,
                destructive = true,
                onClick = onReset,
                position = SegmentedItemPosition.Single,
            )
        }
    }
}

@Composable
private fun SettingsInfoMenuAndPolicySheet(
    infoMenuOpen: Boolean,
    onInfoMenuDismiss: () -> Unit,
    infoMenuOptions: List<DropdownOption>,
    policySheetKind: Int?,
    onPolicySheetKindChange: (Int?) -> Unit,
    onOpenLicenses: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenTypographyShowcase: () -> Unit,
    menuModifier: Modifier = Modifier,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current

    // Top-right anchored (i) version & info popover menu
    Box(modifier = menuModifier) {
        DropdownMenu(
            expanded = infoMenuOpen,
            onDismissRequest = onInfoMenuDismiss,
            options = infoMenuOptions,
            alignment = Alignment.TopEnd,
            transformOrigin = TransformOrigin(1f, 0f),
            minWidth = 264.dp,
            maxWidth = 288.dp,
            onOptionSelected = { idx ->
                when (idx) {
                    0 -> Unit
                    1 -> onPolicySheetKindChange(0)
                    2 -> onPolicySheetKindChange(1)
                    3 -> onPolicySheetKindChange(2)
                    4 -> onOpenLicenses()
                    5 -> onOpenAbout()
                }
            },
        )
    }

    var displayedPolicyKind by remember { mutableStateOf<Int?>(null) }
    if (policySheetKind != null) {
        displayedPolicyKind = policySheetKind
    }
    val activePolicy = displayedPolicyKind
    val policyTitle = when (activePolicy) {
        0 -> s.settingsInfoGuidelines
        1 -> s.settingsInfoTerms
        2 -> s.settingsInfoPrivacy
        else -> ""
    }
    val policyBody = when (activePolicy) {
        0 -> s.policyGuidelinesBody
        1 -> s.policyTermsBody
        2 -> s.policyPrivacyBody
        else -> ""
    }
    SuperBottomSheet(
        visible = policySheetKind != null,
        onDismissRequest = { onPolicySheetKindChange(null) },
        title = policyTitle,
        scrollableContent = true,
        primaryActionText = when (activePolicy) {
            0 -> s.openTypographyLab
            1 -> s.settingsInfoLicenses
            else -> s.doneBtn
        },
        onPrimaryAction = {
            val kind = policySheetKind
            onPolicySheetKindChange(null)
            when (kind) {
                0 -> onOpenTypographyShowcase()
                1 -> onOpenLicenses()
                else -> Unit
            }
        },
        secondaryActionText = if (activePolicy == 0 || activePolicy == 1) s.closeBtn else null,
        onExitComplete = {
            if (policySheetKind == null) {
                displayedPolicyKind = null
            }
        },
    ) {
        Text(
            text = policyBody,
            style = OpuixTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )
    }
}

@Composable
internal fun SettingsAppearancePage(
    language: GalleryLanguage,
    onLanguageChange: (GalleryLanguage) -> Unit,
    colorMode: Int,
    onColorModeChange: (Int, Offset?) -> Unit,
    highContrast: Boolean,
    onHighContrastChange: (Boolean) -> Unit,
    monetEnabled: Boolean,
    onMonetEnabledChange: (Boolean) -> Unit,
    wallpaperColorSupported: Boolean,
    monetKeyIndex: Int,
    onMonetKeyIndexChange: (Int) -> Unit,
    monetPaletteStyle: OpuixPaletteStyle,
    onMonetPaletteStyleChange: (OpuixPaletteStyle) -> Unit,
    monetColorSpec: OpuixColorSpec,
    onMonetColorSpecChange: (OpuixColorSpec) -> Unit,
    globalUiScale: Float,
    onGlobalUiScaleChange: (Float) -> Unit,
    aospEffectsEnabled: Boolean,
    onAospEffectsEnabledChange: (Boolean) -> Unit,
    aospTransitionStyle: OpuixAospTransitionStyle,
    onAospTransitionStyleChange: (OpuixAospTransitionStyle) -> Unit,
    aospCornerClip: Boolean,
    onAospCornerClipChange: (Boolean) -> Unit,
    aospBackdropDim: Boolean,
    onAospBackdropDimChange: (Boolean) -> Unit,
    responseFont: Int,
    onResponseFontChange: (Int) -> Unit,
    onBack: () -> Unit,
    onOpenTypographyShowcase: () -> Unit,
    snackbarState: SnackbarHostState,
    isEmbeddedPane: Boolean = false,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val previewGreetingPool = remember(s) { s.contextualGreetings() }
    var previewGreetingIdx by remember(s) { mutableIntStateOf(pickNextRandomGreeting(s, -1)) }
    val previewGreeting = previewGreetingPool[previewGreetingIdx.coerceIn(0, previewGreetingPool.lastIndex)]
    val languageOptions = remember(s) {
        listOf(
            DropdownOption(s.langSystem),
            DropdownOption(s.langZhCn),
            DropdownOption(s.langEn),
        )
    }
    val sansFontFamily = OpuixTheme.typography.bodyMedium.fontFamily
    val serifFontFamily = OpuixTheme.typography.serifBody.fontFamily
    val responseFontOptions = remember(s, sansFontFamily, serifFontFamily) {
        listOf(
            DropdownOption(
                label = s.fontSansTitle,
                subtitle = s.fontSansSummary,
                fontFamily = sansFontFamily,
            ),
            DropdownOption(
                label = s.fontSerifTitle,
                subtitle = s.fontSerifSummary,
                fontFamily = serifFontFamily,
            ),
        )
    }
    Scaffold(
        backgroundColor = colors.bg,
        contentHorizontalPadding = OpuixTheme.spacing.settingsHorizontal,
        topBar = {
            if (isEmbeddedPane) {
                EmbeddedSettingsTopBar(title = s.settingsAppearanceShort)
            } else {
                ChromeTopBar(
                    title = s.settingsAppearanceShort,
                    largeTitle = false,
                    navigationIcon = OpuixIcons.ArrowBack,
                    navigationDescription = s.cdGoBack,
                    onNavigationClick = onBack,
                )
            }
        },
        snackbarHost = { SnackbarHost(state = snackbarState) },
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(contentPadding)
                .then(if (isEmbeddedPane) Modifier else Modifier.navigationBarsPadding())
                .padding(bottom = if (isEmbeddedPane) 24.dp else 40.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(OpuixTheme.spacing.segmentedSectionGap),
            ) {
                Card(
                    bordered = false,
                    color = colors.surface,
                    shape = OpuixTheme.shapes.segmentedSingle,
                    padding = PaddingValues(20.dp),
                    onClick = { previewGreetingIdx = pickNextRandomGreeting(s, previewGreetingIdx) },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(s.livePreviewLabel, style = OpuixTheme.typography.bodySmall, color = colors.textTertiary)
                        Tag(if (colors.isDark) s.darkTag else s.lightTag, tone = StatusTone.Info)
                    }
                    Spacer(Modifier.height(10.dp))
                    AnimatedContent(
                        targetState = previewGreeting,
                        transitionSpec = {
                            (
                                fadeIn(tween(200)) +
                                    scaleIn(tween(200), initialScale = 0.96f)
                                ) togetherWith fadeOut(tween(130))
                        },
                        label = "appearanceGreetingPreview",
                    ) { text ->
                        Text(
                            text = text,
                            style = OpuixTheme.typography.displaySerif.copy(fontSize = 26.sp, lineHeight = 34.sp),
                            color = colors.textPrimary,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = s.appearancePreviewBody,
                        style = if (responseFont == 1) {
                            OpuixTheme.typography.serifBody
                        } else {
                            OpuixTheme.typography.bodyMedium
                        },
                        color = colors.textSecondary,
                    )
                }

                AppearanceThemeAndMonetSections(
                    colorMode = colorMode,
                    onColorModeChange = onColorModeChange,
                    highContrast = highContrast,
                    onHighContrastChange = onHighContrastChange,
                    monetEnabled = monetEnabled,
                    onMonetEnabledChange = onMonetEnabledChange,
                    wallpaperColorSupported = wallpaperColorSupported,
                    monetKeyIndex = monetKeyIndex,
                    onMonetKeyIndexChange = onMonetKeyIndexChange,
                    monetPaletteStyle = monetPaletteStyle,
                    onMonetPaletteStyleChange = onMonetPaletteStyleChange,
                    monetColorSpec = monetColorSpec,
                    onMonetColorSpecChange = onMonetColorSpecChange,
                )

                AppearanceScaleAndMotionSections(
                    globalUiScale = globalUiScale,
                    onGlobalUiScaleChange = onGlobalUiScaleChange,
                    aospEffectsEnabled = aospEffectsEnabled,
                    onAospEffectsEnabledChange = onAospEffectsEnabledChange,
                    aospTransitionStyle = aospTransitionStyle,
                    onAospTransitionStyleChange = onAospTransitionStyleChange,
                    aospCornerClip = aospCornerClip,
                    onAospCornerClipChange = onAospCornerClipChange,
                    aospBackdropDim = aospBackdropDim,
                    onAospBackdropDimChange = onAospBackdropDimChange,
                )

                SegmentedCardGroup(title = s.sectionLanguage) {
                    SuperDropdown(
                        title = s.languageTitle,
                        leadingIcon = OpuixIcons.Translate,
                        options = languageOptions,
                        selectedIndex = language.ordinal,
                        onSelectedIndexChange = { idx ->
                            onLanguageChange(GalleryLanguage.entries.getOrElse(idx) { GalleryLanguage.System })
                        },
                        position = SegmentedItemPosition.Single,
                    )
                }

                SegmentedCardGroup(title = s.responseFontSection) {
                    SuperDropdown(
                        title = s.responseFontTitle,
                        leadingIcon = OpuixIcons.TextAa,
                        options = responseFontOptions,
                        selectedIndex = responseFont,
                        onSelectedIndexChange = onResponseFontChange,
                        position = SegmentedItemPosition.Single,
                    )
                }

                SegmentedCardGroup {
                    SuperArrow(
                        title = s.openTypographyLab,
                        leadingIcon = OpuixIcons.TextAa,
                        onClick = onOpenTypographyShowcase,
                        position = SegmentedItemPosition.Single,
                    )
                }
            }
        }
    }
}

@Composable
private fun AppearanceThemeAndMonetSections(
    colorMode: Int,
    onColorModeChange: (Int, Offset?) -> Unit,
    highContrast: Boolean,
    onHighContrastChange: (Boolean) -> Unit,
    monetEnabled: Boolean,
    onMonetEnabledChange: (Boolean) -> Unit,
    wallpaperColorSupported: Boolean,
    monetKeyIndex: Int,
    onMonetKeyIndexChange: (Int) -> Unit,
    monetPaletteStyle: OpuixPaletteStyle,
    onMonetPaletteStyleChange: (OpuixPaletteStyle) -> Unit,
    monetColorSpec: OpuixColorSpec,
    onMonetColorSpecChange: (OpuixColorSpec) -> Unit,
) {
    val s = LocalGalleryStrings.current
    val keyColorOptions = remember(s, wallpaperColorSupported) {
        buildList {
            if (wallpaperColorSupported) {
                add(DropdownOption(s.monetSystemWallpaper))
            }
            OpuixPresetKeyColors.forEach { (name, _) ->
                add(DropdownOption(name))
            }
        }
    }
    val paletteStyleOptions = remember {
        OpuixPaletteStyle.entries.map { DropdownOption(it.name) }
    }
    val spec2025Supported = monetPaletteStyle.supportsSpec2025()
    val colorSpecOptions = remember(spec2025Supported) {
        if (spec2025Supported) {
            OpuixColorSpec.entries.map { DropdownOption(it.name) }
        } else {
            listOf(DropdownOption(OpuixColorSpec.Spec2021.name))
        }
    }

    SegmentedCardGroup(title = s.themeSection) {
        ColorModeSelector(
            selectedMode = colorMode,
            title = s.colorModeTitle,
            onModeSelected = { onColorModeChange(it, null) },
            onModeSelectedWithOrigin = { mode, origin -> onColorModeChange(mode, origin) },
            position = SegmentedItemPosition.First,
        )
        SuperSwitch(
            title = s.highContrastTitle,
            summary = s.highContrastSummary,
            checked = highContrast,
            onCheckedChange = onHighContrastChange,
            position = SegmentedItemPosition.Last,
        )
    }

    SegmentedCardGroup(title = s.monetSectionTitle) {
        SuperSwitch(
            title = s.monetDynamicColorTitle,
            checked = monetEnabled,
            onCheckedChange = onMonetEnabledChange,
            position = if (monetEnabled) SegmentedItemPosition.First else SegmentedItemPosition.Single,
        )
        AnimatedVisibility(
            visible = monetEnabled,
            enter = expandVertically(
                animationSpec = tween(240, easing = OpuixMotion.EaseEmphasizedDecelerate),
                expandFrom = Alignment.Top,
            ) + fadeIn(tween(180)),
            exit = shrinkVertically(
                animationSpec = tween(200, easing = OpuixMotion.EaseEmphasizedDecelerate),
                shrinkTowards = Alignment.Top,
            ) + fadeOut(tween(130)),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(OpuixTheme.spacing.segmentedRowGap)) {
                SuperDropdown(
                    title = s.monetKeyColorTitle,
                    options = keyColorOptions,
                    selectedIndex = monetKeyIndex.coerceIn(0, keyColorOptions.lastIndex),
                    onSelectedIndexChange = onMonetKeyIndexChange,
                    position = SegmentedItemPosition.Middle,
                    showValueRight = true,
                )
                SuperDropdown(
                    title = s.monetPaletteStyleTitle,
                    options = paletteStyleOptions,
                    selectedIndex = monetPaletteStyle.ordinal,
                    onSelectedIndexChange = { idx ->
                        onMonetPaletteStyleChange(
                            OpuixPaletteStyle.entries.getOrElse(idx) { OpuixPaletteStyle.TonalSpot },
                        )
                    },
                    position = SegmentedItemPosition.Middle,
                    showValueRight = true,
                )
                SuperDropdown(
                    title = s.monetColorSpecTitle,
                    options = colorSpecOptions,
                    selectedIndex = if (spec2025Supported) monetColorSpec.ordinal else 0,
                    onSelectedIndexChange = { idx ->
                        if (spec2025Supported) {
                            onMonetColorSpecChange(
                                OpuixColorSpec.entries.getOrElse(idx) { OpuixColorSpec.Spec2021 },
                            )
                        }
                    },
                    enabled = spec2025Supported,
                    position = SegmentedItemPosition.Last,
                    showValueRight = true,
                )
            }
        }
    }
}

@Composable
private fun AppearanceScaleAndMotionSections(
    globalUiScale: Float,
    onGlobalUiScaleChange: (Float) -> Unit,
    aospEffectsEnabled: Boolean,
    onAospEffectsEnabledChange: (Boolean) -> Unit,
    aospTransitionStyle: OpuixAospTransitionStyle,
    onAospTransitionStyleChange: (OpuixAospTransitionStyle) -> Unit,
    aospCornerClip: Boolean,
    onAospCornerClipChange: (Boolean) -> Unit,
    aospBackdropDim: Boolean,
    onAospBackdropDimChange: (Boolean) -> Unit,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    var scaleDraft by remember { mutableFloatStateOf(globalUiScale) }
    LaunchedEffect(globalUiScale) {
        scaleDraft = globalUiScale
    }
    val aospStyleOptions = remember(s) {
        listOf(
            DropdownOption(s.aospStyleInwardShrink),
            DropdownOption(s.aospStyleCrossActivity),
            DropdownOption(s.aospStyleSharedAxisSlide),
            DropdownOption(s.aospStyleSharedAxisZ),
            DropdownOption(s.aospStyleBottomUpModal),
        )
    }

    SegmentedCardGroup(title = s.globalScaleSection) {
        Card(
            bordered = false,
            color = colors.surface,
            shape = OpuixTheme.shapes.segmentedSingle,
            padding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = s.globalScaleTitle,
                        style = OpuixTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                        color = colors.textPrimary,
                    )
                    Text(
                        text = s.globalScaleHint,
                        style = OpuixTheme.typography.bodySmall,
                        color = colors.textTertiary,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${(scaleDraft * 100f).roundToInt()}%",
                        style = OpuixTheme.typography.numeric.copy(
                            fontSize = 14.sp,
                            fontWeight = OpuixFontWeights.Emphasized,
                        ),
                        color = colors.accent,
                    )
                    if ((globalUiScale * 100f).roundToInt() != 100) {
                        Text(
                            text = s.globalScaleReset,
                            style = OpuixTheme.typography.bodySmall.copy(
                                fontWeight = OpuixFontWeights.Medium,
                            ),
                            color = colors.interactive,
                            modifier = Modifier
                                .clip(OpuixTheme.shapes.pill)
                                .clickable {
                                    scaleDraft = 1.0f
                                    onGlobalUiScaleChange(1.0f)
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            OpuixSlider(
                value = scaleDraft.coerceIn(0.80f, 1.20f),
                onValueChange = { next ->
                    scaleDraft = ((next * 20f).roundToInt() / 20f).coerceIn(0.80f, 1.20f)
                },
                onValueChangeFinished = {
                    onGlobalUiScaleChange(scaleDraft.coerceIn(0.80f, 1.20f))
                },
                valueRange = 0.80f..1.20f,
                steps = 7,
            )
        }
    }

    SegmentedCardGroup(title = s.aospEffectsSection) {
        SuperSwitch(
            title = s.aospEffectsEnableTitle,
            checked = aospEffectsEnabled,
            onCheckedChange = onAospEffectsEnabledChange,
            position = if (aospEffectsEnabled) SegmentedItemPosition.First else SegmentedItemPosition.Single,
        )
        AnimatedVisibility(
            visible = aospEffectsEnabled,
            enter = expandVertically(
                animationSpec = tween(240, easing = OpuixMotion.EaseEmphasizedDecelerate),
                expandFrom = Alignment.Top,
            ) + fadeIn(tween(180)),
            exit = shrinkVertically(
                animationSpec = tween(200, easing = OpuixMotion.EaseEmphasizedDecelerate),
                shrinkTowards = Alignment.Top,
            ) + fadeOut(tween(130)),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(OpuixTheme.spacing.segmentedRowGap)) {
                SuperDropdown(
                    title = s.aospEffectsStyleTitle,
                    options = aospStyleOptions,
                    selectedIndex = aospTransitionStyle.ordinal,
                    onSelectedIndexChange = { idx ->
                        onAospTransitionStyleChange(
                            OpuixAospTransitionStyle.entries.getOrElse(idx) {
                                OpuixAospTransitionStyle.InwardShrink
                            },
                        )
                    },
                    position = SegmentedItemPosition.Middle,
                    showValueRight = true,
                )
                SuperSwitch(
                    title = s.aospCornerClipTitle,
                    checked = aospCornerClip,
                    onCheckedChange = onAospCornerClipChange,
                    position = SegmentedItemPosition.Middle,
                )
                SuperSwitch(
                    title = s.aospBackdropDimTitle,
                    checked = aospBackdropDim,
                    onCheckedChange = onAospBackdropDimChange,
                    position = SegmentedItemPosition.Last,
                )
            }
        }
    }
}

@Composable
internal fun SettingsCapabilitiesPage(
    toolAccess: Int,
    onToolAccessChange: (Int) -> Unit,
    capVisualizations: Boolean,
    onCapVisualizationsChange: (Boolean) -> Unit,
    capCodeExec: Boolean,
    onCapCodeExecChange: (Boolean) -> Unit,
    capNetwork: Boolean,
    onCapNetworkChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    snackbarState: SnackbarHostState,
    isEmbeddedPane: Boolean = false,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    Scaffold(
        backgroundColor = colors.bg,
        contentHorizontalPadding = OpuixTheme.spacing.settingsHorizontal,
        topBar = {
            if (isEmbeddedPane) {
                EmbeddedSettingsTopBar(title = s.settingsCapabilitiesTitle)
            } else {
                ChromeTopBar(
                    title = s.settingsCapabilitiesTitle,
                    largeTitle = false,
                    navigationIcon = OpuixIcons.ArrowBack,
                    navigationDescription = s.cdGoBack,
                    onNavigationClick = onBack,
                )
            }
        },
        snackbarHost = { SnackbarHost(state = snackbarState) },
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(contentPadding)
                .then(if (isEmbeddedPane) Modifier else Modifier.navigationBarsPadding())
                .padding(bottom = if (isEmbeddedPane) 24.dp else 40.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(OpuixTheme.spacing.segmentedSectionGap),
            ) {
            SegmentedCardGroup(title = s.sectionCapabilities) {
                SuperSwitch(
                    title = s.capVizTitle,
                    summary = s.capVizSummary,
                    leadingIcon = OpuixIcons.Shapes,
                    checked = capVisualizations,
                    onCheckedChange = onCapVisualizationsChange,
                    position = SegmentedItemPosition.First,
                )
                SuperSwitch(
                    title = s.capCodeTitle,
                    summary = s.capCodeSummary,
                    leadingIcon = OpuixIcons.Code,
                    checked = capCodeExec,
                    onCheckedChange = onCapCodeExecChange,
                    position = SegmentedItemPosition.Middle,
                )
                SuperSwitch(
                    title = s.capNetTitle,
                    summary = s.capNetSummary,
                    leadingIcon = OpuixIcons.Globe,
                    checked = capNetwork,
                    onCheckedChange = onCapNetworkChange,
                    position = SegmentedItemPosition.Last,
                )
            }

            SegmentedCardGroup(title = s.sectionToolAccess) {
                SuperSelectionRow(
                    title = s.toolAutoTitle,
                    summary = s.toolAutoSummary,
                    selected = toolAccess == 0,
                    onClick = { onToolAccessChange(0) },
                    position = SegmentedItemPosition.First,
                )
                SuperSelectionRow(
                    title = s.toolOnDemandTitle,
                    summary = s.toolOnDemandSummary,
                    selected = toolAccess == 1,
                    onClick = { onToolAccessChange(1) },
                    position = SegmentedItemPosition.Last,
                )
            }
            }
        }
    }
}

@Composable
internal fun SettingsNavigationPage(
    navBarStyle: Int,
    onNavBarStyleChange: (Int) -> Unit,
    showNavLabels: Boolean,
    onShowNavLabelsChange: (Boolean) -> Unit,
    aospEffectsEnabled: Boolean,
    onAospEffectsEnabledChange: (Boolean) -> Unit,
    aospTransitionStyle: OpuixAospTransitionStyle,
    onAospTransitionStyleChange: (OpuixAospTransitionStyle) -> Unit,
    aospCornerClip: Boolean,
    onAospCornerClipChange: (Boolean) -> Unit,
    aospBackdropDim: Boolean,
    onAospBackdropDimChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onOpenMotionLab: () -> Unit,
    snackbarState: SnackbarHostState,
    isEmbeddedPane: Boolean = false,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val aospStyleOptions = remember(s) {
        listOf(
            DropdownOption(s.aospStyleInwardShrink),
            DropdownOption(s.aospStyleCrossActivity),
            DropdownOption(s.aospStyleSharedAxisSlide),
            DropdownOption(s.aospStyleSharedAxisZ),
            DropdownOption(s.aospStyleBottomUpModal),
        )
    }
    Scaffold(
        backgroundColor = colors.bg,
        contentHorizontalPadding = OpuixTheme.spacing.settingsHorizontal,
        topBar = {
            if (isEmbeddedPane) {
                EmbeddedSettingsTopBar(title = s.settingsNavMotionTitle)
            } else {
                ChromeTopBar(
                    title = s.settingsNavMotionTitle,
                    largeTitle = false,
                    navigationIcon = OpuixIcons.ArrowBack,
                    navigationDescription = s.cdGoBack,
                    onNavigationClick = onBack,
                )
            }
        },
        snackbarHost = { SnackbarHost(state = snackbarState) },
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(contentPadding)
                .then(if (isEmbeddedPane) Modifier else Modifier.navigationBarsPadding())
                .padding(bottom = if (isEmbeddedPane) 24.dp else 40.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(OpuixTheme.spacing.segmentedSectionGap),
            ) {
            SegmentedCardGroup(title = s.navChromeSection) {
                SuperSelectionRow(
                    title = s.navMinimal,
                    summary = s.navMinimalSummary,
                    selected = navBarStyle == 0,
                    onClick = { onNavBarStyleChange(0) },
                    position = SegmentedItemPosition.First,
                )
                SuperSelectionRow(
                    title = s.navFloatingPill,
                    summary = s.navFloatingPillSummary,
                    selected = navBarStyle == 1,
                    onClick = { onNavBarStyleChange(1) },
                    position = SegmentedItemPosition.Middle,
                )
                SuperSelectionRow(
                    title = s.navDocked,
                    summary = s.navDockedSummary,
                    selected = navBarStyle == 2,
                    onClick = { onNavBarStyleChange(2) },
                    position = SegmentedItemPosition.Middle,
                )
                SuperSwitch(
                    title = s.showNavLabelsTitle,
                    summary = s.showNavLabelsSummary,
                    checked = showNavLabels,
                    onCheckedChange = onShowNavLabelsChange,
                    position = SegmentedItemPosition.Last,
                )
            }

            SegmentedCardGroup(title = s.aospEffectsSection) {
                SuperSwitch(
                    title = s.aospEffectsEnableTitle,
                    checked = aospEffectsEnabled,
                    onCheckedChange = onAospEffectsEnabledChange,
                    position = if (aospEffectsEnabled) SegmentedItemPosition.First else SegmentedItemPosition.Single,
                )
                AnimatedVisibility(
                    visible = aospEffectsEnabled,
                    enter = expandVertically(
                        animationSpec = tween(240, easing = OpuixMotion.EaseEmphasizedDecelerate),
                        expandFrom = Alignment.Top,
                    ) + fadeIn(tween(180)),
                    exit = shrinkVertically(
                        animationSpec = tween(200, easing = OpuixMotion.EaseEmphasizedDecelerate),
                        shrinkTowards = Alignment.Top,
                    ) + fadeOut(tween(130)),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(OpuixTheme.spacing.segmentedRowGap)) {
                        SuperDropdown(
                            title = s.aospEffectsStyleTitle,
                            options = aospStyleOptions,
                            selectedIndex = aospTransitionStyle.ordinal,
                            onSelectedIndexChange = { idx ->
                                onAospTransitionStyleChange(
                                    OpuixAospTransitionStyle.entries.getOrElse(idx) {
                                        OpuixAospTransitionStyle.InwardShrink
                                    },
                                )
                            },
                            position = SegmentedItemPosition.Middle,
                            showValueRight = true,
                        )
                        SuperSwitch(
                            title = s.aospCornerClipTitle,
                            checked = aospCornerClip,
                            onCheckedChange = onAospCornerClipChange,
                            position = SegmentedItemPosition.Middle,
                        )
                        SuperSwitch(
                            title = s.aospBackdropDimTitle,
                            checked = aospBackdropDim,
                            onCheckedChange = onAospBackdropDimChange,
                            position = SegmentedItemPosition.Last,
                        )
                    }
                }
            }

            SegmentedCardGroup {
                SuperArrow(
                    title = s.chipMotionLab,
                    leadingIcon = OpuixIcons.Sparkles,
                    onClick = onOpenMotionLab,
                    position = SegmentedItemPosition.Single,
                )
            }
            }
        }
    }
}

@Composable
internal fun SettingsOverlaysPage(
    onBack: () -> Unit,
    onOpenDialog: () -> Unit,
    onOpenSheet: () -> Unit,
    onShowToast: (String) -> Unit,
    snackbarState: SnackbarHostState,
    isEmbeddedPane: Boolean = false,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    Scaffold(
        backgroundColor = colors.bg,
        contentHorizontalPadding = OpuixTheme.spacing.settingsHorizontal,
        topBar = {
            if (isEmbeddedPane) {
                EmbeddedSettingsTopBar(title = s.settingsOverlaysTitle)
            } else {
                ChromeTopBar(
                    title = s.settingsOverlaysTitle,
                    largeTitle = false,
                    navigationIcon = OpuixIcons.ArrowBack,
                    navigationDescription = s.cdGoBack,
                    onNavigationClick = onBack,
                )
            }
        },
        snackbarHost = { SnackbarHost(state = snackbarState) },
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(contentPadding)
                .then(if (isEmbeddedPane) Modifier else Modifier.navigationBarsPadding())
                .padding(bottom = if (isEmbeddedPane) 24.dp else 40.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(OpuixTheme.spacing.segmentedSectionGap),
            ) {
            SegmentedCardGroup(title = s.sectionOverlays) {
                SuperArrow(
                    title = s.confirmDialogTitle,
                    leadingIcon = OpuixIcons.Chat,
                    onClick = onOpenDialog,
                    position = SegmentedItemPosition.First,
                )
                SuperArrow(
                    title = s.bottomSheetTitle,
                    leadingIcon = OpuixIcons.Scroll,
                    onClick = onOpenSheet,
                    position = SegmentedItemPosition.Middle,
                )
                SuperArrow(
                    title = s.inverseSnackbarTitle,
                    leadingIcon = OpuixIcons.Bell,
                    onClick = { onShowToast(s.savedPrefsToast) },
                    position = SegmentedItemPosition.Last,
                )
            }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SettingsAboutPage(
    onBack: () -> Unit,
    onOpenLicenses: () -> Unit,
    onShowToast: (String) -> Unit,
    snackbarState: SnackbarHostState,
    isEmbeddedPane: Boolean = false,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    Scaffold(
        backgroundColor = colors.bg,
        contentHorizontalPadding = OpuixTheme.spacing.settingsHorizontal,
        topBar = {
            if (isEmbeddedPane) {
                EmbeddedSettingsTopBar(title = s.aboutLicensesTitle)
            } else {
                ChromeTopBar(
                    title = s.aboutLicensesTitle,
                    largeTitle = false,
                    navigationIcon = OpuixIcons.ArrowBack,
                    navigationDescription = s.cdGoBack,
                    onNavigationClick = onBack,
                )
            }
        },
        snackbarHost = { SnackbarHost(state = snackbarState) },
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(contentPadding)
                .then(if (isEmbeddedPane) Modifier else Modifier.navigationBarsPadding())
                .padding(bottom = if (isEmbeddedPane) 24.dp else 40.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(OpuixTheme.spacing.segmentedSectionGap),
            ) {
            val aboutCardShape = OpuixTheme.shapes.segmentedSingle
            var aboutSantaHatVisible by remember { mutableStateOf(true) }
            val aboutSnowState = rememberSnowfallState()
            val aboutTilt by rememberDeviceTiltVector(enabled = true)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(aboutCardShape)
                    .background(colors.surface, aboutCardShape)
                    .observeSnowfallTouch(aboutSnowState),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .graphicsLayer { clip = false }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Button,
                                onClick = { aboutSantaHatVisible = !aboutSantaHatVisible },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clip(OpuixTheme.shapes.sm)
                                .background(if (colors.isDark) Color(0xFF262625) else Color(0xFFF3F3F0))
                                .border(1.dp, colors.borderSubtle, OpuixTheme.shapes.sm),
                        )
                        OpuixBrandMark(
                            size = 36.dp,
                            contentDescription = s.cdOpuixMark,
                            showSantaHat = aboutSantaHatVisible,
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(s.settingsProfileTitle, style = OpuixTheme.typography.headline, color = colors.textPrimary)
                        Text(
                            s.settingsProfileSubtitle,
                            style = OpuixTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                }
                OpuixSnowfallOverlay(
                    visible = true,
                    state = aboutSnowState,
                    tilt = aboutTilt,
                    modifier = Modifier
                        .matchParentSize()
                        .clip(aboutCardShape),
                )
            }

            SegmentedCardGroup(title = s.creditsSection) {
                SuperArrow(
                    title = s.aboutFontsTitle,
                    summary = s.aboutFontsSummary,
                    leadingIcon = OpuixIcons.File,
                    onClick = { onShowToast(s.aboutFontsSummary) },
                    position = SegmentedItemPosition.First,
                )
                SuperArrow(
                    title = s.aboutIconsTitle,
                    summary = s.aboutIconsSummary,
                    leadingIcon = OpuixIcons.Shapes,
                    onClick = { onShowToast(s.aboutIconsToast) },
                    position = SegmentedItemPosition.Middle,
                )
                SuperArrow(
                    title = s.aboutTokensTitle,
                    summary = s.aboutTokensSummary,
                    leadingIcon = OpuixIcons.InfoCircle,
                    onClick = { onShowToast(s.aboutTokensToast) },
                    position = SegmentedItemPosition.Middle,
                )
                SuperArrow(
                    title = s.settingsInfoLicenses,
                    leadingIcon = OpuixIcons.File,
                    onClick = onOpenLicenses,
                    position = SegmentedItemPosition.Last,
                )
            }
            }
        }
    }
}

@Composable
internal fun SettingsLicensesPage(
    onBack: () -> Unit,
    snackbarState: SnackbarHostState,
    isEmbeddedPane: Boolean = false,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    var selectedLicense by remember { mutableStateOf<OpenSourceLicenseItem?>(null) }
    var displayedLicense by remember { mutableStateOf<OpenSourceLicenseItem?>(null) }
    if (selectedLicense != null) {
        displayedLicense = selectedLicense
    }
    val listCardShape = remember { RoundedCornerShape(16.dp) }

    Scaffold(
        backgroundColor = colors.bg,
        contentHorizontalPadding = 12.dp,
        clipContentTopCorners = true,
        topCornerRadius = 16.dp,
        topBar = {
            if (isEmbeddedPane) {
                EmbeddedSettingsTopBar(title = s.licensesPageTitle)
            } else {
                ChromeTopBar(
                    title = s.licensesPageTitle,
                    largeTitle = false,
                    navigationIcon = OpuixIcons.ArrowBack,
                    navigationDescription = s.cdGoBack,
                    onNavigationClick = onBack,
                )
            }
        },
        snackbarHost = { SnackbarHost(state = snackbarState) },
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(contentPadding)
                .then(if (isEmbeddedPane) Modifier else Modifier.navigationBarsPadding())
                .padding(bottom = if (isEmbeddedPane) 24.dp else 32.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
            ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(listCardShape)
                    .background(colors.surface, listCardShape),
            ) {
                BundledOpenSourceLicenses.forEachIndexed { idx, item ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = { selectedLicense = item })
                            .padding(horizontal = 16.dp, vertical = 15.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = item.name,
                            style = OpuixTheme.typography.bodyLarge.copy(
                                fontSize = 17.sp,
                                fontWeight = OpuixFontWeights.Regular,
                            ),
                            color = colors.textPrimary,
                        )
                        Text(
                            text = item.author,
                            style = OpuixTheme.typography.bodyMedium.copy(
                                fontSize = 14.sp,
                                fontWeight = OpuixFontWeights.Regular,
                            ),
                            color = colors.textSecondary,
                        )
                        Text(
                            text = item.licenseName,
                            style = OpuixTheme.typography.bodyMedium.copy(
                                fontSize = 14.sp,
                                fontWeight = OpuixFontWeights.Regular,
                            ),
                            color = colors.textSecondary,
                        )
                        if (item.extraLicenseName != null) {
                            Text(
                                text = item.extraLicenseName,
                                style = OpuixTheme.typography.bodyMedium.copy(
                                    fontSize = 14.sp,
                                    fontWeight = OpuixFontWeights.Regular,
                                ),
                                color = colors.textSecondary,
                            )
                        }
                        if (item.hasNotice) {
                            Text(
                                text = if (s.isZh) "开源声明" else "Open-source notices",
                                style = OpuixTheme.typography.bodyMedium.copy(
                                    fontSize = 14.sp,
                                    fontWeight = OpuixFontWeights.Regular,
                                ),
                                color = colors.textSecondary,
                            )
                        }
                    }
                    if (idx != BundledOpenSourceLicenses.lastIndex) {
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
    }

    SuperBottomSheet(
        visible = selectedLicense != null,
        onDismissRequest = { selectedLicense = null },
        title = displayedLicense?.name ?: "",
        description = displayedLicense?.licenseName,
        primaryActionText = s.closeBtn,
        onPrimaryAction = { selectedLicense = null },
        onExitComplete = {
            if (selectedLicense == null) {
                displayedLicense = null
            }
        },
    ) {
        displayedLicense?.let { activeLicense ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .clip(OpuixTheme.shapes.sm)
                    .background(colors.surfaceAlt)
                    .border(1.dp, colors.borderSubtle, OpuixTheme.shapes.sm)
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
            ) {
                Text(
                    text = activeLicense.fullText,
                    style = OpuixTheme.typography.code.copy(fontSize = 11.5.sp, lineHeight = 17.sp),
                    color = colors.textSecondary,
                )
            }
        }
    }
}
