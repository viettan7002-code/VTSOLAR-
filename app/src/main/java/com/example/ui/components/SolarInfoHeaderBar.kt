package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.FilterDrama
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.ui.theme.IceSkyStatusBar
import com.example.ui.theme.IceSkyTextPrimary
import com.example.ui.theme.IceSkyTextSecondary
import com.example.ui.theme.LightNeuAccentOrange
import com.example.ui.theme.LightNeuBase
import com.example.ui.theme.LightNeuShadow
import com.example.ui.theme.LightNeuTextPrimary
import com.example.ui.theme.LightNeuTextSecondary
import com.example.ui.theme.SolarThemeMode
import com.example.ui.theme.iceGlassSurface
import com.example.ui.theme.neumorphicSurface
import com.example.util.SolarWeatherCondition
import com.example.util.SolarWeatherInfo
import com.example.util.VietnameseLunarCalendar
import kotlinx.coroutines.delay

/**
 * Compact 2-column header bar positioned directly above the WebView (v2.7):
 * - Left column (weight 1.35f): Realtime ticking clock (HH:mm:ss) + interactive tap-to-toggle Solar / Vietnamese Lunar date
 *   ("DL: T5, 31/12/2026 ⇄" <-> "ÂL: 23/11/2026 (Bính Ngọ) ⇄") with auto-fit sizing so it never collides with weather text.
 * - Middle separation: explicit Spacer(12.dp) guaranteeing airy visual clearance between calendar and weather columns.
 * - Right column (weight 0.85f): Live Open-Meteo weather icon, temperature, and sky condition — tap to open the 10-day forecast dialog.
 * Synchronizes 100% with all 4 VTSOLAR themes (Light Neumorphism, Ash Gray 3D, Ice Sky Blue 3D, Original Web).
 */
