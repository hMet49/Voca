package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFAFAFA),       // Crisp white accents/primary buttons in dark mode
    secondary = DarkTextSub,
    background = DarkBg,
    surface = DarkCard,
    onPrimary = Color(0xFF18181B),     // Dark text color on white buttons
    onSecondary = DarkBorder,
    onBackground = DarkText,
    onSurface = DarkText
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF111111),      // Stark pure black accents/primary buttons in light mode
    secondary = LightTextSub,
    background = LightBg,
    surface = LightCard,
    onPrimary = Color(0xFFFFFFFF),     // White text color on black buttons
    onSecondary = LightBorder,
    onBackground = LightText,
    onSurface = LightText
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
