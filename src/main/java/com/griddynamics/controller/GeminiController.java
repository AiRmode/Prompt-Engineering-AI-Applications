package com.griddynamics.controller;

import com.griddynamics.dto.FileListResponse;
import com.griddynamics.dto.FileUploadResponse;
import com.griddynamics.dto.MessageRequest;
import com.griddynamics.dto.MessageResponse;
import com.griddynamics.service.GeminiService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * REST controller for Gemini LLM service.
 * Provides endpoints for file upload and LLM communication.
 */
@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "http://localhost:3000", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
public class GeminiController {
    
    private static final Logger logger = LoggerFactory.getLogger(GeminiController.class);
    
    @Autowired
    private GeminiService geminiService;

    /**
     * Send a message to the LLM with prompt and context.
     *
     * @param request the message request containing prompt and context
     * @return the LLM response
     */
    @PostMapping(value = "/message", 
                consumes = MediaType.APPLICATION_JSON_VALUE,
                produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<MessageResponse> sendMessage(@Valid @RequestBody MessageRequest request) {
        logger.info("Received message request with prompt: {} and with context: {}", request.getPrompt(), request.getContext());

        MessageResponse response = geminiService.generateContent(request);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Upload a file to be used as context for LLM requests.
     *
     * @param file the uploaded file
     * @return the file upload response
     */
    @PostMapping(value = "/upload", 
                consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
                produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<FileUploadResponse> uploadFile(@RequestParam("file") MultipartFile file) {
        logger.info("Received file upload request: {}", file.getOriginalFilename());
        
        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new FileUploadResponse("File is empty", false));
        }
        
        try {
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            FileUploadResponse response = geminiService.storeFile(
                    file.getOriginalFilename(), 
                    content, 
                    file.getContentType()
            );
            
            if (response.isSuccess()) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest().body(response);
            }
            
        } catch (IOException e) {
            logger.error("Error reading file: {}", e.getMessage(), e);
            return ResponseEntity.badRequest()
                    .body(new FileUploadResponse("Error reading file: " + e.getMessage(), false));
        }
    }

    /**
     * Get list of all files in the savedData directory.
     *
     * @return JSON array of file names
     */
    @GetMapping(value = "/files", 
                produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<FileListResponse> listFiles() {
        logger.info("Received request to list saved files");
        
        FileListResponse response = geminiService.listSavedFiles();
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Health check endpoint.
     *
     * @return health status
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Service is running");
    }
}
