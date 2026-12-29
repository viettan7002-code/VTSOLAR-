package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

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

private val VTSolarShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun VTSolarTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = VTSolarDarkColorScheme,
        typography = VTSolarTypography,
        shapes = VTSolarShapes,
        content = content,
    )
}
