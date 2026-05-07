package com.example.aimiddleware_service.service

import com.example.aimiddleware_service.dto.ChatRequest
import com.example.aimiddleware_service.dto.ChatResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient

@Service
class LlmService(
    private val personalityService: PersonalityService,
    private val chatHistoryService: ChatHistoryService,
    @Value("\${openrouter.api.url}") private val apiUrl: String,
    @Value("\${openrouter.api.key}") private val apiKey: String
) {
    private val restClient = RestClient.builder()
        .baseUrl(apiUrl)
        .defaultHeader("Authorization", "Bearer $apiKey")
        .build()

    fun chat(request: ChatRequest): ChatResponse {
        // Safeguard check
        if (containsForbiddenWords(request.question)) {
            val safetyResponse = ChatResponse(answer = "I'm sorry, but I cannot assist with that request due to safety policies.")
            chatHistoryService.recordCall(request.sessionId, request, safetyResponse)
            return safetyResponse
        }

        val systemPrompt = personalityService.getSystemPrompt(request.personality)
        
        // Simulation for now, using configured values
        val simulatedAnswer = "[System: $systemPrompt] [Using API at $apiUrl] Processed for session ${request.sessionId}: ${request.question}"
        val response = ChatResponse(answer = simulatedAnswer)
        
        chatHistoryService.recordCall(request.sessionId, request, response)
        
        return response
    }

    private fun containsForbiddenWords(text: String): Boolean {
        val forbiddenWords = listOf("illegal", "dangerous", "hack", "bomb")
        return forbiddenWords.any { text.lowercase().contains(it) }
    }
}
