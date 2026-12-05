package com.vidyaguide.dto.resume;

public class GenerateResumeRequest {
    private String title;
    private String templateName;
    private String targetRole;
    private boolean enhanceWithAi;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getTemplateName() { return templateName; }
    public void setTemplateName(String templateName) { this.templateName = templateName; }

    public String getTargetRole() { return targetRole; }
    public void setTargetRole(String targetRole) { this.targetRole = targetRole; }

    public boolean isEnhanceWithAi() { return enhanceWithAi; }
    public void setEnhanceWithAi(boolean enhanceWithAi) { this.enhanceWithAi = enhanceWithAi; }
}
