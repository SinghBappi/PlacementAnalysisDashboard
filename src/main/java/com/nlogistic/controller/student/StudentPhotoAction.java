package com.nlogistic.controller.student;

import com.nlogistic.model.StudentProfile;
import com.nlogistic.model.User;
import com.nlogistic.service.AuthorizationService;
import com.nlogistic.service.StudentProfileService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public class StudentPhotoAction extends HttpServlet {

    private final StudentProfileService profileService = new StudentProfileService();
    private final AuthorizationService authzService = new AuthorizationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null) {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Authentication required to view student photos.");
            return;
        }

        Long studentId = null;
        String studentIdParam = req.getParameter("studentId");
        if (studentIdParam != null && !studentIdParam.trim().isEmpty()) {
            try {
                studentId = Long.parseLong(studentIdParam.trim());
            } catch (NumberFormatException e) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid student ID parameter.");
                return;
            }
        }

        // Student requesting their own photo, or staff authorized to inspect students
        if (authzService.isStudent(user)) {
            Optional<StudentProfile> myProfile = profileService.getStudentProfileByUserId(user.getUserId());
            if (myProfile.isEmpty()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Student profile not found.");
                return;
            }
            if (studentId != null && !studentId.equals(myProfile.get().getStudentId())) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Security violation: Access denied to another student's photo.");
                return;
            }
            studentId = myProfile.get().getStudentId();
        } else if (!authzService.isPlacementExecutive(user) && !authzService.isPlacementCoordinator(user) && !authzService.isHod(user) && !authzService.isCommitteeMember(user)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied.");
            return;
        }

        if (studentId == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Student ID must be specified.");
            return;
        }

        Optional<Path> photoPathOpt = profileService.getProfilePhotoPath(studentId, req.getServletContext());
        if (photoPathOpt.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "No profile photo uploaded for student.");
            return;
        }

        Path photoFile = photoPathOpt.get();
        String contentType = Files.probeContentType(photoFile);
        if (contentType == null) {
            String lower = photoFile.getFileName().toString().toLowerCase();
            if (lower.endsWith(".png")) contentType = "image/png";
            else if (lower.endsWith(".webp")) contentType = "image/webp";
            else contentType = "image/jpeg";
        }

        resp.setContentType(contentType);
        resp.setContentLengthLong(Files.size(photoFile));
        resp.setHeader("Cache-Control", "private, no-cache, no-store, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);

        try (InputStream in = Files.newInputStream(photoFile);
             OutputStream out = resp.getOutputStream()) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            out.flush();
        }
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
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Student profile not found.");
            return;
        }
        StudentProfile profile = spOpt.get();

        boolean isAjax = "XMLHttpRequest".equalsIgnoreCase(req.getHeader("X-Requested-With"))
                || (req.getHeader("Accept") != null && req.getHeader("Accept").contains("application/json"));

        String action = req.getParameter("action");
        if (action == null || action.trim().isEmpty()) {
            action = "upload";
        }

        try {
            if ("remove".equalsIgnoreCase(action)) {
                profileService.removeProfilePhoto(profile.getStudentId(), user.getUserId(), req.getServletContext(), req);
                user.setProfilePhotoUrl(null);
                session.setAttribute("user", user);

                if (isAjax) {
                    resp.setContentType("application/json;charset=UTF-8");
                    resp.getWriter().write("{\"success\":true,\"message\":\"Profile photo removed successfully.\"}");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/app/student/profile?updateSuccess=true");
                }
            } else {
                // Upload or replace photo
                Part photoPart = null;
                try {
                    photoPart = req.getPart("photo");
                } catch (Exception ignored) {}

                if (photoPart == null) {
                    try {
                        photoPart = req.getPart("profilePhoto");
                    } catch (Exception ignored) {}
                }

                if (photoPart == null || photoPart.getSize() <= 0) {
                    throw new IllegalArgumentException("Please select an image file to upload as your profile photo.");
                }

                String relativePath = profileService.saveProfilePhoto(profile.getStudentId(), user.getUserId(),
                        photoPart, req.getServletContext(), req);
                user.setProfilePhotoUrl(relativePath);
                session.setAttribute("user", user);

                if (isAjax) {
                    resp.setContentType("application/json;charset=UTF-8");
                    resp.getWriter().write("{\"success\":true,\"message\":\"Profile photo uploaded successfully!\",\"photoUrl\":\""
                            + req.getContextPath() + "/app/student/photo?t=" + System.currentTimeMillis() + "\"}");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/app/student/profile?updateSuccess=true");
                }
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
                resp.getWriter().write("{\"success\":false,\"error\":\"Failed to process photo: " + escapeJson(e.getMessage()) + "\"}");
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
