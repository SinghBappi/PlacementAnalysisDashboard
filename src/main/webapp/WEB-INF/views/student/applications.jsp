<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.nlogistic.model.StudentProfile" %>
<%@ page import="com.nlogistic.model.StudentApplication" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.ArrayList" %>
<%@ include file="/WEB-INF/views/common/auth-guard.jspf" %>
<%
    StudentProfile profile = (StudentProfile) request.getAttribute("studentProfile");
    List<StudentApplication> applications = (List<StudentApplication>) request.getAttribute("applications");
    if (applications == null) {
        applications = new ArrayList<StudentApplication>();
    }
    String currentStatus = (String) request.getAttribute("currentStatus");
    if (currentStatus == null) currentStatus = (String) request.getAttribute("selectedStatus");
    if (currentStatus == null) currentStatus = "ALL";
    String currentSearch = (String) request.getAttribute("currentSearch");
    if (currentSearch == null) currentSearch = (String) request.getAttribute("searchKeyword");
    if (currentSearch == null) currentSearch = "";
    String currentSort = (String) request.getAttribute("currentSort");
    if (currentSort == null) currentSort = (String) request.getAttribute("selectedSort");
    if (currentSort == null) currentSort = "newest";

    // Compute stats
    int totalApps = applications.size();
    int shortlisted = 0;
    int selected = 0;
    int rejected = 0;
    for (StudentApplication app : applications) {
        String st = app.getStatus();
        if (st != null) {
            if ("SELECTED".equalsIgnoreCase(st)) selected++;
            else if ("SHORTLISTED".equalsIgnoreCase(st) || st.contains("INTERVIEW")) shortlisted++;
            else if ("REJECTED".equalsIgnoreCase(st)) rejected++;
        }
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Application History - ThakurPlacer</title>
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
        .app-hero {
            background: white;
            border-radius: 18px;
            padding: 28px;
            box-shadow: var(--card-shadow);
            border-left: 6px solid #2a5298;
        }
        .app-card {
            border: 1px solid #e2e8f0;
            border-radius: 16px;
            background: white;
            transition: all 0.2s ease;
        }
        .app-card:hover {
            border-color: #2a5298;
            box-shadow: 0 10px 20px rgba(42,82,152,0.1);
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
        .table th {
            font-weight: 600;
            font-size: 0.8rem;
            letter-spacing: 0.5px;
            white-space: nowrap;
        }
    </style>
</head>
<body>

    <!-- Unified Student Navigation -->
    <%@ include file="/WEB-INF/views/student/student-nav.jspf" %>

    <div class="container py-4">

        <!-- Header Hero -->
        <div class="app-hero mb-4">
            <div class="row align-items-center">
                <div class="col-md-8">
                    <div class="d-flex align-items-center gap-2 mb-1">
                        <span class="badge bg-primary text-white rounded-pill px-3 py-1">PLACEMENT TRACKER</span>
                        <span class="text-primary fw-bold small"><i class="fa-solid fa-paper-plane me-1"></i> Application History</span>
                    </div>
                    <h3 class="fw-bold text-dark mb-1">My Campus Drive Applications</h3>
                    <p class="text-muted small mb-0">Track your recruitment workflow, shortlist announcements, interview rounds, and selection offers across all active campus drives.</p>
                </div>
                <div class="col-md-4 text-md-end mt-3 mt-md-0">
                    <a href="${pageContext.request.contextPath}/app/student/offers" class="btn btn-outline-success rounded-pill px-3">
                        <i class="fa-solid fa-award me-1"></i> Check Offer Letters
                    </a>
                </div>
            </div>
        </div>

        <!-- Metrics Overview -->
        <div class="row g-3 mb-4">
            <div class="col-sm-6 col-md-3">
                <div class="card stat-card p-3 text-center">
                    <div class="text-muted small fw-semibold text-uppercase">Total Applied</div>
                    <h3 class="fw-bold text-primary mb-0 mt-1"><%= totalApps %></h3>
                </div>
            </div>
            <div class="col-sm-6 col-md-3">
                <div class="card stat-card p-3 text-center">
                    <div class="text-muted small fw-semibold text-uppercase">Shortlisted / Rounds</div>
                    <h3 class="fw-bold text-info mb-0 mt-1"><%= shortlisted %></h3>
                </div>
            </div>
            <div class="col-sm-6 col-md-3">
                <div class="card stat-card p-3 text-center">
                    <div class="text-muted small fw-semibold text-uppercase">Final Offers</div>
                    <h3 class="fw-bold text-success mb-0 mt-1"><%= selected %></h3>
                </div>
            </div>
            <div class="col-sm-6 col-md-3">
                <div class="card stat-card p-3 text-center">
                    <div class="text-muted small fw-semibold text-uppercase">Not Selected</div>
                    <h3 class="fw-bold text-secondary mb-0 mt-1"><%= rejected %></h3>
                </div>
            </div>
        </div>

        <!-- Filter & Search Bar -->
        <div class="card stat-card p-4 mb-4">
            <form action="${pageContext.request.contextPath}/app/student/applications" method="GET" class="row g-3 align-items-end">
                <div class="col-md-4">
                    <label class="form-label small fw-semibold text-muted">Search Company or Role</label>
                    <div class="input-group">
                        <span class="input-group-text bg-white"><i class="fa-solid fa-magnifying-glass text-muted"></i></span>
                        <input type="text" name="search" class="form-control" placeholder="e.g. Google, Analyst, Dev" value="<%= currentSearch %>">
                    </div>
                </div>
                <div class="col-md-3">
                    <label class="form-label small fw-semibold text-muted">Status</label>
                    <select name="status" class="form-select">
                        <option value="ALL" <%= "ALL".equalsIgnoreCase(currentStatus) ? "selected" : "" %>>All Statuses</option>
                        <option value="APPLIED" <%= "APPLIED".equalsIgnoreCase(currentStatus) ? "selected" : "" %>>Applied</option>
                        <option value="SHORTLISTED" <%= "SHORTLISTED".equalsIgnoreCase(currentStatus) ? "selected" : "" %>>Shortlisted</option>
                        <option value="TECHNICAL_INTERVIEW" <%= "TECHNICAL_INTERVIEW".equalsIgnoreCase(currentStatus) ? "selected" : "" %>>Technical Interview</option>
                        <option value="HR_INTERVIEW" <%= "HR_INTERVIEW".equalsIgnoreCase(currentStatus) ? "selected" : "" %>>HR Interview</option>
                        <option value="SELECTED" <%= "SELECTED".equalsIgnoreCase(currentStatus) ? "selected" : "" %>>Selected</option>
                        <option value="REJECTED" <%= "REJECTED".equalsIgnoreCase(currentStatus) ? "selected" : "" %>>Rejected</option>
                        <option value="WITHDRAWN" <%= "WITHDRAWN".equalsIgnoreCase(currentStatus) ? "selected" : "" %>>Withdrawn</option>
                    </select>
                </div>
                <div class="col-md-3">
                    <label class="form-label small fw-semibold text-muted">Sort By</label>
                    <select name="sort" class="form-select">
                        <option value="newest" <%= "newest".equalsIgnoreCase(currentSort) ? "selected" : "" %>>Newest First</option>
                        <option value="oldest" <%= "oldest".equalsIgnoreCase(currentSort) ? "selected" : "" %>>Oldest First</option>
                        <option value="ctc_desc" <%= "ctc_desc".equalsIgnoreCase(currentSort) ? "selected" : "" %>>Highest CTC</option>
                        <option value="company_asc" <%= "company_asc".equalsIgnoreCase(currentSort) ? "selected" : "" %>>Company (A-Z)</option>
                    </select>
                </div>
                <div class="col-md-2 d-flex gap-2">
                    <button type="submit" class="btn btn-primary w-100 rounded-pill">
                        <i class="fa-solid fa-filter me-1"></i> Filter
                    </button>
                    <% if (!"ALL".equalsIgnoreCase(currentStatus) || !currentSearch.isEmpty() || !"newest".equalsIgnoreCase(currentSort)) { %>
                        <a href="${pageContext.request.contextPath}/app/student/applications" class="btn btn-outline-secondary rounded-pill" title="Reset Filters">
                            <i class="fa-solid fa-rotate-left"></i>
                        </a>
                    <% } %>
                </div>
            </form>
        </div>

        <!-- Applications Table / Cards -->
        <% if (!applications.isEmpty()) { %>
            <div class="card stat-card p-4">
                <div class="table-responsive">
                    <table class="table table-hover align-middle">
                        <thead class="table-light small text-uppercase text-muted">
                            <tr>
                                <th>Company</th>
                                <th>Drive & Job Role</th>
                                <th>Package / CTC</th>
                                <th>Applied Date</th>
                                <th>Current Status</th>
                                <th class="text-end">Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% for (StudentApplication app : applications) { 
                                String statusBadge = "bg-secondary";
                                String statusIcon = "fa-circle-question";
                                String st = app.getStatus() != null ? app.getStatus() : "APPLIED";
                                
                                if ("SELECTED".equalsIgnoreCase(st)) {
                                    statusBadge = "bg-success";
                                    statusIcon = "fa-circle-check";
                                } else if ("SHORTLISTED".equalsIgnoreCase(st) || st.contains("INTERVIEW")) {
                                    statusBadge = "bg-info text-dark";
                                    statusIcon = "fa-users-viewfinder";
                                } else if ("REJECTED".equalsIgnoreCase(st)) {
                                    statusBadge = "bg-danger";
                                    statusIcon = "fa-circle-xmark";
                                } else if ("APPLIED".equalsIgnoreCase(st)) {
                                    statusBadge = "bg-primary";
                                    statusIcon = "fa-paper-plane";
                                }
                            %>
                                <tr>
                                    <td>
                                        <div class="d-flex align-items-center gap-3">
                                            <div class="rounded-3 bg-light border p-2 text-primary fw-bold fs-5" style="width: 44px; height: 44px; display: flex; align-items: center; justify-content: center;">
                                                <%= (app.getCompanyName() != null && !app.getCompanyName().isEmpty()) ? app.getCompanyName().substring(0, 1).toUpperCase() : "C" %>
                                            </div>
                                            <div>
                                                <div class="fw-bold text-dark"><%= app.getCompanyName() != null ? app.getCompanyName() : "Company" %></div>
                                            </div>
                                        </div>
                                    </td>
                                    <td>
                                        <div class="fw-semibold text-dark"><%= app.getJobRole() != null ? app.getJobRole() : (app.getDriveTitle() != null ? app.getDriveTitle() : "Campus Drive") %></div>
                                        <small class="text-muted"><%= app.getDriveTitle() != null ? app.getDriveTitle() : "" %></small>
                                    </td>
                                    <td>
                                        <% if (app.getCtc() != null && app.getCtc().compareTo(java.math.BigDecimal.ZERO) > 0) { %>
                                            <span class="fw-bold text-success">₹<%= String.format("%.2f", app.getCtc()) %> LPA</span>
                                        <% } else { %>
                                            <span class="text-muted small">As per norms</span>
                                        <% } %>
                                    </td>
                                    <td class="text-muted small">
                                        <i class="fa-regular fa-calendar me-1"></i>
                                        <%= app.getAppliedAt() != null ? app.getAppliedAt().toString().substring(0, 10) : "-" %>
                                    </td>
                                    <td>
                                        <span class="badge <%= statusBadge %> rounded-pill px-3 py-2 small">
                                            <i class="fa-solid <%= statusIcon %> me-1"></i> <%= st %>
                                        </span>
                                    </td>
                                    <td class="text-end">
                                        <% if ("SELECTED".equalsIgnoreCase(st)) { %>
                                            <a href="${pageContext.request.contextPath}/app/student/offers" class="btn btn-sm btn-success rounded-pill px-3">
                                                <i class="fa-solid fa-award me-1"></i> View Offer
                                            </a>
                                        <% } else { %>
                                            <button type="button" class="btn btn-sm btn-outline-secondary rounded-pill px-3 disabled" disabled>
                                                In Progress
                                            </button>
                                        <% } %>
                                    </td>
                                </tr>
                            <% } %>
                        </tbody>
                    </table>
                </div>
            </div>
        <% } else { %>
            <div class="card stat-card p-5 text-center">
                <i class="fa-regular fa-folder-open text-muted fs-1 mb-3"></i>
                <h5 class="fw-bold text-dark">No Applications Found</h5>
                <p class="text-muted small mb-3">You have not applied for any campus drives matching the current filter criteria.</p>
                <div>
                    <a href="${pageContext.request.contextPath}/app/student/portal" class="btn btn-primary rounded-pill px-4">
                        <i class="fa-solid fa-wand-magic-sparkles me-1"></i> Explore Drives in Placement Portal
                    </a>
                </div>
            </div>
        <% } %>

    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
