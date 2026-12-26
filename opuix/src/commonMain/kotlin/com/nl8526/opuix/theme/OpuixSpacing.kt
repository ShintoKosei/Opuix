package com.nl8526.opuix.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class OpuixSpacing(
    val space2: Dp = 2.dp,
    val space4: Dp = 4.dp,
    val space8: Dp = 8.dp,
    val space12: Dp = 12.dp,
    val space16: Dp = 16.dp,
    val space20: Dp = 20.dp,
    val space24: Dp = 24.dp,
    val space32: Dp = 32.dp,
    val space40: Dp = 40.dp,
    val space48: Dp = 48.dp,
    val pageHorizontal: Dp = 20.dp,
    val chromeHorizontal: Dp = 16.dp,
    val settingsHorizontal: Dp = 16.dp,
    val segmentedRowGap: Dp = 2.dp,
    val segmentedSectionGap: Dp = 24.dp,
    val topButtonSize: Dp = 44.dp,
    val cardPadding: Dp = 20.dp,
    val cardPaddingLarge: Dp = 24.dp,
    val minTouchTarget: Dp = 48.dp,
    val buttonHeight: Dp = 48.dp,
    val buttonHeightLarge: Dp = 56.dp,
    val chipHeight: Dp = 32.dp,
    val listItemMinHeight: Dp = 60.dp,
    val listItemTwoLineHeight: Dp = 76.dp,
    val topBarHeight: Dp = 56.dp,
    val hairline: Dp = 1.dp,
    val focusStroke: Dp = 1.5.dp,
    /** Standard form-field horizontal inner padding (`12.dp`). */
    val fieldHorizontalPadding: Dp = 12.dp,
    /** Standard form-field vertical inner padding (`14.dp`). */
    val fieldVerticalPadding: Dp = 14.dp,
    /** Vertical gap between field label/supporting copy and container (`4.dp`). */
    val fieldSupportingGap: Dp = 4.dp,
    /** Outer padding inside anchored popover menus (`6.dp`). */
    val popoverPadding: Dp = 6.dp,
    /** Vertical gap between popover menu items (`1.dp`). */
    val popoverItemGap: Dp = 1.dp,
    /** Minimum touch height for popover menu rows (`45.dp`). */
    val popoverItemMinHeight: Dp = 45.dp,
    /** Light-mode elevation shadow for anchored popovers (`8.dp`). */
    val popoverElevation: Dp = 8.dp,
)

val LocalOpuixSpacing = staticCompositionLocalOf { OpuixSpacing() }
