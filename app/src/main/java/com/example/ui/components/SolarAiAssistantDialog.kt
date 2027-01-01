package com.example.ui.components

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Face3
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ai.SolarAiAnalysisReport
import com.example.ai.SolarAiChatMessage
import com.example.ai.SolarAiEngine
import com.example.ai.SolarAiVoiceGender
import com.example.ai.SolarAlertSettings
import com.example.ai.SolarAlertSeverity
import com.example.ai.SolarSystemPage
import com.example.ai.SolarTelemetrySnapshot
import com.example.ui.theme.AshGrayAccentAmber
import com.example.ui.theme.AshGrayAccentEmerald
import com.example.ui.theme.AshGrayShadowDark
import com.example.ui.theme.AshGrayTextPrimary
import com.example.ui.theme.AshGrayTextSecondary
import com.example.ui.theme.IceSkyAccentDeepOcean
import com.example.ui.theme.IceSkyAccentOcean
import com.example.ui.theme.IceSkyAccentTeal
import com.example.ui.theme.IceSkyBgMid
import com.example.ui.theme.IceSkyTextPrimary
import com.example.ui.theme.IceSkyTextSecondary
import com.example.ui.theme.LightNeuAccentOrange
import com.example.ui.theme.LightNeuAccentTeal
import com.example.ui.theme.LightNeuShadow
import com.example.ui.theme.LightNeuTextPrimary
import com.example.ui.theme.LightNeuTextSecondary
import com.example.ui.theme.SolarThemeMode
import com.example.ui.theme.glassNeumorphicBrush
import com.example.ui.theme.solarThemeInsetSurface
import com.example.ui.theme.solarThemeSurface
import com.example.util.SolarWeatherInfo

/**
 * VTSOLAR v3.4 Online Smart Solar AI Assistant Dialog synchronized with all 4 themes.
 * Houses official Google Gemini 2.5 Flash API Key entry (Paste & Save+Connect),
 * independent 12V & 24V telemetry, collapsible "Cài đặt ngưỡng bảo vệ AI" (⚙️) with
 * editable "Hồ sơ hệ thống của tôi", interactive Q&A chat, and natural Vietnamese TTS readout.
 */
