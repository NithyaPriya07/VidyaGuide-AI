package com.vidyaguide.controller;

import com.vidyaguide.dto.ApiResponse;
import com.vidyaguide.dto.resume.GenerateResumeRequest;
import com.vidyaguide.dto.resume.ResumeDto;
import com.vidyaguide.security.SecurityUtils;
import com.vidyaguide.service.ResumeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ResumeDto>>> listResumes() {
        return ResponseEntity.ok(ApiResponse.ok("Resumes retrieved", resumeService.listResumes(SecurityUtils.getCurrentUserId())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ResumeDto>> getResume(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Resume retrieved", resumeService.getResume(SecurityUtils.getCurrentUserId(), id)));
    }

    @PostMapping("/generate-from-profile")
    public ResponseEntity<ApiResponse<ResumeDto>> generateFromProfile(@RequestBody(required = false) GenerateResumeRequest request) {
        GenerateResumeRequest req = request != null ? request : new GenerateResumeRequest();
        ResumeDto created = resumeService.generateFromProfile(SecurityUtils.getCurrentUserId(), req);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Resume generated from profile", created));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ResumeDto>> createResume(@Valid @RequestBody ResumeDto dto) {
        ResumeDto created = resumeService.saveOrUpdateResume(SecurityUtils.getCurrentUserId(), null, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Resume created", created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ResumeDto>> updateResume(@PathVariable Long id, @Valid @RequestBody ResumeDto dto) {
        ResumeDto updated = resumeService.saveOrUpdateResume(SecurityUtils.getCurrentUserId(), id, dto);
        return ResponseEntity.ok(ApiResponse.ok("Resume updated", updated));
    }

    @PostMapping("/{id}/ai-polish")
    public ResponseEntity<ApiResponse<ResumeDto>> polishWithAi(@PathVariable Long id) {
        ResumeDto polished = resumeService.aiPolishResume(SecurityUtils.getCurrentUserId(), id);
        return ResponseEntity.ok(ApiResponse.ok("Resume polished with Gemini AI", polished));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteResume(@PathVariable Long id) {
        resumeService.deleteResume(SecurityUtils.getCurrentUserId(), id);
        return ResponseEntity.ok(ApiResponse.ok("Resume deleted", null));
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) {
        ResumeDto resume = resumeService.getResume(SecurityUtils.getCurrentUserId(), id);
        byte[] pdfBytes = resumeService.exportPdf(SecurityUtils.getCurrentUserId(), id);
        String filename = resume.getTitle().replaceAll("[^a-zA-Z0-9\\-_]", "_") + ".pdf";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}
