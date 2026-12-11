// File: app/src/main/java/com/quillora/novelwriter/core/theme/Theme.kt
// Root theme — the fixed Quillora stage. One dark-stage palette everywhere
// (deep slate canvas, soft cyan accents) so the editor, sidebar, tabs and
// every page share exactly the same look. Material 3 shapes and Baloo 2
// throughout; the stage palette lives in StageTheme.kt.

package com.quillora.novelwriter.core.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

/**
 * Material 3 shape family: soft, generous rounded corners — the friendly
 * Material You feel. The wave lives only in accents (bar edges, loaders,
 * the splash), never on every surface.
 */
val QuilloraShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun QuilloraTheme(
    content: @Composable () -> Unit,
) {
    StageTheme(content = content)
}
