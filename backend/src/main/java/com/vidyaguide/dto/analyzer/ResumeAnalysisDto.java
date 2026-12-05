package com.vidyaguide.dto.analyzer;

import java.time.Instant;
import java.util.List;

public class ResumeAnalysisDto {
    private Long id;
    private String fileName;
    private String targetJobRole;
    private Integer overallScore;
    private List<ScoringCriterion> scoringCriteria;
    private List<String> strengths;
    private List<String> weaknesses;
    private List<String> missingSections;
    private String technicalSkillsEval;
    private String projectEval;
    private String jobRelevanceEval;
    private List<String> recommendations;
    private List<ImprovedBullet> improvedBullets;
    private String summary;
    private Instant createdAt;

    public static class ScoringCriterion {
        private String criterion;
        private Integer score;
        private Integer maxScore;
        private String notes;

        public String getCriterion() { return criterion; }
        public void setCriterion(String criterion) { this.criterion = criterion; }
        public Integer getScore() { return score; }
        public void setScore(Integer score) { this.score = score; }
        public Integer getMaxScore() { return maxScore; }
        public void setMaxScore(Integer maxScore) { this.maxScore = maxScore; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }

    public static class ImprovedBullet {
        private String original;
        private String improved;
        private String reason;

        public String getOriginal() { return original; }
        public void setOriginal(String original) { this.original = original; }
        public String getImproved() { return improved; }
        public void setImproved(String improved) { this.improved = improved; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getTargetJobRole() { return targetJobRole; }
    public void setTargetJobRole(String targetJobRole) { this.targetJobRole = targetJobRole; }
    public Integer getOverallScore() { return overallScore; }
    public void setOverallScore(Integer overallScore) { this.overallScore = overallScore; }
    public List<ScoringCriterion> getScoringCriteria() { return scoringCriteria; }
    public void setScoringCriteria(List<ScoringCriterion> scoringCriteria) { this.scoringCriteria = scoringCriteria; }
    public List<String> getStrengths() { return strengths; }
    public void setStrengths(List<String> strengths) { this.strengths = strengths; }
    public List<String> getWeaknesses() { return weaknesses; }
    public void setWeaknesses(List<String> weaknesses) { this.weaknesses = weaknesses; }
    public List<String> getMissingSections() { return missingSections; }
    public void setMissingSections(List<String> missingSections) { this.missingSections = missingSections; }
    public String getTechnicalSkillsEval() { return technicalSkillsEval; }
    public void setTechnicalSkillsEval(String technicalSkillsEval) { this.technicalSkillsEval = technicalSkillsEval; }
    public String getProjectEval() { return projectEval; }
    public void setProjectEval(String projectEval) { this.projectEval = projectEval; }
    public String getJobRelevanceEval() { return jobRelevanceEval; }
    public void setJobRelevanceEval(String jobRelevanceEval) { this.jobRelevanceEval = jobRelevanceEval; }
    public List<String> getRecommendations() { return recommendations; }
    public void setRecommendations(List<String> recommendations) { this.recommendations = recommendations; }
    public List<ImprovedBullet> getImprovedBullets() { return improvedBullets; }
    public void setImprovedBullets(List<ImprovedBullet> improvedBullets) { this.improvedBullets = improvedBullets; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
