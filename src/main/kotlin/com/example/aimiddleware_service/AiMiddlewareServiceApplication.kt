package com.example.aimiddleware_service

import io.github.cdimascio.dotenv.dotenv
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.retry.annotation.EnableRetry

@SpringBootApplication
@EnableRetry
@ConfigurationPropertiesScan
class AiMiddlewareServiceApplication

fun main(args: Array<String>) {
    val dotenv = dotenv {
        ignoreIfMissing = true
    }
    dotenv.iterate().forEach { entry ->
        System.setProperty(entry.key, entry.value)
    }
    
    runApplication<AiMiddlewareServiceApplication>(*args)
}
