// File: app/src/main/java/com/quillora/novelwriter/core/utils/ProseAnalyzer.kt
// Manuscript style analysis: dialogue ratio, filler words, repeated phrases, sentence shape.

package com.quillora.novelwriter.core.utils

object ProseAnalyzer {

    data class Report(
        val wordCount: Int,
        val dialogueRatioPercent: Int,
        val avgSentenceWords: Double,
        val longSentencePercent: Int,
        val fillerHits: List<Pair<String, Int>>,
        val repeatedPhrases: List<Pair<String, Int>>,
    )

    private val fillers = listOf(
        "very", "really", "just", "quite", "rather", "somewhat", "suddenly",
        "a little", "a bit", "almost", "actually", "basically", "literally",
        "simply", "merely", "of course", "in order to", "there was", "there were",
        "began to", "started to", "seemed to", "felt like", "couldn't help",
    )

    private val sentenceEnd = setOf('.', '!', '?')

    fun analyze(text: String): Report {
        val words = tokenize(text)
        val sentences = splitSentences(text)
        val sentenceLengths = sentences.map { tokenize(it).size }.filter { it > 0 }
        val avgSentence = if (sentenceLengths.isEmpty()) {
            0.0
        } else {
            sentenceLengths.average()
        }
        val longPercent = if (sentenceLengths.isEmpty()) {
            0
        } else {
            (sentenceLengths.count { it > 30 } * 100) / sentenceLengths.size
        }
        val lower = " ${text.lowercase()} "
        val fillerHits = fillers
            .map { phrase -> phrase to countOccurrences(lower, phrase) }
            .filter { (_, count) -> count > 0 }
            .sortedByDescending { it.second }
        return Report(
            wordCount = words.size,
            dialogueRatioPercent = dialogueRatio(text),
            avgSentenceWords = avgSentence,
            longSentencePercent = longPercent,
            fillerHits = fillerHits,
            repeatedPhrases = repeatedPhrases(words),
        )
    }

    private fun tokenize(text: String): List<String> =
        text.split(Regex("\\s+")).map { it.trim(' ', '\n', '\t', '"', '(', ')', '[', ']') }
            .filter { it.any { ch -> ch.isLetter() } }

    private fun splitSentences(text: String): List<String> {
        val sentences = mutableListOf<String>()
        val current = StringBuilder()
        for (ch in text) {
            current.append(ch)
            if (ch in sentenceEnd) {
                sentences.add(current.toString())
                current.clear()
            }
        }
        if (current.isNotBlank()) {
            sentences.add(current.toString())
        }
        return sentences
    }

    private fun dialogueRatio(text: String): Int {
        val total = text.count { !it.isWhitespace() }
        if (total == 0) return 0
        val quoted = Regex("[\"“]([^\"”]*?)[\"”]").findAll(text)
            .sumOf { it.value.count { ch -> !ch.isWhitespace() } }
        return ((quoted * 100) / total).coerceIn(0, 100)
    }

    private fun countOccurrences(haystackLower: String, phrase: String): Int {
        var count = 0
        var index = haystackLower.indexOf(phrase)
        while (index >= 0) {
            count += 1
            index = haystackLower.indexOf(phrase, index + phrase.length)
        }
        return count
    }

    private fun repeatedPhrases(words: List<String>, size: Int = 4): List<Pair<String, Int>> {
        if (words.size < size) return emptyList()
        val counts = HashMap<String, Int>()
        val lower = words.map { it.lowercase().trim('.', ',', ';', ':', '!', '?', '"', '\'') }
        for (start in 0..lower.size - size) {
            val gram = lower.subList(start, start + size)
            if (gram.any { it.isBlank() }) continue
            val phrase = gram.joinToString(" ")
            counts[phrase] = (counts[phrase] ?: 0) + 1
        }
        return counts.entries
            .filter { it.value >= 3 }
            .sortedByDescending { it.value }
            .take(8)
            .map { it.key to it.value }
    }
}
