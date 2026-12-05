package com.vidyaguide.controller;

import com.vidyaguide.dto.ApiResponse;
import com.vidyaguide.dto.profile.*;
import com.vidyaguide.entity.Skill;
import com.vidyaguide.security.SecurityUtils;
import com.vidyaguide.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<ProfileOverviewDto>> getFullProfile() {
        ProfileOverviewDto profile = profileService.getFullProfile(SecurityUtils.getCurrentUserId());
        return ResponseEntity.ok(ApiResponse.ok("Profile loaded successfully", profile));
    }

    @PutMapping("/basic")
    public ResponseEntity<ApiResponse<BasicProfileDto>> updateBasicProfile(@RequestBody BasicProfileDto dto) {
        BasicProfileDto updated = profileService.updateBasicProfile(SecurityUtils.getCurrentUserId(), dto);
        return ResponseEntity.ok(ApiResponse.ok("Basic profile updated", updated));
    }

    @GetMapping("/skills/catalog")
    public ResponseEntity<ApiResponse<List<Skill>>> getSkillCatalog() {
        return ResponseEntity.ok(ApiResponse.ok("Skills catalog loaded", profileService.getSkillCatalog()));
    }

    @PostMapping("/skills")
    public ResponseEntity<ApiResponse<UserSkillDto>> addSkill(@Valid @RequestBody UserSkillDto dto) {
        UserSkillDto saved = profileService.addOrUpdateSkill(SecurityUtils.getCurrentUserId(), dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Skill saved", saved));
    }

    @DeleteMapping("/skills/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteSkill(@PathVariable Long id) {
        profileService.deleteUserSkill(SecurityUtils.getCurrentUserId(), id);
        return ResponseEntity.ok(ApiResponse.ok("Skill removed", null));
    }

    @PostMapping("/education")
    public ResponseEntity<ApiResponse<EducationDto>> addEducation(@Valid @RequestBody EducationDto dto) {
        EducationDto saved = profileService.addEducation(SecurityUtils.getCurrentUserId(), dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Education added", saved));
    }

    @PutMapping("/education/{id}")
    public ResponseEntity<ApiResponse<EducationDto>> updateEducation(@PathVariable Long id, @Valid @RequestBody EducationDto dto) {
        return ResponseEntity.ok(ApiResponse.ok("Education updated", profileService.updateEducation(SecurityUtils.getCurrentUserId(), id, dto)));
    }

    @DeleteMapping("/education/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteEducation(@PathVariable Long id) {
        profileService.deleteEducation(SecurityUtils.getCurrentUserId(), id);
        return ResponseEntity.ok(ApiResponse.ok("Education deleted", null));
    }

    @PostMapping("/projects")
    public ResponseEntity<ApiResponse<ProjectDto>> addProject(@Valid @RequestBody ProjectDto dto) {
        ProjectDto saved = profileService.addProject(SecurityUtils.getCurrentUserId(), dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Project added", saved));
    }

    @PutMapping("/projects/{id}")
    public ResponseEntity<ApiResponse<ProjectDto>> updateProject(@PathVariable Long id, @Valid @RequestBody ProjectDto dto) {
        return ResponseEntity.ok(ApiResponse.ok("Project updated", profileService.updateProject(SecurityUtils.getCurrentUserId(), id, dto)));
    }

    @DeleteMapping("/projects/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProject(@PathVariable Long id) {
        profileService.deleteProject(SecurityUtils.getCurrentUserId(), id);
        return ResponseEntity.ok(ApiResponse.ok("Project deleted", null));
    }

    @PostMapping("/certifications")
    public ResponseEntity<ApiResponse<CertificationDto>> addCertification(@Valid @RequestBody CertificationDto dto) {
        CertificationDto saved = profileService.addCertification(SecurityUtils.getCurrentUserId(), dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Certification added", saved));
    }

    @PutMapping("/certifications/{id}")
    public ResponseEntity<ApiResponse<CertificationDto>> updateCertification(@PathVariable Long id, @Valid @RequestBody CertificationDto dto) {
        return ResponseEntity.ok(ApiResponse.ok("Certification updated", profileService.updateCertification(SecurityUtils.getCurrentUserId(), id, dto)));
    }

    @DeleteMapping("/certifications/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCertification(@PathVariable Long id) {
        profileService.deleteCertification(SecurityUtils.getCurrentUserId(), id);
        return ResponseEntity.ok(ApiResponse.ok("Certification deleted", null));
    }

    @PostMapping("/experience")
    public ResponseEntity<ApiResponse<ExperienceDto>> addExperience(@Valid @RequestBody ExperienceDto dto) {
        ExperienceDto saved = profileService.addExperience(SecurityUtils.getCurrentUserId(), dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Experience added", saved));
    }

    @PutMapping("/experience/{id}")
    public ResponseEntity<ApiResponse<ExperienceDto>> updateExperience(@PathVariable Long id, @Valid @RequestBody ExperienceDto dto) {
        return ResponseEntity.ok(ApiResponse.ok("Experience updated", profileService.updateExperience(SecurityUtils.getCurrentUserId(), id, dto)));
    }

    @DeleteMapping("/experience/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteExperience(@PathVariable Long id) {
        profileService.deleteExperience(SecurityUtils.getCurrentUserId(), id);
        return ResponseEntity.ok(ApiResponse.ok("Experience deleted", null));
    }
}
