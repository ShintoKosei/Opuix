package com.nl8526.opuix.gallery

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import kotlin.random.Random

enum class GalleryLanguage {
    System,
    ZhCn,
    En,
}

@Immutable
interface ShowcaseStrings {
    // 1. Navigation & Chrome
    val navPreviewTitle: String
    val navStyleMinimalShort: String
    val navStylePillShort: String
    val navStyleDockedShort: String
    val navOptionsTitle: String
    val navShowLabelsTitle: String
    val navShowLabelsSummary: String
    val navShowDotTitle: String
    val navShowDotSummary: String
    val navClusterTitle: String
    val navThreeBtnTitle: String
    val navThreeBtnSummary: String
    val navToastSearch: String
    val navToastGhost: String
    val navToastMenu: String
    // 2. Buttons & Actions
    val btnVariantsTitle: String
    val btnSizeCompact: String
    val btnSizeRegular: String
    val btnSizeLarge: String
    val btnPrimary: String
    val btnAccent: String
    val btnSecondary: String
    val btnGhost: String
    val btnDestructive: String
    val btnClickedSuffix: String
    val btnStatesTitle: String
    val btnEnabledTitle: String
    val btnEnabledSummary: String
    val btnLoadingTitle: String
    val btnLoadingSummary: String
    val btnFabSectionTitle: String
    val btnToastFab: String
    val btnToastCircle: String
    val btnToastIcon: String
    // 3. Inputs & Composer
    val inputStatesTitle: String
    val inputWorkspaceLabel: String
    val inputWorkspacePlaceholder: String
    val inputWorkspaceHelper: String
    val inputWorkspaceError: String
    val inputNotesLabel: String
    val inputNotesDefault: String
    val inputTogglesTitle: String
    val inputErrorStateTitle: String
    val inputErrorStateSummary: String
    val inputEnabledSummary: String
    val inputComposerTitle: String
    val inputComposerDesc: String
    val inputComposerPlaceholder: String
    val inputPhotos: String
    val inputToastMic: String
    val inputToastSentPrefix: String
    val inputToastPickedPrefix: String
    val inputExtendedTitle: String
    val inputSearchCapsulePlaceholder: String
    val inputRenameDialogBtn: String
    val inputInstructionsDialogBtn: String
    val inputOpenAddTextEditorBtn: String
    // 3b. Sliders
    val sliderSectionTitle: String
    val sliderValueLabel: String
    val sliderStepsLabel: String
    val sliderDisabledLabel: String
    val rangeSliderSectionTitle: String
    val rangeSliderLabel: String
    val verticalSliderSectionTitle: String
    val vSliderNormal: String
    val vSliderSteps: String
    val vSliderPoints: String
    val vSliderCustom: String
    val vSliderDisabled: String
    val openSlidersShowcaseTitle: String
    val openSlidersShowcaseSummary: String
    // 4. Cards & Preferences
    val cardBorderedTitle: String
    val cardBorderedDesc: String
    val cardTonalTitle: String
    val cardTonalDesc: String
    val prefGroupTitle: String
    val prefBlueSwitchTitle: String
    val prefBlueSwitchSummary: String
    val prefSecondarySwitchTitle: String
    val prefSecondarySwitchSummary: String
    val prefDensityTitle: String
    val prefDensityStandard: String
    val prefDensityCompact: String
    val prefDensityRelaxed: String
    val prefRadioATitle: String
    val prefRadioASummary: String
    val prefRadioBTitle: String
    val prefRadioBSummary: String
    val prefArrowTitle: String
    val prefArrowRight: String
    val prefArrowToast: String
    val mediaCardsShowcaseTitle: String
    val mediaCardsShowcaseDesc: String
    val mediaCarouselShowcaseTitle: String
    val mediaOpenGalleryBtn: String
    // 5. Chips, Tags & Progress
    val chipsSectionTitle: String
    val chipVerified: String
    val chipFoundation: String
    val chipTokens: String
    val chipKmp: String
    val chipDisabled: String
    val tagsSectionTitle: String
    val tagSuccess: String
    val tagWarning: String
    val tagError: String
    val tagInfo: String
    val tagAccent: String
    val tagNeutral: String
    val progressSectionTitle: String
    val progressStaticTitle: String
    val progressQuotaTitle: String
    val progressQuotaLow: String
    val progressQuotaMid: String
    val progressQuotaHigh: String
    val progressQuotaInteractive: String
    val progressAutoTitle: String
    val progressSliderSyncTitle: String
    val progressSliderHorizontal: String
    val progressSliderVertical: String
    val meterLabel: String
    val uncheckBtn: String
    val checkRingBtn: String
    val bannerInfoTitle: String
    val bannerInfoMsg: String
    val bannerAccentTitle: String
    val bannerAccentMsg: String
    val bannerAccentAction: String
    val bannerAccentToast: String
    val bannerWarningTitle: String
    val bannerWarningMsg: String
    val bannerErrorTitle: String
    val bannerErrorMsg: String
    // 6. Overlays & Feedback
    val overlayTriggerTitle: String
    val overlayMenuDuplicate: String
    val overlayMenuShare: String
    val overlayMenuDelete: String
    val overlayStdDialogTitle: String
    val overlayStdDialogSummary: String
    val overlayDestDialogTitle: String
    val overlayDestDialogSummary: String
    val overlayStdSheetTitle: String
    val overlayStdSheetSummary: String
    val overlayHeroSheetTitle: String
    val overlayHeroSheetSummary: String
    val overlaySnackbarTitle: String
    val overlaySnackbarSummary: String
    val overlaySnackbarToast: String
    val overlayMultiSnackbarTitle: String
    val overlayMultiSnackbarSummary: String
    val overlayMultiSnackbarPrefix: String
    val overlayTopErrorTitle: String
    val overlayTopErrorSummary: String
    val overlayTopVoiceEndedTitle: String
    val overlayTopVoiceEndedSummary: String
    val overlayBottomFeedbackTitle: String
    val overlayBottomFeedbackSummary: String
    val overlayDropdownTitle: String
    val overlayCloseMenu: String
    val overlayOpenMenu: String
    val overlaySelectedPrefix: String
    val overlayDialogApplyTitle: String
    val overlayDialogApplyDesc: String
    val overlayDialogAppliedToast: String
    val overlayDialogDeleteTitle: String
    val overlayDialogDeleteDesc: String
    val overlayDialogKeepBtn: String
    val overlayDialogDeletedToast: String
    val overlaySheetStdTitle: String
    val overlaySheetStdDesc: String
    val overlaySheetStdToast: String
    val overlaySheetHeroTitle: String
    val overlaySheetHeroDesc: String
    val overlaySheetHeroBtn: String
    // 7. Typography & Surfaces
    val typeHeaderTitle: String
    val typeBodySectionTitle: String
    val typeWeightTitle: String
    val typeWeight400: String
    val typeWeight550: String
    val typeWeight600: String
    val typeSwatchesTitle: String
    // 8. Motion Lab
    val motion1Title: String
    val motion1Spec: String
    val motion2Title: String
    val motion2Spec: String
    val motion2Open: String
    val motion2SheetPrefix: String
    val motion3Title: String
    val motion3Spec: String
    val motion3Hide: String
    val motion3Trigger: String
    val motion3OptSpring: String
    val motion3OptExit: String
    val motion4Title: String
    val motion4Spec: String
    val motion4Pop: String
    val motion4Push: String
    val motion4DepthPrefix: String
    val motion5Title: String
    val motion5Spec: String
    val motion6Title: String
    val motion6RowTitle: String
    val motion6RowSummary: String
    val motionSnackbarToast: String
}

@Immutable
interface GalleryStrings {
    val isZh: Boolean
    // Tabs
    val tabChat: String
    val tabProjects: String
    val tabCode: String
    val tabArtifacts: String
    // Rich general + time-of-day random greetings
    val randomGreetings: List<String>
    val morningGreetings: List<String>
    val noonGreetings: List<String>
    val afternoonGreetings: List<String>
    val eveningGreetings: List<String>
    val lateNightGreetings: List<String>
    // Home & Chat
    val greetingTitle: String
    val appearancePreviewBody: String
    val incognitoTitle: String
    val incognitoSubtitle: String
    val incognitoBannerTitle: String
    val incognitoBannerMsg: String
    val incognitoEnabledToast: String
    val incognitoOffToast: String
    val incognitoTag: String
    val livePreviewTag: String
    val composerPlaceholder: String
    val composerPlaceholderIncognito: String
    val newChat: String
    val startedFreshChat: String
    val chipExploreComponents: String
    val chipMotionLab: String
    val chipTryLight: String
    val chipTryDark: String
    val chipShowTokens: String
    val chipSnowEgg: String
    val voiceModeToast: String
    val voiceConnecting: String
    val voiceListening: String
    val voiceMuted: String
    val voiceModeTitle: String
    val voiceEndedToast: String
    val dictationTranscribingTitle: String
    val dictationTranscribingSubtitle: String
    val sampleDictatedPrompt: String
    val modelSheetTitle: String
    val modelFootnote: String
    val learnMore: String
    val effortTitle: String
    val effortRecommended: String
    val effortMaxWarning: String
    val effortFootnote: String
    val moreModelsTitle: String
    val moreModelsFootnote: String
    val thinkingLabel: String
    val thinkingInProgress: String
    val thinkingSheetTitle: String
    val chatDisclaimer: String
    val chatActionCopy: String
    val chatActionCopyMessage: String
    val chatActionSelectText: String
    val chatActionEdit: String
    val chatActionCopied: String
    val editingMessageBanner: String
    val editedRestartHint: String
    val defaultMessageTimestamp: String
    val chatActionShare: String
    val chatActionSharedToast: String
    val chatActionSpeak: String
    val chatActionPauseSpeak: String
    val chatActionLike: String
    val chatActionDislike: String
    val chatActionFeedbackToast: String
    val chatActionRegenerate: String
    val cdScrollToBottom: String
    val searchRecentsHeader: String
    val stoppedGenerationToast: String
    val snowEnabledToast: String
    val snowDisabledToast: String
    val streamingMeta: String
    val youLabel: String
    val fontSerifLabel: String
    val fontSansLabel: String
    // Top bar & Menus
    val cdOpenMenu: String
    val cdToggleSidebar: String
    val cdGoBack: String
    val cdSearch: String
    val cdSettings: String
    val cdIncognito: String
    val cdSnowToggle: String
    val cdFilterProjects: String
    val cdFilterRecents: String
    val cdMoreOptions: String
    val cdOpuixMark: String
    val cdArchive: String
    val cdDelete: String
    val cdPin: String
    val cdUnpin: String
    val attachExplore: String
    val attachMotionLab: String
    val attachNewProject: String
    val attachCamera: String
    val attachFiles: String
    val attachOpenDialog: String
    val attachBottomSheet: String
    val filterAll: String
    val filterPinned: String
    val filterActive: String
    val sortRecent: String
    val sortName: String
    val sortRecentShort: String
    val sortNameShort: String
    val menuSectionLayout: String
    val menuSectionSortBy: String
    val menuSectionCategory: String
    val moreSwitchLight: String
    val moreSwitchDark: String
    val moreHighContrastOn: String
    val moreHighContrastOff: String
    val moreNavBarPrefix: String
    val moreMotionLab: String
    val moreSettings: String
    // Nav bar long-press quick actions
    val navActionCopySnippet: String
    val navActionGoFirstCard: String
    val navActionExploreGallery: String
    val navActionMotionLab: String
    val navActionLicenses: String
    // Nav styles
    val navMinimal: String
    val navFloatingPill: String
    val navDocked: String
    // Drawer
    val drawerExhibition: String
    val drawerQuickJump: String
    val drawerRecents: String
    val drawerSearch: String
    val drawerSettingsAbout: String
    val drawerProjectsHub: String
    val drawerCodeLab: String
    val drawerArtifactsIcons: String
    val drawerFilterAll: String
    val drawerFilterPinned: String
    val drawerFilterWorking: String
    val drawerFilterNeedsInput: String
    val drawerFilterArchived: String
    val drawerEmptyFiltered: String
    val drawerSelectAll: String
    val drawerMarkUnread: String
    val drawerMarkRead: String
    val drawerArchivedToast: String
    val drawerDeletedToast: String
    val drawerPinnedToast: String
    val drawerUnpinnedToast: String
    // Search
    val searchPlaceholder: String
    val drawerSearchPlaceholder: String
    val searchRecent: String
    val searchClear: String
    val searchNoMatches: String
    val searchHint: String
    val searchTopBadge: String
    val scopeAll: String
    val scopeChats: String
    val scopeProjects: String
    val scopeComponents: String
    val scopeIcons: String
    val scopeTokens: String
    // Projects & Showcase Hub
    val projectsTitle: String
    val workspacesGroup: String
    val selectedSuffix: String
    val archivedToast: String
    val deletedToast: String
    val filterChipPrefix: String
    val sortChipPrefix: String
    val resetFilter: String
    val noProjectsMatch: String
    val pinnedTag: String
    val pinTag: String
    val activeTag: String
    val pausedTag: String
    val componentGalleryTitle: String
    val componentGallerySubtitle: String
    val exhibitionGroup: String
    val suitesTag: String
    val createNewProject: String
    val newProjectFab: String
    val createProjectDesc: String
    val projectNameLabel: String
    val projectNamePlaceholder: String
    val projectSummaryLabel: String
    val projectSummaryPlaceholder: String
    val workspaceControls: String
    val pinToTop: String
    val pinToTopSummary: String
    val activeStatus: String
    val activeStatusSummary: String
    val relatedExhibition: String
    val copyWorkspaceRef: String
    val filesUnit: String
    val workspaceDefaultPrefix: String
    val workspaceDefaultSummary: String
    val newTag: String
    val justNowLabel: String
    val shortNowLabel: String
    // Code Tab
    val codeTitle: String
    val buildWithOpuix: String
    val buildWithOpuixDesc: String
    val openSettingsBtn: String
    val deepDiveLabs: String
    val verifiedSurfaces: String
    val syntaxLabel: String
    val copiedSnippetPrefix: String
    val codeWrapLongLines: String
    val codeSheetTitleSuffix: String
    val codeExamplesTitle: String
    val codeMarkdownSectionTitle: String
    val codeMarkdownDemo: String
    val codeFilterAll: String
    // Artifacts Tab & Media Gallery
    val artifactsTitle: String
    val artifactsHeroTitle: String
    val artifactsHeroSubtitle: String
    val artifactsExploreBtn: String
    val artifactsLayoutLarge: String
    val artifactsLayoutSmallGrid: String
    val artifactsFilterAll: String
    val artifactsFilterVisuals: String
    val artifactsFilterProductivityData: String
    val artifactsCarouselTitle: String
    val artifactsSeeAll: String
    val artifactsMenuLargeCards: String
    val artifactsMenuSmallGrid: String
    val artifactsMenuFilterAll: String
    val artifactsMenuFilterVisuals: String
    val artifactsMenuFilterProdData: String
    val artifactsMenuOpenGallery: String
    val exploreMediaTitle: String
    val exploreCatAll: String
    val exploreCatVisuals: String
    val exploreCatLargeCards: String
    val exploreCatSmallCards: String
    val exploreCatProductivity: String
    val exploreCatData: String
    val exploreCarouselSection: String
    val exploreCarouselDesc: String
    val exploreLargeSection: String
    val exploreLargeDesc: String
    val exploreSmallGridSection: String
    val exploreSmallStripSection: String
    val exploreMediaDetailPresetPrefix: String
    val exploreMediaCopyPreset: String
    val exploreMediaResetFilter: String
    val savedArtifactsGroup: String
    val fluentBannerTitle: String
    val fluentBannerMsg: String
    val iconCatalogPrefix: String
    val iconFilterPlaceholder: String
    val copySymbolName: String
    val iconFilledTag: String
    val iconOutlineTag: String
    val closeBtn: String
    val cancelBtn: String
    val confirmBtn: String
    val applyBtn: String
    val doneBtn: String
    // Settings
    val settingsTitle: String
    val settingsProfileTitle: String
    val settingsProfileSubtitle: String
    val settingsPromoTitle: String
    val settingsPromoSubtitle: String
    val settingsPromoCta: String
    val settingsNavMotionTitle: String
    val settingsCapabilitiesTitle: String
    val settingsOverlaysTitle: String
    val settingsAppearanceShort: String
    val settingsLanguageShort: String
    val sectionAppearance: String
    val colorModeTitle: String
    val sectionLanguage: String
    val languageTitle: String
    val langSystem: String
    val langZhCn: String
    val langEn: String
    val responseFontTitle: String
    val fontSansTitle: String
    val fontSansSummary: String
    val fontSerifTitle: String
    val fontSerifSummary: String
    val navBarStyleTitle: String
    val navMinimalSummary: String
    val navFloatingPillSummary: String
    val navDockedSummary: String
    val showNavLabelsTitle: String
    val showNavLabelsSummary: String
    val highContrastTitle: String
    val highContrastSummary: String
    val appearanceTypographyTitle: String
    val appearanceTypographySummary: String
    val sectionCapabilities: String
    val capVizTitle: String
    val capVizSummary: String
    val capCodeTitle: String
    val capCodeSummary: String
    val capNetTitle: String
    val capNetSummary: String
    val sectionToolAccess: String
    val toolAutoTitle: String
    val toolAutoSummary: String
    val toolOnDemandTitle: String
    val toolOnDemandSummary: String
    val sectionOverlays: String
    val confirmDialogTitle: String
    val bottomSheetTitle: String
    val inverseSnackbarTitle: String
    val savedPrefsToast: String
    val sectionInfo: String
    val aboutLicensesTitle: String
    val resetDemoTitle: String
    val demoResetToast: String
    val livePreviewLabel: String
    val darkTag: String
    val lightTag: String
    val themeSection: String
    val monetSectionTitle: String
    val monetDynamicColorTitle: String
    val monetKeyColorTitle: String
    val monetSystemWallpaper: String
    val monetPaletteStyleTitle: String
    val monetColorSpecTitle: String
    val globalScaleSection: String
    val globalScaleTitle: String
    val globalScaleHint: String
    val globalScaleReset: String
    val aospEffectsSection: String
    val aospEffectsEnableTitle: String
    val aospEffectsStyleTitle: String
    val aospCornerClipTitle: String
    val aospBackdropDimTitle: String
    val aospStyleInwardShrink: String
    val aospStyleCrossActivity: String
    val aospStyleSharedAxisSlide: String
    val aospStyleSharedAxisZ: String
    val aospStyleBottomUpModal: String
    val responseFontSection: String
    val navChromeSection: String
    val openTypographyLab: String
    val creditsSection: String
    val aboutFontsTitle: String
    val aboutFontsSummary: String
    val aboutIconsTitle: String
    val aboutIconsSummary: String
    val aboutIconsToast: String
    val aboutTokensTitle: String
    val aboutTokensSummary: String
    val aboutTokensToast: String
    val settingsInfoVersion: String
    val settingsInfoGuidelines: String
    val settingsInfoTerms: String
    val settingsInfoPrivacy: String
    val settingsInfoLicenses: String
    val settingsInfoAbout: String
    val licensesPageTitle: String
    val policyGuidelinesBody: String
    val policyTermsBody: String
    val policyPrivacyBody: String
    val undoLabel: String
    // Categories
    val catTitles: Map<ShowcaseCategory, String>
    val catSubtitles: Map<ShowcaseCategory, String>
    // Dialogs & Sheets
    val dialogRefreshTitle: String
    val dialogRefreshDesc: String
    val tokensVerifiedToast: String
    val sheetDemoTitle: String
    val sheetDemoDesc: String
    val sheetConfirmedToast: String
    // Motion Lab extras
    val motionLabExtrasTitle: String
    val triggerCircularReveal: String
    val triggerVoiceMode: String
    val triggerSnackbar: String
    val triggerCheckmarkAnim: String
    // Recents, Active Chat Menu, Add Text Content, Project Quick Tiles & Dual Snackbars
    val recentsTitle: String
    val searchPrefix: String
    val searchRecentsSuffix: String
    val addTextContentTitle: String
    val documentTitleLabel: String
    val documentTitlePlaceholder: String
    val contentLabel: String
    val contentPlaceholder: String
    val saveBtn: String
    val savedContentToast: String
    val projectInstructions: String
    val projectFiles: String
    val projectMemory: String
    val projectInstructionsPlaceholder: String
    val projectInstructionsSavedToast: String
    val projectMemoryHint: String
    val chatMenuRename: String
    val chatMenuOutline: String
    val chatMenuFindInChat: String
    val chatMenuAddToProject: String
    val chatMenuAddTextContent: String
    val renameChatTitle: String
    val renameChatPlaceholder: String
    val deleteChatTitle: String
    val deleteChatDesc: String
    val chatDeletedToast: String
    val chatRenamedToast: String
    val chatAddedToProjectToast: String
    val shareSheetTitle: String
    val shareSheetDesc: String
    val shareCopyTranscript: String
    val outlineEmpty: String
    val findInChatPlaceholder: String
    val findInChatNoMatches: String
    val findInChatPrevMatch: String
    val findInChatNextMatch: String
    fun findInChatCounter(currentOneBased: Int, total: Int): String
    val voiceSpeakingCaption: String
    val voiceInterimUserCaption: String
    val feedbackThanksToast: String
    val connectionErrorTitle: String
    val connectionErrorSubtitle: String
    val retryBtn: String
    // Nested showcase strings
    val showcase: ShowcaseStrings
}