@Composable
fun SolarInfoHeaderBar(
    themeMode: SolarThemeMode,
    weatherInfo: SolarWeatherInfo?,
    isWeatherLoading: Boolean,
    onOpenWeatherForecast: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var currentEpochMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var isLunarMode by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            currentEpochMillis = System.currentTimeMillis()
            val millisToNextSecond = 1_000L - (currentEpochMillis % 1_000L)
            delay(millisToNextSecond.coerceIn(150L, 1_000L))
        }
    }

    val timeText = remember(currentEpochMillis / 1_000L) {
        VietnameseLunarCalendar.formatTimeWithSeconds(currentEpochMillis)
    }
    val solarDateText = remember(currentEpochMillis / 60_000L) {
        VietnameseLunarCalendar.formatSolarToggleLine(currentEpochMillis)
    }
    val lunarDateText = remember(currentEpochMillis / 60_000L) {
        VietnameseLunarCalendar.formatLunarToggleLine(currentEpochMillis)
    }

    val wrapperBackgroundModifier = when (themeMode) {
        SolarThemeMode.ICE_SKY_BLUE_3D -> Modifier.background(
            Brush.verticalGradient(
                colors = listOf(IceSkyStatusBar, Color(0xFFDFF3FF)),
            ),
        )
        SolarThemeMode.LIGHT_NEUMORPHISM -> Modifier.background(LightNeuBase)
        SolarThemeMode.ASH_GRAY_3D -> Modifier.background(AshGrayBase)
        SolarThemeMode.ORIGINAL_WEB -> Modifier.background(Color(0xFF111827))
    }

    val cardSurfaceModifier = when (themeMode) {
        SolarThemeMode.LIGHT_NEUMORPHISM -> Modifier.neumorphicSurface(
            cornerRadius = 16.dp,
            surfaceColor = LightNeuBase,
            borderWidth = 0.dp,
            shadowOffset = 5.dp,
            shadowBlur = 10.dp,
            isLightNeumorphism = true,
        )
        SolarThemeMode.ASH_GRAY_3D -> Modifier.neumorphicSurface(
            cornerRadius = 16.dp,
            surfaceColor = AshGrayBase,
            borderWidth = 0.dp,
            shadowOffset = 5.dp,
            shadowBlur = 10.dp,
            isLightNeumorphism = false,
        )
        SolarThemeMode.ICE_SKY_BLUE_3D -> Modifier.iceGlassSurface(
            cornerRadius = 16.dp,
            surfaceColor = Color(0xC7FFFFFF), // rgba(255, 255, 255, 0.78)
            borderColor = Color(0xEBFFFFFF),
            shadowOffsetY = 5.dp,
            shadowBlur = 12.dp,
        )
        SolarThemeMode.ORIGINAL_WEB -> {
            val shape = RoundedCornerShape(14.dp)
            Modifier
                .clip(shape)
                .background(Color(0xFF1A2230), shape)
                .border(width = 1.dp, color = Color(0xFF2B3648), shape = shape)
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

    val rippleColor = when (themeMode) {
        SolarThemeMode.LIGHT_NEUMORPHISM -> LightNeuAccentOrange
        SolarThemeMode.ASH_GRAY_3D -> AshGrayAccentAmber
        SolarThemeMode.ICE_SKY_BLUE_3D -> IceSkyAccentOcean
        SolarThemeMode.ORIGINAL_WEB -> Color(0xFF34D399)
    }

    val weatherAccentColor = when (themeMode) {
        SolarThemeMode.LIGHT_NEUMORPHISM -> LightNeuAccentOrange
        SolarThemeMode.ASH_GRAY_3D -> AshGrayAccentAmber
        SolarThemeMode.ICE_SKY_BLUE_3D -> IceSkyAccentOcean
        SolarThemeMode.ORIGINAL_WEB -> Color(0xFFFBBF24)
    }

    val lunarHighlightColor = when (themeMode) {
        SolarThemeMode.LIGHT_NEUMORPHISM -> LightNeuAccentOrange
        SolarThemeMode.ASH_GRAY_3D -> AshGrayAccentAmber
        SolarThemeMode.ICE_SKY_BLUE_3D -> IceSkyAccentOcean
        SolarThemeMode.ORIGINAL_WEB -> Color(0xFF34D399)
    }

    val activeDateAnnotated = remember(isLunarMode, solarDateText, lunarDateText, secondaryTextColor, lunarHighlightColor) {
        val rawDate = if (isLunarMode) lunarDateText else solarDateText
        buildAnnotatedString {
            withStyle(
                SpanStyle(
                    color = if (isLunarMode) lunarHighlightColor else secondaryTextColor,
                ),
            ) {
                append(rawDate)
            }
            withStyle(
                SpanStyle(
                    color = lunarHighlightColor,
                    fontWeight = FontWeight.Bold,
                ),
            ) {
                append(" ⇄")
            }
        }
    }

    val toggleCalendarCd = stringResource(R.string.cd_toggle_calendar_mode)
    val weatherOpenForecastCd = stringResource(R.string.cd_open_weather_forecast)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(wrapperBackgroundModifier)
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("solar_info_header_bar"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .then(cardSurfaceModifier)
                .padding(horizontal = 10.dp, vertical = 5.dp),
        ) {
            // Left Column (weight 1.35f): Realtime Clock (HH:mm:ss) & Interactive Tap-to-Toggle Solar <-> Lunar Date
            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1.35f)
                    .clip(RoundedCornerShape(12.dp))
                    .heightIn(min = 48.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = rippleColor),
                        role = Role.Button,
                        onClick = { isLunarMode = !isLunarMode },
                    )
                    .semantics { contentDescription = toggleCalendarCd }
                    .padding(horizontal = 4.dp, vertical = 2.dp)
                    .testTag("header_calendar_toggle_section"),
            ) {
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.3.sp,
                        fontFeatureSettings = "tnum",
                    ),
                    color = primaryTextColor,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("header_realtime_clock"),
                )
                Spacer(modifier = Modifier.height(1.dp))
                AutoResizeCalendarText(
                    text = activeDateAnnotated,
                    defaultFontSize = 11.5.sp,
                    minFontSize = 8.5.sp,
                    color = secondaryTextColor,
                    modifier = Modifier.testTag("header_solar_lunar_date"),
                )
            }

            // Explicit 12.dp breathing gap between Clock/Calendar and Weather so text never collides
            Spacer(modifier = Modifier.width(12.dp))

            // Right Column (weight 0.85f): Live Weather — Tap to open 10-Day Forecast Dialog
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
                modifier = Modifier
                    .weight(0.85f)
                    .clip(RoundedCornerShape(12.dp))
                    .heightIn(min = 48.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = rippleColor),
                        role = Role.Button,
                        onClick = onOpenWeatherForecast,
                    )
                    .semantics { contentDescription = weatherOpenForecastCd }
                    .padding(horizontal = 4.dp, vertical = 2.dp)
                    .testTag("header_weather_section"),
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        if (isWeatherLoading && weatherInfo == null) {
                            CircularProgressIndicator(
                                color = weatherAccentColor,
                                trackColor = when (themeMode) {
                                    SolarThemeMode.ICE_SKY_BLUE_3D -> IceSkyBgMid
                                    SolarThemeMode.LIGHT_NEUMORPHISM -> LightNeuShadow
                                    else -> AshGrayShadowLight
                                },
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(14.dp),
                            )
                        } else {
                            val iconTint = resolveWeatherIconTint(
                                condition = weatherInfo?.condition ?: SolarWeatherCondition.CLEAR_SUNNY,
                                themeMode = themeMode,
                            )
                            Icon(
                                imageVector = resolveWeatherIcon(
                                    weatherInfo?.condition ?: SolarWeatherCondition.CLEAR_SUNNY,
                                ),
                                contentDescription = null,
                                tint = iconTint,
                                modifier = Modifier.size(17.dp),
                            )
                        }

                        Text(
                            text = weatherInfo?.let { "${it.temperatureCelsius}°C" } ?: "--°C",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 15.sp,
                                lineHeight = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = when (themeMode) {
                                SolarThemeMode.ASH_GRAY_3D -> AshGrayAccentAmber
                                SolarThemeMode.ICE_SKY_BLUE_3D -> IceSkyAccentOcean
                                SolarThemeMode.LIGHT_NEUMORPHISM -> LightNeuTextPrimary
                                SolarThemeMode.ORIGINAL_WEB -> Color(0xFFF8FAFC)
                            },
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.testTag("header_weather_temp"),
                        )
                    }

                    Spacer(modifier = Modifier.height(1.dp))

                    Text(
                        text = when {
                            isWeatherLoading && weatherInfo == null -> stringResource(R.string.weather_loading)
                            isWeatherLoading -> stringResource(R.string.weather_updating)
                            weatherInfo != null -> weatherInfo.description
                            else -> stringResource(R.string.weather_tap_forecast)
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.5.sp,
                            lineHeight = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.15).sp,
                        ),
                        color = when {
                            themeMode == SolarThemeMode.ASH_GRAY_3D && weatherInfo != null -> AshGrayAccentEmerald
                            themeMode == SolarThemeMode.ICE_SKY_BLUE_3D && weatherInfo != null -> IceSkyAccentTeal
                            else -> secondaryTextColor
                        },
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("header_weather_desc"),
                    )
                }
            }
        }
    }
}

