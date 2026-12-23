package com.digitalalibi.chronologer.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ForensicDarkColorScheme = darkColorScheme(
    primary = ForensicCyan,
    onPrimary = Color.Black,
    primaryContainer = ForensicSurfaceVariant,
    onPrimaryContainer = TextPrimary,
    secondary = ForensicBlue,
    onSecondary = Color.White,
    tertiary = ForensicPurple,
    background = ForensicBackground,
    onBackground = TextPrimary,
    surface = ForensicSurface,
    onSurface = TextPrimary,
    surfaceVariant = ForensicSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = ForensicCardBorder,
    error = ForensicRed,
    onError = Color.White
)

@Composable
fun TheDigitalAlibiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ForensicDarkColorScheme,
        typography = ForensicTypography,
        content = content
    )
}
