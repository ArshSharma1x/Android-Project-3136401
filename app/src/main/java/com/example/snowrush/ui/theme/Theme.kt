package com.example.snowrush.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// dark mode - navy background with white text and a lighter blue
private val DarkColorScheme = darkColorScheme(
    primary = SnowBlueDark,
    onPrimary = NavyDark,
    background = NavyDark,
    onBackground = Snow,
    surface = NavyDark,
    onSurface = Snow,
    surfaceVariant = NavySurface,
    onSurfaceVariant = Snow,
    outline = SnowBlueDark
)

// light mode - the colours from the Figma design
private val LightColorScheme = lightColorScheme(
    primary = SnowBlue,
    onPrimary = Snow,
    background = IceBackground,
    onBackground = Navy,
    surface = IceBackground,
    onSurface = Navy,
    surfaceVariant = LightIce,
    onSurfaceVariant = Navy,
    outline = SnowBlue
)

// we don't use dynamic colour, otherwise Android 12+ would swap our colours
// for ones based on the wallpaper and the app wouldn't look like the design
@Composable
fun SnowRushTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
