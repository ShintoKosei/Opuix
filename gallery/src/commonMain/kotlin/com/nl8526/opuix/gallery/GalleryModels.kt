package com.nl8526.opuix.gallery

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import com.nl8526.opuix.components.SegmentedItemPosition
import com.nl8526.opuix.components.StatusTone
import com.nl8526.opuix.components.OpuixCardArtworkPreset
import com.nl8526.opuix.components.OpuixMediaSlide
import com.nl8526.opuix.icons.OpuixIcons
import com.nl8526.opuix.theme.OpuixShapes

sealed interface GalleryRoute {
    val depth: Int get() = 0

    data object Home : GalleryRoute {
        override val depth: Int = 0
    }

    data object Settings : GalleryRoute {
        override val depth: Int = 1
    }

    data object SettingsAppearance : GalleryRoute {
        override val depth: Int = 2
    }

    data object SettingsCapabilities : GalleryRoute {
        override val depth: Int = 2
    }

    data object SettingsNavigation : GalleryRoute {
        override val depth: Int = 2
    }

    data object SettingsOverlays : GalleryRoute {
        override val depth: Int = 2
    }

    data object SettingsAbout : GalleryRoute {
        override val depth: Int = 2
    }

    data object SettingsLicenses : GalleryRoute {
        override val depth: Int = 2
    }

    data class ComponentShowcase(val category: ShowcaseCategory) : GalleryRoute {
        override val depth: Int = 1
    }

    data class ComponentPreview(val component: ShowcaseComponentId) : GalleryRoute {
        override val depth: Int = 2
    }

    data class ProjectDetail(val projectId: String) : GalleryRoute {
        override val depth: Int = 1
    }

    data class ArtifactDetail(val artifactId: String) : GalleryRoute {
        override val depth: Int = 1
    }

    data object ExploreMediaGallery : GalleryRoute {
        override val depth: Int = 1
    }

    data object IconCatalog : GalleryRoute {
        override val depth: Int = 1
    }

    data class AddTextContent(val projectId: String? = null) : GalleryRoute {
        override val depth: Int = 1
    }
}

