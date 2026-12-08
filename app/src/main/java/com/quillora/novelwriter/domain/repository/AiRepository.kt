// File: app/src/main/java/com/quillora/novelwriter/domain/repository/AiRepository.kt
// Contract for BYOK key storage and streaming AI completions.

package com.quillora.novelwriter.domain.repository

import com.quillora.novelwriter.domain.model.AiProvider
import kotlinx.coroutines.flow.Flow

interface AiRepository {
    fun saveApiKey(provider: AiProvider, apiKey: String)
    fun getApiKey(provider: AiProvider): String?
    fun clearApiKey(provider: AiProvider)

    /** Streams completion text deltas for a single-turn chat request. */
    fun streamChat(
        provider: AiProvider,
        apiKey: String,
        baseUrl: String,
        model: String,
        systemPrompt: String,
        userPrompt: String,
    ): Flow<String>
}
