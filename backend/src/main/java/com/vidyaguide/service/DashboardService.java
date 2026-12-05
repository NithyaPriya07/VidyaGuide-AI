package com.vidyaguide.service;

import com.vidyaguide.dto.analyzer.ResumeAnalysisDto;
import com.vidyaguide.dto.career.CareerGoalDto;
import com.vidyaguide.dto.dashboard.DashboardDto;
import com.vidyaguide.dto.roadmap.CareerRoadmapDto;
import com.vidyaguide.dto.roadmap.RoadmapMilestoneDto;
import com.vidyaguide.entity.*;
import com.vidyaguide.exception.ApiException;
import com.vidyaguide.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final UserSkillRepository userSkillRepository;
    private final ResumeRepository resumeRepository;
    private final ResumeAnalysisRepository analysisRepository;
    private final CareerGoalRepository careerGoalRepository;
    private final CareerRoadmapRepository roadmapRepository;
    private final ProgressRecordRepository progressRecordRepository;
    private final ResumeAnalyzerService analyzerService;
    private final CareerGoalService careerGoalService;
    private final RoadmapService roadmapService;

    public DashboardService(UserRepository userRepository,
                            UserProfileRepository userProfileRepository,
                            UserSkillRepository userSkillRepository,
                            ResumeRepository resumeRepository,
                            ResumeAnalysisRepository analysisRepository,
                            CareerGoalRepository careerGoalRepository,
                            CareerRoadmapRepository roadmapRepository,
                            ProgressRecordRepository progressRecordRepository,
                            ResumeAnalyzerService analyzerService,
                            CareerGoalService careerGoalService,
                            RoadmapService roadmapService) {
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
        this.userSkillRepository = userSkillRepository;
        this.resumeRepository = resumeRepository;
        this.analysisRepository = analysisRepository;
        this.careerGoalRepository = careerGoalRepository;
        this.roadmapRepository = roadmapRepository;
        this.progressRecordRepository = progressRecordRepository;
        this.analyzerService = analyzerService;
        this.careerGoalService = careerGoalService;
        this.roadmapService = roadmapService;
    }

    @Transactional(readOnly = true)
    public DashboardDto getDashboard(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));
        UserProfile profile = userProfileRepository.findByUserId(userId).orElse(null);
        List<UserSkill> userSkills = userSkillRepository.findByUserIdOrderByIdDesc(userId);
        List<Resume> resumes = resumeRepository.findByUserIdOrderByUpdatedAtDesc(userId);

        ResumeAnalysis latestAnalysis = analysisRepository.findTopByUserIdOrderByCreatedAtDesc(userId).orElse(null);
        ResumeAnalysisDto analysisDto = latestAnalysis != null ? analyzerService.toDto(latestAnalysis) : null;

        CareerGoal activeGoal = careerGoalRepository.findFirstByUserIdAndIsActiveTrueOrderByUpdatedAtDesc(userId).orElse(null);
        CareerGoalDto goalDto = activeGoal != null ? careerGoalService.toDto(activeGoal) : null;

        CareerRoadmap activeRoadmap = roadmapRepository.findFirstByUserIdAndIsActiveTrueOrderByUpdatedAtDesc(userId).orElse(null);
        CareerRoadmapDto roadmapDto = activeRoadmap != null ? roadmapService.toDto(activeRoadmap) : null;

        DashboardDto dto = new DashboardDto();
        dto.setFullName(user.getFullName());
        dto.setProfileCompletion(profile != null ? profile.getProfileCompletion() : 0);
        dto.setTargetCareer(
                goalDto != null ? goalDto.getTargetRole()
                        : (profile != null && profile.getTargetJobRole() != null ? profile.getTargetJobRole() : "Not Set")
        );
        dto.setLatestResumeScore(analysisDto != null ? analysisDto.getOverallScore() : null);
        dto.setSkillReadinessScore(goalDto != null && goalDto.getSkillGap() != null ? goalDto.getSkillGap().getReadinessScore() : null);
        dto.setRoadmapCompletionPercentage(roadmapDto != null ? roadmapDto.getCompletionPercentage() : 0);
        dto.setTotalResumes(resumes.size());
        dto.setTotalSkills(userSkills.size());

        dto.setStrengths(analysisDto != null && analysisDto.getStrengths() != null ? analysisDto.getStrengths() : Collections.emptyList());
        dto.setWeaknesses(analysisDto != null && analysisDto.getWeaknesses() != null ? analysisDto.getWeaknesses() : Collections.emptyList());
        dto.setMissingSkills(goalDto != null && goalDto.getSkillGap() != null && goalDto.getSkillGap().getMissingSkills() != null
                ? goalDto.getSkillGap().getMissingSkills()
                : Collections.emptyList());

        dto.setActiveRoadmap(roadmapDto);
        if (roadmapDto != null && roadmapDto.getMilestones() != null) {
            List<RoadmapMilestoneDto> weeklyGoals = roadmapDto.getMilestones().stream()
                    .filter(m -> !"COMPLETED".equals(m.getStatus()))
                    .limit(4)
                    .toList();
            dto.setWeeklyLearningGoals(weeklyGoals);

            long completed = roadmapDto.getMilestones().stream().filter(m -> "COMPLETED".equals(m.getStatus())).count();
            long inProgress = roadmapDto.getMilestones().stream().filter(m -> "IN_PROGRESS".equals(m.getStatus())).count();
            long pending = roadmapDto.getMilestones().stream().filter(m -> "PENDING".equals(m.getStatus())).count();
            dto.setMilestoneStats(List.of(
                    Map.of("name", "Completed", "value", completed),
                    Map.of("name", "In Progress", "value", inProgress),
                    Map.of("name", "Pending", "value", pending)
            ));
        } else {
            dto.setWeeklyLearningGoals(Collections.emptyList());
            dto.setMilestoneStats(List.of(
                    Map.of("name", "Completed", "value", 0),
                    Map.of("name", "In Progress", "value", 0),
                    Map.of("name", "Pending", "value", 0)
            ));
        }

        long beginner = userSkills.stream().filter(s -> "BEGINNER".equalsIgnoreCase(s.getProficiency())).count();
        long intermediate = userSkills.stream().filter(s -> "INTERMEDIATE".equalsIgnoreCase(s.getProficiency())).count();
        long advanced = userSkills.stream().filter(s -> "ADVANCED".equalsIgnoreCase(s.getProficiency())).count();
        dto.setSkillDistribution(List.of(
                Map.of("level", "Beginner", "count", beginner),
                Map.of("level", "Intermediate", "count", intermediate),
                Map.of("level", "Advanced", "count", advanced)
        ));

        List<DashboardDto.ActivityItem> activities = progressRecordRepository.findTop30ByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(pr -> {
                    DashboardDto.ActivityItem item = new DashboardDto.ActivityItem();
                    item.setId(pr.getId());
                    item.setActivityType(pr.getActivityType());
                    item.setTitle(pr.getTitle());
                    item.setDetails(pr.getDetails());
                    item.setMetricValue(pr.getMetricValue());
                    item.setCreatedAt(pr.getCreatedAt());
                    return item;
                }).toList();
        dto.setRecentActivities(activities);

        return dto;
    }
}
