package com.griddynamics.controller;

import com.griddynamics.dto.FileUploadResponse;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for file upload functionality.
 */
@SpringBootTest
@AutoConfigureWebMvc
class FileUploadIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockBean
    private GeminiService geminiService;

    private MockMvc mockMvc;

    private void setupMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void testUploadFile_Success() throws Exception {
        setupMockMvc();
        
        // Given
        String fileContent = "This is a test file content for LLM context.";
        MockMultipartFile file = new MockMultipartFile(
                "file", 
                "test.txt", 
                "text/plain", 
                fileContent.getBytes()
        );
        
        FileUploadResponse mockResponse = new FileUploadResponse(
                "test.txt", 
                fileContent.length(), 
                "text/plain", 
                "test-file-id", 
                true
        );
        
        when(geminiService.storeFile(anyString(), anyString(), anyString())).thenReturn(mockResponse);

        // When & Then
        mockMvc.perform(multipart("/api/v1/upload")
                .file(file))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.fileName").value("test.txt"))
                .andExpect(jsonPath("$.fileSize").value(fileContent.length()))
                .andExpect(jsonPath("$.contentType").value("text/plain"))
                .andExpect(jsonPath("$.fileId").value("test-file-id"));
    }

    @Test
    void testUploadFile_EmptyFile() throws Exception {
        setupMockMvc();
        
        // Given
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file", 
                "empty.txt", 
                "text/plain", 
                new byte[0]
        );

        // When & Then
        mockMvc.perform(multipart("/api/v1/upload")
                .file(emptyFile))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error").value("File is empty"));
    }

    @Test
    void testUploadFile_ServiceError() throws Exception {
        setupMockMvc();
        
        // Given
        String fileContent = "Test content";
        MockMultipartFile file = new MockMultipartFile(
                "file", 
                "test.txt", 
                "text/plain", 
                fileContent.getBytes()
        );
        
        FileUploadResponse mockResponse = new FileUploadResponse("Storage error occurred", false);
        
        when(geminiService.storeFile(anyString(), anyString(), anyString())).thenReturn(mockResponse);

        // When & Then
        mockMvc.perform(multipart("/api/v1/upload")
                .file(file))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error").value("Storage error occurred"));
    }

    @Test
    void testUploadFile_JsonFile() throws Exception {
        setupMockMvc();
        
        // Given
        String jsonContent = "{\"name\": \"test\", \"value\": 123}";
        MockMultipartFile file = new MockMultipartFile(
                "file", 
                "data.json", 
                "application/json", 
                jsonContent.getBytes()
        );
        
        FileUploadResponse mockResponse = new FileUploadResponse(
                "data.json", 
                jsonContent.length(), 
                "application/json", 
                "json-file-id", 
                true
        );
        
        when(geminiService.storeFile(anyString(), anyString(), anyString())).thenReturn(mockResponse);

        // When & Then
        mockMvc.perform(multipart("/api/v1/upload")
                .file(file))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.fileName").value("data.json"))
                .andExpect(jsonPath("$.contentType").value("application/json"));
    }
}
