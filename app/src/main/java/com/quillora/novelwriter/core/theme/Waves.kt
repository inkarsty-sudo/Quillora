// File: app/src/main/java/com/quillora/novelwriter/core/theme/Waves.kt
// The Quillora wave motif: flowing shapes for buttons, bars and loaders.

package com.quillora.novelwriter.core.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.sin

/**
 * A pill-like bar whose top and bottom edges flow as gentle waves.
 * Perfect for buttons and cards.
 */
fun wavePillShape(amplitude: Dp = 2.5.dp, wavelength: Dp = 56.dp): Shape =
    GenericShape { size, _ ->
        val amp = amplitude.toPx()
        val wl = wavelength.toPx().coerceAtLeast(24f)
        val midTop = amp
        val midBottom = size.height - amp
        moveTo(0f, midTop)
        appendWaves(size.width, midTop, amp, wl, downward = true)
        lineTo(size.width, midBottom)
        appendWaves(size.width, midBottom, amp, wl, downward = false)
        close()
    }

/**
 * A rectangle whose bottom edge flows as a wave — for app bars,
 * toolbars and stats bars.
 */
fun waveBarShape(amplitude: Dp = 3.dp, wavelength: Dp = 72.dp): Shape =
    GenericShape { size, _ ->
        val amp = amplitude.toPx()
        val wl = wavelength.toPx().coerceAtLeast(24f)
        val midBottom = size.height - amp
        moveTo(0f, 0f)
        lineTo(size.width, 0f)
        lineTo(size.width, midBottom)
        appendWaves(size.width, midBottom, amp, wl, downward = false)
        close()
    }

private fun Path.appendWaves(width: Float, baseY: Float, amp: Float, wavelength: Float, downward: Boolean) {
    val sign = if (downward) -1f else 1f
    var x = 0f
    var up = true
    while (x < width) {
        val end = (x + wavelength / 2f).coerceAtMost(width)
        val peak = if (up) sign * amp else -sign * amp
        cubicTo(
            x + (end - x) * 0.36f, baseY + peak,
            x + (end - x) * 0.64f, baseY + peak,
            end, baseY,
        )
        x = end
        up = !up
    }
}

/** Animated flowing wave — the Quillora loading mark. */
@Composable
fun WaveLoader(
    modifier: Modifier = Modifier.size(width = 96.dp, height = 28.dp),
    color: Color = MaterialThemeColorPrimary(),
) {
    val transition = rememberInfiniteTransition(label = "wave-loader")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "phase",
    )
    Canvas(modifier = modifier) {
        val strokeWidth = 5.dp.toPx()
        val amplitude = (size.height / 2f) - strokeWidth
        val mid = size.height / 2f
        val path = Path()
        val step = 4f
        var x = 0f
        while (x <= size.width) {
            val t = x / size.width
            val y = mid + amplitude * sin(t * 3f * Math.PI.toFloat() + phase)
            if (x == 0f) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
            x += step
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
    }
}

/** Thin decorative wave line — headers and empty states. */
@Composable
fun WaveDivider(
    modifier: Modifier = Modifier,
    color: Color = MaterialThemeColorPrimary(),
) {
    Canvas(modifier = modifier) {
        val amplitude = size.height / 2f
        val mid = size.height / 2f
        val path = Path()
        var x = 0f
        while (x <= size.width) {
            val y = mid + amplitude * sin(x / 40f * 2f * Math.PI.toFloat())
            if (x == 0f) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
            x += 4f
        }
        drawPath(path = path, color = color, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
private fun MaterialThemeColorPrimary(): Color =
    androidx.compose.material3.MaterialTheme.colorScheme.primary