enum class ShowcaseComponentId(
    val category: ShowcaseCategory,
    val titleEn: String,
    val titleZh: String,
    val summaryEn: String,
    val summaryZh: String,
    val icon: ImageVector,
) {
    // 1. Navigation & Chrome
    ChromeTopBar(
        ShowcaseCategory.NavigationChrome,
        "ChromeTopBar",
        "顶部栏 ChromeTopBar",
        "Collapsing large title, circular actions & morphing search bar",
        "折叠大标题、圆形按钮与平滑变形搜索顶栏",
        OpuixIcons.MenuAsymmetric,
    ),
    NavigationBar(
        ShowcaseCategory.NavigationChrome,
        "NavigationBar",
        "底部导航栏 NavigationBar",
        "Minimal, FloatingPill & Docked elastic capsule bottom bar",
        "极简、悬浮胶囊与停靠三态弹性底栏",
        OpuixIcons.Layers,
    ),
    NavigationRail(
        ShowcaseCategory.NavigationChrome,
        "OpuixNavigationRail",
        "侧边导航栏 NavigationRail",
        "Adaptive tablet & desktop vertical navigation rail",
        "适配中屏与宽屏的纵向侧边导航栏",
        OpuixIcons.SidebarSimple,
    ),
    DepthDrawer(
        ShowcaseCategory.NavigationChrome,
        "DepthNavigationDrawer",
        "景深抽屉 DepthDrawer",
        "Depth-scaling side drawer with predictive back retreat",
        "主画布缩放联动与预测性返回侧边抽屉",
        OpuixIcons.SidebarSimple,
    ),
    SearchBars(
        ShowcaseCategory.NavigationChrome,
        "SearchTopBar & Capsule",
        "搜索顶栏与胶囊搜索框",
        "SearchTopBar and OpuixSearchCapsuleField interactive inputs",
        "SearchTopBar 与页内胶囊搜索框独立预览",
        OpuixIcons.Search,
    ),

    // 2. Buttons & Actions
    Button(
        ShowcaseCategory.ButtonsActions,
        "Button",
        "按钮 Button",
        "Primary, Accent, Secondary, Ghost & Destructive variants",
        "主/强调/次/幽灵/危险五态变体与三档尺寸",
        OpuixIcons.Play,
    ),
    CircularAndIconButton(
        ShowcaseCategory.ButtonsActions,
        "Circular & IconButton",
        "圆形与图标按钮",
        "CircularIconButton with long-press tooltip pill & IconButton",
        "带长按黑色气泡提示的圆形顶栏按钮与图标按钮",
        OpuixIcons.InfoCircle,
    ),
    ConnectedButtonGroup(
        ShowcaseCategory.ButtonsActions,
        "ConnectedIconButtonGroup",
        "分段圆角按钮组",
        "Asymmetric outer/inner radii morphing to uniform rounded rect",
        "激活态平滑切换为四边等圆角矩形的分段按钮组",
        OpuixIcons.MoreVertical,
    ),
    ExtendedFab(
        ShowcaseCategory.ButtonsActions,
        "ExtendedFab",
        "悬浮操作按钮 ExtendedFab",
        "High-contrast capsule floating action button",
        "高对比度反色胶囊悬浮扩展操作按钮",
        OpuixIcons.Add,
    ),

    // 3. Inputs, Wide Editors & Sliders
    TextField(
        ShowcaseCategory.InputsComposer,
        "TextField",
        "标准输入框 TextField",
        "Single-line & multi-line input with focus border and validation",
        "单行、多行聚焦态与错误校验样式输入框",
        OpuixIcons.ComposeEdit,
    ),
    ExpandingWideTextArea(
        ShowcaseCategory.InputsComposer,
        "OpuixExpandingTextArea",
        "宽编辑框",
        "Full-width multi-line editor with IME adaptive bottom inset",
        "宽幅多行编辑框，支持随输入法自适应抬升底部边距",
        OpuixIcons.File,
    ),
    ComposerBar(
        ShowcaseCategory.InputsComposer,
        "ComposerBar",
        "对话消息框 ComposerBar",
        "1-row/2-row morph, even incognito dashes & winter snow cap",
        "1/2行展开动效、无痕均分虚线与冬日积雪消息框",
        OpuixIcons.Chat,
    ),
    VoiceDock(
        ShowcaseCategory.InputsComposer,
        "VoiceDockControls",
        "实时语音控制栏 VoiceDock",
        "In-chat voice dock with mute, speaker & model controls",
        "对话内实时语音控制栏、静音与模型选择胶囊",
        OpuixIcons.VoiceWaveform,
    ),
    Slider(
        ShowcaseCategory.InputsComposer,
        "OpuixSlider",
        "横向滑块 OpuixSlider",
        "Slim token track, accent-ringed thumb & tactile spring feel",
        "细轨道、主题色环滑块与双弹簧阻尼手感",
        OpuixIcons.Sliders,
    ),
    RangeSlider(
        ShowcaseCategory.InputsComposer,
        "OpuixRangeSlider",
        "范围滑块 OpuixRangeSlider",
        "Dual-thumb range slider with seamless crossover & spring feel",
        "支持双滑块交叉互换与步进吸附的范围滑块",
        OpuixIcons.Sliders,
    ),
    VerticalSlider(
        ShowcaseCategory.InputsComposer,
        "OpuixVerticalSlider",
        "纵向滑块 OpuixVerticalSlider",
        "Bottom-to-top slim vertical slider in 5 display modes",
        "自底向上填充的纵向细轨滑块与关键点模式",
        OpuixIcons.Sliders,
    ),

    // 4. Cards, Preferences & Media
    SurfaceCards(
        ShowcaseCategory.CardsPreferences,
        "Card & SegmentedCardGroup",
        "卡片与分段卡片组",
        "Borderless surface cards, hairline cards & segmented groups",
        "纯表面卡片、细边框卡片与 20dp/4dp 分段卡片组",
        OpuixIcons.Folder,
    ),
    SelectionControls(
        ShowcaseCategory.CardsPreferences,
        "Switch, Checkbox & Radio",
        "开关、复选与勾选动效",
        "Draggable SuperSwitch, Checkbox, RadioButton & AnimatedCheckmark",
        "支持滑动松手吸附的开关、复选框、单选框与勾选动画",
        OpuixIcons.Check,
    ),
    PreferenceRows(
        ShowcaseCategory.CardsPreferences,
        "Preference Rows & ColorMode",
        "设置行与颜色模式选择器",
        "SuperArrow, SuperSelectionRow & ColorModeSelector",
        "设置跳转行、单选勾选行与明暗颜色模式选择器",
        OpuixIcons.Faders,
    ),
    DropdownMenus(
        ShowcaseCategory.CardsPreferences,
        "DropdownMenu & SuperDropdown",
        "下拉菜单与滚动选项",
        "Anchored dropdown popover & scrollable SuperDropdown with edge fade",
        "波纹锚定下拉菜单与带上下渐变遮罩的长列表选项",
        OpuixIcons.CaretDown,
    ),
    MediaCardsAndCarousels(
        ShowcaseCategory.CardsPreferences,
        "Media Cards & Carousels",
        "大/小卡片与滚动图集轮播",
        "Large/Small media cards, image carousel & auto fan carousel",
        "大卡片、小卡片、横向图集与自动轮播扇形卡片栏",
        OpuixIcons.Image,
    ),

    // 5. Chips, Tags & Progress
    ChipsAndTags(
        ShowcaseCategory.ChipsTagsProgress,
        "Chip, Tag & StatusDot",
        "筛选胶囊、标签与状态点",
        "Filter chips, semantic status tags & status dots",
        "可切换筛选胶囊、五类语义标签与状态圆点",
        OpuixIcons.Shapes,
    ),
    SegmentedControls(
        ShowcaseCategory.ChipsTagsProgress,
        "SegmentedControl & TabRow",
        "分段切换器与标签栏",
        "Sliding pill SegmentedControl and SegmentedTabRow",
        "弹性滑块分段切换器与轻量标签栏",
        OpuixIcons.Layers,
    ),
    LinearAndQuotaProgress(
        ShowcaseCategory.ChipsTagsProgress,
        "Linear & Quota Progress",
        "横向与额度变色进度条",
        "Standard linear, indeterminate, quota color-shifting & MeterBar",
        "普通横向、不确定态、百分比额度变色进度条与计量条",
        OpuixIcons.UsageGauge,
    ),
    VerticalAndAutoProgress(
        ShowcaseCategory.ChipsTagsProgress,
        "Vertical & Auto Progress",
        "纵向与自动增减进度条",
        "Static and auto-oscillating vertical & horizontal bars",
        "静态与自动往复增减的横向、纵向进度条",
        OpuixIcons.UsageGauge,
    ),
    CircularSpinners(
        ShowcaseCategory.ChipsTagsProgress,
        "Circular Progress & Spinner",
        "圆形加载与环形进度",
        "C1-continuous indeterminate spinner, determinate ring & ChecklistRing",
        "连续追尾圆形加载动画、确定态环形进度与完成环",
        OpuixIcons.RefreshCw,
    ),

    // 6. Dialogs, Snackbars & Half-Screen Action Sheets
    ModalDialog(
        ShowcaseCategory.OverlaysFeedback,
        "SuperDialog (Modal)",
        "弹出 Dialog 模态弹窗",
        "Standard & destructive modal confirmation dialog preview",
        "标准与危险操作居中模态弹窗独立交互预览",
        OpuixIcons.Chat,
    ),
    InputDialog(
        ShowcaseCategory.OverlaysFeedback,
        "SuperInputDialog (Editor)",
        "带编辑框 Dialog 弹窗",
        "Single-line rename & multi-line wide text input dialog",
        "单行重命名与多行宽编辑框输入弹窗独立预览",
        OpuixIcons.ComposeEdit,
    ),
    Snackbars(
        ShowcaseCategory.OverlaysFeedback,
        "Snackbar (Top, Bottom & Stack)",
        "顶部/底部与堆叠 Snackbar",
        "Top-down banner, bottom-up toast & multi-item stack preview",
        "顶部下滑横幅、底部上滑提示条与多条向上堆叠预览",
        OpuixIcons.Bell,
    ),
    HalfScreenActionSheet(
        ShowcaseCategory.OverlaysFeedback,
        "SuperBottomSheet",
        "弹出半屏操作栏",
        "Action-list sheet, 42dp hero sheet & 84% non-fullscreen sheet",
        "标准半屏操作栏、大圆角面板与非顶格长滚动选项卡预览",
        OpuixIcons.Scroll,
    ),
    InlineBanners(
        ShowcaseCategory.OverlaysFeedback,
        "Banner (4 Tones)",
        "内联状态横幅 Banner",
        "Info, Success, Warning & Danger inline feedback banners",
        "信息、成功、警告与危险四类内联提示横幅",
        OpuixIcons.Warning,
    ),

    // 7. Typography & Code
    TypographyScale(
        ShowcaseCategory.TypographySurfaces,
        "Typography & Surfaces",
        "排版层级与表面色",
        "Editorial serif, body weights, monospace & surface tokens",
        "展示衬线、正文字重、等宽代码与表面色规范预览",
        OpuixIcons.TextAa,
    ),
    CodeAndMarkdown(
        ShowcaseCategory.TypographySurfaces,
        "CodeBlock & Markdown",
        "代码高亮与 Markdown",
        "Multi-language syntax highlighting, inline code & Markdown",
        "多语言代码高亮块、内联代码与 Markdown 排版渲染",
        OpuixIcons.Code,
    ),

    // 8. Brand & Motion
    BrandAndSnowfall(
        ShowcaseCategory.MotionLab,
        "BrandMark & Snowfall",
        "徽标与冬日飘雪",
        "Opuix Mark with Santa hat & interactive snowfall",
        "品牌徽标、圣诞帽与物理飘雪覆盖层独立预览",
        OpuixIcons.Snowflake,
    ),
    CircularThemeReveal(
        ShowcaseCategory.MotionLab,
        "Circular Theme Reveal",
        "圆形遮罩主题切换",
        "Origin-anchored circular reveal transition between light & dark",
        "从点击坐标发起的线性圆形遮罩全局亮暗切换预览",
        OpuixIcons.Palette,
    ),
    ;

    fun displayTitle(isZh: Boolean): String = if (isZh) titleZh else titleEn
    fun displaySummary(isZh: Boolean): String = if (isZh) summaryZh else summaryEn
}

