package com.nlogistic.dao.impl;

import com.nlogistic.dao.StudentAcademicSubjectDAO;
import com.nlogistic.db_config.GetConnection;
import com.nlogistic.model.StudentAcademicSubject;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentAcademicSubjectDAOImpl implements StudentAcademicSubjectDAO {

    private static final String SELECT_BASE = """
        SELECT subject_record_id, academic_record_id, student_id, semester,
               subject_code, subject_name, credits, internal_marks, external_marks, total_marks,
               grade, grade_points, result_status, is_backlog, is_cleared,
               cleared_in_academic_record_id, cleared_at, created_at, updated_at
        FROM student_academic_subjects
        """;

    @Override
    public Long create(StudentAcademicSubject s, Connection conn) {
        String sql = """
            INSERT INTO student_academic_subjects (
                academic_record_id, student_id, semester, subject_code, subject_name,
                credits, internal_marks, external_marks, total_marks, grade, grade_points,
                result_status, is_backlog, is_cleared, cleared_in_academic_record_id, cleared_at
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        boolean closeConn = false;
        try {
            if (conn == null) {
                conn = GetConnection.getConnection();
                closeConn = true;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                int p = 1;
                ps.setLong(p++, s.getAcademicRecordId());
                ps.setLong(p++, s.getStudentId());
                if (s.getSemester() != null) ps.setInt(p++, s.getSemester()); else ps.setNull(p++, Types.TINYINT);
                ps.setString(p++, s.getSubjectCode());
                ps.setString(p++, s.getSubjectName());
                ps.setBigDecimal(p++, s.getCredits());
                ps.setString(p++, s.getInternalMarks());
                ps.setString(p++, s.getExternalMarks());
                ps.setString(p++, s.getTotalMarks());
                ps.setString(p++, s.getGrade());
                if (s.getGradePoints() != null) ps.setBigDecimal(p++, s.getGradePoints()); else ps.setNull(p++, Types.DECIMAL);
                ps.setString(p++, s.getResultStatus() != null ? s.getResultStatus() : "PASS");
                ps.setBoolean(p++, Boolean.TRUE.equals(s.getIsBacklog()));
                ps.setBoolean(p++, Boolean.TRUE.equals(s.getIsCleared()));
                if (s.getClearedInAcademicRecordId() != null) ps.setLong(p++, s.getClearedInAcademicRecordId()); else ps.setNull(p++, Types.BIGINT);
                if (s.getClearedAt() != null) ps.setTimestamp(p++, Timestamp.valueOf(s.getClearedAt())); else ps.setNull(p++, Types.TIMESTAMP);

                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        long genId = rs.getLong(1);
                        s.setSubjectRecordId(genId);
                        return genId;
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error inserting subject record: " + e.getMessage(), e);
        } finally {
            if (closeConn && conn != null) {
                try { conn.close(); } catch (SQLException ignored) {}
            }
        }
        return null;
    }

    @Override
    public List<StudentAcademicSubject> findByAcademicRecordId(Long academicRecordId) {
        List<StudentAcademicSubject> list = new ArrayList<>();
        if (academicRecordId == null || academicRecordId <= 0) return list;
        String sql = SELECT_BASE + " WHERE academic_record_id = ? ORDER BY subject_record_id ASC";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, academicRecordId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching subjects for academic record " + academicRecordId, e);
        }
        return list;
    }

    @Override
    public List<StudentAcademicSubject> findByStudentId(Long studentId) {
        List<StudentAcademicSubject> list = new ArrayList<>();
        if (studentId == null || studentId <= 0) return list;
        String sql = SELECT_BASE + " WHERE student_id = ? ORDER BY semester ASC, subject_record_id ASC";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching subjects for student " + studentId, e);
        }
        return list;
    }

    @Override
    public List<StudentAcademicSubject> findByStudentAndSemester(Long studentId, Integer semester) {
        List<StudentAcademicSubject> list = new ArrayList<>();
        if (studentId == null || semester == null) return list;
        String sql = SELECT_BASE + " WHERE student_id = ? AND semester = ? ORDER BY subject_record_id ASC";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            ps.setInt(2, semester);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching subjects for student " + studentId + " semester " + semester, e);
        }
        return list;
    }

    @Override
    public List<StudentAcademicSubject> findBacklogsByStudent(Long studentId) {
        List<StudentAcademicSubject> list = new ArrayList<>();
        if (studentId == null || studentId <= 0) return list;
        String sql = SELECT_BASE + " WHERE student_id = ? AND is_backlog = 1 AND is_cleared = 0 ORDER BY semester ASC";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching active backlogs for student " + studentId, e);
        }
        return list;
    }

    @Override
    public boolean deleteByAcademicRecordId(Long academicRecordId, Connection conn) {
        if (academicRecordId == null || academicRecordId <= 0) return false;
        String sql = "DELETE FROM student_academic_subjects WHERE academic_record_id = ?";
        boolean closeConn = false;
        try {
            if (conn == null) {
                conn = GetConnection.getConnection();
                closeConn = true;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, academicRecordId);
                return ps.executeUpdate() >= 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting subjects for record " + academicRecordId, e);
        } finally {
            if (closeConn && conn != null) {
                try { conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    @Override
    public boolean update(StudentAcademicSubject s, Connection conn) {
        String sql = """
            UPDATE student_academic_subjects
            SET subject_code = ?, subject_name = ?, credits = ?, internal_marks = ?, external_marks = ?,
                total_marks = ?, grade = ?, grade_points = ?, result_status = ?, is_backlog = ?,
                is_cleared = ?, cleared_in_academic_record_id = ?, cleared_at = ?
            WHERE subject_record_id = ?
            """;
        boolean closeConn = false;
        try {
            if (conn == null) {
                conn = GetConnection.getConnection();
                closeConn = true;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                int p = 1;
                ps.setString(p++, s.getSubjectCode());
                ps.setString(p++, s.getSubjectName());
                ps.setBigDecimal(p++, s.getCredits());
                ps.setString(p++, s.getInternalMarks());
                ps.setString(p++, s.getExternalMarks());
                ps.setString(p++, s.getTotalMarks());
                ps.setString(p++, s.getGrade());
                if (s.getGradePoints() != null) ps.setBigDecimal(p++, s.getGradePoints()); else ps.setNull(p++, Types.DECIMAL);
                ps.setString(p++, s.getResultStatus());
                ps.setBoolean(p++, Boolean.TRUE.equals(s.getIsBacklog()));
                ps.setBoolean(p++, Boolean.TRUE.equals(s.getIsCleared()));
                if (s.getClearedInAcademicRecordId() != null) ps.setLong(p++, s.getClearedInAcademicRecordId()); else ps.setNull(p++, Types.BIGINT);
                if (s.getClearedAt() != null) ps.setTimestamp(p++, Timestamp.valueOf(s.getClearedAt())); else ps.setNull(p++, Types.TIMESTAMP);
                ps.setLong(p++, s.getSubjectRecordId());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error updating subject: " + e.getMessage(), e);
        } finally {
            if (closeConn && conn != null) {
                try { conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    @Override
    public boolean markCleared(Long subjectRecordId, Long clearedInAcademicRecordId, Connection conn) {
        String sql = "UPDATE student_academic_subjects SET is_cleared = 1, cleared_in_academic_record_id = ?, cleared_at = CURRENT_TIMESTAMP WHERE subject_record_id = ?";
        boolean closeConn = false;
        try {
            if (conn == null) {
                conn = GetConnection.getConnection();
                closeConn = true;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, clearedInAcademicRecordId);
                ps.setLong(2, subjectRecordId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error marking subject cleared: " + e.getMessage(), e);
        } finally {
            if (closeConn && conn != null) {
                try { conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    private StudentAcademicSubject mapRow(ResultSet rs) throws SQLException {
        StudentAcademicSubject s = new StudentAcademicSubject();
        s.setSubjectRecordId(rs.getLong("subject_record_id"));
        s.setAcademicRecordId(rs.getLong("academic_record_id"));
        s.setStudentId(rs.getLong("student_id"));
        s.setSemester(rs.getInt("semester"));
        s.setSubjectCode(rs.getString("subject_code"));
        s.setSubjectName(rs.getString("subject_name"));
        s.setCredits(rs.getBigDecimal("credits"));
        s.setInternalMarks(rs.getString("internal_marks"));
        s.setExternalMarks(rs.getString("external_marks"));
        s.setTotalMarks(rs.getString("total_marks"));
        s.setGrade(rs.getString("grade"));
        s.setGradePoints(rs.getBigDecimal("grade_points"));
        s.setResultStatus(rs.getString("result_status"));
        s.setIsBacklog(rs.getBoolean("is_backlog"));
        s.setIsCleared(rs.getBoolean("is_cleared"));
        long clId = rs.getLong("cleared_in_academic_record_id");
        if (!rs.wasNull()) s.setClearedInAcademicRecordId(clId);
        Timestamp clAt = rs.getTimestamp("cleared_at");
        if (clAt != null) s.setClearedAt(clAt.toLocalDateTime());
        Timestamp ct = rs.getTimestamp("created_at");
        if (ct != null) s.setCreatedAt(ct.toLocalDateTime());
        Timestamp ut = rs.getTimestamp("updated_at");
        if (ut != null) s.setUpdatedAt(ut.toLocalDateTime());
        return s;
    }
}
