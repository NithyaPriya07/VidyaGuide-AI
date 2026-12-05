package com.vidyaguide.dto.profile;

import jakarta.validation.constraints.NotBlank;

public class ExperienceDto {
    private Long id;
    private String type;

    @NotBlank(message = "Company or organization is required")
    private String company;

    @NotBlank(message = "Job title or role is required")
    private String jobTitle;

    private String location;
    private String startDate;
    private String endDate;
    private boolean current;
    private String description;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }

    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }

    public boolean isCurrent() { return current; }
    public void setCurrent(boolean current) { this.current = current; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
