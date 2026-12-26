package com.nl8526.opuix.gallery

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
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
import androidx.compose.foundation.ScrollState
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
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyListState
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
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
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
import com.nl8526.opuix.components.SnackbarHostState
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
import com.nl8526.opuix.components.SnowfallState
import com.nl8526.opuix.components.VoiceAmbientGlowOverlay
import com.nl8526.opuix.components.VoiceDockControls
import com.nl8526.opuix.components.observeSnowfallTouch
import com.nl8526.opuix.components.rememberCollapsingHeaderState
import com.nl8526.opuix.components.rememberSnackbarController
import com.nl8526.opuix.components.rememberSnowfallState
import com.nl8526.opuix.components.opuixScrollEdgeFade
import com.nl8526.opuix.icons.OpuixIcons
import com.nl8526.opuix.platform.MicrophoneMonitorState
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
import kotlinx.coroutines.CoroutineScope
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

private data class GalleryLayoutMetrics(
    val isMediumWidth: Boolean,
    val isExpandedWidth: Boolean,
    val isShortHeight: Boolean,
    val showSearchInRail: Boolean,
    val useFloatingModelPopover: Boolean,
)

private class GalleryAppState(
    initialSystemDark: Boolean,
    val coroutineScope: CoroutineScope,
    var clearFocus: () -> Unit,
    var hideKeyboard: () -> Unit,
    var copyText: (String) -> Unit,
    val micMonitor: MicrophoneMonitorState,
    val snackbarState: SnackbarHostState,
    val showToast: (String, String?, (() -> Unit)?) -> Unit,
    val wallpaperColorSupported: Boolean,
    initialWallpaperSeedColor: Color?,
    val projectsScrollState: ScrollState,
    val codeScrollState: ScrollState,
    val artifactsListState: LazyListState,
    var density: Density,
    initialImeVisible: Boolean,
    val usesSoftwareIme: Boolean,
) {
    // Language & Theme state (defaults to follow system language, switchable in Settings)
    var systemDark by mutableStateOf(initialSystemDark)
    var language by mutableStateOf(GalleryLanguage.System)
    var strings by mutableStateOf(resolveGalleryStrings(GalleryLanguage.System))
    var colorMode by mutableIntStateOf(0) // 0=Light, 1=Dark, 2=System
    var revealOrigin by mutableStateOf<Offset?>(null)
    var lastTopBarOrigin by mutableStateOf<Offset?>(null)
    val darkTheme: Boolean
        get() = when (colorMode) {
            0 -> false
            1 -> true
            else -> systemDark
        }

    // Core shell state & true multi-level back stack
    var highContrast by mutableStateOf(false)
    var wallpaperSeedColor by mutableStateOf(initialWallpaperSeedColor)
    var monetEnabled by mutableStateOf(false)
    var monetKeyIndex by mutableIntStateOf(0)
    var monetPaletteStyle by mutableStateOf(OpuixPaletteStyle.TonalSpot)
    var monetColorSpec by mutableStateOf(OpuixColorSpec.Spec2021)
    var globalUiScale by mutableFloatStateOf(1.0f)
    var aospEffectsEnabled by mutableStateOf(true)
    var aospTransitionStyle by mutableStateOf(OpuixAospTransitionStyle.InwardShrink)
    var aospCornerClip by mutableStateOf(true)
    var aospBackdropDim by mutableStateOf(true)
    val resolvedMonetSeed: Color
        get() = if (wallpaperColorSupported && monetKeyIndex == 0) {
            wallpaperSeedColor ?: OpuixPresetKeyColors.first().second
        } else {
            val presetIdx = if (wallpaperColorSupported) monetKeyIndex - 1 else monetKeyIndex
            OpuixPresetKeyColors.getOrElse(presetIdx) { OpuixPresetKeyColors.first() }.second
        }
    var snowEnabled by mutableStateOf(true)
    var drawerOpen by mutableStateOf(false)
    val drawerRecents = mutableStateListOf<DrawerRecentItem>().apply { addAll(DrawerSampleRecents) }
    var activeRecentId by mutableStateOf<String?>(null)
    var selectedDrawerIds by mutableStateOf<Set<String>>(emptySet())
    var drawerSelectionMoreOpen by mutableStateOf(false)
    var drawerRecentFilter by mutableStateOf(DrawerRecentFilter.All)
    var drawerFilterMenuOpen by mutableStateOf(false)
    var middleFilterMenuOpen by mutableStateOf(false)
    var currentTab by mutableIntStateOf(0)
    val backStack = mutableStateListOf<GalleryRoute>(GalleryRoute.Home)
    var homeGreetingIdx by mutableIntStateOf(pickNextRandomGreeting(strings, -1))

    // Expanded 3-region split state (w >= 840.dp)
    var listPaneExpanded by mutableStateOf(true)
    var listPaneWidthDp by mutableStateOf(360.dp)
    var selectedExpandedCategory by mutableStateOf(ShowcaseCategory.entries.first())

    // Bottom navigation scrub / hold-preview state
    var navScrubState by mutableStateOf<NavigationBarScrubState?>(null)
    var scrubDraggedInGesture by mutableStateOf(false)
    var lastTabSwitchWasScrub by mutableStateOf(false)

    // Settings & preferences state
    var responseFont by mutableIntStateOf(1) // 0=Sans, 1=Serif
    var navBarStyle by mutableIntStateOf(0) // 0=Minimal, 1=FloatingPill, 2=Docked
    var showNavLabels by mutableStateOf(false)
    var toolAccess by mutableIntStateOf(0)
    var capVisualizations by mutableStateOf(true)
    var capCodeExec by mutableStateOf(true)
    var capNetwork by mutableStateOf(false)

    // Interactive chat, Model 3-view modal sheet, Effort, In-Place Voice/Dictation & Ghost Flight state
    var promptText by mutableStateOf("")
    var composerExpandedPinned by mutableStateOf(false)
    var incognito by mutableStateOf(false)
    var ghostTopSlotCenter by mutableStateOf(Offset.Zero)
    var heroEmblemCenter by mutableStateOf(Offset.Zero)
    var homeRootOrigin by mutableStateOf(Offset.Zero)
    val ghostFlight: Animatable<Float, AnimationVector1D> = Animatable(0f)
    var ghostFlightJob by mutableStateOf<Job?>(null)
    var selectedModelId by mutableStateOf(DefaultModelId) // Default: Opns 5.6
    var selectedEffort by mutableStateOf(OpuixEffort.Max) // Default: Max (极高)
    var displayedModelId by mutableStateOf(DefaultModelId)
    var displayedEffort by mutableStateOf(OpuixEffort.Max)
    var modelSheetOpen by mutableStateOf(false)
    var modelSheetView by mutableStateOf(ModelSheetView.Model)
    var isDictating by mutableStateOf(false)
    var isTranscribing by mutableStateOf(false)
    var transcribingJob by mutableStateOf<Job?>(null)
    var voiceModeActive by mutableStateOf(false)
    var voiceMuted by mutableStateOf(false)
    var voiceSpeakerMuted by mutableStateOf(false)
    var voiceAttachMenuOpen by mutableStateOf(false)
    var voiceSeconds by mutableIntStateOf(0)
    var voiceInterimCaption by mutableStateOf<String?>(null)
    var voiceAssistantSpeaking by mutableStateOf(false)
    var isGenerating by mutableStateOf(false)
    var streamingJob by mutableStateOf<Job?>(null)
    var nextMessageId by mutableIntStateOf(1)
    val chatMessages = mutableStateListOf<ChatMessage>()
    var selectedThinkingMessage by mutableStateOf<ChatMessage?>(null)

    // Full-screen Recents & Active Chat menu / dialog state
    var recentsPageOpen by mutableStateOf(false)
    var recentsAutoFocusSearch by mutableStateOf(false)
    var recentsQuery by mutableStateOf("")
    var compactNavBarHeightPx by mutableIntStateOf(0)

    var customChatTitle by mutableStateOf<String?>(null)
    var activeChatPinned by mutableStateOf(false)
    var renameDialogOpen by mutableStateOf(false)
    var renameDraft by mutableStateOf("")
    var deleteChatDialogOpen by mutableStateOf(false)
    var shareSheetOpen by mutableStateOf(false)
    var outlineSheetOpen by mutableStateOf(false)
    var findInChatActive by mutableStateOf(false)
    var findInChatQuery by mutableStateOf("")
    var findInChatMatchIndex by mutableIntStateOf(0)
    var selectTextSheetContent by mutableStateOf<String?>(null)
    var editingMessageId by mutableStateOf<Int?>(null)
    var composerTextOriginInRoot by mutableStateOf(Offset.Zero)
    var lastSentBubbleLaunch by mutableStateOf<Pair<Int, Offset>?>(null)
    var imeVisible by mutableStateOf(initialImeVisible)

    // Search states (main Search + bottom-anchored Drawer Search)
    var searchActive by mutableStateOf(false)
    var searchQuery by mutableStateOf("")
    var drawerSearchActive by mutableStateOf(false)
    var drawerSearchQuery by mutableStateOf("")
    var composerFocused by mutableStateOf(false)
    var modelCollapseJob by mutableStateOf<Job?>(null)
    val recentSearches = mutableStateListOf("动效实验室", "Switch", "无痕", "surfaceSheet")

    // Projects filter, sort, create & long-press multi-select state
    val projects = mutableStateListOf<ProjectItem>().apply { addAll(DefaultProjects) }
    var selectedProjectIds by mutableStateOf<Set<String>>(emptySet())
    var projectFilter by mutableStateOf(ProjectFilter.All)
    var projectSort by mutableStateOf(ProjectSort.Recent)
    var createProjectSheetOpen by mutableStateOf(false)
    var newProjectName by mutableStateOf("")
    var newProjectSummary by mutableStateOf("")

    // Artifacts, media cards & icon detail state
    val artifacts = DefaultArtifacts
    var artifactLayoutMode by mutableIntStateOf(0) // 0 = Large cards, 1 = Small grid
    var artifactCategoryFilter by mutableIntStateOf(0) // 0 = All, 1 = Visuals, 2 = Work & Data
    var selectedIconDetail by mutableStateOf<Pair<String, ImageVector>?>(null)
    var selectedMediaDetail by mutableStateOf<GalleryMediaSlideItem?>(null)

    // Top-bar menus & overlays
    var attachMenuOpen by mutableStateOf(false)
    var filterMenuOpen by mutableStateOf(false)
    var moreMenuOpen by mutableStateOf(false)
    var showDialog by mutableStateOf(false)
    var showSheet by mutableStateOf(false)

    val activeModel: OpuixModelOption
        get() = findModelById(selectedModelId)

    val displayedModel: OpuixModelOption
        get() = findModelById(displayedModelId)

    val displayedEffortLabel: String
        get() = if (strings.isZh) displayedEffort.labelZh else displayedEffort.labelEn

    val isProjectsSelecting: Boolean
        get() = currentTab == 1 && selectedProjectIds.isNotEmpty() && backStack.size == 1

    // Overlays rendered above the drawer: handled by non-predictive OpuixBackHandler.
    // Drawer itself is EXCLUDED here so DepthNavigationDrawer's own OpuixPredictiveBackHandler
    // drives smooth live edge-swipe retreat and click-back dismissal!
    val hasOverlayAboveDrawer: Boolean
        get() = modelSheetOpen ||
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

    fun applyColorMode(newMode: Int, origin: Offset? = null) {
        if (newMode == colorMode) return
        revealOrigin = origin
        colorMode = newMode
    }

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

    fun openHomeSearch() {
        composerFocused = false
        composerExpandedPinned = false
        modelCollapseJob?.cancel()
        searchActive = true
    }

    fun closeSearch() {
        searchActive = false
        clearFocus()
        hideKeyboard()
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

    fun openRecentItem(picked: DrawerRecentItem) {
        markRecentRead(picked.id)
        activeRecentId = picked.id
        val linkedCategory = picked.showcaseCategory
        if (linkedCategory != null) {
            pushRoute(GalleryRoute.ComponentShowcase(linkedCategory))
        } else {
            popToHome(targetTab = 0)
            sendMessage(picked.displayTitle(strings.isZh))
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
        clearFocus()
        hideKeyboard()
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

    fun toggleSnow() {
        snowEnabled = !snowEnabled
    }

    fun resetDemoState() {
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

    fun tabQuickActions(tabIdx: Int, isExpandedWidth: Boolean): List<NavTabQuickAction> = when (tabIdx) {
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
                onClick = { copyText("RaisedSheetScaffold(topBar = { ChromeTopBar() })") },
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

    fun buildSearchItems(revealedDark: Boolean): List<SearchResultItem> = buildList {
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

@Composable
private fun rememberGalleryAppState(): GalleryAppState {
    val systemDark = isSystemInDarkTheme()
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val clipboardManager = LocalClipboardManager.current
    val micMonitor = rememberMicrophoneMonitorState()
    val (snackbarState, showToast) = rememberSnackbarController()
    val wallpaperColorSupported = remember { isPlatformWallpaperColorSupported() }
    val wallpaperSeedColor = rememberPlatformWallpaperSeedColor()
    val projectsScrollState = rememberScrollState()
    val codeScrollState = rememberScrollState()
    val artifactsListState = rememberLazyListState()
    val density = LocalDensity.current
    val imeVisible = WindowInsets.ime.getBottom(density) > WindowInsets.navigationBars.getBottom(density)
    val usesSoftwareIme = remember { hasSoftwareIme() }

    val state = remember {
        GalleryAppState(
            initialSystemDark = systemDark,
            coroutineScope = coroutineScope,
            clearFocus = { focusManager.clearFocus() },
            hideKeyboard = { keyboardController?.hide() },
            copyText = { text -> clipboardManager.setText(AnnotatedString(text)) },
            micMonitor = micMonitor,
            snackbarState = snackbarState,
            showToast = showToast,
            wallpaperColorSupported = wallpaperColorSupported,
            initialWallpaperSeedColor = wallpaperSeedColor,
            projectsScrollState = projectsScrollState,
            codeScrollState = codeScrollState,
            artifactsListState = artifactsListState,
            density = density,
            initialImeVisible = imeVisible,
            usesSoftwareIme = usesSoftwareIme,
        )
    }

    state.systemDark = systemDark
    state.wallpaperSeedColor = wallpaperSeedColor
    state.density = density
    state.imeVisible = imeVisible
    state.clearFocus = { focusManager.clearFocus() }
    state.hideKeyboard = { keyboardController?.hide() }
    state.copyText = { text -> clipboardManager.setText(AnnotatedString(text)) }

    val resolvedStrings = remember(state.language) { resolveGalleryStrings(state.language) }
    if (state.strings != resolvedStrings) {
        state.strings = resolvedStrings
        state.homeGreetingIdx = pickNextRandomGreeting(resolvedStrings, -1)
    }
    return state
}

@Composable
private fun rememberGalleryNavItems(strings: GalleryStrings): List<NavigationBarItem> = remember(strings) {
    listOf(
        NavigationBarItem(strings.tabChat, OpuixIcons.Chats, OpuixIcons.ChatsFilled),
        NavigationBarItem(strings.tabProjects, OpuixIcons.Projects, OpuixIcons.ProjectsFilled),
        NavigationBarItem(strings.tabCode, OpuixIcons.Code, OpuixIcons.CodeFilled),
        NavigationBarItem(strings.tabArtifacts, OpuixIcons.Artifacts, OpuixIcons.ArtifactsFilled),
    )
}

@Composable
private fun GalleryAppSideEffects(
    state: GalleryAppState,
    onThemeChanged: ((Boolean) -> Unit)?,
) {
    LaunchedEffect(Unit) {
        onThemeChanged?.invoke(state.darkTheme)
    }

    LaunchedEffect(state.isDictating) {
        if (state.isDictating) {
            delay(1300L)
            if (state.isDictating && state.promptText.isBlank()) {
                val sample = state.strings.sampleDictatedPrompt
                for (i in 1..sample.length) {
                    if (!state.isDictating) break
                    state.promptText = sample.substring(0, i)
                    delay(26L)
                }
            }
        }
    }

    LaunchedEffect(state.voiceModeActive) {
        if (state.voiceModeActive) {
            state.voiceSeconds = 0
            state.voiceInterimCaption = null
            state.voiceAssistantSpeaking = false
            var injectedTurnForSession = false
            while (true) {
                delay(1000L)
                state.voiceSeconds++
                if (!state.voiceMuted) {
                    when (state.voiceSeconds) {
                        2 -> {
                            state.voiceInterimCaption = state.strings.voiceInterimUserCaption
                        }
                        4 -> {
                            if (!injectedTurnForSession) {
                                injectedTurnForSession = true
                                state.chatMessages.add(
                                    ChatMessage(
                                        id = state.nextMessageId++,
                                        isUser = true,
                                        text = state.strings.voiceInterimUserCaption,
                                        meta = state.strings.youLabel,
                                        isVoiceTurn = true,
                                    ),
                                )
                            }
                            state.voiceAssistantSpeaking = true
                            state.voiceInterimCaption = state.strings.voiceSpeakingCaption
                        }
                        5 -> {
                            if (state.chatMessages.lastOrNull()?.isUser == true) {
                                val modelNow = findModelById(state.selectedModelId)
                                state.chatMessages.add(
                                    ChatMessage(
                                        id = state.nextMessageId++,
                                        isUser = false,
                                        text = generateLocalizedAssistantReply(
                                            prompt = state.strings.voiceInterimUserCaption,
                                            incognito = state.incognito,
                                            effort = state.selectedEffort,
                                            modelName = modelNow.name,
                                            strings = state.strings,
                                        ),
                                        meta = modelNow.name,
                                        isVoiceTurn = true,
                                    ),
                                )
                            }
                        }
                        8 -> {
                            state.voiceAssistantSpeaking = false
                            state.voiceInterimCaption = null
                        }
                    }
                }
            }
        } else {
            state.voiceInterimCaption = null
            state.voiceAssistantSpeaking = false
        }
    }

    LaunchedEffect(state.searchActive) {
        if (!state.searchActive && state.searchQuery.isNotEmpty()) {
            delay(170L)
            state.searchQuery = ""
        }
    }
}

@Composable
fun OpuixGalleryApp(
    onThemeChanged: ((Boolean) -> Unit)? = null,
) {
    val state = rememberGalleryAppState()
    GalleryAppSideEffects(state = state, onThemeChanged = onThemeChanged)

    val baseDensity = LocalDensity.current
    val scaledDensity = remember(baseDensity, state.globalUiScale) {
        val factor = state.globalUiScale.coerceIn(0.80f, 1.20f)
        Density(
            density = baseDensity.density * factor,
            fontScale = baseDensity.fontScale,
        )
    }

    CompositionLocalProvider(
        LocalDensity provides scaledDensity,
        LocalGalleryStrings provides state.strings,
    ) {
        OpuixCircularRevealHost(
            isDark = state.darkTheme,
            revealOrigin = state.revealOrigin,
            onStatusBarWaveCrossed = { crossedDark -> onThemeChanged?.invoke(crossedDark) },
            onRevealFinished = { state.revealOrigin = null },
        ) { revealedDark ->
            val resolvedThemeColors = remember(
                revealedDark,
                state.highContrast,
                state.monetEnabled,
                state.resolvedMonetSeed,
                state.monetPaletteStyle,
                state.monetColorSpec,
            ) {
                if (state.monetEnabled) {
                    opuixMonetColors(
                        seedColor = state.resolvedMonetSeed,
                        darkTheme = revealedDark,
                        highContrast = state.highContrast,
                        paletteStyle = state.monetPaletteStyle,
                        colorSpec = state.monetColorSpec,
                    )
                } else if (revealedDark) {
                    opuixDarkColors(state.highContrast)
                } else {
                    opuixLightColors(state.highContrast)
                }
            }
            OpuixTheme(
                darkTheme = revealedDark,
                highContrast = state.highContrast,
                colors = resolvedThemeColors,
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isMediumWidth = maxWidth >= 600.dp
                    val isExpandedWidth = maxWidth >= 840.dp
                    val isShortHeight = maxHeight < 440.dp
                    val layout = GalleryLayoutMetrics(
                        isMediumWidth = isMediumWidth,
                        isExpandedWidth = isExpandedWidth,
                        isShortHeight = isShortHeight,
                        showSearchInRail = isMediumWidth && !isShortHeight,
                        useFloatingModelPopover = isMediumWidth && !isShortHeight,
                    )
                    GalleryAppShell(
                        state = state,
                        layout = layout,
                        revealedDark = revealedDark,
                    )
                }
            }
        }
    }
}

@Composable
private fun GalleryAppShell(
    state: GalleryAppState,
    layout: GalleryLayoutMetrics,
    revealedDark: Boolean,
) {
    val currentImeVisible by rememberUpdatedState(state.imeVisible)

    LaunchedEffect(state.imeVisible, layout.isShortHeight) {
        if (state.usesSoftwareIme && !layout.isShortHeight && !state.imeVisible && !state.modelSheetOpen) {
            state.composerExpandedPinned = false
            state.clearFocus()
        }
    }

    LaunchedEffect(state.modelSheetOpen, layout.useFloatingModelPopover) {
        if (layout.useFloatingModelPopover && !state.modelSheetOpen) {
            val changed = state.displayedModelId != state.selectedModelId || state.displayedEffort != state.selectedEffort
            state.displayedModelId = state.selectedModelId
            state.displayedEffort = state.selectedEffort
            state.modelSheetView = ModelSheetView.Model
            if (!currentImeVisible) {
                if (changed) {
                    delay(480L)
                    if (!state.modelSheetOpen && !currentImeVisible) {
                        state.composerExpandedPinned = false
                    }
                } else {
                    state.composerExpandedPinned = false
                }
            }
        }
    }

    val currentTopRoute = state.backStack.lastOrNull() ?: GalleryRoute.Home
    val expandedSettingsModalOpen = layout.isExpandedWidth && state.isSettingsRoute(currentTopRoute)
    val workspaceBackStack = if (layout.isExpandedWidth) {
        state.backStack.filterNot(state::isSettingsRoute).ifEmpty { listOf(GalleryRoute.Home) }
    } else {
        state.backStack.toList()
    }
    val shouldInterceptHigherBack = state.hasOverlayAboveDrawer ||
        expandedSettingsModalOpen ||
        (!state.drawerOpen && workspaceBackStack.size == 1 && (state.isProjectsSelecting || state.currentTab != 0))

    OpuixBackHandler(
        enabled = shouldInterceptHigherBack,
        onBack = { state.handleHigherBack(expandedSettingsModalOpen) },
    )

    // Wrap DepthNavigationDrawer so DrawerSearchOverlay renders strictly ABOVE the open drawer!
    Box(modifier = Modifier.fillMaxSize()) {
        DepthNavigationDrawer(
            isOpen = state.drawerOpen,
            onDismiss = {
                state.drawerFilterMenuOpen = false
                state.drawerSelectionMoreOpen = false
                state.selectedDrawerIds = emptySet()
                state.drawerOpen = false
            },
            gesturesEnabled = !state.hasOverlayAboveDrawer &&
                !expandedSettingsModalOpen &&
                !state.isProjectsSelecting &&
                workspaceBackStack.size == 1,
            drawerContent = {
                GalleryDrawerContent(
                    state = state,
                    layout = layout,
                )
            },
        ) {
            val snowfallState = rememberSnowfallState()
            GalleryAdaptiveWorkspace(
                state = state,
                layout = layout,
                revealedDark = revealedDark,
                workspaceBackStack = workspaceBackStack,
                currentTopRoute = currentTopRoute,
                expandedSettingsModalOpen = expandedSettingsModalOpen,
                snowfallState = snowfallState,
            )
            GalleryExpandedSettingsModal(
                state = state,
                expandedSettingsModalOpen = expandedSettingsModalOpen,
                currentTopRoute = currentTopRoute,
            )
            GalleryModelPickerOverlays(
                state = state,
                layout = layout,
            )
            GalleryChatModalsAndOverlays(state = state)
            GalleryDetailBottomSheets(state = state)
        }

        // Bottom-anchored in-place Drawer Search overlay rendered strictly ABOVE DepthNavigationDrawer!
        AnimatedVisibility(
            visible = state.drawerSearchActive,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(140)),
        ) {
            DrawerSearchOverlay(
                query = state.drawerSearchQuery,
                onQueryChange = { state.drawerSearchQuery = it },
                recentItems = state.drawerRecents.toList(),
                onPickRecent = { picked ->
                    state.drawerSearchActive = false
                    state.drawerOpen = false
                    state.openRecentItem(picked)
                },
                onClose = { state.drawerSearchActive = false },
            )
        }
    }
}

@Composable
private fun GalleryDrawerContent(
    state: GalleryAppState,
    layout: GalleryLayoutMetrics,
) {
    val strings = state.strings
    DrawerPanelContent(
        recents = state.drawerRecents,
        activeRecentId = state.activeRecentId,
        selectedIds = state.selectedDrawerIds,
        selectionMoreOpen = state.drawerSelectionMoreOpen,
        recentFilter = state.drawerRecentFilter,
        filterMenuOpen = state.drawerFilterMenuOpen,
        isShortHeight = layout.isShortHeight,
        applySystemBarsPadding = false,
        onToggleFilterMenu = { state.drawerFilterMenuOpen = !state.drawerFilterMenuOpen },
        onDismissFilterMenu = { state.drawerFilterMenuOpen = false },
        onSelectFilter = {
            state.drawerRecentFilter = it
            state.selectedDrawerIds = emptySet()
        },
        onToggleSelectRecent = { id ->
            state.drawerFilterMenuOpen = false
            state.selectedDrawerIds = if (id in state.selectedDrawerIds) {
                state.selectedDrawerIds - id
            } else {
                state.selectedDrawerIds + id
            }
        },
        onClearSelection = {
            state.drawerSelectionMoreOpen = false
            state.selectedDrawerIds = emptySet()
        },
        onToggleSelectionMore = { state.drawerSelectionMoreOpen = !state.drawerSelectionMoreOpen },
        onDismissSelectionMore = { state.drawerSelectionMoreOpen = false },
        onArchiveSelected = {
            val ids = state.selectedDrawerIds
            if (ids.isNotEmpty()) {
                val snapshot = state.drawerRecents.toList()
                val unarchive = state.drawerRecentFilter == DrawerRecentFilter.Archived
                state.drawerRecents.indices.forEach { idx ->
                    if (state.drawerRecents[idx].id in ids) {
                        state.drawerRecents[idx] = state.drawerRecents[idx].copy(archived = !unarchive)
                    }
                }
                state.selectedDrawerIds = emptySet()
                state.drawerSelectionMoreOpen = false
                state.showToast(strings.drawerArchivedToast, strings.undoLabel) {
                    state.drawerRecents.clear()
                    state.drawerRecents.addAll(snapshot)
                }
            }
        },
        onDeleteSelected = {
            val ids = state.selectedDrawerIds
            if (ids.isNotEmpty()) {
                val snapshot = state.drawerRecents.toList()
                state.drawerRecents.removeAll { it.id in ids }
                state.selectedDrawerIds = emptySet()
                state.drawerSelectionMoreOpen = false
                state.showToast(strings.drawerDeletedToast, strings.undoLabel) {
                    state.drawerRecents.clear()
                    state.drawerRecents.addAll(snapshot)
                }
            }
        },
        onTogglePinSelected = {
            val ids = state.selectedDrawerIds
            if (ids.isNotEmpty()) {
                val selectedItems = state.drawerRecents.filter { it.id in ids }
                val allPinned = selectedItems.isNotEmpty() && selectedItems.all { it.pinned }
                state.drawerRecents.indices.forEach { idx ->
                    if (state.drawerRecents[idx].id in ids) {
                        state.drawerRecents[idx] = state.drawerRecents[idx].copy(pinned = !allPinned)
                    }
                }
                state.selectedDrawerIds = emptySet()
                state.drawerSelectionMoreOpen = false
            }
        },
        onToggleUnreadSelected = {
            val ids = state.selectedDrawerIds
            if (ids.isNotEmpty()) {
                val selectedItems = state.drawerRecents.filter { it.id in ids }
                val allUnread = selectedItems.isNotEmpty() && selectedItems.all { it.unread }
                state.drawerRecents.indices.forEach { idx ->
                    if (state.drawerRecents[idx].id in ids) {
                        state.drawerRecents[idx] = state.drawerRecents[idx].copy(unread = !allUnread)
                    }
                }
                state.selectedDrawerIds = emptySet()
                state.drawerSelectionMoreOpen = false
            }
        },
        onSelectAllVisible = { visibleIds ->
            state.selectedDrawerIds = visibleIds
            state.drawerSelectionMoreOpen = false
        },
        onOpenSearch = {
            state.drawerFilterMenuOpen = false
            state.drawerSelectionMoreOpen = false
            state.selectedDrawerIds = emptySet()
            state.drawerOpen = false
            state.popToHome(targetTab = 0)
            state.recentsQuery = ""
            state.recentsAutoFocusSearch = true
            state.recentsPageOpen = true
        },
        onSelectRecent = { recent ->
            state.drawerFilterMenuOpen = false
            state.drawerSelectionMoreOpen = false
            state.selectedDrawerIds = emptySet()
            state.drawerOpen = false
            state.openRecentItem(recent)
        },
        onSelectTab = { targetTab ->
            state.drawerFilterMenuOpen = false
            state.drawerSelectionMoreOpen = false
            state.selectedDrawerIds = emptySet()
            state.drawerOpen = false
            state.popToHome(targetTab)
        },
        onOpenExploreMedia = {
            state.drawerFilterMenuOpen = false
            state.drawerSelectionMoreOpen = false
            state.selectedDrawerIds = emptySet()
            state.drawerOpen = false
            state.pushRoute(GalleryRoute.ExploreMediaGallery)
        },
        onOpenSettings = {
            state.drawerFilterMenuOpen = false
            state.drawerSelectionMoreOpen = false
            state.selectedDrawerIds = emptySet()
            state.drawerOpen = false
            state.pushRoute(GalleryRoute.Settings)
        },
        onCloseDrawer = {
            state.drawerFilterMenuOpen = false
            state.drawerSelectionMoreOpen = false
            state.selectedDrawerIds = emptySet()
            state.drawerOpen = false
        },
        onNewChat = { state.startNewChat() },
    )
}

@Composable
private fun GalleryHomeRoute(
    state: GalleryAppState,
    layout: GalleryLayoutMetrics,
    revealedDark: Boolean,
    snowfallState: SnowfallState,
) {
    if (layout.isExpandedWidth && state.currentTab == 1 && state.listPaneExpanded && !state.searchActive) {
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
                category = state.selectedExpandedCategory,
                colorMode = state.colorMode,
                onColorModeChange = { mode, origin -> state.applyColorMode(mode, origin) },
                isDark = revealedDark,
                onOpenVoiceMode = { state.openVoiceMode() },
                onOpenExploreMedia = { state.pushRoute(GalleryRoute.ExploreMediaGallery) },
                onOpenCategory = { targetCat -> state.selectedExpandedCategory = targetCat },
                onOpenComponentPreview = { comp ->
                    state.pushRoute(GalleryRoute.ComponentPreview(comp))
                },
                onToggleTheme = { origin ->
                    state.applyColorMode(if (state.darkTheme) 0 else 1, origin ?: state.lastTopBarOrigin)
                },
                onBack = {},
                onShowToast = { msg, action -> state.showToast(msg, action) {} },
                snackbarState = state.snackbarState,
                embeddedInSplitPane = true,
                onOpenAddTextContent = { state.pushRoute(GalleryRoute.AddTextContent()) },
            )
        }
    } else {
        GalleryHomeScaffold(
            state = state,
            layout = layout,
            revealedDark = revealedDark,
            snowfallState = snowfallState,
        )
    }
}

@Composable
private fun GalleryHomeScaffold(
    state: GalleryAppState,
    layout: GalleryLayoutMetrics,
    revealedDark: Boolean,
    snowfallState: SnowfallState,
) {
    val strings = state.strings
    val (projectsCollapse, projectsNested) = rememberCollapsingHeaderState()
    val (codeCollapse, codeNested) = rememberCollapsingHeaderState()
    val (artifactsCollapse, artifactsNested) = rememberCollapsingHeaderState()

    val activeCollapsingTitle = when (state.currentTab) {
        1 -> strings.projectsTitle
        2 -> strings.codeTitle
        3 -> strings.artifactsTitle
        else -> null
    }
    val activeCollapseProgress = when (state.currentTab) {
        1 -> projectsCollapse
        2 -> codeCollapse
        3 -> artifactsCollapse
        else -> 0f
    }

    val isActiveChat = state.currentTab == 0 && state.chatMessages.isNotEmpty() && !state.voiceModeActive
    val derivedChatTitle = remember(
        state.chatMessages.firstOrNull { it.isUser }?.id,
        state.chatMessages.firstOrNull { it.isUser }?.text,
    ) {
        state.chatMessages.firstOrNull { it.isUser }?.text
            ?.replace('\n', ' ')
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
    }
    val activeChatTitle = state.customChatTitle?.takeIf { it.isNotBlank() } ?: derivedChatTitle

    val overlayMode = when {
        state.isProjectsSelecting -> HomeOverlayMode.None
        state.currentTab == 0 && state.voiceModeActive -> HomeOverlayMode.VoiceDock
        state.currentTab == 0 -> HomeOverlayMode.Composer
        state.currentTab == 1 -> HomeOverlayMode.ProjectsFab
        else -> HomeOverlayMode.None
    }

    val showHomeSnow = state.snowEnabled &&
        state.currentTab == 0 &&
        state.chatMessages.isEmpty() &&
        !state.incognito &&
        !state.searchActive
    val tiltVector by rememberDeviceTiltVector(enabled = showHomeSnow)

    val isScrubActive = state.navScrubState?.isActive == true &&
        state.navScrubState?.hasDraggedOffOrigin == true
    val scrubPosition = if (isScrubActive) {
        state.navScrubState?.scrubPosition ?: state.currentTab.toFloat()
    } else {
        state.currentTab.toFloat()
    }

    LaunchedEffect(state.currentTab, state.navScrubState?.isActive) {
        if (state.navScrubState?.isActive != true) {
            state.navScrubState = null
            state.scrubDraggedInGesture = false
        }
    }

    val findInChatMatches = remember(
        state.chatMessages.toList(),
        state.findInChatQuery,
        state.findInChatActive,
    ) {
        if (state.findInChatActive) {
            findChatTextMatches(state.chatMessages, state.findInChatQuery)
        } else {
            emptyList()
        }
    }
    LaunchedEffect(state.findInChatQuery, findInChatMatches.size) {
        state.findInChatMatchIndex = 0
    }

    val searchItems = remember(
        state.chatMessages.size,
        state.projects.toList(),
        revealedDark,
        strings,
    ) {
        state.buildSearchItems(revealedDark)
    }

    val sheetContentAlpha by animateFloatAsState(
        targetValue = if (state.searchActive) 0f else 1f,
        animationSpec = tween(140),
        label = "sheetContentAlpha",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { state.homeRootOrigin = it.positionInRoot() },
    ) {
        RaisedSheetScaffold(
            modifier = Modifier
                .then(
                    if (layout.isMediumWidth) Modifier.navigationBarsPadding() else Modifier,
                )
                .then(
                    if (showHomeSnow) Modifier.observeSnowfallTouch(snowfallState) else Modifier,
                ),
            collapsingTitle = null,
            collapseProgress = activeCollapseProgress,
            hideBottomBarOnIme = state.composerFocused,
            hideBottomBar = if (layout.isMediumWidth) true else (state.voiceModeActive || state.searchActive),
            overlayAlpha = when {
                state.searchActive || state.recentsPageOpen -> 0f
                isScrubActive -> (1f - abs(scrubPosition - state.currentTab).coerceIn(0f, 1f))
                else -> 1f
            },
            showOverlayBackdropFade = overlayMode != HomeOverlayMode.None &&
                !(state.currentTab == 0 && state.chatMessages.isEmpty() && !state.voiceModeActive),
            allCornersRounded = layout.isMediumWidth,
            sheetEndMargin = when {
                layout.isExpandedWidth -> 13.dp
                layout.isMediumWidth -> 12.dp
                else -> 0.dp
            },
            sheetVerticalMargin = when {
                layout.isExpandedWidth -> 10.dp
                layout.isMediumWidth && layout.isShortHeight -> 4.dp
                layout.isMediumWidth -> 10.dp
                else -> 0.dp
            },
            overlayMaxWidth = when {
                layout.isExpandedWidth -> 768.dp
                layout.isMediumWidth -> 680.dp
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
                    visible = state.voiceModeActive && state.voiceSeconds >= 1,
                    audioLevel = state.micMonitor.level,
                    isMuted = state.voiceMuted,
                    isAssistantSpeaking = state.voiceAssistantSpeaking,
                    modifier = Modifier.fillMaxSize(),
                )
            },
            topBar = {
                GalleryHomeTopBar(
                    state = state,
                    layout = layout,
                    isActiveChat = isActiveChat,
                    activeChatTitle = activeChatTitle,
                    activeCollapsingTitle = activeCollapsingTitle,
                    activeCollapseProgress = activeCollapseProgress,
                )
            },
            floatingOverlay = {
                GalleryHomeFloatingOverlay(
                    state = state,
                    layout = layout,
                    overlayMode = overlayMode,
                    showHomeSnow = showHomeSnow,
                    snowfallState = snowfallState,
                    snowTiltX = tiltVector.x,
                )
            },
            bottomBar = {
                GalleryHomeBottomBar(
                    state = state,
                    layout = layout,
                )
            },
            snackbarHost = { SnackbarHost(state = state.snackbarState) },
        ) { overlayPadding ->
            Box(modifier = Modifier.fillMaxSize()) {
                GalleryHomeTabContent(
                    state = state,
                    overlayPadding = overlayPadding,
                    projectsNested = projectsNested,
                    codeNested = codeNested,
                    artifactsNested = artifactsNested,
                    findInChatMatches = findInChatMatches,
                    sheetContentAlpha = sheetContentAlpha,
                    isScrubActive = isScrubActive,
                    scrubPosition = scrubPosition,
                )

                // Find-in-Chat top search bar with match counter & prev/next cycling
                GalleryFindInChatBar(
                    state = state,
                    isActiveChat = isActiveChat,
                    matchTotal = findInChatMatches.size,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                )

                // In-place Home Search sheet content inside the stationary raised white sheet
                AnimatedVisibility(
                    visible = state.searchActive,
                    enter = fadeIn(tween(200)),
                    exit = fadeOut(tween(150)),
                ) {
                    GallerySearchSheetContent(
                        query = state.searchQuery,
                        onQueryChange = { state.searchQuery = it },
                        recents = state.drawerRecents.toList(),
                        allItems = searchItems,
                        onSelectRecent = { picked ->
                            state.closeSearch()
                            state.openRecentItem(picked)
                        },
                        onSelectItem = { item ->
                            state.closeSearch()
                            item.onClick()
                        },
                        onClose = { state.closeSearch() },
                    )
                }
            }
        }

        GalleryRecentsOverlay(
            state = state,
            layout = layout,
        )

        GalleryGhostFlightOverlay(state = state)

        // Top-Down Snackbar / Event Banner host right below ChromeTopBar
        TopSnackbarHost(
            state = state.snackbarState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 64.dp, start = 16.dp, end = 16.dp)
                .zIndex(8f),
        )

        // Top-right anchored menus for Filter (Projects) and More (Active Chat / Code / Artifacts)
        GalleryHomeTopMenus(
            state = state,
            isActiveChat = isActiveChat,
            activeChatTitle = activeChatTitle,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 60.dp, end = 14.dp),
        )
    }
}

