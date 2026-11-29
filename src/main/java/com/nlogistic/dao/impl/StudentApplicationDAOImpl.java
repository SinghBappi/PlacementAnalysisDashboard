package com.nlogistic.dao.impl;

import com.nlogistic.dao.StudentApplicationDAO;
import com.nlogistic.db_config.GetConnection;
import com.nlogistic.model.StudentApplication;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentApplicationDAOImpl implements StudentApplicationDAO {

    @Override
    public List<StudentApplication> findByStudentId(Long studentId, String statusFilter, String companySearch,
            String sortBy) {
        List<StudentApplication> list = new ArrayList<>();
        if (studentId == null || studentId <= 0)
            return list;

        StringBuilder sql = new StringBuilder("""
                SELECT a.application_id, a.drive_id, a.student_id, a.applied_at,
                       a.eligibility_status, a.eligibility_reason, a.application_status, a.updated_at,
                       pd.job_title, pd.job_location, pd.employment_type, pd.ctc, pd.status AS drive_status,
                       c.company_name
                FROM applications a
                JOIN placement_drives pd ON a.drive_id = pd.drive_id
                JOIN companies c ON pd.company_id = c.company_id
                WHERE a.student_id = ?
                """);

        List<Object> params = new ArrayList<>();
        params.add(studentId);

        if (statusFilter != null && !statusFilter.trim().isEmpty() && !"ALL".equalsIgnoreCase(statusFilter.trim())) {
            sql.append(" AND a.application_status = ?");
            params.add(statusFilter.trim().toUpperCase());
        }

        if (companySearch != null && !companySearch.trim().isEmpty()) {
            sql.append(" AND (LOWER(c.company_name) LIKE ? OR LOWER(pd.job_title) LIKE ?)");
            String term = "%" + companySearch.trim().toLowerCase() + "%";
            params.add(term);
            params.add(term);
        }

        if ("oldest".equalsIgnoreCase(sortBy)) {
            sql.append(" ORDER BY a.applied_at ASC, a.application_id ASC");
        } else if ("company".equalsIgnoreCase(sortBy)) {
            sql.append(" ORDER BY c.company_name ASC, a.applied_at DESC");
        } else {
            sql.append(" ORDER BY a.applied_at DESC, a.application_id DESC");
        }

        try (Connection conn = GetConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StudentApplication app = new StudentApplication();
                    app.setApplicationId(rs.getLong("application_id"));
                    app.setDriveId(rs.getLong("drive_id"));
                    app.setStudentId(rs.getLong("student_id"));
                    Timestamp apAt = rs.getTimestamp("applied_at");
                    if (apAt != null)
                        app.setAppliedAt(apAt.toLocalDateTime());
                    app.setEligibilityStatus(rs.getString("eligibility_status"));
                    app.setEligibilityReason(rs.getString("eligibility_reason"));
                    app.setApplicationStatus(rs.getString("application_status"));
                    Timestamp upAt = rs.getTimestamp("updated_at");
                    if (upAt != null)
                        app.setUpdatedAt(upAt.toLocalDateTime());

                    app.setJobTitle(rs.getString("job_title"));
                    app.setJobLocation(rs.getString("job_location"));
                    app.setEmploymentType(rs.getString("employment_type"));
                    app.setCtc(rs.getBigDecimal("ctc"));
                    app.setDriveStatus(rs.getString("drive_status"));
                    app.setCompanyName(rs.getString("company_name"));
                    // logo_url column does not exist in companies table
                    app.setCompanyLogoUrl(null);
                    list.add(app);
                }
            }
        } catch (SQLException e) {
            System.err.println("WARN: Failed to fetch application history for student " + studentId + ": " + e.getMessage());
            e.printStackTrace();
            return list;
        }
        return list;
    }

    @Override
    public int countApplicationsByStudentId(Long studentId) {
        if (studentId == null || studentId <= 0)
            return 0;
        String sql = "SELECT COUNT(*) FROM applications WHERE student_id = ?";
        try (Connection conn = GetConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("WARN: Error counting applications for student " + studentId + ": " + e.getMessage());
            return 0;
        }
        return 0;
    }

    @Override
    public Optional<String> getLatestApplicationStatus(Long studentId) {
        if (studentId == null || studentId <= 0)
            return Optional.empty();
        String sql = "SELECT application_status FROM applications WHERE student_id = ? ORDER BY applied_at DESC LIMIT 1";
        try (Connection conn = GetConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.ofNullable(rs.getString(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("WARN: Error retrieving latest application status for student " + studentId + ": " + e.getMessage());
            return Optional.empty();
        }
        return Optional.empty();
    }
}