private val EnglishShowcaseStrings: ShowcaseStrings = object : ShowcaseStrings {
    override val navPreviewTitle = "Live NavigationBar Preview"
    override val navStyleMinimalShort = "Minimal"
    override val navStylePillShort = "Pill"
    override val navStyleDockedShort = "Docked"
    override val navOptionsTitle = "Navigation Options"
    override val navShowLabelsTitle = "Show labels"
    override val navShowLabelsSummary = "Toggle icon caption row below indicators"
    override val navShowDotTitle = "Show dot badge"
    override val navShowDotSummary = "Displays badge indicator on Projects tab"
    override val navClusterTitle = "ConnectedIconButtonGroup & CircularIconButton"
    override val navThreeBtnTitle = "3-button cluster"
    override val navThreeBtnSummary = "Switch between 2 and 3 connected action buttons"
    override val navToastSearch = "Cluster Search tapped"
    override val navToastGhost = "Cluster Ghost tapped"
    override val navToastMenu = "Circular menu button tapped"
    override val btnVariantsTitle = "All 5 ButtonVariants"
    override val btnSizeCompact = "Compact"
    override val btnSizeRegular = "Regular"
    override val btnSizeLarge = "Large"
    override val btnPrimary = "Primary"
    override val btnAccent = "Accent"
    override val btnSecondary = "Secondary"
    override val btnGhost = "Ghost"
    override val btnDestructive = "Destructive"
    override val btnClickedSuffix = "clicked"
    override val btnStatesTitle = "Interactive States"
    override val btnEnabledTitle = "Enabled"
    override val btnEnabledSummary = "Disable all buttons to inspect disabled alpha"
    override val btnLoadingTitle = "Loading"
    override val btnLoadingSummary = "Show inline spinner & lock clicks"
    override val btnFabSectionTitle = "FAB & Icon Buttons"
    override val btnToastFab = "ExtendedFab tapped"
    override val btnToastCircle = "CircularIconButton tapped"
    override val btnToastIcon = "IconButton tapped"
    override val inputStatesTitle = "TextField States"
    override val inputWorkspaceLabel = "Workspace name"
    override val inputWorkspacePlaceholder = "Type to test focus & clear…"
    override val inputWorkspaceHelper = "Animated 1dp → 1.5dp border on focus"
    override val inputWorkspaceError = "Workspace name is required"
    override val inputNotesLabel = "Notes (multiline 16dp radius)"
    override val inputNotesDefault = "Opuix Design Tokens\nAnimated border focus ring"
    override val inputTogglesTitle = "Input Toggles"
    override val inputErrorStateTitle = "Error state"
    override val inputErrorStateSummary = "Highlights border and helper caption in error tone"
    override val inputEnabledSummary = "Toggle field interactivity"
    override val inputComposerTitle = "ComposerBar Playground"
    override val inputComposerDesc = "Type text to watch the expressive voice ↔ send icon morph, or tap + for the anchored popover."
    override val inputComposerPlaceholder = "Try typing a message…"
    override val inputPhotos = "Photos"
    override val inputToastMic = "Mic tapped"
    override val inputToastSentPrefix = "Sent:"
    override val inputToastPickedPrefix = "Picked"
    override val inputExtendedTitle = "Search Capsule, Input Dialogs & Editor"
    override val inputSearchCapsulePlaceholder = "Search recents"
    override val inputRenameDialogBtn = "Rename dialog (1-line)"
    override val inputInstructionsDialogBtn = "Instructions dialog (multi-line)"
    override val inputOpenAddTextEditorBtn = "Open “Add text content” editor"
    override val sliderSectionTitle = "Slider"
    override val sliderValueLabel = "Value"
    override val sliderStepsLabel = "Steps"
    override val sliderDisabledLabel = "Disabled"
    override val rangeSliderSectionTitle = "Range Slider"
    override val rangeSliderLabel = "Range"
    override val verticalSliderSectionTitle = "Vertical Slider"
    override val vSliderNormal = "Normal"
    override val vSliderSteps = "Steps"
    override val vSliderPoints = "Points"
    override val vSliderCustom = "Custom"
    override val vSliderDisabled = "Disabled"
    override val openSlidersShowcaseTitle = "Open Sliders & Range Gallery"
    override val openSlidersShowcaseSummary = "Standard, stepped, range & 5-column vertical sliders"
    override val cardBorderedTitle = "Bordered Card"
    override val cardBorderedDesc = "20dp radius with hairline border in light mode and subtle dark border."
    override val cardTonalTitle = "Borderless Tonal Card"
    override val cardTonalDesc = "Uses surfaceAlt tonal separation instead of a hairline border."
    override val prefGroupTitle = "Segmented Preference Group"
    override val prefBlueSwitchTitle = "Blue active switch"
    override val prefBlueSwitchSummary = "Uses #2A78D6 / #257DE0 active track fill"
    override val prefSecondarySwitchTitle = "Secondary toggle"
    override val prefSecondarySwitchSummary = "Off state neutral capsule track"
    override val prefDensityTitle = "Density preset"
    override val prefDensityStandard = "Standard"
    override val prefDensityCompact = "Compact"
    override val prefDensityRelaxed = "Relaxed"
    override val prefRadioATitle = "Option A (Radio)"
    override val prefRadioASummary = "Primary recommended mode"
    override val prefRadioBTitle = "Option B (Radio)"
    override val prefRadioBSummary = "Alternative configuration"
    override val prefArrowTitle = "SuperArrow row"
    override val prefArrowRight = "Detail"
    override val prefArrowToast = "SuperArrow clicked"
    override val mediaCardsShowcaseTitle = "Large & Small Media Cards"
    override val mediaCardsShowcaseDesc = "Editorial full-width cards and compact 2-column thumbnail cards powered by OpuixCardArtworkPreset."
    override val mediaCarouselShowcaseTitle = "Scrolling Image Carousel"
    override val mediaOpenGalleryBtn = "Open full Cards & Gallery"
    override val chipsSectionTitle = "Chips (multi-select & disabled)"
    override val chipVerified = "Verified"
    override val chipFoundation = "Warm Paper"
    override val chipTokens = "Tokens"
    override val chipKmp = "KMP"
    override val chipDisabled = "Disabled"
    override val tagsSectionTitle = "Status Tags"
    override val tagSuccess = "SUCCESS"
    override val tagWarning = "WARNING"
    override val tagError = "ERROR"
    override val tagInfo = "INFO"
    override val tagAccent = "ACCENT"
    override val tagNeutral = "NEUTRAL"
    override val progressSectionTitle = "Interactive Progress & Indicators"
    override val progressStaticTitle = "1. Static & Standard Progress"
    override val progressQuotaTitle = "2. Quota Tier Progress"
    override val progressQuotaLow = "Daily chat quota"
    override val progressQuotaMid = "Reasoning compute"
    override val progressQuotaHigh = "Monthly storage"
    override val progressQuotaInteractive = "Interactive quota"
    override val progressAutoTitle = "3. Auto-Oscillating Horizontal & Vertical"
    override val progressSliderSyncTitle = "4. Live Slider-Coupled Progress"
    override val progressSliderHorizontal = "Horizontal control"
    override val progressSliderVertical = "Vertical control"
    override val meterLabel = "Token fidelity"
    override val uncheckBtn = "Uncheck"
    override val checkRingBtn = "Check ring"
    override val bannerInfoTitle = "Info Banner"
    override val bannerInfoMsg = "Subtle link-tinted informational callout."
    override val bannerAccentTitle = "Accent Banner"
    override val bannerAccentMsg = "Terracotta-tinted highlight callout."
    override val bannerAccentAction = "Ping"
    override val bannerAccentToast = "Banner action"
    override val bannerWarningTitle = "Warning Banner"
    override val bannerWarningMsg = "Attention needed before shipping."
    override val bannerErrorTitle = "Error Banner"
    override val bannerErrorMsg = "Recoverable validation error message."
    override val overlayTriggerTitle = "Trigger Overlays"
    override val overlayMenuDuplicate = "Duplicate"
    override val overlayMenuShare = "Share link"
    override val overlayMenuDelete = "Delete item"
    override val overlayStdDialogTitle = "Standard SuperDialog"
    override val overlayStdDialogSummary = "24dp radius, 200ms scrim, 100ms exit"
    override val overlayDestDialogTitle = "Destructive SuperDialog"
    override val overlayDestDialogSummary = "Red primary confirmation button"
    override val overlayStdSheetTitle = "Bottom Sheet (24dp standard)"
    override val overlayStdSheetSummary = "32x4dp handle with drag-to-dismiss"
    override val overlayHeroSheetTitle = "Bottom Sheet (42dp hero radius)"
    override val overlayHeroSheetSummary = "Tall rounded hero sheet presentation"
    override val overlaySnackbarTitle = "Inverse Snackbar with Undo"
    override val overlaySnackbarSummary = "Monochrome inverted toast bar"
    override val overlaySnackbarToast = "Item archived"
    override val overlayMultiSnackbarTitle = "Stack Multiple Snackbars"
    override val overlayMultiSnackbarSummary = "Trigger 3 numbered toasts to preview upward stacking"
    override val overlayMultiSnackbarPrefix = "Synced notification"
    override val overlayTopErrorTitle = "Top-Down Error Banner"
    override val overlayTopErrorSummary = "Connection error with Retry pill & dismiss"
    override val overlayTopVoiceEndedTitle = "Top-Down Voice Ended Banner"
    override val overlayTopVoiceEndedSummary = "Voice chat ended · 37s with thumbs feedback"
    override val overlayBottomFeedbackTitle = "Bottom-Up Feedback Toast"
    override val overlayBottomFeedbackSummary = "Checkmark confirmation with dismiss icon"
    override val overlayDropdownTitle = "Anchored DropdownMenu"
    override val overlayCloseMenu = "Close menu"
    override val overlayOpenMenu = "Open anchored menu"
    override val overlaySelectedPrefix = "Selected"
    override val overlayDialogApplyTitle = "Apply changes?"
    override val overlayDialogApplyDesc = "Standard confirmation dialog using OpuixMotion dialogEnter/dialogExit."
    override val overlayDialogAppliedToast = "Changes applied"
    override val overlayDialogDeleteTitle = "Delete workspace?"
    override val overlayDialogDeleteDesc = "This action cannot be undone in this preview dialog."
    override val overlayDialogKeepBtn = "Keep"
    override val overlayDialogDeletedToast = "Simulated delete"
    override val overlaySheetStdTitle = "Standard Sheet (24dp)"
    override val overlaySheetStdDesc = "Drag downward past the threshold to dismiss with spring rebound."
    override val overlaySheetStdToast = "Standard sheet confirmed"
    override val overlaySheetHeroTitle = "Hero Sheet (42dp)"
    override val overlaySheetHeroDesc = "Uses heroTopRadius = true for expressive rounded top shoulders."
    override val overlaySheetHeroBtn = "Got it"
    override val typeHeaderTitle = "Title Styles"
    override val typeBodySectionTitle = "Body & Display Styles"
    override val typeWeightTitle = "550 Emphasis Weight Comparison"
    override val typeWeight400 = "Weight 400 · Normal"
    override val typeWeight550 = "Weight 550 · OpuixFontWeights.Emphasized"
    override val typeWeight600 = "Weight 600 · SemiBold"
    override val typeSwatchesTitle = "Surface Tier Swatches"
    override val motion1Title = "1. Tab Pill Spring"
    override val motion1Spec = "dampingRatio = 0.85f · stiffness = 580f"
    override val motion2Title = "2. Drawer Depth Scale"
    override val motion2Spec = "scale 1.0 → 0.93f · radius 0 → 28dp"
    override val motion2Open = "Open"
    override val motion2SheetPrefix = "Sheet content"
    override val motion3Title = "3. Popover Origin Scale"
    override val motion3Spec = "0.8f → 1.0f fast spatial spring · 100ms exit"
    override val motion3Hide = "Hide"
    override val motion3Trigger = "Trigger"
    override val motion3OptSpring = "Spring Enter"
    override val motion3OptExit = "EaseOutQuart Exit"
    override val motion4Title = "4. Screen Push / Pop"
    override val motion4Spec = "±30dp · 250ms EaseEmphasizedDecelerate"
    override val motion4Pop = "Pop"
    override val motion4Push = "Push"
    override val motion4DepthPrefix = "Route depth:"
    override val motion5Title = "5. Expressive Icon Pop"
    override val motion5Spec = "0.6f ↔ 1.0f · damping 0.6f · stiffness 800f"
    override val motion6Title = "6. Switch Spring (Slide & Release)"
    override val motion6RowTitle = "Toggle or drag horizontally"
    override val motion6RowSummary = "Thumb stretches 19→23dp · live track blend · #2A78D6"
    override val motionSnackbarToast = "Animated Snackbar!"
}

