// File: app/src/main/java/com/quillora/novelwriter/ui/components/Loaders.kt
// Material 3 Expressive loading language, hand-drawn: a shape that morphs
// and rotates with spring kicks, plus a contained orbiting-dot variant.

package com.quillora.novelwriter.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toPx
import com.quillora.novelwriter.core.theme.StageColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * The signature loader: a shape that morphs between rounded forms while
 * it turns — the Material 3 Expressive loading idea, in Quillora's colours.
 * Each morph step lands with a spring kick.
 */
@Composable
fun QuillLoader(
    modifier: Modifier = Modifier,
    color: androidx.compose.ui.graphics.Color = StageColors.CyanBright,
    progress: (() -> Float)? = null,
    strokeWidth: androidx.compose.ui.unit.Dp = 5.dp,
) {
    if (progress != null) {
        Canvas(modifier = modifier) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2f + 2f
            val arcSize = Size(size.width - 2f * inset, size.height - 2f * inset)
            val topLeft = Offset(inset, inset)
            drawArc(
                color = StageColors.Chip.copy(alpha = 0.7f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = stroke,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                ),
            )
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 360f * progress().coerceIn(0f, 1f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = stroke,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                ),
            )
        }
        return
    }
    val transition = rememberInfiniteTransition(label = "quillLoader")
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "spin",
    )
    val morph by transition.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "morph",
    )
    val kick = remember { Animatable(1f) }
    LaunchedEffect(morph.toInt()) {
        kick.snapTo(0.82f)
        kick.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium))
    }

    Canvas(modifier = modifier.size(42.dp)) {
        val base = size.minDimension
        // corner fractions per shape step: circle, squircle, rounded square, soft diamond
        val step = morph.toInt().coerceIn(0, 3)
        val frac = morph - step
        val corners = listOf(0.5f, 0.38f, 0.26f, 0.42f)
        val radius = base * (corners[step] + (corners[(step + 1) % 4] - corners[step]) * frac) * 0.5f

        rotate(degrees = spin) {
            scale(scaleX = kick.value, scaleY = kick.value) {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(base * 0.14f, base * 0.14f),
                    size = Size(base * 0.72f, base * 0.72f),
                    cornerRadius = CornerRadius(radius, radius),
                )
            }
        }
        // satellite dot — the orbiting ink drop
        val orbit = spin * (PI.toFloat() / 180f)
        drawCircle(
            color = StageColors.Cyan,
            radius = base * 0.10f,
            center = Offset(
                center.x + cos(orbit) * base * 0.44f,
                center.y + sin(orbit) * base * 0.44f,
            ),
        )
    }
}

/** Contained variant: dots orbiting inside a tonal circle. */
@Composable
fun OrbitLoader(
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "orbitLoader")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
        label = "phase",
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(56.dp),
    ) {
        Canvas(modifier = Modifier.size(56.dp)) {
            val base = size.minDimension
            drawCircle(color = StageColors.Chip, radius = base * 0.5f)
            val tones = listOf(StageColors.CyanBright, StageColors.Cyan, StageColors.TileTop)
            tones.forEachIndexed { i, tone ->
                val angle = phase + i * (2f * PI.toFloat() / 3f)
                drawCircle(
                    color = tone,
                    radius = base * (0.10f + 0.03f * ((i + 1) % 2)),
                    center = Offset(
                        center.x + cos(angle) * base * 0.28f,
                        center.y + sin(angle) * base * 0.28f,
                    ),
                )
            }
        }
    }
}
