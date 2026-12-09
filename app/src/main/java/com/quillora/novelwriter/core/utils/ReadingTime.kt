// File: app/src/main/java/com/quillora/novelwriter/core/utils/ReadingTime.kt
// Reading-time estimate helpers (average adult prose pace).

package com.quillora.novelwriter.core.utils

object ReadingTime {

    private const val WORDS_PER_MINUTE = 225

    /** Estimated minutes to read [words] of prose; 0 when there is nothing to read. */
    fun minutesFor(words: Int): Int {
        if (words <= 0) return 0
        return maxOf(1, (words + WORDS_PER_MINUTE - 1) / WORDS_PER_MINUTE)
    }
}
