package com.nl8526.opuix.gallery

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.zIndex
import com.nl8526.opuix.components.CircularIconButton
import com.nl8526.opuix.components.Icon
import com.nl8526.opuix.components.Text
import com.nl8526.opuix.icons.OpuixIcons
import com.nl8526.opuix.theme.OpuixFontWeights
import com.nl8526.opuix.theme.OpuixMotion
import com.nl8526.opuix.theme.OpuixTheme
import kotlin.math.abs
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * In-place Home search content rendered directly inside the stationary raised sheet.
 * Minimalist borderless list: zero filter chips, zero segmented cards, zero row dividers.
 */
@Composable
internal fun GallerySearchSheetContent(
    query: String,
    onQueryChange: (String) -> Unit,
    recents: List<DrawerRecentItem>,
    allItems: List<SearchResultItem>,
    onSelectRecent: (DrawerRecentItem) -> Unit,
    onSelectItem: (SearchResultItem) -> Unit,
    onClose: () -> Unit,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val normalizedQuery = query.trim().lowercase()

    val visibleRecents = remember(recents, normalizedQuery, s.isZh) {
        val activeRecents = recents.filter { !it.archived }
        if (normalizedQuery.isEmpty()) {
            activeRecents
        } else {
            activeRecents.filter {
                it.titleZh.lowercase().contains(normalizedQuery) ||
                    it.titleEn.lowercase().contains(normalizedQuery)
            }
        }
    }

    val filteredItems = remember(allItems, normalizedQuery) {
        if (normalizedQuery.isEmpty()) {
            emptyList()
        } else {
            allItems.filter { item ->
                item.title.lowercase().contains(normalizedQuery) ||
                    item.subtitle.lowercase().contains(normalizedQuery) ||
                    item.group.lowercase().contains(normalizedQuery) ||
                    item.keywords.lowercase().contains(normalizedQuery)
            }
        }
    }

    val groupedItems = remember(filteredItems) {
        filteredItems.groupBy { it.group }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .navigationBarsPadding(),
    ) {
        if (normalizedQuery.isEmpty()) {
            item(key = "recents-header-empty") {
                Text(
                    text = s.searchRecentsHeader,
                    style = OpuixTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        fontWeight = OpuixFontWeights.Medium,
                    ),
                    color = colors.textSecondary,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp).padding(top = 8.dp),
                )
            }
            itemsIndexed(
                items = visibleRecents,
                key = { _, r -> "empty-recent-${r.id}" },
            ) { idx, recent ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clickable { onSelectRecent(recent) }
                        .padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = OpuixIcons.Chat,
                        size = 18.dp,
                        tint = colors.textSecondary,
                    )
                    Spacer(Modifier.width(20.dp))
                    Text(
                        text = recent.displayTitle(s.isZh),
                        style = OpuixTheme.typography.bodyMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = OpuixFontWeights.Regular,
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (idx == 0) {
                        Spacer(Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(OpuixTheme.shapes.circle)
                                .background(Color(0xFF267ADC)),
                        )
                    }
                }
            }
        } else if (visibleRecents.isEmpty() && groupedItems.isEmpty()) {
            item(key = "search-no-match") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 56.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(OpuixIcons.Search, size = 26.dp, tint = colors.textTertiary)
                    Text(
                        text = "${s.searchNoMatches} “${query.trim()}”",
                        style = OpuixTheme.typography.bodyMediumEmphasized,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = s.searchHint,
                        style = OpuixTheme.typography.bodySmall,
                        color = colors.textTertiary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            if (visibleRecents.isNotEmpty()) {
                item(key = "recents-header-filtered") {
                    Text(
                        text = s.searchRecentsHeader,
                        style = OpuixTheme.typography.bodySmall.copy(
                            fontSize = 13.sp,
                            fontWeight = OpuixFontWeights.Medium,
                        ),
                        color = colors.textSecondary,
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 14.dp, bottom = 6.dp),
                    )
                }
                items(
                    items = visibleRecents,
                    key = { r -> "filtered-recent-${r.id}" },
                ) { recent ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clickable { onSelectRecent(recent) }
                            .padding(horizontal = 24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = OpuixIcons.Chat,
                            size = 18.dp,
                            tint = colors.textSecondary,
                        )
                        Spacer(Modifier.width(20.dp))
                        Text(
                            text = recent.displayTitle(s.isZh),
                            style = OpuixTheme.typography.bodyMedium.copy(
                                fontSize = 15.sp,
                                fontWeight = OpuixFontWeights.Regular,
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            groupedItems.forEach { (groupTitle, items) ->
                item(key = "group-$groupTitle") {
                    Text(
                        text = groupTitle,
                        style = OpuixTheme.typography.bodySmall.copy(
                            fontSize = 13.sp,
                            fontWeight = OpuixFontWeights.Medium,
                        ),
                        color = colors.textSecondary,
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 14.dp, bottom = 6.dp),
                    )
                }
                items(
                    items = items,
                    key = { item -> "res-${item.id}" },
                ) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clickable { onSelectItem(item) }
                            .padding(horizontal = 24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = item.icon,
                            size = 18.dp,
                            tint = colors.textSecondary,
                        )
                        Spacer(Modifier.width(20.dp))
                        Text(
                            text = item.title,
                            style = OpuixTheme.typography.bodyMedium.copy(
                                fontSize = 15.sp,
                                fontWeight = OpuixFontWeights.Regular,
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
        item(key = "search-bottom-spacer") {
            Spacer(Modifier.height(24.dp))
        }
    }
}

/**
 * Bottom-anchored in-place Drawer Search overlay:
 * - Full-screen `#EFEFEF` / `#0B0B0B` overlay
 * - Live-filtered chat-bubble-iconed Recents list above
 * - Soft bottom fade gradient into floating dock
 * - Bottom dock `[ 48dp Filter ≡ | 48dp 🔍 Search pill | 48dp × Close ]` riding cleanly above IME
 */
@Composable
internal fun DrawerSearchOverlay(
    query: String,
    onQueryChange: (String) -> Unit,
    recentItems: List<DrawerRecentItem>,
    onPickRecent: (DrawerRecentItem) -> Unit,
    onClose: () -> Unit,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val focusRequester = remember { FocusRequester() }
    var filterPinnedOnly by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        try {
            focusRequester.requestFocus()
        } catch (_: Throwable) {
        }
    }

    val filtered = remember(recentItems, query, filterPinnedOnly, s.isZh) {
        val q = query.trim().lowercase()
        val base = if (filterPinnedOnly) recentItems.filter { it.pinned } else recentItems
        if (q.isEmpty()) base
        else base.filter {
            it.titleZh.lowercase().contains(q) || it.titleEn.lowercase().contains(q)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .imePadding()
            .navigationBarsPadding(),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            item(key = "drawer-search-header") {
                Text(
                    text = if (filterPinnedOnly) "${s.drawerRecents} · ${s.drawerFilterPinned}" else s.drawerRecents,
                    style = OpuixTheme.typography.bodySmall,
                    color = colors.textTertiary,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                )
            }
            if (filtered.isEmpty()) {
                item(key = "drawer-search-empty") {
                    Text(
                        text = if (query.isBlank()) s.drawerEmptyFiltered else "${s.searchNoMatches} “${query.trim()}”",
                        style = OpuixTheme.typography.bodyMedium,
                        color = colors.textTertiary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 16.dp),
                    )
                }
            } else {
                items(
                    items = filtered,
                    key = { it.id },
                ) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(OpuixTheme.shapes.xs)
                            .clickable { onPickRecent(item) }
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Icon(OpuixIcons.Chat, size = 19.dp, tint = colors.textSecondary)
                        Text(
                            text = item.displayTitle(s.isZh),
                            style = OpuixTheme.typography.bodyLarge.copy(fontSize = OpuixTheme.typography.bodyMedium.fontSize),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            item(key = "drawer-search-bottom-spacer") {
                Spacer(Modifier.height(92.dp))
            }
        }

        // Soft bottom fade gradient into floating dock
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(96.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(colors.bg.copy(alpha = 0f), colors.bg.copy(alpha = 0.92f), colors.bg),
                    ),
                ),
        )

        // Bottom floating dock: [ 48dp Filter | 48dp 🔍 Search pill | 48dp × Close ]
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CircularIconButton(
                icon = OpuixIcons.FilterLines,
                contentDescription = s.cdFilterRecents,
                onClick = { filterPinnedOnly = !filterPinnedOnly },
                backgroundColor = colors.surface,
                iconTint = if (filterPinnedOnly) colors.interactive else colors.textPrimary,
                modifier = Modifier.size(48.dp),
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .shadow(if (colors.isDark) 2.dp else 6.dp, OpuixTheme.shapes.pill, ambientColor = colors.shadow, spotColor = colors.shadow)
                    .clip(OpuixTheme.shapes.pill)
                    .background(colors.surface, OpuixTheme.shapes.pill)
                    .border(1.dp, if (colors.isDark) colors.borderSubtle else Color.Transparent, OpuixTheme.shapes.pill)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(OpuixIcons.Search, size = 18.dp, tint = colors.textTertiary)
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = OpuixTheme.typography.bodyMedium.copy(color = colors.textPrimary),
                        cursorBrush = SolidColor(colors.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                        decorationBox = { inner ->
                            if (query.isEmpty()) {
                                Text(
                                    text = s.drawerSearchPlaceholder,
                                    style = OpuixTheme.typography.bodyMedium,
                                    color = colors.textTertiary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            inner()
                        },
                    )
                }
                if (query.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(OpuixTheme.shapes.circle)
                            .background(colors.surfaceControl)
                            .clickable(role = Role.Button) { onQueryChange("") },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(OpuixIcons.Close, contentDescription = s.searchClear, size = 12.dp, tint = colors.textSecondary)
                    }
                }
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(OpuixTheme.shapes.circle)
                    .background(colors.surfaceInverse, OpuixTheme.shapes.circle)
                    .clickable(role = Role.Button, onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = OpuixIcons.Close,
                    contentDescription = s.closeBtn,
                    size = 20.dp,
                    tint = colors.textOnInverse,
                )
            }
        }
    }
}

/**
 * Full-screen Recents view with exact two-layer `"Recents" -> "Search recents"` upward trajectory glide:
 * - Top bar: `[ 48dp ArrowBack | 48dp Search pill (Layer B clipped suffix) | 48dp FilterLines ]`
 * - `FilterLines` collapses width smoothly (`100ms`) on search focus so the Search Pill expands to `16dp` from edge
 * - Layer A (`32sp` Bold `"Recents"`) glides diagonally from `(18dp, headerTop)` toward `"Search "` suffix,
 *   scaling `1.0f -> 0.56f` and fading out across `p ∈ [0.50f, 0.78f]`
 * - Layer B (clipped `"recents"` suffix) glides upward `+10dp -> 0dp` and fades `0f -> 1f` across `p ∈ [0.62f, 1.00f]`
 * - Driven 1:1 by `42dp` NestedScrollConnection (140ms snap on release) AND automatic `210ms` collapse on focus/IME
 */
@Composable
internal fun RecentsFullScreenView(
    query: String,
    onQueryChange: (String) -> Unit,
    recents: List<DrawerRecentItem>,
    activeRecentId: String?,
    recentFilter: DrawerRecentFilter,
    onSelectFilter: (DrawerRecentFilter) -> Unit,
    autoFocusSearch: Boolean,
    onBack: () -> Unit,
    onSelectRecent: (DrawerRecentItem) -> Unit,
    onNewChat: () -> Unit,
    bottomInsetPadding: Dp = 0.dp,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    val listScrollState = rememberScrollState()

    var isSearchFocused by remember { mutableStateOf(false) }
    var filterMenuOpen by remember { mutableStateOf(false) }
    val currentQuery by rememberUpdatedState(query)
    val currentIsFocused by rememberUpdatedState(isSearchFocused)

    val collapseAnim = remember { Animatable(if (autoFocusSearch) 1f else 0f) }
    val collapseProgress = collapseAnim.value.coerceIn(0f, 1f)
    val collapseHeightPx = with(density) { 42.dp.toPx() }

    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    var headerCenterLeftInRoot by remember { mutableStateOf(Offset.Zero) }
    var suffixCenterLeftInRoot by remember { mutableStateOf(Offset.Zero) }
    var headerTextHeightPx by remember { mutableFloatStateOf(0f) }

    val filterPresence by animateFloatAsState(
        targetValue = if (isSearchFocused) 0f else 1f,
        animationSpec = tween(100, easing = OpuixMotion.EaseOut),
        label = "recentsFilterCollapse",
    )

    LaunchedEffect(autoFocusSearch) {
        if (autoFocusSearch) {
            launch {
                collapseAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(210, easing = OpuixMotion.EaseEmphasizedDecelerate),
                )
            }
            delay(40L)
            try {
                focusRequester.requestFocus()
                keyboardController?.show()
            } catch (_: Throwable) {
            }
        }
    }

    LaunchedEffect(isSearchFocused) {
        if (isSearchFocused) {
            filterMenuOpen = false
            collapseAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(210, easing = OpuixMotion.EaseEmphasizedDecelerate),
            )
        } else if (listScrollState.value == 0 && currentQuery.isEmpty() && collapseAnim.value > 0.01f) {
            collapseAnim.animateTo(
                targetValue = 0f,
                animationSpec = tween(220, easing = OpuixMotion.EaseEmphasizedDecelerate),
            )
        }
    }

    val nestedScrollConnection = remember(listScrollState, collapseHeightPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (currentIsFocused && abs(available.y) > 0.5f) {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                }
                val dy = available.y
                if (dy < 0f && collapseAnim.value < 1f) {
                    val remainingPx = (1f - collapseAnim.value) * collapseHeightPx
                    val consumedY = maxOf(dy, -remainingPx)
                    val nextP = (collapseAnim.value - consumedY / collapseHeightPx).coerceIn(0f, 1f)
                    scope.launch { collapseAnim.snapTo(nextP) }
                    return Offset(0f, consumedY)
                }
                if (dy > 0f && listScrollState.value == 0 && !currentIsFocused && currentQuery.isEmpty() && collapseAnim.value > 0f) {
                    val remainingPx = collapseAnim.value * collapseHeightPx
                    val consumedY = minOf(dy, remainingPx)
                    val nextP = (collapseAnim.value - consumedY / collapseHeightPx).coerceIn(0f, 1f)
                    scope.launch { collapseAnim.snapTo(nextP) }
                    return Offset(0f, consumedY)
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (!currentIsFocused && collapseAnim.value in 0.01f..0.99f) {
                    val target = if (collapseAnim.value >= 0.45f) 1f else 0f
                    collapseAnim.animateTo(
                        targetValue = target,
                        animationSpec = tween(140, easing = OpuixMotion.EaseOut),
                    )
                }
                return Velocity.Zero
            }
        }
    }

    val filteredRecents = remember(recents, recentFilter, query, s.isZh) {
        val base = when (recentFilter) {
            DrawerRecentFilter.All -> recents.filter { !it.archived }
            DrawerRecentFilter.Pinned -> recents.filter { it.pinned && !it.archived }
            DrawerRecentFilter.Working -> recents.filter { it.working && !it.archived }
            DrawerRecentFilter.NeedsInput -> recents.filter { it.needsInput && !it.archived }
            DrawerRecentFilter.Archived -> recents.filter { it.archived }
        }
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            base
        } else {
            base.filter {
                it.titleZh.lowercase().contains(q) || it.titleEn.lowercase().contains(q)
            }
        }
    }

    val dismissKeyboard: () -> Unit = {
        focusManager.clearFocus()
        keyboardController?.hide()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .imePadding()
            .onGloballyPositioned { rootOrigin = it.positionInRoot() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            RecentsTopSearchBar(
                query = query,
                onQueryChange = onQueryChange,
                focusRequester = focusRequester,
                onFocusChanged = { isSearchFocused = it },
                collapseProgress = collapseProgress,
                onSuffixCenterLeftChanged = { suffixCenterLeftInRoot = it },
                filterPresence = filterPresence,
                filterMenuOpen = filterMenuOpen,
                onFilterMenuOpenChange = { filterMenuOpen = it },
                recentFilter = recentFilter,
                onSelectFilter = onSelectFilter,
                onBackClick = {
                    dismissKeyboard()
                    onBack()
                },
            )

            // Fixed top-left vertical-center measurement anchor in the 52dp outer header slot
            Box(
                modifier = Modifier
                    .padding(start = 18.dp, top = 24.dp)
                    .size(1.dp)
                    .onGloballyPositioned { coords ->
                        headerCenterLeftInRoot = coords.positionInRoot()
                    },
            )

            // Collapsing outer header slot (52dp -> 0dp as collapseProgress 0 -> 1)
            val headerSpaceDp = ((52f - 25f * (1f - collapseProgress).coerceIn(0f, 1f)) * (1f - collapseProgress)).coerceAtLeast(0f).dp
            if (headerSpaceDp > 0.5.dp) {
                Spacer(Modifier.height(headerSpaceDp))
            }

            RecentsListSheet(
                filteredRecents = filteredRecents,
                activeRecentId = activeRecentId,
                query = query,
                listScrollState = listScrollState,
                nestedScrollConnection = nestedScrollConnection,
                isSearchFocused = isSearchFocused,
                onDismissKeyboard = dismissKeyboard,
                onSelectRecent = onSelectRecent,
                bottomInsetPadding = bottomInsetPadding,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            )
        }

        RecentsFloatingTitleOverlay(
            query = query,
            collapseProgress = collapseProgress,
            rootOrigin = rootOrigin,
            headerCenterLeftInRoot = headerCenterLeftInRoot,
            suffixCenterLeftInRoot = suffixCenterLeftInRoot,
            headerTextHeightPx = headerTextHeightPx,
            onHeaderTextHeightChanged = { headerTextHeightPx = it },
        )

        RecentsNewChatFab(
            visible = !isSearchFocused,
            onNewChat = onNewChat,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = bottomInsetPadding + 16.dp)
                .zIndex(4f),
        )
    }
}

