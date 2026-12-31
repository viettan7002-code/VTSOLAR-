package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.AshGrayAccentAmber
import com.example.ui.theme.AshGrayAccentEmerald
import com.example.ui.theme.AshGrayBase
import com.example.ui.theme.AshGrayShadowLight
import com.example.ui.theme.AshGrayTextPrimary
import com.example.ui.theme.AshGrayTextSecondary
import com.example.ui.theme.IceSkyAccentOcean
import com.example.ui.theme.IceSkyAccentTeal
import com.example.ui.theme.IceSkyBgMid
import com.example.ui.theme.IceSkyGlassActiveBorder
import com.example.ui.theme.IceSkyGlassBorder
import com.example.ui.theme.IceSkyTextPrimary
import com.example.ui.theme.IceSkyTextSecondary
import com.example.ui.theme.LightNeuAccentOrange
import com.example.ui.theme.LightNeuBase
import com.example.ui.theme.LightNeuShadow
import com.example.ui.theme.LightNeuTextPrimary
import com.example.ui.theme.LightNeuTextSecondary
import com.example.ui.theme.SolarThemeMode
import com.example.ui.theme.iceGlassInsetSurface
import com.example.ui.theme.iceGlassSurface
import com.example.ui.theme.neumorphicInsetSurface
import com.example.ui.theme.neumorphicSurface
import com.example.util.DailyWeatherForecast
import java.util.Locale

/**
 * 10-Day Solar & Weather Forecast Dialog synchronized 100% with all 4 VTSOLAR themes:
 * - Xám sáng nổi (Light Gray Neumorphism #E0E5EC)
 * - Xám tro 3D (Ash Gray 3D Neumorphism #32363D)
 * - Xanh băng 3D (Ice Sky Blue Frosted Glass)
 * - Web gốc (Dark Slate matching original portal)
 *
 * Displays daily Solar & Vietnamese Lunar dates, weather icon/status, min-max temperature,
 * precipitation probability (%), and daily shortwave solar radiation (MJ/m²).
 */
