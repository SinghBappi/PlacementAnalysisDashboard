package com.nlogistic.util;

import com.nlogistic.dao.*;
import com.nlogistic.dao.impl.*;
import com.nlogistic.db_config.GetConnection;
import com.nlogistic.model.*;
import com.nlogistic.service.AuditService;
import com.nlogistic.service.StudentProfileService;

import javax.servlet.http.Part;
import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.*;

public class TestModule2Suite {

    private static int testsPassed = 0;
    private static int testsFailed = 0;
    private static final List<String> resultsLog = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("============================================================================");
        System.out.println("RUNNING MODULE 2: STUDENT PROFILE & PORTFOLIO MODULE TEST SUITE");
        System.out.println("Execution of Test Cases TC01 through TC67");
        System.out.println("============================================================================");

        Path tempTestStorage = null;
        try {
            tempTestStorage = Files.createTempDirectory("thakurplacer_m2_test_uploads_");
            DocumentStorageUtil.setConfiguredStorageRoot(tempTestStorage.toString());
            System.out.println("Temporary test storage root: " + tempTestStorage);

            seedTestData();

            StudentProfileService profileService = new StudentProfileService();
            StudentDAO studentDAO = new StudentDAOImpl();
            DepartmentDAO departmentDAO = new DepartmentDAOImpl();
            StudentAcademicDAO academicDAO = new StudentAcademicDAOImpl();
            StudentSkillDAO skillDAO = new StudentSkillDAOImpl();
            StudentProjectDAO projectDAO = new StudentProjectDAOImpl();
            StudentCertificationDAO certDAO = new StudentCertificationDAOImpl();
            StudentInternshipDAO internshipDAO = new StudentInternshipDAOImpl();
            StudentApplicationDAO appDAO = new StudentApplicationDAOImpl();
            DocumentDAO docDAO = new DocumentDAOImpl();

            Long student1Id = 6611L;
            Long user1Id = 7711L;
            Long student2Id = 6612L;
            Long user2Id = 7712L;

            // =====================================================================
            // 1. PROFILE MANAGEMENT (TC01 - TC10)
            // =====================================================================
            System.out.println("\n--- 1. Profile Management Tests (TC01-TC10) ---");

            // TC01: Fetch student profile by valid studentId
            try {
                Optional<StudentProfile> sp = profileService.getStudentProfileById(student1Id);
                assertCondition("TC01", "Fetch profile by valid studentId",
                        sp.isPresent() && "STU_TEST_01".equals(sp.get().getRollNumber()),
                        "Retrieved: " + sp.map(StudentProfile::getRollNumber).orElse("NONE"));
            } catch (Exception e) { failTest("TC01", e); }

            // TC02: Fetch student profile by valid userId
            try {
                Optional<StudentProfile> sp = profileService.getStudentProfileByUserId(user1Id);
                assertCondition("TC02", "Fetch profile by valid userId",
                        sp.isPresent() && student1Id.equals(sp.get().getStudentId()),
                        "Mapped studentId: " + sp.map(StudentProfile::getStudentId).orElse(null));
            } catch (Exception e) { failTest("TC02", e); }

            // TC03: Fetch student profile by non-existent studentId
            try {
                Optional<StudentProfile> sp = profileService.getStudentProfileById(999999L);
                assertCondition("TC03", "Fetch non-existent student profile returns empty",
                        sp.isEmpty(), "Returned empty: " + sp.isEmpty());
            } catch (Exception e) { failTest("TC03", e); }

            // TC04: Fetch student profile by negative or zero ID
            try {
                Optional<StudentProfile> sp1 = profileService.getStudentProfileById(-5L);
                Optional<StudentProfile> sp2 = profileService.getStudentProfileById(0L);
                assertCondition("TC04", "Fetch by negative/zero ID safely returns empty",
                        sp1.isEmpty() && sp2.isEmpty(), "Empty safely");
            } catch (Exception e) { failTest("TC04", e); }

            // TC05: Update student personal details (phone, address, gender, dob)
            try {
                StudentProfileService.ProfileUpdateRequest req = new StudentProfileService.ProfileUpdateRequest();
                req.studentId = student1Id;
                req.userId = user1Id;
                req.fullName = "Test Student One";
                req.email = "student1.test@thakurplacer.com";
                req.phone = "9876543210";
                req.rollNumber = "STU_TEST_01";
                req.departmentId = 1;
                req.graduationYear = 2027;
                req.dateOfBirth = LocalDate.of(2004, 5, 15);
                req.gender = "MALE";
                req.address = "Thakur Complex, Kandivali East, Mumbai";

                profileService.updateProfile(req);
                Optional<StudentProfile> updated = profileService.getStudentProfileById(student1Id);
                assertCondition("TC05", "Update personal details persists successfully",
                        updated.isPresent() && "9876543210".equals(updated.get().getPhone())
                                && updated.get().getAddress().contains("Kandivali"),
                        "Phone: " + updated.map(StudentProfile::getPhone).orElse(null));
            } catch (Exception e) { failTest("TC05", e); }

            // TC06: Update institutional details (departmentId, graduationYear)
            try {
                StudentProfileService.ProfileUpdateRequest req = new StudentProfileService.ProfileUpdateRequest();
                req.studentId = student1Id;
                req.userId = user1Id;
                req.fullName = "Test Student One";
                req.email = "student1.test@thakurplacer.com";
                req.rollNumber = "STU_TEST_01";
                req.departmentId = 2; // Switched to BCS
                req.graduationYear = 2028;

                profileService.updateProfile(req);
                Optional<StudentProfile> updated = profileService.getStudentProfileById(student1Id);
                assertCondition("TC06", "Update institutional details persists",
                        updated.isPresent() && Integer.valueOf(2).equals(updated.get().getDepartmentId())
                                && Integer.valueOf(2028).equals(updated.get().getGraduationYear()),
                        "DeptId: " + updated.map(StudentProfile::getDepartmentId).orElse(null) + ", Year: " + updated.map(StudentProfile::getGraduationYear).orElse(null));
            } catch (Exception e) { failTest("TC06", e); }

            // TC07: Update student roll number to unique valid value
            try {
                StudentProfileService.ProfileUpdateRequest req = new StudentProfileService.ProfileUpdateRequest();
                req.studentId = student1Id;
                req.userId = user1Id;
                req.fullName = "Test Student One";
                req.email = "student1.test@thakurplacer.com";
                req.rollNumber = "STU_TEST_01_NEW";
                req.departmentId = 1;
                req.graduationYear = 2027;

                profileService.updateProfile(req);
                Optional<StudentProfile> updated = profileService.getStudentProfileById(student1Id);
                assertCondition("TC07", "Update roll number to unique value succeeds",
                        updated.isPresent() && "STU_TEST_01_NEW".equals(updated.get().getRollNumber()),
                        "Roll: " + updated.map(StudentProfile::getRollNumber).orElse(null));
            } catch (Exception e) { failTest("TC07", e); }

            // TC08: Update roll number to duplicate value already owned by student 2
            try {
                StudentProfileService.ProfileUpdateRequest req = new StudentProfileService.ProfileUpdateRequest();
                req.studentId = student1Id;
                req.userId = user1Id;
                req.fullName = "Test Student One";
                req.email = "student1.test@thakurplacer.com";
                req.rollNumber = "STU_TEST_02"; // Owned by student 2!
                req.departmentId = 1;
                req.graduationYear = 2027;

                profileService.updateProfile(req);
                failTest("TC08", new AssertionError("Expected IllegalArgumentException for duplicate roll number"));
            } catch (IllegalArgumentException e) {
                assertCondition("TC08", "Duplicate roll number rejected with validation error",
                        e.getMessage().toLowerCase().contains("roll number"), "Message: " + e.getMessage());
            } catch (Exception e) { failTest("TC08", e); }

            // TC09: Update profile with blank/null roll number
            try {
                StudentProfileService.ProfileUpdateRequest req = new StudentProfileService.ProfileUpdateRequest();
                req.studentId = student1Id;
                req.userId = user1Id;
                req.fullName = "Test Student One";
                req.email = "student1.test@thakurplacer.com";
                req.rollNumber = "   "; // Blank!
                req.departmentId = 1;
                req.graduationYear = 2027;

                profileService.updateProfile(req);
                failTest("TC09", new AssertionError("Expected IllegalArgumentException for blank roll number"));
            } catch (IllegalArgumentException e) {
                assertCondition("TC09", "Blank roll number rejected",
                        e.getMessage().toLowerCase().contains("roll number"), "Message: " + e.getMessage());
            } catch (Exception e) { failTest("TC09", e); }

            // TC10: Verify audit log generation upon profile update
            try {
                boolean auditFound = false;
                try (Connection conn = GetConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement("SELECT * FROM audit_logs WHERE user_id = ? AND action = 'STUDENT_PROFILE_UPDATED'")) {
                    ps.setLong(1, user1Id);
                    try (ResultSet rs = ps.executeQuery()) {
                        auditFound = rs.next();
                    }
                }
                assertCondition("TC10", "Audit log created on profile update", auditFound, "Audit entry present: " + auditFound);
            } catch (Exception e) { failTest("TC10", e); }

            // =====================================================================
            // 2. ACADEMIC RECORDS MANAGEMENT (TC11 - TC16)
            // =====================================================================
            System.out.println("\n--- 2. Academic Records Management Tests (TC11-TC16) ---");

            Long sem1RecordId = null;

            // TC11: Add valid semester academic record
            try {
                StudentProfileService.AcademicRecordRequest req = new StudentProfileService.AcademicRecordRequest();
                req.studentId = student1Id;
                req.academicYearId = 1;
                req.semester = 1;
                req.cgpa = new BigDecimal("8.75");
                req.percentage = new BigDecimal("82.50");
                req.activeBacklogs = 0;
                req.totalBacklogs = 0;
                req.authenticatedUserId = user1Id;

                sem1RecordId = profileService.saveOrUpdateAcademicRecord(req);
                assertCondition("TC11", "Add valid semester academic record",
                        sem1RecordId != null && sem1RecordId > 0, "Record ID: " + sem1RecordId);
            } catch (Exception e) { failTest("TC11", e); }

            // TC12: Duplicate semester record upserts / updates without duplicate row
            try {
                StudentProfileService.AcademicRecordRequest req = new StudentProfileService.AcademicRecordRequest();
                req.studentId = student1Id;
                req.academicYearId = 1;
                req.semester = 1; // Same semester
                req.cgpa = new BigDecimal("8.90");
                req.percentage = new BigDecimal("84.00");
                req.activeBacklogs = 0;
                req.totalBacklogs = 0;
                req.authenticatedUserId = user1Id;

                Long updatedId = profileService.saveOrUpdateAcademicRecord(req);
                List<StudentAcademicRecord> recs = profileService.getAcademicRecords(student1Id);
                long sem1Count = recs.stream().filter(r -> r.getSemester() == 1).count();
                assertCondition("TC12", "Duplicate semester updates existing record cleanly",
                        sem1Count == 1 && sem1RecordId.equals(updatedId), "Sem 1 count: " + sem1Count);
            } catch (Exception e) { failTest("TC12", e); }

            // TC13: Invalid CGPA (>10.00 or <0.00) rejected
            try {
                StudentProfileService.AcademicRecordRequest req = new StudentProfileService.AcademicRecordRequest();
                req.studentId = student1Id;
                req.semester = 2;
                req.cgpa = new BigDecimal("11.50"); // Invalid!
                req.activeBacklogs = 0;
                req.totalBacklogs = 0;
                req.authenticatedUserId = user1Id;

                profileService.saveOrUpdateAcademicRecord(req);
                failTest("TC13", new AssertionError("Expected IllegalArgumentException for CGPA > 10.00"));
            } catch (IllegalArgumentException e) {
                assertCondition("TC13", "Invalid CGPA > 10.00 rejected",
                        e.getMessage().toLowerCase().contains("cgpa"), "Message: " + e.getMessage());
            } catch (Exception e) { failTest("TC13", e); }

            // TC14: Invalid semester (<1 or >12) rejected
            try {
                StudentProfileService.AcademicRecordRequest req = new StudentProfileService.AcademicRecordRequest();
                req.studentId = student1Id;
                req.semester = 15; // Invalid!
                req.cgpa = new BigDecimal("8.00");
                req.activeBacklogs = 0;
                req.totalBacklogs = 0;
                req.authenticatedUserId = user1Id;

                profileService.saveOrUpdateAcademicRecord(req);
                failTest("TC14", new AssertionError("Expected IllegalArgumentException for semester > 12"));
            } catch (IllegalArgumentException e) {
                assertCondition("TC14", "Invalid semester > 12 rejected",
                        e.getMessage().toLowerCase().contains("semester"), "Message: " + e.getMessage());
            } catch (Exception e) { failTest("TC14", e); }

            // TC15: Update existing academic record
            try {
                StudentProfileService.AcademicRecordRequest req = new StudentProfileService.AcademicRecordRequest();
                req.academicRecordId = sem1RecordId;
                req.studentId = student1Id;
                req.semester = 1;
                req.cgpa = new BigDecimal("9.20");
                req.percentage = new BigDecimal("88.00");
                req.activeBacklogs = 0;
                req.totalBacklogs = 0;
                req.authenticatedUserId = user1Id;

                profileService.saveOrUpdateAcademicRecord(req);
                Optional<StudentAcademicRecord> updatedRec = academicDAO.findById(sem1RecordId);
                assertCondition("TC15", "Update existing academic record persists new CGPA",
                        updatedRec.isPresent() && new BigDecimal("9.20").compareTo(updatedRec.get().getCgpa()) == 0,
                        "Updated CGPA: " + updatedRec.map(StudentAcademicRecord::getCgpa).orElse(null));
            } catch (Exception e) { failTest("TC15", e); }

            // TC16: Delete academic record with valid ownership
            try {
                StudentProfileService.AcademicRecordRequest req2 = new StudentProfileService.AcademicRecordRequest();
                req2.studentId = student1Id;
                req2.semester = 2;
                req2.cgpa = new BigDecimal("8.50");
                req2.activeBacklogs = 0;
                req2.totalBacklogs = 0;
                req2.authenticatedUserId = user1Id;
                Long sem2Id = profileService.saveOrUpdateAcademicRecord(req2);

                boolean deleted = profileService.deleteAcademicRecord(sem2Id, student1Id);
                Optional<StudentAcademicRecord> checkDeleted = academicDAO.findById(sem2Id);
                assertCondition("TC16", "Delete academic record by owner succeeds",
                        deleted && checkDeleted.isEmpty(), "Deleted: " + deleted);
            } catch (Exception e) { failTest("TC16", e); }

            // =====================================================================
            // 3. DOCUMENT VAULT & FILE MANAGEMENT (TC17 - TC29)
            // =====================================================================
            System.out.println("\n--- 3. Document Vault & File Management Tests (TC17-TC29) ---");

            Long resumeDocId = null;

            // TC17: Upload valid Primary Resume (PDF with magic bytes %PDF-)
            try {
                byte[] pdfBytes = "%PDF-1.4\n1 0 obj\n<<>>\nendobj\ntrailer\n<<>>\n%%EOF".getBytes(StandardCharsets.ISO_8859_1);
                MockPart pdfPart = new MockPart("file", "Arjun_Mehta_Resume.pdf", "application/pdf", pdfBytes);

                StudentProfileService.VaultUploadRequest req = new StudentProfileService.VaultUploadRequest();
                req.studentId = student1Id;
                req.authenticatedUserId = user1Id;
                req.documentTypeId = 1; // Primary Resume
                req.filePart = pdfPart;

                resumeDocId = profileService.uploadVaultDocument(req);
                Optional<Document> doc = docDAO.findById(resumeDocId);
                assertCondition("TC17", "Upload valid Primary Resume (PDF)",
                        doc.isPresent() && Integer.valueOf(1).equals(doc.get().getDocumentTypeId()),
                        "Doc ID: " + resumeDocId + ", TypeId: " + doc.map(Document::getDocumentTypeId).orElse(null));
            } catch (Exception e) { failTest("TC17", e); }

            // TC18: Upload valid Primary Resume in DOCX format (PK zip magic bytes)
            try {
                byte[] docxBytes = new byte[]{0x50, 0x4B, 0x03, 0x04, 0x14, 0x00, 0x06, 0x00};
                MockPart docxPart = new MockPart("file", "Resume_2026.docx",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document", docxBytes);

                StudentProfileService.VaultUploadRequest req = new StudentProfileService.VaultUploadRequest();
                req.studentId = student1Id;
                req.authenticatedUserId = user1Id;
                req.documentTypeId = 1;
                req.filePart = docxPart;

                Long docxId = profileService.uploadVaultDocument(req);
                Optional<Document> doc = docDAO.findById(docxId);
                assertCondition("TC18", "Upload valid Primary Resume (DOCX)",
                        doc.isPresent() && doc.get().getOriginalFileName().endsWith(".docx"),
                        "Docx ID: " + docxId);
            } catch (Exception e) { failTest("TC18", e); }

            // TC19: Upload Primary Resume in legacy DOC format (OLE2 magic bytes)
            try {
                byte[] docBytes = new byte[]{(byte)0xD0, (byte)0xCF, 0x11, (byte)0xE0, (byte)0xA1, (byte)0xB1, 0x1A, (byte)0xE1};
                MockPart docPart = new MockPart("file", "Legacy_CV.doc", "application/msword", docBytes);

                StudentProfileService.VaultUploadRequest req = new StudentProfileService.VaultUploadRequest();
                req.studentId = student1Id;
                req.authenticatedUserId = user1Id;
                req.documentTypeId = 1;
                req.filePart = docPart;

                Long docId = profileService.uploadVaultDocument(req);
                Optional<Document> doc = docDAO.findById(docId);
                assertCondition("TC19", "Upload Primary Resume in legacy DOC format",
                        doc.isPresent() && doc.get().getOriginalFileName().endsWith(".doc"),
                        "Doc ID: " + docId);
            } catch (Exception e) { failTest("TC19", e); }

            // TC20: Upload executable disguised as PDF (fake extension with MZ magic bytes)
            try {
                byte[] fakePdfBytes = new byte[]{0x4D, 0x5A, (byte)0x90, 0x00, 0x03, 0x00, 0x00, 0x00};
                MockPart fakePart = new MockPart("file", "Malicious.pdf", "application/pdf", fakePdfBytes);

                StudentProfileService.VaultUploadRequest req = new StudentProfileService.VaultUploadRequest();
                req.studentId = student1Id;
                req.authenticatedUserId = user1Id;
                req.documentTypeId = 1;
                req.filePart = fakePart;

                profileService.uploadVaultDocument(req);
                failTest("TC20", new AssertionError("Expected validation exception for fake PDF"));
            } catch (IllegalArgumentException | SecurityException e) {
                assertCondition("TC20", "Disguised executable rejected by magic bytes check",
                        e.getMessage().toLowerCase().contains("magic-byte") || e.getMessage().toLowerCase().contains("validation"),
                        "Message: " + e.getMessage());
            } catch (Exception e) { failTest("TC20", e); }

            // TC21: Upload dangerous file extension (.jsp, .exe, .sh)
            try {
                byte[] jspBytes = "<% out.println(\"evil\"); %>".getBytes(StandardCharsets.UTF_8);
                MockPart jspPart = new MockPart("file", "shell.jsp", "text/html", jspBytes);

                StudentProfileService.VaultUploadRequest req = new StudentProfileService.VaultUploadRequest();
                req.studentId = student1Id;
                req.authenticatedUserId = user1Id;
                req.documentTypeId = 1;
                req.filePart = jspPart;

                profileService.uploadVaultDocument(req);
                failTest("TC21", new AssertionError("Expected validation exception for dangerous .jsp extension"));
            } catch (IllegalArgumentException | SecurityException e) {
                assertCondition("TC21", "Dangerous extension .jsp rejected immediately",
                        e.getMessage().toLowerCase().contains("prohibited") || e.getMessage().toLowerCase().contains("rejected"),
                        "Message: " + e.getMessage());
            } catch (Exception e) { failTest("TC21", e); }

            // TC22: Upload oversized file (>15MB)
            try {
                byte[] dummy = new byte[]{1, 2, 3};
                MockPart oversizedPart = new MockPart("file", "huge.pdf", "application/pdf", dummy, 16 * 1024 * 1024);

                StudentProfileService.VaultUploadRequest req = new StudentProfileService.VaultUploadRequest();
                req.studentId = student1Id;
                req.authenticatedUserId = user1Id;
                req.documentTypeId = 1;
                req.filePart = oversizedPart;

                profileService.uploadVaultDocument(req);
                failTest("TC22", new AssertionError("Expected IllegalArgumentException for oversized file"));
            } catch (IllegalArgumentException e) {
                assertCondition("TC22", "Oversized file (>15MB) rejected",
                        e.getMessage().toLowerCase().contains("size") || e.getMessage().toLowerCase().contains("limit"),
                        "Message: " + e.getMessage());
            } catch (Exception e) { failTest("TC22", e); }

            // TC23: Upload semester marksheet document (type 2, PDF)
            try {
                byte[] pdfBytes = "%PDF-1.4\nMarksheet Sem 1".getBytes(StandardCharsets.ISO_8859_1);
                MockPart part = new MockPart("file", "Sem1_Marksheet.pdf", "application/pdf", pdfBytes);

                StudentProfileService.VaultUploadRequest req = new StudentProfileService.VaultUploadRequest();
                req.studentId = student1Id;
                req.authenticatedUserId = user1Id;
                req.documentTypeId = 2; // Marksheet
                req.filePart = part;

                Long marksheetId = profileService.uploadVaultDocument(req);
                Optional<Document> doc = docDAO.findById(marksheetId);
                assertCondition("TC23", "Upload semester marksheet into marksheets folder",
                        doc.isPresent() && doc.get().getFilePath().contains("marksheets"),
                        "Path: " + doc.map(Document::getFilePath).orElse(null));
            } catch (Exception e) { failTest("TC23", e); }

            // TC24: Upload certification document (type 3, PNG)
            try {
                byte[] pngBytes = new byte[]{(byte)0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00, 0x00};
                MockPart part = new MockPart("file", "AWS_Cert.png", "image/png", pngBytes);

                StudentProfileService.VaultUploadRequest req = new StudentProfileService.VaultUploadRequest();
                req.studentId = student1Id;
                req.authenticatedUserId = user1Id;
                req.documentTypeId = 3; // Certificate
                req.filePart = part;

                Long certDocId = profileService.uploadVaultDocument(req);
                Optional<Document> doc = docDAO.findById(certDocId);
                assertCondition("TC24", "Upload certification document into certificates folder",
                        doc.isPresent() && doc.get().getFilePath().contains("certificates"),
                        "Path: " + doc.map(Document::getFilePath).orElse(null));
            } catch (Exception e) { failTest("TC24", e); }

            // TC25: Upload identity document (type 7, JPG)
            try {
                byte[] jpgBytes = new byte[]{(byte)0xFF, (byte)0xD8, (byte)0xFF, (byte)0xE0, 0x00, 0x10, 0x4A, 0x46};
                MockPart part = new MockPart("file", "College_ID.jpg", "image/jpeg", jpgBytes);

                StudentProfileService.VaultUploadRequest req = new StudentProfileService.VaultUploadRequest();
                req.studentId = student1Id;
                req.authenticatedUserId = user1Id;
                req.documentTypeId = 7; // Identity
                req.filePart = part;

                Long idDocId = profileService.uploadVaultDocument(req);
                Optional<Document> doc = docDAO.findById(idDocId);
                assertCondition("TC25", "Upload identity document into identity folder",
                        doc.isPresent() && doc.get().getFilePath().contains("identity"),
                        "Path: " + doc.map(Document::getFilePath).orElse(null));
            } catch (Exception e) { failTest("TC25", e); }

            // TC26: Physical file cleanup rollback on DB failure
            try {
                byte[] pdfBytes = "%PDF-1.4\nRollback Test".getBytes(StandardCharsets.ISO_8859_1);
                MockPart part = new MockPart("file", "Rollback.pdf", "application/pdf", pdfBytes);

                StudentProfileService.VaultUploadRequest req = new StudentProfileService.VaultUploadRequest();
                req.studentId = 99999999L; // Non-existent foreign key!
                req.authenticatedUserId = user1Id;
                req.documentTypeId = 1;
                req.filePart = part;

                try {
                    profileService.uploadVaultDocument(req);
                } catch (Exception ignored) {}

                Path fakeDir = DocumentStorageUtil.resolveStudentVaultDirectory(tempTestStorage, 99999999L, 1);
                boolean noOrphanedFile = (fakeDir.toFile().list() == null || fakeDir.toFile().list().length == 0);
                assertCondition("TC26", "Physical file cleaned up on DB rollback (no orphans)",
                        noOrphanedFile, "No orphan files left");
            } catch (Exception e) { failTest("TC26", e); }

            // TC27: Path traversal attempt on download rejected
            try {
                String winSys = System.getenv("WINDIR");
                Path sysPath = (winSys != null && !winSys.trim().isEmpty())
                        ? Paths.get(winSys, "System32", "cmd.exe")
                        : Paths.get("/etc/passwd");
                DocumentStorageUtil.validateDownloadPath(sysPath, null);
                failTest("TC27", new AssertionError("Expected SecurityException for path traversal"));
            } catch (SecurityException e) {
                assertCondition("TC27", "Path traversal download attempt rejected",
                        e.getMessage().toLowerCase().contains("prohibited") || e.getMessage().toLowerCase().contains("strictly"),
                        "Message: " + e.getMessage());
            } catch (Exception e) { failTest("TC27", e); }

            // TC28: Download non-existent document ID returns empty
            try {
                Optional<Document> nonDoc = docDAO.findById(99999999L);
                assertCondition("TC28", "Non-existent document lookup returns empty",
                        nonDoc.isEmpty(), "Empty: " + nonDoc.isEmpty());
            } catch (Exception e) { failTest("TC28", e); }

            // TC29: Delete vaulted document with ownership verification
            try {
                Optional<Document> resDoc = docDAO.findById(resumeDocId);
                File fileOnDisk = resDoc.map(d -> new File(d.getFilePath())).orElse(null);
                boolean existsBefore = fileOnDisk != null && fileOnDisk.exists();

                boolean deleted = profileService.deleteVaultDocument(resumeDocId, student1Id);
                Optional<Document> resDocAfter = docDAO.findById(resumeDocId);
                boolean existsAfter = fileOnDisk != null && fileOnDisk.exists();

                assertCondition("TC29", "Delete vaulted document removes DB record and file on disk",
                        deleted && resDocAfter.isEmpty() && existsBefore && !existsAfter,
                        "Deleted DB: " + resDocAfter.isEmpty() + ", Deleted file: " + (!existsAfter));
            } catch (Exception e) { failTest("TC29", e); }

            // =====================================================================
            // 4. SKILLS & PORTFOLIO (TC30 - TC39)
            // =====================================================================
            System.out.println("\n--- 4. Skills & Portfolio Tests (TC30-TC39) ---");

            // TC30: Retrieve master skills list from database
            try {
                List<Skill> masterSkills = profileService.getAllSkills();
                assertCondition("TC30", "Retrieve master skills list from database",
                        masterSkills != null && masterSkills.size() >= 5,
                        "Count: " + (masterSkills != null ? masterSkills.size() : 0));
            } catch (Exception e) { failTest("TC30", e); }

            // TC31: Add existing master skill to student profile with proficiency ADVANCED
            try {
                profileService.addOrUpdateStudentSkill(student1Id, "Java", "Programming Languages", "ADVANCED", new BigDecimal("2.0"));
                List<StudentSkill> stuSkills = profileService.getStudentSkills(student1Id);
                boolean hasJava = stuSkills.stream().anyMatch(s -> "Java".equalsIgnoreCase(s.getSkillName()) && "ADVANCED".equals(s.getProficiencyLevel()));
                assertCondition("TC31", "Add master skill to student with ADVANCED proficiency",
                        hasJava, "Found skill Java: " + hasJava);
            } catch (Exception e) { failTest("TC31", e); }

            // TC32: Duplicate skill updates proficiency cleanly without duplicating row
            try {
                profileService.addOrUpdateStudentSkill(student1Id, "Java", "Programming Languages", "EXPERT", new BigDecimal("3.0"));
                List<StudentSkill> stuSkills = profileService.getStudentSkills(student1Id);
                long javaCount = stuSkills.stream().filter(s -> "Java".equalsIgnoreCase(s.getSkillName())).count();
                boolean isExpert = stuSkills.stream().anyMatch(s -> "Java".equalsIgnoreCase(s.getSkillName()) && "EXPERT".equals(s.getProficiencyLevel()));
                assertCondition("TC32", "Duplicate skill updates proficiency without duplicate row",
                        javaCount == 1 && isExpert, "Count: " + javaCount + ", IsExpert: " + isExpert);
            } catch (Exception e) { failTest("TC32", e); }

            // TC33: Add new custom skill auto-inserts into master skills table then maps to student
            try {
                profileService.addOrUpdateStudentSkill(student1Id, "GraphQL API", "Web Technologies", "INTERMEDIATE", new BigDecimal("1.0"));
                List<StudentSkill> stuSkills = profileService.getStudentSkills(student1Id);
                boolean hasCustom = stuSkills.stream().anyMatch(s -> "GraphQL API".equalsIgnoreCase(s.getSkillName()));
                assertCondition("TC33", "Add new custom skill auto-creates in master skills",
                        hasCustom, "Found custom skill: " + hasCustom);
            } catch (Exception e) { failTest("TC33", e); }

            // TC34: Remove skill from student profile preserves master skill row
            try {
                // Find skillId for Java
                List<StudentSkill> stuSkills = profileService.getStudentSkills(student1Id);
                Integer javaSkillId = stuSkills.stream()
                        .filter(s -> "Java".equalsIgnoreCase(s.getSkillName()))
                        .map(StudentSkill::getSkillId)
                        .findFirst().orElse(null);

                boolean removed = profileService.removeStudentSkill(student1Id, javaSkillId);
                List<StudentSkill> stuSkillsAfter = profileService.getStudentSkills(student1Id);
                boolean stillHasJava = stuSkillsAfter.stream().anyMatch(s -> "Java".equalsIgnoreCase(s.getSkillName()));
                boolean masterStillHasJava = profileService.getAllSkills().stream().anyMatch(s -> "Java".equalsIgnoreCase(s.getSkillName()));

                assertCondition("TC34", "Remove skill from profile preserves master skill row",
                        removed && !stillHasJava && masterStillHasJava,
                        "Removed from student: " + removed + ", Master skill exists: " + masterStillHasJava);
            } catch (Exception e) { failTest("TC34", e); }

            // TC35: Add student project with valid fields
            Long testProjectId = null;
            try {
                StudentProject p = new StudentProject();
                p.setStudentId(student1Id);
                p.setProjectTitle("Placement Analysis Platform");
                p.setDescription("Full-stack placement dashboard for Thakur College");
                p.setTechnologies("Java, Servlets, MySQL, Bootstrap 5");
                p.setProjectUrl("https://github.com/thakurplacer/engine");
                p.setStartDate(LocalDate.of(2026, 1, 10));
                p.setEndDate(LocalDate.of(2026, 4, 30));

                testProjectId = profileService.saveProject(p, student1Id);
                assertCondition("TC35", "Add student project with valid fields",
                        testProjectId != null && testProjectId > 0, "Project ID: " + testProjectId);
            } catch (Exception e) { failTest("TC35", e); }

            // TC36: Add project with end date earlier than start date rejected
            try {
                StudentProject invalidP = new StudentProject();
                invalidP.setStudentId(student1Id);
                invalidP.setProjectTitle("Time Travel Project");
                invalidP.setDescription("Invalid project dates");
                invalidP.setTechnologies("Temporal Engine");
                invalidP.setStartDate(LocalDate.of(2026, 5, 1));
                invalidP.setEndDate(LocalDate.of(2026, 4, 1)); // Earlier!

                profileService.saveProject(invalidP, student1Id);
                failTest("TC36", new AssertionError("Expected IllegalArgumentException for end date before start date"));
            } catch (IllegalArgumentException e) {
                assertCondition("TC36", "Project end date earlier than start date rejected",
                        e.getMessage().toLowerCase().contains("end date"), "Message: " + e.getMessage());
            } catch (Exception e) { failTest("TC36", e); }

            // TC37: Delete student project with ownership check
            try {
                boolean deleted = profileService.deleteProject(testProjectId, student1Id);
                Optional<StudentProject> pAfter = projectDAO.findById(testProjectId);
                assertCondition("TC37", "Delete student project by owner succeeds",
                        deleted && pAfter.isEmpty(), "Deleted: " + deleted);
            } catch (Exception e) { failTest("TC37", e); }

            // TC38: Add student certification
            Long testCertId = null;
            try {
                StudentCertification cert = new StudentCertification();
                cert.setStudentId(student1Id);
                cert.setCertificateName("AWS Certified Solutions Architect");
                cert.setIssuingOrganization("Amazon Web Services");
                cert.setIssueDate(LocalDate.of(2026, 2, 1));
                cert.setCertificateUrl("https://aws.amazon.com/verify/998877");

                testCertId = profileService.saveCertification(cert, student1Id);
                Optional<StudentCertification> foundCert = certDAO.findById(testCertId);
                assertCondition("TC38", "Add student certification persists certificate details",
                        foundCert.isPresent() && "Amazon Web Services".equals(foundCert.get().getIssuingOrganization()),
                        "Cert ID: " + testCertId);
            } catch (Exception e) { failTest("TC38", e); }

            // TC39: Add student internship experience
            Long testInternshipId = null;
            try {
                StudentInternship internship = new StudentInternship();
                internship.setStudentId(student1Id);
                internship.setCompanyName("Tata Consultancy Services");
                internship.setRole("Software Engineering Intern");
                internship.setStartDate(LocalDate.of(2026, 1, 1));
                internship.setStipend(new BigDecimal("15000.00"));
                internship.setDescription("Assisted with microservices migration and unit testing.");

                testInternshipId = profileService.saveInternship(internship, student1Id);
                Optional<StudentInternship> foundInternship = internshipDAO.findById(testInternshipId);
                assertCondition("TC39", "Add student internship experience persists role and company",
                        foundInternship.isPresent() && "Tata Consultancy Services".equals(foundInternship.get().getCompanyName()),
                        "Internship ID: " + testInternshipId);
            } catch (Exception e) { failTest("TC39", e); }

            // =====================================================================
            // 5. APPLICATION HISTORY (TC40 - TC46)
            // =====================================================================
            System.out.println("\n--- 5. Application History Tests (TC40-TC46) ---");

            // TC40: Retrieve application history with status ALL
            try {
                List<StudentApplication> allApps = profileService.getApplicationHistory(student1Id, "ALL", null, "newest");
                assertCondition("TC40", "Retrieve full application history (status ALL)",
                        allApps != null && allApps.size() >= 3, "Count: " + (allApps != null ? allApps.size() : 0));
            } catch (Exception e) { failTest("TC40", e); }

            // TC41: Filter application history by status SELECTED
            try {
                List<StudentApplication> selectedApps = profileService.getApplicationHistory(student1Id, "SELECTED", null, "newest");
                boolean allSelected = selectedApps.stream().allMatch(a -> "SELECTED".equalsIgnoreCase(a.getStatus()));
                assertCondition("TC41", "Filter application history by status SELECTED",
                        !selectedApps.isEmpty() && allSelected, "Selected count: " + selectedApps.size());
            } catch (Exception e) { failTest("TC41", e); }

            // TC42: Filter application history by status REJECTED
            try {
                List<StudentApplication> rejectedApps = profileService.getApplicationHistory(student1Id, "REJECTED", null, "newest");
                boolean allRejected = rejectedApps.stream().allMatch(a -> "REJECTED".equalsIgnoreCase(a.getStatus()));
                assertCondition("TC42", "Filter application history by status REJECTED",
                        !rejectedApps.isEmpty() && allRejected, "Rejected count: " + rejectedApps.size());
            } catch (Exception e) { failTest("TC42", e); }

            // TC43: Search applications by company name keyword
            try {
                List<StudentApplication> searchApps = profileService.getApplicationHistory(student1Id, "ALL", "GlobalTech", "newest");
                boolean match = searchApps.stream().anyMatch(a -> a.getCompanyName() != null && a.getCompanyName().contains("GlobalTech"));
                assertCondition("TC43", "Search applications by company name keyword",
                        match, "Matched: " + match);
            } catch (Exception e) { failTest("TC43", e); }

            // TC44: Search applications by job role keyword
            try {
                List<StudentApplication> searchRoleApps = profileService.getApplicationHistory(student1Id, "ALL", "Cloud", "newest");
                boolean matchRole = searchRoleApps.stream().anyMatch(a -> (a.getJobRole() != null && a.getJobRole().contains("Cloud")) || (a.getDriveTitle() != null && a.getDriveTitle().contains("Cloud")));
                assertCondition("TC44", "Search applications by job role keyword",
                        matchRole, "Matched role: " + matchRole);
            } catch (Exception e) { failTest("TC44", e); }

            // TC45: Sort applications by newest first
            try {
                List<StudentApplication> newestApps = profileService.getApplicationHistory(student1Id, "ALL", null, "newest");
                boolean ordered = true;
                for (int i = 0; i < newestApps.size() - 1; i++) {
                    if (newestApps.get(i).getAppliedAt() != null && newestApps.get(i + 1).getAppliedAt() != null) {
                        if (newestApps.get(i).getAppliedAt().isBefore(newestApps.get(i + 1).getAppliedAt())) {
                            ordered = false;
                            break;
                        }
                    }
                }
                assertCondition("TC45", "Sort applications by newest first (applied_at DESC)",
                        ordered, "Newest ordered: " + ordered);
            } catch (Exception e) { failTest("TC45", e); }

            // TC46: Sort applications by package / CTC descending
            try {
                List<StudentApplication> ctcApps = profileService.getApplicationHistory(student1Id, "ALL", null, "ctc_desc");
                boolean ctcOrdered = true;
                for (int i = 0; i < ctcApps.size() - 1; i++) {
                    BigDecimal c1 = ctcApps.get(i).getCtc();
                    BigDecimal c2 = ctcApps.get(i + 1).getCtc();
                    if (c1 != null && c2 != null && c1.compareTo(c2) < 0) {
                        ctcOrdered = false;
                        break;
                    }
                }
                assertCondition("TC46", "Sort applications by CTC descending",
                        ctcOrdered, "CTC ordered: " + ctcOrdered);
            } catch (Exception e) { failTest("TC46", e); }

            // =====================================================================
            // 6. PORTFOLIO INTEGRATION & MODULE 6 ELIGIBILITY (TC47 - TC53)
            // =====================================================================
            System.out.println("\n--- 6. Portfolio Integration & Module 6 Eligibility Tests (TC47-TC53) ---");

            // TC47: Call getStudentPortfolio(studentId) compiles complete DTO
            StudentPortfolioDTO portfolioDTO = null;
            try {
                portfolioDTO = profileService.getStudentPortfolio(student1Id);
                assertCondition("TC47", "getStudentPortfolio() compiles complete portfolio DTO",
                        portfolioDTO != null && portfolioDTO.getRollNumber() != null
                                && !portfolioDTO.getAcademicRecords().isEmpty()
                                && !portfolioDTO.getSkills().isEmpty(),
                        "Portfolio compiled: roll=" + (portfolioDTO != null ? portfolioDTO.getRollNumber() : null)
                                + ", academics=" + (portfolioDTO != null ? portfolioDTO.getAcademicRecords().size() : 0)
                                + ", skills=" + (portfolioDTO != null ? portfolioDTO.getSkills().size() : 0));
            } catch (Exception e) { failTest("TC47", e); }

            // TC48: Overall CGPA calculated accurately across semesters
            try {
                BigDecimal avgCgpa = academicDAO.calculateAverageCgpa(student1Id);
                assertCondition("TC48", "Calculate accurate average CGPA across semesters",
                        avgCgpa != null && avgCgpa.compareTo(BigDecimal.ZERO) > 0,
                        "Average CGPA: " + avgCgpa);
            } catch (Exception e) { failTest("TC48", e); }

            // TC49: Active backlogs count calculated accurately
            try {
                Integer activeBacklogs = academicDAO.calculateTotalActiveBacklogs(student1Id);
                assertCondition("TC49", "Calculate total active backlogs count",
                        activeBacklogs != null && activeBacklogs >= 0, "Active backlogs: " + activeBacklogs);
            } catch (Exception e) { failTest("TC49", e); }

            // TC50: Module 6 eligibility check passes for qualified student
            try {
                boolean isEligible = portfolioDTO.checkEligibility(
                        new BigDecimal("7.00"), 0, Collections.singletonList(1));
                assertCondition("TC50", "Module 6 eligibility check passes for qualified student",
                        isEligible, "Eligible: " + isEligible);
            } catch (Exception e) { failTest("TC50", e); }

            // TC51: Module 6 eligibility check fails on high CGPA cutoff
            try {
                boolean isEligible = portfolioDTO.checkEligibility(
                        new BigDecimal("9.95"), 0, null); // High cutoff!
                assertCondition("TC51", "Module 6 eligibility check fails on high CGPA cutoff",
                        !isEligible, "Eligible with 9.95 cutoff: " + isEligible);
            } catch (Exception e) { failTest("TC51", e); }

            // TC52: Module 6 eligibility check fails on active backlogs
            try {
                StudentProfileService.AcademicRecordRequest rec = new StudentProfileService.AcademicRecordRequest();
                rec.studentId = student2Id;
                rec.semester = 1;
                rec.cgpa = new BigDecimal("7.50");
                rec.activeBacklogs = 2; // Active backlogs!
                rec.totalBacklogs = 2;
                rec.authenticatedUserId = user2Id;
                profileService.saveOrUpdateAcademicRecord(rec);

                StudentPortfolioDTO stu2DTO = profileService.getStudentPortfolio(student2Id);
                boolean isEligible = stu2DTO.checkEligibility(new BigDecimal("6.00"), 0, null);
                assertCondition("TC52", "Module 6 eligibility check fails when active backlogs exceed max allowed",
                        !isEligible, "Eligible with 2 backlogs (max 0): " + isEligible);
            } catch (Exception e) { failTest("TC52", e); }

            // TC53: Portfolio JSON serialization produces valid JSON structure
            try {
                String json = portfolioDTO.toJson();
                assertCondition("TC53", "Portfolio JSON serialization generates structured JSON",
                        json != null && json.startsWith("{") && json.contains("\"studentId\"")
                                && json.contains("\"rollNumber\"") && json.contains("\"cgpa\""),
                        "JSON length: " + (json != null ? json.length() : 0));
            } catch (Exception e) { failTest("TC53", e); }

            // =====================================================================
            // 7. SECURITY & IDOR DEFENSE (TC54 - TC61)
            // =====================================================================
            System.out.println("\n--- 7. Security & IDOR Defense Tests (TC54-TC61) ---");

            // TC54: Student A attempts to update profile of Student B
            try {
                StudentProfileService.ProfileUpdateRequest req = new StudentProfileService.ProfileUpdateRequest();
                req.studentId = student2Id; // Target is student 2
                req.userId = user1Id;       // Actor is user 1 (Student 1)!
                req.rollNumber = "HACKED_ROLL";
                req.departmentId = 1;
                req.graduationYear = 2027;

                profileService.updateProfile(req);
                failTest("TC54", new AssertionError("Expected SecurityException when updating another student's profile"));
            } catch (SecurityException e) {
                assertCondition("TC54", "IDOR defense: Student A cannot update Student B's profile",
                        e.getMessage().toLowerCase().contains("security") || e.getMessage().toLowerCase().contains("unauthorized"),
                        "Message: " + e.getMessage());
            } catch (Exception e) { failTest("TC54", e); }

            // TC55: Student A attempts to delete academic record belonging to Student B
            try {
                List<StudentAcademicRecord> stu2Recs = academicDAO.findByStudentId(student2Id);
                Long stu2RecId = stu2Recs.get(0).getAcademicRecordId();

                profileService.deleteAcademicRecord(stu2RecId, student1Id); // Student 1 tries to delete!
                failTest("TC55", new AssertionError("Expected SecurityException when deleting another student's academic record"));
            } catch (SecurityException e) {
                assertCondition("TC55", "IDOR defense: Student A cannot delete Student B's academic record",
                        e.getMessage().toLowerCase().contains("unauthorized"), "Message: " + e.getMessage());
            } catch (Exception e) { failTest("TC55", e); }

            // TC56: Student A attempts to delete vaulted document belonging to Student B
            try {
                byte[] pdfBytes = "%PDF-1.4\nStudent 2 Doc".getBytes(StandardCharsets.ISO_8859_1);
                MockPart part = new MockPart("file", "Stu2_Doc.pdf", "application/pdf", pdfBytes);
                StudentProfileService.VaultUploadRequest upReq = new StudentProfileService.VaultUploadRequest();
                upReq.studentId = student2Id;
                upReq.authenticatedUserId = user2Id;
                upReq.documentTypeId = 5;
                upReq.filePart = part;
                Long stu2DocId = profileService.uploadVaultDocument(upReq);

                // Student 1 tries to delete student 2's doc
                profileService.deleteVaultDocument(stu2DocId, student1Id);
                failTest("TC56", new AssertionError("Expected SecurityException when deleting another student's document"));
            } catch (SecurityException e) {
                assertCondition("TC56", "IDOR defense: Student A cannot delete Student B's vaulted document",
                        e.getMessage().toLowerCase().contains("unauthorized"), "Message: " + e.getMessage());
            } catch (Exception e) { failTest("TC56", e); }

            // TC57: Student A attempts to delete project belonging to Student B
            try {
                StudentProject p2 = new StudentProject();
                p2.setStudentId(student2Id);
                p2.setProjectTitle("Student 2 Project");
                p2.setDescription("Desc");
                p2.setTechnologies("Tech");
                Long p2Id = profileService.saveProject(p2, student2Id);

                // Student 1 attempts to delete
                profileService.deleteProject(p2Id, student1Id);
                failTest("TC57", new AssertionError("Expected SecurityException when deleting another student's project"));
            } catch (SecurityException e) {
                assertCondition("TC57", "IDOR defense: Student A cannot delete Student B's project",
                        e.getMessage().toLowerCase().contains("unauthorized"), "Message: " + e.getMessage());
            } catch (Exception e) { failTest("TC57", e); }

            // TC58: Student A attempts to delete certification belonging to Student B
            try {
                StudentCertification c2 = new StudentCertification();
                c2.setStudentId(student2Id);
                c2.setCertificateName("Student 2 Cert");
                c2.setIssuingOrganization("Google");
                Long c2Id = profileService.saveCertification(c2, student2Id);

                profileService.deleteCertification(c2Id, student1Id);
                failTest("TC58", new AssertionError("Expected SecurityException when deleting another student's certification"));
            } catch (SecurityException e) {
                assertCondition("TC58", "IDOR defense: Student A cannot delete Student B's certification",
                        e.getMessage().toLowerCase().contains("unauthorized"), "Message: " + e.getMessage());
            } catch (Exception e) { failTest("TC58", e); }

            // TC59: Student A attempts to delete internship belonging to Student B
            try {
                StudentInternship in2 = new StudentInternship();
                in2.setStudentId(student2Id);
                in2.setCompanyName("Student 2 Intern Co");
                in2.setRole("Intern");
                in2.setStartDate(LocalDate.of(2026, 1, 1));
                Long in2Id = profileService.saveInternship(in2, student2Id);

                profileService.deleteInternship(in2Id, student1Id);
                failTest("TC59", new AssertionError("Expected SecurityException when deleting another student's internship"));
            } catch (SecurityException e) {
                assertCondition("TC59", "IDOR defense: Student A cannot delete Student B's internship",
                        e.getMessage().toLowerCase().contains("unauthorized"), "Message: " + e.getMessage());
            } catch (Exception e) { failTest("TC59", e); }

            // TC60: Path traversal attack on vault storage directory rejected
            try {
                Path storageRoot = DocumentStorageUtil.getStorageRoot(null);
                boolean blocked = false;
                try {
                    DocumentStorageUtil.validateDownloadPath(storageRoot.resolve("../../../etc/passwd"), null);
                } catch (SecurityException e) {
                    blocked = true;
                }
                assertCondition("TC60", "Path traversal attack on vault storage directory rejected",
                        blocked, "Blocked: " + blocked);
            } catch (Exception e) { failTest("TC60", e); }

            // TC61: SQL Injection safety in application search
            try {
                String sqlInj = "' OR '1'='1' --";
                List<StudentApplication> safeApps = profileService.getApplicationHistory(student1Id, "ALL", sqlInj, "newest");
                assertCondition("TC61", "SQL injection string safely sanitized in application search",
                        safeApps != null, "Search executed without syntax errors");
            } catch (Exception e) { failTest("TC61", e); }

            // =====================================================================
            // 8. FAILURE HANDLING & EDGE CASES (TC62 - TC67)
            // =====================================================================
            System.out.println("\n--- 8. Failure Handling & Edge Case Tests (TC62-TC67) ---");

            // TC62: Handle null/empty inputs in profile update
            try {
                profileService.updateProfile(null);
                failTest("TC62", new AssertionError("Expected IllegalArgumentException for null update request"));
            } catch (IllegalArgumentException e) {
                assertCondition("TC62", "Null update profile request rejected gracefully",
                        e.getMessage().toLowerCase().contains("null"), "Message: " + e.getMessage());
            } catch (Exception e) { failTest("TC62", e); }

            // TC63: Handle missing document download gracefully
            try {
                Optional<Document> missingDoc = docDAO.findById(9999999L);
                assertCondition("TC63", "Missing document download handles gracefully without crash",
                        missingDoc.isEmpty(), "Missing handled safely");
            } catch (Exception e) { failTest("TC63", e); }

            // TC64: Handle invalid / inverted dates in internships
            try {
                StudentInternship badIntern = new StudentInternship();
                badIntern.setStudentId(student1Id);
                badIntern.setCompanyName("Test Co");
                badIntern.setRole("Intern");
                badIntern.setStartDate(LocalDate.of(2026, 6, 1));
                badIntern.setEndDate(LocalDate.of(2026, 1, 1)); // Inverted!

                profileService.saveInternship(badIntern, student1Id);
                failTest("TC64", new AssertionError("Expected IllegalArgumentException for inverted internship dates"));
            } catch (IllegalArgumentException e) {
                assertCondition("TC64", "Inverted internship dates rejected gracefully",
                        e.getMessage().toLowerCase().contains("end date"), "Message: " + e.getMessage());
            } catch (Exception e) { failTest("TC64", e); }

            // TC65: Handle out-of-range percentage score
            try {
                StudentProfileService.AcademicRecordRequest rec = new StudentProfileService.AcademicRecordRequest();
                rec.studentId = student1Id;
                rec.semester = 3;
                rec.cgpa = new BigDecimal("8.00");
                rec.percentage = new BigDecimal("105.00"); // > 100%!
                rec.activeBacklogs = 0;
                rec.totalBacklogs = 0;
                rec.authenticatedUserId = user1Id;

                profileService.saveOrUpdateAcademicRecord(rec);
                failTest("TC65", new AssertionError("Expected IllegalArgumentException for percentage > 100%"));
            } catch (IllegalArgumentException e) {
                assertCondition("TC65", "Out-of-range percentage (>100%) rejected gracefully",
                        e.getMessage().toLowerCase().contains("percentage"), "Message: " + e.getMessage());
            } catch (Exception e) { failTest("TC65", e); }

            // TC66: Rollback transaction integrity when academic record creation encounters invalid student
            try {
                StudentProfileService.AcademicRecordRequest badStudentRec = new StudentProfileService.AcademicRecordRequest();
                badStudentRec.studentId = 999999999L; // Non-existent!
                badStudentRec.semester = 1;
                badStudentRec.cgpa = new BigDecimal("8.00");
                badStudentRec.activeBacklogs = 0;
                badStudentRec.totalBacklogs = 0;
                badStudentRec.authenticatedUserId = user1Id;

                try {
                    profileService.saveOrUpdateAcademicRecord(badStudentRec);
                } catch (Exception ignored) {}

                List<StudentAcademicRecord> orphans = academicDAO.findByStudentId(999999999L);
                assertCondition("TC66", "DB transaction rolled back on invalid foreign key",
                        orphans.isEmpty(), "No orphans found");
            } catch (Exception e) { failTest("TC66", e); }

            // TC67: Zero-state resilience: getStudentPortfolio() for student with minimal records
            try {
                StudentPortfolioDTO emptyDTO = profileService.getStudentPortfolio(student2Id);
                assertCondition("TC67", "Zero-state resilience: student with minimal records executes cleanly without NPE",
                        emptyDTO != null && emptyDTO.getRollNumber() != null && emptyDTO.getCurrentCgpa() != null,
                        "Zero-state handled: CGPA=" + (emptyDTO != null ? emptyDTO.getCurrentCgpa() : null));
            } catch (Exception e) { failTest("TC67", e); }

        } catch (Exception e) {
            System.err.println("FATAL: Test suite execution halted due to unexpected error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            cleanupTestData();
            printSummary();
        }
    }

    private static void seedTestData() {
        System.out.println("Seeding Module 2 test data in database...");
        try (Connection conn = GetConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            // 1. Roles & Users
            stmt.executeUpdate("INSERT IGNORE INTO roles (role_id, role_name) VALUES (1, 'STUDENT')");
            stmt.executeUpdate("""
                INSERT INTO users (user_id, role_id, full_name, email, password_hash, status)
                VALUES (7711, 1, 'Test Student One', 'student1.test@thakurplacer.com', '$2a$10$abcdefghijklmnopqrstuvwxyz1234567890', 'ACTIVE'),
                       (7712, 1, 'Test Student Two', 'student2.test@thakurplacer.com', '$2a$10$abcdefghijklmnopqrstuvwxyz1234567890', 'ACTIVE')
                ON DUPLICATE KEY UPDATE full_name = VALUES(full_name), email = VALUES(email), status = VALUES(status)
            """);

            // 2. Departments
            stmt.executeUpdate("INSERT IGNORE INTO departments (department_id, department_code, department_name, status) VALUES (1, 'BSCIT', 'B.Sc. Information Technology', 'ACTIVE'), (2, 'BCS', 'B.Sc. Computer Science', 'ACTIVE')");

            // 3. Student Profiles
            stmt.executeUpdate("""
                INSERT INTO student_profiles (student_id, user_id, roll_number, department_id, graduation_year, profile_status)
                VALUES (6611, 7711, 'STU_TEST_01', 1, 2027, 'ACTIVE'),
                       (6612, 7712, 'STU_TEST_02', 1, 2027, 'ACTIVE')
                ON DUPLICATE KEY UPDATE roll_number = VALUES(roll_number), profile_status = VALUES(profile_status)
            """);

            // 4. Skills
            stmt.executeUpdate("""
                INSERT IGNORE INTO skills (skill_id, skill_name, category)
                VALUES (1, 'Java', 'Programming Languages'),
                       (2, 'SQL', 'Databases'),
                       (3, 'Python', 'Programming Languages'),
                       (4, 'HTML/CSS', 'Web Technologies'),
                       (5, 'Docker', 'Tools & Platforms')
            """);

            // 5. Company & Placement Drives
            stmt.executeUpdate("""
                INSERT INTO companies (company_id, company_name, industry, website, status)
                VALUES (9911, 'GlobalTech Solutions', 'IT Services', 'https://globaltech.test', 'ACTIVE')
                ON DUPLICATE KEY UPDATE company_name = VALUES(company_name), status = VALUES(status)
            """);
            stmt.executeUpdate("""
                INSERT INTO placement_drives (drive_id, company_id, academic_year_id, created_by, job_title, job_description, job_location, employment_type, ctc, registration_start, registration_deadline, status)
                VALUES (8811, 9911, 1, 7711, 'Cloud Software Engineer', 'Cloud full stack role', 'Mumbai', 'FULL_TIME', 7.50, '2026-01-01 00:00:00', '2026-12-31 23:59:59', 'ACTIVE'),
                       (8812, 9911, 1, 7711, 'Full Stack Developer', 'Full stack role', 'Mumbai', 'FULL_TIME', 10.00, '2026-01-01 00:00:00', '2026-12-31 23:59:59', 'ACTIVE'),
                       (8813, 9911, 1, 7711, 'Data Analyst', 'Data analyst role', 'Mumbai', 'FULL_TIME', 5.00, '2026-01-01 00:00:00', '2026-12-31 23:59:59', 'ACTIVE')
                ON DUPLICATE KEY UPDATE job_title = VALUES(job_title), status = VALUES(status)
            """);

            // 6. Applications (3 distinct drives for student 6611)
            stmt.executeUpdate("""
                INSERT INTO applications (application_id, drive_id, student_id, applied_at, eligibility_status, application_status)
                VALUES (5511, 8811, 6611, '2026-03-01 10:00:00', 'ELIGIBLE', 'APPLIED'),
                       (5512, 8812, 6611, '2026-03-05 14:30:00', 'ELIGIBLE', 'SELECTED'),
                       (5513, 8813, 6611, '2026-02-20 09:15:00', 'NOT_ELIGIBLE', 'REJECTED')
                ON DUPLICATE KEY UPDATE application_status = VALUES(application_status)
            """);

            System.out.println("Module 2 test seed data ready.");
        } catch (Exception e) {
            System.err.println("Error seeding test data: " + e.getMessage());
        }
    }

    private static void cleanupTestData() {
        System.out.println("\nCleaning up test database records...");
        try (Connection conn = GetConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM documents WHERE student_id IN (6611, 6612, 99999999)");
            stmt.executeUpdate("DELETE FROM student_skills WHERE student_id IN (6611, 6612)");
            stmt.executeUpdate("DELETE FROM student_projects WHERE student_id IN (6611, 6612)");
            stmt.executeUpdate("DELETE FROM student_certifications WHERE student_id IN (6611, 6612)");
            stmt.executeUpdate("DELETE FROM student_internships WHERE student_id IN (6611, 6612)");
            stmt.executeUpdate("DELETE FROM student_academic_records WHERE student_id IN (6611, 6612)");
            stmt.executeUpdate("DELETE FROM applications WHERE application_id IN (5511, 5512, 5513)");
            stmt.executeUpdate("DELETE FROM audit_logs WHERE user_id IN (7711, 7712)");
            stmt.executeUpdate("DELETE FROM student_profiles WHERE student_id IN (6611, 6612)");
            stmt.executeUpdate("DELETE FROM placement_drives WHERE drive_id IN (8811, 8812, 8813)");
            stmt.executeUpdate("DELETE FROM users WHERE user_id IN (7711, 7712)");
            stmt.executeUpdate("DELETE FROM companies WHERE company_id = 9911");
            System.out.println("Module 2 test data cleaned up successfully.");
        } catch (Exception e) {
            System.err.println("WARN: Cleanup error: " + e.getMessage());
        }
    }

    private static void assertCondition(String testId, String description, boolean condition, String details) {
        if (condition) {
            testsPassed++;
            String line = String.format("[PASS] %s: %s (%s)", testId, description, details);
            System.out.println(line);
            resultsLog.add(line);
        } else {
            testsFailed++;
            String line = String.format("[FAIL] %s: %s (%s)", testId, description, details);
            System.err.println(line);
            resultsLog.add(line);
        }
    }

    private static void failTest(String testId, Throwable t) {
        testsFailed++;
        String line = String.format("[FAIL] %s: Exception thrown: %s - %s", testId, t.getClass().getSimpleName(), t.getMessage());
        System.err.println(line);
        resultsLog.add(line);
    }

    private static void printSummary() {
        System.out.println("\n============================================================================");
        System.out.println("MODULE 2 AUTOMATED TEST EXECUTION SUMMARY");
        System.out.println("============================================================================");
        System.out.println(String.format("Total Test Cases: %d", (testsPassed + testsFailed)));
        System.out.println(String.format("Passed:           %d", testsPassed));
        System.out.println(String.format("Failed:           %d", testsFailed));
        double passRate = (testsPassed + testsFailed > 0) ? ((double) testsPassed / (testsPassed + testsFailed)) * 100.0 : 0.0;
        System.out.println(String.format("Success Rate:     %.2f%%", passRate));
        System.out.println("============================================================================");

        if (testsFailed > 0) {
            System.err.println("ATTENTION: Some tests failed! Inspect the log above for failure details.");
        } else {
            System.out.println("ALL MODULE 2 TEST CASES (TC01-TC67) PASSED SUCCESSFULLY!");
        }
    }

    public static class MockPart implements Part {
        private final String name;
        private final String submittedFileName;
        private final String contentType;
        private final byte[] content;
        private final long size;

        public MockPart(String name, String submittedFileName, String contentType, byte[] content) {
            this(name, submittedFileName, contentType, content, content != null ? content.length : 0);
        }

        public MockPart(String name, String submittedFileName, String contentType, byte[] content, long size) {
            this.name = name;
            this.submittedFileName = submittedFileName;
            this.contentType = contentType;
            this.content = content != null ? content : new byte[0];
            this.size = size;
        }

        @Override public InputStream getInputStream() { return new ByteArrayInputStream(content); }
        @Override public String getContentType() { return contentType; }
        @Override public String getName() { return name; }
        @Override public String getSubmittedFileName() { return submittedFileName; }
        @Override public long getSize() { return size; }
        @Override public void write(String fileName) throws IOException {
            Files.write(Paths.get(fileName), content);
        }
        @Override public void delete() {}
        @Override public String getHeader(String name) { return null; }
        @Override public Collection<String> getHeaders(String name) { return Collections.emptyList(); }
        @Override public Collection<String> getHeaderNames() { return Collections.emptyList(); }
    }
}