@Composable
private fun RecentsTopSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    focusRequester: FocusRequester,
    onFocusChanged: (Boolean) -> Unit,
    collapseProgress: Float,
    onSuffixCenterLeftChanged: (Offset) -> Unit,
    filterPresence: Float,
    filterMenuOpen: Boolean,
    onFilterMenuOpenChange: (Boolean) -> Unit,
    recentFilter: DrawerRecentFilter,
    onSelectFilter: (DrawerRecentFilter) -> Unit,
    onBackClick: () -> Unit,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val isFilterActive = recentFilter != DrawerRecentFilter.All

    // Top bar: [ 48dp ArrowBack | 48dp Search Pill | 48dp FilterLines ]
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularIconButton(
            icon = OpuixIcons.ArrowBack,
            contentDescription = s.cdGoBack,
            onClick = onBackClick,
            backgroundColor = colors.surfaceTopButton,
            iconTint = colors.textPrimary,
            modifier = Modifier.size(48.dp),
        )
        Spacer(Modifier.width(12.dp))

        // Center 48dp Search Pill holding Layer B clipped "recents" suffix
        Row(
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .shadow(
                    elevation = if (colors.isDark) 2.dp else 4.dp,
                    shape = OpuixTheme.shapes.pill,
                    ambientColor = colors.shadow,
                    spotColor = colors.shadow,
                )
                .clip(OpuixTheme.shapes.pill)
                .background(colors.surfaceTopButton, OpuixTheme.shapes.pill)
                .border(
                    width = 0.75.dp,
                    color = if (colors.isDark) colors.borderSubtle else colors.borderSubtle.copy(alpha = 0.75f),
                    shape = OpuixTheme.shapes.pill,
                )
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = OpuixIcons.Search,
                contentDescription = null,
                size = 18.dp,
                tint = colors.textTertiary,
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clipToBounds(),
                contentAlignment = Alignment.CenterStart,
            ) {
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = OpuixTheme.typography.bodyMedium.copy(
                        fontSize = 15.5.sp,
                        color = colors.textPrimary,
                    ),
                    cursorBrush = SolidColor(colors.accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .onFocusChanged { onFocusChanged(it.isFocused) },
                    decorationBox = { inner ->
                        if (query.isEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = s.searchPrefix,
                                    style = OpuixTheme.typography.bodyMedium.copy(fontSize = 15.5.sp),
                                    color = colors.textTertiary,
                                    maxLines = 1,
                                )
                                Box(
                                    modifier = Modifier.onGloballyPositioned { coords ->
                                        val p = coords.positionInRoot()
                                        onSuffixCenterLeftChanged(Offset(p.x, p.y + coords.size.height * 0.5f))
                                    },
                                ) {
                                    val rawB = ((collapseProgress - 0.56f) / 0.44f).coerceIn(0f, 1f)
                                    val layerBProgress = OpuixMotion.EaseOut.transform(rawB)
                                    Text(
                                        text = s.searchRecentsSuffix,
                                        style = OpuixTheme.typography.bodyMedium.copy(fontSize = 15.5.sp),
                                        color = colors.textTertiary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.graphicsLayer {
                                            alpha = layerBProgress
                                            translationY = (1f - layerBProgress) * 20.dp.toPx()
                                        },
                                    )
                                }
                            }
                        }
                        inner()
                    },
                )
            }
            if (query.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(OpuixTheme.shapes.circle)
                        .background(colors.surfaceControl)
                        .clickable(role = Role.Button) { onQueryChange("") },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = OpuixIcons.Close,
                        contentDescription = s.searchClear,
                        size = 12.dp,
                        tint = colors.textSecondary,
                    )
                }
            }
        }

        // Collapsing FilterLines circular button (collapses 100ms when search focused)
        if (filterPresence > 0.005f) {
            Spacer(Modifier.width((12f * filterPresence).dp))
            Box(
                modifier = Modifier
                    .width((48f * filterPresence).dp)
                    .height(48.dp)
                    .graphicsLayer { alpha = filterPresence },
            ) {
                CircularIconButton(
                    icon = OpuixIcons.FilterLines,
                    contentDescription = s.cdFilterRecents,
                    onClick = { onFilterMenuOpenChange(!filterMenuOpen) },
                    backgroundColor = when {
                        isFilterActive -> if (colors.isDark) Color(0xFF253040) else Color(0xFFE8F3FC)
                        filterMenuOpen -> colors.surfacePill
                        else -> colors.surfaceTopButton
                    },
                    iconTint = when {
                        isFilterActive -> if (colors.isDark) Color(0xFF75ACFF) else Color(0xFF1D5296)
                        else -> colors.textPrimary
                    },
                    modifier = Modifier.size(48.dp),
                )
                RecentsFilterPopover(
                    expanded = filterMenuOpen,
                    selectedFilter = recentFilter,
                    onDismissRequest = { onFilterMenuOpenChange(false) },
                    onSelectFilter = { picked ->
                        onFilterMenuOpenChange(false)
                        onSelectFilter(picked)
                    },
                )
            }
        }
    }
}

