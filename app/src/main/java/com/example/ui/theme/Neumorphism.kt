package com.example.ui.theme

import android.graphics.BlurMaskFilter
import android.graphics.Paint as AndroidPaint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Dual-light-source Extruded (Convex) Neumorphism modifier.
 *
 * - Dark Cement Gray mode: #2A2D32 surface, #3A3D42 top-left + #18191C bottom-right shadows,
 *   and crisp 1.dp Energy Orange (#FF6B00) border.
 * - Light Gray High-Elevation mode: Monolithic #E0E5EC surface, deep #B8BFC9 bottom-right
 *   + bright #FFFFFF top-left shadows, strictly borderless (0.dp).
 */
fun Modifier.neumorphicSurface(
    cornerRadius: Dp = 18.dp,
    surfaceColor: Color = CementGrayBase,
    lightShadowColor: Color = NeumorphicLightShadow,
    darkShadowColor: Color = NeumorphicDarkShadow,
    borderColor: Color = EnergyOrange,
    borderWidth: Dp = 1.dp,
    shadowOffset: Dp = 4.dp,
    shadowBlur: Dp = 8.dp,
    isActiveGlow: Boolean = false,
    isLightNeumorphism: Boolean = false,
): Modifier = composed {
    val shape = RoundedCornerShape(cornerRadius)
    val effectiveSurface = if (isLightNeumorphism) LightNeuBase else surfaceColor
    val effectiveLightShadow = if (isLightNeumorphism) LightNeuHighlight else lightShadowColor
    val effectiveDarkShadow = if (isLightNeumorphism) LightNeuShadow else darkShadowColor
    val effectiveBorderWidth = if (isLightNeumorphism) 0.dp else borderWidth
    val effectiveOffset = if (isLightNeumorphism) (shadowOffset * 1.45f).coerceAtLeast(5.dp) else shadowOffset
    val effectiveBlur = if (isLightNeumorphism) (shadowBlur * 1.45f).coerceAtLeast(10.dp) else shadowBlur

    val surfaceBrush = if (isLightNeumorphism) {
        // Pure monolithic #E0E5EC extrusion for seamless borderless light Neumorphism
        Brush.linearGradient(colors = listOf(effectiveSurface, effectiveSurface))
    } else {
        Brush.linearGradient(
            colors = if (isActiveGlow) {
                listOf(
                    Color(0xFF35302D),
                    effectiveSurface,
                    CementGrayDark,
                )
            } else {
                listOf(
                    Color(0xFF31353B),
                    effectiveSurface,
                    Color(0xFF26292E),
                )
            },
        )
    }

    this
        .drawBehind {
            val radiusPx = cornerRadius.toPx()
            val offsetPx = effectiveOffset.toPx()
            val blurPx = effectiveBlur.toPx().coerceAtLeast(1f)

            drawIntoCanvas { canvas ->
                val frameworkPaint = Paint().asFrameworkPaint().apply {
                    isAntiAlias = true
                }

                // Bottom-Right Dark Shadow (#B8BFC9 in Light mode, #18191C in Dark mode)
                frameworkPaint.color = effectiveDarkShadow.toArgb()
                frameworkPaint.maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
                canvas.nativeCanvas.drawRoundRect(
                    offsetPx,
                    offsetPx,
                    size.width + offsetPx,
                    size.height + offsetPx,
                    radiusPx,
                    radiusPx,
                    frameworkPaint,
                )

                // Top-Left Bright Highlight (#FFFFFF in Light mode, #3A3D42 in Dark mode)
                frameworkPaint.color = effectiveLightShadow.toArgb()
                frameworkPaint.maskFilter = BlurMaskFilter(
                    if (isLightNeumorphism) blurPx else blurPx * 0.9f,
                    BlurMaskFilter.Blur.NORMAL,
                )
                canvas.nativeCanvas.drawRoundRect(
                    -offsetPx,
                    -offsetPx,
                    size.width - offsetPx,
                    size.height - offsetPx,
                    radiusPx,
                    radiusPx,
                    frameworkPaint,
                )

                // Optional Soft Energy Orange Glow when active in dark mode
                if (isActiveGlow && !isLightNeumorphism) {
                    frameworkPaint.color = EnergyOrangeGlow.toArgb()
                    frameworkPaint.maskFilter = BlurMaskFilter(blurPx * 1.4f, BlurMaskFilter.Blur.NORMAL)
                    canvas.nativeCanvas.drawRoundRect(
                        0f,
                        0f,
                        size.width,
                        size.height,
                        radiusPx,
                        radiusPx,
                        frameworkPaint,
                    )
                }

                frameworkPaint.maskFilter = null
            }
        }
        .clip(shape)
        .background(brush = surfaceBrush, shape = shape)
        .then(
            if (effectiveBorderWidth > 0.dp) {
                Modifier.border(
                    width = effectiveBorderWidth,
                    color = borderColor,
                    shape = shape,
                )
            } else {
                Modifier
            },
        )
}

/**
 * Concave / Pressed (Inset) Neumorphism modifier for recessed inner containers, selected pills,
 * and pressed states. Strictly borderless in Light Gray mode with deep inner shadows
 * (#B8BFC9 top-left inset, #FFFFFF bottom-right inset).
 */
fun Modifier.neumorphicInsetSurface(
    cornerRadius: Dp = 14.dp,
    surfaceColor: Color = LightNeuBase,
    lightShadowColor: Color = LightNeuHighlight,
    darkShadowColor: Color = LightNeuShadow,
    shadowOffset: Dp = 5.dp,
    shadowBlur: Dp = 10.dp,
    borderColor: Color = Color.Transparent,
    borderWidth: Dp = 0.dp,
): Modifier = composed {
    val shape = RoundedCornerShape(cornerRadius)
    this
        .clip(shape)
        .background(surfaceColor, shape)
        .drawWithContent {
            drawContent()
            val radiusPx = cornerRadius.toPx()
            val offsetPx = shadowOffset.toPx()
            val blurPx = shadowBlur.toPx().coerceAtLeast(1f)
            val strokeW = blurPx * 1.8f
            val halfStroke = strokeW / 2f

            drawIntoCanvas { canvas ->
                val native = canvas.nativeCanvas
                val clipPath = Path().apply {
                    addRoundRect(
                        RectF(0f, 0f, size.width, size.height),
                        radiusPx,
                        radiusPx,
                        Path.Direction.CW,
                    )
                }

                native.save()
                native.clipPath(clipPath)

                val strokePaint = AndroidPaint().apply {
                    isAntiAlias = true
                    style = AndroidPaint.Style.STROKE
                    strokeWidth = strokeW
                    maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
                }

                // Inner Top-Left Dark Shadow
                strokePaint.color = darkShadowColor.toArgb()
                native.drawRoundRect(
                    -halfStroke + offsetPx,
                    -halfStroke + offsetPx,
                    size.width + halfStroke + offsetPx,
                    size.height + halfStroke + offsetPx,
                    radiusPx + halfStroke,
                    radiusPx + halfStroke,
                    strokePaint,
                )

                // Inner Bottom-Right Bright White Highlight
                strokePaint.color = lightShadowColor.toArgb()
                native.drawRoundRect(
                    -halfStroke - offsetPx,
                    -halfStroke - offsetPx,
                    size.width + halfStroke - offsetPx,
                    size.height + halfStroke - offsetPx,
                    radiusPx + halfStroke,
                    radiusPx + halfStroke,
                    strokePaint,
                )

                strokePaint.maskFilter = null
                native.restore()
            }
        }
        .then(
            if (borderWidth > 0.dp) {
                Modifier.border(borderWidth, borderColor, shape)
            } else {
                Modifier
            },
        )
}

@Composable
fun glassNeumorphicBrush(isLightNeumorphism: Boolean = false): Brush = if (isLightNeumorphism) {
    Brush.verticalGradient(
        colors = listOf(LightNeuBase, LightNeuBase),
    )
} else {
    Brush.verticalGradient(
        colors = listOf(
            Color(0xF032363D),
            CementGrayGlass,
            Color(0xF224272C),
        ),
    )
}