@Composable
fun SolarForecastDialog(
    themeMode: SolarThemeMode,
    forecasts: List<DailyWeatherForecast>,
    isLoading: Boolean,
    errorMessage: String?,
    onRefresh: () -> Unit,
    onDismiss: () -> Unit,
) {
    val dialogContainerModifier = when (themeMode) {
        SolarThemeMode.LIGHT_NEUMORPHISM -> Modifier.neumorphicSurface(
            cornerRadius = 24.dp,
            surfaceColor = LightNeuBase,
            borderWidth = 0.dp,
            shadowOffset = 7.dp,
            shadowBlur = 14.dp,
            isLightNeumorphism = true,
        )
        SolarThemeMode.ASH_GRAY_3D -> Modifier.neumorphicSurface(
            cornerRadius = 24.dp,
            surfaceColor = AshGrayBase,
            borderWidth = 0.dp,
            shadowOffset = 7.dp,
            shadowBlur = 14.dp,
            isLightNeumorphism = false,
        )
        SolarThemeMode.ICE_SKY_BLUE_3D -> Modifier
            .iceGlassSurface(
                cornerRadius = 24.dp,
                surfaceColor = Color(0xECFFFFFF),
                borderColor = IceSkyGlassBorder,
                shadowOffsetY = 8.dp,
                shadowBlur = 18.dp,
            )
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xF0F4FBFF), Color(0xE8E3F4FF)),
                ),
            )
        SolarThemeMode.ORIGINAL_WEB -> {
            val shape = RoundedCornerShape(22.dp)
            Modifier
                .clip(shape)
                .background(Color(0xFF151D2A), shape)
                .border(width = 1.dp, color = Color(0xFF2B374B), shape = shape)
        }
    }

    val primaryTextColor = when (themeMode) {
        SolarThemeMode.LIGHT_NEUMORPHISM -> LightNeuTextPrimary
        SolarThemeMode.ASH_GRAY_3D -> AshGrayTextPrimary
        SolarThemeMode.ICE_SKY_BLUE_3D -> IceSkyTextPrimary
        SolarThemeMode.ORIGINAL_WEB -> Color(0xFFF8FAFC)
    }

    val secondaryTextColor = when (themeMode) {
        SolarThemeMode.LIGHT_NEUMORPHISM -> LightNeuTextSecondary
        SolarThemeMode.ASH_GRAY_3D -> AshGrayTextSecondary
        SolarThemeMode.ICE_SKY_BLUE_3D -> IceSkyTextSecondary
        SolarThemeMode.ORIGINAL_WEB -> Color(0xFF94A3B8)
    }

    val accentColor = when (themeMode) {
        SolarThemeMode.LIGHT_NEUMORPHISM -> LightNeuAccentOrange
        SolarThemeMode.ASH_GRAY_3D -> AshGrayAccentAmber
        SolarThemeMode.ICE_SKY_BLUE_3D -> IceSkyAccentOcean
        SolarThemeMode.ORIGINAL_WEB -> Color(0xFF34D399)
    }

    val dividerColor = when (themeMode) {
        SolarThemeMode.LIGHT_NEUMORPHISM -> LightNeuShadow.copy(alpha = 0.7f)
        SolarThemeMode.ASH_GRAY_3D -> AshGrayShadowLight
        SolarThemeMode.ICE_SKY_BLUE_3D -> IceSkyGlassActiveBorder
        SolarThemeMode.ORIGINAL_WEB -> Color(0xFF283447)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 22.dp)
                .widthIn(max = 440.dp)
                .heightIn(max = 640.dp)
                .then(dialogContainerModifier)
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("weather_forecast_10day_dialog"),
        ) {
            // Dialog Header Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .then(forecastBadgeSurface(themeMode)),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WbSunny,
                        contentDescription = null,
                        tint = when (themeMode) {
                            SolarThemeMode.LIGHT_NEUMORPHISM -> LightNeuAccentOrange
                            SolarThemeMode.ASH_GRAY_3D -> AshGrayAccentAmber
                            SolarThemeMode.ICE_SKY_BLUE_3D -> Color(0xFFF59E0B)
                            SolarThemeMode.ORIGINAL_WEB -> Color(0xFFFBBF24)
                        },
                        modifier = Modifier.size(20.dp),
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.forecast_dialog_title),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = primaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.forecast_dialog_subtitle),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = secondaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                IconButton(
                    onClick = onRefresh,
                    enabled = !isLoading,
                    modifier = Modifier.testTag("forecast_refresh_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.cd_refresh_weather),
                        tint = accentColor,
                        modifier = Modifier.size(20.dp),
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("forecast_close_icon_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_close),
                        tint = secondaryTextColor,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(dividerColor),
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Main Forecast Content Area (Loading / Error / 10-Day List)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
            ) {
                when {
                    isLoading && forecasts.isEmpty() -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 42.dp),
                        ) {
                            CircularProgressIndicator(
                                color = accentColor,
                                trackColor = when (themeMode) {
                                    SolarThemeMode.ICE_SKY_BLUE_3D -> IceSkyBgMid
                                    SolarThemeMode.LIGHT_NEUMORPHISM -> LightNeuShadow
                                    else -> AshGrayShadowLight
                                },
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(34.dp),
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.forecast_loading),
                                style = MaterialTheme.typography.bodyMedium,
                                color = secondaryTextColor,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    errorMessage != null && forecasts.isEmpty() -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp, horizontal = 8.dp),
                        ) {
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = primaryTextColor,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            ForecastDialogActionButton(
                                label = stringResource(R.string.action_retry),
                                themeMode = themeMode,
                                isPrimary = true,
                                testTag = "forecast_retry_button",
                                onClick = onRefresh,
                                modifier = Modifier.fillMaxWidth(0.6f),
                            )
                        }
                    }

                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(vertical = 2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("forecast_days_list"),
                        ) {
                            itemsIndexed(
                                items = forecasts,
                                key = { _, item -> item.isoDate },
                            ) { index, day ->
                                ForecastDayCard(
                                    day = day,
                                    isToday = index == 0,
                                    themeMode = themeMode,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Footer Close Button
            ForecastDialogActionButton(
                label = stringResource(R.string.action_close),
                themeMode = themeMode,
                isPrimary = false,
                testTag = "forecast_close_button",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ForecastDayCard(
    day: DailyWeatherForecast,
    isToday: Boolean,
    themeMode: SolarThemeMode,
) {
    val cardModifier = when (themeMode) {
        SolarThemeMode.LIGHT_NEUMORPHISM -> if (isToday) {
            Modifier.neumorphicInsetSurface(
                cornerRadius = 16.dp,
                surfaceColor = LightNeuBase,
                shadowOffset = 4.dp,
                shadowBlur = 8.dp,
                isLightNeumorphism = true,
            )
        } else {
            Modifier.neumorphicSurface(
                cornerRadius = 16.dp,
                surfaceColor = LightNeuBase,
                borderWidth = 0.dp,
                shadowOffset = 4.dp,
                shadowBlur = 8.dp,
                isLightNeumorphism = true,
            )
        }
        SolarThemeMode.ASH_GRAY_3D -> if (isToday) {
            Modifier.neumorphicInsetSurface(
                cornerRadius = 16.dp,
                surfaceColor = AshGrayBase,
                shadowOffset = 4.dp,
                shadowBlur = 8.dp,
                isLightNeumorphism = false,
            )
        } else {
            Modifier.neumorphicSurface(
                cornerRadius = 16.dp,
                surfaceColor = AshGrayBase,
                borderWidth = 0.dp,
                shadowOffset = 4.dp,
                shadowBlur = 8.dp,
                isLightNeumorphism = false,
            )
        }
        SolarThemeMode.ICE_SKY_BLUE_3D -> if (isToday) {
            Modifier.iceGlassInsetSurface(cornerRadius = 16.dp, isActive = true)
        } else {
            Modifier.iceGlassSurface(
                cornerRadius = 16.dp,
                surfaceColor = Color(0xCCFFFFFF),
                borderColor = Color(0xEEFFFFFF),
                shadowOffsetY = 4.dp,
                shadowBlur = 10.dp,
            )
        }
        SolarThemeMode.ORIGINAL_WEB -> {
            val shape = RoundedCornerShape(14.dp)
            Modifier
                .clip(shape)
                .background(
                    if (isToday) Color(0xFF1E293B) else Color(0xFF1A2332),
                    shape,
                )
                .border(
                    width = 1.dp,
                    color = if (isToday) Color(0xFF34D399).copy(alpha = 0.55f) else Color(0xFF283447),
                    shape = shape,
                )
        }
    }

    val primaryTextColor = when (themeMode) {
        SolarThemeMode.LIGHT_NEUMORPHISM -> LightNeuTextPrimary
        SolarThemeMode.ASH_GRAY_3D -> AshGrayTextPrimary
        SolarThemeMode.ICE_SKY_BLUE_3D -> IceSkyTextPrimary
        SolarThemeMode.ORIGINAL_WEB -> Color(0xFFF8FAFC)
    }

    val secondaryTextColor = when (themeMode) {
        SolarThemeMode.LIGHT_NEUMORPHISM -> LightNeuTextSecondary
        SolarThemeMode.ASH_GRAY_3D -> AshGrayTextSecondary
        SolarThemeMode.ICE_SKY_BLUE_3D -> IceSkyTextSecondary
        SolarThemeMode.ORIGINAL_WEB -> Color(0xFF94A3B8)
    }

    val dayHighlightColor = when {
        !isToday -> primaryTextColor
        themeMode == SolarThemeMode.LIGHT_NEUMORPHISM -> LightNeuAccentOrange
        themeMode == SolarThemeMode.ASH_GRAY_3D -> AshGrayAccentEmerald
        themeMode == SolarThemeMode.ICE_SKY_BLUE_3D -> IceSkyAccentOcean
        else -> Color(0xFF34D399)
    }

    val rainColor = when (themeMode) {
        SolarThemeMode.LIGHT_NEUMORPHISM -> Color(0xFF1565C0)
        SolarThemeMode.ASH_GRAY_3D -> Color(0xFF60A5FA)
        SolarThemeMode.ICE_SKY_BLUE_3D -> IceSkyAccentOcean
        SolarThemeMode.ORIGINAL_WEB -> Color(0xFF38BDF8)
    }

    val radiationColor = when (themeMode) {
        SolarThemeMode.LIGHT_NEUMORPHISM -> Color(0xFFE65100)
        SolarThemeMode.ASH_GRAY_3D -> AshGrayAccentAmber
        SolarThemeMode.ICE_SKY_BLUE_3D -> Color(0xFFD97706)
        SolarThemeMode.ORIGINAL_WEB -> Color(0xFFFBBF24)
    }

    val lunarPillBg = when (themeMode) {
        SolarThemeMode.LIGHT_NEUMORPHISM -> Color(0xFFD4DBE5)
        SolarThemeMode.ASH_GRAY_3D -> Color(0xFF282C33)
        SolarThemeMode.ICE_SKY_BLUE_3D -> Color(0xFFE0F2FE)
        SolarThemeMode.ORIGINAL_WEB -> Color(0xFF243044)
    }

    val radiationFormatted = remember(day.shortwaveRadiationMj) {
        String.format(Locale.US, "%.1f MJ/m²", day.shortwaveRadiationMj)
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .then(cardModifier)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        // Top Row: Solar Date + Lunar Date Badge (left) | Weather Icon + Status (right)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = day.solarDayLabel,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = dayHighlightColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                if (day.lunarDateLabel.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(lunarPillBg)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = day.lunarDateLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = secondaryTextColor,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = resolveWeatherIcon(day.condition),
                    contentDescription = day.description,
                    tint = resolveWeatherIconTint(day.condition, themeMode),
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = day.description,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = when (themeMode) {
                        SolarThemeMode.ICE_SKY_BLUE_3D -> IceSkyAccentTeal
                        SolarThemeMode.ASH_GRAY_3D -> AshGrayAccentEmerald
                        else -> primaryTextColor
                    },
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }

        // Bottom Row: Min-Max Temp | Rain Probability | Daily Shortwave Solar Radiation (MJ/m²)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            // Temperature Range (e.g., 23°C - 33°C)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Thermostat,
                    contentDescription = null,
                    tint = secondaryTextColor,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = "${day.tempMinCelsius}°C - ${day.tempMaxCelsius}°C",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = primaryTextColor,
                    maxLines = 1,
                    softWrap = false,
                )
            }

            // Rain Probability (e.g., 20%)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.WaterDrop,
                    contentDescription = null,
                    tint = rainColor,
                    modifier = Modifier.size(13.dp),
                )
                Text(
                    text = "${day.precipitationProbabilityMax}%",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = rainColor,
                    maxLines = 1,
                    softWrap = false,
                )
            }

            // Daily Solar Radiation Sum (e.g., 18.5 MJ/m²)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.WbSunny,
                    contentDescription = null,
                    tint = radiationColor,
                    modifier = Modifier.size(13.dp),
                )
                Text(
                    text = radiationFormatted,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = radiationColor,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun ForecastDialogActionButton(
    label: String,
    themeMode: SolarThemeMode,
    isPrimary: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val surfaceModifier = when (themeMode) {
        SolarThemeMode.LIGHT_NEUMORPHISM -> Modifier.neumorphicSurface(
            cornerRadius = 14.dp,
            surfaceColor = LightNeuBase,
            borderWidth = 0.dp,
            shadowOffset = 4.dp,
            shadowBlur = 8.dp,
            isLightNeumorphism = true,
        )
        SolarThemeMode.ASH_GRAY_3D -> Modifier.neumorphicSurface(
            cornerRadius = 14.dp,
            surfaceColor = AshGrayBase,
            borderWidth = 0.dp,
            shadowOffset = 4.dp,
            shadowBlur = 8.dp,
            isLightNeumorphism = false,
        )
        SolarThemeMode.ICE_SKY_BLUE_3D -> Modifier.iceGlassSurface(
            cornerRadius = 14.dp,
            surfaceColor = if (isPrimary) Color(0xE0E0F2FE) else Color(0xD6FFFFFF),
            borderColor = if (isPrimary) IceSkyGlassActiveBorder else IceSkyGlassBorder,
            shadowOffsetY = 4.dp,
            shadowBlur = 10.dp,
        )
        SolarThemeMode.ORIGINAL_WEB -> {
            val shape = RoundedCornerShape(14.dp)
            Modifier
                .clip(shape)
                .background(if (isPrimary) Color(0xFF065F46) else Color(0xFF1F2937), shape)
                .border(width = 1.dp, color = Color(0xFF334155), shape = shape)
        }
    }

    val rippleColor = when (themeMode) {
        SolarThemeMode.LIGHT_NEUMORPHISM -> LightNeuAccentOrange
        SolarThemeMode.ASH_GRAY_3D -> AshGrayAccentEmerald
        SolarThemeMode.ICE_SKY_BLUE_3D -> IceSkyAccentOcean
        SolarThemeMode.ORIGINAL_WEB -> Color(0xFF34D399)
    }

    val textColor = when {
        isPrimary && themeMode == SolarThemeMode.LIGHT_NEUMORPHISM -> LightNeuAccentOrange
        isPrimary && themeMode == SolarThemeMode.ASH_GRAY_3D -> AshGrayAccentEmerald
        isPrimary && themeMode == SolarThemeMode.ICE_SKY_BLUE_3D -> IceSkyAccentOcean
        isPrimary -> Color(0xFFECFDF5)
        themeMode == SolarThemeMode.LIGHT_NEUMORPHISM -> LightNeuTextPrimary
        themeMode == SolarThemeMode.ASH_GRAY_3D -> AshGrayTextPrimary
        themeMode == SolarThemeMode.ICE_SKY_BLUE_3D -> IceSkyTextPrimary
        else -> Color(0xFFE2E8F0)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .heightIn(min = 48.dp)
            .then(surfaceModifier)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = rippleColor),
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag(testTag),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = textColor,
            maxLines = 1,
        )
    }
}

private fun forecastBadgeSurface(themeMode: SolarThemeMode): Modifier = when (themeMode) {
    SolarThemeMode.LIGHT_NEUMORPHISM -> Modifier.neumorphicInsetSurface(
        cornerRadius = 11.dp,
        surfaceColor = LightNeuBase,
        shadowOffset = 3.dp,
        shadowBlur = 6.dp,
        isLightNeumorphism = true,
    )
    SolarThemeMode.ASH_GRAY_3D -> Modifier.neumorphicInsetSurface(
        cornerRadius = 11.dp,
        surfaceColor = AshGrayBase,
        shadowOffset = 3.dp,
        shadowBlur = 6.dp,
        isLightNeumorphism = false,
    )
    SolarThemeMode.ICE_SKY_BLUE_3D -> Modifier.iceGlassInsetSurface(
        cornerRadius = 11.dp,
        isActive = true,
    )
    SolarThemeMode.ORIGINAL_WEB -> Modifier
        .clip(RoundedCornerShape(11.dp))
        .background(Color(0xFF1F2937))
}
