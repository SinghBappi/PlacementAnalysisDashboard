package com.nlogistic.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class StudentCertification implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long certificationId;
    private Long studentId;
    private String certificateName;
    private String issuingOrganization;
    private LocalDate issueDate;
    private LocalDate expiryDate;
    private String certificateUrl;
    private String credentialId;
    private Long documentId; // Linked Document Vault ID if uploaded

    public StudentCertification() {}

    public Long getCertificationId() { return certificationId; }
    public void setCertificationId(Long certificationId) { this.certificationId = certificationId; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getCertificateName() { return certificateName; }
    public void setCertificateName(String certificateName) { this.certificateName = certificateName; }

    public String getIssuingOrganization() { return issuingOrganization; }
    public void setIssuingOrganization(String issuingOrganization) { this.issuingOrganization = issuingOrganization; }

    public LocalDate getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

    public String getCertificateUrl() { return certificateUrl; }
    public void setCertificateUrl(String certificateUrl) { this.certificateUrl = certificateUrl; }

    public String getCredentialUrl() { return certificateUrl; }
    public void setCredentialUrl(String credentialUrl) { this.certificateUrl = credentialUrl; }

    public String getCredentialId() {
        if (credentialId != null && !credentialId.trim().isEmpty()) {
            return credentialId;
        }
        return certificationId != null ? "CERT-" + certificationId : null;
    }
    public void setCredentialId(String credentialId) { this.credentialId = credentialId; }

    public Long getDocumentId() { return documentId; }
    public void setDocumentId(Long documentId) { this.documentId = documentId; }

    public String getFormattedIssueDate() {
        if (issueDate == null) return "N/A";
        return issueDate.format(DateTimeFormatter.ofPattern("MMM yyyy"));
    }

    public boolean isExpired() {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now());
    }
}
