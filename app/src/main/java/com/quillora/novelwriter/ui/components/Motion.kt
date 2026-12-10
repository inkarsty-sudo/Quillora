// File: app/src/main/java/com/quillora/novelwriter/ui/components/Motion.kt
// Living motion: the Gemini-style sparkle loader and shimmer sweeps.

package com.quillora.novelwriter.ui.components

import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/**
 * The AI thinking mark: a pulsing four-point sparkle with a soft echo —
 * the Gemini loading language, in Quillora's spirit.
 */
@Composable
fun SparkleLoader(
    modifier: Modifier = Modifier,
    color: Color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
) {
    val transition = rememberInfiniteTransition(label = "sparkle")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "phase",
    )
    Canvas(modifier = modifier) {
        val base = size.minDimension
        val pulse = 1f + 0.14f * sin(phase)
        val glow = 0.55f + 0.45f * ((sin(phase) + 1f) / 2f)

        // main sparkle
        withTransform({
            scale(scaleX = pulse, scaleY = pulse, pivot = center)
        }) {
            drawPath(
                path = sparklePath(center = center, radius = base * 0.32f),
                color = color.copy(alpha = glow),
            )
        }
        // trailing echo sparkle, smaller, opposite phase
        val echoPulse = 1f + 0.14f * sin(phase + PI.toFloat())
        withTransform({
            scale(
                scaleX = echoPulse,
                scaleY = echoPulse,
                pivot = Offset(center.x + base * 0.38f, center.y - base * 0.34f),
            )
        }) {
            drawPath(
                path = sparklePath(
                    center = Offset(center.x + base * 0.38f, center.y - base * 0.34f),
                    radius = base * 0.15f,
                ),
                color = color.copy(alpha = 0.35f + 0.35f * ((sin(phase + PI.toFloat()) + 1f) / 2f)),
            )
        }
    }
}

private fun sparklePath(center: Offset, radius: Float): Path {
    val path = Path()
    val pinch = radius * 0.22f
    path.moveTo(center.x, center.y - radius)
    path.cubicTo(
        center.x + pinch, center.y - pinch,
        center.x + pinch, center.y - pinch,
        center.x + radius, center.y,
    )
    path.cubicTo(
        center.x + pinch, center.y + pinch,
        center.x + pinch, center.y + pinch,
        center.x, center.y + radius,
    )
    path.cubicTo(
        center.x - pinch, center.y + pinch,
        center.x - pinch, center.y + pinch,
        center.x - radius, center.y,
    )
    path.cubicTo(
        center.x - pinch, center.y - pinch,
        center.x - pinch, center.y - pinch,
        center.x, center.y - radius,
    )
    path.close()
    return path
}

/**
 * A shimmering sweep bar for streaming AI output — light travels
 * across while the words arrive.
 */
@Composable
fun ShimmerBar(
    modifier: Modifier = Modifier,
    color: Color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatableSpec(),
        label = "shift",
    )
    Canvas(modifier = modifier) {
        val w = size.width
        val x = -w + shift * 2f * w
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    color.copy(alpha = 0.10f),
                    color.copy(alpha = 0.35f),
                    color.copy(alpha = 0.10f),
                ),
                start = Offset(x, 0f),
                end = Offset(x + w, 0f),
            ),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2f),
        )
    }
}

private fun infiniteRepeatableSpec(): InfiniteRepeatableSpec<Float> =
    infiniteRepeatable(
        animation = tween(durationMillis = 1100, easing = LinearEasing),
        repeatMode = RepeatMode.Restart,
    )
