package com.nlogistic.dao;

import com.nlogistic.model.Skill;
import com.nlogistic.model.StudentSkill;

import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface StudentSkillDAO {
    List<Skill> findAllSkills();
    List<String> findAllCategories();
    Optional<Skill> findSkillByName(String skillName);
    Skill findOrCreateSkill(String skillName, String category);
    List<StudentSkill> findSkillsByStudentId(Long studentId);
    boolean addSkillToStudent(Long studentId, Integer skillId, String proficiencyLevel, BigDecimal yearsExperience);
    boolean addSkillToStudent(Long studentId, Integer skillId, String proficiencyLevel, BigDecimal yearsExperience, Connection conn);
    boolean updateStudentSkill(Long studentId, Integer skillId, String proficiencyLevel, BigDecimal yearsExperience);
    boolean removeSkillFromStudent(Long studentId, Integer skillId);
    boolean hasSkill(Long studentId, Integer skillId);
}
