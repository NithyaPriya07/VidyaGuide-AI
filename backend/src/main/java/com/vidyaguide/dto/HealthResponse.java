package com.vidyaguide.dto;

public class HealthResponse {
    private String application;
    private String status;
    private String databaseStatus;
    private String databaseName;
    private boolean geminiConfigured;

    public HealthResponse() {
    }

    public HealthResponse(String application, String status, String databaseStatus, String databaseName, boolean geminiConfigured) {
        this.application = application;
        this.status = status;
        this.databaseStatus = databaseStatus;
        this.databaseName = databaseName;
        this.geminiConfigured = geminiConfigured;
    }

    public String getApplication() {
        return application;
    }

    public void setApplication(String application) {
        this.application = application;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDatabaseStatus() {
        return databaseStatus;
    }

    public void setDatabaseStatus(String databaseStatus) {
        this.databaseStatus = databaseStatus;
    }

    public String getDatabaseName() {
        return databaseName;
    }

    public void setDatabaseName(String databaseName) {
        this.databaseName = databaseName;
    }

    public boolean isGeminiConfigured() {
        return geminiConfigured;
    }

    public void setGeminiConfigured(boolean geminiConfigured) {
        this.geminiConfigured = geminiConfigured;
    }
}
