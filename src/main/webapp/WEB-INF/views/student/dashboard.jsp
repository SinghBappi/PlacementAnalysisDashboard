<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.nlogistic.model.StudentProfile" %>
<%@ page import="com.nlogistic.model.StudentApplication" %>
<%@ page import="java.util.List" %>
<%@ include file="/WEB-INF/views/common/auth-guard.jspf" %>
<%
    StudentProfile profile = (StudentProfile) request.getAttribute("studentProfile");
    List<StudentApplication> recentApps = (List<StudentApplication>) request.getAttribute("recentApplications");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Student Dashboard - ThakurPlacer</title>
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
            transition: transform 0.2s ease, box-shadow 0.2s ease;
        }
        .stat-card:hover {
            transform: translateY(-4px);
            box-shadow: 0 15px 30px rgba(0,0,0,0.1);
        }
        .icon-box {
            width: 54px;
            height: 54px;
            border-radius: 14px;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 24px;
        }
        .welcome-hero {
            background: white;
            border-radius: 18px;
            padding: 28px;
            box-shadow: var(--card-shadow);
            border-left: 6px solid #2a5298;
        }
        .role-badge {
            background: #e0e7ff;
            color: #3730a3;
            font-weight: 600;
            padding: 4px 12px;
            border-radius: 20px;
            font-size: 0.85rem;
        }
    </style>