enum class ShowcaseCategory(
    val title: String,
    val subtitle: String,
    val badge: String,
    val icon: ImageVector,
    val components: List<String>,
) {
    NavigationChrome(
        title = "Navigation & Chrome",
        subtitle = "Minimal, FloatingPill & Docked bars, top chrome, connected groups",
        badge = "4",
        icon = OpuixIcons.Layers,
        components = listOf("NavigationBar", "ChromeTopBar", "ConnectedIconButtonGroup", "RaisedSheetScaffold"),
    ),
    ButtonsActions(
        title = "Buttons & Actions",
        subtitle = "5 button variants, sizes, loading states, FAB & circular buttons",
        badge = "4",
        icon = OpuixIcons.Play,
        components = listOf("Button", "ExtendedFab", "CircularIconButton", "IconButton"),
    ),
    InputsComposer(
        title = "Inputs & Composer",
        subtitle = "Animated TextField, capsule ComposerBar & tactile Sliders",
        badge = "5",
        icon = OpuixIcons.ComposeEdit,
        components = listOf("TextField", "ComposerBar", "OpuixSlider", "OpuixRangeSlider", "OpuixVerticalSlider"),
    ),
    CardsPreferences(
        title = "Cards & Preferences",
        subtitle = "Large/small media cards, carousels, segmented groups & preferences",
        badge = "11",
        icon = OpuixIcons.Faders,
        components = listOf(
            "Card",
            "OpuixLargeMediaCard",
            "OpuixSmallMediaCard",
            "OpuixImageCarousel",
            "OpuixFanCardCarousel",
            "SegmentedCardGroup",
            "SuperSwitch",
            "SuperDropdown",
            "SuperSelectionRow",
            "SuperArrow",
            "ColorModeSelector",
        ),
    ),
    ChipsTagsProgress(
        title = "Chips, Tags & Progress",
        subtitle = "Chips, tags, banners, 5-mode progress bars & indicators",
        badge = "11",
        icon = OpuixIcons.Shapes,
        components = listOf(
            "Chip",
            "Tag",
            "Banner",
            "OpuixLinearProgress",
            "OpuixVerticalProgress",
            "OpuixCircularProgress",
            "OpuixQuotaProgressBar",
            "MeterBar",
            "LoadingSpinner",
            "ChecklistRing",
            "StatusDot",
        ),
    ),
    OverlaysFeedback(
        title = "Overlays & Feedback",
        subtitle = "Dialogs, bottom sheets, anchored popovers & stacking snackbar",
        badge = "4",
        icon = OpuixIcons.Scroll,
        components = listOf("SuperDialog", "SuperBottomSheet", "DropdownMenu", "SnackbarHost"),
    ),
    TypographySurfaces(
        title = "Typography & Surfaces",
        subtitle = "Title & body scale specimen, 550 emphasis & surface tiers",
        badge = "3",
        icon = OpuixIcons.TextAa,
        components = listOf("TypeScale", "FontWeights", "SurfaceSwatches"),
    ),
    MotionLab(
        title = "Motion Lab",
        subtitle = "Interactive tab pill, drawer depth, popover, push/pop & switch springs",
        badge = "6",
        icon = OpuixIcons.Sparkles,
        components = listOf("TabPillSpring", "DrawerDepthScale", "PopoverOriginScale", "ScreenPushPop", "ExpressivePop", "SwitchSpring"),
    ),
}

enum class OpuixEffort(val labelEn: String, val labelZh: String) {
    Low("Low", "低"),
    Medium("Medium", "中"),
    High("High", "高"),
    Extra("Extra", "超高"),
    Max("Max", "极高"),
}

@Immutable
data class OpuixModelOption(
    val id: String,
    val name: String,
    val shortName: String,
    val descEn: String,
    val descZh: String,
    val badge: String? = null,
)

const val DefaultModelId = "opns-5.6"

private const val FabieUsageDescEn =
    "Fabie is available on Pro with usage credits, billed separately from your plan. Max, Ultra, and Premium team plans include it within 50% of your weekly limits."
private const val FabieUsageDescZh =
    "Fabie 支持 Pro 额度按量使用；Max、Ultra 与团队高级方案均含每周额度。"

val DefaultOpuixModels = listOf(
    OpuixModelOption(
        id = "fabie-5.2",
        name = "Fabie 5.2",
        shortName = "Fabie 5.2",
        descEn = "For your toughest challenges",
        descZh = "攻克最具挑战的复杂任务",
        badge = "Pro, Max, or Ultra",
    ),
    OpuixModelOption(
        id = "opns-5.6",
        name = "Opns 5.6",
        shortName = "Opns 5.6",
        descEn = "For complex work and everyday tasks",
        descZh = "复杂工程与日常推理首选",
        badge = "Pro",
    ),
    OpuixModelOption(
        id = "soonet-5.6",
        name = "Soonet 5.6",
        shortName = "Soonet 5.6",
        descEn = "Most efficient for everyday tasks",
        descZh = "速度与效率均衡的日常主力",
    ),
    OpuixModelOption(
        id = "halku-5.5",
        name = "Halku 5.5",
        shortName = "Halku 5.5",
        descEn = "Fastest for quick answers",
        descZh = "极速响应，适合轻快问答",
    ),
)

val MoreOpuixModels = listOf(
    OpuixModelOption(
        id = "fabie-5.1",
        name = "Fabie 5.1",
        shortName = "Fabie 5.1",
        descEn = FabieUsageDescEn,
        descZh = FabieUsageDescZh,
        badge = "Pro, Max, or Ultra",
    ),
    OpuixModelOption(
        id = "fabie-5",
        name = "Fabie 5",
        shortName = "Fabie 5",
        descEn = FabieUsageDescEn,
        descZh = FabieUsageDescZh,
        badge = "Pro, Max, or Ultra",
    ),
    OpuixModelOption(
        id = "opns-5.5",
        name = "Opns 5.5",
        shortName = "Opns 5.5",
        descEn = "",
        descZh = "",
        badge = "Pro",
    ),
    OpuixModelOption(
        id = "opns-5",
        name = "Opns 5",
        shortName = "Opns 5",
        descEn = "",
        descZh = "",
        badge = "Pro",
    ),
    OpuixModelOption(
        id = "opns-4.8",
        name = "Opns 4.8",
        shortName = "Opns 4.8",
        descEn = "",
        descZh = "",
        badge = "Pro",
    ),
    OpuixModelOption(
        id = "opns-4.7",
        name = "Opns 4.7",
        shortName = "Opns 4.7",
        descEn = "",
        descZh = "",
        badge = "Pro",
    ),
    OpuixModelOption(
        id = "opns-4.6",
        name = "Opns 4.6",
        shortName = "Opns 4.6",
        descEn = "",
        descZh = "",
        badge = "Pro",
    ),
    OpuixModelOption(
        id = "opns-3",
        name = "Opns 3",
        shortName = "Opns 3",
        descEn = "",
        descZh = "",
        badge = "Pro",
    ),
    OpuixModelOption(
        id = "soonet-5.5",
        name = "Soonet 5.5",
        shortName = "Soonet 5.5",
        descEn = "",
        descZh = "",
    ),
    OpuixModelOption(
        id = "soonet-5",
        name = "Soonet 5",
        shortName = "Soonet 5",
        descEn = "",
        descZh = "",
    ),
)

val AllOpuixModels: List<OpuixModelOption> = DefaultOpuixModels + MoreOpuixModels

fun findModelById(id: String): OpuixModelOption =
    AllOpuixModels.firstOrNull { it.id == id } ?: DefaultOpuixModels[1]

@Immutable
data class ChatMessage(
    val id: Int,
    val isUser: Boolean,
    val text: String,
    val meta: String,
    val thinkingSummary: String = "",
    val thinkingDetails: String = "",
    val isThinkingPhase: Boolean = false,
    val isVoiceTurn: Boolean = false,
    val timestampLabel: String = "",
)

@Immutable
data class ProjectItem(
    val id: String,
    val name: String,
    val summary: String,
    val pinned: Boolean,
    val active: Boolean,
    val updatedOrder: Int,
    val tag: String,
    val tone: StatusTone,
    val updatedLabel: String,
    val shortTime: String,
    val filesCount: Int,
    val nameZh: String? = null,
    val summaryZh: String? = null,
    val tagZh: String? = null,
    val updatedLabelZh: String? = null,
    val shortTimeZh: String? = null,
    val instructions: String = "",
) {
    fun displayName(isZh: Boolean): String = if (isZh && !nameZh.isNullOrBlank()) nameZh else name
    fun displaySummary(isZh: Boolean): String = if (isZh && !summaryZh.isNullOrBlank()) summaryZh else summary
    fun displayTag(isZh: Boolean): String = if (isZh && !tagZh.isNullOrBlank()) tagZh else tag
    fun displayUpdated(isZh: Boolean): String = if (isZh && !updatedLabelZh.isNullOrBlank()) updatedLabelZh else updatedLabel
    fun displayShortTime(isZh: Boolean): String = if (isZh && !shortTimeZh.isNullOrBlank()) shortTimeZh else shortTime
}

