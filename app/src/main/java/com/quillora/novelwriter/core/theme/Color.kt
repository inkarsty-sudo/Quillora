// File: app/src/main/java/com/quillora/novelwriter/core/theme/Color.kt
// Central color tokens and the four locked theme palettes (Paper, Dark Ink, Sepia, Midnight) plus widget colors.

package com.quillora.novelwriter.core.theme

import androidx.annotation.StringRes
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.quillora.novelwriter.R

object BrandColors {
    val Paper = Color(0xFFF7F3EB)
    val Ink = Color(0xFF1A1A1A)
    val AccentAmber = Color(0xFFC19A5B)
    val AmberDeep = Color(0xFF8A6A33)
    val AmberGlow = Color(0xFFE3C07F)
    val DarkBackground = Color(0xFF121212)
    val DarkSurface = Color(0xFF1E1E1E)
}

@Immutable
data class QuilloraExtras(
    val editorBackground: Color,
    val editorText: Color,
    val editorHint: Color,
    val cardBackground: Color,
    val divider: Color,
    val success: Color,
    val warning: Color,
)

fun colorSchemeFor(theme: AppTheme): ColorScheme = when (theme) {
    AppTheme.PAPER -> lightColorScheme(
        primary = Color(0xFFC19A5B),
        onPrimary = Color(0xFF1A1A1A),
        primaryContainer = Color(0xFFEBD9B8),
        onPrimaryContainer = Color(0xFF3D2E12),
        secondary = Color(0xFF7D6B4F),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFEEDDC2),
        onSecondaryContainer = Color(0xFF2E2413),
        tertiary = Color(0xFF5F6E52),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFDCE7D2),
        onTertiaryContainer = Color(0xFF222B1B),
        error = Color(0xFFB3261E),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFF9DEDC),
        onErrorContainer = Color(0xFF410E0B),
        background = Color(0xFFF7F3EB),
        onBackground = Color(0xFF1A1A1A),
        surface = Color(0xFFF7F3EB),
        onSurface = Color(0xFF1A1A1A),
        surfaceVariant = Color(0xFFEDE5D4),
        onSurfaceVariant = Color(0xFF5C5344),
        surfaceContainerLowest = Color(0xFFFFFCF5),
        surfaceContainerLow = Color(0xFFFBF7F0),
        surfaceContainer = Color(0xFFF2ECE0),
        surfaceContainerHigh = Color(0xFFECE4D5),
        surfaceContainerHighest = Color(0xFFE6DDCC),
        outline = Color(0xFF857A67),
        outlineVariant = Color(0xFFD8CDB8),
        inverseSurface = Color(0xFF322E27),
        inverseOnSurface = Color(0xFFF5EFE3),
        inversePrimary = Color(0xFFE3C07F),
        scrim = Color(0xFF000000),
        surfaceTint = Color(0xFFC19A5B),
    )

    AppTheme.SEPIA -> lightColorScheme(
        primary = Color(0xFFA67B3F),
        onPrimary = Color(0xFFFFF8EE),
        primaryContainer = Color(0xFFE4CFA6),
        onPrimaryContainer = Color(0xFF3A2B12),
        secondary = Color(0xFF8A6D45),
        onSecondary = Color(0xFFFFF8EE),
        secondaryContainer = Color(0xFFE9D7B4),
        onSecondaryContainer = Color(0xFF332713),
        tertiary = Color(0xFF6E7255),
        onTertiary = Color(0xFFFFF8EE),
        tertiaryContainer = Color(0xFFD9DCC0),
        onTertiaryContainer = Color(0xFF252718),
        error = Color(0xFFA33B2A),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFF6DDD4),
        onErrorContainer = Color(0xFF3E1008),
        background = Color(0xFFF0E6D2),
        onBackground = Color(0xFF2B2115),
        surface = Color(0xFFF4EBD9),
        onSurface = Color(0xFF2B2115),
        surfaceVariant = Color(0xFFE5D7BB),
        onSurfaceVariant = Color(0xFF5A4B33),
        surfaceContainerLowest = Color(0xFFFAF2E2),
        surfaceContainerLow = Color(0xFFF5EDDD),
        surfaceContainer = Color(0xFFEFE4CE),
        surfaceContainerHigh = Color(0xFFE8DCC3),
        surfaceContainerHighest = Color(0xFFE2D4B8),
        outline = Color(0xFFA08B66),
        outlineVariant = Color(0xFFD4C19B),
        inverseSurface = Color(0xFF3B2F1E),
        inverseOnSurface = Color(0xFFF3E9D5),
        inversePrimary = Color(0xFFD4B078),
        scrim = Color(0xFF000000),
        surfaceTint = Color(0xFFA67B3F),
    )

    AppTheme.DARK_INK -> darkColorScheme(
        primary = Color(0xFFC19A5B),
        onPrimary = Color(0xFF1A1A1A),
        primaryContainer = Color(0xFF4A3B22),
        onPrimaryContainer = Color(0xFFF0DCB8),
        secondary = Color(0xFFB8A382),
        onSecondary = Color(0xFF2A2113),
        secondaryContainer = Color(0xFF443722),
        onSecondaryContainer = Color(0xFFE8D8BB),
        tertiary = Color(0xFF9FB08A),
        onTertiary = Color(0xFF1D2416),
        tertiaryContainer = Color(0xFF363F2A),
        onTertiaryContainer = Color(0xFFDCE7CB),
        error = Color(0xFFF2B8B5),
        onError = Color(0xFF601410),
        errorContainer = Color(0xFF8C1D18),
        onErrorContainer = Color(0xFFF9DEDC),
        background = Color(0xFF121212),
        onBackground = Color(0xFFECE7DC),
        surface = Color(0xFF1E1E1E),
        onSurface = Color(0xFFECE7DC),
        surfaceVariant = Color(0xFF2A2620),
        onSurfaceVariant = Color(0xFFC7BFB0),
        surfaceContainerLowest = Color(0xFF181613),
        surfaceContainerLow = Color(0xFF201D19),
        surfaceContainer = Color(0xFF292520),
        surfaceContainerHigh = Color(0xFF332E27),
        surfaceContainerHighest = Color(0xFF3D372E),
        outline = Color(0xFF918776),
        outlineVariant = Color(0xFF4A443A),
        inverseSurface = Color(0xFFECE7DC),
        inverseOnSurface = Color(0xFF322E28),
        inversePrimary = Color(0xFF8A6A33),
        scrim = Color(0xFF000000),
        surfaceTint = Color(0xFFC19A5B),
    )

    AppTheme.MIDNIGHT -> darkColorScheme(
        primary = Color(0xFFA78BFA),
        onPrimary = Color(0xFF17102B),
        primaryContainer = Color(0xFF3B2D63),
        onPrimaryContainer = Color(0xFFE4DAFF),
        secondary = Color(0xFFB8A9D9),
        onSecondary = Color(0xFF221A33),
        secondaryContainer = Color(0xFF352B4D),
        onSecondaryContainer = Color(0xFFE6DDF7),
        tertiary = Color(0xFFD8A2C8),
        onTertiary = Color(0xFF2E1B2A),
        tertiaryContainer = Color(0xFF4A2F44),
        onTertiaryContainer = Color(0xFFF6DCEE),
        error = Color(0xFFF2B8B5),
        onError = Color(0xFF601410),
        errorContainer = Color(0xFF8C1D18),
        onErrorContainer = Color(0xFFF9DEDC),
        background = Color(0xFF0C0A14),
        onBackground = Color(0xFFE6E1F2),
        surface = Color(0xFF16121F),
        onSurface = Color(0xFFE6E1F2),
        surfaceVariant = Color(0xFF221B31),
        onSurfaceVariant = Color(0xFFB4A9CC),
        surfaceContainerLowest = Color(0xFF100C1A),
        surfaceContainerLow = Color(0xFF1A1526),
        surfaceContainer = Color(0xFF221B31),
        surfaceContainerHigh = Color(0xFF2B2340),
        surfaceContainerHighest = Color(0xFF352B4D),
        outline = Color(0xFF5D5478),
        outlineVariant = Color(0xFF372F4D),
        inverseSurface = Color(0xFFE6E1F2),
        inverseOnSurface = Color(0xFF241D33),
        inversePrimary = Color(0xFF6D4FC6),
        scrim = Color(0xFF000000),
        surfaceTint = Color(0xFFA78BFA),
    )
    AppTheme.AMOLED -> darkColorScheme(
        primary = Color(0xFFD8B778),
        onPrimary = Color(0xFF151006),
        primaryContainer = Color(0xFF3A3020),
        onPrimaryContainer = Color(0xFFF0E2C4),
        secondary = Color(0xFFB7BDC7),
        onSecondary = Color(0xFF101216),
        secondaryContainer = Color(0xFF262A31),
        onSecondaryContainer = Color(0xFFD8DDE6),
        tertiary = Color(0xFF9BC6B8),
        onTertiary = Color(0xFF0B1612),
        tertiaryContainer = Color(0xFF20322B),
        onTertiaryContainer = Color(0xFFCFE8E0),
        error = Color(0xFFF2B8B5),
        onError = Color(0xFF601410),
        errorContainer = Color(0xFF8C1D18),
        onErrorContainer = Color(0xFFF9DEDC),
        background = Color(0xFF000000),
        onBackground = Color(0xFFE8E8E8),
        surface = Color(0xFF000000),
        onSurface = Color(0xFFE8E8E8),
        surfaceVariant = Color(0xFF141414),
        onSurfaceVariant = Color(0xFFB4B4B4),
        surfaceContainerLowest = Color(0xFF000000),
        surfaceContainerLow = Color(0xFF0A0A0A),
        surfaceContainer = Color(0xFF121212),
        surfaceContainerHigh = Color(0xFF1A1A1A),
        surfaceContainerHighest = Color(0xFF222222),
        outline = Color(0xFF616161),
        outlineVariant = Color(0xFF2E2E2E),
        inverseSurface = Color(0xFFE8E8E8),
        inverseOnSurface = Color(0xFF1A1A1A),
        inversePrimary = Color(0xFFA9853F),
        scrim = Color(0xFF000000),
        surfaceTint = Color(0xFFD8B778),
    )
}

