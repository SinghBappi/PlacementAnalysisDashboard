package com.nlogistic.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class StudentAcademicSubject implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long subjectRecordId;
    private Long academicRecordId;
    private Long studentId;
    private Integer semester;
    private String subjectCode;
    private String subjectName;
    private BigDecimal credits;
    private String internalMarks;
    private String externalMarks;
    private String totalMarks;
    private String grade;
    private BigDecimal gradePoints;
    private String resultStatus; // 'PASS', 'FAIL', 'UNRESOLVED', 'ABSENT'
    private Boolean isBacklog;
    private Boolean isCleared;
    private Long clearedInAcademicRecordId;
    private LocalDateTime clearedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public StudentAcademicSubject() {
        this.credits = BigDecimal.ZERO;
        this.isBacklog = false;
        this.isCleared = false;
        this.resultStatus = "PASS";
    }

    public Long getSubjectRecordId() { return subjectRecordId; }
    public void setSubjectRecordId(Long subjectRecordId) { this.subjectRecordId = subjectRecordId; }

    public Long getAcademicRecordId() { return academicRecordId; }
    public void setAcademicRecordId(Long academicRecordId) { this.academicRecordId = academicRecordId; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }

    public String getSubjectCode() { return subjectCode; }
    public void setSubjectCode(String subjectCode) { this.subjectCode = subjectCode; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public BigDecimal getCredits() { return credits; }
    public void setCredits(BigDecimal credits) { this.credits = credits; }

    public String getInternalMarks() { return internalMarks; }
    public void setInternalMarks(String internalMarks) { this.internalMarks = internalMarks; }

    public String getExternalMarks() { return externalMarks; }
    public void setExternalMarks(String externalMarks) { this.externalMarks = externalMarks; }

    public String getTotalMarks() { return totalMarks; }
    public void setTotalMarks(String totalMarks) { this.totalMarks = totalMarks; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public BigDecimal getGradePoints() { return gradePoints; }
    public void setGradePoints(BigDecimal gradePoints) { this.gradePoints = gradePoints; }

    public String getResultStatus() { return resultStatus; }
    public void setResultStatus(String resultStatus) { this.resultStatus = resultStatus; }

    public Boolean getIsBacklog() { return isBacklog; }
    public void setIsBacklog(Boolean isBacklog) { this.isBacklog = isBacklog; }

    public Boolean getIsCleared() { return isCleared; }
    public void setIsCleared(Boolean isCleared) { this.isCleared = isCleared; }

    public Long getClearedInAcademicRecordId() { return clearedInAcademicRecordId; }
    public void setClearedInAcademicRecordId(Long clearedInAcademicRecordId) { this.clearedInAcademicRecordId = clearedInAcademicRecordId; }

    public LocalDateTime getClearedAt() { return clearedAt; }
    public void setClearedAt(LocalDateTime clearedAt) { this.clearedAt = clearedAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
