package com.vidyaguide.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "resume_analyses")
public class ResumeAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    @Column(name = "target_job_role", length = 150)
    private String targetJobRole;

    @Column(name = "extracted_text", columnDefinition = "LONGTEXT")
    private String extractedText;

    @Column(name = "overall_score", nullable = false)
    private Integer overallScore = 0;

    @Column(name = "scoring_criteria_json", columnDefinition = "LONGTEXT")
    private String scoringCriteriaJson;

    @Column(name = "strengths_json", columnDefinition = "LONGTEXT")
    private String strengthsJson;

    @Column(name = "weaknesses_json", columnDefinition = "LONGTEXT")
    private String weaknessesJson;

    @Column(name = "missing_sections_json", columnDefinition = "LONGTEXT")
    private String missingSectionsJson;

    @Column(name = "technical_skills_eval", columnDefinition = "TEXT")
    private String technicalSkillsEval;

    @Column(name = "project_eval", columnDefinition = "TEXT")
    private String projectEval;

    @Column(name = "job_relevance_eval", columnDefinition = "TEXT")
    private String jobRelevanceEval;

    @Column(name = "recommendations_json", columnDefinition = "LONGTEXT")
    private String recommendationsJson;

    @Column(name = "improved_bullets_json", columnDefinition = "LONGTEXT")
    private String improvedBulletsJson;

    @Column(name = "raw_analysis_summary", columnDefinition = "TEXT")
    private String rawAnalysisSummary;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getTargetJobRole() { return targetJobRole; }
    public void setTargetJobRole(String targetJobRole) { this.targetJobRole = targetJobRole; }

    public String getExtractedText() { return extractedText; }
    public void setExtractedText(String extractedText) { this.extractedText = extractedText; }

    public Integer getOverallScore() { return overallScore; }
    public void setOverallScore(Integer overallScore) { this.overallScore = overallScore; }

    public String getScoringCriteriaJson() { return scoringCriteriaJson; }
    public void setScoringCriteriaJson(String scoringCriteriaJson) { this.scoringCriteriaJson = scoringCriteriaJson; }

    public String getStrengthsJson() { return strengthsJson; }
    public void setStrengthsJson(String strengthsJson) { this.strengthsJson = strengthsJson; }

    public String getWeaknessesJson() { return weaknessesJson; }
    public void setWeaknessesJson(String weaknessesJson) { this.weaknessesJson = weaknessesJson; }

    public String getMissingSectionsJson() { return missingSectionsJson; }
    public void setMissingSectionsJson(String missingSectionsJson) { this.missingSectionsJson = missingSectionsJson; }

    public String getTechnicalSkillsEval() { return technicalSkillsEval; }
    public void setTechnicalSkillsEval(String technicalSkillsEval) { this.technicalSkillsEval = technicalSkillsEval; }

    public String getProjectEval() { return projectEval; }
    public void setProjectEval(String projectEval) { this.projectEval = projectEval; }

    public String getJobRelevanceEval() { return jobRelevanceEval; }
    public void setJobRelevanceEval(String jobRelevanceEval) { this.jobRelevanceEval = jobRelevanceEval; }

    public String getRecommendationsJson() { return recommendationsJson; }
    public void setRecommendationsJson(String recommendationsJson) { this.recommendationsJson = recommendationsJson; }

    public String getImprovedBulletsJson() { return improvedBulletsJson; }
    public void setImprovedBulletsJson(String improvedBulletsJson) { this.improvedBulletsJson = improvedBulletsJson; }

    public String getRawAnalysisSummary() { return rawAnalysisSummary; }
    public void setRawAnalysisSummary(String rawAnalysisSummary) { this.rawAnalysisSummary = rawAnalysisSummary; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