private val ChineseShowcaseStrings: ShowcaseStrings = object : ShowcaseStrings {
    override val navPreviewTitle = "导航栏实时预览"
    override val navStyleMinimalShort = "极简"
    override val navStylePillShort = "胶囊"
    override val navStyleDockedShort = "停靠"
    override val navOptionsTitle = "导航栏选项"
    override val navShowLabelsTitle = "显示标签文字"
    override val navShowLabelsSummary = "在图标下方切换显示文字说明行"
    override val navShowDotTitle = "显示红点徽标"
    override val navShowDotSummary = "在「项目」标签图标右上角显示提示圆点"
    override val navClusterTitle = "组合按钮组与圆形顶栏按钮"
    override val navThreeBtnTitle = "3 按钮组合模式"
    override val navThreeBtnSummary = "在 2 个与 3 个连体操作按钮间切换"
    override val navToastSearch = "已点击组合搜索按钮"
    override val navToastGhost = "已点击组合无痕按钮"
    override val navToastMenu = "已点击圆形菜单按钮"
    override val btnVariantsTitle = "全部 5 种按钮变体"
    override val btnSizeCompact = "紧凑"
    override val btnSizeRegular = "常规"
    override val btnSizeLarge = "大号"
    override val btnPrimary = "主按钮"
    override val btnAccent = "强调"
    override val btnSecondary = "次按钮"
    override val btnGhost = "幽灵"
    override val btnDestructive = "危险"
    override val btnClickedSuffix = "已点击"
    override val btnStatesTitle = "交互状态控制"
    override val btnEnabledTitle = "启用状态"
    override val btnEnabledSummary = "关闭以检视所有按钮的禁用透明度"
    override val btnLoadingTitle = "加载中状态"
    override val btnLoadingSummary = "显示内联加载转圈并锁定重复点击"
    override val btnFabSectionTitle = "悬浮按钮与图标按钮"
    override val btnToastFab = "已点击扩展悬浮按钮"
    override val btnToastCircle = "已点击圆形顶栏按钮"
    override val btnToastIcon = "已点击图标按钮"
    override val inputStatesTitle = "输入框状态演示"
    override val inputWorkspaceLabel = "工作区名称"
    override val inputWorkspacePlaceholder = "输入文字以测试聚焦与清除…"
    override val inputWorkspaceHelper = "聚焦时边框由 1dp 平滑过渡至 1.5dp"
    override val inputWorkspaceError = "请输入工作区名称"
    override val inputNotesLabel = "备注（多行 16dp 圆角）"
    override val inputNotesDefault = "Opuix 设计令牌\n带聚焦光环动画的多行输入框"
    override val inputTogglesTitle = "输入状态开关"
    override val inputErrorStateTitle = "错误状态"
    override val inputErrorStateSummary = "将边框与辅助提示切换为错误警示色"
    override val inputEnabledSummary = "切换输入框可编辑交互状态"
    override val inputComposerTitle = "ComposerBar 输入胶囊演练"
    override val inputComposerDesc = "键入文字查看语音 ↔ 发送按钮弹性变形，点击 + 号展开锚定弹窗菜单。"
    override val inputComposerPlaceholder = "试试输入一段消息…"
    override val inputPhotos = "相册"
    override val inputToastMic = "已点击麦克风"
    override val inputToastSentPrefix = "已发送："
    override val inputToastPickedPrefix = "已选择"
    override val inputExtendedTitle = "搜索胶囊、输入弹窗与全屏编辑器"
    override val inputSearchCapsulePlaceholder = "搜索最近对话"
    override val inputRenameDialogBtn = "重命名输入弹窗（单行）"
    override val inputInstructionsDialogBtn = "项目指令弹窗（多行）"
    override val inputOpenAddTextEditorBtn = "打开「添加文本内容」编辑器"
    override val sliderSectionTitle = "滑块控件"
    override val sliderValueLabel = "标准滑块"
    override val sliderStepsLabel = "分段步进"
    override val sliderDisabledLabel = "禁用状态"
    override val rangeSliderSectionTitle = "区间滑块"
    override val rangeSliderLabel = "区间"
    override val verticalSliderSectionTitle = "竖向滑块"
    override val vSliderNormal = "标准"
    override val vSliderSteps = "步进"
    override val vSliderPoints = "刻度点"
    override val vSliderCustom = "自定义"
    override val vSliderDisabled = "禁用"
    override val openSlidersShowcaseTitle = "打开滑块与区间控件演示"
    override val openSlidersShowcaseSummary = "标准、步进、双柄区间与五列竖向滑块"
    override val cardBorderedTitle = "描边卡片"
    override val cardBorderedDesc = "20dp 圆角配合浅色细线描边与柔和深色边界。"
    override val cardTonalTitle = "无描边色调卡片"
    override val cardTonalDesc = "使用 surfaceAlt 色调层级区分而非细线边框。"
    override val prefGroupTitle = "分段设置项组"
    override val prefBlueSwitchTitle = "蓝色激活开关"
    override val prefBlueSwitchSummary = "采用 #2A78D6 / #257DE0 激活轨道填充色"
    override val prefSecondarySwitchTitle = "次级开关项"
    override val prefSecondarySwitchSummary = "关闭态呈现柔和中性胶囊轨道"
    override val prefDensityTitle = "排版密度预设"
    override val prefDensityStandard = "标准"
    override val prefDensityCompact = "紧凑"
    override val prefDensityRelaxed = "宽松"
    override val prefRadioATitle = "选项 A（单选）"
    override val prefRadioASummary = "默认推荐配置模式"
    override val prefRadioBTitle = "选项 B（单选）"
    override val prefRadioBSummary = "备选自定义模式"
    override val prefArrowTitle = "SuperArrow 跳转行"
    override val prefArrowRight = "详情"
    override val prefArrowToast = "已点击 SuperArrow 行"
    override val mediaCardsShowcaseTitle = "大卡片与小卡片展示"
    override val mediaCardsShowcaseDesc = "基于 OpuixCardArtworkPreset 绘制的通栏大图卡片与双列紧凑缩略卡片。"
    override val mediaCarouselShowcaseTitle = "滚动图片轮播"
    override val mediaOpenGalleryBtn = "打开完整卡片与图集展览"
    override val chipsSectionTitle = "标签胶囊（多选与禁用态）"
    override val chipVerified = "已验证"
    override val chipFoundation = "暖纸质感"
    override val chipTokens = "设计令牌"
    override val chipKmp = "KMP 跨端"
    override val chipDisabled = "禁用态"
    override val tagsSectionTitle = "语义状态徽标"
    override val tagSuccess = "成功"
    override val tagWarning = "警告"
    override val tagError = "错误"
    override val tagInfo = "信息"
    override val tagAccent = "强调"
    override val tagNeutral = "中性"
    override val progressSectionTitle = "交互进度条与状态指示器"
    override val progressStaticTitle = "1. 静态与常规进度条"
    override val progressQuotaTitle = "2. 百分比额度变色进度条"
    override val progressQuotaLow = "日常对话额度"
    override val progressQuotaMid = "推理算力额度"
    override val progressQuotaHigh = "本月存储额度"
    override val progressQuotaInteractive = "交互额度试算"
    override val progressAutoTitle = "3. 自动增减的横向与竖向进度条"
    override val progressSliderSyncTitle = "4. 按滑动输入比例实时变换"
    override val progressSliderHorizontal = "横向联动输入"
    override val progressSliderVertical = "竖向联动"
    override val meterLabel = "设计令牌保真度"
    override val uncheckBtn = "取消勾选"
    override val checkRingBtn = "完成勾选环"
    override val bannerInfoTitle = "信息提示横幅"
    override val bannerInfoMsg = "清透链接蓝底色的常规信息提示卡片。"
    override val bannerAccentTitle = "强调提示横幅"
    override val bannerAccentMsg = "陶土橙色调的重点功能高亮提示。"
    override val bannerAccentAction = "触发"
    override val bannerAccentToast = "已响应横幅操作"
    override val bannerWarningTitle = "警告提示横幅"
    override val bannerWarningMsg = "发布前需要留意的重要状态提醒。"
    override val bannerErrorTitle = "错误提示横幅"
    override val bannerErrorMsg = "可恢复的表单校验异常提示。"
    override val overlayTriggerTitle = "触发弹窗与反馈"
    override val overlayMenuDuplicate = "创建副本"
    override val overlayMenuShare = "分享链接"
    override val overlayMenuDelete = "删除条目"
    override val overlayStdDialogTitle = "标准 SuperDialog 对话框"
    override val overlayStdDialogSummary = "24dp 圆角、200ms 遮罩渐入与 100ms 退场"
    override val overlayDestDialogTitle = "危险操作确认框"
    override val overlayDestDialogSummary = "高亮红色主确认按钮防止误触"
    override val overlayStdSheetTitle = "底部弹窗（24dp 标准圆角）"
    override val overlayStdSheetSummary = "32×4dp 拖拽把手，支持下拉阻尼关闭"
    override val overlayHeroSheetTitle = "底部弹窗（42dp 大圆角）"
    override val overlayHeroSheetSummary = "富有表现力的大弧度顶部圆角展示"
    override val overlaySnackbarTitle = "带撤销操作的反色提示条"
    override val overlaySnackbarSummary = "高对比度单色反转底部提示条"
    override val overlaySnackbarToast = "已归档所选条目"
    override val overlayMultiSnackbarTitle = "连发多条叠加通知"
    override val overlayMultiSnackbarSummary = "连续触发 3 条带序号提示条，演示向上堆叠"
    override val overlayMultiSnackbarPrefix = "状态通知"
    override val overlayTopErrorTitle = "顶部错误横幅（含重试）"
    override val overlayTopErrorSummary = "顶栏下方滑入，带重试胶囊与关闭按钮"
    override val overlayTopVoiceEndedTitle = "顶部语音结束横幅（含反馈）"
    override val overlayTopVoiceEndedSummary = "语音对话已结束 · 37s，含赞同反馈"
    override val overlayBottomFeedbackTitle = "底部反馈提示条"
    override val overlayBottomFeedbackSummary = "带勾选确认与关闭按钮的底部提示"
    override val overlayDropdownTitle = "锚定下拉菜单 DropdownMenu"
    override val overlayCloseMenu = "收起菜单"
    override val overlayOpenMenu = "打开锚定菜单"
    override val overlaySelectedPrefix = "已选择"
    override val overlayDialogApplyTitle = "应用当前更改？"
    override val overlayDialogApplyDesc = "使用 OpuixMotion dialogEnter / dialogExit 动效的标准确认框。"
    override val overlayDialogAppliedToast = "更改已应用"
    override val overlayDialogDeleteTitle = "删除工作区？"
    override val overlayDialogDeleteDesc = "此预览对话框用于演示不可逆危险操作的二次确认。"
    override val overlayDialogKeepBtn = "保留"
    override val overlayDialogDeletedToast = "已模拟删除操作"
    override val overlaySheetStdTitle = "标准底部弹窗 (24dp)"
    override val overlaySheetStdDesc = "向下拖拽超过阈值即可触发阻尼回弹并顺滑关闭。"
    override val overlaySheetStdToast = "已确认标准弹窗"
    override val overlaySheetHeroTitle = "大圆角弹窗 (42dp)"
    override val overlaySheetHeroDesc = "启用 heroTopRadius = true 呈现舒展的 42dp 顶部大弧度。"
    override val overlaySheetHeroBtn = "知道了"
    override val typeHeaderTitle = "标题字样"
    override val typeBodySectionTitle = "正文与展示字样"
    override val typeWeightTitle = "550 强调字重对比"
    override val typeWeight400 = "字重 400 · 常规 Normal"
    override val typeWeight550 = "字重 550 · OpuixFontWeights.Emphasized"
    override val typeWeight600 = "字重 600 · 半粗 SemiBold"
    override val typeSwatchesTitle = "表面层级色板"
    override val motion1Title = "1. 底部标签胶囊弹簧"
    override val motion1Spec = "阻尼比 0.85 · 刚度 580 · 支持跨标签拖拽"
    override val motion2Title = "2. 抽屉景深缩放"
    override val motion2Spec = "缩放 1.0 → 0.93 · 圆角 0 → 28dp"
    override val motion2Open = "展开"
    override val motion2SheetPrefix = "主页面景深进度"
    override val motion3Title = "3. 锚定菜单原点缩放"
    override val motion3Spec = "0.8 → 1.0 快速空间弹簧 · 100ms 退场"
    override val motion3Hide = "收起"
    override val motion3Trigger = "触发"
    override val motion3OptSpring = "弹簧弹出"
    override val motion3OptExit = "EaseOutQuart 收起"
    override val motion4Title = "4. 页面压栈与退栈"
    override val motion4Spec = "±30dp · 250ms EaseEmphasizedDecelerate"
    override val motion4Pop = "退栈"
    override val motion4Push = "压栈"
    override val motion4DepthPrefix = "当前路由深度："
    override val motion5Title = "5. 图标弹性变形"
    override val motion5Spec = "0.6 ↔ 1.0 · 阻尼 0.6 · 刚度 800"
    override val motion6Title = "6. 开关弹簧（点击或横滑拖拽）"
    override val motion6RowTitle = "点击切换或左右拖拽滑块"
    override val motion6RowSummary = "滑块拉伸 19→23dp · 轨道实时混色 · #2A78D6"
    override val motionSnackbarToast = "动态提示条已弹出"
}

