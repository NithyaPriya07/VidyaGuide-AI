package com.vidyaguide.controller;

import com.vidyaguide.dto.ApiResponse;
import com.vidyaguide.dto.analyzer.ResumeAnalysisDto;
import com.vidyaguide.security.SecurityUtils;
import com.vidyaguide.service.ResumeAnalyzerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/resume-analyzer")
public class ResumeAnalyzerController {

    private final ResumeAnalyzerService analyzerService;

    public ResumeAnalyzerController(ResumeAnalyzerService analyzerService) {
        this.analyzerService = analyzerService;
    }

    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ResumeAnalysisDto>> analyzePdf(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "targetRole", required = false) String targetRole) {
        ResumeAnalysisDto dto = analyzerService.analyzeUploadedResume(SecurityUtils.getCurrentUserId(), file, targetRole);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Resume analyzed successfully", dto));
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<ResumeAnalysisDto>>> getHistory() {
        return ResponseEntity.ok(ApiResponse.ok("Analysis history retrieved",
                analyzerService.listHistory(SecurityUtils.getCurrentUserId())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ResumeAnalysisDto>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Analysis report retrieved",
                analyzerService.getById(SecurityUtils.getCurrentUserId(), id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        analyzerService.deleteAnalysis(SecurityUtils.getCurrentUserId(), id);
        return ResponseEntity.ok(ApiResponse.ok("Analysis report deleted", null));
    }
}
