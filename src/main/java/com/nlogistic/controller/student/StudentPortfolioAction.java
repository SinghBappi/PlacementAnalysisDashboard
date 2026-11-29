package com.nlogistic.controller.student;

import com.nlogistic.model.*;
import com.nlogistic.service.AuthorizationService;
import com.nlogistic.service.StudentProfileService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class StudentPortfolioAction extends HttpServlet {

    private final StudentProfileService profileService = new StudentProfileService();
    private final AuthorizationService authzService = new AuthorizationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        if (!authzService.isStudent(user) && !authzService.isPlacementExecutive(user) && !authzService.isPlacementCoordinator(user)) {
            resp.sendRedirect(req.getContextPath() + "/auth/access-denied");
            return;
        }

        String pathInfo = req.getPathInfo();
        if (pathInfo == null) pathInfo = "";

        // Module 6 Cross-Module Integration Endpoint
        if ("/api/get".equals(pathInfo)) {
            handlePortfolioApi(req, resp, user);
            return;
        }

        // Student UI View
        Optional<StudentProfile> spOpt = profileService.getStudentProfileByUserId(user.getUserId());
        if (spOpt.isEmpty()) {
            req.setAttribute("errorMessage", "No student profile found for current user.");
            req.getRequestDispatcher("/WEB-INF/views/student/portfolio.jsp").forward(req, resp);
            return;
        }
        StudentProfile student = spOpt.get();

        // Handle GET-based deletes from direct anchor links
        if ("/projects/delete".equals(pathInfo)) {
            String pId = req.getParameter("id");
            if (pId != null && !pId.trim().isEmpty()) {
                try {
                    profileService.deleteProject(Long.parseLong(pId.trim()), student.getStudentId());
                } catch (Exception ignored) {}
            }
            resp.sendRedirect(req.getContextPath() + "/app/student/portfolio?deleted=project");
            return;
        }
        if ("/certifications/delete".equals(pathInfo)) {
            String cId = req.getParameter("id");
            if (cId != null && !cId.trim().isEmpty()) {
                try {
                    profileService.deleteCertification(Long.parseLong(cId.trim()), student.getStudentId());
                } catch (Exception ignored) {}
            }
            resp.sendRedirect(req.getContextPath() + "/app/student/portfolio?deleted=certification");
            return;
        }
        if ("/internships/delete".equals(pathInfo)) {
            String inId = req.getParameter("id");
            if (inId != null && !inId.trim().isEmpty()) {
                try {
                    profileService.deleteInternship(Long.parseLong(inId.trim()), student.getStudentId());
                } catch (Exception ignored) {}
            }
            resp.sendRedirect(req.getContextPath() + "/app/student/portfolio?deleted=internship");
            return;
        }
        if ("/skills/delete".equals(pathInfo)) {
            String skId = req.getParameter("skillId");
            if (skId != null && !skId.trim().isEmpty()) {
                try {
                    profileService.removeStudentSkill(student.getStudentId(), Integer.parseInt(skId.trim()));
                } catch (Exception ignored) {}
            }
            resp.sendRedirect(req.getContextPath() + "/app/student/portfolio?deleted=skill");
            return;
        }

        StudentPortfolioDTO portfolio = profileService.getStudentPortfolio(student.getStudentId());
        List<Skill> allMasterSkills = profileService.getAllSkills();
        List<String> skillCategories = profileService.getAllSkillCategories();

        req.setAttribute("studentProfile", student);
        req.setAttribute("portfolio", portfolio);
        req.setAttribute("allSkills", allMasterSkills);
        req.setAttribute("masterSkills", allMasterSkills);
        req.setAttribute("skillCategories", skillCategories);
        req.setAttribute("skills", portfolio.getSkills());
        req.setAttribute("projects", portfolio.getProjects());
        req.setAttribute("certifications", portfolio.getCertifications());
        req.setAttribute("internships", portfolio.getInternships());
        req.setAttribute("user", user);
        req.setAttribute("activeNav", "portfolio");

        req.getRequestDispatcher("/WEB-INF/views/student/portfolio.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null) {
            sendJsonError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Session expired. Please log in.");
            return;
        }

        if (!authzService.isStudent(user)) {
            sendJsonError(resp, HttpServletResponse.SC_FORBIDDEN, "Access denied: Student role required.");
            return;
        }

        Optional<StudentProfile> spOpt = profileService.getStudentProfileByUserId(user.getUserId());
        if (spOpt.isEmpty()) {
            sendJsonError(resp, HttpServletResponse.SC_BAD_REQUEST, "No student profile is linked to current account.");
            return;
        }
        StudentProfile student = spOpt.get();

        String pathInfo = req.getPathInfo();
        if (pathInfo == null) pathInfo = "";

        switch (pathInfo) {
            case "/skills/add":
                handleAddSkill(req, resp, student);
                break;
            case "/skills/delete":
                handleDeleteSkill(req, resp, student);
                break;
            case "/projects/add":
            case "/projects/save":
                handleSaveProject(req, resp, student);
                break;
            case "/projects/delete":
                handleDeleteProject(req, resp, student);
                break;
            case "/certifications/add":
            case "/certifications/save":
                handleSaveCertification(req, resp, student);
                break;
            case "/certifications/delete":
                handleDeleteCertification(req, resp, student);
                break;
            case "/internships/add":
            case "/internships/save":
                handleSaveInternship(req, resp, student);
                break;
            case "/internships/delete":
                handleDeleteInternship(req, resp, student);
                break;
            default:
                sendJsonError(resp, HttpServletResponse.SC_NOT_FOUND, "Action not found: " + pathInfo);
                break;
        }
    }

    private void handlePortfolioApi(HttpServletRequest req, HttpServletResponse resp, User user) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        Long targetStudentId = null;

        String idParam = req.getParameter("studentId");
        if (idParam != null && !idParam.trim().isEmpty()) {
            // Only staff can request other students' portfolios
            if (authzService.isPlacementExecutive(user) || authzService.isPlacementCoordinator(user)) {
                targetStudentId = Long.parseLong(idParam.trim());
            } else {
                sendJsonError(resp, HttpServletResponse.SC_FORBIDDEN, "Access denied: Students can only view their own portfolio.");
                return;
            }
        } else {
            Optional<StudentProfile> spOpt = profileService.getStudentProfileByUserId(user.getUserId());
            if (spOpt.isEmpty()) {
                sendJsonError(resp, HttpServletResponse.SC_NOT_FOUND, "Student profile not found.");
                return;
            }
            targetStudentId = spOpt.get().getStudentId();
        }

        try {
            StudentPortfolioDTO dto = profileService.getStudentPortfolio(targetStudentId);
            resp.getWriter().write(dto.toJson());
        } catch (Exception e) {
            sendJsonError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error retrieving portfolio: " + e.getMessage());
        }
    }

    private void handleAddSkill(HttpServletRequest req, HttpServletResponse resp, StudentProfile student) throws IOException {
        boolean isAjax = "XMLHttpRequest".equalsIgnoreCase(req.getHeader("X-Requested-With"));
        if (isAjax) {
            resp.setContentType("application/json;charset=UTF-8");
        }
        try {
            String skillName = req.getParameter("skillName");
            String category = req.getParameter("category");
            String level = req.getParameter("proficiencyLevel");
            String expStr = req.getParameter("yearsExperience");

            BigDecimal exp = null;
            if (expStr != null && !expStr.trim().isEmpty()) {
                exp = new BigDecimal(expStr.trim());
            }

            profileService.addOrUpdateStudentSkill(student.getStudentId(), skillName, category, level, exp);
            if (isAjax) {
                resp.getWriter().write("{\"success\":true,\"message\":\"Skill added to portfolio!\"}");
            } else {
                resp.sendRedirect(req.getContextPath() + "/app/student/portfolio?skillAdded=true");
            }
        } catch (IllegalArgumentException e) {
            if (isAjax) {
                sendJsonError(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
            } else {
                resp.sendRedirect(req.getContextPath() + "/app/student/portfolio?error=" + java.net.URLEncoder.encode(e.getMessage(), java.nio.charset.StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            if (isAjax) {
                sendJsonError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error saving skill: " + e.getMessage());
            } else {
                resp.sendRedirect(req.getContextPath() + "/app/student/portfolio?error=" + java.net.URLEncoder.encode("Error: " + e.getMessage(), java.nio.charset.StandardCharsets.UTF_8));
            }
        }
    }

    private void handleDeleteSkill(HttpServletRequest req, HttpServletResponse resp, StudentProfile student) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            String skillIdStr = req.getParameter("skillId");
            if (skillIdStr == null || skillIdStr.trim().isEmpty()) {
                sendJsonError(resp, HttpServletResponse.SC_BAD_REQUEST, "Missing skill ID.");
                return;
            }
            int skillId = Integer.parseInt(skillIdStr.trim());
            boolean removed = profileService.removeStudentSkill(student.getStudentId(), skillId);
            if (removed) {
                resp.getWriter().write("{\"success\":true,\"message\":\"Skill removed from portfolio.\"}");
            } else {
                sendJsonError(resp, HttpServletResponse.SC_NOT_FOUND, "Skill association not found.");
            }
        } catch (Exception e) {
            sendJsonError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error removing skill: " + e.getMessage());
        }
    }

    private void handleSaveProject(HttpServletRequest req, HttpServletResponse resp, StudentProfile student) throws IOException {
        boolean isAjax = "XMLHttpRequest".equalsIgnoreCase(req.getHeader("X-Requested-With"));
        if (isAjax) {
            resp.setContentType("application/json;charset=UTF-8");
        }
        try {
            String pIdStr = req.getParameter("projectId");
            StudentProject p = new StudentProject();
            if (pIdStr != null && !pIdStr.trim().isEmpty()) {
                p.setProjectId(Long.parseLong(pIdStr.trim()));
            }
            p.setProjectTitle(req.getParameter("projectTitle"));

            String desc = req.getParameter("description");
            if (desc == null || desc.trim().isEmpty()) desc = req.getParameter("projectDescription");
            p.setDescription(desc);

            String tech = req.getParameter("technologies");
            if (tech == null || tech.trim().isEmpty()) tech = req.getParameter("technologiesUsed");
            p.setTechnologies(tech);

            p.setProjectUrl(req.getParameter("projectUrl"));

            String sDate = req.getParameter("startDate");
            if (sDate != null && !sDate.trim().isEmpty()) p.setStartDate(LocalDate.parse(sDate.trim()));
            String eDate = req.getParameter("endDate");
            if (eDate != null && !eDate.trim().isEmpty()) p.setEndDate(LocalDate.parse(eDate.trim()));

            Long savedId = profileService.saveProject(p, student.getStudentId());
            if (isAjax) {
                resp.getWriter().write("{\"success\":true,\"projectId\":" + savedId + ",\"message\":\"Project saved successfully!\"}");
            } else {
                resp.sendRedirect(req.getContextPath() + "/app/student/portfolio?projectSaved=true");
            }
        } catch (IllegalArgumentException e) {
            if (isAjax) {
                sendJsonError(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
            } else {
                resp.sendRedirect(req.getContextPath() + "/app/student/portfolio?error=" + java.net.URLEncoder.encode(e.getMessage(), java.nio.charset.StandardCharsets.UTF_8));
            }
        } catch (SecurityException e) {
            if (isAjax) {
                sendJsonError(resp, HttpServletResponse.SC_FORBIDDEN, e.getMessage());
            } else {
                resp.sendRedirect(req.getContextPath() + "/app/student/portfolio?error=" + java.net.URLEncoder.encode(e.getMessage(), java.nio.charset.StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            if (isAjax) {
                sendJsonError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error saving project: " + e.getMessage());
            } else {
                resp.sendRedirect(req.getContextPath() + "/app/student/portfolio?error=" + java.net.URLEncoder.encode("Error: " + e.getMessage(), java.nio.charset.StandardCharsets.UTF_8));
            }
        }
    }

    private void handleDeleteProject(HttpServletRequest req, HttpServletResponse resp, StudentProfile student) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            String pIdStr = req.getParameter("id");
            if (pIdStr == null || pIdStr.trim().isEmpty()) {
                sendJsonError(resp, HttpServletResponse.SC_BAD_REQUEST, "Missing project ID.");
                return;
            }
            Long pId = Long.parseLong(pIdStr.trim());
            boolean deleted = profileService.deleteProject(pId, student.getStudentId());
            if (deleted) {
                resp.getWriter().write("{\"success\":true,\"message\":\"Project removed successfully.\"}");
            } else {
                sendJsonError(resp, HttpServletResponse.SC_NOT_FOUND, "Project not found.");
            }
        } catch (SecurityException e) {
            sendJsonError(resp, HttpServletResponse.SC_FORBIDDEN, e.getMessage());
        } catch (Exception e) {
            sendJsonError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error deleting project: " + e.getMessage());
        }
    }

    private void handleSaveCertification(HttpServletRequest req, HttpServletResponse resp, StudentProfile student) throws IOException {
        boolean isAjax = "XMLHttpRequest".equalsIgnoreCase(req.getHeader("X-Requested-With"));
        if (isAjax) {
            resp.setContentType("application/json;charset=UTF-8");
        }
        try {
            String cIdStr = req.getParameter("certificationId");
            StudentCertification c = new StudentCertification();
            if (cIdStr != null && !cIdStr.trim().isEmpty()) {
                c.setCertificationId(Long.parseLong(cIdStr.trim()));
            }
            c.setCertificateName(req.getParameter("certificateName"));
            c.setIssuingOrganization(req.getParameter("issuingOrganization"));
            c.setCertificateUrl(req.getParameter("certificateUrl"));

            String credId = req.getParameter("credentialId");
            if (credId != null && !credId.trim().isEmpty()) c.setCredentialId(credId.trim());

            String iDate = req.getParameter("issueDate");
            if (iDate != null && !iDate.trim().isEmpty()) c.setIssueDate(LocalDate.parse(iDate.trim()));
            String eDate = req.getParameter("expiryDate");
            if (eDate != null && !eDate.trim().isEmpty()) c.setExpiryDate(LocalDate.parse(eDate.trim()));

            Long savedId = profileService.saveCertification(c, student.getStudentId());
            if (isAjax) {
                resp.getWriter().write("{\"success\":true,\"certificationId\":" + savedId + ",\"message\":\"Certification saved successfully!\"}");
            } else {
                resp.sendRedirect(req.getContextPath() + "/app/student/portfolio?certSaved=true");
            }
        } catch (IllegalArgumentException e) {
            if (isAjax) {
                sendJsonError(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
            } else {
                resp.sendRedirect(req.getContextPath() + "/app/student/portfolio?error=" + java.net.URLEncoder.encode(e.getMessage(), java.nio.charset.StandardCharsets.UTF_8));
            }
        } catch (SecurityException e) {
            if (isAjax) {
                sendJsonError(resp, HttpServletResponse.SC_FORBIDDEN, e.getMessage());
            } else {
                resp.sendRedirect(req.getContextPath() + "/app/student/portfolio?error=" + java.net.URLEncoder.encode(e.getMessage(), java.nio.charset.StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            if (isAjax) {
                sendJsonError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error saving certification: " + e.getMessage());
            } else {
                resp.sendRedirect(req.getContextPath() + "/app/student/portfolio?error=" + java.net.URLEncoder.encode("Error: " + e.getMessage(), java.nio.charset.StandardCharsets.UTF_8));
            }
        }
    }

    private void handleDeleteCertification(HttpServletRequest req, HttpServletResponse resp, StudentProfile student) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            String cIdStr = req.getParameter("id");
            if (cIdStr == null || cIdStr.trim().isEmpty()) {
                sendJsonError(resp, HttpServletResponse.SC_BAD_REQUEST, "Missing certification ID.");
                return;
            }
            Long cId = Long.parseLong(cIdStr.trim());
            boolean deleted = profileService.deleteCertification(cId, student.getStudentId());
            if (deleted) {
                resp.getWriter().write("{\"success\":true,\"message\":\"Certification removed successfully.\"}");
            } else {
                sendJsonError(resp, HttpServletResponse.SC_NOT_FOUND, "Certification not found.");
            }
        } catch (SecurityException e) {
            sendJsonError(resp, HttpServletResponse.SC_FORBIDDEN, e.getMessage());
        } catch (Exception e) {
            sendJsonError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error deleting certification: " + e.getMessage());
        }
    }

    private void handleSaveInternship(HttpServletRequest req, HttpServletResponse resp, StudentProfile student) throws IOException {
        boolean isAjax = "XMLHttpRequest".equalsIgnoreCase(req.getHeader("X-Requested-With"));
        if (isAjax) {
            resp.setContentType("application/json;charset=UTF-8");
        }
        try {
            String iIdStr = req.getParameter("internshipId");
            StudentInternship i = new StudentInternship();
            if (iIdStr != null && !iIdStr.trim().isEmpty()) {
                i.setInternshipId(Long.parseLong(iIdStr.trim()));
            }
            i.setCompanyName(req.getParameter("companyName"));
            i.setRole(req.getParameter("role"));
            i.setDescription(req.getParameter("description"));

            String loc = req.getParameter("location");
            if (loc != null && !loc.trim().isEmpty()) i.setLocation(loc.trim());

            String sDate = req.getParameter("startDate");
            if (sDate != null && !sDate.trim().isEmpty()) i.setStartDate(LocalDate.parse(sDate.trim()));
            String eDate = req.getParameter("endDate");
            if (eDate != null && !eDate.trim().isEmpty()) i.setEndDate(LocalDate.parse(eDate.trim()));

            String stipendStr = req.getParameter("stipend");
            if (stipendStr != null && !stipendStr.trim().isEmpty()) {
                i.setStipend(new BigDecimal(stipendStr.trim()));
            }

            Long savedId = profileService.saveInternship(i, student.getStudentId());
            if (isAjax) {
                resp.getWriter().write("{\"success\":true,\"internshipId\":" + savedId + ",\"message\":\"Internship saved successfully!\"}");
            } else {
                resp.sendRedirect(req.getContextPath() + "/app/student/portfolio?internshipSaved=true");
            }
        } catch (IllegalArgumentException e) {
            if (isAjax) {
                sendJsonError(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
            } else {
                resp.sendRedirect(req.getContextPath() + "/app/student/portfolio?error=" + java.net.URLEncoder.encode(e.getMessage(), java.nio.charset.StandardCharsets.UTF_8));
            }
        } catch (SecurityException e) {
            if (isAjax) {
                sendJsonError(resp, HttpServletResponse.SC_FORBIDDEN, e.getMessage());
            } else {
                resp.sendRedirect(req.getContextPath() + "/app/student/portfolio?error=" + java.net.URLEncoder.encode(e.getMessage(), java.nio.charset.StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            if (isAjax) {
                sendJsonError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error saving internship: " + e.getMessage());
            } else {
                resp.sendRedirect(req.getContextPath() + "/app/student/portfolio?error=" + java.net.URLEncoder.encode("Error: " + e.getMessage(), java.nio.charset.StandardCharsets.UTF_8));
            }
        }
    }

    private void handleDeleteInternship(HttpServletRequest req, HttpServletResponse resp, StudentProfile student) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            String iIdStr = req.getParameter("id");
            if (iIdStr == null || iIdStr.trim().isEmpty()) {
                sendJsonError(resp, HttpServletResponse.SC_BAD_REQUEST, "Missing internship ID.");
                return;
            }
            Long iId = Long.parseLong(iIdStr.trim());
            boolean deleted = profileService.deleteInternship(iId, student.getStudentId());
            if (deleted) {
                resp.getWriter().write("{\"success\":true,\"message\":\"Internship removed successfully.\"}");
            } else {
                sendJsonError(resp, HttpServletResponse.SC_NOT_FOUND, "Internship not found.");
            }
        } catch (SecurityException e) {
            sendJsonError(resp, HttpServletResponse.SC_FORBIDDEN, e.getMessage());
        } catch (Exception e) {
            sendJsonError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error deleting internship: " + e.getMessage());
        }
    }

    private void sendJsonError(HttpServletResponse resp, int code, String msg) throws IOException {
        resp.setStatus(code);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write("{\"success\":false,\"error\":\"" + escapeJson(msg) + "\"}");
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }
}
