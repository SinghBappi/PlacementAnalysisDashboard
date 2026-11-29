<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.nlogistic.model.StudentProfile" %>
<%@ page import="com.nlogistic.model.Document" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.ArrayList" %>
<%@ include file="/WEB-INF/views/common/auth-guard.jspf" %>
<%
    StudentProfile profile = (StudentProfile) request.getAttribute("studentProfile");
    List<Document> documents = (List<Document>) request.getAttribute("vaultDocuments");
    if (documents == null) {
        documents = (List<Document>) request.getAttribute("documents");
    }
    if (documents == null) {
        documents = new ArrayList<Document>();
    }
    String successMsg = (String) request.getAttribute("success");
    String errorMsg = (String) request.getAttribute("error");

    // Separate documents by category
    Document primaryResume = (Document) request.getAttribute("primaryResume");
    List<Document> marksheets = new ArrayList<Document>();
    List<Document> certificates = new ArrayList<Document>();
    List<Document> identities = new ArrayList<Document>();
    List<Document> others = new ArrayList<Document>();

    for (Document doc : documents) {
        int typeId = (doc != null && doc.getDocumentTypeId() != null) ? ((Number) doc.getDocumentTypeId()).intValue() : -1;
        if (typeId > 0) {
            if (typeId == 1) {
                if (primaryResume == null) {
                    primaryResume = doc;
                } else {
                    others.add(doc);
                }
            } else if (typeId == 2) {
                marksheets.add(doc);
            } else if (typeId == 3) {
                certificates.add(doc);
            } else if (typeId == 7) {
                identities.add(doc);
            } else {
                others.add(doc);
            }
        } else {
            others.add(doc);
        }
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Document Vault - ThakurPlacer</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css" rel="stylesheet">
    <style>
        :root {
            --primary-gradient: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
            --card-shadow: 0 10px 25px rgba(0,0,0,0.05);
        }
        body {
            background-color: #f4f6fa;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            min-height: 100vh;
        }
        .navbar-custom {
            background: var(--primary-gradient);
            box-shadow: 0 4px 20px rgba(0,0,0,0.1);
        }
        .stat-card {
            background: white;
            border-radius: 16px;
            border: none;
            box-shadow: var(--card-shadow);
        }
        .role-badge {
            background: #e0e7ff;
            color: #3730a3;
            font-weight: 600;
            padding: 4px 12px;
            border-radius: 20px;
            font-size: 0.85rem;
            white-space: nowrap;
        }
        .vault-hero {
            background: white;
            border-radius: 18px;
            padding: 28px;
            box-shadow: var(--card-shadow);
            border-left: 6px solid #2a5298;
        }
        .doc-card {
            border: 1px solid #e2e8f0;
            border-radius: 14px;
            background: white;
            transition: all 0.2s ease;
        }
        .doc-card:hover {
            border-color: #2a5298;
            box-shadow: 0 8px 18px rgba(42,82,152,0.1);
        }
    </style>
</head>
<body>

    <!-- Unified Student Navigation -->
    <%@ include file="/WEB-INF/views/student/student-nav.jspf" %>

    <div class="container py-4">

        <!-- Flash Notifications -->
        <% if (successMsg != null && !successMsg.isEmpty()) { %>
            <div class="alert alert-success alert-dismissible fade show rounded-3 shadow-sm mb-4" role="alert">
                <i class="fa-solid fa-circle-check me-2"></i> <%= successMsg %>
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        <% } %>
        <% if (errorMsg != null && !errorMsg.isEmpty()) { %>
            <div class="alert alert-danger alert-dismissible fade show rounded-3 shadow-sm mb-4" role="alert">
                <i class="fa-solid fa-triangle-exclamation me-2"></i> <%= errorMsg %>
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        <% } %>

        <!-- Vault Hero -->
        <div class="vault-hero mb-4">
            <div class="row align-items-center g-3">
                <div class="col-md-8">
                    <div class="d-flex align-items-center gap-2 mb-1">
                        <span class="badge bg-primary text-white rounded-pill px-3 py-1">SINGLE SOURCE OF TRUTH</span>
                        <span class="text-primary fw-bold small"><i class="fa-solid fa-shield-halved me-1"></i> Student Document Vault</span>
                    </div>
                    <h3 class="fw-bold text-dark mb-1">Centralized Placement Document Repository</h3>
                    <p class="text-muted small mb-0">Store, manage, and verify your official resume, semester mark sheets, identification, and course certificates for all campus drives.</p>
                </div>
                <div class="col-md-4 text-md-end mt-2 mt-md-0">
                    <button type="button" class="btn btn-primary rounded-pill px-4 py-2 shadow-sm fw-semibold" data-bs-toggle="modal" data-bs-target="#uploadVaultModal">
                        <i class="fa-solid fa-cloud-arrow-up me-1"></i> Upload Document
                    </button>
                </div>
            </div>
        </div>

        <!-- Primary Resume Showcase -->
        <div class="card stat-card p-4 mb-4 border-start border-4 <%= primaryResume != null ? "border-success" : "border-warning" %>">
            <div class="row align-items-center g-3">
                <div class="col-md-8">
                    <div class="d-flex align-items-center gap-3">
                        <div class="p-3 rounded-4 <%= primaryResume != null ? "bg-success-subtle text-success" : "bg-warning-subtle text-warning" %> fs-2 flex-shrink-0">
                            <i class="fa-solid fa-file-lines"></i>
                        </div>
                        <div style="min-width: 0;">
                            <div class="d-flex align-items-center gap-2 flex-wrap">
                                <h5 class="fw-bold mb-0 text-dark">Primary Placement Resume</h5>
                                <% if (primaryResume != null) { %>
                                    <span class="badge bg-success rounded-pill px-2 py-1"><i class="fa-solid fa-check me-1"></i> ACTIVE & VERIFIED</span>
                                <% } else { %>
                                    <span class="badge bg-warning text-dark rounded-pill px-2 py-1"><i class="fa-solid fa-triangle-exclamation me-1"></i> RESUME REQUIRED</span>
                                <% } %>
                            </div>
                            <% if (primaryResume != null) { %>
                                <p class="text-muted small mb-0 mt-1 text-truncate" title="<%= primaryResume.getOriginalFileName() %>">
                                    <strong><%= primaryResume.getOriginalFileName() %></strong> • 
                                    Uploaded: <%= primaryResume.getUploadedAt() != null ? primaryResume.getUploadedAt().toString().substring(0, 16) : "Recently" %> • 
                                    Size: <%= String.format("%.1f KB", primaryResume.getFileSize() / 1024.0) %>
                                </p>
                            <% } else { %>
                                <p class="text-muted small mb-0 mt-1">No primary resume uploaded yet. Your resume is required to apply for active campus drives.</p>
                            <% } %>
                        </div>
                    </div>
                </div>
                <div class="col-md-4 text-md-end mt-2 mt-md-0">
                    <% if (primaryResume != null) { %>
                        <a href="${pageContext.request.contextPath}/app/student/vault/download?id=<%= primaryResume.getDocumentId() %>" class="btn btn-success rounded-pill px-3 py-2 me-2">
                            <i class="fa-solid fa-download me-1"></i> Download
                        </a>
                        <a href="${pageContext.request.contextPath}/app/student/vault/delete?id=<%= primaryResume.getDocumentId() %>" 
                           class="btn btn-outline-danger rounded-pill px-3 py-2"
                           onclick="return confirm('Are you sure you want to delete your primary resume? You will need to upload a new one to apply for drives.');">
                            <i class="fa-solid fa-trash me-1"></i> Replace / Remove
                        </a>
                    <% } else { %>
                        <button type="button" class="btn btn-warning rounded-pill px-4 py-2 fw-semibold" onclick="openUploadModalWithCategory(1)">
                            <i class="fa-solid fa-upload me-1"></i> Upload Resume (PDF)
                        </button>
                    <% } %>
                </div>
            </div>
        </div>

        <!-- Categorized Documents Grid -->
        <div class="row g-4">
            <!-- Marksheets Section -->
            <div class="col-lg-6">
                <div class="card stat-card p-4 h-100">
                    <div class="d-flex justify-content-between align-items-center mb-3 pb-2 border-bottom">
                        <div>
                            <h5 class="fw-bold text-dark mb-1">
                                <i class="fa-solid fa-graduation-cap text-primary me-2"></i> Mark Sheets & Transcripts
                            </h5>
                            <small class="text-muted">1 Active Submission per Semester • Automated AI & Verification Audit</small>
                        </div>
                        <button type="button" class="btn btn-sm btn-outline-primary rounded-pill px-3" onclick="openUploadModalWithCategory(2)">
                            <i class="fa-solid fa-plus me-1"></i> Add / Replace
                        </button>
                    </div>

                    <div class="alert alert-light border small py-2 mb-3 text-muted">
                        <i class="fa-solid fa-circle-info text-primary me-1"></i>
                        <strong>Semester Records:</strong> Each semester maintains one active marksheet. Re-uploading automatically supersedes and archives older scans.
                    </div>

                    <% 
                        if (!marksheets.isEmpty()) { 
                            marksheets.sort((a, b) -> {
                                int s1 = a.getSemester() != null ? a.getSemester() : 99;
                                int s2 = b.getSemester() != null ? b.getSemester() : 99;
                                return Integer.compare(s1, s2);
                            });
                    %>
                        <div class="row g-3">
                            <% for (Document doc : marksheets) { 
                                String vStatus = doc.getVerificationStatus() != null ? doc.getVerificationStatus() : "PENDING_VERIFICATION";
                                boolean isVerified = "VERIFIED".equalsIgnoreCase(vStatus);
                                Integer semNum = doc.getSemester();
                            %>
                                <div class="col-12">
                                    <div class="doc-card p-3">
                                        <div class="d-flex justify-content-between align-items-start mb-2">
                                            <div>
                                                <span class="badge bg-primary-subtle text-primary border border-primary-subtle rounded-pill me-1">
                                                    <%= semNum != null ? ("Semester " + semNum) : "General Marksheet" %>
                                                </span>
                                                <span class="badge bg-light text-secondary border rounded-pill">
                                                    v<%= doc.getVersion() != null ? doc.getVersion() : 1 %>
                                                </span>
                                            </div>
                                            <div>
                                                <% if (isVerified) { %>
                                                    <span class="badge bg-success-subtle text-success border border-success-subtle rounded-pill">
                                                        <i class="fa-solid fa-circle-check me-1"></i> Verified
                                                    </span>
                                                <% } else if ("REJECTED".equalsIgnoreCase(vStatus)) { %>
                                                    <span class="badge bg-danger-subtle text-danger border border-danger-subtle rounded-pill">
                                                        <i class="fa-solid fa-circle-xmark me-1"></i> Rejected
                                                    </span>
                                                <% } else if ("MISMATCH_DETECTED".equalsIgnoreCase(vStatus)) { %>
                                                    <span class="badge bg-warning-subtle text-warning border border-warning-subtle rounded-pill">
                                                        <i class="fa-solid fa-triangle-exclamation me-1"></i> Review Required
                                                    </span>
                                                <% } else { %>
                                                    <span class="badge bg-info-subtle text-info border border-info-subtle rounded-pill">
                                                        <i class="fa-solid fa-clock me-1"></i> Pending Verification
                                                    </span>
                                                <% } %>
                                            </div>
                                        </div>

                                        <div class="d-flex justify-content-between align-items-center">
                                            <div class="d-flex align-items-center gap-3" style="min-width: 0; flex: 1;">
                                                <div class="text-primary fs-3 flex-shrink-0"><i class="fa-solid fa-file-pdf"></i></div>
                                                <div style="min-width: 0;">
                                                    <div class="fw-semibold text-dark text-truncate" title="<%= doc.getOriginalFileName() %>"><%= doc.getOriginalFileName() %></div>
                                                    <small class="text-muted"><%= String.format("%.1f KB", doc.getFileSize() / 1024.0) %> • Uploaded: <%= doc.getUploadedAt() != null ? doc.getUploadedAt().toString().substring(0, 10) : "-" %></small>
                                                </div>
                                            </div>

                                            <div class="d-flex gap-2 flex-shrink-0 ms-2">
                                                <a href="${pageContext.request.contextPath}/app/student/vault/download?id=<%= doc.getDocumentId() %>" class="btn btn-sm btn-outline-primary rounded-pill px-2 py-1" title="Download / Preview">
                                                    <i class="fa-solid fa-eye me-1"></i> Preview
                                                </a>
                                                <button type="button" class="btn btn-sm btn-outline-secondary rounded-pill px-2 py-1" onclick="openReplaceModal(<%= semNum != null ? semNum : 1 %>)" title="Replace with new scan">
                                                    <i class="fa-solid fa-arrows-rotate me-1"></i> Replace
                                                </button>
                                                <% if (isVerified) { %>
                                                    <button type="button" class="btn btn-sm btn-light rounded-pill px-2 py-1 text-muted border" disabled title="Verified marksheets cannot be deleted directly. Contact Placement Cell.">
                                                        <i class="fa-solid fa-lock me-1"></i> Locked
                                                    </button>
                                                <% } else { %>
                                                    <a href="${pageContext.request.contextPath}/app/student/vault/delete?id=<%= doc.getDocumentId() %>" class="btn btn-sm btn-outline-danger rounded-pill px-2 py-1" onclick="return confirm('Withdraw and delete this unverified marksheet for <%= semNum != null ? ("Semester " + semNum) : "this record" %>?');" title="Withdraw / Delete">
                                                        <i class="fa-solid fa-trash-can me-1"></i> Withdraw
                                                    </a>
                                                <% } %>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            <% } %>
                        </div>
                    <% } else { %>
                        <div class="text-center py-4 text-muted small">
                            <i class="fa-regular fa-folder-open fs-2 mb-2 d-block text-secondary"></i>
                            No semester mark sheets uploaded yet.
                        </div>
                    <% } %>
                </div>
            </div>

            <!-- Certificates Section -->
            <div class="col-lg-6">
                <div class="card stat-card p-4 h-100">
                    <div class="d-flex justify-content-between align-items-center mb-3 pb-2 border-bottom">
                        <h5 class="fw-bold text-dark mb-0">
                            <i class="fa-solid fa-certificate text-warning me-2"></i> Certifications & Accreditations
                        </h5>
                        <button type="button" class="btn btn-sm btn-outline-warning text-dark rounded-pill px-3" onclick="openUploadModalWithCategory(3)">
                            <i class="fa-solid fa-plus me-1"></i> Add Certificate
                        </button>
                    </div>
                    <% if (!certificates.isEmpty()) { %>
                        <div class="row g-3">
                            <% for (Document doc : certificates) { %>
                                <div class="col-12">
                                    <div class="doc-card p-3 d-flex justify-content-between align-items-center">
                                        <div class="d-flex align-items-center gap-3" style="min-width: 0; flex: 1;">
                                            <div class="text-warning fs-3 flex-shrink-0"><i class="fa-solid fa-award"></i></div>
                                            <div style="min-width: 0;">
                                                <div class="fw-semibold text-dark text-truncate" title="<%= doc.getOriginalFileName() %>"><%= doc.getOriginalFileName() %></div>
                                                <small class="text-muted"><%= String.format("%.1f KB", doc.getFileSize() / 1024.0) %> • <%= doc.getUploadedAt() != null ? doc.getUploadedAt().toString().substring(0, 10) : "" %></small>
                                            </div>
                                        </div>
                                        <div class="d-flex gap-2 flex-shrink-0 ms-2">
                                            <a href="${pageContext.request.contextPath}/app/student/vault/download?id=<%= doc.getDocumentId() %>" class="btn btn-sm btn-outline-primary rounded-circle" title="Download">
                                                <i class="fa-solid fa-download"></i>
                                            </a>
                                            <a href="${pageContext.request.contextPath}/app/student/vault/delete?id=<%= doc.getDocumentId() %>" class="btn btn-sm btn-outline-danger rounded-circle" onclick="return confirm('Delete this certificate document?');" title="Delete">
                                                <i class="fa-solid fa-trash-can"></i>
                                            </a>
                                        </div>
                                    </div>
                                </div>
                            <% } %>
                        </div>
                    <% } else { %>
                        <div class="text-center py-4 text-muted small">
                            <i class="fa-regular fa-folder-open fs-2 mb-2 d-block text-secondary"></i>
                            No certificates uploaded yet.
                        </div>
                    <% } %>
                </div>
            </div>

            <!-- Identity Documents -->
            <div class="col-lg-6">
                <div class="card stat-card p-4 h-100">
                    <div class="d-flex justify-content-between align-items-center mb-3 pb-2 border-bottom">
                        <h5 class="fw-bold text-dark mb-0">
                            <i class="fa-solid fa-id-badge text-info me-2"></i> Identity Proofs (College ID / Govt ID)
                        </h5>
                        <button type="button" class="btn btn-sm btn-outline-info rounded-pill px-3" onclick="openUploadModalWithCategory(7)">
                            <i class="fa-solid fa-plus me-1"></i> Add ID Proof
                        </button>
                    </div>
                    <% if (!identities.isEmpty()) { %>
                        <div class="row g-3">
                            <% for (Document doc : identities) { %>
                                <div class="col-12">
                                    <div class="doc-card p-3 d-flex justify-content-between align-items-center">
                                        <div class="d-flex align-items-center gap-3" style="min-width: 0; flex: 1;">
                                            <div class="text-info fs-3 flex-shrink-0"><i class="fa-solid fa-id-card"></i></div>
                                            <div style="min-width: 0;">
                                                <div class="fw-semibold text-dark text-truncate" title="<%= doc.getOriginalFileName() %>"><%= doc.getOriginalFileName() %></div>
                                                <small class="text-muted"><%= String.format("%.1f KB", doc.getFileSize() / 1024.0) %> • <%= doc.getUploadedAt() != null ? doc.getUploadedAt().toString().substring(0, 10) : "" %></small>
                                            </div>
                                        </div>
                                        <div class="d-flex gap-2 flex-shrink-0 ms-2">
                                            <a href="${pageContext.request.contextPath}/app/student/vault/download?id=<%= doc.getDocumentId() %>" class="btn btn-sm btn-outline-primary rounded-circle" title="Download">
                                                <i class="fa-solid fa-download"></i>
                                            </a>
                                            <a href="${pageContext.request.contextPath}/app/student/vault/delete?id=<%= doc.getDocumentId() %>" class="btn btn-sm btn-outline-danger rounded-circle" onclick="return confirm('Delete this identity document?');" title="Delete">
                                                <i class="fa-solid fa-trash-can"></i>
                                            </a>
                                        </div>
                                    </div>
                                </div>
                            <% } %>
                        </div>
                    <% } else { %>
                        <div class="text-center py-4 text-muted small">
                            <i class="fa-regular fa-folder-open fs-2 mb-2 d-block text-secondary"></i>
                            No identity documents uploaded yet.
                        </div>
                    <% } %>
                </div>
            </div>

            <!-- Other Documents -->
            <div class="col-lg-6">
                <div class="card stat-card p-4 h-100">
                    <div class="d-flex justify-content-between align-items-center mb-3 pb-2 border-bottom">
                        <h5 class="fw-bold text-dark mb-0">
                            <i class="fa-solid fa-folder-tree text-secondary me-2"></i> Other Placement Documents
                        </h5>
                        <button type="button" class="btn btn-sm btn-outline-secondary rounded-pill px-3" onclick="openUploadModalWithCategory(5)">
                            <i class="fa-solid fa-plus me-1"></i> Add Other
                        </button>
                    </div>
                    <% if (!others.isEmpty()) { %>
                        <div class="row g-3">
                            <% for (Document doc : others) { %>
                                <div class="col-12">
                                    <div class="doc-card p-3 d-flex justify-content-between align-items-center">
                                        <div class="d-flex align-items-center gap-3" style="min-width: 0; flex: 1;">
                                            <div class="text-secondary fs-3 flex-shrink-0"><i class="fa-solid fa-file"></i></div>
                                            <div style="min-width: 0;">
                                                <div class="fw-semibold text-dark text-truncate" title="<%= doc.getOriginalFileName() %>"><%= doc.getOriginalFileName() %></div>
                                                <small class="text-muted"><%= String.format("%.1f KB", doc.getFileSize() / 1024.0) %> • <%= doc.getUploadedAt() != null ? doc.getUploadedAt().toString().substring(0, 10) : "" %></small>
                                            </div>
                                        </div>
                                        <div class="d-flex gap-2 flex-shrink-0 ms-2">
                                            <a href="${pageContext.request.contextPath}/app/student/vault/download?id=<%= doc.getDocumentId() %>" class="btn btn-sm btn-outline-primary rounded-circle" title="Download">
                                                <i class="fa-solid fa-download"></i>
                                            </a>
                                            <a href="${pageContext.request.contextPath}/app/student/vault/delete?id=<%= doc.getDocumentId() %>" class="btn btn-sm btn-outline-danger rounded-circle" onclick="return confirm('Delete this document?');" title="Delete">
                                                <i class="fa-solid fa-trash-can"></i>
                                            </a>
                                        </div>
                                    </div>
                                </div>
                            <% } %>
                        </div>
                    <% } else { %>
                        <div class="text-center py-4 text-muted small">
                            <i class="fa-regular fa-folder-open fs-2 mb-2 d-block text-secondary"></i>
                            No additional documents uploaded.
                        </div>
                    <% } %>
                </div>
            </div>
        </div>

    </div>

    <!-- Upload Document Modal -->
    <div class="modal fade" id="uploadVaultModal" tabindex="-1">
        <div class="modal-dialog">
            <div class="modal-content">
                <form action="${pageContext.request.contextPath}/app/student/vault" method="POST" enctype="multipart/form-data">
                    <div class="modal-header">
                        <h5 class="modal-title fw-bold"><i class="fa-solid fa-cloud-arrow-up text-primary me-2"></i> Upload to Document Vault</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body">
                        <div class="mb-3">
                            <label class="form-label small fw-semibold">Document Category <span class="text-danger">*</span></label>
                            <select name="documentTypeId" id="upload_documentTypeId" class="form-select" required>
                                <option value="1">Primary Placement Resume (PDF, DOC, DOCX)</option>
                                <option value="2">Semester Mark Sheet / Transcript (PDF, JPG, PNG)</option>
                                <option value="3">Course / Skill Certification (PDF, JPG, PNG)</option>
                                <option value="7">Identity Document / College ID (PDF, JPG, PNG)</option>
                                <option value="5">Other Placement Supporting Document (PDF, DOC, JPG, PNG)</option>
                            </select>
                        </div>
                        <div class="mb-3" id="semesterSelectGroup" style="display: none;">
                            <label class="form-label small fw-semibold">Semester Applicable <span class="text-danger">*</span></label>
                            <select name="semester" id="upload_semester" class="form-select">
                                <option value="1">Semester 1</option>
                                <option value="2">Semester 2</option>
                                <option value="3">Semester 3</option>
                                <option value="4">Semester 4</option>
                                <option value="5">Semester 5</option>
                                <option value="6">Semester 6</option>
                                <option value="7">Semester 7</option>
                                <option value="8">Semester 8</option>
                            </select>
                            <div class="form-text small text-warning mt-1">
                                <i class="fa-solid fa-triangle-exclamation me-1"></i>
                                If a marksheet already exists for this semester, this upload will replace it and the previous version will be safely archived.
                            </div>
                        </div>
                        <div class="mb-3">
                            <label class="form-label small fw-semibold">Select File <span class="text-danger">*</span></label>
                            <input type="file" name="file" id="vault_file_input" class="form-control" required>
                            <div class="form-text small">Maximum file size: 15 MB. Files are stored securely with strict verification.</div>
                        </div>
                        <div class="alert alert-info small py-2 mb-0">
                            <i class="fa-solid fa-shield-halved me-1"></i> Uploaded documents are cryptographically verified for safe MIME types and stored in your private vault folder.
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
                        <button type="submit" class="btn btn-primary px-4"><i class="fa-solid fa-upload me-1"></i> Upload File</button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        function openUploadModalWithCategory(typeId) {
            document.getElementById('upload_documentTypeId').value = typeId;
            toggleCategoryFields(typeId);
            new bootstrap.Modal(document.getElementById('uploadVaultModal')).show();
        }

        function openReplaceModal(sem) {
            document.getElementById('upload_documentTypeId').value = 2;
            const semEl = document.getElementById('upload_semester');
            if (semEl) semEl.value = sem;
            toggleCategoryFields(2);
            new bootstrap.Modal(document.getElementById('uploadVaultModal')).show();
        }

        function toggleCategoryFields(typeId) {
            const semGroup = document.getElementById('semesterSelectGroup');
            if (semGroup) {
                if (parseInt(typeId) === 2) {
                    semGroup.style.display = 'block';
                } else {
                    semGroup.style.display = 'none';
                }
            }
        }

        document.getElementById('upload_documentTypeId').addEventListener('change', function() {
            toggleCategoryFields(this.value);
        });
    </script>
</body>
</html>
