package com.griddynamics.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.griddynamics.dto.MessageRequest;
import com.griddynamics.dto.MessageResponse;
import com.griddynamics.service.GeminiService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for GeminiController.
 */
@SpringBootTest
@AutoConfigureWebMvc
class GeminiControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockBean
    private GeminiService geminiService;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private void setupMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void testSendMessage_Success() throws Exception {
        setupMockMvc();
        
        // Given
        MessageRequest request = new MessageRequest("What is the capital of France?", "Geography context");
        MessageResponse mockResponse = new MessageResponse("The capital of France is Paris.", "gemini-2.5-flash", true);
        
        when(geminiService.generateContent(any(MessageRequest.class))).thenReturn(mockResponse);

        // When & Then
        mockMvc.perform(post("/api/v1/message")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.response").value("The capital of France is Paris."))
                .andExpect(jsonPath("$.model").value("gemini-2.5-flash"));
    }

    @Test
    void testSendMessage_ValidationError() throws Exception {
        setupMockMvc();
        
        // Given - empty prompt should fail validation
        MessageRequest request = new MessageRequest("", "Context");

        // When & Then
        mockMvc.perform(post("/api/v1/message")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testSendMessage_ServiceError() throws Exception {
        setupMockMvc();
        
        // Given
        MessageRequest request = new MessageRequest("Test prompt", "Context");
        MessageResponse mockResponse = new MessageResponse("Service error occurred", false);
        
        when(geminiService.generateContent(any(MessageRequest.class))).thenReturn(mockResponse);

        // When & Then
        mockMvc.perform(post("/api/v1/message")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error").value("Service error occurred"));
    }

    @Test
    void testSendMessage_WithoutContext() throws Exception {
        setupMockMvc();
        
        // Given
        MessageRequest request = new MessageRequest("What is 2+2?", null);
        MessageResponse mockResponse = new MessageResponse("2+2 equals 4.", "gemini-2.5-flash", true);
        
        when(geminiService.generateContent(any(MessageRequest.class))).thenReturn(mockResponse);

        // When & Then
        mockMvc.perform(post("/api/v1/message")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.response").value("2+2 equals 4."));
    }
}
