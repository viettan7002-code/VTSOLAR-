package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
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

@Composable
fun QuickControlOverlay(
    isExpanded: Boolean,
    isRefreshing: Boolean,
    keepScreenOn: Boolean,
    orangeGrayThemeEnabled: Boolean,
    fabVerticalFraction: Float,
    fabAnchoredRight: Boolean,
    onToggleMenu: () -> Unit,
    onCloseMenu: () -> Unit,
    onFabMoved: (verticalFraction: Float, anchoredRight: Boolean) -> Unit,
    onRefresh: () -> Unit,
    onGoHome: () -> Unit,
    onToggleKeepScreenOn: () -> Unit,
    onToggleOrangeGrayTheme: () -> Unit,
    onCaptureAndShare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val containerWidthPx = with(density) { maxWidth.toPx() }
        val containerHeightPx = with(density) { maxHeight.toPx() }

        val refreshButtonSizeDp = 48.dp
        val menuButtonSizeDp = 50.dp
        val buttonGapDp = 8.dp
        val dockWidthDp = refreshButtonSizeDp + buttonGapDp + menuButtonSizeDp
        val dockHeightDp = menuButtonSizeDp

        val dockWidthPx = with(density) { dockWidthDp.toPx() }
        val dockHeightPx = with(density) { dockHeightDp.toPx() }
        val edgeMarginPx = with(density) { 12.dp.toPx() }
        val topMarginPx = with(density) { 10.dp.toPx() }
        val bottomMarginPx = with(density) { 16.dp.toPx() }

        val minX = edgeMarginPx
        val maxX = (containerWidthPx - dockWidthPx - edgeMarginPx).coerceAtLeast(minX)
        val minY = topMarginPx
        val maxY = (containerHeightPx - dockHeightPx - bottomMarginPx).coerceAtLeast(minY)
        val verticalSpan = (maxY - minY).coerceAtLeast(1f)

        var isDragging by remember { mutableStateOf(false) }
        var dragX by remember { mutableFloatStateOf(if (fabAnchoredRight) maxX else minX) }
        var dragY by remember { mutableFloatStateOf(minY + fabVerticalFraction * verticalSpan) }

        val targetX = if (isDragging) dragX else if (fabAnchoredRight) maxX else minX
        val targetY = if (isDragging) dragY else (minY + fabVerticalFraction * verticalSpan).coerceIn(minY, maxY)

        LaunchedEffect(fabAnchoredRight, fabVerticalFraction, maxX, maxY) {
            if (!isDragging) {
                dragX = if (fabAnchoredRight) maxX else minX
                dragY = (minY + fabVerticalFraction * verticalSpan).coerceIn(minY, maxY)
            }
        }

        val animatedX by animateFloatAsState(
            targetValue = targetX,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
            label = "fab_dock_x",
        )
        val animatedY by animateFloatAsState(
            targetValue = targetY,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
            label = "fab_dock_y",
        )

        val currentX = if (isDragging) dragX else animatedX
        val currentY = if (isDragging) dragY else animatedY

        // Scrim to dismiss quick menu when tapping outside
        AnimatedVisibility(
            visible = isExpanded,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x52121417))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onCloseMenu,
                    )
                    .testTag("quick_menu_scrim"),
            )
        }

        // Expanded Frosted-Glass / Neumorphic Quick Menu anchored safely next to the FAB dock
        val menuWidthDp = 252.dp
        val menuWidthPx = with(density) { menuWidthDp.toPx() }
        val estimatedMenuHeightPx = with(density) { 360.dp.toPx() }
        val gapPx = with(density) { 10.dp.toPx() }

        val openAbove = (currentY + dockHeightPx + gapPx + estimatedMenuHeightPx) > containerHeightPx
        val menuX = if (fabAnchoredRight) {
            (containerWidthPx - edgeMarginPx - menuWidthPx).coerceAtLeast(edgeMarginPx)
        } else {
            edgeMarginPx
        }
        val menuY = if (openAbove) {
            (currentY - estimatedMenuHeightPx - gapPx).coerceAtLeast(topMarginPx)
        } else {
            (currentY + dockHeightPx + gapPx).coerceAtMost(
                (containerHeightPx - estimatedMenuHeightPx - bottomMarginPx).coerceAtLeast(topMarginPx),
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = fadeIn() + scaleIn(
                initialScale = 0.88f,
                transformOrigin = TransformOrigin(
                    pivotFractionX = if (fabAnchoredRight) 1f else 0f,
                    pivotFractionY = if (openAbove) 1f else 0f,
                ),
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            ),
            exit = fadeOut() + scaleOut(
                targetScale = 0.90f,
                transformOrigin = TransformOrigin(
                    pivotFractionX = if (fabAnchoredRight) 1f else 0f,
                    pivotFractionY = if (openAbove) 1f else 0f,
                ),
            ),
            modifier = Modifier.offset {
                IntOffset(menuX.roundToInt(), menuY.roundToInt())
            },
        ) {
            QuickMenuCard(
                keepScreenOn = keepScreenOn,
                orangeGrayThemeEnabled = orangeGrayThemeEnabled,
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
                modifier = Modifier.widthIn(min = 236.dp, max = menuWidthDp),
            )
        }

        // Draggable Compact Control Dock: Circular 1-Tap Refresh Button + Menu FAB
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(buttonGapDp),
            modifier = Modifier
                .offset { IntOffset(currentX.roundToInt(), currentY.roundToInt()) }
                .pointerInput(maxX, maxY, minX, minY, verticalSpan) {
                    detectDragGestures(
                        onDragStart = {
                            isDragging = true
                        },
                        onDragCancel = {
                            isDragging = false
                        },
                        onDragEnd = {
                            isDragging = false
                            val snapRight = (dragX + dockWidthPx / 2f) >= (containerWidthPx / 2f)
                            val newFraction = ((dragY - minY) / verticalSpan).coerceIn(0.02f, 0.88f)
                            onFabMoved(newFraction, snapRight)
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            dragX = (dragX + dragAmount.x).coerceIn(minX, maxX)
                            dragY = (dragY + dragAmount.y).coerceIn(minY, maxY)
                        },
                    )
                },
        ) {
            if (fabAnchoredRight) {
                QuickRefreshCircleButton(
                    isRefreshing = isRefreshing,
                    onClick = onRefresh,
                )
                QuickMenuFabButton(
                    isExpanded = isExpanded,
                    keepScreenOn = keepScreenOn,
                    onClick = onToggleMenu,
                )
            } else {
                QuickMenuFabButton(
                    isExpanded = isExpanded,
                    keepScreenOn = keepScreenOn,
                    onClick = onToggleMenu,
                )
                QuickRefreshCircleButton(
                    isRefreshing = isRefreshing,
                    onClick = onRefresh,
                )
            }
        }
    }
}

