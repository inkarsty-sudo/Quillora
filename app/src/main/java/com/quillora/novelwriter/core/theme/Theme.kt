// File: app/src/main/java/com/quillora/novelwriter/core/theme/Theme.kt
// Root Compose theme: color themes x design systems (Classic, Material You,
// Liquid Glass, Modern) with an optional user accent color.

package com.quillora.novelwriter.core.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun QuilloraTheme(
    theme: AppTheme,
    design: AppDesign = AppDesign.CLASSIC,
    accentColor: Int? = null,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = remember(theme, design, accentColor) {
        var scheme = if (design == AppDesign.MATERIAL && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (theme.isDark) {
                dynamicDarkColorScheme(context)
            } else {
                dynamicLightColorScheme(context)
            }
        } else {
            colorSchemeFor(theme)
        }
        if (accentColor != null) {
            val accent = Color(accentColor)
            val onAccent = if (accent.luminance() > 0.5f) Color.Black else Color.White
            scheme = scheme.copy(
                primary = accent,
                onPrimary = onAccent,
                secondary = accent.copy(alpha = 0.85f),
                onSecondary = onAccent,
                primaryContainer = accent.copy(alpha = 0.15f),
                onPrimaryContainer = scheme.onSurface,
            )
        }
        if (design == AppDesign.GLASS) {
            scheme = scheme.copy(
                surface = scheme.surface.copy(alpha = 0.72f),
                surfaceVariant = scheme.surfaceVariant.copy(alpha = 0.65f),
                surfaceContainerLowest = scheme.surfaceContainerLowest.copy(alpha = 0.55f),
                surfaceContainerLow = scheme.surfaceContainerLow.copy(alpha = 0.62f),
                surfaceContainer = scheme.surfaceContainer.copy(alpha = 0.68f),
                surfaceContainerHigh = scheme.surfaceContainerHigh.copy(alpha = 0.74f),
                surfaceContainerHighest = scheme.surfaceContainerHighest.copy(alpha = 0.80f),
            )
        }
        scheme
    }
    val shapes = remember(design) {
        when (design) {
            AppDesign.CLASSIC -> Shapes()
            AppDesign.MATERIAL -> Shapes(
                extraSmall = RoundedCornerShape(12.dp),
                small = RoundedCornerShape(16.dp),
                medium = RoundedCornerShape(22.dp),
                large = RoundedCornerShape(28.dp),
                extraLarge = RoundedCornerShape(36.dp),
            )
            AppDesign.GLASS -> Shapes(
                extraSmall = RoundedCornerShape(14.dp),
                small = RoundedCornerShape(20.dp),
                medium = RoundedCornerShape(26.dp),
                large = RoundedCornerShape(32.dp),
                extraLarge = RoundedCornerShape(40.dp),
            )
            AppDesign.MODERN -> Shapes(
                extraSmall = RoundedCornerShape(3.dp),
                small = RoundedCornerShape(5.dp),
                medium = RoundedCornerShape(8.dp),
                large = RoundedCornerShape(12.dp),
                extraLarge = RoundedCornerShape(16.dp),
            )
        }
    }
    val extras = remember(theme) { quilloraExtrasFor(theme) }

    CompositionLocalProvider(LocalQuilloraExtras provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = QuilloraTypography,
            shapes = shapes,
            content = content,
        )
    }
}
