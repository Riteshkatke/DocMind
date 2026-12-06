package com.docmind.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.docmind.data.settings.ThemeMode

private val LightColors = lightColorScheme(
    primary = Lavender,
    onPrimary = Color.White,
    primaryContainer = LilacSurface,
    onPrimaryContainer = Color(0xFF2B1A68),
    secondary = Mint,
    background = Paper,
    surface = Color.White,
    onBackground = Ink,
    onSurface = Ink,
    onSurfaceVariant = MutedInk,
    outline = Color(0xFFD9D6E2)
)

private val DarkColors = darkColorScheme(
    primary = LavenderDark,
    onPrimary = Color(0xFF30215F),
    primaryContainer = Color(0xFF493786),
    onPrimaryContainer = Color(0xFFEAE2FF),
    secondary = Color(0xFF8CD4BE),
    background = Color(0xFF121116),
    surface = Color(0xFF1A191F),
    onBackground = Color(0xFFE9E6EF),
    onSurface = Color(0xFFE9E6EF),
    onSurfaceVariant = Color(0xFFC4C0CA),
    outline = Color(0xFF48444F)
)

@Composable
fun DocMindTheme(themeMode: ThemeMode = ThemeMode.SYSTEM, content: @Composable () -> Unit) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(colorScheme = if (dark) DarkColors else LightColors, typography = DocMindTypography, content = content)
}
