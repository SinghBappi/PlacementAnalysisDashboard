package com.nlogistic.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class StudentApplication implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long applicationId;
    private Long driveId;
    private Long studentId;
    private LocalDateTime appliedAt;
    private String eligibilityStatus; // PENDING, ELIGIBLE, NOT_ELIGIBLE
    private String eligibilityReason;
    private String applicationStatus; // APPLIED, SHORTLISTED, TECHNICAL_ROUND, HR_ROUND, OFFERED, REJECTED
    private LocalDateTime updatedAt;

    // Joined Drive & Company fields
    private String companyName;
    private String companyLogoUrl;
    private String jobTitle;
    private String jobLocation;
    private String employmentType;
    private BigDecimal ctc;
    private String driveStatus;

    public StudentApplication() {}

    public Long getApplicationId() { return applicationId; }
    public void setApplicationId(Long applicationId) { this.applicationId = applicationId; }

    public Long getDriveId() { return driveId; }
    public void setDriveId(Long driveId) { this.driveId = driveId; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public LocalDateTime getAppliedAt() { return appliedAt; }
    public void setAppliedAt(LocalDateTime appliedAt) { this.appliedAt = appliedAt; }

    public String getEligibilityStatus() { return eligibilityStatus; }
    public void setEligibilityStatus(String eligibilityStatus) { this.eligibilityStatus = eligibilityStatus; }

    public String getEligibilityReason() { return eligibilityReason; }
    public void setEligibilityReason(String eligibilityReason) { this.eligibilityReason = eligibilityReason; }

    public String getApplicationStatus() { return applicationStatus; }
    public void setApplicationStatus(String applicationStatus) { this.applicationStatus = applicationStatus; }

    // Alias getters for compatibility across test suites and dashboard views
    public String getStatus() { return applicationStatus; }
    public String getJobRole() { return jobTitle; }
    public String getDriveTitle() { return jobTitle; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getCompanyLogoUrl() { return companyLogoUrl; }
    public void setCompanyLogoUrl(String companyLogoUrl) { this.companyLogoUrl = companyLogoUrl; }

    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public String getJobLocation() { return jobLocation; }
    public void setJobLocation(String jobLocation) { this.jobLocation = jobLocation; }

    public String getEmploymentType() { return employmentType; }
    public void setEmploymentType(String employmentType) { this.employmentType = employmentType; }

    public BigDecimal getCtc() { return ctc; }
    public void setCtc(BigDecimal ctc) { this.ctc = ctc; }

    public String getDriveStatus() { return driveStatus; }
    public void setDriveStatus(String driveStatus) { this.driveStatus = driveStatus; }

    public String getFormattedAppliedAt() {
        if (appliedAt == null) return "N/A";
        return appliedAt.format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));
    }

    public String getStatusBadgeClass() {
        if (applicationStatus == null) return "bg-secondary";
        return switch (applicationStatus.toUpperCase()) {
            case "OFFERED" -> "bg-success";
            case "SHORTLISTED", "TECHNICAL_ROUND", "HR_ROUND" -> "bg-info text-dark";
            case "APPLIED" -> "bg-primary";
            case "REJECTED" -> "bg-danger";
            default -> "bg-secondary";
        };
    }

    public String getEligibilityBadgeClass() {
        if (eligibilityStatus == null) return "bg-secondary";
        return switch (eligibilityStatus.toUpperCase()) {
            case "ELIGIBLE" -> "bg-success";
            case "NOT_ELIGIBLE" -> "bg-danger";
            case "PENDING" -> "bg-warning text-dark";
            default -> "bg-secondary";
        };
    }
}

