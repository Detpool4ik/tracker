package com.detpool4ik.tracker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColors = darkColorScheme(
    primary = Purple,
    onPrimary = DarkPurple,
    secondary = Purple,
    onSecondary = DarkPurple,
    background = Background,
    onBackground = WhiteText,
    surface = SurfaceColor,
    onSurface = WhiteText,
    surfaceVariant = SurfaceColor,
    onSurfaceVariant = SecondaryText,
    outline = BorderColor
)

@Composable
fun MyApplicationTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = Typography,
        content = content
    )
}
