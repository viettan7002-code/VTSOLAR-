package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

val LocalSolarThemeMode = staticCompositionLocalOf { SolarThemeMode.DARK_ORANGE_GRAY }

private val VTSolarDarkColorScheme = darkColorScheme(
    primary = EnergyOrange,
    onPrimary = TextPrimary,
    primaryContainer = EnergyOrangeSubtle,
    onPrimaryContainer = EnergyOrangeLight,
    secondary = EnergyOrangeLight,
    onSecondary = CementGrayDark,
    secondaryContainer = CementGrayElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = StatusLiveGreen,
    onTertiary = CementGrayDark,
    background = CementGrayBase,
    onBackground = TextPrimary,
    surface = CementGrayBase,
    onSurface = TextPrimary,
    surfaceVariant = CementGrayElevated,
    onSurfaceVariant = TextSecondary,
    outline = EnergyOrange,
    outlineVariant = DividerSubtle,
    error = ErrorCrimson,
    onError = TextPrimary,
)

private val VTSolarLightNeuColorScheme = lightColorScheme(
    primary = LightNeuAccentOrange,
    onPrimary = LightNeuHighlight,
    primaryContainer = LightNeuBase,
    onPrimaryContainer = LightNeuAccentOrange,
    secondary = LightNeuAccentTeal,
    onSecondary = LightNeuHighlight,
    secondaryContainer = LightNeuBase,
    onSecondaryContainer = LightNeuTextPrimary,
    tertiary = LightNeuAccentBlue,
    onTertiary = LightNeuHighlight,
    background = LightNeuBase,
    onBackground = LightNeuTextPrimary,
    surface = LightNeuBase,
    onSurface = LightNeuTextPrimary,
    surfaceVariant = LightNeuBase,
    onSurfaceVariant = LightNeuTextSecondary,
    outline = LightNeuShadow,
    outlineVariant = LightNeuShadow,
    error = LightNeuErrorCrimson,
    onError = LightNeuHighlight,
)

private val VTSolarShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun VTSolarTheme(
    themeMode: SolarThemeMode = SolarThemeMode.DARK_ORANGE_GRAY,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (themeMode.isLightShell) {
        VTSolarLightNeuColorScheme
    } else {
        VTSolarDarkColorScheme
    }

    CompositionLocalProvider(LocalSolarThemeMode provides themeMode) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = VTSolarTypography,
            shapes = VTSolarShapes,
            content = content,
        )
    }
}
