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
        String normalizedIncoming = normalizeText(extractedText);

        // If the exact same resume text and target role were already analyzed by this user,
        // return consistent deterministic results matching the original analysis.
        ResumeAnalysis matchingPrevious = analysisRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .filter(prev -> targetRole.equalsIgnoreCase(prev.getTargetJobRole())
                        && normalizedIncoming.equals(normalizeText(prev.getExtractedText())))
                .findFirst()
                .orElse(null);

        if (matchingPrevious != null) {
            ResumeAnalysis copy = new ResumeAnalysis();
            copy.setUser(user);
            copy.setFileName(file.getOriginalFilename() != null ? file.getOriginalFilename() : "resume.pdf");
            copy.setTargetJobRole(targetRole);
            copy.setExtractedText(extractedText);
            copy.setOverallScore(matchingPrevious.getOverallScore());
            copy.setScoringCriteriaJson(matchingPrevious.getScoringCriteriaJson());
            copy.setStrengthsJson(matchingPrevious.getStrengthsJson());
            copy.setWeaknessesJson(matchingPrevious.getWeaknessesJson());
            copy.setMissingSectionsJson(matchingPrevious.getMissingSectionsJson());
            copy.setTechnicalSkillsEval(matchingPrevious.getTechnicalSkillsEval());
            copy.setProjectEval(matchingPrevious.getProjectEval());
            copy.setJobRelevanceEval(matchingPrevious.getJobRelevanceEval());
            copy.setRecommendationsJson(matchingPrevious.getRecommendationsJson());
            copy.setImprovedBulletsJson(matchingPrevious.getImprovedBulletsJson());
            copy.setRawAnalysisSummary(matchingPrevious.getRawAnalysisSummary());
            copy = analysisRepository.save(copy);

            progressLogService.log(user, "RESUME_ANALYZED", "Analyzed Resume: " + copy.getFileName(),
                    "Target Role: " + targetRole + " | Score: " + copy.getOverallScore() + "/100", copy.getOverallScore());
            return toDto(copy);
        }

        String systemPrompt = """
                You are a strict, objective ATS (Applicant Tracking System) engine and senior technical recruiter.
                Evaluate the resume strictly against the target job role using the full 0-20 scoring scale per criterion.
                DO NOT default to average scores like 75 or 15/20 — differentiate sharply between weak, average, and strong resumes:
                - 0-5 / 20: Missing, severely lacking, or irrelevant to the target role.
                - 6-10 / 20: Basic/sparse content, lacks metrics, weak role alignment, or missing key sections.
                - 11-15 / 20: Solid structure and relevant skills/projects, with room for stronger impact or depth.
                - 16-20 / 20: Exceptional ATS formatting, strong target-role keyword match, and quantified results.
                CRITICAL RULES:
                1. Never invent experience, skills, metrics, companies, or degrees that are not present in the resume text.
                2. For improvedBullets, rewrite existing bullets from the resume to be clearer and stronger without fabricating new accomplishments; use placeholders like [X%] only if suggesting where the candidate could add their own real metric.
                3. Score each of the 5 criteria independently out of 20 based ONLY on actual evidence in the resume text.
                Return ONLY valid JSON matching the exact schema requested.
                """;

        String userPrompt = """
                Target Job Role: %s

                Extracted Resume Text:
                \"\"\"
                %s
                \"\"\"

                Return JSON with this exact structure (replace placeholders with actual integer scores 0-20 and real evaluations):
                {
                  "summary": "2-3 sentence objective executive assessment",
                  "scoringCriteria": [
                    {"criterion": "ATS Structure & Formatting", "score": <int 0-20>, "maxScore": 20, "notes": "Evaluate headings, contact info, readability, ATS parseability"},
                    {"criterion": "Technical Skills Alignment", "score": <int 0-20>, "maxScore": 20, "notes": "Evaluate exact technical skill match and depth for %s"},
                    {"criterion": "Project & Experience Impact", "score": <int 0-20>, "maxScore": 20, "notes": "Evaluate real technical depth, ownership, and quantified outcomes"},
                    {"criterion": "Clarity & Action Verbs", "score": <int 0-20>, "maxScore": 20, "notes": "Evaluate concise bullet phrasing and strong action verbs"},
                    {"criterion": "Section Completeness", "score": <int 0-20>, "maxScore": 20, "notes": "Evaluate presence of Contact, Summary, Skills, Projects, Experience, Education"}
                  ],
                  "strengths": ["specific strength from resume"],
                  "weaknesses": ["specific weakness or gap from resume"],
                  "missingSections": ["missing standard ATS section if any"],
                  "technicalSkillsEval": "Paragraph evaluating technical skills depth and breadth against %s",
                  "projectEval": "Paragraph evaluating project descriptions and impact",
                  "jobRelevanceEval": "Paragraph analyzing relevance to %s",
                  "recommendations": ["actionable recommendation"],
                  "improvedBullets": [
                    {"original": "exact bullet from resume", "improved": "stronger truth-preserving rewrite", "reason": "why this improves ATS/recruiter clarity"}
                  ]
                }
                """.formatted(targetRole, extractedText, targetRole, targetRole, targetRole);

        JsonNode ai = geminiService.generateJson(systemPrompt, userPrompt);

        int computedScore = 0;
        JsonNode criteriaNode = ai.path("scoringCriteria");
        if (criteriaNode.isArray() && !criteriaNode.isEmpty()) {
            for (JsonNode c : criteriaNode) {
                int s = Math.max(0, Math.min(20, c.path("score").asInt(0)));
                computedScore += s;
            }
        } else {
            computedScore = Math.max(0, Math.min(100, ai.path("overallScore").asInt(0)));
        }

        ResumeAnalysis entity = new ResumeAnalysis();
        entity.setUser(user);
        entity.setFileName(file.getOriginalFilename() != null ? file.getOriginalFilename() : "resume.pdf");
        entity.setTargetJobRole(targetRole);
        entity.setExtractedText(extractedText);
        entity.setOverallScore(Math.max(0, Math.min(100, computedScore)));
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

    private String normalizeText(String text) {
        if (text == null) return "";
        return text.replaceAll("\\s+", " ").trim().toLowerCase();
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
