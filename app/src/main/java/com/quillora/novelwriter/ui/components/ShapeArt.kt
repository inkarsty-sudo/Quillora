// File: app/src/main/java/com/quillora/novelwriter/ui/components/ShapeArt.kt
// Flat shape illustrations — every decorative picture in the app is built
// from four to five stage colors that follow the writer's accent choice.

package com.quillora.novelwriter.ui.components

import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import com.quillora.novelwriter.core.theme.StageColors

/** Home hero: two shelves of book spines under a small lamp. */
@Composable
fun ShelfArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val a = StageColors.CyanBright
        val b = StageColors.Cyan
        val c = StageColors.TileTop
        val d = StageColors.TileBottom
        val e = StageColors.Pill

        // lamp: soft halo with a bright core
        drawCircle(color = e, radius = h * 0.14f, center = Offset(w * 0.88f, h * 0.12f))
        drawCircle(color = b, radius = h * 0.085f, center = Offset(w * 0.88f, h * 0.12f))

        // shelf bars
        drawRoundRect(
            color = e,
            topLeft = Offset(w * 0.06f, h * 0.52f),
            size = Size(w * 0.88f, h * 0.07f),
            cornerRadius = CornerRadius(h * 0.035f),
        )
        drawRoundRect(
            color = e,
            topLeft = Offset(w * 0.06f, h * 0.90f),
            size = Size(w * 0.88f, h * 0.07f),
            cornerRadius = CornerRadius(h * 0.035f),
        )

        // upper spines
        val upperColors = listOf(a, c, d, b, c, a, d)
        val upperHeights = listOf(0.18f, 0.24f, 0.14f, 0.22f, 0.17f, 0.25f, 0.15f)
        var x = w * 0.10f
        upperHeights.forEachIndexed { i, hh ->
            val sw = w * 0.075f
            drawRoundRect(
                color = upperColors[i % upperColors.size],
                topLeft = Offset(x, h * (0.52f - hh)),
                size = Size(sw, h * hh),
                cornerRadius = CornerRadius(sw * 0.28f),
            )
            x += sw + w * 0.028f
        }
        // one leaning spine
        drawRoundRect(
            color = b,
            topLeft = Offset(w * 0.70f, h * 0.33f),
            size = Size(w * 0.06f, h * 0.19f),
            cornerRadius = CornerRadius(w * 0.02f),
        )

        // lower spines
        val lowerColors = listOf(d, a, c, b, d, a)
        val lowerHeights = listOf(0.16f, 0.12f, 0.18f, 0.13f, 0.17f, 0.11f)
        x = w * 0.12f
        lowerHeights.forEachIndexed { i, hh ->
            val sw = w * 0.085f
            drawRoundRect(
                color = lowerColors[i % lowerColors.size],
                topLeft = Offset(x, h * (0.90f - hh)),
                size = Size(sw, h * hh),
                cornerRadius = CornerRadius(sw * 0.28f),
            )
            x += sw + w * 0.035f
        }
    }
}

/** Create-book card: an open book with a rising spark. */
@Composable
fun CreateBookArt(modifier: Modifier = Modifier) {
    val pulse = androidx.compose.animation.core.rememberInfiniteTransition(label = "spark")
        .animateFloat(
            initialValue = 0.7f,
            targetValue = 1.15f,
            animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                animation = androidx.compose.animation.core.tween(900),
                repeatMode = androidx.compose.animation.core.RepeatMode.Reverse,
            ),
            label = "pulse",
        ).value
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val a = StageColors.CyanBright
        val b = StageColors.Cyan
        val c = StageColors.TileTop
        val d = StageColors.TileBottom

        // backdrop tile
        drawRoundRect(
            color = d,
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = CornerRadius(w * 0.22f),
        )
        // open pages
        drawRoundRect(
            color = b,
            topLeft = Offset(w * 0.12f, h * 0.30f),
            size = Size(w * 0.34f, h * 0.44f),
            cornerRadius = CornerRadius(w * 0.06f),
        )
        drawRoundRect(
            color = a,
            topLeft = Offset(w * 0.54f, h * 0.30f),
            size = Size(w * 0.34f, h * 0.44f),
            cornerRadius = CornerRadius(w * 0.06f),
        )
        // spine
        drawRoundRect(
            color = c,
            topLeft = Offset(w * 0.465f, h * 0.28f),
            size = Size(w * 0.07f, h * 0.48f),
            cornerRadius = CornerRadius(w * 0.03f),
        )
        // spark diamond
        val cx = w * 0.80f
        val cy = h * 0.20f
        val r = w * 0.09f * pulse
        val path = Path().apply {
            moveTo(cx, cy - r)
            lineTo(cx + r * 0.55f, cy)
            lineTo(cx, cy + r)
            lineTo(cx - r * 0.55f, cy)
            close()
        }
        drawPath(path = path, color = a)
    }
}

