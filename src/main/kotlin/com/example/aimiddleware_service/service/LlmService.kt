package com.example.aimiddleware_service.service

import com.example.aimiddleware_service.dto.ChatRequest
import com.example.aimiddleware_service.dto.ChatResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.HttpServerErrorException
import org.springframework.web.client.HttpClientErrorException
import org.springframework.retry.annotation.Backoff
import org.springframework.retry.annotation.Retryable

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
        .defaultHeader("Content-Type", "application/json")
        .build()

    @Retryable(
        retryFor = [HttpServerErrorException::class, HttpClientErrorException.TooManyRequests::class],
        maxAttempts = 3,
        backoff = Backoff(delay = 1000, multiplier = 2.0)
    )
    fun chat(request: ChatRequest): ChatResponse {
        // Safeguard check
        if (containsForbiddenWords(request.question)) {
            val safetyResponse = ChatResponse(answer = "I'm sorry, but I cannot assist with that request due to safety policies.")
            chatHistoryService.recordCall(request.sessionId, request, safetyResponse)
            return safetyResponse
        }

        val systemPrompt = personalityService.getSystemPrompt(request.personality)
        
        // This is where we will eventually call OpenRouter
        // For now, I'll keep the simulation but wrap it in logic that could throw exceptions 
        // to demonstrate the retry/advice mechanism if needed.
        
        // Example of how the real call would look:
        /*
        val responseBody = restClient.post()
            .uri("/chat/completions")
            .body(mapOf(
                "model" to "openai/gpt-3.5-turbo",
                "messages" to listOf(
                    mapOf("role" to "system", "content" to systemPrompt),
                    mapOf("role" to "user", "content" to request.question)
                )
            ))
            .retrieve()
            .body(ChatResponse::class.java) ?: throw RuntimeException("Empty response from AI")
        */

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