@Composable
fun SolarAiAssistantDialog(
    themeMode: SolarThemeMode,
    telemetry: SolarTelemetrySnapshot?,
    weatherInfo: SolarWeatherInfo?,
    report: SolarAiAnalysisReport,
    alertSettings: SolarAlertSettings,
    aiVoiceGender: SolarAiVoiceGender,
    systemProfile: String,
    geminiApiKey: String,
    onlineSummary: String?,
    isOnlineAiLoading: Boolean,
    isOnlineAiActive: Boolean,
    isGeminiOnline: Boolean,
    onlineAiError: String?,
    chatMessages: List<SolarAiChatMessage>,
    isChatReplying: Boolean,
    isSpeaking: Boolean,
    onAdjust12vThreshold: (Float) -> Unit,
    onAdjust24vThreshold: (Float) -> Unit,
    onAdjustHighTempThreshold: (Int) -> Unit,
    onToggleVoiceAlerts: () -> Unit,
    onSelectVoiceGender: (SolarAiVoiceGender) -> Unit,
    onSaveSystemProfile: (String) -> Unit,
    onSaveAndConnectGeminiKey: (String) -> Unit,
    onRefreshScan: () -> Unit,
    onSendQuestion: (String) -> Unit,
    onSpeakMessage: (String) -> Unit,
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

    var questionInput by remember { mutableStateOf("") }
    var isSettingsExpanded by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(chatMessages.size, isChatReplying) {
        if (chatMessages.isNotEmpty()) {
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    fun submitQuestion(raw: String) {
        val trimmed = raw.trim()
        if (trimmed.isBlank() || isChatReplying) return
        questionInput = ""
        keyboardController?.hide()
        onSendQuestion(trimmed)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .heightIn(max = 750.dp)
                .solarThemeSurface(
                    themeMode = themeMode,
                    cornerRadius = 24.dp,
                    shadowOffset = 8.dp,
                    shadowBlur = 16.dp,
                    strongIceGlass = true,
                )
                .background(glassNeumorphicBrush(themeMode = themeMode))
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .testTag("solar_ai_assistant_dialog"),
        ) {
            // Header Row — Full title "Trợ lý AI VTSOLAR" auto-fits without clipping 'R'
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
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
                        modifier = Modifier.size(18.dp),
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 2.dp),
                ) {
                    AutoFitSingleLineText(
                        text = stringResource(R.string.ai_dialog_title),
                        maxFontSize = 15.sp,
                        minFontSize = 8.5.sp,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.2).sp,
                        ),
                        color = primaryText,
                    )
                    AutoFitSingleLineText(
                        text = when {
                            isOnlineAiLoading -> stringResource(R.string.ai_dialog_subtitle_loading)
                            isOnlineAiActive && isGeminiOnline -> stringResource(R.string.ai_dialog_subtitle_gemini)
                            isOnlineAiActive -> stringResource(R.string.ai_dialog_subtitle_online)
                            else -> stringResource(R.string.ai_dialog_subtitle_offline)
                        },
                        maxFontSize = 11.sp,
                        minFontSize = 8.sp,
                        style = MaterialTheme.typography.labelSmall,
                        color = secondaryText,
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
                        modifier = Modifier.size(20.dp),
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
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            // Scrollable Body: Status + Dual 12V/24V Telemetry + Collapsible AI Settings + Commentary + Chat
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(scrollState),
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
                        .padding(horizontal = 11.dp, vertical = 8.dp),
                ) {
                    Icon(
                        imageVector = if (report.hasAlert) Icons.Rounded.Warning else Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(17.dp),
                    )
                    Text(
                        text = report.headline,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 12.5.sp,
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
                                    .padding(horizontal = 11.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    text = alert.title,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 12.5.sp,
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

                // Live Telemetry Compact Snapshot Grid (2x2) — Adaptive for Mạnh Quân (12V/24V) vs Solar IOT 3KW
                val isSolarIotTelemetry = telemetry?.sourceSystem == SolarSystemPage.SOLAR_IOT
                if (isSolarIotTelemetry) {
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
                        val loadVal = telemetry?.loadPowerW ?: telemetry?.gridPowerW
                        AiMetricTile(
                            icon = Icons.Rounded.ElectricBolt,
                            label = stringResource(R.string.ai_metric_load),
                            value = loadVal?.let { "${SolarAiEngine.formatCleanNumber(it)} W" } ?: "-- W",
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
                        val battText = buildString {
                            val v = telemetry?.batteryVoltageV
                            val a = telemetry?.batteryAmpA
                            val p = telemetry?.batteryPercent
                            if (v != null) append("${SolarAiEngine.formatOneDecimal(v)}V")
                            if (a != null) {
                                if (isNotEmpty()) append(" • ")
                                append("${SolarAiEngine.formatOneDecimal(a)}A")
                            } else if (p != null) {
                                if (isNotEmpty()) append(" • ")
                                append("$p%")
                            }
                            if (isEmpty()) append("--")
                        }
                        val cellTempText = buildString {
                            val diff = telemetry?.cellDiffMv
                            val temp = telemetry?.peakInverterTempC
                            if (diff != null) append("${SolarAiEngine.formatCleanNumber(diff)}mV")
                            if (temp != null) {
                                if (isNotEmpty()) append(" • ")
                                append("${SolarAiEngine.formatCleanNumber(temp)}°C")
                            }
                            if (isEmpty()) append("--")
                        }

                        AiMetricTile(
                            icon = Icons.Rounded.BatteryChargingFull,
                            label = stringResource(R.string.ai_metric_battery),
                            value = battText,
                            tint = accentColor,
                            primaryText = primaryText,
                            secondaryText = secondaryText,
                            themeMode = themeMode,
                            modifier = Modifier.weight(1f),
                        )
                        AiMetricTile(
                            icon = Icons.Rounded.Bolt,
                            label = stringResource(R.string.ai_metric_cell_temp),
                            value = cellTempText,
                            tint = warmAccent,
                            primaryText = primaryText,
                            secondaryText = secondaryText,
                            themeMode = themeMode,
                            modifier = Modifier.weight(1f),
                        )
                    }
                } else {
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
                        val sys12Text = buildString {
                            val v12 = telemetry?.system12vVoltageV
                            val t12 = telemetry?.system12vTempC
                            if (v12 != null) append("${SolarAiEngine.formatOneDecimal(v12)}V")
                            if (v12 != null && t12 != null) append(" • ")
                            if (t12 != null) append("${SolarAiEngine.formatCleanNumber(t12)}°C")
                            if (isEmpty()) append("--")
                        }
                        val sys24Text = buildString {
                            val v24 = telemetry?.system24vVoltageV
                            val t24 = telemetry?.system24vTempC ?: telemetry?.inverterTempC?.takeIf { telemetry.system12vTempC == null }
                            if (v24 != null) append("${SolarAiEngine.formatOneDecimal(v24)}V")
                            if (v24 != null && t24 != null) append(" • ")
                            if (t24 != null) append("${SolarAiEngine.formatCleanNumber(t24)}°C")
                            if (isEmpty()) append("--")
                        }
                        val is12vLowNow = telemetry?.system12vVoltageV != null &&
                            telemetry.system12vVoltageV < alertSettings.lowBattery12vThresholdV
                        val is24vLowNow = telemetry?.system24vVoltageV != null &&
                            telemetry.system24vVoltageV < alertSettings.lowBattery24vThresholdV

                        AiMetricTile(
                            icon = Icons.Rounded.BatteryChargingFull,
                            label = stringResource(R.string.ai_metric_system_12v),
                            value = sys12Text,
                            tint = if (is12vLowNow) alertRed else accentColor,
                            primaryText = if (is12vLowNow) alertRed else primaryText,
                            secondaryText = secondaryText,
                            themeMode = themeMode,
                            modifier = Modifier.weight(1f),
                        )
                        AiMetricTile(
                            icon = Icons.Rounded.Bolt,
                            label = stringResource(R.string.ai_metric_system_24v),
                            value = sys24Text,
                            tint = if (is24vLowNow) alertRed else warmAccent,
                            primaryText = if (is24vLowNow) alertRed else primaryText,
                            secondaryText = secondaryText,
                            themeMode = themeMode,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // Collapsible "Cài đặt AI & Ngưỡng bảo vệ" (⚙️): Gemini API Key + Thresholds + Voice + System Profile
                AiProtectionSettingsCard(
                    expanded = isSettingsExpanded,
                    alertSettings = alertSettings,
                    aiVoiceGender = aiVoiceGender,
                    systemProfile = systemProfile,
                    geminiApiKey = geminiApiKey,
                    themeMode = themeMode,
                    primaryText = primaryText,
                    secondaryText = secondaryText,
                    accentColor = accentColor,
                    warmAccent = warmAccent,
                    onToggleExpanded = { isSettingsExpanded = !isSettingsExpanded },
                    onAdjust12vThreshold = onAdjust12vThreshold,
                    onAdjust24vThreshold = onAdjust24vThreshold,
                    onAdjustHighTempThreshold = onAdjustHighTempThreshold,
                    onToggleVoiceAlerts = onToggleVoiceAlerts,
                    onSelectVoiceGender = onSelectVoiceGender,
                    onSaveSystemProfile = onSaveSystemProfile,
                    onSaveAndConnectGeminiKey = { key ->
                        isSettingsExpanded = false
                        onSaveAndConnectGeminiKey(key)
                    },
                )

                // Online AI Commentary Card (Google Gemini 2.5 Flash primary + clear diagnostics + Offline fallback)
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
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(15.dp),
                            )
                            AutoFitSingleLineText(
                                text = stringResource(R.string.ai_section_overview),
                                maxFontSize = 12.5.sp,
                                minFontSize = 9.5.sp,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = accentColor,
                            )
                        }

                        val geminiEmerald = Color(0xFF10B981)
                        val badgeColor = when {
                            isOnlineAiLoading -> accentColor
                            isOnlineAiActive -> geminiEmerald
                            else -> secondaryText
                        }
                        val badgeBgAlpha = when {
                            isOnlineAiActive && !isOnlineAiLoading -> if (themeMode.isLightNeu || themeMode.isIceGlass) 0.15f else 0.22f
                            else -> 0.14f
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(badgeColor.copy(alpha = badgeBgAlpha))
                                .border(
                                    width = 1.dp,
                                    color = if (isOnlineAiActive && !isOnlineAiLoading) geminiEmerald.copy(alpha = 0.55f) else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp),
                                )
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                .testTag("ai_connection_status_badge"),
                        ) {
                            if (isOnlineAiLoading) {
                                CircularProgressIndicator(
                                    color = badgeColor,
                                    strokeWidth = 1.6.dp,
                                    modifier = Modifier.size(11.dp),
                                )
                            } else {
                                Icon(
                                    imageVector = if (isOnlineAiActive) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                                    contentDescription = null,
                                    tint = badgeColor,
                                    modifier = Modifier.size(12.dp),
                                )
                            }
                            Text(
                                text = when {
                                    isOnlineAiLoading -> stringResource(R.string.ai_badge_thinking)
                                    isOnlineAiActive && isGeminiOnline -> stringResource(R.string.ai_badge_online_gemini)
                                    isOnlineAiActive -> stringResource(R.string.ai_badge_online)
                                    else -> stringResource(R.string.ai_badge_offline)
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = badgeColor,
                                maxLines = 1,
                            )
                        }
                    }

                    if (!isOnlineAiLoading && !onlineAiError.isNullOrBlank()) {
                        val isMissingKeyHint = geminiApiKey.isBlank()
                        val diagColor = if (isMissingKeyHint) warmAccent else alertRed
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(diagColor.copy(alpha = if (themeMode.isLightNeu || themeMode.isIceGlass) 0.10f else 0.18f))
                                .border(1.dp, diagColor.copy(alpha = 0.42f), RoundedCornerShape(10.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = diagColor),
                                    role = Role.Button,
                                    onClick = { isSettingsExpanded = true },
                                )
                                .padding(horizontal = 9.dp, vertical = 7.dp)
                                .testTag("ai_error_diagnostic_banner"),
                        ) {
                            Icon(
                                imageVector = if (isMissingKeyHint) Icons.Rounded.Key else Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = diagColor,
                                modifier = Modifier
                                    .padding(top = 1.dp)
                                    .size(14.dp),
                            )
                            Text(
                                text = onlineAiError,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                ),
                                color = diagColor,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    Text(
                        text = onlineSummary?.takeIf { it.isNotBlank() } ?: report.overviewSummary,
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

                // Quick Load Recommendations Card
                if (report.loadRecommendations.isNotEmpty()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .solarThemeSurface(
                                themeMode = themeMode,
                                cornerRadius = 16.dp,
                                shadowOffset = 4.dp,
                                shadowBlur = 8.dp,
                            )
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = warmAccent,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = stringResource(R.string.ai_section_recommendations),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 12.5.sp,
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
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp,
                                    ),
                                    color = primaryText,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }

                // Interactive Free-Form Q&A Chat Section
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .solarThemeInsetSurface(
                            themeMode = themeMode,
                            cornerRadius = 16.dp,
                            shadowOffset = 4.dp,
                            shadowBlur = 8.dp,
                            isActive = false,
                        )
                        .padding(horizontal = 11.dp, vertical = 10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Forum,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = stringResource(R.string.ai_section_chat),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = accentColor,
                        )
                    }

                    if (chatMessages.isEmpty()) {
                        val quickQ1 = stringResource(R.string.ai_quick_question_battery)
                        val quickQ2 = stringResource(R.string.ai_quick_question_load)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            QuickQuestionChip(
                                text = quickQ1,
                                accentColor = accentColor,
                                primaryText = primaryText,
                                themeMode = themeMode,
                                onClick = { submitQuestion(quickQ1) },
                            )
                            QuickQuestionChip(
                                text = quickQ2,
                                accentColor = accentColor,
                                primaryText = primaryText,
                                themeMode = themeMode,
                                onClick = { submitQuestion(quickQ2) },
                            )
                        }
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(7.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            chatMessages.forEach { msg ->
                                AiChatBubble(
                                    message = msg,
                                    accentColor = accentColor,
                                    primaryText = primaryText,
                                    themeMode = themeMode,
                                    onSpeak = { onSpeakMessage(msg.text) },
                                )
                            }
                            if (isChatReplying) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(vertical = 4.dp),
                                ) {
                                    CircularProgressIndicator(
                                        color = accentColor,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = stringResource(R.string.ai_chat_replying),
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                        color = secondaryText,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Free-Form Question Input Bar + Send Button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedTextField(
                    value = questionInput,
                    onValueChange = { questionInput = it },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.ai_chat_input_hint),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = secondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    textStyle = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.5.sp,
                        color = primaryText,
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { submitQuestion(questionInput) }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = secondaryText.copy(alpha = 0.35f),
                        cursorColor = accentColor,
                        focusedTextColor = primaryText,
                        unfocusedTextColor = primaryText,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_chat_question_input"),
                )

                val canSend = questionInput.isNotBlank() && !isChatReplying
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (canSend) {
                                Brush.linearGradient(
                                    when {
                                        themeMode.isIceGlass -> listOf(IceSkyAccentOcean, IceSkyAccentTeal)
                                        themeMode.isLightNeu -> listOf(LightNeuAccentTeal, Color(0xFF0284C7))
                                        else -> listOf(AshGrayAccentEmerald, Color(0xFF0D9488))
                                    },
                                )
                            } else {
                                Brush.linearGradient(
                                    listOf(secondaryText.copy(alpha = 0.25f), secondaryText.copy(alpha = 0.25f)),
                                )
                            },
                        )
                        .clickable(
                            enabled = canSend,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = Color.White),
                            role = Role.Button,
                            onClick = { submitQuestion(questionInput) },
                        )
                        .testTag("ai_chat_send_button"),
                ) {
                    if (isChatReplying) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = stringResource(R.string.ai_chat_send_cd),
                            tint = if (canSend) Color.White else secondaryText,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            // Bottom Action Bar: Speak Report ("Đọc báo cáo") + Close ("Đóng")
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1.45f)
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
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    AutoFitSingleLineText(
                        text = stringResource(
                            if (isSpeaking) R.string.ai_action_stop_speaking else R.string.ai_action_speak_report,
                        ),
                        maxFontSize = 13.sp,
                        minFontSize = 10.5.sp,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                        color = Color.White,
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(0.75f)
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
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("ai_dialog_dismiss_button"),
                ) {
                    AutoFitSingleLineText(
                        text = stringResource(R.string.action_close),
                        maxFontSize = 13.sp,
                        minFontSize = 10.5.sp,
                        style = MaterialTheme.typography.labelLarge.copy(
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
private fun AiProtectionSettingsCard(
    expanded: Boolean,
    alertSettings: SolarAlertSettings,
    aiVoiceGender: SolarAiVoiceGender,
    systemProfile: String,
    geminiApiKey: String,
    themeMode: SolarThemeMode,
    primaryText: Color,
    secondaryText: Color,
    accentColor: Color,
    warmAccent: Color,
    onToggleExpanded: () -> Unit,
    onAdjust12vThreshold: (Float) -> Unit,
    onAdjust24vThreshold: (Float) -> Unit,
    onAdjustHighTempThreshold: (Int) -> Unit,
    onToggleVoiceAlerts: () -> Unit,
    onSelectVoiceGender: (SolarAiVoiceGender) -> Unit,
    onSaveSystemProfile: (String) -> Unit,
    onSaveAndConnectGeminiKey: (String) -> Unit,
) {
    val context = LocalContext.current
    var apiKeyDraft by remember(geminiApiKey) { mutableStateOf(geminiApiKey) }
    var showApiKey by remember { mutableStateOf(false) }
    var pasteFeedback by remember { mutableStateOf<String?>(null) }
    var profileDraft by remember(systemProfile) { mutableStateOf(systemProfile) }
    var justSavedProfile by remember { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val geminiEmerald = Color(0xFF10B981)

    LaunchedEffect(justSavedProfile) {
        if (justSavedProfile) {
            kotlinx.coroutines.delay(2200L)
            justSavedProfile = false
        }
    }

    LaunchedEffect(pasteFeedback) {
        if (pasteFeedback != null) {
            kotlinx.coroutines.delay(2200L)
            pasteFeedback = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .solarThemeSurface(
                themeMode = themeMode,
                cornerRadius = 16.dp,
                shadowOffset = 4.dp,
                shadowBlur = 8.dp,
            )
            .testTag("ai_protection_settings_card"),
    ) {
        // Collapsible Header Row (⚙️ Cài đặt ngưỡng bảo vệ AI)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = accentColor),
                    role = Role.Button,
                    onClick = onToggleExpanded,
                )
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag("ai_protection_settings_toggle"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = null,
                tint = warmAccent,
                modifier = Modifier.size(18.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                AutoFitSingleLineText(
                    text = stringResource(R.string.ai_protection_settings_title),
                    maxFontSize = 13.sp,
                    minFontSize = 10.5.sp,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = primaryText,
                )
                val keyStatus = if (geminiApiKey.isNotBlank()) "Gemini ✓" else "Chưa có Key"
                val voiceTag = if (aiVoiceGender == SolarAiVoiceGender.MALE) "Nam" else "Nữ"
                AutoFitSingleLineText(
                    text = "$keyStatus • $voiceTag • 12V: ${SolarAiEngine.formatOneDecimal(alertSettings.lowBattery12vThresholdV.toDouble())}V • 24V: ${SolarAiEngine.formatOneDecimal(alertSettings.lowBattery24vThresholdV.toDouble())}V",
                    maxFontSize = 10.5.sp,
                    minFontSize = 7.5.sp,
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = secondaryText,
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = secondaryText,
                modifier = Modifier.size(20.dp),
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 6.dp, bottom = 8.dp),
            ) {
                // 0. Hộp nhập "Gemini API Key" ở vị trí trên cùng bên trong mục Cài đặt
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 6.dp, bottom = 4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Key,
                            contentDescription = null,
                            tint = geminiEmerald,
                            modifier = Modifier.size(16.dp),
                        )
                        AutoFitSingleLineText(
                            text = stringResource(R.string.ai_gemini_key_title),
                            maxFontSize = 12.5.sp,
                            minFontSize = 10.sp,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            color = primaryText,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = stringResource(
                                if (geminiApiKey.isNotBlank()) R.string.ai_gemini_key_saved_tag else R.string.ai_gemini_key_missing_tag,
                            ),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = if (geminiApiKey.isNotBlank()) geminiEmerald else warmAccent,
                            maxLines = 1,
                        )
                    }

                    OutlinedTextField(
                        value = apiKeyDraft,
                        onValueChange = {
                            apiKeyDraft = it
                            pasteFeedback = null
                        },
                        placeholder = {
                            Text(
                                text = stringResource(R.string.ai_gemini_key_placeholder),
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                color = secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            color = primaryText,
                        ),
                        singleLine = true,
                        visualTransformation = if (showApiKey) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { showApiKey = !showApiKey },
                                modifier = Modifier.testTag("ai_gemini_key_visibility_toggle"),
                            ) {
                                Icon(
                                    imageVector = if (showApiKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = stringResource(
                                        if (showApiKey) R.string.cd_hide_api_key else R.string.cd_show_api_key,
                                    ),
                                    tint = secondaryText,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                keyboardController?.hide()
                                onSaveAndConnectGeminiKey(apiKeyDraft)
                            },
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = geminiEmerald,
                            unfocusedBorderColor = secondaryText.copy(alpha = 0.35f),
                            cursorColor = geminiEmerald,
                            focusedTextColor = primaryText,
                            unfocusedTextColor = primaryText,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_gemini_api_key_input"),
                    )

                    if (!pasteFeedback.isNullOrBlank()) {
                        Text(
                            text = pasteFeedback!!,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = geminiEmerald,
                        )
                    }

                    // 2 nút bấm gọn gàng ngay bên dưới ô nhập: "Dán Key" & "Lưu & Kết nối"
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        val pastedSuccessMsg = stringResource(R.string.ai_gemini_key_pasted)
                        val clipboardEmptyMsg = stringResource(R.string.ai_gemini_clipboard_empty)

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(0.95f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    accentColor.copy(alpha = if (themeMode.isLightNeu || themeMode.isIceGlass) 0.12f else 0.18f),
                                )
                                .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = accentColor),
                                    role = Role.Button,
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        val clipText = clipboard?.primaryClip
                                            ?.takeIf { it.itemCount > 0 }
                                            ?.getItemAt(0)
                                            ?.coerceToText(context)
                                            ?.toString()
                                            ?.trim()
                                            .orEmpty()
                                        if (clipText.isNotBlank()) {
                                            apiKeyDraft = clipText
                                            pasteFeedback = pastedSuccessMsg
                                        } else {
                                            pasteFeedback = clipboardEmptyMsg
                                        }
                                    },
                                )
                                .padding(horizontal = 10.dp, vertical = 10.dp)
                                .testTag("ai_paste_key_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentPaste,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            AutoFitSingleLineText(
                                text = stringResource(R.string.ai_action_paste_key),
                                maxFontSize = 12.5.sp,
                                minFontSize = 10.sp,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = accentColor,
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1.25f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(geminiEmerald, Color(0xFF059669)),
                                    ),
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = Color.White),
                                    role = Role.Button,
                                    onClick = {
                                        keyboardController?.hide()
                                        onSaveAndConnectGeminiKey(apiKeyDraft)
                                    },
                                )
                                .padding(horizontal = 10.dp, vertical = 10.dp)
                                .testTag("ai_save_connect_key_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            AutoFitSingleLineText(
                                text = stringResource(R.string.ai_action_save_connect_key),
                                maxFontSize = 12.5.sp,
                                minFontSize = 10.sp,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = Color.White,
                            )
                        }
                    }
                }

                HorizontalDivider(
                    color = secondaryText.copy(alpha = 0.22f),
                    modifier = Modifier.padding(top = 4.dp, bottom = 4.dp, end = 6.dp),
                )

                // 1. Ngưỡng pin yếu Hệ 12V (HỆ CỎ 12V) — default 11.7V, step 0.1V
                ThresholdStepperRow(
                    title = stringResource(R.string.ai_settings_12v_label),
                    subtitle = stringResource(R.string.ai_settings_12v_sublabel),
                    valueText = "${SolarAiEngine.formatOneDecimal(alertSettings.lowBattery12vThresholdV.toDouble())}V",
                    primaryText = primaryText,
                    secondaryText = secondaryText,
                    valueColor = accentColor,
                    decreaseCd = stringResource(R.string.cd_decrease_12v_threshold),
                    increaseCd = stringResource(R.string.cd_increase_12v_threshold),
                    decreaseTag = "ai_12v_decrease_btn",
                    increaseTag = "ai_12v_increase_btn",
                    valueTag = "ai_12v_threshold_val",
                    onDecrease = { onAdjust12vThreshold(alertSettings.lowBattery12vThresholdV - 0.1f) },
                    onIncrease = { onAdjust12vThreshold(alertSettings.lowBattery12vThresholdV + 0.1f) },
                )

                // 2. Ngưỡng pin yếu Hệ 24V (HÒA LƯỚI) — default 24.0V, step 0.1V
                ThresholdStepperRow(
                    title = stringResource(R.string.ai_settings_24v_label),
                    subtitle = stringResource(R.string.ai_settings_24v_sublabel),
                    valueText = "${SolarAiEngine.formatOneDecimal(alertSettings.lowBattery24vThresholdV.toDouble())}V",
                    primaryText = primaryText,
                    secondaryText = secondaryText,
                    valueColor = warmAccent,
                    decreaseCd = stringResource(R.string.cd_decrease_24v_threshold),
                    increaseCd = stringResource(R.string.cd_increase_24v_threshold),
                    decreaseTag = "ai_24v_decrease_btn",
                    increaseTag = "ai_24v_increase_btn",
                    valueTag = "ai_24v_threshold_val",
                    onDecrease = { onAdjust24vThreshold(alertSettings.lowBattery24vThresholdV - 0.1f) },
                    onIncrease = { onAdjust24vThreshold(alertSettings.lowBattery24vThresholdV + 0.1f) },
                )

                // 3. Ngưỡng biến tần quá nhiệt — default 55°C, step 1°C
                ThresholdStepperRow(
                    title = stringResource(R.string.ai_settings_high_temp_label),
                    subtitle = stringResource(R.string.ai_settings_high_temp_sublabel),
                    valueText = "${alertSettings.highTempThresholdC}°C",
                    primaryText = primaryText,
                    secondaryText = secondaryText,
                    valueColor = warmAccent,
                    decreaseCd = stringResource(R.string.cd_decrease_temp_threshold),
                    increaseCd = stringResource(R.string.cd_increase_temp_threshold),
                    decreaseTag = "ai_temp_decrease_btn",
                    increaseTag = "ai_temp_increase_btn",
                    valueTag = "ai_temp_threshold_val",
                    onDecrease = { onAdjustHighTempThreshold(alertSettings.highTempThresholdC - 1) },
                    onIncrease = { onAdjustHighTempThreshold(alertSettings.highTempThresholdC + 1) },
                )

                // 4. Công tắc bật/tắt Giọng nói cảnh báo (Tiếng Việt)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = accentColor),
                            role = Role.Switch,
                            onClick = onToggleVoiceAlerts,
                        )
                        .padding(end = 6.dp)
                        .testTag("ai_dialog_voice_toggle_row"),
                ) {
                    Text(
                        text = stringResource(R.string.ai_settings_voice_alerts),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = if (alertSettings.voiceAlertsEnabled) FontWeight.Bold else FontWeight.SemiBold,
                        ),
                        color = if (alertSettings.voiceAlertsEnabled) primaryText else secondaryText,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = alertSettings.voiceAlertsEnabled,
                        onCheckedChange = { onToggleVoiceAlerts() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = accentColor,
                            uncheckedThumbColor = secondaryText,
                            uncheckedTrackColor = when {
                                themeMode.isIceGlass -> IceSkyBgMid
                                themeMode.isLightNeu -> LightNeuShadow.copy(alpha = 0.65f)
                                else -> AshGrayShadowDark
                            },
                            uncheckedBorderColor = Color.Transparent,
                        ),
                        modifier = Modifier.testTag("switch_ai_voice_alerts"),
                    )
                }

                // 4b. Tùy chọn Giọng đọc Trợ lý AI: Nữ (Bả) / Nam (Ổng)
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, end = 6.dp, bottom = 2.dp)
                        .testTag("ai_voice_gender_selector"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RecordVoiceOver,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(16.dp),
                        )
                        AutoFitSingleLineText(
                            text = stringResource(R.string.ai_voice_gender_title),
                            maxFontSize = 12.sp,
                            minFontSize = 10.sp,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            color = primaryText,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        val voiceOptions = listOf(
                            Triple(
                                SolarAiVoiceGender.FEMALE,
                                stringResource(R.string.ai_voice_female_label),
                                Icons.Rounded.Face3,
                            ),
                            Triple(
                                SolarAiVoiceGender.MALE,
                                stringResource(R.string.ai_voice_male_label),
                                Icons.Rounded.Face,
                            ),
                        )
                        voiceOptions.forEach { (gender, label, iconVector) ->
                            val isSelected = aiVoiceGender == gender
                            val optionAccent = if (gender == SolarAiVoiceGender.FEMALE) accentColor else warmAccent
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) {
                                            optionAccent.copy(alpha = if (themeMode.isLightNeu || themeMode.isIceGlass) 0.16f else 0.24f)
                                        } else {
                                            secondaryText.copy(alpha = if (themeMode.isLightNeu || themeMode.isIceGlass) 0.08f else 0.12f)
                                        },
                                    )
                                    .border(
                                        width = if (isSelected) 1.4.dp else 1.dp,
                                        color = if (isSelected) optionAccent else secondaryText.copy(alpha = 0.28f),
                                        shape = RoundedCornerShape(12.dp),
                                    )
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = ripple(color = optionAccent),
                                        role = Role.RadioButton,
                                        onClick = { onSelectVoiceGender(gender) },
                                    )
                                    .padding(horizontal = 8.dp, vertical = 8.dp)
                                    .testTag("ai_voice_gender_${gender.storageKey}"),
                            ) {
                                Icon(
                                    imageVector = iconVector,
                                    contentDescription = null,
                                    tint = if (isSelected) optionAccent else secondaryText,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                AutoFitSingleLineText(
                                    text = label,
                                    maxFontSize = 12.sp,
                                    minFontSize = 9.5.sp,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    ),
                                    color = if (isSelected) optionAccent else primaryText,
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(
                    color = secondaryText.copy(alpha = 0.22f),
                    modifier = Modifier.padding(top = 6.dp, bottom = 6.dp, end = 6.dp),
                )

                // 5. Hồ sơ hệ thống của tôi (lưu vào SharedPreferences, gửi kèm cho AI)
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 6.dp, bottom = 4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Description,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(16.dp),
                        )
                        AutoFitSingleLineText(
                            text = stringResource(R.string.ai_system_profile_title),
                            maxFontSize = 12.5.sp,
                            minFontSize = 10.sp,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            color = primaryText,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Text(
                        text = stringResource(R.string.ai_system_profile_hint),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.5.sp,
                            lineHeight = 14.sp,
                        ),
                        color = secondaryText,
                    )

                    OutlinedTextField(
                        value = profileDraft,
                        onValueChange = {
                            profileDraft = it
                            if (justSavedProfile) justSavedProfile = false
                        },
                        placeholder = {
                            Text(
                                text = stringResource(R.string.ai_system_profile_placeholder),
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                color = secondaryText,
                            )
                        },
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = primaryText,
                        ),
                        minLines = 4,
                        maxLines = 8,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentColor,
                            unfocusedBorderColor = secondaryText.copy(alpha = 0.35f),
                            cursorColor = accentColor,
                            focusedTextColor = primaryText,
                            unfocusedTextColor = primaryText,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_system_profile_input"),
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(
                                    when {
                                        justSavedProfile -> listOf(Color(0xFF16A34A), Color(0xFF059669))
                                        themeMode.isIceGlass -> listOf(IceSkyAccentOcean, IceSkyAccentTeal)
                                        themeMode.isLightNeu -> listOf(LightNeuAccentTeal, Color(0xFF0284C7))
                                        else -> listOf(AshGrayAccentEmerald, Color(0xFF0D9488))
                                    },
                                ),
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = Color.White),
                                role = Role.Button,
                                onClick = {
                                    keyboardController?.hide()
                                    onSaveSystemProfile(profileDraft)
                                    justSavedProfile = true
                                },
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("ai_save_profile_button"),
                    ) {
                        Icon(
                            imageVector = if (justSavedProfile) Icons.Rounded.CheckCircle else Icons.Rounded.Save,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        AutoFitSingleLineText(
                            text = stringResource(
                                if (justSavedProfile) R.string.status_ai_profile_saved else R.string.ai_action_save_profile,
                            ),
                            maxFontSize = 13.sp,
                            minFontSize = 10.5.sp,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThresholdStepperRow(
    title: String,
    subtitle: String,
    valueText: String,
    primaryText: Color,
    secondaryText: Color,
    valueColor: Color,
    decreaseCd: String,
    increaseCd: String,
    decreaseTag: String,
    increaseTag: String,
    valueTag: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            AutoFitSingleLineText(
                text = title,
                maxFontSize = 12.sp,
                minFontSize = 10.sp,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = primaryText,
            )
            AutoFitSingleLineText(
                text = subtitle,
                maxFontSize = 10.sp,
                minFontSize = 8.5.sp,
                style = MaterialTheme.typography.labelSmall,
                color = secondaryText,
            )
        }
        IconButton(
            onClick = onDecrease,
            modifier = Modifier.testTag(decreaseTag),
        ) {
            Icon(
                imageVector = Icons.Rounded.Remove,
                contentDescription = decreaseCd,
                tint = primaryText,
                modifier = Modifier.size(18.dp),
            )
        }
        Text(
            text = valueText,
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFeatureSettings = "tnum",
            ),
            color = valueColor,
            maxLines = 1,
            modifier = Modifier.testTag(valueTag),
        )
        IconButton(
            onClick = onIncrease,
            modifier = Modifier.testTag(increaseTag),
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = increaseCd,
                tint = primaryText,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun QuickQuestionChip(
    text: String,
    accentColor: Color,
    primaryText: Color,
    themeMode: SolarThemeMode,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(accentColor.copy(alpha = if (themeMode.isLightNeu || themeMode.isIceGlass) 0.10f else 0.14f))
            .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = accentColor),
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(14.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            ),
            color = primaryText,
        )
    }
}

