package com.example.aimiddleware_service.controller

import com.example.aimiddleware_service.dto.ChatRequest
import tools.jackson.databind.ObjectMapper
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.post
import org.hamcrest.Matchers.containsString

@SpringBootTest
@AutoConfigureMockMvc
class ChatControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var objectMapper: ObjectMapper

    @Test
    fun `should return pirate response when pirate personality is chosen`() {
        val request = ChatRequest(question = "Where is the treasure?", personality = "pirate")

        mockMvc.post("/api/v1/chat") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isOk() }
            jsonPath("$.answer") {
                value(org.hamcrest.Matchers.containsString("pirate"))
                value(org.hamcrest.Matchers.containsString("gold"))
            }
        }
    }

    @Test
    fun `should return coder response when coder personality is chosen`() {
        val request = ChatRequest(question = "How to write a loop?", personality = "coder")

        mockMvc.post("/api/v1/chat") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isOk() }
            jsonPath("$.answer") {
                value(org.hamcrest.Matchers.containsString("expert software engineer"))
            }
        }
    }
}