@Composable
private fun RecentsListSheet(
    filteredRecents: List<DrawerRecentItem>,
    activeRecentId: String?,
    query: String,
    listScrollState: ScrollState,
    nestedScrollConnection: NestedScrollConnection,
    isSearchFocused: Boolean,
    onDismissKeyboard: () -> Unit,
    onSelectRecent: (DrawerRecentItem) -> Unit,
    bottomInsetPadding: Dp,
    modifier: Modifier = Modifier,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val currentIsFocused by rememberUpdatedState(isSearchFocused)
    val currentDismissKeyboard by rememberUpdatedState(onDismissKeyboard)
    val sheetShape = remember { RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp) }
    val activeRowBg = if (colors.isDark) Color(0xFF262625) else Color(0xFFF0F0EE)
    val unreadDotColor = Color(0xFF3B82F6)

    // 26dp-top-rounded surfaceSheet list of 58dp recents rows
    Box(
        modifier = modifier
            .clip(sheetShape)
            .background(colors.surfaceSheet, sheetShape)
            .border(0.75.dp, colors.sheetTopHairline, sheetShape)
            .nestedScroll(nestedScrollConnection)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        if (currentIsFocused && event.changes.any { it.pressed }) {
                            currentDismissKeyboard()
                        }
                    }
                }
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(listScrollState)
                .padding(top = 10.dp),
        ) {
            if (filteredRecents.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 56.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(OpuixIcons.Search, size = 24.dp, tint = colors.textTertiary)
                    Text(
                        text = if (query.isBlank()) s.drawerEmptyFiltered else "${s.searchNoMatches} “${query.trim()}”",
                        style = OpuixTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                filteredRecents.forEach { recent ->
                    val isActive = recent.id == activeRecentId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 1.dp)
                            .height(58.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isActive) activeRowBg else Color.Transparent)
                            .clickable {
                                onDismissKeyboard()
                                onSelectRecent(recent)
                            }
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = recent.displayTitle(s.isZh),
                                style = OpuixTheme.typography.bodyMedium.copy(
                                    fontSize = 15.5.sp,
                                    fontWeight = if (isActive) OpuixFontWeights.Medium else OpuixFontWeights.Regular,
                                ),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = recent.displayRelativeTime(s.isZh),
                                style = OpuixTheme.typography.caption.copy(fontSize = 12.5.sp),
                                color = colors.textTertiary,
                                maxLines = 1,
                            )
                        }
                        if (recent.pinned) {
                            Icon(
                                imageVector = OpuixIcons.PinFilled,
                                contentDescription = null,
                                size = 14.dp,
                                tint = colors.textTertiary,
                            )
                        }
                        if (recent.unread) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(OpuixTheme.shapes.circle)
                                    .background(unreadDotColor),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(bottomInsetPadding + 88.dp))
        }
    }
}

