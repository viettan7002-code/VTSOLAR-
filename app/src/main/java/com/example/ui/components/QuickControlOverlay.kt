package com.example.ui.components

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.data.SolarPreferencesRepository
import com.example.ui.theme.AshGrayAccentAmber
import com.example.ui.theme.AshGrayAccentEmerald
import com.example.ui.theme.AshGrayShadowDark
import com.example.ui.theme.AshGrayShadowLight
import com.example.ui.theme.AshGrayTextMuted
import com.example.ui.theme.AshGrayTextPrimary
import com.example.ui.theme.AshGrayTextSecondary
import com.example.ui.theme.IceSkyAccentDeepOcean
import com.example.ui.theme.IceSkyAccentOcean
import com.example.ui.theme.IceSkyAccentTeal
import com.example.ui.theme.IceSkyBgMid
import com.example.ui.theme.IceSkyGlassActiveBorder
import com.example.ui.theme.IceSkyTextMuted
import com.example.ui.theme.IceSkyTextPrimary
import com.example.ui.theme.IceSkyTextSecondary
import com.example.ui.theme.LightNeuAccentOrange
import com.example.ui.theme.LightNeuShadow
import com.example.ui.theme.LightNeuTextMuted
import com.example.ui.theme.LightNeuTextPrimary
import com.example.ui.theme.LightNeuTextSecondary
import com.example.ui.theme.SolarThemeMode
import com.example.ui.theme.glassNeumorphicBrush
import com.example.ui.theme.solarThemeInsetSurface
import com.example.ui.theme.solarThemeSurface
import kotlin.math.roundToInt

private const val FAB_PREFS_NAME = "vtsolar_floating_fab_prefs"
private const val KEY_FAB_OFFSET_X = "fab_offset_x_px"
private const val KEY_FAB_OFFSET_Y = "fab_offset_y_px"
private const val KEY_FAB_HAS_SAVED = "fab_has_saved_position"

