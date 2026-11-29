package com.nlogistic.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class StudentProject implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long projectId;
    private Long studentId;
    private String projectTitle;
    private String description;
    private String technologies;
    private String projectUrl;
    private LocalDate startDate;
    private LocalDate endDate;

    public StudentProject() {}

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getProjectDescription() { return description; }
    public void setProjectDescription(String projectDescription) { this.description = projectDescription; }

    public String getTechnologies() { return technologies; }
    public void setTechnologies(String technologies) { this.technologies = technologies; }

    public String getTechnologiesUsed() { return technologies; }
    public void setTechnologiesUsed(String technologiesUsed) { this.technologies = technologiesUsed; }

    public String getProjectUrl() { return projectUrl; }
    public void setProjectUrl(String projectUrl) { this.projectUrl = projectUrl; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public String getFormattedDuration() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM yyyy");
        String startStr = (startDate != null) ? startDate.format(fmt) : "N/A";
        String endStr = (endDate != null) ? endDate.format(fmt) : "Present";
        return startStr + " - " + endStr;
    }
}
