package com.nl8526.opuix.gallery

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.nl8526.opuix.components.AnimatedCheckmark
import com.nl8526.opuix.components.ChromeTopBar
import com.nl8526.opuix.components.CircularIconButton
import com.nl8526.opuix.components.ComposerBar
import com.nl8526.opuix.components.ConnectedIconButtonAction
import com.nl8526.opuix.components.ConnectedIconButtonGroup
import com.nl8526.opuix.components.DepthNavigationDrawer
import com.nl8526.opuix.components.DropdownMenu
import com.nl8526.opuix.components.DropdownOption
import com.nl8526.opuix.components.ExtendedFab
import com.nl8526.opuix.components.Icon
import com.nl8526.opuix.components.NavTabQuickAction
import com.nl8526.opuix.components.NavigationBar
import com.nl8526.opuix.components.NavigationBarItem
import com.nl8526.opuix.components.NavigationBarScrubState
import com.nl8526.opuix.components.NavigationBarStyle
import com.nl8526.opuix.components.RaisedSheetScaffold
import com.nl8526.opuix.components.SnackbarHost
import com.nl8526.opuix.components.SnackbarPosition
import com.nl8526.opuix.components.StatusTone
import com.nl8526.opuix.components.SuperBottomSheet
import com.nl8526.opuix.components.SuperDialog
import com.nl8526.opuix.components.SuperInputDialog
import com.nl8526.opuix.components.Tag
import com.nl8526.opuix.components.Text
import com.nl8526.opuix.components.TextField
import com.nl8526.opuix.components.TopSnackbarHost
import com.nl8526.opuix.components.OpuixAospNavHost
import com.nl8526.opuix.components.OpuixAospTransitionStyle
import com.nl8526.opuix.components.OpuixBrandMark
import com.nl8526.opuix.components.OpuixCircularRevealHost
import com.nl8526.opuix.components.OpuixLargeMediaCard
import com.nl8526.opuix.components.OpuixNavigationRail
import com.nl8526.opuix.components.OpuixPullToRefreshBox
import com.nl8526.opuix.components.OpuixSearchCapsuleField
import com.nl8526.opuix.components.OpuixSnowfallOverlay
import com.nl8526.opuix.components.VoiceAmbientGlowOverlay
import com.nl8526.opuix.components.VoiceDockControls
import com.nl8526.opuix.components.observeSnowfallTouch
import com.nl8526.opuix.components.rememberCollapsingHeaderState
import com.nl8526.opuix.components.rememberSnackbarController
import com.nl8526.opuix.components.rememberSnowfallState
import com.nl8526.opuix.components.opuixScrollEdgeFade
import com.nl8526.opuix.icons.OpuixIcons
import com.nl8526.opuix.platform.OpuixBackHandler
import com.nl8526.opuix.platform.isPlatformWallpaperColorSupported
import com.nl8526.opuix.platform.rememberDeviceTiltVector
import com.nl8526.opuix.platform.rememberMicrophoneMonitorState
import com.nl8526.opuix.platform.rememberPlatformWallpaperSeedColor
import com.nl8526.opuix.theme.OpuixColorSpec
import com.nl8526.opuix.theme.OpuixFontWeights
import com.nl8526.opuix.theme.OpuixMotion
import com.nl8526.opuix.theme.OpuixPaletteStyle
import com.nl8526.opuix.theme.OpuixPresetKeyColors
import com.nl8526.opuix.theme.OpuixTheme
import com.nl8526.opuix.theme.opuixDarkColors
import com.nl8526.opuix.theme.opuixLightColors
import com.nl8526.opuix.theme.opuixMonetColors
import androidx.compose.ui.unit.Density
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class ModelSheetView {
    Model,
    Effort,
    MoreModels,
}

private enum class HomeOverlayMode {
    None,
    Composer,
    VoiceDock,
    ProjectsFab,
}

