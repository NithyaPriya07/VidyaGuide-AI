package com.vidyaguide.dto.profile;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

public class UserSkillDto {
    private Long id;
    private Long skillId;

    @NotBlank(message = "Skill name is required")
    private String name;

    private String category;
    private String proficiency;
    private BigDecimal yearsOfExperience;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getSkillId() { return skillId; }
    public void setSkillId(Long skillId) { this.skillId = skillId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getProficiency() { return proficiency; }
    public void setProficiency(String proficiency) { this.proficiency = proficiency; }

    public BigDecimal getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(BigDecimal yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }
}