val EnglishGalleryStrings: GalleryStrings = object : GalleryStrings {
    override val isZh = false
    override val tabChat = "Chat"
    override val tabProjects = "Projects"
    override val tabCode = "Code"
    override val tabArtifacts = "Artifacts"
    override val randomGreetings = listOf(
        "How can I help you today?",
        "What can I do for you?",
        "What are we building?",
        "What are you working on?",
        "Welcome back, Opuix",
        "Coffee and fresh ideas?",
        "What shall we create?",
        "Ready whenever you are",
        "Where shall we begin?",
        "Let's think it through",
        "What topic shall we explore?",
        "Any new ideas today?",
        "Good to see you again",
        "Keep it simple — ask away",
        "Tell me what's on your mind",
        "What are you thinking about?",
        "How can I assist?",
        "Start a new conversation?",
        "Catch an idea before it fades",
        "How is your day going?",
        "What can we organize?",
        "Take a seat and let's talk",
        "All ears — go ahead",
        "Code or writing today?",
        "Leave the complexity here",
        "Ask anything, anytime",
        "What puzzle shall we solve?",
    )
    override val morningGreetings = listOf(
        "Good morning — what's on the agenda?",
        "Fresh morning, fresh ideas?",
        "Good morning, ready when you are",
        "Morning — where shall we begin?",
    )
    override val noonGreetings = listOf(
        "Good midday — how's your day going?",
        "Midday check-in — how can I help?",
        "Good noon — what can we organize?",
        "Halfway through the day — what's next?",
    )
    override val afternoonGreetings = listOf(
        "Good afternoon — what are you working on?",
        "Afternoon — let's think it through",
        "Good afternoon, what topic shall we explore?",
        "Afternoon studio — what shall we build?",
    )
    override val eveningGreetings = listOf(
        "Good evening — how can I help?",
        "Quiet evening for a chat?",
        "Good evening — what's on your mind?",
        "Evening thoughts — catch an idea before it fades",
    )
    override val lateNightGreetings = listOf(
        "Up late tonight?",
        "Late-night session — what puzzle shall we solve?",
        "Burning the midnight oil?",
        "Quiet night for deep thinking",
    )
    override val greetingTitle = "How can I help you today?"
    override val appearancePreviewBody = "Adjust color mode, contrast, and response style. Tap the headline above to cycle random greetings."
    override val incognitoTitle = "Incognito"
    override val incognitoSubtitle = "Ask anything without saving this preview session to Recents."
    override val incognitoBannerTitle = "Incognito mode active"
    override val incognitoBannerMsg = "Temporary preview chat. History is cleared on reset."
    override val incognitoEnabledToast = "Incognito enabled"
    override val incognitoOffToast = "Incognito off"
    override val incognitoTag = "INCOGNITO"
    override val livePreviewTag = "LIVE PREVIEW"
    override val composerPlaceholder = "Ask Opuix"
    override val composerPlaceholderIncognito = "Ask in Incognito"
    override val newChat = "New chat"
    override val startedFreshChat = "Started fresh chat"
    override val chipExploreComponents = "Explore Components"
    override val chipMotionLab = "Motion Lab"
    override val chipTryLight = "Try light mode"
    override val chipTryDark = "Try dark mode"
    override val chipShowTokens = "Show tokens"
    override val chipSnowEgg = "Holiday snow"
    override val voiceModeToast = "Opening Voice mode"
    override val voiceConnecting = "Hold tight, connecting…"
    override val voiceListening = "Listening…"
    override val voiceMuted = "Microphone muted"
    override val voiceModeTitle = "Voice mode"
    override val voiceEndedToast = "Voice chat ended"
    override val dictationTranscribingTitle = "Transcribing your words..."
    override val dictationTranscribingSubtitle = "They'll be added if you wait here."
    override val sampleDictatedPrompt = "Compare Opuix's five progress bar variants and three tactile sliders."
    override val modelSheetTitle = "Model"
    override val modelFootnote = "Model selection applies to new messages in this preview session."
    override val learnMore = "Learn more"
    override val effortTitle = "Effort"
    override val effortRecommended = "Recommended"
    override val effortMaxWarning = "3.5× or more usage"
    override val effortFootnote = "Higher effort means more thorough responses, but takes longer and uses your limits faster."
    override val moreModelsTitle = "More models"
    override val moreModelsFootnote = "Legacy and extended releases. Selecting any model applies it to this preview session."
    override val thinkingLabel = "Thinking"
    override val thinkingInProgress = "Thinking..."
    override val thinkingSheetTitle = "Thinking"
    override val chatDisclaimer = "Opuix can make mistakes. Please double-check responses."
    override val chatActionCopy = "Copy"
    override val chatActionCopyMessage = "Copy message"
    override val chatActionSelectText = "Select text"
    override val chatActionEdit = "Edit"
    override val chatActionCopied = "Copied to clipboard"
    override val editingMessageBanner = "Editing message"
    override val editedRestartHint = "Opuix will start over from your edited message."
    override val defaultMessageTimestamp = "Dec 26, 2026, 3:02 PM"
    override val chatActionShare = "Share"
    override val chatActionSharedToast = "Ready to share"
    override val chatActionSpeak = "Read aloud"
    override val chatActionPauseSpeak = "Pause reading"
    override val chatActionLike = "Good response"
    override val chatActionDislike = "Bad response"
    override val chatActionFeedbackToast = "Thanks for your feedback"
    override val chatActionRegenerate = "Retry"
    override val cdScrollToBottom = "Scroll to bottom"
    override val searchRecentsHeader = "Recents"
    override val stoppedGenerationToast = "Stopped response"
    override val snowEnabledToast = "Holiday snowfall enabled"
    override val snowDisabledToast = "Snowfall paused"
    override val streamingMeta = "Opuix · Streaming"
    override val youLabel = "You"
    override val fontSerifLabel = "Serif"
    override val fontSansLabel = "Sans"
    override val cdOpenMenu = "Open menu"
    override val cdToggleSidebar = "Toggle sidebar"
    override val cdGoBack = "Go back"
    override val cdSearch = "Search"
    override val cdSettings = "Settings"
    override val cdIncognito = "Incognito"
    override val cdSnowToggle = "Toggle snow"
    override val cdFilterProjects = "Filter projects"
    override val cdFilterRecents = "Filter recents"
    override val cdMoreOptions = "More options"
    override val cdOpuixMark = "Opuix mark"
    override val cdArchive = "Archive"
    override val cdDelete = "Delete"
    override val cdPin = "Pin"
    override val cdUnpin = "Unpin"
    override val attachExplore = "Explore Components"
    override val attachMotionLab = "Motion Lab"
    override val attachNewProject = "New Project"
    override val attachCamera = "Camera"
    override val attachFiles = "Files"
    override val attachOpenDialog = "Open dialog"
    override val attachBottomSheet = "Bottom sheet"
    override val filterAll = "Filter: All"
    override val filterPinned = "Filter: Pinned"
    override val filterActive = "Filter: Active"
    override val sortRecent = "Sort: Recent"
    override val sortName = "Sort: Name"
    override val sortRecentShort = "Recent"
    override val sortNameShort = "Name"
    override val menuSectionLayout = "Layout"
    override val menuSectionSortBy = "Sort by"
    override val menuSectionCategory = "Category"
    override val moreSwitchLight = "Switch to Light mode"
    override val moreSwitchDark = "Switch to Dark mode"
    override val moreHighContrastOn = "High contrast: On"
    override val moreHighContrastOff = "High contrast: Off"
    override val moreNavBarPrefix = "Nav bar:"
    override val moreMotionLab = "Open Motion Lab"
    override val moreSettings = "Open Settings"
    override val navActionCopySnippet = "Copy sample snippet"
    override val navActionGoFirstCard = "Scroll to first card"
    override val navActionExploreGallery = "Open media gallery"
    override val navActionMotionLab = "Open Motion Lab"
    override val navActionLicenses = "Open-source licenses"
    override val navMinimal = "Minimal"
    override val navFloatingPill = "Floating pill"
    override val navDocked = "Docked"
    override val drawerExhibition = "Component Exhibition"
    override val drawerQuickJump = "More"
    override val drawerRecents = "Recents"
    override val drawerSearch = "Search"
    override val drawerSettingsAbout = "Settings & About"
    override val drawerProjectsHub = "Projects & Gallery"
    override val drawerCodeLab = "Code & Tokens"
    override val drawerArtifactsIcons = "Artifacts & Icons"
    override val drawerFilterAll = "All"
    override val drawerFilterPinned = "Pinned"
    override val drawerFilterWorking = "Working"
    override val drawerFilterNeedsInput = "Needs input"
    override val drawerFilterArchived = "Archived"
    override val drawerEmptyFiltered = "Nothing here yet"
    override val drawerSelectAll = "Select all"
    override val drawerMarkUnread = "Mark as unread"
    override val drawerMarkRead = "Mark as read"
    override val drawerArchivedToast = "Archived selected chats"
    override val drawerDeletedToast = "Deleted selected chats"
    override val drawerPinnedToast = "Pinned selected chats"
    override val drawerUnpinnedToast = "Unpinned selected chats"
    override val searchPlaceholder = "Search chats, UI, icons…"
    override val drawerSearchPlaceholder = "Search chats & recents…"
    override val searchRecent = "Recent searches"
    override val searchClear = "Clear"
    override val searchNoMatches = "No matches for"
    override val searchHint = "Try searching “Motion”, “Switch”, “Ghost”, or “surfaceSheet”."
    override val searchTopBadge = "Showing top items per group"
    override val scopeAll = "All"
    override val scopeChats = "Chats"
    override val scopeProjects = "Projects"
    override val scopeComponents = "Components"
    override val scopeIcons = "Icons"
    override val scopeTokens = "Tokens"
    override val projectsTitle = "Projects"
    override val workspacesGroup = "Workspaces"
    override val selectedSuffix = "selected"
    override val archivedToast = "Archived selected items"
    override val deletedToast = "Deleted selected items"
    override val filterChipPrefix = "Filter"
    override val sortChipPrefix = "Sort"
    override val resetFilter = "Reset filter"
    override val noProjectsMatch = "No projects match"
    override val pinnedTag = "PINNED"
    override val pinTag = "PIN"
    override val activeTag = "ACTIVE"
    override val pausedTag = "PAUSED"
    override val componentGalleryTitle = "Opuix Component Gallery"
    override val componentGallerySubtitle = "Tap any category to open its interactive exhibition page with live controls and motion previews."
    override val exhibitionGroup = "Interactive Exhibition"
    override val suitesTag = "8 SUITES"
    override val createNewProject = "Create new project"
    override val newProjectFab = "New project"
    override val createProjectDesc = "Adds a real workspace item to the Projects list (long-press to multi-select)."
    override val projectNameLabel = "Project name"
    override val projectNamePlaceholder = "e.g. Mobile Design Kit"
    override val projectSummaryLabel = "Summary"
    override val projectSummaryPlaceholder = "Short description…"
    override val workspaceControls = "Workspace Controls"
    override val pinToTop = "Pin to top"
    override val pinToTopSummary = "Keep this project prioritized in Recent sort"
    override val activeStatus = "Active status"
    override val activeStatusSummary = "Include in the Filter → Active view"
    override val relatedExhibition = "Related Exhibition"
    override val copyWorkspaceRef = "Copy workspace reference"
    override val filesUnit = "files"
    override val workspaceDefaultPrefix = "Workspace"
    override val workspaceDefaultSummary = "Interactive Opuix project."
    override val newTag = "NEW"
    override val justNowLabel = "Just now"
    override val shortNowLabel = "now"
    override val codeTitle = "Code"
    override val buildWithOpuix = "Build with Opuix"
    override val buildWithOpuixDesc = "Warm surface tokens and fluid motion crafted for calm, airy cross-platform interfaces."
    override val openSettingsBtn = "Open Settings"
    override val deepDiveLabs = "Deep-Dive Labs"
    override val verifiedSurfaces = "Verified Live Surfaces"
    override val syntaxLabel = "Syntax &"
    override val copiedSnippetPrefix = "Copied"
    override val codeWrapLongLines = "Wrap long lines"
    override val codeSheetTitleSuffix = "code"
    override val codeExamplesTitle = "9-Language Syntax Highlighting"
    override val codeMarkdownSectionTitle = "Editorial Markdown"
    override val codeFilterAll = "All"
    override val codeMarkdownDemo = """
### Editorial Typography & Structure

Opuix renders **bold emphasis**, *subtle italic*, ***combined weight***, and ~~retired specs~~ alongside `OpuixTheme.colors` tokens and [project docs](https://opuix.ui).

- Primary surface rhythm
  - Outer chrome frames the raised sheet
  - Hairline borders replace heavy shadows
- Interactive code cards

1. Inspect highlighted syntax across languages
2. Expand any block into the full-screen viewer

- [x] Nine-language syntax highlighting
- [x] Full-screen line-numbered viewer
- [ ] Custom theme preset export

> Good interfaces stay quiet until your hand reaches for them.

---

| Language | Typing | Target |
| :--- | :---: | ---: |
| Kotlin | Static | Android / JVM |
| Python | Dynamic | Scripts / AI |
| SQL | Schema | Analytics |
    """.trimIndent()
    override val artifactsTitle = "Artifacts"
    override val artifactsHeroTitle = "Create & explore visuals"
    override val artifactsHeroSubtitle = "Preview fanned artwork cards, switch between large feature cards and compact grids, or browse the scrolling gallery."
    override val artifactsExploreBtn = "Explore cards & gallery"
    override val artifactsLayoutLarge = "Large cards"
    override val artifactsLayoutSmallGrid = "Small grid"
    override val artifactsFilterAll = "All"
    override val artifactsFilterVisuals = "Visuals"
    override val artifactsFilterProductivityData = "Work & Data"
    override val artifactsCarouselTitle = "Scrolling Image Showcase"
    override val artifactsSeeAll = "See all"
    override val artifactsMenuLargeCards = "Layout: Large cards"
    override val artifactsMenuSmallGrid = "Layout: Small card grid"
    override val artifactsMenuFilterAll = "Category: All"
    override val artifactsMenuFilterVisuals = "Category: Visuals"
    override val artifactsMenuFilterProdData = "Category: Work & Data"
    override val artifactsMenuOpenGallery = "Explore cards & gallery"
    override val exploreMediaTitle = "Explore Cards & Gallery"
    override val exploreCatAll = "All"
    override val exploreCatVisuals = "Visual Gallery"
    override val exploreCatLargeCards = "Large Cards"
    override val exploreCatSmallCards = "Small Cards"
    override val exploreCatProductivity = "Productivity"
    override val exploreCatData = "Data"
    override val exploreCarouselSection = "Scrolling Image Gallery"
    override val exploreCarouselDesc = "Swipe with neighbor peek, subtle artwork parallax, and interactive aspect ratios."
    override val exploreLargeSection = "Large Feature Cards"
    override val exploreLargeDesc = "Full-width visual cards with category pills, 2-line summaries, and metadata footers."
    override val exploreSmallGridSection = "Small Compact Cards (2-Column Grid)"
    override val exploreSmallStripSection = "Horizontal Small-Card Strip"
    override val exploreMediaDetailPresetPrefix = "Artwork preset:"
    override val exploreMediaCopyPreset = "Copy preset name"
    override val exploreMediaResetFilter = "Reset category filter"
    override val savedArtifactsGroup = "Saved Artifacts"
    override val fluentBannerTitle = "Fluent UI System Icons 20px (MIT)"
    override val fluentBannerMsg = "Unified 20x20 outline & filled vectors plus custom optical glyphs. Tap any icon to inspect."
    override val iconCatalogPrefix = "Icon Catalog"
    override val iconFilterPlaceholder = "Filter icons (e.g. Chat, Code, Ghost)…"
    override val copySymbolName = "Copy symbol name"
    override val iconFilledTag = "FILLED"
    override val iconOutlineTag = "OUTLINE"
    override val closeBtn = "Close"
    override val cancelBtn = "Cancel"
    override val confirmBtn = "Confirm"
    override val applyBtn = "Apply"
    override val doneBtn = "Done"
    override val settingsTitle = "Settings"
    override val settingsProfileTitle = "Opuix"
    override val settingsProfileSubtitle = "v0.1.5 · Compose Multiplatform"
    override val settingsPromoTitle = "Explore Opuix"
    override val settingsPromoSubtitle = "Browse 8 interactive component suites and live motion labs."
    override val settingsPromoCta = "Open Showcase"
    override val settingsNavMotionTitle = "Navigation & Motion"
    override val settingsCapabilitiesTitle = "Capabilities"
    override val settingsOverlaysTitle = "Overlays & Feedback"
    override val settingsAppearanceShort = "Appearance"
    override val settingsLanguageShort = "Language"
    override val sectionAppearance = "Appearance"
    override val colorModeTitle = "Color mode"
    override val sectionLanguage = "Language"
    override val languageTitle = "Language / 语言"
    override val langSystem = "Follow System"
    override val langZhCn = "简体中文"
    override val langEn = "English"
    override val responseFontTitle = "Response font"
    override val fontSansTitle = "Sans-serif"
    override val fontSansSummary = "Clean, compact sans-serif optimized for everyday reading"
    override val fontSerifTitle = "Serif (Default)"
    override val fontSerifSummary = "Warm editorial serif tuned for calm long-form reading"
    override val navBarStyleTitle = "Navigation bar style"
    override val navMinimalSummary = "Sheet-integrated bar with bloom pill"
    override val navFloatingPillSummary = "Detached capsule bar floating above gesture edge"
    override val navDockedSummary = "Grounded bottom strip with hairline divider"
    override val showNavLabelsTitle = "Show nav labels"
    override val showNavLabelsSummary = "Display captions beneath bottom navigation icons"
    override val highContrastTitle = "High contrast"
    override val highContrastSummary = "Deepens secondary text and borders"
    override val appearanceTypographyTitle = "Appearance & Typography"
    override val appearanceTypographySummary = "Color mode, contrast, response typography & live preview"
    override val sectionCapabilities = "Capabilities"
    override val capVizTitle = "Inline visualizations"
    override val capVizSummary = "Generate interactive charts and diagrams in responses."
    override val capCodeTitle = "Code execution and file creation"
    override val capCodeSummary = "Execute code and create docs, slides, and PDFs."
    override val capNetTitle = "Allow network egress"
    override val capNetSummary = "Permit common package managers during analysis."
    override val sectionToolAccess = "Tool access"
    override val toolAutoTitle = "Auto"
    override val toolAutoSummary = "Opuix chooses automatically"
    override val toolOnDemandTitle = "On demand"
    override val toolOnDemandSummary = "Load when needed. More messages, lower accuracy"
    override val sectionOverlays = "Overlays & Feedback"
    override val confirmDialogTitle = "Confirmation dialog"
    override val bottomSheetTitle = "Bottom sheet"
    override val inverseSnackbarTitle = "Inverse snackbar"
    override val savedPrefsToast = "Saved preferences"
    override val sectionInfo = "Info"
    override val aboutLicensesTitle = "About this Gallery"
    override val resetDemoTitle = "Reset demo state"
    override val demoResetToast = "Demo state reset"
    override val livePreviewLabel = "Live Preview"
    override val darkTag = "DARK"
    override val lightTag = "LIGHT"
    override val themeSection = "Theme"
    override val monetSectionTitle = "Dynamic Color"
    override val monetDynamicColorTitle = "Monet Dynamic Color"
    override val monetKeyColorTitle = "Key Color"
    override val monetSystemWallpaper = "System Wallpaper"
    override val monetPaletteStyleTitle = "Palette Style"
    override val monetColorSpecTitle = "Color Spec"
    override val globalScaleSection = "Global Scale"
    override val globalScaleTitle = "UI Scale"
    override val globalScaleHint = "Drag to preview, release to apply"
    override val globalScaleReset = "Reset"
    override val aospEffectsSection = "AOSP Transitions"
    override val aospEffectsEnableTitle = "Enable AOSP Effects"
    override val aospEffectsStyleTitle = "AOSP Transition Style"
    override val aospCornerClipTitle = "Window Corner Clip"
    override val aospBackdropDimTitle = "Backdrop Dim"
    override val aospStyleInwardShrink = "Inward Shrink"
    override val aospStyleCrossActivity = "Cross-Activity"
    override val aospStyleSharedAxisSlide = "Shared Axis X"
    override val aospStyleSharedAxisZ = "Shared Axis Z"
    override val aospStyleBottomUpModal = "Bottom-Up Modal"
    override val responseFontSection = "Response Font"
    override val navChromeSection = "Navigation Chrome"
    override val openTypographyLab = "Open Typography & Surfaces Lab"
    override val creditsSection = "Credits & Open Source"
    override val aboutFontsTitle = "Bundled Typography"
    override val aboutFontsSummary = "SIL Open Font License 1.1 · Variable optical typography"
    override val aboutIconsTitle = "Fluent UI System Icons 20px (MIT)"
    override val aboutIconsSummary = "MIT License · 20x20 outline + filled vectors"
    override val aboutIconsToast = "Fluent-MIT.txt bundled in opuix/THIRD_PARTY_LICENSES/"
    override val aboutTokensTitle = "Design Token Reference"
    override val aboutTokensSummary = "Calibrated for calm, airy cross-platform interfaces"
    override val aboutTokensToast = "Opuix warm surface & motion tokens"
    override val settingsInfoVersion = "Version 0.1.5 (6)"
    override val settingsInfoGuidelines = "Design guidelines"
    override val settingsInfoTerms = "Terms & Apache-2.0"
    override val settingsInfoPrivacy = "Privacy & local data"
    override val settingsInfoLicenses = "Licenses"
    override val settingsInfoAbout = "About Opuix"
    override val licensesPageTitle = "Licenses"
    override val policyGuidelinesBody = "Opuix organizes interfaces around four warm neutral surface tiers, dual-axis variable typography (editorial serif, UI sans, and monospace), and crisp spring-driven transitions calibrated for 120Hz displays."
    override val policyTermsBody = "Opuix and the Gallery preview app are distributed under the Apache License, Version 2.0. Bundled fonts are licensed under the SIL Open Font License 1.1 and vector icons under the MIT License."
    override val policyPrivacyBody = "This Gallery runs 100% locally on your device. No prompts, workspace edits, or preferences are transmitted over the network, and zero analytics or tracking SDKs are included."
    override val undoLabel = "Undo"
    override val catTitles = mapOf(
        ShowcaseCategory.NavigationChrome to "Navigation & Chrome",
        ShowcaseCategory.ButtonsActions to "Buttons & Actions",
        ShowcaseCategory.InputsComposer to "Inputs & Composer",
        ShowcaseCategory.CardsPreferences to "Cards & Preferences",
        ShowcaseCategory.ChipsTagsProgress to "Chips, Tags & Progress",
        ShowcaseCategory.OverlaysFeedback to "Overlays & Feedback",
        ShowcaseCategory.TypographySurfaces to "Typography & Surfaces",
        ShowcaseCategory.MotionLab to "Motion Lab",
    )
    override val catSubtitles = mapOf(
        ShowcaseCategory.NavigationChrome to "Minimal, FloatingPill & Docked bars, top chrome, connected groups",
        ShowcaseCategory.ButtonsActions to "5 button variants, sizes, loading states, FAB & circular buttons",
        ShowcaseCategory.InputsComposer to "TextField, capsule ComposerBar & tactile Sliders",
        ShowcaseCategory.CardsPreferences to "Large/small media cards, carousels, segmented groups & preferences",
        ShowcaseCategory.ChipsTagsProgress to "Chips, tags, banners & 5-mode progress indicators",
        ShowcaseCategory.OverlaysFeedback to "Dialogs, bottom sheets, anchored popovers & stacking snackbar",
        ShowcaseCategory.TypographySurfaces to "Title & body scale specimen, 550 emphasis & surface tiers",
        ShowcaseCategory.MotionLab to "Elastic pill, drawer depth, reveal, voice & springs",
    )
    override val dialogRefreshTitle = "Refresh design tokens?"
    override val dialogRefreshDesc = "Re-applies verified light and dark surface tiers across all components."
    override val tokensVerifiedToast = "Tokens verified"
    override val sheetDemoTitle = "Opuix Bottom Sheet"
    override val sheetDemoDesc = "Uses 24dp top corners, 32x4dp drag handle, critically damped spring rebound, and gesture-bar clearance."
    override val sheetConfirmedToast = "Sheet confirmed"
    override val motionLabExtrasTitle = "Interactive Motion Effects"
    override val triggerCircularReveal = "Circular theme reveal"
    override val triggerVoiceMode = "Open Voice Mode"
    override val triggerSnackbar = "Animated Snackbar toast"
    override val triggerCheckmarkAnim = "Toggle animated checkmark"
    override val recentsTitle = "Recents"
    override val searchPrefix = "Search "
    override val searchRecentsSuffix = "recents"
    override val addTextContentTitle = "Add text content"
    override val documentTitleLabel = "Document title"
    override val documentTitlePlaceholder = "Name your content"
    override val contentLabel = "Content"
    override val contentPlaceholder = "Write or paste text content…"
    override val saveBtn = "Save"
    override val savedContentToast = "Text content saved"
    override val projectInstructions = "Instructions"
    override val projectFiles = "Files"
    override val projectMemory = "Memory"
    override val projectInstructionsPlaceholder = "Set style, instructions, or context for this project…"
    override val projectInstructionsSavedToast = "Instructions saved"
    override val projectMemoryHint = "Project memory summarizes key context across chats."
    override val chatMenuRename = "Rename"
    override val chatMenuOutline = "Conversation outline"
    override val chatMenuFindInChat = "Find in chat"
    override val chatMenuAddToProject = "Add to project"
    override val chatMenuAddTextContent = "Add text content"
    override val renameChatTitle = "Rename chat"
    override val renameChatPlaceholder = "Chat title"
    override val deleteChatTitle = "Delete chat?"
    override val deleteChatDesc = "This conversation will be removed from this preview session."
    override val chatDeletedToast = "Chat deleted"
    override val chatRenamedToast = "Chat renamed"
    override val chatAddedToProjectToast = "Added to project"
    override val shareSheetTitle = "Share chat"
    override val shareSheetDesc = "Copy a clean summary or full transcript of this conversation."
    override val shareCopyTranscript = "Copy transcript"
    override val outlineEmpty = "No turns in this chat yet."
    override val findInChatPlaceholder = "Find in chat…"
    override val findInChatNoMatches = "No matches"
    override val findInChatPrevMatch = "Previous match"
    override val findInChatNextMatch = "Next match"
    override fun findInChatCounter(currentOneBased: Int, total: Int): String = "$currentOneBased of $total"
    override val voiceSpeakingCaption = "Here is a quick breakdown of the surface tokens…"
    override val voiceInterimUserCaption = "Can you compare the light and dark surfaces?"
    override val feedbackThanksToast = "Thanks for the feedback."
    override val connectionErrorTitle = "Connection error"
    override val connectionErrorSubtitle = "Unable to reach Opuix"
    override val retryBtn = "Retry"
    override val showcase = EnglishShowcaseStrings
}