@Composable
private fun RecentsFloatingTitleOverlay(
    query: String,
    collapseProgress: Float,
    rootOrigin: Offset,
    headerCenterLeftInRoot: Offset,
    suffixCenterLeftInRoot: Offset,
    headerTextHeightPx: Float,
    onHeaderTextHeightChanged: (Float) -> Unit,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current
    val density = LocalDensity.current

    // Layer A — Outer Large "Recents" ("最近对话") 32sp Bold Header with vertical-center pivot,
    // exact 15.5/32 target scale, and smooth color lerp into the Search Pill suffix slot
    val layerAAlpha = if (query.isNotEmpty()) {
        0f
    } else {
        (1f - ((collapseProgress - 0.48f) / 0.30f).coerceIn(0f, 1f))
    }
    if (layerAAlpha > 0.005f && headerCenterLeftInRoot != Offset.Zero) {
        val startCenter = headerCenterLeftInRoot - rootOrigin
        val fallbackEnd = Offset(
            x = startCenter.x + with(density) { 108.dp.toPx() },
            y = startCenter.y - with(density) { 44.dp.toPx() },
        )
        val endCenter = if (suffixCenterLeftInRoot != Offset.Zero) {
            suffixCenterLeftInRoot - rootOrigin
        } else {
            fallbackEnd
        }
        val easedP = OpuixMotion.EaseOut.transform(collapseProgress)
        val currentX = startCenter.x + (endCenter.x - startCenter.x) * easedP
        val currentCenterY = startCenter.y + (endCenter.y - startCenter.y) * collapseProgress
        val targetScale = 15.5f / 32f
        val currentScale = 1f - (1f - targetScale) * collapseProgress
        val headerColor = lerpColor(
            colors.textPrimary,
            colors.textTertiary,
            (collapseProgress * 1.3f).coerceIn(0f, 1f),
        )
        val halfH = if (headerTextHeightPx > 0f) headerTextHeightPx * 0.5f else with(density) { 19.dp.toPx() }

        Text(
            text = s.recentsTitle,
            style = OpuixTheme.typography.titleLarge.copy(
                fontSize = 32.sp,
                lineHeight = 38.sp,
                fontWeight = OpuixFontWeights.Bold,
            ),
            color = headerColor,
            maxLines = 1,
            modifier = Modifier
                .zIndex(3f)
                .onGloballyPositioned { coords ->
                    onHeaderTextHeightChanged(coords.size.height.toFloat())
                }
                .graphicsLayer {
                    translationX = currentX
                    translationY = currentCenterY - halfH
                    scaleX = currentScale
                    scaleY = currentScale
                    transformOrigin = TransformOrigin(0f, 0.5f)
                    alpha = layerAAlpha
                },
        )
    }
}

