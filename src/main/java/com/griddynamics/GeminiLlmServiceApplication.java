package com.griddynamics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot application class for the Gemini LLM Service.
 * This service provides APIs for file upload and LLM communication.
 */
@SpringBootApplication
public class GeminiLlmServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(GeminiLlmServiceApplication.class, args);
    }
}
