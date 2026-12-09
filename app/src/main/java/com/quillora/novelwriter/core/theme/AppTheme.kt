// File: app/src/main/java/com/quillora/novelwriter/core/theme/AppTheme.kt
// The four locked app themes with their DataStore storage keys and display labels.

package com.quillora.novelwriter.core.theme

import androidx.annotation.StringRes
import com.quillora.novelwriter.R

enum class AppTheme(
    val storageKey: String,
    @StringRes val labelRes: Int,
    val isDark: Boolean,
) {
    PAPER("paper", R.string.theme_paper, isDark = false),
    DARK_INK("dark_ink", R.string.theme_dark_ink, isDark = true),
    SEPIA("sepia", R.string.theme_sepia, isDark = false),
    MIDNIGHT("midnight", R.string.theme_midnight, isDark = true),
    AMOLED("amoled", R.string.theme_amoled, isDark = true);

    companion object {
        fun fromKey(key: String?): AppTheme =
            entries.firstOrNull { it.storageKey == key } ?: MIDNIGHT
    }
}
