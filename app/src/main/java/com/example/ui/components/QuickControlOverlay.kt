package com.example.ui.components

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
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
import com.example.ui.theme.CementGrayElevated
import com.example.ui.theme.EnergyOrange
import com.example.ui.theme.EnergyOrangeLight
import com.example.ui.theme.EnergyOrangeSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.glassNeumorphicBrush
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
    orangeGrayThemeEnabled: Boolean,
    isCheckingUpdate: Boolean,
    onToggleMenu: () -> Unit,
    onCloseMenu: () -> Unit,
    onRefresh: () -> Unit,
    onGoHome: () -> Unit,
    onToggleKeepScreenOn: () -> Unit,
    onToggleOrangeGrayTheme: () -> Unit,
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
                // Keep within safe bounds on screen resize / rotation
                offsetX = offsetX.coerceIn(minX, maxX)
                offsetY = offsetY.coerceIn(minY, maxY)
            }
        }

        val fabCenterX = offsetX + fabTouchSizePx / 2f
        val isOnRightHalf = fabCenterX >= (containerWidthPx / 2f)

        val menuWidthDp = 308.dp.coerceAtMost((maxWidth - 20.dp).coerceAtLeast(264.dp))
        val menuWidthPx = with(density) { menuWidthDp.toPx() }
        val maxMenuHeightDp = (maxHeight - 32.dp).coerceAtLeast(260.dp)
        val estimatedMenuHeightPx = with(density) { 468.dp.toPx().coerceAtMost(maxMenuHeightDp.toPx()) }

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
                    .background(Color(0x5A121417))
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
                orangeGrayThemeEnabled = orangeGrayThemeEnabled,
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
                onToggleOrangeGrayTheme = onToggleOrangeGrayTheme,
                onCaptureAndShare = onCaptureAndShare,
                onCheckUpdate = onCheckUpdate,
                modifier = Modifier
                    .width(menuWidthDp)
                    .heightIn(max = maxMenuHeightDp),
            )
        }

        // Free-Draggable 44.dp Circular Neumorphic Settings Button (48.dp touch target)
        // Defaults to TopEnd ("MQ" position), persists (offsetX, offsetY) in SharedPreferences,
        // clamps strictly inside safe screen bounds, and auto-hides while Settings Menu is open.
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
                        borderWidth = 1.dp,
                        shadowOffset = 3.dp,
                        shadowBlur = 8.dp,
                        isActiveGlow = keepScreenOn,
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
                        indication = ripple(color = EnergyOrangeLight),
                        role = Role.Button,
                        onClick = onToggleMenu,
                    )
                    .testTag("quick_menu_fab"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = stringResource(R.string.cd_quick_menu_toggle),
                    tint = EnergyOrangeLight,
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
                            .border(0.8.dp, CementGrayDark, CircleShape)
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
    orangeGrayThemeEnabled: Boolean,
    isCheckingUpdate: Boolean,
    onClose: () -> Unit,
    onRefresh: () -> Unit,
    onGoHome: () -> Unit,
    onToggleKeepScreenOn: () -> Unit,
    onToggleOrangeGrayTheme: () -> Unit,
    onCaptureAndShare: () -> Unit,
    onCheckUpdate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .neumorphicSurface(
                cornerRadius = 22.dp,
                surfaceColor = CementGrayBase,
                borderColor = EnergyOrange,
                borderWidth = 1.dp,
                shadowOffset = 5.dp,
                shadowBlur = 12.dp,
            )
            .background(glassNeumorphicBrush())
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp)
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
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(EnergyOrangeSubtle)
                    .border(1.dp, EnergyOrange, RoundedCornerShape(8.dp)),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = EnergyOrangeLight,
                    modifier = Modifier.size(18.dp),
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = EnergyOrangeLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.quick_menu_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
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
                    tint = TextSecondary,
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
            testTag = "quick_action_keep_screen_on",
            onClick = onToggleKeepScreenOn,
        )

        // 4. Giao diện Cam-Xám (single line, zero clipping)
        QuickMenuSwitchRow(
            label = stringResource(R.string.action_orange_gray_theme),
            icon = Icons.Rounded.Palette,
            checked = orangeGrayThemeEnabled,
            testTag = "quick_action_orange_gray_theme",
            onToggle = onToggleOrangeGrayTheme,
        )

        // 5. Chụp & Chia sẻ
        QuickMenuActionButton(
            label = stringResource(R.string.action_capture_share),
            icon = Icons.Rounded.Share,
            isActive = false,
            showStatusLed = false,
            isLoading = false,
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
                            EnergyOrange.copy(alpha = 0.55f),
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
                color = EnergyOrangeLight,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.footer_developer),
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun QuickMenuSwitchRow(
    label: String,
    icon: ImageVector,
    checked: Boolean,
    testTag: String,
    onToggle: () -> Unit,
) {
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 16.dp else 2.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "theme_switch_thumb",
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .neumorphicSurface(
                cornerRadius = 14.dp,
                surfaceColor = CementGrayBase,
                borderColor = EnergyOrange,
                borderWidth = 1.dp,
                shadowOffset = 3.dp,
                shadowBlur = 6.dp,
                isActiveGlow = checked,
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = EnergyOrangeLight),
                role = Role.Switch,
                onClick = onToggle,
            )
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag(testTag),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (checked) EnergyOrangeLight else EnergyOrange,
            modifier = Modifier.size(18.dp),
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.5.sp,
                letterSpacing = 0.sp,
            ),
            color = if (checked) EnergyOrangeLight else TextPrimary,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )

        Spacer(modifier = Modifier.width(6.dp))

        // Compact Neumorphic Toggle Pill (36.dp x 22.dp inside 48.dp-tall clickable row)
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier
                .width(36.dp)
                .height(22.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(if (checked) EnergyOrange else CementGrayDark)
                .border(
                    width = 1.dp,
                    color = if (checked) EnergyOrangeLight else CementGrayElevated,
                    shape = RoundedCornerShape(11.dp),
                )
                .testTag("orange_gray_theme_switch"),
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(if (checked) TextPrimary else TextSecondary),
            )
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
    testTag: String,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .neumorphicSurface(
                cornerRadius = 14.dp,
                surfaceColor = CementGrayBase,
                borderColor = EnergyOrange,
                borderWidth = 1.dp,
                shadowOffset = 3.dp,
                shadowBlur = 6.dp,
                isActiveGlow = isActive,
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = EnergyOrangeLight),
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag(testTag),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = EnergyOrangeLight,
                trackColor = EnergyOrangeSubtle,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp),
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isActive) EnergyOrangeLight else EnergyOrange,
                modifier = Modifier.size(20.dp),
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
            color = if (isActive) EnergyOrangeLight else TextPrimary,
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
                        } else {
                            Brush.radialGradient(
                                colors = listOf(TextMuted.copy(alpha = 0.45f), CementGrayDark),
                            )
                        },
                    )
                    .border(
                        width = 1.dp,
                        color = if (isActive) EnergyOrangeLight else TextMuted.copy(alpha = 0.5f),
                        shape = CircleShape,
                    )
                    .testTag("keep_screen_status_led"),
            )
        }
    }
}
