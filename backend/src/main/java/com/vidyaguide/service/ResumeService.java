package com.vidyaguide.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vidyaguide.dto.resume.GenerateResumeRequest;
import com.vidyaguide.dto.resume.ResumeContentDto;
import com.vidyaguide.dto.resume.ResumeDto;
import com.vidyaguide.entity.*;
import com.vidyaguide.exception.ApiException;
import com.vidyaguide.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final EducationRepository educationRepository;
    private final UserSkillRepository userSkillRepository;
    private final ProjectRepository projectRepository;
    private final CertificationRepository certificationRepository;
    private final ExperienceRepository experienceRepository;
    private final ResumePdfService resumePdfService;
    private final GeminiService geminiService;
    private final ProgressLogService progressLogService;
    private final ObjectMapper objectMapper;

    public ResumeService(ResumeRepository resumeRepository,
                         UserRepository userRepository,
                         UserProfileRepository userProfileRepository,
                         EducationRepository educationRepository,
                         UserSkillRepository userSkillRepository,
                         ProjectRepository projectRepository,
                         CertificationRepository certificationRepository,
                         ExperienceRepository experienceRepository,
                         ResumePdfService resumePdfService,
                         GeminiService geminiService,
                         ProgressLogService progressLogService,
                         ObjectMapper objectMapper) {
        this.resumeRepository = resumeRepository;
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
        this.educationRepository = educationRepository;
        this.userSkillRepository = userSkillRepository;
        this.projectRepository = projectRepository;
        this.certificationRepository = certificationRepository;
        this.experienceRepository = experienceRepository;
        this.resumePdfService = resumePdfService;
        this.geminiService = geminiService;
        this.progressLogService = progressLogService;
        this.objectMapper = objectMapper;
    }

    public List<ResumeDto> listResumes(Long userId) {
        return resumeRepository.findByUserIdOrderByUpdatedAtDesc(userId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    public ResumeDto getResume(Long userId, Long resumeId) {
        Resume resume = getOwnedResume(userId, resumeId);
        return toDto(resume);
    }

    @Transactional
    public ResumeDto generateFromProfile(Long userId, GenerateResumeRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));
        UserProfile profile = userProfileRepository.findByUserId(userId).orElse(null);

        String targetRole = hasText(request.getTargetRole())
                ? request.getTargetRole().trim()
                : (profile != null && hasText(profile.getTargetJobRole()) ? profile.getTargetJobRole() : "Software Engineer");

        ResumeContentDto content = buildContentFromProfile(user, profile, targetRole);

        if (request.isEnhanceWithAi()) {
            polishSummaryWithGemini(content, targetRole);
        }

        Resume resume = new Resume();
        resume.setUser(user);
        resume.setTitle(hasText(request.getTitle()) ? request.getTitle().trim() : targetRole + " Resume");
        resume.setTemplateName(hasText(request.getTemplateName()) ? request.getTemplateName().trim().toUpperCase() : "EXECUTIVE_NAVY");
        resume.setTargetRole(targetRole);
        resume.setSummary(content.getSummary());
        resume.setContentJson(serializeContent(content));
        resume.setPrimary(resumeRepository.findByUserIdOrderByUpdatedAtDesc(userId).isEmpty());
        resume = resumeRepository.save(resume);

        progressLogService.log(user, "RESUME_CREATED", "Generated Resume", resume.getTitle() + " (" + resume.getTemplateName() + ")", null);
        return toDto(resume);
    }

    @Transactional
    public ResumeDto saveOrUpdateResume(Long userId, Long resumeId, ResumeDto dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));

        Resume resume = resumeId != null ? getOwnedResume(userId, resumeId) : new Resume();
        resume.setUser(user);
        resume.setTitle(dto.getTitle().trim());
        resume.setTemplateName(hasText(dto.getTemplateName()) ? dto.getTemplateName().trim().toUpperCase() : "EXECUTIVE_NAVY");
        resume.setTargetRole(dto.getTargetRole());
        ResumeContentDto content = dto.getContent() != null ? dto.getContent() : new ResumeContentDto();
        resume.setSummary(hasText(dto.getSummary()) ? dto.getSummary() : content.getSummary());
        resume.setContentJson(serializeContent(content));
        resume.setPrimary(dto.isPrimary());
        resume = resumeRepository.save(resume);

        progressLogService.log(user, "RESUME_CREATED", resumeId != null ? "Updated Resume" : "Created Resume", resume.getTitle(), null);
        return toDto(resume);
    }

    @Transactional
    public ResumeDto aiPolishResume(Long userId, Long resumeId) {
        Resume resume = getOwnedResume(userId, resumeId);
        ResumeContentDto content = deserializeContent(resume.getContentJson());
        String targetRole = hasText(resume.getTargetRole()) ? resume.getTargetRole() : "Software Engineer";
        polishSummaryWithGemini(content, targetRole);
        resume.setSummary(content.getSummary());
        resume.setContentJson(serializeContent(content));
        resume = resumeRepository.save(resume);
        return toDto(resume);
    }

    @Transactional
    public void deleteResume(Long userId, Long resumeId) {
        Resume resume = getOwnedResume(userId, resumeId);
        resumeRepository.delete(resume);
    }

    public byte[] exportPdf(Long userId, Long resumeId) {
        Resume resume = getOwnedResume(userId, resumeId);
        ResumeContentDto content = deserializeContent(resume.getContentJson());
        return resumePdfService.generatePdf(resume, content);
    }

    private ResumeContentDto buildContentFromProfile(User user, UserProfile profile, String targetRole) {
        ResumeContentDto content = new ResumeContentDto();
        content.setFullName(profile != null && hasText(profile.getFullName()) ? profile.getFullName() : user.getFullName());
        content.setEmail(profile != null && hasText(profile.getEmail()) ? profile.getEmail() : user.getEmail());
        if (profile != null) {
            content.setPhone(profile.getPhone());
            content.setLocation(profile.getLocation());
            content.setLinkedinUrl(profile.getLinkedinUrl());
            content.setGithubUrl(profile.getGithubUrl());
            content.setPortfolioUrl(profile.getPortfolioUrl());
            content.setHeadline(hasText(profile.getHeadline()) ? profile.getHeadline() : targetRole);
            content.setSummary(hasText(profile.getCareerObjective())
                    ? profile.getCareerObjective()
                    : "Motivated " + targetRole + " focused on building reliable, scalable software solutions.");
            content.setAchievements(profile.getAchievements());
            if (hasText(profile.getSoftSkills())) {
                content.setSoftSkills(Arrays.stream(profile.getSoftSkills().split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .toList());
            }
        } else {
            content.setHeadline(targetRole);
            content.setSummary("Motivated " + targetRole + " focused on building reliable, scalable software solutions.");
        }

        List<String> skills = userSkillRepository.findByUserIdOrderByIdDesc(user.getId())
                .stream()
                .map(us -> us.getSkill().getName())
                .toList();
        content.setTechnicalSkills(skills);

        content.setExperience(experienceRepository.findByUserIdOrderByIsCurrentDescIdDesc(user.getId())
                .stream()
                .map(e -> {
                    ResumeContentDto.ResumeExperienceItem item = new ResumeContentDto.ResumeExperienceItem();
                    item.setJobTitle(e.getJobTitle());
                    item.setCompany(e.getCompany());
                    item.setLocation(e.getLocation());
                    item.setType(e.getType());
                    item.setDuration(joinDates(e.getStartDate(), e.isCurrent() ? "Present" : e.getEndDate()));
                    item.setDescription(e.getDescription());
                    return item;
                }).toList());

        content.setProjects(projectRepository.findByUserIdOrderByIdDesc(user.getId())
                .stream()
                .map(p -> {
                    ResumeContentDto.ResumeProjectItem item = new ResumeContentDto.ResumeProjectItem();
                    item.setTitle(p.getTitle());
                    item.setTechStack(p.getTechStack());
                    item.setDescription(p.getDescription());
                    item.setHighlights(p.getHighlights());
                    item.setLink(hasText(p.getRepoUrl()) ? p.getRepoUrl() : p.getProjectUrl());
                    return item;
                }).toList());

        content.setEducation(educationRepository.findByUserIdOrderByEndYearDescIdDesc(user.getId())
                .stream()
                .map(edu -> {
                    ResumeContentDto.ResumeEducationItem item = new ResumeContentDto.ResumeEducationItem();
                    item.setDegree(edu.getDegree() + (hasText(edu.getFieldOfStudy()) ? " in " + edu.getFieldOfStudy() : ""));
                    item.setInstitution(edu.getInstitution());
                    item.setDuration(joinDates(edu.getStartYear(), edu.getEndYear()));
                    item.setGrade(edu.getGrade());
                    return item;
                }).toList());

        content.setCertifications(certificationRepository.findByUserIdOrderByIdDesc(user.getId())
                .stream()
                .map(c -> {
                    ResumeContentDto.ResumeCertificationItem item = new ResumeContentDto.ResumeCertificationItem();
                    item.setName(c.getName());
                    item.setIssuer(c.getIssuingOrganization());
                    item.setIssueDate(c.getIssueDate());
                    return item;
                }).toList());

        return content;
    }

    private void polishSummaryWithGemini(ResumeContentDto content, String targetRole) {
        String systemPrompt = "You are an expert ATS resume writer. Improve the resume summary concisely without inventing any fake experience or skills. Return JSON with key: summary.";
        String userPrompt = "Target role: " + targetRole
                + "\nCurrent summary: " + content.getSummary()
                + "\nSkills: " + String.join(", ", content.getTechnicalSkills())
                + "\nReturn strictly JSON: {\"summary\": \"...\"}";
        JsonNode result = geminiService.generateJson(systemPrompt, userPrompt);
        String improved = result.path("summary").asText();
        if (hasText(improved)) {
            content.setSummary(improved.trim());
        }
    }

    private Resume getOwnedResume(Long userId, Long resumeId) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Resume not found."));
        if (!resume.getUser().getId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You do not have permission to access this resume.");
        }
        return resume;
    }

    private String serializeContent(ResumeContentDto content) {
        try {
            return objectMapper.writeValueAsString(content);
        } catch (Exception ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to serialize resume content.");
        }
    }

    private ResumeContentDto deserializeContent(String json) {
        try {
            return objectMapper.readValue(json, ResumeContentDto.class);
        } catch (Exception ex) {
            return new ResumeContentDto();
        }
    }

    private ResumeDto toDto(Resume r) {
        ResumeDto dto = new ResumeDto();
        dto.setId(r.getId());
        dto.setTitle(r.getTitle());
        dto.setTemplateName(r.getTemplateName());
        dto.setTargetRole(r.getTargetRole());
        dto.setSummary(r.getSummary());
        dto.setContent(deserializeContent(r.getContentJson()));
        dto.setPrimary(r.isPrimary());
        dto.setCreatedAt(r.getCreatedAt());
        dto.setUpdatedAt(r.getUpdatedAt());
        return dto;
    }

    private String joinDates(String start, String end) {
        if (hasText(start) && hasText(end)) return start + " – " + end;
        if (hasText(start)) return start;
        if (hasText(end)) return end;
        return "";
    }

    private boolean hasText(String s) {
        return s != null && !s.isBlank();
    }
}
