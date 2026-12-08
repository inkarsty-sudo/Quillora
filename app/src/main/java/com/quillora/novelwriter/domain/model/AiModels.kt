// File: app/src/main/java/com/quillora/novelwriter/domain/model/AiModels.kt
// BYOK AI provider definitions for the streaming assistant.

package com.quillora.novelwriter.domain.model

enum class AiProvider(
    val defaultBaseUrl: String,
    val defaultModel: String,
) {
    OPENAI(
        defaultBaseUrl = "https://api.openai.com/v1",
        defaultModel = "gpt-4o-mini",
    ),
    ANTHROPIC(
        defaultBaseUrl = "https://api.anthropic.com/v1",
        defaultModel = "claude-sonnet-4-5",
    ),
}