@Composable
fun QuickControlOverlay(
    isExpanded: Boolean,
    keepScreenOn: Boolean,
    showInfoHeaderBar: Boolean,
    themeMode: SolarThemeMode,
    autoDayNightTheme: Boolean,
    solarIotUrl: String,
    isCheckingUpdate: Boolean,
    onToggleMenu: () -> Unit,
    onCloseMenu: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    onGoHome: () -> Unit,
    onOpenSolarIotUrlSettings: () -> Unit,
    onToggleKeepScreenOn: () -> Unit,
    onToggleShowInfoHeaderBar: () -> Unit,
    onToggleAutoDayNightTheme: () -> Unit,
    onSelectThemeMode: (SolarThemeMode) -> Unit,
    onCaptureAndShare: () -> Unit,
    onCheckUpdate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val prefs = remember(context) {
        context.applicationContext.getSharedPreferences(FAB_PREFS_NAME, Context.MODE_PRIVATE)
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val containerWidthPx = with(density) { maxWidth.toPx() }
        val containerHeightPx = with(density) { maxHeight.toPx() }

        val fabVisualSizeDp = 44.dp
        val fabTouchSizePx = with(density) { 48.dp.toPx() }
        val horizontalMarginPx = with(density) { 14.dp.toPx() }
        val topMarginPx = with(density) { 12.dp.toPx() }
        val bottomMarginPx = with(density) { 16.dp.toPx() }

        val minX = horizontalMarginPx
        val maxX = (containerWidthPx - fabTouchSizePx - horizontalMarginPx).coerceAtLeast(minX)
        val minY = topMarginPx
        val maxY = (containerHeightPx - fabTouchSizePx - bottomMarginPx).coerceAtLeast(minY)

        var initialized by remember { mutableStateOf(false) }
        var offsetX by remember { mutableFloatStateOf(maxX) }
        var offsetY by remember { mutableFloatStateOf(minY) }

        val defaultInitialTopY = if (showInfoHeaderBar) {
            with(density) { 78.dp.toPx() }.coerceIn(minY, maxY)
        } else {
            minY
        }

        // Restore saved (offsetX, offsetY) from SharedPreferences or default to TopEnd below header bar
        LaunchedEffect(maxX, maxY) {
            if (!initialized && containerWidthPx > 0f && containerHeightPx > 0f) {
                val hasSaved = prefs.getBoolean(KEY_FAB_HAS_SAVED, false)
                if (hasSaved) {
                    val savedX = prefs.getFloat(KEY_FAB_OFFSET_X, maxX)
                    val savedY = prefs.getFloat(KEY_FAB_OFFSET_Y, defaultInitialTopY)
                    offsetX = savedX.coerceIn(minX, maxX)
                    offsetY = savedY.coerceIn(minY, maxY)
                } else {
                    offsetX = maxX
                    offsetY = defaultInitialTopY
                }
                initialized = true
            } else {
                offsetX = offsetX.coerceIn(minX, maxX)
                offsetY = offsetY.coerceIn(minY, maxY)
            }
        }

        val fabCenterX = offsetX + fabTouchSizePx / 2f
        val isOnRightHalf = fabCenterX >= (containerWidthPx / 2f)

        val menuWidthDp = 316.dp.coerceAtMost((maxWidth - 20.dp).coerceAtLeast(272.dp))
        val menuWidthPx = with(density) { menuWidthDp.toPx() }
        val maxMenuHeightDp = (maxHeight - 20.dp).coerceAtLeast(280.dp)
        val maxMenuHeightPx = with(density) { maxMenuHeightDp.toPx() }
        var measuredMenuHeightPx by remember { mutableFloatStateOf(0f) }
        val effectiveMenuHeightPx = if (measuredMenuHeightPx > 0f) {
            measuredMenuHeightPx.coerceAtMost(maxMenuHeightPx)
        } else {
            with(density) { 640.dp.toPx().coerceAtMost(maxMenuHeightPx) }
        }

        val menuX = if (isOnRightHalf) {
            (containerWidthPx - horizontalMarginPx - menuWidthPx).coerceAtLeast(horizontalMarginPx)
        } else {
            horizontalMarginPx
        }
        val safeTopY = with(density) { 10.dp.toPx() }
        val safeBottomMarginPx = with(density) { 10.dp.toPx() }
        val maxMenuY = (containerHeightPx - effectiveMenuHeightPx - safeBottomMarginPx).coerceAtLeast(safeTopY)
        val menuY = offsetY.coerceIn(safeTopY, maxMenuY)

        // Scrim to dismiss settings menu when tapping outside
        AnimatedVisibility(
            visible = isExpanded,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        when {
                            themeMode.isIceGlass -> Color(0x3D0C2D48)
                            themeMode.isLightNeu -> Color(0x451E242B)
                            else -> Color(0x6614171C)
                        },
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onCloseMenu,
                    )
                    .testTag("quick_menu_scrim"),
            )
        }

        // Expanded Settings Menu anchored smartly near the FAB within safe bounds (never clipped)
        AnimatedVisibility(
            visible = isExpanded,
            enter = fadeIn() + scaleIn(
                initialScale = 0.88f,
                transformOrigin = TransformOrigin(
                    pivotFractionX = if (isOnRightHalf) 1f else 0f,
                    pivotFractionY = 0f,
                ),
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            ),
            exit = fadeOut() + scaleOut(
                targetScale = 0.90f,
                transformOrigin = TransformOrigin(
                    pivotFractionX = if (isOnRightHalf) 1f else 0f,
                    pivotFractionY = 0f,
                ),
            ),
            modifier = Modifier.offset {
                IntOffset(menuX.roundToInt(), menuY.roundToInt())
            },
        ) {
            QuickMenuCard(
                keepScreenOn = keepScreenOn,
                showInfoHeaderBar = showInfoHeaderBar,
                themeMode = themeMode,
                autoDayNightTheme = autoDayNightTheme,
                solarIotUrl = solarIotUrl,
                isCheckingUpdate = isCheckingUpdate,
                onClose = onCloseMenu,
                onOpenAiAssistant = {
                    onCloseMenu()
                    onOpenAiAssistant()
                },
                onGoHome = {
                    onCloseMenu()
                    onGoHome()
                },
                onOpenSolarIotUrlSettings = {
                    onCloseMenu()
                    onOpenSolarIotUrlSettings()
                },
                onToggleKeepScreenOn = onToggleKeepScreenOn,
                onToggleShowInfoHeaderBar = onToggleShowInfoHeaderBar,
                onToggleAutoDayNightTheme = onToggleAutoDayNightTheme,
                onSelectThemeMode = onSelectThemeMode,
                onCaptureAndShare = onCaptureAndShare,
                onCheckUpdate = onCheckUpdate,
                modifier = Modifier
                    .width(menuWidthDp)
                    .heightIn(max = maxMenuHeightDp)
                    .onSizeChanged { size ->
                        if (size.height > 0) {
                            measuredMenuHeightPx = size.height.toFloat()
                        }
                    },
            )
        }

        // Free-Draggable 44.dp Circular Theme-Synced Settings Button (48.dp touch target)
        // Persists (offsetX, offsetY) in SharedPreferences and auto-hides while Menu is open.
        AnimatedVisibility(
            visible = !isExpanded,
            enter = fadeIn() + scaleIn(initialScale = 0.82f),
            exit = fadeOut() + scaleOut(targetScale = 0.82f),
            modifier = Modifier.offset {
                IntOffset(offsetX.roundToInt(), offsetY.roundToInt())
            },
        ) {
            val rippleColor = when {
                themeMode.isIceGlass -> IceSkyAccentOcean
                themeMode.isLightNeu -> LightNeuAccentOrange
                else -> AshGrayAccentEmerald
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(fabVisualSizeDp)
                    .solarThemeSurface(
                        themeMode = themeMode,
                        cornerRadius = 22.dp,
                        shadowOffset = 5.dp,
                        shadowBlur = 10.dp,
                        strongIceGlass = true,
                    )
                    .pointerInput(minX, maxX, minY, maxY) {
                        detectDragGestures(
                            onDragEnd = {
                                prefs.edit()
                                    .putBoolean(KEY_FAB_HAS_SAVED, true)
                                    .putFloat(KEY_FAB_OFFSET_X, offsetX)
                                    .putFloat(KEY_FAB_OFFSET_Y, offsetY)
                                    .apply()
                            },
                            onDragCancel = {
                                prefs.edit()
                                    .putBoolean(KEY_FAB_HAS_SAVED, true)
                                    .putFloat(KEY_FAB_OFFSET_X, offsetX)
                                    .putFloat(KEY_FAB_OFFSET_Y, offsetY)
                                    .apply()
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                offsetX = (offsetX + dragAmount.x).coerceIn(minX, maxX)
                                offsetY = (offsetY + dragAmount.y).coerceIn(minY, maxY)
                            },
                        )
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = rippleColor),
                        role = Role.Button,
                        onClick = onToggleMenu,
                    )
                    .testTag("quick_menu_fab"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = stringResource(R.string.cd_quick_menu_toggle),
                    tint = when {
                        themeMode.isIceGlass && keepScreenOn -> IceSkyAccentOcean
                        themeMode.isIceGlass -> IceSkyAccentDeepOcean
                        themeMode.isLightNeu && keepScreenOn -> LightNeuAccentOrange
                        themeMode.isLightNeu -> LightNeuTextPrimary
                        keepScreenOn -> AshGrayAccentAmber
                        else -> AshGrayTextPrimary
                    },
                    modifier = Modifier.size(21.dp),
                )

                // Live Keep-Screen-On Indicator LED on the button corner
                if (keepScreenOn) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = when {
                                        themeMode.isIceGlass -> listOf(Color(0xFF38BDF8), IceSkyAccentOcean)
                                        themeMode.isLightNeu -> listOf(Color(0xFFFFB74D), LightNeuAccentOrange)
                                        else -> listOf(Color(0xFFFDE68A), AshGrayAccentAmber)
                                    },
                                ),
                            )
                            .testTag("fab_keep_screen_led"),
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickMenuCard(
    keepScreenOn: Boolean,
    showInfoHeaderBar: Boolean,
    themeMode: SolarThemeMode,
    autoDayNightTheme: Boolean,
    solarIotUrl: String,
    isCheckingUpdate: Boolean,
    onClose: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    onGoHome: () -> Unit,
    onOpenSolarIotUrlSettings: () -> Unit,
    onToggleKeepScreenOn: () -> Unit,
    onToggleShowInfoHeaderBar: () -> Unit,
    onToggleAutoDayNightTheme: () -> Unit,
    onSelectThemeMode: (SolarThemeMode) -> Unit,
    onCaptureAndShare: () -> Unit,
    onCheckUpdate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val titleColor = when {
        themeMode.isIceGlass -> IceSkyAccentOcean
        themeMode.isLightNeu -> LightNeuAccentOrange
        else -> AshGrayAccentEmerald
    }
    val boltColor = when {
        themeMode.isIceGlass -> IceSkyAccentOcean
        themeMode.isLightNeu -> LightNeuAccentOrange
        else -> AshGrayAccentAmber
    }
    val primaryTextColor = when {
        themeMode.isIceGlass -> IceSkyTextPrimary
        themeMode.isLightNeu -> LightNeuTextPrimary
        else -> AshGrayTextPrimary
    }
    val subtitleColor = when {
        themeMode.isIceGlass -> IceSkyTextSecondary
        themeMode.isLightNeu -> LightNeuTextSecondary
        else -> AshGrayTextSecondary
    }
    val dividerColor = when {
        themeMode.isIceGlass -> IceSkyGlassActiveBorder
        themeMode.isLightNeu -> LightNeuShadow
        else -> AshGrayShadowLight
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .solarThemeSurface(
                themeMode = themeMode,
                cornerRadius = 22.dp,
                shadowOffset = 7.dp,
                shadowBlur = 14.dp,
                strongIceGlass = true,
            )
            .background(glassNeumorphicBrush(themeMode = themeMode))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 13.dp, vertical = 10.dp)
            .testTag("quick_menu_panel"),
    ) {
        // Header Row with integrated Close (X) button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(30.dp)
                    .solarThemeInsetSurface(
                        themeMode = themeMode,
                        cornerRadius = 9.dp,
                        shadowOffset = 3.dp,
                        shadowBlur = 6.dp,
                        isActive = true,
                    ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = boltColor,
                    modifier = Modifier.size(17.dp),
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.quick_menu_title),
                    style = MaterialTheme.typography.labelSmall,
                    color = subtitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("quick_menu_close_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.cd_quick_menu_close),
                    tint = subtitleColor,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        // 1. Mở Trợ lý AI (hoạt động ở mọi màn hình: Trang chủ, Hòa lưới, Bộ sạc 12V)
        QuickMenuActionButton(
            label = stringResource(R.string.action_open_ai_assistant),
            icon = Icons.Rounded.AutoAwesome,
            isActive = true,
            showStatusLed = false,
            isLoading = false,
            themeMode = themeMode,
            testTag = "quick_action_open_ai",
            onClick = onOpenAiAssistant,
        )

        // 2. Trang chủ
        QuickMenuActionButton(
            label = stringResource(R.string.action_home),
            icon = Icons.Rounded.Home,
            isActive = false,
            showStatusLed = false,
            isLoading = false,
            themeMode = themeMode,
            testTag = "quick_action_home",
            onClick = onGoHome,
        )

        // 3. Cài đặt / Chỉnh sửa đường dẫn Solar IOT 3KW (Hệ Độc Lập)
        QuickMenuSolarIotLinkRow(
            solarIotUrl = solarIotUrl,
            themeMode = themeMode,
            onClick = onOpenSolarIotUrlSettings,
        )

        // 3. Giữ sáng (with live status LED indicator)
        QuickMenuActionButton(
            label = stringResource(R.string.action_keep_screen_on),
            icon = if (keepScreenOn) Icons.Rounded.LightMode else Icons.Outlined.LightMode,
            isActive = keepScreenOn,
            showStatusLed = true,
            isLoading = false,
            themeMode = themeMode,
            testTag = "quick_action_keep_screen_on",
            onClick = onToggleKeepScreenOn,
        )

        // 4. Hiển thị Đồng hồ & Thời tiết (Toggle Switch saved in SharedPreferences)
        QuickMenuHeaderSwitchRow(
            label = stringResource(R.string.action_show_info_header),
            checked = showInfoHeaderBar,
            themeMode = themeMode,
            onToggle = onToggleShowInfoHeaderBar,
        )

        // 5. Chủ đề giao diện + Công tắc Tự động Sáng/Tối + Lưới 2x2
        QuickMenuThemeSelector(
            selectedMode = themeMode,
            autoDayNightTheme = autoDayNightTheme,
            onToggleAutoDayNight = onToggleAutoDayNightTheme,
            onSelectMode = onSelectThemeMode,
        )

        // 6. Chụp & Chia sẻ
        QuickMenuActionButton(
            label = stringResource(R.string.action_capture_share),
            icon = Icons.Rounded.Share,
            isActive = false,
            showStatusLed = false,
            isLoading = false,
            themeMode = themeMode,
            testTag = "quick_action_capture_share",
            onClick = onCaptureAndShare,
        )

        // 7. Kiểm tra cập nhật (GitHub Releases API + In-App OTA)
        QuickMenuActionButton(
            label = stringResource(
                if (isCheckingUpdate) R.string.action_checking_update else R.string.action_check_update,
            ),
            icon = Icons.Rounded.SystemUpdate,
            isActive = isCheckingUpdate,
            showStatusLed = false,
            isLoading = isCheckingUpdate,
            themeMode = themeMode,
            testTag = "quick_action_check_update",
            onClick = onCheckUpdate,
        )

        // Footer Divider & Dignified Developer / Version Info
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            dividerColor,
                            Color.Transparent,
                        ),
                    ),
                ),
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 3.dp, bottom = 2.dp)
                .testTag("quick_menu_developer_footer"),
        ) {
            Text(
                text = stringResource(R.string.footer_developer),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = primaryTextColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.footer_app_version, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = titleColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun QuickMenuThemeSelector(
    selectedMode: SolarThemeMode,
    autoDayNightTheme: Boolean,
    onToggleAutoDayNight: () -> Unit,
    onSelectMode: (SolarThemeMode) -> Unit,
) {
    val rows = listOf(
        listOf(
            SolarThemeMode.LIGHT_NEUMORPHISM to stringResource(R.string.theme_mode_light_neu),
            SolarThemeMode.ASH_GRAY_3D to stringResource(R.string.theme_mode_ash_gray_3d),
        ),
        listOf(
            SolarThemeMode.ICE_SKY_BLUE_3D to stringResource(R.string.theme_mode_ice_sky_blue_3d),
            SolarThemeMode.ORIGINAL_WEB to stringResource(R.string.theme_mode_original_web),
        ),
    )

    val rippleColor = when {
        selectedMode.isIceGlass -> IceSkyAccentOcean
        selectedMode.isLightNeu -> LightNeuAccentOrange
        else -> AshGrayAccentEmerald
    }
    val accentColor = when {
        selectedMode.isIceGlass -> IceSkyAccentOcean
        selectedMode.isLightNeu -> LightNeuAccentOrange
        else -> AshGrayAccentAmber
    }
    val primaryText = when {
        selectedMode.isIceGlass -> IceSkyTextPrimary
        selectedMode.isLightNeu -> LightNeuTextPrimary
        else -> AshGrayTextPrimary
    }
    val secondaryText = when {
        selectedMode.isIceGlass -> IceSkyTextSecondary
        selectedMode.isLightNeu -> LightNeuTextSecondary
        else -> AshGrayTextSecondary
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .solarThemeSurface(
                themeMode = selectedMode,
                cornerRadius = 16.dp,
                shadowOffset = 5.dp,
                shadowBlur = 10.dp,
            )
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag("quick_action_theme_selector"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(
                imageVector = Icons.Rounded.Palette,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = stringResource(R.string.theme_selector_title),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = primaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }

        // Công tắc "Tự động Sáng/Tối" (06:00–17:59 Xanh băng | 18:00–05:59 Xám tro 3D)
        val autoRowModifier = if (autoDayNightTheme) {
            Modifier.solarThemeInsetSurface(
                themeMode = selectedMode,
                cornerRadius = 12.dp,
                shadowOffset = 3.dp,
                shadowBlur = 6.dp,
                isActive = true,
            )
        } else {
            Modifier.solarThemeSurface(
                themeMode = selectedMode,
                cornerRadius = 12.dp,
                shadowOffset = 3.dp,
                shadowBlur = 6.dp,
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .then(autoRowModifier)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = rippleColor),
                    role = Role.Switch,
                    onClick = onToggleAutoDayNight,
                )
                .padding(start = 9.dp, end = 6.dp, top = 2.dp, bottom = 2.dp)
                .testTag("quick_action_auto_day_night"),
        ) {
            Icon(
                imageVector = Icons.Rounded.BrightnessAuto,
                contentDescription = null,
                tint = if (autoDayNightTheme) accentColor else secondaryText,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(7.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.theme_auto_day_night_label),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = if (autoDayNightTheme) FontWeight.Bold else FontWeight.SemiBold,
                    ),
                    color = if (autoDayNightTheme) accentColor else primaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.theme_auto_day_night_sublabel),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Switch(
                checked = autoDayNightTheme,
                onCheckedChange = { onToggleAutoDayNight() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = accentColor,
                    uncheckedThumbColor = secondaryText,
                    uncheckedTrackColor = when {
                        selectedMode.isIceGlass -> IceSkyBgMid
                        selectedMode.isLightNeu -> LightNeuShadow.copy(alpha = 0.65f)
                        else -> AshGrayShadowDark
                    },
                    uncheckedBorderColor = Color.Transparent,
                ),
                modifier = Modifier.testTag("switch_auto_day_night_theme"),
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            rows.forEach { rowOptions ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    rowOptions.forEach { (mode, label) ->
                        val isSelected = mode == selectedMode
                        val segmentModifier = if (isSelected) {
                            Modifier.solarThemeInsetSurface(
                                themeMode = selectedMode,
                                cornerRadius = 12.dp,
                                shadowOffset = 4.dp,
                                shadowBlur = 8.dp,
                                isActive = true,
                            )
                        } else {
                            Modifier.solarThemeSurface(
                                themeMode = selectedMode,
                                cornerRadius = 12.dp,
                                shadowOffset = 4.dp,
                                shadowBlur = 8.dp,
                            )
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .then(segmentModifier)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = rippleColor),
                                    role = Role.RadioButton,
                                    onClick = { onSelectMode(mode) },
                                )
                                .padding(horizontal = 6.dp, vertical = 6.dp)
                                .testTag("theme_option_${mode.storageKey}"),
                        ) {
                            var chipFontSize by remember(label) { mutableStateOf(12.sp) }
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = chipFontSize,
                                    lineHeight = 15.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                    letterSpacing = 0.sp,
                                ),
                                color = when {
                                    selectedMode.isIceGlass && isSelected -> IceSkyAccentOcean
                                    selectedMode.isIceGlass -> IceSkyTextPrimary
                                    selectedMode.isLightNeu && isSelected -> LightNeuAccentOrange
                                    selectedMode.isLightNeu -> LightNeuTextPrimary
                                    isSelected -> AshGrayAccentEmerald
                                    else -> AshGrayTextSecondary
                                },
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Clip,
                                onTextLayout = { layoutResult ->
                                    if (layoutResult.hasVisualOverflow && chipFontSize > 9.5.sp) {
                                        chipFontSize = (chipFontSize.value - 0.5f).coerceAtLeast(9.5f).sp
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickMenuActionButton(
    label: String,
    icon: ImageVector,
    isActive: Boolean,
    showStatusLed: Boolean,
    isLoading: Boolean,
    themeMode: SolarThemeMode,
    testTag: String,
    onClick: () -> Unit,
) {
    val surfaceModifier = if (isActive) {
        Modifier.solarThemeInsetSurface(
            themeMode = themeMode,
            cornerRadius = 16.dp,
            shadowOffset = 4.dp,
            shadowBlur = 8.dp,
            isActive = true,
        )
    } else {
        Modifier.solarThemeSurface(
            themeMode = themeMode,
            cornerRadius = 16.dp,
            shadowOffset = 5.dp,
            shadowBlur = 10.dp,
        )
    }

    val rippleColor = when {
        themeMode.isIceGlass -> IceSkyAccentOcean
        themeMode.isLightNeu -> LightNeuAccentOrange
        else -> AshGrayAccentEmerald
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .then(surfaceModifier)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = rippleColor),
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag(testTag),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = rippleColor,
                trackColor = when {
                    themeMode.isIceGlass -> IceSkyBgMid
                    themeMode.isLightNeu -> LightNeuShadow
                    else -> AshGrayShadowLight
                },
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp),
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = when {
                    themeMode.isIceGlass && isActive -> IceSkyAccentOcean
                    themeMode.isIceGlass -> IceSkyAccentDeepOcean
                    themeMode.isLightNeu && isActive -> LightNeuAccentOrange
                    themeMode.isLightNeu -> LightNeuTextPrimary
                    isActive -> AshGrayAccentAmber
                    else -> AshGrayAccentEmerald
                },
                modifier = Modifier.size(20.dp),
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 14.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
            ),
            color = when {
                themeMode.isIceGlass && isActive -> IceSkyAccentOcean
                themeMode.isIceGlass -> IceSkyTextPrimary
                themeMode.isLightNeu && isActive -> LightNeuAccentOrange
                themeMode.isLightNeu -> LightNeuTextPrimary
                isActive -> AshGrayAccentAmber
                else -> AshGrayTextPrimary
            },
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )

        if (showStatusLed) {
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(
                        if (isActive) {
                            Brush.radialGradient(
                                colors = when {
                                    themeMode.isIceGlass -> listOf(Color(0xFF5EEAD4), IceSkyAccentTeal)
                                    themeMode.isLightNeu -> listOf(Color(0xFFFFD166), LightNeuAccentOrange)
                                    else -> listOf(Color(0xFFFDE68A), AshGrayAccentAmber)
                                },
                            )
                        } else when {
                            themeMode.isIceGlass -> Brush.radialGradient(
                                colors = listOf(IceSkyTextMuted.copy(alpha = 0.45f), IceSkyBgMid),
                            )
                            themeMode.isLightNeu -> Brush.radialGradient(
                                colors = listOf(LightNeuTextMuted.copy(alpha = 0.45f), LightNeuShadow),
                            )
                            else -> Brush.radialGradient(
                                colors = listOf(AshGrayTextMuted.copy(alpha = 0.45f), AshGrayShadowDark),
                            )
                        },
                    )
                    .testTag("keep_screen_status_led"),
            )
        }
    }
}

@Composable
private fun QuickMenuHeaderSwitchRow(
    label: String,
    checked: Boolean,
    themeMode: SolarThemeMode,
    onToggle: () -> Unit,
) {
    val rippleColor = when {
        themeMode.isIceGlass -> IceSkyAccentOcean
        themeMode.isLightNeu -> LightNeuAccentOrange
        else -> AshGrayAccentEmerald
    }
    val accentColor = when {
        themeMode.isIceGlass -> IceSkyAccentOcean
        themeMode.isLightNeu -> LightNeuAccentOrange
        else -> AshGrayAccentAmber
    }

    val surfaceModifier = if (checked) {
        Modifier.solarThemeInsetSurface(
            themeMode = themeMode,
            cornerRadius = 16.dp,
            shadowOffset = 4.dp,
            shadowBlur = 8.dp,
            isActive = true,
        )
    } else {
        Modifier.solarThemeSurface(
            themeMode = themeMode,
            cornerRadius = 16.dp,
            shadowOffset = 5.dp,
            shadowBlur = 10.dp,
        )
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .then(surfaceModifier)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = rippleColor),
                role = Role.Switch,
                onClick = onToggle,
            )
            .padding(start = 12.dp, end = 8.dp, top = 4.dp, bottom = 4.dp)
            .testTag("quick_action_toggle_info_header"),
    ) {
        Icon(
            imageVector = Icons.Rounded.Schedule,
            contentDescription = null,
            tint = when {
                themeMode.isIceGlass && checked -> IceSkyAccentOcean
                themeMode.isIceGlass -> IceSkyAccentDeepOcean
                themeMode.isLightNeu && checked -> LightNeuAccentOrange
                themeMode.isLightNeu -> LightNeuTextPrimary
                checked -> AshGrayAccentAmber
                else -> AshGrayAccentEmerald
            },
            modifier = Modifier.size(20.dp),
        )

        Spacer(modifier = Modifier.width(10.dp))

        var rowFontSize by remember(label) { mutableStateOf(12.5.sp) }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = rowFontSize,
                fontWeight = if (checked) FontWeight.Bold else FontWeight.SemiBold,
            ),
            color = when {
                themeMode.isIceGlass && checked -> IceSkyAccentOcean
                themeMode.isIceGlass -> IceSkyTextPrimary
                themeMode.isLightNeu && checked -> LightNeuAccentOrange
                themeMode.isLightNeu -> LightNeuTextPrimary
                checked -> AshGrayAccentAmber
                else -> AshGrayTextPrimary
            },
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { layoutResult ->
                if (layoutResult.hasVisualOverflow && rowFontSize > 10.sp) {
                    rowFontSize = (rowFontSize.value - 0.5f).coerceAtLeast(10f).sp
                }
            },
            modifier = Modifier.weight(1f),
        )

        Spacer(modifier = Modifier.width(6.dp))

        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = accentColor,
                uncheckedThumbColor = when {
                    themeMode.isIceGlass -> IceSkyTextSecondary
                    themeMode.isLightNeu -> LightNeuTextSecondary
                    else -> AshGrayTextSecondary
                },
                uncheckedTrackColor = when {
                    themeMode.isIceGlass -> IceSkyBgMid
                    themeMode.isLightNeu -> LightNeuShadow.copy(alpha = 0.65f)
                    else -> AshGrayShadowDark
                },
                uncheckedBorderColor = Color.Transparent,
            ),
            modifier = Modifier.testTag("switch_info_header_bar"),
        )
    }
}

