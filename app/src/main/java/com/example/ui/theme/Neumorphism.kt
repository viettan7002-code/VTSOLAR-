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
 * Dual-light-source Extruded (Convex) Borderless 3D Neumorphism modifier.
 *
 * - Light Gray High-Elevation mode ("Xám sáng nổi"): Monolithic #E0E5EC surface, deep #B8BFC9
 *   bottom-right + bright #FFFFFF top-left shadows, strictly borderless (0.dp).
 * - Ash Gray 3D mode ("Xám tro 3D"): Monolithic #32363D surface, deep #22252A bottom-right
 *   + lifted #424750 top-left shadows, strictly borderless (0.dp).
 */
fun Modifier.neumorphicSurface(
    cornerRadius: Dp = 16.dp,
    surfaceColor: Color = AshGrayBase,
    lightShadowColor: Color = AshGrayShadowLight,
    darkShadowColor: Color = AshGrayShadowDark,
    borderColor: Color = Color.Transparent,
    borderWidth: Dp = 0.dp,
    shadowOffset: Dp = 6.dp,
    shadowBlur: Dp = 12.dp,
    isLightNeumorphism: Boolean = false,
): Modifier = composed {
    val shape = RoundedCornerShape(cornerRadius)
    val effectiveSurface = if (isLightNeumorphism) LightNeuBase else surfaceColor
    val effectiveLightShadow = if (isLightNeumorphism) LightNeuHighlight else lightShadowColor
    val effectiveDarkShadow = if (isLightNeumorphism) LightNeuShadow else darkShadowColor
    val effectiveOffset = shadowOffset.coerceAtLeast(4.dp)
    val effectiveBlur = shadowBlur.coerceAtLeast(8.dp)

    this
        .drawBehind {
            val radiusPx = cornerRadius.toPx()
            val offsetPx = effectiveOffset.toPx()
            val blurPx = effectiveBlur.toPx().coerceAtLeast(1f)

            drawIntoCanvas { canvas ->
                val frameworkPaint = Paint().asFrameworkPaint().apply {
                    isAntiAlias = true
                }

                // Bottom-Right Dark Shadow (#B8BFC9 in Light mode, #22252A in Ash Gray 3D mode)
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

                // Top-Left Bright Highlight (#FFFFFF in Light mode, #424750 in Ash Gray 3D mode)
                frameworkPaint.color = effectiveLightShadow.toArgb()
                frameworkPaint.maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
                canvas.nativeCanvas.drawRoundRect(
                    -offsetPx,
                    -offsetPx,
                    size.width - offsetPx,
                    size.height - offsetPx,
                    radiusPx,
                    radiusPx,
                    frameworkPaint,
                )

                frameworkPaint.maskFilter = null
            }
        }
        .clip(shape)
        .background(color = effectiveSurface, shape = shape)
        .then(
            if (borderWidth > 0.dp && borderColor != Color.Transparent) {
                Modifier.border(
                    width = borderWidth,
                    color = borderColor,
                    shape = shape,
                )
            } else {
                Modifier
            },
        )
}

/**
 * Concave / Pressed (Inset) Borderless 3D Neumorphism modifier for recessed inner containers,
 * selected pills, and pressed states.
 *
 * - Light Gray mode: #E0E5EC with #B8BFC9 top-left + #FFFFFF bottom-right inner shadows.
 * - Ash Gray 3D mode: #32363D with #22252A top-left + #424750 bottom-right inner shadows.
 */
fun Modifier.neumorphicInsetSurface(
    cornerRadius: Dp = 14.dp,
    surfaceColor: Color = AshGrayBase,
    lightShadowColor: Color = AshGrayShadowLight,
    darkShadowColor: Color = AshGrayShadowDark,
    shadowOffset: Dp = 4.dp,
    shadowBlur: Dp = 8.dp,
    isLightNeumorphism: Boolean = false,
): Modifier = composed {
    val shape = RoundedCornerShape(cornerRadius)
    val effectiveSurface = if (isLightNeumorphism) LightNeuBase else surfaceColor
    val effectiveLightShadow = if (isLightNeumorphism) LightNeuHighlight else lightShadowColor
    val effectiveDarkShadow = if (isLightNeumorphism) LightNeuShadow else darkShadowColor

    this
        .clip(shape)
        .background(effectiveSurface, shape)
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
                strokePaint.color = effectiveDarkShadow.toArgb()
                native.drawRoundRect(
                    -halfStroke + offsetPx,
                    -halfStroke + offsetPx,
                    size.width + halfStroke + offsetPx,
                    size.height + halfStroke + offsetPx,
                    radiusPx + halfStroke,
                    radiusPx + halfStroke,
                    strokePaint,
                )

                // Inner Bottom-Right Highlight
                strokePaint.color = effectiveLightShadow.toArgb()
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
}

@Composable
fun glassNeumorphicBrush(isLightNeumorphism: Boolean = false): Brush = if (isLightNeumorphism) {
    Brush.verticalGradient(
        colors = listOf(LightNeuBase, LightNeuBase),
    )
} else {
    Brush.verticalGradient(
        colors = listOf(AshGrayBase, AshGrayBase),
    )
}
