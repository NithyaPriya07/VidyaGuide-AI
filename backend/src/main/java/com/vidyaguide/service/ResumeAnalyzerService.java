package com.vidyaguide.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vidyaguide.dto.analyzer.ResumeAnalysisDto;
import com.vidyaguide.entity.ResumeAnalysis;
import com.vidyaguide.entity.User;
import com.vidyaguide.entity.UserProfile;
import com.vidyaguide.exception.ApiException;
import com.vidyaguide.repository.ResumeAnalysisRepository;
import com.vidyaguide.repository.UserProfileRepository;
import com.vidyaguide.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.List;

@Service
public class ResumeAnalyzerService {

    private final PdfExtractionService pdfExtractionService;
    private final GeminiService geminiService;
    private final ResumeAnalysisRepository analysisRepository;
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final ProgressLogService progressLogService;
    private final ObjectMapper objectMapper;

    public ResumeAnalyzerService(PdfExtractionService pdfExtractionService,
                                 GeminiService geminiService,
                                 ResumeAnalysisRepository analysisRepository,
                                 UserRepository userRepository,
                                 UserProfileRepository userProfileRepository,
                                 ProgressLogService progressLogService,
                                 ObjectMapper objectMapper) {
        this.pdfExtractionService = pdfExtractionService;
        this.geminiService = geminiService;
        this.analysisRepository = analysisRepository;
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
        this.progressLogService = progressLogService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public ResumeAnalysisDto analyzeUploadedResume(Long userId, MultipartFile file, String requestedTargetRole) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));
        UserProfile profile = userProfileRepository.findByUserId(userId).orElse(null);

        String targetRole = (requestedTargetRole != null && !requestedTargetRole.isBlank())
                ? requestedTargetRole.trim()
                : (profile != null && profile.getTargetJobRole() != null ? profile.getTargetJobRole() : "Software Engineer");

        String extractedText = pdfExtractionService.extractTextFromPdf(file);

        String systemPrompt = """
                You are an expert technical recruiter, ATS specialist, and career coach.
                Analyze the candidate's extracted resume text strictly and objectively for the target job role.
                CRITICAL RULES:
                1. Never invent experience, skills, metrics, companies, or degrees that are not present in the resume text.
                2. For improvedBullets, rewrite existing bullets from the resume to be clearer and stronger without fabricating new accomplishments; use placeholders like [X%] only if suggesting where the candidate could add their own real metric.
                3. Provide a transparent overallScore (0-100) backed by scoringCriteria summing up to 100 across 5 criteria (each maxScore: 20).
                Return ONLY valid JSON matching the exact schema requested.
                """;

        String userPrompt = """
                Target Job Role: %s

                Extracted Resume Text:
                \"\"\"
                %s
                \"\"\"

                Return JSON with this exact structure:
                {
                  "overallScore": 75,
                  "summary": "2-3 sentence executive assessment",
                  "scoringCriteria": [
                    {"criterion": "ATS Structure & Formatting", "score": 16, "maxScore": 20, "notes": "..."},
                    {"criterion": "Technical Skills Alignment", "score": 15, "maxScore": 20, "notes": "..."},
                    {"criterion": "Project & Experience Impact", "score": 14, "maxScore": 20, "notes": "..."},
                    {"criterion": "Clarity & Action Verbs", "score": 15, "maxScore": 20, "notes": "..."},
                    {"criterion": "Section Completeness", "score": 15, "maxScore": 20, "notes": "..."}
                  ],
                  "strengths": ["..."],
                  "weaknesses": ["..."],
                  "missingSections": ["..."],
                  "technicalSkillsEval": "Paragraph evaluating technical skills depth and breadth",
                  "projectEval": "Paragraph evaluating project descriptions and impact",
                  "jobRelevanceEval": "Paragraph analyzing relevance to %s",
                  "recommendations": ["..."],
                  "improvedBullets": [
                    {"original": "...", "improved": "...", "reason": "..."}
                  ]
                }
                """.formatted(targetRole, extractedText, targetRole);

        JsonNode ai = geminiService.generateJson(systemPrompt, userPrompt);

        ResumeAnalysis entity = new ResumeAnalysis();
        entity.setUser(user);
        entity.setFileName(file.getOriginalFilename() != null ? file.getOriginalFilename() : "resume.pdf");
        entity.setTargetJobRole(targetRole);
        entity.setExtractedText(extractedText);
        entity.setOverallScore(Math.max(0, Math.min(100, ai.path("overallScore").asInt(0))));
        entity.setScoringCriteriaJson(writeJson(ai.path("scoringCriteria")));
        entity.setStrengthsJson(writeJson(ai.path("strengths")));
        entity.setWeaknessesJson(writeJson(ai.path("weaknesses")));
        entity.setMissingSectionsJson(writeJson(ai.path("missingSections")));
        entity.setTechnicalSkillsEval(ai.path("technicalSkillsEval").asText(""));
        entity.setProjectEval(ai.path("projectEval").asText(""));
        entity.setJobRelevanceEval(ai.path("jobRelevanceEval").asText(""));
        entity.setRecommendationsJson(writeJson(ai.path("recommendations")));
        entity.setImprovedBulletsJson(writeJson(ai.path("improvedBullets")));
        entity.setRawAnalysisSummary(ai.path("summary").asText(""));

        entity = analysisRepository.save(entity);
        progressLogService.log(user, "RESUME_ANALYZED", "Analyzed Resume: " + entity.getFileName(),
                "Target Role: " + targetRole + " | Score: " + entity.getOverallScore() + "/100", entity.getOverallScore());

        return toDto(entity);
    }

    public List<ResumeAnalysisDto> listHistory(Long userId) {
        return analysisRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    public ResumeAnalysisDto getById(Long userId, Long id) {
        ResumeAnalysis analysis = analysisRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Analysis report not found."));
        if (!analysis.getUser().getId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You do not have permission to view this report.");
        }
        return toDto(analysis);
    }

    @Transactional
    public void deleteAnalysis(Long userId, Long id) {
        ResumeAnalysis analysis = analysisRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Analysis report not found."));
        if (!analysis.getUser().getId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You do not have permission to delete this report.");
        }
        analysisRepository.delete(analysis);
    }

    private String writeJson(JsonNode node) {
        try {
            return objectMapper.writeValueAsString(node.isMissingNode() ? Collections.emptyList() : node);
        } catch (Exception e) {
            return "[]";
        }
    }

    private <T> List<T> readList(String json, TypeReference<List<T>> typeRef) {
        try {
            if (json == null || json.isBlank()) return Collections.emptyList();
            return objectMapper.readValue(json, typeRef);
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public ResumeAnalysisDto toDto(ResumeAnalysis entity) {
        ResumeAnalysisDto dto = new ResumeAnalysisDto();
        dto.setId(entity.getId());
        dto.setFileName(entity.getFileName());
        dto.setTargetJobRole(entity.getTargetJobRole());
        dto.setOverallScore(entity.getOverallScore());
        dto.setScoringCriteria(readList(entity.getScoringCriteriaJson(), new TypeReference<>() {}));
        dto.setStrengths(readList(entity.getStrengthsJson(), new TypeReference<>() {}));
        dto.setWeaknesses(readList(entity.getWeaknessesJson(), new TypeReference<>() {}));
        dto.setMissingSections(readList(entity.getMissingSectionsJson(), new TypeReference<>() {}));
        dto.setTechnicalSkillsEval(entity.getTechnicalSkillsEval());
        dto.setProjectEval(entity.getProjectEval());
        dto.setJobRelevanceEval(entity.getJobRelevanceEval());
        dto.setRecommendations(readList(entity.getRecommendationsJson(), new TypeReference<>() {}));
        dto.setImprovedBullets(readList(entity.getImprovedBulletsJson(), new TypeReference<>() {}));
        dto.setSummary(entity.getRawAnalysisSummary());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
}
