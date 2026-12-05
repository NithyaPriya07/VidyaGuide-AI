package com.vidyaguide.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "career_roadmaps")
public class CareerRoadmap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "career_goal_id")
    private CareerGoal careerGoal;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(name = "target_role", nullable = false, length = 150)
    private String targetRole;

    @Column(name = "estimated_duration", length = 80)
    private String estimatedDuration;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(name = "expected_outcomes_json", columnDefinition = "LONGTEXT")
    private String expectedOutcomesJson;

    @Column(name = "interview_prep_json", columnDefinition = "LONGTEXT")
    private String interviewPrepJson;

    @Column(name = "coding_practice_json", columnDefinition = "LONGTEXT")
    private String codingPracticeJson;

    @Column(name = "completion_percentage", nullable = false)
    private Integer completionPercentage = 0;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @OneToMany(mappedBy = "roadmap", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<RoadmapMilestone> milestones = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public CareerGoal getCareerGoal() { return careerGoal; }
    public void setCareerGoal(CareerGoal careerGoal) { this.careerGoal = careerGoal; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getTargetRole() { return targetRole; }
    public void setTargetRole(String targetRole) { this.targetRole = targetRole; }

    public String getEstimatedDuration() { return estimatedDuration; }
    public void setEstimatedDuration(String estimatedDuration) { this.estimatedDuration = estimatedDuration; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public String getExpectedOutcomesJson() { return expectedOutcomesJson; }
    public void setExpectedOutcomesJson(String expectedOutcomesJson) { this.expectedOutcomesJson = expectedOutcomesJson; }

    public String getInterviewPrepJson() { return interviewPrepJson; }
    public void setInterviewPrepJson(String interviewPrepJson) { this.interviewPrepJson = interviewPrepJson; }

    public String getCodingPracticeJson() { return codingPracticeJson; }
    public void setCodingPracticeJson(String codingPracticeJson) { this.codingPracticeJson = codingPracticeJson; }

    public Integer getCompletionPercentage() { return completionPercentage; }
    public void setCompletionPercentage(Integer completionPercentage) { this.completionPercentage = completionPercentage; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public List<RoadmapMilestone> getMilestones() { return milestones; }
    public void setMilestones(List<RoadmapMilestone> milestones) { this.milestones = milestones; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
