package com.nlogistic.util;

import com.nlogistic.dao.AcademicVerificationDAO;
import com.nlogistic.dao.DocumentDAO;
import com.nlogistic.dao.StudentAcademicDAO;
import com.nlogistic.dao.StudentDAO;
import com.nlogistic.dao.impl.AcademicVerificationDAOImpl;
import com.nlogistic.dao.impl.DocumentDAOImpl;
import com.nlogistic.dao.impl.StudentAcademicDAOImpl;
import com.nlogistic.dao.impl.StudentDAOImpl;
import com.nlogistic.db_config.GetConnection;
import com.nlogistic.model.AcademicDocumentVerification;
import com.nlogistic.model.Document;
import com.nlogistic.model.StudentAcademicRecord;
import com.nlogistic.model.StudentProfile;
import com.nlogistic.service.MarksheetVerificationService;
import com.nlogistic.service.StudentProfileService;

import javax.servlet.http.Part;
import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

/**
 * End-to-end Automated Test Suite verifying all fixes:
 * 1. Student ID vs Roll Number separation
 * 2. Bappi Singh Sem 1 marksheet re-upload
 * 3. Verified marksheet protection against overwrite
 * 4. Student capability to delete unverified marksheet
 * 5. Rohan Desai duplicate semester record cleanup
 * 6. Permanent database uniqueness & upsert enforcement
 * 7. Executive verification modal & decision action
 */
public class TestAcademicRecordFixesSuite {

    private static int totalTests = 0;
    private static int passedTests = 0;
    private static int failedTests = 0;