@Immutable
data class ArtifactItem(
    val id: String,
    val title: String,
    val kind: String,
    val summary: String,
    val language: String,
    val code: String,
    val titleZh: String? = null,
    val kindZh: String? = null,
    val summaryZh: String? = null,
) {
    fun displayTitle(isZh: Boolean): String = if (isZh && !titleZh.isNullOrBlank()) titleZh else title
    fun displayKind(isZh: Boolean): String = if (isZh && !kindZh.isNullOrBlank()) kindZh else kind
    fun displaySummary(isZh: Boolean): String = if (isZh && !summaryZh.isNullOrBlank()) summaryZh else summary
}

enum class ProjectFilter(val label: String) {
    All("All"),
    Pinned("Pinned"),
    Active("Active"),
}

enum class ProjectSort(val label: String) {
    Recent("Recent"),
    Name("Name"),
}

enum class DrawerRecentFilter {
    All,
    Pinned,
    Working,
    NeedsInput,
    Archived,
}

@Immutable
data class DrawerRecentItem(
    val id: String,
    val titleEn: String,
    val titleZh: String,
    val pinned: Boolean = false,
    val working: Boolean = false,
    val needsInput: Boolean = false,
    val archived: Boolean = false,
    val unread: Boolean = false,
    val relativeTimeEn: String = "Today",
    val relativeTimeZh: String = "今天",
    val showcaseCategory: ShowcaseCategory? = null,
) {
    fun displayTitle(isZh: Boolean): String = if (isZh) titleZh else titleEn
    fun displayRelativeTime(isZh: Boolean): String = if (isZh) relativeTimeZh else relativeTimeEn
}

enum class SearchScope(val label: String) {
    All("All"),
    Chats("Chats"),
    Projects("Projects"),
    Components("Components"),
    Icons("Icons"),
    Tokens("Tokens"),
}

@Immutable
data class SearchResultItem(
    val id: String,
    val scope: SearchScope,
    val group: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val badge: String? = null,
    val keywords: String = "",
    val onClick: () -> Unit,
)

@Immutable
data class TokenSwatch(
    val name: String,
    val role: String,
    val roleZh: String,
    val hexLight: String,
    val hexDark: String,
) {
    fun displayRole(isZh: Boolean): String = if (isZh) roleZh else role
}

val DefaultProjects = listOf(
    ProjectItem(
        id = "proj-shell",
        name = "Raised Sheet Shell",
        nameZh = "抬升页面壳层",
        summary = "Raised 28dp sheet, collapsing top chrome, and velocity-aware depth drawer.",
        summaryZh = "28dp 圆角抬升页面、折叠顶栏与速度感知景深抽屉。",
        pinned = true,
        active = true,
        updatedOrder = 1,
        tag = "VERIFIED",
        tagZh = "已验证",
        tone = StatusTone.Success,
        updatedLabel = "Updated 12m ago",
        updatedLabelZh = "12 分钟前更新",
        shortTime = "12m",
        shortTimeZh = "12分钟",
        filesCount = 14,
    ),
    ProjectItem(
        id = "proj-tokens",
        name = "Opuix Design Tokens",
        nameZh = "Opuix 设计令牌",
        summary = "Light and dark surface tiers, 550 emphasis weights, and shape radii.",
        summaryZh = "浅/深色表面层级、550 强调字重与圆角几何规范。",
        pinned = true,
        active = true,
        updatedOrder = 2,
        tag = "CORE",
        tagZh = "核心",
        tone = StatusTone.Info,
        updatedLabel = "Updated 1h ago",
        updatedLabelZh = "1 小时前更新",
        shortTime = "1h",
        shortTimeZh = "1小时",
        filesCount = 8,
    ),
    ProjectItem(
        id = "proj-motion",
        name = "Motion & Springs Lab",
        nameZh = "动效与弹簧实验室",
        summary = "120Hz validation for elastic pill drag, circular reveal, and predictive back.",
        summaryZh = "120Hz 弹性胶囊拖拽、圆形遮罩切换与预测性返回验证。",
        pinned = false,
        active = true,
        updatedOrder = 3,
        tag = "ACTIVE",
        tagZh = "进行中",
        tone = StatusTone.Accent,
        updatedLabel = "Updated 3h ago",
        updatedLabelZh = "3 小时前更新",
        shortTime = "3h",
        shortTimeZh = "3小时",
        filesCount = 6,
    ),
    ProjectItem(
        id = "proj-icons",
        name = "Icon Grammar Audit",
        nameZh = "图标语法审计",
        summary = "Cohesive rounded outline and filled vector pairs at 24dp viewport scale.",
        summaryZh = "统一 24dp 视口比例下的圆润线框与实心矢量图标配对。",
        pinned = false,
        active = false,
        updatedOrder = 4,
        tag = "PAUSED",
        tagZh = "已暂停",
        tone = StatusTone.Warning,
        updatedLabel = "Updated yesterday",
        updatedLabelZh = "昨天更新",
        shortTime = "1d",
        shortTimeZh = "1天",
        filesCount = 5,
    ),
    ProjectItem(
        id = "proj-desktop",
        name = "Desktop Preview Target",
        nameZh = "桌面端预览目标",
        summary = "Kotlin Multiplatform JVM preview with no-op system back handler.",
        summaryZh = "基于 Kotlin Multiplatform JVM 的桌面端实时预览适配。",
        pinned = false,
        active = false,
        updatedOrder = 5,
        tag = "ARCHIVE",
        tagZh = "归档",
        tone = StatusTone.Neutral,
        updatedLabel = "Updated 3d ago",
        updatedLabelZh = "3 天前更新",
        shortTime = "3d",
        shortTimeZh = "3天",
        filesCount = 4,
    ),
)

val DefaultArtifacts = listOf(
    ArtifactItem(
        id = "art-shell",
        title = "RaisedSheetScaffold",
        titleZh = "RaisedSheetScaffold 壳层",
        kind = "Compose Shell",
        kindZh = "Compose 壳层",
        summary = "Top chrome + 28dp rounded-top raised sheet with 0.75dp curved hairline seam.",
        summaryZh = "顶部工具栏 + 28dp 圆角抬升页面与 0.75dp 贴合弧形细线。",
        language = "kotlin",
        code = """
@Composable
fun OpuixShell() = RaisedSheetScaffold(
    topBar = {
        ChromeTopBar(
            navigationIcon = OpuixIcons.MenuAsymmetric,
            onNavigationClick = { drawerOpen = true },
            actions = topActions,
        )
    },
    bottomBar = {
        NavigationBar(
            items = navItems,
            selectedIndex = currentTab,
            onSelect = { currentTab = it },
            style = NavigationBarStyle.Minimal,
        )
    },
) { padding ->
    ChatHomeTab(padding)
}
        """.trimIndent(),
    ),
    ArtifactItem(
        id = "art-motion",
        title = "OpuixMotion Presets",
        titleZh = "OpuixMotion 动效预设",
        kind = "Motion Spec",
        kindZh = "动效规范",
        summary = "Verified spring curves, AOSP predictive back, and popover origins.",
        summaryZh = "经过校准的弹簧曲线、AOSP 预测性返回与锚定弹窗动效。",
        language = "kotlin",
        code = """
// Full-width AOSP Activity push / pop + live predictive back
OpuixAospNavHost(
    backStack = backStack,
    onPop = { popRoute() },
) { route ->
    RenderRoute(route)
}

// Expressive voice <-> send <-> stop icon pop
OpuixMotion.expressivePopTransform()

// Anchored popover: 0.8f -> 1f fast spatial spring
OpuixMotion.popoverEnter(TransformOrigin(0f, 1f))
        """.trimIndent(),
    ),
    ArtifactItem(
        id = "art-tokens",
        title = "Surface Tier Matrix",
        titleZh = "表面层级令牌矩阵",
        kind = "Token JSON",
        kindZh = "令牌 JSON",
        summary = "Exact surface layering from outer chrome to raised sheet and active pill.",
        summaryZh = "从外框底色到抬升页面与激活胶囊的精确表面色分层。",
        language = "json",
        code = """
{
  "light": {
    "bg": "#EFEFEF",
    "surfaceSheet": "#FFFFFF",
    "surfacePill": "#E5E5E3",
    "interactive": "#2A78D6",
    "accent": "#D97757"
  },
  "dark": {
    "bg": "#0B0B0B",
    "surfaceSheet": "#191919",
    "surfaceComposer": "#212120",
    "surfacePill": "#2C2C2A",
    "interactive": "#257DE0",
    "accent": "#D97757"
  }
}
        """.trimIndent(),
    ),
)