fun quilloraExtrasFor(theme: AppTheme): QuilloraExtras = when (theme) {
    AppTheme.PAPER -> QuilloraExtras(
        editorBackground = Color(0xFFFDFBF6),
        editorText = Color(0xFF211E18),
        editorHint = Color(0xFF9A8F7A),
        cardBackground = Color(0xFFFFFCF5),
        divider = Color(0xFFE2D8C4),
        success = Color(0xFF4F7942),
        warning = Color(0xFFB8860B),
    )

    AppTheme.SEPIA -> QuilloraExtras(
        editorBackground = Color(0xFFF7EEDC),
        editorText = Color(0xFF2B2115),
        editorHint = Color(0xFF9A8659),
        cardBackground = Color(0xFFFAF1E0),
        divider = Color(0xFFDCC9A4),
        success = Color(0xFF5B7A3F),
        warning = Color(0xFFA97F2B),
    )

    AppTheme.DARK_INK -> QuilloraExtras(
        editorBackground = Color(0xFF161616),
        editorText = Color(0xFFE9E4D9),
        editorHint = Color(0xFF77705F),
        cardBackground = Color(0xFF232120),
        divider = Color(0xFF322E28),
        success = Color(0xFF93C47D),
        warning = Color(0xFFE0B158),
    )

    AppTheme.MIDNIGHT -> QuilloraExtras(
        editorBackground = Color(0xFF0F0B18),
        editorText = Color(0xFFEAE5F7),
        editorHint = Color(0xFF6F6490),
        cardBackground = Color(0xFF1A1526),
        divider = Color(0xFF2B2340),
        success = Color(0xFF8FCFA0),
        warning = Color(0xFFE5BE7A),
    )
    AppTheme.AMOLED -> QuilloraExtras(
        editorBackground = Color(0xFF000000),
        editorText = Color(0xFFE8E8E8),
        editorHint = Color(0xFF737373),
        cardBackground = Color(0xFF0D0D0D),
        divider = Color(0xFF222222),
        success = Color(0xFF8FCFA0),
        warning = Color(0xFFE5BE7A),
    )
}

