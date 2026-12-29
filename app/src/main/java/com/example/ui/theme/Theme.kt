package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val JustMelColorScheme = darkColorScheme(
    primary = PrimaryGold,
    secondary = PrimaryCyan,
    tertiary = AccentEmerald,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    onPrimary = DarkBackground,
    onSecondary = DarkBackground,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary
)

@Composable
fun JustMelDetailTheme(
    darkTheme: Boolean = true, // Default to stunning dark luxury mode
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = JustMelColorScheme,
        typography = Typography,
        content = content
    )
}
