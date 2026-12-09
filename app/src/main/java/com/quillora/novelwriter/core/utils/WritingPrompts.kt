// File: app/src/main/java/com/quillora/novelwriter/core/utils/WritingPrompts.kt
// A writing prompt for each day of the year, drawn from a curated list.

package com.quillora.novelwriter.core.utils

import com.quillora.novelwriter.R
import java.time.LocalDate

object WritingPrompts {

    private val prompts: List<Int> = listOf(
        R.string.prompt_01,
        R.string.prompt_02,
        R.string.prompt_03,
        R.string.prompt_04,
        R.string.prompt_05,
        R.string.prompt_06,
        R.string.prompt_07,
        R.string.prompt_08,
        R.string.prompt_09,
        R.string.prompt_10,
        R.string.prompt_11,
        R.string.prompt_12,
        R.string.prompt_13,
        R.string.prompt_14,
        R.string.prompt_15,
        R.string.prompt_16,
        R.string.prompt_17,
        R.string.prompt_18,
        R.string.prompt_19,
        R.string.prompt_20,
        R.string.prompt_21,
        R.string.prompt_22,
        R.string.prompt_23,
        R.string.prompt_24,
    )

    /** Stable prompt for today's date. */
    fun promptOfTheDay(): Int {
        val day = LocalDate.now().dayOfYear
        return prompts[(day - 1 + prompts.size) % prompts.size]
    }
}
