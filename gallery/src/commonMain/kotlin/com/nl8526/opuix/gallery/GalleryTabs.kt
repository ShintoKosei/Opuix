package com.nl8526.opuix.gallery

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nl8526.opuix.components.AnimatedCheckmark
import com.nl8526.opuix.components.Banner
import com.nl8526.opuix.components.BannerTone
import com.nl8526.opuix.components.Button
import com.nl8526.opuix.components.ButtonSize
import com.nl8526.opuix.components.ButtonVariant
import com.nl8526.opuix.components.Card
import com.nl8526.opuix.components.Chip
import com.nl8526.opuix.components.ChromeTopBar
import com.nl8526.opuix.components.CircularIconButton
import com.nl8526.opuix.components.CodeBlock
import com.nl8526.opuix.components.ConnectedIconButtonAction
import com.nl8526.opuix.components.DropdownMenu
import com.nl8526.opuix.components.DropdownOption
import com.nl8526.opuix.components.Icon
import com.nl8526.opuix.components.InlineCode
import com.nl8526.opuix.components.Scaffold
import com.nl8526.opuix.components.SegmentedCardGroup
import com.nl8526.opuix.components.SegmentedControl
import com.nl8526.opuix.components.SegmentedItemPosition
import com.nl8526.opuix.components.SnackbarHost
import com.nl8526.opuix.components.SnackbarHostState
import com.nl8526.opuix.components.StatusTone
import com.nl8526.opuix.components.SuperArrow
import com.nl8526.opuix.components.SuperInputDialog
import com.nl8526.opuix.components.SuperSwitch
import com.nl8526.opuix.components.Tag
import com.nl8526.opuix.components.Text
import com.nl8526.opuix.components.TextField
import com.nl8526.opuix.components.OpuixBrandMark
import com.nl8526.opuix.components.OpuixExpandingTextArea
import com.nl8526.opuix.components.OpuixFanCardCarousel
import com.nl8526.opuix.components.OpuixImageCarousel
import com.nl8526.opuix.components.OpuixLargeMediaCard
import com.nl8526.opuix.components.OpuixMarkdown
import com.nl8526.opuix.components.OpuixSmallMediaCard
import com.nl8526.opuix.components.countMarkdownFindOccurrences
import com.nl8526.opuix.components.rememberCollapsingHeaderState
import com.nl8526.opuix.icons.OpuixIcons
import com.nl8526.opuix.theme.OpuixFontWeights
import com.nl8526.opuix.theme.OpuixMotion
import com.nl8526.opuix.theme.OpuixTheme
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal data class ChatTextMatch(
    val messageId: Int,
    val messageIndex: Int,
    val occurrenceInMessage: Int,
)

internal fun findChatTextMatches(
    messages: List<ChatMessage>,
    query: String,
): List<ChatTextMatch> {
    val needle = query.trim()
    if (needle.isEmpty()) return emptyList()
    val results = mutableListOf<ChatTextMatch>()
    messages.forEachIndexed { msgIdx, msg ->
        var localOcc = 0
        if (msg.isUser) {
            var pos = 0
            while (pos < msg.text.length) {
                val found = msg.text.indexOf(needle, startIndex = pos, ignoreCase = true)
                if (found < 0) break
                results.add(ChatTextMatch(msg.id, msgIdx, localOcc++))
                pos = found + needle.length
            }
        } else if (containsRichMarkdown(msg.text)) {
            val mdCount = countMarkdownFindOccurrences(msg.text, needle)
            repeat(mdCount) { occ ->
                results.add(ChatTextMatch(msg.id, msgIdx, occ))
            }
        } else {
            val blocks = parseEditorialBlocks(msg.text)
            blocks.forEach { block ->
                block.lines.forEach { line ->
                    val plain = line.content.replace("**", "")
                    var pos = 0
                    while (pos < plain.length) {
                        val found = plain.indexOf(needle, startIndex = pos, ignoreCase = true)
                        if (found < 0) break
                        results.add(ChatTextMatch(msg.id, msgIdx, localOcc++))
                        pos = found + needle.length
                    }
                }
            }
        }
    }
    return results
}

private fun buildHighlightedPlainText(
    text: String,
    query: String,
    activeOccurrenceIndex: Int,
    passiveStyle: SpanStyle,
    activeStyle: SpanStyle,
): AnnotatedString {
    val needle = query.trim()
    if (needle.isEmpty()) return AnnotatedString(text)
    return buildAnnotatedString {
        var cursor = 0
        var occ = 0
        while (cursor < text.length) {
            val found = text.indexOf(needle, startIndex = cursor, ignoreCase = true)
            if (found < 0) {
                append(text.substring(cursor))
                break
            }
            if (found > cursor) {
                append(text.substring(cursor, found))
            }
            pushStyle(if (occ == activeOccurrenceIndex) activeStyle else passiveStyle)
            append(text.substring(found, found + needle.length))
            pop()
            occ++
            cursor = found + needle.length
        }
    }
}

