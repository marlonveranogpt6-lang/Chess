package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val TacticalSlateColorScheme =
  darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = SlateBg,
    primaryContainer = EmeraldGlow,
    onPrimaryContainer = EmeraldBright,
    secondary = EmeraldBright,
    onSecondary = SlateBg,
    secondaryContainer = SlateSurfaceElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = AmberWarning,
    background = SlateBg,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = SlateBorder,
    error = CrimsonCheck,
    onError = TextPrimary,
  )

@Composable
fun SlateMateTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = TacticalSlateColorScheme,
    typography = Typography,
    content = content,
  )
}
