// File: app/src/main/java/com/quillora/novelwriter/core/theme/Type.kt
// Material You type: bundled Roboto variable carries the machinery,
// Lora serif carries the editorial voice.

package com.quillora.novelwriter.core.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.quillora.novelwriter.R

val InterFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.inter_medium, FontWeight.Medium, FontStyle.Normal),
    Font(R.font.inter_semibold, FontWeight.SemiBold, FontStyle.Normal),
    Font(R.font.inter_bold, FontWeight.Bold, FontStyle.Normal),
)

/** Bundled Roboto variable — the true Material voice, on every device. */
@OptIn(ExperimentalTextApi::class)
val RobotoFamily = FontFamily(
    Font(
        resId = R.font.roboto_var,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.Setting("wght", 400f)),
    ),
    Font(
        resId = R.font.roboto_var,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.Setting("wght", 500f)),
    ),
    Font(
        resId = R.font.roboto_var,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.Setting("wght", 600f)),
    ),
    Font(
        resId = R.font.roboto_var,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.Setting("wght", 700f)),
    ),
)

/** Baloo 2 variable — the app's rounded, friendly voice (welcome design). */
@OptIn(ExperimentalTextApi::class)
val BalooFamily = FontFamily(
    Font(
        resId = R.font.baloo2_var,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.Setting("wght", 400f)),
    ),
    Font(
        resId = R.font.baloo2_var,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.Setting("wght", 500f)),
    ),
    Font(
        resId = R.font.baloo2_var,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.Setting("wght", 600f)),
    ),
    Font(
        resId = R.font.baloo2_var,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.Setting("wght", 700f)),
    ),
    Font(
        resId = R.font.baloo2_var,
        weight = FontWeight.ExtraBold,
        variationSettings = FontVariation.Settings(FontVariation.Setting("wght", 800f)),
    ),
)

val LoraFamily = FontFamily(
    Font(R.font.lora_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.lora_medium, FontWeight.Medium, FontStyle.Normal),
    Font(R.font.lora_semibold, FontWeight.SemiBold, FontStyle.Normal),
    Font(R.font.lora_bold, FontWeight.Bold, FontStyle.Normal),
    Font(R.font.lora_italic, FontWeight.Normal, FontStyle.Italic),
    Font(R.font.lora_semibold_italic, FontWeight.SemiBold, FontStyle.Italic),
)

/** Big bold display style used for hero numbers. */
val EditorialDisplay = TextStyle(
    fontFamily = LoraFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 40.sp,
    lineHeight = 44.sp,
    letterSpacing = (-0.02).em,
)

/**
 * Material 3 Expressive type scale — bold display voice, crisp machinery.
 */
val QuilloraTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = BalooFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 57.sp,
        lineHeight = 64.sp,
        letterSpacing = (-0.25).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = BalooFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 45.sp,
        lineHeight = 52.sp,
    ),
    displaySmall = TextStyle(
        fontFamily = BalooFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 44.sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = BalooFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = BalooFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = BalooFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = BalooFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = BalooFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = BalooFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = BalooFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = BalooFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = BalooFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = BalooFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = BalooFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = BalooFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp,
    ),
)
