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
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.ui.theme.CementGrayBase
import com.example.ui.theme.CementGrayDark
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.EnergyOrange
import com.example.ui.theme.EnergyOrangeLight
import com.example.ui.theme.EnergyOrangeSubtle
import com.example.ui.theme.LightNeuAccentOrange
import com.example.ui.theme.LightNeuBase
import com.example.ui.theme.LightNeuShadow
import com.example.ui.theme.LightNeuTextMuted
import com.example.ui.theme.LightNeuTextPrimary
import com.example.ui.theme.LightNeuTextSecondary
import com.example.ui.theme.SolarThemeMode
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.glassNeumorphicBrush
import com.example.ui.theme.neumorphicInsetSurface
import com.example.ui.theme.neumorphicSurface
import kotlin.math.roundToInt

private const val FAB_PREFS_NAME = "vtsolar_floating_fab_prefs"
private const val KEY_FAB_OFFSET_X = "fab_offset_x_px"
private const val KEY_FAB_OFFSET_Y = "fab_offset_y_px"
private const val KEY_FAB_HAS_SAVED = "fab_has_saved_position"

@Composable
fun QuickControlOverlay(
    isExpanded: Boolean,
    keepScreenOn: Boolean,
    themeMode: SolarThemeMode,
    isCheckingUpdate: Boolean,
    onToggleMenu: () -> Unit,
    onCloseMenu: () -> Unit,
    onRefresh: () -> Unit,
    onGoHome: () -> Unit,
    onToggleKeepScreenOn: () -> Unit,
    onSelectThemeMode: (SolarThemeMode) -> Unit,
    onCaptureAndShare: () -> Unit,
    onCheckUpdate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val isLightNeu = themeMode.isLightShell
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

        // Restore saved (offsetX, offsetY) from SharedPreferences or default to TopEnd ("MQ" spot)
        LaunchedEffect(maxX, maxY) {
            if (!initialized && containerWidthPx > 0f && containerHeightPx > 0f) {
                val hasSaved = prefs.getBoolean(KEY_FAB_HAS_SAVED, false)
                if (hasSaved) {
                    val savedX = prefs.getFloat(KEY_FAB_OFFSET_X, maxX)
                    val savedY = prefs.getFloat(KEY_FAB_OFFSET_Y, minY)
                    offsetX = savedX.coerceIn(minX, maxX)
                    offsetY = savedY.coerceIn(minY, maxY)
                } else {
                    offsetX = maxX
                    offsetY = minY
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
        val maxMenuHeightDp = (maxHeight - 28.dp).coerceAtLeast(280.dp)
        val estimatedMenuHeightPx = with(density) { 520.dp.toPx().coerceAtMost(maxMenuHeightDp.toPx()) }

        val menuX = if (isOnRightHalf) {
            (containerWidthPx - horizontalMarginPx - menuWidthPx).coerceAtLeast(horizontalMarginPx)
        } else {
            horizontalMarginPx
        }
        val maxMenuY = (containerHeightPx - estimatedMenuHeightPx - bottomMarginPx).coerceAtLeast(minY)
        val menuY = offsetY.coerceIn(minY, maxMenuY)

        // Scrim to dismiss settings menu when tapping outside
        AnimatedVisibility(
            visible = isExpanded,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (isLightNeu) Color(0x451E242B) else Color(0x5A121417))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onCloseMenu,
                    )
                    .testTag("quick_menu_scrim"),
            )
        }

        // Expanded Settings Menu anchored smartly near the FAB within safe bounds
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
                themeMode = themeMode,
                isCheckingUpdate = isCheckingUpdate,
                onClose = onCloseMenu,
                onRefresh = {
                    onCloseMenu()
                    onRefresh()
                },
                onGoHome = {
                    onCloseMenu()
                    onGoHome()
                },
                onToggleKeepScreenOn = onToggleKeepScreenOn,
                onSelectThemeMode = onSelectThemeMode,
                onCaptureAndShare = onCaptureAndShare,
                onCheckUpdate = onCheckUpdate,
                modifier = Modifier
                    .width(menuWidthDp)
                    .heightIn(max = maxMenuHeightDp),
            )
        }

        // Free-Draggable 44.dp Circular Neumorphic Settings Button (48.dp touch target)
        // Defaults to TopEnd ("MQ" position), persists (offsetX, offsetY) in SharedPreferences,
        // adapts to Borderless High-Elevation Light Gray (#E0E5EC) or Dark Cement Gray,
        // and auto-hides while Settings Menu is open.
        AnimatedVisibility(
            visible = !isExpanded,
            enter = fadeIn() + scaleIn(initialScale = 0.82f),
            exit = fadeOut() + scaleOut(targetScale = 0.82f),
            modifier = Modifier.offset {
                IntOffset(offsetX.roundToInt(), offsetY.roundToInt())
            },
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(fabVisualSizeDp)
                    .neumorphicSurface(
                        cornerRadius = 22.dp,
                        surfaceColor = CementGrayBase,
                        borderColor = EnergyOrange,
                        borderWidth = if (isLightNeu) 0.dp else 1.dp,
                        shadowOffset = if (isLightNeu) 5.dp else 3.dp,
                        shadowBlur = if (isLightNeu) 10.dp else 8.dp,
                        isActiveGlow = keepScreenOn && !isLightNeu,
                        isLightNeumorphism = isLightNeu,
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
                        indication = ripple(
                            color = if (isLightNeu) LightNeuAccentOrange else EnergyOrangeLight,
                        ),
                        role = Role.Button,
                        onClick = onToggleMenu,
                    )
                    .testTag("quick_menu_fab"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = stringResource(R.string.cd_quick_menu_toggle),
                    tint = when {
                        isLightNeu && keepScreenOn -> LightNeuAccentOrange
                        isLightNeu -> LightNeuTextPrimary
                        else -> EnergyOrangeLight
                    },
                    modifier = Modifier.size(21.dp),
                )

                // Live Keep-Screen-On Orange Indicator LED on the button corner
                if (keepScreenOn) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(Color(0xFFFFD166), EnergyOrange),
                                ),
                            )
                            .then(
                                if (isLightNeu) {
                                    Modifier
                                } else {
                                    Modifier.border(0.8.dp, CementGrayDark, CircleShape)
                                },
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
    themeMode: SolarThemeMode,
    isCheckingUpdate: Boolean,
    onClose: () -> Unit,
    onRefresh: () -> Unit,
    onGoHome: () -> Unit,
    onToggleKeepScreenOn: () -> Unit,
    onSelectThemeMode: (SolarThemeMode) -> Unit,
    onCaptureAndShare: () -> Unit,
    onCheckUpdate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLightNeu = themeMode.isLightShell
    val titleColor = if (isLightNeu) LightNeuAccentOrange else EnergyOrangeLight
    val subtitleColor = if (isLightNeu) LightNeuTextSecondary else TextSecondary

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .neumorphicSurface(
                cornerRadius = 22.dp,
                surfaceColor = CementGrayBase,
                borderColor = EnergyOrange,
                borderWidth = if (isLightNeu) 0.dp else 1.dp,
                shadowOffset = if (isLightNeu) 7.dp else 5.dp,
                shadowBlur = if (isLightNeu) 14.dp else 12.dp,
                isLightNeumorphism = isLightNeu,
            )
            .background(glassNeumorphicBrush(isLightNeumorphism = isLightNeu))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 14.dp)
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
                    .then(
                        if (isLightNeu) {
                            Modifier.neumorphicInsetSurface(
                                cornerRadius = 10.dp,
                                surfaceColor = LightNeuBase,
                                shadowOffset = 3.dp,
                                shadowBlur = 6.dp,
                            )
                        } else {
                            Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(EnergyOrangeSubtle)
                                .border(1.dp, EnergyOrange, RoundedCornerShape(8.dp))
                        },
                    ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = titleColor,
                    modifier = Modifier.size(18.dp),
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
                    style = MaterialTheme.typography.labelMedium,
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

        // 1. Làm mới trang
        QuickMenuActionButton(
            label = stringResource(R.string.action_refresh),
            icon = Icons.Rounded.Refresh,
            isActive = false,
            showStatusLed = false,
            isLoading = false,
            isLightNeu = isLightNeu,
            testTag = "quick_action_refresh",
            onClick = onRefresh,
        )

        // 2. Trang chủ
        QuickMenuActionButton(
            label = stringResource(R.string.action_home),
            icon = Icons.Rounded.Home,
            isActive = false,
            showStatusLed = false,
            isLoading = false,
            isLightNeu = isLightNeu,
            testTag = "quick_action_home",
            onClick = onGoHome,
        )

        // 3. Giữ sáng (with orange status LED indicator)
        QuickMenuActionButton(
            label = stringResource(R.string.action_keep_screen_on),
            icon = if (keepScreenOn) Icons.Rounded.LightMode else Icons.Outlined.LightMode,
            isActive = keepScreenOn,
            showStatusLed = true,
            isLoading = false,
            isLightNeu = isLightNeu,
            testTag = "quick_action_keep_screen_on",
            onClick = onToggleKeepScreenOn,
        )

        // 4. 3-Mode Theme Selector (Cam-Xám tối | Xám sáng nổi | Web gốc)
        QuickMenuThemeSelector(
            selectedMode = themeMode,
            onSelectMode = onSelectThemeMode,
        )

        // 5. Chụp & Chia sẻ
        QuickMenuActionButton(
            label = stringResource(R.string.action_capture_share),
            icon = Icons.Rounded.Share,
            isActive = false,
            showStatusLed = false,
            isLoading = false,
            isLightNeu = isLightNeu,
            testTag = "quick_action_capture_share",
            onClick = onCaptureAndShare,
        )

        // 6. Kiểm tra cập nhật (GitHub Releases API + In-App OTA)
        QuickMenuActionButton(
            label = stringResource(
                if (isCheckingUpdate) R.string.action_checking_update else R.string.action_check_update,
            ),
            icon = Icons.Rounded.SystemUpdate,
            isActive = isCheckingUpdate,
            showStatusLed = false,
            isLoading = isCheckingUpdate,
            isLightNeu = isLightNeu,
            testTag = "quick_action_check_update",
            onClick = onCheckUpdate,
        )

        // Footer Divider & Developer / Dynamic Version Info
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            if (isLightNeu) LightNeuShadow else EnergyOrange.copy(alpha = 0.55f),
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
                .padding(top = 4.dp, bottom = 2.dp)
                .testTag("quick_menu_developer_footer"),
        ) {
            Text(
                text = stringResource(R.string.footer_app_version, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = titleColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.footer_developer),
                style = MaterialTheme.typography.labelMedium,
                color = subtitleColor,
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
    onSelectMode: (SolarThemeMode) -> Unit,
) {
    val isLightNeu = selectedMode.isLightShell
    val options = listOf(
        SolarThemeMode.DARK_ORANGE_GRAY to stringResource(R.string.theme_mode_dark_orange),
        SolarThemeMode.LIGHT_NEUMORPHISM to stringResource(R.string.theme_mode_light_neu),
        SolarThemeMode.ORIGINAL_WEB to stringResource(R.string.theme_mode_original_web),
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isLightNeu) {
                    Modifier.neumorphicSurface(
                        cornerRadius = 16.dp,
                        surfaceColor = LightNeuBase,
                        borderWidth = 0.dp,
                        shadowOffset = 5.dp,
                        shadowBlur = 10.dp,
                        isLightNeumorphism = true,
                    )
                } else {
                    Modifier.neumorphicSurface(
                        cornerRadius = 14.dp,
                        surfaceColor = CementGrayBase,
                        borderColor = EnergyOrange,
                        borderWidth = 1.dp,
                        shadowOffset = 3.dp,
                        shadowBlur = 6.dp,
                    )
                },
            )
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag("quick_action_theme_selector"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Palette,
                contentDescription = null,
                tint = if (isLightNeu) LightNeuAccentOrange else EnergyOrange,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = stringResource(R.string.theme_selector_title),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = if (isLightNeu) LightNeuTextPrimary else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            options.forEach { (mode, label) ->
                val isSelected = mode == selectedMode
                val segmentModifier = when {
                    isLightNeu && isSelected -> Modifier.neumorphicInsetSurface(
                        cornerRadius = 12.dp,
                        surfaceColor = LightNeuBase,
                        shadowOffset = 4.dp,
                        shadowBlur = 8.dp,
                    )
                    isLightNeu -> Modifier.neumorphicSurface(
                        cornerRadius = 12.dp,
                        surfaceColor = LightNeuBase,
                        borderWidth = 0.dp,
                        shadowOffset = 4.dp,
                        shadowBlur = 8.dp,
                        isLightNeumorphism = true,
                    )
                    isSelected -> Modifier
                        .clip(RoundedCornerShape(11.dp))
                        .background(EnergyOrangeSubtle)
                        .border(1.dp, EnergyOrange, RoundedCornerShape(11.dp))
                    else -> Modifier
                        .clip(RoundedCornerShape(11.dp))
                        .background(CementGrayDark)
                        .border(0.8.dp, DividerSubtle, RoundedCornerShape(11.dp))
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .then(segmentModifier)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(
                                color = if (isLightNeu) LightNeuAccentOrange else EnergyOrangeLight,
                            ),
                            role = Role.RadioButton,
                            onClick = { onSelectMode(mode) },
                        )
                        .padding(horizontal = 4.dp, vertical = 6.dp)
                        .testTag("theme_option_${mode.storageKey}"),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.5.sp,
                            lineHeight = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            letterSpacing = 0.sp,
                        ),
                        color = when {
                            isLightNeu && isSelected -> LightNeuAccentOrange
                            isLightNeu -> LightNeuTextPrimary
                            isSelected -> EnergyOrangeLight
                            else -> TextSecondary
                        },
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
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
    isLightNeu: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    val surfaceModifier = when {
        isLightNeu && isActive -> Modifier.neumorphicInsetSurface(
            cornerRadius = 16.dp,
            surfaceColor = LightNeuBase,
            shadowOffset = 4.dp,
            shadowBlur = 8.dp,
        )
        isLightNeu -> Modifier.neumorphicSurface(
            cornerRadius = 16.dp,
            surfaceColor = LightNeuBase,
            borderWidth = 0.dp,
            shadowOffset = 5.dp,
            shadowBlur = 10.dp,
            isLightNeumorphism = true,
        )
        else -> Modifier.neumorphicSurface(
            cornerRadius = 14.dp,
            surfaceColor = CementGrayBase,
            borderColor = EnergyOrange,
            borderWidth = 1.dp,
            shadowOffset = 3.dp,
            shadowBlur = 6.dp,
            isActiveGlow = isActive,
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
                indication = ripple(
                    color = if (isLightNeu) LightNeuAccentOrange else EnergyOrangeLight,
                ),
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag(testTag),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = if (isLightNeu) LightNeuAccentOrange else EnergyOrangeLight,
                trackColor = if (isLightNeu) LightNeuShadow else EnergyOrangeSubtle,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp),
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = when {
                    isLightNeu && isActive -> LightNeuAccentOrange
                    isLightNeu -> LightNeuTextPrimary
                    isActive -> EnergyOrangeLight
                    else -> EnergyOrange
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
                isLightNeu && isActive -> LightNeuAccentOrange
                isLightNeu -> LightNeuTextPrimary
                isActive -> EnergyOrangeLight
                else -> TextPrimary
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
                                colors = listOf(Color(0xFFFFD166), EnergyOrange),
                            )
                        } else if (isLightNeu) {
                            Brush.radialGradient(
                                colors = listOf(LightNeuTextMuted.copy(alpha = 0.45f), LightNeuShadow),
                            )
                        } else {
                            Brush.radialGradient(
                                colors = listOf(TextMuted.copy(alpha = 0.45f), CementGrayDark),
                            )
                        },
                    )
                    .then(
                        if (isLightNeu) {
                            Modifier
                        } else {
                            Modifier.border(
                                width = 1.dp,
                                color = if (isActive) EnergyOrangeLight else TextMuted.copy(alpha = 0.5f),
                                shape = CircleShape,
                            )
                        },
                    )
                    .testTag("keep_screen_status_led"),
            )
        }
    }
}
