package com.example.ui.components

import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.SolarPreferencesRepository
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

/**
 * Theme-synchronized dialog for entering, pasting, validating, and saving the
 * **Hệ Độc Lập 3KW (Solar IOT)** web URL in SharedPreferences.
 */
@Composable
fun SolarIotUrlDialog(
    themeMode: SolarThemeMode,
    currentUrl: String,
    openImmediatelyAfterSave: Boolean,
    onSaveUrl: (normalizedUrl: String, openImmediately: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var urlDraft by remember(currentUrl) { mutableStateOf(currentUrl) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var isFeedbackError by remember { mutableStateOf(false) }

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
        themeMode.isLightNeu -> LightNeuAccentOrange
        else -> AshGrayAccentAmber
    }
    val secondaryAccent = when {
        themeMode.isIceGlass -> IceSkyAccentTeal
        themeMode.isLightNeu -> LightNeuAccentTeal
        else -> AshGrayAccentEmerald
    }
    val errorRed = Color(0xFFEF4444)

    fun attemptSave() {
        val validated = SolarPreferencesRepository.normalizeAndValidateSolarIotUrl(urlDraft)
        if (validated == null) {
            isFeedbackError = true
            feedbackMessage = context.getString(R.string.solar_iot_url_invalid)
            return
        }
        keyboardController?.hide()
        onSaveUrl(validated, openImmediatelyAfterSave)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .solarThemeSurface(
                    themeMode = themeMode,
                    cornerRadius = 24.dp,
                    shadowOffset = 8.dp,
                    shadowBlur = 16.dp,
                    strongIceGlass = true,
                )
                .background(glassNeumorphicBrush(themeMode = themeMode))
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("solar_iot_url_dialog"),
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .solarThemeSurface(
                            themeMode = themeMode,
                            cornerRadius = 19.dp,
                            shadowOffset = 4.dp,
                            shadowBlur = 8.dp,
                            strongIceGlass = true,
                        ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp),
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.solar_iot_dialog_title),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.solar_iot_dialog_subtitle),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp,
                        ),
                        color = secondaryText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("solar_iot_dialog_close"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_close),
                        tint = secondaryText,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            // URL Input Field
            OutlinedTextField(
                value = urlDraft,
                onValueChange = {
                    urlDraft = it
                    feedbackMessage = null
                    isFeedbackError = false
                },
                placeholder = {
                    Text(
                        text = stringResource(R.string.solar_iot_url_placeholder),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                        color = secondaryText.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Link,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp),
                    )
                },
                singleLine = true,
                isError = isFeedbackError,
                textStyle = TextStyle(
                    fontSize = 13.sp,
                    color = primaryText,
                    fontWeight = FontWeight.Medium,
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = { attemptSave() },
                ),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = secondaryText.copy(alpha = 0.35f),
                    errorBorderColor = errorRed,
                    focusedTextColor = primaryText,
                    unfocusedTextColor = primaryText,
                    cursorColor = accentColor,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("solar_iot_url_input"),
            )

            // Validation / Clipboard Feedback
            val note = feedbackMessage
            if (!note.isNullOrBlank()) {
                val noteColor = if (isFeedbackError) errorRed else secondaryAccent
                Text(
                    text = note,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = noteColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(noteColor.copy(alpha = 0.12f))
                        .border(1.dp, noteColor.copy(alpha = 0.32f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("solar_iot_url_feedback"),
                )
            }

            // Action Buttons: [Dán Link] + [Lưu & Mở ngay]
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                // Button 1: Dán Link from ClipboardManager
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(0.9f)
                        .heightIn(min = 48.dp)
                        .solarThemeSurface(
                            themeMode = themeMode,
                            cornerRadius = 14.dp,
                            shadowOffset = 4.dp,
                            shadowBlur = 8.dp,
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = accentColor),
                            role = Role.Button,
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                val pasted = clipboard?.primaryClip
                                    ?.takeIf { it.itemCount > 0 }
                                    ?.getItemAt(0)
                                    ?.coerceToText(context)
                                    ?.toString()
                                    ?.trim()
                                    .orEmpty()
                                if (pasted.isNotEmpty()) {
                                    urlDraft = pasted
                                    isFeedbackError = false
                                    feedbackMessage = context.getString(R.string.solar_iot_url_pasted)
                                } else {
                                    isFeedbackError = true
                                    feedbackMessage = context.getString(R.string.ai_gemini_clipboard_empty)
                                }
                            },
                        )
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("solar_iot_paste_link_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentPaste,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.solar_iot_action_paste),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // Button 2: Lưu & Mở ngay (or Lưu địa chỉ)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1.3f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                colors = when {
                                    themeMode.isIceGlass -> listOf(IceSkyAccentOcean, IceSkyAccentDeepOcean)
                                    themeMode.isLightNeu -> listOf(LightNeuAccentOrange, Color(0xFFD84315))
                                    else -> listOf(AshGrayAccentEmerald, Color(0xFF059669))
                                },
                            ),
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = Color.White),
                            role = Role.Button,
                            onClick = { attemptSave() },
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("solar_iot_save_open_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(
                            if (openImmediatelyAfterSave) R.string.solar_iot_action_save_open
                            else R.string.solar_iot_action_save,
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
            }
        }
    }
}
