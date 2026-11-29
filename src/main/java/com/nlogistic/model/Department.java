package com.nlogistic.model;

import java.io.Serializable;
import java.math.BigDecimal;

public class Department implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer departmentId;
    private String departmentCode;
    private String departmentName;
    private String status;
    private Integer maxSemesters;
    private BigDecimal courseDurationYears;

    public Department() {}

    public Department(Integer departmentId, String departmentCode, String departmentName, String status) {
        this(departmentId, departmentCode, departmentName, status, 6, new BigDecimal("3.0"));
    }

    public Department(Integer departmentId, String departmentCode, String departmentName, String status, Integer maxSemesters, BigDecimal courseDurationYears) {
        this.departmentId = departmentId;
        this.departmentCode = departmentCode;
        this.departmentName = departmentName;
        this.status = status;
        this.maxSemesters = maxSemesters != null ? maxSemesters : 6;
        this.courseDurationYears = courseDurationYears != null ? courseDurationYears : new BigDecimal("3.0");
    }

    public Integer getDepartmentId() { return departmentId; }
    public void setDepartmentId(Integer departmentId) { this.departmentId = departmentId; }

    public String getDepartmentCode() { return departmentCode; }
    public void setDepartmentCode(String departmentCode) { this.departmentCode = departmentCode; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getMaxSemesters() { return maxSemesters != null ? maxSemesters : 6; }
    public void setMaxSemesters(Integer maxSemesters) { this.maxSemesters = maxSemesters; }

    public BigDecimal getCourseDurationYears() { return courseDurationYears != null ? courseDurationYears : new BigDecimal("3.0"); }
    public void setCourseDurationYears(BigDecimal courseDurationYears) { this.courseDurationYears = courseDurationYears; }
}
