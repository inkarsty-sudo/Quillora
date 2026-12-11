// File: app/src/main/java/com/quillora/novelwriter/core/theme/StageTheme.kt
// The Quillora stage — the one fixed dark-stage palette the whole app wears
// (deep slate canvas, soft cyan accents, teal gradient icon tiles). It mirrors
// the settings reference exactly: rows #14202E on canvas #071220, pills
// #1F2B39, ink #EAF2FF, cyan #77D5E1, tile icon #9EF0FC.

package com.quillora.novelwriter.core.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

object StageColors {
    val Canvas = Color(0xFF071220)
    val Row = Color(0xFF14202E)
    val Chip = Color(0xFF1B2A38)
    val Pill = Color(0xFF1F2B39)
    val Ink = Color(0xFFEAF2FF)
    val Body = Color(0xFF97A2B2)
    val Dim = Color(0xFF8FA0B4)
    val Warning = Color(0xFFE8B866)

    // Accent-derived — live values from the writer's color choice.
    val Cyan get() = StageAccentState.current.mid
    val CyanBright get() = StageAccentState.current.base
    val OnCyan get() = StageAccentState.current.onAccent
    val TileIcon get() = StageAccentState.current.icon
    val TileTop get() = StageAccentState.current.tileTop
    val TileBottom get() = StageAccentState.current.tileBottom
    val Highlight get() = StageAccentState.current.highlight
    val SavePill get() = StageAccentState.current.savePill
    val AvatarTeal get() = StageAccentState.current.avatar
}

val StageQuilloraExtras = QuilloraExtras(
    editorBackground = StageColors.Canvas,
    editorText = StageColors.Ink,
    editorHint = StageColors.Dim,
    cardBackground = StageColors.Row,
    divider = StageColors.Chip,
    success = StageColors.Cyan,
    warning = StageColors.Warning,
)

fun stageColorScheme(): ColorScheme = darkColorScheme(
    primary = StageColors.Cyan,
    onPrimary = StageColors.OnCyan,
    primaryContainer = StageColors.Highlight,
    onPrimaryContainer = StageColors.TileIcon,
    secondary = StageColors.Dim,
    onSecondary = StageColors.OnCyan,
    secondaryContainer = StageColors.Chip,
    onSecondaryContainer = StageColors.Body,
    tertiary = StageColors.TileTop,
    onTertiary = StageColors.TileIcon,
    tertiaryContainer = StageColors.TileBottom,
    onTertiaryContainer = StageColors.TileIcon,
    background = StageColors.Canvas,
    onBackground = StageColors.Ink,
    surface = StageColors.Row,
    onSurface = StageColors.Ink,
    surfaceVariant = StageColors.Chip,
    onSurfaceVariant = StageColors.Body,
    surfaceContainerLowest = Color(0xFF0B1826),
    surfaceContainerLow = Color(0xFF0E1B29),
    surfaceContainer = StageColors.Row,
    surfaceContainerHigh = StageColors.Chip,
    surfaceContainerHighest = StageColors.Pill,
    outline = Color(0xFF2A3A4A),
    outlineVariant = StageColors.Chip,
    inverseSurface = StageColors.Ink,
    inverseOnSurface = StageColors.Canvas,
    inversePrimary = StageColors.TileBottom,
    scrim = Color(0x99000000),
    error = Color(0xFFF28B82),
    onError = StageColors.OnCyan,
    errorContainer = Color(0xFF4A2320),
    onErrorContainer = Color(0xFFF28B82),
    surfaceTint = StageColors.Cyan,
)

@Composable
fun StageTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalQuilloraExtras provides StageQuilloraExtras) {
        MaterialTheme(
            colorScheme = stageColorScheme(),
            typography = QuilloraTypography,
            shapes = QuilloraShapes,
            content = content,
        )
    }
}
