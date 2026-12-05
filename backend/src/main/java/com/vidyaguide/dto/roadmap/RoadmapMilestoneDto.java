package com.vidyaguide.dto.roadmap;

import java.time.Instant;
import java.util.List;

public class RoadmapMilestoneDto {
    private Long id;
    private Integer phaseNumber;
    private String phaseTitle;
    private String weekLabel;
    private String title;
    private String description;
    private List<String> technologies;
    private String practicalProject;
    private String codingPractice;
    private String interviewFocus;
    private String expectedOutcome;
    private String status;
    private Integer sortOrder;
    private Instant completedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getPhaseNumber() { return phaseNumber; }
    public void setPhaseNumber(Integer phaseNumber) { this.phaseNumber = phaseNumber; }
    public String getPhaseTitle() { return phaseTitle; }
    public void setPhaseTitle(String phaseTitle) { this.phaseTitle = phaseTitle; }
    public String getWeekLabel() { return weekLabel; }
    public void setWeekLabel(String weekLabel) { this.weekLabel = weekLabel; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<String> getTechnologies() { return technologies; }
    public void setTechnologies(List<String> technologies) { this.technologies = technologies; }
    public String getPracticalProject() { return practicalProject; }
    public void setPracticalProject(String practicalProject) { this.practicalProject = practicalProject; }
    public String getCodingPractice() { return codingPractice; }
    public void setCodingPractice(String codingPractice) { this.codingPractice = codingPractice; }
    public String getInterviewFocus() { return interviewFocus; }
    public void setInterviewFocus(String interviewFocus) { this.interviewFocus = interviewFocus; }
    public String getExpectedOutcome() { return expectedOutcome; }
    public void setExpectedOutcome(String expectedOutcome) { this.expectedOutcome = expectedOutcome; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
}
