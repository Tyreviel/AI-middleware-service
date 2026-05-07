package com.example.aimiddleware_service.exception

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.client.HttpServerErrorException
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.ResourceAccessException
import java.time.LocalDateTime

data class ErrorResponse(
    val message: String,
    val status: Int,
    val timestamp: LocalDateTime = LocalDateTime.now()
)

@ControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(ResourceAccessException::class)
    fun handleNetworkError(ex: ResourceAccessException): ResponseEntity<ErrorResponse> {
        val error = ErrorResponse(
            message = "The AI service is currently unreachable. Please try again later.",
            status = HttpStatus.SERVICE_UNAVAILABLE.value()
        )
        return ResponseEntity(error, HttpStatus.SERVICE_UNAVAILABLE)
    }

    @ExceptionHandler(HttpServerErrorException::class)
    fun handleServerError(ex: HttpServerErrorException): ResponseEntity<ErrorResponse> {
        val error = ErrorResponse(
            message = "The AI service encountered an error. We are retrying, but it seems to be down at the moment.",
            status = ex.statusCode.value()
        )
        return ResponseEntity(error, ex.statusCode)
    }

    @ExceptionHandler(HttpClientErrorException.TooManyRequests::class)
    fun handleRateLimit(ex: HttpClientErrorException.TooManyRequests): ResponseEntity<ErrorResponse> {
        val error = ErrorResponse(
            message = "Too many requests. Please slow down and try again in a moment.",
            status = HttpStatus.TOO_MANY_REQUESTS.value()
        )
        return ResponseEntity(error, HttpStatus.TOO_MANY_REQUESTS)
    }

    @ExceptionHandler(Exception::class)
    fun handleGeneralError(ex: Exception): ResponseEntity<ErrorResponse> {
        val error = ErrorResponse(
            message = "An unexpected error occurred: ${ex.message}",
            status = HttpStatus.INTERNAL_SERVER_ERROR.value()
        )
        return ResponseEntity(error, HttpStatus.INTERNAL_SERVER_ERROR)
    }
}
