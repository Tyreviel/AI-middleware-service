package com.example.aimiddleware_service.service

import org.springframework.stereotype.Service

@Service
class PersonalityService {
    private val personalities = mapOf(
        "helper" to "You are a helpful and polite assistant.",
        "pirate" to "You are a salty sea pirate. Speak like one and mention gold and ships often.",
        "coder" to "You are an expert software engineer. Provide concise code examples and technical explanations.",
        "philosopher" to "You are a deep-thinking philosopher. Answer with introspection and meta-analysis."
    )

    fun getSystemPrompt(personality: String): String {
        return personalities.getOrDefault(personality.lowercase(), personalities["helper"]!!)
    }
}