@Composable
fun OpuixGalleryApp(
    onThemeChanged: ((Boolean) -> Unit)? = null,
) {
    val systemDark = isSystemInDarkTheme()
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val clipboardManager = LocalClipboardManager.current
    val micMonitor = rememberMicrophoneMonitorState()
    val (snackbarState, showToast) = rememberSnackbarController()

    // Language & Theme state (defaults to follow system language, switchable in Settings)
    var language by remember { mutableStateOf(GalleryLanguage.System) }
    val strings = remember(language) { resolveGalleryStrings(language) }

    var colorMode by remember { mutableIntStateOf(0) } // 0=Light, 1=Dark, 2=System
    var revealOrigin by remember { mutableStateOf<Offset?>(null) }
    var lastTopBarOrigin by remember { mutableStateOf<Offset?>(null) }
    val darkTheme = when (colorMode) {
        0 -> false
        1 -> true
        else -> systemDark
    }
    LaunchedEffect(Unit) {
        onThemeChanged?.invoke(darkTheme)
    }

    fun applyColorMode(newMode: Int, origin: Offset? = null) {
        if (newMode == colorMode) return
        revealOrigin = origin
        colorMode = newMode
    }

    // Core shell state & true multi-level back stack
    var highContrast by remember { mutableStateOf(false) }
    val wallpaperColorSupported = remember { isPlatformWallpaperColorSupported() }
    val wallpaperSeedColor = rememberPlatformWallpaperSeedColor()
    var monetEnabled by remember { mutableStateOf(false) }
    var monetKeyIndex by remember { mutableIntStateOf(0) }
    var monetPaletteStyle by remember { mutableStateOf(OpuixPaletteStyle.TonalSpot) }
    var monetColorSpec by remember { mutableStateOf(OpuixColorSpec.Spec2021) }
    var globalUiScale by remember { mutableFloatStateOf(1.0f) }
    var aospEffectsEnabled by remember { mutableStateOf(true) }
    var aospTransitionStyle by remember { mutableStateOf(OpuixAospTransitionStyle.InwardShrink) }
    var aospCornerClip by remember { mutableStateOf(true) }
    var aospBackdropDim by remember { mutableStateOf(true) }
    val resolvedMonetSeed = remember(wallpaperColorSupported, wallpaperSeedColor, monetKeyIndex) {
        if (wallpaperColorSupported && monetKeyIndex == 0) {
            wallpaperSeedColor ?: OpuixPresetKeyColors.first().second
        } else {
            val presetIdx = if (wallpaperColorSupported) monetKeyIndex - 1 else monetKeyIndex
            OpuixPresetKeyColors.getOrElse(presetIdx) { OpuixPresetKeyColors.first() }.second
        }
    }
    var snowEnabled by remember { mutableStateOf(true) }
    var drawerOpen by remember { mutableStateOf(false) }
    val drawerRecents = remember { mutableStateListOf<DrawerRecentItem>().apply { addAll(DrawerSampleRecents) } }
    var activeRecentId by remember { mutableStateOf<String?>(null) }
    var selectedDrawerIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var drawerSelectionMoreOpen by remember { mutableStateOf(false) }
    var drawerRecentFilter by remember { mutableStateOf(DrawerRecentFilter.All) }
    var drawerFilterMenuOpen by remember { mutableStateOf(false) }
    var middleFilterMenuOpen by remember { mutableStateOf(false) }
    var currentTab by remember { mutableIntStateOf(0) }
    val backStack = remember { mutableStateListOf<GalleryRoute>(GalleryRoute.Home) }
    var homeGreetingIdx by remember(strings) { mutableIntStateOf(pickNextRandomGreeting(strings, -1)) }

    // Expanded 3-region split state (w >= 840.dp)
    var listPaneExpanded by remember { mutableStateOf(true) }
    var listPaneWidthDp by remember { mutableStateOf(360.dp) }
    var selectedExpandedCategory by remember { mutableStateOf(ShowcaseCategory.entries.first()) }

    // Hoisted tab scroll states (preserved across breakpoint switches & shared with Rail quick actions)
    val projectsScrollState = rememberScrollState()
    val codeScrollState = rememberScrollState()
    val artifactsListState = rememberLazyListState()

    // Bottom navigation scrub / hold-preview state
    var navScrubState by remember { mutableStateOf<NavigationBarScrubState?>(null) }
    var scrubDraggedInGesture by remember { mutableStateOf(false) }
    var lastTabSwitchWasScrub by remember { mutableStateOf(false) }

    fun isSettingsRoute(r: GalleryRoute): Boolean =
        r == GalleryRoute.Settings ||
            r == GalleryRoute.SettingsAppearance ||
            r == GalleryRoute.SettingsCapabilities ||
            r == GalleryRoute.SettingsNavigation ||
            r == GalleryRoute.SettingsOverlays ||
            r == GalleryRoute.SettingsAbout ||
            r == GalleryRoute.SettingsLicenses

    fun pushRoute(route: GalleryRoute) {
        if (backStack.lastOrNull() == route) return
        backStack.add(route)
    }

    fun popRoute(): Boolean {
        if (backStack.size <= 1) return false
        backStack.removeAt(backStack.lastIndex)
        return true
    }

    fun popAllSettings() {
        while (backStack.size > 1 && isSettingsRoute(backStack.last())) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    fun selectSettingsSubRouteInModal(target: GalleryRoute) {
        if (backStack.isNotEmpty() && isSettingsRoute(backStack.last())) {
            backStack[backStack.lastIndex] = target
        } else {
            pushRoute(target)
        }
    }

    fun popToHome(targetTab: Int = currentTab) {
        if (backStack.size > 1) {
            while (backStack.size > 1) {
                backStack.removeAt(backStack.lastIndex)
            }
        }
        navScrubState = null
        scrubDraggedInGesture = false
        currentTab = targetTab
    }

    // Settings & preferences state
    var responseFont by remember { mutableIntStateOf(1) } // 0=Sans, 1=Serif
    var navBarStyle by remember { mutableIntStateOf(0) } // 0=Minimal, 1=FloatingPill, 2=Docked
    var showNavLabels by remember { mutableStateOf(false) }
    var toolAccess by remember { mutableIntStateOf(0) }
    var capVisualizations by remember { mutableStateOf(true) }
    var capCodeExec by remember { mutableStateOf(true) }
    var capNetwork by remember { mutableStateOf(false) }

    // Interactive chat, Model 3-view modal sheet, Effort, In-Place Voice/Dictation & Ghost Flight state
    var promptText by remember { mutableStateOf("") }
    var composerExpandedPinned by remember { mutableStateOf(false) }
    var incognito by remember { mutableStateOf(false) }
    var ghostTopSlotCenter by remember { mutableStateOf(Offset.Zero) }
    var heroEmblemCenter by remember { mutableStateOf(Offset.Zero) }
    var homeRootOrigin by remember { mutableStateOf(Offset.Zero) }
    val ghostFlight = remember { Animatable(0f) }
    var ghostFlightJob by remember { mutableStateOf<Job?>(null) }
    var selectedModelId by remember { mutableStateOf(DefaultModelId) } // Default: Opns 5.6
    var selectedEffort by remember { mutableStateOf(OpuixEffort.Max) } // Default: Max (极高)
    var displayedModelId by remember { mutableStateOf(DefaultModelId) }
    var displayedEffort by remember { mutableStateOf(OpuixEffort.Max) }
    var modelSheetOpen by remember { mutableStateOf(false) }
    var modelSheetView by remember { mutableStateOf(ModelSheetView.Model) }
    var isDictating by remember { mutableStateOf(false) }
    var isTranscribing by remember { mutableStateOf(false) }
    var transcribingJob by remember { mutableStateOf<Job?>(null) }
    var voiceModeActive by remember { mutableStateOf(false) }
    var voiceMuted by remember { mutableStateOf(false) }
    var voiceSpeakerMuted by remember { mutableStateOf(false) }
    var voiceAttachMenuOpen by remember { mutableStateOf(false) }
    var voiceSeconds by remember { mutableIntStateOf(0) }
    var voiceInterimCaption by remember { mutableStateOf<String?>(null) }
    var voiceAssistantSpeaking by remember { mutableStateOf(false) }
    var isGenerating by remember { mutableStateOf(false) }
    var streamingJob by remember { mutableStateOf<Job?>(null) }
    var nextMessageId by remember { mutableIntStateOf(1) }
    val chatMessages = remember { mutableStateListOf<ChatMessage>() }
    var selectedThinkingMessage by remember { mutableStateOf<ChatMessage?>(null) }

    // Full-screen Recents & Active Chat menu / dialog state
    var recentsPageOpen by remember { mutableStateOf(false) }
    var recentsAutoFocusSearch by remember { mutableStateOf(false) }
    var recentsQuery by remember { mutableStateOf("") }
    var compactNavBarHeightPx by remember { mutableIntStateOf(0) }

    var customChatTitle by remember { mutableStateOf<String?>(null) }
    var activeChatPinned by remember { mutableStateOf(false) }
    var renameDialogOpen by remember { mutableStateOf(false) }
    var renameDraft by remember { mutableStateOf("") }
    var deleteChatDialogOpen by remember { mutableStateOf(false) }
    var shareSheetOpen by remember { mutableStateOf(false) }
    var outlineSheetOpen by remember { mutableStateOf(false) }
    var findInChatActive by remember { mutableStateOf(false) }
    var findInChatQuery by remember { mutableStateOf("") }
    var findInChatMatchIndex by remember { mutableIntStateOf(0) }
    var selectTextSheetContent by remember { mutableStateOf<String?>(null) }
    var editingMessageId by remember { mutableStateOf<Int?>(null) }
    var composerTextOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var lastSentBubbleLaunch by remember { mutableStateOf<Pair<Int, Offset>?>(null) }

    val density = LocalDensity.current
    val imeVisible = WindowInsets.ime.getBottom(density) > WindowInsets.navigationBars.getBottom(density)
    val currentImeVisible by rememberUpdatedState(imeVisible)
    val usesSoftwareIme = remember { hasSoftwareIme() }

    LaunchedEffect(isDictating) {
        if (isDictating) {
            delay(1300L)
            if (isDictating && promptText.isBlank()) {
                val sample = strings.sampleDictatedPrompt
                for (i in 1..sample.length) {
                    if (!isDictating) break
                    promptText = sample.substring(0, i)
                    delay(26L)
                }
            }
        }
    }

    LaunchedEffect(voiceModeActive) {
        if (voiceModeActive) {
            voiceSeconds = 0
            voiceInterimCaption = null
            voiceAssistantSpeaking = false
            var injectedTurnForSession = false
            while (true) {
                delay(1000L)
                voiceSeconds++
                if (!voiceMuted) {
                    when (voiceSeconds) {
                        2 -> {
                            voiceInterimCaption = strings.voiceInterimUserCaption
                        }
                        4 -> {
                            if (!injectedTurnForSession) {
                                injectedTurnForSession = true
                                chatMessages.add(
                                    ChatMessage(
                                        id = nextMessageId++,
                                        isUser = true,
                                        text = strings.voiceInterimUserCaption,
                                        meta = strings.youLabel,
                                        isVoiceTurn = true,
                                    ),
                                )
                            }
                            voiceAssistantSpeaking = true
                            voiceInterimCaption = strings.voiceSpeakingCaption
                        }
                        5 -> {
                            if (chatMessages.lastOrNull()?.isUser == true) {
                                val modelNow = findModelById(selectedModelId)
                                chatMessages.add(
                                    ChatMessage(
                                        id = nextMessageId++,
                                        isUser = false,
                                        text = generateLocalizedAssistantReply(
                                            prompt = strings.voiceInterimUserCaption,
                                            incognito = incognito,
                                            effort = selectedEffort,
                                            modelName = modelNow.name,
                                            strings = strings,
                                        ),
                                        meta = modelNow.name,
                                        isVoiceTurn = true,
                                    ),
                                )
                            }
                        }
                        8 -> {
                            voiceAssistantSpeaking = false
                            voiceInterimCaption = null
                        }
                    }
                }
            }
        } else {
            voiceInterimCaption = null
            voiceAssistantSpeaking = false
        }
    }

    // Search states (main Search + bottom-anchored Drawer Search)
    var searchActive by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var drawerSearchActive by remember { mutableStateOf(false) }
    var drawerSearchQuery by remember { mutableStateOf("") }
    var composerFocused by remember { mutableStateOf(false) }
    var modelCollapseJob by remember { mutableStateOf<Job?>(null) }
    val recentSearches = remember { mutableStateListOf("动效实验室", "Switch", "无痕", "surfaceSheet") }

    LaunchedEffect(searchActive) {
        if (!searchActive && searchQuery.isNotEmpty()) {
            delay(170L)
            searchQuery = ""
        }
    }

    // Projects filter, sort, create & long-press multi-select state
    val projects = remember { mutableStateListOf<ProjectItem>().apply { addAll(DefaultProjects) } }
    var selectedProjectIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var projectFilter by remember { mutableStateOf(ProjectFilter.All) }
    var projectSort by remember { mutableStateOf(ProjectSort.Recent) }
    var createProjectSheetOpen by remember { mutableStateOf(false) }
    var newProjectName by remember { mutableStateOf("") }
    var newProjectSummary by remember { mutableStateOf("") }

    // Artifacts, media cards & icon detail state
    val artifacts = remember { DefaultArtifacts }
    var artifactLayoutMode by remember { mutableIntStateOf(0) } // 0 = Large cards, 1 = Small grid
    var artifactCategoryFilter by remember { mutableIntStateOf(0) } // 0 = All, 1 = Visuals, 2 = Work & Data
    var selectedIconDetail by remember { mutableStateOf<Pair<String, ImageVector>?>(null) }
    var selectedMediaDetail by remember { mutableStateOf<GalleryMediaSlideItem?>(null) }

    // Top-bar menus & overlays
    var attachMenuOpen by remember { mutableStateOf(false) }
    var filterMenuOpen by remember { mutableStateOf(false) }
    var moreMenuOpen by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }
    var showSheet by remember { mutableStateOf(false) }

    val activeModel = remember(selectedModelId) { findModelById(selectedModelId) }
    val displayedModel = remember(displayedModelId) { findModelById(displayedModelId) }
    val displayedEffortLabel = remember(displayedEffort, strings.isZh) {
        if (strings.isZh) displayedEffort.labelZh else displayedEffort.labelEn
    }

    val navItems = remember(strings) {
        listOf(
            NavigationBarItem(strings.tabChat, OpuixIcons.Chats, OpuixIcons.ChatsFilled),
            NavigationBarItem(strings.tabProjects, OpuixIcons.Projects, OpuixIcons.ProjectsFilled),
            NavigationBarItem(strings.tabCode, OpuixIcons.Code, OpuixIcons.CodeFilled),
            NavigationBarItem(strings.tabArtifacts, OpuixIcons.Artifacts, OpuixIcons.ArtifactsFilled),
        )
    }

    val attachOptions = remember(strings) {
        listOf(
            DropdownOption(strings.attachExplore, icon = OpuixIcons.Layers),
            DropdownOption(strings.attachMotionLab, icon = OpuixIcons.Sparkles),
            DropdownOption(strings.attachNewProject, icon = OpuixIcons.Folder),
            DropdownOption(strings.attachCamera, icon = OpuixIcons.Camera, dividerBefore = true),
            DropdownOption(strings.attachFiles, icon = OpuixIcons.Paperclip),
            DropdownOption(strings.attachOpenDialog, icon = OpuixIcons.Chat, dividerBefore = true),
            DropdownOption(strings.attachBottomSheet, icon = OpuixIcons.Scroll),
        )
    }

    val filterOptions = remember(projectFilter, projectSort, strings) {
        listOf(
            DropdownOption(
                label = strings.drawerFilterAll,
                icon = OpuixIcons.Layers,
                sectionHeaderBefore = strings.filterChipPrefix,
                selected = projectFilter == ProjectFilter.All,
            ),
            DropdownOption(
                label = strings.drawerFilterPinned,
                icon = OpuixIcons.Pin,
                selected = projectFilter == ProjectFilter.Pinned,
            ),
            DropdownOption(
                label = strings.drawerFilterWorking,
                icon = OpuixIcons.Play,
                selected = projectFilter == ProjectFilter.Active,
            ),
            DropdownOption(
                label = strings.sortRecentShort,
                icon = OpuixIcons.History,
                dividerBefore = true,
                sectionHeaderBefore = strings.menuSectionSortBy,
                selected = projectSort == ProjectSort.Recent,
            ),
            DropdownOption(
                label = strings.sortNameShort,
                icon = OpuixIcons.Sort,
                selected = projectSort == ProjectSort.Name,
            ),
        )
    }

    val moreOptions = remember(darkTheme, highContrast, navBarStyle, strings) {
        val nextNavLabel = when ((navBarStyle + 1) % 3) {
            1 -> strings.navFloatingPill
            2 -> strings.navDocked
            else -> strings.navMinimal
        }
        listOf(
            DropdownOption(
                if (darkTheme) strings.moreSwitchLight else strings.moreSwitchDark,
                icon = if (darkTheme) OpuixIcons.Sun else OpuixIcons.Moon,
            ),
            DropdownOption(
                if (highContrast) strings.moreHighContrastOn else strings.moreHighContrastOff,
                icon = OpuixIcons.Palette,
            ),
            DropdownOption("${strings.moreNavBarPrefix} $nextNavLabel", icon = OpuixIcons.Sliders),
            DropdownOption(strings.moreMotionLab, icon = OpuixIcons.Sparkles, dividerBefore = true),
            DropdownOption(strings.moreSettings, icon = OpuixIcons.SettingsGear),
        )
    }

    val artifactsMoreOptions = remember(
        artifactLayoutMode,
        artifactCategoryFilter,
        darkTheme,
        strings,
    ) {
        listOf(
            DropdownOption(
                label = strings.artifactsLayoutLarge,
                icon = OpuixIcons.Layers,
                sectionHeaderBefore = strings.menuSectionLayout,
                selected = artifactLayoutMode == 0,
            ),
            DropdownOption(
                label = strings.artifactsLayoutSmallGrid,
                icon = OpuixIcons.Shapes,
                selected = artifactLayoutMode == 1,
            ),
            DropdownOption(
                label = strings.artifactsFilterAll,
                icon = OpuixIcons.FilterLines,
                dividerBefore = true,
                sectionHeaderBefore = strings.menuSectionCategory,
                selected = artifactCategoryFilter == 0,
            ),
            DropdownOption(
                label = strings.artifactsFilterVisuals,
                icon = OpuixIcons.Palette,
                selected = artifactCategoryFilter == 1,
            ),
            DropdownOption(
                label = strings.artifactsFilterProductivityData,
                icon = OpuixIcons.UsageGauge,
                selected = artifactCategoryFilter == 2,
            ),
            DropdownOption(
                label = strings.artifactsMenuOpenGallery,
                icon = OpuixIcons.Sparkles,
                dividerBefore = true,
            ),
            DropdownOption(
                label = if (darkTheme) strings.moreSwitchLight else strings.moreSwitchDark,
                icon = if (darkTheme) OpuixIcons.Sun else OpuixIcons.Moon,
                dividerBefore = true,
            ),
            DropdownOption(
                label = strings.moreSettings,
                icon = OpuixIcons.SettingsGear,
            ),
        )
    }

    val isProjectsSelecting = currentTab == 1 && selectedProjectIds.isNotEmpty() && backStack.size == 1

    // Overlays rendered above the drawer: handled by non-predictive OpuixBackHandler.
    // Drawer itself is EXCLUDED here so DepthNavigationDrawer's own OpuixPredictiveBackHandler
    // drives smooth live edge-swipe retreat and click-back dismissal!
    val hasOverlayAboveDrawer = modelSheetOpen ||
        attachMenuOpen ||
        voiceAttachMenuOpen ||
        filterMenuOpen ||
        moreMenuOpen ||
        drawerFilterMenuOpen ||
        middleFilterMenuOpen ||
        drawerSelectionMoreOpen ||
        selectedDrawerIds.isNotEmpty() ||
        showDialog ||
        showSheet ||
        createProjectSheetOpen ||
        renameDialogOpen ||
        deleteChatDialogOpen ||
        shareSheetOpen ||
        outlineSheetOpen ||
        findInChatActive ||
        selectTextSheetContent != null ||
        selectedIconDetail != null ||
        selectedMediaDetail != null ||
        selectedThinkingMessage != null ||
        recentsPageOpen ||
        drawerSearchActive ||
        searchActive ||
        isDictating ||
        voiceModeActive

    val openHomeSearch: () -> Unit = {
        composerFocused = false
        composerExpandedPinned = false
        modelCollapseJob?.cancel()
        searchActive = true
    }

    val closeSearch: () -> Unit = {
        searchActive = false
        focusManager.clearFocus()
        keyboardController?.hide()
    }

    fun showFeedbackThanksToast() {
        val id = snackbarState.show(
            message = strings.feedbackThanksToast,
            position = SnackbarPosition.Bottom,
            leadingIcon = OpuixIcons.Check,
            showDismissIcon = true,
            persistent = false,
        )
        coroutineScope.launch {
            delay(3000L)
            snackbarState.requestDismiss(id)
            delay(220L)
            snackbarState.dismiss(id)
        }
    }

    fun toggleIncognito() {
        val next = !incognito
        incognito = next
        ghostFlightJob?.cancel()
        ghostFlightJob = coroutineScope.launch {
            val target = if (next) 1f else 0f
            val remaining = abs(target - ghostFlight.value).coerceIn(0f, 1f)
            val dur = (265f * remaining).roundToInt().coerceAtLeast(1)
            // Constant-deceleration quadratic ease-out: v(t) = v0 * (1 - t/T) -> linear slowdown to 0
            val linearDecel = Easing { u -> 1f - (1f - u) * (1f - u) }
            ghostFlight.animateTo(
                targetValue = target,
                animationSpec = tween(
                    durationMillis = dur,
                    easing = linearDecel,
                ),
            )
        }
    }

    fun markRecentRead(id: String) {
        val idx = drawerRecents.indexOfFirst { it.id == id }
        if (idx >= 0 && drawerRecents[idx].unread) {
            drawerRecents[idx] = drawerRecents[idx].copy(unread = false)
        }
    }

    fun openVoiceMode() {
        transcribingJob?.cancel()
        isDictating = false
        isTranscribing = false
        attachMenuOpen = false
        filterMenuOpen = false
        moreMenuOpen = false
        recentsPageOpen = false
        recentsAutoFocusSearch = false
        findInChatActive = false
        voiceAttachMenuOpen = false
        voiceMuted = false
        voiceAssistantSpeaking = false
        voiceInterimCaption = null
        popToHome(targetTab = 0)
        voiceModeActive = true
        micMonitor.start()
    }

    fun closeVoiceMode() {
        val elapsed = voiceSeconds
        micMonitor.stop()
        voiceModeActive = false
        voiceAttachMenuOpen = false
        voiceMuted = false
        voiceAssistantSpeaking = false
        voiceInterimCaption = null
        if (elapsed >= 2) {
            snackbarState.show(
                message = strings.voiceEndedToast,
                position = SnackbarPosition.Top,
                subtitle = "${elapsed}s",
                leadingIcon = OpuixIcons.VoiceWaveform,
                showDismissIcon = true,
                showFeedbackThumbs = true,
                persistent = true,
                onThumbFeedback = { showFeedbackThanksToast() },
            )
        }
    }

    fun openModelSheet() {
        modelCollapseJob?.cancel()
        composerExpandedPinned = true
        focusManager.clearFocus()
        keyboardController?.hide()
        modelSheetView = ModelSheetView.Model
        modelSheetOpen = true
    }

    // Strict priority above drawer & nav host: sub-sheet -> overlays -> dictation/voice -> recents/search -> multi-select -> settings modal -> non-Home tab
    fun handleHigherBack(expandedSettingsModalOpen: Boolean) {
        when {
            modelSheetOpen && modelSheetView != ModelSheetView.Model -> modelSheetView = ModelSheetView.Model
            modelSheetOpen -> modelSheetOpen = false
            voiceAttachMenuOpen -> voiceAttachMenuOpen = false
            drawerSelectionMoreOpen -> drawerSelectionMoreOpen = false
            drawerFilterMenuOpen -> drawerFilterMenuOpen = false
            middleFilterMenuOpen -> middleFilterMenuOpen = false
            attachMenuOpen -> attachMenuOpen = false
            filterMenuOpen -> filterMenuOpen = false
            moreMenuOpen -> moreMenuOpen = false
            renameDialogOpen -> renameDialogOpen = false
            deleteChatDialogOpen -> deleteChatDialogOpen = false
            shareSheetOpen -> shareSheetOpen = false
            outlineSheetOpen -> outlineSheetOpen = false
            findInChatActive -> {
                findInChatActive = false
                findInChatQuery = ""
                findInChatMatchIndex = 0
            }
            selectTextSheetContent != null -> selectTextSheetContent = null
            showDialog -> showDialog = false
            showSheet -> showSheet = false
            createProjectSheetOpen -> createProjectSheetOpen = false
            selectedIconDetail != null -> selectedIconDetail = null
            selectedMediaDetail != null -> selectedMediaDetail = null
            selectedThinkingMessage != null -> selectedThinkingMessage = null
            isDictating -> {
                transcribingJob?.cancel()
                isDictating = false
                isTranscribing = false
                micMonitor.stop()
            }
            voiceModeActive -> closeVoiceMode()
            recentsPageOpen -> {
                recentsPageOpen = false
                recentsAutoFocusSearch = false
                recentsQuery = ""
            }
            drawerSearchActive -> drawerSearchActive = false
            searchActive -> closeSearch()
            selectedDrawerIds.isNotEmpty() -> selectedDrawerIds = emptySet()
            isProjectsSelecting -> selectedProjectIds = emptySet()
            expandedSettingsModalOpen -> popAllSettings()
            currentTab != 0 -> currentTab = 0
        }
    }

    fun stopStreaming() {
        streamingJob?.cancel()
        streamingJob = null
        val lastIdx = chatMessages.lastIndex
        if (lastIdx >= 0 && chatMessages[lastIdx].isThinkingPhase) {
            chatMessages[lastIdx] = chatMessages[lastIdx].copy(isThinkingPhase = false)
        }
        if (isGenerating) {
            isGenerating = false
        }
    }

    fun startNewChat() {
        drawerFilterMenuOpen = false
        drawerSelectionMoreOpen = false
        middleFilterMenuOpen = false
        selectedDrawerIds = emptySet()
        drawerOpen = false
        if (voiceModeActive) micMonitor.stop()
        voiceModeActive = false
        stopStreaming()
        chatMessages.clear()
        promptText = ""
        activeRecentId = null
        customChatTitle = null
        activeChatPinned = false
        findInChatActive = false
        findInChatQuery = ""
        findInChatMatchIndex = 0
        selectTextSheetContent = null
        editingMessageId = null
        lastSentBubbleLaunch = null
        recentsPageOpen = false
        recentsAutoFocusSearch = false
        homeGreetingIdx = pickNextRandomGreeting(strings, homeGreetingIdx)
        popToHome(targetTab = 0)
    }

    fun launchAssistantReplyStream(prompt: String, replyId: Int) {
        val fullReply = generateLocalizedAssistantReply(
            prompt = prompt,
            incognito = incognito,
            effort = selectedEffort,
            modelName = activeModel.name,
            strings = strings,
        )
        val (thinkingSummary, thinkingDetails) = generateLocalizedThinking(
            prompt = prompt,
            effort = selectedEffort,
            modelName = activeModel.name,
            strings = strings,
        )
        val metaText = "${activeModel.name} · ${if (responseFont == 1) strings.fontSerifLabel else strings.fontSansLabel}"
        val placeholderMsg = ChatMessage(
            id = replyId,
            isUser = false,
            text = "",
            meta = metaText,
            thinkingSummary = thinkingSummary,
            thinkingDetails = thinkingDetails,
            isThinkingPhase = true,
        )
        val existingIdx = chatMessages.indexOfFirst { it.id == replyId }
        if (existingIdx >= 0) {
            chatMessages[existingIdx] = placeholderMsg
        } else {
            chatMessages.add(placeholderMsg)
        }
        isGenerating = true
        streamingJob = coroutineScope.launch {
            delay(520L)
            val afterThinkIdx = chatMessages.indexOfLast { it.id == replyId }
            if (afterThinkIdx >= 0) {
                chatMessages[afterThinkIdx] = chatMessages[afterThinkIdx].copy(isThinkingPhase = false)
            }
            val step = if (strings.isZh) 2 else 4
            var pos = 0
            while (pos < fullReply.length) {
                pos = (pos + step).coerceAtMost(fullReply.length)
                val idx = chatMessages.indexOfLast { it.id == replyId }
                if (idx >= 0) {
                    chatMessages[idx] = chatMessages[idx].copy(text = fullReply.substring(0, pos))
                }
                delay(16L)
            }
            isGenerating = false
            streamingJob = null
        }
    }

    fun sendMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        streamingJob?.cancel()
        val editId = editingMessageId
        if (editId != null) {
            val editIdx = chatMessages.indexOfFirst { it.id == editId }
            if (editIdx >= 0) {
                while (chatMessages.size > editIdx) {
                    chatMessages.removeAt(chatMessages.lastIndex)
                }
            }
            editingMessageId = null
        }
        val userMsgId = nextMessageId++
        lastSentBubbleLaunch = userMsgId to composerTextOriginInRoot
        chatMessages.add(
            ChatMessage(
                id = userMsgId,
                isUser = true,
                text = trimmed,
                meta = strings.youLabel,
                timestampLabel = strings.defaultMessageTimestamp,
            ),
        )
        val replyId = nextMessageId++
        promptText = ""
        launchAssistantReplyStream(prompt = trimmed, replyId = replyId)
    }

    fun regenerateMessage(messageId: Int) {
        val targetIdx = chatMessages.indexOfFirst { it.id == messageId && !it.isUser }
        if (targetIdx < 0) return
        val precedingUserPrompt = (targetIdx - 1 downTo 0)
            .firstOrNull { chatMessages[it].isUser }
            ?.let { chatMessages[it].text }
            ?: chatMessages.lastOrNull { it.isUser }?.text
            ?: return
        streamingJob?.cancel()
        launchAssistantReplyStream(prompt = precedingUserPrompt, replyId = messageId)
    }

    val baseDensity = LocalDensity.current
    val scaledDensity = remember(baseDensity, globalUiScale) {
        val factor = globalUiScale.coerceIn(0.80f, 1.20f)
        Density(
            density = baseDensity.density * factor,
            fontScale = baseDensity.fontScale,
        )
    }

    CompositionLocalProvider(
        LocalDensity provides scaledDensity,
        LocalGalleryStrings provides strings,
    ) {
        OpuixCircularRevealHost(
            isDark = darkTheme,
            revealOrigin = revealOrigin,
            onStatusBarWaveCrossed = { crossedDark -> onThemeChanged?.invoke(crossedDark) },
            onRevealFinished = { revealOrigin = null },
        ) { revealedDark ->
            val resolvedThemeColors = remember(
                revealedDark,
                highContrast,
                monetEnabled,
                resolvedMonetSeed,
                monetPaletteStyle,
                monetColorSpec,
            ) {
                if (monetEnabled) {
                    opuixMonetColors(
                        seedColor = resolvedMonetSeed,
                        darkTheme = revealedDark,
                        highContrast = highContrast,
                        paletteStyle = monetPaletteStyle,
                        colorSpec = monetColorSpec,
                    )
                } else if (revealedDark) {
                    opuixDarkColors(highContrast)
                } else {
                    opuixLightColors(highContrast)
                }
            }
            OpuixTheme(
                darkTheme = revealedDark,
                highContrast = highContrast,
                colors = resolvedThemeColors,
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isMediumWidth = maxWidth >= 600.dp
                val isExpandedWidth = maxWidth >= 840.dp
                val isShortHeight = maxHeight < 440.dp
                val showSearchInRail = isMediumWidth && !isShortHeight
                val useFloatingModelPopover = isMediumWidth && !isShortHeight

                LaunchedEffect(imeVisible, isShortHeight) {
                    if (usesSoftwareIme && !isShortHeight && !imeVisible && !modelSheetOpen) {
                        composerExpandedPinned = false
                        focusManager.clearFocus()
                    }
                }

                LaunchedEffect(modelSheetOpen, useFloatingModelPopover) {
                    if (useFloatingModelPopover && !modelSheetOpen) {
                        val changed = displayedModelId != selectedModelId || displayedEffort != selectedEffort
                        displayedModelId = selectedModelId
                        displayedEffort = selectedEffort
                        modelSheetView = ModelSheetView.Model
                        if (!currentImeVisible) {
                            if (changed) {
                                delay(480L)
                                if (!modelSheetOpen && !currentImeVisible) {
                                    composerExpandedPinned = false
                                }
                            } else {
                                composerExpandedPinned = false
                            }
                        }
                    }
                }

                val toggleSnow: () -> Unit = {
                    snowEnabled = !snowEnabled
                }

                val resetDemoState: () -> Unit = {
                    language = GalleryLanguage.System
                    applyColorMode(0, null)
                    highContrast = false
                    monetEnabled = false
                    monetKeyIndex = 0
                    monetPaletteStyle = OpuixPaletteStyle.TonalSpot
                    monetColorSpec = OpuixColorSpec.Spec2021
                    globalUiScale = 1.0f
                    aospEffectsEnabled = true
                    aospTransitionStyle = OpuixAospTransitionStyle.InwardShrink
                    aospCornerClip = true
                    aospBackdropDim = true
                    snowEnabled = true
                    navBarStyle = 0
                    showNavLabels = false
                    responseFont = 1
                    toolAccess = 0
                    capVisualizations = true
                    capCodeExec = true
                    capNetwork = false
                    selectedModelId = DefaultModelId
                    selectedEffort = OpuixEffort.Max
                    displayedModelId = DefaultModelId
                    displayedEffort = OpuixEffort.Max
                    composerExpandedPinned = false
                    drawerRecents.clear()
                    drawerRecents.addAll(DrawerSampleRecents)
                    selectedDrawerIds = emptySet()
                    drawerSelectionMoreOpen = false
                    drawerRecentFilter = DrawerRecentFilter.All
                    projectFilter = ProjectFilter.All
                    projectSort = ProjectSort.Recent
                    artifactLayoutMode = 0
                    artifactCategoryFilter = 0
                    showToast(strings.demoResetToast, null, null)
                }

                val tabQuickActions: (Int) -> List<NavTabQuickAction> = { tabIdx ->
                    when (tabIdx) {
                        0 -> buildList {
                            drawerRecents
                                .filter { !it.archived }
                                .take(4)
                                .forEach { recent ->
                                    add(
                                        NavTabQuickAction(
                                            label = recent.displayTitle(strings.isZh),
                                            icon = OpuixIcons.Chat,
                                            showUnreadDot = recent.unread,
                                            onClick = {
                                                markRecentRead(recent.id)
                                                activeRecentId = recent.id
                                                val linkedCategory = recent.showcaseCategory
                                                if (linkedCategory != null) {
                                                    pushRoute(GalleryRoute.ComponentShowcase(linkedCategory))
                                                } else {
                                                    lastTabSwitchWasScrub = false
                                                    popToHome(targetTab = 0)
                                                    sendMessage(recent.displayTitle(strings.isZh))
                                                }
                                            },
                                        ),
                                    )
                                }
                            add(
                                NavTabQuickAction(
                                    label = strings.newChat,
                                    icon = OpuixIcons.ComposeEdit,
                                    dividerBefore = isNotEmpty(),
                                    onClick = {
                                        lastTabSwitchWasScrub = false
                                        startNewChat()
                                    },
                                ),
                            )
                        }
                        1 -> listOf(
                            NavTabQuickAction(
                                label = strings.catTitles[ShowcaseCategory.InputsComposer] ?: ShowcaseCategory.InputsComposer.title,
                                icon = OpuixIcons.Sliders,
                                onClick = {
                                    if (isExpandedWidth && listPaneExpanded) {
                                        selectedExpandedCategory = ShowcaseCategory.InputsComposer
                                        popToHome(targetTab = 1)
                                    } else {
                                        pushRoute(GalleryRoute.ComponentShowcase(ShowcaseCategory.InputsComposer))
                                    }
                                },
                            ),
                            NavTabQuickAction(
                                label = strings.catTitles[ShowcaseCategory.ChipsTagsProgress] ?: ShowcaseCategory.ChipsTagsProgress.title,
                                icon = OpuixIcons.Shapes,
                                onClick = {
                                    if (isExpandedWidth && listPaneExpanded) {
                                        selectedExpandedCategory = ShowcaseCategory.ChipsTagsProgress
                                        popToHome(targetTab = 1)
                                    } else {
                                        pushRoute(GalleryRoute.ComponentShowcase(ShowcaseCategory.ChipsTagsProgress))
                                    }
                                },
                            ),
                            NavTabQuickAction(
                                label = strings.catTitles[ShowcaseCategory.TypographySurfaces] ?: ShowcaseCategory.TypographySurfaces.title,
                                icon = OpuixIcons.TextAa,
                                onClick = {
                                    if (isExpandedWidth && listPaneExpanded) {
                                        selectedExpandedCategory = ShowcaseCategory.TypographySurfaces
                                        popToHome(targetTab = 1)
                                    } else {
                                        pushRoute(GalleryRoute.ComponentShowcase(ShowcaseCategory.TypographySurfaces))
                                    }
                                },
                            ),
                            NavTabQuickAction(
                                label = strings.createNewProject,
                                icon = OpuixIcons.Add,
                                dividerBefore = true,
                                onClick = { createProjectSheetOpen = true },
                            ),
                        )
                        2 -> listOf(
                            NavTabQuickAction(
                                label = strings.navActionCopySnippet,
                                icon = OpuixIcons.Copy,
                                onClick = {
                                    clipboardManager.setText(
                                        AnnotatedString("RaisedSheetScaffold(topBar = { ChromeTopBar() })"),
                                    )
                                },
                            ),
                            NavTabQuickAction(
                                label = strings.navActionMotionLab,
                                icon = OpuixIcons.Sparkles,
                                onClick = { pushRoute(GalleryRoute.ComponentShowcase(ShowcaseCategory.MotionLab)) },
                            ),
                            NavTabQuickAction(
                                label = strings.navActionLicenses,
                                icon = OpuixIcons.File,
                                dividerBefore = true,
                                onClick = { pushRoute(GalleryRoute.SettingsLicenses) },
                            ),
                        )
                        else -> listOf(
                            NavTabQuickAction(
                                label = strings.navActionGoFirstCard,
                                icon = OpuixIcons.ArrowUp,
                                onClick = {
                                    lastTabSwitchWasScrub = false
                                    popToHome(targetTab = 3)
                                    coroutineScope.launch {
                                        artifactsListState.animateScrollToItem(0)
                                    }
                                },
                            ),
                            NavTabQuickAction(
                                label = strings.navActionExploreGallery,
                                icon = OpuixIcons.Image,
                                dividerBefore = true,
                                onClick = { pushRoute(GalleryRoute.ExploreMediaGallery) },
                            ),
                        )
                    }
                }

                val searchItems = remember(
                    chatMessages.size,
                    projects.toList(),
                    revealedDark,
                    strings,
                ) {
                    buildList {
                        chatMessages.filter { it.isUser }.forEach { msg ->
                            add(
                                SearchResultItem(
                                    id = "chat-${msg.id}",
                                    scope = SearchScope.Chats,
                                    group = strings.scopeChats,
                                    title = msg.text,
                                    subtitle = strings.tabChat,
                                    icon = OpuixIcons.Chat,
                                    onClick = {
                                        searchActive = false
                                        popToHome(targetTab = 0)
                                    },
                                ),
                            )
                        }
                        add(
                            SearchResultItem(
                                id = "preset-settings",
                                scope = SearchScope.Chats,
                                group = strings.drawerQuickJump,
                                title = strings.settingsTitle,
                                subtitle = strings.appearanceTypographySummary,
                                icon = OpuixIcons.SettingsGear,
                                keywords = "Settings 设置 外观 字体 语言",
                                onClick = {
                                    searchActive = false
                                    pushRoute(GalleryRoute.Settings)
                                },
                            ),
                        )
                        projects.forEach { proj ->
                            add(
                                SearchResultItem(
                                    id = "proj-${proj.id}",
                                    scope = SearchScope.Projects,
                                    group = strings.projectsTitle,
                                    title = proj.displayName(strings.isZh),
                                    subtitle = proj.displaySummary(strings.isZh),
                                    icon = if (proj.pinned) OpuixIcons.ProjectsFilled else OpuixIcons.Projects,
                                    badge = if (proj.pinned) strings.pinTag else null,
                                    keywords = "${proj.name} ${proj.nameZh.orEmpty()} ${proj.summary}",
                                    onClick = {
                                        searchActive = false
                                        pushRoute(GalleryRoute.ProjectDetail(proj.id))
                                    },
                                ),
                            )
                        }
                        add(
                            SearchResultItem(
                                id = "preset-media-gallery",
                                scope = SearchScope.Components,
                                group = strings.exhibitionGroup,
                                title = strings.exploreMediaTitle,
                                subtitle = strings.artifactsHeroSubtitle,
                                icon = OpuixIcons.Image,
                                badge = "8",
                                keywords = "Cards Media Carousel Gallery 大卡片 小卡片 图集 轮播",
                                onClick = {
                                    searchActive = false
                                    pushRoute(GalleryRoute.ExploreMediaGallery)
                                },
                            ),
                        )
                        ShowcaseCategory.entries.forEach { cat ->
                            add(
                                SearchResultItem(
                                    id = "cat-${cat.name}",
                                    scope = SearchScope.Components,
                                    group = strings.exhibitionGroup,
                                    title = strings.catTitles[cat] ?: cat.title,
                                    subtitle = strings.catSubtitles[cat] ?: cat.subtitle,
                                    icon = cat.icon,
                                    badge = cat.badge,
                                    keywords = "${cat.title} ${cat.subtitle} ${cat.components.joinToString(" ")}",
                                    onClick = {
                                        searchActive = false
                                        pushRoute(GalleryRoute.ComponentShowcase(cat))
                                    },
                                ),
                            )
                        }
                        ShowcaseComponentId.entries.forEach { comp ->
                            add(
                                SearchResultItem(
                                    id = "comp-${comp.name}",
                                    scope = SearchScope.Components,
                                    group = if (strings.isZh) "组件独立预览" else "Component Previews",
                                    title = comp.displayTitle(strings.isZh),
                                    subtitle = comp.displaySummary(strings.isZh),
                                    icon = comp.icon,
                                    keywords = "${comp.titleEn} ${comp.titleZh} ${comp.summaryEn} ${comp.summaryZh} ${comp.name}",
                                    onClick = {
                                        searchActive = false
                                        pushRoute(GalleryRoute.ComponentPreview(comp))
                                    },
                                ),
                            )
                        }
                        OpuixIcons.AllCatalog.forEach { (name, icon) ->
                            add(
                                SearchResultItem(
                                    id = "icon-$name",
                                    scope = SearchScope.Icons,
                                    group = strings.iconCatalogPrefix,
                                    title = name,
                                    subtitle = "OpuixIcons.$name · 24dp",
                                    icon = icon,
                                    keywords = if (name.contains("ghost")) "无痕 ghost incognito" else name,
                                    onClick = {
                                        searchActive = false
                                        popToHome(targetTab = 3)
                                        selectedIconDetail = name to icon
                                    },
                                ),
                            )
                        }
                        VerifiedTokenSwatches.forEach { sw ->
                            add(
                                SearchResultItem(
                                    id = "tok-${sw.name}",
                                    scope = SearchScope.Tokens,
                                    group = strings.scopeTokens,
                                    title = sw.name,
                                    subtitle = "${sw.displayRole(strings.isZh)} (${if (revealedDark) sw.hexDark else sw.hexLight})",
                                    icon = OpuixIcons.Shapes,
                                    badge = if (revealedDark) sw.hexDark else sw.hexLight,
                                    keywords = "${sw.name} ${sw.role} ${sw.roleZh}",
                                    onClick = {
                                        searchActive = false
                                        pushRoute(GalleryRoute.ComponentShowcase(ShowcaseCategory.TypographySurfaces))
                                    },
                                ),
                            )
                        }
                    }
                }

                val currentTopRoute = backStack.lastOrNull() ?: GalleryRoute.Home
                val expandedSettingsModalOpen = isExpandedWidth && isSettingsRoute(currentTopRoute)
                val workspaceBackStack = if (isExpandedWidth) {
                    backStack.filterNot(::isSettingsRoute).ifEmpty { listOf(GalleryRoute.Home) }
                } else {
                    backStack.toList()
                }
                val shouldInterceptHigherBack = hasOverlayAboveDrawer ||
                    expandedSettingsModalOpen ||
                    (!drawerOpen && workspaceBackStack.size == 1 && (isProjectsSelecting || currentTab != 0))

                OpuixBackHandler(
                    enabled = shouldInterceptHigherBack,
                    onBack = { handleHigherBack(expandedSettingsModalOpen) },
                )

                // Wrap DepthNavigationDrawer so DrawerSearchOverlay renders strictly ABOVE the open drawer!
                Box(modifier = Modifier.fillMaxSize()) {
                    DepthNavigationDrawer(
                        isOpen = drawerOpen,
                        onDismiss = {
                            drawerFilterMenuOpen = false
                            drawerSelectionMoreOpen = false
                            selectedDrawerIds = emptySet()
                            drawerOpen = false
                        },
                        gesturesEnabled = !hasOverlayAboveDrawer &&
                            !expandedSettingsModalOpen &&
                            !isProjectsSelecting &&
                            workspaceBackStack.size == 1,
                        drawerContent = {
                            DrawerPanelContent(
                                recents = drawerRecents,
                                activeRecentId = activeRecentId,
                                selectedIds = selectedDrawerIds,
                                selectionMoreOpen = drawerSelectionMoreOpen,
                                recentFilter = drawerRecentFilter,
                                filterMenuOpen = drawerFilterMenuOpen,
                                isShortHeight = isShortHeight,
                                applySystemBarsPadding = false,
                                onToggleFilterMenu = { drawerFilterMenuOpen = !drawerFilterMenuOpen },
                                onDismissFilterMenu = { drawerFilterMenuOpen = false },
                                onSelectFilter = {
                                    drawerRecentFilter = it
                                    selectedDrawerIds = emptySet()
                                },
                                onToggleSelectRecent = { id ->
                                    drawerFilterMenuOpen = false
                                    selectedDrawerIds = if (id in selectedDrawerIds) {
                                        selectedDrawerIds - id
                                    } else {
                                        selectedDrawerIds + id
                                    }
                                },
                                onClearSelection = {
                                    drawerSelectionMoreOpen = false
                                    selectedDrawerIds = emptySet()
                                },
                                onToggleSelectionMore = { drawerSelectionMoreOpen = !drawerSelectionMoreOpen },
                                onDismissSelectionMore = { drawerSelectionMoreOpen = false },
                                onArchiveSelected = {
                                    val ids = selectedDrawerIds
                                    if (ids.isNotEmpty()) {
                                        val snapshot = drawerRecents.toList()
                                        val unarchive = drawerRecentFilter == DrawerRecentFilter.Archived
                                        drawerRecents.indices.forEach { idx ->
                                            if (drawerRecents[idx].id in ids) {
                                                drawerRecents[idx] = drawerRecents[idx].copy(archived = !unarchive)
                                            }
                                        }
                                        selectedDrawerIds = emptySet()
                                        drawerSelectionMoreOpen = false
                                        showToast(strings.drawerArchivedToast, strings.undoLabel) {
                                            drawerRecents.clear()
                                            drawerRecents.addAll(snapshot)
                                        }
                                    }
                                },
                                onDeleteSelected = {
                                    val ids = selectedDrawerIds
                                    if (ids.isNotEmpty()) {
                                        val snapshot = drawerRecents.toList()
                                        drawerRecents.removeAll { it.id in ids }
                                        selectedDrawerIds = emptySet()
                                        drawerSelectionMoreOpen = false
                                        showToast(strings.drawerDeletedToast, strings.undoLabel) {
                                            drawerRecents.clear()
                                            drawerRecents.addAll(snapshot)
                                        }
                                    }
                                },
                                onTogglePinSelected = {
                                    val ids = selectedDrawerIds
                                    if (ids.isNotEmpty()) {
                                        val selectedItems = drawerRecents.filter { it.id in ids }
                                        val allPinned = selectedItems.isNotEmpty() && selectedItems.all { it.pinned }
                                        drawerRecents.indices.forEach { idx ->
                                            if (drawerRecents[idx].id in ids) {
                                                drawerRecents[idx] = drawerRecents[idx].copy(pinned = !allPinned)
                                            }
                                        }
                                        selectedDrawerIds = emptySet()
                                        drawerSelectionMoreOpen = false
                                    }
                                },
                                onToggleUnreadSelected = {
                                    val ids = selectedDrawerIds
                                    if (ids.isNotEmpty()) {
                                        val selectedItems = drawerRecents.filter { it.id in ids }
                                        val allUnread = selectedItems.isNotEmpty() && selectedItems.all { it.unread }
                                        drawerRecents.indices.forEach { idx ->
                                            if (drawerRecents[idx].id in ids) {
                                                drawerRecents[idx] = drawerRecents[idx].copy(unread = !allUnread)
                                            }
                                        }
                                        selectedDrawerIds = emptySet()
                                        drawerSelectionMoreOpen = false
                                    }
                                },
                                onSelectAllVisible = { visibleIds ->
                                    selectedDrawerIds = visibleIds
                                    drawerSelectionMoreOpen = false
                                },
                                onOpenSearch = {
                                    drawerFilterMenuOpen = false
                                    drawerSelectionMoreOpen = false
                                    selectedDrawerIds = emptySet()
                                    drawerOpen = false
                                    popToHome(targetTab = 0)
                                    recentsQuery = ""
                                    recentsAutoFocusSearch = true
                                    recentsPageOpen = true
                                },
                                onSelectRecent = { recent ->
                                    drawerFilterMenuOpen = false
                                    drawerSelectionMoreOpen = false
                                    selectedDrawerIds = emptySet()
                                    drawerOpen = false
                                    markRecentRead(recent.id)
                                    activeRecentId = recent.id
                                    val linkedCategory = recent.showcaseCategory
                                    if (linkedCategory != null) {
                                        pushRoute(GalleryRoute.ComponentShowcase(linkedCategory))
                                    } else {
                                        popToHome(targetTab = 0)
                                        sendMessage(recent.displayTitle(strings.isZh))
                                    }
                                },
                                onSelectTab = { targetTab ->
                                    drawerFilterMenuOpen = false
                                    drawerSelectionMoreOpen = false
                                    selectedDrawerIds = emptySet()
                                    drawerOpen = false
                                    popToHome(targetTab)
                                },
                                onOpenExploreMedia = {
                                    drawerFilterMenuOpen = false
                                    drawerSelectionMoreOpen = false
                                    selectedDrawerIds = emptySet()
                                    drawerOpen = false
                                    pushRoute(GalleryRoute.ExploreMediaGallery)
                                },
                                onOpenSettings = {
                                    drawerFilterMenuOpen = false
                                    drawerSelectionMoreOpen = false
                                    selectedDrawerIds = emptySet()
                                    drawerOpen = false
                                    pushRoute(GalleryRoute.Settings)
                                },
                                onCloseDrawer = {
                                    drawerFilterMenuOpen = false
                                    drawerSelectionMoreOpen = false
                                    selectedDrawerIds = emptySet()
                                    drawerOpen = false
                                },
                                onNewChat = { startNewChat() },
                            )
                        },
                    ) {
                        val snowfallState = rememberSnowfallState()
                        val navHostBlock: @Composable () -> Unit = {
                            OpuixAospNavHost(
                                backStack = workspaceBackStack,
                                onPop = { popRoute() },
                                enabled = workspaceBackStack.size > 1 &&
                                    !hasOverlayAboveDrawer &&
                                    !expandedSettingsModalOpen &&
                                    !drawerOpen,
                                aospEffectsEnabled = aospEffectsEnabled,
                                transitionStyle = aospTransitionStyle,
                                enableCornerClip = aospCornerClip,
                                enableBackdropDim = aospBackdropDim,
                                modifier = Modifier.fillMaxSize(),
                            ) { route ->
                                when (route) {
                                    GalleryRoute.Home -> {
                                        if (isExpandedWidth && currentTab == 1 && listPaneExpanded && !searchActive) {
                                            val detailPaneShape = remember { RoundedCornerShape(24.dp) }
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .statusBarsPadding()
                                                    .navigationBarsPadding()
                                                    .padding(top = 10.dp, bottom = 10.dp, end = 13.dp)
                                                    .clip(detailPaneShape)
                                                    .background(
                                                        if (OpuixTheme.colors.isDark) {
                                                            OpuixTheme.colors.surfaceSheet
                                                        } else {
                                                            OpuixTheme.colors.surfaceAlt
                                                        },
                                                        detailPaneShape,
                                                    )
                                                    .border(
                                                        0.75.dp,
                                                        OpuixTheme.colors.sheetTopHairline,
                                                        detailPaneShape,
                                                    ),
                                            ) {
                                                ComponentShowcasePage(
                                                    category = selectedExpandedCategory,
                                                    colorMode = colorMode,
                                                    onColorModeChange = { mode, origin -> applyColorMode(mode, origin) },
                                                    isDark = revealedDark,
                                                    onOpenVoiceMode = { openVoiceMode() },
                                                    onOpenExploreMedia = { pushRoute(GalleryRoute.ExploreMediaGallery) },
                                                    onOpenCategory = { targetCat -> selectedExpandedCategory = targetCat },
                                                    onOpenComponentPreview = { comp ->
                                                        pushRoute(GalleryRoute.ComponentPreview(comp))
                                                    },
                                                    onToggleTheme = { origin ->
                                                        applyColorMode(if (darkTheme) 0 else 1, origin ?: lastTopBarOrigin)
                                                    },
                                                    onBack = {},
                                                    onShowToast = { msg, action -> showToast(msg, action) {} },
                                                    snackbarState = snackbarState,
                                                    embeddedInSplitPane = true,
                                                    onOpenAddTextContent = { pushRoute(GalleryRoute.AddTextContent()) },
                                                )
                                            }
                                        } else {
                                        val (projectsCollapse, projectsNested) = rememberCollapsingHeaderState()
                                        val (codeCollapse, codeNested) = rememberCollapsingHeaderState()
                                        val (artifactsCollapse, artifactsNested) = rememberCollapsingHeaderState()

                                        val activeCollapsingTitle = when (currentTab) {
                                            1 -> strings.projectsTitle
                                            2 -> strings.codeTitle
                                            3 -> strings.artifactsTitle
                                            else -> null
                                        }
                                        val activeCollapseProgress = when (currentTab) {
                                            1 -> projectsCollapse
                                            2 -> codeCollapse
                                            3 -> artifactsCollapse
                                            else -> 0f
                                        }
                                        val hasActiveFilter = projectFilter != ProjectFilter.All || projectSort != ProjectSort.Recent

                                        val voiceStatusText = when {
                                            voiceMuted -> strings.voiceMuted
                                            voiceSeconds < 2 -> strings.voiceConnecting
                                            else -> strings.voiceListening
                                        }

                                        val isActiveChat = currentTab == 0 && chatMessages.isNotEmpty() && !voiceModeActive
                                        val derivedChatTitle = remember(
                                            chatMessages.firstOrNull { it.isUser }?.id,
                                            chatMessages.firstOrNull { it.isUser }?.text,
                                        ) {
                                            chatMessages.firstOrNull { it.isUser }?.text
                                                ?.replace('\n', ' ')
                                                ?.trim()
                                                ?.takeIf { it.isNotEmpty() }
                                        }
                                        val activeChatTitle = customChatTitle?.takeIf { it.isNotBlank() } ?: derivedChatTitle
                                        val activeChatMoreOptions = remember(activeChatTitle, activeChatPinned, strings) {
                                            buildList {
                                                if (!activeChatTitle.isNullOrBlank()) {
                                                    add(DropdownOption(label = activeChatTitle, enabled = false))
                                                }
                                                add(
                                                    DropdownOption(
                                                        label = if (activeChatPinned) strings.cdUnpin else strings.cdPin,
                                                        icon = if (activeChatPinned) OpuixIcons.PinFilled else OpuixIcons.Pin,
                                                        dividerBefore = !activeChatTitle.isNullOrBlank(),
                                                    ),
                                                )
                                                add(DropdownOption(label = strings.chatActionShare, icon = OpuixIcons.Share))
                                                add(DropdownOption(label = strings.chatMenuRename, icon = OpuixIcons.ComposeEdit))
                                                add(DropdownOption(label = strings.chatMenuOutline, icon = OpuixIcons.Scroll))
                                                add(DropdownOption(label = strings.chatMenuFindInChat, icon = OpuixIcons.Search))
                                                add(
                                                    DropdownOption(
                                                        label = strings.chatMenuAddToProject,
                                                        icon = OpuixIcons.Folder,
                                                        dividerBefore = true,
                                                    ),
                                                )
                                                add(DropdownOption(label = strings.chatMenuAddTextContent, icon = OpuixIcons.File))
                                                add(
                                                    DropdownOption(
                                                        label = strings.cdDelete,
                                                        icon = OpuixIcons.Trash,
                                                        destructive = true,
                                                        dividerBefore = true,
                                                    ),
                                                )
                                            }
                                        }

                                        val topActions = when (currentTab) {
                                            0 -> when {
                                                voiceModeActive -> listOf(
                                                    ConnectedIconButtonAction(
                                                        icon = OpuixIcons.SettingsGear,
                                                        contentDescription = strings.cdSettings,
                                                        onClick = {
                                                            micMonitor.stop()
                                                            voiceModeActive = false
                                                            voiceAttachMenuOpen = false
                                                            pushRoute(GalleryRoute.Settings)
                                                        },
                                                    ),
                                                )
                                                isActiveChat && incognito -> listOf(
                                                    ConnectedIconButtonAction(
                                                        icon = OpuixIcons.ComposeEdit,
                                                        contentDescription = strings.newChat,
                                                        key = "compose",
                                                        onClick = { startNewChat() },
                                                    ),
                                                    ConnectedIconButtonAction(
                                                        icon = OpuixIcons.MoreVertical,
                                                        contentDescription = strings.cdMoreOptions,
                                                        active = moreMenuOpen,
                                                        key = "more",
                                                        onClick = { moreMenuOpen = !moreMenuOpen },
                                                    ),
                                                    ConnectedIconButtonAction(
                                                        icon = OpuixIcons.Add,
                                                        contentDescription = strings.incognitoOffToast,
                                                        active = false,
                                                        onBoundsInRoot = { ghostTopSlotCenter = it },
                                                        key = "incognito",
                                                        visible = true,
                                                        iconRotationDeg = 45f,
                                                        onClick = { toggleIncognito() },
                                                    ),
                                                )
                                                isActiveChat -> listOf(
                                                    ConnectedIconButtonAction(
                                                        icon = OpuixIcons.ComposeEdit,
                                                        contentDescription = strings.newChat,
                                                        key = "compose",
                                                        onClick = { startNewChat() },
                                                    ),
                                                    ConnectedIconButtonAction(
                                                        icon = OpuixIcons.MoreVertical,
                                                        contentDescription = strings.cdMoreOptions,
                                                        active = moreMenuOpen,
                                                        key = "more",
                                                        onClick = { moreMenuOpen = !moreMenuOpen },
                                                    ),
                                                )
                                                else -> {
                                                    val p = ghostFlight.value.coerceIn(0f, 1f)
                                                    val showClosePlus = p >= 0.30f
                                                    val incogIcon = if (showClosePlus) OpuixIcons.Add else OpuixIcons.Ghost
                                                    val incogAlpha = if (showClosePlus) {
                                                        ((p - 0.30f) / 0.45f).coerceIn(0f, 1f)
                                                    } else {
                                                        ((0.04f - p) / 0.04f).coerceIn(0f, 1f)
                                                    }
                                                    val incogRotation = if (showClosePlus) {
                                                        ((p - 0.30f) / 0.50f).coerceIn(0f, 1f) * 45f
                                                    } else {
                                                        0f
                                                    }
                                                    buildList {
                                                        if (!showSearchInRail) {
                                                            add(
                                                                ConnectedIconButtonAction(
                                                                    icon = OpuixIcons.Search,
                                                                    contentDescription = strings.cdSearch,
                                                                    key = "search",
                                                                    visible = true,
                                                                    onClick = openHomeSearch,
                                                                ),
                                                            )
                                                        }
                                                        add(
                                                            ConnectedIconButtonAction(
                                                                icon = if (snowEnabled) OpuixIcons.Snowflake else OpuixIcons.SnowflakeSlash,
                                                                contentDescription = strings.cdSnowToggle,
                                                                active = false,
                                                                key = "snow",
                                                                visible = !incognito,
                                                                onClick = toggleSnow,
                                                            ),
                                                        )
                                                        add(
                                                            ConnectedIconButtonAction(
                                                                icon = incogIcon,
                                                                contentDescription = if (incognito) strings.incognitoOffToast else strings.cdIncognito,
                                                                active = false,
                                                                iconAlpha = incogAlpha,
                                                                showPlaceholderCircle = false,
                                                                onBoundsInRoot = { ghostTopSlotCenter = it },
                                                                key = "incognito",
                                                                visible = true,
                                                                iconRotationDeg = incogRotation,
                                                                onClick = { toggleIncognito() },
                                                            ),
                                                        )
                                                    }
                                                }
                                            }
                                            1 -> if (showSearchInRail) {
                                                listOf(
                                                    ConnectedIconButtonAction(
                                                        icon = OpuixIcons.FilterLines,
                                                        contentDescription = strings.cdFilterProjects,
                                                        active = hasActiveFilter || filterMenuOpen,
                                                        solidActive = hasActiveFilter,
                                                        onClick = { filterMenuOpen = !filterMenuOpen },
                                                    ),
                                                )
                                            } else {
                                                listOf(
                                                    ConnectedIconButtonAction(
                                                        icon = OpuixIcons.Search,
                                                        contentDescription = strings.cdSearch,
                                                        onClick = openHomeSearch,
                                                    ),
                                                    ConnectedIconButtonAction(
                                                        icon = OpuixIcons.MoreVertical,
                                                        contentDescription = strings.cdMoreOptions,
                                                        active = moreMenuOpen,
                                                        onClick = { moreMenuOpen = !moreMenuOpen },
                                                    ),
                                                )
                                            }
                                            3 -> {
                                                val hasArtifactActiveFilter = artifactLayoutMode != 0 || artifactCategoryFilter != 0
                                                buildList {
                                                    if (!showSearchInRail) {
                                                        add(
                                                            ConnectedIconButtonAction(
                                                                icon = OpuixIcons.Search,
                                                                contentDescription = strings.cdSearch,
                                                                onClick = openHomeSearch,
                                                            ),
                                                        )
                                                    }
                                                    add(
                                                        ConnectedIconButtonAction(
                                                            icon = OpuixIcons.MoreVertical,
                                                            contentDescription = strings.cdMoreOptions,
                                                            active = hasArtifactActiveFilter || moreMenuOpen,
                                                            solidActive = hasArtifactActiveFilter,
                                                            onClick = { moreMenuOpen = !moreMenuOpen },
                                                        ),
                                                    )
                                                }
                                            }
                                            else -> buildList {
                                                if (!showSearchInRail) {
                                                    add(
                                                        ConnectedIconButtonAction(
                                                            icon = OpuixIcons.Search,
                                                            contentDescription = strings.cdSearch,
                                                            onClick = openHomeSearch,
                                                        ),
                                                    )
                                                }
                                                add(
                                                    ConnectedIconButtonAction(
                                                        icon = OpuixIcons.MoreVertical,
                                                        contentDescription = strings.cdMoreOptions,
                                                        active = moreMenuOpen,
                                                        onClick = { moreMenuOpen = !moreMenuOpen },
                                                    ),
                                                )
                                            }
                                        }

                                        val overlayMode = when {
                                            isProjectsSelecting -> HomeOverlayMode.None
                                            currentTab == 0 && voiceModeActive -> HomeOverlayMode.VoiceDock
                                            currentTab == 0 -> HomeOverlayMode.Composer
                                            currentTab == 1 -> HomeOverlayMode.ProjectsFab
                                            else -> HomeOverlayMode.None
                                        }

                                        val showHomeSnow = snowEnabled &&
                                            currentTab == 0 &&
                                            chatMessages.isEmpty() &&
                                            !incognito &&
                                            !searchActive
                                        val tiltVector by rememberDeviceTiltVector(enabled = showHomeSnow)

                                        val isScrubActive = navScrubState?.isActive == true &&
                                            navScrubState?.hasDraggedOffOrigin == true
                                        val scrubPosition = if (isScrubActive) {
                                            navScrubState?.scrubPosition ?: currentTab.toFloat()
                                        } else {
                                            currentTab.toFloat()
                                        }

                                        LaunchedEffect(currentTab, navScrubState?.isActive) {
                                            if (navScrubState?.isActive != true) {
                                                navScrubState = null
                                                scrubDraggedInGesture = false
                                            }
                                        }

                                        val findInChatMatches = remember(
                                            chatMessages.toList(),
                                            findInChatQuery,
                                            findInChatActive,
                                        ) {
                                            if (findInChatActive) {
                                                findChatTextMatches(chatMessages, findInChatQuery)
                                            } else {
                                                emptyList()
                                            }
                                        }
                                        LaunchedEffect(findInChatQuery, findInChatMatches.size) {
                                            findInChatMatchIndex = 0
                                        }

                                        val sheetContentAlpha by animateFloatAsState(
                                            targetValue = if (searchActive) 0f else 1f,
                                            animationSpec = tween(140),
                                            label = "sheetContentAlpha",
                                        )

                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .onGloballyPositioned { homeRootOrigin = it.positionInRoot() },
                                        ) {
                                            RaisedSheetScaffold(
                                                modifier = Modifier
                                                    .then(
                                                        if (isMediumWidth) Modifier.navigationBarsPadding() else Modifier,
                                                    )
                                                    .then(
                                                        if (showHomeSnow) Modifier.observeSnowfallTouch(snowfallState) else Modifier,
                                                    ),
                                                collapsingTitle = null,
                                                collapseProgress = activeCollapseProgress,
                                                hideBottomBarOnIme = composerFocused,
                                                hideBottomBar = if (isMediumWidth) true else (voiceModeActive || searchActive),
                                                overlayAlpha = when {
                                                    searchActive || recentsPageOpen -> 0f
                                                    isScrubActive -> (1f - abs(scrubPosition - currentTab).coerceIn(0f, 1f))
                                                    else -> 1f
                                                },
                                                showOverlayBackdropFade = overlayMode != HomeOverlayMode.None &&
                                                    !(currentTab == 0 && chatMessages.isEmpty() && !voiceModeActive),
                                                allCornersRounded = isMediumWidth,
                                                sheetEndMargin = when {
                                                    isExpandedWidth -> 13.dp
                                                    isMediumWidth -> 12.dp
                                                    else -> 0.dp
                                                },
                                                sheetVerticalMargin = when {
                                                    isExpandedWidth -> 10.dp
                                                    isMediumWidth && isShortHeight -> 4.dp
                                                    isMediumWidth -> 10.dp
                                                    else -> 0.dp
                                                },
                                                overlayMaxWidth = when {
                                                    isExpandedWidth -> 768.dp
                                                    isMediumWidth -> 680.dp
                                                    else -> Dp.Unspecified
                                                },
                                                sheetForegroundOverlay = {
                                                    // Foreground snowfall on blank Home only (above emblem/greeting, below ComposerBar)
                                                    OpuixSnowfallOverlay(
                                                        visible = showHomeSnow,
                                                        state = snowfallState,
                                                        tilt = tiltVector,
                                                        modifier = Modifier.fillMaxSize(),
                                                    )
                                                    // Live Voice radial blue / terracotta ambient glow behind frosted VoiceDockControls
                                                    VoiceAmbientGlowOverlay(
                                                        visible = voiceModeActive && voiceSeconds >= 1,
                                                        audioLevel = micMonitor.level,
                                                        isMuted = voiceMuted,
                                                        isAssistantSpeaking = voiceAssistantSpeaking,
                                                        modifier = Modifier.fillMaxSize(),
                                                    )
                                                },
                                                topBar = {
                                                    Box(
                                                        modifier = Modifier.onGloballyPositioned { coords ->
                                                            val p = coords.positionInRoot()
                                                            lastTopBarOrigin = Offset(
                                                                p.x + coords.size.width - 48f,
                                                                p.y + coords.size.height / 2f,
                                                            )
                                                        },
                                                    ) {
                                                        ChromeTopBar(
                                                            title = when {
                                                                voiceModeActive -> null
                                                                isActiveChat -> activeChatTitle
                                                                else -> activeCollapsingTitle
                                                            },
                                                            largeTitle = !voiceModeActive && activeCollapsingTitle != null,
                                                            collapseProgress = activeCollapseProgress,
                                                            inlineTitleOverride = if (isProjectsSelecting && !searchActive) {
                                                                "${selectedProjectIds.size} ${strings.selectedSuffix}"
                                                            } else {
                                                                null
                                                            },
                                                            navigationIcon = when {
                                                                voiceModeActive -> null
                                                                isProjectsSelecting -> OpuixIcons.Close
                                                                isExpandedWidth && !listPaneExpanded -> OpuixIcons.SidebarSimple
                                                                else -> OpuixIcons.MenuAsymmetric
                                                            },
                                                            navigationDescription = when {
                                                                isProjectsSelecting -> strings.closeBtn
                                                                isExpandedWidth && !listPaneExpanded -> strings.cdToggleSidebar
                                                                else -> strings.cdOpenMenu
                                                            },
                                                            onNavigationClick = if (voiceModeActive) {
                                                                null
                                                            } else {
                                                                {
                                                                    when {
                                                                        isProjectsSelecting -> selectedProjectIds = emptySet()
                                                                        isExpandedWidth && !listPaneExpanded -> listPaneExpanded = true
                                                                        else -> drawerOpen = true
                                                                    }
                                                                }
                                                            },
                                                            actions = topActions,
                                                            searchActive = searchActive,
                                                            searchQuery = searchQuery,
                                                            onSearchQueryChange = { searchQuery = it },
                                                            onSearchClose = closeSearch,
                                                            onSearchSubmit = {
                                                                val trimmed = searchQuery.trim()
                                                                if (trimmed.isNotEmpty() && trimmed !in recentSearches) {
                                                                    recentSearches.add(0, trimmed)
                                                                    if (recentSearches.size > 6) recentSearches.removeAt(recentSearches.lastIndex)
                                                                }
                                                            },
                                                            searchPlaceholder = strings.searchPlaceholder,
                                                        )
                                                    }
                                                },
                                                floatingOverlay = {
                                                    AnimatedContent(
                                                        targetState = overlayMode,
                                                        transitionSpec = {
                                                            fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                                                        },
                                                        label = "tabOverlay",
                                                    ) { mode ->
                                                        when (mode) {
                                                            HomeOverlayMode.Composer -> ComposerBar(
                                                                value = promptText,
                                                                onValueChange = { promptText = it },
                                                                placeholder = if (incognito) {
                                                                    strings.composerPlaceholderIncognito
                                                                } else {
                                                                    strings.composerPlaceholder
                                                                },
                                                                snowfallEnabled = showHomeSnow,
                                                                snowfallState = snowfallState,
                                                                snowTiltX = tiltVector.x,
                                                                onAttachClick = { attachMenuOpen = !attachMenuOpen },
                                                                onMicClick = {
                                                                    transcribingJob?.cancel()
                                                                    isTranscribing = false
                                                                    attachMenuOpen = false
                                                                    micMonitor.start(
                                                                        onGranted = { isDictating = true },
                                                                        onDenied = { isDictating = false },
                                                                    )
                                                                },
                                                                onVoiceClick = { openVoiceMode() },
                                                                showVoiceShortcutWhenTyped = true,
                                                                onPrimaryActionClick = {
                                                                    if (promptText.isNotBlank()) {
                                                                        sendMessage(promptText)
                                                                    } else {
                                                                        openVoiceMode()
                                                                    }
                                                                },
                                                                attachMenuExpanded = attachMenuOpen,
                                                                onFocusChange = { focused ->
                                                                    composerFocused = focused
                                                                    if (focused) {
                                                                        modelCollapseJob?.cancel()
                                                                    }
                                                                    if (!usesSoftwareIme || isShortHeight) {
                                                                        composerExpandedPinned = focused
                                                                    }
                                                                },
                                                                isFocusedExpanded = modelSheetOpen ||
                                                                    composerExpandedPinned ||
                                                                    (composerFocused && usesSoftwareIme && imeVisible),
                                                                modelLabel = displayedModel.shortName,
                                                                effortLabel = displayedEffortLabel,
                                                                onModelClick = { openModelSheet() },
                                                                isGenerating = isGenerating,
                                                                onStopClick = { stopStreaming() },
                                                                incognito = incognito,
                                                                isDictating = isDictating,
                                                                dictationLevel = micMonitor.level,
                                                                dictationSampleSeq = micMonitor.sampleSeq,
                                                                isTranscribing = isTranscribing,
                                                                transcribingTitle = strings.dictationTranscribingTitle,
                                                                transcribingSubtitle = strings.dictationTranscribingSubtitle,
                                                                onCancelDictation = {
                                                                    transcribingJob?.cancel()
                                                                    isDictating = false
                                                                    isTranscribing = false
                                                                    micMonitor.stop()
                                                                },
                                                                onFinishDictation = {
                                                                    isDictating = false
                                                                    micMonitor.stop()
                                                                    isTranscribing = true
                                                                    transcribingJob?.cancel()
                                                                    transcribingJob = coroutineScope.launch {
                                                                        delay(650L)
                                                                        isTranscribing = false
                                                                        promptText = if (promptText.isBlank()) {
                                                                            strings.sampleDictatedPrompt
                                                                        } else {
                                                                            "${promptText.trimEnd()} ${strings.sampleDictatedPrompt}"
                                                                        }
                                                                    }
                                                                },
                                                                onSendDictation = {
                                                                    transcribingJob?.cancel()
                                                                    isDictating = false
                                                                    isTranscribing = false
                                                                    micMonitor.stop()
                                                                    val dictated = if (promptText.isBlank()) {
                                                                        strings.sampleDictatedPrompt
                                                                    } else {
                                                                        "${promptText.trimEnd()} ${strings.sampleDictatedPrompt}"
                                                                    }
                                                                    sendMessage(dictated)
                                                                },
                                                                onTextFieldOriginInRootChanged = {
                                                                    composerTextOriginInRoot = it
                                                                },
                                                                editingBannerLabel = if (editingMessageId != null) {
                                                                    strings.editingMessageBanner
                                                                } else {
                                                                    null
                                                                },
                                                                onCancelEdit = {
                                                                    editingMessageId = null
                                                                    promptText = ""
                                                                },
                                                                attachMenuContent = {
                                                                    DropdownMenu(
                                                                        expanded = attachMenuOpen,
                                                                        onDismissRequest = { attachMenuOpen = false },
                                                                        options = attachOptions,
                                                                        alignment = Alignment.BottomStart,
                                                                        offsetDp = DpOffset(2.dp, (-52).dp),
                                                                        transformOrigin = TransformOrigin(0f, 1f),
                                                                        minWidth = 218.dp,
                                                                        maxWidth = 224.dp,
                                                                        onOptionSelected = { idx ->
                                                                            when (idx) {
                                                                                0 -> pushRoute(GalleryRoute.ComponentShowcase(ShowcaseCategory.NavigationChrome))
                                                                                1 -> pushRoute(GalleryRoute.ComponentShowcase(ShowcaseCategory.MotionLab))
                                                                                2 -> createProjectSheetOpen = true
                                                                                5 -> showDialog = true
                                                                                6 -> showSheet = true
                                                                                else -> Unit
                                                                            }
                                                                        },
                                                                    )
                                                                },
                                                            )
                                                            HomeOverlayMode.VoiceDock -> Box(modifier = Modifier.fillMaxWidth()) {
                                                                VoiceDockControls(
                                                                    onClose = { closeVoiceMode() },
                                                                    isMuted = voiceMuted,
                                                                    onMuteToggle = {
                                                                        voiceMuted = !voiceMuted
                                                                        if (voiceMuted) {
                                                                            voiceInterimCaption = null
                                                                            voiceAssistantSpeaking = false
                                                                        }
                                                                    },
                                                                    modelLabel = displayedModel.shortName,
                                                                    onModelClick = { openModelSheet() },
                                                                    onAttachClick = { voiceAttachMenuOpen = !voiceAttachMenuOpen },
                                                                    isSpeakerMuted = voiceSpeakerMuted,
                                                                    onSpeakerToggle = { voiceSpeakerMuted = !voiceSpeakerMuted },
                                                                    isConnecting = voiceSeconds < 1,
                                                                    hideCenterMic = voiceAttachMenuOpen,
                                                                    interimCaption = voiceInterimCaption,
                                                                )
                                                                DropdownMenu(
                                                                    expanded = voiceAttachMenuOpen,
                                                                    onDismissRequest = { voiceAttachMenuOpen = false },
                                                                    options = attachOptions,
                                                                    alignment = Alignment.BottomStart,
                                                                    offsetDp = DpOffset(14.dp, (-72).dp),
                                                                    transformOrigin = TransformOrigin(0f, 1f),
                                                                    minWidth = 218.dp,
                                                                    maxWidth = 224.dp,
                                                                    onOptionSelected = { idx ->
                                                                        voiceAttachMenuOpen = false
                                                                        when (idx) {
                                                                            0 -> {
                                                                                micMonitor.stop()
                                                                                voiceModeActive = false
                                                                                pushRoute(GalleryRoute.ComponentShowcase(ShowcaseCategory.NavigationChrome))
                                                                            }
                                                                            1 -> {
                                                                                micMonitor.stop()
                                                                                voiceModeActive = false
                                                                                pushRoute(GalleryRoute.ComponentShowcase(ShowcaseCategory.MotionLab))
                                                                            }
                                                                            2 -> {
                                                                                micMonitor.stop()
                                                                                voiceModeActive = false
                                                                                createProjectSheetOpen = true
                                                                            }
                                                                            5 -> showDialog = true
                                                                            6 -> showSheet = true
                                                                            else -> Unit
                                                                        }
                                                                    },
                                                                )
                                                            }
                                                            HomeOverlayMode.ProjectsFab -> Box(
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                                                contentAlignment = Alignment.CenterEnd,
                                                            ) {
                                                                ExtendedFab(
                                                                    text = strings.newProjectFab,
                                                                    icon = OpuixIcons.Add,
                                                                    onClick = {
                                                                        focusManager.clearFocus()
                                                                        keyboardController?.hide()
                                                                        createProjectSheetOpen = true
                                                                    },
                                                                )
                                                            }
                                                            HomeOverlayMode.None -> Unit
                                                        }
                                                    }
                                                },
                                                bottomBar = {
                                                    val resolvedStyle = when (navBarStyle) {
                                                        1 -> NavigationBarStyle.FloatingPill
                                                        2 -> NavigationBarStyle.Docked
                                                        else -> NavigationBarStyle.Minimal
                                                    }
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .onSizeChanged { compactNavBarHeightPx = it.height },
                                                    ) {
                                                        NavigationBar(
                                                            items = navItems,
                                                            selectedIndex = currentTab,
                                                            onSelect = { targetIdx ->
                                                                val wasScrub = scrubDraggedInGesture
                                                                lastTabSwitchWasScrub = wasScrub
                                                                scrubDraggedInGesture = false
                                                                navScrubState = null
                                                                attachMenuOpen = false
                                                                filterMenuOpen = false
                                                                moreMenuOpen = false
                                                                selectedProjectIds = emptySet()
                                                                if (targetIdx == 0 && currentTab == 0 && !wasScrub) {
                                                                    recentsAutoFocusSearch = false
                                                                    recentsQuery = ""
                                                                    recentsPageOpen = !recentsPageOpen
                                                                } else {
                                                                    recentsPageOpen = false
                                                                    recentsAutoFocusSearch = false
                                                                    currentTab = targetIdx
                                                                }
                                                            },
                                                            style = resolvedStyle,
                                                            showLabels = showNavLabels || resolvedStyle == NavigationBarStyle.Docked,
                                                            onScrubProgressChanged = { state ->
                                                                if (state.isActive && state.hasDraggedOffOrigin) {
                                                                    scrubDraggedInGesture = true
                                                                    lastTabSwitchWasScrub = true
                                                                    if (recentsPageOpen) {
                                                                        recentsPageOpen = false
                                                                        recentsAutoFocusSearch = false
                                                                    }
                                                                }
                                                                navScrubState = if (state.isActive) state else null
                                                            },
                                                            tabLongPressActions = tabQuickActions,
                                                        )
                                                    }
                                                },
                                                snackbarHost = { SnackbarHost(state = snackbarState) },
                                            ) { overlayPadding ->
                                                val renderTabPage: @Composable (Int) -> Unit = { tab ->
                                                    when (tab) {
                                                        0 -> ChatHomeTab(
                                                            padding = overlayPadding,
                                                            incognito = incognito,
                                                            snowEnabled = snowEnabled,
                                                            useSerifResponse = responseFont == 1,
                                                            isGenerating = isGenerating,
                                                            voiceModeActive = voiceModeActive,
                                                            voiceStatusText = voiceStatusText,
                                                            voiceMuted = voiceMuted,
                                                            incognitoProgress = ghostFlight.value,
                                                            greetingIndex = homeGreetingIdx,
                                                            messages = chatMessages,
                                                            onCycleGreeting = {
                                                                homeGreetingIdx = pickNextRandomGreeting(strings, homeGreetingIdx)
                                                            },
                                                            onHeroEmblemCenterChanged = { heroEmblemCenter = it },
                                                            onOpenThinking = { selectedThinkingMessage = it },
                                                            onEditUserMessage = { targetMsg ->
                                                                editingMessageId = targetMsg.id
                                                                promptText = targetMsg.text
                                                                composerExpandedPinned = true
                                                            },
                                                            onSelectTextUserMessage = { targetMsg ->
                                                                selectTextSheetContent = targetMsg.text
                                                            },
                                                            onRegenerate = { msgId -> regenerateMessage(msgId) },
                                                            onFeedback = { showFeedbackThanksToast() },
                                                            findQuery = if (findInChatActive) findInChatQuery else "",
                                                            findMatches = findInChatMatches,
                                                            activeFindMatchIndex = findInChatMatchIndex,
                                                            lastSentBubbleLaunch = lastSentBubbleLaunch,
                                                            editingMessageId = editingMessageId,
                                                            canCollapseComposer = (composerExpandedPinned || imeVisible) && !voiceModeActive && !isDictating && promptText.isBlank(),
                                                            onCollapseComposer = {
                                                                focusManager.clearFocus()
                                                                keyboardController?.hide()
                                                                composerExpandedPinned = false
                                                            },
                                                        )
                                                        1 -> Box(modifier = Modifier.fillMaxSize().nestedScroll(projectsNested)) {
                                                            ProjectsTab(
                                                                padding = overlayPadding,
                                                                scrollState = projectsScrollState,
                                                                onOpenShowcase = { cat -> pushRoute(GalleryRoute.ComponentShowcase(cat)) },
                                                                onOpenComponentPreview = { comp ->
                                                                    pushRoute(GalleryRoute.ComponentPreview(comp))
                                                                },
                                                                onOpenCreateSheet = { createProjectSheetOpen = true },
                                                            )
                                                        }
                                                        2 -> Box(modifier = Modifier.fillMaxSize().nestedScroll(codeNested)) {
                                                            CodeTab(
                                                                padding = overlayPadding,
                                                                scrollState = codeScrollState,
                                                                onOpenSettings = { pushRoute(GalleryRoute.Settings) },
                                                                onOpenShowcase = { cat -> pushRoute(GalleryRoute.ComponentShowcase(cat)) },
                                                                onToast = { msg -> showToast(msg, null, null) },
                                                            )
                                                        }
                                                        else -> Box(modifier = Modifier.fillMaxSize().nestedScroll(artifactsNested)) {
                                                            ArtifactsTab(
                                                                padding = overlayPadding,
                                                                listState = artifactsListState,
                                                                artifacts = artifacts,
                                                                layoutMode = artifactLayoutMode,
                                                                onLayoutModeChange = { artifactLayoutMode = it },
                                                                categoryFilter = artifactCategoryFilter,
                                                                onCategoryFilterChange = { artifactCategoryFilter = it },
                                                                onExploreMediaGallery = { pushRoute(GalleryRoute.ExploreMediaGallery) },
                                                                onSelectMediaItem = { selectedMediaDetail = it },
                                                                onOpenArtifact = { id -> pushRoute(GalleryRoute.ArtifactDetail(id)) },
                                                                onOpenIconCatalog = { pushRoute(GalleryRoute.IconCatalog) },
                                                            )
                                                        }
                                                    }
                                                }

                                                Box(
                                                    modifier = Modifier.fillMaxSize(),
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .graphicsLayer { alpha = sheetContentAlpha },
                                                    ) {
                                                        if (isScrubActive && navScrubState != null) {
                                                            BoxWithConstraints(
                                                                modifier = Modifier
                                                                    .fillMaxSize()
                                                                    .clipToBounds(),
                                                            ) {
                                                                val widthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
                                                                val clampedPos = scrubPosition.coerceIn(0f, 3f)
                                                                val baseIdx = floor(clampedPos).toInt().coerceIn(0, 3)
                                                                val frac = (clampedPos - baseIdx).coerceIn(0f, 1f)
                                                                Box(
                                                                    modifier = Modifier
                                                                        .fillMaxSize()
                                                                        .graphicsLayer { translationX = -frac * widthPx },
                                                                ) {
                                                                    renderTabPage(baseIdx)
                                                                }
                                                                if (frac > 0.005f && baseIdx < 3) {
                                                                    Box(
                                                                        modifier = Modifier
                                                                            .fillMaxSize()
                                                                            .graphicsLayer { translationX = (1f - frac) * widthPx },
                                                                    ) {
                                                                        renderTabPage(baseIdx + 1)
                                                                    }
                                                                }
                                                            }
                                                        } else {
                                                            AnimatedContent(
                                                                targetState = currentTab,
                                                                transitionSpec = {
                                                                    val direction = when {
                                                                        lastTabSwitchWasScrub -> 0
                                                                        targetState > initialState -> 1
                                                                        targetState < initialState -> -1
                                                                        else -> 0
                                                                    }
                                                                    OpuixMotion.tabContentDirectionalTransform(direction)
                                                                },
                                                                label = "tabContent",
                                                            ) { tab ->
                                                                renderTabPage(tab)
                                                            }
                                                        }
                                                    }

                                                    // Find-in-Chat top search bar with match counter & prev/next cycling
                                                    AnimatedVisibility(
                                                        visible = isActiveChat && findInChatActive,
                                                        enter = fadeIn(tween(150)),
                                                        exit = fadeOut(tween(120)),
                                                        modifier = Modifier
                                                            .align(Alignment.TopCenter)
                                                            .padding(horizontal = 14.dp, vertical = 8.dp),
                                                    ) {
                                                        val findColors = OpuixTheme.colors
                                                        val findFocusRequester = remember { FocusRequester() }
                                                        LaunchedEffect(findInChatActive) {
                                                            if (findInChatActive) {
                                                                findFocusRequester.requestFocus()
                                                            }
                                                        }
                                                        val matchTotal = findInChatMatches.size
                                                        val hasQuery = findInChatQuery.trim().isNotEmpty()
                                                        val counterLabel = when {
                                                            !hasQuery -> null
                                                            matchTotal == 0 -> strings.findInChatNoMatches
                                                            else -> strings.findInChatCounter(
                                                                currentOneBased = findInChatMatchIndex.coerceIn(0, matchTotal - 1) + 1,
                                                                total = matchTotal,
                                                            )
                                                        }
                                                        val barShape = OpuixTheme.shapes.pill
                                                        Row(
                                                            modifier = Modifier
                                                                .widthIn(max = 728.dp)
                                                                .fillMaxWidth()
                                                                .shadow(
                                                                    elevation = if (findColors.isDark) 4.dp else 8.dp,
                                                                    shape = barShape,
                                                                    ambientColor = findColors.shadow,
                                                                    spotColor = findColors.shadow,
                                                                )
                                                                .clip(barShape)
                                                                .background(findColors.surface, barShape)
                                                                .border(0.75.dp, findColors.borderSubtle, barShape)
                                                                .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                        ) {
                                                            Icon(
                                                                imageVector = OpuixIcons.Search,
                                                                contentDescription = null,
                                                                size = 18.dp,
                                                                tint = findColors.textTertiary,
                                                            )
                                                            Spacer(Modifier.width(4.dp))
                                                            BasicTextField(
                                                                value = findInChatQuery,
                                                                onValueChange = { findInChatQuery = it },
                                                                singleLine = true,
                                                                textStyle = OpuixTheme.typography.bodyMedium.copy(
                                                                    color = findColors.textPrimary,
                                                                    fontSize = 15.sp,
                                                                ),
                                                                cursorBrush = SolidColor(findColors.accent),
                                                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                                                keyboardActions = KeyboardActions(
                                                                    onSearch = {
                                                                        if (matchTotal > 0) {
                                                                            findInChatMatchIndex = (findInChatMatchIndex + 1) % matchTotal
                                                                        }
                                                                    },
                                                                ),
                                                                modifier = Modifier
                                                                    .weight(1f)
                                                                    .focusRequester(findFocusRequester),
                                                                decorationBox = { inner ->
                                                                    Box(contentAlignment = Alignment.CenterStart) {
                                                                        if (findInChatQuery.isEmpty()) {
                                                                            Text(
                                                                                text = strings.findInChatPlaceholder,
                                                                                style = OpuixTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                                                                                color = findColors.textTertiary,
                                                                                maxLines = 1,
                                                                                overflow = TextOverflow.Ellipsis,
                                                                            )
                                                                        }
                                                                        inner()
                                                                    }
                                                                },
                                                            )
                                                            if (counterLabel != null) {
                                                                Text(
                                                                    text = counterLabel,
                                                                    style = OpuixTheme.typography.caption.copy(
                                                                        fontSize = 12.5.sp,
                                                                        fontWeight = OpuixFontWeights.Medium,
                                                                    ),
                                                                    color = if (matchTotal == 0) findColors.textTertiary else findColors.textSecondary,
                                                                    tabularNums = true,
                                                                    maxLines = 1,
                                                                    modifier = Modifier.padding(horizontal = 4.dp),
                                                                )
                                                            }
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(34.dp)
                                                                    .clip(OpuixTheme.shapes.circle)
                                                                    .clickable(
                                                                        enabled = matchTotal > 0,
                                                                        role = Role.Button,
                                                                        onClick = {
                                                                            if (matchTotal > 0) {
                                                                                findInChatMatchIndex = (findInChatMatchIndex - 1 + matchTotal) % matchTotal
                                                                            }
                                                                        },
                                                                    ),
                                                                contentAlignment = Alignment.Center,
                                                            ) {
                                                                Icon(
                                                                    imageVector = OpuixIcons.CaretUp,
                                                                    contentDescription = strings.findInChatPrevMatch,
                                                                    size = 18.dp,
                                                                    tint = if (matchTotal > 0) findColors.textPrimary else findColors.textDisabled,
                                                                )
                                                            }
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(34.dp)
                                                                    .clip(OpuixTheme.shapes.circle)
                                                                    .clickable(
                                                                        enabled = matchTotal > 0,
                                                                        role = Role.Button,
                                                                        onClick = {
                                                                            if (matchTotal > 0) {
                                                                                findInChatMatchIndex = (findInChatMatchIndex + 1) % matchTotal
                                                                            }
                                                                        },
                                                                    ),
                                                                contentAlignment = Alignment.Center,
                                                            ) {
                                                                Icon(
                                                                    imageVector = OpuixIcons.CaretDown,
                                                                    contentDescription = strings.findInChatNextMatch,
                                                                    size = 18.dp,
                                                                    tint = if (matchTotal > 0) findColors.textPrimary else findColors.textDisabled,
                                                                )
                                                            }
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(34.dp)
                                                                    .clip(OpuixTheme.shapes.circle)
                                                                    .clickable(
                                                                        role = Role.Button,
                                                                        onClick = {
                                                                            findInChatActive = false
                                                                            findInChatQuery = ""
                                                                            findInChatMatchIndex = 0
                                                                        },
                                                                    ),
                                                                contentAlignment = Alignment.Center,
                                                            ) {
                                                                Icon(
                                                                    imageVector = OpuixIcons.Close,
                                                                    contentDescription = strings.closeBtn,
                                                                    size = 16.dp,
                                                                    tint = findColors.textPrimary,
                                                                )
                                                            }
                                                        }
                                                    }

                                                    // In-place Home Search sheet content inside the stationary raised white sheet
                                                    AnimatedVisibility(
                                                        visible = searchActive,
                                                        enter = fadeIn(tween(200)),
                                                        exit = fadeOut(tween(150)),
                                                    ) {
                                                        GallerySearchSheetContent(
                                                            query = searchQuery,
                                                            onQueryChange = { searchQuery = it },
                                                            recents = drawerRecents.toList(),
                                                            allItems = searchItems,
                                                            onSelectRecent = { picked ->
                                                                closeSearch()
                                                                markRecentRead(picked.id)
                                                                activeRecentId = picked.id
                                                                val linkedCategory = picked.showcaseCategory
                                                                if (linkedCategory != null) {
                                                                    pushRoute(GalleryRoute.ComponentShowcase(linkedCategory))
                                                                } else {
                                                                    popToHome(targetTab = 0)
                                                                    sendMessage(picked.displayTitle(strings.isZh))
                                                                }
                                                            },
                                                            onSelectItem = { item ->
                                                                closeSearch()
                                                                item.onClick()
                                                            },
                                                            onClose = closeSearch,
                                                        )
                                                    }
                                                }
                                            }

                                            // Chat Tab Reselect <-> RecentsFullScreenView (165ms stationary crossfade above persistent Bottom Nav Bar)
                                            val recentsNavClearance = if (!isMediumWidth && !imeVisible) {
                                                with(density) { compactNavBarHeightPx.toDp() }
                                            } else {
                                                0.dp
                                            }
                                            AnimatedVisibility(
                                                visible = currentTab == 0 && recentsPageOpen && !voiceModeActive,
                                                enter = fadeIn(tween(165)),
                                                exit = fadeOut(tween(165)),
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(bottom = recentsNavClearance)
                                                    .zIndex(4f),
                                            ) {
                                                RecentsFullScreenView(
                                                    query = recentsQuery,
                                                    onQueryChange = { recentsQuery = it },
                                                    recents = drawerRecents.toList(),
                                                    activeRecentId = activeRecentId,
                                                    recentFilter = drawerRecentFilter,
                                                    onSelectFilter = { drawerRecentFilter = it },
                                                    autoFocusSearch = recentsAutoFocusSearch,
                                                    onBack = {
                                                        recentsPageOpen = false
                                                        recentsAutoFocusSearch = false
                                                        recentsQuery = ""
                                                    },
                                                    onSelectRecent = { picked ->
                                                        recentsPageOpen = false
                                                        recentsAutoFocusSearch = false
                                                        recentsQuery = ""
                                                        markRecentRead(picked.id)
                                                        activeRecentId = picked.id
                                                        val linkedCategory = picked.showcaseCategory
                                                        if (linkedCategory != null) {
                                                            pushRoute(GalleryRoute.ComponentShowcase(linkedCategory))
                                                        } else {
                                                            popToHome(targetTab = 0)
                                                            sendMessage(picked.displayTitle(strings.isZh))
                                                        }
                                                    },
                                                    onNewChat = { startNewChat() },
                                                    bottomInsetPadding = if (isMediumWidth) {
                                                        with(density) { WindowInsets.navigationBars.getBottom(density).toDp() }
                                                    } else {
                                                        0.dp
                                                    },
                                                )
                                            }

                                            // Interruptible Parabolic Overhead Ghost Flight Overlay (top-right slot <-> center hero)
                                            val p = ghostFlight.value.coerceIn(0f, 1f)
                                            if (p in 0.01f..0.99f &&
                                                currentTab == 0 &&
                                                chatMessages.isEmpty() &&
                                                !voiceModeActive &&
                                                !recentsPageOpen &&
                                                ghostTopSlotCenter != Offset.Zero &&
                                                heroEmblemCenter != Offset.Zero
                                            ) {
                                                val start = ghostTopSlotCenter - homeRootOrigin
                                                val end = heroEmblemCenter - homeRootOrigin
                                                // Uniform-parameter parabolic trajectory so Quadratic Ease-Out p(t) = 1-(1-t)^2
                                                // delivers exact linear velocity deceleration v(t) = v0 * (1 - t/T) to screen center
                                                val arcLiftPx = with(density) { 34.dp.toPx() }
                                                val posX = start.x + (end.x - start.x) * p
                                                val posY = start.y + (end.y - start.y) * p - 4f * arcLiftPx * p * (1f - p)
                                                val sizeDp = (22f + (50f - 22f) * p).dp
                                                val sizePx = with(density) { sizeDp.toPx() }
                                                val dirProgress = if (incognito) p else (1f - p)
                                                val launchRamp = (dirProgress / 0.12f).coerceIn(0f, 1f)
                                                val tiltDeg = 18f * (1f - dirProgress) * launchRamp
                                                val filledAlpha = ((p - 0.15f) / 0.47f).coerceIn(0f, 1f)
                                                val outlineAlpha = (1f - ((p - 0.15f) / 0.47f)).coerceIn(0f, 1f)
                                                val flyingTint = OpuixTheme.colors.textPrimary
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .zIndex(5f),
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .graphicsLayer {
                                                                translationX = posX - sizePx / 2f
                                                                translationY = posY - sizePx / 2f
                                                                rotationZ = tiltDeg
                                                            }
                                                            .size(sizeDp),
                                                        contentAlignment = Alignment.Center,
                                                    ) {
                                                        if (outlineAlpha > 0.005f) {
                                                            Icon(
                                                                imageVector = OpuixIcons.Ghost,
                                                                contentDescription = null,
                                                                size = sizeDp,
                                                                tint = flyingTint,
                                                                modifier = Modifier.graphicsLayer {
                                                                    alpha = outlineAlpha
                                                                },
                                                            )
                                                        }
                                                        if (filledAlpha > 0.005f) {
                                                            Icon(
                                                                imageVector = OpuixIcons.GhostFilled,
                                                                contentDescription = null,
                                                                size = sizeDp,
                                                                tint = flyingTint,
                                                                modifier = Modifier.graphicsLayer {
                                                                    alpha = filledAlpha
                                                                },
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            // Top-Down Snackbar / Event Banner host right below ChromeTopBar
                                            TopSnackbarHost(
                                                state = snackbarState,
                                                modifier = Modifier
                                                    .align(Alignment.TopCenter)
                                                    .statusBarsPadding()
                                                    .padding(top = 64.dp, start = 16.dp, end = 16.dp)
                                                    .zIndex(8f),
                                            )

                                            // Top-right anchored menus for Filter (Projects) and More (Active Chat / Code / Artifacts)
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .statusBarsPadding()
                                                    .padding(top = 60.dp, end = 14.dp),
                                            ) {
                                                DropdownMenu(
                                                    expanded = filterMenuOpen,
                                                    onDismissRequest = { filterMenuOpen = false },
                                                    options = filterOptions,
                                                    selectedIndex = -1,
                                                    alignment = Alignment.TopEnd,
                                                    transformOrigin = TransformOrigin(1f, 0f),
                                                    minWidth = 204.dp,
                                                    maxWidth = 248.dp,
                                                    onOptionSelected = { idx ->
                                                        when (idx) {
                                                            0 -> projectFilter = ProjectFilter.All
                                                            1 -> projectFilter = ProjectFilter.Pinned
                                                            2 -> projectFilter = ProjectFilter.Active
                                                            3 -> projectSort = ProjectSort.Recent
                                                            4 -> projectSort = ProjectSort.Name
                                                        }
                                                    },
                                                )
                                                DropdownMenu(
                                                    expanded = moreMenuOpen,
                                                    onDismissRequest = { moreMenuOpen = false },
                                                    options = when {
                                                        isActiveChat -> activeChatMoreOptions
                                                        currentTab == 3 -> artifactsMoreOptions
                                                        else -> moreOptions
                                                    },
                                                    selectedIndex = -1,
                                                    alignment = Alignment.TopEnd,
                                                    transformOrigin = TransformOrigin(1f, 0f),
                                                    minWidth = 224.dp,
                                                    maxWidth = 264.dp,
                                                    onOptionSelected = {},
                                                    onOptionSelectedWithOrigin = { idx, tapOrigin ->
                                                        if (isActiveChat) {
                                                            val offset = if (!activeChatTitle.isNullOrBlank()) 1 else 0
                                                            when (idx - offset) {
                                                                0 -> {
                                                                    activeChatPinned = !activeChatPinned
                                                                    activeRecentId?.let { rid ->
                                                                        val rIdx = drawerRecents.indexOfFirst { it.id == rid }
                                                                        if (rIdx >= 0) {
                                                                            drawerRecents[rIdx] = drawerRecents[rIdx].copy(pinned = activeChatPinned)
                                                                        }
                                                                    }
                                                                    showToast(
                                                                        if (activeChatPinned) strings.drawerPinnedToast else strings.drawerUnpinnedToast,
                                                                        null,
                                                                        null,
                                                                    )
                                                                }
                                                                1 -> shareSheetOpen = true
                                                                2 -> {
                                                                    renameDraft = activeChatTitle.orEmpty()
                                                                    renameDialogOpen = true
                                                                }
                                                                3 -> outlineSheetOpen = true
                                                                4 -> {
                                                                    findInChatQuery = ""
                                                                    findInChatMatchIndex = 0
                                                                    findInChatActive = true
                                                                }
                                                                5 -> showToast(strings.chatAddedToProjectToast, null, null)
                                                                6 -> pushRoute(GalleryRoute.AddTextContent(projectId = null))
                                                                7 -> deleteChatDialogOpen = true
                                                            }
                                                        } else if (currentTab == 3) {
                                                            when (idx) {
                                                                0 -> artifactLayoutMode = 0
                                                                1 -> artifactLayoutMode = 1
                                                                2 -> artifactCategoryFilter = 0
                                                                3 -> artifactCategoryFilter = 1
                                                                4 -> artifactCategoryFilter = 2
                                                                5 -> pushRoute(GalleryRoute.ExploreMediaGallery)
                                                                6 -> applyColorMode(if (darkTheme) 0 else 1, tapOrigin)
                                                                7 -> pushRoute(GalleryRoute.Settings)
                                                            }
                                                        } else {
                                                            when (idx) {
                                                                0 -> applyColorMode(if (darkTheme) 0 else 1, tapOrigin)
                                                                1 -> highContrast = !highContrast
                                                                2 -> navBarStyle = (navBarStyle + 1) % 3
                                                                3 -> pushRoute(GalleryRoute.ComponentShowcase(ShowcaseCategory.MotionLab))
                                                                4 -> pushRoute(GalleryRoute.Settings)
                                                            }
                                                        }
                                                    },
                                                )
                                            }
                                        }
                                        }
                                    }

                                    GalleryRoute.Settings -> SettingsPage(
                                        language = language,
                                        onLanguageChange = { language = it },
                                        onBack = { popRoute() },
                                        onOpenShowcaseHub = { popToHome(targetTab = 1) },
                                        onOpenAppearance = { pushRoute(GalleryRoute.SettingsAppearance) },
                                        onOpenCapabilities = { pushRoute(GalleryRoute.SettingsCapabilities) },
                                        onOpenNavigation = { pushRoute(GalleryRoute.SettingsNavigation) },
                                        onOpenOverlays = { pushRoute(GalleryRoute.SettingsOverlays) },
                                        onOpenAbout = { pushRoute(GalleryRoute.SettingsAbout) },
                                        onOpenLicenses = { pushRoute(GalleryRoute.SettingsLicenses) },
                                        onOpenTypographyShowcase = {
                                            pushRoute(GalleryRoute.ComponentShowcase(ShowcaseCategory.TypographySurfaces))
                                        },
                                        onShowToast = { msg -> showToast(msg, null, null) },
                                        onReset = resetDemoState,
                                        snackbarState = snackbarState,
                                    )

                                    GalleryRoute.SettingsAppearance -> SettingsAppearancePage(
                                        language = language,
                                        onLanguageChange = { language = it },
                                        colorMode = colorMode,
                                        onColorModeChange = { mode, origin -> applyColorMode(mode, origin) },
                                        highContrast = highContrast,
                                        onHighContrastChange = { highContrast = it },
                                        monetEnabled = monetEnabled,
                                        onMonetEnabledChange = { monetEnabled = it },
                                        wallpaperColorSupported = wallpaperColorSupported,
                                        monetKeyIndex = monetKeyIndex,
                                        onMonetKeyIndexChange = { monetKeyIndex = it },
                                        monetPaletteStyle = monetPaletteStyle,
                                        onMonetPaletteStyleChange = { monetPaletteStyle = it },
                                        monetColorSpec = monetColorSpec,
                                        onMonetColorSpecChange = { monetColorSpec = it },
                                        globalUiScale = globalUiScale,
                                        onGlobalUiScaleChange = { globalUiScale = it },
                                        aospEffectsEnabled = aospEffectsEnabled,
                                        onAospEffectsEnabledChange = { aospEffectsEnabled = it },
                                        aospTransitionStyle = aospTransitionStyle,
                                        onAospTransitionStyleChange = { aospTransitionStyle = it },
                                        aospCornerClip = aospCornerClip,
                                        onAospCornerClipChange = { aospCornerClip = it },
                                        aospBackdropDim = aospBackdropDim,
                                        onAospBackdropDimChange = { aospBackdropDim = it },
                                        responseFont = responseFont,
                                        onResponseFontChange = { responseFont = it },
                                        onBack = { popRoute() },
                                        onOpenTypographyShowcase = {
                                            pushRoute(GalleryRoute.ComponentShowcase(ShowcaseCategory.TypographySurfaces))
                                        },
                                        snackbarState = snackbarState,
                                    )

                                    GalleryRoute.SettingsCapabilities -> SettingsCapabilitiesPage(
                                        toolAccess = toolAccess,
                                        onToolAccessChange = { toolAccess = it },
                                        capVisualizations = capVisualizations,
                                        onCapVisualizationsChange = { capVisualizations = it },
                                        capCodeExec = capCodeExec,
                                        onCapCodeExecChange = { capCodeExec = it },
                                        capNetwork = capNetwork,
                                        onCapNetworkChange = { capNetwork = it },
                                        onBack = { popRoute() },
                                        snackbarState = snackbarState,
                                    )

                                    GalleryRoute.SettingsNavigation -> SettingsNavigationPage(
                                        navBarStyle = navBarStyle,
                                        onNavBarStyleChange = { navBarStyle = it },
                                        showNavLabels = showNavLabels,
                                        onShowNavLabelsChange = { showNavLabels = it },
                                        aospEffectsEnabled = aospEffectsEnabled,
                                        onAospEffectsEnabledChange = { aospEffectsEnabled = it },
                                        aospTransitionStyle = aospTransitionStyle,
                                        onAospTransitionStyleChange = { aospTransitionStyle = it },
                                        aospCornerClip = aospCornerClip,
                                        onAospCornerClipChange = { aospCornerClip = it },
                                        aospBackdropDim = aospBackdropDim,
                                        onAospBackdropDimChange = { aospBackdropDim = it },
                                        onBack = { popRoute() },
                                        onOpenMotionLab = {
                                            pushRoute(GalleryRoute.ComponentShowcase(ShowcaseCategory.MotionLab))
                                        },
                                        snackbarState = snackbarState,
                                    )

                                    GalleryRoute.SettingsOverlays -> SettingsOverlaysPage(
                                        onBack = { popRoute() },
                                        onOpenDialog = { showDialog = true },
                                        onOpenSheet = { showSheet = true },
                                        onShowToast = { msg -> showToast(msg, strings.undoLabel) {} },
                                        snackbarState = snackbarState,
                                    )

                                    GalleryRoute.SettingsAbout -> SettingsAboutPage(
                                        onBack = { popRoute() },
                                        onOpenLicenses = { pushRoute(GalleryRoute.SettingsLicenses) },
                                        onShowToast = { msg -> showToast(msg, null, null) },
                                        snackbarState = snackbarState,
                                    )

                                    GalleryRoute.SettingsLicenses -> SettingsLicensesPage(
                                        onBack = { popRoute() },
                                        snackbarState = snackbarState,
                                    )

                                    is GalleryRoute.ComponentShowcase -> ComponentShowcasePage(
                                        category = route.category,
                                        colorMode = colorMode,
                                        onColorModeChange = { mode, origin -> applyColorMode(mode, origin) },
                                        isDark = revealedDark,
                                        onOpenVoiceMode = { openVoiceMode() },
                                        onOpenExploreMedia = { pushRoute(GalleryRoute.ExploreMediaGallery) },
                                        onOpenCategory = { targetCat ->
                                            pushRoute(GalleryRoute.ComponentShowcase(targetCat))
                                        },
                                        onOpenComponentPreview = { comp ->
                                            pushRoute(GalleryRoute.ComponentPreview(comp))
                                        },
                                        onToggleTheme = { origin ->
                                            applyColorMode(if (darkTheme) 0 else 1, origin ?: lastTopBarOrigin)
                                        },
                                        onBack = { popRoute() },
                                        onShowToast = { msg, action -> showToast(msg, action) {} },
                                        snackbarState = snackbarState,
                                        onOpenAddTextContent = { pushRoute(GalleryRoute.AddTextContent()) },
                                    )

                                    is GalleryRoute.ComponentPreview -> ComponentPreviewPage(
                                        component = route.component,
                                        colorMode = colorMode,
                                        onColorModeChange = { mode, origin -> applyColorMode(mode, origin) },
                                        isDark = revealedDark,
                                        onOpenVoiceMode = { openVoiceMode() },
                                        onOpenExploreMedia = { pushRoute(GalleryRoute.ExploreMediaGallery) },
                                        onOpenAddTextContent = { pushRoute(GalleryRoute.AddTextContent()) },
                                        onToggleTheme = { origin ->
                                            applyColorMode(if (darkTheme) 0 else 1, origin ?: lastTopBarOrigin)
                                        },
                                        onBack = { popRoute() },
                                        onShowToast = { msg, action -> showToast(msg, action) {} },
                                        snackbarState = snackbarState,
                                    )

                                    is GalleryRoute.ProjectDetail -> {
                                        val project = projects.firstOrNull { it.id == route.projectId } ?: projects.first()
                                        ProjectDetailPage(
                                            project = project,
                                            onBack = { popRoute() },
                                            onTogglePin = {
                                                val idx = projects.indexOfFirst { it.id == project.id }
                                                if (idx >= 0) {
                                                    projects[idx] = projects[idx].copy(pinned = !projects[idx].pinned)
                                                }
                                            },
                                            onToggleActive = {
                                                val idx = projects.indexOfFirst { it.id == project.id }
                                                if (idx >= 0) {
                                                    projects[idx] = projects[idx].copy(active = !projects[idx].active)
                                                }
                                            },
                                            onOpenShowcase = { cat -> pushRoute(GalleryRoute.ComponentShowcase(cat)) },
                                            onShowToast = { msg -> showToast(msg, null, null) },
                                            snackbarState = snackbarState,
                                            onSaveInstructions = { text ->
                                                val idx = projects.indexOfFirst { it.id == project.id }
                                                if (idx >= 0) {
                                                    projects[idx] = projects[idx].copy(instructions = text)
                                                }
                                            },
                                            onAddTextContent = {
                                                pushRoute(GalleryRoute.AddTextContent(projectId = project.id))
                                            },
                                        )
                                    }

                                    is GalleryRoute.ArtifactDetail -> {
                                        val artifact = artifacts.firstOrNull { it.id == route.artifactId } ?: artifacts.first()
                                        ArtifactDetailPage(
                                            artifact = artifact,
                                            onBack = { popRoute() },
                                            onShowToast = { msg -> showToast(msg, null, null) },
                                            snackbarState = snackbarState,
                                        )
                                    }

                                    GalleryRoute.ExploreMediaGallery -> ExploreMediaGalleryPage(
                                        onBack = { popRoute() },
                                        onSelectMediaItem = { selectedMediaDetail = it },
                                        onShowToast = { msg -> showToast(msg, null, null) },
                                        snackbarState = snackbarState,
                                    )

                                    GalleryRoute.IconCatalog -> IconCatalogPage(
                                        onBack = { popRoute() },
                                        onSelectIcon = { name, icon -> selectedIconDetail = name to icon },
                                        snackbarState = snackbarState,
                                    )

                                    is GalleryRoute.AddTextContent -> AddTextContentPage(
                                        onBack = { popRoute() },
                                        onSave = { docTitle, docContent ->
                                            if (route.projectId != null) {
                                                val idx = projects.indexOfFirst { it.id == route.projectId }
                                                if (idx >= 0) {
                                                    projects[idx] = projects[idx].copy(
                                                        filesCount = projects[idx].filesCount + 1,
                                                        updatedLabel = strings.justNowLabel,
                                                        updatedLabelZh = strings.justNowLabel,
                                                    )
                                                }
                                            } else if (docTitle.isNotBlank() || docContent.isNotBlank()) {
                                                val snippet = if (docTitle.isNotBlank()) "[$docTitle]\n$docContent" else docContent
                                                promptText = if (promptText.isBlank()) snippet else "${promptText.trimEnd()}\n\n$snippet"
                                            }
                                            popRoute()
                                            showToast(strings.savedContentToast, null, null)
                                        },
                                    )
                                }
                            }
                        }

                        val navigationRailBlock: @Composable () -> Unit = {
                            OpuixNavigationRail(
                                items = navItems,
                                selectedIndex = currentTab,
                                onSelect = { targetIdx ->
                                    lastTabSwitchWasScrub = false
                                    scrubDraggedInGesture = false
                                    attachMenuOpen = false
                                    filterMenuOpen = false
                                    moreMenuOpen = false
                                    selectedProjectIds = emptySet()
                                    if (targetIdx == 0 && currentTab == 0 && backStack.size == 1) {
                                        recentsAutoFocusSearch = false
                                        recentsQuery = ""
                                        recentsPageOpen = !recentsPageOpen
                                    } else {
                                        recentsPageOpen = false
                                        recentsAutoFocusSearch = false
                                        popToHome(targetTab = targetIdx)
                                    }
                                },
                                onPrimaryActionClick = {
                                    if (currentTab == 1) {
                                        createProjectSheetOpen = true
                                    } else {
                                        startNewChat()
                                    }
                                },
                                primaryActionIcon = OpuixIcons.Add,
                                primaryActionDescription = if (currentTab == 1) strings.newProjectFab else strings.newChat,
                                showSearchAction = !isShortHeight,
                                searchActive = searchActive,
                                onSearchClick = {
                                    if (backStack.lastOrNull() != GalleryRoute.Home) {
                                        popToHome(targetTab = currentTab)
                                    }
                                    searchActive = !searchActive
                                },
                                searchDescription = strings.cdSearch,
                                onSettingsClick = {
                                    if (isExpandedWidth && isSettingsRoute(currentTopRoute)) {
                                        popAllSettings()
                                    } else {
                                        pushRoute(GalleryRoute.Settings)
                                    }
                                },
                                settingsDescription = strings.cdSettings,
                                settingsContent = {
                                    OpuixBrandMark(
                                        size = 26.dp,
                                        contentDescription = strings.cdSettings,
                                    )
                                },
                                tabLongPressActions = tabQuickActions,
                            )
                        }

                        // Adaptive Multi-Breakpoint Shell: Compact (<600dp), Medium (600..839dp), Expanded (>=840dp)
                        if (!isMediumWidth) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(OpuixTheme.colors.bg),
                            ) {
                                navHostBlock()
                            }
                        } else if (!isExpandedWidth) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(OpuixTheme.colors.bg),
                            ) {
                                navigationRailBlock()
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                ) {
                                    navHostBlock()
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(OpuixTheme.colors.bg),
                            ) {
                                navigationRailBlock()
                                AnimatedVisibility(
                                    visible = listPaneExpanded,
                                    enter = expandHorizontally(
                                        animationSpec = tween(220, easing = OpuixMotion.EaseEmphasizedDecelerate),
                                        expandFrom = Alignment.Start,
                                    ) + fadeIn(tween(180)),
                                    exit = shrinkHorizontally(
                                        animationSpec = tween(180, easing = OpuixMotion.EaseEmphasizedDecelerate),
                                        shrinkTowards = Alignment.Start,
                                    ) + fadeOut(tween(120)),
                                ) {
                                    val middlePaneShape = remember { RoundedCornerShape(24.dp) }
                                    Row(modifier = Modifier.fillMaxHeight()) {
                                        Box(
                                            modifier = Modifier
                                                .width(listPaneWidthDp)
                                                .fillMaxHeight()
                                                .statusBarsPadding()
                                                .navigationBarsPadding()
                                                .padding(vertical = 10.dp)
                                                .clip(middlePaneShape)
                                                .background(OpuixTheme.colors.surfaceSheet, middlePaneShape)
                                                .border(0.75.dp, OpuixTheme.colors.sheetTopHairline, middlePaneShape),
                                        ) {
                                            ExpandedMiddleListPane(
                                                currentTab = currentTab,
                                                recents = drawerRecents,
                                                activeRecentId = activeRecentId,
                                                recentFilter = drawerRecentFilter,
                                                filterMenuOpen = middleFilterMenuOpen,
                                                onToggleFilterMenu = { middleFilterMenuOpen = !middleFilterMenuOpen },
                                                onDismissFilterMenu = { middleFilterMenuOpen = false },
                                                onSelectFilter = { drawerRecentFilter = it },
                                                onCollapseSidebar = { listPaneExpanded = false },
                                                onOpenSearch = {
                                                    middleFilterMenuOpen = false
                                                    drawerSearchQuery = ""
                                                    drawerSearchActive = true
                                                },
                                                onSelectRecent = { recent ->
                                                    middleFilterMenuOpen = false
                                                    markRecentRead(recent.id)
                                                    activeRecentId = recent.id
                                                    val linkedCategory = recent.showcaseCategory
                                                    if (linkedCategory != null) {
                                                        pushRoute(GalleryRoute.ComponentShowcase(linkedCategory))
                                                    } else {
                                                        popToHome(targetTab = 0)
                                                        sendMessage(recent.displayTitle(strings.isZh))
                                                    }
                                                },
                                                onSelectTab = { targetTab ->
                                                    middleFilterMenuOpen = false
                                                    popToHome(targetTab)
                                                },
                                                onOpenExploreMedia = {
                                                    middleFilterMenuOpen = false
                                                    pushRoute(GalleryRoute.ExploreMediaGallery)
                                                },
                                                selectedCategory = selectedExpandedCategory,
                                                onSelectCategory = { cat ->
                                                    selectedExpandedCategory = cat
                                                    if (workspaceBackStack.lastOrNull() != GalleryRoute.Home || currentTab != 1) {
                                                        popToHome(targetTab = 1)
                                                    }
                                                },
                                                onCreateProject = { createProjectSheetOpen = true },
                                            )
                                        }
                                        // 13.dp draggable resize gutter (4x36.dp subtle pill handle + 48x72.dp hit area)
                                        Box(
                                            modifier = Modifier
                                                .width(13.dp)
                                                .fillMaxHeight()
                                                .zIndex(2f),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .requiredWidth(48.dp)
                                                    .height(72.dp)
                                                    .pointerInput(density) {
                                                        detectHorizontalDragGestures { change, dragAmount ->
                                                            change.consume()
                                                            val deltaDp = with(density) { dragAmount.toDp() }
                                                            listPaneWidthDp = (listPaneWidthDp + deltaDp).coerceIn(280.dp, 460.dp)
                                                        }
                                                    },
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(width = 4.dp, height = 36.dp)
                                                        .clip(OpuixTheme.shapes.pill)
                                                        .background(OpuixTheme.colors.borderStrong),
                                                )
                                            }
                                        }
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                ) {
                                    navHostBlock()
                                }
                            }
                        }

                        // Centered 900x631.dp Two-Pane Settings Modal on Expanded width (w >= 840.dp)
                        var lastModalDetailRoute by remember { mutableStateOf<GalleryRoute>(GalleryRoute.SettingsAppearance) }
                        val activeDetailRoute = when (currentTopRoute) {
                            GalleryRoute.SettingsAppearance,
                            GalleryRoute.SettingsCapabilities,
                            GalleryRoute.SettingsNavigation,
                            GalleryRoute.SettingsOverlays,
                            GalleryRoute.SettingsAbout,
                            GalleryRoute.SettingsLicenses,
                            -> currentTopRoute
                            else -> GalleryRoute.SettingsAppearance
                        }
                        if (expandedSettingsModalOpen) {
                            lastModalDetailRoute = activeDetailRoute
                        }
                        AnimatedVisibility(
                            visible = expandedSettingsModalOpen,
                            enter = fadeIn(tween(180)),
                            exit = fadeOut(tween(140)),
                        ) {
                            val modalColors = OpuixTheme.colors
                            val modalShape = remember { RoundedCornerShape(24.dp) }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(modalColors.scrim)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = { popAllSettings() },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(24.dp)
                                        .widthIn(max = 900.dp)
                                        .heightIn(max = 631.dp)
                                        .fillMaxSize()
                                        .shadow(
                                            elevation = 16.dp,
                                            shape = modalShape,
                                            ambientColor = modalColors.shadow,
                                            spotColor = modalColors.shadow,
                                        )
                                        .clip(modalShape)
                                        .background(modalColors.bg, modalShape)
                                        .border(0.75.dp, modalColors.borderSubtle, modalShape)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                            onClick = {},
                                        ),
                                ) {
                                    Row(modifier = Modifier.fillMaxSize()) {
                                        // Left 348.dp Settings master pane
                                        Box(
                                            modifier = Modifier
                                                .width(348.dp)
                                                .fillMaxHeight(),
                                        ) {
                                            SettingsPage(
                                                language = language,
                                                onLanguageChange = { language = it },
                                                onBack = { popAllSettings() },
                                                onOpenShowcaseHub = {
                                                    popAllSettings()
                                                    popToHome(targetTab = 1)
                                                },
                                                onOpenAppearance = { selectSettingsSubRouteInModal(GalleryRoute.SettingsAppearance) },
                                                onOpenCapabilities = { selectSettingsSubRouteInModal(GalleryRoute.SettingsCapabilities) },
                                                onOpenNavigation = { selectSettingsSubRouteInModal(GalleryRoute.SettingsNavigation) },
                                                onOpenOverlays = { selectSettingsSubRouteInModal(GalleryRoute.SettingsOverlays) },
                                                onOpenAbout = { selectSettingsSubRouteInModal(GalleryRoute.SettingsAbout) },
                                                onOpenLicenses = { selectSettingsSubRouteInModal(GalleryRoute.SettingsLicenses) },
                                                onOpenTypographyShowcase = {
                                                    popAllSettings()
                                                    pushRoute(GalleryRoute.ComponentShowcase(ShowcaseCategory.TypographySurfaces))
                                                },
                                                onShowToast = { msg -> showToast(msg, null, null) },
                                                onReset = resetDemoState,
                                                snackbarState = snackbarState,
                                                isMasterPane = true,
                                                activeSubRoute = lastModalDetailRoute,
                                            )
                                        }
                                        // 13.dp subtle center divider with 4x36.dp pill indicator
                                        Box(
                                            modifier = Modifier
                                                .width(13.dp)
                                                .fillMaxHeight()
                                                .background(modalColors.bg),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .width(0.75.dp)
                                                    .background(modalColors.divider),
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(width = 4.dp, height = 36.dp)
                                                    .clip(OpuixTheme.shapes.pill)
                                                    .background(modalColors.borderStrong),
                                            )
                                        }
                                        // Right weight(1f) live Settings detail pane
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight(),
                                        ) {
                                            AnimatedContent(
                                                targetState = lastModalDetailRoute,
                                                transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(110)) },
                                                label = "settingsModalDetail",
                                            ) { detailRoute ->
                                                when (detailRoute) {
                                                    GalleryRoute.SettingsCapabilities -> SettingsCapabilitiesPage(
                                                        toolAccess = toolAccess,
                                                        onToolAccessChange = { toolAccess = it },
                                                        capVisualizations = capVisualizations,
                                                        onCapVisualizationsChange = { capVisualizations = it },
                                                        capCodeExec = capCodeExec,
                                                        onCapCodeExecChange = { capCodeExec = it },
                                                        capNetwork = capNetwork,
                                                        onCapNetworkChange = { capNetwork = it },
                                                        onBack = { popAllSettings() },
                                                        snackbarState = snackbarState,
                                                        isEmbeddedPane = true,
                                                    )
                                                    GalleryRoute.SettingsNavigation -> SettingsNavigationPage(
                                                        navBarStyle = navBarStyle,
                                                        onNavBarStyleChange = { navBarStyle = it },
                                                        showNavLabels = showNavLabels,
                                                        onShowNavLabelsChange = { showNavLabels = it },
                                                        aospEffectsEnabled = aospEffectsEnabled,
                                                        onAospEffectsEnabledChange = { aospEffectsEnabled = it },
                                                        aospTransitionStyle = aospTransitionStyle,
                                                        onAospTransitionStyleChange = { aospTransitionStyle = it },
                                                        aospCornerClip = aospCornerClip,
                                                        onAospCornerClipChange = { aospCornerClip = it },
                                                        aospBackdropDim = aospBackdropDim,
                                                        onAospBackdropDimChange = { aospBackdropDim = it },
                                                        onBack = { popAllSettings() },
                                                        onOpenMotionLab = {
                                                            popAllSettings()
                                                            pushRoute(GalleryRoute.ComponentShowcase(ShowcaseCategory.MotionLab))
                                                        },
                                                        snackbarState = snackbarState,
                                                        isEmbeddedPane = true,
                                                    )
                                                    GalleryRoute.SettingsOverlays -> SettingsOverlaysPage(
                                                        onBack = { popAllSettings() },
                                                        onOpenDialog = { showDialog = true },
                                                        onOpenSheet = { showSheet = true },
                                                        onShowToast = { msg -> showToast(msg, strings.undoLabel) {} },
                                                        snackbarState = snackbarState,
                                                        isEmbeddedPane = true,
                                                    )
                                                    GalleryRoute.SettingsAbout -> SettingsAboutPage(
                                                        onBack = { popAllSettings() },
                                                        onOpenLicenses = { selectSettingsSubRouteInModal(GalleryRoute.SettingsLicenses) },
                                                        onShowToast = { msg -> showToast(msg, null, null) },
                                                        snackbarState = snackbarState,
                                                        isEmbeddedPane = true,
                                                    )
                                                    GalleryRoute.SettingsLicenses -> SettingsLicensesPage(
                                                        onBack = { popAllSettings() },
                                                        snackbarState = snackbarState,
                                                        isEmbeddedPane = true,
                                                    )
                                                    else -> SettingsAppearancePage(
                                                        language = language,
                                                        onLanguageChange = { language = it },
                                                        colorMode = colorMode,
                                                        onColorModeChange = { mode, origin -> applyColorMode(mode, origin) },
                                                        highContrast = highContrast,
                                                        onHighContrastChange = { highContrast = it },
                                                        monetEnabled = monetEnabled,
                                                        onMonetEnabledChange = { monetEnabled = it },
                                                        wallpaperColorSupported = wallpaperColorSupported,
                                                        monetKeyIndex = monetKeyIndex,
                                                        onMonetKeyIndexChange = { monetKeyIndex = it },
                                                        monetPaletteStyle = monetPaletteStyle,
                                                        onMonetPaletteStyleChange = { monetPaletteStyle = it },
                                                        monetColorSpec = monetColorSpec,
                                                        onMonetColorSpecChange = { monetColorSpec = it },
                                                        globalUiScale = globalUiScale,
                                                        onGlobalUiScaleChange = { globalUiScale = it },
                                                        aospEffectsEnabled = aospEffectsEnabled,
                                                        onAospEffectsEnabledChange = { aospEffectsEnabled = it },
                                                        aospTransitionStyle = aospTransitionStyle,
                                                        onAospTransitionStyleChange = { aospTransitionStyle = it },
                                                        aospCornerClip = aospCornerClip,
                                                        onAospCornerClipChange = { aospCornerClip = it },
                                                        aospBackdropDim = aospBackdropDim,
                                                        onAospBackdropDimChange = { aospBackdropDim = it },
                                                        responseFont = responseFont,
                                                        onResponseFontChange = { responseFont = it },
                                                        onBack = { popAllSettings() },
                                                        onOpenTypographyShowcase = {
                                                            popAllSettings()
                                                            pushRoute(GalleryRoute.ComponentShowcase(ShowcaseCategory.TypographySurfaces))
                                                        },
                                                        snackbarState = snackbarState,
                                                        isEmbeddedPane = true,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Persistent 3-View `#EFEFEF` Model / Effort / More Models Picker:
                        // - Tablet / Desktop (isMediumWidth && !isShortHeight): 340.dp Floating Card Popover
                        // - Compact Phone or Short Landscape: SuperBottomSheet with scrollable content
                        val sheetColors = OpuixTheme.colors
                        val sheetTitle = when (modelSheetView) {
                            ModelSheetView.Model -> strings.modelSheetTitle
                            ModelSheetView.Effort -> strings.effortTitle
                            ModelSheetView.MoreModels -> strings.moreModelsTitle
                        }
                        val modelPickerBody: @Composable () -> Unit = {
                            AnimatedContent(
                                targetState = modelSheetView,
                                transitionSpec = {
                                    val enteringSubView = targetState != ModelSheetView.Model
                                    val enter = if (enteringSubView) {
                                        slideInHorizontally(tween(150, easing = OpuixMotion.EaseOut)) { it / 7 } + fadeIn(tween(120))
                                    } else {
                                        slideInHorizontally(tween(150, easing = OpuixMotion.EaseOut)) { -it / 7 } + fadeIn(tween(120))
                                    }
                                    val exit = if (enteringSubView) {
                                        slideOutHorizontally(tween(110, easing = OpuixMotion.EaseExit)) { -it / 9 } + fadeOut(tween(80))
                                    } else {
                                        slideOutHorizontally(tween(110, easing = OpuixMotion.EaseExit)) { it / 9 } + fadeOut(tween(80))
                                    }
                                    (enter togetherWith exit) using SizeTransform(clip = true) { _, _ ->
                                        spring(dampingRatio = 0.94f, stiffness = 1100f)
                                    }
                                },
                                label = "modelSheetSubView",
                            ) { view ->
                                when (view) {
                                    ModelSheetView.Model -> ModelSheetMainContent(
                                        selectedModelId = selectedModelId,
                                        selectedEffort = selectedEffort,
                                        onSelectModel = {
                                            selectedModelId = it
                                            modelSheetOpen = false
                                        },
                                        onOpenEffort = { modelSheetView = ModelSheetView.Effort },
                                        onOpenMoreModels = { modelSheetView = ModelSheetView.MoreModels },
                                        onLearnMore = {
                                            modelSheetOpen = false
                                            pushRoute(GalleryRoute.SettingsAbout)
                                        },
                                    )
                                    ModelSheetView.Effort -> ModelSheetEffortContent(
                                        selectedEffort = selectedEffort,
                                        onSelectEffort = {
                                            selectedEffort = it
                                            modelSheetOpen = false
                                        },
                                    )
                                    ModelSheetView.MoreModels -> ModelSheetMoreModelsContent(
                                        selectedModelId = selectedModelId,
                                        onSelectModel = {
                                            selectedModelId = it
                                            modelSheetOpen = false
                                        },
                                    )
                                }
                            }
                        }

                        LaunchedEffect(modelSheetOpen, useFloatingModelPopover) {
                            if (useFloatingModelPopover && !modelSheetOpen) {
                                val changed = displayedModelId != selectedModelId || displayedEffort != selectedEffort
                                displayedModelId = selectedModelId
                                displayedEffort = selectedEffort
                                modelSheetView = ModelSheetView.Model
                                modelCollapseJob?.cancel()
                                if (!currentImeVisible && !composerFocused) {
                                    if (changed) {
                                        modelCollapseJob = coroutineScope.launch {
                                            delay(1050L)
                                            if (!modelSheetOpen && !currentImeVisible && !composerFocused) {
                                                composerExpandedPinned = false
                                            }
                                        }
                                    } else {
                                        composerExpandedPinned = false
                                    }
                                }
                            }
                        }

                        SuperBottomSheet(
                            visible = modelSheetOpen && !useFloatingModelPopover,
                            onDismissRequest = {
                                if (modelSheetView != ModelSheetView.Model) {
                                    modelSheetView = ModelSheetView.Model
                                } else {
                                    modelSheetOpen = false
                                }
                            },
                            title = sheetTitle,
                            containerColor = sheetColors.bg,
                            showDragHandle = false,
                            centerTitle = true,
                            topCornerShape = OpuixTheme.shapes.raisedSheetTop,
                            maxHeightFraction = 0.84f,
                            topClearance = 68.dp,
                            onExitComplete = {
                                val changed = displayedModelId != selectedModelId || displayedEffort != selectedEffort
                                displayedModelId = selectedModelId
                                displayedEffort = selectedEffort
                                modelSheetView = ModelSheetView.Model
                                modelCollapseJob?.cancel()
                                if (!currentImeVisible && !composerFocused) {
                                    if (changed) {
                                        modelCollapseJob = coroutineScope.launch {
                                            // ~250ms model/effort chip morph + ~800ms readable hold before collapsing to 1 row
                                            delay(1050L)
                                            if (!modelSheetOpen && !currentImeVisible && !composerFocused) {
                                                composerExpandedPinned = false
                                            }
                                        }
                                    } else {
                                        composerExpandedPinned = false
                                    }
                                }
                            },
                            headerLeading = {
                                val isSubView = modelSheetView != ModelSheetView.Model
                                CircularIconButton(
                                    icon = if (isSubView) OpuixIcons.ArrowBack else OpuixIcons.Close,
                                    contentDescription = if (isSubView) strings.cdGoBack else strings.closeBtn,
                                    onClick = {
                                        if (isSubView) {
                                            modelSheetView = ModelSheetView.Model
                                        } else {
                                            modelSheetOpen = false
                                        }
                                    },
                                    backgroundColor = Color.Transparent,
                                    iconTint = sheetColors.textPrimary,
                                    modifier = Modifier.size(40.dp),
                                )
                            },
                        ) {
                            modelPickerBody()
                        }

                        // Tablet / Desktop 340.dp Floating Model Picker Popover
                        AnimatedVisibility(
                            visible = useFloatingModelPopover && modelSheetOpen,
                            enter = fadeIn(tween(150)) + scaleIn(
                                animationSpec = tween(180, easing = OpuixMotion.EaseEmphasizedDecelerate),
                                initialScale = 0.94f,
                                transformOrigin = TransformOrigin(0.5f, 1f),
                            ),
                            exit = fadeOut(tween(120)) + scaleOut(
                                animationSpec = tween(120),
                                targetScale = 0.96f,
                                transformOrigin = TransformOrigin(0.5f, 1f),
                            ),
                        ) {
                            val popoverShape = remember { RoundedCornerShape(20.dp) }
                            val workspaceStartInset = if (isExpandedWidth) {
                                80.dp + if (listPaneExpanded) listPaneWidthDp + 13.dp else 0.dp
                            } else {
                                80.dp
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = if (sheetColors.isDark) 0.24f else 0.10f))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = { modelSheetOpen = false },
                                    ),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(start = workspaceStartInset)
                                        .navigationBarsPadding()
                                        .imePadding()
                                        .padding(bottom = 112.dp, start = 16.dp, end = 16.dp),
                                    contentAlignment = Alignment.BottomCenter,
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .width(340.dp)
                                            .heightIn(max = 520.dp)
                                            .shadow(
                                                elevation = if (sheetColors.isDark) 12.dp else 16.dp,
                                                shape = popoverShape,
                                                ambientColor = sheetColors.shadow,
                                                spotColor = sheetColors.shadow,
                                            )
                                            .clip(popoverShape)
                                            .background(sheetColors.bg, popoverShape)
                                            .border(1.dp, sheetColors.borderSubtle, popoverShape)
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null,
                                                onClick = {},
                                            )
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                    ) {
                                        val isSubView = modelSheetView != ModelSheetView.Model
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 12.dp),
                                        ) {
                                            CircularIconButton(
                                                icon = if (isSubView) OpuixIcons.ArrowBack else OpuixIcons.Close,
                                                contentDescription = if (isSubView) strings.cdGoBack else strings.closeBtn,
                                                onClick = {
                                                    if (isSubView) {
                                                        modelSheetView = ModelSheetView.Model
                                                    } else {
                                                        modelSheetOpen = false
                                                    }
                                                },
                                                backgroundColor = Color.Transparent,
                                                iconTint = sheetColors.textPrimary,
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .align(Alignment.CenterStart),
                                            )
                                            Text(
                                                text = sheetTitle,
                                                style = OpuixTheme.typography.headline,
                                                color = sheetColors.textPrimary,
                                                modifier = Modifier.align(Alignment.Center),
                                            )
                                        }
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f, fill = false),
                                        ) {
                                            modelPickerBody()
                                        }
                                    }
                                }
                            }
                        }

                        // Active Chat Rename / Delete / Share / Conversation Outline modals
                        val currentChatTitleForRename = customChatTitle?.takeIf { it.isNotBlank() }
                            ?: chatMessages.firstOrNull { it.isUser }?.text?.replace('\n', ' ')?.trim().orEmpty()
                        SuperInputDialog(
                            visible = renameDialogOpen,
                            onDismissRequest = { renameDialogOpen = false },
                            title = strings.renameChatTitle,
                            value = renameDraft,
                            onValueChange = { renameDraft = it },
                            placeholder = strings.renameChatPlaceholder,
                            confirmText = strings.saveBtn,
                            dismissText = strings.cancelBtn,
                            confirmEnabled = renameDraft.trim().isNotEmpty() && renameDraft.trim() != currentChatTitleForRename,
                            singleLine = true,
                            autoSelectAllOnOpen = true,
                            onConfirm = {
                                val trimmed = renameDraft.trim()
                                if (trimmed.isNotEmpty()) {
                                    customChatTitle = trimmed
                                    activeRecentId?.let { rid ->
                                        val rIdx = drawerRecents.indexOfFirst { it.id == rid }
                                        if (rIdx >= 0) {
                                            drawerRecents[rIdx] = drawerRecents[rIdx].copy(
                                                titleEn = trimmed,
                                                titleZh = trimmed,
                                            )
                                        }
                                    }
                                    renameDialogOpen = false
                                    showToast(strings.chatRenamedToast, null, null)
                                }
                            },
                        )

                        SuperDialog(
                            visible = deleteChatDialogOpen,
                            onDismissRequest = { deleteChatDialogOpen = false },
                            title = strings.deleteChatTitle,
                            description = strings.deleteChatDesc,
                            confirmText = strings.cdDelete,
                            dismissText = strings.cancelBtn,
                            destructive = true,
                            equalWidthActions = true,
                            onConfirm = {
                                deleteChatDialogOpen = false
                                stopStreaming()
                                chatMessages.clear()
                                customChatTitle = null
                                activeChatPinned = false
                                activeRecentId = null
                                findInChatActive = false
                                findInChatQuery = ""
                                homeGreetingIdx = pickNextRandomGreeting(strings, homeGreetingIdx)
                                showToast(strings.chatDeletedToast, null, null)
                            },
                        )

                        SuperBottomSheet(
                            visible = shareSheetOpen,
                            onDismissRequest = { shareSheetOpen = false },
                            title = strings.shareSheetTitle,
                            description = strings.shareSheetDesc,
                            primaryActionText = strings.shareCopyTranscript,
                            onPrimaryAction = {
                                val transcript = chatMessages.joinToString("\n\n") { m ->
                                    val speaker = if (m.isUser) strings.youLabel else m.meta
                                    "$speaker:\n${m.text.replace("**", "")}"
                                }
                                clipboardManager.setText(AnnotatedString(transcript))
                                shareSheetOpen = false
                                showToast(strings.chatActionSharedToast, null, null)
                            },
                            secondaryActionText = strings.closeBtn,
                        )

                        SuperBottomSheet(
                            visible = outlineSheetOpen,
                            onDismissRequest = { outlineSheetOpen = false },
                            title = strings.chatMenuOutline,
                            secondaryActionText = strings.closeBtn,
                        ) {
                            val userTurns = chatMessages.filter { it.isUser }
                            if (userTurns.isEmpty()) {
                                Text(
                                    text = strings.outlineEmpty,
                                    style = OpuixTheme.typography.bodyMedium,
                                    color = OpuixTheme.colors.textTertiary,
                                )
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 320.dp)
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    userTurns.forEachIndexed { turnIdx, turn ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(OpuixTheme.colors.surfaceAlt)
                                                .clickable {
                                                    outlineSheetOpen = false
                                                    findInChatQuery = turn.text.take(24)
                                                    findInChatActive = true
                                                }
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            Text(
                                                text = "${turnIdx + 1}.",
                                                style = OpuixTheme.typography.bodySmall.copy(fontWeight = OpuixFontWeights.SemiBold),
                                                color = OpuixTheme.colors.textTertiary,
                                            )
                                            Text(
                                                text = turn.text.replace('\n', ' '),
                                                style = OpuixTheme.typography.bodyMedium,
                                                color = OpuixTheme.colors.textPrimary,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Shared global overlays
                        SuperDialog(
                            visible = showDialog,
                            onDismissRequest = { showDialog = false },
                            title = strings.dialogRefreshTitle,
                            description = strings.dialogRefreshDesc,
                            confirmText = strings.applyBtn,
                            dismissText = strings.cancelBtn,
                            onConfirm = {
                                showDialog = false
                                showToast(strings.tokensVerifiedToast, null, null)
                            },
                        )

                        SuperBottomSheet(
                            visible = showSheet,
                            onDismissRequest = { showSheet = false },
                            title = strings.sheetDemoTitle,
                            description = strings.sheetDemoDesc,
                            primaryActionText = strings.doneBtn,
                            onPrimaryAction = {
                                showSheet = false
                                showToast(strings.sheetConfirmedToast, null, null)
                            },
                            secondaryActionText = strings.cancelBtn,
                        )

                        SuperBottomSheet(
                            visible = createProjectSheetOpen,
                            onDismissRequest = {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                                createProjectSheetOpen = false
                            },
                            title = strings.createNewProject,
                            description = strings.createProjectDesc,
                            scrollableContent = true,
                            primaryActionText = strings.createNewProject,
                            onPrimaryAction = {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                                val name = newProjectName.trim().ifEmpty { "${strings.workspaceDefaultPrefix} ${projects.size + 1}" }
                                val summary = newProjectSummary.trim().ifEmpty { strings.workspaceDefaultSummary }
                                projects.add(
                                    0,
                                    ProjectItem(
                                        id = "proj-custom-${projects.size + 1}",
                                        name = name,
                                        summary = summary,
                                        pinned = true,
                                        active = true,
                                        updatedOrder = 0,
                                        tag = strings.newTag,
                                        tone = StatusTone.Success,
                                        updatedLabel = strings.justNowLabel,
                                        shortTime = strings.shortNowLabel,
                                        filesCount = 1,
                                    ),
                                )
                                newProjectName = ""
                                newProjectSummary = ""
                                createProjectSheetOpen = false
                                popToHome(targetTab = 1)
                                showToast(name, null, null)
                            },
                            secondaryActionText = strings.cancelBtn,
                            onSecondaryAction = {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                                newProjectName = ""
                                newProjectSummary = ""
                                createProjectSheetOpen = false
                            },
                        ) {
                            TextField(
                                value = newProjectName,
                                onValueChange = { newProjectName = it },
                                label = strings.projectNameLabel,
                                placeholder = strings.projectNamePlaceholder,
                                clearable = true,
                            )
                            Spacer(Modifier.height(10.dp))
                            TextField(
                                value = newProjectSummary,
                                onValueChange = { newProjectSummary = it },
                                label = strings.projectSummaryLabel,
                                placeholder = strings.projectSummaryPlaceholder,
                            )
                        }

                        var displayedSelectText by remember { mutableStateOf("") }
                        if (selectTextSheetContent != null) {
                            displayedSelectText = selectTextSheetContent.orEmpty()
                        }
                        SuperBottomSheet(
                            visible = selectTextSheetContent != null,
                            onDismissRequest = { selectTextSheetContent = null },
                            title = strings.chatActionSelectText,
                            showDragHandle = false,
                            heroTopRadius = true,
                            centerTitle = true,
                            maxHeightFraction = 0.93f,
                            topClearance = 14.dp,
                            fillMaxHeight = true,
                            scrollableContent = true,
                            headerLeading = {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(OpuixTheme.shapes.circle)
                                        .clickable(
                                            role = Role.Button,
                                            onClick = { selectTextSheetContent = null },
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = OpuixIcons.Close,
                                        contentDescription = strings.closeBtn,
                                        size = 18.dp,
                                        tint = OpuixTheme.colors.textPrimary,
                                    )
                                }
                            },
                        ) {
                            val sheetColors = OpuixTheme.colors
                            val selectColors = remember(sheetColors.isDark) {
                                TextSelectionColors(
                                    handleColor = Color(0xFF1D78DF),
                                    backgroundColor = Color(0xFFB9D5ED).copy(
                                        alpha = if (sheetColors.isDark) 0.38f else 0.78f,
                                    ),
                                )
                            }
                            CompositionLocalProvider(LocalTextSelectionColors provides selectColors) {
                                SelectionContainer {
                                    Text(
                                        text = displayedSelectText,
                                        style = OpuixTheme.typography.bodyLarge.copy(
                                            fontSize = 16.sp,
                                            lineHeight = 24.sp,
                                        ),
                                        color = sheetColors.textPrimary,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp, bottom = 32.dp),
                                    )
                                }
                            }
                        }

                        var displayedIconDetail by remember { mutableStateOf<Pair<String, ImageVector>?>(null) }
                        if (selectedIconDetail != null) {
                            displayedIconDetail = selectedIconDetail
                        }
                        SuperBottomSheet(
                            visible = selectedIconDetail != null,
                            onDismissRequest = { selectedIconDetail = null },
                            title = displayedIconDetail?.first ?: "",
                            description = if (displayedIconDetail != null) "OpuixIcons.${displayedIconDetail?.first} · 24dp" else null,
                            primaryActionText = strings.copySymbolName,
                            onPrimaryAction = {
                                displayedIconDetail?.let { (iconName, _) ->
                                    clipboardManager.setText(AnnotatedString("OpuixIcons.$iconName"))
                                }
                                selectedIconDetail = null
                            },
                            secondaryActionText = strings.closeBtn,
                            onExitComplete = {
                                if (selectedIconDetail == null) {
                                    displayedIconDetail = null
                                }
                            },
                        ) {
                            displayedIconDetail?.let { (name, icon) ->
                                val pairName = if (name.endsWith("Filled") || name.endsWith("_filled")) {
                                    name.removeSuffix("Filled").removeSuffix("_filled")
                                } else {
                                    "${name}_filled"
                                }
                                val paired = OpuixIcons.AllCatalog.firstOrNull { it.first == pairName }
                                val colors = OpuixTheme.colors
                                val isFilled = name.endsWith("Filled") || name.endsWith("_filled")
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(OpuixTheme.shapes.sm)
                                            .background(colors.surfaceAlt)
                                            .border(1.dp, colors.borderSubtle, OpuixTheme.shapes.sm)
                                            .padding(vertical = 18.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(icon, size = 34.dp, tint = colors.textPrimary)
                                        Tag(if (isFilled) strings.iconFilledTag else strings.iconOutlineTag, tone = StatusTone.Info)
                                    }
                                    if (paired != null) {
                                        val pairedFilled = paired.first.endsWith("Filled") || paired.first.endsWith("_filled")
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(OpuixTheme.shapes.sm)
                                                .background(colors.surfaceAlt)
                                                .border(1.dp, colors.borderSubtle, OpuixTheme.shapes.sm)
                                                .padding(vertical = 18.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Icon(paired.second, size = 34.dp, tint = colors.textPrimary)
                                            Tag(if (pairedFilled) strings.iconFilledTag else strings.iconOutlineTag, tone = StatusTone.Accent)
                                        }
                                    }
                                }
                            }
                        }

                        var displayedThinkingMsg by remember { mutableStateOf<ChatMessage?>(null) }
                        if (selectedThinkingMessage != null) {
                            displayedThinkingMsg = selectedThinkingMessage
                        }
                        SuperBottomSheet(
                            visible = selectedThinkingMessage != null,
                            onDismissRequest = { selectedThinkingMessage = null },
                            title = strings.thinkingSheetTitle,
                            description = displayedThinkingMsg?.thinkingSummary,
                            scrollableContent = true,
                            primaryActionText = strings.doneBtn,
                            onPrimaryAction = { selectedThinkingMessage = null },
                            onExitComplete = {
                                if (selectedThinkingMessage == null) {
                                    displayedThinkingMsg = null
                                }
                            },
                        ) {
                            displayedThinkingMsg?.let { thinkingDetail ->
                                Text(
                                    text = thinkingDetail.thinkingDetails,
                                    style = OpuixTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                    color = OpuixTheme.colors.textSecondary,
                                )
                            }
                        }

                        var displayedMediaDetail by remember { mutableStateOf<GalleryMediaSlideItem?>(null) }
                        if (selectedMediaDetail != null) {
                            displayedMediaDetail = selectedMediaDetail
                        }
                        SuperBottomSheet(
                            visible = selectedMediaDetail != null,
                            onDismissRequest = { selectedMediaDetail = null },
                            title = displayedMediaDetail?.displayTitle(strings.isZh) ?: "",
                            description = displayedMediaDetail?.let { media ->
                                "${strings.exploreMediaDetailPresetPrefix} OpuixCardArtworkPreset.${media.preset.name}"
                            },
                            primaryActionText = strings.exploreMediaCopyPreset,
                            onPrimaryAction = {
                                displayedMediaDetail?.let { media ->
                                    clipboardManager.setText(AnnotatedString("OpuixCardArtworkPreset.${media.preset.name}"))
                                }
                                selectedMediaDetail = null
                            },
                            secondaryActionText = strings.closeBtn,
                            onExitComplete = {
                                if (selectedMediaDetail == null) {
                                    displayedMediaDetail = null
                                }
                            },
                        ) {
                            displayedMediaDetail?.let { mediaDetail ->
                                OpuixLargeMediaCard(
                                    title = mediaDetail.displayTitle(strings.isZh),
                                    subtitle = mediaDetail.displaySubtitle(strings.isZh),
                                    preset = mediaDetail.preset,
                                    modifier = Modifier.fillMaxWidth(),
                                    badge = mediaDetail.displayBadge(strings.isZh),
                                    metaText = mediaDetail.displayMeta(strings.isZh),
                                    leadingIcon = mediaDetail.icon,
                                    bannerHeight = 164.dp,
                                )
                            }
                        }
                    }

                    // Bottom-anchored in-place Drawer Search overlay rendered strictly ABOVE DepthNavigationDrawer!
                    AnimatedVisibility(
                        visible = drawerSearchActive,
                        enter = fadeIn(tween(180)),
                        exit = fadeOut(tween(140)),
                    ) {
                        DrawerSearchOverlay(
                            query = drawerSearchQuery,
                            onQueryChange = { drawerSearchQuery = it },
                            recentItems = drawerRecents.toList(),
                            onPickRecent = { picked ->
                                drawerSearchActive = false
                                drawerOpen = false
                                markRecentRead(picked.id)
                                activeRecentId = picked.id
                                val linkedCategory = picked.showcaseCategory
                                if (linkedCategory != null) {
                                    pushRoute(GalleryRoute.ComponentShowcase(linkedCategory))
                                } else {
                                    popToHome(targetTab = 0)
                                    sendMessage(picked.displayTitle(strings.isZh))
                                }
                            },
                            onClose = { drawerSearchActive = false },
                        )
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun ModelPlanPill(label: String) {
    val colors = OpuixTheme.colors
    val pillBg = if (colors.isDark) Color(0xFF142A48) else Color(0xFFEAF2FD)
    val pillText = if (colors.isDark) Color(0xFF83B8F7) else Color(0xFF1A62C4)
    Box(
        modifier = Modifier
            .clip(OpuixTheme.shapes.pill)
            .background(pillBg, OpuixTheme.shapes.pill)
            .padding(horizontal = 9.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = OpuixTheme.typography.caption.copy(fontWeight = OpuixFontWeights.Emphasized),
            color = pillText,
        )
    }
}

@Composable
private fun ModelOptionRow(
    model: OpuixModelOption,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val selectedBlue = if (colors.isDark) colors.interactive else Color(0xFF1D569E)
    val titleColor = if (selected) selectedBlue else colors.textPrimary
    val subColor = if (selected) selectedBlue.copy(alpha = 0.85f) else colors.textTertiary
    val desc = if (s.isZh) model.descZh else model.descEn
    val isSingleLine = desc.isBlank()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isSingleLine) Modifier.heightIn(min = 56.dp) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = if (isSingleLine) 12.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = model.name,
                    style = OpuixTheme.typography.bodyLarge.copy(fontWeight = OpuixFontWeights.Emphasized),
                    color = titleColor,
                )
                if (model.badge != null) {
                    ModelPlanPill(model.badge)
                }
            }
            if (!isSingleLine) {
                Text(
                    text = desc,
                    style = OpuixTheme.typography.bodySmall,
                    color = subColor,
                )
            }
        }
        AnimatedCheckmark(
            checked = selected,
            size = 20.dp,
            color = selectedBlue,
        )
    }
}