@Composable
internal fun ChatHomeTab(
    padding: PaddingValues,
    incognito: Boolean,
    snowEnabled: Boolean,
    useSerifResponse: Boolean,
    isGenerating: Boolean,
    voiceModeActive: Boolean,
    voiceStatusText: String,
    voiceMuted: Boolean,
    incognitoProgress: Float,
    greetingIndex: Int,
    messages: List<ChatMessage>,
    onCycleGreeting: () -> Unit,
    onHeroEmblemCenterChanged: (Offset) -> Unit,
    onOpenThinking: (ChatMessage) -> Unit = {},
    onEditUserMessage: (ChatMessage) -> Unit = {},
    onSelectTextUserMessage: (ChatMessage) -> Unit = {},
    onRegenerate: (Int) -> Unit = {},
    onFeedback: ((Boolean) -> Unit)? = null,
    findQuery: String = "",
    findMatches: List<ChatTextMatch> = emptyList(),
    activeFindMatchIndex: Int = 0,
    lastSentBubbleLaunch: Pair<Int, Offset>? = null,
    editingMessageId: Int? = null,
    canCollapseComposer: Boolean = false,
    onCollapseComposer: () -> Unit = {},
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val greetingPool = remember(s) { s.contextualGreetings() }
    val dynamicGreeting = greetingPool[greetingIndex.coerceIn(0, greetingPool.lastIndex)]

    val showSereneCenter = messages.isEmpty()

    AnimatedContent(
        targetState = showSereneCenter,
        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
        label = "chatOrHome",
    ) { isCenterView ->
        if (isCenterView) {
            val infiniteTransition = rememberInfiniteTransition(label = "voiceSparkPulse")
            val pulseScale by infiniteTransition.animateFloat(
                initialValue = 0.96f,
                targetValue = 1.07f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1400, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "voiceSparkScale",
            )
            val sparkScale by animateFloatAsState(
                targetValue = if (voiceModeActive && !voiceMuted) pulseScale else 1f,
                animationSpec = tween(220),
                label = "sparkBreath",
            )

            // Pin emblem top offset while entering Voice mode so hiding the bottom bar
            // causes ZERO vertical shift; when IME opens, shift hero cleanly upward.
            var pinnedTopOffset by remember { mutableStateOf<Dp?>(null) }

            val focusManager = LocalFocusManager.current
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        enabled = canCollapseComposer,
                        onClick = {
                            focusManager.clearFocus()
                            onCollapseComposer()
                        },
                    ),
            ) {
                val visibleHeight = (maxHeight - padding.calculateBottomPadding()).coerceAtLeast(160.dp)
                val isCompactHeight = visibleHeight < 340.dp
                val emblemBoxSize = if (isCompactHeight) 48.dp else 72.dp
                val brandMarkSize = if (isCompactHeight) 40.dp else 60.dp
                val ghostIconSize = if (isCompactHeight) 38.dp else 50.dp
                val emblemSpacerHeight = if (isCompactHeight) 8.dp else 18.dp
                val heroEstHeight = if (isCompactHeight) 92.dp else 134.dp
                val computedTop = ((visibleHeight - heroEstHeight) / 2f).coerceIn(
                    if (isCompactHeight) 4.dp else 28.dp,
                    280.dp,
                )
                if (!voiceModeActive || pinnedTopOffset == null) {
                    pinnedTopOffset = computedTop
                }
                val targetTop = pinnedTopOffset ?: computedTop
                val resolvedTop by animateDpAsState(
                    targetValue = targetTop,
                    animationSpec = tween(
                        durationMillis = 220,
                        easing = OpuixMotion.EaseEmphasizedDecelerate,
                    ),
                    label = "homeHeroTopOffset",
                )

                val p = incognitoProgress.coerceIn(0f, 1f)
                val normalHeroAlpha = if (voiceModeActive) 1f else ((0.35f - p) / 0.35f).coerceIn(0f, 1f)
                val incogGhostAlpha = if (p >= 0.99f && !voiceModeActive) 1f else 0f
                val incogTextAlpha = if (!voiceModeActive) ((p - 0.72f) / 0.28f).coerceIn(0f, 1f) else 0f

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = resolvedTop, start = 24.dp, end = 24.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    // Normal / Voice Hero Layer (fixed geometry, alpha-driven)
                    Column(
                        modifier = Modifier
                            .widthIn(max = 728.dp)
                            .fillMaxWidth()
                            .graphicsLayer { alpha = normalHeroAlpha },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(emblemBoxSize)
                                .graphicsLayer { clip = false },
                            contentAlignment = Alignment.Center,
                        ) {
                            OpuixBrandMark(
                                size = brandMarkSize,
                                contentDescription = s.cdOpuixMark,
                                showSantaHat = snowEnabled && !voiceModeActive,
                                modifier = Modifier.graphicsLayer {
                                    scaleX = sparkScale
                                    scaleY = sparkScale
                                },
                            )
                        }

                        Spacer(Modifier.height(emblemSpacerHeight))

                        val normalHeadline = if (voiceModeActive) voiceStatusText else dynamicGreeting
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = if (isCompactHeight) 32.dp else 44.dp)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    enabled = !voiceModeActive && !incognito && p < 0.1f,
                                    onClick = onCycleGreeting,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            AnimatedContent(
                                targetState = normalHeadline,
                                transitionSpec = {
                                    (
                                        fadeIn(tween(220)) +
                                            scaleIn(tween(220), initialScale = 0.96f)
                                        ) togetherWith fadeOut(tween(140))
                                },
                                label = "homeHeadlineMorph",
                            ) { text ->
                                Text(
                                    text = text,
                                    style = when {
                                        isCompactHeight -> OpuixTheme.typography.displaySerif.copy(
                                            fontSize = 24.sp,
                                            lineHeight = 30.sp,
                                        )
                                        voiceModeActive -> OpuixTheme.typography.displaySerif.copy(
                                            fontSize = 26.sp,
                                            lineHeight = 34.sp,
                                        )
                                        else -> OpuixTheme.typography.displaySerif
                                    },
                                    color = if (voiceModeActive && voiceMuted) colors.textTertiary else colors.textPrimary,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }

                    // Incognito Hero Layer (overlaid at identical fixed geometry, disjoint p windows)
                    Column(
                        modifier = Modifier
                            .widthIn(max = 728.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(emblemBoxSize)
                                .graphicsLayer { clip = false }
                                .onGloballyPositioned { coords ->
                                    val pos = coords.positionInRoot()
                                    onHeroEmblemCenterChanged(
                                        Offset(
                                            pos.x + coords.size.width / 2f,
                                            pos.y + coords.size.height / 2f,
                                        ),
                                    )
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = OpuixIcons.GhostFilled,
                                contentDescription = s.cdOpuixMark,
                                size = ghostIconSize,
                                tint = colors.textPrimary,
                                modifier = Modifier.graphicsLayer {
                                    alpha = incogGhostAlpha
                                },
                            )
                        }

                        Spacer(Modifier.height(emblemSpacerHeight))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer { alpha = incogTextAlpha },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = if (isCompactHeight) 32.dp else 44.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = s.incognitoTitle,
                                    style = if (isCompactHeight) {
                                        OpuixTheme.typography.displaySerif.copy(
                                            fontSize = 24.sp,
                                            lineHeight = 30.sp,
                                        )
                                    } else {
                                        OpuixTheme.typography.displaySerif
                                    },
                                    color = colors.textPrimary,
                                    textAlign = TextAlign.Center,
                                )
                            }
                            Spacer(Modifier.height(if (isCompactHeight) 6.dp else 12.dp))
                            Text(
                                text = s.incognitoSubtitle,
                                style = OpuixTheme.typography.bodySmall,
                                color = colors.textTertiary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp),
                            )
                        }
                    }
                }
            }
        } else {
            val scrollState = rememberScrollState()
            val coroutineScope = rememberCoroutineScope()
            val clipboardManager = LocalClipboardManager.current
            val density = LocalDensity.current
            val distanceFromBottom by remember {
                derivedStateOf { (scrollState.maxValue - scrollState.value).coerceAtLeast(0) }
            }
            var userScrolledUp by remember { mutableStateOf(false) }

            LaunchedEffect(scrollState.isScrollInProgress, distanceFromBottom) {
                if (scrollState.isScrollInProgress) {
                    userScrolledUp = distanceFromBottom > 80
                } else if (distanceFromBottom <= 24) {
                    userScrolledUp = false
                }
            }

            val lastMsg = messages.lastOrNull()
            val lastLen = lastMsg?.text?.length ?: 0
            val lastThinking = lastMsg?.isThinkingPhase ?: false

            LaunchedEffect(messages.size) {
                userScrolledUp = false
                scrollState.animateScrollTo(scrollState.maxValue)
            }
            LaunchedEffect(lastLen, lastThinking, scrollState.maxValue) {
                if (!userScrolledUp && scrollState.maxValue > 0) {
                    scrollState.scrollTo(scrollState.maxValue)
                }
            }

            val normalizedFind = findQuery.trim()
            val messageTopY = remember { mutableStateMapOf<Int, Float>() }
            val activeMatch = if (normalizedFind.isNotEmpty() && findMatches.isNotEmpty()) {
                findMatches[activeFindMatchIndex.coerceIn(0, findMatches.lastIndex)]
            } else {
                null
            }

            LaunchedEffect(activeMatch?.messageId, activeFindMatchIndex, normalizedFind) {
                if (activeMatch != null) {
                    val targetY = messageTopY[activeMatch.messageId]
                    if (targetY != null) {
                        val topClearancePx = with(density) { 88.dp.roundToPx() }
                        scrollState.animateScrollTo((targetY.roundToInt() - topClearancePx).coerceAtLeast(0))
                    }
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(
                            start = 20.dp,
                            end = 20.dp,
                            top = if (normalizedFind.isNotEmpty()) 78.dp else 20.dp,
                            bottom = padding.calculateBottomPadding() + 42.dp,
                        ),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 728.dp)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        messages.forEachIndexed { idx, msg ->
                            val isLastMessage = idx == messages.lastIndex
                            val isStreamingThis = isGenerating && isLastMessage && !msg.isUser
                            val activeLocalOcc = if (activeMatch != null && activeMatch.messageId == msg.id) {
                                activeMatch.occurrenceInMessage
                            } else {
                                -1
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onGloballyPositioned { coords ->
                                        messageTopY[msg.id] = coords.positionInParent().y
                                    },
                            ) {
                                if (msg.isUser) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        EditorialUserBubble(
                                            msg = msg,
                                            snowEnabled = snowEnabled,
                                            launchOriginInRoot = if (lastSentBubbleLaunch?.first == msg.id) {
                                                lastSentBubbleLaunch.second
                                            } else {
                                                null
                                            },
                                            findQuery = normalizedFind,
                                            activeLocalMatchIndex = activeLocalOcc,
                                            onCopy = {
                                                clipboardManager.setText(AnnotatedString(msg.text))
                                            },
                                            onSelectText = { onSelectTextUserMessage(msg) },
                                            onEdit = { onEditUserMessage(msg) },
                                        )
                                        if (editingMessageId == msg.id) {
                                            Spacer(Modifier.height(20.dp))
                                            Text(
                                                text = s.editedRestartHint,
                                                style = OpuixTheme.typography.caption.copy(fontSize = 12.sp),
                                                color = colors.textTertiary,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                        }
                                    }
                                } else {
                                    EditorialAssistantTurn(
                                        msg = msg,
                                        useSerifResponse = useSerifResponse,
                                        isStreaming = isStreamingThis,
                                        isLastAssistant = isLastMessage,
                                        voiceModeActive = voiceModeActive,
                                        findQuery = normalizedFind,
                                        activeLocalMatchIndex = activeLocalOcc,
                                        onOpenThinking = { onOpenThinking(msg) },
                                        onCopy = { plainText ->
                                            clipboardManager.setText(AnnotatedString(plainText))
                                        },
                                        onShare = {
                                            clipboardManager.setText(AnnotatedString(msg.text.replace("**", "")))
                                        },
                                        onRegenerate = { onRegenerate(msg.id) },
                                        onFeedback = onFeedback,
                                    )
                                }
                            }
                        }
                    }
                }

                // Smooth 180dp bottom vertical gradient dim mask above Voice Dock during in-chat live voice
                if (voiceModeActive) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(180.dp)
                            .background(
                                Brush.verticalGradient(
                                    0.00f to Color.Transparent,
                                    0.55f to colors.surfaceSheet.copy(alpha = 0.88f),
                                    1.00f to colors.surfaceSheet,
                                ),
                            ),
                    )
                }

                // Centered 38dp Floating Scroll-to-Bottom Button above ComposerBar (only when user scrolled up)
                val showScrollDown = userScrolledUp && distanceFromBottom > 120 && !voiceModeActive
                AnimatedVisibility(
                    visible = showScrollDown,
                    enter = fadeIn(tween(150)) + scaleIn(tween(150), initialScale = 0.88f),
                    exit = fadeOut(tween(120)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = padding.calculateBottomPadding() + 10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .shadow(
                                elevation = if (colors.isDark) 4.dp else 6.dp,
                                shape = OpuixTheme.shapes.circle,
                                ambientColor = colors.shadow,
                                spotColor = colors.shadow,
                            )
                            .clip(OpuixTheme.shapes.circle)
                            .background(colors.surface, OpuixTheme.shapes.circle)
                            .border(0.75.dp, colors.borderSubtle, OpuixTheme.shapes.circle)
                            .clickable(role = Role.Button) {
                                userScrolledUp = false
                                coroutineScope.launch {
                                    scrollState.animateScrollTo(scrollState.maxValue)
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = OpuixIcons.ArrowDown,
                            contentDescription = s.cdScrollToBottom,
                            size = 18.dp,
                            tint = colors.textPrimary,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun EditorialUserBubble(
    msg: ChatMessage,
    snowEnabled: Boolean,
    launchOriginInRoot: Offset? = null,
    findQuery: String = "",
    activeLocalMatchIndex: Int = -1,
    onCopy: () -> Unit,
    onSelectText: () -> Unit,
    onEdit: () -> Unit,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val haptic = LocalHapticFeedback.current
    var menuOpen by remember(msg.id) { mutableStateOf(false) }

    val hasLaunchFlight = launchOriginInRoot != null && launchOriginInRoot != Offset.Zero
    var bubbleOriginInRoot by remember(msg.id) { mutableStateOf(Offset.Zero) }
    var hasLaidOut by remember(msg.id) { mutableStateOf(!hasLaunchFlight) }
    val flightProgress = remember(msg.id) { Animatable(0f) }

    LaunchedEffect(msg.id, hasLaidOut) {
        if (!hasLaidOut) return@LaunchedEffect
        if (hasLaunchFlight) {
            flightProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.78f, stiffness = 380f),
            )
        } else {
            flightProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(180, easing = OpuixMotion.EaseOut),
            )
        }
    }

    val bubbleBg = when {
        msg.isVoiceTurn -> if (colors.isDark) Color(0xFF1A2639) else Color(0xFFE6EEF8)
        snowEnabled && !colors.isDark -> Color(0xFFEFF8FF)
        colors.isDark -> Color(0xFF262625)
        else -> Color(0xFFF0F0EC)
    }
    val bubbleShape = RoundedCornerShape(21.dp)
    val passiveHighlight = SpanStyle(
        background = if (colors.isDark) Color(0xFF5C4813) else Color(0xFFFCE8A6),
    )
    val activeHighlight = SpanStyle(
        background = if (colors.isDark) Color(0xFFB8741A) else Color(0xFFF5B942),
        color = if (colors.isDark) Color(0xFFFFFBF2) else Color(0xFF141413),
    )
    val bubbleText = remember(msg.text, findQuery, activeLocalMatchIndex, colors.isDark) {
        buildHighlightedPlainText(
            text = msg.text,
            query = findQuery,
            activeOccurrenceIndex = activeLocalMatchIndex,
            passiveStyle = passiveHighlight,
            activeStyle = activeHighlight,
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 48.dp),
        horizontalArrangement = Arrangement.End,
    ) {
        Box(
            modifier = Modifier.onGloballyPositioned { coords ->
                if (!hasLaidOut) {
                    bubbleOriginInRoot = coords.positionInRoot()
                    hasLaidOut = true
                }
            },
        ) {
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        val p = flightProgress.value
                        if (hasLaunchFlight) {
                            alpha = if (hasLaidOut) 1f else 0f
                            val delta = if (hasLaidOut) {
                                launchOriginInRoot - bubbleOriginInRoot
                            } else {
                                Offset.Zero
                            }
                            translationX = (1f - p) * delta.x
                            translationY = (1f - p) * delta.y
                            val elevFactor = (1f - p).coerceIn(0f, 1f)
                            shadowElevation = elevFactor * 6.dp.toPx()
                            shape = bubbleShape
                            clip = false
                        } else {
                            alpha = p.coerceIn(0f, 1f)
                            translationY = (1f - p) * 14.dp.toPx()
                        }
                    }
                    .clip(bubbleShape)
                    .background(bubbleBg, bubbleShape)
                    .combinedClickable(
                        onClick = {},
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            menuOpen = true
                        },
                    )
                    .padding(horizontal = 16.dp, vertical = 13.dp),
            ) {
                Text(
                    text = bubbleText,
                    style = OpuixTheme.typography.bodyMedium.copy(
                        fontSize = 15.5.sp,
                        lineHeight = 22.sp,
                        fontWeight = OpuixFontWeights.Regular,
                    ),
                    color = colors.textPrimary,
                )
            }
            DropdownMenu(
                expanded = menuOpen,
                onDismissRequest = { menuOpen = false },
                options = listOf(
                    DropdownOption(
                        label = msg.timestampLabel.ifBlank { s.defaultMessageTimestamp },
                        enabled = false,
                        isHeader = true,
                    ),
                    DropdownOption(
                        label = s.chatActionCopyMessage,
                        icon = OpuixIcons.Copy,
                        dividerBefore = true,
                    ),
                    DropdownOption(
                        label = s.chatActionSelectText,
                        icon = OpuixIcons.TextSelect,
                    ),
                    DropdownOption(
                        label = s.chatActionEdit,
                        icon = OpuixIcons.ComposeEdit,
                    ),
                ),
                alignment = Alignment.BottomEnd,
                offsetDp = DpOffset(0.dp, 6.dp),
                transformOrigin = TransformOrigin(1f, 0f),
                minWidth = 184.dp,
                maxWidth = 228.dp,
                cornerRadius = 28.dp,
                anchorBelowEnd = true,
                onOptionSelected = { optIdx ->
                    when (optIdx) {
                        1 -> onCopy()
                        2 -> onSelectText()
                        3 -> onEdit()
                    }
                },
            )
        }
    }
}

