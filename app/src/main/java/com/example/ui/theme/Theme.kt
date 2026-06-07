package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = CupidRose,
    primaryContainer = DeepLoveBurgundy,
    secondary = HotCoral,
    secondaryContainer = OffRosewoodSurface,
    tertiary = CupidGold,
    background = RosewoodDarkBg,
    surface = OffRosewoodSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = RosewoodDarkBg,
    onBackground = Color.White,
    onSurface = Color.White,
    surfaceVariant = LightGreySurface,
    onSurfaceVariant = MutedText,
    outline = SoftGreyBorder
)

private val LightColorScheme = lightColorScheme(
    primary = CupidRose,
    primaryContainer = Color(0xFFFFDDE5),
    secondary = HotCoral,
    secondaryContainer = Color(0xFFFFF0F2),
    tertiary = WarmAmethyst,
    background = Color(0xFFFCF8F9),
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1E1114),
    onSurface = Color(0xFF1E1114),
    surfaceVariant = Color(0xFFF6EEF0),
    onSurfaceVariant = Color(0xFF6B585C),
    outline = Color(0xFFE5D5D8)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Set dynamic color to false by default to ensure our highly polished branding colors are consistently displayed
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
