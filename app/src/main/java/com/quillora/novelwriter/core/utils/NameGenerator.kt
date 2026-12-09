// File: app/src/main/java/com/quillora/novelwriter/core/utils/NameGenerator.kt
// Procedural name generator built from syllable pools per style.

package com.quillora.novelwriter.core.utils

import kotlin.random.Random

object NameGenerator {

    enum class Style(val label: String) {
        FANTASY("Fantasy"),
        MODERN("Modern"),
        ANCIENT("Ancient"),
        NOIR("Noir"),
    }

    enum class Gender { ANY, FEMININE, MASCULINE }

    private val pools = mapOf(
        Style.FANTASY to listOf(
            listOf("ae", "el", "or", "an", "ir", "il", "ar", "en", "ath", "ael"),
            listOf("rin", "dor", "wen", "las", "mir", "thas", "nor", "vel", "gan", "driel"),
            listOf("a", "e", "i", "o", "ia", "iel", "or", "eth", "ara", "wyn"),
        ),
        Style.MODERN to listOf(
            listOf("ca", "li", "sa", "ma", "jo", "ar", "el", "mi", "no", "ju"),
            listOf("den", "son", "las", "lie", "ton", "ther", "na", "cas", "vin", "ley"),
            listOf("a", "e", "i", "o", "y", "ia", "ie", "an", "elle", ""),
        ),
        Style.ANCIENT to listOf(
            listOf("ka", "ta", "ne", "se", "am", "ha", "me", "zu", "ir", "at"),
            listOf("mes", "kar", "tia", "nep", "rus", "mon", "des", "xes", "rus", "pher"),
            listOf("a", "es", "is", "os", "us", "es", "a", "e", "i", "o"),
        ),
        Style.NOIR to listOf(
            listOf("vi", "jo", "ed", "sam", "mar", "al", "fran", "lou", "nat", "jack"),
            listOf("cento", "e", "die", "son", "co", "kow", "etti", "ford", "man", "lin"),
            listOf("a", "y", "ie", "o", "e", "a", "y", "", "o", "a"),
        ),
    )

    private val feminineEndings = setOf("a", "ia", "iel", "wyn", "elle", "lie", "na", "y", "ara", "eth")

    fun generate(
        style: Style,
        gender: Gender,
        count: Int = 10,
        random: Random = Random.Default,
    ): List<String> {
        val pool = pools.getValue(style)
        val names = LinkedHashSet<String>()
        var guard = 0
        while (names.size < count && guard < count * 20) {
            guard++
            val name = buildString {
                pool.forEach { syllables ->
                    append(syllables.random(random))
                }
            }.replaceFirstChar { it.uppercaseChar() }
            val isFeminine = feminineEndings.any { name.endsWith(it, ignoreCase = true) }
            when (gender) {
                Gender.ANY -> Unit
                Gender.FEMININE -> if (!isFeminine) continue
                Gender.MASCULINE -> if (isFeminine) continue
            }
            if (name.length in 3..14) names.add(name)
        }
        return names.toList()
    }
}
