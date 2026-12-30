package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.CementGrayBase
import com.example.ui.theme.CementGrayDark
import com.example.ui.theme.EnergyOrange
import com.example.ui.theme.EnergyOrangeLight
import com.example.ui.theme.EnergyOrangeSubtle
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.LightNeuAccentOrange
import com.example.ui.theme.LightNeuBase
import com.example.ui.theme.LightNeuErrorCrimson
import com.example.ui.theme.LightNeuShadow
import com.example.ui.theme.LightNeuTextMuted
import com.example.ui.theme.LightNeuTextPrimary
import com.example.ui.theme.LightNeuTextSecondary
import com.example.ui.theme.LocalSolarThemeMode
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.neumorphicInsetSurface
import com.example.ui.theme.neumorphicSurface
import com.example.util.DownloadedApk
import com.example.util.UpdateDownloadState
import com.example.util.UpdateInfo
import java.util.Locale

@Composable
fun TopEnergyProgressBar(
    progress: Int,
    modifier: Modifier = Modifier,
) {
    val isLightNeu = LocalSolarThemeMode.current.isLightShell
    val visible = progress in 1..99
    val animatedFraction by animateFloatAsState(
        targetValue = (progress / 100f).coerceIn(0f, 1f),
        label = "top_progress_fraction",
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(if (isLightNeu) LightNeuShadow.copy(alpha = 0.55f) else CementGrayDark),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFraction)
                    .height(3.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = if (isLightNeu) {
                                listOf(LightNeuAccentOrange, EnergyOrange)
                            } else {
                                listOf(EnergyOrange, EnergyOrangeLight)
                            },
                        ),
                    ),
            )
        }
    }
}

@Composable
fun InitialLoadingOverlay(
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    val isLightNeu = LocalSolarThemeMode.current.isLightShell
    val bg = if (isLightNeu) LightNeuBase else CementGrayBase
    val titleColor = if (isLightNeu) LightNeuAccentOrange else EnergyOrangeLight
    val subtitleColor = if (isLightNeu) LightNeuTextSecondary else TextSecondary

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier.fillMaxSize(),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(bg)
                .padding(24.dp)
                .testTag("initial_loading_overlay"),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .neumorphicSurface(
                        cornerRadius = 24.dp,
                        surfaceColor = CementGrayBase,
                        borderColor = EnergyOrange,
                        borderWidth = if (isLightNeu) 0.dp else 1.dp,
                        shadowOffset = if (isLightNeu) 7.dp else 6.dp,
                        shadowBlur = if (isLightNeu) 15.dp else 14.dp,
                        isLightNeumorphism = isLightNeu,
                    )
                    .padding(horizontal = 28.dp, vertical = 32.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(88.dp)
                        .then(
                            if (isLightNeu) {
                                Modifier.neumorphicInsetSurface(
                                    cornerRadius = 22.dp,
                                    surfaceColor = LightNeuBase,
                                    shadowOffset = 5.dp,
                                    shadowBlur = 10.dp,
                                )
                            } else {
                                Modifier.neumorphicSurface(
                                    cornerRadius = 22.dp,
                                    surfaceColor = CementGrayDark,
                                    borderColor = EnergyOrange,
                                    borderWidth = 1.dp,
                                    shadowOffset = 4.dp,
                                    shadowBlur = 10.dp,
                                    isActiveGlow = true,
                                )
                            },
                        ),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_foreground),
                        contentDescription = stringResource(R.string.cd_solar_emblem),
                        modifier = Modifier.size(82.dp),
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.initial_loading_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = titleColor,
                    )
                    Text(
                        text = stringResource(R.string.initial_loading_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = subtitleColor,
                        textAlign = TextAlign.Center,
                    )
                }

                CircularProgressIndicator(
                    color = if (isLightNeu) LightNeuAccentOrange else EnergyOrange,
                    trackColor = if (isLightNeu) LightNeuShadow else EnergyOrangeSubtle,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(30.dp),
                )
            }
        }
    }
}

