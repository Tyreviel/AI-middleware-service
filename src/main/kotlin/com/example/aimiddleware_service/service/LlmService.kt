package com.example.aimiddleware_service.service

import com.example.aimiddleware_service.dto.ChatRequest
import com.example.aimiddleware_service.dto.ChatResponse
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient

@Service
class LlmService(
    private val personalityService: PersonalityService
) {
    private val restClient = RestClient.builder()
        .baseUrl("https://api.openai.com/v1") // Example URL, can be configured
        .build()

    fun chat(request: ChatRequest): ChatResponse {
        val systemPrompt = personalityService.getSystemPrompt(request.personality)
        
        // This is a placeholder for the actual LLM call.
        // In a real scenario, you would use the restClient to call OpenAI, Anthropic, etc.
        // For now, we'll simulate a response to verify the bridge works.
        
        val simulatedAnswer = "[System: $systemPrompt] Processed your question: ${request.question}"
        
        return ChatResponse(answer = simulatedAnswer)
    }
}
