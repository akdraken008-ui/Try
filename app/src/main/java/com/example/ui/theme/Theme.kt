package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BlueLockColorScheme = darkColorScheme(
    primary = NeonCyan,
    secondary = EgoGreen,
    tertiary = HighStakesPurple,
    background = BlueLockBg,
    surface = BlueLockSurface,
    onPrimary = Color(0xFF020912),
    onSecondary = Color(0xFF020912),
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    surfaceVariant = BlueLockSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    error = EgoRed
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BlueLockColorScheme,
        typography = Typography,
        content = content
    )
}