val VerifiedTokenSwatches = listOf(
    TokenSwatch("bg", "Outer chrome & settings canvas", "外框底色与设置页画布", "#EFEFEF", "#0B0B0B"),
    TokenSwatch("surfaceSheet", "Raised main sheet body", "主抬升圆角页面底色", "#FFFFFF", "#191919"),
    TokenSwatch("surface", "Card, sheet & dialog surface", "卡片、底部弹窗与对话框表面", "#FFFFFF", "#1F1E1D"),
    TokenSwatch("surfaceComposer", "Composer pill elevated tier", "输入框悬浮胶囊层级", "#FFFFFF", "#212120"),
    TokenSwatch("surfaceAlt", "Muted containers & chips", "柔和次级容器与标签底色", "#F5F5F3", "#262523"),
    TokenSwatch("surfacePill", "Bottom nav active pill", "底部导航激活胶囊底色", "#E5E5E3", "#2C2C2A"),
    TokenSwatch("surfaceControl", "Neutral circle buttons", "中性圆形按钮底色", "#F0F0EE", "#2B2B29"),
    TokenSwatch("surfaceTopButton", "Top bar circular & cluster buttons", "顶栏圆形与组合按钮底色", "#FFFFFF", "#1F1E1D"),
    TokenSwatch("interactive", "Active switch & selection blue", "激活开关与选中高亮蓝", "#2A78D6", "#257DE0"),
    TokenSwatch("accent", "Opuix terracotta spark", "Opuix 陶土橙星芒点缀", "#D97757", "#D97757"),
    TokenSwatch("surfaceInverse", "Primary CTA & snackbar surface", "主操作按钮与反色提示条底色", "#191919", "#EFEFEF"),
)

val DrawerSampleRecents = listOf(
    DrawerRecentItem(
        id = "rec-shell",
        titleEn = "Raised sheet & collapsing header",
        titleZh = "抬升页面与折叠顶栏交互",
        pinned = true,
        working = true,
        unread = true,
        relativeTimeEn = "2m ago",
        relativeTimeZh = "2 分钟前",
        showcaseCategory = ShowcaseCategory.NavigationChrome,
    ),
    DrawerRecentItem(
        id = "rec-pill",
        titleEn = "Elastic pill drag & spring physics",
        titleZh = "弹性胶囊拖拽与弹簧物理",
        pinned = true,
        working = false,
        relativeTimeEn = "18m ago",
        relativeTimeZh = "18 分钟前",
        showcaseCategory = ShowcaseCategory.MotionLab,
    ),
    DrawerRecentItem(
        id = "rec-media",
        titleEn = "Large & small cards with image carousel",
        titleZh = "大/小卡片与滚动图片图集",
        pinned = true,
        working = true,
        unread = true,
        relativeTimeEn = "1h ago",
        relativeTimeZh = "1 小时前",
        showcaseCategory = ShowcaseCategory.CardsPreferences,
    ),
    DrawerRecentItem(
        id = "rec-snow",
        titleEn = "Interactive snowdrift & winter mode",
        titleZh = "可挥拂积雪与冬日飘雪彩蛋",
        pinned = false,
        working = true,
        needsInput = true,
        relativeTimeEn = "3h ago",
        relativeTimeZh = "3 小时前",
    ),
    DrawerRecentItem(
        id = "rec-voice",
        titleEn = "In-place real-time voice morph",
        titleZh = "原位实时语音平滑变形",
        pinned = false,
        working = true,
        needsInput = true,
        relativeTimeEn = "Today",
        relativeTimeZh = "今天",
    ),
    DrawerRecentItem(
        id = "rec-type",
        titleEn = "Dual-axis variable typography scale",
        titleZh = "双轴可变字体与中文衬线排版",
        pinned = false,
        working = false,
        relativeTimeEn = "Today",
        relativeTimeZh = "今天",
        showcaseCategory = ShowcaseCategory.TypographySurfaces,
    ),
    DrawerRecentItem(
        id = "rec-overlays",
        titleEn = "Predictive back & modal sheet polish",
        titleZh = "预测性返回与底部弹窗打磨",
        pinned = false,
        working = false,
        relativeTimeEn = "Yesterday",
        relativeTimeZh = "昨天",
        showcaseCategory = ShowcaseCategory.OverlaysFeedback,
    ),
    DrawerRecentItem(
        id = "rec-buttons",
        titleEn = "Button variants & loading states",
        titleZh = "按钮变体与加载态规范归档",
        pinned = false,
        working = false,
        archived = true,
        relativeTimeEn = "Yesterday",
        relativeTimeZh = "昨天",
        showcaseCategory = ShowcaseCategory.ButtonsActions,
    ),
)

enum class GalleryMediaCategory {
    All,
    Visuals,
    LargeCards,
    SmallCards,
    Productivity,
    Data,
}

@Immutable
data class GalleryMediaSlideItem(
    val id: String,
    val titleEn: String,
    val titleZh: String,
    val subtitleEn: String,
    val subtitleZh: String,
    val badgeEn: String,
    val badgeZh: String,
    val metaEn: String,
    val metaZh: String,
    val icon: ImageVector,
    val preset: OpuixCardArtworkPreset,
    val category: GalleryMediaCategory,
) {
    fun displayTitle(isZh: Boolean): String = if (isZh) titleZh else titleEn
    fun displaySubtitle(isZh: Boolean): String = if (isZh) subtitleZh else subtitleEn
    fun displayBadge(isZh: Boolean): String = if (isZh) badgeZh else badgeEn
    fun displayMeta(isZh: Boolean): String = if (isZh) metaZh else metaEn

    fun toOpuixSlide(isZh: Boolean): OpuixMediaSlide = OpuixMediaSlide(
        id = id,
        title = displayTitle(isZh),
        subtitle = displaySubtitle(isZh),
        badge = displayBadge(isZh),
        icon = icon,
        preset = preset,
    )
}

