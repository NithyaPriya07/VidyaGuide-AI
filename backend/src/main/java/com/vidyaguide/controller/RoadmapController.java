package com.vidyaguide.controller;

import com.vidyaguide.dto.ApiResponse;
import com.vidyaguide.dto.roadmap.CareerRoadmapDto;
import com.vidyaguide.security.SecurityUtils;
import com.vidyaguide.service.RoadmapService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/roadmaps")
public class RoadmapController {

    private final RoadmapService roadmapService;

    public RoadmapController(RoadmapService roadmapService) {
        this.roadmapService = roadmapService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CareerRoadmapDto>>> listRoadmaps() {
        return ResponseEntity.ok(ApiResponse.ok("Roadmaps retrieved",
                roadmapService.listRoadmaps(SecurityUtils.getCurrentUserId())));
    }

    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<CareerRoadmapDto>> generateRoadmap(
            @RequestBody(required = false) Map<String, Object> body) {
        Long goalId = body != null && body.get("goalId") != null
                ? Long.valueOf(String.valueOf(body.get("goalId"))) : null;
        String targetRole = body != null && body.get("targetRole") != null
                ? String.valueOf(body.get("targetRole")) : null;

        CareerRoadmapDto created = roadmapService.generateRoadmap(SecurityUtils.getCurrentUserId(), goalId, targetRole);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Career roadmap generated", created));
    }

    @PatchMapping("/milestones/{milestoneId}/status")
    public ResponseEntity<ApiResponse<CareerRoadmapDto>> updateMilestoneStatus(
            @PathVariable Long milestoneId,
            @RequestBody Map<String, String> body) {
        CareerRoadmapDto updated = roadmapService.updateMilestoneStatus(
                SecurityUtils.getCurrentUserId(), milestoneId, body.get("status"));
        return ResponseEntity.ok(ApiResponse.ok("Milestone status updated", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteRoadmap(@PathVariable Long id) {
        roadmapService.deleteRoadmap(SecurityUtils.getCurrentUserId(), id);
        return ResponseEntity.ok(ApiResponse.ok("Roadmap deleted", null));
    }
}
