package com.nlogistic.dao;

import com.nlogistic.model.StudentProfile;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface StudentDAO {
    Optional<StudentProfile> findByUserId(Long userId);
    Optional<StudentProfile> findByUserId(Long userId, Connection conn);
    Optional<StudentProfile> findById(Long studentId);
    Optional<StudentProfile> findById(Long studentId, Connection conn);
    List<StudentProfile> findAll();
    Long createStudentProfile(StudentProfile profile);
    Long createStudentProfile(StudentProfile profile, Connection conn);

    // Module 8 & Module 2 Enhancements
    List<StudentProfile> findStudentsByDriveId(Long driveId);
    boolean updateProfileStatus(Long studentId, String status, Connection conn);

    // Module 2 Additions
    boolean updateStudentProfile(StudentProfile profile);
    boolean updateStudentProfile(StudentProfile profile, Connection conn);
    boolean updateUserPersonalDetails(Long userId, String fullName, String phone, Connection conn);
    boolean isRollNumberTaken(String rollNumber, Long excludeStudentId);
    Optional<StudentProfile> findByRollNumber(String rollNumber);
    boolean updatePhotoUrl(Long studentId, String photoUrl);
    boolean updatePhotoUrl(Long studentId, String photoUrl, Connection conn);
}
