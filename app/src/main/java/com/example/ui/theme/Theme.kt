package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme =
  darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = OnEmerald,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldPrimary,
    secondary = AmberSecondary,
    onSecondary = OnAmber,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = AmberSecondary,
    tertiary = CyanTertiary,
    tertiaryContainer = CyanContainer,
    onTertiaryContainer = CyanTertiary,
    background = ObsidianBg,
    onBackground = TextPrimaryDark,
    surface = ObsidianSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = ObsidianSurfaceHigh,
    surfaceContainerHigh = ObsidianSurfaceHighest,
    onSurfaceVariant = TextSecondaryDark,
    outline = ObsidianBorder,
    outlineVariant = ObsidianBorder,
    error = DangerRed,
    errorContainer = DangerContainer,
    onErrorContainer = DangerRed,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = EmeraldDark,
    onPrimary = LightSurface,
    primaryContainer = ColorTokens.LightEmeraldContainer,
    onPrimaryContainer = EmeraldDark,
    secondary = AmberDark,
    onSecondary = LightSurface,
    secondaryContainer = ColorTokens.LightAmberContainer,
    onSecondaryContainer = AmberDark,
    tertiary = CyanTertiary,
    background = LightBg,
    onBackground = TextPrimaryLight,
    surface = LightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = LightSurfaceHigh,
    onSurfaceVariant = TextSecondaryLight,
    outline = LightBorder,
    outlineVariant = LightBorder,
    error = DangerRed,
  )

private object ColorTokens {
  val LightEmeraldContainer = androidx.compose.ui.graphics.Color(0xFFD6F9E5)
  val LightAmberContainer = androidx.compose.ui.graphics.Color(0xFFFFEAD1)
}

@Composable
fun PrivacyDotTheme(darkTheme: Boolean = true, content: @Composable () -> Unit) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = AppTypography, content = content)
}
