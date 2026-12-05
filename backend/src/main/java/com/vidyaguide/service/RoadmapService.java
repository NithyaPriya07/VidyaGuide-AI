package com.vidyaguide.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vidyaguide.dto.roadmap.CareerRoadmapDto;
import com.vidyaguide.dto.roadmap.RoadmapMilestoneDto;
import com.vidyaguide.entity.*;
import com.vidyaguide.exception.ApiException;
import com.vidyaguide.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

@Service
public class RoadmapService {

    private static final Set<String> VALID_STATUSES = Set.of("PENDING", "IN_PROGRESS", "COMPLETED");

    private final CareerRoadmapRepository roadmapRepository;
    private final RoadmapMilestoneRepository milestoneRepository;
    private final CareerGoalRepository careerGoalRepository;
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final UserSkillRepository userSkillRepository;
    private final EducationRepository educationRepository;
    private final ProjectRepository projectRepository;
    private final ExperienceRepository experienceRepository;
    private final GeminiService geminiService;
    private final ProgressLogService progressLogService;
    private final ObjectMapper objectMapper;

    public RoadmapService(CareerRoadmapRepository roadmapRepository,
                          RoadmapMilestoneRepository milestoneRepository,
                          CareerGoalRepository careerGoalRepository,
                          UserRepository userRepository,
                          UserProfileRepository userProfileRepository,
                          UserSkillRepository userSkillRepository,
                          EducationRepository educationRepository,
                          ProjectRepository projectRepository,
                          ExperienceRepository experienceRepository,
                          GeminiService geminiService,
                          ProgressLogService progressLogService,
                          ObjectMapper objectMapper) {
        this.roadmapRepository = roadmapRepository;
        this.milestoneRepository = milestoneRepository;
        this.careerGoalRepository = careerGoalRepository;
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
        this.userSkillRepository = userSkillRepository;
        this.educationRepository = educationRepository;
        this.projectRepository = projectRepository;
        this.experienceRepository = experienceRepository;
        this.geminiService = geminiService;
        this.progressLogService = progressLogService;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public List<CareerRoadmapDto> listRoadmaps(Long userId) {
        return roadmapRepository.findByUserIdOrderByIsActiveDescUpdatedAtDesc(userId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public CareerRoadmapDto generateRoadmap(Long userId, Long goalId, String customTargetRole) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));
        UserProfile profile = userProfileRepository.findByUserId(userId).orElse(null);

        CareerGoal goal = goalId != null
                ? careerGoalRepository.findById(goalId).filter(g -> g.getUser().getId().equals(userId)).orElse(null)
                : careerGoalRepository.findFirstByUserIdAndIsActiveTrueOrderByUpdatedAtDesc(userId).orElse(null);

        String targetRole = (customTargetRole != null && !customTargetRole.isBlank())
                ? customTargetRole.trim()
                : (goal != null ? goal.getTargetRole()
                : (profile != null && profile.getTargetJobRole() != null ? profile.getTargetJobRole() : "Full Stack Developer"));

        String skillsSummary = userSkillRepository.findByUserIdOrderByIdDesc(userId).stream()
                .map(us -> us.getSkill().getName() + " (" + us.getProficiency() + ")")
                .reduce((a, b) -> a + ", " + b).orElse("None specified");

        String eduSummary = educationRepository.findByUserIdOrderByEndYearDescIdDesc(userId).stream()
                .map(e -> e.getDegree() + " in " + e.getFieldOfStudy())
                .reduce((a, b) -> a + "; " + b).orElse("Not specified");

        String projSummary = projectRepository.findByUserIdOrderByIdDesc(userId).stream()
                .map(p -> p.getTitle() + " [" + p.getTechStack() + "]")
                .reduce((a, b) -> a + "; " + b).orElse("None");

        String expLevel = profile != null && profile.getExperienceLevel() != null ? profile.getExperienceLevel() : "FRESHER";
        int timelineMonths = goal != null && goal.getTimelineMonths() != null ? goal.getTimelineMonths() : 4;
        String missingSkillsHint = goal != null && goal.getSkillGapJson() != null ? goal.getSkillGapJson() : "Not pre-analyzed";

        String systemPrompt = """
                You are an elite AI Career Mentor and curriculum architect.
                Build an actionable, phased, weekly career roadmap tailored specifically to the candidate's current skills, education, projects, experience level, and missing skills.
                Include 3 to 4 structured learning phases and 6 to 10 concrete weekly milestones.
                Return ONLY valid JSON matching the exact schema requested.
                """;

        String userPrompt = """
                Target Job Role: %s
                Experience Level: %s
                Timeline: %d months
                Education: %s
                Current Skills: %s
                Existing Projects: %s
                Skill Gap Context: %s

                Return strictly JSON:
                {
                  "title": "Personalized Roadmap to %s",
                  "estimatedDuration": "12-16 Weeks",
                  "summary": "2-3 sentence tailored roadmap overview",
                  "expectedOutcomes": ["Outcome 1", "Outcome 2", "Outcome 3"],
                  "interviewPrep": ["System design & core topic prep 1", "Behavioral STAR prep 2"],
                  "codingPractice": ["Practice plan 1", "Practice plan 2"],
                  "milestones": [
                    {
                      "phaseNumber": 1,
                      "phaseTitle": "Phase 1: Core Foundations",
                      "weekLabel": "Weeks 1-2",
                      "title": "Milestone title",
                      "description": "What to learn and master",
                      "technologies": ["Tech1", "Tech2"],
                      "practicalProject": "Hands-on mini project",
                      "codingPractice": "Specific coding problems/drills",
                      "interviewFocus": "Key interview questions for this stage",
                      "expectedOutcome": "Measurable result after completing milestone"
                    }
                  ]
                }
                """.formatted(targetRole, expLevel, timelineMonths, eduSummary, skillsSummary, projSummary, missingSkillsHint, targetRole);

        JsonNode ai = geminiService.generateJson(systemPrompt, userPrompt);

        // Deactivate previous active roadmaps
        for (CareerRoadmap r : roadmapRepository.findByUserIdOrderByIsActiveDescUpdatedAtDesc(userId)) {
            if (r.isActive()) {
                r.setActive(false);
                roadmapRepository.save(r);
            }
        }

        CareerRoadmap roadmap = new CareerRoadmap();
        roadmap.setUser(user);
        roadmap.setCareerGoal(goal);
        roadmap.setTargetRole(targetRole);
        roadmap.setTitle(ai.path("title").asText(targetRole + " Career Roadmap"));
        roadmap.setEstimatedDuration(ai.path("estimatedDuration").asText("12 Weeks"));
        roadmap.setSummary(ai.path("summary").asText(""));
        roadmap.setExpectedOutcomesJson(writeJson(ai.path("expectedOutcomes")));
        roadmap.setInterviewPrepJson(writeJson(ai.path("interviewPrep")));
        roadmap.setCodingPracticeJson(writeJson(ai.path("codingPractice")));
        roadmap.setCompletionPercentage(0);
        roadmap.setActive(true);

        List<RoadmapMilestone> milestoneEntities = new ArrayList<>();
        JsonNode milestonesNode = ai.path("milestones");
        int order = 1;
        if (milestonesNode.isArray()) {
            for (JsonNode m : milestonesNode) {
                RoadmapMilestone entity = new RoadmapMilestone();
                entity.setRoadmap(roadmap);
                entity.setPhaseNumber(m.path("phaseNumber").asInt(1));
                entity.setPhaseTitle(m.path("phaseTitle").asText("Phase " + entity.getPhaseNumber()));
                entity.setWeekLabel(m.path("weekLabel").asText("Week " + order));
                entity.setTitle(m.path("title").asText("Milestone " + order));
                entity.setDescription(m.path("description").asText(""));
                entity.setTechnologiesJson(writeJson(m.path("technologies")));
                entity.setPracticalProject(m.path("practicalProject").asText(""));
                entity.setCodingPractice(m.path("codingPractice").asText(""));
                entity.setInterviewFocus(m.path("interviewFocus").asText(""));
                entity.setExpectedOutcome(m.path("expectedOutcome").asText(""));
                entity.setStatus("PENDING");
                entity.setSortOrder(order++);
                milestoneEntities.add(entity);
            }
        }
        roadmap.setMilestones(milestoneEntities);
        roadmap = roadmapRepository.save(roadmap);

        progressLogService.log(user, "ROADMAP_GENERATED", "Generated Career Roadmap: " + roadmap.getTargetRole(),
                milestoneEntities.size() + " milestones created", 0);
        return toDto(roadmap);
    }