</head>
<body>

    <!-- Unified Student Navigation -->
    <%@ include file="/WEB-INF/views/student/student-nav.jspf" %>

    <!-- Main Container -->
    <div class="container py-4">

        <!-- Welcome Hero -->
        <div class="welcome-hero mb-4">
            <div class="row align-items-center g-3">
                <div class="col-auto">
                    <img src="${pageContext.request.contextPath}/app/student/photo" alt="Photo" class="rounded-circle border border-3 border-primary shadow-sm" style="width: 72px; height: 72px; object-fit: cover;" onerror="this.style.display='none'; if(this.nextElementSibling) this.nextElementSibling.style.display='flex';">
                    <div class="rounded-circle bg-primary text-white align-items-center justify-content-center fw-bold shadow-sm" style="width: 72px; height: 72px; font-size: 1.8rem; display: none;">
                        ${not empty user.fullName ? user.fullName.substring(0, 1).toUpperCase() : 'S'}
                    </div>
                </div>
                <div class="col">
                    <h2 class="fw-bold text-dark mb-1">Welcome back, ${user.fullName}!</h2>
                    <p class="text-muted mb-0">Track your campus placement drives, academic profiles, resumes, and official offer letters in one unified portal.</p>
                </div>
                <div class="col-md-4 text-md-end mt-3 mt-md-0">
                    <span class="badge bg-success-subtle text-success border border-success-subtle px-3 py-2 rounded-pill">
                        <i class="fa-solid fa-circle-check me-1"></i> Account <%= (profile != null && profile.getProfileStatus() != null) ? profile.getProfileStatus() : "ACTIVE" %>
                    </span>
                </div>
            </div>
        </div>

        <!-- Module 2 Quick Action Hub -->
        <div class="row g-4 mb-4">
            <div class="col-md-4">
                <div class="card stat-card p-4 border-start border-primary border-4 h-100">
                    <div class="d-flex align-items-center gap-3 mb-3">
                        <div class="icon-box bg-primary-subtle text-primary">
                            <i class="fa-solid fa-user-graduate"></i>
                        </div>
                        <div>
                            <h5 class="fw-bold mb-0">My Profile & Academics</h5>
                            <small class="text-muted">Roll No, Department & Semesters</small>
                        </div>
                    </div>
                    <div class="small text-muted mb-3">
                        Current CGPA: <strong class="text-primary"><%= (profile != null && profile.getCurrentCgpa() != null) ? String.format("%.2f", profile.getCurrentCgpa()) : "0.00" %></strong> • 
                        Active Backlogs: <strong class="<%= (profile != null && profile.getActiveBacklogs() != null && profile.getActiveBacklogs() > 0) ? "text-danger" : "text-success" %>"><%= (profile != null && profile.getActiveBacklogs() != null) ? profile.getActiveBacklogs() : "0" %></strong>
                    </div>
                    <a href="${pageContext.request.contextPath}/app/student/profile" class="btn btn-outline-primary rounded-pill btn-sm mt-auto">
                        <i class="fa-solid fa-arrow-right me-1"></i> Manage Profile
                    </a>
                </div>
            </div>

            <div class="col-md-4">
                <div class="card stat-card p-4 border-start border-info border-4 h-100">
                    <div class="d-flex align-items-center gap-3 mb-3">
                        <div class="icon-box bg-info-subtle text-info">
                            <i class="fa-solid fa-box-archive"></i>
                        </div>
                        <div>
                            <h5 class="fw-bold mb-0">Document Vault</h5>
                            <small class="text-muted">Verified Resumes & Marksheets</small>
                        </div>
                    </div>
                    <div class="small text-muted mb-3">
                        Primary Resume: 
                        <% if (profile != null && Boolean.TRUE.equals(profile.getResumeAvailable())) { %>
                            <span class="badge bg-success-subtle text-success">Uploaded</span>
                        <% } else { %>
                            <span class="badge bg-warning-subtle text-warning">Pending Upload</span>
                        <% } %>
                    </div>
                    <a href="${pageContext.request.contextPath}/app/student/vault" class="btn btn-outline-info rounded-pill btn-sm mt-auto">
                        <i class="fa-solid fa-arrow-right me-1"></i> Access Vault
                    </a>
                </div>
            </div>

            <div class="col-md-4">
                <div class="card stat-card p-4 border-start border-success border-4 h-100">
                    <div class="d-flex align-items-center gap-3 mb-3">
                        <div class="icon-box bg-success-subtle text-success">
                            <i class="fa-solid fa-briefcase"></i>
                        </div>
                        <div>
                            <h5 class="fw-bold mb-0">Skills & Portfolio</h5>
                            <small class="text-muted">Projects, Skills & Internships</small>
                        </div>
                    </div>
                    <div class="small text-muted mb-3">
                        Skills: <strong><%= profile != null && profile.getSkillsCount() != null ? profile.getSkillsCount() : 0 %></strong> • 
                        Projects: <strong><%= profile != null && profile.getProjectsCount() != null ? profile.getProjectsCount() : 0 %></strong> • 
                        Certs: <strong><%= profile != null && profile.getCertificationsCount() != null ? profile.getCertificationsCount() : 0 %></strong>
                    </div>
                    <a href="${pageContext.request.contextPath}/app/student/portfolio" class="btn btn-outline-success rounded-pill btn-sm mt-auto">
                        <i class="fa-solid fa-arrow-right me-1"></i> Edit Portfolio
                    </a>
                </div>
            </div>
        </div>

        <!-- Placement AI Banner -->
        <div class="card stat-card p-4 mb-4 border-start border-primary border-4" style="background: linear-gradient(135deg, #eff6ff 0%, #ffffff 100%);">
            <div class="row align-items-center">
                <div class="col-md-9">
                    <div class="d-flex align-items-center gap-2 mb-1">
                        <span class="badge bg-primary text-white rounded-pill px-2 py-1" style="font-size: 0.72rem;">AI SUITABILITY</span>
                        <span class="text-primary fw-bold small"><i class="fa-solid fa-wand-magic-sparkles me-1"></i> Local Phi-4-mini Engine</span>
                    </div>
                    <h4 class="fw-bold text-dark mb-1">Student Placement AI & Suitability Analysis</h4>
                    <p class="text-muted small mb-0">Analyze your job suitability score against active placement drives in real-time using your vaulted profile and resume.</p>
                </div>
                <div class="col-md-3 text-md-end mt-3 mt-md-0">
                    <a href="${pageContext.request.contextPath}/app/student/portal" class="btn btn-primary rounded-pill px-4 py-2 fw-semibold shadow-sm">
                        <i class="fa-solid fa-arrow-right me-1"></i> Open AI Portal
                    </a>
                </div>
            </div>
        </div>

        <!-- Quick Stats Row -->
        <div class="row g-4 mb-4">
            <div class="col-sm-6 col-xl-3">
                <a href="${pageContext.request.contextPath}/app/student/applications" class="text-decoration-none">
                    <div class="card stat-card p-4">
                        <div class="d-flex justify-content-between align-items-center">
                            <div>
                                <div class="text-muted small fw-semibold text-uppercase">Applications</div>
                                <h3 class="fw-bold mb-0 mt-1 text-primary"><%= profile != null && profile.getTotalApplications() != null ? profile.getTotalApplications() : 0 %></h3>
                            </div>
                            <div class="icon-box bg-primary-subtle text-primary">
                                <i class="fa-solid fa-paper-plane"></i>
                            </div>
                        </div>
                    </div>
                </a>
            </div>
            <div class="col-sm-6 col-xl-3">
                <a href="${pageContext.request.contextPath}/app/student/portfolio" class="text-decoration-none">
                    <div class="card stat-card p-4">
                        <div class="d-flex justify-content-between align-items-center">
                            <div>
                                <div class="text-muted small fw-semibold text-uppercase">Verified Skills</div>
                                <h3 class="fw-bold mb-0 mt-1 text-warning"><%= profile != null && profile.getSkillsCount() != null ? profile.getSkillsCount() : 0 %></h3>
                            </div>
                            <div class="icon-box bg-warning-subtle text-warning">
                                <i class="fa-solid fa-code"></i>
                            </div>
                        </div>
                    </div>
                </a>
            </div>
            <div class="col-sm-6 col-xl-3">
                <a href="${pageContext.request.contextPath}/app/student/offers" class="text-decoration-none">
                    <div class="card stat-card p-4">
                        <div class="d-flex justify-content-between align-items-center">
                            <div>
                                <div class="text-muted small fw-semibold text-uppercase">Offers Received</div>
                                <h3 class="fw-bold mb-0 mt-1 text-success">View</h3>
                            </div>
                            <div class="icon-box bg-success-subtle text-success">
                                <i class="fa-solid fa-award"></i>
                            </div>
                        </div>
                    </div>
                </a>
            </div>
            <div class="col-sm-6 col-xl-3">
                <a href="${pageContext.request.contextPath}/app/student/vault" class="text-decoration-none">
                    <div class="card stat-card p-4">
                        <div class="d-flex justify-content-between align-items-center">
                            <div>
                                <div class="text-muted small fw-semibold text-uppercase">Vault Status</div>
                                <h3 class="fw-bold mb-0 mt-1 text-info">Ready</h3>
                            </div>
                            <div class="icon-box bg-info-subtle text-info">
                                <i class="fa-solid fa-shield-halved"></i>
                            </div>
                        </div>
                    </div>
                </a>
            </div>
        </div>

        <!-- Recent Applications Table -->
        <div class="row g-4">
            <div class="col-lg-8">
                <div class="card stat-card p-4">
                    <div class="d-flex justify-content-between align-items-center mb-3">
                        <h5 class="fw-bold text-dark mb-0"><i class="fa-solid fa-clock-rotate-left text-primary me-2"></i> Recent Applications</h5>
                        <a href="${pageContext.request.contextPath}/app/student/applications" class="small text-primary text-decoration-none fw-semibold">View All <i class="fa-solid fa-arrow-right"></i></a>
                    </div>
                    <% if (recentApps != null && !recentApps.isEmpty()) { %>
                        <div class="table-responsive">
                            <table class="table table-hover align-middle mb-0">
                                <thead class="table-light small text-uppercase text-muted">
                                    <tr>
                                        <th>Company</th>
                                        <th>Role</th>
                                        <th>Date</th>
                                        <th>Status</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <% for (StudentApplication sa : recentApps) { %>
                                        <tr>
                                            <td class="fw-bold text-dark"><%= sa.getCompanyName() %></td>
                                            <td><%= sa.getJobRole() != null ? sa.getJobRole() : sa.getDriveTitle() %></td>
                                            <td class="small text-muted"><%= sa.getAppliedAt() != null ? sa.getAppliedAt().toString().substring(0, 10) : "-" %></td>
                                            <td>
                                                <span class="badge bg-primary-subtle text-primary border border-primary-subtle rounded-pill px-2 py-1"><%= sa.getStatus() %></span>
                                            </td>
                                        </tr>
                                    <% } %>
                                </tbody>
                            </table>
                        </div>
                    <% } else { %>
                        <div class="alert alert-light border rounded-3 p-4 text-center text-muted">
                            <i class="fa-regular fa-folder-open fs-2 mb-2 d-block text-secondary"></i>
                            No campus drive applications yet. Explore active notices to apply!
                        </div>
                    <% } %>
                </div>
            </div>

            <!-- Student Profile Summary -->
            <div class="col-lg-4">
                <div class="card stat-card p-4">
                    <h5 class="fw-bold text-dark mb-3"><i class="fa-solid fa-id-card text-primary me-2"></i> Profile Snapshot</h5>
                    <ul class="list-group list-group-flush small">
                        <li class="list-group-item d-flex justify-content-between px-0 py-2">
                            <span class="text-muted">Roll Number:</span>
                            <span class="fw-semibold"><%= (profile != null && profile.getRollNumber() != null) ? profile.getRollNumber() : "Not Set" %></span>
                        </li>
                        <li class="list-group-item d-flex justify-content-between px-0 py-2">
                            <span class="text-muted">Full Name:</span>
                            <span class="fw-semibold">${user.fullName}</span>
                        </li>
                        <li class="list-group-item d-flex justify-content-between px-0 py-2">
                            <span class="text-muted">Department:</span>
                            <span class="fw-semibold"><%= (profile != null && profile.getDepartmentName() != null) ? profile.getDepartmentName() : "Information Tech" %></span>
                        </li>
                        <li class="list-group-item d-flex justify-content-between px-0 py-2">
                            <span class="text-muted">Batch:</span>
                            <span class="fw-semibold"><%= (profile != null && profile.getGraduationYear() != null) ? profile.getGraduationYear() : 2027 %></span>
                        </li>
                        <li class="list-group-item d-flex justify-content-between px-0 py-2">
                            <span class="text-muted">Email:</span>
                            <span class="fw-semibold text-truncate" style="max-width: 170px;">${user.email}</span>
                        </li>
                    </ul>
                    <div class="mt-3">
                        <a href="${pageContext.request.contextPath}/app/student/profile" class="btn btn-outline-primary btn-sm w-100 rounded-pill">
                            <i class="fa-solid fa-pen-to-square me-1"></i> Edit Profile
                        </a>
                    </div>
                </div>
            </div>
        </div>

    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
