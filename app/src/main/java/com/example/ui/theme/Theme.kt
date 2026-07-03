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

private val ElegantDarkColorScheme =
  darkColorScheme(
    primary = PrimaryPurple,
    onPrimary = OnPrimaryPurple,
    secondary = PrimaryPurple, // For secondary elements like quick actions
    background = BgDark,
    onBackground = TextPrimary,
    surface = BgDark, // Base surface uses background
    surfaceVariant = SurfaceDark, // Cards use surface variant
    onSurfaceVariant = TextPrimary,
    onSurface = TextPrimary,
    error = ErrorRed,
    errorContainer = SurfaceDark,
    onErrorContainer = ErrorRed,
    outline = OutlineDark,
    primaryContainer = SurfaceDark,
    onPrimaryContainer = TextPrimary,
    secondaryContainer = SurfaceVariantDark, // Extra surfaces
    onSecondaryContainer = TextPrimary,
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force dark theme
  // Dynamic color is available on Android 12+
  dynamicColor: Boolean = false, // Disable dynamic colors
  content: @Composable () -> Unit,
) {
  val colorScheme = ElegantDarkColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