val ChineseGalleryStrings: GalleryStrings = object : GalleryStrings {
    override val isZh = true
    override val tabChat = "对话"
    override val tabProjects = "项目"
    override val tabCode = "代码"
    override val tabArtifacts = "制品"
    override val randomGreetings = listOf(
        "今天有什么可以帮您的？",
        "今天我能帮您做些什么？",
        "我们要做些什么？",
        "您在做什么项目？",
        "欢迎回来，Opuix",
        "来杯咖啡，聊点灵感？",
        "今天想创造些什么？",
        "随时准备就绪",
        "从哪里开始？",
        "一起理清思路吧",
        "今天想探索什么主题？",
        "有什么新想法？",
        "好久不见，近来可好？",
        "化繁为简，尽管开口",
        "说来听听？",
        "此刻在想些什么？",
        "有什么可以效劳的？",
        "开启一段新对话？",
        "灵感一现，记下来吧",
        "今天进展如何？",
        "需要帮您梳理什么？",
        "坐下来慢慢聊",
        "准备好了，请讲",
        "写点代码还是文章？",
        "把复杂留给思考",
        "有问必答，随时开始",
        "想解决什么难题？",
    )
    override val morningGreetings = listOf(
        "早上好，今天有什么计划？",
        "早安，来杯咖啡聊点灵感？",
        "清晨好，从哪里开始？",
        "早上好，随时准备就绪",
    )
    override val noonGreetings = listOf(
        "中午好，今天进展如何？",
        "午安，需要帮您梳理什么？",
        "午间好，有什么可以帮您的？",
        "中午好，一起理清思路吧",
    )
    override val afternoonGreetings = listOf(
        "下午好，正在忙什么项目？",
        "午后好，今天想探索什么主题？",
        "下午好，一起理清思路吧",
        "午后时光，从哪里开始？",
    )
    override val eveningGreetings = listOf(
        "晚上好，今天过得怎么样？",
        "夜色正好，聊会儿天？",
        "晚上好，今天想创造些什么？",
        "傍晚好，记下刚冒出的灵感？",
    )
    override val lateNightGreetings = listOf(
        "夜深了，还在忙吗？",
        "深夜好，想解决什么难题？",
        "夜猫子时间，有什么新想法？",
        "深夜灵感未眠，尽管开口",
    )
    override val greetingTitle = "今天有什么可以帮您的？"
    override val appearancePreviewBody = "调整明暗主题、对比度与正文排版风格，轻点上方标题可随机切换问候语预览。"
    override val incognitoTitle = "无痕模式"
    override val incognitoSubtitle = "当前预览会话不会写入最近记录，退出即清除。"
    override val incognitoBannerTitle = "已开启无痕模式"
    override val incognitoBannerMsg = "临时预览会话，重置后不保留历史记录。"
    override val incognitoEnabledToast = "已开启无痕模式"
    override val incognitoOffToast = "已关闭无痕模式"
    override val incognitoTag = "无痕"
    override val livePreviewTag = "实时预览"
    override val composerPlaceholder = "向 Opuix 提问"
    override val composerPlaceholderIncognito = "无痕提问"
    override val newChat = "新建对话"
    override val startedFreshChat = "已开始新对话"
    override val chipExploreComponents = "浏览组件"
    override val chipMotionLab = "动效实验室"
    override val chipTryLight = "切换浅色"
    override val chipTryDark = "切换深色"
    override val chipShowTokens = "查看令牌"
    override val chipSnowEgg = "圣诞飘雪"
    override val voiceModeToast = "正在打开语音模式"
    override val voiceConnecting = "正在连接语音…"
    override val voiceListening = "正在聆听…"
    override val voiceMuted = "麦克风已静音"
    override val voiceModeTitle = "语音模式"
    override val voiceEndedToast = "语音对话已结束"
    override val dictationTranscribingTitle = "正在转写您的语音…"
    override val dictationTranscribingSubtitle = "请稍候，文字即将填入输入框。"
    override val sampleDictatedPrompt = "帮我对比一下 Opuix 的五种进度条和三类滑块组件设计。"
    override val modelSheetTitle = "模型"
    override val modelFootnote = "所选模型将应用于本预览会话的新消息。"
    override val learnMore = "了解更多"
    override val effortTitle = "思考强度"
    override val effortRecommended = "推荐"
    override val effortMaxWarning = "3.5 倍或更高用量"
    override val effortFootnote = "更高的思考强度可带来更详尽深入的回答，但耗时更长且用量消耗更快。"
    override val moreModelsTitle = "更多模型"
    override val moreModelsFootnote = "以下为经典及扩展版本模型，选中后将应用于当前预览会话。"
    override val thinkingLabel = "思考"
    override val thinkingInProgress = "思考中…"
    override val thinkingSheetTitle = "思考过程"
    override val chatDisclaimer = "Opuix 可能会出错，请核对重要信息。"
    override val chatActionCopy = "复制"
    override val chatActionCopyMessage = "复制消息"
    override val chatActionSelectText = "区域选择"
    override val chatActionEdit = "编辑"
    override val chatActionCopied = "已复制到剪贴板"
    override val editingMessageBanner = "正在编辑消息"
    override val editedRestartHint = "Opuix 将从你编辑的消息重新开始回复。"
    override val defaultMessageTimestamp = "2026年12月26日 15:02"
    override val chatActionShare = "分享"
    override val chatActionSharedToast = "已准备分享内容"
    override val chatActionSpeak = "朗读"
    override val chatActionPauseSpeak = "暂停朗读"
    override val chatActionLike = "赞同"
    override val chatActionDislike = "反馈"
    override val chatActionFeedbackToast = "感谢您的反馈"
    override val chatActionRegenerate = "重新生成"
    override val cdScrollToBottom = "滚动到底部"
    override val searchRecentsHeader = "最近"
    override val stoppedGenerationToast = "已停止生成"
    override val snowEnabledToast = "圣诞下雪彩蛋已开启"
    override val snowDisabledToast = "已关闭飘雪效果"
    override val streamingMeta = "Opuix · 流式输出"
    override val youLabel = "你"
    override val fontSerifLabel = "衬线"
    override val fontSansLabel = "无衬线"
    override val cdOpenMenu = "打开菜单"
    override val cdToggleSidebar = "切换侧栏"
    override val cdGoBack = "返回"
    override val cdSearch = "搜索"
    override val cdSettings = "设置"
    override val cdIncognito = "无痕"
    override val cdSnowToggle = "飘雪"
    override val cdFilterProjects = "筛选项目"
    override val cdFilterRecents = "筛选最近记录"
    override val cdMoreOptions = "更多选项"
    override val cdOpuixMark = "Opuix 徽标"
    override val cdArchive = "归档"
    override val cdDelete = "删除"
    override val cdPin = "置顶"
    override val cdUnpin = "取消置顶"
    override val attachExplore = "浏览组件展览"
    override val attachMotionLab = "动效实验室"
    override val attachNewProject = "新建项目"
    override val attachCamera = "拍照"
    override val attachFiles = "文件"
    override val attachOpenDialog = "打开对话框"
    override val attachBottomSheet = "底部弹窗"
    override val filterAll = "筛选：全部"
    override val filterPinned = "筛选：已置顶"
    override val filterActive = "筛选：进行中"
    override val sortRecent = "排序：最近"
    override val sortName = "排序：名称"
    override val sortRecentShort = "最近"
    override val sortNameShort = "名称"
    override val menuSectionLayout = "布局"
    override val menuSectionSortBy = "排序"
    override val menuSectionCategory = "分类"
    override val moreSwitchLight = "切换浅色模式"
    override val moreSwitchDark = "切换深色模式"
    override val moreHighContrastOn = "高对比度：开"
    override val moreHighContrastOff = "高对比度：关"
    override val moreNavBarPrefix = "底栏样式："
    override val moreMotionLab = "打开动效实验室"
    override val moreSettings = "打开设置"
    override val navActionCopySnippet = "复制示例代码"
    override val navActionGoFirstCard = "回到顶部精选卡片"
    override val navActionExploreGallery = "打开媒体画廊"
    override val navActionMotionLab = "打开动效实验室"
    override val navActionLicenses = "查看开源许可"
    override val navMinimal = "极简"
    override val navFloatingPill = "悬浮胶囊"
    override val navDocked = "停靠栏"
    override val drawerExhibition = "组件展览"
    override val drawerQuickJump = "更多"
    override val drawerRecents = "最近"
    override val drawerSearch = "搜索"
    override val drawerSettingsAbout = "设置与关于"
    override val drawerProjectsHub = "项目与组件中心"
    override val drawerCodeLab = "代码与令牌"
    override val drawerArtifactsIcons = "制品与图标库"
    override val drawerFilterAll = "全部"
    override val drawerFilterPinned = "已置顶"
    override val drawerFilterWorking = "进行中"
    override val drawerFilterNeedsInput = "需要输入"
    override val drawerFilterArchived = "已归档"
    override val drawerEmptyFiltered = "当前筛选暂无记录"
    override val drawerSelectAll = "全选"
    override val drawerMarkUnread = "标为未读"
    override val drawerMarkRead = "标为已读"
    override val drawerArchivedToast = "已归档所选对话"
    override val drawerDeletedToast = "已删除所选对话"
    override val drawerPinnedToast = "已置顶所选对话"
    override val drawerUnpinnedToast = "已取消置顶"
    override val searchPlaceholder = "搜索对话、组件、图标…"
    override val drawerSearchPlaceholder = "搜索对话与最近记录…"
    override val searchRecent = "最近搜索"
    override val searchClear = "清除"
    override val searchNoMatches = "未找到匹配项："
    override val searchHint = "试试搜索 “动效”、“开关”、“无痕” 或 “surfaceSheet”。"
    override val searchTopBadge = "已展示各分类精选结果"
    override val scopeAll = "全部"
    override val scopeChats = "对话"
    override val scopeProjects = "项目"
    override val scopeComponents = "组件"
    override val scopeIcons = "图标"
    override val scopeTokens = "令牌"
    override val projectsTitle = "项目"
    override val workspacesGroup = "工作区"
    override val selectedSuffix = "项已选"
    override val archivedToast = "已归档所选项目"
    override val deletedToast = "已删除所选项目"
    override val filterChipPrefix = "筛选"
    override val sortChipPrefix = "排序"
    override val resetFilter = "重置筛选"
    override val noProjectsMatch = "没有匹配筛选的项目："
    override val pinnedTag = "已置顶"
    override val pinTag = "置顶"
    override val activeTag = "进行中"
    override val pausedTag = "已暂停"
    override val componentGalleryTitle = "Opuix 组件展览"
    override val componentGallerySubtitle = "点击任意分类进入交互式组件演示页，体验完整状态与动效表现。"
    override val exhibitionGroup = "交互式展览"
    override val suitesTag = "8 大专题"
    override val createNewProject = "新建项目"
    override val newProjectFab = "新建项目"
    override val createProjectDesc = "向项目列表添加一个真实工作区（长按项目可进入多选）。"
    override val projectNameLabel = "项目名称"
    override val projectNamePlaceholder = "例如：移动端设计系统"
    override val projectSummaryLabel = "简介"
    override val projectSummaryPlaceholder = "简短描述…"
    override val workspaceControls = "工作区控制"
    override val pinToTop = "置顶显示"
    override val pinToTopSummary = "在按最近排序时保持优先展示"
    override val activeStatus = "进行中状态"
    override val activeStatusSummary = "控制是否出现在「进行中」筛选列表"
    override val relatedExhibition = "相关展览"
    override val copyWorkspaceRef = "复制工作区引用"
    override val filesUnit = "个文件"
    override val workspaceDefaultPrefix = "工作区"
    override val workspaceDefaultSummary = "交互式 Opuix 项目。"
    override val newTag = "新建"
    override val justNowLabel = "刚刚更新"
    override val shortNowLabel = "刚刚"
    override val codeTitle = "代码"
    override val buildWithOpuix = "使用 Opuix 构建"
    override val buildWithOpuixDesc = "温暖通透的 Opuix 设计令牌与细腻弹簧动效，打造克制的跨端界面。"
    override val openSettingsBtn = "打开设置"
    override val deepDiveLabs = "专项实验室"
    override val verifiedSurfaces = "已验证实时表面色"
    override val syntaxLabel = "语法高亮与"
    override val copiedSnippetPrefix = "已复制"
    override val codeWrapLongLines = "自动换行"
    override val codeSheetTitleSuffix = "代码"
    override val codeExamplesTitle = "多语言语法高亮"
    override val codeMarkdownSectionTitle = "Markdown 排版示例"
    override val codeFilterAll = "全部示例"
    override val codeMarkdownDemo = """
### 排版层级与结构规范

Opuix 支持 **加粗强调**、*柔和斜体*、***粗斜组合*** 与 ~~已废弃条目~~，并内联呈现 `OpuixTheme.colors` 令牌与 [设计文档](https://opuix.ui)。

- 核心表面层级
  - 外框底色托起圆角主页面
  - 细线分隔替代厚重阴影
- 交互式代码卡片

1. 浏览多语言语法高亮示例
2. 点击右上角展开全屏行号视图

- [x] 九种语言语法高亮
- [x] 全屏行号代码视图
- [ ] 自定义主题预设导出

> 克制的界面在静默时保持留白，在触碰时给出清晰回响。

---

| 语言 | 类型 | 场景 |
| :--- | :---: | ---: |
| Kotlin | 静态 | 跨端界面 |
| Python | 动态 | 数据脚本 |
| SQL | 结构 | 统计查询 |
    """.trimIndent()
    override val artifactsTitle = "制品"
    override val artifactsHeroTitle = "创作与图集展览"
    override val artifactsHeroSubtitle = "滑动扇形预览卡片，自由切换大卡片与小卡片网格布局，或进入完整滚动图集。"
    override val artifactsExploreBtn = "浏览大/小卡片与滚动图集"
    override val artifactsLayoutLarge = "大卡片"
    override val artifactsLayoutSmallGrid = "小卡片网格"
    override val artifactsFilterAll = "全部"
    override val artifactsFilterVisuals = "视觉图集"
    override val artifactsFilterProductivityData = "生产力与数据"
    override val artifactsCarouselTitle = "滚动图片展示"
    override val artifactsSeeAll = "查看全部"
    override val artifactsMenuLargeCards = "布局：大卡片"
    override val artifactsMenuSmallGrid = "布局：小卡片网格"
    override val artifactsMenuFilterAll = "分类：全部"
    override val artifactsMenuFilterVisuals = "分类：视觉图集"
    override val artifactsMenuFilterProdData = "分类：生产力与数据"
    override val artifactsMenuOpenGallery = "浏览大/小卡片与图集"
    override val exploreMediaTitle = "探索卡片与图集"
    override val exploreCatAll = "全部"
    override val exploreCatVisuals = "视觉图集"
    override val exploreCatLargeCards = "大卡片"
    override val exploreCatSmallCards = "小卡片"
    override val exploreCatProductivity = "生产力"
    override val exploreCatData = "数据"
    override val exploreCarouselSection = "滚动图片轮播"
    override val exploreCarouselDesc = "支持左右预览边距、画幅切换、内部视差与动态胶囊指示器。"
    override val exploreLargeSection = "大卡片展示"
    override val exploreLargeDesc = "通栏视觉卡片，包含分类角标、两行摘要说明与底部元信息栏。"
    override val exploreSmallGridSection = "小卡片展示（双列网格）"
    override val exploreSmallStripSection = "横向滚动小卡片条"
    override val exploreMediaDetailPresetPrefix = "视觉预设："
    override val exploreMediaCopyPreset = "复制预设符号名"
    override val exploreMediaResetFilter = "重置分类筛选"
    override val savedArtifactsGroup = "已保存制品"
    override val fluentBannerTitle = "Fluent UI System Icons 20px (MIT)"
    override val fluentBannerMsg = "统一 20x20 线框/填充矢量图标与定制图标。点击任意图标查看名称与配对样式。"
    override val iconCatalogPrefix = "图标目录"
    override val iconFilterPlaceholder = "筛选图标（如 Chat、Code、Ghost）…"
    override val copySymbolName = "复制符号名"
    override val iconFilledTag = "实心"
    override val iconOutlineTag = "线框"
    override val closeBtn = "关闭"
    override val cancelBtn = "取消"
    override val confirmBtn = "确认"
    override val applyBtn = "应用"
    override val doneBtn = "完成"
    override val settingsTitle = "设置"
    override val settingsProfileTitle = "Opuix"
    override val settingsProfileSubtitle = "v0.1.5 · Compose Multiplatform"
    override val settingsPromoTitle = "探索 Opuix 控件库"
    override val settingsPromoSubtitle = "浏览 8 大交互式控件专题与实时动效实验室。"
    override val settingsPromoCta = "打开控件展览"
    override val settingsNavMotionTitle = "导航与动效"
    override val settingsCapabilitiesTitle = "能力"
    override val settingsOverlaysTitle = "弹窗与反馈"
    override val settingsAppearanceShort = "外观"
    override val settingsLanguageShort = "语言"
    override val sectionAppearance = "外观"
    override val colorModeTitle = "颜色模式"
    override val sectionLanguage = "语言"
    override val languageTitle = "语言 / Language"
    override val langSystem = "跟随系统"
    override val langZhCn = "简体中文"
    override val langEn = "English"
    override val responseFontTitle = "回复字体"
    override val fontSansTitle = "无衬线"
    override val fontSansSummary = "清晰紧凑的现代无衬线界面与阅读排版"
    override val fontSerifTitle = "衬线（默认）"
    override val fontSerifSummary = "温润舒展的书卷衬线长文阅读排版"
    override val navBarStyleTitle = "导航栏样式"
    override val navMinimalSummary = "融合底部页面的极简切换条"
    override val navFloatingPillSummary = "悬浮在手势条上方的胶囊底栏"
    override val navDockedSummary = "带顶部细线分割的停靠栏"
    override val showNavLabelsTitle = "显示导航文字"
    override val showNavLabelsSummary = "在底部导航图标下方显示标签"
    override val highContrastTitle = "高对比度"
    override val highContrastSummary = "加深辅助文字与分割线"
    override val appearanceTypographyTitle = "外观与排版"
    override val appearanceTypographySummary = "明暗主题、高对比度、回复排版风格与实时预览"
    override val sectionCapabilities = "能力"
    override val capVizTitle = "内联可视化"
    override val capVizSummary = "在回复中生成交互式图表与示意图。"
    override val capCodeTitle = "代码执行与文件创建"
    override val capCodeSummary = "执行代码并生成文档、幻灯片与 PDF。"
    override val capNetTitle = "允许网络出口"
    override val capNetSummary = "分析期间允许常用包管理器访问。"
    override val sectionToolAccess = "工具调用"
    override val toolAutoTitle = "自动"
    override val toolAutoSummary = "由 Opuix 自动决定"
    override val toolOnDemandTitle = "按需加载"
    override val toolOnDemandSummary = "需要时加载，消息更长但精度略低"
    override val sectionOverlays = "弹窗与反馈"
    override val confirmDialogTitle = "确认对话框"
    override val bottomSheetTitle = "底部弹窗"
    override val inverseSnackbarTitle = "反色提示条"
    override val savedPrefsToast = "已保存偏好设置"
    override val sectionInfo = "信息"
    override val aboutLicensesTitle = "关于此示例"
    override val resetDemoTitle = "重置演示状态"
    override val demoResetToast = "已重置演示状态"
    override val livePreviewLabel = "实时预览"
    override val darkTag = "深色"
    override val lightTag = "浅色"
    override val themeSection = "主题"
    override val monetSectionTitle = "动态取色"
    override val monetDynamicColorTitle = "莫奈动态取色"
    override val monetKeyColorTitle = "主色调"
    override val monetSystemWallpaper = "系统壁纸"
    override val monetPaletteStyleTitle = "色板风格"
    override val monetColorSpecTitle = "色彩规范"
    override val globalScaleSection = "全局缩放"
    override val globalScaleTitle = "全局缩放"
    override val globalScaleHint = "拖动预览比例，松手后变换"
    override val globalScaleReset = "重置"
    override val aospEffectsSection = "AOSP 页面动效"
    override val aospEffectsEnableTitle = "启用 AOSP 效果"
    override val aospEffectsStyleTitle = "AOSP 动效风格"
    override val aospCornerClipTitle = "圆角裁切"
    override val aospBackdropDimTitle = "背景压暗"
    override val aospStyleInwardShrink = "向内收缩"
    override val aospStyleCrossActivity = "跨页滑移"
    override val aospStyleSharedAxisSlide = "横向推拉"
    override val aospStyleSharedAxisZ = "纵深缩放"
    override val aospStyleBottomUpModal = "底部浮层"
    override val responseFontSection = "回复字体"
    override val navChromeSection = "导航栏外观"
    override val openTypographyLab = "打开排版与表面色实验室"
    override val creditsSection = "致谢与开源许可"
    override val aboutFontsTitle = "内置排版字体"
    override val aboutFontsSummary = "SIL Open Font License 1.1 · 双轴可变排版体系"
    override val aboutIconsTitle = "Fluent UI System Icons 20px (MIT)"
    override val aboutIconsSummary = "MIT 开源协议 · 统一 20x20 线框与实心矢量"
    override val aboutIconsToast = "Fluent-MIT.txt 位于 opuix/THIRD_PARTY_LICENSES/"
    override val aboutTokensTitle = "设计令牌体系"
    override val aboutTokensSummary = "专为通透克制的跨平台界面精心校准"
    override val aboutTokensToast = "Opuix 暖纸表面与动效设计令牌"
    override val settingsInfoVersion = "版本 0.1.5 (6)"
    override val settingsInfoGuidelines = "设计指南"
    override val settingsInfoTerms = "使用条款与协议"
    override val settingsInfoPrivacy = "隐私与本地数据"
    override val settingsInfoLicenses = "开源许可"
    override val settingsInfoAbout = "关于 Opuix"
    override val licensesPageTitle = "开源许可"
    override val policyGuidelinesBody = "Opuix 以四层暖中性表面层级、双轴可变排版体系（衬线、无衬线与等宽代码字体）以及针对 120Hz 屏幕校准的克制弹簧动效构建清晰耐看的界面秩序。"
    override val policyTermsBody = "Opuix 组件库与 Gallery 预览应用遵循 Apache License 2.0 开源协议发布；内置字体遵循 SIL Open Font License 1.1，矢量图标库遵循 MIT 许可协议。"
    override val policyPrivacyBody = "本预览应用完全在本地离线运行，不会向任何服务器发送对话输入、项目更改或偏好设置，亦不包含任何统计埋点或追踪组件。"
    override val undoLabel = "撤销"
    override val catTitles = mapOf(
        ShowcaseCategory.NavigationChrome to "导航与顶栏",
        ShowcaseCategory.ButtonsActions to "按钮与操作",
        ShowcaseCategory.InputsComposer to "输入与输入框",
        ShowcaseCategory.CardsPreferences to "卡片与设置项",
        ShowcaseCategory.ChipsTagsProgress to "标签、徽章与进度",
        ShowcaseCategory.OverlaysFeedback to "弹窗与反馈",
        ShowcaseCategory.TypographySurfaces to "排版与表面色",
        ShowcaseCategory.MotionLab to "动效实验室",
    )
    override val catSubtitles = mapOf(
        ShowcaseCategory.NavigationChrome to "极简/悬浮胶囊/停靠栏、顶栏与组合按钮",
        ShowcaseCategory.ButtonsActions to "5 种按钮变体、尺寸、加载态、FAB 与圆形按钮",
        ShowcaseCategory.InputsComposer to "输入框、悬浮胶囊 Composer 与三类触感滑块",
        ShowcaseCategory.CardsPreferences to "大/小卡片、滚动图集、分段组、开关、下拉与主题选择",
        ShowcaseCategory.ChipsTagsProgress to "多选标签、状态徽章、横幅与 5 种动态进度条",
        ShowcaseCategory.OverlaysFeedback to "对话框、底部弹窗、锚定菜单与叠加提示条",
        ShowcaseCategory.TypographySurfaces to "标题与正文层级字样、550 强调字重与表面色板",
        ShowcaseCategory.MotionLab to "弹性胶囊、抽屉景深、圆形遮罩、语音与弹簧",
    )
    override val dialogRefreshTitle = "刷新设计令牌？"
    override val dialogRefreshDesc = "重新应用经过验证的浅/深色表面层级。"
    override val tokensVerifiedToast = "令牌已验证"
    override val sheetDemoTitle = "Opuix 底部弹窗"
    override val sheetDemoDesc = "24dp 顶部圆角、32×4dp 拖拽把手、阻尼弹簧回弹与底部手势栏安全间距。"
    override val sheetConfirmedToast = "已确认弹窗操作"
    override val motionLabExtrasTitle = "交互动效体验"
    override val triggerCircularReveal = "圆形遮罩主题切换"
    override val triggerVoiceMode = "打开原位语音模式"
    override val triggerSnackbar = "弹出动画提示条"
    override val triggerCheckmarkAnim = "切换动画勾选"
    override val recentsTitle = "最近对话"
    override val searchPrefix = "搜索"
    override val searchRecentsSuffix = "最近对话"
    override val addTextContentTitle = "添加文本内容"
    override val documentTitleLabel = "文档标题"
    override val documentTitlePlaceholder = "输入标题名称"
    override val contentLabel = "内容"
    override val contentPlaceholder = "输入文本内容…"
    override val saveBtn = "保存"
    override val savedContentToast = "文本内容已保存"
    override val projectInstructions = "项目指令"
    override val projectFiles = "文件"
    override val projectMemory = "记忆"
    override val projectInstructionsPlaceholder = "设置此项目的说明与上下文…"
    override val projectInstructionsSavedToast = "已保存项目指令"
    override val projectMemoryHint = "在项目对话间自动保留核心上下文。"
    override val chatMenuRename = "重命名"
    override val chatMenuOutline = "对话大纲"
    override val chatMenuFindInChat = "对话内搜索"
    override val chatMenuAddToProject = "添加到项目"
    override val chatMenuAddTextContent = "添加文本内容"
    override val renameChatTitle = "重命名对话"
    override val renameChatPlaceholder = "输入对话标题"
    override val deleteChatTitle = "删除此对话？"
    override val deleteChatDesc = "此对话将从当前预览会话中删除。"
    override val chatDeletedToast = "已删除对话"
    override val chatRenamedToast = "已更新对话标题"
    override val chatAddedToProjectToast = "已添加到项目"
    override val shareSheetTitle = "分享对话"
    override val shareSheetDesc = "复制当前对话链接或完整正文内容。"
    override val shareCopyTranscript = "复制对话内容"
    override val outlineEmpty = "当前暂无对话内容。"
    override val findInChatPlaceholder = "在对话中查找…"
    override val findInChatNoMatches = "无匹配"
    override val findInChatPrevMatch = "上一个匹配"
    override val findInChatNextMatch = "下一个匹配"
    override fun findInChatCounter(currentOneBased: Int, total: Int): String = "$currentOneBased / $total"
    override val voiceSpeakingCaption = "正在为你整理界面排版与动效要点…"
    override val voiceInterimUserCaption = "帮我对比一下浅色和深色表面层级"
    override val feedbackThanksToast = "感谢你的反馈"
    override val connectionErrorTitle = "连接异常"
    override val connectionErrorSubtitle = "无法连接 Opuix"
    override val retryBtn = "重试"
    override val showcase = ChineseShowcaseStrings
}

