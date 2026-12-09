// File: app/src/main/java/com/quillora/novelwriter/data/ai/AiRepositoryImpl.kt
// OkHttp SSE streaming for OpenAI-compatible and Anthropic chat APIs; keys via SecureKeyStore only.

package com.quillora.novelwriter.data.ai

import com.quillora.novelwriter.core.security.SecureKeyStore
import com.quillora.novelwriter.domain.model.AiProvider
import com.quillora.novelwriter.domain.repository.AiRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.contentOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiRepositoryImpl @Inject constructor(
    private val secureKeyStore: SecureKeyStore,
) : AiRepository {

    private val json = Json { ignoreUnknownKeys = true }
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .build()

    override fun saveApiKey(provider: AiProvider, apiKey: String) {
        secureKeyStore.saveKey(provider.name, apiKey)
    }

    override fun getApiKey(provider: AiProvider): String? = secureKeyStore.getKey(provider.name)

    override fun clearApiKey(provider: AiProvider) {
        secureKeyStore.clearKey(provider.name)
    }

    override fun streamChat(
        provider: AiProvider,
        apiKey: String,
        baseUrl: String,
        model: String,
        systemPrompt: String,
        userPrompt: String,
    ): Flow<String> = callbackFlow {
        val request = buildRequest(provider, apiKey, baseUrl, model, systemPrompt, userPrompt)
        val call = client.newCall(request)
        try {
            call.execute().use { response ->
                if (!response.isSuccessful) {
                    close(AiRequestException(response.code))
                    return@use
                }
                val source = response.body?.source()
                if (source == null) {
                    close(AiRequestException(0))
                    return@use
                }
                while (!source.exhausted()) {
                    val line = source.readUtf8Line() ?: break
                    if (!line.startsWith("data:")) {
                        continue
                    }
                    val payload = line.removePrefix("data:").trim()
                    if (payload == "[DONE]") {
                        break
                    }
                    parseDelta(provider, payload)?.let { delta ->
                        if (delta.isNotEmpty()) {
                            trySend(delta)
                        }
                    }
                }
                close()
            }
        } catch (error: Exception) {
            close(error)
        }
        awaitClose { call.cancel() }
    }.flowOn(Dispatchers.IO)

    private fun buildRequest(
        provider: AiProvider,
        apiKey: String,
        baseUrl: String,
        model: String,
        systemPrompt: String,
        userPrompt: String,
    ): Request {
        val trimmedBase = baseUrl.trim().trimEnd('/')
        val bodyJson = when (provider) {
            AiProvider.OPENAI,
            AiProvider.GROQ,
            AiProvider.MISTRAL,
            AiProvider.OPENROUTER,
            AiProvider.OLLAMA,
            AiProvider.CUSTOM,
            -> """
                {
                  "model": ${jsonString(model)},
                  "stream": true,
                  "messages": [
                    {"role": "system", "content": ${jsonString(systemPrompt)}},
                    {"role": "user", "content": ${jsonString(userPrompt)}}
                  ]
                }
            """.trimIndent()
            AiProvider.ANTHROPIC -> """
                {
                  "model": ${jsonString(model)},
                  "stream": true,
                  "max_tokens": 4096,
                  "system": ${jsonString(systemPrompt)},
                  "messages": [
                    {"role": "user", "content": ${jsonString(userPrompt)}}
                  ]
                }
            """.trimIndent()
            AiProvider.GEMINI -> """
                {
                  "systemInstruction": {"parts": [{"text": ${jsonString(systemPrompt)}}]},
                  "contents": [
                    {"role": "user", "parts": [{"text": ${jsonString(userPrompt)}}]}
                  ]
                }
            """.trimIndent()
        }
        val url = when (provider) {
            AiProvider.OPENAI,
            AiProvider.GROQ,
            AiProvider.MISTRAL,
            AiProvider.OPENROUTER,
            AiProvider.OLLAMA,
            AiProvider.CUSTOM,
            -> "$trimmedBase/chat/completions"
            AiProvider.ANTHROPIC -> "$trimmedBase/messages"
            AiProvider.GEMINI ->
                "$trimmedBase/models/${model.trim()}:streamGenerateContent?alt=sse"
        }
        val builder = Request.Builder()
            .url(url)
            .post(bodyJson.toRequestBody("application/json".toMediaType()))
        when (provider) {
            AiProvider.OPENAI,
            AiProvider.GROQ,
            AiProvider.MISTRAL,
            AiProvider.OPENROUTER,
            AiProvider.OLLAMA,
            AiProvider.CUSTOM,
            -> builder.header("Authorization", "Bearer $apiKey")
            AiProvider.ANTHROPIC -> {
                builder.header("x-api-key", apiKey)
                builder.header("anthropic-version", "2023-06-01")
            }
            AiProvider.GEMINI -> builder.header("x-goog-api-key", apiKey)
        }
        return builder.build()
    }

    private fun parseDelta(provider: AiProvider, payload: String): String? {
        return try {
            val root = json.parseToJsonElement(payload).jsonObject
            when (provider) {
                AiProvider.OPENAI,
                AiProvider.GROQ,
                AiProvider.MISTRAL,
                AiProvider.OPENROUTER,
                AiProvider.OLLAMA,
                AiProvider.CUSTOM,
                -> root["choices"]
                    ?.jsonArray
                    ?.firstOrNull()
                    ?.jsonObject
                    ?.get("delta")
                    ?.jsonObject
                    ?.get("content")
                    ?.jsonPrimitive
                    ?.contentOrNull
                AiProvider.ANTHROPIC -> root["delta"]
                    ?.jsonObject
                    ?.get("text")
                    ?.jsonPrimitive
                    ?.contentOrNull
                AiProvider.GEMINI -> root["candidates"]
                    ?.jsonArray
                    ?.firstOrNull()
                    ?.jsonObject
                    ?.get("content")
                    ?.jsonObject
                    ?.get("parts")
                    ?.jsonArray
                    ?.firstOrNull()
                    ?.jsonObject
                    ?.get("text")
                    ?.jsonPrimitive
                    ?.contentOrNull
            }
        } catch (error: Exception) {
            null
        }
    }

    private fun jsonString(value: String): String = buildString {
        append('"')
        value.forEach { ch ->
            when (ch) {
                '"' -> append("\\\"")
                '\\' -> append("\\\\")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> if (ch < ' ') {
                    append("\\u")
                    append(ch.code.toString(16).padStart(4, '0'))
                } else {
                    append(ch)
                }
            }
        }
        append('"')
    }
}

class AiRequestException(val statusCode: Int) : Exception("AI request failed with status $statusCode")
