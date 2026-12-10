// File: app/src/main/java/com/quillora/novelwriter/ui/components/MaterialBackdrop.kt
// The Material You pattern language as one soft layer: overlapping shapes,
// gradients, organic forms and dynamic colour blocks.

package com.quillora.novelwriter.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate

/**
 * A quiet, asymmetric composition of overlapping dynamic-colour shapes —
 * sits behind headers, splash and empty states.
 */
@Composable
fun MaterialBackdrop(
    modifier: Modifier = Modifier,
    intensity: Float = 0.16f,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // gradient colour block — the big organic form, left
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF4F6BED).copy(alpha = intensity * 1.25f),
                    Color(0xFF9C5FE8).copy(alpha = intensity * 0.75f),
                ),
                start = Offset(w * 0.05f, h * 0.1f),
                end = Offset(w * 0.55f, h * 1.1f),
            ),
            radius = h * 0.85f,
            center = Offset(w * 0.16f, h * 0.42f),
        )

        // overlapping squircle block — right, tilted
        rotate(degrees = -12f, pivot = Offset(w * 0.82f, h * 0.4f)) {
            val sw = w * 0.42f
            val sh = h * 0.78f
            val left = w * 0.62f
            val top = h * 0.02f
            val r = minOf(sw, sh) * 0.30f
            val k = r * 1.33f
            val path = Path().apply {
                moveTo(left + r, top)
                lineTo(left + sw - r, top)
                cubicTo(left + sw - r + k, top, left + sw, top + r - k, left + sw, top + r)
                lineTo(left + sw, top + sh - r)
                cubicTo(left + sw, top + sh - r + k, left + sw - r + k, top + sh, left + sw - r, top + sh)
                lineTo(left + r, top + sh)
                cubicTo(left + r - k, top + sh, left, top + sh - r + k, left, top + sh - r)
                lineTo(left, top + r)
                cubicTo(left, top + r - k, left + r - k, top, left + r, top)
                close()
            }
            drawPath(path, color = Color(0xFF18B6A4).copy(alpha = intensity * 0.85f))
        }

        // small teardrop accent — overlapping the two
        val tdSize = h * 0.42f
        val tdLeft = w * 0.42f
        val tdTop = h * 0.30f
        val cx = tdLeft + tdSize / 2f
        val cy = tdTop + tdSize / 2f
        val rad = tdSize * 0.42f
        val tipX = tdLeft + tdSize
        val tipY = tdTop
        val path = Path().apply {
            moveTo(tipX, tipY)
            cubicTo(
                tipX - rad * 0.12f, tipY + rad * 0.72f,
                cx + rad * 1.02f, cy - rad * 0.62f,
                cx + rad * 0.92f, cy + rad * 0.38f,
            )
            cubicTo(
                cx + rad * 0.82f, cy + rad * 1.02f,
                cx + rad * 0.38f, cy + rad * 1.08f,
                cx, cy + rad * 1.02f,
            )
            cubicTo(
                cx - rad * 0.62f, cy + rad * 1.02f,
                cx - rad * 1.08f, cy + rad * 0.52f,
                cx - rad * 1.04f, cy,
            )
            cubicTo(
                cx - rad * 1.02f, cy - rad * 0.62f,
                cx - rad * 0.52f, cy - rad * 1.08f,
                cx + rad * 0.04f, cy - rad * 1.02f,
            )
            cubicTo(
                cx + rad * 0.58f, cy - rad * 0.96f,
                tipX - rad * 0.28f, tipY + rad * 0.06f,
                tipX, tipY,
            )
            close()
        }
        drawPath(path, color = Color(0xFFF2A03D).copy(alpha = intensity))

        // thin pill accent — the quiet line
        drawRoundRect(
            color = Color(0xFF4F6BED).copy(alpha = intensity * 0.9f),
            topLeft = Offset(w * 0.06f, h * 0.86f),
            size = Size(w * 0.22f, h * 0.07f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(h * 0.035f),
        )
    }
}
