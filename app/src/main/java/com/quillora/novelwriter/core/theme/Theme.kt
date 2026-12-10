// File: app/src/main/java/com/quillora/novelwriter/core/theme/Theme.kt
// Root theme — Material 3 / Material You only. Dynamic wallpaper color on
// Android 12+, Google's baseline Material 3 scheme elsewhere, expressive
// shapes and type throughout.

package com.quillora.novelwriter.core.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/**
 * Material 3 Expressive shape family: the Quillora wave motif.
 * Buttons, cards and bars flow; small UI (menus, fields) stays rounded.
 */
val QuilloraShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = wavePillShape(amplitude = 2.5.dp, wavelength = 56.dp),
    large = wavePillShape(amplitude = 3.5.dp, wavelength = 72.dp),
    extraLarge = wavePillShape(amplitude = 3.dp, wavelength = 88.dp),
)

@Composable
fun QuilloraTheme(
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val darkTheme = isSystemInDarkTheme()
    val colorScheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> darkColorScheme()
        else -> lightColorScheme()
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = QuilloraTypography,
        shapes = QuilloraShapes,
        content = content,
    )
}