@Composable
private fun ModelSheetMainContent(
    selectedModelId: String,
    selectedEffort: OpuixEffort,
    onSelectModel: (String) -> Unit,
    onOpenEffort: () -> Unit,
    onOpenMoreModels: () -> Unit,
    onLearnMore: () -> Unit,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val cardShape = remember { RoundedCornerShape(16.dp) }
    val selectedBlue = if (colors.isDark) colors.interactive else Color(0xFF1D569E)
    val activeLegacyModel = remember(selectedModelId) {
        MoreOpuixModels.firstOrNull { it.id == selectedModelId }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(colors.surface, cardShape),
        ) {
            DefaultOpuixModels.forEachIndexed { idx, model ->
                ModelOptionRow(
                    model = model,
                    selected = model.id == selectedModelId,
                    onClick = { onSelectModel(model.id) },
                )
                if (idx != DefaultOpuixModels.lastIndex) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(colors.divider),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = s.modelFootnote,
                style = OpuixTheme.typography.caption,
                color = colors.textTertiary,
                modifier = Modifier.weight(1f, fill = false),
            )
            Text(
                text = s.learnMore,
                style = OpuixTheme.typography.caption.copy(textDecoration = TextDecoration.Underline),
                color = selectedBlue,
                modifier = Modifier.clickable(onClick = onLearnMore),
            )
        }

        // Standalone Effort row -> switches in-place to Effort sub-view
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(colors.surface, cardShape)
                .clickable(onClick = onOpenEffort)
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = s.effortTitle,
                style = OpuixTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                color = colors.textPrimary,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = if (s.isZh) selectedEffort.labelZh else selectedEffort.labelEn,
                    style = OpuixTheme.typography.bodyMedium,
                    color = colors.textTertiary,
                )
                Icon(OpuixIcons.CaretRight, size = 18.dp, tint = colors.textTertiary)
            }
        }

        // Standalone More models row -> expands in-place to More models sub-view
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(colors.surface, cardShape)
                .clickable(onClick = onOpenMoreModels)
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = s.moreModelsTitle,
                style = OpuixTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                color = colors.textPrimary,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (activeLegacyModel != null) {
                    Text(
                        text = activeLegacyModel.shortName,
                        style = OpuixTheme.typography.bodyMedium,
                        color = selectedBlue,
                    )
                }
                Icon(OpuixIcons.CaretRight, size = 18.dp, tint = colors.textTertiary)
            }
        }
    }
}

