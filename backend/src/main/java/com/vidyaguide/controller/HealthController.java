package com.vidyaguide.controller;

import com.vidyaguide.dto.ApiResponse;
import com.vidyaguide.dto.HealthResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final JdbcTemplate jdbcTemplate;

    @Value("${app.gemini.api-key:}")
    private String geminiApiKey;

    public HealthController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<HealthResponse>> checkHealth() {
        String dbStatus = "DOWN";
        String dbName = "unknown";
        try {
            Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            if (result != null && result == 1) {
                dbStatus = "CONNECTED";
                dbName = jdbcTemplate.queryForObject("SELECT DATABASE()", String.class);
            }
        } catch (Exception ex) {
            dbStatus = "ERROR: " + ex.getMessage();
        }

        boolean geminiReady = geminiApiKey != null && !geminiApiKey.isBlank();
        HealthResponse health = new HealthResponse(
                "VidyaGuide AI",
                "UP",
                dbStatus,
                dbName,
                geminiReady
        );
        return ResponseEntity.ok(ApiResponse.ok("Backend health check successful", health));
    }
}