@Composable
private fun AiChatBubble(
    message: SolarAiChatMessage,
    accentColor: Color,
    primaryText: Color,
    themeMode: SolarThemeMode,
    onSpeak: () -> Unit,
) {
    val isUser = message.isUser
    Row(
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        modifier = Modifier.fillMaxWidth(),
    ) {
        if (isUser) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 14.dp, bottomEnd = 4.dp))
                    .background(accentColor.copy(alpha = if (themeMode.isLightNeu || themeMode.isIceGlass) 0.16f else 0.24f))
                    .border(1.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 14.dp, bottomEnd = 4.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 17.sp,
                    ),
                    color = primaryText,
                )
            }
        } else {
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 4.dp, bottomEnd = 14.dp))
                    .solarThemeSurface(
                        themeMode = themeMode,
                        cornerRadius = 14.dp,
                        shadowOffset = 3.dp,
                        shadowBlur = 6.dp,
                    )
                    .padding(start = 10.dp, top = 6.dp, bottom = 6.dp, end = 2.dp),
            ) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        lineHeight = 17.5.sp,
                    ),
                    color = primaryText,
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 2.dp),
                )
                IconButton(onClick = onSpeak) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = stringResource(R.string.ai_action_speak_reply_cd),
                        tint = accentColor,
                        modifier = Modifier.size(18.dp),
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
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(13.dp),
            )
            AutoFitSingleLineText(
                text = label,
                maxFontSize = 11.sp,
                minFontSize = 9.sp,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                ),
                color = secondaryText,
            )
        }
        AutoFitSingleLineText(
            text = value,
            maxFontSize = 14.sp,
            minFontSize = 11.sp,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontFeatureSettings = "tnum",
            ),
            color = primaryText,
        )
    }
}

