package com.example.aimiddleware_service.service

import com.example.aimiddleware_service.dto.ChatRequest
import com.example.aimiddleware_service.dto.Message
import com.example.aimiddleware_service.dto.OpenRouterResponse
import com.example.aimiddleware_service.dto.Choice
import tools.jackson.databind.ObjectMapper
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.test.web.client.MockRestServiceServer
import org.springframework.test.web.client.match.MockRestRequestMatchers.*
import org.springframework.test.web.client.response.MockRestResponseCreators.*
import org.springframework.web.client.HttpServerErrorException
import org.springframework.boot.restclient.test.autoconfigure.AutoConfigureMockRestServiceServer
import org.springframework.test.context.TestPropertySource
import org.hamcrest.Matchers.containsString
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull

@SpringBootTest
@AutoConfigureMockRestServiceServer
@TestPropertySource(properties = ["openrouter.api.key=test-key"])
class LlmServiceRetryTest {

    @Autowired
    lateinit var llmService: LlmService

    @Autowired
    lateinit var server: MockRestServiceServer

    @Autowired
    lateinit var objectMapper: ObjectMapper

    @Test
    fun `should retry 3 times and then fail on persistent 500 error`() {
        val request = ChatRequest(question = "Hello", personality = "helper", sessionId = "retry-test-1")

        // Expect 3 calls, all returning 500
        repeat(3) {
            server.expect(requestTo("https://openrouter.ai/api/v1/chat/completions"))
                .andExpect(header("Authorization", containsString("Bearer")))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR))
        }

        assertFailsWith<HttpServerErrorException> {
            llmService.chat(request)
        }

        server.verify()
    }

    @Test
    fun `should succeed if second attempt is successful`() {
        val request = ChatRequest(question = "Hello", personality = "helper", sessionId = "retry-test-2")

        val mockApiResponse = OpenRouterResponse(
            choices = listOf(
                Choice(message = Message(role = "assistant", content = "Success after retry!"))
            )
        )

        // First call fails
        server.expect(requestTo("https://openrouter.ai/api/v1/chat/completions"))
            .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR))

        // Second call succeeds
        server.expect(requestTo("https://openrouter.ai/api/v1/chat/completions"))
            .andRespond(withSuccess(objectMapper.writeValueAsString(mockApiResponse), MediaType.APPLICATION_JSON))

        val response = llmService.chat(request)

        assertNotNull(response)
        assert(response.answer.contains("Success after retry!"))
        
        server.verify()
    }
}
