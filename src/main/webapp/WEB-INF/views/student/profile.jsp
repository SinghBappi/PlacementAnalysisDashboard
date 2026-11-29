<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.nlogistic.model.StudentProfile" %>
<%@ page import="com.nlogistic.model.StudentAcademicRecord" %>
<%@ page import="com.nlogistic.model.Department" %>
<%@ page import="com.nlogistic.model.AcademicYear" %>
<%@ page import="java.util.List" %>
<%@ include file="/WEB-INF/views/common/auth-guard.jspf" %>
<%
    StudentProfile profile = (StudentProfile) request.getAttribute("studentProfile");
    List<Department> departments = (List<Department>) request.getAttribute("departments");
    List<AcademicYear> academicYears = (List<AcademicYear>) request.getAttribute("academicYears");
    List<StudentAcademicRecord> academicRecords = (List<StudentAcademicRecord>) request.getAttribute("academicRecords");
    
    // Resilient flash message extraction
    String successMsg = (String) request.getAttribute("success");
    if (successMsg == null || successMsg.trim().isEmpty()) {
        successMsg = (String) request.getAttribute("successMessage");
    }
    if (successMsg == null || successMsg.trim().isEmpty()) {
        if ("true".equalsIgnoreCase(request.getParameter("updateSuccess"))) {
            successMsg = "Profile details updated successfully!";
        } else if ("true".equalsIgnoreCase(request.getParameter("academicSuccess"))) {
            successMsg = "Academic semester record saved successfully!";
        } else if ("true".equalsIgnoreCase(request.getParameter("recordDeleted"))) {
            successMsg = "Academic record deleted successfully!";
        } else if ("true".equalsIgnoreCase(request.getParameter("marksheetDeleted"))) {
            successMsg = "Unverified marksheet deleted successfully. You can upload a new marksheet now.";
        }
    }

    String errorMsg = (String) request.getAttribute("error");
    if (errorMsg == null || errorMsg.trim().isEmpty()) {
        errorMsg = (String) request.getAttribute("errorMessage");
    }
    if (errorMsg == null || errorMsg.trim().isEmpty()) {
        errorMsg = request.getParameter("error");
    }

    boolean hasPhoto = (profile != null && profile.getPhotoUrl() != null && !profile.getPhotoUrl().trim().isEmpty());
    String initialLetter = (profile != null && profile.getFirstName() != null && !profile.getFirstName().isEmpty()) 
            ? profile.getFirstName().substring(0, 1).toUpperCase() : "S";

    Department studentDept = null;
    if (departments != null && profile != null && profile.getDepartmentId() != null) {
        for (Department d : departments) {
            if (d.getDepartmentId().equals(profile.getDepartmentId())) {
                studentDept = d;
                break;
            }
        }
    }
    int maxSemesters = (studentDept != null && studentDept.getMaxSemesters() != null && studentDept.getMaxSemesters() > 0)
            ? studentDept.getMaxSemesters() : 6;
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Profile & Academics - ThakurPlacer</title>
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
        .profile-header-card {
            background: white;
            border-radius: 18px;
            padding: 28px;
            box-shadow: var(--card-shadow);
            border-left: 6px solid #2a5298;
            overflow: hidden;
        }
        .avatar-circle {
            width: 84px;
            height: 84px;
            border-radius: 50%;
            background: linear-gradient(135deg, #2a5298, #1e3c72);
            color: white;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 32px;
            font-weight: bold;
            flex-shrink: 0;
            border: 3px solid #2a5298;
        }
        .profile-photo-img {
            width: 84px;
            height: 84px;
            border-radius: 50%;
            object-fit: cover;
            flex-shrink: 0;
            border: 3px solid #2a5298;
            box-shadow: 0 4px 10px rgba(0,0,0,0.1);
        }
        .form-control, .form-select {
            border-radius: 8px;
            min-height: 42px;
            border: 1px solid #cbd5e1;
            transition: background-color 0.2s ease, border-color 0.2s ease;
        }
        .form-control:focus, .form-select:focus {
            border-color: #2a5298;
            box-shadow: 0 0 0 3px rgba(42, 82, 152, 0.15);
        }
        .view-mode-input {
            background-color: #f8fafc !important;
            border-color: #e2e8f0 !important;
            color: #334155 !important;
            cursor: default;
        }
        .view-mode-input:focus {
            background-color: #f8fafc !important;
            border-color: #e2e8f0 !important;
            box-shadow: none !important;
        }
        .table th {
            font-weight: 600;
            font-size: 0.8rem;
            letter-spacing: 0.5px;
            white-space: nowrap;
        }
        .stat-box {
            min-width: 110px;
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

        <!-- Profile Overview Header -->
        <div class="profile-header-card mb-4">
            <div class="row align-items-center g-3">
                <div class="col-auto text-center">
                    <img src="${pageContext.request.contextPath}/app/student/photo?t=<%= System.currentTimeMillis() %>" 
                         alt="Photo" class="profile-photo-img" id="headerPhotoImg" 
                         onerror="this.style.display='none'; document.getElementById('headerInitialCircle').style.display='flex';"
                         style="<%= hasPhoto ? "" : "display: none;" %>">
                    <div class="avatar-circle" id="headerInitialCircle" style="<%= hasPhoto ? "display: none;" : "display: flex;" %>">
                        <%= initialLetter %>
                    </div>
                    <div class="mt-2 d-flex gap-1 justify-content-center">
                        <button type="button" class="btn btn-sm btn-outline-primary rounded-pill px-2 py-0" style="font-size: 0.75rem;" data-bs-toggle="modal" data-bs-target="#photoModal">
                            <i class="fa-solid fa-camera me-1"></i> <%= hasPhoto ? "Change" : "Upload" %>
                        </button>
                        <% if (hasPhoto) { %>
                            <form action="${pageContext.request.contextPath}/app/student/photo" method="POST" class="d-inline" onsubmit="return confirm('Remove profile photo and restore default avatar?');">
                                <input type="hidden" name="action" value="remove">
                                <button type="submit" class="btn btn-sm btn-outline-danger rounded-pill px-2 py-0" style="font-size: 0.75rem;" title="Remove Photo">
                                    <i class="fa-solid fa-trash"></i>
                                </button>
                            </form>
                        <% } %>
                    </div>
                </div>
                <div class="col">
                    <h3 class="fw-bold text-dark mb-1">
                        <%= (profile != null && profile.getFullName() != null && !profile.getFullName().isEmpty()) ? profile.getFullName() : ((profile != null && profile.getFirstName() != null) ? (profile.getFirstName() + " " + (profile.getLastName() != null ? profile.getLastName() : "")) : "Student Profile") %>
                    </h3>
                    <div class="d-flex flex-wrap align-items-center gap-3 text-muted small">
                        <span><i class="fa-solid fa-fingerprint me-1 text-primary"></i> Student ID: <strong id="headerStudentId">#<%= (profile != null && profile.getStudentId() != null) ? profile.getStudentId() : "-" %></strong></span>
                        <span><i class="fa-solid fa-building-columns me-1 text-primary"></i> Dept: <strong><%= (profile != null && profile.getDepartmentName() != null) ? profile.getDepartmentName() : "Information Technology" %></strong></span>
                        <span><i class="fa-solid fa-calendar-check me-1 text-primary"></i> Batch: <strong><%= (profile != null && profile.getGraduationYear() != null) ? profile.getGraduationYear() : "2027" %></strong></span>
                        <span>
                            <span class="badge <%= (profile != null && "ACTIVE".equals(profile.getProfileStatus())) ? "bg-success" : "bg-warning text-dark" %> rounded-pill px-3 py-1">
                                <i class="fa-solid fa-circle-dot me-1"></i> <%= (profile != null && profile.getProfileStatus() != null) ? profile.getProfileStatus() : "ACTIVE" %>
                            </span>
                        </span>
                    </div>
                </div>
                <div class="col-12 col-md-auto text-md-end mt-2 mt-md-0">
                    <div class="d-flex flex-wrap gap-2 justify-content-center justify-content-md-end">
                        <div class="text-center bg-light p-2 rounded-3 border px-3 stat-box">
                            <div class="text-muted small fw-semibold">Overall CGPA</div>
                            <div class="fs-4 fw-bold text-primary"><%= (profile != null && profile.getCurrentCgpa() != null) ? String.format("%.2f", profile.getCurrentCgpa()) : "0.00" %></div>
                        </div>
                        <div class="text-center bg-light p-2 rounded-3 border px-3 stat-box">
                            <div class="text-muted small fw-semibold">Active Backlogs</div>
                            <div class="fs-4 fw-bold <%= (profile != null && profile.getActiveBacklogs() != null && profile.getActiveBacklogs() > 0) ? "text-danger" : "text-success" %>">
                                <%= (profile != null && profile.getActiveBacklogs() != null) ? profile.getActiveBacklogs() : "0" %>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <div class="row g-4">
            <!-- Left Column: Personal & Institutional Details Form (Controlled Editing) -->
            <div class="col-lg-5">
                <div class="card stat-card p-4 h-100">
                    <div class="d-flex justify-content-between align-items-center mb-3 pb-2 border-bottom">
                        <h5 class="fw-bold text-dark mb-0">
                            <i class="fa-solid fa-user-pen text-primary me-2"></i> Personal Details
                        </h5>
                        <div class="d-flex align-items-center gap-2">
                            <span id="personalModeBadge" class="badge bg-secondary-subtle text-secondary px-2 py-1">
                                <i class="fa-solid fa-lock me-1"></i> View Mode
                            </span>
                            <button type="button" class="btn btn-sm btn-outline-primary rounded-pill px-3" id="btnEditPersonal" onclick="enablePersonalEdit()">
                                <i class="fa-solid fa-pen-to-square me-1"></i> Edit Details
                            </button>
                        </div>
                    </div>

                    <form action="${pageContext.request.contextPath}/app/student/profile" method="POST" id="profileForm" onsubmit="return validateAndSubmitProfile(event)">
                        <input type="hidden" name="fullName" id="profile_fullName" value="<%= (profile != null && profile.getFullName() != null) ? profile.getFullName() : "" %>">
                        <div class="row g-3">
                            <div class="col-md-6">
                                <label class="form-label small fw-semibold text-muted">First Name <span class="text-danger">*</span></label>
                                <input type="text" name="firstName" id="firstName" class="form-control controlled-input view-mode-input" 
                                       value="<%= (profile != null && profile.getFirstName() != null) ? profile.getFirstName() : "" %>" 
                                       readonly required oninput="syncFullName()">
                            </div>
                            <div class="col-md-6">
                                <label class="form-label small fw-semibold text-muted">Last Name <span class="text-danger">*</span></label>
                                <input type="text" name="lastName" id="lastName" class="form-control controlled-input view-mode-input" 
                                       value="<%= (profile != null && profile.getLastName() != null) ? profile.getLastName() : "" %>" 
                                       readonly required oninput="syncFullName()">
                            </div>
                            <div class="col-md-6">
                                <label class="form-label small fw-semibold text-muted"><i class="fa-solid fa-fingerprint text-primary me-1"></i> Student ID (Permanent Identity)</label>
                                <input type="text" class="form-control bg-light font-monospace fw-bold text-primary" 
                                       value="ID #<%= (profile != null && profile.getStudentId() != null) ? profile.getStudentId() : "-" %>" 
                                       readonly>
                                <input type="hidden" name="rollNumber" id="rollNumber" value="<%= (profile != null && profile.getRollNumber() != null) ? profile.getRollNumber() : "" %>">
                                <small class="text-muted" style="font-size: 0.72rem;">Permanent internal ID generated by database</small>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label small fw-semibold text-muted">Mobile / Contact</label>
                                <input type="text" name="phone" id="phone" class="form-control controlled-input view-mode-input" 
                                       placeholder="10-digit mobile" 
                                       value="<%= (profile != null && profile.getContactNumber() != null) ? profile.getContactNumber() : "" %>" 
                                       readonly>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label small fw-semibold text-muted">Date of Birth</label>
                                <input type="date" name="dateOfBirth" id="dateOfBirth" class="form-control controlled-input view-mode-input" 
                                       value="<%= (profile != null && profile.getDateOfBirth() != null) ? profile.getDateOfBirth().toString() : "" %>" 
                                       readonly>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label small fw-semibold text-muted">Gender</label>
                                <select name="gender" id="gender" class="form-select controlled-select view-mode-input" disabled>
                                    <option value="">Select Gender</option>
                                    <option value="MALE" <%= (profile != null && "MALE".equalsIgnoreCase(profile.getGender())) ? "selected" : "" %>>Male</option>
                                    <option value="FEMALE" <%= (profile != null && "FEMALE".equalsIgnoreCase(profile.getGender())) ? "selected" : "" %>>Female</option>
                                    <option value="OTHER" <%= (profile != null && "OTHER".equalsIgnoreCase(profile.getGender())) ? "selected" : "" %>>Other</option>
                                </select>
                            </div>
                            <div class="col-12">
                                <label class="form-label small fw-semibold text-muted">Department</label>
                                <select name="departmentId" id="departmentId" class="form-select controlled-select view-mode-input" disabled>
                                    <option value="">Select Department</option>
                                    <% if (departments != null) {
                                        for (Department d : departments) {
                                            boolean sel = (profile != null && profile.getDepartmentId() != null && profile.getDepartmentId().equals(d.getDepartmentId()));
                                    %>
                                        <option value="<%= d.getDepartmentId() %>" <%= sel ? "selected" : "" %>><%= d.getDepartmentName() %> (<%= d.getDepartmentCode() %>)</option>
                                    <%  }
                                    } %>
                                </select>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label small fw-semibold text-muted">Graduation Year</label>
                                <input type="number" name="graduationYear" id="graduationYear" class="form-control controlled-input view-mode-input" 
                                       min="2020" max="2035" 
                                       value="<%= (profile != null && profile.getGraduationYear() != null) ? profile.getGraduationYear() : 2027 %>" 
                                       readonly>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label small fw-semibold text-muted">Academic Year Batch</label>
                                <select name="academicYearId" id="academicYearId" class="form-select controlled-select view-mode-input" disabled>
                                    <% if (academicYears != null && !academicYears.isEmpty()) {
                                        for (AcademicYear ay : academicYears) {
                                            boolean sel = (profile != null && profile.getAcademicYearId() != null && profile.getAcademicYearId().equals(ay.getAcademicYearId()));
                                    %>
                                        <option value="<%= ay.getAcademicYearId() %>" <%= sel ? "selected" : "" %>><%= ay.getYearName() %></option>
                                    <%  }
                                    } else { %>
                                        <option value="1" selected>2026-27</option>
                                    <% } %>
                                </select>
                            </div>
                            <div class="col-12">
                                <label class="form-label small fw-semibold text-muted">Registered Email <span class="badge bg-secondary-subtle text-secondary small ms-1">Protected Account Identity</span></label>
                                <input type="email" class="form-control bg-light text-muted" value="<%= (user != null && user.getEmail() != null) ? user.getEmail() : "" %>" readonly disabled>
                            </div>
                            <div class="col-12">
                                <label class="form-label small fw-semibold text-muted">Permanent / Residential Address</label>
                                <textarea name="address" id="address" class="form-control controlled-input view-mode-input" rows="3" placeholder="Enter complete address..." readonly><%= (profile != null && profile.getAddress() != null) ? profile.getAddress() : "" %></textarea>
                            </div>

                            <!-- Edit Action Buttons (Hidden by default in View Mode) -->
                            <div class="col-12 mt-3 d-none" id="personalActionButtons">
                                <div class="d-flex justify-content-end gap-2">
                                    <button type="button" class="btn btn-light rounded-pill px-4" onclick="cancelPersonalEdit()">
                                        <i class="fa-solid fa-xmark me-1"></i> Cancel
                                    </button>
                                    <button type="submit" class="btn btn-primary rounded-pill px-4 shadow-sm" id="btnSavePersonal">
                                        <i class="fa-solid fa-floppy-disk me-1"></i> Save Changes
                                    </button>
                                </div>
                            </div>
                        </div>
                    </form>
                </div>
            </div>

            <!-- Right Column: Semester Academic Records -->
            <div class="col-lg-7">
                <div class="card stat-card p-4 h-100">
                    <div class="d-flex justify-content-between align-items-center mb-3 pb-2 border-bottom">
                        <h5 class="fw-bold text-dark mb-0">
                            <i class="fa-solid fa-book-bookmark text-primary me-2"></i> Semester-wise Academic Records
                        </h5>
                        <button type="button" class="btn btn-sm btn-primary rounded-pill px-3" data-bs-toggle="modal" data-bs-target="#addRecordModal">
                            <i class="fa-solid fa-plus me-1"></i> Add / Update Semester
                        </button>
                    </div>

                    <p class="text-muted small mb-3">
                        Semester records enforce strict uniqueness per semester. Updating a semester modifies that specific semester without duplicating rows.
                    </p>

                    <% if (academicRecords != null && !academicRecords.isEmpty()) { %>
                        <div class="table-responsive">
                            <table class="table table-hover align-middle">
                                <thead class="table-light small text-uppercase text-muted">
                                    <tr>
                                        <th>Sem</th>
                                        <th>Exam Roll No</th>
                                        <th>SGPA</th>
                                        <th>Percentage</th>
                                        <th>Backlogs</th>
                                        <th>Exam Period</th>
                                        <th>Status</th>
                                        <th>Subjects</th>
                                        <th class="text-end">Actions</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <% for (StudentAcademicRecord rec : academicRecords) { %>
                                        <tr>
                                            <td class="fw-bold text-primary">Sem <%= rec.getSemester() %></td>
                                            <td>
                                                <span class="badge bg-light text-dark border font-monospace"><%= rec.getExamRollNumber() != null && !rec.getExamRollNumber().isBlank() ? rec.getExamRollNumber() : (rec.getExamSeatNumber() != null && !rec.getExamSeatNumber().isBlank() ? rec.getExamSeatNumber() : "-") %></span>
                                            </td>
                                            <td class="fw-semibold text-dark"><%= rec.getSgpa() != null ? String.format("%.2f", rec.getSgpa()) : (rec.getCgpa() != null ? String.format("%.2f", rec.getCgpa()) : "-") %></td>
                                            <td><%= rec.getPercentage() != null ? String.format("%.1f%%", rec.getPercentage()) : "-" %></td>
                                            <td>
                                                <% if (rec.getActiveBacklogs() != null && rec.getActiveBacklogs() > 0) { %>
                                                    <span class="badge bg-danger-subtle text-danger border border-danger-subtle px-2 py-1"><%= rec.getActiveBacklogs() %> Active</span>
                                                <% } else { %>
                                                    <span class="badge bg-success-subtle text-success border border-success-subtle px-2 py-1">0 Clear</span>
                                                <% } %>
                                            </td>
                                            <td class="small text-muted"><%= rec.getExamMonthYear() != null ? rec.getExamMonthYear() : "-" %></td>
                                            <td>
                                                <% if ("VERIFIED".equalsIgnoreCase(rec.getVerificationStatus())) { %>
                                                    <span class="badge bg-success rounded-pill px-2 py-1"><i class="fa-solid fa-check me-1"></i> Verified</span>
                                                <% } else if ("REJECTED".equalsIgnoreCase(rec.getVerificationStatus())) { %>
                                                    <span class="badge bg-danger rounded-pill px-2 py-1"><i class="fa-solid fa-xmark me-1"></i> Rejected</span>
                                                <% } else { %>
                                                    <span class="badge bg-warning text-dark rounded-pill px-2 py-1"><i class="fa-regular fa-clock me-1"></i> Pending</span>
                                                <% } %>
                                            </td>
                                            <td>
                                                <button type="button" class="btn btn-outline-primary btn-sm rounded-pill px-2 py-0" 
                                                        onclick="viewSubjectsModal(<%= rec.getRecordId() %>, <%= rec.getSemester() %>)" title="View Subject Breakdown">
                                                    <i class="fa-solid fa-table-list me-1"></i> View
                                                </button>
                                            </td>
                                            <td class="text-end text-nowrap">
                                                <% if ("VERIFIED".equalsIgnoreCase(rec.getVerificationStatus())) { %>
                                                    <% if (rec.getDocumentId() != null && rec.getDocumentId() > 0) { %>
                                                        <a href="${pageContext.request.contextPath}/app/student/vault/download?id=<%= rec.getDocumentId() %>" 
                                                           class="btn btn-outline-success btn-sm rounded-circle me-1" title="View Verified Marksheet" target="_blank">
                                                            <i class="fa-solid fa-file-circle-check"></i>
                                                        </a>
                                                    <% } %>
                                                    <button type="button" class="btn btn-outline-secondary btn-sm rounded-circle opacity-50" disabled 
                                                            title="This academic record is already officially verified. Contact Placement Cell for corrections.">
                                                        <i class="fa-solid fa-lock"></i>
                                                    </button>
                                                <% } else { %>
                                                    <button type="button" class="btn btn-outline-primary btn-sm rounded-circle me-1" 
                                                            onclick="openUploadMarksheetModal(<%= rec.getRecordId() %>, <%= rec.getSemester() %>)" 
                                                            title="<%= rec.getDocumentId() != null ? "Re-upload / Replace Marksheet" : "Upload Marksheet" %>">
                                                        <i class="fa-solid <%= rec.getDocumentId() != null ? "fa-arrow-rotate-right text-primary" : "fa-file-arrow-up" %>"></i>
                                                    </button>
                                                    <% if (rec.getDocumentId() != null && rec.getDocumentId() > 0) { %>
                                                        <a href="${pageContext.request.contextPath}/app/student/vault/download?id=<%= rec.getDocumentId() %>" 
                                                           class="btn btn-outline-success btn-sm rounded-circle me-1" title="Preview Uploaded Marksheet" target="_blank">
                                                            <i class="fa-solid fa-eye"></i>
                                                        </a>
                                                        <button type="button" class="btn btn-outline-danger btn-sm rounded-circle me-1" 
                                                                onclick="confirmDeleteMarksheet(<%= rec.getRecordId() %>, <%= rec.getSemester() %>)" 
                                                                title="Delete Uploaded Marksheet File">
                                                            <i class="fa-solid fa-file-circle-xmark"></i>
                                                        </button>
                                                    <% } %>
                                                    <button type="button" class="btn btn-outline-secondary btn-sm rounded-circle me-1" 
                                                            onclick="openEditRecordModal(<%= rec.getRecordId() %>, <%= rec.getSemester() %>, <%= rec.getCgpa() %>, <%= rec.getSgpa() %>, <%= rec.getPercentage() %>, <%= rec.getActiveBacklogs() %>, <%= rec.getTotalBacklogs() %>, '<%= rec.getExamMonthYear() != null ? rec.getExamMonthYear() : "" %>', '<%= rec.getExamRollNumber() != null ? rec.getExamRollNumber() : (rec.getExamSeatNumber() != null ? rec.getExamSeatNumber() : "") %>', '<%= rec.getAcademicYearName() != null ? rec.getAcademicYearName() : "" %>', '<%= rec.getExamSession() != null ? rec.getExamSession() : "Regular" %>', '<%= rec.getResultStatus() != null ? rec.getResultStatus() : "PASS" %>')" title="Edit Record">
                                                        <i class="fa-solid fa-pen-to-square"></i>
                                                    </button>
                                                    <a href="${pageContext.request.contextPath}/app/student/academics/delete?id=<%= rec.getRecordId() %>" 
                                                       class="btn btn-outline-danger btn-sm rounded-circle" 
                                                       onclick="return confirm('Are you sure you want to delete Semester <%= rec.getSemester() %> record?');" title="Delete Semester Record">
                                                        <i class="fa-solid fa-trash-can"></i>
                                                    </a>
                                                <% } %>
                                            </td>
                                        </tr>
                                    <% } %>
                                </tbody>
                            </table>
                        </div>
                    <% } else { %>
                        <div class="text-center py-5 text-muted">
                            <i class="fa-solid fa-graduation-cap fs-1 opacity-25 mb-3"></i>
                            <p class="mb-2">No academic semester records found.</p>
                            <button type="button" class="btn btn-outline-primary btn-sm rounded-pill" data-bs-toggle="modal" data-bs-target="#addRecordModal">
                                Add Your First Semester Record
                            </button>
                        </div>
                    <% } %>
                </div>
            </div>
        </div>
    </div>

    <!-- Profile Photo Upload Modal (Part 1) -->
    <div class="modal fade" id="photoModal" tabindex="-1" aria-labelledby="photoModalLabel" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content rounded-4 border-0 shadow">
                <form action="${pageContext.request.contextPath}/app/student/photo" method="POST" enctype="multipart/form-data" id="photoUploadForm">
                    <input type="hidden" name="action" value="upload">
                    <div class="modal-header border-bottom">
                        <h5 class="modal-title fw-bold" id="photoModalLabel">
                            <i class="fa-solid fa-image text-primary me-2"></i> Update Profile Photo
                        </h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <div class="modal-body text-center p-4">
                        <div class="mb-3">
                            <img id="photoPreviewImg" src="${pageContext.request.contextPath}/app/student/photo?t=<%= System.currentTimeMillis() %>" 
                                 class="rounded-circle border border-3 border-primary shadow-sm mb-2" 
                                 style="width: 120px; height: 120px; object-fit: cover;"
                                 onerror="this.src='https://ui-avatars.com/api/?name=<%= (profile != null && profile.getFullName() != null) ? profile.getFullName().replace(" ", "+") : "Student" %>&background=1e3c72&color=fff&size=120'">
                            <p class="text-muted small mb-0">Live Preview</p>
                        </div>
                        <div class="mb-3 text-start">
                            <label class="form-label small fw-semibold text-muted">Select Image File</label>
                            <input type="file" name="photo" id="photoFileInput" class="form-control" accept=".jpg,.jpeg,.png,.webp" required onchange="handlePhotoSelection(this)">
                            <div class="form-text small">Accepted formats: JPG, JPEG, PNG, WEBP. Maximum file size: 2 MB.</div>
                        </div>
                        <div id="photoErrorAlert" class="alert alert-danger small text-start d-none mb-0"></div>
                    </div>
                    <div class="modal-footer border-top bg-light rounded-bottom-4">
                        <button type="button" class="btn btn-light rounded-pill px-4" data-bs-dismiss="modal">Cancel</button>
                        <button type="submit" class="btn btn-primary rounded-pill px-4 shadow-sm" id="btnUploadPhoto">
                            <i class="fa-solid fa-cloud-arrow-up me-1"></i> Save Photo
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <!-- Add Semester Modal (Module 1 & 2 Structured Sections) -->
    <div class="modal fade" id="addRecordModal" tabindex="-1">
        <div class="modal-dialog modal-lg">
            <div class="modal-content rounded-4 border-0 shadow">
                <form action="${pageContext.request.contextPath}/app/student/academics" method="POST" enctype="multipart/form-data" onsubmit="return validateSemesterForm(this)">
                    <input type="hidden" name="action" value="save">
                    <div class="modal-header border-bottom">
                        <h5 class="modal-title fw-bold"><i class="fa-solid fa-plus text-primary me-2"></i> Add / Upsert Semester Academic Record</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body p-4">
                        <!-- Section A: Student Identification -->
                        <h6 class="fw-bold text-dark border-bottom pb-2 mb-3">
                            <span class="badge bg-primary text-white me-2">A</span>Student Identification
                        </h6>
                        <div class="row g-3 mb-4">
                            <div class="col-md-6">
                                <label class="form-label small fw-semibold text-muted">Student Name</label>
                                <input type="text" class="form-control bg-light" value="<%= profile.getFullName() != null ? profile.getFullName() : "" %>" readonly>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label small fw-semibold text-muted"><i class="fa-solid fa-fingerprint text-primary me-1"></i> Permanent Student ID</label>
                                <input type="text" class="form-control bg-light font-monospace fw-bold text-primary" value="ID #<%= profile.getStudentId() %>" readonly>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label small fw-semibold">PRN Number (Permanent Registration No)</label>
                                <input type="text" name="prnNumber" class="form-control font-monospace" value="<%= profile.getPrnNumber() != null ? profile.getPrnNumber() : "" %>" placeholder="e.g. MU0341120240046163">
                            </div>
                            <div class="col-md-6">
                                <label class="form-label small fw-semibold">ABC ID (Academic Bank of Credits - 12 Digits) <span class="text-danger">*</span></label>
                                <input type="text" name="abcId" class="form-control font-monospace" value="<%= profile.getAbcId() != null ? profile.getAbcId() : "" %>" pattern="[0-9]{12}" maxlength="12" placeholder="12-digit ABC ID" required>
                            </div>
                        </div>

                        <!-- Section B: Examination Information -->
                        <h6 class="fw-bold text-dark border-bottom pb-2 mb-3">
                            <span class="badge bg-primary text-white me-2">B</span>Examination Information
                        </h6>
                        <div class="row g-3 mb-4">
                            <div class="col-md-4">
                                <label class="form-label small fw-semibold">Semester (1 to <%= maxSemesters %>) <span class="text-danger">*</span></label>
                                <select name="semester" class="form-select" required>
                                    <% for (int s = 1; s <= maxSemesters; s++) { %>
                                        <option value="<%= s %>">Semester <%= s %></option>
                                    <% } %>
                                </select>
                            </div>
                            <div class="col-md-4">
                                <label class="form-label small fw-semibold">Examination Roll Number <span class="text-danger">*</span></label>
                                <input type="text" name="examRollNumber" id="addExamRollNumber" class="form-control font-monospace" placeholder="e.g. 5291660" required oninput="document.getElementById('addExamSeatNumber').value=this.value;">
                                <input type="hidden" name="examSeatNumber" id="addExamSeatNumber">
                                <small class="text-muted" style="font-size: 0.7rem;">Enter roll number for this examination</small>
                            </div>
                            <div class="col-md-4">
                                <label class="form-label small fw-semibold">Academic Year <span class="text-danger">*</span></label>
                                <input type="text" name="academicYearName" class="form-control" placeholder="e.g. 2024-2025" required>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label small fw-semibold">Examination Session</label>
                                <select name="examSession" class="form-select">
                                    <option value="Regular">Regular</option>
                                    <option value="ATKT">ATKT</option>
                                    <option value="Additional">Additional</option>
                                </select>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label small fw-semibold">Exam Month & Year</label>
                                <input type="text" name="examMonthYear" class="form-control" placeholder="e.g. October 2024 or March 2026">
                            </div>
                        </div>

                        <!-- Section C: Academic Performance -->
                        <h6 class="fw-bold text-dark border-bottom pb-2 mb-3">
                            <span class="badge bg-primary text-white me-2">C</span>Academic Performance
                        </h6>
                        <div class="row g-3">
                            <div class="col-md-4">
                                <label class="form-label small fw-semibold">SGPA (0.00 to 10.00) <span class="text-danger">*</span></label>
                                <input type="number" step="0.01" name="sgpa" class="form-control" min="0" max="10" required placeholder="e.g. 8.10">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label small fw-semibold">CGPA (if applicable)</label>
                                <input type="number" step="0.01" name="cgpa" class="form-control" min="0" max="10" placeholder="e.g. 8.10">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label small fw-semibold">Percentage (%)</label>
                                <input type="number" step="0.01" name="percentage" class="form-control" min="0" max="100" placeholder="e.g. 75.45">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label small fw-semibold">Result Status <span class="text-danger">*</span></label>
                                <select name="resultStatus" class="form-select">
                                    <option value="PASS">PASS / SUCCESSFUL</option>
                                    <option value="ATKT">ATKT</option>
                                    <option value="FAIL">FAIL</option>
                                </select>
                            </div>
                            <div class="col-md-4">
                                <label class="form-label small fw-semibold">Active Backlogs</label>
                                <input type="number" name="activeBacklogs" class="form-control" min="0" value="0">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label small fw-semibold">Total Historical Backlogs</label>
                                <input type="number" name="totalBacklogs" class="form-control" min="0" value="0">
                            </div>
                        </div>

                        <!-- Section D: Official Semester Marksheet Upload -->
                        <h6 class="fw-bold text-dark border-bottom pb-2 mb-3 mt-4">
                            <span class="badge bg-primary text-white me-2">D</span>Official Semester Marksheet Upload
                        </h6>
                        <div class="row g-3">
                            <div class="col-12">
                                <label class="form-label small fw-semibold">Upload Marksheet (PDF / JPG / PNG, Max 10MB)</label>
                                <input type="file" name="marksheetFile" class="form-control" accept=".pdf,.jpg,.jpeg,.png">
                                <small class="text-muted">Upload the official semester grade card. Automated OCR will inspect clarity, examination roll number, and SGPA.</small>
                            </div>
                        </div>
                    </div>
                    <div class="modal-footer bg-light rounded-bottom-4">
                        <button type="button" class="btn btn-light rounded-pill px-4" data-bs-dismiss="modal">Cancel</button>
                        <button type="submit" class="btn btn-primary rounded-pill px-4 shadow-sm"><i class="fa-solid fa-check me-1"></i> Save Semester Record</button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <!-- Edit Semester Modal -->
    <div class="modal fade" id="editRecordModal" tabindex="-1">
        <div class="modal-dialog modal-lg">
            <div class="modal-content rounded-4 border-0 shadow">
                <form action="${pageContext.request.contextPath}/app/student/academics" method="POST" onsubmit="return validateSemesterForm(this)">
                    <input type="hidden" name="action" value="update">
                    <input type="hidden" name="recordId" id="edit_recordId">
                    <input type="hidden" name="academicRecordId" id="edit_academicRecordId">
                    <div class="modal-header border-bottom">
                        <h5 class="modal-title fw-bold"><i class="fa-solid fa-pen-to-square text-primary me-2"></i> Edit Semester Academic Record</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body p-4">
                        <!-- Section A: Student Identification -->
                        <h6 class="fw-bold text-dark border-bottom pb-2 mb-3">
                            <span class="badge bg-primary text-white me-2">A</span>Student Identification
                        </h6>
                        <div class="row g-3 mb-4">
                            <div class="col-md-6">
                                <label class="form-label small fw-semibold text-muted">Student Name</label>
                                <input type="text" class="form-control bg-light" value="<%= profile.getFullName() != null ? profile.getFullName() : "" %>" readonly>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label small fw-semibold text-muted"><i class="fa-solid fa-fingerprint text-primary me-1"></i> Permanent Student ID</label>
                                <input type="text" class="form-control bg-light font-monospace fw-bold text-primary" value="ID #<%= profile.getStudentId() %>" readonly>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label small fw-semibold">PRN Number</label>
                                <input type="text" name="prnNumber" id="edit_prnNumber" class="form-control font-monospace" value="<%= profile.getPrnNumber() != null ? profile.getPrnNumber() : "" %>">
                            </div>
                            <div class="col-md-6">
                                <label class="form-label small fw-semibold">ABC ID (12 Digits) <span class="text-danger">*</span></label>
                                <input type="text" name="abcId" id="edit_abcId" class="form-control font-monospace" value="<%= profile.getAbcId() != null ? profile.getAbcId() : "" %>" pattern="[0-9]{12}" maxlength="12" required>
                            </div>
                        </div>

                        <!-- Section B: Examination Information -->
                        <h6 class="fw-bold text-dark border-bottom pb-2 mb-3">
                            <span class="badge bg-primary text-white me-2">B</span>Examination Information
                        </h6>
                        <div class="row g-3 mb-4">
                            <div class="col-md-4">
                                <label class="form-label small fw-semibold">Semester</label>
                                <input type="number" name="semester" id="edit_semester" class="form-control" readonly>
                            </div>
                            <div class="col-md-4">
                                <label class="form-label small fw-semibold">Examination Roll Number <span class="text-danger">*</span></label>
                                <input type="text" name="examRollNumber" id="edit_examRollNumber" class="form-control font-monospace" required oninput="document.getElementById('edit_examSeatNumber').value=this.value;">
                                <input type="hidden" name="examSeatNumber" id="edit_examSeatNumber">
                                <small class="text-muted" style="font-size: 0.7rem;">Enter roll number for this examination</small>
                            </div>
                            <div class="col-md-4">
                                <label class="form-label small fw-semibold">Academic Year</label>
                                <input type="text" name="academicYearName" id="edit_academicYearName" class="form-control">
                            </div>
                            <div class="col-md-6">
                                <label class="form-label small fw-semibold">Examination Session</label>
                                <select name="examSession" id="edit_examSession" class="form-select">
                                    <option value="Regular">Regular</option>
                                    <option value="ATKT">ATKT</option>
                                    <option value="Additional">Additional</option>
                                </select>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label small fw-semibold">Exam Month & Year</label>
                                <input type="text" name="examMonthYear" id="edit_examMonthYear" class="form-control">
                            </div>
                        </div>

                        <!-- Section C: Academic Performance -->
                        <h6 class="fw-bold text-dark border-bottom pb-2 mb-3">
                            <span class="badge bg-primary text-white me-2">C</span>Academic Performance
                        </h6>
                        <div class="row g-3">
                            <div class="col-md-4">
                                <label class="form-label small fw-semibold">SGPA (0.00 to 10.00) <span class="text-danger">*</span></label>
                                <input type="number" step="0.01" name="sgpa" id="edit_sgpa" class="form-control" min="0" max="10" required>
                            </div>
                            <div class="col-md-4">
                                <label class="form-label small fw-semibold">CGPA</label>
                                <input type="number" step="0.01" name="cgpa" id="edit_cgpa" class="form-control" min="0" max="10">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label small fw-semibold">Percentage (%)</label>
                                <input type="number" step="0.01" name="percentage" id="edit_percentage" class="form-control" min="0" max="100">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label small fw-semibold">Result Status</label>
                                <select name="resultStatus" id="edit_resultStatus" class="form-select">
                                    <option value="PASS">PASS / SUCCESSFUL</option>
                                    <option value="ATKT">ATKT</option>
                                    <option value="FAIL">FAIL</option>
                                </select>
                            </div>
                            <div class="col-md-4">
                                <label class="form-label small fw-semibold">Active Backlogs</label>
                                <input type="number" name="activeBacklogs" id="edit_activeBacklogs" class="form-control" min="0">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label small fw-semibold">Total Historical Backlogs</label>
                                <input type="number" name="totalBacklogs" id="edit_totalBacklogs" class="form-control" min="0">
                            </div>
                        </div>
                    </div>
                    <div class="modal-footer bg-light rounded-bottom-4">
                        <button type="button" class="btn btn-light rounded-pill px-4" data-bs-dismiss="modal">Cancel</button>
                        <button type="submit" class="btn btn-primary rounded-pill px-4 shadow-sm"><i class="fa-solid fa-check me-1"></i> Update Record</button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <!-- View Extracted Subjects Modal -->
    <div class="modal fade" id="viewSubjectsModal" tabindex="-1">
        <div class="modal-dialog modal-lg modal-dialog-centered">
            <div class="modal-content rounded-4 border-0 shadow">
                <div class="modal-header border-bottom">
                    <h5 class="modal-title fw-bold" id="viewSubjectsTitle">
                        <i class="fa-solid fa-book-bookmark text-primary me-2"></i> Semester Subject Performance
                    </h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body p-4">
                    <div class="table-responsive">
                        <table class="table table-sm table-hover align-middle mb-0">
                            <thead class="table-light small">
                                <tr>
                                    <th>#</th>
                                    <th>Subject Code</th>
                                    <th>Subject Name</th>
                                    <th>Credits</th>
                                    <th>CIA (Int)</th>
                                    <th>SSE (Ext)</th>
                                    <th>Total Marks</th>
                                    <th>Grade</th>
                                    <th>Status</th>
                                </tr>
                            </thead>
                            <tbody id="viewSubjectsTbody" class="small">
                                <tr><td colspan="9" class="text-center py-3 text-muted">Loading subjects...</td></tr>
                            </tbody>
                        </table>
                    </div>
                </div>
                <div class="modal-footer bg-light rounded-bottom-4">
                    <button type="button" class="btn btn-secondary rounded-pill px-4" data-bs-dismiss="modal">Close</button>
                </div>
            </div>
        </div>
    </div>

    <!-- Upload Semester Marksheet Modal -->
    <div class="modal fade" id="uploadMarksheetModal" tabindex="-1">
        <div class="modal-dialog">
            <div class="modal-content rounded-4 border-0 shadow">
                <form action="${pageContext.request.contextPath}/app/student/academics/upload-marksheet" method="POST" enctype="multipart/form-data">
                    <input type="hidden" name="academicRecordId" id="upload_marksheetRecordId">
                    <input type="hidden" name="semester" id="upload_marksheetSemester">
                    <div class="modal-header border-bottom">
                        <h5 class="modal-title fw-bold"><i class="fa-solid fa-file-shield text-primary me-2"></i> Upload Semester Marksheet</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body">
                        <div class="alert alert-info small mb-3">
                            <i class="fa-solid fa-circle-info me-1"></i>
                            <strong>AI Quality & Consistency Verification:</strong> Upload a clear, flat, uncropped scan of your official marksheet (PDF, JPG, or PNG, max 10MB).
                            The system will automatically assess image clarity, extract marks & SGPA via OCR, and verify your roll number.
                        </div>
                        <div class="mb-3">
                            <label class="form-label small fw-semibold">Semester</label>
                            <input type="text" id="display_marksheetSemester" class="form-control" readonly>
                        </div>
                        <div class="mb-3">
                            <label class="form-label small fw-semibold">Select Marksheet File <span class="text-danger">*</span></label>
                            <input type="file" name="marksheetFile" class="form-control" accept=".pdf,.png,.jpg,.jpeg" required>
                            <small class="text-muted" style="font-size: 0.72rem;">Allowed formats: PDF, JPG, JPEG, PNG (max 10 MB)</small>
                        </div>
                    </div>
                    <div class="modal-footer bg-light rounded-bottom-4">
                        <button type="button" class="btn btn-light rounded-pill px-4" data-bs-dismiss="modal">Cancel</button>
                        <button type="submit" class="btn btn-primary rounded-pill px-4 shadow-sm"><i class="fa-solid fa-upload me-1"></i> Upload & Run Verification</button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <!-- Delete Marksheet Confirmation Modal (Module 3) -->
    <div class="modal fade" id="deleteMarksheetModal" tabindex="-1">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content rounded-4 border-0 shadow">
                <form action="${pageContext.request.contextPath}/app/student/academics/delete-marksheet" method="POST">
                    <input type="hidden" name="id" id="deleteMarksheetRecordId">
                    <div class="modal-header border-bottom">
                        <h5 class="modal-title fw-bold text-danger">
                            <i class="fa-solid fa-triangle-exclamation me-2"></i> Delete Marksheet
                        </h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body">
                        <div class="alert alert-warning small mb-3">
                            <i class="fa-solid fa-circle-info me-1"></i>
                            <strong>Marksheet Unlinking:</strong> Your uploaded document and its pending verification analysis will be permanently deleted from the system. Your entered CGPA, backlogs, and semester grades will be preserved.
                        </div>
                        <p id="deleteMarksheetConfirmText" class="text-dark small mb-0">
                            Are you sure you want to delete this marksheet? Your uploaded document and its pending verification record will be removed. You can upload a new marksheet afterward.
                        </p>
                    </div>
                    <div class="modal-footer bg-light rounded-bottom-4">
                        <button type="button" class="btn btn-light rounded-pill px-4" data-bs-dismiss="modal">Cancel</button>
                        <button type="submit" class="btn btn-danger rounded-pill px-4 shadow-sm">
                            <i class="fa-solid fa-trash-can me-1"></i> Delete Marksheet
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        // Synchronized baseline values for discarding unsaved changes on Cancel (Part 2 & 3)
        var initialProfileData = {
            firstName: '<%= (profile != null && profile.getFirstName() != null) ? profile.getFirstName().replace("'", "\\'") : "" %>',
            lastName: '<%= (profile != null && profile.getLastName() != null) ? profile.getLastName().replace("'", "\\'") : "" %>',
            fullName: '<%= (profile != null && profile.getFullName() != null) ? profile.getFullName().replace("'", "\\'") : "" %>',
            rollNumber: '<%= (profile != null && profile.getRollNumber() != null) ? profile.getRollNumber().replace("'", "\\'") : "" %>',
            phone: '<%= (profile != null && profile.getContactNumber() != null) ? profile.getContactNumber().replace("'", "\\'") : "" %>',
            dateOfBirth: '<%= (profile != null && profile.getDateOfBirth() != null) ? profile.getDateOfBirth().toString() : "" %>',
            gender: '<%= (profile != null && profile.getGender() != null) ? profile.getGender() : "" %>',
            departmentId: '<%= (profile != null && profile.getDepartmentId() != null) ? profile.getDepartmentId() : "" %>',
            graduationYear: '<%= (profile != null && profile.getGraduationYear() != null) ? profile.getGraduationYear() : "2027" %>',
            academicYearId: '<%= (profile != null && profile.getAcademicYearId() != null) ? profile.getAcademicYearId() : "1" %>',
            address: '<%= (profile != null && profile.getAddress() != null) ? profile.getAddress().replace("'", "\\'").replace("\n", "\\n").replace("\r", "") : "" %>'
        };

        function syncFullName() {
            var fn = document.getElementById('firstName').value.trim();
            var ln = document.getElementById('lastName').value.trim();
            document.getElementById('profile_fullName').value = (fn + ' ' + ln).trim();
        }

        // Controlled Editing: Unlock permitted inputs (Part 2)
        function enablePersonalEdit() {
            var inputs = document.querySelectorAll('.controlled-input');
            inputs.forEach(function(inp) {
                inp.removeAttribute('readonly');
                inp.classList.remove('view-mode-input');
            });
            var selects = document.querySelectorAll('.controlled-select');
            selects.forEach(function(sel) {
                sel.removeAttribute('disabled');
                sel.classList.remove('view-mode-input');
            });

            // Update badge and controls
            var badge = document.getElementById('personalModeBadge');
            badge.className = 'badge bg-primary-subtle text-primary px-2 py-1';
            badge.innerHTML = '<i class="fa-solid fa-pen-to-square me-1"></i> Edit Mode';

            document.getElementById('btnEditPersonal').classList.add('d-none');
            document.getElementById('personalActionButtons').classList.remove('d-none');
        }

        // Cancel editing and restore saved database values (Part 2 & 3)
        function cancelPersonalEdit() {
            document.getElementById('firstName').value = initialProfileData.firstName;
            document.getElementById('lastName').value = initialProfileData.lastName;
            document.getElementById('profile_fullName').value = initialProfileData.fullName;
            document.getElementById('rollNumber').value = initialProfileData.rollNumber;
            document.getElementById('phone').value = initialProfileData.phone;
            document.getElementById('dateOfBirth').value = initialProfileData.dateOfBirth;
            document.getElementById('gender').value = initialProfileData.gender;
            document.getElementById('departmentId').value = initialProfileData.departmentId;
            document.getElementById('graduationYear').value = initialProfileData.graduationYear;
            document.getElementById('academicYearId').value = initialProfileData.academicYearId;
            document.getElementById('address').value = initialProfileData.address;

            var inputs = document.querySelectorAll('.controlled-input');
            inputs.forEach(function(inp) {
                inp.setAttribute('readonly', 'readonly');
                inp.classList.add('view-mode-input');
            });
            var selects = document.querySelectorAll('.controlled-select');
            selects.forEach(function(sel) {
                sel.setAttribute('disabled', 'disabled');
                sel.classList.add('view-mode-input');
            });

            var badge = document.getElementById('personalModeBadge');
            badge.className = 'badge bg-secondary-subtle text-secondary px-2 py-1';
            badge.innerHTML = '<i class="fa-solid fa-lock me-1"></i> View Mode';

            document.getElementById('btnEditPersonal').classList.remove('d-none');
            document.getElementById('personalActionButtons').classList.add('d-none');
        }

        // Validate before submit: prompt confirmation if roll number changed (Part 4)
        function validateAndSubmitProfile(e) {
            syncFullName();
            var newRoll = document.getElementById('rollNumber').value.trim();
            var oldRoll = initialProfileData.rollNumber.trim();

            if (oldRoll && newRoll !== oldRoll) {
                var confirmed = confirm('Confirm Roll Number Update:\nYou are updating your official Roll Number from ' + oldRoll + ' to ' + newRoll + '.\n\nAll your placement applications, test records, and documents will remain linked to your account.\n\nDo you want to proceed?');
                if (!confirmed) {
                    if (e) e.preventDefault();
                    return false;
                }
            }

            // Ensure select fields are enabled so browser sends their values in POST
            var selects = document.querySelectorAll('.controlled-select');
            selects.forEach(function(sel) {
                sel.removeAttribute('disabled');
            });
            return true;
        }

        // Client-side Photo Preview and Validation (Part 1)
        function handlePhotoSelection(input) {
            var alertBox = document.getElementById('photoErrorAlert');
            alertBox.classList.add('d-none');
            alertBox.innerHTML = '';

            if (input.files && input.files[0]) {
                var file = input.files[0];
                var maxSize = 2 * 1024 * 1024; // 2 MB

                if (file.size > maxSize) {
                    alertBox.innerHTML = '<i class="fa-solid fa-triangle-exclamation me-1"></i> File size (' + (file.size / (1024 * 1024)).toFixed(2) + ' MB) exceeds maximum permitted limit of 2.00 MB.';
                    alertBox.classList.remove('d-none');
                    input.value = '';
                    return;
                }

                var allowed = ['.jpg', '.jpeg', '.png', '.webp'];
                var fileName = file.name.toLowerCase();
                var validExt = allowed.some(function(ext) { return fileName.endsWith(ext); });
                if (!validExt) {
                    alertBox.innerHTML = '<i class="fa-solid fa-triangle-exclamation me-1"></i> Invalid file type. Only JPG, JPEG, PNG, and WEBP formats are allowed.';
                    alertBox.classList.remove('d-none');
                    input.value = '';
                    return;
                }

                var reader = new FileReader();
                reader.onload = function(e) {
                    document.getElementById('photoPreviewImg').src = e.target.result;
                };
                reader.readAsDataURL(file);
            }
        }

        function openEditRecordModal(id, sem, cgpa, sgpa, pct, activeBacklogs, totalBacklogs, examPeriod, examRoll, ayName, session, resultStatus) {
            document.getElementById('edit_recordId').value = id;
            document.getElementById('edit_academicRecordId').value = id;
            document.getElementById('edit_semester').value = sem;
            document.getElementById('edit_cgpa').value = cgpa;
            if (document.getElementById('edit_sgpa')) {
                document.getElementById('edit_sgpa').value = (sgpa !== null && !isNaN(sgpa)) ? sgpa : cgpa;
            }
            document.getElementById('edit_percentage').value = (pct !== null && !isNaN(pct)) ? pct : '';
            document.getElementById('edit_activeBacklogs').value = (activeBacklogs !== null) ? activeBacklogs : 0;
            document.getElementById('edit_totalBacklogs').value = (totalBacklogs !== null) ? totalBacklogs : 0;
            document.getElementById('edit_examMonthYear').value = examPeriod || '';
            if (document.getElementById('edit_examRollNumber')) {
                document.getElementById('edit_examRollNumber').value = examRoll || '';
            }
            if (document.getElementById('edit_examSeatNumber')) {
                document.getElementById('edit_examSeatNumber').value = examRoll || '';
            }
            if (document.getElementById('edit_academicYearName') && ayName) {
                document.getElementById('edit_academicYearName').value = ayName;
            }
            if (document.getElementById('edit_examSession') && session) {
                document.getElementById('edit_examSession').value = session;
            }
            if (document.getElementById('edit_resultStatus') && resultStatus) {
                document.getElementById('edit_resultStatus').value = resultStatus;
            }
            new bootstrap.Modal(document.getElementById('editRecordModal')).show();
        }

        function openUploadMarksheetModal(recordId, sem) {
            document.getElementById('upload_marksheetRecordId').value = recordId;
            document.getElementById('upload_marksheetSemester').value = sem;
            document.getElementById('display_marksheetSemester').value = 'Semester ' + sem;
            new bootstrap.Modal(document.getElementById('uploadMarksheetModal')).show();
        }

        function confirmDeleteMarksheet(recordId, sem) {
            document.getElementById('deleteMarksheetRecordId').value = recordId;
            document.getElementById('deleteMarksheetConfirmText').innerText = 
                'Are you sure you want to delete this marksheet? Your uploaded document and its pending verification record will be removed. You can upload a new marksheet afterward.';
            new bootstrap.Modal(document.getElementById('deleteMarksheetModal')).show();
        }

        function validateSemesterForm(form) {
            var sem = form.semester ? form.semester.value : null;
            var maxSem = <%= maxSemesters %>;
            if (sem && (parseInt(sem) < 1 || parseInt(sem) > maxSem)) {
                alert("Your registered course has a maximum duration of " + maxSem + " semesters. You are not eligible to add additional semester records.");
                return false;
            }
            var sgpa = form.sgpa && form.sgpa.value ? parseFloat(form.sgpa.value) : (form.cgpa && form.cgpa.value ? parseFloat(form.cgpa.value) : null);
            if (sgpa !== null && !isNaN(sgpa) && (sgpa < 0 || sgpa > 10)) {
                alert('SGPA/CGPA must be between 0.00 and 10.00.');
                return false;
            }
            var active = form.activeBacklogs && form.activeBacklogs.value ? parseInt(form.activeBacklogs.value) : 0;
            var total = form.totalBacklogs && form.totalBacklogs.value ? parseInt(form.totalBacklogs.value) : 0;
            if (active < 0 || total < 0) {
                alert('Backlog counts cannot be negative.');
                return false;
            }
            if (active > total) {
                alert('Active backlogs cannot exceed total backlogs.');
                return false;
            }
            return true;
        }

        function viewSubjectsModal(recordId, sem) {
            document.getElementById('viewSubjectsTitle').innerHTML = '<i class="fa-solid fa-book-bookmark text-primary me-2"></i> Semester ' + sem + ' Subject Performance';
            var tbody = document.getElementById('viewSubjectsTbody');
            tbody.innerHTML = '<tr><td colspan="9" class="text-center py-3 text-muted"><i class="fa-solid fa-spinner fa-spin me-2"></i>Loading subjects...</td></tr>';
            new bootstrap.Modal(document.getElementById('viewSubjectsModal')).show();

            fetch('${pageContext.request.contextPath}/app/student/academics/subjects?recordId=' + recordId)
                .then(function(res) { return res.json(); })
                .then(function(data) {
                    if (!data.success || !data.subjects || data.subjects.length === 0) {
                        tbody.innerHTML = '<tr><td colspan="9" class="text-center py-3 text-muted">No individual subject records extracted or entered for this semester.</td></tr>';
                        return;
                    }
                    var html = '';
                    data.subjects.forEach(function(s, idx) {
                        var statusBadge = s.isBacklog ? 
                            '<span class="badge bg-danger rounded-pill px-2 py-1"><i class="fa-solid fa-triangle-exclamation me-1"></i>BACKLOG</span>' : 
                            '<span class="badge bg-success rounded-pill px-2 py-1"><i class="fa-solid fa-check me-1"></i>PASSED</span>';
                        var gradeBadge = s.grade ? 
                            '<span class="badge bg-light text-dark border fw-bold">' + s.grade + (s.gradePoints ? ' (' + s.gradePoints + ')' : '') + '</span>' : '-';
                        html += '<tr>' +
                            '<td>' + (idx + 1) + '</td>' +
                            '<td class="fw-semibold text-primary">' + (s.subjectCode || '-') + '</td>' +
                            '<td>' + (s.subjectName || '-') + '</td>' +
                            '<td class="text-center">' + (s.credits !== null && s.credits !== undefined ? s.credits : '-') + '</td>' +
                            '<td class="text-center">' + (s.internalMarks || '-') + '</td>' +
                            '<td class="text-center">' + (s.externalMarks || '-') + '</td>' +
                            '<td class="text-center fw-bold">' + (s.totalMarks || '-') + '</td>' +
                            '<td class="text-center">' + gradeBadge + '</td>' +
                            '<td class="text-center">' + statusBadge + '</td>' +
                        '</tr>';
                    });
                    tbody.innerHTML = html;
                })
                .catch(function(err) {
                    tbody.innerHTML = '<tr><td colspan="9" class="text-center py-3 text-danger"><i class="fa-solid fa-circle-exclamation me-1"></i>Failed to load subjects.</td></tr>';
                });
        }
    </script>
</body>
</html>
