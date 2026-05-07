package com.example.aimiddleware_service.service

import com.example.aimiddleware_service.dto.*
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
    @Value("\${openrouter.api.key}") private val apiKey: String,
    restClientBuilder: RestClient.Builder
) {
    private val restClient = restClientBuilder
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
        
        val openRouterRequest = OpenRouterRequest(
            messages = listOf(
                Message(role = "system", content = systemPrompt),
                Message(role = "user", content = request.question)
            )
        )

        val apiResponse = restClient.post()
            .uri("/chat/completions")
            .body(openRouterRequest)
            .retrieve()
            .body(OpenRouterResponse::class.java)

        val answer = apiResponse?.choices?.firstOrNull()?.message?.content 
            ?: "Error: Received empty response from the AI service."

        val response = ChatResponse(answer = answer)
        chatHistoryService.recordCall(request.sessionId, request, response)
        
        return response
    }

    private fun containsForbiddenWords(text: String): Boolean {
        val forbiddenWords = listOf("illegal", "dangerous", "hack", "bomb")
        return forbiddenWords.any { text.lowercase().contains(it) }
    }
}
