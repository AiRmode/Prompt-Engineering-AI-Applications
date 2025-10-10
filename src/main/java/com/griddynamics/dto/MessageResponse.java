package com.griddynamics.dto;

/**
 * DTO for message response from LLM.
 */
public class MessageResponse {
    
    private String response;
    private String model;
    private boolean success;
    private String error;

    public MessageResponse() {}

    public MessageResponse(String response, String model, boolean success) {
        this.response = response;
        this.model = model;
        this.success = success;
    }

    public MessageResponse(String error, boolean success) {
        this.error = error;
        this.success = success;
    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
