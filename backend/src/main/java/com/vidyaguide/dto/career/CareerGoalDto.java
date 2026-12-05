package com.vidyaguide.dto.career;

import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

public class CareerGoalDto {
    private Long id;

    @NotBlank(message = "Target role is required")
    private String targetRole;

    private boolean isCustom;
    private String currentLevel;
    private Integer timelineMonths;
    private String motivation;
    private boolean isActive;
    private SkillGapResultDto skillGap;
    private Instant createdAt;
    private Instant updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTargetRole() { return targetRole; }
    public void setTargetRole(String targetRole) { this.targetRole = targetRole; }
    public boolean isCustom() { return isCustom; }
    public void setCustom(boolean custom) { isCustom = custom; }
    public String getCurrentLevel() { return currentLevel; }
    public void setCurrentLevel(String currentLevel) { this.currentLevel = currentLevel; }
    public Integer getTimelineMonths() { return timelineMonths; }
    public void setTimelineMonths(Integer timelineMonths) { this.timelineMonths = timelineMonths; }
    public String getMotivation() { return motivation; }
    public void setMotivation(String motivation) { this.motivation = motivation; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    public SkillGapResultDto getSkillGap() { return skillGap; }
    public void setSkillGap(SkillGapResultDto skillGap) { this.skillGap = skillGap; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
