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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeviceThermostat
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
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
 * VTSOLAR v3.0 Online Smart Solar AI Assistant Dialog synchronized with all 4 themes.
 * Displays live regex-extracted telemetry, Pollinations AI natural Vietnamese analysis (with
 * offline fallback), interactive Q&A chat input, and natural Vietnamese TTS voice readout.
 */
@Composable
fun SolarAiAssistantDialog(
    themeMode: SolarThemeMode,
    telemetry: SolarTelemetrySnapshot?,
    weatherInfo: SolarWeatherInfo?,
    report: SolarAiAnalysisReport,
    onlineSummary: String?,
    isOnlineAiLoading: Boolean,
    isOnlineAiActive: Boolean,
    chatMessages: List<SolarAiChatMessage>,
    isChatReplying: Boolean,
    isSpeaking: Boolean,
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
                .heightIn(max = 730.dp)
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
            // Header Row — Full title "Trợ lý AI VTSOLAR" auto-fits cleanly without truncation
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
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
                        modifier = Modifier.size(19.dp),
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(modifier = Modifier.weight(1f)) {
                    AutoFitSingleLineText(
                        text = stringResource(R.string.ai_dialog_title),
                        maxFontSize = 15.5.sp,
                        minFontSize = 12.sp,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = primaryText,
                    )
                    AutoFitSingleLineText(
                        text = when {
                            isOnlineAiLoading -> stringResource(R.string.ai_dialog_subtitle_loading)
                            isOnlineAiActive -> stringResource(R.string.ai_dialog_subtitle_online)
                            else -> stringResource(R.string.ai_dialog_subtitle_offline)
                        },
                        maxFontSize = 11.sp,
                        minFontSize = 9.sp,
                        style = MaterialTheme.typography.labelSmall,
                        color = secondaryText,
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

            // Scrollable Body: Status + Telemetry + AI Commentary + Recommendations + Q&A Chat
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

                // Online AI Commentary Card (with instant Offline fallback)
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
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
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
                                minFontSize = 10.5.sp,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = accentColor,
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(accentColor.copy(alpha = 0.14f))
                                .padding(horizontal = 7.dp, vertical = 3.dp),
                        ) {
                            if (isOnlineAiLoading) {
                                CircularProgressIndicator(
                                    color = accentColor,
                                    strokeWidth = 1.6.dp,
                                    modifier = Modifier.size(11.dp),
                                )
                            } else {
                                Icon(
                                    imageVector = if (isOnlineAiActive) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(12.dp),
                                )
                            }
                            Text(
                                text = when {
                                    isOnlineAiLoading -> stringResource(R.string.ai_badge_thinking)
                                    isOnlineAiActive -> stringResource(R.string.ai_badge_online)
                                    else -> stringResource(R.string.ai_badge_offline)
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = accentColor,
                                maxLines = 1,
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

                // Quick Load Recommendations Card (shown cleanly below summary)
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
                        // One-tap suggestion chips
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

            // Free-Form Question Input Bar + Send Button (always reachable above action buttons)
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

            // Bottom Action Bar: Speak Report ("Đọc báo cáo") + Close ("Đóng") — never truncated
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
) {
    var currentSize by remember(text, maxFontSize) { mutableStateOf(maxFontSize) }
    Text(
        text = text,
        style = style.copy(fontSize = currentSize),
        color = color,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Clip,
        onTextLayout = { result ->
            if (result.hasVisualOverflow && currentSize > minFontSize) {
                currentSize = (currentSize.value - 0.5f).coerceAtLeast(minFontSize.value).sp
            }
        },
        modifier = modifier,
    )
}