val LocalQuilloraExtras = staticCompositionLocalOf { quilloraExtrasFor(AppTheme.PAPER) }

data class BookCoverColor(
    @StringRes val nameRes: Int,
    val argb: Int,
)

object BookCoverColors {
    val Amber = 0xFFC19A5B.toInt()
    val All = listOf(
        BookCoverColor(R.string.color_amber, 0xFFC19A5B.toInt()),
        BookCoverColor(R.string.color_ink, 0xFF3A3A3A.toInt()),
        BookCoverColor(R.string.color_sage, 0xFF7A8B6F.toInt()),
        BookCoverColor(R.string.color_rose, 0xFFB3737A.toInt()),
        BookCoverColor(R.string.color_ocean, 0xFF5B7A99.toInt()),
        BookCoverColor(R.string.color_plum, 0xFF7A5B83.toInt()),
        BookCoverColor(R.string.color_sand, 0xFFC9A87C.toInt()),
        BookCoverColor(R.string.color_slate, 0xFF6C7480.toInt()),
    )
}

object WidgetPalette {
    val background = Color(0xFF1A1A1A)
    val title = Color(0xFFF7F3EB)
    val tagline = Color(0xFFC19A5B)
    val buttonBackground = Color(0xFFC19A5B)
    val buttonContent = Color(0xFF1A1A1A)
}
