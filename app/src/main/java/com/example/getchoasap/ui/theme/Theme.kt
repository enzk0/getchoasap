package com.example.getchoasap.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val GetchoasapColorScheme = darkColorScheme(
    primary = Green,
    onPrimary = Navy,
    primaryContainer = Green,
    onPrimaryContainer = Navy,
    secondary = Teal,
    onSecondary = Navy,
    secondaryContainer = TealDark,
    onSecondaryContainer = Cream,
    tertiary = Cream,
    onTertiary = Navy,
    tertiaryContainer = TealDark,
    onTertiaryContainer = Cream,
    background = Navy,
    onBackground = Cream,
    surface = Navy,
    onSurface = Cream,
    surfaceVariant = NavyLight,
    onSurfaceVariant = TealLight,
    surfaceContainerLowest = NavyDark,
    surfaceContainerLow = NavyDark,
    surfaceContainer = NavyDark,
    surfaceContainerHigh = NavyLight,
    surfaceContainerHighest = NavyLighter,
    outline = Teal,
    outlineVariant = TealDark
)

@Composable
fun GetchoasapTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GetchoasapColorScheme,
        typography = Typography,
        content = content
    )
}
