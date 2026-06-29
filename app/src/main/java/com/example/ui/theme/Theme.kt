package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = NeonCoral,
    secondary = ElectricPurple,
    tertiary = CoralHover,
    background = MidnightIndigo,
    surface = SurfaceIndigo,
    surfaceVariant = AccentIndigo,
    onPrimary = TextDark,
    onSecondary = TextPrimary,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary
)

private val LightColorScheme = DarkColorScheme // Default both to Dark Mode for the Premium aesthetic

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force Dark theme by default for premium midnight-indigo aesthetic
  dynamicColor: Boolean = false, // Disable dynamic colors to preserve our intentional theme
  content: @Composable () -> Unit,
) {
  val colorScheme = DarkColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
