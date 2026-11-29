package com.nlogistic.model;

import java.io.Serializable;
import java.time.LocalDate;

public class AcademicYear implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer academicYearId;
    private String yearName;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;

    public AcademicYear() {}

    public AcademicYear(Integer academicYearId, String yearName, LocalDate startDate, LocalDate endDate, String status) {
        this.academicYearId = academicYearId;
        this.yearName = yearName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
    }

    public Integer getAcademicYearId() { return academicYearId; }
    public void setAcademicYearId(Integer academicYearId) { this.academicYearId = academicYearId; }

    public String getYearName() { return yearName; }
    public void setYearName(String yearName) { this.yearName = yearName; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
