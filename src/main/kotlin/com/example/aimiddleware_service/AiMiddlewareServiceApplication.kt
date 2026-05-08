package com.example.aimiddleware_service

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.retry.annotation.EnableRetry

@SpringBootApplication
@EnableRetry
@ConfigurationPropertiesScan
class AiMiddlewareServiceApplication

fun main(args: Array<String>) {
    runApplication<AiMiddlewareServiceApplication>(*args)
}
