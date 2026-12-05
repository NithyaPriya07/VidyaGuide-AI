package com.vidyaguide.dto.profile;

import java.util.List;

public class ProfileOverviewDto {
    private BasicProfileDto basicProfile;
    private List<EducationDto> education;
    private List<UserSkillDto> skills;
    private List<ProjectDto> projects;
    private List<CertificationDto> certifications;
    private List<ExperienceDto> experience;

    public BasicProfileDto getBasicProfile() { return basicProfile; }
    public void setBasicProfile(BasicProfileDto basicProfile) { this.basicProfile = basicProfile; }

    public List<EducationDto> getEducation() { return education; }
    public void setEducation(List<EducationDto> education) { this.education = education; }

    public List<UserSkillDto> getSkills() { return skills; }
    public void setSkills(List<UserSkillDto> skills) { this.skills = skills; }

    public List<ProjectDto> getProjects() { return projects; }
    public void setProjects(List<ProjectDto> projects) { this.projects = projects; }

    public List<CertificationDto> getCertifications() { return certifications; }
    public void setCertifications(List<CertificationDto> certifications) { this.certifications = certifications; }

    public List<ExperienceDto> getExperience() { return experience; }
    public void setExperience(List<ExperienceDto> experience) { this.experience = experience; }
}
