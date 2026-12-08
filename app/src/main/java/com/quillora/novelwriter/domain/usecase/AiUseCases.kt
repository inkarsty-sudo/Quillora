// File: app/src/main/java/com/quillora/novelwriter/domain/usecase/AiUseCases.kt
// AI use cases: BYOK key management and streaming completions.

package com.quillora.novelwriter.domain.usecase

import com.quillora.novelwriter.domain.model.AiProvider
import com.quillora.novelwriter.domain.repository.AiRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SaveAiKeyUseCase @Inject constructor(
    private val aiRepository: AiRepository,
) {
    suspend operator fun invoke(provider: AiProvider, apiKey: String) =
        aiRepository.saveApiKey(provider, apiKey.trim())
}

class GetAiKeyUseCase @Inject constructor(
    private val aiRepository: AiRepository,
) {
    suspend operator fun invoke(provider: AiProvider): String? = aiRepository.getApiKey(provider)
}

class ClearAiKeyUseCase @Inject constructor(
    private val aiRepository: AiRepository,
) {
    suspend operator fun invoke(provider: AiProvider) = aiRepository.clearApiKey(provider)
}

class StreamAiCompletionUseCase @Inject constructor(
    private val aiRepository: AiRepository,
) {
    operator fun invoke(
        provider: AiProvider,
        apiKey: String,
        baseUrl: String,
        model: String,
        systemPrompt: String,
        userPrompt: String,
    ): Flow<String> = aiRepository.streamChat(
        provider = provider,
        apiKey = apiKey,
        baseUrl = baseUrl,
        model = model,
        systemPrompt = systemPrompt,
        userPrompt = userPrompt,
    )
}