val LocalGalleryStrings = staticCompositionLocalOf { ChineseGalleryStrings }

fun resolveGalleryStrings(language: GalleryLanguage): GalleryStrings =
    when (language) {
        GalleryLanguage.ZhCn -> ChineseGalleryStrings
        GalleryLanguage.En -> EnglishGalleryStrings
        GalleryLanguage.System -> if (isSystemLocaleChinese()) ChineseGalleryStrings else EnglishGalleryStrings
    }

fun GalleryStrings.timeBucketGreetings(hour: Int = currentLocalHour()): List<String> =
    when (hour) {
        in 5..10 -> morningGreetings
        in 11..13 -> noonGreetings
        in 14..17 -> afternoonGreetings
        in 18..22 -> eveningGreetings
        else -> lateNightGreetings
    }

fun GalleryStrings.contextualGreetings(hour: Int = currentLocalHour()): List<String> {
    val periodPool = timeBucketGreetings(hour)
    if (periodPool.isEmpty()) return randomGreetings
    val combined = ArrayList<String>(randomGreetings.size + periodPool.size * 2)
    // Interleave current-period greetings twice across the general pool (~25% hit rate)
    val weightedPeriod = periodPool + periodPool
    var pIdx = 0
    randomGreetings.forEachIndexed { idx, line ->
        if (idx % 4 == 0 && pIdx < weightedPeriod.size) {
            combined.add(weightedPeriod[pIdx++])
        }
        combined.add(line)
    }
    while (pIdx < weightedPeriod.size) {
        combined.add(weightedPeriod[pIdx++])
    }
    return combined
}

