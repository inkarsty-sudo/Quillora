// File: app/src/main/java/com/quillora/novelwriter/domain/model/AiModels.kt
// BYOK AI provider definitions for the streaming assistant.

package com.quillora.novelwriter.domain.model

enum class AiProvider(
    val defaultBaseUrl: String,
    val defaultModel: String,
    val label: String,
) {
    OPENAI(
        defaultBaseUrl = "https://api.openai.com/v1",
        defaultModel = "gpt-4o-mini",
        label = "OpenAI",
    ),
    ANTHROPIC(
        defaultBaseUrl = "https://api.anthropic.com/v1",
        defaultModel = "claude-sonnet-4-5",
        label = "Anthropic",
    ),
    GEMINI(
        defaultBaseUrl = "https://generativelanguage.googleapis.com/v1beta",
        defaultModel = "gemini-2.0-flash",
        label = "Gemini",
    ),
    GROQ(
        defaultBaseUrl = "https://api.groq.com/openai/v1",
        defaultModel = "llama-3.3-70b-versatile",
        label = "Groq",
    ),
    MISTRAL(
        defaultBaseUrl = "https://api.mistral.ai/v1",
        defaultModel = "mistral-large-latest",
        label = "Mistral",
    ),
    OPENROUTER(
        defaultBaseUrl = "https://openrouter.ai/api/v1",
        defaultModel = "meta-llama/llama-3.3-70b-instruct",
        label = "OpenRouter",
    ),
    OLLAMA(
        defaultBaseUrl = "http://10.0.2.2:11434/v1",
        defaultModel = "llama3.2",
        label = "Ollama",
    ),
    CUSTOM(
        defaultBaseUrl = "",
        defaultModel = "",
        label = "Custom",
    );
}
