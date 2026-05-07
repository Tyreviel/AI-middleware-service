package com.example.aimiddleware_service.controller

import com.example.aimiddleware_service.dto.ChatRequest
import com.example.aimiddleware_service.dto.ChatResponse
import com.example.aimiddleware_service.service.ChatHistoryService
import com.example.aimiddleware_service.service.LlmService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Chat API", description = "Endpoints for interacting with the LLM via middleware")
class ChatController(
    private val llmService: LlmService,
    private val chatHistoryService: ChatHistoryService
) {
    @PostMapping("/chat")
    @Operation(summary = "Send a message to the LLM", description = "Processes user question with a specific personality and stores history")
    fun chat(@RequestBody request: ChatRequest): ChatResponse {
        return llmService.chat(request)
    }

    @GetMapping("/history/{sessionId}")
    @Operation(summary = "Get chat history for a session")
    fun getHistory(@PathVariable sessionId: String) = chatHistoryService.getHistory(sessionId)
}
