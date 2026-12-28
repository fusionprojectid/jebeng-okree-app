package com.jebengokree.pos.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val JopLightColorScheme = lightColorScheme(
    primary = JopPrimary,
    onPrimary = JopOnPrimary,
    primaryContainer = JopPrimaryContainer,
    onPrimaryContainer = JopOnPrimaryContainer,
    secondary = JopSecondary,
    onSecondary = JopOnSecondary,
    secondaryContainer = JopSecondaryContainer,
    onSecondaryContainer = JopOnSecondaryContainer,
    background = JopBackground,
    onBackground = JopOnBackground,
    surface = JopSurface,
    onSurface = JopOnSurface,
    surfaceVariant = JopSurfaceVariant,
    onSurfaceVariant = JopOnSurfaceVariant,
    surfaceContainerLowest = JopSurface,
    surfaceContainerLow = JopSurface,
    surfaceContainer = JopSurface,
    surfaceContainerHigh = JopSurfaceVariant,
    surfaceContainerHighest = JopSurface,
    outline = JopOutline,
    outlineVariant = JopOutline,
    error = JopError,
    onError = JopOnError
)

@Composable
fun JebengOkreeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = JopLightColorScheme,
        typography = JopTypography,
        shapes = JopShapes,
        content = content
    )
}
