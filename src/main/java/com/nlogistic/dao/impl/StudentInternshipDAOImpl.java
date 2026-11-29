package com.nlogistic.dao.impl;

import com.nlogistic.dao.StudentInternshipDAO;
import com.nlogistic.db_config.GetConnection;
import com.nlogistic.model.StudentInternship;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentInternshipDAOImpl implements StudentInternshipDAO {

    private static final String SELECT_BASE = """
        SELECT internship_id, student_id, company_name, role, description, start_date, end_date, stipend
        FROM student_internships
        """;

    @Override
    public List<StudentInternship> findByStudentId(Long studentId) {
        List<StudentInternship> list = new ArrayList<>();
        if (studentId == null || studentId <= 0) return list;

        String sql = SELECT_BASE + " WHERE student_id = ? ORDER BY COALESCE(end_date, CURRENT_DATE) DESC, internship_id DESC";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching internships for student: " + studentId, e);
        }
        return list;
    }

    @Override
    public Optional<StudentInternship> findById(Long internshipId) {
        if (internshipId == null || internshipId <= 0) return Optional.empty();

        String sql = SELECT_BASE + " WHERE internship_id = ?";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, internshipId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding internship by ID: " + internshipId, e);
        }
        return Optional.empty();
    }

    @Override
    public Long create(StudentInternship internship) {
        try (Connection conn = GetConnection.getConnection()) {
            return create(internship, conn);
        } catch (SQLException e) {
            throw new RuntimeException("Error creating internship", e);
        }
    }

    @Override
    public Long create(StudentInternship internship, Connection conn) {
        String sql = """
            INSERT INTO student_internships (student_id, company_name, role, description, start_date, end_date, stipend)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, internship.getStudentId());
            ps.setString(2, internship.getCompanyName());
            ps.setString(3, internship.getRole());
            ps.setString(4, internship.getDescription());
            ps.setDate(5, Date.valueOf(internship.getStartDate()));
            if (internship.getEndDate() != null) {
                ps.setDate(6, Date.valueOf(internship.getEndDate()));
            } else {
                ps.setNull(6, Types.DATE);
            }
            if (internship.getStipend() != null) {
                ps.setBigDecimal(7, internship.getStipend());
            } else {
                ps.setNull(7, Types.DECIMAL);
            }

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error inserting student internship: " + e.getMessage(), e);
        }
        throw new RuntimeException("Failed to generate internship_id");
    }

    @Override
    public boolean update(StudentInternship internship) {
        String sql = """
            UPDATE student_internships
            SET company_name = ?, role = ?, description = ?, start_date = ?, end_date = ?, stipend = ?
            WHERE internship_id = ? AND student_id = ?
            """;
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, internship.getCompanyName());
            ps.setString(2, internship.getRole());
            ps.setString(3, internship.getDescription());
            ps.setDate(4, Date.valueOf(internship.getStartDate()));
            if (internship.getEndDate() != null) {
                ps.setDate(5, Date.valueOf(internship.getEndDate()));
            } else {
                ps.setNull(5, Types.DATE);
            }
            if (internship.getStipend() != null) {
                ps.setBigDecimal(6, internship.getStipend());
            } else {
                ps.setNull(6, Types.DECIMAL);
            }
            ps.setLong(7, internship.getInternshipId());
            ps.setLong(8, internship.getStudentId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating internship: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(Long internshipId, Long studentId) {
        String sql = "DELETE FROM student_internships WHERE internship_id = ? AND student_id = ?";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, internshipId);
            ps.setLong(2, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting internship: " + internshipId, e);
        }
    }

    private StudentInternship mapRow(ResultSet rs) throws SQLException {
        StudentInternship i = new StudentInternship();
        i.setInternshipId(rs.getLong("internship_id"));
        i.setStudentId(rs.getLong("student_id"));
        i.setCompanyName(rs.getString("company_name"));
        i.setRole(rs.getString("role"));
        i.setDescription(rs.getString("description"));
        Date sDate = rs.getDate("start_date");
        if (sDate != null) i.setStartDate(sDate.toLocalDate());
        Date eDate = rs.getDate("end_date");
        if (eDate != null) i.setEndDate(eDate.toLocalDate());
        i.setStipend(rs.getBigDecimal("stipend"));
        return i;
    }
}
