package com.nlogistic.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class StudentPortfolioDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    // 1. Personal & Institutional Details
    private Long studentId;
    private Long userId;
    private String rollNumber;
    private String fullName;
    private String email;
    private String phone;
    private LocalDate dateOfBirth;
    private String gender;
    private String address;
    private String photoUrl;
    private Integer departmentId;
    private String departmentCode;
    private String departmentName;
    private Integer graduationYear;
    private String profileStatus;

    // 2. Academic Summary & Detailed Semesters
    private BigDecimal currentCgpa;
    private BigDecimal currentPercentage;
    private Integer activeBacklogs;
    private Integer totalBacklogs;
    private List<StudentAcademicRecord> academicRecords = new ArrayList<>();

    // 3. Skills & Technologies
    private List<StudentSkill> skills = new ArrayList<>();

    // 4. Projects & Portfolio
    private List<StudentProject> projects = new ArrayList<>();

    // 5. Certifications
    private List<StudentCertification> certifications = new ArrayList<>();

    // 6. Professional Internships
    private List<StudentInternship> internships = new ArrayList<>();

    // 7. Document Vault Summary
    private Document primaryResume;
    private int totalVaultDocuments;
    private List<Document> vaultDocuments = new ArrayList<>();

    // 8. Application History Summary
    private int totalApplications;
    private String latestApplicationStatus;

    public StudentPortfolioDTO() {
        this.currentCgpa = BigDecimal.ZERO;
        this.currentPercentage = BigDecimal.ZERO;
        this.activeBacklogs = 0;
        this.totalBacklogs = 0;
        this.totalVaultDocuments = 0;
        this.totalApplications = 0;
    }

    // Getters and Setters
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getRollNumber() { return rollNumber; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    public Integer getDepartmentId() { return departmentId; }
    public void setDepartmentId(Integer departmentId) { this.departmentId = departmentId; }

    public String getDepartmentCode() { return departmentCode; }
    public void setDepartmentCode(String departmentCode) { this.departmentCode = departmentCode; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    public Integer getGraduationYear() { return graduationYear; }
    public void setGraduationYear(Integer graduationYear) { this.graduationYear = graduationYear; }

    public String getProfileStatus() { return profileStatus; }
    public void setProfileStatus(String profileStatus) { this.profileStatus = profileStatus; }

    public BigDecimal getCurrentCgpa() { return currentCgpa; }
    public void setCurrentCgpa(BigDecimal currentCgpa) { this.currentCgpa = currentCgpa; }

    public BigDecimal getCurrentPercentage() { return currentPercentage; }
    public void setCurrentPercentage(BigDecimal currentPercentage) { this.currentPercentage = currentPercentage; }

    public Integer getActiveBacklogs() { return activeBacklogs; }
    public void setActiveBacklogs(Integer activeBacklogs) { this.activeBacklogs = activeBacklogs; }

    public Integer getTotalBacklogs() { return totalBacklogs; }
    public void setTotalBacklogs(Integer totalBacklogs) { this.totalBacklogs = totalBacklogs; }

    public List<StudentAcademicRecord> getAcademicRecords() { return academicRecords; }
    public void setAcademicRecords(List<StudentAcademicRecord> academicRecords) { this.academicRecords = academicRecords; }

    public List<StudentSkill> getSkills() { return skills; }
    public void setSkills(List<StudentSkill> skills) { this.skills = skills; }

    public List<StudentProject> getProjects() { return projects; }
    public void setProjects(List<StudentProject> projects) { this.projects = projects; }

    public List<StudentCertification> getCertifications() { return certifications; }
    public void setCertifications(List<StudentCertification> certifications) { this.certifications = certifications; }

    public List<StudentInternship> getInternships() { return internships; }
    public void setInternships(List<StudentInternship> internships) { this.internships = internships; }

    public Document getPrimaryResume() { return primaryResume; }
    public void setPrimaryResume(Document primaryResume) { this.primaryResume = primaryResume; }

    public int getTotalVaultDocuments() { return totalVaultDocuments; }
    public void setTotalVaultDocuments(int totalVaultDocuments) { this.totalVaultDocuments = totalVaultDocuments; }

    public List<Document> getVaultDocuments() { return vaultDocuments; }
    public void setVaultDocuments(List<Document> vaultDocuments) { this.vaultDocuments = vaultDocuments; }

    public int getTotalApplications() { return totalApplications; }
    public void setTotalApplications(int totalApplications) { this.totalApplications = totalApplications; }

    public String getLatestApplicationStatus() { return latestApplicationStatus; }
    public void setLatestApplicationStatus(String latestApplicationStatus) { this.latestApplicationStatus = latestApplicationStatus; }

    /**
     * Module 6 Detailed Eligibility Verification:
     * Enforces marksheet verification status, CGPA cutoffs, backlogs, department matching,
     * and document vault completeness.
     */
    public enum EligibilityDecision {
        ELIGIBLE,
        ACADEMICALLY_INELIGIBLE,
        PROFILE_INCOMPLETE,
        DOCUMENTS_MISSING,
        PENDING_VERIFICATION,
        RESUBMISSION_REQUIRED,
        MANUAL_REVIEW_REQUIRED
    }

    public EligibilityDecision evaluateEligibility(BigDecimal minCgpa, Integer maxAllowedBacklogs, List<Integer> allowedDeptIds, boolean requireVerifiedMarksheets) {
        if (rollNumber == null || rollNumber.trim().isEmpty() || departmentId == null) {
            return EligibilityDecision.PROFILE_INCOMPLETE;
        }
        if (academicRecords == null || academicRecords.isEmpty()) {
            return EligibilityDecision.DOCUMENTS_MISSING;
        }

        // Check department restrictions
        if (allowedDeptIds != null && !allowedDeptIds.isEmpty() && !allowedDeptIds.contains(departmentId)) {
            return EligibilityDecision.ACADEMICALLY_INELIGIBLE;
        }

        // Check CGPA cutoff (null/empty CGPA is never interpreted as 0)
        if (minCgpa != null) {
            if (currentCgpa == null) return EligibilityDecision.PROFILE_INCOMPLETE;
            if (currentCgpa.compareTo(minCgpa) < 0) return EligibilityDecision.ACADEMICALLY_INELIGIBLE;
        }

        // Check active backlogs limit
        if (maxAllowedBacklogs != null && activeBacklogs != null && activeBacklogs > maxAllowedBacklogs) {
            return EligibilityDecision.ACADEMICALLY_INELIGIBLE;
        }

        // If verified marksheets are required, verify verification status of academic records
        if (requireVerifiedMarksheets) {
            for (StudentAcademicRecord rec : academicRecords) {
                if (rec.getDocumentId() == null) {
                    return EligibilityDecision.DOCUMENTS_MISSING;
                }
                if (!Boolean.TRUE.equals(rec.getVerified())) {
                    return EligibilityDecision.PENDING_VERIFICATION;
                }
            }
        }

        return EligibilityDecision.ELIGIBLE;
    }

    /**
     * Module 6 Eligibility Verification helper method:
     * Checks if student satisfies drive criteria.
     */
    public boolean checkEligibility(BigDecimal minCgpa, Integer maxAllowedBacklogs, List<Integer> allowedDeptIds) {
        if (minCgpa != null && currentCgpa != null && currentCgpa.compareTo(minCgpa) < 0) {
            return false;
        }
        if (maxAllowedBacklogs != null && activeBacklogs != null && activeBacklogs > maxAllowedBacklogs) {
            return false;
        }
        if (allowedDeptIds != null && !allowedDeptIds.isEmpty() && departmentId != null && !allowedDeptIds.contains(departmentId)) {
            return false;
        }
        return true;
    }

    public boolean hasPrimaryResume() {
        return primaryResume != null;
    }

    /**
     * Formats portfolio summary into JSON string for inter-module consumption.
     */
    public String toJson() {
        StringBuilder sb = new StringBuilder("{");
        sb.append("\"studentId\":").append(studentId).append(",");
        sb.append("\"userId\":").append(userId).append(",");
        sb.append("\"rollNumber\":\"").append(escape(rollNumber)).append("\",");
        sb.append("\"fullName\":\"").append(escape(fullName)).append("\",");
        sb.append("\"departmentCode\":\"").append(escape(departmentCode)).append("\",");
        sb.append("\"graduationYear\":").append(graduationYear).append(",");
        sb.append("\"cgpa\":").append(currentCgpa != null ? currentCgpa : 0.0).append(",");
        sb.append("\"activeBacklogs\":").append(activeBacklogs).append(",");
        sb.append("\"totalBacklogs\":").append(totalBacklogs).append(",");
        sb.append("\"skillsCount\":").append(skills != null ? skills.size() : 0).append(",");
        sb.append("\"projectsCount\":").append(projects != null ? projects.size() : 0).append(",");
        sb.append("\"certificationsCount\":").append(certifications != null ? certifications.size() : 0).append(",");
        sb.append("\"internshipsCount\":").append(internships != null ? internships.size() : 0).append(",");
        sb.append("\"hasResume\":").append(hasPrimaryResume()).append(",");
        sb.append("\"totalApplications\":").append(totalApplications);
        sb.append("}");
        return sb.toString();
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }
}