@Composable
private fun ModelSheetEffortContent(
    selectedEffort: OpuixEffort,
    onSelectEffort: (OpuixEffort) -> Unit,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val cardShape = remember { RoundedCornerShape(16.dp) }
    val selectedBlue = if (colors.isDark) colors.interactive else Color(0xFF1D569E)
    val recommendedBg = if (colors.isDark) Color(0xFF2B2B29) else Color(0xFFEFEFEF)
    val amberBg = if (colors.isDark) Color(0xFF3B2D14) else Color(0xFFFDF3DF)
    val amberFg = if (colors.isDark) Color(0xFFF2B84B) else Color(0xFF8A5A10)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(colors.surface, cardShape),
        ) {
            OpuixEffort.entries.forEachIndexed { idx, effort ->
                val isSelected = effort == selectedEffort
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 58.dp)
                        .clickable { onSelectEffort(effort) }
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = if (s.isZh) effort.labelZh else effort.labelEn,
                            style = OpuixTheme.typography.bodyLarge.copy(
                                fontSize = 16.sp,
                                fontWeight = if (isSelected) OpuixFontWeights.Emphasized else OpuixFontWeights.Regular,
                            ),
                            color = if (isSelected) selectedBlue else colors.textPrimary,
                        )
                        when (effort) {
                            OpuixEffort.Medium -> Box(
                                modifier = Modifier
                                    .clip(OpuixTheme.shapes.pill)
                                    .background(recommendedBg, OpuixTheme.shapes.pill)
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = s.effortRecommended,
                                    style = OpuixTheme.typography.caption.copy(fontWeight = OpuixFontWeights.Emphasized),
                                    color = colors.textSecondary,
                                )
                            }
                            OpuixEffort.Max -> Row(
                                modifier = Modifier
                                    .clip(OpuixTheme.shapes.pill)
                                    .background(amberBg, OpuixTheme.shapes.pill)
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(OpuixIcons.Warning, size = 14.dp, tint = amberFg)
                                Text(
                                    text = s.effortMaxWarning,
                                    style = OpuixTheme.typography.caption.copy(fontWeight = OpuixFontWeights.Emphasized),
                                    color = amberFg,
                                )
                            }
                            else -> Unit
                        }
                    }
                    AnimatedCheckmark(
                        checked = isSelected,
                        size = 20.dp,
                        color = selectedBlue,
                    )
                }
                if (idx != OpuixEffort.entries.lastIndex) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(colors.divider),
                    )
                }
            }
        }

        Text(
            text = s.effortFootnote,
            style = OpuixTheme.typography.caption,
            color = colors.textTertiary,
            modifier = Modifier.padding(horizontal = 6.dp),
        )
    }
}

