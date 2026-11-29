package com.nlogistic.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class StudentProfile implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long studentId;
    private Long userId;
    private String rollNumber;
    private String prnNumber;
    private String abcId;
    private Integer departmentId;
    private String departmentCode;
    private String departmentName;
    private LocalDate dateOfBirth;
    private String gender;
    private String address;
    private String photoUrl;
    private Integer graduationYear;
    private Integer academicYearId;
    private String profileStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Joined User fields
    private String fullName;
    private String email;
    private String phone;

    // Academic & Portfolio Highlights (Module 2)
    private java.math.BigDecimal currentCgpa;
    private Integer activeBacklogs;
    private Integer totalBacklogs;
    private Boolean resumeAvailable;
    private Integer totalApplications;
    private Integer skillsCount;
    private Integer projectsCount;
    private Integer certificationsCount;
    private Integer internshipsCount;

    public StudentProfile() {
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public String getPrnNumber() {
        return prnNumber;
    }

    public void setPrnNumber(String prnNumber) {
        this.prnNumber = prnNumber;
    }

    public String getAbcId() {
        return abcId;
    }

    public void setAbcId(String abcId) {
        this.abcId = abcId;
    }

    public Integer getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
    }

    public String getDepartmentCode() {
        return departmentCode;
    }

    public void setDepartmentCode(String departmentCode) {
        this.departmentCode = departmentCode;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public String getProfilePhotoUrl() {
        return photoUrl;
    }

    public void setProfilePhotoUrl(String profilePhotoUrl) {
        this.photoUrl = profilePhotoUrl;
    }

    public Integer getGraduationYear() {
        return graduationYear;
    }

    public void setGraduationYear(Integer graduationYear) {
        this.graduationYear = graduationYear;
    }

    public Integer getAcademicYearId() {
        return academicYearId;
    }

    public void setAcademicYearId(Integer academicYearId) {
        this.academicYearId = academicYearId;
    }

    public String getProfileStatus() {
        return profileStatus;
    }

    public void setProfileStatus(String profileStatus) {
        this.profileStatus = profileStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public java.math.BigDecimal getCurrentCgpa() {
        return (currentCgpa != null) ? currentCgpa : java.math.BigDecimal.ZERO;
    }

    public void setCurrentCgpa(java.math.BigDecimal currentCgpa) {
        this.currentCgpa = currentCgpa;
    }

    public Integer getActiveBacklogs() {
        return (activeBacklogs != null) ? activeBacklogs : 0;
    }

    public void setActiveBacklogs(Integer activeBacklogs) {
        this.activeBacklogs = activeBacklogs;
    }

    public Integer getTotalBacklogs() {
        return (totalBacklogs != null) ? totalBacklogs : 0;
    }

    public void setTotalBacklogs(Integer totalBacklogs) {
        this.totalBacklogs = totalBacklogs;
    }

    public Boolean getResumeAvailable() {
        return (resumeAvailable != null) ? resumeAvailable : false;
    }

    public void setResumeAvailable(Boolean resumeAvailable) {
        this.resumeAvailable = resumeAvailable;
    }

    public Integer getTotalApplications() {
        return (totalApplications != null) ? totalApplications : 0;
    }

    public void setTotalApplications(Integer totalApplications) {
        this.totalApplications = totalApplications;
    }

    public Integer getSkillsCount() {
        return (skillsCount != null) ? skillsCount : 0;
    }

    public void setSkillsCount(Integer skillsCount) {
        this.skillsCount = skillsCount;
    }

    public Integer getProjectsCount() {
        return (projectsCount != null) ? projectsCount : 0;
    }

    public void setProjectsCount(Integer projectsCount) {
        this.projectsCount = projectsCount;
    }

    public Integer getCertificationsCount() {
        return (certificationsCount != null) ? certificationsCount : 0;
    }

    public void setCertificationsCount(Integer certificationsCount) {
        this.certificationsCount = certificationsCount;
    }

    public Integer getInternshipsCount() {
        return (internshipsCount != null) ? internshipsCount : 0;
    }

    public void setInternshipsCount(Integer internshipsCount) {
        this.internshipsCount = internshipsCount;
    }

    public String getFormattedCgpa() {
        return (currentCgpa != null) ? currentCgpa.stripTrailingZeros().toPlainString() : "0.00";
    }

    public String getContactNumber() {
        return phone;
    }

    public String getFirstName() {
        if (fullName == null || fullName.trim().isEmpty()) return "";
        String[] parts = fullName.trim().split("\\s+");
        return parts[0];
    }

    public String getLastName() {
        if (fullName == null || fullName.trim().isEmpty()) return "";
        String[] parts = fullName.trim().split("\\s+");
        return parts.length > 1 ? parts[parts.length - 1] : "";
    }
}
