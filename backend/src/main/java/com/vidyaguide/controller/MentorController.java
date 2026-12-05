package com.vidyaguide.controller;

import com.vidyaguide.dto.ApiResponse;
import com.vidyaguide.dto.mentor.ChatMessageDto;
import com.vidyaguide.security.SecurityUtils;
import com.vidyaguide.service.MentorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mentor")
public class MentorController {

    private final MentorService mentorService;

    public MentorController(MentorService mentorService) {
        this.mentorService = mentorService;
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<ChatMessageDto>>> getHistory(
            @RequestParam(defaultValue = "default") String sessionId) {
        return ResponseEntity.ok(ApiResponse.ok("Chat history retrieved",
                mentorService.getHistory(SecurityUtils.getCurrentUserId(), sessionId)));
    }

    @PostMapping("/chat")
    public ResponseEntity<ApiResponse<ChatMessageDto>> sendMessage(@Valid @RequestBody ChatMessageDto request) {
        ChatMessageDto reply = mentorService.askMentor(SecurityUtils.getCurrentUserId(), request);
        return ResponseEntity.ok(ApiResponse.ok("Mentor response generated", reply));
    }

    @DeleteMapping("/history")
    public ResponseEntity<ApiResponse<Void>> clearHistory(
            @RequestParam(defaultValue = "default") String sessionId) {
        mentorService.clearSession(SecurityUtils.getCurrentUserId(), sessionId);
        return ResponseEntity.ok(ApiResponse.ok("Chat session cleared", null));
    }
}