@Composable
private fun ThinkingConstellationIndicator(
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "thinkingConstellation")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "constellationPhase",
    )
    val terracotta = Color(0xFFD97757)
    Canvas(modifier = modifier.size(14.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val orbit = size.minDimension * 0.34f
        val baseRadius = size.minDimension * 0.095f
        for (i in 0 until 6) {
            val angle = (i * 60.0 - 90.0) * PI / 180.0
            val rawDiff = abs(phase - i.toFloat())
            val cyclicDist = min(rawDiff, 6f - rawDiff)
            val intensity = (1f - (cyclicDist / 2.2f)).coerceIn(0f, 1f)
            val dotAlpha = 0.28f + 0.72f * intensity
            val dotRadius = baseRadius * (0.78f + 0.48f * intensity)
            drawCircle(
                color = terracotta.copy(alpha = dotAlpha),
                radius = dotRadius,
                center = Offset(
                    x = cx + (orbit * cos(angle)).toFloat(),
                    y = cy + (orbit * sin(angle)).toFloat(),
                ),
            )
        }
    }
}

private data class EditorialLine(
    val isBullet: Boolean,
    val content: String,
)

private data class EditorialBlock(
    val lines: List<EditorialLine>,
)

private fun parseEditorialBlocks(rawText: String): List<EditorialBlock> {
    if (rawText.isEmpty()) return emptyList()
    return rawText
        .split("\n\n")
        .mapNotNull { paragraph ->
            val lines = paragraph
                .split("\n")
                .filter { it.isNotEmpty() }
                .map { rawLine ->
                    when {
                        rawLine.startsWith("• ") -> EditorialLine(isBullet = true, content = rawLine.substring(2))
                        rawLine == "•" -> EditorialLine(isBullet = true, content = "")
                        rawLine.startsWith("- ") -> EditorialLine(isBullet = true, content = rawLine.substring(2))
                        else -> EditorialLine(isBullet = false, content = rawLine)
                    }
                }
            if (lines.isEmpty()) null else EditorialBlock(lines)
        }
}

private fun countRenderedEditorialChars(
    content: String,
    isStreamingLastLine: Boolean,
): Int {
    var count = 0
    var i = 0
    while (i < content.length) {
        if (content.startsWith("**", i)) {
            i += 2
            continue
        }
        if (isStreamingLastLine && i == content.lastIndex && content[i] == '*') {
            i++
            continue
        }
        count++
        i++
    }
    return count
}

private fun buildEditorialLineAnnotatedString(
    content: String,
    startGlobalIndex: Int,
    totalRenderedChars: Int,
    isStreaming: Boolean,
    isLastLine: Boolean,
    textColor: Color,
    boldWeight: FontWeight,
    findQuery: String = "",
    startMatchOccurrence: Int = 0,
    activeLocalMatchIndex: Int = -1,
    passiveHighlight: SpanStyle? = null,
    activeHighlight: SpanStyle? = null,
): Triple<AnnotatedString, Int, Int> {
    var inBold = false
    var i = 0
    var emitted = 0
    val rampStartGlobal = (totalRenderedChars - 22).coerceAtLeast(0)
    val baseAnnotated = buildAnnotatedString {
        while (i < content.length) {
            if (content.startsWith("**", i)) {
                inBold = !inBold
                i += 2
                continue
            }
            if (isStreaming && isLastLine && i == content.lastIndex && content[i] == '*') {
                i++
                continue
            }
            val globalIdx = startGlobalIndex + emitted
            if (isStreaming && globalIdx >= rampStartGlobal) {
                val distFromEnd = (totalRenderedChars - 1 - globalIdx).coerceIn(0, 21)
                val t = distFromEnd / 21f
                val alpha = 0.08f + (1f - 0.08f) * t
                pushStyle(
                    SpanStyle(
                        color = textColor.copy(alpha = alpha),
                        fontWeight = if (inBold) boldWeight else null,
                    ),
                )
                append(content[i])
                pop()
                emitted++
                i++
            } else {
                // Batch contiguous chars before the trailing 22-char ramp for low span allocation
                val runStart = i
                var runLen = 0
                while (i < content.length) {
                    if (content.startsWith("**", i)) break
                    if (isStreaming && isLastLine && i == content.lastIndex && content[i] == '*') break
                    if (isStreaming && (startGlobalIndex + emitted + runLen) >= rampStartGlobal) break
                    runLen++
                    i++
                }
                if (runLen > 0) {
                    val segment = content.substring(runStart, runStart + runLen)
                    if (inBold) {
                        pushStyle(SpanStyle(fontWeight = boldWeight))
                        append(segment)
                        pop()
                    } else {
                        append(segment)
                    }
                    emitted += runLen
                }
            }
        }
    }

    val needle = findQuery.trim()
    if (needle.isEmpty() || passiveHighlight == null || activeHighlight == null) {
        return Triple(baseAnnotated, emitted, 0)
    }

    val plain = baseAnnotated.text
    var matchesInLine = 0
    val highlighted = buildAnnotatedString {
        append(baseAnnotated)
        var cursor = 0
        while (cursor < plain.length) {
            val found = plain.indexOf(needle, startIndex = cursor, ignoreCase = true)
            if (found < 0) break
            val occGlobal = startMatchOccurrence + matchesInLine
            addStyle(
                style = if (occGlobal == activeLocalMatchIndex) activeHighlight else passiveHighlight,
                start = found,
                end = found + needle.length,
            )
            matchesInLine++
            cursor = found + needle.length
        }
    }
    return Triple(highlighted, emitted, matchesInLine)
}

