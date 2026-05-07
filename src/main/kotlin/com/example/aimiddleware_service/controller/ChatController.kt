package com.example.aimiddleware_service.controller

import com.example.aimiddleware_service.dto.ChatRequest
import com.example.aimiddleware_service.dto.ChatResponse
import com.example.aimiddleware_service.service.LlmService
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1")
class ChatController(
    private val llmService: LlmService
) {
    @PostMapping("/chat")
    fun chat(@RequestBody request: ChatRequest): ChatResponse {
        return llmService.chat(request)
    }
}
