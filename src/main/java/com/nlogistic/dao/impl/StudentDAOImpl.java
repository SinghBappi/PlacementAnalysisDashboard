package com.nlogistic.dao.impl;

import com.nlogistic.dao.StudentDAO;
import com.nlogistic.db_config.GetConnection;
import com.nlogistic.model.StudentProfile;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentDAOImpl implements StudentDAO {

    private static final String SELECT_BASE = """
        SELECT sp.student_id, sp.user_id, sp.roll_number, sp.prn_number, sp.abc_id, sp.department_id, sp.date_of_birth, sp.gender,
               sp.address, sp.photo_url, sp.graduation_year, sp.profile_status, sp.created_at, sp.updated_at,
               u.full_name, u.email, u.phone, d.department_code, d.department_name
        FROM student_profiles sp
        JOIN users u ON sp.user_id = u.user_id
        JOIN departments d ON sp.department_id = d.department_id
        """;

    @Override
    public Optional<StudentProfile> findByUserId(Long userId) {
        try (Connection conn = GetConnection.getConnection()) {
            return findByUserId(userId, conn);
        } catch (SQLException e) {
            throw new RuntimeException("Error finding student profile by user ID: " + userId, e);
        }
    }

    @Override
    public Optional<StudentProfile> findByUserId(Long userId, Connection conn) {
        String sql = SELECT_BASE + " WHERE sp.user_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding student profile by user ID with connection", e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<StudentProfile> findById(Long studentId) {
        try (Connection conn = GetConnection.getConnection()) {
            return findById(studentId, conn);
        } catch (SQLException e) {
            throw new RuntimeException("Error finding student profile by ID: " + studentId, e);
        }
    }

    @Override
    public Optional<StudentProfile> findById(Long studentId, Connection conn) {
        String sql = SELECT_BASE + " WHERE sp.student_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding student profile by ID with connection", e);
        }
        return Optional.empty();
    }

    @Override
    public List<StudentProfile> findAll() {
        List<StudentProfile> list = new ArrayList<>();
        String sql = SELECT_BASE + " ORDER BY u.full_name ASC";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding all student profiles", e);
        }
        return list;
    }

    @Override
    public List<StudentProfile> findStudentsByDriveId(Long driveId) {
        List<StudentProfile> list = new ArrayList<>();
        String sql = """
            SELECT sp.student_id, sp.user_id, sp.roll_number, sp.department_id, sp.date_of_birth, sp.gender,
                   sp.address, sp.photo_url, sp.graduation_year, sp.profile_status, sp.created_at, sp.updated_at,
                   u.full_name, u.email, u.phone, d.department_code, d.department_name
            FROM student_profiles sp
            JOIN applications a ON sp.student_id = a.student_id
            JOIN users u ON sp.user_id = u.user_id
            JOIN departments d ON sp.department_id = d.department_id
            WHERE a.drive_id = ?
            ORDER BY u.full_name ASC
            """;
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, driveId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding students for drive: " + driveId, e);
        }
        return list;
    }

    @Override
    public boolean updateProfileStatus(Long studentId, String status, Connection conn) {
        String sql = "UPDATE student_profiles SET profile_status = ? WHERE student_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating student profile status for studentId=" + studentId, e);
        }
    }

    @Override
    public boolean updateStudentProfile(StudentProfile profile) {
        try (Connection conn = GetConnection.getConnection()) {
            return updateStudentProfile(profile, conn);
        } catch (SQLException e) {
            throw new RuntimeException("Error updating student profile for studentId=" + profile.getStudentId(), e);
        }
    }

    @Override
    public boolean updateStudentProfile(StudentProfile profile, Connection conn) {
        String sql = """
            UPDATE student_profiles
            SET roll_number = ?, department_id = ?, date_of_birth = ?, gender = ?, address = ?, graduation_year = ?,
                prn_number = COALESCE(?, prn_number), abc_id = COALESCE(?, abc_id)
            WHERE student_id = ?
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, profile.getRollNumber());
            ps.setInt(2, profile.getDepartmentId());
            if (profile.getDateOfBirth() != null) {
                ps.setDate(3, Date.valueOf(profile.getDateOfBirth()));
            } else {
                ps.setNull(3, Types.DATE);
            }
            ps.setString(4, profile.getGender());
            ps.setString(5, profile.getAddress());
            ps.setInt(6, profile.getGraduationYear());
            ps.setString(7, profile.getPrnNumber());
            ps.setString(8, profile.getAbcId());
            ps.setLong(9, profile.getStudentId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating student profile record", e);
        }
    }

    @Override
    public boolean updateUserPersonalDetails(Long userId, String fullName, String phone, Connection conn) {
        String sql = "UPDATE users SET full_name = ?, phone = ? WHERE user_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setString(2, phone);
            ps.setLong(3, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating user personal details for userId=" + userId, e);
        }
    }

    @Override
    public boolean isRollNumberTaken(String rollNumber, Long excludeStudentId) {
        String sql = "SELECT COUNT(*) FROM student_profiles WHERE roll_number = ?" +
                (excludeStudentId != null ? " AND student_id != ?" : "");
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rollNumber);
            if (excludeStudentId != null) {
                ps.setLong(2, excludeStudentId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error checking roll number uniqueness: " + rollNumber, e);
        }
        return false;
    }

    @Override
    public Optional<StudentProfile> findByRollNumber(String rollNumber) {
        String sql = SELECT_BASE + " WHERE sp.roll_number = ?";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rollNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding student profile by roll number: " + rollNumber, e);
        }
        return Optional.empty();
    }

    @Override
    public Long createStudentProfile(StudentProfile profile) {
        try (Connection conn = GetConnection.getConnection()) {
            return createStudentProfile(profile, conn);
        } catch (SQLException e) {
            throw new RuntimeException("Error creating student profile", e);
        }
    }

    @Override
    public Long createStudentProfile(StudentProfile profile, Connection conn) {
        String sql = """
            INSERT INTO student_profiles (user_id, roll_number, department_id, date_of_birth, gender, address, graduation_year, profile_status)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, profile.getUserId());
            ps.setString(2, profile.getRollNumber());
            ps.setInt(3, profile.getDepartmentId());
            if (profile.getDateOfBirth() != null) {
                ps.setDate(4, Date.valueOf(profile.getDateOfBirth()));
            } else {
                ps.setNull(4, Types.DATE);
            }
            ps.setString(5, profile.getGender());
            ps.setString(6, profile.getAddress());
            ps.setInt(7, profile.getGraduationYear() != null ? profile.getGraduationYear() : 2026);
            ps.setString(8, profile.getProfileStatus() != null ? profile.getProfileStatus() : "ACTIVE");

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error inserting student profile", e);
        }
        throw new RuntimeException("Failed to generate student_id");
    }

    @Override
    public boolean updatePhotoUrl(Long studentId, String photoUrl) {
        try (Connection conn = GetConnection.getConnection()) {
            return updatePhotoUrl(studentId, photoUrl, conn);
        } catch (SQLException e) {
            throw new RuntimeException("Error updating photo URL for student: " + studentId, e);
        }
    }

    @Override
    public boolean updatePhotoUrl(Long studentId, String photoUrl, Connection conn) {
        String sql = "UPDATE student_profiles SET photo_url = ? WHERE student_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, photoUrl);
            ps.setLong(2, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating photo_url for studentId=" + studentId, e);
        }
    }

    private StudentProfile mapRow(ResultSet rs) throws SQLException {
        StudentProfile sp = new StudentProfile();
        sp.setStudentId(rs.getLong("student_id"));
        sp.setUserId(rs.getLong("user_id"));
        sp.setRollNumber(rs.getString("roll_number"));
        sp.setPrnNumber(rs.getString("prn_number"));
        sp.setAbcId(rs.getString("abc_id"));
        sp.setDepartmentId(rs.getInt("department_id"));
        sp.setDepartmentCode(rs.getString("department_code"));
        sp.setDepartmentName(rs.getString("department_name"));
        Date dob = rs.getDate("date_of_birth");
        if (dob != null) {
            sp.setDateOfBirth(dob.toLocalDate());
        }
        sp.setGender(rs.getString("gender"));
        sp.setAddress(rs.getString("address"));
        sp.setPhotoUrl(rs.getString("photo_url"));
        sp.setGraduationYear(rs.getInt("graduation_year"));
        sp.setProfileStatus(rs.getString("profile_status"));
        Timestamp ct = rs.getTimestamp("created_at");
        if (ct != null) sp.setCreatedAt(ct.toLocalDateTime());
        Timestamp ut = rs.getTimestamp("updated_at");
        if (ut != null) sp.setUpdatedAt(ut.toLocalDateTime());

        sp.setFullName(rs.getString("full_name"));
        sp.setEmail(rs.getString("email"));
        sp.setPhone(rs.getString("phone"));
        return sp;
    }
}
