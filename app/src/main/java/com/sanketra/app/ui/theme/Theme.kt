package com.sanketra.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SanketraDarkColorScheme = darkColorScheme(
    primary = SanketraTeal,
    onPrimary = SanketraOnTeal,
    primaryContainer = SanketraTealContainer,
    onPrimaryContainer = SanketraOnTealContainer,
    secondary = SanketraSlateBlue,
    onSecondary = SanketraOnSlateBlue,
    secondaryContainer = SanketraSlateBlueContainer,
    onSecondaryContainer = SanketraOnSlateBlueContainer,
    tertiary = SanketraAmber,
    onTertiary = SanketraOnAmber,
    tertiaryContainer = SanketraAmberContainer,
    onTertiaryContainer = SanketraOnAmberContainer,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant
)

private val SanketraLightColorScheme = lightColorScheme(
    primary = LightTeal,
    onPrimary = Color.White,
    primaryContainer = LightTealContainer,
    onPrimaryContainer = LightOnTealContainer,
    secondary = SanketraSlateBlue,
    onSecondary = Color.White,
    tertiary = SanketraAmber,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceContainer = LightSurfaceContainer,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant
)

/**
 * SANKETRA Material 3 theme.
 *
 * Dark mode is enabled by default for consistent visibility and contrast.
 */
@Composable
fun SanketraTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SanketraDarkColorScheme else SanketraLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SanketraTypography,
        content = content
    )
}
