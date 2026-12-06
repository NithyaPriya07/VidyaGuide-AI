package com.vidyaguide.service;

import com.vidyaguide.dto.mentor.ChatMessageDto;
import com.vidyaguide.entity.*;
import com.vidyaguide.exception.ApiException;
import com.vidyaguide.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MentorService {

    private final ChatHistoryRepository chatHistoryRepository;
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final UserSkillRepository userSkillRepository;
    private final ProjectRepository projectRepository;
    private final CareerGoalRepository careerGoalRepository;
    private final CareerRoadmapRepository roadmapRepository;
    private final ResumeAnalysisRepository analysisRepository;
    private final GeminiService geminiService;
    private final ProgressLogService progressLogService;

    public MentorService(ChatHistoryRepository chatHistoryRepository,
                         UserRepository userRepository,
                         UserProfileRepository userProfileRepository,
                         UserSkillRepository userSkillRepository,
                         ProjectRepository projectRepository,
                         CareerGoalRepository careerGoalRepository,
                         CareerRoadmapRepository roadmapRepository,
                         ResumeAnalysisRepository analysisRepository,
                         GeminiService geminiService,
                         ProgressLogService progressLogService) {
        this.chatHistoryRepository = chatHistoryRepository;
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
        this.userSkillRepository = userSkillRepository;
        this.projectRepository = projectRepository;
        this.careerGoalRepository = careerGoalRepository;
        this.roadmapRepository = roadmapRepository;
        this.analysisRepository = analysisRepository;
        this.geminiService = geminiService;
        this.progressLogService = progressLogService;
    }

    public List<ChatMessageDto> getHistory(Long userId, String sessionId) {
        String sid = (sessionId != null && !sessionId.isBlank()) ? sessionId.trim() : "default";
        return chatHistoryRepository.findByUserIdAndSessionIdOrderByCreatedAtAsc(userId, sid)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public void clearSession(Long userId, String sessionId) {
        String sid = (sessionId != null && !sessionId.isBlank()) ? sessionId.trim() : "default";
        chatHistoryRepository.deleteByUserIdAndSessionId(userId, sid);
    }

    @Transactional
    public ChatMessageDto askMentor(Long userId, ChatMessageDto request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));

        String sessionId = (request.getSessionId() != null && !request.getSessionId().isBlank())
                ? request.getSessionId().trim() : "default";
        String userText = request.getMessage().trim();

        String context = buildUserContext(user);
        List<ChatHistory> recentHistory = chatHistoryRepository.findByUserIdAndSessionIdOrderByCreatedAtAsc(userId, sessionId);
        int start = Math.max(0, recentHistory.size() - 8);
        StringBuilder transcript = new StringBuilder();
        for (int i = start; i < recentHistory.size(); i++) {
            ChatHistory h = recentHistory.get(i);
            transcript.append(h.getSender()).append(": ").append(h.getMessage()).append("\n");
        }

        String systemPrompt = """
                You are VidyaGuide AI, an encouraging, practical, senior AI Career Mentor.
                Personalize every answer using the candidate's real profile context below.
                Give clear, structured, actionable advice on career planning, resume improvements, technical skills, learning paths, portfolio projects, and interview preparation.
                Never invent fake credentials for the user. Keep responses concise, practical, and scannable (around 150-350 words with clear bullet points).

                CANDIDATE PROFILE CONTEXT:
                %s
                """.formatted(context);

        String prompt = (transcript.length() > 0 ? "Recent conversation:\n" + transcript + "\n" : "")
                + "User question: " + userText;

        String aiReply = geminiService.generateText(systemPrompt, prompt, false);

        ChatHistory userMsg = new ChatHistory();
        userMsg.setUser(user);
        userMsg.setSessionId(sessionId);
        userMsg.setSender("USER");
        userMsg.setMessage(userText);
        userMsg.setTopic(request.getTopic());
        chatHistoryRepository.save(userMsg);

        ChatHistory assistantMsg = new ChatHistory();
        assistantMsg.setUser(user);
        assistantMsg.setSessionId(sessionId);
        assistantMsg.setSender("ASSISTANT");
        assistantMsg.setMessage(aiReply);
        assistantMsg.setTopic(request.getTopic());
        assistantMsg = chatHistoryRepository.save(assistantMsg);

        progressLogService.log(user, "MENTOR_CHAT", "Consulted AI Career Mentor",
                userText.length() > 90 ? userText.substring(0, 90) + "..." : userText, null);

        return toDto(assistantMsg);
    }

    private String buildUserContext(User user) {
        UserProfile profile = userProfileRepository.findByUserId(user.getId()).orElse(null);
        String skills = userSkillRepository.findByUserIdOrderByIdDesc(user.getId()).stream()
                .map(us -> us.getSkill().getName() + " (" + us.getProficiency() + ")")
                .reduce((a, b) -> a + ", " + b).orElse("None listed");
        String projects = projectRepository.findByUserIdOrderByIdDesc(user.getId()).stream()
                .map(p -> p.getTitle() + " [" + p.getTechStack() + "]")
                .reduce((a, b) -> a + "; " + b).orElse("None");
        CareerGoal goal = careerGoalRepository.findFirstByUserIdAndIsActiveTrueOrderByUpdatedAtDesc(user.getId()).orElse(null);
        CareerRoadmap roadmap = roadmapRepository.findFirstByUserIdAndIsActiveTrueOrderByUpdatedAtDesc(user.getId()).orElse(null);
        ResumeAnalysis analysis = analysisRepository.findTopByUserIdOrderByCreatedAtDesc(user.getId()).orElse(null);

        return """
                Name: %s
                Experience Level: %s
                Target Career Goal: %s
                Career Objective: %s
                Skills: %s
                Projects: %s
                Latest Resume Score: %s
                Roadmap Progress: %s
                """.formatted(
                user.getFullName(),
                profile != null ? profile.getExperienceLevel() : "FRESHER",
                goal != null ? goal.getTargetRole() : (profile != null ? profile.getTargetJobRole() : "Not set"),
                profile != null ? profile.getCareerObjective() : "Not set",
                skills,
                projects,
                analysis != null ? analysis.getOverallScore() + "/100" : "No resume analyzed yet",
                roadmap != null ? roadmap.getTargetRole() + " (" + roadmap.getCompletionPercentage() + "% complete)" : "No roadmap yet"
        );
    }

    private ChatMessageDto toDto(ChatHistory c) {
        ChatMessageDto dto = new ChatMessageDto();
        dto.setId(c.getId());
        dto.setSessionId(c.getSessionId());
        dto.setSender(c.getSender());
        dto.setMessage(c.getMessage());
        dto.setTopic(c.getTopic());
        dto.setCreatedAt(c.getCreatedAt());
        return dto;
    }
}