private fun containsRichMarkdown(text: String): Boolean {
    if (text.contains("```") || text.contains("`") || text.contains("~~")) return true
    return text.lineSequence().any { raw ->
        val t = raw.trimStart()
        t.startsWith("#") ||
            t.startsWith("> ") ||
            t.startsWith("- [") ||
            t.startsWith("|") ||
            t == "---" ||
            t == "***"
    }
}

@Composable
private fun EditorialAssistantTurn(
    msg: ChatMessage,
    useSerifResponse: Boolean,
    isStreaming: Boolean,
    isLastAssistant: Boolean,
    voiceModeActive: Boolean = false,
    findQuery: String = "",
    activeLocalMatchIndex: Int = -1,
    onOpenThinking: () -> Unit,
    onCopy: (String) -> Unit,
    onShare: () -> Unit,
    onRegenerate: () -> Unit,
    onFeedback: ((Boolean) -> Unit)? = null,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val scope = rememberCoroutineScope()

    val proseStyle = if (useSerifResponse) {
        OpuixTheme.typography.serifBody.copy(
            fontSize = 16.sp,
            lineHeight = 26.sp,
        )
    } else {
        OpuixTheme.typography.bodyMedium.copy(
            fontSize = 16.sp,
            lineHeight = 26.sp,
        )
    }

    var copied by remember(msg.id) { mutableStateOf(false) }
    var isSpeaking by remember(msg.id) { mutableStateOf(false) }
    var reaction by remember(msg.id) { mutableIntStateOf(0) }
    var upFlash by remember(msg.id) { mutableStateOf(false) }
    val upRotation = remember(msg.id) { Animatable(0f) }
    val upOffsetY = remember(msg.id) { Animatable(0f) }
    val downRotation = remember(msg.id) { Animatable(0f) }
    val downOffsetY = remember(msg.id) { Animatable(0f) }
    val refreshRotation = remember(msg.id) { Animatable(0f) }
    var upAnimJob by remember(msg.id) { mutableStateOf<Job?>(null) }
    var downAnimJob by remember(msg.id) { mutableStateOf<Job?>(null) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800L)
            copied = false
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
    ) {
        // Collapsible Thinking Row aligned to x = 20dp above assistant prose
        if (msg.isThinkingPhase || msg.thinkingSummary.isNotBlank()) {
            val canOpenDetails = !msg.isThinkingPhase && msg.thinkingDetails.isNotBlank()
            Row(
                modifier = Modifier
                    .clip(OpuixTheme.shapes.xs)
                    .clickable(enabled = canOpenDetails, onClick = onOpenThinking)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (msg.isThinkingPhase) {
                    ThinkingConstellationIndicator()
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = s.thinkingInProgress,
                        style = OpuixTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
                        color = colors.textSecondary,
                        maxLines = 1,
                    )
                } else {
                    Icon(
                        imageVector = OpuixIcons.History,
                        size = 14.dp,
                        tint = colors.textTertiary,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = msg.thinkingSummary,
                        style = OpuixTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = OpuixIcons.CaretRight,
                    size = 13.dp,
                    tint = colors.textTertiary,
                )
            }
            if (msg.text.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
            }
        }

        // Editorial Serif Streaming Prose (zero block cursor, 22-char leading-edge alpha ramp)
        // Once settled, rich Markdown replies render via OpuixMarkdown with live Find-in-Chat highlights.
        if (msg.text.isNotEmpty()) {
            val useRichMarkdown = remember(msg.text, isStreaming) {
                !isStreaming && containsRichMarkdown(msg.text)
            }
            val passiveHighlight = SpanStyle(
                background = if (colors.isDark) Color(0xFF5C4813) else Color(0xFFFCE8A6),
            )
            val activeHighlight = SpanStyle(
                background = if (colors.isDark) Color(0xFFB8741A) else Color(0xFFF5B942),
                color = if (colors.isDark) Color(0xFFFFFBF2) else Color(0xFF141413),
            )
            val proseContent: @Composable () -> Unit = {
                if (useRichMarkdown) {
                    OpuixMarkdown(
                        markdown = msg.text,
                        useSerif = useSerifResponse,
                        expandSheetWrapLabel = s.codeWrapLongLines,
                        codeTitleSuffix = s.codeSheetTitleSuffix,
                        highlightQuery = findQuery,
                        activeHighlightIndex = activeLocalMatchIndex,
                    )
                } else {
                    val blocks = remember(msg.text) { parseEditorialBlocks(msg.text) }
                    val totalLines = blocks.sumOf { it.lines.size }
                    var totalRenderedChars = 0
                    var seenLine = 0
                    blocks.forEach { block ->
                        block.lines.forEach { line ->
                            seenLine++
                            totalRenderedChars += countRenderedEditorialChars(
                                content = line.content,
                                isStreamingLastLine = isStreaming && seenLine == totalLines,
                            )
                        }
                    }

                    var runningOffset = 0
                    var runningMatchOcc = 0
                    var lineCounter = 0
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        blocks.forEach { block ->
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                block.lines.forEach { line ->
                                    lineCounter++
                                    val isLastLine = lineCounter == totalLines
                                    val (annotated, emittedCount, lineMatches) = buildEditorialLineAnnotatedString(
                                        content = line.content,
                                        startGlobalIndex = runningOffset,
                                        totalRenderedChars = totalRenderedChars,
                                        isStreaming = isStreaming,
                                        isLastLine = isLastLine,
                                        textColor = colors.textPrimary,
                                        boldWeight = OpuixFontWeights.Bold,
                                        findQuery = findQuery,
                                        startMatchOccurrence = runningMatchOcc,
                                        activeLocalMatchIndex = activeLocalMatchIndex,
                                        passiveHighlight = passiveHighlight,
                                        activeHighlight = activeHighlight,
                                    )
                                    runningOffset += emittedCount
                                    runningMatchOcc += lineMatches

                                    if (line.isBullet) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.Top,
                                        ) {
                                            Text(
                                                text = "•",
                                                style = proseStyle,
                                                color = colors.textPrimary,
                                                modifier = Modifier.padding(end = 10.dp),
                                            )
                                            Text(
                                                text = annotated,
                                                style = proseStyle,
                                                color = colors.textPrimary,
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = annotated,
                                            style = proseStyle,
                                            color = colors.textPrimary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (msg.isVoiceTurn) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = OpuixIcons.VoiceWaveform,
                        contentDescription = null,
                        size = 18.dp,
                        tint = colors.accent,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        proseContent()
                    }
                }
            } else {
                proseContent()
            }
        }

        // Completed Action Row (5 icons on earlier turns, 6th RefreshCw ONLY on isLastAssistant)
        val isCompleted = !isStreaming && !msg.isThinkingPhase && msg.text.isNotBlank()
        if (isCompleted) {
            val upSettledColor = if (colors.isDark) Color(0xFFE6E6E4) else Color(0xFF555754)
            val downSettledColor = if (colors.isDark) Color(0xFFE6E6E4) else Color(0xFF575755)
            val upTint by animateColorAsState(
                targetValue = when {
                    upFlash -> Color(0xFFC6613F)
                    reaction == 1 -> upSettledColor
                    else -> colors.textSecondary
                },
                animationSpec = tween(160),
                label = "thumbsUpTint",
            )
            val downTint by animateColorAsState(
                targetValue = if (reaction == -1) downSettledColor else colors.textSecondary,
                animationSpec = tween(160),
                label = "thumbsDownTint",
            )

            Spacer(Modifier.height(20.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                // 1. Copy -> AnimatedCheckmark morph (zero snackbar)
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(OpuixTheme.shapes.circle)
                        .clickable(role = Role.Button) {
                            copied = true
                            onCopy(msg.text.replace("**", ""))
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    AnimatedContent(
                        targetState = copied,
                        transitionSpec = {
                            (
                                scaleIn(
                                    animationSpec = OpuixMotion.springExpressiveFastSpatial(),
                                    initialScale = 0.4f,
                                ) + fadeIn(tween(140))
                                ) togetherWith (
                                scaleOut(
                                    animationSpec = tween(110),
                                    targetScale = 0.4f,
                                ) + fadeOut(tween(100))
                                )
                        },
                        label = "copyCheckMorph",
                    ) { isCopied ->
                        if (isCopied) {
                            AnimatedCheckmark(
                                checked = true,
                                size = 16.dp,
                                strokeWidth = 2.dp,
                                color = Color(0xFF2E7D32),
                                animateOnFirstCompose = true,
                            )
                        } else {
                            Icon(
                                imageVector = OpuixIcons.Copy,
                                contentDescription = s.chatActionCopy,
                                size = 16.dp,
                                tint = colors.textSecondary,
                            )
                        }
                    }
                }

                if (!voiceModeActive) {
                    // 2. Share
                    ChatActionIconButton(
                        icon = OpuixIcons.Share,
                        contentDescription = s.chatActionShare,
                        tint = colors.textSecondary,
                        onClick = onShare,
                    )

                    // 3. Speak
                    ChatActionIconButton(
                        icon = if (isSpeaking) OpuixIcons.Pause else OpuixIcons.Play,
                        contentDescription = if (isSpeaking) s.chatActionPauseSpeak else s.chatActionSpeak,
                        tint = if (isSpeaking) colors.accent else colors.textSecondary,
                        onClick = { isSpeaking = !isSpeaking },
                    )
                }

                // 4. ThumbsUp (3-stage 480ms tilt + lift + terracotta flash -> ThumbsUpFilled)
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(OpuixTheme.shapes.circle)
                        .clickable(role = Role.Button) {
                            upAnimJob?.cancel()
                            if (reaction == 1) {
                                reaction = 0
                                upFlash = false
                                upAnimJob = scope.launch {
                                    upRotation.animateTo(0f, tween(140))
                                    upOffsetY.animateTo(0f, tween(140))
                                }
                            } else {
                                downAnimJob?.cancel()
                                reaction = 1
                                onFeedback?.invoke(true)
                                upAnimJob = scope.launch {
                                    upFlash = false
                                    val lift1 = launch { upOffsetY.animateTo(-2f, tween(140, easing = FastOutSlowInEasing)) }
                                    upRotation.animateTo(-18f, tween(140, easing = FastOutSlowInEasing))
                                    lift1.join()
                                    upFlash = true
                                    val lift2 = launch { upOffsetY.animateTo(-0.5f, tween(170, easing = FastOutSlowInEasing)) }
                                    upRotation.animateTo(6f, tween(170, easing = FastOutSlowInEasing))
                                    lift2.join()
                                    upFlash = false
                                    val settle = launch { upOffsetY.animateTo(0f, tween(170, easing = FastOutSlowInEasing)) }
                                    upRotation.animateTo(0f, tween(170, easing = FastOutSlowInEasing))
                                    settle.join()
                                }
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (reaction == 1) OpuixIcons.ThumbsUpFilled else OpuixIcons.ThumbsUp,
                        contentDescription = s.chatActionLike,
                        size = 16.dp,
                        tint = upTint,
                        modifier = Modifier.graphicsLayer {
                            rotationZ = upRotation.value
                            translationY = upOffsetY.value.dp.toPx()
                        },
                    )
                }

                // 5. ThumbsDown (nod -18° + +2dp downward -> ThumbsDownFilled)
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(OpuixTheme.shapes.circle)
                        .clickable(role = Role.Button) {
                            downAnimJob?.cancel()
                            if (reaction == -1) {
                                reaction = 0
                                downAnimJob = scope.launch {
                                    downRotation.animateTo(0f, tween(140))
                                    downOffsetY.animateTo(0f, tween(140))
                                }
                            } else {
                                upAnimJob?.cancel()
                                upFlash = false
                                reaction = -1
                                onFeedback?.invoke(false)
                                downAnimJob = scope.launch {
                                    val dip = launch { downOffsetY.animateTo(2f, tween(160, easing = FastOutSlowInEasing)) }
                                    downRotation.animateTo(-18f, tween(160, easing = FastOutSlowInEasing))
                                    dip.join()
                                    val settle = launch { downOffsetY.animateTo(0f, tween(200, easing = FastOutSlowInEasing)) }
                                    downRotation.animateTo(0f, tween(200, easing = FastOutSlowInEasing))
                                    settle.join()
                                }
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (reaction == -1) OpuixIcons.ThumbsDownFilled else OpuixIcons.ThumbsDown,
                        contentDescription = s.chatActionDislike,
                        size = 16.dp,
                        tint = downTint,
                        modifier = Modifier.graphicsLayer {
                            rotationZ = downRotation.value
                            translationY = downOffsetY.value.dp.toPx()
                        },
                    )
                }

                // 6. Regenerate (RefreshCw with 360° spin — ONLY on last assistant turn outside live voice)
                if (isLastAssistant && !voiceModeActive) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(OpuixTheme.shapes.circle)
                            .clickable(role = Role.Button) {
                                scope.launch {
                                    refreshRotation.snapTo(0f)
                                    refreshRotation.animateTo(360f, tween(420, easing = FastOutSlowInEasing))
                                }
                                onRegenerate()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = OpuixIcons.RefreshCw,
                            contentDescription = s.chatActionRegenerate,
                            size = 16.dp,
                            tint = colors.textSecondary,
                            modifier = Modifier.graphicsLayer {
                                rotationZ = refreshRotation.value
                            },
                        )
                    }
                }
            }

            if (isLastAssistant && !voiceModeActive) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = s.chatDisclaimer,
                    style = OpuixTheme.typography.caption.copy(
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                    ),
                    color = colors.textTertiary,
                    textAlign = TextAlign.Start,
                )
            }
        }
    }
}

