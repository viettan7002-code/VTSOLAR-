package com.example.ui.components

import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.AshGrayAccentEmerald
import com.example.ui.theme.AshGrayBase
import com.example.ui.theme.AshGrayTextPrimary
import com.example.ui.theme.AshGrayTextSecondary
import com.example.ui.theme.IceSkyAccentOcean
import com.example.ui.theme.IceSkyStatusBar
import com.example.ui.theme.IceSkyTextPrimary
import com.example.ui.theme.IceSkyTextSecondary
import com.example.ui.theme.LightNeuAccentOrange
import com.example.ui.theme.LightNeuBase
import com.example.ui.theme.LightNeuTextPrimary
import com.example.ui.theme.LightNeuTextSecondary
import com.example.ui.theme.SolarThemeMode
import com.example.webview.VTSolarWebView

/**
 * Full-screen Jetpack Compose [Dialog] hosting the child [VTSolarWebView] created by
 * `WebChromeClient.onCreateWindow` (for Google OAuth sign-in on SolarIOT and Mạnh Quân Solar).
 *
 * Rendering inside a dedicated top-level [Dialog] window guarantees the OAuth WebView always
 * attaches cleanly above the parent hardware-accelerated WebViews (eliminating black-screen hangs)
 * and includes a top-right Close (X) button plus Back navigation support.
 */
@Composable
fun OAuthPopupDialog(
    popupWebView: VTSolarWebView,
    hostLabel: String,
    progress: Int,
    themeMode: SolarThemeMode,
    onNavigateBack: () -> Unit,
    onClose: () -> Unit,
) {
    val barBg = when {
        themeMode.isIceGlass -> IceSkyStatusBar
        themeMode.isLightNeu -> LightNeuBase
        else -> AshGrayBase
    }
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
        else -> AshGrayAccentEmerald
    }

    Dialog(
        onDismissRequest = onNavigateBack,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        LaunchedEffect(popupWebView) {
            popupWebView.post {
                popupWebView.activateForInputFocus()
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(barBg)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .testTag("oauth_popup_dialog"),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(barBg)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.testTag("oauth_popup_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_oauth_popup_back),
                        tint = primaryText,
                        modifier = Modifier.size(21.dp),
                    )
                }

                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp),
                )

                Spacer(modifier = Modifier.width(6.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.oauth_popup_title),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (hostLabel.isNotBlank()) {
                        Text(
                            text = hostLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = secondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("oauth_popup_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_oauth_popup_close),
                        tint = primaryText,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            if (progress in 1..99) {
                LinearProgressIndicator(
                    progress = { (progress / 100f).coerceIn(0f, 1f) },
                    color = accentColor,
                    trackColor = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .background(Color.White),
            ) {
                // key(popupWebView) ensures every new onCreateWindow WebView mounts cleanly
                key(popupWebView) {
                    AndroidView(
                        factory = {
                            (popupWebView.parent as? ViewGroup)?.removeView(popupWebView)
                            popupWebView.apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                )
                                visibility = android.view.View.VISIBLE
                                activateForInputFocus()
                            }
                        },
                        update = { wv ->
                            wv.visibility = android.view.View.VISIBLE
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("oauth_popup_webview"),
                    )
                }
            }
        }
    }
}