val SampleMediaSlides = listOf(
    GalleryMediaSlideItem(
        id = "slide-aurora",
        titleEn = "Aurora Horizon Canvas",
        titleZh = "极光地平线画布",
        subtitleEn = "Warm editorial gradients tuned for high-contrast day & night surfaces.",
        subtitleZh = "专为浅/深色双主题调校的温暖编辑级渐变画布。",
        badgeEn = "VISUAL",
        badgeZh = "视觉图集",
        metaEn = "AuroraHorizon · 16:10 parallax",
        metaZh = "极光预设 · 16:10 视差画幅",
        icon = OpuixIcons.Sparkles,
        preset = OpuixCardArtworkPreset.AuroraHorizon,
        category = GalleryMediaCategory.Visuals,
    ),
    GalleryMediaSlideItem(
        id = "slide-editorial",
        titleEn = "Editorial Slide Studio",
        titleZh = "编辑级幻灯片画册",
        subtitleEn = "Structured typography decks with calm margins and layered cards.",
        subtitleZh = "克制留白与层次分明的演示卡片排版体系。",
        badgeEn = "PRODUCTIVITY",
        badgeZh = "生产力",
        metaEn = "EditorialDeck · 6 deck templates",
        metaZh = "文稿预设 · 6 套交互模板",
        icon = OpuixIcons.Scroll,
        preset = OpuixCardArtworkPreset.EditorialDeck,
        category = GalleryMediaCategory.Productivity,
    ),
    GalleryMediaSlideItem(
        id = "slide-pastel",
        titleEn = "Pastel Four-Tone Palette",
        titleZh = "柔彩四象限色卡",
        subtitleEn = "Harmonized warm-neutral swatch studies for tactile card thumbnails.",
        subtitleZh = "和谐温暖的中性色块研究，适配轻盈的缩略图卡片。",
        badgeEn = "PALETTE",
        badgeZh = "色彩系统",
        metaEn = "PastelPalette · 4-quadrant study",
        metaZh = "柔彩预设 · 四象限色卡",
        icon = OpuixIcons.Palette,
        preset = OpuixCardArtworkPreset.PastelPalette,
        category = GalleryMediaCategory.Visuals,
    ),
    GalleryMediaSlideItem(
        id = "slide-analytics",
        titleEn = "Realtime Telemetry Pulse",
        titleZh = "实时数据脉搏视图",
        subtitleEn = "Smooth pure-Canvas trend lines and crisp focal highlights.",
        subtitleZh = "纯 Canvas 绘制的平滑趋势曲线与清晰数据焦点。",
        badgeEn = "DATA",
        badgeZh = "数据看板",
        metaEn = "AnalyticsPulse · Live chart canvas",
        metaZh = "数据预设 · 实时曲线绘制",
        icon = OpuixIcons.UsageGauge,
        preset = OpuixCardArtworkPreset.AnalyticsPulse,
        category = GalleryMediaCategory.Data,
    ),
    GalleryMediaSlideItem(
        id = "slide-oceanic",
        titleEn = "Oceanic Layered Dunes",
        titleZh = "汐潮层叠沙丘",
        subtitleEn = "Depth-separated wave silhouettes responding smoothly to horizontal paging.",
        subtitleZh = "随横向滑动产生景深错位视差的海岸曲线层。",
        badgeEn = "MOTION",
        badgeZh = "视差动效",
        metaEn = "OceanicWave · Depth parallax",
        metaZh = "海洋预设 · 景深视差层",
        icon = OpuixIcons.Layers,
        preset = OpuixCardArtworkPreset.OceanicWave,
        category = GalleryMediaCategory.Visuals,
    ),
)

val SampleLargeCards = listOf(
    GalleryMediaSlideItem(
        id = "large-editorial",
        titleEn = "Editorial Deck & Storyboard",
        titleZh = "编辑级演示文稿与故事板",
        subtitleEn = "Compose structured visual narratives with balanced serif headings, warm card surfaces, and gentle elevation.",
        subtitleZh = "结合衬线标题、温暖卡片表面与克制层级，快速组织清晰耐看的视觉叙事与汇报模板。",
        badgeEn = "FEATURED",
        badgeZh = "精选大卡",
        metaEn = "EditorialDeck · Updated 10m ago",
        metaZh = "编辑文稿 · 10 分钟前更新",
        icon = OpuixIcons.Scroll,
        preset = OpuixCardArtworkPreset.EditorialDeck,
        category = GalleryMediaCategory.Productivity,
    ),
    GalleryMediaSlideItem(
        id = "large-analytics",
        titleEn = "Telemetry & Motion Metrics",
        titleZh = "实时指标与帧率遥测看板",
        subtitleEn = "Inspect frame pacing, spring settle curves, and design token coverage inside a clean full-width media card.",
        subtitleZh = "在通栏大卡片中直观浏览帧率表现、弹簧收敛曲线与设计令牌覆盖率。",
        badgeEn = "DATA",
        badgeZh = "数据洞察",
        metaEn = "AnalyticsPulse · 120Hz verified",
        metaZh = "数据脉搏 · 120Hz 已验证",
        icon = OpuixIcons.UsageGauge,
        preset = OpuixCardArtworkPreset.AnalyticsPulse,
        category = GalleryMediaCategory.Data,
    ),
    GalleryMediaSlideItem(
        id = "large-arch",
        titleEn = "Architectural Surface Blueprint",
        titleZh = "建筑感空间栅格蓝图",
        subtitleEn = "Explore how outer chrome, 28dp raised sheets, and hairline seams stay crisp across light and dark modes.",
        subtitleZh = "展示外框画布、28dp 抬升圆角页面与弧形细线如何在浅色与深色模式下保持通透秩序。",
        badgeEn = "VISUAL",
        badgeZh = "视觉结构",
        metaEn = "ArchitecturalGrid · Surface matrix",
        metaZh = "空间栅格 · 表面层级规范",
        icon = OpuixIcons.Layers,
        preset = OpuixCardArtworkPreset.ArchitecturalGrid,
        category = GalleryMediaCategory.Visuals,
    ),
    GalleryMediaSlideItem(
        id = "large-code",
        titleEn = "Opuix Component Code Studio",
        titleZh = "Opuix 组件代码工坊",
        subtitleEn = "Cross-platform Android and Desktop components with composable slots and token-driven theming.",
        subtitleZh = "面向 Android 与桌面端的跨平台组件源码，支持灵活插槽与设计令牌主题。",
        badgeEn = "PRODUCTIVITY",
        badgeZh = "开发效率",
        metaEn = "CodeTerminal · Kotlin Multiplatform",
        metaZh = "代码终端 · KMP 跨端实现",
        icon = OpuixIcons.Terminal,
        preset = OpuixCardArtworkPreset.CodeTerminal,
        category = GalleryMediaCategory.Productivity,
    ),
)

val SampleSmallCards = listOf(
    GalleryMediaSlideItem(
        id = "small-pastel",
        titleEn = "Pastel Swatch Kit",
        titleZh = "柔彩四象限色盘",
        subtitleEn = "Warm neutral tone pairings",
        subtitleZh = "温暖中性色彩搭配",
        badgeEn = "VISUAL",
        badgeZh = "视觉",
        metaEn = "PastelPalette · Color system",
        metaZh = "柔彩预设 · 色彩系统",
        icon = OpuixIcons.Palette,
        preset = OpuixCardArtworkPreset.PastelPalette,
        category = GalleryMediaCategory.Visuals,
    ),
    GalleryMediaSlideItem(
        id = "small-botanical",
        titleEn = "Botanical Calm",
        titleZh = "植萃轻盈画廊",
        subtitleEn = "Organic muted leaf study",
        subtitleZh = "柔和有机植物留白",
        badgeEn = "VISUAL",
        badgeZh = "视觉",
        metaEn = "BotanicalMist · Ambient canvas",
        metaZh = "植萃预设 · 氛围画布",
        icon = OpuixIcons.Sparkles,
        preset = OpuixCardArtworkPreset.BotanicalMist,
        category = GalleryMediaCategory.Visuals,
    ),
    GalleryMediaSlideItem(
        id = "small-aurora",
        titleEn = "Morning Horizon",
        titleZh = "晨曦地平线",
        subtitleEn = "Soft terracotta glow",
        subtitleZh = "柔和陶土橙晨光",
        badgeEn = "VISUAL",
        badgeZh = "视觉",
        metaEn = "AuroraHorizon · Accent glow",
        metaZh = "极光预设 · 点缀光晕",
        icon = OpuixIcons.Sun,
        preset = OpuixCardArtworkPreset.AuroraHorizon,
        category = GalleryMediaCategory.Visuals,
    ),
    GalleryMediaSlideItem(
        id = "small-oceanic",
        titleEn = "Tidal Contours",
        titleZh = "汐潮等高线",
        subtitleEn = "Layered data horizon",
        subtitleZh = "层叠波形数据视图",
        badgeEn = "DATA",
        badgeZh = "数据",
        metaEn = "OceanicWave · Depth layers",
        metaZh = "海洋预设 · 分层视图",
        icon = OpuixIcons.Shapes,
        preset = OpuixCardArtworkPreset.OceanicWave,
        category = GalleryMediaCategory.Data,
    ),
    GalleryMediaSlideItem(
        id = "small-terminal",
        titleEn = "Token CLI Notes",
        titleZh = "令牌终端速记",
        subtitleEn = "Monospace code cards",
        subtitleZh = "等宽代码预览卡片",
        badgeEn = "PRODUCTIVITY",
        badgeZh = "生产力",
        metaEn = "CodeTerminal · Monospace",
        metaZh = "终端预设 · 等宽代码",
        icon = OpuixIcons.Code,
        preset = OpuixCardArtworkPreset.CodeTerminal,
        category = GalleryMediaCategory.Productivity,
    ),
    GalleryMediaSlideItem(
        id = "small-arch",
        titleEn = "Grid Proportions",
        titleZh = "空间栅格比例",
        subtitleEn = "Metric spacing rhythm",
        subtitleZh = "精密间距节奏标尺",
        badgeEn = "DATA",
        badgeZh = "数据",
        metaEn = "ArchitecturalGrid · Spacing",
        metaZh = "栅格预设 · 间距标尺",
        icon = OpuixIcons.Sliders,
        preset = OpuixCardArtworkPreset.ArchitecturalGrid,
        category = GalleryMediaCategory.Data,
    ),
)

