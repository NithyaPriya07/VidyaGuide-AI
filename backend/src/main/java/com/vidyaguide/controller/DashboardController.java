package com.vidyaguide.controller;

import com.vidyaguide.dto.ApiResponse;
import com.vidyaguide.dto.dashboard.DashboardDto;
import com.vidyaguide.security.SecurityUtils;
import com.vidyaguide.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<DashboardDto>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.ok("Dashboard data loaded",
                dashboardService.getDashboard(SecurityUtils.getCurrentUserId())));
    }
}
