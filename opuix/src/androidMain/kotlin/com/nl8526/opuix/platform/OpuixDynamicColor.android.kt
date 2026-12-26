package com.nl8526.opuix.platform

import android.annotation.SuppressLint
import android.app.WallpaperManager
import android.content.ContentResolver
import android.content.Context
import android.database.ContentObserver
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import org.json.JSONObject

private const val SYSTEM_PALETTE_SETTING = "theme_customization_overlay_packages"

actual fun isPlatformWallpaperColorSupported(): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1

@Composable
actual fun rememberPlatformWallpaperSeedColor(): Color? {
    if (!isPlatformWallpaperColorSupported()) return null

    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val resolver = context.contentResolver
    val settingState = remember(resolver) { mutableStateOf(readSystemPaletteSetting(resolver)) }

    DisposableEffect(resolver, settingState) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                settingState.value = readSystemPaletteSetting(resolver)
            }
        }
        try {
            resolver.registerContentObserver(
                Settings.Secure.getUriFor(SYSTEM_PALETTE_SETTING),
                false,
                observer,
            )
            settingState.value = readSystemPaletteSetting(resolver)
        } catch (_: SecurityException) {
            // Fall back cleanly to system_accent1 / WallpaperManager below.
        }
        onDispose {
            runCatching { resolver.unregisterContentObserver(observer) }
        }
    }

    val overlayJson = settingState.value
    return remember(context, configuration, overlayJson) {
        resolveAndroidSeedColor(context, overlayJson)
    }
}

private fun readSystemPaletteSetting(resolver: ContentResolver): String? = try {
    Settings.Secure.getString(resolver, SYSTEM_PALETTE_SETTING)
} catch (_: SecurityException) {
    null
}

@SuppressLint("InlinedApi")
private fun resolveAndroidSeedColor(context: Context, overlayJson: String?): Color? {
    if (!overlayJson.isNullOrBlank()) {
        runCatching {
            val obj = JSONObject(overlayJson)
            val hex = obj.optString("android.theme.customization.system_palette", "")
            if (hex.isNotBlank()) {
                val parsed = AndroidColor.parseColor(if (hex.startsWith("#")) hex else "#$hex")
                return Color(parsed)
            }
        }
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        runCatching {
            return Color(context.resources.getColor(android.R.color.system_accent1_500, context.theme))
        }
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
        runCatching {
            val wm = WallpaperManager.getInstance(context)
            val colors = wm.getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
            val primary = colors?.primaryColor?.toArgb()
            if (primary != null) {
                return Color(primary)
            }
        }
    }
    return null
}
