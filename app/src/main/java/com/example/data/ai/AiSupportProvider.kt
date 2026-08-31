package com.example.data.ai

import com.example.data.model.AiMessageEntity

/**
 * Pluggable abstraction for the AI Support Provider.
 * Allows swapping Gemini with custom backend edge endpoints or other LLM providers without altering UI logic.
 */
interface AiSupportProvider {
    suspend fun generateSupportResponse(
        messages: List<AiMessageEntity>,
        userQuery: String,
        systemInstructionOverride: String? = null,
        userContext: String = ""
    ): Result<String>
}