/** Story Bible hero: a heavy open book with a bookmark and stars. */
@Composable
fun BibleArt(modifier: Modifier = Modifier) {
    val twinkle = androidx.compose.animation.core.rememberInfiniteTransition(label = "stars")
        .animateFloat(
            initialValue = 0.55f,
            targetValue = 1.1f,
            animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                animation = androidx.compose.animation.core.tween(1100),
                repeatMode = androidx.compose.animation.core.RepeatMode.Reverse,
            ),
            label = "twinkle",
        ).value
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val a = StageColors.CyanBright
        val b = StageColors.Cyan
        val c = StageColors.TileTop
        val d = StageColors.TileBottom

        drawRoundRect(
            color = d,
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = CornerRadius(w * 0.20f),
        )
        // book pages
        drawRoundRect(
            color = b,
            topLeft = Offset(w * 0.10f, h * 0.34f),
            size = Size(w * 0.36f, h * 0.42f),
            cornerRadius = CornerRadius(w * 0.05f),
        )
        drawRoundRect(
            color = a,
            topLeft = Offset(w * 0.54f, h * 0.34f),
            size = Size(w * 0.36f, h * 0.42f),
            cornerRadius = CornerRadius(w * 0.05f),
        )
        drawRoundRect(
            color = c,
            topLeft = Offset(w * 0.46f, h * 0.31f),
            size = Size(w * 0.08f, h * 0.48f),
            cornerRadius = CornerRadius(w * 0.03f),
        )
        // bookmark ribbon
        drawRoundRect(
            color = a,
            topLeft = Offset(w * 0.455f, h * 0.16f),
            size = Size(w * 0.09f, h * 0.28f),
            cornerRadius = CornerRadius(w * 0.02f),
        )
        // two stars
        listOf(0.16f to 0.20f, 0.84f to 0.17f).forEach { (fx, fy) ->
            val cx = w * fx
            val cy = h * fy
            val r = w * 0.055f * twinkle
            val path = Path().apply {
                moveTo(cx, cy - r)
                lineTo(cx + r * 0.5f, cy)
                lineTo(cx, cy + r)
                lineTo(cx - r * 0.5f, cy)
                close()
            }
            drawPath(path = path, color = b)
        }
    }
}

/** Welcome hero: a page, a pen and a lamp — the writing desk, abstracted. */
@Composable
fun WriterArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val a = StageColors.CyanBright
        val b = StageColors.Cyan
        val c = StageColors.TileTop
        val d = StageColors.TileBottom
        val e = StageColors.Pill

        // backdrop
        drawRoundRect(
            color = d,
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = CornerRadius(h * 0.10f),
        )
        // lamp glow
        drawCircle(color = c, radius = h * 0.22f, center = Offset(w * 0.82f, h * 0.22f))
        drawCircle(color = b, radius = h * 0.12f, center = Offset(w * 0.82f, h * 0.22f))
        // desk line
        drawRoundRect(
            color = e,
            topLeft = Offset(w * 0.06f, h * 0.74f),
            size = Size(w * 0.88f, h * 0.06f),
            cornerRadius = CornerRadius(h * 0.03f),
        )
        // page
        drawRoundRect(
            color = a,
            topLeft = Offset(w * 0.12f, h * 0.30f),
            size = Size(w * 0.38f, h * 0.44f),
            cornerRadius = CornerRadius(h * 0.05f),
        )
        // page lines
        listOf(0.40f, 0.50f, 0.60f).forEachIndexed { i, fy ->
            drawRoundRect(
                color = c,
                topLeft = Offset(w * 0.17f, h * fy),
                size = Size(w * (0.28f - i * 0.05f), h * 0.035f),
                cornerRadius = CornerRadius(h * 0.018f),
            )
        }
        // pen
        val path = Path().apply {
            moveTo(w * 0.58f, h * 0.68f)
            lineTo(w * 0.78f, h * 0.30f)
            lineTo(w * 0.84f, h * 0.34f)
            lineTo(w * 0.64f, h * 0.72f)
            close()
        }
        drawPath(path = path, color = b)
        drawCircle(color = e, radius = h * 0.03f, center = Offset(w * 0.61f, h * 0.70f))
    }
}

