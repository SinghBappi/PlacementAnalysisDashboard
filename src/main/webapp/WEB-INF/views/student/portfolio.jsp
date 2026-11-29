<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.nlogistic.model.StudentProfile" %>
<%@ page import="com.nlogistic.model.Skill" %>
<%@ page import="com.nlogistic.model.StudentSkill" %>
<%@ page import="com.nlogistic.model.StudentProject" %>
<%@ page import="com.nlogistic.model.StudentCertification" %>
<%@ page import="com.nlogistic.model.StudentInternship" %>
<%@ page import="java.util.List" %>
<%@ include file="/WEB-INF/views/common/auth-guard.jspf" %>
<%
    StudentProfile profile = (StudentProfile) request.getAttribute("studentProfile");
    List<StudentSkill> skills = (List<StudentSkill>) request.getAttribute("skills");
    List<Skill> masterSkills = (List<Skill>) request.getAttribute("masterSkills");
    List<StudentProject> projects = (List<StudentProject>) request.getAttribute("projects");
    List<StudentCertification> certifications = (List<StudentCertification>) request.getAttribute("certifications");
    List<StudentInternship> internships = (List<StudentInternship>) request.getAttribute("internships");
    String successMsg = (String) request.getAttribute("success");
    String errorMsg = (String) request.getAttribute("error");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Skills & Portfolio - ThakurPlacer</title>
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
        .portfolio-hero {
            background: white;
            border-radius: 18px;
            padding: 28px;
            box-shadow: var(--card-shadow);
            border-left: 6px solid #2a5298;
        }
        .nav-pills .nav-link {
            border-radius: 30px;
            padding: 8px 24px;
            font-weight: 600;
            color: #475569;
        }
        .nav-pills .nav-link.active {
            background: var(--primary-gradient);
            color: white;
            box-shadow: 0 4px 12px rgba(42,82,152,0.25);
        }
        .portfolio-card {
            border: 1px solid #e2e8f0;
            border-radius: 16px;
            background: white;
            box-shadow: 0 4px 12px rgba(0,0,0,0.03);
            transition: all 0.2s ease;
            word-break: break-word;
            overflow-wrap: anywhere;
        }
        .portfolio-card:hover {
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

        <!-- Hero Card -->
        <div class="portfolio-hero mb-4">
            <div class="row align-items-center">
                <div class="col-md-7">
                    <div class="d-flex align-items-center gap-2 mb-1">
                        <span class="badge bg-primary text-white rounded-pill px-3 py-1">SHOWCASE READY</span>
                        <span class="text-primary fw-bold small"><i class="fa-solid fa-briefcase me-1"></i> Student Portfolio</span>
                    </div>
                    <h3 class="fw-bold text-dark mb-1">Skills, Projects & Work Experience</h3>
                    <p class="text-muted small mb-0">Single source of truth for your placement profile. All details are directly evaluated during campus recruitment drives.</p>
                </div>
                <div class="col-md-5 text-md-end mt-3 mt-md-0">
                    <div class="d-flex justify-content-md-end gap-2">
                        <a href="${pageContext.request.contextPath}/app/student/portfolio/api/get" target="_blank" class="btn btn-outline-primary rounded-pill px-3">
                            <i class="fa-solid fa-code me-1"></i> View Portfolio API (JSON)
                        </a>
                    </div>
                </div>
            </div>
        </div>

        <!-- Quick Metrics Overview -->
        <div class="row g-3 mb-4">
            <div class="col-sm-6 col-md-3">
                <div class="card stat-card p-3 text-center">
                    <div class="text-muted small fw-semibold text-uppercase">Technical Skills</div>
                    <h3 class="fw-bold text-primary mb-0 mt-1"><%= skills != null ? skills.size() : 0 %></h3>
                </div>
            </div>
            <div class="col-sm-6 col-md-3">
                <div class="card stat-card p-3 text-center">
                    <div class="text-muted small fw-semibold text-uppercase">Projects</div>
                    <h3 class="fw-bold text-success mb-0 mt-1"><%= projects != null ? projects.size() : 0 %></h3>
                </div>
            </div>
            <div class="col-sm-6 col-md-3">
                <div class="card stat-card p-3 text-center">
                    <div class="text-muted small fw-semibold text-uppercase">Certifications</div>
                    <h3 class="fw-bold text-warning mb-0 mt-1"><%= certifications != null ? certifications.size() : 0 %></h3>
                </div>
            </div>
            <div class="col-sm-6 col-md-3">
                <div class="card stat-card p-3 text-center">
                    <div class="text-muted small fw-semibold text-uppercase">Internships</div>
                    <h3 class="fw-bold text-info mb-0 mt-1"><%= internships != null ? internships.size() : 0 %></h3>
                </div>
            </div>
        </div>

        <!-- Portfolio Navigation Tabs -->
        <ul class="nav nav-pills mb-4 gap-2 justify-content-center justify-content-md-start" id="portfolioTabs" role="tablist">
            <li class="nav-item" role="presentation">
                <button class="nav-link active" id="skills-tab" data-bs-toggle="pill" data-bs-target="#tab-skills" type="button" role="tab">
                    <i class="fa-solid fa-code me-1"></i> Skills (<%= skills != null ? skills.size() : 0 %>)
                </button>
            </li>
            <li class="nav-item" role="presentation">
                <button class="nav-link" id="projects-tab" data-bs-toggle="pill" data-bs-target="#tab-projects" type="button" role="tab">
                    <i class="fa-solid fa-laptop-code me-1"></i> Projects (<%= projects != null ? projects.size() : 0 %>)
                </button>
            </li>
            <li class="nav-item" role="presentation">
                <button class="nav-link" id="certifications-tab" data-bs-toggle="pill" data-bs-target="#tab-certifications" type="button" role="tab">
                    <i class="fa-solid fa-award me-1"></i> Certifications (<%= certifications != null ? certifications.size() : 0 %>)
                </button>
            </li>
            <li class="nav-item" role="presentation">
                <button class="nav-link" id="internships-tab" data-bs-toggle="pill" data-bs-target="#tab-internships" type="button" role="tab">
                    <i class="fa-solid fa-building me-1"></i> Internships (<%= internships != null ? internships.size() : 0 %>)
                </button>
            </li>
        </ul>

        <!-- Tab Contents -->
        <div class="tab-content" id="portfolioTabContent">

            <!-- TAB 1: SKILLS -->
            <div class="tab-pane fade show active" id="tab-skills" role="tabpanel">
                <div class="card stat-card p-4">
                    <div class="d-flex justify-content-between align-items-center mb-4 pb-2 border-bottom">
                        <div>
                            <h5 class="fw-bold text-dark mb-0"><i class="fa-solid fa-code text-primary me-2"></i> Technical & Professional Skills</h5>
                            <small class="text-muted">Skills are matched against drive JD requirements during eligibility screening.</small>
                        </div>
                        <button type="button" class="btn btn-primary rounded-pill px-3" data-bs-toggle="modal" data-bs-target="#addSkillModal">
                            <i class="fa-solid fa-plus me-1"></i> Add Skill
                        </button>
                    </div>

                    <% if (skills != null && !skills.isEmpty()) { %>
                        <div class="row g-3">
                            <% for (StudentSkill sk : skills) { 
                                String pClass = "bg-secondary";
                                if ("EXPERT".equalsIgnoreCase(sk.getProficiencyLevel())) pClass = "bg-success";
                                else if ("ADVANCED".equalsIgnoreCase(sk.getProficiencyLevel())) pClass = "bg-primary";
                                else if ("INTERMEDIATE".equalsIgnoreCase(sk.getProficiencyLevel())) pClass = "bg-info text-dark";
                            %>
                                <div class="col-md-6 col-lg-4">
                                    <div class="portfolio-card p-3 d-flex justify-content-between align-items-center">
                                        <div>
                                            <div class="fw-bold text-dark fs-6"><%= sk.getSkillName() %></div>
                                            <div class="d-flex align-items-center gap-2 mt-1">
                                                <span class="badge bg-light text-muted border small"><%= sk.getCategory() != null ? sk.getCategory() : "General" %></span>
                                                <span class="badge <%= pClass %> rounded-pill small"><%= sk.getProficiencyLevel() != null ? sk.getProficiencyLevel() : "INTERMEDIATE" %></span>
                                            </div>
                                        </div>
                                        <a href="${pageContext.request.contextPath}/app/student/portfolio/skills/delete?skillId=<%= sk.getSkillId() %>" 
                                           class="btn btn-outline-danger btn-sm rounded-circle" 
                                           onclick="return confirm('Remove skill <%= sk.getSkillName() %>?');" title="Remove">
                                            <i class="fa-solid fa-xmark"></i>
                                        </a>
                                    </div>
                                </div>
                            <% } %>
                        </div>
                    <% } else { %>
                        <div class="alert alert-light border text-center py-5 text-muted">
                            <i class="fa-solid fa-code fs-1 mb-2 d-block text-secondary"></i>
                            No skills added yet. Add your core programming languages, frameworks, and databases!
                        </div>
                    <% } %>
                </div>
            </div>

            <!-- TAB 2: PROJECTS -->
            <div class="tab-pane fade" id="tab-projects" role="tabpanel">
                <div class="card stat-card p-4">
                    <div class="d-flex justify-content-between align-items-center mb-4 pb-2 border-bottom">
                        <div>
                            <h5 class="fw-bold text-dark mb-0"><i class="fa-solid fa-laptop-code text-success me-2"></i> Academic & Personal Projects</h5>
                            <small class="text-muted">Highlight real-world applications, tech stacks, and source code repositories.</small>
                        </div>
                        <button type="button" class="btn btn-success rounded-pill px-3" data-bs-toggle="modal" data-bs-target="#addProjectModal">
                            <i class="fa-solid fa-plus me-1"></i> Add Project
                        </button>
                    </div>

                    <% if (projects != null && !projects.isEmpty()) { %>
                        <div class="row g-4">
                            <% for (StudentProject p : projects) { %>
                                <div class="col-md-6">
                                    <div class="portfolio-card p-4 h-100 d-flex flex-column justify-content-between">
                                        <div>
                                            <div class="d-flex justify-content-between align-items-start mb-2 gap-2">
                                                <h5 class="fw-bold text-dark mb-0 text-break"><%= p.getProjectTitle() %></h5>
                                                <div class="flex-shrink-0">
                                                    <a href="${pageContext.request.contextPath}/app/student/portfolio/projects/delete?id=<%= p.getProjectId() %>" 
                                                       class="btn btn-outline-danger btn-sm rounded-circle" 
                                                       onclick="return confirm('Delete project: <%= p.getProjectTitle() %>?');">
                                                        <i class="fa-solid fa-trash-can"></i>
                                                    </a>
                                                </div>
                                            </div>
                                            <p class="text-muted small mb-3"><%= p.getProjectDescription() != null ? p.getProjectDescription() : "" %></p>
                                            
                                            <% if (p.getTechnologiesUsed() != null && !p.getTechnologiesUsed().isEmpty()) { %>
                                                <div class="mb-3">
                                                    <span class="small fw-semibold text-muted d-block mb-1">Technologies:</span>
                                                    <div class="d-flex flex-wrap gap-1">
                                                        <% for (String tech : p.getTechnologiesUsed().split(",")) { %>
                                                            <span class="badge bg-primary-subtle text-primary border border-primary-subtle rounded-pill small"><%= tech.trim() %></span>
                                                        <% } %>
                                                    </div>
                                                </div>
                                            <% } %>
                                        </div>

                                        <div class="pt-3 border-top d-flex justify-content-between align-items-center small text-muted">
                                            <span>
                                                <i class="fa-regular fa-calendar me-1"></i>
                                                <%= p.getStartDate() != null ? p.getStartDate().toString() : "" %> 
                                                <%= p.getEndDate() != null ? (" → " + p.getEndDate().toString()) : "" %>
                                            </span>
                                            <% if (p.getProjectUrl() != null && !p.getProjectUrl().isEmpty()) { %>
                                                <a href="<%= p.getProjectUrl() %>" target="_blank" class="btn btn-sm btn-outline-primary rounded-pill px-3">
                                                    <i class="fa-solid fa-arrow-up-right-from-square me-1"></i> Demo / Code
                                                </a>
                                            <% } %>
                                        </div>
                                    </div>
                                </div>
                            <% } %>
                        </div>
                    <% } else { %>
                        <div class="alert alert-light border text-center py-5 text-muted">
                            <i class="fa-solid fa-laptop-code fs-1 mb-2 d-block text-secondary"></i>
                            No projects added yet. Click <strong>Add Project</strong> to showcase your work.
                        </div>
                    <% } %>
                </div>
            </div>

            <!-- TAB 3: CERTIFICATIONS -->
            <div class="tab-pane fade" id="tab-certifications" role="tabpanel">
                <div class="card stat-card p-4">
                    <div class="d-flex justify-content-between align-items-center mb-4 pb-2 border-bottom">
                        <div>
                            <h5 class="fw-bold text-dark mb-0"><i class="fa-solid fa-award text-warning me-2"></i> Professional Certifications</h5>
                            <small class="text-muted">Industry-recognized certificates, cloud credentials, and course awards.</small>
                        </div>
                        <button type="button" class="btn btn-warning rounded-pill px-3 text-dark fw-semibold" data-bs-toggle="modal" data-bs-target="#addCertModal">
                            <i class="fa-solid fa-plus me-1"></i> Add Certification
                        </button>
                    </div>

                    <% if (certifications != null && !certifications.isEmpty()) { %>
                        <div class="row g-4">
                            <% for (StudentCertification c : certifications) { %>
                                <div class="col-md-6 col-lg-4">
                                    <div class="portfolio-card p-4 h-100 d-flex flex-column justify-content-between">
                                        <div>
                                            <div class="d-flex justify-content-between align-items-start mb-2 gap-2">
                                                <h6 class="fw-bold text-dark mb-0 text-break"><%= c.getCertificateName() %></h6>
                                                <a href="${pageContext.request.contextPath}/app/student/portfolio/certifications/delete?id=<%= c.getCertificationId() %>" 
                                                   class="btn btn-outline-danger btn-sm rounded-circle flex-shrink-0" 
                                                   onclick="return confirm('Delete certificate: <%= c.getCertificateName() %>?');">
                                                    <i class="fa-solid fa-trash-can"></i>
                                                </a>
                                            </div>
                                            <div class="text-muted small fw-semibold mb-2"><i class="fa-solid fa-building me-1"></i> <%= c.getIssuingOrganization() != null ? c.getIssuingOrganization() : "Verified Provider" %></div>
                                            <% if (c.getCredentialId() != null && !c.getCredentialId().isEmpty()) { %>
                                                <div class="small text-muted mb-2">Credential ID: <code><%= c.getCredentialId() %></code></div>
                                            <% } %>
                                        </div>
                                        <div class="pt-3 border-top d-flex justify-content-between align-items-center small text-muted">
                                            <span>Issued: <%= c.getIssueDate() != null ? c.getIssueDate().toString() : "-" %></span>
                                            <% if (c.getCredentialUrl() != null && !c.getCredentialUrl().isEmpty()) { %>
                                                <a href="<%= c.getCredentialUrl() %>" target="_blank" class="btn btn-sm btn-outline-warning text-dark rounded-pill px-2 py-0">
                                                    <i class="fa-solid fa-external-link me-1"></i> Verify
                                                </a>
                                            <% } %>
                                        </div>
                                    </div>
                                </div>
                            <% } %>
                        </div>
                    <% } else { %>
                        <div class="alert alert-light border text-center py-5 text-muted">
                            <i class="fa-solid fa-award fs-1 mb-2 d-block text-secondary"></i>
                            No certifications added yet.
                        </div>
                    <% } %>
                </div>
            </div>

            <!-- TAB 4: INTERNSHIPS -->
            <div class="tab-pane fade" id="tab-internships" role="tabpanel">
                <div class="card stat-card p-4">
                    <div class="d-flex justify-content-between align-items-center mb-4 pb-2 border-bottom">
                        <div>
                            <h5 class="fw-bold text-dark mb-0"><i class="fa-solid fa-building text-info me-2"></i> Internships & Industry Experience</h5>
                            <small class="text-muted">Prior internship stints, live project engagements, and full-time or part-time roles.</small>
                        </div>
                        <button type="button" class="btn btn-info rounded-pill px-3 text-dark fw-semibold" data-bs-toggle="modal" data-bs-target="#addInternshipModal">
                            <i class="fa-solid fa-plus me-1"></i> Add Internship
                        </button>
                    </div>

                    <% if (internships != null && !internships.isEmpty()) { %>
                        <div class="row g-4">
                            <% for (StudentInternship in : internships) { %>
                                <div class="col-md-6">
                                    <div class="portfolio-card p-4 h-100 d-flex flex-column justify-content-between">
                                        <div>
                                            <div class="d-flex justify-content-between align-items-start mb-2 gap-2">
                                                <div style="min-width: 0;">
                                                    <h5 class="fw-bold text-dark mb-0 text-break"><%= in.getRole() %></h5>
                                                    <div class="text-primary fw-semibold text-truncate"><%= in.getCompanyName() %> • <span class="text-muted small"><%= in.getLocation() != null ? in.getLocation() : "Remote" %></span></div>
                                                </div>
                                                <a href="${pageContext.request.contextPath}/app/student/portfolio/internships/delete?id=<%= in.getInternshipId() %>" 
                                                   class="btn btn-outline-danger btn-sm rounded-circle flex-shrink-0" 
                                                   onclick="return confirm('Delete internship at <%= in.getCompanyName() %>?');">
                                                    <i class="fa-solid fa-trash-can"></i>
                                                </a>
                                            </div>
                                            <p class="text-muted small mb-3"><%= in.getDescription() != null ? in.getDescription() : "" %></p>
                                        </div>
                                        <div class="pt-3 border-top d-flex justify-content-between align-items-center small text-muted">
                                            <span>
                                                <%= in.getStartDate() != null ? in.getStartDate().toString() : "" %> → 
                                                <%= Boolean.TRUE.equals(in.getIsCurrent()) ? "<span class='badge bg-success-subtle text-success'>Present</span>" : (in.getEndDate() != null ? in.getEndDate().toString() : "-") %>
                                            </span>
                                        </div>
                                    </div>
                                </div>
                            <% } %>
                        </div>
                    <% } else { %>
                        <div class="alert alert-light border text-center py-5 text-muted">
                            <i class="fa-solid fa-building fs-1 mb-2 d-block text-secondary"></i>
                            No internships recorded yet. Add your work experiences here.
                        </div>
                    <% } %>
                </div>
            </div>

        </div>

    </div>

    <!-- Add Skill Modal -->
    <div class="modal fade" id="addSkillModal" tabindex="-1">
        <div class="modal-dialog">
            <div class="modal-content">
                <form action="${pageContext.request.contextPath}/app/student/portfolio/skills/add" method="POST">
                    <div class="modal-header">
                        <h5 class="modal-title fw-bold"><i class="fa-solid fa-code text-primary me-2"></i> Add Skill to Portfolio</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body">
                        <div class="mb-3">
                            <label class="form-label small fw-semibold">Select Skill from Directory</label>
                            <select name="skillId" id="skillSelect" class="form-select" onchange="toggleCustomSkill(this.value)">
                                <option value="">-- Or enter custom skill below --</option>
                                <% if (masterSkills != null) {
                                    for (Skill s : masterSkills) { %>
                                        <option value="<%= s.getSkillId() %>"><%= s.getSkillName() %> (<%= s.getCategory() != null ? s.getCategory() : "General" %>)</option>
                                <%  }
                                } %>
                            </select>
                        </div>
                        <div id="customSkillGroup" class="mb-3">
                            <label class="form-label small fw-semibold">Or New Skill Name</label>
                            <input type="text" name="skillName" class="form-control" placeholder="e.g. Docker, TypeScript, PyTorch">
                            <div class="mt-2">
                                <label class="form-label small fw-semibold">Category</label>
                                <select name="category" class="form-select">
                                    <option value="Programming Languages">Programming Languages</option>
                                    <option value="Web Technologies">Web Technologies</option>
                                    <option value="Databases">Databases</option>
                                    <option value="Tools & Platforms">Tools & Platforms</option>
                                    <option value="Core CS">Core CS</option>
                                    <option value="Soft Skills">Soft Skills</option>
                                </select>
                            </div>
                        </div>
                        <div class="mb-3">
                            <label class="form-label small fw-semibold">Proficiency Level</label>
                            <select name="proficiencyLevel" class="form-select">
                                <option value="BEGINNER">Beginner</option>
                                <option value="INTERMEDIATE" selected>Intermediate</option>
                                <option value="ADVANCED">Advanced</option>
                                <option value="EXPERT">Expert</option>
                            </select>
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
                        <button type="submit" class="btn btn-primary px-4"><i class="fa-solid fa-plus me-1"></i> Add Skill</button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <!-- Add Project Modal -->
    <div class="modal fade" id="addProjectModal" tabindex="-1">
        <div class="modal-dialog">
            <div class="modal-content">
                <form action="${pageContext.request.contextPath}/app/student/portfolio/projects/add" method="POST">
                    <div class="modal-header">
                        <h5 class="modal-title fw-bold"><i class="fa-solid fa-laptop-code text-success me-2"></i> Add Project</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body">
                        <div class="mb-3">
                            <label class="form-label small fw-semibold">Project Title <span class="text-danger">*</span></label>
                            <input type="text" name="projectTitle" class="form-control" required placeholder="e.g. Placement Analytics Engine">
                        </div>
                        <div class="mb-3">
                            <label class="form-label small fw-semibold">Technologies Used</label>
                            <input type="text" name="technologiesUsed" class="form-control" placeholder="e.g. Java, Servlets, MySQL, Bootstrap">
                        </div>
                        <div class="mb-3">
                            <label class="form-label small fw-semibold">Project / GitHub URL</label>
                            <input type="url" name="projectUrl" class="form-control" placeholder="https://github.com/...">
                        </div>
                        <div class="row g-2 mb-3">
                            <div class="col-6">
                                <label class="form-label small fw-semibold">Start Date</label>
                                <input type="date" name="startDate" class="form-control">
                            </div>
                            <div class="col-6">
                                <label class="form-label small fw-semibold">End Date</label>
                                <input type="date" name="endDate" class="form-control">
                            </div>
                        </div>
                        <div class="mb-3">
                            <label class="form-label small fw-semibold">Description</label>
                            <textarea name="projectDescription" class="form-control" rows="3" placeholder="Brief summary of key features and architecture..."></textarea>
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
                        <button type="submit" class="btn btn-success px-4"><i class="fa-solid fa-plus me-1"></i> Save Project</button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <!-- Add Certification Modal -->
    <div class="modal fade" id="addCertModal" tabindex="-1">
        <div class="modal-dialog">
            <div class="modal-content">
                <form action="${pageContext.request.contextPath}/app/student/portfolio/certifications/add" method="POST">
                    <div class="modal-header">
                        <h5 class="modal-title fw-bold"><i class="fa-solid fa-award text-warning me-2"></i> Add Certification</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body">
                        <div class="mb-3">
                            <label class="form-label small fw-semibold">Certificate Name <span class="text-danger">*</span></label>
                            <input type="text" name="certificateName" class="form-control" required placeholder="e.g. AWS Certified Cloud Practitioner">
                        </div>
                        <div class="mb-3">
                            <label class="form-label small fw-semibold">Issuing Organization <span class="text-danger">*</span></label>
                            <input type="text" name="issuingOrganization" class="form-control" required placeholder="e.g. Amazon Web Services, Coursera">
                        </div>
                        <div class="row g-2 mb-3">
                            <div class="col-6">
                                <label class="form-label small fw-semibold">Issue Date</label>
                                <input type="date" name="issueDate" class="form-control">
                            </div>
                            <div class="col-6">
                                <label class="form-label small fw-semibold">Expiration Date</label>
                                <input type="date" name="expirationDate" class="form-control">
                            </div>
                        </div>
                        <div class="mb-3">
                            <label class="form-label small fw-semibold">Credential ID</label>
                            <input type="text" name="credentialId" class="form-control" placeholder="e.g. ABC-12345678">
                        </div>
                        <div class="mb-3">
                            <label class="form-label small fw-semibold">Verification URL</label>
                            <input type="url" name="credentialUrl" class="form-control" placeholder="https://...">
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
                        <button type="submit" class="btn btn-warning px-4 text-dark fw-semibold"><i class="fa-solid fa-plus me-1"></i> Save Certificate</button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <!-- Add Internship Modal -->
    <div class="modal fade" id="addInternshipModal" tabindex="-1">
        <div class="modal-dialog">
            <div class="modal-content">
                <form action="${pageContext.request.contextPath}/app/student/portfolio/internships/add" method="POST">
                    <div class="modal-header">
                        <h5 class="modal-title fw-bold"><i class="fa-solid fa-building text-info me-2"></i> Add Internship Experience</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body">
                        <div class="mb-3">
                            <label class="form-label small fw-semibold">Company Name <span class="text-danger">*</span></label>
                            <input type="text" name="companyName" class="form-control" required placeholder="e.g. TCS, Infosys, Tech Startup">
                        </div>
                        <div class="mb-3">
                            <label class="form-label small fw-semibold">Role / Designation <span class="text-danger">*</span></label>
                            <input type="text" name="role" class="form-control" required placeholder="e.g. Software Development Intern">
                        </div>
                        <div class="mb-3">
                            <label class="form-label small fw-semibold">Location</label>
                            <input type="text" name="location" class="form-control" placeholder="e.g. Mumbai, India / Remote">
                        </div>
                        <div class="row g-2 mb-3">
                            <div class="col-6">
                                <label class="form-label small fw-semibold">Start Date</label>
                                <input type="date" name="startDate" class="form-control">
                            </div>
                            <div class="col-6">
                                <label class="form-label small fw-semibold">End Date</label>
                                <input type="date" name="endDate" class="form-control">
                            </div>
                        </div>
                        <div class="form-check mb-3">
                            <input class="form-check-input" type="checkbox" name="isCurrent" value="true" id="isCurrentCheck">
                            <label class="form-check-label small" for="isCurrentCheck">
                                I am currently working here
                            </label>
                        </div>
                        <div class="mb-3">
                            <label class="form-label small fw-semibold">Description / Key Responsibilities</label>
                            <textarea name="description" class="form-control" rows="3" placeholder="Summary of duties, tools used, and deliverables..."></textarea>
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
                        <button type="submit" class="btn btn-info px-4 text-dark fw-semibold"><i class="fa-solid fa-plus me-1"></i> Save Internship</button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        function toggleCustomSkill(val) {
            const group = document.getElementById('customSkillGroup');
            if (val && val !== '') {
                group.style.opacity = '0.5';
            } else {
                group.style.opacity = '1';
            }
        }
    </script>
</body>
</html>
