package com.griddynamics.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.griddynamics.dto.FileUploadResponse;
import com.griddynamics.dto.MessageRequest;
import com.griddynamics.dto.MessageResponse;
import com.griddynamics.service.GeminiService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Full flow integration tests that test the complete workflow of file upload and LLM communication.
 */
@SpringBootTest
@AutoConfigureWebMvc
class FullFlowIntegrationTest {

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
    void testFullWorkflow_UploadFileAndUseAsContext() throws Exception {
        setupMockMvc();
        
        // Step 1: Upload a file
        String fileContent = "This document contains information about artificial intelligence and machine learning. " +
                           "AI is a broad field that encompasses various techniques and approaches.";
        MockMultipartFile file = new MockMultipartFile(
                "file", 
                "ai-document.txt", 
                "text/plain", 
                fileContent.getBytes()
        );
        
        FileUploadResponse uploadResponse = new FileUploadResponse(
                "ai-document.txt", 
                fileContent.length(), 
                "text/plain", 
                "ai-doc-123", 
                true
        );
        
        when(geminiService.storeFile(anyString(), anyString(), anyString())).thenReturn(uploadResponse);

        // Upload the file
        mockMvc.perform(multipart("/api/v1/upload")
                .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.fileId").value("ai-doc-123"));

        // Step 2: Use the uploaded file content as context for LLM request
        when(geminiService.getFileContent("ai-doc-123")).thenReturn(fileContent);
        
        MessageRequest messageRequest = new MessageRequest(
                "What are the main topics covered in the document?", 
                fileContent
        );
        
        MessageResponse messageResponse = new MessageResponse(
                "The document covers artificial intelligence and machine learning topics.", 
                "gemini-2.5-flash", 
                true
        );
        
        when(geminiService.generateContent(any(MessageRequest.class))).thenReturn(messageResponse);

        // Send message with context
        mockMvc.perform(post("/api/v1/message")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(messageRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.response").value("The document covers artificial intelligence and machine learning topics."));
    }

    @Test
    void testHealthEndpoint() throws Exception {
        setupMockMvc();
        
        mockMvc.perform(post("/api/v1/health"))
                .andExpect(status().isMethodNotAllowed()); // GET should be used
        
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("Service is running"));
    }

    @Test
    void testMessageWithLargeContext() throws Exception {
        setupMockMvc();
        
        // Given - a message with large context
        StringBuilder largeContext = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            largeContext.append("This is line ").append(i).append(" of context data. ");
        }
        
        MessageRequest request = new MessageRequest("Summarize this context", largeContext.toString());
        MessageResponse response = new MessageResponse("Context summarized successfully.", "gemini-2.5-flash", true);
        
        when(geminiService.generateContent(any(MessageRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/v1/message")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.response").value("Context summarized successfully."));
    }

    @Test
    void testMessageWithEmptyContext() throws Exception {
        setupMockMvc();
        
        // Given - a message without context
        MessageRequest request = new MessageRequest("What is the weather like?", "");
        MessageResponse response = new MessageResponse("I don't have access to current weather data.", "gemini-2.5-flash", true);
        
        when(geminiService.generateContent(any(MessageRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/v1/message")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.response").value("I don't have access to current weather data."));
    }
}
