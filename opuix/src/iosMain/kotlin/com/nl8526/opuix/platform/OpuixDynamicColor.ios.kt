package com.nl8526.opuix.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

actual fun isPlatformWallpaperColorSupported(): Boolean = false

@Composable
actual fun rememberPlatformWallpaperSeedColor(): Color? = null
