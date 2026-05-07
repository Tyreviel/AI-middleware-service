package com.example.aimiddleware_service.dto

data class OpenRouterRequest(
    val model: String = "google/gemini-2.0-flash-001",
    val messages: List<Message>
)

data class Message(
    val role: String,
    val content: String
)

data class OpenRouterResponse(
    val choices: List<Choice>
)

data class Choice(
    val message: Message
)
