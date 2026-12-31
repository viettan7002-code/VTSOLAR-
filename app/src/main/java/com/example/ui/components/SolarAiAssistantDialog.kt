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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeviceThermostat
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WbSunny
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ai.SolarAiAnalysisReport
import com.example.ai.SolarAiEngine
import com.example.ai.SolarAlertSeverity
import com.example.ai.SolarTelemetrySnapshot
import com.example.ui.theme.AshGrayAccentAmber
import com.example.ui.theme.AshGrayAccentEmerald
import com.example.ui.theme.AshGrayTextPrimary
import com.example.ui.theme.AshGrayTextSecondary
import com.example.ui.theme.IceSkyAccentDeepOcean
import com.example.ui.theme.IceSkyAccentOcean
import com.example.ui.theme.IceSkyAccentTeal
import com.example.ui.theme.IceSkyTextPrimary
import com.example.ui.theme.IceSkyTextSecondary
import com.example.ui.theme.LightNeuAccentOrange
import com.example.ui.theme.LightNeuAccentTeal
import com.example.ui.theme.LightNeuTextPrimary
import com.example.ui.theme.LightNeuTextSecondary
import com.example.ui.theme.SolarThemeMode
import com.example.ui.theme.glassNeumorphicBrush
import com.example.ui.theme.solarThemeInsetSurface
import com.example.ui.theme.solarThemeSurface
import com.example.util.SolarWeatherInfo

/**
 * 100% Offline "Trợ lý AI VTSOLAR" Dialog synchronized with all 4 themes.
 * Opened via the injected circular "AI" button beside "VT" on the Home welcome card.
 */