    public static void main(String[] args) {
        System.out.println("============================================================================");
        System.out.println("RUNNING ACADEMIC RECORD FIXES & MARKSHEET VERIFICATION AUDIT SUITE");
        System.out.println("============================================================================");

        MarksheetVerificationService marksheetService = new MarksheetVerificationService();
        StudentProfileService profileService = new StudentProfileService();
        StudentAcademicDAO academicDAO = new StudentAcademicDAOImpl();
        StudentDAO studentDAO = new StudentDAOImpl();
        DocumentDAO documentDAO = new DocumentDAOImpl();
        AcademicVerificationDAO verificationDAO = new AcademicVerificationDAOImpl();

        // -------------------------------------------------------------------------
        // TEST 1: MODULE 1 - Distinct Student ID vs Roll Number Separation
        // -------------------------------------------------------------------------
        try {
            totalTests++;
            Optional<StudentProfile> bappiOpt = studentDAO.findByRollNumber("261709");
            assertCondition("TEST-1", "Student ID (6622) and Academic Roll Number ('261709') are distinct in DB",
                    bappiOpt.isPresent() && bappiOpt.get().getStudentId().equals(6622L) && "261709".equals(bappiOpt.get().getRollNumber()),
                    bappiOpt.isPresent() ? ("ID: " + bappiOpt.get().getStudentId() + ", Roll: " + bappiOpt.get().getRollNumber()) : "null");
        } catch (Exception e) { failTest("TEST-1", e); }

        // -------------------------------------------------------------------------
        // TEST 2: MODULE 4 - Rohan Desai Duplicate Semester Records Cleanup
        // -------------------------------------------------------------------------
        try {
            totalTests++;
            Optional<StudentProfile> rohanOpt = studentDAO.findByRollNumber("261700");
            boolean rohanClean = false;
            String detail = "";
            if (rohanOpt.isPresent()) {
                Long rohanId = rohanOpt.get().getStudentId();
                List<StudentAcademicRecord> rohanRecords = academicDAO.findByStudentId(rohanId);
                // Group by semester
                Map<Integer, Integer> semCounts = new HashMap<>();
                for (StudentAcademicRecord r : rohanRecords) {
                    semCounts.put(r.getSemester(), semCounts.getOrDefault(r.getSemester(), 0) + 1);
                }
                boolean hasDuplicates = false;
                for (Map.Entry<Integer, Integer> entry : semCounts.entrySet()) {
                    if (entry.getValue() > 1) {
                        hasDuplicates = true;
                        break;
                    }
                }
                rohanClean = !hasDuplicates && rohanRecords.size() == 3;
                detail = "Total records: " + rohanRecords.size() + ", Sem counts: " + semCounts;
            }
            assertCondition("TEST-2", "Rohan Desai has exactly 1 record per semester with no duplicates", rohanClean, detail);
        } catch (Exception e) { failTest("TEST-2", e); }

        // -------------------------------------------------------------------------
        // TEST 3: MODULE 5 - Database Unique Constraint on (student_id, semester)
        // -------------------------------------------------------------------------
        try {
            totalTests++;
            boolean duplicateBlocked = false;
            String detail = "";
            try (Connection conn = GetConnection.getConnection()) {
                String dupSql = "INSERT INTO student_academic_records (student_id, academic_year_id, semester, cgpa, verified) VALUES (3, 1, 1, 9.00, 0)";
                try (PreparedStatement ps = conn.prepareStatement(dupSql)) {
                    ps.executeUpdate();
                } catch (SQLException sqle) {
                    duplicateBlocked = sqle.getErrorCode() == 1062 || sqle.getMessage().contains("Duplicate entry");
                    detail = "Caught expected SQL duplicate error: " + sqle.getMessage();
                }
            }
            assertCondition("TEST-3", "Database rejects duplicate (student_id, semester) via uq_student_semester constraint", duplicateBlocked, detail);
        } catch (Exception e) { failTest("TEST-3", e); }

        // -------------------------------------------------------------------------
        // TEST 4: MODULE 5 - Backend Upsert in StudentAcademicDAOImpl
        // -------------------------------------------------------------------------
        try {
            totalTests++;
            // Upsert semester 2 for Rohan Desai without creating duplicate
            StudentAcademicRecord upsertRec = new StudentAcademicRecord();
            upsertRec.setStudentId(3L);
            upsertRec.setAcademicYearId(1);
            upsertRec.setSemester(2);
            upsertRec.setCgpa(new BigDecimal("8.80"));
            upsertRec.setActiveBacklogs(0);
            upsertRec.setTotalBacklogs(0);

            Long upsertedId = academicDAO.create(upsertRec);
            List<StudentAcademicRecord> rohanRecords = academicDAO.findByStudentId(3L);
            long sem2Count = rohanRecords.stream().filter(r -> r.getSemester() == 2).count();
            Optional<StudentAcademicRecord> sem2Rec = academicDAO.findByStudentAndSemester(3L, 2);

            boolean upsertOk = sem2Count == 1 && sem2Rec.isPresent() && sem2Rec.get().getCgpa().compareTo(new BigDecimal("8.80")) == 0;
            assertCondition("TEST-4", "DAO create() performs transparent upsert on existing semester without duplicating rows",
                    upsertOk, "Sem 2 count: " + sem2Count + ", CGPA: " + (sem2Rec.map(StudentAcademicRecord::getCgpa).orElse(null)));
        } catch (Exception e) { failTest("TEST-4", e); }

        // -------------------------------------------------------------------------
        // TEST 5: MODULE 2 - Bappi Singh Semester 1 Re-upload Workflow
        // -------------------------------------------------------------------------
        try {
            totalTests++;
            Path sem1File = Paths.get("C:/Users/Bappi/Downloads/me/sem1_bappi.pdf");
            if (!Files.exists(sem1File)) {
                sem1File = Paths.get("uploads/test_sem1.pdf");
            }

            byte[] pdfBytes = Files.readAllBytes(sem1File);
            MockPart mockPart = new MockPart("marksheetFile", "sem1_bappi.pdf", "application/pdf", pdfBytes);

            MarksheetVerificationService.VerificationUploadRequest req = new MarksheetVerificationService.VerificationUploadRequest();
            req.studentId = 6622L;
            req.academicRecordId = 102L;
            req.semester = 1;
            req.filePart = mockPart;
            req.uploadedByUserId = 7723L;

            MarksheetVerificationService.VerificationUploadResult res = marksheetService.processMarksheetUpload(req);

            Optional<StudentAcademicRecord> updatedSem1 = academicDAO.findByStudentAndSemester(6622L, 1);
            boolean sem1Ok = res.success && updatedSem1.isPresent() && updatedSem1.get().getDocumentId() != null;
            assertCondition("TEST-5", "Bappi Singh Semester 1 marksheet re-upload completes successfully and links new document",
                    sem1Ok, "Upload success: " + res.success + ", Status: " + res.workflowStatus + ", Doc ID: " + res.documentId);
        } catch (Exception e) { failTest("TEST-5", e); }

        // -------------------------------------------------------------------------
        // TEST 6: MODULE 2 - Protection of Verified Marksheet Against Overwrite
        // -------------------------------------------------------------------------
        try {
            totalTests++;
            // Bappi Singh Semester 4 is verified (verified == 1)
            Optional<StudentAcademicRecord> sem4Rec = academicDAO.findByStudentAndSemester(6622L, 4);
            boolean isVerified = sem4Rec.isPresent() && Boolean.TRUE.equals(sem4Rec.get().getVerified());

            Path testFile = Paths.get("C:/Users/Bappi/Downloads/me/sem4_bappi.pdf");
            byte[] bytes = Files.readAllBytes(testFile);
            MockPart mockPart = new MockPart("marksheetFile", "sem4_bappi.pdf", "application/pdf", bytes);

            MarksheetVerificationService.VerificationUploadRequest req = new MarksheetVerificationService.VerificationUploadRequest();
            req.studentId = 6622L;
            req.semester = 4;
            req.filePart = mockPart;
            req.uploadedByUserId = 7723L;

            MarksheetVerificationService.VerificationUploadResult res = marksheetService.processMarksheetUpload(req);

            boolean overwriteBlocked = !res.success && res.errorMessage != null && res.errorMessage.contains("already officially verified");
            assertCondition("TEST-6", "Verified marksheet is protected: system rejects re-upload with friendly error",
                    isVerified && overwriteBlocked, "Blocked: " + overwriteBlocked + ", Message: " + res.errorMessage);
        } catch (Exception e) { failTest("TEST-6", e); }

        // -------------------------------------------------------------------------
        // TEST 7: MODULE 3 - Delete Unverified Marksheet (Preserves Semester Record)
        // -------------------------------------------------------------------------
        try {
            totalTests++;
            // Bappi Sem 1 is unverified
            Optional<StudentAcademicRecord> sem1Before = academicDAO.findByStudentAndSemester(6622L, 1);
            Long oldDocId = sem1Before.map(StudentAcademicRecord::getDocumentId).orElse(null);

            boolean deleteOk = false;
            if (sem1Before.isPresent() && oldDocId != null) {
                deleteOk = marksheetService.deleteUnverifiedMarksheet(sem1Before.get().getAcademicRecordId(), 6622L, 7723L);
            }

            Optional<StudentAcademicRecord> sem1After = academicDAO.findByStudentAndSemester(6622L, 1);
            boolean recordPreserved = sem1After.isPresent() && sem1After.get().getDocumentId() == null;
            boolean docCleaned = oldDocId != null && documentDAO.findById(oldDocId).isEmpty();

            assertCondition("TEST-7", "Student can delete unverified marksheet: unlinks doc and cleans up while retaining semester grades",
                    deleteOk && recordPreserved && docCleaned, "Delete result: " + deleteOk + ", Document unlinked: " + (sem1After.map(StudentAcademicRecord::getDocumentId).orElse(null) == null));
        } catch (Exception e) { failTest("TEST-7", e); }

        // -------------------------------------------------------------------------
        // TEST 8: MODULE 3 - Delete Verified Marksheet is Blocked (Security Check)
        // -------------------------------------------------------------------------
        try {
            totalTests++;
            Optional<StudentAcademicRecord> sem4Rec = academicDAO.findByStudentAndSemester(6622L, 4);
            boolean deleteBlocked = false;
            String caughtMsg = "";
            try {
                if (sem4Rec.isPresent()) {
                    marksheetService.deleteUnverifiedMarksheet(sem4Rec.get().getAcademicRecordId(), 6622L, 7723L);
                }
            } catch (SecurityException se) {
                deleteBlocked = true;
                caughtMsg = se.getMessage();
            }
            assertCondition("TEST-8", "Deleting verified marksheet is strictly blocked by SecurityException",
                    deleteBlocked, "Caught SecurityException: " + caughtMsg);
        } catch (Exception e) { failTest("TEST-8", e); }

        // -------------------------------------------------------------------------
        // TEST 9: MODULE 3 - IDOR Defense (Cannot delete another student's marksheet)
        // -------------------------------------------------------------------------
        try {
            totalTests++;
            Optional<StudentAcademicRecord> sem1Rec = academicDAO.findByStudentAndSemester(6622L, 1);
            boolean idorBlocked = false;
            String caughtMsg = "";
            try {
                if (sem1Rec.isPresent()) {
                    // Student 3 attempts to delete Bappi's (6622) record
                    marksheetService.deleteUnverifiedMarksheet(sem1Rec.get().getAcademicRecordId(), 3L, 9L);
                }
            } catch (SecurityException se) {
                idorBlocked = true;
                caughtMsg = se.getMessage();
            }
            assertCondition("TEST-9", "Cross-student IDOR deletion attempt is blocked by SecurityException",
                    idorBlocked, "Caught SecurityException: " + caughtMsg);
        } catch (Exception e) { failTest("TEST-9", e); }

        // -------------------------------------------------------------------------
        // TEST 10: Re-upload Bappi Sem 1 Cleanly for Placement Cell Inspection
        // -------------------------------------------------------------------------
        try {
            totalTests++;
            Path sem1File = Paths.get("C:/Users/Bappi/Downloads/me/sem1_bappi.pdf");
            byte[] pdfBytes = Files.readAllBytes(sem1File);
            MockPart mockPart = new MockPart("marksheetFile", "sem1_bappi.pdf", "application/pdf", pdfBytes);

            MarksheetVerificationService.VerificationUploadRequest req = new MarksheetVerificationService.VerificationUploadRequest();
            req.studentId = 6622L;
            req.academicRecordId = 102L;
            req.semester = 1;
            req.filePart = mockPart;
            req.uploadedByUserId = 7723L;

            MarksheetVerificationService.VerificationUploadResult res = marksheetService.processMarksheetUpload(req);
            Optional<AcademicDocumentVerification> advOpt = verificationDAO.findByAcademicRecordId(req.academicRecordId != null ? req.academicRecordId : 102L);

            boolean reuploadOk = res.success && advOpt.isPresent() && advOpt.get().getExtractedSgpa() != null;
            assertCondition("TEST-10", "Fresh clean re-upload of Sem 1 passes OCR with extracted SGPA and is ready for executive review",
                    reuploadOk, "Extracted SGPA: " + (advOpt.map(AcademicDocumentVerification::getExtractedSgpa).orElse(null)) +
                            ", Status: " + (advOpt.map(AcademicDocumentVerification::getWorkflowStatus).orElse(null)));
        } catch (Exception e) { failTest("TEST-10", e); }

        System.out.println("============================================================================");
        System.out.println("AUDIT & VERIFICATION TEST SUMMARY");
        System.out.println("============================================================================");
        System.out.println("Total Tests: " + totalTests);
        System.out.println("Passed:      " + passedTests);
        System.out.println("Failed:      " + failedTests);
        System.out.println("Pass Rate:   " + String.format("%.2f", (passedTests * 100.0 / totalTests)) + "%");
        System.out.println("============================================================================");
    }