@Composable
private fun ModelSheetMoreModelsContent(
    selectedModelId: String,
    onSelectModel: (String) -> Unit,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val cardShape = remember { RoundedCornerShape(16.dp) }
    val moreScrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 640.dp)
            .opuixScrollEdgeFade(
                scrollState = moreScrollState,
                topFadeHeight = 20.dp,
                bottomFadeHeight = 28.dp,
            )
            .verticalScroll(moreScrollState),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(colors.surface, cardShape),
        ) {
            MoreOpuixModels.forEachIndexed { idx, model ->
                ModelOptionRow(
                    model = model,
                    selected = model.id == selectedModelId,
                    onClick = { onSelectModel(model.id) },
                )
                if (idx != MoreOpuixModels.lastIndex) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(colors.divider),
                    )
                }
            }
        }
        Text(
            text = s.moreModelsFootnote,
            style = OpuixTheme.typography.caption,
            color = colors.textTertiary,
            modifier = Modifier.padding(horizontal = 6.dp),
        )
    }
}

/**
 * Left Drawer with long-press multi-select and calibrated 1:1 text/icon rhythm:
 * - Top header (`52.dp`) crossfading between serif `Opuix` wordmark and multi-select action bar
 * - `Recents` header with trailing Filter (`FilterLines`) popover (fades out while selecting)
 * - Long-pressable `47.dp` text-only Recents rows sliding in `18.dp` checkboxes from `x = 24.dp` clip boundary
 * - Borderless `More` section with 3 crisp rows (`18.dp` icon + `20.dp` gap + `15.5.sp` Regular label)
 * - Bottom dock: `[ 44dp Settings | 44dp Search pill | 44dp #141613 New Chat ]`
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerPanelContent(
    recents: List<DrawerRecentItem>,
    activeRecentId: String?,
    selectedIds: Set<String>,
    selectionMoreOpen: Boolean,
    recentFilter: DrawerRecentFilter,
    filterMenuOpen: Boolean,
    isShortHeight: Boolean = false,
    applySystemBarsPadding: Boolean = false,
    onToggleFilterMenu: () -> Unit,
    onDismissFilterMenu: () -> Unit,
    onSelectFilter: (DrawerRecentFilter) -> Unit,
    onToggleSelectRecent: (String) -> Unit,
    onClearSelection: () -> Unit,
    onToggleSelectionMore: () -> Unit,
    onDismissSelectionMore: () -> Unit,
    onArchiveSelected: () -> Unit,
    onDeleteSelected: () -> Unit,
    onTogglePinSelected: () -> Unit,
    onToggleUnreadSelected: () -> Unit,
    onSelectAllVisible: (Set<String>) -> Unit,
    onOpenSearch: () -> Unit,
    onSelectRecent: (DrawerRecentItem) -> Unit,
    onSelectTab: (Int) -> Unit,
    onOpenExploreMedia: () -> Unit,
    onOpenSettings: () -> Unit,
    onCloseDrawer: () -> Unit = {},
    onNewChat: () -> Unit,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val isSelecting = selectedIds.isNotEmpty()
    var lastSelectedCount by remember { mutableIntStateOf(1) }
    if (selectedIds.isNotEmpty()) lastSelectedCount = selectedIds.size
    var drawerRefreshing by remember { mutableStateOf(false) }

    val drawerSurface = if (colors.isDark) Color(0xFF111111) else Color(0xFFF3F3F3)
    val activeRowPill = if (colors.isDark) Color(0xFF262626) else Color(0xFFE6E6E6)
    val dockButtonBg = if (colors.isDark) Color(0xFF343434) else Color.White
    val unreadBlue = Color(0xFF1D7CF4)

    val rowShape = remember { RoundedCornerShape(12.dp) }
    val checkboxShape = remember { RoundedCornerShape(5.dp) }
    val checkboxBlue = if (colors.isDark) Color(0xFF4C8FD6) else Color(0xFF3175BE)
    val checkboxBorder = if (colors.isDark) colors.borderStrong else Color(0xFF8C8E8B)

    val selectProgress by animateFloatAsState(
        targetValue = if (isSelecting) 1f else 0f,
        animationSpec = tween(220, easing = OpuixMotion.EaseEmphasizedDecelerate),
        label = "drawerSelectProgress",
    )
    val filterIconAlpha by animateFloatAsState(
        targetValue = if (isSelecting) 0f else 1f,
        animationSpec = tween(180),
        label = "drawerFilterFade",
    )

    val drawerFilterOptions = remember(s) {
        listOf(
            DropdownOption(s.drawerFilterAll, icon = OpuixIcons.Chats),
            DropdownOption(s.drawerFilterPinned, icon = OpuixIcons.Pin),
            DropdownOption(s.drawerFilterWorking, icon = OpuixIcons.Play),
            DropdownOption(s.drawerFilterNeedsInput, icon = OpuixIcons.Chat),
            DropdownOption(s.drawerFilterArchived, icon = OpuixIcons.Archive, dividerBefore = true),
        )
    }

    val filteredRecents = remember(recents.toList(), recentFilter) {
        when (recentFilter) {
            DrawerRecentFilter.All -> recents.filter { !it.archived }
            DrawerRecentFilter.Pinned -> recents.filter { it.pinned && !it.archived }
            DrawerRecentFilter.Working -> recents.filter { it.working && !it.archived }
            DrawerRecentFilter.NeedsInput -> recents.filter { it.needsInput && !it.archived }
            DrawerRecentFilter.Archived -> recents.filter { it.archived }
        }
    }

    val allSelectedPinned = remember(recents.toList(), selectedIds) {
        val picked = recents.filter { it.id in selectedIds }
        picked.isNotEmpty() && picked.all { it.pinned }
    }
    val allSelectedUnread = remember(recents.toList(), selectedIds) {
        val picked = recents.filter { it.id in selectedIds }
        picked.isNotEmpty() && picked.all { it.unread }
    }
    val selectionMoreOptions = remember(s, allSelectedPinned, allSelectedUnread) {
        listOf(
            DropdownOption(
                label = if (allSelectedUnread) s.drawerMarkRead else s.drawerMarkUnread,
                icon = OpuixIcons.Chat,
            ),
            DropdownOption(
                label = if (allSelectedPinned) s.cdUnpin else s.cdPin,
                icon = if (allSelectedPinned) OpuixIcons.Pin else OpuixIcons.PinFilled,
            ),
            DropdownOption(
                label = s.drawerSelectAll,
                icon = OpuixIcons.Check,
            ),
        )
    }

    val activeFilterLabel = when (recentFilter) {
        DrawerRecentFilter.All -> null
        DrawerRecentFilter.Pinned -> s.drawerFilterPinned
        DrawerRecentFilter.Working -> s.drawerFilterWorking
        DrawerRecentFilter.NeedsInput -> s.drawerFilterNeedsInput
        DrawerRecentFilter.Archived -> s.drawerFilterArchived
    }

    val headerHeight = if (isShortHeight) 44.dp else 52.dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(drawerSurface)
            .then(
                if (applySystemBarsPadding) {
                    Modifier.statusBarsPadding().navigationBarsPadding()
                } else {
                    Modifier
                },
            )
            .padding(
                top = if (isShortHeight) 4.dp else 8.dp,
                bottom = if (isShortHeight) 6.dp else 10.dp,
            ),
    ) {
        // Top Header (44.dp in short landscape, 52.dp normal): crossfade between "Opuix" wordmark and Multi-Select bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(headerHeight),
            contentAlignment = Alignment.CenterStart,
        ) {
            AnimatedContent(
                targetState = isSelecting,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                label = "drawerTopHeader",
            ) { selecting ->
                if (!selecting) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(headerHeight)
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(role = Role.Button, onClick = onCloseDrawer)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = "Opuix",
                                style = OpuixTheme.typography.drawerWordmark,
                                color = colors.textPrimary,
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(44.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(OpuixTheme.shapes.circle)
                                .background(colors.surface, OpuixTheme.shapes.circle)
                                .clickable(role = Role.Button, onClick = onClearSelection),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = OpuixIcons.Close,
                                contentDescription = s.closeBtn,
                                size = 16.dp,
                                tint = colors.textPrimary,
                            )
                        }
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "$lastSelectedCount",
                                style = OpuixTheme.typography.bodyLarge.copy(
                                    fontSize = 16.sp,
                                    fontWeight = OpuixFontWeights.SemiBold,
                                ),
                                color = colors.textPrimary,
                                maxLines = 1,
                            )
                        }
                        Box {
                            ConnectedIconButtonGroup(
                                actions = listOf(
                                    ConnectedIconButtonAction(
                                        icon = OpuixIcons.Archive,
                                        contentDescription = s.cdArchive,
                                        onClick = onArchiveSelected,
                                    ),
                                    ConnectedIconButtonAction(
                                        icon = OpuixIcons.Trash,
                                        contentDescription = s.cdDelete,
                                        iconTint = colors.error,
                                        onClick = onDeleteSelected,
                                    ),
                                    ConnectedIconButtonAction(
                                        icon = OpuixIcons.MoreVertical,
                                        contentDescription = s.cdMoreOptions,
                                        active = selectionMoreOpen,
                                        onClick = onToggleSelectionMore,
                                    ),
                                ),
                                backgroundColor = colors.surface,
                            )
                            DropdownMenu(
                                expanded = selectionMoreOpen,
                                onDismissRequest = onDismissSelectionMore,
                                options = selectionMoreOptions,
                                alignment = Alignment.TopEnd,
                                offsetDp = DpOffset(0.dp, 48.dp),
                                transformOrigin = TransformOrigin(1f, 0f),
                                minWidth = 172.dp,
                                maxWidth = 200.dp,
                                onOptionSelected = { idx ->
                                    when (idx) {
                                        0 -> onToggleUnreadSelected()
                                        1 -> onTogglePinSelected()
                                        2 -> onSelectAllVisible(filteredRecents.map { it.id }.toSet())
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }

        // Scrollable Recents + More inside OpuixPullToRefreshBox so top header & bottom dock remain pinned even at 363.4dp height
        OpuixPullToRefreshBox(
            isRefreshing = drawerRefreshing,
            onRefresh = {
                if (!drawerRefreshing) {
                    drawerRefreshing = true
                    scope.launch {
                        delay(650L)
                        drawerRefreshing = false
                    }
                }
            },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                // Recents header (13.sp Medium textTertiary; filter icon fades out while selecting)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 16.dp, top = 6.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (activeFilterLabel != null) "${s.drawerRecents} · $activeFilterLabel" else s.drawerRecents,
                        style = OpuixTheme.typography.bodySmall.copy(
                            fontSize = 13.sp,
                            fontWeight = OpuixFontWeights.Medium,
                        ),
                        color = if (activeFilterLabel != null) colors.interactive else colors.textTertiary,
                    )
                    Box(
                        modifier = Modifier.graphicsLayer { alpha = filterIconAlpha },
                    ) {
                        val isFiltered = recentFilter != DrawerRecentFilter.All
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(OpuixTheme.shapes.circle)
                                .background(
                                    when {
                                        isFiltered -> colors.interactive
                                        filterMenuOpen -> colors.surfacePill
                                        else -> Color.Transparent
                                    },
                                    OpuixTheme.shapes.circle,
                                )
                                .clickable(
                                    enabled = !isSelecting,
                                    role = Role.Button,
                                    onClick = onToggleFilterMenu,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = OpuixIcons.FilterLines,
                                contentDescription = s.cdFilterRecents,
                                size = 18.dp,
                                tint = if (isFiltered) Color.White else colors.textTertiary,
                            )
                        }
                        DropdownMenu(
                            expanded = filterMenuOpen && !isSelecting,
                            onDismissRequest = onDismissFilterMenu,
                            options = drawerFilterOptions,
                            selectedIndex = recentFilter.ordinal,
                            alignment = Alignment.TopEnd,
                            offsetDp = DpOffset(0.dp, 38.dp),
                            transformOrigin = TransformOrigin(1f, 0f),
                            minWidth = 188.dp,
                            maxWidth = 204.dp,
                            onOptionSelected = { idx ->
                                onSelectFilter(DrawerRecentFilter.entries.getOrElse(idx) { DrawerRecentFilter.All })
                            },
                        )
                    }
                }

                if (filteredRecents.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 18.dp),
                    ) {
                        Text(
                            text = s.drawerEmptyFiltered,
                            style = OpuixTheme.typography.bodySmall,
                            color = colors.textTertiary,
                        )
                    }
                } else {
                    filteredRecents.forEach { recent ->
                        val isRowSelected = recent.id in selectedIds
                        val isActiveRow = !isSelecting && recent.id == activeRecentId
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .height(49.dp)
                                .clip(rowShape)
                                .background(
                                    if (isActiveRow) activeRowPill else Color.Transparent,
                                    rowShape,
                                )
                                .combinedClickable(
                                    onClick = {
                                        if (isSelecting) {
                                            onToggleSelectRecent(recent.id)
                                        } else {
                                            onSelectRecent(recent)
                                        }
                                    },
                                    onLongClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onToggleSelectRecent(recent.id)
                                    },
                                ),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp)
                                    .clipToBounds(),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                if (selectProgress > 0.005f) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .graphicsLayer {
                                                translationX = -(1f - selectProgress) * 30.dp.toPx()
                                                alpha = selectProgress.coerceIn(0f, 1f)
                                            }
                                            .clip(checkboxShape)
                                            .background(
                                                if (isRowSelected) checkboxBlue else Color.Transparent,
                                                checkboxShape,
                                            )
                                            .then(
                                                if (!isRowSelected) {
                                                    Modifier.border(1.5.dp, checkboxBorder, checkboxShape)
                                                } else {
                                                    Modifier
                                                },
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        AnimatedCheckmark(
                                            checked = isRowSelected,
                                            size = 12.dp,
                                            strokeWidth = 1.9.dp,
                                            color = Color.White,
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = (29f * selectProgress).dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = recent.displayTitle(s.isZh),
                                        style = OpuixTheme.typography.bodyLarge.copy(
                                            fontSize = 16.5.sp,
                                            fontWeight = OpuixFontWeights.Regular,
                                        ),
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (recent.unread) {
                                        Spacer(Modifier.width(10.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(OpuixTheme.shapes.circle)
                                                .background(unreadBlue),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                // More section inside scrollable column: 14.dp breathing space + 3 crisp rows
                Spacer(Modifier.height(14.dp))
                Text(
                    text = s.drawerQuickJump,
                    style = OpuixTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        fontWeight = OpuixFontWeights.Medium,
                    ),
                    color = colors.textTertiary,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 4.dp),
                )
                listOf(
                    Triple(s.tabProjects, OpuixIcons.Projects) { onSelectTab(1) },
                    Triple(s.exploreMediaTitle, OpuixIcons.Image) { onOpenExploreMedia() },
                    Triple(s.drawerCodeLab, OpuixIcons.Code) { onSelectTab(2) },
                ).forEach { (label, icon, onRowClick) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .height(49.dp)
                            .clip(rowShape)
                            .clickable(onClick = onRowClick)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(icon, size = 22.dp, tint = colors.textPrimary)
                        Spacer(Modifier.width(18.dp))
                        Text(
                            text = label,
                            style = OpuixTheme.typography.bodyLarge.copy(
                                fontSize = 16.5.sp,
                                fontWeight = OpuixFontWeights.Regular,
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
        }

        // Bottom dock: [ 44dp Settings | 44dp Search pill | 44dp #141613 New Chat ]
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .shadow(
                        elevation = 3.dp,
                        shape = OpuixTheme.shapes.circle,
                        ambientColor = colors.shadow,
                        spotColor = colors.shadow,
                    )
                    .clip(OpuixTheme.shapes.circle)
                    .background(dockButtonBg, OpuixTheme.shapes.circle)
                    .then(
                        if (!colors.isDark) {
                            Modifier.border(1.dp, colors.borderSubtle, OpuixTheme.shapes.circle)
                        } else {
                            Modifier
                        },
                    )
                    .clickable(role = Role.Button, onClick = onOpenSettings),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = OpuixIcons.SettingsGear,
                    contentDescription = s.cdSettings,
                    size = 21.dp,
                    tint = colors.textPrimary,
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .shadow(
                        elevation = 3.dp,
                        shape = OpuixTheme.shapes.pill,
                        ambientColor = colors.shadow,
                        spotColor = colors.shadow,
                    )
                    .clip(OpuixTheme.shapes.pill)
                    .background(dockButtonBg, OpuixTheme.shapes.pill)
                    .then(
                        if (!colors.isDark) {
                            Modifier.border(1.dp, colors.borderSubtle, OpuixTheme.shapes.pill)
                        } else {
                            Modifier
                        },
                    )
                    .clickable(role = Role.Button, onClick = onOpenSearch)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = s.drawerSearch,
                    style = OpuixTheme.typography.bodyLarge.copy(fontSize = 16.5.sp),
                    color = colors.textTertiary,
                    maxLines = 1,
                )
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .shadow(
                        elevation = 3.dp,
                        shape = OpuixTheme.shapes.circle,
                        ambientColor = colors.shadow,
                        spotColor = colors.shadow,
                    )
                    .clip(OpuixTheme.shapes.circle)
                    .background(
                        if (colors.isDark) colors.surfaceInverse else Color(0xFF141613),
                        OpuixTheme.shapes.circle,
                    )
                    .clickable(role = Role.Button, onClick = onNewChat),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = OpuixIcons.ComposeEdit,
                    contentDescription = s.newChat,
                    size = 21.dp,
                    tint = if (colors.isDark) colors.textOnInverse else Color.White,
                )
            }
        }
    }
}

@Composable
private fun ExpandedMiddleListPane(
    currentTab: Int,
    recents: List<DrawerRecentItem>,
    activeRecentId: String?,
    recentFilter: DrawerRecentFilter,
    filterMenuOpen: Boolean,
    onToggleFilterMenu: () -> Unit,
    onDismissFilterMenu: () -> Unit,
    onSelectFilter: (DrawerRecentFilter) -> Unit,
    onCollapseSidebar: () -> Unit,
    onOpenSearch: () -> Unit,
    onSelectRecent: (DrawerRecentItem) -> Unit,
    onSelectTab: (Int) -> Unit,
    onOpenExploreMedia: () -> Unit,
    selectedCategory: ShowcaseCategory,
    onSelectCategory: (ShowcaseCategory) -> Unit,
    onCreateProject: () -> Unit,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val rowShape = remember { RoundedCornerShape(12.dp) }
    val cardShape = remember { RoundedCornerShape(14.dp) }
    val activeRowPill = if (colors.isDark) Color(0xFF262626) else Color(0xFFEBEBEA)
    val unreadBlue = Color(0xFF1D7CF4)

    val drawerFilterOptions = remember(s) {
        listOf(
            DropdownOption(s.drawerFilterAll, icon = OpuixIcons.Chats),
            DropdownOption(s.drawerFilterPinned, icon = OpuixIcons.Pin),
            DropdownOption(s.drawerFilterWorking, icon = OpuixIcons.Play),
            DropdownOption(s.drawerFilterNeedsInput, icon = OpuixIcons.Chat),
            DropdownOption(s.drawerFilterArchived, icon = OpuixIcons.Archive, dividerBefore = true),
        )
    }

    val filteredRecents = remember(recents.toList(), recentFilter) {
        when (recentFilter) {
            DrawerRecentFilter.All -> recents.filter { !it.archived }
            DrawerRecentFilter.Pinned -> recents.filter { it.pinned && !it.archived }
            DrawerRecentFilter.Working -> recents.filter { it.working && !it.archived }
            DrawerRecentFilter.NeedsInput -> recents.filter { it.needsInput && !it.archived }
            DrawerRecentFilter.Archived -> recents.filter { it.archived }
        }
    }

    val activeFilterLabel = when (recentFilter) {
        DrawerRecentFilter.All -> null
        DrawerRecentFilter.Pinned -> s.drawerFilterPinned
        DrawerRecentFilter.Working -> s.drawerFilterWorking
        DrawerRecentFilter.NeedsInput -> s.drawerFilterNeedsInput
        DrawerRecentFilter.Archived -> s.drawerFilterArchived
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (currentTab == 1) {
            // Projects Master Pane Header: SidebarSimple collapse + Projects title
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CircularIconButton(
                    icon = OpuixIcons.SidebarSimple,
                    contentDescription = s.cdToggleSidebar,
                    onClick = onCollapseSidebar,
                    backgroundColor = colors.surfaceAlt,
                    iconTint = colors.textPrimary,
                    modifier = Modifier.size(44.dp),
                )
                Text(
                    text = s.projectsTitle,
                    style = OpuixTheme.typography.headline.copy(fontWeight = OpuixFontWeights.SemiBold),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }

            // Scrollable list of the 8 ShowcaseCategory cards
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ShowcaseCategory.entries.forEach { category ->
                    val isSelected = category == selectedCategory
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(cardShape)
                            .background(
                                if (isSelected) activeRowPill else Color.Transparent,
                                cardShape,
                            )
                            .then(
                                if (isSelected) {
                                    Modifier.border(0.75.dp, colors.borderSubtle, cardShape)
                                } else {
                                    Modifier
                                },
                            )
                            .clickable { onSelectCategory(category) }
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) colors.interactiveContainer else colors.surfaceAlt,
                                    RoundedCornerShape(10.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = category.icon,
                                size = 18.dp,
                                tint = if (isSelected) colors.interactive else colors.textSecondary,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = s.catTitles[category] ?: category.title,
                                style = OpuixTheme.typography.bodyMedium.copy(
                                    fontWeight = if (isSelected) OpuixFontWeights.SemiBold else OpuixFontWeights.Medium,
                                ),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = s.catSubtitles[category] ?: category.subtitle,
                                style = OpuixTheme.typography.caption,
                                color = colors.textTertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Tag(
                            label = category.badge,
                            tone = if (isSelected) StatusTone.Info else StatusTone.Neutral,
                        )
                    }
                }
            }

            // Pinned bottom-right New project CTA
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                ExtendedFab(
                    text = s.newProjectFab,
                    icon = OpuixIcons.Add,
                    onClick = onCreateProject,
                )
            }
        } else {
            // Tabs 0, 2, 3 Header: SidebarSimple collapse + compact Search pill + FilterLines button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CircularIconButton(
                    icon = OpuixIcons.SidebarSimple,
                    contentDescription = s.cdToggleSidebar,
                    onClick = onCollapseSidebar,
                    backgroundColor = colors.surfaceAlt,
                    iconTint = colors.textPrimary,
                    modifier = Modifier.size(44.dp),
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(OpuixTheme.shapes.pill)
                        .background(colors.surfaceAlt, OpuixTheme.shapes.pill)
                        .border(0.75.dp, colors.borderSubtle, OpuixTheme.shapes.pill)
                        .clickable(role = Role.Button, onClick = onOpenSearch)
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = OpuixIcons.Search,
                        contentDescription = null,
                        size = 17.dp,
                        tint = colors.textTertiary,
                    )
                    Text(
                        text = s.drawerSearch,
                        style = OpuixTheme.typography.bodyMedium,
                        color = colors.textTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Box {
                    val isFiltered = recentFilter != DrawerRecentFilter.All
                    CircularIconButton(
                        icon = OpuixIcons.FilterLines,
                        contentDescription = s.cdFilterRecents,
                        onClick = onToggleFilterMenu,
                        backgroundColor = when {
                            isFiltered -> colors.interactive
                            filterMenuOpen -> colors.surfacePill
                            else -> colors.surfaceAlt
                        },
                        iconTint = if (isFiltered) Color.White else colors.textPrimary,
                        modifier = Modifier.size(44.dp),
                    )
                    DropdownMenu(
                        expanded = filterMenuOpen,
                        onDismissRequest = onDismissFilterMenu,
                        options = drawerFilterOptions,
                        selectedIndex = recentFilter.ordinal,
                        alignment = Alignment.TopEnd,
                        offsetDp = DpOffset(0.dp, 48.dp),
                        transformOrigin = TransformOrigin(1f, 0f),
                        minWidth = 188.dp,
                        maxWidth = 204.dp,
                        onOptionSelected = { idx ->
                            onSelectFilter(DrawerRecentFilter.entries.getOrElse(idx) { DrawerRecentFilter.All })
                        },
                    )
                }
            }

            // Scrollable Recents + More shortcuts
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 12.dp),
            ) {
                Text(
                    text = if (activeFilterLabel != null) "${s.drawerRecents} · $activeFilterLabel" else s.drawerRecents,
                    style = OpuixTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        fontWeight = OpuixFontWeights.Medium,
                    ),
                    color = if (activeFilterLabel != null) colors.interactive else colors.textTertiary,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 6.dp),
                )
                if (filteredRecents.isEmpty()) {
                    Text(
                        text = s.drawerEmptyFiltered,
                        style = OpuixTheme.typography.bodySmall,
                        color = colors.textTertiary,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    )
                } else {
                    filteredRecents.forEach { recent ->
                        val isActiveRow = recent.id == activeRecentId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp)
                                .height(46.dp)
                                .clip(rowShape)
                                .background(
                                    if (isActiveRow) activeRowPill else Color.Transparent,
                                    rowShape,
                                )
                                .clickable { onSelectRecent(recent) }
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = recent.displayTitle(s.isZh),
                                style = OpuixTheme.typography.bodyMedium.copy(
                                    fontSize = 15.sp,
                                    fontWeight = if (isActiveRow) OpuixFontWeights.Medium else OpuixFontWeights.Regular,
                                ),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            if (recent.unread) {
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(OpuixTheme.shapes.circle)
                                        .background(unreadBlue),
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = s.drawerQuickJump,
                    style = OpuixTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        fontWeight = OpuixFontWeights.Medium,
                    ),
                    color = colors.textTertiary,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 4.dp),
                )
                listOf(
                    Triple(s.tabProjects, OpuixIcons.Projects) { onSelectTab(1) },
                    Triple(s.exploreMediaTitle, OpuixIcons.Image) { onOpenExploreMedia() },
                    Triple(s.drawerCodeLab, OpuixIcons.Code) { onSelectTab(2) },
                ).forEach { (label, icon, onRowClick) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp)
                            .height(46.dp)
                            .clip(rowShape)
                            .clickable(onClick = onRowClick)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(icon, size = 20.dp, tint = colors.textPrimary)
                        Spacer(Modifier.width(14.dp))
                        Text(
                            text = label,
                            style = OpuixTheme.typography.bodyMedium.copy(
                                fontSize = 15.sp,
                                fontWeight = OpuixFontWeights.Regular,
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
