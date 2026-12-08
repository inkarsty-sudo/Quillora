// File: app/src/main/java/com/quillora/novelwriter/core/theme/Theme.kt
// Root Compose theme applying one of the four locked palettes; dynamic color is intentionally OFF.

package com.quillora.novelwriter.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember

@Composable
fun QuilloraTheme(
    theme: AppTheme,
    content: @Composable () -> Unit,
) {
    val colorScheme = remember(theme) { colorSchemeFor(theme) }
    val extras = remember(theme) { quilloraExtrasFor(theme) }

    CompositionLocalProvider(LocalQuilloraExtras provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = QuilloraTypography,
            content = content,
        )
    }
}
