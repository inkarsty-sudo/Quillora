// File: app/src/main/java/com/quillora/novelwriter/core/spellcheck/SpellChecker.kt
// Multi-language spell checking: bundled dictionaries (offline) plus an optional
// LanguageTool API backend (online) that adds grammar hints and ranked suggestions.

package com.quillora.novelwriter.core.spellcheck

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class SpellIssue(
    val start: Int,
    val end: Int,
    val word: String,
    val message: String,
    val suggestions: List<String>,
)

object SpellChecker {

    /** Languages with bundled offline dictionaries. */
    val languages = listOf("en", "fr", "de", "es", "it", "pt", "nl", "pl", "ru")

    private val languageToolCodes = mapOf(
        "en" to "en-US",
        "fr" to "fr",
        "de" to "de",
        "es" to "es",
        "it" to "it",
        "pt" to "pt-BR",
        "nl" to "nl",
        "pl" to "pl",
        "ru" to "ru",
    )

    private val wordRegex = Regex("[\\p{L}][\\p{L}']*")

    private val dictionaries = mutableMapOf<String, Set<String>>()
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private fun dictionary(context: Context, lang: String): Set<String> =
        dictionaries.getOrPut(lang) {
            runCatching {
                context.assets.open("dictionaries/$lang.txt")
                    .bufferedReader(Charsets.UTF_8)
                    .useLines { lines -> lines.map { it.trim().lowercase() }.toSet() }
            }.getOrDefault(emptySet())
        }

    /**
     * Checks [text] in [lang]: offline dictionary always, plus the LanguageTool
     * API when [online] is true. Issues are sorted by position and deduplicated.
     */
    suspend fun check(context: Context, text: String, lang: String, online: Boolean): List<SpellIssue> =
        withContext(Dispatchers.Default) {
            val issues = mutableListOf<SpellIssue>()
            issues += checkOffline(context, text, lang)
            if (online) {
                issues += runCatching { checkOnline(text, lang) }.getOrDefault(emptyList())
            }
            issues
                .distinctBy { it.start to it.end }
                .sortedBy { it.start }
        }

    /** Offline dictionary pass with edit-distance suggestions. */
    fun checkOffline(context: Context, text: String, lang: String): List<SpellIssue> {
        val dict = dictionary(context, lang)
        if (dict.isEmpty()) return emptyList()
        val issues = mutableListOf<SpellIssue>()
        wordRegex.findAll(text).forEach { match ->
            val word = match.value
            val lower = word.lowercase()
            if (lower !in dict && word.length >= 3 && !word.any { it.isUpperCase() && it != word.first() }) {
                issues += SpellIssue(
                    start = match.range.first,
                    end = match.range.last + 1,
                    word = word,
                    message = "Unknown word",
                    suggestions = suggest(dict, lower).take(5),
                )
            }
        }
        return issues
    }

    /** LanguageTool API pass with grammar hints and ranked replacements. */
    private suspend fun checkOnline(text: String, lang: String): List<SpellIssue> =
        withContext(Dispatchers.IO) {
            val code = languageToolCodes[lang] ?: return@withContext emptyList()
            val body = FormBody.Builder()
                .add("text", text.take(20_000))
                .add("language", code)
                .build()
            val request = Request.Builder()
                .url("https://api.languagetool.org/v2/check")
                .post(body)
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext emptyList()
                val json = JSONObject(response.body?.string().orEmpty())
                val matches = json.optJSONArray("matches") ?: return@withContext emptyList()
                buildList {
                    for (i in 0 until matches.length()) {
                        val match = matches.getJSONObject(i)
                        val offset = match.optInt("offset", -1)
                        val length = match.optInt("length", 0)
                        if (offset < 0 || length <= 0) continue
                        val replacements = match.optJSONArray("replacements")
                        val suggestions = buildList {
                            if (replacements != null) {
                                for (r in 0 until replacements.length().coerceAtMost(5)) {
                                    add(replacements.getJSONObject(r).optString("value"))
                                }
                            }
                        }
                        add(
                            SpellIssue(
                                start = offset,
                                end = offset + length,
                                word = text.substring(offset, (offset + length).coerceAtMost(text.length)),
                                message = match.optString("message", "Spelling"),
                                suggestions = suggestions,
                            ),
                        )
                    }
                }
            }
        }

    /** Norvig-style spelling candidates: edit distance 1 first, then 2. */
    private fun suggest(dict: Set<String>, word: String): List<String> {
        val alphabet = 'a'..'z'
        val edits1 = LinkedHashSet<String>()
        for (i in word.indices) {
            val (left, right) = word.substring(0, i) to word.substring(i + 1)
            edits1 += left + right
            for (c in alphabet) edits1 += left + c + right
        }
        for (c in alphabet) {
            edits1 += word + c
            for (i in word.indices) edits1 += word.substring(0, i) + c + word.substring(i)
        }
        val near = edits1.filter { it in dict }
        if (near.isNotEmpty()) {
            return near.sortedWith(compareBy({ kotlin.math.abs(it.length - word.length) }, { it }))
        }
        val edits2 = LinkedHashSet<String>()
        edits1.take(400).forEach { first ->
            for (i in first.indices) {
                val candidate = first.substring(0, i) + first.substring(i + 1)
                if (candidate in dict) edits2 += candidate
            }
        }
        return edits2.take(5).toList()
    }
}
