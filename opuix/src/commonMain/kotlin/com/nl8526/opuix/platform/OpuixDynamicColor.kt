package com.nl8526.opuix.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Returns `true` when the current platform supports extracting a dynamic system wallpaper seed color. */
expect fun isPlatformWallpaperColorSupported(): Boolean

/**
 * Resolves the platform's live system wallpaper / dynamic theme seed color when supported,
 * or `null` on unsupported platforms or OS versions.
 */
@Composable
expect fun rememberPlatformWallpaperSeedColor(): Color?
