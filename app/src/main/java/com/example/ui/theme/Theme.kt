package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val KaliDarkColorScheme = darkColorScheme(
    primary = KaliCyan,
    onPrimary = KaliBg,
    primaryContainer = KaliSurfaceVariant,
    onPrimaryContainer = KaliCyan,
    secondary = KaliBlue,
    onSecondary = OnKaliBg,
    secondaryContainer = KaliSurfaceSubtle,
    onSecondaryContainer = OnKaliBg,
    tertiary = KaliGreen,
    onTertiary = KaliBg,
    background = KaliBg,
    onBackground = OnKaliBg,
    surface = KaliSurface,
    onSurface = OnKaliSurface,
    surfaceVariant = KaliSurfaceVariant,
    onSurfaceVariant = OnKaliVariant,
    error = KaliCrimson,
    onError = KaliBg
)

@Composable
fun KaliLinuxTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = KaliDarkColorScheme,
        typography = Typography,
        content = content
    )
}
