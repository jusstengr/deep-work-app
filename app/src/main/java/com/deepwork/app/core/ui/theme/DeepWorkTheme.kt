package com.deepwork.app.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DeepWorkColorScheme =
    darkColorScheme(
        primary = White,
        onPrimary = Black,
        secondary = SoftWhite,
        onSecondary = Black,
        background = NearBlack,
        onBackground = White,
        surface = Charcoal,
        onSurface = White,
        surfaceVariant = Graphite,
        onSurfaceVariant = MutedGray,
        outline = Graphite,
    )

@Composable
fun DeepWorkTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DeepWorkColorScheme,
        typography = DeepWorkTypography,
        content = content,
    )
}
