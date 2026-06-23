package com.fantastic5.catnip.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = TopBarPurple,
    onPrimary = FontColor,

    secondary = BottomBarDark,
    onSecondary = FontColor,

    background = AppBackground,
    onBackground = BottomBarDark,

    surface = CardColor,
    onSurface = TopBarPurple,

    surfaceVariant = AccentBlue,
    onSurfaceVariant = AlternateFont,

    tertiary = AccentTeal,
    onTertiary = TopBarPurple,

    error = DangerRed,
    onError = Color.White


)

private val DarkColorScheme = darkColorScheme(
    primary = TopBarPurple,
    onPrimary = Color.White,

    secondary = BottomBarDark,
    onSecondary = Color.White,

    background = Color(0xFF121212), // standard dark background
    onBackground = Color.White,

    surface = Color(0xFF1E1E1E), // slightly lighter than background
    onSurface = Color.White,

    surfaceVariant = Color(0xFF2A2A2A),
    onSurfaceVariant = AlternateFont,

    tertiary = AccentTeal,
    onTertiary = Color.Black,

    error = DangerRed,
    onError = Color.White
)
@Composable
fun CatNipTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}