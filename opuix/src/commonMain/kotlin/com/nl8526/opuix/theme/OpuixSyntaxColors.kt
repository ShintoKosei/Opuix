package com.nl8526.opuix.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Code block & rich-text syntax token palette for light and dark surfaces.
 */
@Immutable
data class OpuixSyntaxColors(
    val container: Color,
    val inlineContainer: Color,
    val plain: Color,
    val keyword: Color,
    val string: Color,
    val number: Color,
    val comment: Color,
    val function: Color,
    val type: Color,
    val tag: Color,
    val punctuation: Color,
    val diffAddedBg: Color,
    val diffAddedText: Color,
    val diffRemovedBg: Color,
    val diffRemovedText: Color,
    val inlineText: Color = Color(0xFF1757AC),
    val cardBorder: Color = Color(0xFFCECECE),
    val headerDivider: Color = Color(0xFFE5E5E5),
)

val OpuixLightSyntaxColors = OpuixSyntaxColors(
    container = Color(0xFFFFFFFF),
    inlineContainer = Color(0xFFF2F2F2),
    plain = Color(0xFF18181B),
    keyword = Color(0xFFB42348),
    string = Color(0xFF2E6B30),
    number = Color(0xFFB45309),
    comment = Color(0xFF6E7781),
    function = Color(0xFF1D4ED8),
    type = Color(0xFF115E78),
    tag = Color(0xFFB42348),
    punctuation = Color(0xFF18181B),
    diffAddedBg = Color.Transparent,
    diffAddedText = Color(0xFF2E6B30),
    diffRemovedBg = Color.Transparent,
    diffRemovedText = Color(0xFFB42348),
    inlineText = Color(0xFF1757AC),
    cardBorder = Color(0xFFCECECE),
    headerDivider = Color(0xFFE5E5E5),
)

val OpuixDarkSyntaxColors = OpuixSyntaxColors(
    container = Color(0xFF181817),
    inlineContainer = Color(0xFF252A30),
    plain = Color(0xFFF0EFEC),
    keyword = Color(0xFFFF6B81),
    string = Color(0xFF55BF50),
    number = Color(0xFFFA832E),
    comment = Color(0xFF97958D),
    function = Color(0xFF6DA7EC),
    type = Color(0xFF4FD1C5),
    tag = Color(0xFFFF6B81),
    punctuation = Color(0xFFE1E0D9),
    diffAddedBg = Color.Transparent,
    diffAddedText = Color(0xFF55BF50),
    diffRemovedBg = Color.Transparent,
    diffRemovedText = Color(0xFFFF6B81),
    inlineText = Color(0xFF83B8F7),
    cardBorder = Color(0xFF2E2E2C),
    headerDivider = Color(0xFF2A2A28),
)

val LocalOpuixSyntaxColors = staticCompositionLocalOf { OpuixLightSyntaxColors }
