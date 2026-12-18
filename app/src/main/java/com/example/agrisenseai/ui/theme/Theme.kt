package com.example.agrisenseai.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = AgriGreenPrimary,
    onPrimary = AgriGreenOnPrimary,
    primaryContainer = AgriGreenPrimaryContainer,
    onPrimaryContainer = AgriGreenOnPrimaryContainer,
    secondary = AgriEarthSecondary,
    onSecondary = AgriEarthOnSecondary,
    secondaryContainer = AgriEarthSecondaryContainer,
    onSecondaryContainer = AgriEarthOnSecondaryContainer,
    tertiary = AgriAmberTertiary,
    onTertiary = AgriAmberOnTertiary,
    tertiaryContainer = AgriAmberTertiaryContainer,
    onTertiaryContainer = AgriAmberOnTertiaryContainer,
    background = AgriBackgroundLight,
    onBackground = AgriOnSurfaceLight,
    surface = AgriSurfaceLight,
    onSurface = AgriOnSurfaceLight,
    surfaceVariant = AgriSurfaceVariantLight,
    onSurfaceVariant = AgriOnSurfaceVariantLight,
    outline = AgriOutlineLight,
    error = AgriError,
    onError = AgriOnError,
    errorContainer = AgriErrorContainer,
    onErrorContainer = AgriOnErrorContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = AgriGreenPrimaryDark,
    onPrimary = AgriGreenOnPrimaryDark,
    primaryContainer = AgriGreenPrimaryContainerDark,
    onPrimaryContainer = AgriGreenOnPrimaryContainerDark,
    secondary = AgriEarthSecondary,
    onSecondary = AgriEarthOnSecondary,
    tertiary = AgriAmberTertiary,
    onTertiary = AgriAmberOnTertiary,
    background = AgriBackgroundDark,
    onBackground = AgriOnSurfaceDark,
    surface = AgriSurfaceDark,
    onSurface = AgriOnSurfaceDark,
    surfaceVariant = AgriSurfaceVariantDark,
    onSurfaceVariant = AgriOnSurfaceVariantDark,
    error = AgriError,
    onError = AgriOnError
)

@Composable
fun AgriSenseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}