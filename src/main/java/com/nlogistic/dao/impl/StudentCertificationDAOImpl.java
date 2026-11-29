package com.nlogistic.dao.impl;

import com.nlogistic.dao.StudentCertificationDAO;
import com.nlogistic.db_config.GetConnection;
import com.nlogistic.model.StudentCertification;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentCertificationDAOImpl implements StudentCertificationDAO {

    private static final String SELECT_BASE = """
        SELECT certification_id, student_id, certificate_name, issuing_organization, issue_date, expiry_date, certificate_url
        FROM student_certifications
        """;

    @Override
    public List<StudentCertification> findByStudentId(Long studentId) {
        List<StudentCertification> list = new ArrayList<>();
        if (studentId == null || studentId <= 0) return list;

        String sql = SELECT_BASE + " WHERE student_id = ? ORDER BY COALESCE(issue_date, CURRENT_DATE) DESC, certification_id DESC";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching certifications for student: " + studentId, e);
        }
        return list;
    }

    @Override
    public Optional<StudentCertification> findById(Long certificationId) {
        if (certificationId == null || certificationId <= 0) return Optional.empty();

        String sql = SELECT_BASE + " WHERE certification_id = ?";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, certificationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding certification by ID: " + certificationId, e);
        }
        return Optional.empty();
    }

    @Override
    public Long create(StudentCertification cert) {
        try (Connection conn = GetConnection.getConnection()) {
            return create(cert, conn);
        } catch (SQLException e) {
            throw new RuntimeException("Error creating certification", e);
        }
    }

    @Override
    public Long create(StudentCertification cert, Connection conn) {
        String sql = """
            INSERT INTO student_certifications (student_id, certificate_name, issuing_organization, issue_date, expiry_date, certificate_url)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, cert.getStudentId());
            ps.setString(2, cert.getCertificateName());
            ps.setString(3, cert.getIssuingOrganization());
            if (cert.getIssueDate() != null) {
                ps.setDate(4, Date.valueOf(cert.getIssueDate()));
            } else {
                ps.setNull(4, Types.DATE);
            }
            if (cert.getExpiryDate() != null) {
                ps.setDate(5, Date.valueOf(cert.getExpiryDate()));
            } else {
                ps.setNull(5, Types.DATE);
            }
            ps.setString(6, cert.getCertificateUrl());

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error inserting student certification: " + e.getMessage(), e);
        }
        throw new RuntimeException("Failed to generate certification_id");
    }

    @Override
    public boolean update(StudentCertification cert) {
        String sql = """
            UPDATE student_certifications
            SET certificate_name = ?, issuing_organization = ?, issue_date = ?, expiry_date = ?, certificate_url = ?
            WHERE certification_id = ? AND student_id = ?
            """;
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cert.getCertificateName());
            ps.setString(2, cert.getIssuingOrganization());
            if (cert.getIssueDate() != null) {
                ps.setDate(3, Date.valueOf(cert.getIssueDate()));
            } else {
                ps.setNull(3, Types.DATE);
            }
            if (cert.getExpiryDate() != null) {
                ps.setDate(4, Date.valueOf(cert.getExpiryDate()));
            } else {
                ps.setNull(4, Types.DATE);
            }
            ps.setString(5, cert.getCertificateUrl());
            ps.setLong(6, cert.getCertificationId());
            ps.setLong(7, cert.getStudentId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating certification: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(Long certificationId, Long studentId) {
        String sql = "DELETE FROM student_certifications WHERE certification_id = ? AND student_id = ?";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, certificationId);
            ps.setLong(2, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting certification: " + certificationId, e);
        }
    }

    private StudentCertification mapRow(ResultSet rs) throws SQLException {
        StudentCertification c = new StudentCertification();
        c.setCertificationId(rs.getLong("certification_id"));
        c.setStudentId(rs.getLong("student_id"));
        c.setCertificateName(rs.getString("certificate_name"));
        c.setIssuingOrganization(rs.getString("issuing_organization"));
        Date iDate = rs.getDate("issue_date");
        if (iDate != null) c.setIssueDate(iDate.toLocalDate());
        Date eDate = rs.getDate("expiry_date");
        if (eDate != null) c.setExpiryDate(eDate.toLocalDate());
        c.setCertificateUrl(rs.getString("certificate_url"));
        return c;
    }
}
