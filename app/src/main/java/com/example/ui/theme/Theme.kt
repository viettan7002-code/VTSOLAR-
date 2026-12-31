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

val LocalSolarThemeMode = staticCompositionLocalOf { SolarThemeMode.LIGHT_NEUMORPHISM }

private val VTSolarAshGrayColorScheme = darkColorScheme(
    primary = AshGrayAccentEmerald,
    onPrimary = AshGrayShadowDark,
    primaryContainer = AshGrayBase,
    onPrimaryContainer = AshGrayAccentEmerald,
    secondary = AshGrayAccentAmber,
    onSecondary = AshGrayShadowDark,
    secondaryContainer = AshGrayBase,
    onSecondaryContainer = AshGrayTextPrimary,
    tertiary = AshGrayAccentBlue,
    onTertiary = AshGrayShadowDark,
    background = AshGrayBase,
    onBackground = AshGrayTextPrimary,
    surface = AshGrayBase,
    onSurface = AshGrayTextPrimary,
    surfaceVariant = AshGrayBase,
    onSurfaceVariant = AshGrayTextSecondary,
    outline = AshGrayShadowLight,
    outlineVariant = AshGrayShadowDark,
    error = AshGrayErrorCoral,
    onError = AshGrayShadowDark,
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

private val VTSolarIceSkyColorScheme = lightColorScheme(
    primary = IceSkyAccentOcean,
    onPrimary = LightNeuHighlight,
    primaryContainer = IceSkyGlassRecessed,
    onPrimaryContainer = IceSkyAccentDeepOcean,
    secondary = IceSkyAccentTeal,
    onSecondary = LightNeuHighlight,
    secondaryContainer = IceSkyBgTop,
    onSecondaryContainer = IceSkyTextPrimary,
    tertiary = IceSkyAccentDeepOcean,
    onTertiary = LightNeuHighlight,
    background = IceSkyBgTop,
    onBackground = IceSkyTextPrimary,
    surface = IceSkyGlassSurface,
    onSurface = IceSkyTextPrimary,
    surfaceVariant = IceSkyBgMid,
    onSurfaceVariant = IceSkyTextSecondary,
    outline = IceSkyGlassActiveBorder,
    outlineVariant = IceSkyGlassBorder,
    error = IceSkyErrorRed,
    onError = LightNeuHighlight,
)

private val VTSolarShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun VTSolarTheme(
    themeMode: SolarThemeMode = SolarThemeMode.LIGHT_NEUMORPHISM,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        themeMode.isIceGlass -> VTSolarIceSkyColorScheme
        themeMode.isLightNeu -> VTSolarLightNeuColorScheme
        else -> VTSolarAshGrayColorScheme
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
