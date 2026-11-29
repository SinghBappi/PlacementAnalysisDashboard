package com.nlogistic.util;

import com.nlogistic.db_config.GetConnection;
import com.nlogistic.model.Department;
import com.nlogistic.model.AcademicYear;
import com.nlogistic.model.StudentAcademicRecord;
import com.nlogistic.model.StudentProfile;
import com.nlogistic.service.StudentProfileService;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class TestProfileUpdateFlow {

    private static final StudentProfileService profileService = new StudentProfileService();
    private static int totalTests = 0;
    private static int passedTests = 0;
    private static int failedTests = 0;

    public static void main(String[] args) {
        System.out.println("============================================================================");
        System.out.println("RUNNING STUDENT PROFILE UPDATE & WORKFLOW VERIFICATION TEST SUITE");
        System.out.println("============================================================================");

        Long testUserId = null;
        Long testStudentId = null;

        try (Connection conn = GetConnection.getConnection()) {
            // Clean up any stale test user
            try (Statement cleanup = conn.createStatement()) {
                cleanup.executeUpdate("DELETE FROM audit_logs WHERE user_id IN (SELECT user_id FROM users WHERE email = 'profile.test@thakurplacer.com')");
                cleanup.executeUpdate("DELETE FROM student_academic_records WHERE student_id IN (SELECT student_id FROM student_profiles WHERE roll_number = 'TEST_PROF_001')");
                cleanup.executeUpdate("DELETE FROM student_profiles WHERE roll_number = 'TEST_PROF_001'");
                cleanup.executeUpdate("DELETE FROM users WHERE email = 'profile.test@thakurplacer.com'");
            }

            // Seed a dedicated test student
            String insertUser = "INSERT INTO users (role_id, full_name, email, password_hash, phone, status) " +
                    "VALUES (3, 'Profile Test User', 'profile.test@thakurplacer.com', 'test_hash', '9820011223', 'ACTIVE')";
            try (PreparedStatement ps = conn.prepareStatement(insertUser, Statement.RETURN_GENERATED_KEYS)) {
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) testUserId = rs.getLong(1);
                }
            }

            String insertStudent = "INSERT INTO student_profiles (user_id, roll_number, department_id, graduation_year, " +
                    "date_of_birth, gender, address, profile_status) " +
                    "VALUES (?, 'TEST_PROF_001', 1, 2027, '2004-05-15', 'MALE', 'Thakur Complex, Kandivali East', 'ACTIVE')";
            try (PreparedStatement ps = conn.prepareStatement(insertStudent, Statement.RETURN_GENERATED_KEYS)) {
                ps.setLong(1, testUserId);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) testStudentId = rs.getLong(1);
                }
            }
            System.out.println("Seeded test student (Student ID: " + testStudentId + ", User ID: " + testUserId + ")\n");

            final Long sId = testStudentId;
            final Long uId = testUserId;

            // P01: Open & Fetch Profile
            test("P01: Fetch profile by student ID", () -> {
                Optional<StudentProfile> spOpt = profileService.getStudentProfileById(sId);
                return spOpt.isPresent() && "TEST_PROF_001".equals(spOpt.get().getRollNumber());
            });

            // P02: Edit permitted personal information (FullName, Phone, Address, DOB)
            test("P02: Edit permitted personal details and persist", () -> {
                StudentProfileService.ProfileUpdateRequest req = new StudentProfileService.ProfileUpdateRequest();
                req.studentId = sId;
                req.userId = uId;
                req.fullName = "Profile Updated User";
                req.phone = "9820099887";
                req.rollNumber = "TEST_PROF_001";
                req.departmentId = 1;
                req.graduationYear = 2027;
                req.dateOfBirth = LocalDate.of(2004, 8, 20);
                req.gender = "MALE";
                req.address = "Flat 402, Thakur Village, Kandivali East, Mumbai 400101";

                profileService.updateProfile(req);

                Optional<StudentProfile> sp = profileService.getStudentProfileById(sId);
                return sp.isPresent() && 
                       "Profile Updated User".equals(sp.get().getFullName()) &&
                       "9820099887".equals(sp.get().getPhone()) &&
                       sp.get().getAddress().contains("Thakur Village");
            });

            // P03: Refresh profile after update and confirm persistence
            test("P03: Refresh profile from database preserves updated values", () -> {
                Optional<StudentProfile> sp = profileService.getStudentProfileByUserId(uId);
                return sp.isPresent() &&
                       "Profile Updated User".equals(sp.get().getFullName()) &&
                       LocalDate.of(2004, 8, 20).equals(sp.get().getDateOfBirth());
            });

            // P04: Direct SQL verification in MySQL
            test("P04: Direct SQL verification in MySQL users and student_profiles tables", () -> {
                String checkUser = "SELECT full_name, phone FROM users WHERE user_id = ?";
                String checkStudent = "SELECT address, date_of_birth FROM student_profiles WHERE student_id = ?";
                boolean userMatches = false;
                boolean studentMatches = false;

                try (PreparedStatement ps = conn.prepareStatement(checkUser)) {
                    ps.setLong(1, uId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            userMatches = "Profile Updated User".equals(rs.getString("full_name")) &&
                                          "9820099887".equals(rs.getString("phone"));
                        }
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(checkStudent)) {
                    ps.setLong(1, sId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            studentMatches = rs.getString("address").contains("Thakur Village") &&
                                             "2004-08-20".equals(rs.getString("date_of_birth"));
                        }
                    }
                }
                return userMatches && studentMatches;
            });

            // P05: Submit empty required fields (blank full name rejected)
            test("P05: Submit blank full name rejected with validation error", () -> {
                try {
                    StudentProfileService.ProfileUpdateRequest req = new StudentProfileService.ProfileUpdateRequest();
                    req.studentId = sId;
                    req.userId = uId;
                    req.fullName = "   ";
                    req.rollNumber = "TEST_PROF_001";
                    req.departmentId = 1;
                    req.graduationYear = 2027;
                    profileService.updateProfile(req);
                    return false;
                } catch (IllegalArgumentException e) {
                    return e.getMessage().toLowerCase().contains("full name");
                }
            });

            // P06: Submit invalid phone number rejected
            test("P06: Enter invalid mobile number rejected", () -> {
                try {
                    StudentProfileService.ProfileUpdateRequest req = new StudentProfileService.ProfileUpdateRequest();
                    req.studentId = sId;
                    req.userId = uId;
                    req.fullName = "Valid Name";
                    req.phone = "12345"; // Invalid format
                    req.rollNumber = "TEST_PROF_001";
                    req.departmentId = 1;
                    req.graduationYear = 2027;
                    profileService.updateProfile(req);
                    return false;
                } catch (IllegalArgumentException e) {
                    return e.getMessage().toLowerCase().contains("mobile number");
                }
            });

            // P07: Submit invalid graduation year
            test("P07: Submit invalid graduation year (>2035) rejected", () -> {
                try {
                    StudentProfileService.ProfileUpdateRequest req = new StudentProfileService.ProfileUpdateRequest();
                    req.studentId = sId;
                    req.userId = uId;
                    req.fullName = "Valid Name";
                    req.phone = "9820011223";
                    req.rollNumber = "TEST_PROF_001";
                    req.departmentId = 1;
                    req.graduationYear = 2050;
                    profileService.updateProfile(req);
                    return false;
                } catch (IllegalArgumentException e) {
                    return e.getMessage().toLowerCase().contains("graduation year");
                }
            });

            // P08: Attempt to update another student's profile rejected
            test("P08: Security check: modifying another student's profile blocked", () -> {
                try {
                    StudentProfileService.ProfileUpdateRequest req = new StudentProfileService.ProfileUpdateRequest();
                    req.studentId = sId;
                    req.userId = 999999L; // Different user ID
                    req.fullName = "Hacker Name";
                    req.rollNumber = "TEST_PROF_001";
                    req.departmentId = 1;
                    req.graduationYear = 2027;
                    profileService.updateProfile(req);
                    return false;
                } catch (SecurityException e) {
                    return e.getMessage().contains("Security violation");
                }
            });

            // P09: Active academic years retrieval
            test("P09: Active academic years retrieved successfully", () -> {
                List<AcademicYear> ays = profileService.getAllActiveAcademicYears();
                return ays != null && !ays.isEmpty() && ays.get(0).getYearName().contains("2026");
            });

            // P10: Add and update academic record
            test("P10: Add and update semester academic record", () -> {
                StudentProfileService.AcademicRecordRequest aReq = new StudentProfileService.AcademicRecordRequest();
                aReq.studentId = sId;
                aReq.authenticatedUserId = uId;
                aReq.semester = 4;
                aReq.cgpa = new BigDecimal("9.45");
                aReq.percentage = new BigDecimal("89.77");
                aReq.activeBacklogs = 0;
                aReq.totalBacklogs = 0;
                aReq.academicYearId = 1;
                Long recId = profileService.saveOrUpdateAcademicRecord(aReq);

                List<StudentAcademicRecord> recs = profileService.getAcademicRecords(sId);
                return recId != null && recs.stream().anyMatch(r -> r.getSemester() == 4 && new BigDecimal("9.45").compareTo(r.getCgpa()) == 0);
            });

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // Clean up test data
            if (testUserId != null) {
                try (Connection conn = GetConnection.getConnection()) {
                    try (PreparedStatement ps = conn.prepareStatement("DELETE FROM audit_logs WHERE user_id = ?")) {
                        ps.setLong(1, testUserId);
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = conn.prepareStatement("DELETE FROM student_academic_records WHERE student_id = ?")) {
                        ps.setLong(1, testStudentId);
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = conn.prepareStatement("DELETE FROM student_profiles WHERE student_id = ?")) {
                        ps.setLong(1, testStudentId);
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE user_id = ?")) {
                        ps.setLong(1, testUserId);
                        ps.executeUpdate();
                    }
                } catch (SQLException ignored) {}
            }
        }

        System.out.println("\n============================================================================");
        System.out.println("PROFILE UPDATE FLOW TEST SUMMARY");
        System.out.println("Total: " + totalTests + " | Passed: " + passedTests + " | Failed: " + failedTests);
        System.out.println("============================================================================");
    }

    private static void test(String name, TestCase testCase) {
        totalTests++;
        try {
            boolean result = testCase.run();
            if (result) {
                passedTests++;
                System.out.println("[PASS] " + name);
            } else {
                failedTests++;
                System.err.println("[FAIL] " + name);
            }
        } catch (Exception e) {
            failedTests++;
            System.err.println("[FAIL] " + name + " (Exception: " + e.getMessage() + ")");
        }
    }

    @FunctionalInterface
    interface TestCase {
        boolean run() throws Exception;
    }
}
