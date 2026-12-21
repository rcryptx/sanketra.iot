package com.sanketra.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Semantic colors extending Material 3's color scheme for honest status communication.
 */
@Immutable
data class SanketraExtendedColors(
    val backgroundSecondary: Color,
    val textMuted: Color,
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val unavailable: Color,
    val unavailableContainer: Color,
    val onUnavailableContainer: Color
)

private val DarkExtendedColors = SanketraExtendedColors(
    backgroundSecondary = DarkBackgroundSecondary,
    textMuted = DarkTextMuted,
    success = SanketraSuccess,
    successContainer = SanketraSuccessContainer,
    onSuccessContainer = SanketraOnSuccessContainer,
    warning = SanketraAmber,
    warningContainer = SanketraAmberContainer,
    onWarningContainer = SanketraOnAmberContainer,
    unavailable = SanketraUnavailable,
    unavailableContainer = SanketraUnavailableContainer,
    onUnavailableContainer = SanketraOnUnavailableContainer
)

private val LightExtendedColors = SanketraExtendedColors(
    backgroundSecondary = LightSurfaceContainer,
    textMuted = LightTextMuted,
    success = LightSuccess,
    successContainer = LightSuccessContainer,
    onSuccessContainer = LightOnSuccessContainer,
    warning = SanketraAmber,
    warningContainer = Color(0xFFFEF3C7),
    onWarningContainer = Color(0xFF78350F),
    unavailable = LightUnavailable,
    unavailableContainer = LightUnavailableContainer,
    onUnavailableContainer = LightOnUnavailableContainer
)

val LocalSanketraExtendedColors = staticCompositionLocalOf { DarkExtendedColors }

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
    error = SanketraError,
    onError = SanketraOnError,
    errorContainer = SanketraErrorContainer,
    onErrorContainer = SanketraOnErrorContainer,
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
    error = LightError,
    onError = Color.White,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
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
 * Convenience accessor for semantic colors outside the standard Material 3 roles.
 */
object SanketraThemeTokens {
    val extendedColors: SanketraExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalSanketraExtendedColors.current
}

/**
 * SANKETRA Material 3 theme.
 *
 * Dark mode is enabled by default for restrained visual contrast.
 */
@Composable
fun SanketraTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SanketraDarkColorScheme else SanketraLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalSanketraExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SanketraTypography,
            content = content
        )
    }
}