fun pickNextRandomGreeting(
    strings: GalleryStrings,
    currentIndex: Int,
    rng: Random = Random.Default,
): Int {
    val pool = strings.contextualGreetings()
    val size = pool.size
    if (size <= 1) return 0
    if (currentIndex !in 0 until size) return rng.nextInt(size)
    val offset = 1 + rng.nextInt(size - 1)
    return (currentIndex + offset) % size
}

fun generateLocalizedThinking(
    prompt: String,
    effort: OpuixEffort,
    modelName: String,
    strings: GalleryStrings,
): Pair<String, String> {
    val clean = prompt.trim().lowercase()
    val effortText = if (strings.isZh) effort.labelZh else effort.labelEn
    return if (strings.isZh) {
        when {
            "组件" in clean || "component" in clean || "showcase" in clean ->
                "已梳理组件专题与交互入口" to
                    "正在结合 $modelName（强度：$effortText）整理组件预览结构：\n1. 定位「项目」标签页下的 8 大组件专题演示页。\n2. 归纳滑块、五种进度条、弹性底栏与排版规范的核心演示路径。\n3. 以清晰的要点段落呈现，便于直接跳转体验。"
            "动效" in clean || "motion" in clean || "spring" in clean || "动画" in clean ->
                "已核对动效曲线与物理参数" to
                    "正在结合 $modelName（强度：$effortText）核对动效实验室特性：\n1. 区分圆形遮罩主题切换、底栏长按拖拽与抽屉景深缩放。\n2. 校验无回弹弹簧阻尼与 60fps/120Hz 流式文字渐变节奏。\n3. 组织为结构化摘要供快速查阅。"
            "令牌" in clean || "token" in clean || "颜色" in clean || "浅色" in clean || "深色" in clean ->
                "已比对表面层级与明暗对比" to
                    "正在结合 $modelName（强度：$effortText）比对设计令牌：\n1. 分离外框底色 bg 与 28dp 抬升圆角页面 surfaceSheet。\n2. 核对深色模式下输入框 #212120 轻抬升与 0.75dp 顶边细线。\n3. 整理字体权重与明暗模式切换要点。"
            "雪" in clean || "snow" in clean || "圣诞" in clean ->
                "已检查重力飘雪与交互层次" to
                    "正在结合 $modelName（强度：$effortText）梳理冬日彩蛋细节：\n1. 确认飘雪仅在首页空白对话页前景层飘落，不干扰正文阅读。\n2. 结合设备倾斜向量微调飘落风向，并在输入框顶边生成可挥拂积雪。\n3. 整理开启方式与手势体验。"
            "代码" in clean || "code" in clean || "markdown" in clean || "高亮" in clean ->
                "已整理语法高亮与排版示例" to
                    "正在结合 $modelName（强度：$effortText）生成代码与 Markdown 预览：\n1. 选取精简的 Kotlin 代码块展示多语言高亮与行号视图。\n2. 附带内联代码与无边框对齐表格。\n3. 保持衬线正文节奏简洁易读。"
            else ->
                "已理解提问意图并规划回复结构" to
                    "正在使用 $modelName（强度：$effortText）分析「${prompt.trim()}」：\n1. 提炼核心问题与上下文背景。\n2. 从排版层次、交互细节与可操作建议三个角度展开要点。\n3. 保持简洁自然的阅读节奏并收尾总结。"
        }
    } else {
        when {
            "component" in clean || "showcase" in clean || "gallery" in clean ->
                "Mapped component suites and navigation paths" to
                    "Planning response with $modelName ($effortText effort):\n1. Locate the 8 interactive suites under the Projects exhibition hub.\n2. Highlight sliders, 5-mode progress bars, elastic navigation bar, and typography specimen.\n3. Organize into concise points for quick exploration."
            "motion" in clean || "spring" in clean || "anim" in clean ->
                "Reviewed spring physics and transition specs" to
                    "Planning response with $modelName ($effortText effort):\n1. Summarize circular theme reveal, depth drawer scale, and bottom-bar scrub preview.\n2. Check critically damped spring curves and streaming editorial alpha ramp.\n3. Structure clearly with opening, bullets, and wrap-up."
            "token" in clean || "color" in clean || "dark" in clean || "light" in clean ->
                "Verified surface tiers and contrast ratios" to
                    "Planning response with $modelName ($effortText effort):\n1. Compare outer chrome bg against the 28dp raised sheet surfaceSheet.\n2. Check the #212120 dark composer lift and 0.75dp top seam hairline.\n3. Summarize typography weights and high-contrast options."
            "snow" in clean || "christmas" in clean || "holiday" in clean ->
                "Checked snowfall layering and tilt physics" to
                    "Planning response with $modelName ($effortText effort):\n1. Confirm snow renders on the empty Home foreground layer without obstructing chat prose.\n2. Tie flake drift to device tilt and interactive swipe-to-brush snowdrift on the composer.\n3. Outline toggle and gesture details."
            "code" in clean || "markdown" in clean || "syntax" in clean || "table" in clean ->
                "Prepared syntax and Markdown preview" to
                    "Planning response with $modelName ($effortText effort):\n1. Pair inline code spans with a concise Kotlin fenced code block.\n2. Include a borderless aligned editorial table.\n3. Keep pacing calm and scannable."
            else ->
                "Structured key points for the response" to
                    "Analyzing “${prompt.trim()}” with $modelName ($effortText effort):\n1. Frame the topic clearly in an opening editorial paragraph.\n2. Break down three practical highlights with bold lead-ins.\n3. Close with a concise next step in the gallery preview."
        }
    }
}

