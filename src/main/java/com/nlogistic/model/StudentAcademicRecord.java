package com.nlogistic.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class StudentAcademicRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long academicRecordId;
    private Long studentId;
    private Integer academicYearId;
    private String academicYearName;
    private Integer semester;
    private String examRollNumber;
    private String examSeatNumber;
    private String examSession;
    private BigDecimal cgpa;
    private BigDecimal sgpa;
    private BigDecimal percentage;
    private Integer activeBacklogs;
    private Integer totalBacklogs;
    private String resultStatus;
    private Boolean verified;
    private Long verifiedBy;
    private String verifiedByName;
    private LocalDateTime createdAt;
    private String examMonthYear;
    private Long documentId;
    private Long supportingDocumentId;
    private String verificationNotes;

    // Associated identity and subjects
    private String prnNumber;
    private String abcId;
    private String studentRollNumber;
    private String studentName;
    private java.util.List<StudentAcademicSubject> subjects = new java.util.ArrayList<>();

    public StudentAcademicRecord() {
        this.activeBacklogs = 0;
        this.totalBacklogs = 0;
        this.verified = false;
    }

    public Long getAcademicRecordId() { return academicRecordId; }
    public void setAcademicRecordId(Long academicRecordId) { this.academicRecordId = academicRecordId; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Integer getAcademicYearId() { return academicYearId; }
    public void setAcademicYearId(Integer academicYearId) { this.academicYearId = academicYearId; }

    public String getAcademicYearName() { return academicYearName; }
    public void setAcademicYearName(String academicYearName) { this.academicYearName = academicYearName; }

    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }

    public BigDecimal getCgpa() { return cgpa; }
    public void setCgpa(BigDecimal cgpa) { this.cgpa = cgpa; }

    public BigDecimal getPercentage() { return percentage; }
    public void setPercentage(BigDecimal percentage) { this.percentage = percentage; }

    public Integer getActiveBacklogs() { return activeBacklogs; }
    public void setActiveBacklogs(Integer activeBacklogs) { this.activeBacklogs = activeBacklogs; }

    public Integer getTotalBacklogs() { return totalBacklogs; }
    public void setTotalBacklogs(Integer totalBacklogs) { this.totalBacklogs = totalBacklogs; }

    public Boolean getVerified() { return verified; }
    public void setVerified(Boolean verified) { this.verified = verified; }

    public Long getVerifiedBy() { return verifiedBy; }
    public void setVerifiedBy(Long verifiedBy) { this.verifiedBy = verifiedBy; }

    public String getVerifiedByName() { return verifiedByName; }
    public void setVerifiedByName(String verifiedByName) { this.verifiedByName = verifiedByName; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getFormattedCgpa() {
        return (cgpa != null) ? cgpa.stripTrailingZeros().toPlainString() : "0.00";
    }

    public String getFormattedPercentage() {
        return (percentage != null) ? percentage.stripTrailingZeros().toPlainString() + "%" : "N/A";
    }

    // Alias methods for JSP compatibility
    public Long getRecordId() {
        return academicRecordId;
    }

    public void setRecordId(Long recordId) {
        this.academicRecordId = recordId;
    }

    public String getExamMonthYear() {
        if (examMonthYear != null && !examMonthYear.trim().isEmpty()) {
            return examMonthYear;
        }
        return academicYearName != null ? academicYearName : "-";
    }

    public void setExamMonthYear(String examMonthYear) {
        this.examMonthYear = examMonthYear;
    }

    public String getVerificationStatus() {
        if (Boolean.TRUE.equals(verified)) {
            return "VERIFIED";
        }
        return "PENDING";
    }

    public void setVerificationStatus(String verificationStatus) {
        this.verified = "VERIFIED".equalsIgnoreCase(verificationStatus);
    }

    public Long getDocumentId() {
        return documentId;
    }

    public void setDocumentId(Long documentId) {
        this.documentId = documentId;
    }

    public String getExamRollNumber() { 
        return (examRollNumber != null && !examRollNumber.isBlank()) ? examRollNumber : examSeatNumber; 
    }
    public void setExamRollNumber(String examRollNumber) { 
        this.examRollNumber = examRollNumber; 
        if (this.examSeatNumber == null) this.examSeatNumber = examRollNumber;
    }

    public String getExamSeatNumber() { return getExamRollNumber(); }
    public void setExamSeatNumber(String examSeatNumber) { 
        this.examSeatNumber = examSeatNumber; 
        if (this.examRollNumber == null) this.examRollNumber = examSeatNumber;
    }

    public String getExamSession() { return examSession; }
    public void setExamSession(String examSession) { this.examSession = examSession; }

    public BigDecimal getSgpa() { return sgpa; }
    public void setSgpa(BigDecimal sgpa) { this.sgpa = sgpa; }

    public String getFormattedSgpa() {
        return (sgpa != null) ? sgpa.stripTrailingZeros().toPlainString() : (cgpa != null ? cgpa.stripTrailingZeros().toPlainString() : "-");
    }

    public String getResultStatus() { return resultStatus != null ? resultStatus : "PASS"; }
    public void setResultStatus(String resultStatus) { this.resultStatus = resultStatus; }

    public Long getSupportingDocumentId() { return supportingDocumentId; }
    public void setSupportingDocumentId(Long supportingDocumentId) { this.supportingDocumentId = supportingDocumentId; }

    public String getPrnNumber() { return prnNumber; }
    public void setPrnNumber(String prnNumber) { this.prnNumber = prnNumber; }

    public String getAbcId() { return abcId; }
    public void setAbcId(String abcId) { this.abcId = abcId; }

    public String getStudentRollNumber() { return studentRollNumber; }
    public void setStudentRollNumber(String studentRollNumber) { this.studentRollNumber = studentRollNumber; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public java.util.List<StudentAcademicSubject> getSubjects() { return subjects; }
    public void setSubjects(java.util.List<StudentAcademicSubject> subjects) { this.subjects = subjects; }

    public String getVerificationNotes() {
        return verificationNotes;
    }

    public void setVerificationNotes(String verificationNotes) {
        this.verificationNotes = verificationNotes;
    }
}
