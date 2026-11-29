package com.nlogistic.model;

import java.io.Serializable;

public class Skill implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer skillId;
    private String skillName;
    private String category;
    private String description;

    public Skill() {}

    public Skill(Integer skillId, String skillName, String category, String description) {
        this.skillId = skillId;
        this.skillName = skillName;
        this.category = category;
        this.description = description;
    }

    public Integer getSkillId() { return skillId; }
    public void setSkillId(Integer skillId) { this.skillId = skillId; }

    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
