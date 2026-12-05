package com.vidyaguide.dto.auth;

public class UserDto {
    private Long id;
    private String fullName;
    private String email;
    private String role;
    private Integer profileCompletion;
    private String targetJobRole;

    public UserDto() {}

    public UserDto(Long id, String fullName, String email, String role, Integer profileCompletion, String targetJobRole) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.profileCompletion = profileCompletion;
        this.targetJobRole = targetJobRole;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Integer getProfileCompletion() { return profileCompletion; }
    public void setProfileCompletion(Integer profileCompletion) { this.profileCompletion = profileCompletion; }

    public String getTargetJobRole() { return targetJobRole; }
    public void setTargetJobRole(String targetJobRole) { this.targetJobRole = targetJobRole; }
}
