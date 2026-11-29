package com.nlogistic.controller.student;

import com.nlogistic.model.AcademicYear;
import com.nlogistic.model.Department;
import com.nlogistic.model.StudentAcademicRecord;
import com.nlogistic.model.StudentProfile;
import com.nlogistic.model.User;
import com.nlogistic.service.AuthorizationService;
import com.nlogistic.service.StudentProfileService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class StudentProfileAction extends HttpServlet {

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

        if (!authzService.isStudent(user)) {
            resp.sendRedirect(req.getContextPath() + "/auth/access-denied");
            return;
        }

        Optional<StudentProfile> spOpt = profileService.getStudentProfileByUserId(user.getUserId());
        if (spOpt.isEmpty()) {
            req.setAttribute("errorMessage", "No student profile is linked to your user account.");
            req.getRequestDispatcher("/WEB-INF/views/student/profile.jsp").forward(req, resp);
            return;
        }

        StudentProfile profile = spOpt.get();
        if (user != null) {
            user.setProfilePhotoUrl(profile.getPhotoUrl());
            session.setAttribute("user", user);
        }
        List<Department> departments = profileService.getAllActiveDepartments();
        List<AcademicYear> academicYears = profileService.getAllActiveAcademicYears();
        List<StudentAcademicRecord> academics = profileService.getAcademicRecords(profile.getStudentId());

        // Parse flash query parameters from Post-Redirect-Get
        String updateSuccess = req.getParameter("updateSuccess");
        String academicSuccess = req.getParameter("academicSuccess");
        String recordDeleted = req.getParameter("recordDeleted");
        String errorParam = req.getParameter("error");

        if ("true".equalsIgnoreCase(updateSuccess)) {
            req.setAttribute("successMessage", "Profile details updated successfully!");
            req.setAttribute("success", "Profile details updated successfully!");
        } else if ("true".equalsIgnoreCase(academicSuccess)) {
            req.setAttribute("successMessage", "Academic semester record saved successfully!");
            req.setAttribute("success", "Academic semester record saved successfully!");
        } else if ("true".equalsIgnoreCase(recordDeleted)) {
            req.setAttribute("successMessage", "Academic record deleted successfully!");
            req.setAttribute("success", "Academic record deleted successfully!");
        }

        if (errorParam != null && !errorParam.trim().isEmpty()) {
            try {
                String decoded = URLDecoder.decode(errorParam.trim(), StandardCharsets.UTF_8);
                req.setAttribute("errorMessage", decoded);
                req.setAttribute("error", decoded);
            } catch (Exception e) {
                req.setAttribute("errorMessage", errorParam);
                req.setAttribute("error", errorParam);
            }
        }

        req.setAttribute("studentProfile", profile);
        req.setAttribute("departments", departments);
        req.setAttribute("academicYears", academicYears);
        req.setAttribute("academicRecords", academics);
        req.setAttribute("user", user);
        req.setAttribute("activeNav", "profile");

        req.getRequestDispatcher("/WEB-INF/views/student/profile.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        if (!authzService.isStudent(user)) {
            resp.sendRedirect(req.getContextPath() + "/auth/access-denied");
            return;
        }

        Optional<StudentProfile> spOpt = profileService.getStudentProfileByUserId(user.getUserId());
        if (spOpt.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/app/student/dashboard?error=ProfileNotFound");
            return;
        }
        StudentProfile currentProfile = spOpt.get();

        boolean isAjax = "XMLHttpRequest".equalsIgnoreCase(req.getHeader("X-Requested-With"));

        try {
            StudentProfileService.ProfileUpdateRequest updateReq = new StudentProfileService.ProfileUpdateRequest();
            updateReq.studentId = currentProfile.getStudentId();
            updateReq.userId = user.getUserId();

            // Resilient Full Name extraction: accept fullName OR firstName + lastName
            String fullName = req.getParameter("fullName");
            if (fullName == null || fullName.trim().isEmpty()) {
                String firstName = req.getParameter("firstName");
                String lastName = req.getParameter("lastName");
                if (firstName != null && !firstName.trim().isEmpty()) {
                    fullName = firstName.trim() + (lastName != null && !lastName.trim().isEmpty() ? " " + lastName.trim() : "");
                }
            }
            if (fullName == null || fullName.trim().isEmpty()) {
                fullName = user.getFullName();
            }
            updateReq.fullName = fullName != null ? fullName.trim() : "";
            updateReq.email = user.getEmail(); // Email remains strictly account identity

            // Resilient Phone extraction: accept phone OR contactNumber
            String phone = req.getParameter("phone");
            if (phone == null || phone.trim().isEmpty()) {
                phone = req.getParameter("contactNumber");
            }
            updateReq.phone = phone != null ? phone.trim() : null;

            // Roll number extraction
            String roll = req.getParameter("rollNumber");
            if (roll == null || roll.trim().isEmpty()) {
                roll = currentProfile.getRollNumber();
            }
            updateReq.rollNumber = roll != null ? roll.trim() : "";

            // Department extraction
            String deptStr = req.getParameter("departmentId");
            if (deptStr != null && !deptStr.trim().isEmpty()) {
                updateReq.departmentId = Integer.parseInt(deptStr.trim());
            } else {
                updateReq.departmentId = currentProfile.getDepartmentId();
            }

            // Graduation year extraction
            String gradStr = req.getParameter("graduationYear");
            if (gradStr != null && !gradStr.trim().isEmpty()) {
                updateReq.graduationYear = Integer.parseInt(gradStr.trim());
            } else {
                updateReq.graduationYear = currentProfile.getGraduationYear();
            }

            // Date of birth extraction
            String dobStr = req.getParameter("dateOfBirth");
            if (dobStr != null && !dobStr.trim().isEmpty()) {
                updateReq.dateOfBirth = LocalDate.parse(dobStr.trim());
            } else {
                updateReq.dateOfBirth = currentProfile.getDateOfBirth();
            }

            // Gender extraction
            String gender = req.getParameter("gender");
            if (gender != null && !gender.trim().isEmpty()) {
                updateReq.gender = gender.trim();
            } else {
                updateReq.gender = currentProfile.getGender();
            }

            // Address extraction
            String address = req.getParameter("address");
            if (address != null && !address.trim().isEmpty()) {
                updateReq.address = address.trim();
            } else {
                updateReq.address = currentProfile.getAddress();
            }

            updateReq.httpRequest = req;

            profileService.updateProfile(updateReq);

            // Update user object in session
            user.setFullName(updateReq.fullName.trim());
            if (updateReq.phone != null) {
                user.setPhone(updateReq.phone.trim());
            }
            session.setAttribute("user", user);

            if (isAjax) {
                resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().write("{\"success\":true,\"message\":\"Profile updated successfully!\"}");
            } else {
                // Post-Redirect-Get pattern
                resp.sendRedirect(req.getContextPath() + "/app/student/profile?updateSuccess=true");
            }

        } catch (IllegalArgumentException | SecurityException e) {
            if (isAjax) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().write("{\"success\":false,\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
            } else {
                resp.sendRedirect(req.getContextPath() + "/app/student/profile?error=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            if (isAjax) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().write("{\"success\":false,\"error\":\"Error updating profile: " + escapeJson(e.getMessage()) + "\"}");
            } else {
                resp.sendRedirect(req.getContextPath() + "/app/student/profile?error=" + URLEncoder.encode("Error: " + e.getMessage(), StandardCharsets.UTF_8));
            }
        }
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }
}
