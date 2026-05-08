package com.example.aimiddleware_service.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "openrouter.api")
data class OpenRouterProperties(
    var url: String = "https://openrouter.ai/api/v1",
    var key: String = "dummy-key"
)