val AllSampleMediaItems: List<GalleryMediaSlideItem> =
    SampleMediaSlides + SampleLargeCards + SampleSmallCards

fun findSampleMediaById(id: String): GalleryMediaSlideItem? =
    AllSampleMediaItems.firstOrNull { it.id == id }

internal fun OpuixShapes.segmentedShape(position: SegmentedItemPosition): RoundedCornerShape =
    when (position) {
        SegmentedItemPosition.Single -> segmentedSingle
        SegmentedItemPosition.First -> segmentedFirst
        SegmentedItemPosition.Middle -> segmentedMiddle
        SegmentedItemPosition.Last -> segmentedLast
    }

@Immutable
data class CodeShowcaseSnippet(
    val language: String,
    val label: String,
    val code: String,
)

val SampleCodeShowcaseSnippets: List<CodeShowcaseSnippet> = listOf(
    CodeShowcaseSnippet(
        language = "kotlin",
        label = "Kotlin",
        code = """
@Composable
fun OpuixShell(tab: Int, onSelect: (Int) -> Unit) =
    RaisedSheetScaffold(
        topBar = { ChromeTopBar(title = "Opuix") },
        bottomBar = {
            NavigationBar(
                items = mainTabs,
                selectedIndex = tab,
                onSelect = onSelect,
                style = NavigationBarStyle.Minimal,
            )
        },
    ) { padding ->
        // 28dp raised sheet with 0.75dp hairline seam
        SurfaceContent(modifier = Modifier.padding(padding))
    }
        """.trimIndent(),
    ),
    CodeShowcaseSnippet(
        language = "python",
        label = "Python",
        code = """
from typing import Iterable

def summarize_scores(rows: Iterable[tuple[str, float]], floor: float = 0.8) -> dict[str, float]:
    # Filter high-confidence items with a typed comprehension
    qualified = [
        (name.strip(), round(score, 3))
        for name, score in rows
        if score >= floor
    ]
    return {name: score for name, score in sorted(qualified, key=lambda x: -x[1])}
        """.trimIndent(),
    ),
    CodeShowcaseSnippet(
        language = "javascript",
        label = "JavaScript",
        code = """
export async function fetchTokens(endpoint, signal) {
  const res = await fetch(`${'$'}{endpoint}/tokens.json`, {
    headers: { Accept: "application/json" },
    signal,
  });
  if (!res.ok) throw new Error(`HTTP ${'$'}{res.status}`);
  const { surface, accent = "#D97757" } = await res.json();
  return { surface, accent, cachedAt: Date.now() };
}
        """.trimIndent(),
    ),
    CodeShowcaseSnippet(
        language = "html",
        label = "HTML",
        code = """
<article class="opuix-note" data-tone="editorial">
  <header>
    <h2>Surface Hierarchy</h2>
    <time datetime="2026-04-18">Updated today</time>
  </header>
  <p>Warm neutral tiers keep long-form prose calm and focused.</p>
</article>
        """.trimIndent(),
    ),
    CodeShowcaseSnippet(
        language = "css",
        label = "CSS",
        code = """
/* Elevated reading card with hairline border */
.opuix-card {
  background: var(--opuix-surface, #ffffff);
  border: 0.75px solid rgba(20, 20, 19, 0.1);
  border-radius: 16px;
  padding: 16px 20px;
  transition: transform 210ms cubic-bezier(0.165, 0.84, 0.44, 1);
}
        """.trimIndent(),
    ),
    CodeShowcaseSnippet(
        language = "sql",
        label = "SQL",
        code = """
-- Top active workspaces grouped by primary language
SELECT
  language,
  COUNT(*) AS snippet_count,
  ROUND(AVG(line_count), 1) AS avg_lines
FROM code_snippets
WHERE archived = FALSE
GROUP BY language
HAVING COUNT(*) >= 3
ORDER BY snippet_count DESC;
        """.trimIndent(),
    ),
    CodeShowcaseSnippet(
        language = "bash",
        label = "Bash",
        code = """
#!/usr/bin/env bash
set -euo pipefail

# Compress rotated build logs older than 7 days
for file in build/logs/*.log; do
  [ -f "${'$'}file" ] || continue
  gzip -9 -k "${'$'}file" && echo "Archived: ${'$'}{file}.gz"
done
        """.trimIndent(),
    ),
    CodeShowcaseSnippet(
        language = "json",
        label = "JSON",
        code = """
{
  "name": "opuix",
  "surfaces": {
    "chromeLight": "#EFEFEF",
    "chromeDark": "#0B0B0B",
    "sheetLight": "#FFFFFF",
    "sheetDark": "#191919"
  },
  "accent": "#D97757",
  "radiusSheetDp": 28,
  "hairlineDp": 0.75
}
        """.trimIndent(),
    ),
    CodeShowcaseSnippet(
        language = "diff",
        label = "Diff",
        code = """
@@ -18,7 +18,8 @@ data class HttpClientConfig(
     val retryCount: Int = 2,
-    val connectTimeoutMs: Long = 10_000L,
-    val readTimeoutMs: Long = 15_000L,
+    val connectTimeoutMs: Long = 5_000L,
+    val readTimeoutMs: Long = 30_000L,
+    val keepAlive: Boolean = true,
 )
        """.trimIndent(),
    ),
)

@Immutable
data class OpenSourceLicenseItem(
    val name: String,
    val author: String,
    val licenseName: String,
    val extraLicenseName: String? = null,
    val hasNotice: Boolean = false,
    val fullText: String,
)

