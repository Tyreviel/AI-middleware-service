package com.example.aimiddleware_service.controller

import com.example.aimiddleware_service.dto.ChatRequest
import com.example.aimiddleware_service.dto.ChatResponse
import com.example.aimiddleware_service.service.LlmService
import com.example.aimiddleware_service.service.ChatHistoryService
import tools.jackson.databind.ObjectMapper
import org.junit.jupiter.api.Test
import org.mockito.BDDMockito.given
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.hamcrest.Matchers.containsString

@SpringBootTest
@AutoConfigureMockMvc
class ChatControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var objectMapper: ObjectMapper

    @MockitoBean
    lateinit var llmService: LlmService

    @Autowired
    lateinit var chatHistoryService: ChatHistoryService

    @Test
    fun `should return pirate response and store in history`() {
        val sessionId = "test-session-pirate"
        val request = ChatRequest(question = "Where is the treasure?", personality = "pirate", sessionId = sessionId)
        val expectedResponse = ChatResponse(answer = "Arrr, the gold is buried at the X!")

        given(llmService.chat(request)).willAnswer {
            chatHistoryService.recordCall(sessionId, request, expectedResponse)
            expectedResponse
        }

        mockMvc.post("/api/v1/chat") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isOk() }
            jsonPath("$.answer") { value(containsString("Arrr")) }
        }

        mockMvc.get("/api/v1/history/$sessionId")
            .andExpect {
                status { isOk() }
                jsonPath("$[0].request.question") { value("Where is the treasure?") }
                jsonPath("$[0].response.answer") { value(containsString("Arrr")) }
            }
    }
}
