package com.vidyaguide.dto.dashboard;

import com.vidyaguide.dto.career.SkillGapResultDto;
import com.vidyaguide.dto.roadmap.CareerRoadmapDto;
import com.vidyaguide.dto.roadmap.RoadmapMilestoneDto;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public class DashboardDto {
    private String fullName;
    private Integer profileCompletion;
    private String targetCareer;
    private Integer latestResumeScore;
    private Integer skillReadinessScore;
    private Integer roadmapCompletionPercentage;
    private Integer totalResumes;
    private Integer totalSkills;
    private List<String> strengths;
    private List<String> weaknesses;
    private List<SkillGapResultDto.MissingSkillItem> missingSkills;
    private CareerRoadmapDto activeRoadmap;
    private List<RoadmapMilestoneDto> weeklyLearningGoals;
    private List<Map<String, Object>> skillDistribution;
    private List<Map<String, Object>> milestoneStats;
    private List<ActivityItem> recentActivities;

    public static class ActivityItem {
        private Long id;
        private String activityType;
        private String title;
        private String details;
        private Integer metricValue;
        private Instant createdAt;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getActivityType() { return activityType; }
        public void setActivityType(String activityType) { this.activityType = activityType; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDetails() { return details; }
        public void setDetails(String details) { this.details = details; }
        public Integer getMetricValue() { return metricValue; }
        public void setMetricValue(Integer metricValue) { this.metricValue = metricValue; }
        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public Integer getProfileCompletion() { return profileCompletion; }
    public void setProfileCompletion(Integer profileCompletion) { this.profileCompletion = profileCompletion; }
    public String getTargetCareer() { return targetCareer; }
    public void setTargetCareer(String targetCareer) { this.targetCareer = targetCareer; }
    public Integer getLatestResumeScore() { return latestResumeScore; }
    public void setLatestResumeScore(Integer latestResumeScore) { this.latestResumeScore = latestResumeScore; }
    public Integer getSkillReadinessScore() { return skillReadinessScore; }
    public void setSkillReadinessScore(Integer skillReadinessScore) { this.skillReadinessScore = skillReadinessScore; }
    public Integer getRoadmapCompletionPercentage() { return roadmapCompletionPercentage; }
    public void setRoadmapCompletionPercentage(Integer roadmapCompletionPercentage) { this.roadmapCompletionPercentage = roadmapCompletionPercentage; }
    public Integer getTotalResumes() { return totalResumes; }
    public void setTotalResumes(Integer totalResumes) { this.totalResumes = totalResumes; }
    public Integer getTotalSkills() { return totalSkills; }
    public void setTotalSkills(Integer totalSkills) { this.totalSkills = totalSkills; }
    public List<String> getStrengths() { return strengths; }
    public void setStrengths(List<String> strengths) { this.strengths = strengths; }
    public List<String> getWeaknesses() { return weaknesses; }
    public void setWeaknesses(List<String> weaknesses) { this.weaknesses = weaknesses; }
    public List<SkillGapResultDto.MissingSkillItem> getMissingSkills() { return missingSkills; }
    public void setMissingSkills(List<SkillGapResultDto.MissingSkillItem> missingSkills) { this.missingSkills = missingSkills; }
    public CareerRoadmapDto getActiveRoadmap() { return activeRoadmap; }
    public void setActiveRoadmap(CareerRoadmapDto activeRoadmap) { this.activeRoadmap = activeRoadmap; }
    public List<RoadmapMilestoneDto> getWeeklyLearningGoals() { return weeklyLearningGoals; }
    public void setWeeklyLearningGoals(List<RoadmapMilestoneDto> weeklyLearningGoals) { this.weeklyLearningGoals = weeklyLearningGoals; }
    public List<Map<String, Object>> getSkillDistribution() { return skillDistribution; }
    public void setSkillDistribution(List<Map<String, Object>> skillDistribution) { this.skillDistribution = skillDistribution; }
    public List<Map<String, Object>> getMilestoneStats() { return milestoneStats; }
    public void setMilestoneStats(List<Map<String, Object>> milestoneStats) { this.milestoneStats = milestoneStats; }
    public List<ActivityItem> getRecentActivities() { return recentActivities; }
    public void setRecentActivities(List<ActivityItem> recentActivities) { this.recentActivities = recentActivities; }
}
