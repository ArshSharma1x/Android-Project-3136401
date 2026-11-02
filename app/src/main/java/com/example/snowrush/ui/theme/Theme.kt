package com.example.snowrush.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// The design only has a light look, so there is no dark or dynamic colour scheme
private val SnowRushColorScheme = lightColorScheme(
    primary = SnowBlue,
    background = SnowBackground,
    onBackground = Navy,
    surface = SnowBackground,
    onSurface = Navy
)

@Composable
fun SnowRushTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SnowRushColorScheme,
        typography = Typography,
        content = content
    )
}