@Composable
private fun QuickMenuSolarIotLinkRow(
    solarIotUrl: String,
    themeMode: SolarThemeMode,
    onClick: () -> Unit,
) {
    val hasConfiguredUrl = solarIotUrl.isNotBlank()
    val displayHost = remember(solarIotUrl) {
        SolarPreferencesRepository.extractDisplayHost(solarIotUrl)
    }
    val subtitle = if (hasConfiguredUrl && displayHost.isNotBlank()) {
        displayHost
    } else {
        stringResource(R.string.solar_iot_url_not_set)
    }

    val rippleColor = when {
        themeMode.isIceGlass -> IceSkyAccentOcean
        themeMode.isLightNeu -> LightNeuAccentOrange
        else -> AshGrayAccentAmber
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
    val iconTint = when {
        themeMode.isIceGlass -> IceSkyAccentOcean
        themeMode.isLightNeu -> LightNeuAccentOrange
        else -> AshGrayAccentAmber
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .solarThemeSurface(
                themeMode = themeMode,
                cornerRadius = 16.dp,
                shadowOffset = 5.dp,
                shadowBlur = 10.dp,
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = rippleColor),
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 7.dp)
            .testTag("quick_action_solar_iot_url"),
    ) {
        Icon(
            imageVector = Icons.Rounded.Link,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(20.dp),
        )

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.action_solar_iot_url),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = primaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = if (hasConfiguredUrl) iconTint else secondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
