package com.example.aimiddleware_service.dto

data class ChatRequest(
    val question: String,
    val personality: String,
    val sessionId: String
)

data class ChatResponse(
    val answer: String
)
