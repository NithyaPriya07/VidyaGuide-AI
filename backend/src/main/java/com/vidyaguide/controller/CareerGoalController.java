package com.vidyaguide.controller;

import com.vidyaguide.dto.ApiResponse;
import com.vidyaguide.dto.career.CareerGoalDto;
import com.vidyaguide.security.SecurityUtils;
import com.vidyaguide.service.CareerGoalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/career-goals")
public class CareerGoalController {

    private final CareerGoalService careerGoalService;

    public CareerGoalController(CareerGoalService careerGoalService) {
        this.careerGoalService = careerGoalService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CareerGoalDto>>> listGoals() {
        return ResponseEntity.ok(ApiResponse.ok("Career goals retrieved",
                careerGoalService.listGoals(SecurityUtils.getCurrentUserId())));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CareerGoalDto>> createGoal(@Valid @RequestBody CareerGoalDto dto) {
        CareerGoalDto created = careerGoalService.createOrSetGoal(SecurityUtils.getCurrentUserId(), dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Career goal set", created));
    }

    @PutMapping("/{id}/activate")
    public ResponseEntity<ApiResponse<CareerGoalDto>> activateGoal(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Career goal activated",
                careerGoalService.activateGoal(SecurityUtils.getCurrentUserId(), id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteGoal(@PathVariable Long id) {
        careerGoalService.deleteGoal(SecurityUtils.getCurrentUserId(), id);
        return ResponseEntity.ok(ApiResponse.ok("Career goal deleted", null));
    }

    @PostMapping("/analyze-skill-gap")
    public ResponseEntity<ApiResponse<CareerGoalDto>> analyzeSkillGap(@RequestParam(required = false) Long goalId) {
        CareerGoalDto result = careerGoalService.analyzeSkillGap(SecurityUtils.getCurrentUserId(), goalId);
        return ResponseEntity.ok(ApiResponse.ok("Skill gap analysis completed", result));
    }
}
