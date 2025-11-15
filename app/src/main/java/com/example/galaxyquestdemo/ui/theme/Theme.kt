package com.example.galaxyquestdemo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Color(0xFF00E5FF),
    secondary = Color(0xFFFFD600),
    background = Color(0xFF001A2B),
    surface = Color(0xFF001A2B),
    onPrimary = Color.White,
    onSecondary = Color.Black
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF00BCD4),
    secondary = Color(0xFFFFD600),
    background = Color(0xFFE8F5FF),
    surface = Color(0xFFE8F5FF),
    onPrimary = Color.White,
    onSecondary = Color.Black
)

@Composable
fun GalaxyQuestDemoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
