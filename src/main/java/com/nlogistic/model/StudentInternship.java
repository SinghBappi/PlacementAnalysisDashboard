package com.nlogistic.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class StudentInternship implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long internshipId;
    private Long studentId;
    private String companyName;
    private String role;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal stipend;
    private String location;
    private Boolean isCurrent;

    public StudentInternship() {}

    public Long getInternshipId() { return internshipId; }
    public void setInternshipId(Long internshipId) { this.internshipId = internshipId; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public BigDecimal getStipend() { return stipend; }
    public void setStipend(BigDecimal stipend) { this.stipend = stipend; }

    public String getLocation() {
        return location != null ? location : "Remote";
    }
    public void setLocation(String location) { this.location = location; }

    public Boolean getIsCurrent() {
        if (isCurrent != null) return isCurrent;
        return endDate == null || endDate.isAfter(LocalDate.now());
    }
    public void setIsCurrent(Boolean isCurrent) { this.isCurrent = isCurrent; }

    public String getFormattedDuration() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM yyyy");
        String startStr = (startDate != null) ? startDate.format(fmt) : "N/A";
        String endStr = (endDate != null) ? endDate.format(fmt) : "Present";
        return startStr + " - " + endStr;
    }

    public String getFormattedStipend() {
        if (stipend == null || stipend.compareTo(BigDecimal.ZERO) == 0) {
            return "Unpaid / Academic";
        }
        return "₹" + stipend.stripTrailingZeros().toPlainString() + "/mo";
    }
}
