package com.nlogistic.dao.impl;

import com.nlogistic.dao.StudentSkillDAO;
import com.nlogistic.db_config.GetConnection;
import com.nlogistic.model.Skill;
import com.nlogistic.model.StudentSkill;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentSkillDAOImpl implements StudentSkillDAO {

    @Override
    public List<Skill> findAllSkills() {
        List<Skill> list = new ArrayList<>();
        String sql = "SELECT skill_id, skill_name, category, description FROM skills ORDER BY category ASC, skill_name ASC";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Skill(
                        rs.getInt("skill_id"),
                        rs.getString("skill_name"),
                        rs.getString("category"),
                        rs.getString("description")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching skills", e);
        }
        return list;
    }

    @Override
    public List<String> findAllCategories() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT category FROM skills WHERE category IS NOT NULL AND category != '' ORDER BY category ASC";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching skill categories", e);
        }
        return list;
    }

    @Override
    public Optional<Skill> findSkillByName(String skillName) {
        if (skillName == null || skillName.trim().isEmpty()) return Optional.empty();
        String sql = "SELECT skill_id, skill_name, category, description FROM skills WHERE LOWER(skill_name) = LOWER(?)";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, skillName.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Skill(
                            rs.getInt("skill_id"),
                            rs.getString("skill_name"),
                            rs.getString("category"),
                            rs.getString("description")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding skill by name: " + skillName, e);
        }
        return Optional.empty();
    }

    @Override
    public Skill findOrCreateSkill(String skillName, String category) {
        if (skillName == null || skillName.trim().isEmpty()) {
            throw new IllegalArgumentException("Skill name cannot be empty.");
        }
        String cleanName = skillName.trim();
        Optional<Skill> existing = findSkillByName(cleanName);
        if (existing.isPresent()) {
            return existing.get();
        }

        String insertSql = "INSERT INTO skills (skill_name, category) VALUES (?, ?)";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cleanName);
            ps.setString(2, (category != null && !category.trim().isEmpty()) ? category.trim() : "Technical Skills");
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return new Skill(rs.getInt(1), cleanName, category, null);
                }
            }
        } catch (SQLException e) {
            // Check race condition
            return findSkillByName(cleanName).orElseThrow(() -> new RuntimeException("Failed to create skill", e));
        }
        throw new RuntimeException("Failed to generate skill_id");
    }

    @Override
    public List<StudentSkill> findSkillsByStudentId(Long studentId) {
        List<StudentSkill> list = new ArrayList<>();
        if (studentId == null || studentId <= 0) return list;

        String sql = """
            SELECT ss.student_id, ss.skill_id, ss.proficiency_level, ss.years_experience,
                   s.skill_name, s.category
            FROM student_skills ss
            JOIN skills s ON ss.skill_id = s.skill_id
            WHERE ss.student_id = ?
            ORDER BY s.category ASC, s.skill_name ASC
            """;
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StudentSkill sk = new StudentSkill();
                    sk.setStudentId(rs.getLong("student_id"));
                    sk.setSkillId(rs.getInt("skill_id"));
                    sk.setProficiencyLevel(rs.getString("proficiency_level"));
                    sk.setYearsExperience(rs.getBigDecimal("years_experience"));
                    sk.setSkillName(rs.getString("skill_name"));
                    sk.setCategory(rs.getString("category"));
                    list.add(sk);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding skills for student: " + studentId, e);
        }
        return list;
    }

    @Override
    public boolean addSkillToStudent(Long studentId, Integer skillId, String proficiencyLevel, BigDecimal yearsExperience) {
        try (Connection conn = GetConnection.getConnection()) {
            return addSkillToStudent(studentId, skillId, proficiencyLevel, yearsExperience, conn);
        } catch (SQLException e) {
            throw new RuntimeException("Error adding skill to student", e);
        }
    }

    @Override
    public boolean addSkillToStudent(Long studentId, Integer skillId, String proficiencyLevel, BigDecimal yearsExperience, Connection conn) {
        String sql = """
            INSERT INTO student_skills (student_id, skill_id, proficiency_level, years_experience)
            VALUES (?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE proficiency_level = VALUES(proficiency_level), years_experience = VALUES(years_experience)
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            ps.setInt(2, skillId);
            ps.setString(3, (proficiencyLevel != null && !proficiencyLevel.trim().isEmpty()) ? proficiencyLevel.trim() : "INTERMEDIATE");
            if (yearsExperience != null) {
                ps.setBigDecimal(4, yearsExperience);
            } else {
                ps.setNull(4, Types.DECIMAL);
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error associating skill to student", e);
        }
    }

    @Override
    public boolean updateStudentSkill(Long studentId, Integer skillId, String proficiencyLevel, BigDecimal yearsExperience) {
        String sql = "UPDATE student_skills SET proficiency_level = ?, years_experience = ? WHERE student_id = ? AND skill_id = ?";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, proficiencyLevel);
            if (yearsExperience != null) {
                ps.setBigDecimal(2, yearsExperience);
            } else {
                ps.setNull(2, Types.DECIMAL);
            }
            ps.setLong(3, studentId);
            ps.setInt(4, skillId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating student skill", e);
        }
    }

    @Override
    public boolean removeSkillFromStudent(Long studentId, Integer skillId) {
        String sql = "DELETE FROM student_skills WHERE student_id = ? AND skill_id = ?";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            ps.setInt(2, skillId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error removing skill from student", e);
        }
    }

    @Override
    public boolean hasSkill(Long studentId, Integer skillId) {
        String sql = "SELECT COUNT(*) FROM student_skills WHERE student_id = ? AND skill_id = ?";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            ps.setInt(2, skillId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error checking student skill existence", e);
        }
        return false;
    }
}
