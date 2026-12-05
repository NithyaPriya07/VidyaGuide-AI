package com.vidyaguide.dto.mentor;

import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

public class ChatMessageDto {
    private Long id;
    private String sessionId;
    private String sender;

    @NotBlank(message = "Message cannot be empty")
    private String message;

    private String topic;
    private Instant createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
