package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.LocalExtraColors
import kotlin.math.cos
import kotlin.math.sin

private data class ParticleSeed(
    val xFraction: Float,
    val yFraction: Float,
    val radius: Float,
    val speed: Float,
    val phase: Float
)

@Composable
fun PoliceTechBackground(
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val extra = LocalExtraColors.current
    val bgColor = MaterialTheme.colorScheme.background
    val primary = MaterialTheme.colorScheme.primary
    val cyan = extra.cyan

    val particles = remember {
        List(18) { i ->
            ParticleSeed(
                xFraction = ((i * 37) % 100) / 100f,
                yFraction = ((i * 53) % 100) / 100f,
                radius = 2f + (i % 4) * 1.4f,
                speed = 0.5f + (i % 3) * 0.3f,
                phase = i * 0.7f
            )
        }
    }

    val drift: Float = if (reducedMotion) {
        0.3f
    } else {
        val infinite = rememberInfiniteTransition(label = "bg_mesh")
        val value by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * Math.PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "mesh_phase"
        )
        value
    }

    Box(modifier = modifier.fillMaxSize().background(bgColor)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft animated gradient mesh blobs
            val blob1Center = Offset(
                x = w * (0.2f + 0.12f * cos(drift)),
                y = h * (0.18f + 0.08f * sin(drift))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primary.copy(alpha = if (extra.isDark) 0.22f else 0.10f), Color.Transparent),
                    center = blob1Center,
                    radius = w * 0.75f
                ),
                radius = w * 0.75f,
                center = blob1Center
            )

            val blob2Center = Offset(
                x = w * (0.82f + 0.10f * sin(drift * 0.8f)),
                y = h * (0.68f + 0.10f * cos(drift * 0.8f))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(cyan.copy(alpha = if (extra.isDark) 0.16f else 0.08f), Color.Transparent),
                    center = blob2Center,
                    radius = w * 0.68f
                ),
                radius = w * 0.68f,
                center = blob2Center
            )

            // Faint tactical grid
            val step = 56f
            var x = 0f
            while (x < w) {
                drawLine(extra.gridLine, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                x += step
            }
            var y = 0f
            while (y < h) {
                drawLine(extra.gridLine, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                y += step
            }

            // Floating tactical particles
            if (extra.isDark) {
                particles.forEach { p ->
                    val px = (p.xFraction * w + 24f * cos(drift * p.speed + p.phase)).coerceIn(0f, w)
                    val py = (p.yFraction * h + 28f * sin(drift * p.speed + p.phase)).coerceIn(0f, h)
                    drawCircle(
                        color = cyan.copy(alpha = 0.24f),
                        radius = p.radius,
                        center = Offset(px, py)
                    )
                }
            }
        }
        content()
    }
}