@Composable
private fun AutoResizeCalendarText(
    text: AnnotatedString,
    defaultFontSize: TextUnit,
    minFontSize: TextUnit,
    color: Color,
    modifier: Modifier = Modifier,
) {
    var fontSize by remember(text) { mutableStateOf(defaultFontSize) }
    var readyToDraw by remember(text) { mutableStateOf(false) }

    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            fontSize = fontSize,
            lineHeight = (fontSize.value + 2.5f).sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.2).sp,
            fontFeatureSettings = "tnum",
        ),
        color = color,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = { result ->
            if (result.hasVisualOverflow && fontSize.value > minFontSize.value) {
                fontSize = (fontSize.value - 0.5f).coerceAtLeast(minFontSize.value).sp
            } else {
                readyToDraw = true
            }
        },
        modifier = modifier.drawWithContent {
            if (readyToDraw) drawContent()
        },
    )
}

internal fun resolveWeatherIcon(condition: SolarWeatherCondition): ImageVector = when (condition) {
    SolarWeatherCondition.CLEAR_SUNNY -> Icons.Rounded.WbSunny
    SolarWeatherCondition.PARTLY_CLOUDY -> Icons.Rounded.WbCloudy
    SolarWeatherCondition.CLOUDY -> Icons.Rounded.Cloud
    SolarWeatherCondition.FOGGY -> Icons.Rounded.FilterDrama
    SolarWeatherCondition.RAINY -> Icons.Rounded.WaterDrop
    SolarWeatherCondition.THUNDERSTORM -> Icons.Rounded.Thunderstorm
}

internal fun resolveWeatherIconTint(
    condition: SolarWeatherCondition,
    themeMode: SolarThemeMode,
): Color = when (condition) {
    SolarWeatherCondition.CLEAR_SUNNY -> when (themeMode) {
        SolarThemeMode.LIGHT_NEUMORPHISM -> Color(0xFFE65100)
        SolarThemeMode.ASH_GRAY_3D -> Color(0xFFFBBF24)
        SolarThemeMode.ICE_SKY_BLUE_3D -> Color(0xFFF59E0B)
        SolarThemeMode.ORIGINAL_WEB -> Color(0xFFFBBF24)
    }
    SolarWeatherCondition.PARTLY_CLOUDY -> when (themeMode) {
        SolarThemeMode.LIGHT_NEUMORPHISM -> Color(0xFFEF6C00)
        SolarThemeMode.ASH_GRAY_3D -> Color(0xFFFCD34D)
        SolarThemeMode.ICE_SKY_BLUE_3D -> Color(0xFF0284C7)
        SolarThemeMode.ORIGINAL_WEB -> Color(0xFF93C5FD)
    }
    SolarWeatherCondition.CLOUDY, SolarWeatherCondition.FOGGY -> when (themeMode) {
        SolarThemeMode.LIGHT_NEUMORPHISM -> Color(0xFF546E7A)
        SolarThemeMode.ASH_GRAY_3D -> Color(0xFF94A3B8)
        SolarThemeMode.ICE_SKY_BLUE_3D -> Color(0xFF3B6988)
        SolarThemeMode.ORIGINAL_WEB -> Color(0xFF94A3B8)
    }
    SolarWeatherCondition.RAINY -> when (themeMode) {
        SolarThemeMode.LIGHT_NEUMORPHISM -> Color(0xFF1565C0)
        SolarThemeMode.ASH_GRAY_3D -> Color(0xFF60A5FA)
        SolarThemeMode.ICE_SKY_BLUE_3D -> Color(0xFF0284C7)
        SolarThemeMode.ORIGINAL_WEB -> Color(0xFF38BDF8)
    }
    SolarWeatherCondition.THUNDERSTORM -> when (themeMode) {
        SolarThemeMode.LIGHT_NEUMORPHISM -> Color(0xFFC62828)
        SolarThemeMode.ASH_GRAY_3D -> Color(0xFFF87171)
        SolarThemeMode.ICE_SKY_BLUE_3D -> Color(0xFFDC2626)
        SolarThemeMode.ORIGINAL_WEB -> Color(0xFFF87171)
    }
}
