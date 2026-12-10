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
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.sin

private fun wavePillPath(size: Size): Path {
    val amp = (size.height * 0.08f).coerceAtMost(size.height / 3f)
    val wavelength = (size.width / 3f).coerceAtLeast(24f)
    val path = Path()
    path.moveTo(0f, amp)
    path.appendWavesRight(0f, amp, amp, wavelength, width = size.width, startUp = true)
    path.lineTo(size.width, size.height - amp)
    path.appendWavesLeft(size.width, size.height - amp, amp, wavelength, startUp = false)
    path.close()
    return path
}

/**
 * A pill-like bar whose top and bottom edges flow as gentle waves.
 * CornerBasedShape so it can live in MaterialTheme.shapes for every
 * button, card and dialog.
 */
class WavePillShape : CornerBasedShape(
    topStart = CornerSize(0.dp),
    topEnd = CornerSize(0.dp),
    bottomEnd = CornerSize(0.dp),
    bottomStart = CornerSize(0.dp),
) {
    override fun createOutline(
        size: Size,
        topStart: Float,
        topEnd: Float,
        bottomEnd: Float,
        bottomStart: Float,
        layoutDirection: LayoutDirection,
    ): Outline = Outline.Generic(wavePillPath(size))

    override fun copy(
        topStart: CornerSize,
        topEnd: CornerSize,
        bottomEnd: CornerSize,
        bottomStart: CornerSize,
    ): CornerBasedShape = this
}

/** A rectangle whose bottom edge flows as a wave — for app bars and toolbars. */
fun waveBarShape(): Shape = GenericShape { size, _ ->
    val amp = (size.height * 0.14f).coerceAtLeast(4f)
    val wavelength = (size.width / 4f).coerceAtLeast(24f)
    val midBottom = size.height - amp
    moveTo(0f, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width, midBottom)
    appendWavesLeft(size.width, midBottom, amp, wavelength, startUp = true)
    close()
}

private fun Path.appendWavesRight(
    startX: Float,
    baseY: Float,
    amp: Float,
    wavelength: Float,
    width: Float,
    startUp: Boolean,
) {
    var x = startX
    var up = startUp
    while (x < width) {
        val end = (x + wavelength / 2f).coerceAtMost(width)
        val peak = if (up) -amp else amp
        cubicTo(
            x + (end - x) * 0.36f, baseY + peak,
            x + (end - x) * 0.64f, baseY + peak,
            end, baseY,
        )
        x = end
        up = !up
    }
}

private fun Path.appendWavesLeft(
    startX: Float,
    baseY: Float,
    amp: Float,
    wavelength: Float,
    startUp: Boolean,
) {
    var x = startX
    var up = startUp
    while (x > 0f) {
        val start = (x - wavelength / 2f).coerceAtLeast(0f)
        val peak = if (up) -amp else amp
        cubicTo(
            x - (x - start) * 0.36f, baseY + peak,
            x - (x - start) * 0.64f, baseY + peak,
            start, baseY,
        )
        x = start
        up = !up
    }
}

/** Animated flowing wave — the Quillora loading mark. */
@Composable
fun WaveLoader(
    modifier: Modifier = Modifier.size(width = 96.dp, height = 28.dp),
    color: Color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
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
    color: Color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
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
