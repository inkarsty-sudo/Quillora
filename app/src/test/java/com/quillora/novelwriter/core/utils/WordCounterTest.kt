// File: app/src/test/java/com/quillora/novelwriter/core/utils/WordCounterTest.kt
// Verifies the word-count contract used by scenes, statistics and the editor.

package com.quillora.novelwriter.core.utils

import kotlin.test.Test
import kotlin.test.assertEquals

class WordCounterTest {

    @Test
    fun `blank content counts zero words`() {
        assertEquals(0, WordCounter.countWords(""))
        assertEquals(0, WordCounter.countWords("   "))
        assertEquals(0, WordCounter.countWords("\n\t  \n"))
    }

    @Test
    fun `single word is counted once`() {
        assertEquals(1, WordCounter.countWords("Quillora"))
    }

    @Test
    fun `words are split on any whitespace run`() {
        assertEquals(4, WordCounter.countWords("Write Your Novel. Distraction-Free."))
        assertEquals(4, WordCounter.countWords("one  two\nthree\tfour"))
    }

    @Test
    fun `surrounding whitespace is ignored`() {
        assertEquals(2, WordCounter.countWords("  hello world  "))
    }
}
