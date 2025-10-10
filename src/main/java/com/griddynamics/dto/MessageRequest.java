package com.griddynamics.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO for message request to LLM.
 */
public class MessageRequest {
    
    @NotBlank(message = "Prompt cannot be blank")
    @Size(max = 10000, message = "Prompt cannot exceed 10000 characters")
    private String prompt;
    
    @Size(max = 50000, message = "Context cannot exceed 50000 characters")
    private String context;

    public MessageRequest() {}

    public MessageRequest(String prompt, String context) {
        this.prompt = prompt;
        this.context = context;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public String getContext() {
        return context;
    }

    public void setContext(String context) {
        this.context = context;
    }
}