@Composable
fun OfflineErrorOverlay(
    errorDetail: String,
    onRetry: () -> Unit,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLightNeu = LocalSolarThemeMode.current.isLightShell
    val bg = if (isLightNeu) LightNeuBase else CementGrayBase
    val primaryText = if (isLightNeu) LightNeuTextPrimary else TextPrimary
    val secondaryText = if (isLightNeu) LightNeuTextSecondary else TextSecondary
    val mutedText = if (isLightNeu) LightNeuTextMuted else TextMuted
    val accent = if (isLightNeu) LightNeuAccentOrange else EnergyOrangeLight

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(bg)
            .padding(24.dp)
            .testTag("offline_error_overlay"),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp)
                .neumorphicSurface(
                    cornerRadius = 24.dp,
                    surfaceColor = CementGrayBase,
                    borderColor = EnergyOrange,
                    borderWidth = if (isLightNeu) 0.dp else 1.dp,
                    shadowOffset = if (isLightNeu) 7.dp else 6.dp,
                    shadowBlur = if (isLightNeu) 15.dp else 14.dp,
                    isLightNeumorphism = isLightNeu,
                )
                .padding(24.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(64.dp)
                    .then(
                        if (isLightNeu) {
                            Modifier.neumorphicInsetSurface(
                                cornerRadius = 18.dp,
                                surfaceColor = LightNeuBase,
                                shadowOffset = 4.dp,
                                shadowBlur = 8.dp,
                            )
                        } else {
                            Modifier.neumorphicSurface(
                                cornerRadius = 18.dp,
                                surfaceColor = CementGrayDark,
                                borderColor = EnergyOrange,
                                borderWidth = 1.dp,
                                shadowOffset = 4.dp,
                                shadowBlur = 8.dp,
                            )
                        },
                    ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.WifiOff,
                    contentDescription = stringResource(R.string.cd_offline_icon),
                    tint = accent,
                    modifier = Modifier.size(30.dp),
                )
            }

            Text(
                text = stringResource(R.string.error_title),
                style = MaterialTheme.typography.titleLarge,
                color = primaryText,
                textAlign = TextAlign.Center,
            )

            Text(
                text = stringResource(R.string.error_description),
                style = MaterialTheme.typography.bodyMedium,
                color = secondaryText,
                textAlign = TextAlign.Center,
            )

            if (errorDetail.isNotBlank()) {
                Text(
                    text = errorDetail,
                    style = MaterialTheme.typography.labelSmall,
                    color = mutedText,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .then(
                            if (isLightNeu) {
                                Modifier.neumorphicInsetSurface(
                                    cornerRadius = 12.dp,
                                    surfaceColor = LightNeuBase,
                                    shadowOffset = 3.dp,
                                    shadowBlur = 6.dp,
                                )
                            } else {
                                Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CementGrayDark)
                                    .border(0.8.dp, EnergyOrangeSubtle, RoundedCornerShape(10.dp))
                            },
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                NeumorphicDialogButton(
                    text = stringResource(R.string.error_go_home_button),
                    icon = Icons.Rounded.Home,
                    isPrimary = false,
                    testTag = "error_home_button",
                    onClick = onGoHome,
                    modifier = Modifier.weight(1f),
                )
                NeumorphicDialogButton(
                    text = stringResource(R.string.error_retry_button),
                    icon = Icons.Rounded.Refresh,
                    isPrimary = true,
                    testTag = "error_retry_button",
                    onClick = onRetry,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
fun ExitConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirmExit: () -> Unit,
) {
    val isLightNeu = LocalSolarThemeMode.current.isLightShell
    val primaryText = if (isLightNeu) LightNeuTextPrimary else TextPrimary
    val secondaryText = if (isLightNeu) LightNeuTextSecondary else TextSecondary
    val accent = if (isLightNeu) LightNeuAccentOrange else EnergyOrangeLight

    Dialog(onDismissRequest = onDismiss) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
                .neumorphicSurface(
                    cornerRadius = 24.dp,
                    surfaceColor = CementGrayBase,
                    borderColor = EnergyOrange,
                    borderWidth = if (isLightNeu) 0.dp else 1.dp,
                    shadowOffset = if (isLightNeu) 7.dp else 6.dp,
                    shadowBlur = if (isLightNeu) 15.dp else 14.dp,
                    isLightNeumorphism = isLightNeu,
                )
                .padding(22.dp)
                .testTag("exit_confirmation_dialog"),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(52.dp)
                    .then(
                        if (isLightNeu) {
                            Modifier.neumorphicInsetSurface(
                                cornerRadius = 16.dp,
                                surfaceColor = LightNeuBase,
                                shadowOffset = 4.dp,
                                shadowBlur = 8.dp,
                            )
                        } else {
                            Modifier.neumorphicSurface(
                                cornerRadius = 16.dp,
                                surfaceColor = CementGrayDark,
                                borderColor = EnergyOrange,
                                borderWidth = 1.dp,
                                shadowOffset = 3.dp,
                                shadowBlur = 6.dp,
                                isActiveGlow = true,
                            )
                        },
                    ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.PowerSettingsNew,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(26.dp),
                )
            }

            Text(
                text = stringResource(R.string.exit_dialog_title),
                style = MaterialTheme.typography.titleLarge,
                color = primaryText,
                textAlign = TextAlign.Center,
            )

            Text(
                text = stringResource(R.string.exit_dialog_message),
                style = MaterialTheme.typography.bodyMedium,
                color = secondaryText,
                textAlign = TextAlign.Center,
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                NeumorphicDialogButton(
                    text = stringResource(R.string.exit_dialog_cancel),
                    icon = null,
                    isPrimary = false,
                    testTag = "exit_cancel_button",
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
                NeumorphicDialogButton(
                    text = stringResource(R.string.exit_dialog_confirm),
                    icon = null,
                    isPrimary = true,
                    testTag = "exit_confirm_button",
                    onClick = onConfirmExit,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
fun UpdateAvailableDialog(
    updateInfo: UpdateInfo,
    downloadState: UpdateDownloadState,
    onDismiss: () -> Unit,
    onStartDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onLaunchInstaller: (DownloadedApk) -> Unit,
) {
    val isLightNeu = LocalSolarThemeMode.current.isLightShell
    val primaryText = if (isLightNeu) LightNeuTextPrimary else TextPrimary
    val secondaryText = if (isLightNeu) LightNeuTextSecondary else TextSecondary
    val mutedText = if (isLightNeu) LightNeuTextMuted else TextMuted
    val accent = if (isLightNeu) LightNeuAccentOrange else EnergyOrangeLight
    val errorTint = if (isLightNeu) LightNeuErrorCrimson else ErrorCrimson

    val notesText = updateInfo.releaseNotes
        .ifBlank { stringResource(R.string.update_default_notes) }
    val isDownloading = downloadState is UpdateDownloadState.Downloading

    Dialog(
        onDismissRequest = {
            if (!isDownloading) {
                onDismiss()
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = !isDownloading,
            dismissOnClickOutside = !isDownloading,
        ),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 376.dp)
                .neumorphicSurface(
                    cornerRadius = 24.dp,
                    surfaceColor = CementGrayBase,
                    borderColor = EnergyOrange,
                    borderWidth = if (isLightNeu) 0.dp else 1.dp,
                    shadowOffset = if (isLightNeu) 7.dp else 6.dp,
                    shadowBlur = if (isLightNeu) 15.dp else 14.dp,
                    isLightNeumorphism = isLightNeu,
                )
                .padding(22.dp)
                .testTag("update_available_dialog"),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(54.dp)
                    .then(
                        if (isLightNeu) {
                            Modifier.neumorphicInsetSurface(
                                cornerRadius = 16.dp,
                                surfaceColor = LightNeuBase,
                                shadowOffset = 4.dp,
                                shadowBlur = 8.dp,
                            )
                        } else {
                            Modifier.neumorphicSurface(
                                cornerRadius = 16.dp,
                                surfaceColor = CementGrayDark,
                                borderColor = EnergyOrange,
                                borderWidth = 1.dp,
                                shadowOffset = 3.dp,
                                shadowBlur = 6.dp,
                                isActiveGlow = true,
                            )
                        },
                    ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.SystemUpdate,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(28.dp),
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.update_available_title, updateInfo.latestTag),
                    style = MaterialTheme.typography.titleLarge,
                    color = accent,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(
                        R.string.update_available_subtitle,
                        updateInfo.currentVersion,
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = mutedText,
                    textAlign = TextAlign.Center,
                )
            }

            val recessedBoxModifier = if (isLightNeu) {
                Modifier
                    .fillMaxWidth()
                    .neumorphicInsetSurface(
                        cornerRadius = 14.dp,
                        surfaceColor = LightNeuBase,
                        shadowOffset = 4.dp,
                        shadowBlur = 8.dp,
                    )
            } else {
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CementGrayDark)
                    .border(1.dp, EnergyOrangeSubtle, RoundedCornerShape(14.dp))
            }

            when (downloadState) {
                UpdateDownloadState.Idle -> {
                    Text(
                        text = notesText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = secondaryText,
                        textAlign = TextAlign.Start,
                        maxLines = 5,
                        overflow = TextOverflow.Ellipsis,
                        modifier = recessedBoxModifier
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        NeumorphicDialogButton(
                            text = stringResource(R.string.update_action_later),
                            icon = null,
                            isPrimary = false,
                            testTag = "update_later_button",
                            onClick = onDismiss,
                            modifier = Modifier.weight(0.75f),
                        )
                        NeumorphicDialogButton(
                            text = stringResource(R.string.update_action_download),
                            icon = Icons.Rounded.SystemUpdate,
                            isPrimary = true,
                            testTag = "update_download_button",
                            onClick = onStartDownload,
                            modifier = Modifier.weight(1.45f),
                        )
                    }
                }

                is UpdateDownloadState.Downloading -> {
                    val hasTotal = downloadState.totalBytes > 0L && downloadState.progressPercent >= 0
                    val statusLabel = if (hasTotal) {
                        stringResource(R.string.update_downloading_percent, downloadState.progressPercent)
                    } else {
                        stringResource(R.string.update_downloading_indeterminate)
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = recessedBoxModifier
                            .padding(horizontal = 14.dp, vertical = 14.dp)
                            .testTag("update_download_progress_box"),
                    ) {
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                            textAlign = TextAlign.Center,
                        )

                        if (hasTotal) {
                            val animatedProgress by animateFloatAsState(
                                targetValue = (downloadState.progressPercent / 100f).coerceIn(0f, 1f),
                                label = "ota_download_progress",
                            )
                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                color = if (isLightNeu) LightNeuAccentOrange else EnergyOrange,
                                trackColor = if (isLightNeu) LightNeuShadow else EnergyOrangeSubtle,
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                            )
                            Text(
                                text = "${formatMegabytes(downloadState.downloadedBytes)} / ${formatMegabytes(downloadState.totalBytes)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = mutedText,
                            )
                        } else {
                            LinearProgressIndicator(
                                color = if (isLightNeu) LightNeuAccentOrange else EnergyOrange,
                                trackColor = if (isLightNeu) LightNeuShadow else EnergyOrangeSubtle,
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                            )
                            if (downloadState.downloadedBytes > 0L) {
                                Text(
                                    text = formatMegabytes(downloadState.downloadedBytes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = mutedText,
                                )
                            }
                        }
                    }

                    NeumorphicDialogButton(
                        text = stringResource(R.string.update_action_cancel_download),
                        icon = null,
                        isPrimary = false,
                        testTag = "update_cancel_download_button",
                        onClick = onCancelDownload,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                is UpdateDownloadState.ReadyToInstall -> {
                    val savedApk = downloadState.downloadedApk
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = recessedBoxModifier
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                            .testTag("update_saved_path_box"),
                    ) {
                        Text(
                            text = stringResource(R.string.update_download_complete),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = accent,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = stringResource(R.string.update_saved_path_public, savedApk.savedFileName),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = primaryText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("update_saved_path_label"),
                        )
                        Text(
                            text = stringResource(R.string.update_saved_reinstall_hint),
                            style = MaterialTheme.typography.labelSmall,
                            color = mutedText,
                            textAlign = TextAlign.Center,
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        NeumorphicDialogButton(
                            text = stringResource(R.string.update_action_later),
                            icon = null,
                            isPrimary = false,
                            testTag = "update_close_after_download_button",
                            onClick = onDismiss,
                            modifier = Modifier.weight(0.8f),
                        )
                        NeumorphicDialogButton(
                            text = stringResource(R.string.update_action_install_now),
                            icon = Icons.Rounded.SystemUpdate,
                            isPrimary = true,
                            testTag = "update_launch_installer_button",
                            onClick = { onLaunchInstaller(savedApk) },
                            modifier = Modifier.weight(1.35f),
                        )
                    }
                }

                is UpdateDownloadState.Failed -> {
                    Text(
                        text = downloadState.errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = errorTint,
                        textAlign = TextAlign.Center,
                        modifier = recessedBoxModifier
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        NeumorphicDialogButton(
                            text = stringResource(R.string.update_action_later),
                            icon = null,
                            isPrimary = false,
                            testTag = "update_dismiss_failed_button",
                            onClick = onDismiss,
                            modifier = Modifier.weight(0.85f),
                        )
                        NeumorphicDialogButton(
                            text = stringResource(R.string.update_action_retry_download),
                            icon = Icons.Rounded.Refresh,
                            isPrimary = true,
                            testTag = "update_retry_download_button",
                            onClick = onStartDownload,
                            modifier = Modifier.weight(1.25f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun UpdateCheckErrorDialog(
    errorMessage: String,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
) {
    val isLightNeu = LocalSolarThemeMode.current.isLightShell
    val primaryText = if (isLightNeu) LightNeuTextPrimary else TextPrimary
    val errorTint = if (isLightNeu) LightNeuErrorCrimson else ErrorCrimson

    Dialog(onDismissRequest = onDismiss) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 376.dp)
                .neumorphicSurface(
                    cornerRadius = 24.dp,
                    surfaceColor = CementGrayBase,
                    borderColor = EnergyOrange,
                    borderWidth = if (isLightNeu) 0.dp else 1.dp,
                    shadowOffset = if (isLightNeu) 7.dp else 6.dp,
                    shadowBlur = if (isLightNeu) 15.dp else 14.dp,
                    isLightNeumorphism = isLightNeu,
                )
                .padding(22.dp)
                .testTag("update_check_error_dialog"),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(52.dp)
                    .then(
                        if (isLightNeu) {
                            Modifier.neumorphicInsetSurface(
                                cornerRadius = 16.dp,
                                surfaceColor = LightNeuBase,
                                shadowOffset = 4.dp,
                                shadowBlur = 8.dp,
                            )
                        } else {
                            Modifier.neumorphicSurface(
                                cornerRadius = 16.dp,
                                surfaceColor = CementGrayDark,
                                borderColor = ErrorCrimson,
                                borderWidth = 1.dp,
                                shadowOffset = 3.dp,
                                shadowBlur = 6.dp,
                            )
                        },
                    ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.SystemUpdate,
                    contentDescription = null,
                    tint = errorTint,
                    modifier = Modifier.size(26.dp),
                )
            }

            Text(
                text = stringResource(R.string.update_check_error_title),
                style = MaterialTheme.typography.titleLarge,
                color = primaryText,
                textAlign = TextAlign.Center,
            )

            val detailBoxModifier = if (isLightNeu) {
                Modifier
                    .fillMaxWidth()
                    .neumorphicInsetSurface(
                        cornerRadius = 14.dp,
                        surfaceColor = LightNeuBase,
                        shadowOffset = 4.dp,
                        shadowBlur = 8.dp,
                    )
            } else {
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CementGrayDark)
                    .border(1.dp, ErrorCrimson.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            }

            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = errorTint,
                textAlign = TextAlign.Center,
                modifier = detailBoxModifier
                    .padding(horizontal = 12.dp, vertical = 12.dp)
                    .testTag("update_check_error_message"),
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                NeumorphicDialogButton(
                    text = stringResource(R.string.action_close),
                    icon = null,
                    isPrimary = false,
                    testTag = "update_check_error_close_button",
                    onClick = onDismiss,
                    modifier = Modifier.weight(0.85f),
                )
                NeumorphicDialogButton(
                    text = stringResource(R.string.action_retry),
                    icon = Icons.Rounded.Refresh,
                    isPrimary = true,
                    testTag = "update_check_error_retry_button",
                    onClick = onRetry,
                    modifier = Modifier.weight(1.15f),
                )
            }
        }
    }
}

private fun formatMegabytes(bytes: Long): String {
    val mb = bytes.coerceAtLeast(0L) / (1024.0 * 1024.0)
    return String.format(Locale.US, "%.2f MB", mb)
}

@Composable
private fun NeumorphicDialogButton(
    text: String,
    icon: ImageVector?,
    isPrimary: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLightNeu = LocalSolarThemeMode.current.isLightShell
    val contentColor = when {
        isLightNeu && isPrimary -> LightNeuAccentOrange
        isLightNeu -> LightNeuTextPrimary
        isPrimary -> EnergyOrangeLight
        else -> TextPrimary
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .heightIn(min = 48.dp)
            .neumorphicSurface(
                cornerRadius = 16.dp,
                surfaceColor = CementGrayBase,
                borderColor = EnergyOrange,
                borderWidth = if (isLightNeu) 0.dp else 1.dp,
                shadowOffset = if (isLightNeu) 5.dp else 3.dp,
                shadowBlur = if (isLightNeu) 10.dp else 7.dp,
                isActiveGlow = isPrimary && !isLightNeu,
                isLightNeumorphism = isLightNeu,
            )
            .then(
                if (isPrimary && !isLightNeu) {
                    Modifier.background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                EnergyOrange.copy(alpha = 0.25f),
                                EnergyOrangeLight.copy(alpha = 0.16f),
                            ),
                        ),
                    )
                } else {
                    Modifier
                },
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(
                    color = if (isLightNeu) LightNeuAccentOrange else EnergyOrangeLight,
                ),
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .testTag(testTag),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (isPrimary) FontWeight.Bold else FontWeight.SemiBold,
            ),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun NeumorphicStatusToast(
    message: String?,
    modifier: Modifier = Modifier,
) {
    val isLightNeu = LocalSolarThemeMode.current.isLightShell

    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .widthIn(max = 360.dp)
                .neumorphicSurface(
                    cornerRadius = 18.dp,
                    surfaceColor = CementGrayDark,
                    borderColor = EnergyOrange,
                    borderWidth = if (isLightNeu) 0.dp else 1.dp,
                    shadowOffset = if (isLightNeu) 6.dp else 4.dp,
                    shadowBlur = if (isLightNeu) 12.dp else 10.dp,
                    isLightNeumorphism = isLightNeu,
                )
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("status_toast_banner"),
        ) {
            Text(
                text = message.orEmpty(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isLightNeu) FontWeight.SemiBold else FontWeight.Normal,
                ),
                color = if (isLightNeu) LightNeuTextPrimary else TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
