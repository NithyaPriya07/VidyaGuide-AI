package com.vidyaguide.dto.roadmap;

import java.time.Instant;
import java.util.List;

public class CareerRoadmapDto {
    private Long id;
    private Long careerGoalId;
    private String title;
    private String targetRole;
    private String estimatedDuration;
    private String summary;
    private List<String> expectedOutcomes;
    private List<String> interviewPrep;
    private List<String> codingPractice;
    private Integer completionPercentage;
    private boolean isActive;
    private List<RoadmapMilestoneDto> milestones;
    private Instant createdAt;
    private Instant updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCareerGoalId() { return careerGoalId; }
    public void setCareerGoalId(Long careerGoalId) { this.careerGoalId = careerGoalId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getTargetRole() { return targetRole; }
    public void setTargetRole(String targetRole) { this.targetRole = targetRole; }
    public String getEstimatedDuration() { return estimatedDuration; }
    public void setEstimatedDuration(String estimatedDuration) { this.estimatedDuration = estimatedDuration; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public List<String> getExpectedOutcomes() { return expectedOutcomes; }
    public void setExpectedOutcomes(List<String> expectedOutcomes) { this.expectedOutcomes = expectedOutcomes; }
    public List<String> getInterviewPrep() { return interviewPrep; }
    public void setInterviewPrep(List<String> interviewPrep) { this.interviewPrep = interviewPrep; }
    public List<String> getCodingPractice() { return codingPractice; }
    public void setCodingPractice(List<String> codingPractice) { this.codingPractice = codingPractice; }
    public Integer getCompletionPercentage() { return completionPercentage; }
    public void setCompletionPercentage(Integer completionPercentage) { this.completionPercentage = completionPercentage; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    public List<RoadmapMilestoneDto> getMilestones() { return milestones; }
    public void setMilestones(List<RoadmapMilestoneDto> milestones) { this.milestones = milestones; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