@Composable
fun SolarAiAssistantDialog(
    themeMode: SolarThemeMode,
    telemetry: SolarTelemetrySnapshot?,
    weatherInfo: SolarWeatherInfo?,
    report: SolarAiAnalysisReport,
    isSpeaking: Boolean,
    onRefreshScan: () -> Unit,
    onToggleSpeakReport: () -> Unit,
    onDismiss: () -> Unit,
) {
    val primaryText = when {
        themeMode.isIceGlass -> IceSkyTextPrimary
        themeMode.isLightNeu -> LightNeuTextPrimary
        else -> AshGrayTextPrimary
    }
    val secondaryText = when {
        themeMode.isIceGlass -> IceSkyTextSecondary
        themeMode.isLightNeu -> LightNeuTextSecondary
        else -> AshGrayTextSecondary
    }
    val accentColor = when {
        themeMode.isIceGlass -> IceSkyAccentOcean
        themeMode.isLightNeu -> LightNeuAccentTeal
        else -> AshGrayAccentEmerald
    }
    val warmAccent = when {
        themeMode.isIceGlass -> IceSkyAccentDeepOcean
        themeMode.isLightNeu -> LightNeuAccentOrange
        else -> AshGrayAccentAmber
    }
    val alertRed = Color(0xFFEF4444)
    val alertAmber = Color(0xFFF97316)

    val statusColor = when (report.severity) {
        SolarAlertSeverity.CRITICAL -> alertRed
        SolarAlertSeverity.WARNING -> alertAmber
        SolarAlertSeverity.NORMAL -> accentColor
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 680.dp)
                .solarThemeSurface(
                    themeMode = themeMode,
                    cornerRadius = 24.dp,
                    shadowOffset = 8.dp,
                    shadowBlur = 16.dp,
                    strongIceGlass = true,
                )
                .background(glassNeumorphicBrush(themeMode = themeMode))
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("solar_ai_assistant_dialog"),
        ) {
            // Header Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (report.hasAlert) {
                                Brush.linearGradient(listOf(alertRed, alertAmber))
                            } else {
                                Brush.linearGradient(
                                    when {
                                        themeMode.isIceGlass -> listOf(IceSkyAccentOcean, IceSkyAccentTeal)
                                        themeMode.isLightNeu -> listOf(LightNeuAccentTeal, Color(0xFF0284C7))
                                        else -> listOf(AshGrayAccentEmerald, Color(0xFF0EA5E9))
                                    },
                                )
                            },
                        ),
                ) {
                    Icon(
                        imageVector = if (report.hasAlert) Icons.Rounded.Warning else Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(21.dp),
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.ai_dialog_title),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.ai_dialog_subtitle),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                        color = secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                IconButton(
                    onClick = onRefreshScan,
                    modifier = Modifier.testTag("ai_dialog_refresh_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.ai_action_rescan),
                        tint = accentColor,
                        modifier = Modifier.size(21.dp),
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("ai_dialog_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_close),
                        tint = secondaryText,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }

            // Scrollable Analysis Body
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
            ) {
                // Status Pill Banner
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(statusColor.copy(alpha = if (themeMode.isLightNeu || themeMode.isIceGlass) 0.12f else 0.18f))
                        .border(1.dp, statusColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                ) {
                    Icon(
                        imageVector = if (report.hasAlert) Icons.Rounded.Warning else Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = report.headline,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = statusColor,
                    )
                }

                // Active Alerts List (if any)
                if (report.activeAlerts.isNotEmpty()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        report.activeAlerts.forEach { alert ->
                            val itemColor = if (alert.severity == SolarAlertSeverity.CRITICAL) alertRed else alertAmber
                            Column(
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(itemColor.copy(alpha = if (themeMode.isLightNeu || themeMode.isIceGlass) 0.11f else 0.20f))
                                    .border(1.dp, itemColor.copy(alpha = 0.50f), RoundedCornerShape(14.dp))
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                            ) {
                                Text(
                                    text = alert.title,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                    color = itemColor,
                                )
                                Text(
                                    text = alert.message,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp,
                                    ),
                                    color = primaryText,
                                )
                            }
                        }
                    }
                }

                // Live Telemetry Compact Snapshot Grid (2x2)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AiMetricTile(
                        icon = Icons.Rounded.WbSunny,
                        label = stringResource(R.string.ai_metric_pv),
                        value = telemetry?.pvPowerW?.let { "${SolarAiEngine.formatCleanNumber(it)} W" } ?: "-- W",
                        tint = warmAccent,
                        primaryText = primaryText,
                        secondaryText = secondaryText,
                        themeMode = themeMode,
                        modifier = Modifier.weight(1f),
                    )
                    AiMetricTile(
                        icon = Icons.Rounded.ElectricBolt,
                        label = stringResource(R.string.ai_metric_grid),
                        value = telemetry?.gridPowerW?.let { "${SolarAiEngine.formatCleanNumber(it)} W" } ?: "-- W",
                        tint = accentColor,
                        primaryText = primaryText,
                        secondaryText = secondaryText,
                        themeMode = themeMode,
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    val batteryText = buildString {
                        val v = telemetry?.batteryVoltageV?.takeIf { it > 0.5 }
                        val p = telemetry?.batteryPercent
                        if (v != null) append("${SolarAiEngine.formatOneDecimal(v)}V")
                        if (v != null && p != null) append(" • ")
                        if (p != null) append("$p%")
                        if (isEmpty()) append("--")
                    }
                    AiMetricTile(
                        icon = Icons.Rounded.BatteryChargingFull,
                        label = stringResource(R.string.ai_metric_battery),
                        value = batteryText,
                        tint = accentColor,
                        primaryText = primaryText,
                        secondaryText = secondaryText,
                        themeMode = themeMode,
                        modifier = Modifier.weight(1f),
                    )
                    AiMetricTile(
                        icon = Icons.Rounded.DeviceThermostat,
                        label = stringResource(R.string.ai_metric_temp),
                        value = telemetry?.inverterTempC?.let { "${SolarAiEngine.formatCleanNumber(it)}°C" } ?: "--°C",
                        tint = warmAccent,
                        primaryText = primaryText,
                        secondaryText = secondaryText,
                        themeMode = themeMode,
                        modifier = Modifier.weight(1f),
                    )
                }

                // Instant Natural Vietnamese Overview Card
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .solarThemeInsetSurface(
                            themeMode = themeMode,
                            cornerRadius = 16.dp,
                            shadowOffset = 4.dp,
                            shadowBlur = 8.dp,
                            isActive = false,
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(R.string.ai_section_overview),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = accentColor,
                        )
                    }
                    Text(
                        text = report.overviewSummary,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                        ),
                        color = primaryText,
                    )
                    if (weatherInfo != null) {
                        Text(
                            text = stringResource(
                                R.string.ai_weather_footer,
                                weatherInfo.temperatureCelsius,
                                weatherInfo.description,
                            ),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = secondaryText,
                        )
                    }
                }

                // Smart Load Recommendations Card
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .solarThemeSurface(
                            themeMode = themeMode,
                            cornerRadius = 16.dp,
                            shadowOffset = 4.dp,
                            shadowBlur = 8.dp,
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = warmAccent,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(R.string.ai_section_recommendations),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = warmAccent,
                        )
                    }
                    report.loadRecommendations.forEach { tip ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "•",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = accentColor,
                            )
                            Text(
                                text = tip,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp,
                                ),
                                color = primaryText,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Bottom Action Bar: Speak Report (TTS) + Close
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isSpeaking) {
                                Brush.linearGradient(listOf(alertRed, alertAmber))
                            } else {
                                Brush.linearGradient(
                                    when {
                                        themeMode.isIceGlass -> listOf(IceSkyAccentOcean, IceSkyAccentTeal)
                                        themeMode.isLightNeu -> listOf(LightNeuAccentTeal, Color(0xFF0284C7))
                                        else -> listOf(AshGrayAccentEmerald, Color(0xFF0D9488))
                                    },
                                )
                            },
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = Color.White),
                            role = Role.Button,
                            onClick = onToggleSpeakReport,
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("ai_dialog_speak_button"),
                ) {
                    Icon(
                        imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(
                            if (isSpeaking) R.string.ai_action_stop_speaking else R.string.ai_action_speak_report,
                        ),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .solarThemeSurface(
                            themeMode = themeMode,
                            cornerRadius = 16.dp,
                            shadowOffset = 4.dp,
                            shadowBlur = 8.dp,
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = accentColor),
                            role = Role.Button,
                            onClick = onDismiss,
                        )
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                        .testTag("ai_dialog_dismiss_button"),
                ) {
                    Text(
                        text = stringResource(R.string.action_close),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = primaryText,
                    )
                }
            }
        }
    }
}

@Composable
private fun AiMetricTile(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color,
    primaryText: Color,
    secondaryText: Color,
    themeMode: SolarThemeMode,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = modifier
            .solarThemeSurface(
                themeMode = themeMode,
                cornerRadius = 14.dp,
                shadowOffset = 4.dp,
                shadowBlur = 8.dp,
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = secondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFeatureSettings = "tnum",
            ),
            color = primaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
