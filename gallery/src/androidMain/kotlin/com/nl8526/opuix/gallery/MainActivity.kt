package com.nl8526.opuix.gallery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.nl8526.opuix.platform.OpuixSystemBarsEffect

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val systemDark = isSystemInDarkTheme()
            var isDark by remember(systemDark) { mutableStateOf(systemDark) }
            OpuixSystemBarsEffect(darkTheme = isDark)
            OpuixGalleryApp(onThemeChanged = { isDark = it })
        }
    }
}
