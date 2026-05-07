package com.example.aimiddleware_service.service

import com.example.aimiddleware_service.dto.ChatRequest
import com.example.aimiddleware_service.dto.ChatResponse
import org.springframework.stereotype.Service
import java.util.concurrent.ConcurrentHashMap

data class ChatEntry(
    val request: ChatRequest,
    val response: ChatResponse,
    val timestamp: Long = System.currentTimeMillis()
)

@Service
class ChatHistoryService {
    private val history = ConcurrentHashMap<String, MutableList<ChatEntry>>()

    fun recordCall(sessionId: String, request: ChatRequest, response: ChatResponse) {
        val sessionHistory = history.computeIfAbsent(sessionId) { mutableListOf() }
        sessionHistory.add(ChatEntry(request, response))
        
        // Optional: Limit history size per session
        if (sessionHistory.size > 10) {
            sessionHistory.removeAt(0)
        }
    }

    fun getHistory(sessionId: String): List<ChatEntry> {
        return history[sessionId] ?: emptyList()
    }
}
