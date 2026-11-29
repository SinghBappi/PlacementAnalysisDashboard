package com.nlogistic.dao.impl;

import com.nlogistic.dao.StudentProjectDAO;
import com.nlogistic.db_config.GetConnection;
import com.nlogistic.model.StudentProject;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentProjectDAOImpl implements StudentProjectDAO {

    private static final String SELECT_BASE = """
        SELECT project_id, student_id, project_title, description, technologies, project_url, start_date, end_date
        FROM student_projects
        """;

    @Override
    public List<StudentProject> findByStudentId(Long studentId) {
        List<StudentProject> list = new ArrayList<>();
        if (studentId == null || studentId <= 0) return list;

        String sql = SELECT_BASE + " WHERE student_id = ? ORDER BY COALESCE(end_date, CURRENT_DATE) DESC, project_id DESC";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching projects for student: " + studentId, e);
        }
        return list;
    }

    @Override
    public Optional<StudentProject> findById(Long projectId) {
        if (projectId == null || projectId <= 0) return Optional.empty();

        String sql = SELECT_BASE + " WHERE project_id = ?";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding project by ID: " + projectId, e);
        }
        return Optional.empty();
    }

    @Override
    public Long create(StudentProject project) {
        try (Connection conn = GetConnection.getConnection()) {
            return create(project, conn);
        } catch (SQLException e) {
            throw new RuntimeException("Error creating project", e);
        }
    }

    @Override
    public Long create(StudentProject project, Connection conn) {
        String sql = """
            INSERT INTO student_projects (student_id, project_title, description, technologies, project_url, start_date, end_date)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, project.getStudentId());
            ps.setString(2, project.getProjectTitle());
            ps.setString(3, project.getDescription());
            ps.setString(4, project.getTechnologies());
            ps.setString(5, project.getProjectUrl());
            if (project.getStartDate() != null) {
                ps.setDate(6, Date.valueOf(project.getStartDate()));
            } else {
                ps.setNull(6, Types.DATE);
            }
            if (project.getEndDate() != null) {
                ps.setDate(7, Date.valueOf(project.getEndDate()));
            } else {
                ps.setNull(7, Types.DATE);
            }

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error inserting student project: " + e.getMessage(), e);
        }
        throw new RuntimeException("Failed to generate project_id");
    }

    @Override
    public boolean update(StudentProject project) {
        String sql = """
            UPDATE student_projects
            SET project_title = ?, description = ?, technologies = ?, project_url = ?, start_date = ?, end_date = ?
            WHERE project_id = ? AND student_id = ?
            """;
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, project.getProjectTitle());
            ps.setString(2, project.getDescription());
            ps.setString(3, project.getTechnologies());
            ps.setString(4, project.getProjectUrl());
            if (project.getStartDate() != null) {
                ps.setDate(5, Date.valueOf(project.getStartDate()));
            } else {
                ps.setNull(5, Types.DATE);
            }
            if (project.getEndDate() != null) {
                ps.setDate(6, Date.valueOf(project.getEndDate()));
            } else {
                ps.setNull(6, Types.DATE);
            }
            ps.setLong(7, project.getProjectId());
            ps.setLong(8, project.getStudentId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating project: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(Long projectId, Long studentId) {
        String sql = "DELETE FROM student_projects WHERE project_id = ? AND student_id = ?";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, projectId);
            ps.setLong(2, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting project: " + projectId, e);
        }
    }

    private StudentProject mapRow(ResultSet rs) throws SQLException {
        StudentProject p = new StudentProject();
        p.setProjectId(rs.getLong("project_id"));
        p.setStudentId(rs.getLong("student_id"));
        p.setProjectTitle(rs.getString("project_title"));
        p.setDescription(rs.getString("description"));
        p.setTechnologies(rs.getString("technologies"));
        p.setProjectUrl(rs.getString("project_url"));
        Date sDate = rs.getDate("start_date");
        if (sDate != null) p.setStartDate(sDate.toLocalDate());
        Date eDate = rs.getDate("end_date");
        if (eDate != null) p.setEndDate(eDate.toLocalDate());
        return p;
    }
}