@Composable
private fun ChatActionIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(OpuixTheme.shapes.circle)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            size = 16.dp,
            tint = tint,
        )
    }
}

/**
 * Clean, airy Projects / Exhibition Hub tab:
 * - Large `Projects` title is rendered OUTSIDE the white sheet by `RaisedSheetScaffold`.
 * - Focused directly on the 8 interactive Showcase suites (clean text-led rows, zero green icons).
 */
@Composable
internal fun ProjectsTab(
    padding: PaddingValues,
    scrollState: ScrollState,
    onOpenShowcase: (ShowcaseCategory) -> Unit,
    onOpenComponentPreview: (ShowcaseComponentId) -> Unit,
    onOpenCreateSheet: () -> Unit,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    var browseMode by remember { mutableIntStateOf(0) } // 0 = Categorized Standalone Previews, 1 = 8 Category Suites

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(
                start = 18.dp,
                end = 18.dp,
                top = 18.dp,
                bottom = padding.calculateBottomPadding() + 108.dp,
            ),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 768.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Opuix Component Exhibition Hub
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = s.componentGalleryTitle,
                    style = OpuixTheme.typography.headline,
                    color = colors.textPrimary,
                )
                Text(
                    text = s.componentGallerySubtitle,
                    style = OpuixTheme.typography.bodySmall,
                    color = colors.textTertiary,
                )
            }

            SegmentedControl(
                options = if (s.isZh) listOf("分类专题", "全部组件独立预览") else listOf("Category Suites", "Standalone Previews"),
                selectedIndex = browseMode,
                onSelect = { browseMode = it },
            )

            val sheetGroupShape = remember { RoundedCornerShape(18.dp) }
            val sheetGroupBg = if (colors.isDark) colors.surface else colors.surfaceAlt
            if (browseMode == 0) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = s.exhibitionGroup,
                        style = OpuixTheme.typography.bodySmall.copy(fontWeight = OpuixFontWeights.Medium),
                        color = colors.textTertiary,
                        modifier = Modifier.padding(start = 6.dp),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(sheetGroupShape)
                            .background(sheetGroupBg, sheetGroupShape)
                            .border(0.75.dp, colors.borderSubtle, sheetGroupShape),
                    ) {
                        ShowcaseCategory.entries.forEachIndexed { idx, category ->
                            val count = ShowcaseComponentId.entries.count { it.category == category }
                            SuperArrow(
                                title = s.catTitles[category] ?: category.title,
                                summary = s.catSubtitles[category] ?: category.subtitle,
                                rightText = count.toString(),
                                leadingIcon = null,
                                showChevron = true,
                                position = null,
                                showDivider = idx != ShowcaseCategory.entries.lastIndex,
                                onClick = { onOpenShowcase(category) },
                            )
                        }
                    }
                }

                // Highlighted quick standalone previews for Dialog, Snackbar, Wide Editor & Half-Screen Action Sheet
                val featured = remember {
                    listOf(
                        ShowcaseComponentId.ModalDialog,
                        ShowcaseComponentId.InputDialog,
                        ShowcaseComponentId.Snackbars,
                        ShowcaseComponentId.ExpandingWideTextArea,
                        ShowcaseComponentId.HalfScreenActionSheet,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (s.isZh) "弹窗、Snackbar、宽编辑框与半屏操作栏独立预览" else "Dialogs, Snackbars, Wide Editor & Action Sheet",
                        style = OpuixTheme.typography.bodySmall.copy(fontWeight = OpuixFontWeights.Medium),
                        color = colors.textTertiary,
                        modifier = Modifier.padding(start = 6.dp),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(sheetGroupShape)
                            .background(sheetGroupBg, sheetGroupShape)
                            .border(0.75.dp, colors.borderSubtle, sheetGroupShape),
                    ) {
                        featured.forEachIndexed { idx, comp ->
                            SuperArrow(
                                title = comp.displayTitle(s.isZh),
                                summary = comp.displaySummary(s.isZh),
                                leadingIcon = null,
                                showChevron = true,
                                position = null,
                                showDivider = idx != featured.lastIndex,
                                onClick = { onOpenComponentPreview(comp) },
                            )
                        }
                    }
                }
            } else {
                ShowcaseCategory.entries.forEach { category ->
                    val items = remember(category) {
                        ShowcaseComponentId.entries.filter { it.category == category }
                    }
                    if (items.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = s.catTitles[category] ?: category.title,
                                style = OpuixTheme.typography.bodySmall.copy(fontWeight = OpuixFontWeights.Medium),
                                color = colors.textTertiary,
                                modifier = Modifier.padding(start = 6.dp),
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(sheetGroupShape)
                                    .background(sheetGroupBg, sheetGroupShape)
                                    .border(0.75.dp, colors.borderSubtle, sheetGroupShape),
                            ) {
                                items.forEachIndexed { idx, comp ->
                                    SuperArrow(
                                        title = comp.displayTitle(s.isZh),
                                        summary = comp.displaySummary(s.isZh),
                                        leadingIcon = null,
                                        showChevron = true,
                                        position = null,
                                        showDivider = idx != items.lastIndex,
                                        onClick = { onOpenComponentPreview(comp) },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Button(
                text = s.createNewProject,
                onClick = onOpenCreateSheet,
                variant = ButtonVariant.Secondary,
                fullWidth = true,
                leadingIcon = OpuixIcons.Add,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CodeTab(
    padding: PaddingValues,
    scrollState: ScrollState,
    onOpenSettings: () -> Unit,
    onOpenShowcase: (ShowcaseCategory) -> Unit,
    onToast: (String) -> Unit,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    var selectedLanguage by remember { mutableStateOf<String?>(null) }
    val visibleSnippets = remember(selectedLanguage) {
        if (selectedLanguage == null) {
            SampleCodeShowcaseSnippets
        } else {
            SampleCodeShowcaseSnippets.filter { it.language == selectedLanguage }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(
                start = 18.dp,
                end = 18.dp,
                top = 18.dp,
                bottom = padding.calculateBottomPadding() + 40.dp,
            ),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 728.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
        Card(bordered = true) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OpuixBrandMark(size = 36.dp, contentDescription = s.cdOpuixMark)
                Text(s.buildWithOpuix, style = OpuixTheme.typography.headline, color = colors.textPrimary)
                Text(
                    text = s.buildWithOpuixDesc,
                    style = OpuixTheme.typography.bodySmall,
                    color = colors.textTertiary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        text = s.openSettingsBtn,
                        onClick = onOpenSettings,
                        variant = ButtonVariant.Primary,
                        size = ButtonSize.Compact,
                    )
                    Button(
                        text = s.chipMotionLab,
                        onClick = { onOpenShowcase(ShowcaseCategory.MotionLab) },
                        variant = ButtonVariant.Secondary,
                        size = ButtonSize.Compact,
                    )
                }
            }
        }

        // 9-Language Code Highlighting Showcase
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = s.codeExamplesTitle,
                    style = OpuixTheme.typography.bodyMediumEmphasized,
                    color = colors.textPrimary,
                )
                InlineCode("CodeBlock")
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Chip(
                    label = s.codeFilterAll,
                    selected = selectedLanguage == null,
                    showCheckmarkWhenSelected = true,
                    onClick = { selectedLanguage = null },
                )
                SampleCodeShowcaseSnippets.forEach { snippet ->
                    Chip(
                        label = snippet.label,
                        selected = selectedLanguage == snippet.language,
                        showCheckmarkWhenSelected = true,
                        onClick = { selectedLanguage = snippet.language },
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                visibleSnippets.forEach { snippet ->
                    CodeBlock(
                        code = snippet.code,
                        language = snippet.language,
                        expandable = true,
                        expandSheetWrapLabel = s.codeWrapLongLines,
                        codeTitleSuffix = s.codeSheetTitleSuffix,
                    )
                }
            }
        }

        // Editorial Markdown Formatting Showcase
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = s.codeMarkdownSectionTitle,
                    style = OpuixTheme.typography.bodyMediumEmphasized,
                    color = colors.textPrimary,
                )
                InlineCode("OpuixMarkdown")
            }

            Card(
                bordered = true,
                padding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
            ) {
                OpuixMarkdown(
                    markdown = s.codeMarkdownDemo,
                    useSerif = true,
                    expandSheetWrapLabel = s.codeWrapLongLines,
                    codeTitleSuffix = s.codeSheetTitleSuffix,
                )
            }
        }

        SegmentedCardGroup(title = s.deepDiveLabs) {
            SuperArrow(
                title = s.catTitles[ShowcaseCategory.MotionLab] ?: ShowcaseCategory.MotionLab.title,
                summary = s.catSubtitles[ShowcaseCategory.MotionLab],
                leadingIcon = OpuixIcons.Sparkles,
                showChevron = true,
                position = SegmentedItemPosition.First,
                onClick = { onOpenShowcase(ShowcaseCategory.MotionLab) },
            )
            SuperArrow(
                title = s.catTitles[ShowcaseCategory.TypographySurfaces] ?: ShowcaseCategory.TypographySurfaces.title,
                summary = s.catSubtitles[ShowcaseCategory.TypographySurfaces],
                leadingIcon = OpuixIcons.TextAa,
                showChevron = true,
                position = SegmentedItemPosition.Last,
                onClick = { onOpenShowcase(ShowcaseCategory.TypographySurfaces) },
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(s.verifiedSurfaces, style = OpuixTheme.typography.bodyMediumEmphasized)
            val swatches = listOf(
                "bg" to colors.bg,
                "sheet" to colors.surfaceSheet,
                "card" to colors.surface,
                "pill" to colors.surfacePill,
                "ctrl" to colors.surfaceControl,
                "topBtn" to colors.surfaceTopButton,
                "blue" to colors.interactive,
                "spark" to colors.accent,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                swatches.forEach { (name, color) ->
                    Column(
                        modifier = Modifier.width(74.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 74.dp, height = 38.dp)
                                .clip(OpuixTheme.shapes.xs)
                                .background(color)
                                .border(1.dp, colors.borderSubtle, OpuixTheme.shapes.xs)
                                .clickable { onToast("OpuixTheme.colors.$name") },
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(name, style = OpuixTheme.typography.caption, color = colors.textSecondary)
                    }
                }
            }
        }
        }
    }
}

