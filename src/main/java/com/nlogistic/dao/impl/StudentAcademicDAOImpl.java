package com.nlogistic.dao.impl;

import com.nlogistic.dao.StudentAcademicDAO;
import com.nlogistic.db_config.GetConnection;
import com.nlogistic.model.StudentAcademicRecord;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentAcademicDAOImpl implements StudentAcademicDAO {

    private static final String SELECT_BASE = """
        SELECT ar.academic_record_id, ar.student_id, ar.academic_year_id, ar.semester,
               ar.exam_roll_number, ar.exam_seat_number, ar.exam_session, ar.exam_month_year, ar.academic_year_name AS sar_academic_year,
               ar.cgpa, ar.sgpa, ar.percentage, ar.active_backlogs, ar.total_backlogs, ar.result_status,
               ar.verified, ar.verified_by, ar.document_id, ar.supporting_document_id, ar.created_at,
               ay.year_name AS academic_year_name, u.full_name AS verified_by_name,
               sp.roll_number AS student_roll_number, sp.prn_number, sp.abc_id, u_stu.full_name AS student_name
        FROM student_academic_records ar
        LEFT JOIN academic_years ay ON ar.academic_year_id = ay.academic_year_id
        LEFT JOIN users u ON ar.verified_by = u.user_id
        LEFT JOIN student_profiles sp ON ar.student_id = sp.student_id
        LEFT JOIN users u_stu ON sp.user_id = u_stu.user_id
        """;

    @Override
    public List<StudentAcademicRecord> findByStudentId(Long studentId) {
        List<StudentAcademicRecord> list = new ArrayList<>();
        if (studentId == null || studentId <= 0) return list;

        String sql = SELECT_BASE + " WHERE ar.student_id = ? ORDER BY ar.semester ASC";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching academic records for student ID: " + studentId, e);
        }
        return list;
    }

    @Override
    public Optional<StudentAcademicRecord> findById(Long academicRecordId) {
        if (academicRecordId == null || academicRecordId <= 0) return Optional.empty();

        String sql = SELECT_BASE + " WHERE ar.academic_record_id = ?";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, academicRecordId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding academic record by ID: " + academicRecordId, e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<StudentAcademicRecord> findByStudentAndSemester(Long studentId, Integer semester) {
        if (studentId == null || semester == null) return Optional.empty();

        String sql = SELECT_BASE + " WHERE ar.student_id = ? AND ar.semester = ?";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            ps.setInt(2, semester);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding academic record for student " + studentId + " semester " + semester, e);
        }
        return Optional.empty();
    }

    @Override
    public Long create(StudentAcademicRecord record) {
        try (Connection conn = GetConnection.getConnection()) {
            return create(record, conn);
        } catch (SQLException e) {
            throw new RuntimeException("Error creating academic record", e);
        }
    }

    @Override
    public Long create(StudentAcademicRecord record, Connection conn) {
        // Upsert check: if record already exists for (student_id, semester), update it cleanly
        String checkSql = "SELECT academic_record_id FROM student_academic_records WHERE student_id = ? AND semester = ?";
        try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
            checkPs.setLong(1, record.getStudentId());
            checkPs.setInt(2, record.getSemester());
            try (ResultSet checkRs = checkPs.executeQuery()) {
                if (checkRs.next()) {
                    long existingId = checkRs.getLong("academic_record_id");
                    record.setAcademicRecordId(existingId);
                    update(record, conn);
                    return existingId;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error checking existing academic record: " + e.getMessage(), e);
        }

        String sql = """
            INSERT INTO student_academic_records (
                student_id, academic_year_id, semester, exam_roll_number, exam_seat_number, exam_session, exam_month_year,
                academic_year_name, cgpa, sgpa, percentage, active_backlogs, total_backlogs, result_status,
                verified, verified_by, document_id, supporting_document_id
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE
                academic_year_id = VALUES(academic_year_id),
                exam_roll_number = VALUES(exam_roll_number),
                exam_seat_number = VALUES(exam_seat_number),
                exam_session = VALUES(exam_session),
                exam_month_year = VALUES(exam_month_year),
                academic_year_name = VALUES(academic_year_name),
                cgpa = VALUES(cgpa),
                sgpa = VALUES(sgpa),
                percentage = VALUES(percentage),
                active_backlogs = VALUES(active_backlogs),
                total_backlogs = VALUES(total_backlogs),
                result_status = VALUES(result_status),
                document_id = COALESCE(VALUES(document_id), document_id),
                supporting_document_id = COALESCE(VALUES(supporting_document_id), supporting_document_id)
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            int p = 1;
            ps.setLong(p++, record.getStudentId());
            ps.setInt(p++, record.getAcademicYearId() != null ? record.getAcademicYearId() : 1);
            ps.setInt(p++, record.getSemester());
            ps.setString(p++, record.getExamRollNumber());
            ps.setString(p++, record.getExamSeatNumber());
            ps.setString(p++, record.getExamSession());
            ps.setString(p++, record.getExamMonthYear());
            ps.setString(p++, record.getAcademicYearName());
            ps.setBigDecimal(p++, record.getCgpa());
            ps.setBigDecimal(p++, record.getSgpa() != null ? record.getSgpa() : record.getCgpa());
            if (record.getPercentage() != null) {
                ps.setBigDecimal(p++, record.getPercentage());
            } else {
                ps.setNull(p++, Types.DECIMAL);
            }
            ps.setInt(p++, record.getActiveBacklogs() != null ? record.getActiveBacklogs() : 0);
            ps.setInt(p++, record.getTotalBacklogs() != null ? record.getTotalBacklogs() : 0);
            ps.setString(p++, record.getResultStatus() != null ? record.getResultStatus() : "PASS");
            ps.setBoolean(p++, Boolean.TRUE.equals(record.getVerified()));
            if (record.getVerifiedBy() != null) ps.setLong(p++, record.getVerifiedBy()); else ps.setNull(p++, Types.BIGINT);
            if (record.getDocumentId() != null) ps.setLong(p++, record.getDocumentId()); else ps.setNull(p++, Types.BIGINT);
            if (record.getSupportingDocumentId() != null) ps.setLong(p++, record.getSupportingDocumentId()); else ps.setNull(p++, Types.BIGINT);

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
            // Fallback if ON DUPLICATE KEY UPDATE didn't yield key
            Optional<StudentAcademicRecord> existing = findByStudentAndSemester(record.getStudentId(), record.getSemester());
            if (existing.isPresent()) {
                return existing.get().getAcademicRecordId();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error executing academic record insert: " + e.getMessage(), e);
        }
        throw new RuntimeException("Failed to generate academic_record_id");
    }

    @Override
    public boolean update(StudentAcademicRecord record) {
        try (Connection conn = GetConnection.getConnection()) {
            return update(record, conn);
        } catch (SQLException e) {
            throw new RuntimeException("Error updating academic record", e);
        }
    }

    @Override
    public boolean update(StudentAcademicRecord record, Connection conn) {
        String sql = """
            UPDATE student_academic_records
            SET academic_year_id = ?, semester = ?, exam_roll_number = ?, exam_seat_number = ?, exam_session = ?, exam_month_year = ?,
                academic_year_name = ?, cgpa = ?, sgpa = ?, percentage = ?, active_backlogs = ?, total_backlogs = ?,
                result_status = ?, supporting_document_id = COALESCE(?, supporting_document_id)
            WHERE academic_record_id = ? AND student_id = ?
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            int p = 1;
            ps.setInt(p++, record.getAcademicYearId() != null ? record.getAcademicYearId() : 1);
            ps.setInt(p++, record.getSemester());
            ps.setString(p++, record.getExamRollNumber());
            ps.setString(p++, record.getExamSeatNumber());
            ps.setString(p++, record.getExamSession());
            ps.setString(p++, record.getExamMonthYear());
            ps.setString(p++, record.getAcademicYearName());
            ps.setBigDecimal(p++, record.getCgpa());
            ps.setBigDecimal(p++, record.getSgpa() != null ? record.getSgpa() : record.getCgpa());
            if (record.getPercentage() != null) {
                ps.setBigDecimal(p++, record.getPercentage());
            } else {
                ps.setNull(p++, Types.DECIMAL);
            }
            ps.setInt(p++, record.getActiveBacklogs() != null ? record.getActiveBacklogs() : 0);
            ps.setInt(p++, record.getTotalBacklogs() != null ? record.getTotalBacklogs() : 0);
            ps.setString(p++, record.getResultStatus() != null ? record.getResultStatus() : "PASS");
            if (record.getSupportingDocumentId() != null) ps.setLong(p++, record.getSupportingDocumentId()); else ps.setNull(p++, Types.BIGINT);
            ps.setLong(p++, record.getAcademicRecordId());
            ps.setLong(p++, record.getStudentId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating academic record: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(Long academicRecordId, Long studentId) {
        String sql = "DELETE FROM student_academic_records WHERE academic_record_id = ? AND student_id = ?";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, academicRecordId);
            ps.setLong(2, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting academic record: " + academicRecordId, e);
        }
    }

    @Override
    public BigDecimal calculateAverageCgpa(Long studentId) {
        if (studentId == null || studentId <= 0) return BigDecimal.ZERO;
        String sql = "SELECT AVG(cgpa) FROM student_academic_records WHERE student_id = ?";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal avg = rs.getBigDecimal(1);
                    return avg != null ? avg.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error calculating average CGPA for student: " + studentId, e);
        }
        return BigDecimal.ZERO;
    }

    @Override
    public int calculateTotalActiveBacklogs(Long studentId) {
        if (studentId == null || studentId <= 0) return 0;
        String sql = "SELECT SUM(active_backlogs) FROM student_academic_records WHERE student_id = ?";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error calculating total active backlogs for student: " + studentId, e);
        }
        return 0;
    }

    @Override
    public int calculateTotalBacklogs(Long studentId) {
        if (studentId == null || studentId <= 0) return 0;
        String sql = "SELECT SUM(total_backlogs) FROM student_academic_records WHERE student_id = ?";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error calculating total backlogs for student: " + studentId, e);
        }
        return 0;
    }

    private StudentAcademicRecord mapRow(ResultSet rs) throws SQLException {
        StudentAcademicRecord r = new StudentAcademicRecord();
        r.setAcademicRecordId(rs.getLong("academic_record_id"));
        r.setStudentId(rs.getLong("student_id"));
        r.setAcademicYearId(rs.getInt("academic_year_id"));
        String ayName = rs.getString("academic_year_name");
        String sarAy = rs.getString("sar_academic_year");
        r.setAcademicYearName(sarAy != null && !sarAy.trim().isEmpty() ? sarAy : ayName);
        r.setSemester(rs.getInt("semester"));
        try { r.setExamRollNumber(rs.getString("exam_roll_number")); } catch (SQLException ignored) {}
        r.setExamSeatNumber(rs.getString("exam_seat_number"));
        r.setExamSession(rs.getString("exam_session"));
        r.setExamMonthYear(rs.getString("exam_month_year"));
        r.setCgpa(rs.getBigDecimal("cgpa"));
        r.setSgpa(rs.getBigDecimal("sgpa") != null ? rs.getBigDecimal("sgpa") : rs.getBigDecimal("cgpa"));
        r.setPercentage(rs.getBigDecimal("percentage"));
        r.setActiveBacklogs(rs.getInt("active_backlogs"));
        r.setTotalBacklogs(rs.getInt("total_backlogs"));
        r.setResultStatus(rs.getString("result_status"));
        r.setVerified(rs.getBoolean("verified"));
        long vBy = rs.getLong("verified_by");
        if (!rs.wasNull()) r.setVerifiedBy(vBy);
        r.setVerifiedByName(rs.getString("verified_by_name"));
        long docId = rs.getLong("document_id");
        if (!rs.wasNull()) r.setDocumentId(docId);
        long sDocId = rs.getLong("supporting_document_id");
        if (!rs.wasNull()) r.setSupportingDocumentId(sDocId);
        Timestamp ct = rs.getTimestamp("created_at");
        if (ct != null) r.setCreatedAt(ct.toLocalDateTime());

        // Joined student info
        try { r.setStudentRollNumber(rs.getString("student_roll_number")); } catch (SQLException ignored) {}
        try { r.setPrnNumber(rs.getString("prn_number")); } catch (SQLException ignored) {}
        try { r.setAbcId(rs.getString("abc_id")); } catch (SQLException ignored) {}
        try { r.setStudentName(rs.getString("student_name")); } catch (SQLException ignored) {}

        return r;
    }
}
