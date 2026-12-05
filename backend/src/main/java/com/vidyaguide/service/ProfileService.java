package com.vidyaguide.service;

import com.vidyaguide.dto.profile.*;
import com.vidyaguide.entity.*;
import com.vidyaguide.exception.ApiException;
import com.vidyaguide.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProfileService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final EducationRepository educationRepository;
    private final SkillRepository skillRepository;
    private final UserSkillRepository userSkillRepository;
    private final ProjectRepository projectRepository;
    private final CertificationRepository certificationRepository;
    private final ExperienceRepository experienceRepository;
    private final ProgressLogService progressLogService;

    public ProfileService(UserRepository userRepository,
                          UserProfileRepository userProfileRepository,
                          EducationRepository educationRepository,
                          SkillRepository skillRepository,
                          UserSkillRepository userSkillRepository,
                          ProjectRepository projectRepository,
                          CertificationRepository certificationRepository,
                          ExperienceRepository experienceRepository,
                          ProgressLogService progressLogService) {
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
        this.educationRepository = educationRepository;
        this.skillRepository = skillRepository;
        this.userSkillRepository = userSkillRepository;
        this.projectRepository = projectRepository;
        this.certificationRepository = certificationRepository;
        this.experienceRepository = experienceRepository;
        this.progressLogService = progressLogService;
    }

    @Transactional(readOnly = true)
    public ProfileOverviewDto getFullProfile(Long userId) {
        User user = getUser(userId);
        UserProfile profile = getOrCreateProfile(user);

        ProfileOverviewDto overview = new ProfileOverviewDto();
        overview.setBasicProfile(toBasicDto(profile));
        overview.setEducation(educationRepository.findByUserIdOrderByEndYearDescIdDesc(userId).stream().map(this::toEducationDto).toList());
        overview.setSkills(userSkillRepository.findByUserIdOrderByIdDesc(userId).stream().map(this::toUserSkillDto).toList());
        overview.setProjects(projectRepository.findByUserIdOrderByIdDesc(userId).stream().map(this::toProjectDto).toList());
        overview.setCertifications(certificationRepository.findByUserIdOrderByIdDesc(userId).stream().map(this::toCertificationDto).toList());
        overview.setExperience(experienceRepository.findByUserIdOrderByIsCurrentDescIdDesc(userId).stream().map(this::toExperienceDto).toList());
        return overview;
    }

    public List<Skill> getSkillCatalog() {
        return skillRepository.findAllByOrderByNameAsc();
    }

    @Transactional
    public BasicProfileDto updateBasicProfile(Long userId, BasicProfileDto dto) {
        User user = getUser(userId);
        UserProfile profile = getOrCreateProfile(user);

        if (dto.getFullName() != null && !dto.getFullName().isBlank()) {
            profile.setFullName(dto.getFullName().trim());
            user.setFullName(dto.getFullName().trim());
            userRepository.save(user);
        }
        profile.setEmail(hasText(dto.getEmail()) ? dto.getEmail().trim() : profile.getEmail());
        profile.setPhone(trimOrNull(dto.getPhone()));
        profile.setLocation(trimOrNull(dto.getLocation()));
        profile.setLinkedinUrl(trimOrNull(dto.getLinkedinUrl()));
        profile.setGithubUrl(trimOrNull(dto.getGithubUrl()));
        profile.setPortfolioUrl(trimOrNull(dto.getPortfolioUrl()));
        profile.setHeadline(trimOrNull(dto.getHeadline()));
        profile.setCareerObjective(trimOrNull(dto.getCareerObjective()));
        profile.setTargetJobRole(trimOrNull(dto.getTargetJobRole()));
        profile.setExperienceLevel(hasText(dto.getExperienceLevel()) ? dto.getExperienceLevel().trim().toUpperCase() : "FRESHER");
        profile.setSoftSkills(trimOrNull(dto.getSoftSkills()));
        profile.setAchievements(trimOrNull(dto.getAchievements()));
        profile.setCareerInterests(trimOrNull(dto.getCareerInterests()));

        userProfileRepository.save(profile);
        int completion = recalculateCompletion(userId, profile);
        progressLogService.log(user, "PROFILE_UPDATED", "Updated Professional Profile",
                "Updated contact, objective, and career preferences.", completion);
        return toBasicDto(profile);
    }

    @Transactional
    public EducationDto addEducation(Long userId, EducationDto dto) {
        User user = getUser(userId);
        Education edu = new Education();
        edu.setUser(user);
        applyEducation(edu, dto);
        edu = educationRepository.save(edu);
        recalculateCompletion(userId);
        progressLogService.log(user, "PROFILE_UPDATED", "Added Education", edu.getDegree() + " at " + edu.getInstitution(), null);
        return toEducationDto(edu);
    }

    @Transactional
    public EducationDto updateEducation(Long userId, Long id, EducationDto dto) {
        Education edu = educationRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Education record not found."));
        verifyOwnership(edu.getUser().getId(), userId);
        applyEducation(edu, dto);
        edu = educationRepository.save(edu);
        recalculateCompletion(userId);
        return toEducationDto(edu);
    }

    @Transactional
    public void deleteEducation(Long userId, Long id) {
        Education edu = educationRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Education record not found."));
        verifyOwnership(edu.getUser().getId(), userId);
        educationRepository.delete(edu);
        recalculateCompletion(userId);
    }

    @Transactional
    public UserSkillDto addOrUpdateSkill(Long userId, UserSkillDto dto) {
        User user = getUser(userId);
        String skillName = dto.getName().trim();
        Skill skill = skillRepository.findByNameIgnoreCase(skillName)
                .orElseGet(() -> {
                    Skill created = new Skill();
                    created.setName(skillName);
                    created.setCategory(hasText(dto.getCategory()) ? dto.getCategory().trim().toUpperCase() : "TECHNICAL");
                    return skillRepository.save(created);
                });

        UserSkill userSkill = userSkillRepository.findByUserIdAndSkillId(userId, skill.getId())
                .orElseGet(() -> {
                    UserSkill us = new UserSkill();
                    us.setUser(user);
                    us.setSkill(skill);
                    return us;
                });

        String proficiency = hasText(dto.getProficiency()) ? dto.getProficiency().trim().toUpperCase() : "INTERMEDIATE";
        userSkill.setProficiency(proficiency);
        userSkill.setYearsOfExperience(dto.getYearsOfExperience() != null ? dto.getYearsOfExperience() : BigDecimal.ZERO);
        userSkill = userSkillRepository.save(userSkill);

        recalculateCompletion(userId);
        progressLogService.log(user, "PROFILE_UPDATED", "Updated Technical Skill",
                skill.getName() + " (" + proficiency + ")", null);
        return toUserSkillDto(userSkill);
    }

    @Transactional
    public void deleteUserSkill(Long userId, Long userSkillId) {
        UserSkill us = userSkillRepository.findById(userSkillId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User skill not found."));
        verifyOwnership(us.getUser().getId(), userId);
        userSkillRepository.delete(us);
        recalculateCompletion(userId);
    }

    @Transactional
    public ProjectDto addProject(Long userId, ProjectDto dto) {
        User user = getUser(userId);
        Project project = new Project();
        project.setUser(user);
        applyProject(project, dto);
        project = projectRepository.save(project);
        recalculateCompletion(userId);
        progressLogService.log(user, "PROFILE_UPDATED", "Added Project", project.getTitle(), null);
        return toProjectDto(project);
    }

    @Transactional
    public ProjectDto updateProject(Long userId, Long id, ProjectDto dto) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Project not found."));
        verifyOwnership(project.getUser().getId(), userId);
        applyProject(project, dto);
        project = projectRepository.save(project);
        recalculateCompletion(userId);
        return toProjectDto(project);
    }

    @Transactional
    public void deleteProject(Long userId, Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Project not found."));
        verifyOwnership(project.getUser().getId(), userId);
        projectRepository.delete(project);
        recalculateCompletion(userId);
    }

    @Transactional
    public CertificationDto addCertification(Long userId, CertificationDto dto) {
        User user = getUser(userId);
        Certification cert = new Certification();
        cert.setUser(user);
        applyCertification(cert, dto);
        cert = certificationRepository.save(cert);
        recalculateCompletion(userId);
        progressLogService.log(user, "PROFILE_UPDATED", "Added Certification", cert.getName(), null);
        return toCertificationDto(cert);
    }

    @Transactional
    public CertificationDto updateCertification(Long userId, Long id, CertificationDto dto) {
        Certification cert = certificationRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Certification not found."));
        verifyOwnership(cert.getUser().getId(), userId);
        applyCertification(cert, dto);
        cert = certificationRepository.save(cert);
        recalculateCompletion(userId);
        return toCertificationDto(cert);
    }

    @Transactional
    public void deleteCertification(Long userId, Long id) {
        Certification cert = certificationRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Certification not found."));
        verifyOwnership(cert.getUser().getId(), userId);
        certificationRepository.delete(cert);
        recalculateCompletion(userId);
    }

    @Transactional
    public ExperienceDto addExperience(Long userId, ExperienceDto dto) {
        User user = getUser(userId);
        Experience exp = new Experience();
        exp.setUser(user);
        applyExperience(exp, dto);
        exp = experienceRepository.save(exp);
        recalculateCompletion(userId);
        progressLogService.log(user, "PROFILE_UPDATED", "Added Experience", exp.getJobTitle() + " at " + exp.getCompany(), null);
        return toExperienceDto(exp);
    }

    @Transactional
    public ExperienceDto updateExperience(Long userId, Long id, ExperienceDto dto) {
        Experience exp = experienceRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Experience record not found."));
        verifyOwnership(exp.getUser().getId(), userId);
        applyExperience(exp, dto);
        exp = experienceRepository.save(exp);
        recalculateCompletion(userId);
        return toExperienceDto(exp);
    }

    @Transactional
    public void deleteExperience(Long userId, Long id) {
        Experience exp = experienceRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Experience record not found."));
        verifyOwnership(exp.getUser().getId(), userId);
        experienceRepository.delete(exp);
        recalculateCompletion(userId);
    }

    private int recalculateCompletion(Long userId) {
        User user = getUser(userId);
        UserProfile profile = getOrCreateProfile(user);
        return recalculateCompletion(userId, profile);
    }

    private int recalculateCompletion(Long userId, UserProfile profile) {
        int score = 0;
        if (hasText(profile.getFullName()) && hasText(profile.getEmail())) score += 10;
        if (hasText(profile.getPhone()) && hasText(profile.getLocation())) score += 5;
        if (hasText(profile.getCareerObjective())) score += 10;
        if (hasText(profile.getTargetJobRole())) score += 5;
        if (hasText(profile.getSoftSkills()) || hasText(profile.getAchievements()) || hasText(profile.getCareerInterests())) {
            score += 10;
        }
        if (!educationRepository.findByUserIdOrderByEndYearDescIdDesc(userId).isEmpty()) score += 15;
        int skillCount = userSkillRepository.findByUserIdOrderByIdDesc(userId).size();
        if (skillCount >= 3) score += 15;
        else if (skillCount > 0) score += 10;
        if (!projectRepository.findByUserIdOrderByIdDesc(userId).isEmpty()) score += 15;
        if (!experienceRepository.findByUserIdOrderByIsCurrentDescIdDesc(userId).isEmpty()) score += 10;
        if (!certificationRepository.findByUserIdOrderByIdDesc(userId).isEmpty()) score += 5;

        int bounded = Math.min(100, score);
        profile.setProfileCompletion(bounded);
        userProfileRepository.save(profile);
        return bounded;
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));
    }

    private UserProfile getOrCreateProfile(User user) {
        return userProfileRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    UserProfile profile = new UserProfile();
                    profile.setUser(user);
                    profile.setFullName(user.getFullName());
                    profile.setEmail(user.getEmail());
                    profile.setProfileCompletion(10);
                    return userProfileRepository.save(profile);
                });
    }

    private void verifyOwnership(Long ownerId, Long currentUserId) {
        if (!ownerId.equals(currentUserId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You do not have permission to modify this record.");
        }
    }

    private void applyEducation(Education edu, EducationDto dto) {
        edu.setInstitution(dto.getInstitution().trim());
        edu.setDegree(dto.getDegree().trim());
        edu.setFieldOfStudy(trimOrNull(dto.getFieldOfStudy()));
        edu.setStartYear(trimOrNull(dto.getStartYear()));
        edu.setEndYear(trimOrNull(dto.getEndYear()));
        edu.setGrade(trimOrNull(dto.getGrade()));
        edu.setDescription(trimOrNull(dto.getDescription()));
    }

    private void applyProject(Project p, ProjectDto dto) {
        p.setTitle(dto.getTitle().trim());
        p.setTechStack(trimOrNull(dto.getTechStack()));
        p.setRoleTitle(trimOrNull(dto.getRoleTitle()));
        p.setProjectUrl(trimOrNull(dto.getProjectUrl()));
        p.setRepoUrl(trimOrNull(dto.getRepoUrl()));
        p.setStartDate(trimOrNull(dto.getStartDate()));
        p.setEndDate(trimOrNull(dto.getEndDate()));
        p.setDescription(trimOrNull(dto.getDescription()));
        p.setHighlights(trimOrNull(dto.getHighlights()));
    }

    private void applyCertification(Certification c, CertificationDto dto) {
        c.setName(dto.getName().trim());
        c.setIssuingOrganization(dto.getIssuingOrganization().trim());
        c.setIssueDate(trimOrNull(dto.getIssueDate()));
        c.setExpiryDate(trimOrNull(dto.getExpiryDate()));
        c.setCredentialId(trimOrNull(dto.getCredentialId()));
        c.setCredentialUrl(trimOrNull(dto.getCredentialUrl()));
    }

    private void applyExperience(Experience e, ExperienceDto dto) {
        e.setType(hasText(dto.getType()) ? dto.getType().trim().toUpperCase() : "WORK");
        e.setCompany(dto.getCompany().trim());
        e.setJobTitle(dto.getJobTitle().trim());
        e.setLocation(trimOrNull(dto.getLocation()));
        e.setStartDate(trimOrNull(dto.getStartDate()));
        e.setEndDate(dto.isCurrent() ? "Present" : trimOrNull(dto.getEndDate()));
        e.setCurrent(dto.isCurrent());
        e.setDescription(trimOrNull(dto.getDescription()));
    }

    private BasicProfileDto toBasicDto(UserProfile p) {
        BasicProfileDto dto = new BasicProfileDto();
        dto.setFullName(p.getFullName());
        dto.setEmail(p.getEmail());
        dto.setPhone(p.getPhone());
        dto.setLocation(p.getLocation());
        dto.setLinkedinUrl(p.getLinkedinUrl());
        dto.setGithubUrl(p.getGithubUrl());
        dto.setPortfolioUrl(p.getPortfolioUrl());
        dto.setHeadline(p.getHeadline());
        dto.setCareerObjective(p.getCareerObjective());
        dto.setTargetJobRole(p.getTargetJobRole());
        dto.setExperienceLevel(p.getExperienceLevel());
        dto.setSoftSkills(p.getSoftSkills());
        dto.setAchievements(p.getAchievements());
        dto.setCareerInterests(p.getCareerInterests());
        dto.setProfileCompletion(p.getProfileCompletion());
        return dto;
    }

    private EducationDto toEducationDto(Education e) {
        EducationDto dto = new EducationDto();
        dto.setId(e.getId());
        dto.setInstitution(e.getInstitution());
        dto.setDegree(e.getDegree());
        dto.setFieldOfStudy(e.getFieldOfStudy());
        dto.setStartYear(e.getStartYear());
        dto.setEndYear(e.getEndYear());
        dto.setGrade(e.getGrade());
        dto.setDescription(e.getDescription());
        return dto;
    }

    private UserSkillDto toUserSkillDto(UserSkill us) {
        UserSkillDto dto = new UserSkillDto();
        dto.setId(us.getId());
        dto.setSkillId(us.getSkill().getId());
        dto.setName(us.getSkill().getName());
        dto.setCategory(us.getSkill().getCategory());
        dto.setProficiency(us.getProficiency());
        dto.setYearsOfExperience(us.getYearsOfExperience());
        return dto;
    }

    private ProjectDto toProjectDto(Project p) {
        ProjectDto dto = new ProjectDto();
        dto.setId(p.getId());
        dto.setTitle(p.getTitle());
        dto.setTechStack(p.getTechStack());
        dto.setRoleTitle(p.getRoleTitle());
        dto.setProjectUrl(p.getProjectUrl());
        dto.setRepoUrl(p.getRepoUrl());
        dto.setStartDate(p.getStartDate());
        dto.setEndDate(p.getEndDate());
        dto.setDescription(p.getDescription());
        dto.setHighlights(p.getHighlights());
        return dto;
    }

    private CertificationDto toCertificationDto(Certification c) {
        CertificationDto dto = new CertificationDto();
        dto.setId(c.getId());
        dto.setName(c.getName());
        dto.setIssuingOrganization(c.getIssuingOrganization());
        dto.setIssueDate(c.getIssueDate());
        dto.setExpiryDate(c.getExpiryDate());
        dto.setCredentialId(c.getCredentialId());
        dto.setCredentialUrl(c.getCredentialUrl());
        return dto;
    }

    private ExperienceDto toExperienceDto(Experience e) {
        ExperienceDto dto = new ExperienceDto();
        dto.setId(e.getId());
        dto.setType(e.getType());
        dto.setCompany(e.getCompany());
        dto.setJobTitle(e.getJobTitle());
        dto.setLocation(e.getLocation());
        dto.setStartDate(e.getStartDate());
        dto.setEndDate(e.getEndDate());
        dto.setCurrent(e.isCurrent());
        dto.setDescription(e.getDescription());
        return dto;
    }

    private boolean hasText(String s) {
        return s != null && !s.isBlank();
    }

    private String trimOrNull(String s) {
        return hasText(s) ? s.trim() : null;
    }
}
