// File: app/src/main/java/com/quillora/novelwriter/core/theme/StageAccent.kt
// The accent color of the stage — the one hue the writer picks to make the
// app theirs. Every accent derives the full family (bright, mid, tiles,
// highlights, on-accent ink) from a single base color, and the choice
// persists across launches.

package com.quillora.novelwriter.core.theme

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.quillora.novelwriter.R

private val AccentCanvas = Color(0xFF071220)

private fun mix(a: Color, b: Color, t: Float): Color = Color(
    red = a.red + (b.red - a.red) * t,
    green = a.green + (b.green - a.green) * t,
    blue = a.blue + (b.blue - a.blue) * t,
    alpha = 1f,
)

@Immutable
data class AccentSpec(
    val key: String,
    val base: Color,
    @StringRes val labelRes: Int,
) {
    val mid: Color get() = mix(base, Color.White, 0.16f)
    val deep: Color get() = mix(base, AccentCanvas, 0.62f)
    val icon: Color get() = mix(base, Color.White, 0.48f)
    val highlight: Color get() = base.copy(alpha = 0.18f)
    val savePill: Color get() = mix(base, AccentCanvas, 0.78f)
    val avatar: Color get() = mix(base, AccentCanvas, 0.55f)
    val tileTop: Color get() = mix(base, AccentCanvas, 0.45f)
    val tileBottom: Color get() = mix(base, AccentCanvas, 0.68f)
    val onAccent: Color get() = mix(base, AccentCanvas, 0.92f)
}

val AccentChoices: List<AccentSpec> = listOf(
    AccentSpec("cyan", Color(0xFF56DEEB), R.string.accent_cyan),
    AccentSpec("sky", Color(0xFF5AB4F0), R.string.accent_sky),
    AccentSpec("indigo", Color(0xFF7C8CF8), R.string.accent_indigo),
    AccentSpec("violet", Color(0xFFA97CF2), R.string.accent_violet),
    AccentSpec("rose", Color(0xFFF072B6), R.string.accent_rose),
    AccentSpec("coral", Color(0xFFF5876B), R.string.accent_coral),
    AccentSpec("amber", Color(0xFFF2B95C), R.string.accent_amber),
    AccentSpec("emerald", Color(0xFF55D6A6), R.string.accent_emerald),
)

object StageAccentState {
    var current by mutableStateOf(AccentChoices.first())

    fun fromColor(color: Color): AccentSpec {
        AccentChoices.forEach { spec ->
            if (spec.base == color) return spec
        }
        val nearest = AccentChoices.minByOrNull { spec ->
            val dr = spec.base.red - color.red
            val dg = spec.base.green - color.green
            val db = spec.base.blue - color.blue
            dr * dr + dg * dg + db * db
        }
        return if (nearest != null && colorDistance(nearest.base, color) < 0.02f) {
            nearest
        } else {
            AccentSpec("custom", color, R.string.accent_cyan)
        }
    }

    private fun colorDistance(a: Color, b: Color): Float {
        val dr = a.red - b.red
        val dg = a.green - b.green
        val db = a.blue - b.blue
        return dr * dr + dg * dg + db * db
    }
}