fun generateLocalizedAssistantReply(
    prompt: String,
    incognito: Boolean,
    effort: OpuixEffort,
    modelName: String,
    strings: GalleryStrings,
): String {
    val clean = prompt.trim().lowercase()
    return if (strings.isZh) {
        val modeNote = if (incognito) "当前处于无痕预览会话，以下内容不会写入最近记录。" else "已由 $modelName 为您整理好核心要点。"
        when {
            "组件" in clean || "component" in clean || "showcase" in clean ->
                "Opuix 的组件展览收录了 8 大交互专题，从基础按钮到完整页面壳层都可以直接上手体验。\n\n" +
                    "• **导航与壳层：** 包含 28dp 抬升页面、折叠顶栏与三种风格的底部导航栏，支持长按横滑预览切换。\n" +
                    "• **表单与卡片：** 涵盖聚焦动效输入框、悬浮输入胶囊、大/小图文卡片以及可滑动图片轮播。\n" +
                    "• **弹窗与反馈：** 涵盖对话框、底部弹窗、锚定菜单与支持向上叠加的多条提示条。\n\n" +
                    "前往「项目」标签页中的组件展览入口即可逐项浏览；$modeNote"
            "动效" in clean || "motion" in clean || "spring" in clean || "动画" in clean ->
                "这套动效体系以自然克制的物理弹簧为核心，尽量避免突兀跳变，让每一次交互都有清晰的视觉回应。\n\n" +
                    "• **圆形遮罩切换：** 切换浅色与深色模式时，色彩从点击锚点平滑扩散，同时同步更新状态栏明暗。\n" +
                    "• **底栏长按拖拽：** 按住底部导航左右滑动，中心以柔和图标随手指平滑过渡，松手后自然淡入目标页。\n" +
                    "• **流式正文排版：** 回答以衬线体逐字流式展开，前沿附带柔和渐隐过渡，阅读节奏沉稳舒适。\n\n" +
                    "打开「动效实验室」即可亲自试玩这些参数曲线；$modeNote"
            "令牌" in clean || "token" in clean || "颜色" in clean || "浅色" in clean || "深色" in clean ->
                "Opuix 采用清晰的表面层级划分，通过细腻的灰阶对比与 0.75dp 细线建立空间秩序，而非依赖厚重阴影。\n\n" +
                    "• **外框与主页面：** 外框画布 bg 与 28dp 圆角抬升页面 surfaceSheet 自然分离，视觉重心聚焦内容本身。\n" +
                    "• **暗色细腻抬升：** 深色模式下输入胶囊采用 #212120 轻微抬升，确保夜间输入清晰而不刺眼。\n" +
                    "• **字重与可读性：** 界面强调统一使用 550 字重，正文支持衬线与无衬线风格自由切换。\n\n" +
                    "您可以在「外观」设置或「排版与表面色」专题中查看全部色值；$modeNote"
            "雪" in clean || "snow" in clean || "圣诞" in clean ->
                "冬日飘雪彩蛋已经准备就绪，轻盈的雪花会随设备倾斜方向轻轻飘落，为静谧的空白首页增添一点氛围。\n\n" +
                    "• **自然前景层次：** 雪花轻拂过首页徽标与问候语，并在进入正式对话后自动隐藏，避免打扰正文阅读。\n" +
                    "• **可挥拂积雪：** 开启后输入胶囊顶部会渐渐积起柔和雪冠，用手指横向轻滑即可将其拂散。\n" +
                    "• **随时一键开关：** 点击首页右上角雪花按钮即可随时暂停或恢复飘雪。\n\n" +
                    "祝您今天心情愉快，随时开启一段新对话；$modeNote"
            "代码" in clean || "code" in clean || "markdown" in clean || "高亮" in clean ->
                "### 代码与排版预览\n\n" +
                    "Opuix 内置 `CodeBlock` 与 `OpuixMarkdown`，支持多语言语法高亮、一键复制与全屏行号视图：\n\n" +
                    "```kotlin\n" +
                    "@Composable\n" +
                    "fun PreviewCard() = CodeBlock(\n" +
                    "    code = \"val accent = OpuixTheme.colors.accent\",\n" +
                    "    language = \"kotlin\",\n" +
                    ")\n" +
                    "```\n\n" +
                    "| 能力 | 状态 | 说明 |\n" +
                    "| :--- | :---: | ---: |\n" +
                    "| 语法高亮 | 已内置 | 9 种语言 |\n" +
                    "| 表格与引用 | 已内置 | 衬线排版 |\n\n" +
                    modeNote
            else ->
                "### 思路概览\n\n" +
                    "关于「${prompt.trim()}」，这里从结构、体验与 `OpuixTheme` 规范整理了一份简明参考。\n\n" +
                    "- **核心切入点：** 明确首要目标与使用场景，把关键信息放在第一时间即可看清的位置。\n" +
                    "- **细节打磨方向：** 关注排版留白、层级对比与微交互反馈，让整体节奏既有秩序又轻盈。\n\n" +
                    "> 如需查看代码高亮或完整排版示例，可前往「代码」标签页体验 `CodeBlock` 与 `OpuixMarkdown`。\n\n" +
                    modeNote
        }
    } else {
        val modeNote = if (incognito) "You are in an Incognito preview, so this thread is not saved to Recents." else "Drafted with $modelName for this interactive preview."
        when {
            "component" in clean || "showcase" in clean || "gallery" in clean ->
                "The Opuix Component Gallery gathers eight interactive suites so you can inspect surfaces, controls, and motion directly on device.\n\n" +
                    "• **Navigation & Chrome:** Explore the 28dp raised sheet, collapsing header, and three navigation bar styles with scrub preview.\n" +
                    "• **Inputs & Media Cards:** Try the capsule composer, focus-animated text fields, media cards, and smooth image carousels.\n" +
                    "• **Overlays & Feedback:** Explore dialogs, bottom sheets, anchored menus, and upward-stacking snackbars.\n\n" +
                    "Open the Projects tab to jump straight into any exhibition suite. $modeNote"
            "motion" in clean || "spring" in clean || "anim" in clean ->
                "Opuix motion pairs critically damped springs with clean opacity transitions so every gesture feels responsive without visual clutter.\n\n" +
                    "• **Circular Theme Reveal:** Light and dark palettes expand cleanly from the trigger origin while syncing system bars.\n" +
                    "• **Bottom-Bar Scrubbing:** Press and glide across tabs to preview solid centered icons before fading smoothly into the destination.\n" +
                    "• **Editorial Streaming:** Responses arrive with a soft leading-edge fade ramp and serif typography instead of a harsh block cursor.\n\n" +
                    "Visit Motion Lab under Projects to test each spring curve interactively. $modeNote"
            "token" in clean || "color" in clean || "dark" in clean || "light" in clean ->
                "Opuix builds hierarchy through warm paper-inspired surface tiers and crisp 0.75dp hairlines rather than heavy elevation shadows.\n\n" +
                    "• **Layered Canvas:** The outer chrome background frames the 28dp raised sheet so reading surfaces stay calm and focused.\n" +
                    "• **Dark Composer Lift:** In dark mode, the floating composer uses a subtle #212120 lift for effortless contrast.\n" +
                    "• **Calibrated Typography:** UI emphasis settles at weight 550, paired with editorial serif and crisp sans-serif styles.\n\n" +
                    "Inspect every token swatch in Appearance settings or the Typography & Surfaces suite. $modeNote"
            "snow" in clean || "christmas" in clean || "holiday" in clean ->
                "Holiday snowfall adds a subtle winter layer to the quiet Home canvas, drifting naturally with your device tilt.\n\n" +
                    "• **Foreground Clarity:** Fine flakes float above the Home emblem and greeting, then step aside automatically once a chat begins.\n" +
                    "• **Swipe-to-Brush Drift:** Snow gently gathers along the composer rim and brushes away with a quick horizontal swipe.\n" +
                    "• **Instant Toggle:** Tap the top-right snowflake icon anytime to pause or resume.\n\n" +
                    "Enjoy the quiet atmosphere whenever you start a fresh thread. $modeNote"
            "code" in clean || "markdown" in clean || "syntax" in clean || "table" in clean ->
                "### Code & Editorial Markdown\n\n" +
                    "Opuix ships with `CodeBlock` and `OpuixMarkdown`, bringing syntax highlighting, instant copy, and a full-screen viewer:\n\n" +
                    "```kotlin\n" +
                    "@Composable\n" +
                    "fun PreviewCard() = CodeBlock(\n" +
                    "    code = \"val accent = OpuixTheme.colors.accent\",\n" +
                    "    language = \"kotlin\",\n" +
                    ")\n" +
                    "```\n\n" +
                    "| Feature | Status | Scope |\n" +
                    "| :--- | :---: | ---: |\n" +
                    "| Syntax highlighting | Built-in | 9 languages |\n" +
                    "| Tables & quotes | Built-in | Editorial serif |\n\n" +
                    modeNote
            else ->
                "### Quick Overview\n\n" +
                    "Here is a concise take on “${prompt.trim()}” organized around clarity, craft, and `OpuixTheme` structure.\n\n" +
                    "- **Core Framing:** Lead with the primary intent so supporting details remain effortless to scan.\n" +
                    "- **Refinement Focus:** Balance generous whitespace, typographic hierarchy, and subtle interactive feedback across light and dark themes.\n\n" +
                    "> Visit the Code tab anytime to inspect `CodeBlock` syntax highlighting and `OpuixMarkdown` formatting.\n\n" +
                    modeNote
        }
    }
}