@Composable
private fun QuickRefreshCircleButton(
    isRefreshing: Boolean,
    onClick: () -> Unit,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "refresh_spin")
    val spinDegrees by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "refresh_spin_degrees",
    )

    // 48.dp touch target with sleek circular Neumorphism + 1.dp Energy Orange border
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .neumorphicSurface(
                cornerRadius = 24.dp,
                surfaceColor = CementGrayBase,
                borderColor = EnergyOrange,
                borderWidth = 1.dp,
                shadowOffset = 3.dp,
                shadowBlur = 8.dp,
                isActiveGlow = isRefreshing,
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = EnergyOrangeLight),
                role = Role.Button,
                onClick = onClick,
            )
            .testTag("quick_refresh_fab"),
    ) {
        Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = stringResource(R.string.cd_quick_refresh_fab),
            tint = if (isRefreshing) EnergyOrangeLight else EnergyOrange,
            modifier = Modifier
                .size(22.dp)
                .rotate(if (isRefreshing) spinDegrees else 0f),
        )
    }
}

@Composable
private fun QuickMenuFabButton(
    isExpanded: Boolean,
    keepScreenOn: Boolean,
    onClick: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(50.dp)
            .neumorphicSurface(
                cornerRadius = 16.dp,
                surfaceColor = CementGrayBase,
                borderColor = EnergyOrange,
                borderWidth = 1.dp,
                shadowOffset = 4.dp,
                shadowBlur = 9.dp,
                isActiveGlow = isExpanded || keepScreenOn,
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = EnergyOrangeLight),
                role = Role.Button,
                onClick = onClick,
            )
            .testTag("quick_menu_fab"),
    ) {
        Icon(
            imageVector = if (isExpanded) Icons.Rounded.Close else Icons.Rounded.Tune,
            contentDescription = stringResource(
                if (isExpanded) R.string.cd_quick_menu_close else R.string.cd_quick_menu_toggle,
            ),
            tint = if (isExpanded) EnergyOrangeLight else TextPrimary,
            modifier = Modifier.size(23.dp),
        )

        // Live Keep-Screen-On Orange Indicator LED on the FAB corner
        if (keepScreenOn && !isExpanded) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(8.dp)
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

@Composable
private fun QuickMenuCard(
    keepScreenOn: Boolean,
    orangeGrayThemeEnabled: Boolean,
    onClose: () -> Unit,
    onRefresh: () -> Unit,
    onGoHome: () -> Unit,
    onToggleKeepScreenOn: () -> Unit,
    onToggleOrangeGrayTheme: () -> Unit,
    onCaptureAndShare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(9.dp),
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
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("quick_menu_panel"),
    ) {
        // Header Row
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
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        // 1. Làm mới
        QuickMenuActionButton(
            label = stringResource(R.string.action_refresh),
            icon = Icons.Rounded.Refresh,
            isActive = false,
            showStatusLed = false,
            testTag = "quick_action_refresh",
            onClick = onRefresh,
        )

        // 2. Trang chủ
        QuickMenuActionButton(
            label = stringResource(R.string.action_home),
            icon = Icons.Rounded.Home,
            isActive = false,
            showStatusLed = false,
            testTag = "quick_action_home",
            onClick = onGoHome,
        )

        // 3. Giữ sáng (with orange status LED indicator)
        QuickMenuActionButton(
            label = stringResource(R.string.action_keep_screen_on),
            icon = if (keepScreenOn) Icons.Rounded.LightMode else Icons.Outlined.LightMode,
            isActive = keepScreenOn,
            showStatusLed = true,
            testTag = "quick_action_keep_screen_on",
            onClick = onToggleKeepScreenOn,
        )

        // 4. Giao diện Cam-Xám (WebView CSS Injection Switch — Default ON)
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
            testTag = "quick_action_capture_share",
            onClick = onCaptureAndShare,
        )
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
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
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
            .padding(start = 12.dp, end = 8.dp, top = 4.dp, bottom = 4.dp)
            .testTag(testTag),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (checked) EnergyOrangeLight else EnergyOrange,
            modifier = Modifier.size(19.dp),
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (checked) EnergyOrangeLight else TextPrimary,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )

        Spacer(modifier = Modifier.width(4.dp))

        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = TextPrimary,
                checkedTrackColor = EnergyOrange,
                checkedBorderColor = EnergyOrangeLight,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = CementGrayDark,
                uncheckedBorderColor = CementGrayElevated,
            ),
            modifier = Modifier.testTag("orange_gray_theme_switch"),
        )
    }
}

@Composable
private fun QuickMenuActionButton(
    label: String,
    icon: ImageVector,
    isActive: Boolean,
    showStatusLed: Boolean,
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
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isActive) EnergyOrangeLight else EnergyOrange,
            modifier = Modifier.size(20.dp),
        )

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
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
