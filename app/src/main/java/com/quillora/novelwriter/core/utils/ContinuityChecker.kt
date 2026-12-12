// File: app/src/main/java/com/quillora/novelwriter/core/utils/ContinuityChecker.kt
// Consistency engine: extracts story names and flags likely contradictions before they ship.

package com.quillora.novelwriter.core.utils

object ContinuityChecker {

    data class Report(
        val names: List<Pair<String, Int>>,
        val nearDuplicates: List<Pair<String, String>>,
        val singleUse: List<String>,
    )

    private val commonWords = setOf(
        "The", "A", "An", "And", "But", "Or", "Nor", "So", "Yet", "He", "She", "It",
        "They", "We", "You", "I", "His", "Her", "Their", "Its", "This", "That",
        "These", "Those", "When", "Then", "Now", "Here", "There", "Yes", "No", "Not",
        "If", "As", "In", "On", "At", "By", "For", "With", "From", "Into", "After",
        "Before", "While", "Though", "Although", "Because", "Since", "Until", "Both",
        "Each", "Every", "All", "Any", "Some", "What", "Where", "Why", "How", "Who",
        "Whom", "Once", "Only", "Even", "Still", "Again", "Soon", "Then", "Maybe",
        "Perhaps", "First", "Finally", "Instead", "Besides", "However", "Therefore",
        "Mr", "Mrs", "Ms", "Dr", "Lady", "Lord", "Sir", "Chapter", "One", "Two",
        "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten", "New", "Old",
    )

    /**
     * Names from [candidates] that sit suspiciously close to [name] —
     * the early-warning system for canon drift ("Kael" vs "Kaela").
     * Each hit carries the label of its canon kind.
     */
    fun closeMatches(name: String, candidates: List<Pair<String, String>>): List<Pair<String, String>> {
        if (name.length < 4) return emptyList()
        return candidates
            .filter { (other, _) ->
                other != name && other.length >= 4 && levenshtein(name.lowercase(), other.lowercase()) <= 2
            }
            .map { (other, label) -> other to label }
    }

    private fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        val prev = IntArray(b.length + 1) { it }
        val curr = IntArray(b.length + 1)
        for (i in 1..a.length) {
            curr[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                curr[j] = minOf(curr[j - 1] + 1, prev[j] + 1, prev[j - 1] + cost)
            }
            for (j in 0..b.length) prev[j] = curr[j]
        }
        return prev[b.length]
    }

    fun analyze(text: String): Report {
        val sentences = text.split(Regex("(?<=[.!?])\\s+"))
        val counts = HashMap<String, Int>()
        val midSentence = HashMap<String, Int>()
        for (sentence in sentences) {
            val tokens = sentence.split(Regex("\\s+"))
                .map { it.trim('"', '(', ')', '[', ']', ',', ';', ':', '—', '-', '\'', '’') }
            tokens.forEachIndexed { index, token ->
                if (isNameCandidate(token)) {
                    counts[token] = (counts[token] ?: 0) + 1
                    if (index > 0) {
                        midSentence[token] = (midSentence[token] ?: 0) + 1
                    }
                }
            }
        }
        val names = counts.entries
            .filter { it.value >= 2 }
            .sortedByDescending { it.value }
            .map { it.key to it.value }
        val nameKeys = names.map { it.first }
        val nearDuplicates = mutableListOf<Pair<String, String>>()
        for (i in nameKeys.indices) {
            for (j in i + 1 until nameKeys.size) {
                val a = nameKeys[i]
                val b = nameKeys[j]
                val allowed = if (minOf(a.length, b.length) >= 6) 2 else 1
                if (editDistance(a, b) in 1..allowed) {
                    nearDuplicates.add(a to b)
                }
            }
        }
        val singleUse = counts.entries
            .filter { it.value == 1 && (midSentence[it.key] ?: 0) > 0 }
            .map { it.key }
            .sorted()
        return Report(
            names = names,
            nearDuplicates = nearDuplicates,
            singleUse = singleUse,
        )
    }

    private fun isNameCandidate(token: String): Boolean {
        if (token.length < 2) return false
        if (!token.first().isUpperCase()) return false
        if (!token.drop(1).all { it.isLetter() }) return false
        return token !in commonWords
    }

    private fun editDistance(a: String, b: String): Int {
        val prev = IntArray(b.length + 1) { it }
        val current = IntArray(b.length + 1)
        for (i in 1..a.length) {
            current[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                current[j] = minOf(current[j - 1] + 1, prev[j] + 1, prev[j - 1] + cost)
            }
            System.arraycopy(current, 0, prev, 0, prev.size)
        }
        return prev[b.length]
    }
}
