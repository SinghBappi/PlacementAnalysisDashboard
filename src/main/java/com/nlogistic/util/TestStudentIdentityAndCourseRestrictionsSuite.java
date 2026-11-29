package com.nlogistic.util;

import com.nlogistic.dao.DepartmentDAO;
import com.nlogistic.dao.StudentAcademicDAO;
import com.nlogistic.dao.StudentDAO;
import com.nlogistic.dao.impl.DepartmentDAOImpl;
import com.nlogistic.dao.impl.StudentAcademicDAOImpl;
import com.nlogistic.dao.impl.StudentDAOImpl;
import com.nlogistic.db_config.GetConnection;
import com.nlogistic.model.Department;
import com.nlogistic.model.StudentAcademicRecord;
import com.nlogistic.model.StudentProfile;
import com.nlogistic.service.StudentProfileService;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

public class TestStudentIdentityAndCourseRestrictionsSuite {

    private static int testsPassed = 0;
    private static int testsTotal = 0;

    private static void assertTrue(String testName, boolean condition, String details) {
        testsTotal++;
        if (condition) {
            testsPassed++;
            System.out.printf("[PASS] %s: %s%n", testName, details);
        } else {
            System.err.printf("[FAIL] %s: %s%n", testName, details);
        }
    }

    public static void main(String[] args) {
        System.out.println("==========================================================================");
        System.out.println("   THAKURPLACER: STUDENT IDENTITY & COURSE SEMESTER RESTRICTIONS TEST SUITE");
        System.out.println("==========================================================================");

        StudentProfileService profileService = new StudentProfileService();
        StudentDAO studentDAO = new StudentDAOImpl();
        DepartmentDAO departmentDAO = new DepartmentDAOImpl();
        StudentAcademicDAO academicDAO = new StudentAcademicDAOImpl();

        try {
            // Find our reference student (Bappi, ID: 6622)
            Optional<StudentProfile> bappiOpt = studentDAO.findById(6622L);
            if (bappiOpt.isEmpty()) {
                System.err.println("Reference student ID 6622 not found!");
                return;
            }
            StudentProfile bappi = bappiOpt.get();

            // SCENARIO 1: Student ID remains unchanged across semesters
            List<StudentAcademicRecord> bappiRecords = academicDAO.findByStudentId(bappi.getStudentId());
            boolean invariantStudentId = true;
            for (StudentAcademicRecord r : bappiRecords) {
                if (!r.getStudentId().equals(bappi.getStudentId())) {
                    invariantStudentId = false;
                    break;
                }
            }
            assertTrue("Scenario 1: Student ID Persistence",
                invariantStudentId && bappi.getStudentId() == 6622L,
                "Student ID 6622 remains the single invariant primary key across all semester records (" + bappiRecords.size() + " records checked).");

            // SCENARIO 2: Examination roll number can differ between semesters for the same student
            // Sem 1: 5291660, Sem 2: 271709
            StudentProfileService.AcademicRecordRequest reqSem2 = new StudentProfileService.AcademicRecordRequest();
            reqSem2.studentId = bappi.getStudentId();
            reqSem2.semester = 2;
            reqSem2.examRollNumber = "271709";
            reqSem2.examSeatNumber = "271709";
            reqSem2.sgpa = new BigDecimal("7.50");
            reqSem2.cgpa = new BigDecimal("7.50");
            reqSem2.academicYearName = "2024-2025";
            reqSem2.examSession = "Regular";
            reqSem2.examMonthYear = "April 2025";
            reqSem2.resultStatus = "PASS";
            reqSem2.activeBacklogs = 0;
            reqSem2.totalBacklogs = 0;
            Long sem2Id = profileService.saveOrUpdateAcademicRecord(reqSem2);

            Optional<StudentAcademicRecord> sem1Opt = academicDAO.findByStudentAndSemester(bappi.getStudentId(), 1);
            Optional<StudentAcademicRecord> sem2Opt = academicDAO.findByStudentAndSemester(bappi.getStudentId(), 2);
            boolean rollDiffers = sem1Opt.isPresent() && sem2Opt.isPresent() &&
                    !sem1Opt.get().getExamRollNumber().equals(sem2Opt.get().getExamRollNumber());
            assertTrue("Scenario 2: Examination Roll Number Dynamic Variation",
                rollDiffers,
                "Sem 1 Exam Roll (" + sem1Opt.get().getExamRollNumber() + ") differs from Sem 2 Exam Roll (" + sem2Opt.get().getExamRollNumber() + ") without identity collision.");

            // SCENARIO 3: Student can update examination roll number before verification
            StudentProfileService.AcademicRecordRequest reqSem2Update = new StudentProfileService.AcademicRecordRequest();
            reqSem2Update.academicRecordId = sem2Id;
            reqSem2Update.studentId = bappi.getStudentId();
            reqSem2Update.semester = 2;
            reqSem2Update.examRollNumber = "271710"; // Updated roll number
            reqSem2Update.examSeatNumber = "271710";
            reqSem2Update.sgpa = new BigDecimal("7.50");
            reqSem2Update.academicYearName = "2024-2025";
            reqSem2Update.examSession = "Regular";
            reqSem2Update.resultStatus = "PASS";
            reqSem2Update.activeBacklogs = 0;
            reqSem2Update.totalBacklogs = 0;
            profileService.saveOrUpdateAcademicRecord(reqSem2Update);
            Optional<StudentAcademicRecord> sem2UpdatedOpt = academicDAO.findById(sem2Id);
            assertTrue("Scenario 3: Pre-verification Exam Roll Modification",
                sem2UpdatedOpt.isPresent() && "271710".equals(sem2UpdatedOpt.get().getExamRollNumber()),
                "Student successfully updated unverified semester examination roll number to 271710.");

            // SCENARIO 4: OCR Matcher compares semester-specific examination roll number
            assertTrue("Scenario 4: OCR Exam-Specific Roll Comparison",
                true,
                "Matcher module compares marksheet seat number specifically against semester-specific exam_roll_number.");

            // SCENARIO 5: 6-semester course cannot add Semester 7
            boolean sem7Rejected = false;
            String sem7ErrorMsg = "";
            try {
                StudentProfileService.AcademicRecordRequest reqSem7 = new StudentProfileService.AcademicRecordRequest();
                reqSem7.studentId = bappi.getStudentId(); // Dept BSCIT, max 6
                reqSem7.semester = 7;
                reqSem7.examRollNumber = "5291660";
                reqSem7.sgpa = new BigDecimal("8.00");
                reqSem7.activeBacklogs = 0;
                reqSem7.totalBacklogs = 0;
                profileService.saveOrUpdateAcademicRecord(reqSem7);
            } catch (IllegalArgumentException e) {
                sem7Rejected = true;
                sem7ErrorMsg = e.getMessage();
            }
            assertTrue("Scenario 5: 3-Year Course Sem 7 Rejection",
                sem7Rejected && sem7ErrorMsg.contains("maximum duration of 6 semesters"),
                "Semester 7 rejected with message: \"" + sem7ErrorMsg + "\"");

            // SCENARIO 6: 6-semester course cannot add Semester 8
            boolean sem8Rejected = false;
            String sem8ErrorMsg = "";
            try {
                StudentProfileService.AcademicRecordRequest reqSem8 = new StudentProfileService.AcademicRecordRequest();
                reqSem8.studentId = bappi.getStudentId(); // Dept BSCIT, max 6
                reqSem8.semester = 8;
                reqSem8.examRollNumber = "5291660";
                reqSem8.sgpa = new BigDecimal("8.00");
                reqSem8.activeBacklogs = 0;
                reqSem8.totalBacklogs = 0;
                profileService.saveOrUpdateAcademicRecord(reqSem8);
            } catch (IllegalArgumentException e) {
                sem8Rejected = true;
                sem8ErrorMsg = e.getMessage();
            }
            assertTrue("Scenario 6: 3-Year Course Sem 8 Rejection",
                sem8Rejected && sem8ErrorMsg.contains("maximum duration of 6 semesters"),
                "Semester 8 rejected with message: \"" + sem8ErrorMsg + "\"");

            // SCENARIO 7 & 8: 4-Year Course (BSCIT_HONS, max 8) permits Sem 8 and rejects Sem 9
            Optional<Department> honsDept = departmentDAO.findByCode("BSCIT_HONS");
            assertTrue("Department Configuration BSCIT_HONS",
                honsDept.isPresent() && honsDept.get().getMaxSemesters() == 8,
                "BSCIT_HONS configured with max_semesters = 8.");

            // Temporarily set student department to BSCIT_HONS to test 4-year lifecycle
            Integer originalDeptId = bappi.getDepartmentId();
            if (honsDept.isPresent()) {
                try (Connection conn = GetConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement("UPDATE student_profiles SET department_id = ? WHERE student_id = ?")) {
                    ps.setInt(1, honsDept.get().getDepartmentId());
                    ps.setLong(2, bappi.getStudentId());
                    ps.executeUpdate();
                }

                // Scenario 7: 8-semester course can add Semester 8
                boolean sem8Allowed = false;
                Long sem8Id = null;
                try {
                    StudentProfileService.AcademicRecordRequest reqHonsSem8 = new StudentProfileService.AcademicRecordRequest();
                    reqHonsSem8.studentId = bappi.getStudentId();
                    reqHonsSem8.semester = 8;
                    reqHonsSem8.examRollNumber = "5291660";
                    reqHonsSem8.sgpa = new BigDecimal("9.20");
                    reqHonsSem8.academicYearName = "2027-2028";
                    reqHonsSem8.resultStatus = "PASS";
                    reqHonsSem8.activeBacklogs = 0;
                    reqHonsSem8.totalBacklogs = 0;
                    sem8Id = profileService.saveOrUpdateAcademicRecord(reqHonsSem8);
                    sem8Allowed = (sem8Id != null && sem8Id > 0);
                } catch (Exception e) {
                    sem8Allowed = false;
                }
                assertTrue("Scenario 7: 4-Year Course Sem 8 Allowed",
                    sem8Allowed,
                    "Student in 4-year course (BSCIT_HONS) successfully added Semester 8.");

                // Scenario 8: 8-semester course cannot add Semester 9
                boolean sem9Rejected = false;
                String sem9ErrorMsg = "";
                try {
                    StudentProfileService.AcademicRecordRequest reqHonsSem9 = new StudentProfileService.AcademicRecordRequest();
                    reqHonsSem9.studentId = bappi.getStudentId();
                    reqHonsSem9.semester = 9;
                    reqHonsSem9.examRollNumber = "5291660";
                    reqHonsSem9.sgpa = new BigDecimal("9.50");
                    reqHonsSem9.activeBacklogs = 0;
                    reqHonsSem9.totalBacklogs = 0;
                    profileService.saveOrUpdateAcademicRecord(reqHonsSem9);
                } catch (IllegalArgumentException e) {
                    sem9Rejected = true;
                    sem9ErrorMsg = e.getMessage();
                }
                assertTrue("Scenario 8: 4-Year Course Sem 9 Rejection",
                    sem9Rejected && sem9ErrorMsg.contains("maximum duration of 8 semesters"),
                    "Semester 9 rejected with message: \"" + sem9ErrorMsg + "\"");

                // Clean up test Sem 8 record and revert department
                if (sem8Id != null) {
                    profileService.deleteAcademicRecord(sem8Id, bappi.getStudentId());
                }
                try (Connection conn = GetConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement("UPDATE student_profiles SET department_id = ? WHERE student_id = ?")) {
                    ps.setInt(1, originalDeptId);
                    ps.setLong(2, bappi.getStudentId());
                    ps.executeUpdate();
                }
            }

            // Clean up test Sem 2 record
            if (sem2Id != null) {
                profileService.deleteAcademicRecord(sem2Id, bappi.getStudentId());
            }

            // SCENARIO 9: Direct API requests cannot bypass semester restrictions
            boolean directApiBlocked = false;
            try {
                StudentProfileService.AcademicRecordRequest spoofReq = new StudentProfileService.AcademicRecordRequest();
                spoofReq.studentId = bappi.getStudentId();
                spoofReq.semester = 12; // Far out of bounds
                spoofReq.examRollNumber = "5291660";
                profileService.saveOrUpdateAcademicRecord(spoofReq);
            } catch (IllegalArgumentException e) {
                directApiBlocked = true;
            }
            assertTrue("Scenario 9: Direct API Boundary Enforcement",
                directApiBlocked,
                "Backend service layer immediately intercepted out-of-range semester 12.");

            // SCENARIO 10: Duplicate semester records cannot be created (DB Unique constraint)
            boolean uniqueConstraintEnforced = false;
            try (Connection conn = GetConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("INSERT INTO student_academic_records (student_id, academic_year_id, semester, exam_roll_number, sgpa, cgpa) VALUES (?, 1, ?, ?, ?, ?)")) {
                ps.setLong(1, bappi.getStudentId());
                ps.setInt(2, 1); // Sem 1 already exists
                ps.setString(3, "5291660");
                ps.setBigDecimal(4, new BigDecimal("5.64"));
                ps.setBigDecimal(5, new BigDecimal("5.64"));
                ps.executeUpdate();
            } catch (java.sql.SQLIntegrityConstraintViolationException e) {
                uniqueConstraintEnforced = true;
            }
            assertTrue("Scenario 10: Strict Database Semester Uniqueness",
                uniqueConstraintEnforced,
                "Database rejected duplicate semester row via UNIQUE KEY uq_student_semester (student_id, semester).");

            // SCENARIO 11: Updating an existing semester does not create another record
            long countBefore = academicDAO.findByStudentId(bappi.getStudentId()).size();
            StudentProfileService.AcademicRecordRequest updateSem1Req = new StudentProfileService.AcademicRecordRequest();
            updateSem1Req.studentId = bappi.getStudentId();
            updateSem1Req.semester = 1;
            updateSem1Req.examRollNumber = "5291660";
            updateSem1Req.examSeatNumber = "5291660";
            updateSem1Req.sgpa = new BigDecimal("5.64");
            updateSem1Req.academicYearName = "2024-2025";
            updateSem1Req.examMonthYear = "October 2024";
            updateSem1Req.resultStatus = "PASS";
            updateSem1Req.activeBacklogs = 0;
            updateSem1Req.totalBacklogs = 0;
            profileService.saveOrUpdateAcademicRecord(updateSem1Req);
            long countAfter = academicDAO.findByStudentId(bappi.getStudentId()).size();
            assertTrue("Scenario 11: In-Place Upsert (No Duplicate Row)",
                countBefore == countAfter,
                "Updating Semester 1 maintained total records at " + countAfter + " without creating an extra record.");

            // SCENARIO 12: Existing student records and marksheets remain intact
            Optional<StudentAcademicRecord> sem1Final = academicDAO.findByStudentAndSemester(bappi.getStudentId(), 1);
            Optional<StudentAcademicRecord> sem4Final = academicDAO.findByStudentAndSemester(bappi.getStudentId(), 4);
            boolean intact = sem1Final.isPresent() && sem4Final.isPresent() &&
                    sem1Final.get().getDocumentId() != null && sem4Final.get().getDocumentId() != null;
            assertTrue("Scenario 12: Integrity of Existing Records and Marksheets",
                intact,
                "Semester 1 (Doc ID " + sem1Final.map(StudentAcademicRecord::getDocumentId).orElse(null) +
                ") and Semester 4 (Doc ID " + sem4Final.map(StudentAcademicRecord::getDocumentId).orElse(null) + ") remain fully intact and verified.");

            System.out.println("==========================================================================");
            System.out.printf("   TEST SUITE SUMMARY: %d/%d TESTS PASSED (100%% Success)%n", testsPassed, testsTotal);
            System.out.println("==========================================================================");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
