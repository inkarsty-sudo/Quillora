// File: app/src/main/java/com/quillora/novelwriter/core/theme/Waves.kt
// Living motion: the flowing wave loader and the decorative wave rule.
// Waves belong to motion and ornament only — never to boxes or sections.

package com.quillora.novelwriter.core.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.sin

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

/** Thin decorative wave line — the splash ornament. */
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
