package com.example.ui.theme

import android.graphics.BlurMaskFilter
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Dual-light-source Cement Gray Neumorphism modifier with a crisp 1.dp Energy Orange border.
 * Top-left highlight (#3A3D42) + bottom-right depth (#18191C) create a tactile 3D extruded look.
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
): Modifier = composed {
    val shape = RoundedCornerShape(cornerRadius)
    val surfaceBrush = Brush.linearGradient(
        colors = if (isActiveGlow) {
            listOf(
                Color(0xFF35302D),
                surfaceColor,
                CementGrayDark,
            )
        } else {
            listOf(
                Color(0xFF31353B),
                surfaceColor,
                Color(0xFF26292E),
            )
        },
    )

    this
        .drawBehind {
            val radiusPx = cornerRadius.toPx()
            val offsetPx = shadowOffset.toPx()
            val blurPx = shadowBlur.toPx().coerceAtLeast(1f)

            drawIntoCanvas { canvas ->
                val frameworkPaint = Paint().asFrameworkPaint().apply {
                    isAntiAlias = true
                }

                // Bottom-Right Dark Shadow (#18191C)
                frameworkPaint.color = darkShadowColor.toArgb()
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

                // Top-Left Light Highlight (#3A3D42)
                frameworkPaint.color = lightShadowColor.toArgb()
                frameworkPaint.maskFilter = BlurMaskFilter(blurPx * 0.9f, BlurMaskFilter.Blur.NORMAL)
                canvas.nativeCanvas.drawRoundRect(
                    -offsetPx,
                    -offsetPx,
                    size.width - offsetPx,
                    size.height - offsetPx,
                    radiusPx,
                    radiusPx,
                    frameworkPaint,
                )

                // Optional Soft Energy Orange Glow when active
                if (isActiveGlow) {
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
        .border(
            width = borderWidth,
            color = borderColor,
            shape = shape,
        )
}

@Composable
fun glassNeumorphicBrush(): Brush = Brush.verticalGradient(
    colors = listOf(
        Color(0xF032363D),
        CementGrayGlass,
        Color(0xF224272C),
    ),
)