/** Pen-name step: one large quill nib. */
@Composable
fun PenArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val a = StageColors.CyanBright
        val b = StageColors.Cyan
        val c = StageColors.TileTop
        val d = StageColors.TileBottom

        drawRoundRect(
            color = d,
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = CornerRadius(h * 0.16f),
        )
        // nib body
        val path = Path().apply {
            moveTo(w * 0.30f, h * 0.78f)
            lineTo(w * 0.62f, h * 0.16f)
            quadraticTo(w * 0.68f, h * 0.10f, w * 0.74f, h * 0.14f)
            lineTo(w * 0.72f, h * 0.44f)
            quadraticTo(w * 0.70f, h * 0.72f, w * 0.44f, h * 0.86f)
            close()
        }
        drawPath(path = path, color = a)
        // nib slit + hole
        val slit = Path().apply {
            moveTo(w * 0.44f, h * 0.76f)
            lineTo(w * 0.62f, h * 0.30f)
            lineTo(w * 0.66f, h * 0.32f)
            lineTo(w * 0.49f, h * 0.78f)
            close()
        }
        drawPath(path = slit, color = d)
        drawCircle(color = c, radius = h * 0.05f, center = Offset(w * 0.575f, h * 0.42f))
        // ink drops
        drawCircle(color = b, radius = h * 0.045f, center = Offset(w * 0.26f, h * 0.62f))
        drawCircle(color = c, radius = h * 0.03f, center = Offset(w * 0.20f, h * 0.78f))
    }
}

/**
 * Book-cover fallback: a 4–5 tone shape composition keyed by the book,
 * so every uncoloured cover is unique and follows the accent choice.
 */
@Composable
fun ShapeCover(
    seed: Int,
    modifier: Modifier = Modifier,
    pattern: Int = -1,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val tones = listOf(
            StageColors.TileBottom to StageColors.TileTop,
            StageColors.Cyan to StageColors.CyanBright,
            StageColors.Pill to StageColors.Chip,
            StageColors.TileTop to StageColors.Cyan,
        )
        val (base, accent) = tones[seed.mod(tones.size)]
        val variant = if (pattern in 0..2) pattern else seed.mod(3)

        drawRoundRect(
            color = base,
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = CornerRadius(w * 0.10f),
        )
        when (variant) {
            0 -> {
                // horizon bands
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(0f, h * 0.58f),
                    size = Size(w, h * 0.16f),
                    cornerRadius = CornerRadius(0f),
                )
                drawCircle(
                    color = StageColors.CyanBright,
                    radius = w * 0.18f,
                    center = Offset(w * 0.68f, h * 0.26f),
                )
            }
            1 -> {
                // arches
                drawCircle(
                    color = accent,
                    radius = w * 0.42f,
                    center = Offset(w * 0.5f, h * 0.86f),
                )
                drawCircle(
                    color = StageColors.Cyan,
                    radius = w * 0.22f,
                    center = Offset(w * 0.5f, h * 0.86f),
                )
            }
            else -> {
                // diagonal ribbon
                val path = Path().apply {
                    moveTo(0f, h * 0.72f)
                    lineTo(w, h * 0.36f)
                    lineTo(w, h * 0.56f)
                    lineTo(0f, h * 0.92f)
                    close()
                }
                drawPath(path = path, color = accent)
                drawCircle(
                    color = StageColors.CyanBright,
                    radius = w * 0.10f,
                    center = Offset(w * 0.24f, h * 0.22f),
                )
            }
        }
    }
}
