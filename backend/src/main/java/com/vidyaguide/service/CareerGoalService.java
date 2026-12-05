package com.vidyaguide.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vidyaguide.dto.career.CareerGoalDto;
import com.vidyaguide.dto.career.SkillGapResultDto;
import com.vidyaguide.entity.*;
import com.vidyaguide.exception.ApiException;
import com.vidyaguide.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CareerGoalService {

    private final CareerGoalRepository careerGoalRepository;
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final UserSkillRepository userSkillRepository;
    private final ProjectRepository projectRepository;
    private final ExperienceRepository experienceRepository;
    private final EducationRepository educationRepository;
    private final GeminiService geminiService;
    private final ProgressLogService progressLogService;
    private final ObjectMapper objectMapper;

    public CareerGoalService(CareerGoalRepository careerGoalRepository,
                             UserRepository userRepository,
                             UserProfileRepository userProfileRepository,
                             UserSkillRepository userSkillRepository,
                             ProjectRepository projectRepository,
                             ExperienceRepository experienceRepository,
                             EducationRepository educationRepository,
                             GeminiService geminiService,
                             ProgressLogService progressLogService,
                             ObjectMapper objectMapper) {
        this.careerGoalRepository = careerGoalRepository;
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
        this.userSkillRepository = userSkillRepository;
        this.projectRepository = projectRepository;
        this.experienceRepository = experienceRepository;
        this.educationRepository = educationRepository;
        this.geminiService = geminiService;
        this.progressLogService = progressLogService;
        this.objectMapper = objectMapper;
    }

    public List<CareerGoalDto> listGoals(Long userId) {
        return careerGoalRepository.findByUserIdOrderByIsActiveDescUpdatedAtDesc(userId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public CareerGoalDto createOrSetGoal(Long userId, CareerGoalDto dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));

        // Deactivate previous active goals when setting a new active goal
        List<CareerGoal> existing = careerGoalRepository.findByUserIdOrderByIsActiveDescUpdatedAtDesc(userId);
        for (CareerGoal g : existing) {
            if (g.isActive()) {
                g.setActive(false);
                careerGoalRepository.save(g);
            }
        }

        CareerGoal goal = new CareerGoal();
        goal.setUser(user);
        goal.setTargetRole(dto.getTargetRole().trim());
        goal.setCustom(dto.isCustom());
        goal.setCurrentLevel(dto.getCurrentLevel() != null && !dto.getCurrentLevel().isBlank()
                ? dto.getCurrentLevel().trim().toUpperCase() : "FRESHER");
        goal.setTimelineMonths(dto.getTimelineMonths() != null ? dto.getTimelineMonths() : 6);
        goal.setMotivation(dto.getMotivation());
        goal.setActive(true);
        goal = careerGoalRepository.save(goal);

        syncProfileTargetRole(userId, goal.getTargetRole());
        progressLogService.log(user, "GOAL_SET", "Set Career Goal: " + goal.getTargetRole(),
                "Timeline: " + goal.getTimelineMonths() + " months", null);
        return toDto(goal);
    }

    @Transactional
    public CareerGoalDto activateGoal(Long userId, Long goalId) {
        CareerGoal target = getOwnedGoal(userId, goalId);
        List<CareerGoal> all = careerGoalRepository.findByUserIdOrderByIsActiveDescUpdatedAtDesc(userId);
        for (CareerGoal g : all) {
            g.setActive(g.getId().equals(goalId));
            careerGoalRepository.save(g);
        }
        syncProfileTargetRole(userId, target.getTargetRole());
        return toDto(target);
    }

    @Transactional
    public void deleteGoal(Long userId, Long goalId) {
        CareerGoal goal = getOwnedGoal(userId, goalId);
        careerGoalRepository.delete(goal);
    }

    @Transactional
    public CareerGoalDto analyzeSkillGap(Long userId, Long goalId) {
        CareerGoal goal = goalId != null
                ? getOwnedGoal(userId, goalId)
                : careerGoalRepository.findFirstByUserIdAndIsActiveTrueOrderByUpdatedAtDesc(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Please set an active career goal first."));

        User user = goal.getUser();
        UserProfile profile = userProfileRepository.findByUserId(userId).orElse(null);
        List<UserSkill> userSkills = userSkillRepository.findByUserIdOrderByIdDesc(userId);
        List<Project> projects = projectRepository.findByUserIdOrderByIdDesc(userId);
        List<Experience> experiences = experienceRepository.findByUserIdOrderByIsCurrentDescIdDesc(userId);
        List<Education> educations = educationRepository.findByUserIdOrderByEndYearDescIdDesc(userId);

        String currentSkillsText = userSkills.isEmpty()
                ? "None listed yet"
                : userSkills.stream()
                .map(us -> us.getSkill().getName() + " (" + us.getProficiency() + ", " + us.getYearsOfExperience() + " yrs)")
                .reduce((a, b) -> a + "; " + b).orElse("");

        String projectsText = projects.isEmpty()
                ? "None"
                : projects.stream().map(p -> p.getTitle() + " [" + p.getTechStack() + "]").reduce((a, b) -> a + "; " + b).orElse("");

        String expText = experiences.isEmpty()
                ? "None"
                : experiences.stream().map(e -> e.getJobTitle() + " at " + e.getCompany() + " (" + e.getType() + ")").reduce((a, b) -> a + "; " + b).orElse("");

        String eduText = educations.isEmpty()
                ? "Not specified"
                : educations.stream().map(ed -> ed.getDegree() + " in " + ed.getFieldOfStudy()).reduce((a, b) -> a + "; " + b).orElse("");

        String systemPrompt = """
                You are an expert technical career strategist and hiring bar assessor.
                Compare the candidate's current skills and background against real industry expectations for the target job role.
                Classify every skill strictly as BEGINNER, INTERMEDIATE, or ADVANCED.
                Recommend the exact learning order (1, 2, 3...) and suggest concrete practical projects for each missing skill.
                Return ONLY valid JSON matching the exact schema requested.
                """;

        String userPrompt = """
                Target Job Role: %s
                Candidate Experience Level: %s
                Education: %s
                Current Technical Skills: %s
                Projects: %s
                Experience/Internships: %s
                Soft Skills: %s

                Return strictly JSON:
                {
                  "targetRole": "%s",
                  "readinessScore": 58,
                  "summary": "2-3 sentence skill gap assessment",
                  "matchedSkills": [
                    {"name": "Java", "userLevel": "INTERMEDIATE", "requiredLevel": "ADVANCED", "notes": "Solid foundation; deepen concurrency & JVM tuning"}
                  ],
                  "missingSkills": [
                    {
                      "name": "Docker",
                      "level": "INTERMEDIATE",
                      "importance": "Why Docker is essential for this role",
                      "learnOrder": 1,
                      "practicalProjects": ["Containerize a Spring Boot + MySQL app with Docker Compose"]
                    }
                  ],
                  "categoryBreakdown": [
                    {"category": "Core Languages", "userCoverage": 75, "requiredLevel": 90},
                    {"category": "Frameworks", "userCoverage": 60, "requiredLevel": 85},
                    {"category": "Databases", "userCoverage": 50, "requiredLevel": 80},
                    {"category": "Cloud & DevOps", "userCoverage": 20, "requiredLevel": 70},
                    {"category": "System Design & Testing", "userCoverage": 30, "requiredLevel": 75}
                  ]
                }
                """.formatted(
                goal.getTargetRole(),
                goal.getCurrentLevel(),
                eduText,
                currentSkillsText,
                projectsText,
                expText,
                profile != null ? String.valueOf(profile.getSoftSkills()) : "None",
                goal.getTargetRole()
        );

        JsonNode ai = geminiService.generateJson(systemPrompt, userPrompt);
        try {
            SkillGapResultDto result = objectMapper.treeToValue(ai, SkillGapResultDto.class);
            if (result.getTargetRole() == null || result.getTargetRole().isBlank()) {
                result.setTargetRole(goal.getTargetRole());
            }
            goal.setSkillGapJson(objectMapper.writeValueAsString(result));
            goal = careerGoalRepository.save(goal);

            progressLogService.log(user, "SKILL_GAP_ANALYZED", "Skill Gap Analysis: " + goal.getTargetRole(),
                    "Readiness Score: " + result.getReadinessScore() + "%", result.getReadinessScore());
            return toDto(goal);
        } catch (Exception ex) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "Failed to parse skill gap analysis: " + ex.getMessage());
        }
    }

    private void syncProfileTargetRole(Long userId, String targetRole) {
        userProfileRepository.findByUserId(userId).ifPresent(profile -> {
            profile.setTargetJobRole(targetRole);
            userProfileRepository.save(profile);
        });
    }

    private CareerGoal getOwnedGoal(Long userId, Long goalId) {
        CareerGoal goal = careerGoalRepository.findById(goalId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Career goal not found."));
        if (!goal.getUser().getId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You do not have permission to access this career goal.");
        }
        return goal;
    }

    public CareerGoalDto toDto(CareerGoal g) {
        CareerGoalDto dto = new CareerGoalDto();
        dto.setId(g.getId());
        dto.setTargetRole(g.getTargetRole());
        dto.setCustom(g.isCustom());
        dto.setCurrentLevel(g.getCurrentLevel());
        dto.setTimelineMonths(g.getTimelineMonths());
        dto.setMotivation(g.getMotivation());
        dto.setActive(g.isActive());
        dto.setCreatedAt(g.getCreatedAt());
        dto.setUpdatedAt(g.getUpdatedAt());
        if (g.getSkillGapJson() != null && !g.getSkillGapJson().isBlank()) {
            try {
                dto.setSkillGap(objectMapper.readValue(g.getSkillGapJson(), SkillGapResultDto.class));
            } catch (Exception ignored) {
            }
        }
        return dto;
    }
}
