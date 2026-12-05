package com.vidyaguide.dto.resume;

import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

public class ResumeDto {
    private Long id;

    @NotBlank(message = "Resume title is required")
    private String title;

    private String templateName;
    private String targetRole;
    private String summary;
    private ResumeContentDto content;
    private boolean isPrimary;
    private Instant createdAt;
    private Instant updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getTemplateName() { return templateName; }
    public void setTemplateName(String templateName) { this.templateName = templateName; }

    public String getTargetRole() { return targetRole; }
    public void setTargetRole(String targetRole) { this.targetRole = targetRole; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public ResumeContentDto getContent() { return content; }
    public void setContent(ResumeContentDto content) { this.content = content; }

    public boolean isPrimary() { return isPrimary; }
    public void setPrimary(boolean primary) { isPrimary = primary; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
