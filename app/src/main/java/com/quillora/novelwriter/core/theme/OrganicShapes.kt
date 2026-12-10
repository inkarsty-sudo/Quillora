// File: app/src/main/java/com/quillora/novelwriter/core/theme/OrganicShapes.kt
// The Material You shape vocabulary: squircles and teardrops alongside
// pills, circles and rounded rectangles.

package com.quillora.novelwriter.core.theme

import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.graphics.Shape

/**
 * The squircle: a square with smoothly curved, continuously flowing
 * corners — the modern app-icon geometry.
 */
fun squircleShape(cornerFraction: Float = 0.30f): Shape = GenericShape { size, _ ->
    val r = minOf(size.width, size.height) * cornerFraction
    val k = r * 1.33f
    moveTo(r, 0f)
    lineTo(size.width - r, 0f)
    cubicTo(size.width - r + k, 0f, size.width, r - k, size.width, r)
    lineTo(size.width, size.height - r)
    cubicTo(size.width, size.height - r + k, size.width - r + k, size.height, size.width - r, size.height)
    lineTo(r, size.height)
    cubicTo(r - k, size.height, 0f, size.height - r + k, 0f, size.height - r)
    lineTo(0f, r)
    cubicTo(0f, r - k, r - k, 0f, r, 0f)
    close()
}

/**
 * The teardrop: a soft circle pinched to one expressive point —
 * organic flair for accents and illustrations.
 */
fun teardropShape(): Shape = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val rad = minOf(size.width, size.height) * 0.42f
    val tipX = size.width
    val tipY = 0f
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