@Composable
private fun AutoFitSingleLineText(
    text: String,
    maxFontSize: TextUnit,
    minFontSize: TextUnit,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    var currentSize by remember(text, maxFontSize) { mutableStateOf(maxFontSize) }
    Text(
        text = text,
        style = style.copy(fontSize = currentSize),
        color = color,
        maxLines = 1,
        softWrap = false,
        overflow = overflow,
        onTextLayout = { result ->
            val containerWidth = result.size.width.toFloat()
            val lineRight = if (result.lineCount > 0) result.getLineRight(0) else 0f
            val isOverflowing = result.didOverflowWidth ||
                result.hasVisualOverflow ||
                (containerWidth > 0f && lineRight > containerWidth)
            if (isOverflowing && currentSize > minFontSize) {
                val targetValue = if (containerWidth > 0f && lineRight > containerWidth) {
                    val ratio = ((containerWidth * 0.94f) / lineRight).coerceIn(0.65f, 0.94f)
                    (currentSize.value * ratio).coerceAtLeast(minFontSize.value)
                } else {
                    (currentSize.value - 0.75f).coerceAtLeast(minFontSize.value)
                }
                if (targetValue < currentSize.value - 0.05f) {
                    currentSize = targetValue.sp
                }
            }
        },
        modifier = modifier,
    )
}
