package com.griddynamics.dto;

import java.util.List;

/**
 * Response DTO for file list endpoint.
 */
public class FileListResponse {
    
    private List<String> files;
    private int count;
    private boolean success;
    private String message;

    public FileListResponse(List<String> files, boolean success) {
        this.files = files;
        this.count = files != null ? files.size() : 0;
        this.success = success;
    }

    public FileListResponse(String message, boolean success) {
        this.message = message;
        this.success = success;
        this.count = 0;
    }

    // Getters and Setters
    public List<String> getFiles() {
        return files;
    }

    public void setFiles(List<String> files) {
        this.files = files;
        this.count = files != null ? files.size() : 0;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}