/**
 * Airy 3-zone editorial Artifacts tab: fanned card wheel + concise intro, unified category/layout
 * strip with curated card preview, and grouped saved artifacts + secondary Icon Catalog entry.
 * Large `Artifacts` title is rendered outside the white sheet via `RaisedSheetScaffold`.
 */
@Composable
internal fun ArtifactsTab(
    padding: PaddingValues,
    listState: LazyListState,
    artifacts: List<ArtifactItem>,
    layoutMode: Int,
    onLayoutModeChange: (Int) -> Unit,
    categoryFilter: Int,
    onCategoryFilterChange: (Int) -> Unit,
    onExploreMediaGallery: () -> Unit,
    onSelectMediaItem: (GalleryMediaSlideItem) -> Unit,
    onOpenArtifact: (String) -> Unit,
    onOpenIconCatalog: () -> Unit,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current

    val heroSlides = remember(s.isZh) {
        SampleMediaSlides.map { it.toOpuixSlide(s.isZh) }
    }
    val visibleLargeCards = remember(categoryFilter) {
        when (categoryFilter) {
            1 -> SampleLargeCards.filter { it.category == GalleryMediaCategory.Visuals }
                .ifEmpty { SampleLargeCards.take(2) }
            2 -> SampleLargeCards.filter {
                it.category == GalleryMediaCategory.Productivity || it.category == GalleryMediaCategory.Data
            }
            else -> SampleLargeCards
        }
    }
    val visibleSmallCards = remember(categoryFilter) {
        when (categoryFilter) {
            1 -> SampleSmallCards.filter { it.category == GalleryMediaCategory.Visuals }
            2 -> SampleSmallCards.filter {
                it.category == GalleryMediaCategory.Productivity || it.category == GalleryMediaCategory.Data
            }
            else -> SampleSmallCards
        }
    }
    val filterLabels = remember(s) {
        listOf(s.artifactsFilterAll, s.artifactsFilterVisuals, s.artifactsFilterProductivityData)
    }
    val previewStripIcons = remember {
        listOf(
            OpuixIcons.Chat,
            OpuixIcons.Folder,
            OpuixIcons.Code,
            OpuixIcons.Artifacts,
            OpuixIcons.Sparkles,
            OpuixIcons.Snowflake,
            OpuixIcons.SettingsGear,
        )
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(
            top = 6.dp,
            bottom = padding.calculateBottomPadding() + 44.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        // Zone 1 — Airy editorial hero (fan wheel + single title/subtitle + compact CTA)
        item(key = "media_hero") {
            Column(
                modifier = Modifier
                    .widthIn(max = 768.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OpuixFanCardCarousel(
                    slides = heroSlides,
                    modifier = Modifier.fillMaxWidth(),
                    cardSize = 196.dp,
                    showCaption = false,
                    showIndicator = true,
                    onSlideClick = { slide ->
                        findSampleMediaById(slide.id)?.let(onSelectMediaItem)
                    },
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = s.artifactsHeroTitle,
                        style = OpuixTheme.typography.headline.copy(
                            fontSize = 20.sp,
                            fontWeight = OpuixFontWeights.SemiBold,
                        ),
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = s.artifactsHeroSubtitle,
                        modifier = Modifier.widthIn(max = 316.dp),
                        style = OpuixTheme.typography.bodySmall,
                        color = colors.textTertiary,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                    Button(
                        text = s.artifactsExploreBtn,
                        onClick = onExploreMediaGallery,
                        variant = ButtonVariant.Primary,
                        size = ButtonSize.Compact,
                    )
                }
            }
        }

        // Zone 2 — Unified category & layout bar + curated cards
        item(key = "media_cards") {
            Column(
                modifier = Modifier
                    .widthIn(max = 768.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        filterLabels.forEachIndexed { idx, label ->
                            Chip(
                                label = label,
                                selected = categoryFilter == idx,
                                showCheckmarkWhenSelected = false,
                                onClick = { onCategoryFilterChange(idx) },
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Row(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(OpuixTheme.shapes.pill)
                            .background(colors.surfaceAlt)
                            .border(0.75.dp, colors.borderSubtle, OpuixTheme.shapes.pill)
                            .padding(2.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        listOf(
                            0 to OpuixIcons.Layers,
                            1 to OpuixIcons.Apps,
                        ).forEach { (mode, icon) ->
                            val selected = layoutMode.coerceIn(0, 1) == mode
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) colors.surface else Color.Transparent)
                                    .then(
                                        if (selected) Modifier.border(0.75.dp, colors.borderSubtle, CircleShape)
                                        else Modifier
                                    )
                                    .clickable(
                                        role = Role.Tab,
                                        onClick = { onLayoutModeChange(mode) },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = icon,
                                    size = 16.dp,
                                    tint = if (selected) colors.textPrimary else colors.textTertiary,
                                )
                            }
                        }
                    }
                }

                if (layoutMode == 0) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        visibleLargeCards.take(2).forEach { card ->
                            OpuixLargeMediaCard(
                                title = card.displayTitle(s.isZh),
                                subtitle = card.displaySubtitle(s.isZh),
                                preset = card.preset,
                                modifier = Modifier.fillMaxWidth(),
                                badge = card.displayBadge(s.isZh),
                                metaText = card.displayMeta(s.isZh),
                                leadingIcon = card.icon,
                                bannerHeight = 152.dp,
                                onClick = { onSelectMediaItem(card) },
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        visibleSmallCards.take(4).chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                pair.forEach { card ->
                                    OpuixSmallMediaCard(
                                        title = card.displayTitle(s.isZh),
                                        subtitle = card.displaySubtitle(s.isZh),
                                        preset = card.preset,
                                        modifier = Modifier.weight(1f),
                                        icon = card.icon,
                                        thumbnailHeight = 98.dp,
                                        onClick = { onSelectMediaItem(card) },
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier
                            .clip(OpuixTheme.shapes.pill)
                            .clickable(onClick = onExploreMediaGallery)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = s.artifactsSeeAll,
                            style = OpuixTheme.typography.bodySmall.copy(fontWeight = OpuixFontWeights.Emphasized),
                            color = colors.interactive,
                        )
                        Icon(
                            imageVector = OpuixIcons.ChevronRight,
                            size = 14.dp,
                            tint = colors.interactive,
                        )
                    }
                }
            }
        }

        // Zone 3 — Saved Artifacts & compact Icon Catalog entry
        item(key = "saved") {
            Box(
                modifier = Modifier
                    .widthIn(max = 768.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
            ) {
                SegmentedCardGroup(title = "${s.savedArtifactsGroup} (${artifacts.size})") {
                    artifacts.forEachIndexed { idx, artifact ->
                        val pos = when {
                            artifacts.size == 1 -> SegmentedItemPosition.Single
                            idx == 0 -> SegmentedItemPosition.First
                            idx == artifacts.lastIndex -> SegmentedItemPosition.Last
                            else -> SegmentedItemPosition.Middle
                        }
                        SuperArrow(
                            title = artifact.displayTitle(s.isZh),
                            summary = "${artifact.displayKind(s.isZh)} · ${artifact.displaySummary(s.isZh)}",
                            leadingIcon = if (artifact.language == "json") OpuixIcons.File else OpuixIcons.Artifacts,
                            showChevron = true,
                            position = pos,
                            onClick = { onOpenArtifact(artifact.id) },
                        )
                    }
                }
            }
        }

        item(key = "icon_catalog_entry") {
            Box(
                modifier = Modifier
                    .widthIn(max = 768.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
            ) {
                SegmentedCardGroup(title = s.iconCatalogPrefix) {
                    SuperArrow(
                        title = s.iconCatalogPrefix,
                        summary = s.aboutIconsSummary,
                        leadingIcon = OpuixIcons.Apps,
                        rightText = "${OpuixIcons.AllCatalog.size}",
                        showChevron = true,
                        position = SegmentedItemPosition.First,
                        onClick = onOpenIconCatalog,
                    )
                    val stripShape = RoundedCornerShape(
                        topStart = 2.dp,
                        topEnd = 2.dp,
                        bottomStart = 18.dp,
                        bottomEnd = 18.dp,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(stripShape)
                            .background(colors.surface)
                            .border(0.75.dp, colors.borderSubtle, stripShape)
                            .clickable(onClick = onOpenIconCatalog)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        previewStripIcons.forEach { glyph ->
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(OpuixTheme.shapes.xs)
                                    .background(colors.surfaceAlt),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = glyph,
                                    size = 18.dp,
                                    tint = colors.textPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun IconCatalogPage(
    onBack: () -> Unit,
    onSelectIcon: (String, ImageVector) -> Unit,
    snackbarState: SnackbarHostState,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val (collapseProgress, nestedScrollConnection) = rememberCollapsingHeaderState()
    var iconFilter by remember { mutableStateOf("") }
    val filteredIcons = remember(iconFilter) {
        val q = iconFilter.trim().lowercase()
        if (q.isEmpty()) OpuixIcons.AllCatalog
        else OpuixIcons.AllCatalog.filter { (name, _) -> name.lowercase().contains(q) }
    }
    val iconRows = remember(filteredIcons) {
        filteredIcons.chunked(4)
    }

    Scaffold(
        modifier = Modifier.nestedScroll(nestedScrollConnection),
        backgroundColor = colors.bg,
        contentHorizontalPadding = 0.dp,
        topBar = {
            ChromeTopBar(
                title = s.iconCatalogPrefix,
                largeTitle = true,
                collapseProgress = collapseProgress,
                navigationIcon = OpuixIcons.ArrowBack,
                navigationDescription = s.cdGoBack,
                onNavigationClick = onBack,
            )
        },
        snackbarHost = { SnackbarHost(state = snackbarState) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(
                top = 8.dp,
                bottom = 44.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "catalog_filter") {
                Column(
                    modifier = Modifier
                        .widthIn(max = 768.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${filteredIcons.size} / ${OpuixIcons.AllCatalog.size}",
                            style = OpuixTheme.typography.bodySmall,
                            color = colors.textTertiary,
                        )
                        if (iconFilter.isNotEmpty()) {
                            Text(
                                text = s.resetFilter,
                                style = OpuixTheme.typography.bodySmall.copy(fontWeight = OpuixFontWeights.Emphasized),
                                color = colors.interactive,
                                modifier = Modifier.clickable { iconFilter = "" },
                            )
                        }
                    }
                    TextField(
                        value = iconFilter,
                        onValueChange = { iconFilter = it },
                        placeholder = s.iconFilterPlaceholder,
                        leadingIcon = OpuixIcons.Search,
                        clearable = true,
                    )
                }
            }
            items(
                items = iconRows,
                key = { row -> row.first().first },
            ) { rowItems ->
                Row(
                    modifier = Modifier
                        .widthIn(max = 768.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowItems.forEach { (name, icon) ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(OpuixTheme.shapes.xs)
                                .background(colors.surface)
                                .border(0.75.dp, colors.borderSubtle, OpuixTheme.shapes.xs)
                                .clickable { onSelectIcon(name, icon) }
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(icon, size = 22.dp, tint = colors.textPrimary)
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = name,
                                style = OpuixTheme.typography.caption.copy(fontSize = 9.sp),
                                color = colors.textTertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    repeat(4 - rowItems.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
            item(key = "catalog_nav_spacer") {
                Spacer(Modifier.navigationBarsPadding())
            }
        }
    }
}

@Composable
internal fun ProjectDetailPage(
    project: ProjectItem,
    onBack: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleActive: () -> Unit,
    onOpenShowcase: (ShowcaseCategory) -> Unit,
    onShowToast: (String) -> Unit,
    snackbarState: SnackbarHostState,
    onSaveInstructions: (String) -> Unit = {},
    onAddTextContent: () -> Unit = {},
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val tagText = project.displayTag(s.isZh)
    var instructionsDialogOpen by remember { mutableStateOf(false) }
    var instructionsDraft by remember(project.id, project.instructions) { mutableStateOf(project.instructions) }
    val tileShape = remember { RoundedCornerShape(18.dp) }

    Scaffold(
        backgroundColor = colors.bg,
        contentHorizontalPadding = OpuixTheme.spacing.settingsHorizontal,
        topBar = {
            ChromeTopBar(
                title = project.displayName(s.isZh),
                largeTitle = false,
                navigationIcon = OpuixIcons.ArrowBack,
                navigationDescription = s.cdGoBack,
                onNavigationClick = onBack,
                actions = listOf(
                    ConnectedIconButtonAction(
                        icon = if (project.pinned) OpuixIcons.PinFilled else OpuixIcons.Pin,
                        contentDescription = if (project.pinned) s.cdUnpin else s.cdPin,
                        active = project.pinned,
                        onClick = onTogglePin,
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
                .padding(bottom = 36.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 728.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // 3-Tile Project Quick Row: [ Instructions | Files | Memory ]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ProjectQuickTile(
                        icon = OpuixIcons.Scroll,
                        title = s.projectInstructions,
                        subtitle = project.instructions.ifBlank { s.chatActionEdit },
                        shape = tileShape,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            instructionsDraft = project.instructions
                            instructionsDialogOpen = true
                        },
                    )
                    ProjectQuickTile(
                        icon = OpuixIcons.File,
                        title = s.projectFiles,
                        subtitle = "${project.filesCount} ${s.filesUnit}",
                        shape = tileShape,
                        modifier = Modifier.weight(1f),
                        onClick = onAddTextContent,
                    )
                    ProjectQuickTile(
                        icon = OpuixIcons.Brain,
                        title = s.projectMemory,
                        subtitle = if (project.active) s.activeTag else s.pausedTag,
                        shape = tileShape,
                        modifier = Modifier.weight(1f),
                        onClick = { onShowToast(s.projectMemoryHint) },
                    )
                }

                Card(bordered = true) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Tag(tagText, tone = project.tone)
                        if (project.pinned) Tag(s.pinnedTag, tone = StatusTone.Accent)
                        val stateLabel = if (project.active) s.activeTag else s.pausedTag
                        val rawState = if (project.active) "ACTIVE" else "PAUSED"
                        if (!project.tag.equals(rawState, ignoreCase = true) && !tagText.equals(stateLabel, ignoreCase = true)) {
                            Tag(
                                stateLabel,
                                tone = if (project.active) StatusTone.Success else StatusTone.Neutral,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(project.displaySummary(s.isZh), style = OpuixTheme.typography.bodyMedium, color = colors.textPrimary)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "${project.displayUpdated(s.isZh)} · ${project.filesCount} ${s.filesUnit}",
                        style = OpuixTheme.typography.bodySmall,
                        color = colors.textTertiary,
                    )
                }

                SegmentedCardGroup(title = s.workspaceControls) {
                    SuperSwitch(
                        title = s.pinToTop,
                        summary = s.pinToTopSummary,
                        checked = project.pinned,
                        onCheckedChange = { onTogglePin() },
                        position = SegmentedItemPosition.First,
                    )
                    SuperSwitch(
                        title = s.activeStatus,
                        summary = s.activeStatusSummary,
                        checked = project.active,
                        onCheckedChange = { onToggleActive() },
                        position = SegmentedItemPosition.Last,
                    )
                }

                SegmentedCardGroup(title = s.relatedExhibition) {
                    SuperArrow(
                        title = s.catTitles[ShowcaseCategory.NavigationChrome] ?: ShowcaseCategory.NavigationChrome.title,
                        leadingIcon = OpuixIcons.Layers,
                        showChevron = true,
                        position = SegmentedItemPosition.First,
                        onClick = { onOpenShowcase(ShowcaseCategory.NavigationChrome) },
                    )
                    SuperArrow(
                        title = s.catTitles[ShowcaseCategory.MotionLab] ?: ShowcaseCategory.MotionLab.title,
                        leadingIcon = OpuixIcons.Sparkles,
                        showChevron = true,
                        position = SegmentedItemPosition.Last,
                        onClick = { onOpenShowcase(ShowcaseCategory.MotionLab) },
                    )
                }

                Button(
                    text = s.copyWorkspaceRef,
                    onClick = { onShowToast("${s.copiedSnippetPrefix} ${project.id}") },
                    variant = ButtonVariant.Secondary,
                    fullWidth = true,
                )
            }
        }
    }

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
            onSaveInstructions(instructionsDraft.trim())
            onShowToast(s.projectInstructionsSavedToast)
        },
    )
}

@Composable
private fun ProjectQuickTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    shape: RoundedCornerShape,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = OpuixTheme.colors
    Column(
        modifier = modifier
            .heightIn(min = 94.dp)
            .clip(shape)
            .background(colors.surface, shape)
            .border(0.75.dp, colors.borderSubtle, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            size = 20.dp,
            tint = colors.textPrimary,
        )
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = OpuixTheme.typography.bodySmall.copy(
                    fontSize = 13.5.sp,
                    fontWeight = OpuixFontWeights.SemiBold,
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = OpuixTheme.typography.caption,
                color = colors.textTertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Full-height `"Add text content"` IME-adaptive editor:
 * - Top bar: `[ 48dp Close circle | 19sp SemiBold title | "Save" stadium pill ]`
 * - `26dp`-top-rounded `surfaceSheet` containing single-line `"Document title"` field and
 *   `OpuixExpandingTextArea(weight(1f))` whose bottom border tracks the rising/falling IME 1:1
 *   with exact `16dp` clearance above the keyboard / gesture bar.
 */
@Composable
internal fun AddTextContentPage(
    onBack: () -> Unit,
    onSave: (title: String, content: String) -> Unit,
    initialTitle: String = "",
    initialContent: String = "",
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    var titleText by remember { mutableStateOf(initialTitle) }
    var contentText by remember { mutableStateOf(initialContent) }
    val canSave = titleText.isNotBlank() || contentText.isNotBlank()
    val sheetShape = remember { RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp) }

    val imeBottom = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val adaptiveBottomPadding = maxOf(imeBottom, navBottom) + 16.dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding(),
    ) {
        // Top App Bar: [ 48dp × Close | "Add text content" 19sp SemiBold | "Save" stadium pill ]
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircularIconButton(
                icon = OpuixIcons.Close,
                contentDescription = s.closeBtn,
                onClick = onBack,
                backgroundColor = colors.surfaceTopButton,
                iconTint = colors.textPrimary,
                modifier = Modifier.size(48.dp),
            )
            Text(
                text = s.addTextContentTitle,
                style = OpuixTheme.typography.headline.copy(
                    fontSize = 19.sp,
                    fontWeight = OpuixFontWeights.SemiBold,
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp),
            )
            Box(
                modifier = Modifier
                    .height(42.dp)
                    .clip(OpuixTheme.shapes.pill)
                    .background(
                        if (canSave) colors.surfaceInverse else colors.surfaceControl,
                        OpuixTheme.shapes.pill,
                    )
                    .clickable(enabled = canSave, role = Role.Button) {
                        onSave(titleText.trim(), contentText.trim())
                    }
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = s.saveBtn,
                    style = OpuixTheme.typography.button.copy(fontSize = 14.5.sp),
                    color = if (canSave) colors.textOnInverse else colors.textTertiary,
                    maxLines = 1,
                )
            }
        }

        // 26dp-top-rounded IME-adaptive surfaceSheet
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(sheetShape)
                .background(colors.surfaceSheet, sheetShape)
                .border(0.75.dp, colors.sheetTopHairline, sheetShape),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 728.dp)
                    .fillMaxSize()
                    .padding(
                        start = 20.dp,
                        end = 20.dp,
                        top = 24.dp,
                        bottom = adaptiveBottomPadding,
                    ),
            ) {
                Text(
                    text = s.documentTitleLabel,
                    style = OpuixTheme.typography.bodySmall.copy(
                        fontSize = 14.sp,
                        fontWeight = OpuixFontWeights.Medium,
                    ),
                    color = colors.textPrimary,
                )
                Spacer(Modifier.height(8.dp))
                TextField(
                    value = titleText,
                    onValueChange = { titleText = it },
                    placeholder = s.documentTitlePlaceholder,
                    singleLine = true,
                    clearable = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(20.dp))
                Text(
                    text = s.contentLabel,
                    style = OpuixTheme.typography.bodySmall.copy(
                        fontSize = 14.sp,
                        fontWeight = OpuixFontWeights.Medium,
                    ),
                    color = colors.textPrimary,
                )
                Spacer(Modifier.height(8.dp))
                OpuixExpandingTextArea(
                    value = contentText,
                    onValueChange = { contentText = it },
                    placeholder = s.contentPlaceholder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
            }
        }
    }
}

@Composable
internal fun ArtifactDetailPage(
    artifact: ArtifactItem,
    onBack: () -> Unit,
    onShowToast: (String) -> Unit,
    snackbarState: SnackbarHostState,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    Scaffold(
        backgroundColor = colors.bg,
        contentHorizontalPadding = OpuixTheme.spacing.settingsHorizontal,
        topBar = {
            ChromeTopBar(
                title = artifact.displayTitle(s.isZh),
                largeTitle = false,
                navigationIcon = OpuixIcons.ArrowBack,
                navigationDescription = s.cdGoBack,
                onNavigationClick = onBack,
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
                .padding(bottom = 36.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 728.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Card(bordered = true) {
                    Tag(artifact.displayKind(s.isZh), tone = StatusTone.Info)
                    Spacer(Modifier.height(8.dp))
                    Text(artifact.displaySummary(s.isZh), style = OpuixTheme.typography.bodyMedium, color = colors.textPrimary)
                }
                CodeBlock(
                    code = artifact.code,
                    language = artifact.language,
                    expandable = true,
                    expandSheetWrapLabel = s.codeWrapLongLines,
                    codeTitleSuffix = s.codeSheetTitleSuffix,
                )
            }
        }
    }
}
