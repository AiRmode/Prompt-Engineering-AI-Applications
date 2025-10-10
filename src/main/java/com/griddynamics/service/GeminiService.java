package com.griddynamics.service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import com.griddynamics.dto.FileUploadResponse;
import com.griddynamics.dto.MessageRequest;
import com.griddynamics.dto.MessageResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for communicating with Google's Gemini LLM.
 */
@Service
public class GeminiService {
    
    private static final Logger logger = LoggerFactory.getLogger(GeminiService.class);
    private static final String MODEL_ID = "gemini-2.5-flash";
    private static final String SAVED_DATA_DIR = "./savedData";
    
    private final Client client;
    private final ConcurrentHashMap<String, String> fileStorage = new ConcurrentHashMap<>();

    public GeminiService() {
        this.client = new Client();
        logger.info("Initialized Gemini client. Using: {}", 
                   client.vertexAI() ? "Vertex AI" : "Gemini Developer API");
        initializeSavedDataDirectory();
    }
    
    /**
     * Initialize the savedData directory if it doesn't exist.
     */
    private void initializeSavedDataDirectory() {
        try {
            Path directory = Paths.get(SAVED_DATA_DIR);
            if (!Files.exists(directory)) {
                Files.createDirectories(directory);
                logger.info("Created savedData directory at: {}", directory.toAbsolutePath());
            }
        } catch (IOException e) {
            logger.error("Failed to create savedData directory: {}", e.getMessage(), e);
        }
    }

    /**
     * Generate content using Gemini LLM with the provided prompt and context.
     *
     * @param request the message request containing prompt and context
     * @return the response from the LLM
     */
    public MessageResponse generateContent(MessageRequest request) {
        try {
            logger.info("Generating content with prompt: {}", request.getPrompt());
            
            // Build the full prompt with context if provided
            String fullPrompt = buildPrompt(request.getPrompt(), request.getContext());
            
            GenerateContentResponse response = client.models.generateContent(MODEL_ID, fullPrompt, null);
            
            String responseText = response.text();
            logger.info("Generated response successfully");
            
            return new MessageResponse(responseText, MODEL_ID, true);
            
        } catch (Exception e) {
            logger.error("Error generating content: {}", e.getMessage(), e);
            return new MessageResponse("Error generating content: " + e.getMessage(), false);
        }
    }

    /**
     * Store uploaded file content and return a file ID.
     *
     * @param fileName the name of the file
     * @param content the file content as string
     * @param contentType the MIME type of the file
     * @return the file upload response
     */
    public FileUploadResponse storeFile(String fileName, String content, String contentType) {
        try {
            String fileId = UUID.randomUUID().toString();
            
            // Store in memory for quick access
            fileStorage.put(fileId, content);
            
            // Save to disk in savedData folder
            String savedFileName = fileId + "_" + fileName;
            Path filePath = Paths.get(SAVED_DATA_DIR, savedFileName);
            Files.write(filePath, content.getBytes(), 
                       StandardOpenOption.CREATE, 
                       StandardOpenOption.TRUNCATE_EXISTING);
            
            logger.info("Stored file: {} with ID: {} at path: {}", 
                       fileName, fileId, filePath.toAbsolutePath());
            
            return new FileUploadResponse(fileName, content.length(), contentType, fileId, true);
            
        } catch (Exception e) {
            logger.error("Error storing file: {}", e.getMessage(), e);
            return new FileUploadResponse("Error storing file: " + e.getMessage(), false);
        }
    }

    /**
     * Retrieve file content by file ID.
     *
     * @param fileId the file ID
     * @return the file content or null if not found
     */
    public String getFileContent(String fileId) {
        return fileStorage.get(fileId);
    }

    /**
     * Build the full prompt by combining the user prompt with context.
     *
     * @param prompt the user prompt
     * @param context the context (can be null)
     * @return the combined prompt
     */
    private String buildPrompt(String prompt, String context) {
        if (context == null || context.trim().isEmpty()) {
            return prompt;
        }
        
        return String.format("Context: %s\n\nUser Prompt: %s", context, prompt);
    }
}
