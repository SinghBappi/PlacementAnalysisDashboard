package com.nlogistic.model;

import java.io.Serializable;
import java.math.BigDecimal;

public class StudentSkill implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long studentId;
    private Integer skillId;
    private String skillName;
    private String category;
    private String proficiencyLevel; // BEGINNER, INTERMEDIATE, ADVANCED, EXPERT
    private BigDecimal yearsExperience;

    public StudentSkill() {}

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Integer getSkillId() { return skillId; }
    public void setSkillId(Integer skillId) { this.skillId = skillId; }

    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getProficiencyLevel() { return proficiencyLevel; }
    public void setProficiencyLevel(String proficiencyLevel) { this.proficiencyLevel = proficiencyLevel; }

    public BigDecimal getYearsExperience() { return yearsExperience; }
    public void setYearsExperience(BigDecimal yearsExperience) { this.yearsExperience = yearsExperience; }

    public String getProficiencyBadgeClass() {
        if (proficiencyLevel == null) return "bg-secondary";
        return switch (proficiencyLevel.toUpperCase()) {
            case "EXPERT" -> "bg-danger";
            case "ADVANCED" -> "bg-success";
            case "INTERMEDIATE" -> "bg-primary";
            case "BEGINNER" -> "bg-info text-dark";
            default -> "bg-secondary";
        };
    }
}
