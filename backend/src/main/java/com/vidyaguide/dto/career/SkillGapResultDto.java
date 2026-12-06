package com.vidyaguide.dto.career;

import java.util.List;

public class SkillGapResultDto {
    private String targetRole;
    private Integer readinessScore;
    private String summary;
    private String profileFingerprint;
    private List<MatchedSkillItem> matchedSkills;
    private List<MissingSkillItem> missingSkills;
    private List<CategoryMetric> categoryBreakdown;

    public static class MatchedSkillItem {
        private String name;
        private String userLevel;
        private String requiredLevel;
        private String notes;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getUserLevel() { return userLevel; }
        public void setUserLevel(String userLevel) { this.userLevel = userLevel; }
        public String getRequiredLevel() { return requiredLevel; }
        public void setRequiredLevel(String requiredLevel) { this.requiredLevel = requiredLevel; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }

    public static class MissingSkillItem {
        private String name;
        private String level;
        private String importance;
        private Integer learnOrder;
        private List<String> practicalProjects;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getLevel() { return level; }
        public void setLevel(String level) { this.level = level; }
        public String getImportance() { return importance; }
        public void setImportance(String importance) { this.importance = importance; }
        public Integer getLearnOrder() { return learnOrder; }
        public void setLearnOrder(Integer learnOrder) { this.learnOrder = learnOrder; }
        public List<String> getPracticalProjects() { return practicalProjects; }
        public void setPracticalProjects(List<String> practicalProjects) { this.practicalProjects = practicalProjects; }
    }

    public static class CategoryMetric {
        private String category;
        private Integer userCoverage;
        private Integer requiredLevel;

        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public Integer getUserCoverage() { return userCoverage; }
        public void setUserCoverage(Integer userCoverage) { this.userCoverage = userCoverage; }
        public Integer getRequiredLevel() { return requiredLevel; }
        public void setRequiredLevel(Integer requiredLevel) { this.requiredLevel = requiredLevel; }
    }

    public String getTargetRole() { return targetRole; }
    public void setTargetRole(String targetRole) { this.targetRole = targetRole; }
    public Integer getReadinessScore() { return readinessScore; }
    public void setReadinessScore(Integer readinessScore) { this.readinessScore = readinessScore; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getProfileFingerprint() { return profileFingerprint; }
    public void setProfileFingerprint(String profileFingerprint) { this.profileFingerprint = profileFingerprint; }
    public List<MatchedSkillItem> getMatchedSkills() { return matchedSkills; }
    public void setMatchedSkills(List<MatchedSkillItem> matchedSkills) { this.matchedSkills = matchedSkills; }
    public List<MissingSkillItem> getMissingSkills() { return missingSkills; }
    public void setMissingSkills(List<MissingSkillItem> missingSkills) { this.missingSkills = missingSkills; }
    public List<CategoryMetric> getCategoryBreakdown() { return categoryBreakdown; }
    public void setCategoryBreakdown(List<CategoryMetric> categoryBreakdown) { this.categoryBreakdown = categoryBreakdown; }
}
