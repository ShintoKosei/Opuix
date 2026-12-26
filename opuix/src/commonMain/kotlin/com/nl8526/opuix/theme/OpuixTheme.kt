package com.nl8526.opuix.theme

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import com.nl8526.opuix.components.OpuixOverlayHost

/**
 * Root theme provider for Opuix.
 *
 * Built directly on `androidx.compose.foundation` without Material3 dependencies, preventing
 * dynamic wallpaper color overrides or unintended elevation shadows.
 */
@Composable
fun OpuixTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    highContrast: Boolean = false,
    animateColors: Boolean = true,
    colors: OpuixColors = if (darkTheme) opuixDarkColors(highContrast) else opuixLightColors(highContrast),
    typography: OpuixTypography = rememberOpuixTypography(),
    shapes: OpuixShapes = OpuixShapes(),
    spacing: OpuixSpacing = OpuixSpacing(),
    content: @Composable () -> Unit,
) {
    val resolvedColors = if (animateColors) animateOpuixColors(colors) else colors
    val syntaxColors = if (resolvedColors.isDark) OpuixDarkSyntaxColors else OpuixLightSyntaxColors
    val indication = remember(resolvedColors.ripple) { OpuixTintIndication(resolvedColors.ripple) }
    val selectionColors = remember(resolvedColors.selectionHandle, resolvedColors.selection) {
        TextSelectionColors(
            handleColor = resolvedColors.selectionHandle,
            backgroundColor = resolvedColors.selection,
        )
    }

    CompositionLocalProvider(
        LocalOpuixColors provides resolvedColors,
        LocalOpuixContentColor provides resolvedColors.textPrimary,
        LocalOpuixTypography provides typography,
        LocalOpuixShapes provides shapes,
        LocalOpuixSpacing provides spacing,
        LocalOpuixSyntaxColors provides syntaxColors,
        LocalIndication provides indication,
        LocalTextSelectionColors provides selectionColors,
    ) {
        OpuixOverlayHost {
            content()
        }
    }
}

object OpuixTheme {
    val colors: OpuixColors
        @Composable
        @ReadOnlyComposable
        get() = LocalOpuixColors.current

    val typography: OpuixTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalOpuixTypography.current

    val shapes: OpuixShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalOpuixShapes.current

    val spacing: OpuixSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalOpuixSpacing.current

    val syntaxColors: OpuixSyntaxColors
        @Composable
        @ReadOnlyComposable
        get() = LocalOpuixSyntaxColors.current
}
