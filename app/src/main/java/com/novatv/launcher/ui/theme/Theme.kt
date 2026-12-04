package com.novatv.launcher.ui.theme

import androidx.compose.runtime.Composable
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun NovaTVTheme(content: @Composable () -> Unit) {
    val colorScheme = darkColorScheme(
        primary = AccentBlue,
        onPrimary = TextPrimary,
        secondary = AccentBlueDark,
        background = BackgroundDark,
        onBackground = TextPrimary,
        surface = SurfaceDark,
        onSurface = TextPrimary
    )

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
