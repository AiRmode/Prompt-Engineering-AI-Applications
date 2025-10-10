package com.griddynamics.dto;

/**
 * DTO for file upload response.
 */
public class FileUploadResponse {
    
    private String fileName;
    private long fileSize;
    private String contentType;
    private boolean success;
    private String error;
    private String fileId;

    public FileUploadResponse() {}

    public FileUploadResponse(String fileName, long fileSize, String contentType, String fileId, boolean success) {
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.contentType = contentType;
        this.fileId = fileId;
        this.success = success;
    }

    public FileUploadResponse(String error, boolean success) {
        this.error = error;
        this.success = success;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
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

    public String getFileId() {
        return fileId;
    }

    public void setFileId(String fileId) {
        this.fileId = fileId;
    }
}
