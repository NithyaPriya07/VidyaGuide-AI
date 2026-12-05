package com.vidyaguide.dto.resume;

import java.util.ArrayList;
import java.util.List;

public class ResumeContentDto {
    private String fullName;
    private String email;
    private String phone;
    private String location;
    private String linkedinUrl;
    private String githubUrl;
    private String portfolioUrl;
    private String headline;
    private String summary;
    private List<String> technicalSkills = new ArrayList<>();
    private List<String> softSkills = new ArrayList<>();
    private List<ResumeExperienceItem> experience = new ArrayList<>();
    private List<ResumeProjectItem> projects = new ArrayList<>();
    private List<ResumeEducationItem> education = new ArrayList<>();
    private List<ResumeCertificationItem> certifications = new ArrayList<>();
    private String achievements;

    public static class ResumeExperienceItem {
        private String jobTitle;
        private String company;
        private String location;
        private String duration;
        private String type;
        private String description;

        public String getJobTitle() { return jobTitle; }
        public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
        public String getCompany() { return company; }
        public void setCompany(String company) { this.company = company; }
        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }
        public String getDuration() { return duration; }
        public void setDuration(String duration) { this.duration = duration; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    public static class ResumeProjectItem {
        private String title;
        private String techStack;
        private String description;
        private String highlights;
        private String link;

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getTechStack() { return techStack; }
        public void setTechStack(String techStack) { this.techStack = techStack; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getHighlights() { return highlights; }
        public void setHighlights(String highlights) { this.highlights = highlights; }
        public String getLink() { return link; }
        public void setLink(String link) { this.link = link; }
    }

    public static class ResumeEducationItem {
        private String degree;
        private String institution;
        private String duration;
        private String grade;

        public String getDegree() { return degree; }
        public void setDegree(String degree) { this.degree = degree; }
        public String getInstitution() { return institution; }
        public void setInstitution(String institution) { this.institution = institution; }
        public String getDuration() { return duration; }
        public void setDuration(String duration) { this.duration = duration; }
        public String getGrade() { return grade; }
        public void setGrade(String grade) { this.grade = grade; }
    }

    public static class ResumeCertificationItem {
        private String name;
        private String issuer;
        private String issueDate;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getIssuer() { return issuer; }
        public void setIssuer(String issuer) { this.issuer = issuer; }
        public String getIssueDate() { return issueDate; }
        public void setIssueDate(String issueDate) { this.issueDate = issueDate; }
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getLinkedinUrl() { return linkedinUrl; }
    public void setLinkedinUrl(String linkedinUrl) { this.linkedinUrl = linkedinUrl; }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }
    public String getPortfolioUrl() { return portfolioUrl; }
    public void setPortfolioUrl(String portfolioUrl) { this.portfolioUrl = portfolioUrl; }
    public String getHeadline() { return headline; }
    public void setHeadline(String headline) { this.headline = headline; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public List<String> getTechnicalSkills() { return technicalSkills; }
    public void setTechnicalSkills(List<String> technicalSkills) { this.technicalSkills = technicalSkills; }
    public List<String> getSoftSkills() { return softSkills; }
    public void setSoftSkills(List<String> softSkills) { this.softSkills = softSkills; }
    public List<ResumeExperienceItem> getExperience() { return experience; }
    public void setExperience(List<ResumeExperienceItem> experience) { this.experience = experience; }
    public List<ResumeProjectItem> getProjects() { return projects; }
    public void setProjects(List<ResumeProjectItem> projects) { this.projects = projects; }
    public List<ResumeEducationItem> getEducation() { return education; }
    public void setEducation(List<ResumeEducationItem> education) { this.education = education; }
    public List<ResumeCertificationItem> getCertifications() { return certifications; }
    public void setCertifications(List<ResumeCertificationItem> certifications) { this.certifications = certifications; }
    public String getAchievements() { return achievements; }
    public void setAchievements(String achievements) { this.achievements = achievements; }
}