private val Apache20LicenseBody: String = """
                                 Apache License
                           Version 2.0, January 2004
                        http://www.apache.org/licenses/

TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION

1. Definitions.

"License" shall mean the terms and conditions for use, reproduction,
and distribution as defined by Sections 1 through 9 of this document.

"Work" shall mean the work of authorship, whether in Source or
Object form, made available under the License.

"Derivative Works" shall mean any work, whether in Source or Object
form, that is based on (or derived from) the Work and for which the
editorial revisions, annotations, elaborations, or other modifications
represent, as a whole, an original work of authorship.

2. Grant of Copyright License. Subject to the terms and conditions of
this License, each Contributor hereby grants to You a perpetual,
worldwide, non-exclusive, no-charge, royalty-free, irrevocable
copyright license to reproduce, prepare Derivative Works of, publicly
display, publicly perform, sublicense, and distribute the Work and
such Derivative Works in Source or Object form.

3. Grant of Patent License. Subject to the terms and conditions of
this License, each Contributor hereby grants to You a perpetual,
worldwide, non-exclusive, no-charge, royalty-free, irrevocable patent
license to make, have made, use, offer to sell, sell, import, and
otherwise transfer the Work.

4. Redistribution. You may reproduce and distribute copies of the Work
or Derivative Works thereof in any medium, with or without modifications,
and in Source or Object form, provided that You give any other recipients
a copy of this License, retain all copyright, patent, trademark, and
attribution notices, and clearly mark any modified files.

7. Disclaimer of Warranty. Unless required by applicable law or agreed
to in writing, Licensor provides the Work on an "AS IS" BASIS, WITHOUT
WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.

8. Limitation of Liability. In no event and under no legal theory shall
any Contributor be liable to You for damages arising as a result of this
License or out of the use or inability to use the Work.
""".trimIndent()

private val SilOfl11LicenseBody: String = """
SIL OPEN FONT LICENSE Version 1.1 - 26 February 2007

PREAMBLE
The goals of the Open Font License (OFL) are to stimulate worldwide
development of collaborative font projects, to support the font creation
efforts of academic and linguistic communities, and to provide a free and
open framework in which fonts may be shared and improved in partnership
with others.

The OFL allows the licensed fonts to be used, studied, modified and
redistributed freely as long as they are not sold by themselves. The
fonts, including any derivative works, can be bundled, embedded,
redistributed and/or sold with any software provided that any reserved
names are not used by derivative works. The fonts and derivatives,
however, cannot be released under any other type of license.

PERMISSION & CONDITIONS
Permission is hereby granted, free of charge, to any person obtaining
a copy of the Font Software, to use, study, copy, merge, embed, modify,
redistribute, and sell modified and unmodified copies of the Font
Software, subject to the following conditions:

1) Neither the Font Software nor any of its individual components,
in Original or Modified Versions, may be sold by itself.

2) Original or Modified Versions of the Font Software may be bundled,
redistributed and/or sold with any software, provided that each copy
contains the above copyright notice and this license.

3) No Modified Version of the Font Software may use the Reserved Font
Name(s) unless explicit written permission is granted by the corresponding
Copyright Holder.

4) The name(s) of the Copyright Holder(s) or the Author(s) of the Font
Software shall not be used to promote, endorse or advertise any
Modified Version, except to acknowledge the contribution(s) of the
Copyright Holder(s) and the Author(s).

5) The Font Software, modified or unmodified, in part or in whole,
must be distributed entirely under this license, and must not be
distributed under any other license.

DISCLAIMER
THE FONT SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND,
EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO ANY WARRANTIES OF
MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT
OF COPYRIGHT, PATENT, TRADEMARK, OR OTHER RIGHT.
""".trimIndent()

private val FluentMitLicenseBody: String = """
MIT License

Copyright (c) 2020 Microsoft Corporation
Source: https://github.com/microsoft/fluentui-system-icons

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO ANY WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
""".trimIndent()

val BundledOpenSourceLicenses: List<OpenSourceLicenseItem> = listOf(
    OpenSourceLicenseItem(
        name = "Activity",
        author = "The Android Open Source Project",
        licenseName = "Apache License 2.0",
        hasNotice = true,
        fullText = "Copyright The Android Open Source Project\nandroidx.activity:activity\n\n$Apache20LicenseBody",
    ),
    OpenSourceLicenseItem(
        name = "Activity Compose",
        author = "The Android Open Source Project",
        licenseName = "Apache License 2.0",
        hasNotice = true,
        fullText = "Copyright The Android Open Source Project\nandroidx.activity:activity-compose\n\n$Apache20LicenseBody",
    ),
    OpenSourceLicenseItem(
        name = "AndroidX Annotation",
        author = "The Android Open Source Project",
        licenseName = "Apache License 2.0",
        hasNotice = true,
        fullText = "Copyright The Android Open Source Project\nandroidx.annotation:annotation\n\n$Apache20LicenseBody",
    ),
    OpenSourceLicenseItem(
        name = "AndroidX Collection",
        author = "The Android Open Source Project",
        licenseName = "Apache License 2.0",
        hasNotice = false,
        fullText = "Copyright The Android Open Source Project\nandroidx.collection:collection\n\n$Apache20LicenseBody",
    ),
    OpenSourceLicenseItem(
        name = "AndroidX Core",
        author = "The Android Open Source Project",
        licenseName = "Apache License 2.0",
        hasNotice = true,
        fullText = "Copyright The Android Open Source Project\nandroidx.core:core-ktx\n\n$Apache20LicenseBody",
    ),
    OpenSourceLicenseItem(
        name = "AndroidX Lifecycle",
        author = "The Android Open Source Project",
        licenseName = "Apache License 2.0",
        hasNotice = true,
        fullText = "Copyright The Android Open Source Project\nandroidx.lifecycle:lifecycle-runtime\n\n$Apache20LicenseBody",
    ),
    OpenSourceLicenseItem(
        name = "Compose Animation",
        author = "The Android Open Source Project",
        licenseName = "Apache License 2.0",
        hasNotice = true,
        fullText = "Copyright 2020-2025 The Android Open Source Project & Compose Multiplatform Contributors\n\n$Apache20LicenseBody",
    ),
    OpenSourceLicenseItem(
        name = "Compose Foundation",
        author = "The Android Open Source Project",
        licenseName = "Apache License 2.0",
        hasNotice = true,
        fullText = "Copyright 2020-2025 The Android Open Source Project & Compose Multiplatform Contributors\n\n$Apache20LicenseBody",
    ),
    OpenSourceLicenseItem(
        name = "Compose Runtime",
        author = "The Android Open Source Project",
        licenseName = "Apache License 2.0",
        extraLicenseName = "The Apache Software License, Version 2.0",
        hasNotice = true,
        fullText = "Copyright 2020-2025 The Android Open Source Project & Compose Multiplatform Contributors\n\n$Apache20LicenseBody",
    ),
    OpenSourceLicenseItem(
        name = "Compose UI",
        author = "The Android Open Source Project",
        licenseName = "Apache License 2.0",
        hasNotice = true,
        fullText = "Copyright 2020-2025 The Android Open Source Project & Compose Multiplatform Contributors\n\n$Apache20LicenseBody",
    ),
    OpenSourceLicenseItem(
        name = "Kotlin Standard Library",
        author = "JetBrains s.r.o.",
        licenseName = "Apache License 2.0",
        extraLicenseName = "BSD 3-Clause License",
        hasNotice = true,
        fullText = "Copyright 2010-2025 JetBrains s.r.o. and Kotlin Programming Language contributors\n\n$Apache20LicenseBody",
    ),
    OpenSourceLicenseItem(
        name = "Kotlinx Coroutines",
        author = "JetBrains s.r.o.",
        licenseName = "Apache License 2.0",
        hasNotice = true,
        fullText = "Copyright 2016-2025 JetBrains s.r.o. and kotlinx.coroutines contributors\n\n$Apache20LicenseBody",
    ),
    OpenSourceLicenseItem(
        name = "Open Source Typefaces",
        author = "Open Font Project Contributors",
        licenseName = "SIL Open Font License 1.1",
        hasNotice = true,
        fullText = "Bundled Variable & Editorial Open Source Typefaces\n\n$SilOfl11LicenseBody",
    ),
    OpenSourceLicenseItem(
        name = "Fluent UI System Icons (20px)",
        author = "Microsoft Corporation",
        licenseName = "MIT License",
        hasNotice = false,
        fullText = FluentMitLicenseBody,
    ),
)
