package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val CyberDarkColorScheme = darkColorScheme(
  primary = CyberColors.AccentCyan,
  onPrimary = CyberColors.Background,
  primaryContainer = CyberColors.AccentCyanDim,
  onPrimaryContainer = CyberColors.PrimaryWhite,
  secondary = CyberColors.PrimaryWhite,
  onSecondary = CyberColors.Background,
  secondaryContainer = CyberColors.ElevatedSurface,
  onSecondaryContainer = CyberColors.SecondaryWhite,
  tertiary = CyberColors.SecondaryWhite,
  onTertiary = CyberColors.Background,
  background = CyberColors.Background,
  onBackground = CyberColors.PrimaryWhite,
  surface = CyberColors.SecondaryBackground,
  onSurface = CyberColors.PrimaryWhite,
  surfaceVariant = CyberColors.ElevatedSurface,
  onSurfaceVariant = CyberColors.MutedGray,
  outline = CyberColors.HairlineBorder,
  outlineVariant = CyberColors.MutedGray,
  error = CyberColors.FailureRed,
  onError = CyberColors.Background,
  errorContainer = CyberColors.FailureRedDim,
  onErrorContainer = CyberColors.PrimaryWhite,
)

val CyberShapes = Shapes(
  extraSmall = RoundedCornerShape(4.dp),
  small = RoundedCornerShape(8.dp),
  medium = RoundedCornerShape(12.dp),
  large = RoundedCornerShape(18.dp),
  extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun AARotationTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = CyberDarkColorScheme,
    typography = Typography,
    shapes = CyberShapes,
    content = content,
  )
}
