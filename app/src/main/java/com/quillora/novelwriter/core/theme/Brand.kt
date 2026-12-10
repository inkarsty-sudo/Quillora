// File: app/src/main/java/com/quillora/novelwriter/core/theme/Brand.kt
// The Quillora brand kit, sampled straight from the launcher mark: the
// dimensional Google-blue gradient, the four-colour ribbon (yellow, green,
// red, blue), and small expressive accents built from them.

package com.quillora.novelwriter.core.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object Brand {
    // The icon's dimensional blues — light sky falling into deep azure.
    val skyBlue = Color(0xFF257DFE)
    val googleBlue = Color(0xFF4285F4)
    val royalBlue = Color(0xFF0144D7)
    val deepAzure = Color(0xFF0029A6)

    // The flowing ribbon at the nib tip.
    val ribbonYellow = Color(0xFFFBBC04)
    val ribbonGreen = Color(0xFF34A853)
    val ribbonRed = Color(0xFFF14336)
    val ribbonBlue = Color(0xFF4285F4)
    val ribbon = listOf(ribbonYellow, ribbonGreen, ribbonRed, ribbonBlue)

    /** Hero-surface gradient: sky → royal → deep azure, diagonal like the icon. */
    val blueGradient = Brush.linearGradient(listOf(skyBlue, royalBlue, deepAzure))
}

/** The four-colour ribbon as a slim pill strip — the signature accent. */
@Composable
fun RibbonStrip(modifier: Modifier = Modifier) {
    Row(modifier = modifier.height(6.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Brand.ribbon.forEach { color ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .background(color, CircleShape),
            )
        }
    }
}

/** Playful ribbon dots — the icon's confetti, for hero corners and footers. */
@Composable
fun RibbonDots(modifier: Modifier = Modifier, dotSize: Dp = 10.dp) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(dotSize / 2)) {
        listOf(
            dotSize * 1.2f to Brand.ribbonYellow,
            dotSize * 0.8f to Brand.ribbonGreen,
            dotSize * 1.2f to Brand.ribbonRed,
            dotSize * 0.8f to Brand.ribbonBlue,
        ).forEach { (size, color) ->
            Box(modifier = Modifier.size(size).background(color, CircleShape))
        }
    }
}