@Composable
private fun RecentsNewChatFab(
    visible: Boolean,
    onNewChat: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpuixTheme.colors
    val s = LocalGalleryStrings.current

    // Floating 54dp solid inverse + New Chat FAB (16dp end, 16dp above bottom nav bar / inset)
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(150)) + scaleIn(tween(160), initialScale = 0.90f),
        exit = fadeOut(tween(100)) + scaleOut(tween(100), targetScale = 0.90f),
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .shadow(
                    elevation = if (colors.isDark) 4.dp else 8.dp,
                    shape = OpuixTheme.shapes.circle,
                    ambientColor = colors.shadow,
                    spotColor = colors.shadow,
                )
                .clip(OpuixTheme.shapes.circle)
                .background(colors.surfaceInverse, OpuixTheme.shapes.circle)
                .clickable(role = Role.Button, onClick = onNewChat),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = OpuixIcons.Add,
                contentDescription = s.newChat,
                size = 24.dp,
                tint = colors.textOnInverse,
            )
        }
    }
}

@Composable
private fun RecentsFilterPopover(
    expanded: Boolean,
    selectedFilter: DrawerRecentFilter,
    onDismissRequest: () -> Unit,
    onSelectFilter: (DrawerRecentFilter) -> Unit,
) {
    val transitionState = remember { MutableTransitionState(false) }
    transitionState.targetState = expanded

    if (expanded || transitionState.currentState || !transitionState.isIdle) {
        val colors = OpuixTheme.colors
        val s = LocalGalleryStrings.current
        val density = LocalDensity.current
        val popupOffset = with(density) { IntOffset(0, 54.dp.roundToPx()) }
        val popoverShape = RoundedCornerShape(24.dp)
        val itemShape = RoundedCornerShape(14.dp)
        val menuBg = if (colors.isDark) Color(0xFF2B2B2A) else Color(0xFFFFFFFF)
        val menuBorder = if (colors.isDark) Color(0xFF3E3E3C) else Color(0xFFEAEAEA)
        val selectedBg = if (colors.isDark) Color(0xFF253040) else Color(0xFFE8F3FC)
        val selectedTint = if (colors.isDark) Color(0xFF75ACFF) else Color(0xFF1D5296)

        val entries: List<Triple<DrawerRecentFilter, String, ImageVector>> = remember(s) {
            listOf(
                Triple(DrawerRecentFilter.All, s.drawerFilterAll, OpuixIcons.Chats),
                Triple(DrawerRecentFilter.Pinned, s.drawerFilterPinned, OpuixIcons.Pin),
                Triple(DrawerRecentFilter.Working, s.drawerFilterWorking, OpuixIcons.Play),
                Triple(DrawerRecentFilter.NeedsInput, s.drawerFilterNeedsInput, OpuixIcons.Chat),
                Triple(DrawerRecentFilter.Archived, s.drawerFilterArchived, OpuixIcons.Archive),
            )
        }

        Popup(
            alignment = Alignment.TopEnd,
            offset = popupOffset,
            onDismissRequest = onDismissRequest,
            properties = PopupProperties(
                focusable = true,
                dismissOnBackPress = true,
                dismissOnClickOutside = true,
            ),
        ) {
            AnimatedVisibility(
                visibleState = transitionState,
                enter = fadeIn(tween(160, easing = OpuixMotion.EaseOut)) +
                    scaleIn(
                        animationSpec = tween(160, easing = OpuixMotion.EaseOut),
                        initialScale = 0.86f,
                        transformOrigin = TransformOrigin(1f, 0f),
                    ),
                exit = fadeOut(tween(130, easing = OpuixMotion.EaseExit)) +
                    scaleOut(
                        animationSpec = tween(130, easing = OpuixMotion.EaseExit),
                        targetScale = 0.86f,
                        transformOrigin = TransformOrigin(1f, 0f),
                    ),
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(min = 196.dp, max = 236.dp)
                        .shadow(
                            elevation = if (colors.isDark) 8.dp else 12.dp,
                            shape = popoverShape,
                            ambientColor = colors.shadow,
                            spotColor = colors.shadow,
                        )
                        .clip(popoverShape)
                        .background(menuBg, popoverShape)
                        .border(1.dp, menuBorder, popoverShape)
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    entries.forEach { (filter, label, icon) ->
                        val isSelected = filter == selectedFilter
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 44.dp)
                                .clip(itemShape)
                                .background(if (isSelected) selectedBg else Color.Transparent, itemShape)
                                .clickable(role = Role.Button) { onSelectFilter(filter) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                size = 18.dp,
                                tint = if (isSelected) selectedTint else colors.textPrimary,
                            )
                            Text(
                                text = label,
                                style = OpuixTheme.typography.bodyMedium.copy(
                                    fontSize = 15.sp,
                                    fontWeight = if (isSelected) OpuixFontWeights.Emphasized else OpuixFontWeights.Regular,
                                ),
                                color = if (isSelected) selectedTint else colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = OpuixIcons.Check,
                                    contentDescription = null,
                                    size = 16.dp,
                                    tint = selectedTint,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