    @Transactional
    public CareerRoadmapDto updateMilestoneStatus(Long userId, Long milestoneId, String newStatus) {
        String normalized = newStatus != null ? newStatus.trim().toUpperCase() : "";
        if (!VALID_STATUSES.contains(normalized)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid milestone status. Must be PENDING, IN_PROGRESS, or COMPLETED.");
        }

        RoadmapMilestone milestone = milestoneRepository.findById(milestoneId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Milestone not found."));
        CareerRoadmap roadmap = milestone.getRoadmap();
        if (!roadmap.getUser().getId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You do not have permission to update this milestone.");
        }

        milestone.setStatus(normalized);
        milestone.setCompletedAt("COMPLETED".equals(normalized) ? Instant.now() : null);
        milestoneRepository.save(milestone);

        int total = roadmap.getMilestones().size();
        long completedCount = roadmap.getMilestones().stream().filter(m -> "COMPLETED".equals(m.getStatus())).count();
        int pct = total == 0 ? 0 : (int) Math.round((completedCount * 100.0) / total);
        roadmap.setCompletionPercentage(pct);
        roadmapRepository.save(roadmap);

        progressLogService.log(roadmap.getUser(), "MILESTONE_UPDATED",
                milestone.getTitle() + " → " + normalized,
                "Roadmap progress: " + pct + "%", pct);

        return toDto(roadmap);
    }

    @Transactional
    public void deleteRoadmap(Long userId, Long roadmapId) {
        CareerRoadmap roadmap = roadmapRepository.findById(roadmapId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Roadmap not found."));
        if (!roadmap.getUser().getId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You do not have permission to delete this roadmap.");
        }
        roadmapRepository.delete(roadmap);
    }

    public CareerRoadmapDto toDto(CareerRoadmap r) {
        CareerRoadmapDto dto = new CareerRoadmapDto();
        dto.setId(r.getId());
        dto.setCareerGoalId(r.getCareerGoal() != null ? r.getCareerGoal().getId() : null);
        dto.setTitle(r.getTitle());
        dto.setTargetRole(r.getTargetRole());
        dto.setEstimatedDuration(r.getEstimatedDuration());
        dto.setSummary(r.getSummary());
        dto.setExpectedOutcomes(readStringList(r.getExpectedOutcomesJson()));
        dto.setInterviewPrep(readStringList(r.getInterviewPrepJson()));
        dto.setCodingPractice(readStringList(r.getCodingPracticeJson()));
        dto.setCompletionPercentage(r.getCompletionPercentage());
        dto.setActive(r.isActive());
        dto.setCreatedAt(r.getCreatedAt());
        dto.setUpdatedAt(r.getUpdatedAt());
        dto.setMilestones(r.getMilestones().stream().map(this::toMilestoneDto).toList());
        return dto;
    }

    private RoadmapMilestoneDto toMilestoneDto(RoadmapMilestone m) {
        RoadmapMilestoneDto dto = new RoadmapMilestoneDto();
        dto.setId(m.getId());
        dto.setPhaseNumber(m.getPhaseNumber());
        dto.setPhaseTitle(m.getPhaseTitle());
        dto.setWeekLabel(m.getWeekLabel());
        dto.setTitle(m.getTitle());
        dto.setDescription(m.getDescription());
        dto.setTechnologies(readStringList(m.getTechnologiesJson()));
        dto.setPracticalProject(m.getPracticalProject());
        dto.setCodingPractice(m.getCodingPractice());
        dto.setInterviewFocus(m.getInterviewFocus());
        dto.setExpectedOutcome(m.getExpectedOutcome());
        dto.setStatus(m.getStatus());
        dto.setSortOrder(m.getSortOrder());
        dto.setCompletedAt(m.getCompletedAt());
        return dto;
    }

    private String writeJson(JsonNode node) {
        try {
            return objectMapper.writeValueAsString(node.isMissingNode() ? Collections.emptyList() : node);
        } catch (Exception e) {
            return "[]";
        }
    }

    private List<String> readStringList(String json) {
        try {
            if (json == null || json.isBlank()) return Collections.emptyList();
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
