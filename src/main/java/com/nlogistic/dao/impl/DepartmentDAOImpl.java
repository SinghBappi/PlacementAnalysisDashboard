package com.nlogistic.dao.impl;

import com.nlogistic.dao.DepartmentDAO;
import com.nlogistic.db_config.GetConnection;
import com.nlogistic.model.Department;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DepartmentDAOImpl implements DepartmentDAO {

    private Department mapRow(ResultSet rs) throws SQLException {
        Department d = new Department();
        d.setDepartmentId(rs.getInt("department_id"));
        d.setDepartmentCode(rs.getString("department_code"));
        d.setDepartmentName(rs.getString("department_name"));
        d.setStatus(rs.getString("status"));
        try {
            int maxSem = rs.getInt("max_semesters");
            d.setMaxSemesters(rs.wasNull() ? 6 : maxSem);
        } catch (SQLException ignored) {
            d.setMaxSemesters(6);
        }
        try {
            BigDecimal dur = rs.getBigDecimal("course_duration_years");
            d.setCourseDurationYears(dur != null ? dur : new BigDecimal("3.0"));
        } catch (SQLException ignored) {
            d.setCourseDurationYears(new BigDecimal("3.0"));
        }
        return d;
    }

    @Override
    public List<Department> findAllActive() {
        List<Department> list = new ArrayList<>();
        String sql = "SELECT department_id, department_code, department_name, status, max_semesters, course_duration_years FROM departments WHERE status = 'ACTIVE' ORDER BY department_id ASC";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching active departments", e);
        }
        return list;
    }

    @Override
    public List<Department> findAll() {
        List<Department> list = new ArrayList<>();
        String sql = "SELECT department_id, department_code, department_name, status, max_semesters, course_duration_years FROM departments ORDER BY department_id ASC";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching all departments", e);
        }
        return list;
    }

    @Override
    public Optional<Department> findById(Integer departmentId) {
        if (departmentId == null) return Optional.empty();
        String sql = "SELECT department_id, department_code, department_name, status, max_semesters, course_duration_years FROM departments WHERE department_id = ?";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, departmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding department by ID: " + departmentId, e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Department> findByCode(String code) {
        if (code == null || code.trim().isEmpty()) return Optional.empty();
        String sql = "SELECT department_id, department_code, department_name, status, max_semesters, course_duration_years FROM departments WHERE department_code = ?";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding department by code: " + code, e);
        }
        return Optional.empty();
    }

    @Override
    public boolean updateDepartmentDuration(Integer departmentId, Integer maxSemesters, BigDecimal courseDurationYears) {
        if (departmentId == null || maxSemesters == null || maxSemesters <= 0) return false;
        String sql = "UPDATE departments SET max_semesters = ?, course_duration_years = ? WHERE department_id = ?";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maxSemesters);
            ps.setBigDecimal(2, courseDurationYears != null ? courseDurationYears : new BigDecimal(maxSemesters / 2.0));
            ps.setInt(3, departmentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating department duration: " + departmentId, e);
        }
    }
}