@Composable
private fun GalleryHomeTopBar(
    state: GalleryAppState,
    layout: GalleryLayoutMetrics,
    isActiveChat: Boolean,
    activeChatTitle: String?,
    activeCollapsingTitle: String?,
    activeCollapseProgress: Float,
) {
    val strings = state.strings
    val hasActiveFilter = state.projectFilter != ProjectFilter.All || state.projectSort != ProjectSort.Recent

    val topActions = when (state.currentTab) {
        0 -> when {
            state.voiceModeActive -> listOf(
                ConnectedIconButtonAction(
                    icon = OpuixIcons.SettingsGear,
                    contentDescription = strings.cdSettings,
                    onClick = {
                        state.micMonitor.stop()
                        state.voiceModeActive = false
                        state.voiceAttachMenuOpen = false
                        state.pushRoute(GalleryRoute.Settings)
                    },
                ),
            )
            isActiveChat && state.incognito -> listOf(
                ConnectedIconButtonAction(
                    icon = OpuixIcons.ComposeEdit,
                    contentDescription = strings.newChat,
                    key = "compose",
                    onClick = { state.startNewChat() },
                ),
                ConnectedIconButtonAction(
                    icon = OpuixIcons.MoreVertical,
                    contentDescription = strings.cdMoreOptions,
                    active = state.moreMenuOpen,
                    key = "more",
                    onClick = { state.moreMenuOpen = !state.moreMenuOpen },
                ),
                ConnectedIconButtonAction(
                    icon = OpuixIcons.Add,
                    contentDescription = strings.incognitoOffToast,
                    active = false,
                    onBoundsInRoot = { state.ghostTopSlotCenter = it },
                    key = "incognito",
                    visible = true,
                    iconRotationDeg = 45f,
                    onClick = { state.toggleIncognito() },
                ),
            )
            isActiveChat -> listOf(
                ConnectedIconButtonAction(
                    icon = OpuixIcons.ComposeEdit,
                    contentDescription = strings.newChat,
                    key = "compose",
                    onClick = { state.startNewChat() },
                ),
                ConnectedIconButtonAction(
                    icon = OpuixIcons.MoreVertical,
                    contentDescription = strings.cdMoreOptions,
                    active = state.moreMenuOpen,
                    key = "more",
                    onClick = { state.moreMenuOpen = !state.moreMenuOpen },
                ),
            )
            else -> {
                val p = state.ghostFlight.value.coerceIn(0f, 1f)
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
                    if (!layout.showSearchInRail) {
                        add(
                            ConnectedIconButtonAction(
                                icon = OpuixIcons.Search,
                                contentDescription = strings.cdSearch,
                                key = "search",
                                visible = true,
                                onClick = { state.openHomeSearch() },
                            ),
                        )
                    }
                    add(
                        ConnectedIconButtonAction(
                            icon = if (state.snowEnabled) OpuixIcons.Snowflake else OpuixIcons.SnowflakeSlash,
                            contentDescription = strings.cdSnowToggle,
                            active = false,
                            key = "snow",
                            visible = !state.incognito,
                            onClick = { state.toggleSnow() },
                        ),
                    )
                    add(
                        ConnectedIconButtonAction(
                            icon = incogIcon,
                            contentDescription = if (state.incognito) strings.incognitoOffToast else strings.cdIncognito,
                            active = false,
                            iconAlpha = incogAlpha,
                            showPlaceholderCircle = false,
                            onBoundsInRoot = { state.ghostTopSlotCenter = it },
                            key = "incognito",
                            visible = true,
                            iconRotationDeg = incogRotation,
                            onClick = { state.toggleIncognito() },
                        ),
                    )
                }
            }
        }
        1 -> if (layout.showSearchInRail) {
            listOf(
                ConnectedIconButtonAction(
                    icon = OpuixIcons.FilterLines,
                    contentDescription = strings.cdFilterProjects,
                    active = hasActiveFilter || state.filterMenuOpen,
                    solidActive = hasActiveFilter,
                    onClick = { state.filterMenuOpen = !state.filterMenuOpen },
                ),
            )
        } else {
            listOf(
                ConnectedIconButtonAction(
                    icon = OpuixIcons.Search,
                    contentDescription = strings.cdSearch,
                    onClick = { state.openHomeSearch() },
                ),
                ConnectedIconButtonAction(
                    icon = OpuixIcons.MoreVertical,
                    contentDescription = strings.cdMoreOptions,
                    active = state.moreMenuOpen,
                    onClick = { state.moreMenuOpen = !state.moreMenuOpen },
                ),
            )
        }
        3 -> {
            val hasArtifactActiveFilter = state.artifactLayoutMode != 0 || state.artifactCategoryFilter != 0
            buildList {
                if (!layout.showSearchInRail) {
                    add(
                        ConnectedIconButtonAction(
                            icon = OpuixIcons.Search,
                            contentDescription = strings.cdSearch,
                            onClick = { state.openHomeSearch() },
                        ),
                    )
                }
                add(
                    ConnectedIconButtonAction(
                        icon = OpuixIcons.MoreVertical,
                        contentDescription = strings.cdMoreOptions,
                        active = hasArtifactActiveFilter || state.moreMenuOpen,
                        solidActive = hasArtifactActiveFilter,
                        onClick = { state.moreMenuOpen = !state.moreMenuOpen },
                    ),
                )
            }
        }
        else -> buildList {
            if (!layout.showSearchInRail) {
                add(
                    ConnectedIconButtonAction(
                        icon = OpuixIcons.Search,
                        contentDescription = strings.cdSearch,
                        onClick = { state.openHomeSearch() },
                    ),
                )
            }
            add(
                ConnectedIconButtonAction(
                    icon = OpuixIcons.MoreVertical,
                    contentDescription = strings.cdMoreOptions,
                    active = state.moreMenuOpen,
                    onClick = { state.moreMenuOpen = !state.moreMenuOpen },
                ),
            )
        }
    }

    Box(
        modifier = Modifier.onGloballyPositioned { coords ->
            val p = coords.positionInRoot()
            state.lastTopBarOrigin = Offset(
                p.x + coords.size.width - 48f,
                p.y + coords.size.height / 2f,
            )
        },
    ) {
        ChromeTopBar(
            title = when {
                state.voiceModeActive -> null
                isActiveChat -> activeChatTitle
                else -> activeCollapsingTitle
            },
            largeTitle = !state.voiceModeActive && activeCollapsingTitle != null,
            collapseProgress = activeCollapseProgress,
            inlineTitleOverride = if (state.isProjectsSelecting && !state.searchActive) {
                "${state.selectedProjectIds.size} ${strings.selectedSuffix}"
            } else {
                null
            },
            navigationIcon = when {
                state.voiceModeActive -> null
                state.isProjectsSelecting -> OpuixIcons.Close
                layout.isExpandedWidth && !state.listPaneExpanded -> OpuixIcons.SidebarSimple
                else -> OpuixIcons.MenuAsymmetric
            },
            navigationDescription = when {
                state.isProjectsSelecting -> strings.closeBtn
                layout.isExpandedWidth && !state.listPaneExpanded -> strings.cdToggleSidebar
                else -> strings.cdOpenMenu
            },
            onNavigationClick = if (state.voiceModeActive) {
                null
            } else {
                {
                    when {
                        state.isProjectsSelecting -> state.selectedProjectIds = emptySet()
                        layout.isExpandedWidth && !state.listPaneExpanded -> state.listPaneExpanded = true
                        else -> state.drawerOpen = true
                    }
                }
            },
            actions = topActions,
            searchActive = state.searchActive,
            searchQuery = state.searchQuery,
            onSearchQueryChange = { state.searchQuery = it },
            onSearchClose = { state.closeSearch() },
            onSearchSubmit = {
                val trimmed = state.searchQuery.trim()
                if (trimmed.isNotEmpty() && trimmed !in state.recentSearches) {
                    state.recentSearches.add(0, trimmed)
                    if (state.recentSearches.size > 6) state.recentSearches.removeAt(state.recentSearches.lastIndex)
                }
            },
            searchPlaceholder = strings.searchPlaceholder,
        )
    }
}

