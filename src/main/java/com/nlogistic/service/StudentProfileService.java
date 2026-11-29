package com.nlogistic.service;

import com.nlogistic.dao.*;
import com.nlogistic.dao.impl.*;
import com.nlogistic.db_config.GetConnection;
import com.nlogistic.model.*;
import com.nlogistic.util.DocumentStorageUtil;
import com.nlogistic.util.FileValidationUtil;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;
import java.util.regex.Pattern;

public class StudentProfileService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[6-9]\\d{9}$");
    private static final Pattern URL_PATTERN = Pattern
            .compile("^(https?://|www\\.)[\\w\\d:#@%/;$()~_?\\+-=\\\\\\.&]+$");

    private final StudentDAO studentDAO;
    private final DepartmentDAO departmentDAO;
    private final StudentAcademicDAO academicDAO;
    private final StudentSkillDAO skillDAO;
    private final StudentProjectDAO projectDAO;
    private final StudentCertificationDAO certificationDAO;
    private final StudentInternshipDAO internshipDAO;
    private final StudentApplicationDAO applicationDAO;
    private final DocumentDAO documentDAO;
    private final AuditService auditService;

    public StudentProfileService() {
        this.studentDAO = new StudentDAOImpl();
        this.departmentDAO = new DepartmentDAOImpl();
        this.academicDAO = new StudentAcademicDAOImpl();
        this.skillDAO = new StudentSkillDAOImpl();
        this.projectDAO = new StudentProjectDAOImpl();
        this.certificationDAO = new StudentCertificationDAOImpl();
        this.internshipDAO = new StudentInternshipDAOImpl();
        this.applicationDAO = new StudentApplicationDAOImpl();
        this.documentDAO = new DocumentDAOImpl();
        this.auditService = new AuditService();
    }

    public StudentProfileService(StudentDAO studentDAO, DepartmentDAO departmentDAO,
            StudentAcademicDAO academicDAO, StudentSkillDAO skillDAO,
            StudentProjectDAO projectDAO, StudentCertificationDAO certificationDAO,
            StudentInternshipDAO internshipDAO, StudentApplicationDAO applicationDAO,
            DocumentDAO documentDAO, AuditService auditService) {
        this.studentDAO = studentDAO;
        this.departmentDAO = departmentDAO;
        this.academicDAO = academicDAO;
        this.skillDAO = skillDAO;
        this.projectDAO = projectDAO;
        this.certificationDAO = certificationDAO;
        this.internshipDAO = internshipDAO;
        this.applicationDAO = applicationDAO;
        this.documentDAO = documentDAO;
        this.auditService = auditService;
    }

    // =========================================================================
    // 1. STUDENT PROFILE MANAGEMENT
    // =========================================================================

    public Optional<StudentProfile> getStudentProfileByUserId(Long userId) {
        if (userId == null || userId <= 0)
            return Optional.empty();
        Optional<StudentProfile> opt = studentDAO.findByUserId(userId);
        opt.ifPresent(this::enrichProfileHighlights);
        return opt;
    }

    public Optional<StudentProfile> getStudentProfileById(Long studentId) {
        if (studentId == null || studentId <= 0)
            return Optional.empty();
        Optional<StudentProfile> opt = studentDAO.findById(studentId);
        opt.ifPresent(this::enrichProfileHighlights);
        return opt;
    }

    private void enrichProfileHighlights(StudentProfile p) {
        if (p == null || p.getStudentId() == null)
            return;
        p.setCurrentCgpa(academicDAO.calculateAverageCgpa(p.getStudentId()));
        p.setActiveBacklogs(academicDAO.calculateTotalActiveBacklogs(p.getStudentId()));
        p.setTotalBacklogs(academicDAO.calculateTotalBacklogs(p.getStudentId()));
        p.setResumeAvailable(documentDAO.findLatestResumeByStudentId(p.getStudentId()).isPresent());
        p.setTotalApplications(applicationDAO.countApplicationsByStudentId(p.getStudentId()));
        p.setSkillsCount(skillDAO.findSkillsByStudentId(p.getStudentId()).size());
        p.setProjectsCount(projectDAO.findByStudentId(p.getStudentId()).size());
        p.setCertificationsCount(certificationDAO.findByStudentId(p.getStudentId()).size());
        p.setInternshipsCount(internshipDAO.findByStudentId(p.getStudentId()).size());
    }

    public static class ProfileUpdateRequest {
        public Long studentId;
        public Long userId;
        public String fullName;
        public String email;
        public String phone;
        public String rollNumber;
        public Integer departmentId;
        public Integer graduationYear;
        public LocalDate dateOfBirth;
        public String gender;
        public String address;
        public HttpServletRequest httpRequest;
    }

    public void updateProfile(ProfileUpdateRequest req) {
        if (req == null)
            throw new IllegalArgumentException("Profile update request cannot be null.");
        if (req.studentId == null || req.studentId <= 0) {
            throw new IllegalArgumentException("Student ID is required.");
        }
        if (req.userId == null || req.userId <= 0) {
            throw new IllegalArgumentException("User ID is required.");
        }

        // Verify existence
        Optional<StudentProfile> existingOpt = studentDAO.findById(req.studentId);
        if (existingOpt.isEmpty()) {
            throw new NoSuchElementException("Student profile ID #" + req.studentId + " does not exist.");
        }
        StudentProfile existing = existingOpt.get();
        if (!existing.getUserId().equals(req.userId)) {
            throw new SecurityException("Security violation: Attempted to edit another student's profile.");
        }

        // Server-Side Validations
        if (req.fullName == null || req.fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (req.fullName.trim().length() > 100) {
            throw new IllegalArgumentException("Full name must not exceed 100 characters.");
        }

        if (req.phone != null && !req.phone.trim().isEmpty()) {
            String cleanPhone = req.phone.trim();
            if (!PHONE_PATTERN.matcher(cleanPhone).matches()) {
                throw new IllegalArgumentException(
                        "Invalid mobile number format. Must be a 10-digit number starting with 6-9.");
            }
        }

        // Roll number validation and normalization (Part 4)
        String cleanRoll = normalizeAndValidateRollNumber(req.rollNumber, req.studentId, existing.getRollNumber());

        if (req.departmentId == null || req.departmentId <= 0) {
            throw new IllegalArgumentException("Department selection is required.");
        }
        if (departmentDAO.findById(req.departmentId).isEmpty()) {
            throw new IllegalArgumentException("Selected department ID does not exist.");
        }

        if (req.graduationYear == null || req.graduationYear < 2020 || req.graduationYear > 2035) {
            throw new IllegalArgumentException("Invalid graduation year. Must be between 2020 and 2035.");
        }

        if (req.dateOfBirth != null && req.dateOfBirth.isAfter(LocalDate.now().minusYears(15))) {
            throw new IllegalArgumentException("Invalid date of birth. Student must be at least 15 years old.");
        }

        if (req.address != null && req.address.trim().length() > 500) {
            throw new IllegalArgumentException("Address cannot exceed 500 characters.");
        }

        // Execute Transaction
        try (Connection conn = GetConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Update User details
                studentDAO.updateUserPersonalDetails(req.userId, req.fullName.trim(),
                        req.phone != null ? req.phone.trim() : null, conn);

                // Update Student Profile
                existing.setRollNumber(cleanRoll);
                existing.setDepartmentId(req.departmentId);
                existing.setDateOfBirth(req.dateOfBirth);
                existing.setGender(req.gender != null ? req.gender.trim() : null);
                existing.setAddress(req.address != null ? req.address.trim() : null);
                existing.setGraduationYear(req.graduationYear);
                studentDAO.updateStudentProfile(existing, conn);

                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error occurred while updating profile: " + e.getMessage(), e);
        }

        // Audit Log after transaction commits cleanly to avoid lock contention
        try {
            auditService.logAction(req.userId, "STUDENT_PROFILE_UPDATED", "student_profiles", req.studentId,
                    null, "Updated student profile details for Roll No: " + cleanRoll, req.httpRequest);
        } catch (Exception ignored) {
        }
    }

    /**
     * Normalizes and validates roll number format according to TCSC B.Sc. IT convention:
     * - Fixed prefix: 2617
     * - Two-digit suffix: 00..99
     * - Leading zeros preserved (e.g. 9 -> 261709, 09 -> 261709, 3 -> 261703)
     * - Uniqueness checked against other students in database
     * - Preserves unchanged roll numbers during non-roll profile edits
     */
    public String normalizeAndValidateRollNumber(String rawRoll, Long excludeStudentId, String currentRollNumber) {
        if (rawRoll == null || rawRoll.trim().isEmpty()) {
            throw new IllegalArgumentException("Roll number is required.");
        }
        String clean = rawRoll.trim();

        // If keeping existing roll number unchanged, allow without re-normalizing legacy IDs
        if (currentRollNumber != null && clean.equalsIgnoreCase(currentRollNumber.trim())) {
            return clean;
        }

        String normalized;
        if (clean.matches("^\\d{1,2}$")) {
            int suffix = Integer.parseInt(clean);
            if (suffix < 0 || suffix > 99) {
                throw new IllegalArgumentException("Roll number suffix must be between 00 and 99.");
            }
            normalized = String.format("2617%02d", suffix);
        } else if (clean.matches("^2617\\d{2}$")) {
            normalized = clean;
        } else if (clean.startsWith("STU_") || clean.startsWith("STU")) {
            // Permitted legacy / development test format
            normalized = clean;
        } else {
            if (clean.length() == 6 && !clean.startsWith("2617")) {
                throw new IllegalArgumentException("Invalid roll number prefix. Roll numbers must start with prefix '2617' (e.g. 261709).");
            }
            throw new IllegalArgumentException("Invalid roll number format. Roll numbers must follow the 6-digit format '2617XX' (or 1-2 digit suffix).");
        }

        if (studentDAO.isRollNumberTaken(normalized, excludeStudentId)) {
            throw new IllegalArgumentException("Roll number '" + normalized + "' is already assigned to another student.");
        }

        return normalized;
    }

    public String normalizeAndValidateRollNumber(String rawRoll, Long excludeStudentId) {
        return normalizeAndValidateRollNumber(rawRoll, excludeStudentId, null);
    }

    /**
     * Uploads and persists student profile photo.
     * Enforces image validation, secure directory resolution outside web root,
     * deletes previous photo file, records relative path in database and audit log.
     */
    public String saveProfilePhoto(Long studentId, Long userId, Part photoPart, ServletContext servletContext, HttpServletRequest httpRequest) {
        if (studentId == null || studentId <= 0) {
            throw new IllegalArgumentException("Student ID is required.");
        }
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("User ID is required.");
        }

        Optional<StudentProfile> spOpt = studentDAO.findById(studentId);
        if (spOpt.isEmpty() || !spOpt.get().getUserId().equals(userId)) {
            throw new SecurityException("Unauthorized: Cannot update profile photo for another student.");
        }
        StudentProfile current = spOpt.get();

        // Validate image content, magic bytes, extension, dimensions, size
        FileValidationUtil.validateProfilePhoto(photoPart);

        Path storageRoot = DocumentStorageUtil.getStorageRoot(servletContext);
        Path targetDir = DocumentStorageUtil.resolveStudentProfilePhotoDirectory(storageRoot, studentId);
        DocumentStorageUtil.validatePathInsideRoot(targetDir, storageRoot);

        try {
            if (!Files.exists(targetDir)) {
                Files.createDirectories(targetDir);
            }

            // Remove previous photo file if one exists
            if (current.getPhotoUrl() != null && !current.getPhotoUrl().trim().isEmpty()) {
                try {
                    Path oldPhoto = storageRoot.resolve(current.getPhotoUrl()).normalize();
                    if (Files.exists(oldPhoto) && Files.isRegularFile(oldPhoto)) {
                        Files.delete(oldPhoto);
                    }
                } catch (Exception ignored) {}
            }

            String ext = FileValidationUtil.getFileExtension(FileValidationUtil.sanitizeFileName(photoPart.getSubmittedFileName()));
            if (ext.isEmpty()) ext = ".jpg";
            String storedFileName = "photo_" + UUID.randomUUID().toString() + ext;
            Path targetFile = targetDir.resolve(storedFileName).normalize();
            DocumentStorageUtil.validatePathInsideRoot(targetFile, storageRoot);

            try (InputStream in = photoPart.getInputStream()) {
                Files.copy(in, targetFile, StandardCopyOption.REPLACE_EXISTING);
            }

            String relativePath = storageRoot.relativize(targetFile).toString().replace('\\', '/');

            // Persist to MySQL
            studentDAO.updatePhotoUrl(studentId, relativePath);

            // Record in documents table under PROFILE_PHOTO type (10)
            try {
                Document doc = new Document();
                doc.setDocumentTypeId(10);
                doc.setStudentId(studentId);
                doc.setUploadedBy(userId);
                doc.setOriginalFileName(FileValidationUtil.sanitizeFileName(photoPart.getSubmittedFileName()));
                doc.setStoredFileName(storedFileName);
                doc.setFilePath(relativePath);
                doc.setMimeType(photoPart.getContentType() != null ? photoPart.getContentType() : "image/jpeg");
                doc.setFileSize(photoPart.getSize());
                documentDAO.createDocument(doc);
            } catch (Exception ignored) {
            }

            auditService.logAction(userId, "PROFILE_PHOTO_UPLOADED", "student_profiles", studentId,
                    null, "Uploaded profile photo: " + storedFileName, httpRequest);

            return relativePath;
        } catch (IOException e) {
            throw new RuntimeException("Failed to save profile photo: " + e.getMessage(), e);
        }
    }

    /**
     * Removes profile photo, deletes file from disk, clears MySQL column,
     * and returns the student to default initial avatar.
     */
    public boolean removeProfilePhoto(Long studentId, Long userId, ServletContext servletContext, HttpServletRequest httpRequest) {
        if (studentId == null || studentId <= 0) {
            throw new IllegalArgumentException("Student ID is required.");
        }
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("User ID is required.");
        }

        Optional<StudentProfile> spOpt = studentDAO.findById(studentId);
        if (spOpt.isEmpty() || !spOpt.get().getUserId().equals(userId)) {
            throw new SecurityException("Unauthorized: Cannot remove profile photo for another student.");
        }
        StudentProfile current = spOpt.get();

        if (current.getPhotoUrl() != null && !current.getPhotoUrl().trim().isEmpty()) {
            Path storageRoot = DocumentStorageUtil.getStorageRoot(servletContext);
            try {
                Path photoFile = storageRoot.resolve(current.getPhotoUrl()).normalize();
                if (Files.exists(photoFile) && Files.isRegularFile(photoFile)) {
                    Files.delete(photoFile);
                }
            } catch (Exception ignored) {}
        }

        boolean updated = studentDAO.updatePhotoUrl(studentId, null);
        auditService.logAction(userId, "PROFILE_PHOTO_REMOVED", "student_profiles", studentId,
                null, "Removed profile photo and reverted to default avatar", httpRequest);
        return updated;
    }

    /**
     * Safely retrieves the on-disk Path to the student's profile photo.
     */
    public Optional<Path> getProfilePhotoPath(Long studentId, ServletContext servletContext) {
        if (studentId == null || studentId <= 0) return Optional.empty();
        Optional<StudentProfile> spOpt = studentDAO.findById(studentId);
        if (spOpt.isEmpty() || spOpt.get().getPhotoUrl() == null || spOpt.get().getPhotoUrl().trim().isEmpty()) {
            return Optional.empty();
        }
        Path storageRoot = DocumentStorageUtil.getStorageRoot(servletContext);
        Path file = storageRoot.resolve(spOpt.get().getPhotoUrl()).normalize();
        if (Files.exists(file) && Files.isRegularFile(file)) {
            return Optional.of(file);
        }
        Path fallback = DocumentStorageUtil.findFallbackFile(file.getFileName().toString(), servletContext);
        if (fallback != null && Files.exists(fallback)) {
            return Optional.of(fallback);
        }
        return Optional.empty();
    }

    // =========================================================================
    // 2. ACADEMIC INFORMATION MANAGEMENT
    // =========================================================================

    public List<StudentAcademicRecord> getAcademicRecords(Long studentId) {
        return academicDAO.findByStudentId(studentId);
    }

    public static class AcademicRecordRequest {
        public Long academicRecordId;
        public Long studentId;
        public Integer academicYearId;
        public Integer semester;
        public BigDecimal cgpa;
        public BigDecimal percentage;
        public Integer activeBacklogs;
        public Integer totalBacklogs;
        public Long authenticatedUserId;
        public HttpServletRequest httpRequest;

        public String examRollNumber;
        public String examSeatNumber;
        public String examSession;
        public String examMonthYear;
        public String academicYearName;
        public BigDecimal sgpa;
        public String resultStatus;
        public String prnNumber;
        public String abcId;
    }

    public Long saveOrUpdateAcademicRecord(AcademicRecordRequest req) {
        if (req == null)
            throw new IllegalArgumentException("Academic record request cannot be null.");
        if (req.studentId == null || req.studentId <= 0) {
            throw new IllegalArgumentException("Student ID is required.");
        }

        // Course-based semester duration eligibility validation
        Optional<StudentProfile> spOpt = studentDAO.findById(req.studentId);
        int maxAllowedSemesters = 6;
        if (spOpt.isPresent() && spOpt.get().getDepartmentId() != null) {
            Optional<Department> deptOpt = departmentDAO.findById(spOpt.get().getDepartmentId());
            if (deptOpt.isPresent() && deptOpt.get().getMaxSemesters() != null && deptOpt.get().getMaxSemesters() > 0) {
                maxAllowedSemesters = deptOpt.get().getMaxSemesters();
            }
        }

        if (req.semester == null || req.semester < 1 || req.semester > maxAllowedSemesters) {
            throw new IllegalArgumentException("Your registered course has a maximum duration of " + maxAllowedSemesters + " semesters. You are not eligible to add additional semester records.");
        }

        if (req.cgpa == null && req.sgpa != null) {
            req.cgpa = req.sgpa;
        }

        if (req.cgpa == null || req.cgpa.compareTo(BigDecimal.ZERO) < 0
                || req.cgpa.compareTo(new BigDecimal("10.00")) > 0) {
            throw new IllegalArgumentException("Invalid CGPA. CGPA must be between 0.00 and 10.00.");
        }

        if (req.percentage != null) {
            if (req.percentage.compareTo(BigDecimal.ZERO) < 0
                    || req.percentage.compareTo(new BigDecimal("100.00")) > 0) {
                throw new IllegalArgumentException("Invalid percentage. Percentage must be between 0.00% and 100.00%.");
            }
        }

        if (req.activeBacklogs == null || req.activeBacklogs < 0) {
            throw new IllegalArgumentException("Active backlogs cannot be negative.");
        }

        if (req.totalBacklogs == null || req.totalBacklogs < 0) {
            throw new IllegalArgumentException("Total backlogs cannot be negative.");
        }

        if (req.activeBacklogs > req.totalBacklogs) {
            throw new IllegalArgumentException("Active backlogs cannot exceed total historical backlogs.");
        }

        // Check if updating an existing record or saving by semester
        Optional<StudentAcademicRecord> existingSemOpt = academicDAO.findByStudentAndSemester(req.studentId,
                req.semester);

        StudentAcademicRecord record = new StudentAcademicRecord();
        record.setStudentId(req.studentId);
        record.setAcademicYearId(req.academicYearId != null ? req.academicYearId : 1);
        record.setSemester(req.semester);
        record.setCgpa(req.cgpa);
        record.setSgpa(req.sgpa != null ? req.sgpa : req.cgpa);
        record.setPercentage(req.percentage);
        record.setActiveBacklogs(req.activeBacklogs);
        record.setTotalBacklogs(req.totalBacklogs);
        String rollOrSeat = req.examRollNumber != null && !req.examRollNumber.isBlank() ? req.examRollNumber : req.examSeatNumber;
        record.setExamRollNumber(rollOrSeat);
        record.setExamSeatNumber(rollOrSeat);
        record.setExamSession(req.examSession);
        record.setExamMonthYear(req.examMonthYear);
        record.setAcademicYearName(req.academicYearName);
        record.setResultStatus(req.resultStatus != null && !req.resultStatus.isBlank() ? req.resultStatus : (req.activeBacklogs > 0 ? "ATKT" : "PASS"));

        // Persist PRN and ABC ID to student_profiles if supplied
        if ((req.prnNumber != null && !req.prnNumber.isBlank()) || (req.abcId != null && !req.abcId.isBlank())) {
            try (var conn = com.nlogistic.db_config.GetConnection.getConnection();
                 var ps = conn.prepareStatement("UPDATE student_profiles SET prn_number = COALESCE(?, prn_number), abc_id = COALESCE(?, abc_id) WHERE student_id = ?")) {
                ps.setString(1, req.prnNumber != null && !req.prnNumber.isBlank() ? req.prnNumber : null);
                ps.setString(2, req.abcId != null && !req.abcId.isBlank() ? req.abcId : null);
                ps.setLong(3, req.studentId);
                ps.executeUpdate();
            } catch (Exception e) {
                System.err.println("Could not update PRN/ABC on student_profiles: " + e.getMessage());
            }
        }

        Long recordId;
        if (req.academicRecordId != null && req.academicRecordId > 0) {
            // Verify ownership
            Optional<StudentAcademicRecord> cur = academicDAO.findById(req.academicRecordId);
            if (cur.isEmpty() || !cur.get().getStudentId().equals(req.studentId)) {
                throw new SecurityException("Unauthorized: Cannot edit another student's academic record.");
            }
            record.setAcademicRecordId(req.academicRecordId);
            academicDAO.update(record);
            recordId = req.academicRecordId;
        } else if (existingSemOpt.isPresent()) {
            record.setAcademicRecordId(existingSemOpt.get().getAcademicRecordId());
            academicDAO.update(record);
            recordId = existingSemOpt.get().getAcademicRecordId();
        } else {
            recordId = academicDAO.create(record);
        }

        auditService.logAction(req.authenticatedUserId, "ACADEMIC_RECORD_SAVED", "student_academic_records", recordId,
                null, String.format("Saved Semester %d record (CGPA: %s, Active Backlogs: %d)", req.semester, req.cgpa,
                        req.activeBacklogs),
                req.httpRequest);

        return recordId;
    }

    public boolean deleteAcademicRecord(Long academicRecordId, Long studentId) {
        if (academicRecordId == null || studentId == null)
            return false;
        Optional<StudentAcademicRecord> cur = academicDAO.findById(academicRecordId);
        if (cur.isEmpty() || !cur.get().getStudentId().equals(studentId)) {
            throw new SecurityException("Unauthorized: Cannot delete another student's academic record.");
        }
        return academicDAO.delete(academicRecordId, studentId);
    }

    // =========================================================================
    // 3. STUDENT DOCUMENT VAULT
    // =========================================================================

    public List<Document> getVaultDocuments(Long studentId) {
        return documentDAO.findVaultDocumentsByStudentId(studentId);
    }

    public Optional<Document> getPrimaryResume(Long studentId) {
        return documentDAO.findLatestResumeByStudentId(studentId);
    }

    public static class VaultUploadRequest {
        public Long studentId;
        public Long authenticatedUserId;
        public Integer documentTypeId; // 1: Resume, 2: Marksheet, 3: Certificate, 7: Identity, 8: Other
        public Part filePart;
        public ServletContext servletContext;
        public HttpServletRequest httpRequest;
    }

    public Long uploadVaultDocument(VaultUploadRequest req) throws IOException {
        if (req == null)
            throw new IllegalArgumentException("Upload request cannot be null.");
        if (req.studentId == null || req.studentId <= 0) {
            throw new IllegalArgumentException("Student ID is required.");
        }
        if (req.filePart == null || req.filePart.getSize() <= 0) {
            throw new IllegalArgumentException("Upload rejected: File is empty or missing.");
        }

        int typeId = (req.documentTypeId != null) ? req.documentTypeId : 1;

        // 1. File content & magic-bytes validation
        FileValidationUtil.validateFile(req.filePart, typeId);

        // 2. Resolve destination path in student hierarchy
        Path storageRoot = DocumentStorageUtil.getStorageRoot(req.servletContext);
        Path targetDir = DocumentStorageUtil.resolveStudentVaultDirectory(storageRoot, req.studentId, typeId);
        String rawOriginalName = req.filePart.getSubmittedFileName();
        String originalFileName = FileValidationUtil.sanitizeFileName(rawOriginalName);
        String storedFileName = DocumentStorageUtil.generateStudentVaultFileName(typeId, req.studentId,
                originalFileName);
        Path targetFilePath = targetDir.resolve(storedFileName).normalize();

        // 3. Save physical file with boundary validation
        DocumentStorageUtil.saveFile(req.filePart, targetFilePath, storageRoot);

        // 4. Save metadata in MySQL database
        Path newlyCreatedFile = targetFilePath;
        Long generatedDocId;

        try (Connection conn = GetConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Document doc = new Document();
                doc.setDocumentTypeId(typeId);
                doc.setStudentId(req.studentId);
                doc.setUploadedBy(req.authenticatedUserId != null ? req.authenticatedUserId : 1L);
                doc.setOriginalFileName(originalFileName);
                doc.setStoredFileName(storedFileName);
                doc.setFilePath(targetFilePath.toString());
                doc.setMimeType(
                        req.filePart.getContentType() != null ? req.filePart.getContentType() : "application/pdf");
                doc.setFileSize(req.filePart.getSize());

                generatedDocId = documentDAO.createDocument(doc, conn);
                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                // Safe rollback: Clean up newly created physical file
                DocumentStorageUtil.deleteFileQuietly(newlyCreatedFile);
                throw ex;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error during document upload: " + e.getMessage(), e);
        }

        // Audit Log after commit to avoid lock contention
        try {
            auditService.logAction(req.authenticatedUserId, "STUDENT_VAULT_DOCUMENT_UPLOADED", "documents",
                    generatedDocId,
                    null, "Uploaded Vault Document: " + originalFileName + " (Type ID: " + typeId + ")",
                    req.httpRequest);
        } catch (Exception ignored) {
        }
        return generatedDocId;
    }

    public boolean deleteVaultDocument(Long documentId, Long studentId) {
        if (documentId == null || studentId == null)
            return false;
        Optional<Document> docOpt = documentDAO.findById(documentId);
        if (docOpt.isEmpty())
            return false;
        Document doc = docOpt.get();
        if (!studentId.equals(doc.getStudentId())) {
            throw new SecurityException("Unauthorized: Cannot delete another student's vault document.");
        }

        // If this is a marksheet (type 2), check whether it is verified
        if (Integer.valueOf(2).equals(doc.getDocumentTypeId())) {
            // Check verification status in academic_document_verifications
            try (Connection conn = GetConnection.getConnection()) {
                try (var ps = conn.prepareStatement("SELECT workflow_status FROM academic_document_verifications WHERE document_id = ? AND workflow_status = 'VERIFIED'")) {
                    ps.setLong(1, documentId);
                    try (var rs = ps.executeQuery()) {
                        if (rs.next()) {
                            throw new SecurityException("Verified marksheets cannot be deleted directly. Contact Placement Cell for assistance.");
                        }
                    }
                }
                // Check in student_academic_records
                try (var ps = conn.prepareStatement("SELECT verified FROM student_academic_records WHERE document_id = ? AND verified = 1")) {
                    ps.setLong(1, documentId);
                    try (var rs = ps.executeQuery()) {
                        if (rs.next()) {
                            throw new SecurityException("Verified marksheets cannot be deleted directly. Contact Placement Cell for assistance.");
                        }
                    }
                }

                // If unverified, safely unlink and archive
                conn.setAutoCommit(false);
                try {
                    try (var ps = conn.prepareStatement("UPDATE student_academic_records SET document_id = NULL, verified = 0 WHERE document_id = ?")) {
                        ps.setLong(1, documentId);
                        ps.executeUpdate();
                    }
                    try (var ps = conn.prepareStatement("UPDATE academic_document_verifications SET is_active = 0, archived_at = NOW(), workflow_status = 'WITHDRAWN' WHERE document_id = ?")) {
                        ps.setLong(1, documentId);
                        ps.executeUpdate();
                    }
                    try (var ps = conn.prepareStatement("UPDATE documents SET is_archived = 1, archived_at = NOW() WHERE document_id = ?")) {
                        ps.setLong(1, documentId);
                        ps.executeUpdate();
                    }
                    conn.commit();
                    return true;
                } catch (Exception ex) {
                    conn.rollback();
                    throw new RuntimeException("Failed withdrawing marksheet: " + ex.getMessage(), ex);
                } finally {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException e) {
                throw new RuntimeException("Database error verifying marksheet status: " + e.getMessage(), e);
            }
        }

        // Other document types: soft-archive
        try (Connection conn = GetConnection.getConnection();
             var ps = conn.prepareStatement("UPDATE documents SET is_archived = 1, archived_at = NOW() WHERE document_id = ? AND student_id = ?")) {
            ps.setLong(1, documentId);
            ps.setLong(2, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error archiving vault document: " + e.getMessage(), e);
        }
    }

    // =========================================================================
    // 4. SKILLS AND PORTFOLIO MANAGEMENT
    // =========================================================================

    public List<Skill> getAllSkills() {
        return skillDAO.findAllSkills();
    }

    public List<String> getAllSkillCategories() {
        return skillDAO.findAllCategories();
    }

    public List<StudentSkill> getStudentSkills(Long studentId) {
        return skillDAO.findSkillsByStudentId(studentId);
    }

    public void addOrUpdateStudentSkill(Long studentId, String skillName, String category, String proficiencyLevel,
            BigDecimal experienceYears) {
        if (studentId == null || studentId <= 0)
            throw new IllegalArgumentException("Student ID is required.");
        if (skillName == null || skillName.trim().isEmpty()) {
            throw new IllegalArgumentException("Skill name cannot be empty.");
        }
        Skill skill = skillDAO.findOrCreateSkill(skillName.trim(), category);
        skillDAO.addSkillToStudent(studentId, skill.getSkillId(), proficiencyLevel, experienceYears);
    }

    public boolean removeStudentSkill(Long studentId, Integer skillId) {
        if (studentId == null || skillId == null)
            return false;
        return skillDAO.removeSkillFromStudent(studentId, skillId);
    }

    // Projects
    public List<StudentProject> getStudentProjects(Long studentId) {
        return projectDAO.findByStudentId(studentId);
    }

    public Long saveProject(StudentProject project, Long studentId) {
        if (project == null || studentId == null)
            throw new IllegalArgumentException("Project details cannot be null.");
        project.setStudentId(studentId);

        if (project.getProjectTitle() == null || project.getProjectTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Project title is required.");
        }
        if (project.getDescription() == null || project.getDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("Project description is required.");
        }
        if (project.getTechnologies() == null || project.getTechnologies().trim().isEmpty()) {
            throw new IllegalArgumentException("Technologies used must be specified.");
        }
        if (project.getProjectUrl() != null && !project.getProjectUrl().trim().isEmpty()) {
            String url = project.getProjectUrl().trim();
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = "https://" + url;
                project.setProjectUrl(url);
            }
            if (!URL_PATTERN.matcher(url).matches()) {
                throw new IllegalArgumentException("Invalid project URL format.");
            }
        }
        if (project.getStartDate() != null && project.getEndDate() != null) {
            if (project.getEndDate().isBefore(project.getStartDate())) {
                throw new IllegalArgumentException("Project end date cannot be earlier than start date.");
            }
        }

        if (project.getProjectId() != null && project.getProjectId() > 0) {
            Optional<StudentProject> cur = projectDAO.findById(project.getProjectId());
            if (cur.isEmpty() || !cur.get().getStudentId().equals(studentId)) {
                throw new SecurityException("Unauthorized: Cannot edit another student's project.");
            }
            projectDAO.update(project);
            return project.getProjectId();
        } else {
            return projectDAO.create(project);
        }
    }

    public boolean deleteProject(Long projectId, Long studentId) {
        if (projectId == null || studentId == null)
            return false;
        Optional<StudentProject> cur = projectDAO.findById(projectId);
        if (cur.isEmpty() || !cur.get().getStudentId().equals(studentId)) {
            throw new SecurityException("Unauthorized: Cannot delete another student's project.");
        }
        return projectDAO.delete(projectId, studentId);
    }

    // Certifications
    public List<StudentCertification> getStudentCertifications(Long studentId) {
        return certificationDAO.findByStudentId(studentId);
    }

    public Long saveCertification(StudentCertification cert, Long studentId) {
        if (cert == null || studentId == null)
            throw new IllegalArgumentException("Certification details cannot be null.");
        cert.setStudentId(studentId);

        if (cert.getCertificateName() == null || cert.getCertificateName().trim().isEmpty()) {
            throw new IllegalArgumentException("Certificate name is required.");
        }
        if (cert.getIssuingOrganization() == null || cert.getIssuingOrganization().trim().isEmpty()) {
            throw new IllegalArgumentException("Issuing organization is required.");
        }
        if (cert.getIssueDate() != null && cert.getExpiryDate() != null) {
            if (cert.getExpiryDate().isBefore(cert.getIssueDate())) {
                throw new IllegalArgumentException("Certification expiry date cannot precede issue date.");
            }
        }
        if (cert.getCertificateUrl() != null && !cert.getCertificateUrl().trim().isEmpty()) {
            String url = cert.getCertificateUrl().trim();
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = "https://" + url;
                cert.setCertificateUrl(url);
            }
            if (!URL_PATTERN.matcher(url).matches()) {
                throw new IllegalArgumentException("Invalid certificate verification URL format.");
            }
        }

        if (cert.getCertificationId() != null && cert.getCertificationId() > 0) {
            Optional<StudentCertification> cur = certificationDAO.findById(cert.getCertificationId());
            if (cur.isEmpty() || !cur.get().getStudentId().equals(studentId)) {
                throw new SecurityException("Unauthorized: Cannot edit another student's certification.");
            }
            certificationDAO.update(cert);
            return cert.getCertificationId();
        } else {
            return certificationDAO.create(cert);
        }
    }

    public boolean deleteCertification(Long certId, Long studentId) {
        if (certId == null || studentId == null)
            return false;
        Optional<StudentCertification> cur = certificationDAO.findById(certId);
        if (cur.isEmpty() || !cur.get().getStudentId().equals(studentId)) {
            throw new SecurityException("Unauthorized: Cannot delete another student's certification.");
        }
        return certificationDAO.delete(certId, studentId);
    }

    // Internships
    public List<StudentInternship> getStudentInternships(Long studentId) {
        return internshipDAO.findByStudentId(studentId);
    }

    public Long saveInternship(StudentInternship internship, Long studentId) {
        if (internship == null || studentId == null)
            throw new IllegalArgumentException("Internship details cannot be null.");
        internship.setStudentId(studentId);

        if (internship.getCompanyName() == null || internship.getCompanyName().trim().isEmpty()) {
            throw new IllegalArgumentException("Company name is required.");
        }
        if (internship.getRole() == null || internship.getRole().trim().isEmpty()) {
            throw new IllegalArgumentException("Internship role is required.");
        }
        if (internship.getStartDate() == null) {
            throw new IllegalArgumentException("Start date is required.");
        }
        if (internship.getEndDate() != null && internship.getEndDate().isBefore(internship.getStartDate())) {
            throw new IllegalArgumentException("Internship end date cannot be earlier than start date.");
        }
        if (internship.getStipend() != null && internship.getStipend().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Stipend amount cannot be negative.");
        }

        if (internship.getInternshipId() != null && internship.getInternshipId() > 0) {
            Optional<StudentInternship> cur = internshipDAO.findById(internship.getInternshipId());
            if (cur.isEmpty() || !cur.get().getStudentId().equals(studentId)) {
                throw new SecurityException("Unauthorized: Cannot edit another student's internship.");
            }
            internshipDAO.update(internship);
            return internship.getInternshipId();
        } else {
            return internshipDAO.create(internship);
        }
    }

    public boolean deleteInternship(Long internshipId, Long studentId) {
        if (internshipId == null || studentId == null)
            return false;
        Optional<StudentInternship> cur = internshipDAO.findById(internshipId);
        if (cur.isEmpty() || !cur.get().getStudentId().equals(studentId)) {
            throw new SecurityException("Unauthorized: Cannot delete another student's internship.");
        }
        return internshipDAO.delete(internshipId, studentId);
    }

    // =========================================================================
    // 5. APPLICATION HISTORY DASHBOARD
    // =========================================================================

    public List<StudentApplication> getApplicationHistory(Long studentId, String statusFilter, String companySearch,
            String sortBy) {
        return applicationDAO.findByStudentId(studentId, statusFilter, companySearch, sortBy);
    }

    public int getApplicationCount(Long studentId) {
        return applicationDAO.countApplicationsByStudentId(studentId);
    }

    // =========================================================================
    // 6. CORE FUNCTION: getStudentPortfolio()
    // =========================================================================

    /**
     * Compiles the student's complete academic, professional, and portfolio records
     * into a unified, secure DTO for cross-module consumption (e.g. Module 6
     * eligibility verification).
     */
    public StudentPortfolioDTO getStudentPortfolio(Long studentId) {
        if (studentId == null || studentId <= 0) {
            throw new IllegalArgumentException("Student ID cannot be null or negative.");
        }

        Optional<StudentProfile> profileOpt = studentDAO.findById(studentId);
        if (profileOpt.isEmpty()) {
            throw new NoSuchElementException("Student profile #" + studentId + " not found.");
        }
        StudentProfile p = profileOpt.get();

        StudentPortfolioDTO dto = new StudentPortfolioDTO();
        dto.setStudentId(p.getStudentId());
        dto.setUserId(p.getUserId());
        dto.setRollNumber(p.getRollNumber());
        dto.setFullName(p.getFullName());
        dto.setEmail(p.getEmail());
        dto.setPhone(p.getPhone());
        dto.setDateOfBirth(p.getDateOfBirth());
        dto.setGender(p.getGender());
        dto.setAddress(p.getAddress());
        dto.setPhotoUrl(p.getPhotoUrl());
        dto.setDepartmentId(p.getDepartmentId());
        dto.setDepartmentCode(p.getDepartmentCode());
        dto.setDepartmentName(p.getDepartmentName());
        dto.setGraduationYear(p.getGraduationYear());
        dto.setProfileStatus(p.getProfileStatus());

        // Academic details
        List<StudentAcademicRecord> academics = academicDAO.findByStudentId(studentId);
        dto.setAcademicRecords(academics);
        dto.setCurrentCgpa(academicDAO.calculateAverageCgpa(studentId));
        dto.setActiveBacklogs(academicDAO.calculateTotalActiveBacklogs(studentId));
        dto.setTotalBacklogs(academicDAO.calculateTotalBacklogs(studentId));

        // Percentage estimation: (CGPA * 9.5) or semester average
        if (dto.getCurrentCgpa() != null && dto.getCurrentCgpa().compareTo(BigDecimal.ZERO) > 0) {
            dto.setCurrentPercentage(
                    dto.getCurrentCgpa().multiply(new BigDecimal("9.5")).setScale(2, RoundingMode.HALF_UP));
        }

        // Skills, Projects, Certifications, Internships
        dto.setSkills(skillDAO.findSkillsByStudentId(studentId));
        dto.setProjects(projectDAO.findByStudentId(studentId));
        dto.setCertifications(certificationDAO.findByStudentId(studentId));
        dto.setInternships(internshipDAO.findByStudentId(studentId));

        // Document Vault
        Optional<Document> resumeOpt = documentDAO.findLatestResumeByStudentId(studentId);
        resumeOpt.ifPresent(dto::setPrimaryResume);
        List<Document> vaultDocs = documentDAO.findVaultDocumentsByStudentId(studentId);
        dto.setVaultDocuments(vaultDocs);
        dto.setTotalVaultDocuments(vaultDocs.size());

        // Applications
        dto.setTotalApplications(applicationDAO.countApplicationsByStudentId(studentId));
        applicationDAO.getLatestApplicationStatus(studentId).ifPresent(dto::setLatestApplicationStatus);

        return dto;
    }

    public List<Department> getAllActiveDepartments() {
        return departmentDAO.findAllActive();
    }

    public List<AcademicYear> getAllActiveAcademicYears() {
        List<AcademicYear> list = new ArrayList<>();
        String sql = "SELECT academic_year_id, year_name, start_date, end_date, status FROM academic_years WHERE status = 'ACTIVE' ORDER BY academic_year_id DESC";
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                AcademicYear ay = new AcademicYear();
                ay.setAcademicYearId(rs.getInt("academic_year_id"));
                ay.setYearName(rs.getString("year_name"));
                Date sd = rs.getDate("start_date");
                if (sd != null) ay.setStartDate(sd.toLocalDate());
                Date ed = rs.getDate("end_date");
                if (ed != null) ay.setEndDate(ed.toLocalDate());
                ay.setStatus(rs.getString("status"));
                list.add(ay);
            }
        } catch (SQLException e) {
            list.add(new AcademicYear(1, "2026-27", LocalDate.of(2026, 6, 1), LocalDate.of(2027, 5, 31), "ACTIVE"));
        }
        return list;
    }
}
