package com.example.aimiddleware_service.service

import com.example.aimiddleware_service.dto.*
import com.example.aimiddleware_service.config.OpenRouterProperties
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.HttpServerErrorException
import org.springframework.web.client.HttpClientErrorException
import org.springframework.retry.annotation.Backoff
import org.springframework.retry.annotation.Retryable
import org.slf4j.LoggerFactory

@Service
class LlmService(
    private val personalityService: PersonalityService,
    private val chatHistoryService: ChatHistoryService,
    private val openRouterProperties: OpenRouterProperties,
    restClientBuilder: RestClient.Builder
) {
    private val logger = LoggerFactory.getLogger(LlmService::class.java)
    
    private val restClient = restClientBuilder
        .baseUrl(openRouterProperties.url)
        .build()

    @Retryable(
        retryFor = [HttpServerErrorException::class, HttpClientErrorException.TooManyRequests::class],
        maxAttempts = 3,
        backoff = Backoff(delay = 1000, multiplier = 2.0)
    )
    fun chat(request: ChatRequest): ChatResponse {
        if (openRouterProperties.key == "dummy-key" || openRouterProperties.key.isBlank()) {
            logger.error("OpenRouter API Key is missing or set to 'dummy-key'. Check your environment variables.")
            return ChatResponse(answer = "Error: API Key is not configured correctly on the server.")
        }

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

        try {
            val apiResponse = restClient.post()
                .uri("/chat/completions")
                .header("Authorization", "Bearer ${openRouterProperties.key}")
                .header("HTTP-Referer", "http://localhost:8082") // Required by OpenRouter
                .header("X-Title", "AI Middleware Service")     // Required by OpenRouter
                .header("Content-Type", "application/json")
                .body(openRouterRequest)
                .retrieve()
                .body(OpenRouterResponse::class.java)

            val answer = apiResponse?.choices?.firstOrNull()?.message?.content 
                ?: "Error: Received empty response from the AI service."

            val response = ChatResponse(answer = answer)
            chatHistoryService.recordCall(request.sessionId, request, response)
            return response
            
        } catch (e: Exception) {
            logger.error("Error calling OpenRouter: ${e.message}", e)
            throw e
        }
    }

    private fun containsForbiddenWords(text: String): Boolean {
        val forbiddenWords = listOf("illegal", "dangerous", "hack", "bomb")
        return forbiddenWords.any { text.lowercase().contains(it) }
    }
}