@Composable
private fun GalleryHomeFloatingOverlay(
    state: GalleryAppState,
    layout: GalleryLayoutMetrics,
    overlayMode: HomeOverlayMode,
    showHomeSnow: Boolean,
    snowfallState: SnowfallState,
    snowTiltX: Float,
) {
    val strings = state.strings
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

    AnimatedContent(
        targetState = overlayMode,
        transitionSpec = {
            fadeIn(tween(180)) togetherWith fadeOut(tween(120))
        },
        label = "tabOverlay",
    ) { mode ->
        when (mode) {
            HomeOverlayMode.Composer -> ComposerBar(
                value = state.promptText,
                onValueChange = { state.promptText = it },
                placeholder = if (state.incognito) {
                    strings.composerPlaceholderIncognito
                } else {
                    strings.composerPlaceholder
                },
                snowfallEnabled = showHomeSnow,
                snowfallState = snowfallState,
                snowTiltX = snowTiltX,
                onAttachClick = { state.attachMenuOpen = !state.attachMenuOpen },
                onMicClick = {
                    state.transcribingJob?.cancel()
                    state.isTranscribing = false
                    state.attachMenuOpen = false
                    state.micMonitor.start(
                        onGranted = { state.isDictating = true },
                        onDenied = { state.isDictating = false },
                    )
                },
                onVoiceClick = { state.openVoiceMode() },
                showVoiceShortcutWhenTyped = true,
                onPrimaryActionClick = {
                    if (state.promptText.isNotBlank()) {
                        state.sendMessage(state.promptText)
                    } else {
                        state.openVoiceMode()
                    }
                },
                attachMenuExpanded = state.attachMenuOpen,
                onFocusChange = { focused ->
                    state.composerFocused = focused
                    if (focused) {
                        state.modelCollapseJob?.cancel()
                    }
                    if (!state.usesSoftwareIme || layout.isShortHeight) {
                        state.composerExpandedPinned = focused
                    }
                },
                isFocusedExpanded = state.modelSheetOpen ||
                    state.composerExpandedPinned ||
                    (state.composerFocused && state.usesSoftwareIme && state.imeVisible),
                modelLabel = state.displayedModel.shortName,
                effortLabel = state.displayedEffortLabel,
                onModelClick = { state.openModelSheet() },
                isGenerating = state.isGenerating,
                onStopClick = { state.stopStreaming() },
                incognito = state.incognito,
                isDictating = state.isDictating,
                dictationLevel = state.micMonitor.level,
                dictationSampleSeq = state.micMonitor.sampleSeq,
                isTranscribing = state.isTranscribing,
                transcribingTitle = strings.dictationTranscribingTitle,
                transcribingSubtitle = strings.dictationTranscribingSubtitle,
                onCancelDictation = {
                    state.transcribingJob?.cancel()
                    state.isDictating = false
                    state.isTranscribing = false
                    state.micMonitor.stop()
                },
                onFinishDictation = {
                    state.isDictating = false
                    state.micMonitor.stop()
                    state.isTranscribing = true
                    state.transcribingJob?.cancel()
                    state.transcribingJob = state.coroutineScope.launch {
                        delay(650L)
                        state.isTranscribing = false
                        state.promptText = if (state.promptText.isBlank()) {
                            strings.sampleDictatedPrompt
                        } else {
                            "${state.promptText.trimEnd()} ${strings.sampleDictatedPrompt}"
                        }
                    }
                },
                onSendDictation = {
                    state.transcribingJob?.cancel()
                    state.isDictating = false
                    state.isTranscribing = false
                    state.micMonitor.stop()
                    val dictated = if (state.promptText.isBlank()) {
                        strings.sampleDictatedPrompt
                    } else {
                        "${state.promptText.trimEnd()} ${strings.sampleDictatedPrompt}"
                    }
                    state.sendMessage(dictated)
                },
                onTextFieldOriginInRootChanged = {
                    state.composerTextOriginInRoot = it
                },
                editingBannerLabel = if (state.editingMessageId != null) {
                    strings.editingMessageBanner
                } else {
                    null
                },
                onCancelEdit = {
                    state.editingMessageId = null
                    state.promptText = ""
                },
                attachMenuContent = {
                    DropdownMenu(
                        expanded = state.attachMenuOpen,
                        onDismissRequest = { state.attachMenuOpen = false },
                        options = attachOptions,
                        alignment = Alignment.BottomStart,
                        offsetDp = DpOffset(2.dp, (-52).dp),
                        transformOrigin = TransformOrigin(0f, 1f),
                        minWidth = 218.dp,
                        maxWidth = 224.dp,
                        onOptionSelected = { idx ->
                            when (idx) {
                                0 -> state.pushRoute(GalleryRoute.ComponentShowcase(ShowcaseCategory.NavigationChrome))
                                1 -> state.pushRoute(GalleryRoute.ComponentShowcase(ShowcaseCategory.MotionLab))
                                2 -> state.createProjectSheetOpen = true
                                5 -> state.showDialog = true
                                6 -> state.showSheet = true
                                else -> Unit
                            }
                        },
                    )
                },
            )
            HomeOverlayMode.VoiceDock -> Box(modifier = Modifier.fillMaxWidth()) {
                VoiceDockControls(
                    onClose = { state.closeVoiceMode() },
                    isMuted = state.voiceMuted,
                    onMuteToggle = {
                        state.voiceMuted = !state.voiceMuted
                        if (state.voiceMuted) {
                            state.voiceInterimCaption = null
                            state.voiceAssistantSpeaking = false
                        }
                    },
                    modelLabel = state.displayedModel.shortName,
                    onModelClick = { state.openModelSheet() },
                    onAttachClick = { state.voiceAttachMenuOpen = !state.voiceAttachMenuOpen },
                    isSpeakerMuted = state.voiceSpeakerMuted,
                    onSpeakerToggle = { state.voiceSpeakerMuted = !state.voiceSpeakerMuted },
                    isConnecting = state.voiceSeconds < 1,
                    hideCenterMic = state.voiceAttachMenuOpen,
                    interimCaption = state.voiceInterimCaption,
                )
                DropdownMenu(
                    expanded = state.voiceAttachMenuOpen,
                    onDismissRequest = { state.voiceAttachMenuOpen = false },
                    options = attachOptions,
                    alignment = Alignment.BottomStart,
                    offsetDp = DpOffset(14.dp, (-72).dp),
                    transformOrigin = TransformOrigin(0f, 1f),
                    minWidth = 218.dp,
                    maxWidth = 224.dp,
                    onOptionSelected = { idx ->
                        state.voiceAttachMenuOpen = false
                        when (idx) {
                            0 -> {
                                state.micMonitor.stop()
                                state.voiceModeActive = false
                                state.pushRoute(GalleryRoute.ComponentShowcase(ShowcaseCategory.NavigationChrome))
                            }
                            1 -> {
                                state.micMonitor.stop()
                                state.voiceModeActive = false
                                state.pushRoute(GalleryRoute.ComponentShowcase(ShowcaseCategory.MotionLab))
                            }
                            2 -> {
                                state.micMonitor.stop()
                                state.voiceModeActive = false
                                state.createProjectSheetOpen = true
                            }
                            5 -> state.showDialog = true
                            6 -> state.showSheet = true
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
                        state.clearFocus()
                        state.hideKeyboard()
                        state.createProjectSheetOpen = true
                    },
                )
            }
            HomeOverlayMode.None -> Unit
        }
    }
}

@Composable
private fun GalleryHomeBottomBar(
    state: GalleryAppState,
    layout: GalleryLayoutMetrics,
) {
    val navItems = rememberGalleryNavItems(state.strings)
    val resolvedStyle = when (state.navBarStyle) {
        1 -> NavigationBarStyle.FloatingPill
        2 -> NavigationBarStyle.Docked
        else -> NavigationBarStyle.Minimal
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onSizeChanged { state.compactNavBarHeightPx = it.height },
    ) {
        NavigationBar(
            items = navItems,
            selectedIndex = state.currentTab,
            onSelect = { targetIdx ->
                val wasScrub = state.scrubDraggedInGesture
                state.lastTabSwitchWasScrub = wasScrub
                state.scrubDraggedInGesture = false
                state.navScrubState = null
                state.attachMenuOpen = false
                state.filterMenuOpen = false
                state.moreMenuOpen = false
                state.selectedProjectIds = emptySet()
                if (targetIdx == 0 && state.currentTab == 0 && !wasScrub) {
                    state.recentsAutoFocusSearch = false
                    state.recentsQuery = ""
                    state.recentsPageOpen = !state.recentsPageOpen
                } else {
                    state.recentsPageOpen = false
                    state.recentsAutoFocusSearch = false
                    state.currentTab = targetIdx
                }
            },
            style = resolvedStyle,
            showLabels = state.showNavLabels || resolvedStyle == NavigationBarStyle.Docked,
            onScrubProgressChanged = { scrubState ->
                if (scrubState.isActive && scrubState.hasDraggedOffOrigin) {
                    state.scrubDraggedInGesture = true
                    state.lastTabSwitchWasScrub = true
                    if (state.recentsPageOpen) {
                        state.recentsPageOpen = false
                        state.recentsAutoFocusSearch = false
                    }
                }
                state.navScrubState = if (scrubState.isActive) scrubState else null
            },
            tabLongPressActions = { tabIdx -> state.tabQuickActions(tabIdx, layout.isExpandedWidth) },
        )
    }
}

@Composable
private fun GalleryHomeTabContent(
    state: GalleryAppState,
    overlayPadding: PaddingValues,
    projectsNested: NestedScrollConnection,
    codeNested: NestedScrollConnection,
    artifactsNested: NestedScrollConnection,
    findInChatMatches: List<ChatTextMatch>,
    sheetContentAlpha: Float,
    isScrubActive: Boolean,
    scrubPosition: Float,
) {
    val strings = state.strings
    val voiceStatusText = when {
        state.voiceMuted -> strings.voiceMuted
        state.voiceSeconds < 2 -> strings.voiceConnecting
        else -> strings.voiceListening
    }

    val renderTabPage: @Composable (Int) -> Unit = { tab ->
        when (tab) {
            0 -> ChatHomeTab(
                padding = overlayPadding,
                incognito = state.incognito,
                snowEnabled = state.snowEnabled,
                useSerifResponse = state.responseFont == 1,
                isGenerating = state.isGenerating,
                voiceModeActive = state.voiceModeActive,
                voiceStatusText = voiceStatusText,
                voiceMuted = state.voiceMuted,
                incognitoProgress = state.ghostFlight.value,
                greetingIndex = state.homeGreetingIdx,
                messages = state.chatMessages,
                onCycleGreeting = {
                    state.homeGreetingIdx = pickNextRandomGreeting(strings, state.homeGreetingIdx)
                },
                onHeroEmblemCenterChanged = { state.heroEmblemCenter = it },
                onOpenThinking = { state.selectedThinkingMessage = it },
                onEditUserMessage = { targetMsg ->
                    state.editingMessageId = targetMsg.id
                    state.promptText = targetMsg.text
                    state.composerExpandedPinned = true
                },
                onSelectTextUserMessage = { targetMsg ->
                    state.selectTextSheetContent = targetMsg.text
                },
                onRegenerate = { msgId -> state.regenerateMessage(msgId) },
                onFeedback = { state.showFeedbackThanksToast() },
                findQuery = if (state.findInChatActive) state.findInChatQuery else "",
                findMatches = findInChatMatches,
                activeFindMatchIndex = state.findInChatMatchIndex,
                lastSentBubbleLaunch = state.lastSentBubbleLaunch,
                editingMessageId = state.editingMessageId,
                canCollapseComposer = (state.composerExpandedPinned || state.imeVisible) &&
                    !state.voiceModeActive &&
                    !state.isDictating &&
                    state.promptText.isBlank(),
                onCollapseComposer = {
                    state.clearFocus()
                    state.hideKeyboard()
                    state.composerExpandedPinned = false
                },
            )
            1 -> Box(modifier = Modifier.fillMaxSize().nestedScroll(projectsNested)) {
                ProjectsTab(
                    padding = overlayPadding,
                    scrollState = state.projectsScrollState,
                    onOpenShowcase = { cat -> state.pushRoute(GalleryRoute.ComponentShowcase(cat)) },
                    onOpenComponentPreview = { comp ->
                        state.pushRoute(GalleryRoute.ComponentPreview(comp))
                    },
                    onOpenCreateSheet = { state.createProjectSheetOpen = true },
                )
            }
            2 -> Box(modifier = Modifier.fillMaxSize().nestedScroll(codeNested)) {
                CodeTab(
                    padding = overlayPadding,
                    scrollState = state.codeScrollState,
                    onOpenSettings = { state.pushRoute(GalleryRoute.Settings) },
                    onOpenShowcase = { cat -> state.pushRoute(GalleryRoute.ComponentShowcase(cat)) },
                    onToast = { msg -> state.showToast(msg, null, null) },
                )
            }
            else -> Box(modifier = Modifier.fillMaxSize().nestedScroll(artifactsNested)) {
                ArtifactsTab(
                    padding = overlayPadding,
                    listState = state.artifactsListState,
                    artifacts = state.artifacts,
                    layoutMode = state.artifactLayoutMode,
                    onLayoutModeChange = { state.artifactLayoutMode = it },
                    categoryFilter = state.artifactCategoryFilter,
                    onCategoryFilterChange = { state.artifactCategoryFilter = it },
                    onExploreMediaGallery = { state.pushRoute(GalleryRoute.ExploreMediaGallery) },
                    onSelectMediaItem = { state.selectedMediaDetail = it },
                    onOpenArtifact = { id -> state.pushRoute(GalleryRoute.ArtifactDetail(id)) },
                    onOpenIconCatalog = { state.pushRoute(GalleryRoute.IconCatalog) },
                )
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = sheetContentAlpha },
    ) {
        if (isScrubActive && state.navScrubState != null) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds(),
            ) {
                val widthPx = with(state.density) { maxWidth.toPx() }.coerceAtLeast(1f)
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
                targetState = state.currentTab,
                transitionSpec = {
                    val direction = when {
                        state.lastTabSwitchWasScrub -> 0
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
}

@Composable
private fun GalleryFindInChatBar(
    state: GalleryAppState,
    isActiveChat: Boolean,
    matchTotal: Int,
    modifier: Modifier = Modifier,
) {
    val strings = state.strings
    AnimatedVisibility(
        visible = isActiveChat && state.findInChatActive,
        enter = fadeIn(tween(150)),
        exit = fadeOut(tween(120)),
        modifier = modifier,
    ) {
        val findColors = OpuixTheme.colors
        val findFocusRequester = remember { FocusRequester() }
        LaunchedEffect(state.findInChatActive) {
            if (state.findInChatActive) {
                findFocusRequester.requestFocus()
            }
        }
        val hasQuery = state.findInChatQuery.trim().isNotEmpty()
        val counterLabel = when {
            !hasQuery -> null
            matchTotal == 0 -> strings.findInChatNoMatches
            else -> strings.findInChatCounter(
                currentOneBased = state.findInChatMatchIndex.coerceIn(0, matchTotal - 1) + 1,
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
                value = state.findInChatQuery,
                onValueChange = { state.findInChatQuery = it },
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
                            state.findInChatMatchIndex = (state.findInChatMatchIndex + 1) % matchTotal
                        }
                    },
                ),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(findFocusRequester),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (state.findInChatQuery.isEmpty()) {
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
                                state.findInChatMatchIndex = (state.findInChatMatchIndex - 1 + matchTotal) % matchTotal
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
                                state.findInChatMatchIndex = (state.findInChatMatchIndex + 1) % matchTotal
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
                            state.findInChatActive = false
                            state.findInChatQuery = ""
                            state.findInChatMatchIndex = 0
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
}

@Composable
private fun GalleryRecentsOverlay(
    state: GalleryAppState,
    layout: GalleryLayoutMetrics,
) {
    // Chat Tab Reselect <-> RecentsFullScreenView (165ms stationary crossfade above persistent Bottom Nav Bar)
    val recentsNavClearance = if (!layout.isMediumWidth && !state.imeVisible) {
        with(state.density) { state.compactNavBarHeightPx.toDp() }
    } else {
        0.dp
    }
    AnimatedVisibility(
        visible = state.currentTab == 0 && state.recentsPageOpen && !state.voiceModeActive,
        enter = fadeIn(tween(165)),
        exit = fadeOut(tween(165)),
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = recentsNavClearance)
            .zIndex(4f),
    ) {
        RecentsFullScreenView(
            query = state.recentsQuery,
            onQueryChange = { state.recentsQuery = it },
            recents = state.drawerRecents.toList(),
            activeRecentId = state.activeRecentId,
            recentFilter = state.drawerRecentFilter,
            onSelectFilter = { state.drawerRecentFilter = it },
            autoFocusSearch = state.recentsAutoFocusSearch,
            onBack = {
                state.recentsPageOpen = false
                state.recentsAutoFocusSearch = false
                state.recentsQuery = ""
            },
            onSelectRecent = { picked ->
                state.recentsPageOpen = false
                state.recentsAutoFocusSearch = false
                state.recentsQuery = ""
                state.openRecentItem(picked)
            },
            onNewChat = { state.startNewChat() },
            bottomInsetPadding = if (layout.isMediumWidth) {
                with(state.density) { WindowInsets.navigationBars.getBottom(state.density).toDp() }
            } else {
                0.dp
            },
        )
    }
}

@Composable
private fun GalleryGhostFlightOverlay(
    state: GalleryAppState,
) {
    // Interruptible Parabolic Overhead Ghost Flight Overlay (top-right slot <-> center hero)
    val p = state.ghostFlight.value.coerceIn(0f, 1f)
    if (p in 0.01f..0.99f &&
        state.currentTab == 0 &&
        state.chatMessages.isEmpty() &&
        !state.voiceModeActive &&
        !state.recentsPageOpen &&
        state.ghostTopSlotCenter != Offset.Zero &&
        state.heroEmblemCenter != Offset.Zero
    ) {
        val start = state.ghostTopSlotCenter - state.homeRootOrigin
        val end = state.heroEmblemCenter - state.homeRootOrigin
        // Uniform-parameter parabolic trajectory so Quadratic Ease-Out p(t) = 1-(1-t)^2
        // delivers exact linear velocity deceleration v(t) = v0 * (1 - t/T) to screen center
        val arcLiftPx = with(state.density) { 34.dp.toPx() }
        val posX = start.x + (end.x - start.x) * p
        val posY = start.y + (end.y - start.y) * p - 4f * arcLiftPx * p * (1f - p)
        val sizeDp = (22f + (50f - 22f) * p).dp
        val sizePx = with(state.density) { sizeDp.toPx() }
        val dirProgress = if (state.incognito) p else (1f - p)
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
}

@Composable
private fun GalleryHomeTopMenus(
    state: GalleryAppState,
    isActiveChat: Boolean,
    activeChatTitle: String?,
    modifier: Modifier = Modifier,
) {
    val strings = state.strings
    val darkTheme = state.darkTheme

    val filterOptions = remember(state.projectFilter, state.projectSort, strings) {
        listOf(
            DropdownOption(
                label = strings.drawerFilterAll,
                icon = OpuixIcons.Layers,
                sectionHeaderBefore = strings.filterChipPrefix,
                selected = state.projectFilter == ProjectFilter.All,
            ),
            DropdownOption(
                label = strings.drawerFilterPinned,
                icon = OpuixIcons.Pin,
                selected = state.projectFilter == ProjectFilter.Pinned,
            ),
            DropdownOption(
                label = strings.drawerFilterWorking,
                icon = OpuixIcons.Play,
                selected = state.projectFilter == ProjectFilter.Active,
            ),
            DropdownOption(
                label = strings.sortRecentShort,
                icon = OpuixIcons.History,
                dividerBefore = true,
                sectionHeaderBefore = strings.menuSectionSortBy,
                selected = state.projectSort == ProjectSort.Recent,
            ),
            DropdownOption(
                label = strings.sortNameShort,
                icon = OpuixIcons.Sort,
                selected = state.projectSort == ProjectSort.Name,
            ),
        )
    }

    val moreOptions = remember(darkTheme, state.highContrast, state.navBarStyle, strings) {
        val nextNavLabel = when ((state.navBarStyle + 1) % 3) {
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
                if (state.highContrast) strings.moreHighContrastOn else strings.moreHighContrastOff,
                icon = OpuixIcons.Palette,
            ),
            DropdownOption("${strings.moreNavBarPrefix} $nextNavLabel", icon = OpuixIcons.Sliders),
            DropdownOption(strings.moreMotionLab, icon = OpuixIcons.Sparkles, dividerBefore = true),
            DropdownOption(strings.moreSettings, icon = OpuixIcons.SettingsGear),
        )
    }

    val artifactsMoreOptions = remember(
        state.artifactLayoutMode,
        state.artifactCategoryFilter,
        darkTheme,
        strings,
    ) {
        listOf(
            DropdownOption(
                label = strings.artifactsLayoutLarge,
                icon = OpuixIcons.Layers,
                sectionHeaderBefore = strings.menuSectionLayout,
                selected = state.artifactLayoutMode == 0,
            ),
            DropdownOption(
                label = strings.artifactsLayoutSmallGrid,
                icon = OpuixIcons.Shapes,
                selected = state.artifactLayoutMode == 1,
            ),
            DropdownOption(
                label = strings.artifactsFilterAll,
                icon = OpuixIcons.FilterLines,
                dividerBefore = true,
                sectionHeaderBefore = strings.menuSectionCategory,
                selected = state.artifactCategoryFilter == 0,
            ),
            DropdownOption(
                label = strings.artifactsFilterVisuals,
                icon = OpuixIcons.Palette,
                selected = state.artifactCategoryFilter == 1,
            ),
            DropdownOption(
                label = strings.artifactsFilterProductivityData,
                icon = OpuixIcons.UsageGauge,
                selected = state.artifactCategoryFilter == 2,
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

    val activeChatMoreOptions = remember(activeChatTitle, state.activeChatPinned, strings) {
        buildList {
            if (!activeChatTitle.isNullOrBlank()) {
                add(DropdownOption(label = activeChatTitle, enabled = false))
            }
            add(
                DropdownOption(
                    label = if (state.activeChatPinned) strings.cdUnpin else strings.cdPin,
                    icon = if (state.activeChatPinned) OpuixIcons.PinFilled else OpuixIcons.Pin,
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

    Box(modifier = modifier) {
        DropdownMenu(
            expanded = state.filterMenuOpen,
            onDismissRequest = { state.filterMenuOpen = false },
            options = filterOptions,
            selectedIndex = -1,
            alignment = Alignment.TopEnd,
            transformOrigin = TransformOrigin(1f, 0f),
            minWidth = 204.dp,
            maxWidth = 248.dp,
            onOptionSelected = { idx ->
                when (idx) {
                    0 -> state.projectFilter = ProjectFilter.All
                    1 -> state.projectFilter = ProjectFilter.Pinned
                    2 -> state.projectFilter = ProjectFilter.Active
                    3 -> state.projectSort = ProjectSort.Recent
                    4 -> state.projectSort = ProjectSort.Name
                }
            },
        )
        DropdownMenu(
            expanded = state.moreMenuOpen,
            onDismissRequest = { state.moreMenuOpen = false },
            options = when {
                isActiveChat -> activeChatMoreOptions
                state.currentTab == 3 -> artifactsMoreOptions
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
                            state.activeChatPinned = !state.activeChatPinned
                            state.activeRecentId?.let { rid ->
                                val rIdx = state.drawerRecents.indexOfFirst { it.id == rid }
                                if (rIdx >= 0) {
                                    state.drawerRecents[rIdx] = state.drawerRecents[rIdx].copy(pinned = state.activeChatPinned)
                                }
                            }
                            state.showToast(
                                if (state.activeChatPinned) strings.drawerPinnedToast else strings.drawerUnpinnedToast,
                                null,
                                null,
                            )
                        }
                        1 -> state.shareSheetOpen = true
                        2 -> {
                            state.renameDraft = activeChatTitle.orEmpty()
                            state.renameDialogOpen = true
                        }
                        3 -> state.outlineSheetOpen = true
                        4 -> {
                            state.findInChatQuery = ""
                            state.findInChatMatchIndex = 0
                            state.findInChatActive = true
                        }
                        5 -> state.showToast(strings.chatAddedToProjectToast, null, null)
                        6 -> state.pushRoute(GalleryRoute.AddTextContent(projectId = null))
                        7 -> state.deleteChatDialogOpen = true
                    }
                } else if (state.currentTab == 3) {
                    when (idx) {
                        0 -> state.artifactLayoutMode = 0
                        1 -> state.artifactLayoutMode = 1
                        2 -> state.artifactCategoryFilter = 0
                        3 -> state.artifactCategoryFilter = 1
                        4 -> state.artifactCategoryFilter = 2
                        5 -> state.pushRoute(GalleryRoute.ExploreMediaGallery)
                        6 -> state.applyColorMode(if (darkTheme) 0 else 1, tapOrigin)
                        7 -> state.pushRoute(GalleryRoute.Settings)
                    }
                } else {
                    when (idx) {
                        0 -> state.applyColorMode(if (darkTheme) 0 else 1, tapOrigin)
                        1 -> state.highContrast = !state.highContrast
                        2 -> state.navBarStyle = (state.navBarStyle + 1) % 3
                        3 -> state.pushRoute(GalleryRoute.ComponentShowcase(ShowcaseCategory.MotionLab))
                        4 -> state.pushRoute(GalleryRoute.Settings)
                    }
                }
            },
        )
    }
}

@Composable
private fun GalleryNavHost(
    state: GalleryAppState,
    layout: GalleryLayoutMetrics,
    revealedDark: Boolean,
    workspaceBackStack: List<GalleryRoute>,
    expandedSettingsModalOpen: Boolean,
    snowfallState: SnowfallState,
) {
    OpuixAospNavHost(
        backStack = workspaceBackStack,
        onPop = { state.popRoute() },
        enabled = workspaceBackStack.size > 1 &&
            !state.hasOverlayAboveDrawer &&
            !expandedSettingsModalOpen &&
            !state.drawerOpen,
        aospEffectsEnabled = state.aospEffectsEnabled,
        transitionStyle = state.aospTransitionStyle,
        enableCornerClip = state.aospCornerClip,
        enableBackdropDim = state.aospBackdropDim,
        modifier = Modifier.fillMaxSize(),
    ) { route ->
        when (route) {
            GalleryRoute.Home -> GalleryHomeRoute(
                state = state,
                layout = layout,
                revealedDark = revealedDark,
                snowfallState = snowfallState,
            )

            GalleryRoute.Settings,
            GalleryRoute.SettingsAppearance,
            GalleryRoute.SettingsCapabilities,
            GalleryRoute.SettingsNavigation,
            GalleryRoute.SettingsOverlays,
            GalleryRoute.SettingsAbout,
            GalleryRoute.SettingsLicenses,
            -> GallerySettingsRoute(route = route, state = state)

            is GalleryRoute.ComponentShowcase -> ComponentShowcasePage(
                category = route.category,
                colorMode = state.colorMode,
                onColorModeChange = { mode, origin -> state.applyColorMode(mode, origin) },
                isDark = revealedDark,
                onOpenVoiceMode = { state.openVoiceMode() },
                onOpenExploreMedia = { state.pushRoute(GalleryRoute.ExploreMediaGallery) },
                onOpenCategory = { targetCat ->
                    state.pushRoute(GalleryRoute.ComponentShowcase(targetCat))
                },
                onOpenComponentPreview = { comp ->
                    state.pushRoute(GalleryRoute.ComponentPreview(comp))
                },
                onToggleTheme = { origin ->
                    state.applyColorMode(if (state.darkTheme) 0 else 1, origin ?: state.lastTopBarOrigin)
                },
                onBack = { state.popRoute() },
                onShowToast = { msg, action -> state.showToast(msg, action) {} },
                snackbarState = state.snackbarState,
                onOpenAddTextContent = { state.pushRoute(GalleryRoute.AddTextContent()) },
            )

            is GalleryRoute.ComponentPreview -> ComponentPreviewPage(
                component = route.component,
                colorMode = state.colorMode,
                onColorModeChange = { mode, origin -> state.applyColorMode(mode, origin) },
                isDark = revealedDark,
                onOpenVoiceMode = { state.openVoiceMode() },
                onOpenExploreMedia = { state.pushRoute(GalleryRoute.ExploreMediaGallery) },
                onOpenAddTextContent = { state.pushRoute(GalleryRoute.AddTextContent()) },
                onToggleTheme = { origin ->
                    state.applyColorMode(if (state.darkTheme) 0 else 1, origin ?: state.lastTopBarOrigin)
                },
                onBack = { state.popRoute() },
                onShowToast = { msg, action -> state.showToast(msg, action) {} },
                snackbarState = state.snackbarState,
            )

            is GalleryRoute.ProjectDetail -> {
                val project = state.projects.firstOrNull { it.id == route.projectId } ?: state.projects.first()
                ProjectDetailPage(
                    project = project,
                    onBack = { state.popRoute() },
                    onTogglePin = {
                        val idx = state.projects.indexOfFirst { it.id == project.id }
                        if (idx >= 0) {
                            state.projects[idx] = state.projects[idx].copy(pinned = !state.projects[idx].pinned)
                        }
                    },
                    onToggleActive = {
                        val idx = state.projects.indexOfFirst { it.id == project.id }
                        if (idx >= 0) {
                            state.projects[idx] = state.projects[idx].copy(active = !state.projects[idx].active)
                        }
                    },
                    onOpenShowcase = { cat -> state.pushRoute(GalleryRoute.ComponentShowcase(cat)) },
                    onShowToast = { msg -> state.showToast(msg, null, null) },
                    snackbarState = state.snackbarState,
                    onSaveInstructions = { text ->
                        val idx = state.projects.indexOfFirst { it.id == project.id }
                        if (idx >= 0) {
                            state.projects[idx] = state.projects[idx].copy(instructions = text)
                        }
                    },
                    onAddTextContent = {
                        state.pushRoute(GalleryRoute.AddTextContent(projectId = project.id))
                    },
                )
            }

            is GalleryRoute.ArtifactDetail -> {
                val artifact = state.artifacts.firstOrNull { it.id == route.artifactId } ?: state.artifacts.first()
                ArtifactDetailPage(
                    artifact = artifact,
                    onBack = { state.popRoute() },
                    onShowToast = { msg -> state.showToast(msg, null, null) },
                    snackbarState = state.snackbarState,
                )
            }

            GalleryRoute.ExploreMediaGallery -> ExploreMediaGalleryPage(
                onBack = { state.popRoute() },
                onSelectMediaItem = { state.selectedMediaDetail = it },
                onShowToast = { msg -> state.showToast(msg, null, null) },
                snackbarState = state.snackbarState,
            )

            GalleryRoute.IconCatalog -> IconCatalogPage(
                onBack = { state.popRoute() },
                onSelectIcon = { name, icon -> state.selectedIconDetail = name to icon },
                snackbarState = state.snackbarState,
            )

            is GalleryRoute.AddTextContent -> AddTextContentPage(
                onBack = { state.popRoute() },
                onSave = { docTitle, docContent ->
                    if (route.projectId != null) {
                        val idx = state.projects.indexOfFirst { it.id == route.projectId }
                        if (idx >= 0) {
                            state.projects[idx] = state.projects[idx].copy(
                                filesCount = state.projects[idx].filesCount + 1,
                                updatedLabel = state.strings.justNowLabel,
                                updatedLabelZh = state.strings.justNowLabel,
                            )
                        }
                    } else if (docTitle.isNotBlank() || docContent.isNotBlank()) {
                        val snippet = if (docTitle.isNotBlank()) "[$docTitle]\n$docContent" else docContent
                        state.promptText = if (state.promptText.isBlank()) snippet else "${state.promptText.trimEnd()}\n\n$snippet"
                    }
                    state.popRoute()
                    state.showToast(state.strings.savedContentToast, null, null)
                },
            )
        }
    }
}

@Composable
private fun GallerySettingsRoute(
    route: GalleryRoute,
    state: GalleryAppState,
) {
    when (route) {
        GalleryRoute.Settings -> SettingsPage(
            language = state.language,
            onLanguageChange = { state.language = it },
            onBack = { state.popRoute() },
            onOpenShowcaseHub = { state.popToHome(targetTab = 1) },
            onOpenAppearance = { state.pushRoute(GalleryRoute.SettingsAppearance) },
            onOpenCapabilities = { state.pushRoute(GalleryRoute.SettingsCapabilities) },
            onOpenNavigation = { state.pushRoute(GalleryRoute.SettingsNavigation) },
            onOpenOverlays = { state.pushRoute(GalleryRoute.SettingsOverlays) },
            onOpenAbout = { state.pushRoute(GalleryRoute.SettingsAbout) },
            onOpenLicenses = { state.pushRoute(GalleryRoute.SettingsLicenses) },
            onOpenTypographyShowcase = {
                state.pushRoute(GalleryRoute.ComponentShowcase(ShowcaseCategory.TypographySurfaces))
            },
            onShowToast = { msg -> state.showToast(msg, null, null) },
            onReset = { state.resetDemoState() },
            snackbarState = state.snackbarState,
        )

        GalleryRoute.SettingsAppearance -> SettingsAppearancePage(
            language = state.language,
            onLanguageChange = { state.language = it },
            colorMode = state.colorMode,
            onColorModeChange = { mode, origin -> state.applyColorMode(mode, origin) },
            highContrast = state.highContrast,
            onHighContrastChange = { state.highContrast = it },
            monetEnabled = state.monetEnabled,
            onMonetEnabledChange = { state.monetEnabled = it },
            wallpaperColorSupported = state.wallpaperColorSupported,
            monetKeyIndex = state.monetKeyIndex,
            onMonetKeyIndexChange = { state.monetKeyIndex = it },
            monetPaletteStyle = state.monetPaletteStyle,
            onMonetPaletteStyleChange = { state.monetPaletteStyle = it },
            monetColorSpec = state.monetColorSpec,
            onMonetColorSpecChange = { state.monetColorSpec = it },
            globalUiScale = state.globalUiScale,
            onGlobalUiScaleChange = { state.globalUiScale = it },
            aospEffectsEnabled = state.aospEffectsEnabled,
            onAospEffectsEnabledChange = { state.aospEffectsEnabled = it },
            aospTransitionStyle = state.aospTransitionStyle,
            onAospTransitionStyleChange = { state.aospTransitionStyle = it },
            aospCornerClip = state.aospCornerClip,
            onAospCornerClipChange = { state.aospCornerClip = it },
            aospBackdropDim = state.aospBackdropDim,
            onAospBackdropDimChange = { state.aospBackdropDim = it },
            responseFont = state.responseFont,
            onResponseFontChange = { state.responseFont = it },
            onBack = { state.popRoute() },
            onOpenTypographyShowcase = {
                state.pushRoute(GalleryRoute.ComponentShowcase(ShowcaseCategory.TypographySurfaces))
            },
            snackbarState = state.snackbarState,
        )

        GalleryRoute.SettingsCapabilities -> SettingsCapabilitiesPage(
            toolAccess = state.toolAccess,
            onToolAccessChange = { state.toolAccess = it },
            capVisualizations = state.capVisualizations,
            onCapVisualizationsChange = { state.capVisualizations = it },
            capCodeExec = state.capCodeExec,
            onCapCodeExecChange = { state.capCodeExec = it },
            capNetwork = state.capNetwork,
            onCapNetworkChange = { state.capNetwork = it },
            onBack = { state.popRoute() },
            snackbarState = state.snackbarState,
        )

        GalleryRoute.SettingsNavigation -> SettingsNavigationPage(
            navBarStyle = state.navBarStyle,
            onNavBarStyleChange = { state.navBarStyle = it },
            showNavLabels = state.showNavLabels,
            onShowNavLabelsChange = { state.showNavLabels = it },
            aospEffectsEnabled = state.aospEffectsEnabled,
            onAospEffectsEnabledChange = { state.aospEffectsEnabled = it },
            aospTransitionStyle = state.aospTransitionStyle,
            onAospTransitionStyleChange = { state.aospTransitionStyle = it },
            aospCornerClip = state.aospCornerClip,
            onAospCornerClipChange = { state.aospCornerClip = it },
            aospBackdropDim = state.aospBackdropDim,
            onAospBackdropDimChange = { state.aospBackdropDim = it },
            onBack = { state.popRoute() },
            onOpenMotionLab = {
                state.pushRoute(GalleryRoute.ComponentShowcase(ShowcaseCategory.MotionLab))
            },
            snackbarState = state.snackbarState,
        )

        GalleryRoute.SettingsOverlays -> SettingsOverlaysPage(
            onBack = { state.popRoute() },
            onOpenDialog = { state.showDialog = true },
            onOpenSheet = { state.showSheet = true },
            onShowToast = { msg -> state.showToast(msg, state.strings.undoLabel) {} },
            snackbarState = state.snackbarState,
        )

        GalleryRoute.SettingsAbout -> SettingsAboutPage(
            onBack = { state.popRoute() },
            onOpenLicenses = { state.pushRoute(GalleryRoute.SettingsLicenses) },
            onShowToast = { msg -> state.showToast(msg, null, null) },
            snackbarState = state.snackbarState,
        )

        GalleryRoute.SettingsLicenses -> SettingsLicensesPage(
            onBack = { state.popRoute() },
            snackbarState = state.snackbarState,
        )

        else -> Unit
    }
}

@Composable
private fun GalleryNavigationRail(
    state: GalleryAppState,
    layout: GalleryLayoutMetrics,
    currentTopRoute: GalleryRoute,
) {
    val strings = state.strings
    val navItems = rememberGalleryNavItems(strings)
    OpuixNavigationRail(
        items = navItems,
        selectedIndex = state.currentTab,
        onSelect = { targetIdx ->
            state.lastTabSwitchWasScrub = false
            state.scrubDraggedInGesture = false
            state.attachMenuOpen = false
            state.filterMenuOpen = false
            state.moreMenuOpen = false
            state.selectedProjectIds = emptySet()
            if (targetIdx == 0 && state.currentTab == 0 && state.backStack.size == 1) {
                state.recentsAutoFocusSearch = false
                state.recentsQuery = ""
                state.recentsPageOpen = !state.recentsPageOpen
            } else {
                state.recentsPageOpen = false
                state.recentsAutoFocusSearch = false
                state.popToHome(targetTab = targetIdx)
            }
        },
        onPrimaryActionClick = {
            if (state.currentTab == 1) {
                state.createProjectSheetOpen = true
            } else {
                state.startNewChat()
            }
        },
        primaryActionIcon = OpuixIcons.Add,
        primaryActionDescription = if (state.currentTab == 1) strings.newProjectFab else strings.newChat,
        showSearchAction = !layout.isShortHeight,
        searchActive = state.searchActive,
        onSearchClick = {
            if (state.backStack.lastOrNull() != GalleryRoute.Home) {
                state.popToHome(targetTab = state.currentTab)
            }
            state.searchActive = !state.searchActive
        },
        searchDescription = strings.cdSearch,
        onSettingsClick = {
            if (layout.isExpandedWidth && state.isSettingsRoute(currentTopRoute)) {
                state.popAllSettings()
            } else {
                state.pushRoute(GalleryRoute.Settings)
            }
        },
        settingsDescription = strings.cdSettings,
        settingsContent = {
            OpuixBrandMark(
                size = 26.dp,
                contentDescription = strings.cdSettings,
            )
        },
        tabLongPressActions = { tabIdx -> state.tabQuickActions(tabIdx, layout.isExpandedWidth) },
    )
}

@Composable
private fun GalleryExpandedMiddlePaneContainer(
    state: GalleryAppState,
    workspaceBackStack: List<GalleryRoute>,
) {
    val density = state.density
    AnimatedVisibility(
        visible = state.listPaneExpanded,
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
                    .width(state.listPaneWidthDp)
                    .fillMaxHeight()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(vertical = 10.dp)
                    .clip(middlePaneShape)
                    .background(OpuixTheme.colors.surfaceSheet, middlePaneShape)
                    .border(0.75.dp, OpuixTheme.colors.sheetTopHairline, middlePaneShape),
            ) {
                ExpandedMiddleListPane(
                    currentTab = state.currentTab,
                    recents = state.drawerRecents,
                    activeRecentId = state.activeRecentId,
                    recentFilter = state.drawerRecentFilter,
                    filterMenuOpen = state.middleFilterMenuOpen,
                    onToggleFilterMenu = { state.middleFilterMenuOpen = !state.middleFilterMenuOpen },
                    onDismissFilterMenu = { state.middleFilterMenuOpen = false },
                    onSelectFilter = { state.drawerRecentFilter = it },
                    onCollapseSidebar = { state.listPaneExpanded = false },
                    onOpenSearch = {
                        state.middleFilterMenuOpen = false
                        state.drawerSearchQuery = ""
                        state.drawerSearchActive = true
                    },
                    onSelectRecent = { recent ->
                        state.middleFilterMenuOpen = false
                        state.openRecentItem(recent)
                    },
                    onSelectTab = { targetTab ->
                        state.middleFilterMenuOpen = false
                        state.popToHome(targetTab)
                    },
                    onOpenExploreMedia = {
                        state.middleFilterMenuOpen = false
                        state.pushRoute(GalleryRoute.ExploreMediaGallery)
                    },
                    selectedCategory = state.selectedExpandedCategory,
                    onSelectCategory = { cat ->
                        state.selectedExpandedCategory = cat
                        if (workspaceBackStack.lastOrNull() != GalleryRoute.Home || state.currentTab != 1) {
                            state.popToHome(targetTab = 1)
                        }
                    },
                    onCreateProject = { state.createProjectSheetOpen = true },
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
                                state.listPaneWidthDp = (state.listPaneWidthDp + deltaDp).coerceIn(280.dp, 460.dp)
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
}

@Composable
private fun GalleryAdaptiveWorkspace(
    state: GalleryAppState,
    layout: GalleryLayoutMetrics,
    revealedDark: Boolean,
    workspaceBackStack: List<GalleryRoute>,
    currentTopRoute: GalleryRoute,
    expandedSettingsModalOpen: Boolean,
    snowfallState: SnowfallState,
) {
    // Adaptive Multi-Breakpoint Shell: Compact (<600dp), Medium (600..839dp), Expanded (>=840dp)
    if (!layout.isMediumWidth) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(OpuixTheme.colors.bg),
        ) {
            GalleryNavHost(
                state = state,
                layout = layout,
                revealedDark = revealedDark,
                workspaceBackStack = workspaceBackStack,
                expandedSettingsModalOpen = expandedSettingsModalOpen,
                snowfallState = snowfallState,
            )
        }
    } else if (!layout.isExpandedWidth) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(OpuixTheme.colors.bg),
        ) {
            GalleryNavigationRail(
                state = state,
                layout = layout,
                currentTopRoute = currentTopRoute,
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            ) {
                GalleryNavHost(
                    state = state,
                    layout = layout,
                    revealedDark = revealedDark,
                    workspaceBackStack = workspaceBackStack,
                    expandedSettingsModalOpen = expandedSettingsModalOpen,
                    snowfallState = snowfallState,
                )
            }
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(OpuixTheme.colors.bg),
        ) {
            GalleryNavigationRail(
                state = state,
                layout = layout,
                currentTopRoute = currentTopRoute,
            )
            GalleryExpandedMiddlePaneContainer(
                state = state,
                workspaceBackStack = workspaceBackStack,
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            ) {
                GalleryNavHost(
                    state = state,
                    layout = layout,
                    revealedDark = revealedDark,
                    workspaceBackStack = workspaceBackStack,
                    expandedSettingsModalOpen = expandedSettingsModalOpen,
                    snowfallState = snowfallState,
                )
            }
        }
    }
}

@Composable
private fun GalleryExpandedSettingsModal(
    state: GalleryAppState,
    expandedSettingsModalOpen: Boolean,
    currentTopRoute: GalleryRoute,
) {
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
                    onClick = { state.popAllSettings() },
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
                            language = state.language,
                            onLanguageChange = { state.language = it },
                            onBack = { state.popAllSettings() },
                            onOpenShowcaseHub = {
                                state.popAllSettings()
                                state.popToHome(targetTab = 1)
                            },
                            onOpenAppearance = { state.selectSettingsSubRouteInModal(GalleryRoute.SettingsAppearance) },
                            onOpenCapabilities = { state.selectSettingsSubRouteInModal(GalleryRoute.SettingsCapabilities) },
                            onOpenNavigation = { state.selectSettingsSubRouteInModal(GalleryRoute.SettingsNavigation) },
                            onOpenOverlays = { state.selectSettingsSubRouteInModal(GalleryRoute.SettingsOverlays) },
                            onOpenAbout = { state.selectSettingsSubRouteInModal(GalleryRoute.SettingsAbout) },
                            onOpenLicenses = { state.selectSettingsSubRouteInModal(GalleryRoute.SettingsLicenses) },
                            onOpenTypographyShowcase = {
                                state.popAllSettings()
                                state.pushRoute(GalleryRoute.ComponentShowcase(ShowcaseCategory.TypographySurfaces))
                            },
                            onShowToast = { msg -> state.showToast(msg, null, null) },
                            onReset = { state.resetDemoState() },
                            snackbarState = state.snackbarState,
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
                            GalleryExpandedSettingsDetailPane(
                                detailRoute = detailRoute,
                                state = state,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GalleryExpandedSettingsDetailPane(
    detailRoute: GalleryRoute,
    state: GalleryAppState,
) {
    when (detailRoute) {
        GalleryRoute.SettingsCapabilities -> SettingsCapabilitiesPage(
            toolAccess = state.toolAccess,
            onToolAccessChange = { state.toolAccess = it },
            capVisualizations = state.capVisualizations,
            onCapVisualizationsChange = { state.capVisualizations = it },
            capCodeExec = state.capCodeExec,
            onCapCodeExecChange = { state.capCodeExec = it },
            capNetwork = state.capNetwork,
            onCapNetworkChange = { state.capNetwork = it },
            onBack = { state.popAllSettings() },
            snackbarState = state.snackbarState,
            isEmbeddedPane = true,
        )
        GalleryRoute.SettingsNavigation -> SettingsNavigationPage(
            navBarStyle = state.navBarStyle,
            onNavBarStyleChange = { state.navBarStyle = it },
            showNavLabels = state.showNavLabels,
            onShowNavLabelsChange = { state.showNavLabels = it },
            aospEffectsEnabled = state.aospEffectsEnabled,
            onAospEffectsEnabledChange = { state.aospEffectsEnabled = it },
            aospTransitionStyle = state.aospTransitionStyle,
            onAospTransitionStyleChange = { state.aospTransitionStyle = it },
            aospCornerClip = state.aospCornerClip,
            onAospCornerClipChange = { state.aospCornerClip = it },
            aospBackdropDim = state.aospBackdropDim,
            onAospBackdropDimChange = { state.aospBackdropDim = it },
            onBack = { state.popAllSettings() },
            onOpenMotionLab = {
                state.popAllSettings()
                state.pushRoute(GalleryRoute.ComponentShowcase(ShowcaseCategory.MotionLab))
            },
            snackbarState = state.snackbarState,
            isEmbeddedPane = true,
        )
        GalleryRoute.SettingsOverlays -> SettingsOverlaysPage(
            onBack = { state.popAllSettings() },
            onOpenDialog = { state.showDialog = true },
            onOpenSheet = { state.showSheet = true },
            onShowToast = { msg -> state.showToast(msg, state.strings.undoLabel) {} },
            snackbarState = state.snackbarState,
            isEmbeddedPane = true,
        )
        GalleryRoute.SettingsAbout -> SettingsAboutPage(
            onBack = { state.popAllSettings() },
            onOpenLicenses = { state.selectSettingsSubRouteInModal(GalleryRoute.SettingsLicenses) },
            onShowToast = { msg -> state.showToast(msg, null, null) },
            snackbarState = state.snackbarState,
            isEmbeddedPane = true,
        )
        GalleryRoute.SettingsLicenses -> SettingsLicensesPage(
            onBack = { state.popAllSettings() },
            snackbarState = state.snackbarState,
            isEmbeddedPane = true,
        )
        else -> SettingsAppearancePage(
            language = state.language,
            onLanguageChange = { state.language = it },
            colorMode = state.colorMode,
            onColorModeChange = { mode, origin -> state.applyColorMode(mode, origin) },
            highContrast = state.highContrast,
            onHighContrastChange = { state.highContrast = it },
            monetEnabled = state.monetEnabled,
            onMonetEnabledChange = { state.monetEnabled = it },
            wallpaperColorSupported = state.wallpaperColorSupported,
            monetKeyIndex = state.monetKeyIndex,
            onMonetKeyIndexChange = { state.monetKeyIndex = it },
            monetPaletteStyle = state.monetPaletteStyle,
            onMonetPaletteStyleChange = { state.monetPaletteStyle = it },
            monetColorSpec = state.monetColorSpec,
            onMonetColorSpecChange = { state.monetColorSpec = it },
            globalUiScale = state.globalUiScale,
            onGlobalUiScaleChange = { state.globalUiScale = it },
            aospEffectsEnabled = state.aospEffectsEnabled,
            onAospEffectsEnabledChange = { state.aospEffectsEnabled = it },
            aospTransitionStyle = state.aospTransitionStyle,
            onAospTransitionStyleChange = { state.aospTransitionStyle = it },
            aospCornerClip = state.aospCornerClip,
            onAospCornerClipChange = { state.aospCornerClip = it },
            aospBackdropDim = state.aospBackdropDim,
            onAospBackdropDimChange = { state.aospBackdropDim = it },
            responseFont = state.responseFont,
            onResponseFontChange = { state.responseFont = it },
            onBack = { state.popAllSettings() },
            onOpenTypographyShowcase = {
                state.popAllSettings()
                state.pushRoute(GalleryRoute.ComponentShowcase(ShowcaseCategory.TypographySurfaces))
            },
            snackbarState = state.snackbarState,
            isEmbeddedPane = true,
        )
    }
}

@Composable
private fun GalleryModelPickerOverlays(
    state: GalleryAppState,
    layout: GalleryLayoutMetrics,
) {
    // Persistent 3-View `#EFEFEF` Model / Effort / More Models Picker:
    // - Tablet / Desktop (isMediumWidth && !isShortHeight): 340.dp Floating Card Popover
    // - Compact Phone or Short Landscape: SuperBottomSheet with scrollable content
    val strings = state.strings
    val sheetColors = OpuixTheme.colors
    val currentImeVisible by rememberUpdatedState(state.imeVisible)
    val sheetTitle = when (state.modelSheetView) {
        ModelSheetView.Model -> strings.modelSheetTitle
        ModelSheetView.Effort -> strings.effortTitle
        ModelSheetView.MoreModels -> strings.moreModelsTitle
    }
    val modelPickerBody: @Composable () -> Unit = {
        AnimatedContent(
            targetState = state.modelSheetView,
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
                    selectedModelId = state.selectedModelId,
                    selectedEffort = state.selectedEffort,
                    onSelectModel = {
                        state.selectedModelId = it
                        state.modelSheetOpen = false
                    },
                    onOpenEffort = { state.modelSheetView = ModelSheetView.Effort },
                    onOpenMoreModels = { state.modelSheetView = ModelSheetView.MoreModels },
                    onLearnMore = {
                        state.modelSheetOpen = false
                        state.pushRoute(GalleryRoute.SettingsAbout)
                    },
                )
                ModelSheetView.Effort -> ModelSheetEffortContent(
                    selectedEffort = state.selectedEffort,
                    onSelectEffort = {
                        state.selectedEffort = it
                        state.modelSheetOpen = false
                    },
                )
                ModelSheetView.MoreModels -> ModelSheetMoreModelsContent(
                    selectedModelId = state.selectedModelId,
                    onSelectModel = {
                        state.selectedModelId = it
                        state.modelSheetOpen = false
                    },
                )
            }
        }
    }

    LaunchedEffect(state.modelSheetOpen, layout.useFloatingModelPopover) {
        if (layout.useFloatingModelPopover && !state.modelSheetOpen) {
            val changed = state.displayedModelId != state.selectedModelId || state.displayedEffort != state.selectedEffort
            state.displayedModelId = state.selectedModelId
            state.displayedEffort = state.selectedEffort
            state.modelSheetView = ModelSheetView.Model
            state.modelCollapseJob?.cancel()
            if (!currentImeVisible && !state.composerFocused) {
                if (changed) {
                    state.modelCollapseJob = state.coroutineScope.launch {
                        delay(1050L)
                        if (!state.modelSheetOpen && !currentImeVisible && !state.composerFocused) {
                            state.composerExpandedPinned = false
                        }
                    }
                } else {
                    state.composerExpandedPinned = false
                }
            }
        }
    }

    SuperBottomSheet(
        visible = state.modelSheetOpen && !layout.useFloatingModelPopover,
        onDismissRequest = {
            if (state.modelSheetView != ModelSheetView.Model) {
                state.modelSheetView = ModelSheetView.Model
            } else {
                state.modelSheetOpen = false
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
            val changed = state.displayedModelId != state.selectedModelId || state.displayedEffort != state.selectedEffort
            state.displayedModelId = state.selectedModelId
            state.displayedEffort = state.selectedEffort
            state.modelSheetView = ModelSheetView.Model
            state.modelCollapseJob?.cancel()
            if (!currentImeVisible && !state.composerFocused) {
                if (changed) {
                    state.modelCollapseJob = state.coroutineScope.launch {
                        // ~250ms model/effort chip morph + ~800ms readable hold before collapsing to 1 row
                        delay(1050L)
                        if (!state.modelSheetOpen && !currentImeVisible && !state.composerFocused) {
                            state.composerExpandedPinned = false
                        }
                    }
                } else {
                    state.composerExpandedPinned = false
                }
            }
        },
        headerLeading = {
            val isSubView = state.modelSheetView != ModelSheetView.Model
            CircularIconButton(
                icon = if (isSubView) OpuixIcons.ArrowBack else OpuixIcons.Close,
                contentDescription = if (isSubView) strings.cdGoBack else strings.closeBtn,
                onClick = {
                    if (isSubView) {
                        state.modelSheetView = ModelSheetView.Model
                    } else {
                        state.modelSheetOpen = false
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

    GalleryFloatingModelPopover(
        state = state,
        layout = layout,
        sheetTitle = sheetTitle,
        modelPickerBody = modelPickerBody,
    )
}

@Composable
private fun GalleryFloatingModelPopover(
    state: GalleryAppState,
    layout: GalleryLayoutMetrics,
    sheetTitle: String,
    modelPickerBody: @Composable () -> Unit,
) {
    val strings = state.strings
    val sheetColors = OpuixTheme.colors
    // Tablet / Desktop 340.dp Floating Model Picker Popover
    AnimatedVisibility(
        visible = layout.useFloatingModelPopover && state.modelSheetOpen,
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
        val workspaceStartInset = if (layout.isExpandedWidth) {
            80.dp + if (state.listPaneExpanded) state.listPaneWidthDp + 13.dp else 0.dp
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
                    onClick = { state.modelSheetOpen = false },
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
                    val isSubView = state.modelSheetView != ModelSheetView.Model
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
                                    state.modelSheetView = ModelSheetView.Model
                                } else {
                                    state.modelSheetOpen = false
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
}

@Composable
private fun GalleryChatModalsAndOverlays(
    state: GalleryAppState,
) {
    val strings = state.strings
    // Active Chat Rename / Delete / Share / Conversation Outline modals
    val currentChatTitleForRename = state.customChatTitle?.takeIf { it.isNotBlank() }
        ?: state.chatMessages.firstOrNull { it.isUser }?.text?.replace('\n', ' ')?.trim().orEmpty()
    SuperInputDialog(
        visible = state.renameDialogOpen,
        onDismissRequest = { state.renameDialogOpen = false },
        title = strings.renameChatTitle,
        value = state.renameDraft,
        onValueChange = { state.renameDraft = it },
        placeholder = strings.renameChatPlaceholder,
        confirmText = strings.saveBtn,
        dismissText = strings.cancelBtn,
        confirmEnabled = state.renameDraft.trim().isNotEmpty() && state.renameDraft.trim() != currentChatTitleForRename,
        singleLine = true,
        autoSelectAllOnOpen = true,
        onConfirm = {
            val trimmed = state.renameDraft.trim()
            if (trimmed.isNotEmpty()) {
                state.customChatTitle = trimmed
                state.activeRecentId?.let { rid ->
                    val rIdx = state.drawerRecents.indexOfFirst { it.id == rid }
                    if (rIdx >= 0) {
                        state.drawerRecents[rIdx] = state.drawerRecents[rIdx].copy(
                            titleEn = trimmed,
                            titleZh = trimmed,
                        )
                    }
                }
                state.renameDialogOpen = false
                state.showToast(strings.chatRenamedToast, null, null)
            }
        },
    )

    SuperDialog(
        visible = state.deleteChatDialogOpen,
        onDismissRequest = { state.deleteChatDialogOpen = false },
        title = strings.deleteChatTitle,
        description = strings.deleteChatDesc,
        confirmText = strings.cdDelete,
        dismissText = strings.cancelBtn,
        destructive = true,
        equalWidthActions = true,
        onConfirm = {
            state.deleteChatDialogOpen = false
            state.stopStreaming()
            state.chatMessages.clear()
            state.customChatTitle = null
            state.activeChatPinned = false
            state.activeRecentId = null
            state.findInChatActive = false
            state.findInChatQuery = ""
            state.homeGreetingIdx = pickNextRandomGreeting(strings, state.homeGreetingIdx)
            state.showToast(strings.chatDeletedToast, null, null)
        },
    )

    SuperBottomSheet(
        visible = state.shareSheetOpen,
        onDismissRequest = { state.shareSheetOpen = false },
        title = strings.shareSheetTitle,
        description = strings.shareSheetDesc,
        primaryActionText = strings.shareCopyTranscript,
        onPrimaryAction = {
            val transcript = state.chatMessages.joinToString("\n\n") { m ->
                val speaker = if (m.isUser) strings.youLabel else m.meta
                "$speaker:\n${m.text.replace("**", "")}"
            }
            state.copyText(transcript)
            state.shareSheetOpen = false
            state.showToast(strings.chatActionSharedToast, null, null)
        },
        secondaryActionText = strings.closeBtn,
    )

    SuperBottomSheet(
        visible = state.outlineSheetOpen,
        onDismissRequest = { state.outlineSheetOpen = false },
        title = strings.chatMenuOutline,
        secondaryActionText = strings.closeBtn,
    ) {
        val userTurns = state.chatMessages.filter { it.isUser }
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
                                state.outlineSheetOpen = false
                                state.findInChatQuery = turn.text.take(24)
                                state.findInChatActive = true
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
        visible = state.showDialog,
        onDismissRequest = { state.showDialog = false },
        title = strings.dialogRefreshTitle,
        description = strings.dialogRefreshDesc,
        confirmText = strings.applyBtn,
        dismissText = strings.cancelBtn,
        onConfirm = {
            state.showDialog = false
            state.showToast(strings.tokensVerifiedToast, null, null)
        },
    )

    SuperBottomSheet(
        visible = state.showSheet,
        onDismissRequest = { state.showSheet = false },
        title = strings.sheetDemoTitle,
        description = strings.sheetDemoDesc,
        primaryActionText = strings.doneBtn,
        onPrimaryAction = {
            state.showSheet = false
            state.showToast(strings.sheetConfirmedToast, null, null)
        },
        secondaryActionText = strings.cancelBtn,
    )

    SuperBottomSheet(
        visible = state.createProjectSheetOpen,
        onDismissRequest = {
            state.clearFocus()
            state.hideKeyboard()
            state.createProjectSheetOpen = false
        },
        title = strings.createNewProject,
        description = strings.createProjectDesc,
        scrollableContent = true,
        primaryActionText = strings.createNewProject,
        onPrimaryAction = {
            state.clearFocus()
            state.hideKeyboard()
            val name = state.newProjectName.trim().ifEmpty { "${strings.workspaceDefaultPrefix} ${state.projects.size + 1}" }
            val summary = state.newProjectSummary.trim().ifEmpty { strings.workspaceDefaultSummary }
            state.projects.add(
                0,
                ProjectItem(
                    id = "proj-custom-${state.projects.size + 1}",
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
            state.newProjectName = ""
            state.newProjectSummary = ""
            state.createProjectSheetOpen = false
            state.popToHome(targetTab = 1)
            state.showToast(name, null, null)
        },
        secondaryActionText = strings.cancelBtn,
        onSecondaryAction = {
            state.clearFocus()
            state.hideKeyboard()
            state.newProjectName = ""
            state.newProjectSummary = ""
            state.createProjectSheetOpen = false
        },
    ) {
        TextField(
            value = state.newProjectName,
            onValueChange = { state.newProjectName = it },
            label = strings.projectNameLabel,
            placeholder = strings.projectNamePlaceholder,
            clearable = true,
        )
        Spacer(Modifier.height(10.dp))
        TextField(
            value = state.newProjectSummary,
            onValueChange = { state.newProjectSummary = it },
            label = strings.projectSummaryLabel,
            placeholder = strings.projectSummaryPlaceholder,
        )
    }
}

@Composable
private fun GalleryDetailBottomSheets(
    state: GalleryAppState,
) {
    val strings = state.strings
    var displayedSelectText by remember { mutableStateOf("") }
    if (state.selectTextSheetContent != null) {
        displayedSelectText = state.selectTextSheetContent.orEmpty()
    }
    SuperBottomSheet(
        visible = state.selectTextSheetContent != null,
        onDismissRequest = { state.selectTextSheetContent = null },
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
                        onClick = { state.selectTextSheetContent = null },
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
    if (state.selectedIconDetail != null) {
        displayedIconDetail = state.selectedIconDetail
    }
    SuperBottomSheet(
        visible = state.selectedIconDetail != null,
        onDismissRequest = { state.selectedIconDetail = null },
        title = displayedIconDetail?.first ?: "",
        description = if (displayedIconDetail != null) "OpuixIcons.${displayedIconDetail?.first} · 24dp" else null,
        primaryActionText = strings.copySymbolName,
        onPrimaryAction = {
            displayedIconDetail?.let { (iconName, _) ->
                state.copyText("OpuixIcons.$iconName")
            }
            state.selectedIconDetail = null
        },
        secondaryActionText = strings.closeBtn,
        onExitComplete = {
            if (state.selectedIconDetail == null) {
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
    if (state.selectedThinkingMessage != null) {
        displayedThinkingMsg = state.selectedThinkingMessage
    }
    SuperBottomSheet(
        visible = state.selectedThinkingMessage != null,
        onDismissRequest = { state.selectedThinkingMessage = null },
        title = strings.thinkingSheetTitle,
        description = displayedThinkingMsg?.thinkingSummary,
        scrollableContent = true,
        primaryActionText = strings.doneBtn,
        onPrimaryAction = { state.selectedThinkingMessage = null },
        onExitComplete = {
            if (state.selectedThinkingMessage == null) {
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
    if (state.selectedMediaDetail != null) {
        displayedMediaDetail = state.selectedMediaDetail
    }
    SuperBottomSheet(
        visible = state.selectedMediaDetail != null,
        onDismissRequest = { state.selectedMediaDetail = null },
        title = displayedMediaDetail?.displayTitle(strings.isZh) ?: "",
        description = displayedMediaDetail?.let { media ->
            "${strings.exploreMediaDetailPresetPrefix} OpuixCardArtworkPreset.${media.preset.name}"
        },
        primaryActionText = strings.exploreMediaCopyPreset,
        onPrimaryAction = {
            displayedMediaDetail?.let { media ->
                state.copyText("OpuixCardArtworkPreset.${media.preset.name}")
            }
            state.selectedMediaDetail = null
        },
        secondaryActionText = strings.closeBtn,
        onExitComplete = {
            if (state.selectedMediaDetail == null) {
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
    val scope = rememberCoroutineScope()
    val isSelecting = selectedIds.isNotEmpty()
    var lastSelectedCount by remember { mutableIntStateOf(1) }
    if (selectedIds.isNotEmpty()) lastSelectedCount = selectedIds.size
    var drawerRefreshing by remember { mutableStateOf(false) }

    val drawerSurface = if (colors.isDark) Color(0xFF111111) else Color(0xFFF3F3F3)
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
        DrawerTopHeader(
            headerHeight = headerHeight,
            isSelecting = isSelecting,
            lastSelectedCount = lastSelectedCount,
            selectionMoreOpen = selectionMoreOpen,
            selectionMoreOptions = selectionMoreOptions,
            onCloseDrawer = onCloseDrawer,
            onClearSelection = onClearSelection,
            onArchiveSelected = onArchiveSelected,
            onDeleteSelected = onDeleteSelected,
            onToggleSelectionMore = onToggleSelectionMore,
            onDismissSelectionMore = onDismissSelectionMore,
            onToggleUnreadSelected = onToggleUnreadSelected,
            onTogglePinSelected = onTogglePinSelected,
            onSelectAllVisible = { onSelectAllVisible(filteredRecents.map { it.id }.toSet()) },
        )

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
            DrawerRecentsScrollBody(
                filteredRecents = filteredRecents,
                activeRecentId = activeRecentId,
                selectedIds = selectedIds,
                isSelecting = isSelecting,
                selectProgress = selectProgress,
                recentFilter = recentFilter,
                filterMenuOpen = filterMenuOpen,
                filterIconAlpha = filterIconAlpha,
                onToggleFilterMenu = onToggleFilterMenu,
                onDismissFilterMenu = onDismissFilterMenu,
                onSelectFilter = onSelectFilter,
                onToggleSelectRecent = onToggleSelectRecent,
                onSelectRecent = onSelectRecent,
                onSelectTab = onSelectTab,
                onOpenExploreMedia = onOpenExploreMedia,
            )
        }

        DrawerBottomDock(
            onOpenSettings = onOpenSettings,
            onOpenSearch = onOpenSearch,
            onNewChat = onNewChat,
        )
    }
}

@Composable
private fun DrawerTopHeader(
    headerHeight: Dp,
    isSelecting: Boolean,
    lastSelectedCount: Int,
    selectionMoreOpen: Boolean,
    selectionMoreOptions: List<DropdownOption>,
    onCloseDrawer: () -> Unit,
    onClearSelection: () -> Unit,
    onArchiveSelected: () -> Unit,
    onDeleteSelected: () -> Unit,
    onToggleSelectionMore: () -> Unit,
    onDismissSelectionMore: () -> Unit,
    onToggleUnreadSelected: () -> Unit,
    onTogglePinSelected: () -> Unit,
    onSelectAllVisible: () -> Unit,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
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
                                    2 -> onSelectAllVisible()
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerRecentsScrollBody(
    filteredRecents: List<DrawerRecentItem>,
    activeRecentId: String?,
    selectedIds: Set<String>,
    isSelecting: Boolean,
    selectProgress: Float,
    recentFilter: DrawerRecentFilter,
    filterMenuOpen: Boolean,
    filterIconAlpha: Float,
    onToggleFilterMenu: () -> Unit,
    onDismissFilterMenu: () -> Unit,
    onSelectFilter: (DrawerRecentFilter) -> Unit,
    onToggleSelectRecent: (String) -> Unit,
    onSelectRecent: (DrawerRecentItem) -> Unit,
    onSelectTab: (Int) -> Unit,
    onOpenExploreMedia: () -> Unit,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val rowShape = remember { RoundedCornerShape(12.dp) }
    val drawerFilterOptions = remember(s) {
        listOf(
            DropdownOption(s.drawerFilterAll, icon = OpuixIcons.Chats),
            DropdownOption(s.drawerFilterPinned, icon = OpuixIcons.Pin),
            DropdownOption(s.drawerFilterWorking, icon = OpuixIcons.Play),
            DropdownOption(s.drawerFilterNeedsInput, icon = OpuixIcons.Chat),
            DropdownOption(s.drawerFilterArchived, icon = OpuixIcons.Archive, dividerBefore = true),
        )
    }
    val activeFilterLabel = when (recentFilter) {
        DrawerRecentFilter.All -> null
        DrawerRecentFilter.Pinned -> s.drawerFilterPinned
        DrawerRecentFilter.Working -> s.drawerFilterWorking
        DrawerRecentFilter.NeedsInput -> s.drawerFilterNeedsInput
        DrawerRecentFilter.Archived -> s.drawerFilterArchived
    }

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
                DrawerRecentRow(
                    recent = recent,
                    isRowSelected = recent.id in selectedIds,
                    isActiveRow = !isSelecting && recent.id == activeRecentId,
                    isSelecting = isSelecting,
                    selectProgress = selectProgress,
                    rowShape = rowShape,
                    onToggleSelect = { onToggleSelectRecent(recent.id) },
                    onSelect = { onSelectRecent(recent) },
                )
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerRecentRow(
    recent: DrawerRecentItem,
    isRowSelected: Boolean,
    isActiveRow: Boolean,
    isSelecting: Boolean,
    selectProgress: Float,
    rowShape: RoundedCornerShape,
    onToggleSelect: () -> Unit,
    onSelect: () -> Unit,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val haptic = LocalHapticFeedback.current
    val activeRowPill = if (colors.isDark) Color(0xFF262626) else Color(0xFFE6E6E6)
    val unreadBlue = Color(0xFF1D7CF4)
    val checkboxShape = remember { RoundedCornerShape(5.dp) }
    val checkboxBlue = if (colors.isDark) Color(0xFF4C8FD6) else Color(0xFF3175BE)
    val checkboxBorder = if (colors.isDark) colors.borderStrong else Color(0xFF8C8E8B)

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
                        onToggleSelect()
                    } else {
                        onSelect()
                    }
                },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onToggleSelect()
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

@Composable
private fun DrawerBottomDock(
    onOpenSettings: () -> Unit,
    onOpenSearch: () -> Unit,
    onNewChat: () -> Unit,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val dockButtonBg = if (colors.isDark) Color(0xFF343434) else Color.White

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
    if (currentTab == 1) {
        ExpandedMiddleProjectsPane(
            selectedCategory = selectedCategory,
            onCollapseSidebar = onCollapseSidebar,
            onSelectCategory = onSelectCategory,
            onCreateProject = onCreateProject,
        )
    } else {
        ExpandedMiddleRecentsPane(
            recents = recents,
            activeRecentId = activeRecentId,
            recentFilter = recentFilter,
            filterMenuOpen = filterMenuOpen,
            onToggleFilterMenu = onToggleFilterMenu,
            onDismissFilterMenu = onDismissFilterMenu,
            onSelectFilter = onSelectFilter,
            onCollapseSidebar = onCollapseSidebar,
            onOpenSearch = onOpenSearch,
            onSelectRecent = onSelectRecent,
            onSelectTab = onSelectTab,
            onOpenExploreMedia = onOpenExploreMedia,
        )
    }
}

@Composable
private fun ExpandedMiddleProjectsPane(
    selectedCategory: ShowcaseCategory,
    onCollapseSidebar: () -> Unit,
    onSelectCategory: (ShowcaseCategory) -> Unit,
    onCreateProject: () -> Unit,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val cardShape = remember { RoundedCornerShape(14.dp) }
    val activeRowPill = if (colors.isDark) Color(0xFF262626) else Color(0xFFEBEBEA)

    Column(modifier = Modifier.fillMaxSize()) {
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
    }
}

@Composable
private fun ExpandedMiddleRecentsPane(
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
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val rowShape = remember { RoundedCornerShape(12.dp) }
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