    private static void assertCondition(String tag, String desc, boolean cond, String detail) {
        if (cond) {
            passedTest(tag, desc + " (" + detail + ")");
        } else {
            failTest(tag, desc + " - FAILED: " + detail);
        }
    }

    private static void passedTest(String tag, String msg) {
        passedTests++;
        System.out.println("  [PASS] " + tag + ": " + msg);
    }

    private static void failTest(String tag, String msg) {
        failedTests++;
        System.out.println("  [FAIL] " + tag + ": " + msg);
    }

    private static void failTest(String tag, Exception e) {
        failedTests++;
        System.out.println("  [FAIL] " + tag + ": Exception thrown: " + e.getMessage());
        e.printStackTrace();
    }

    public static class MockPart implements Part {
        private final String name;
        private final String submittedFileName;
        private final String contentType;
        private final byte[] content;

        public MockPart(String name, String submittedFileName, String contentType, byte[] content) {
            this.name = name;
            this.submittedFileName = submittedFileName;
            this.contentType = contentType;
            this.content = (content != null) ? content : new byte[0];
        }

        @Override public InputStream getInputStream() { return new ByteArrayInputStream(content); }
        @Override public String getContentType() { return contentType; }
        @Override public String getName() { return name; }
        @Override public String getSubmittedFileName() { return submittedFileName; }
        @Override public long getSize() { return content.length; }
        @Override public void write(String fileName) throws IOException { Files.write(Paths.get(fileName), content); }
        @Override public void delete() {}
        @Override public String getHeader(String name) { return null; }
        @Override public Collection<String> getHeaders(String name) { return Collections.emptyList(); }
        @Override public Collection<String> getHeaderNames() { return Collections.emptyList(); }
    }
}
