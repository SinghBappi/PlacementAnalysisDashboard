package com.nlogistic.controller.student;

import com.nlogistic.model.Document;
import com.nlogistic.model.StudentProfile;
import com.nlogistic.model.User;
import com.nlogistic.service.AuthorizationService;
import com.nlogistic.service.DocumentService;
import com.nlogistic.service.MarksheetVerificationService;
import com.nlogistic.service.StudentProfileService;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Optional;

@MultipartConfig(
        fileSizeThreshold = 2 * 1024 * 1024,      // 2 MB
        maxFileSize = 10 * 1024 * 1024,           // 10 MB
        maxRequestSize = 20 * 1024 * 1024         // 20 MB
)
public class StudentDocumentVaultAction extends HttpServlet {

    private final StudentProfileService profileService = new StudentProfileService();
    private final DocumentService documentService = new DocumentService();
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
            req.setAttribute("errorMessage", "No student profile found for current user.");
            req.getRequestDispatcher("/WEB-INF/views/student/vault.jsp").forward(req, resp);
            return;
        }
        StudentProfile student = spOpt.get();

        String pathInfo = req.getPathInfo();
        if (pathInfo == null) pathInfo = "";

        if ("/download".equals(pathInfo) || "/downlad".equals(pathInfo)) {
            handleVaultDownload(req, resp, user, student);
            return;
        }

        if ("/delete".equals(pathInfo)) {
            handleVaultDelete(req, resp, student);
            return;
        }

        // Vault main view
        List<Document> vaultDocs = profileService.getVaultDocuments(student.getStudentId());
        Optional<Document> primaryResumeOpt = profileService.getPrimaryResume(student.getStudentId());

        req.setAttribute("studentProfile", student);
        req.setAttribute("vaultDocuments", vaultDocs);
        req.setAttribute("documents", vaultDocs);
        req.setAttribute("primaryResume", primaryResumeOpt.orElse(null));
        req.setAttribute("user", user);
        req.setAttribute("activeNav", "vault");

        req.getRequestDispatcher("/WEB-INF/views/student/vault.jsp").forward(req, resp);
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

        if ("/delete".equals(pathInfo)) {
            handleVaultDelete(req, resp, student);
            return;
        }

        // Default POST: Upload vault document
        handleVaultUpload(req, resp, user, student);
    }

    private void handleVaultUpload(HttpServletRequest req, HttpServletResponse resp, User user, StudentProfile student) throws ServletException, IOException {
        boolean isAjax = "XMLHttpRequest".equalsIgnoreCase(req.getHeader("X-Requested-With"));

        try {
            String typeStr = req.getParameter("documentTypeId");
            Integer docTypeId = (typeStr != null && !typeStr.trim().isEmpty()) ? Integer.parseInt(typeStr.trim()) : 1;

            Part filePart = req.getPart("file");
            if (filePart == null || filePart.getSize() <= 0) {
                filePart = req.getPart("vaultFile");
            }

            Long generatedId;
            String semStr = req.getParameter("semester");
            Integer semester = (semStr != null && !semStr.trim().isEmpty()) ? Integer.parseInt(semStr.trim()) : null;

            if (docTypeId == 2 && semester != null) {
                MarksheetVerificationService marksheetVerificationService = new MarksheetVerificationService();
                MarksheetVerificationService.VerificationUploadRequest vReq = new MarksheetVerificationService.VerificationUploadRequest();
                vReq.studentId = student.getStudentId();
                vReq.semester = semester;
                vReq.filePart = filePart;
                vReq.uploadedByUserId = user.getUserId();
                vReq.servletContext = getServletContext();

                MarksheetVerificationService.VerificationUploadResult vRes = marksheetVerificationService.processMarksheetUpload(vReq);
                if (!vRes.success && "VERIFIED".equalsIgnoreCase(vRes.workflowStatus)) {
                    throw new SecurityException(vRes.errorMessage != null ? vRes.errorMessage : "This semester record is already officially verified and cannot be overwritten.");
                }
                generatedId = vRes.documentId;
            } else {
                StudentProfileService.VaultUploadRequest uReq = new StudentProfileService.VaultUploadRequest();
                uReq.studentId = student.getStudentId();
                uReq.authenticatedUserId = user.getUserId();
                uReq.documentTypeId = docTypeId;
                uReq.filePart = filePart;
                uReq.servletContext = getServletContext();
                uReq.httpRequest = req;

                generatedId = profileService.uploadVaultDocument(uReq);
            }

            if (isAjax) {
                resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().write("{\"success\":true,\"documentId\":" + generatedId + ",\"message\":\"Document uploaded to Vault successfully!\"}");
            } else {
                resp.sendRedirect(req.getContextPath() + "/app/student/vault?uploadSuccess=true");
            }

        } catch (IllegalArgumentException e) {
            if (isAjax) {
                sendJsonError(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
            } else {
                req.setAttribute("errorMessage", e.getMessage());
                doGet(req, resp);
            }
        } catch (Exception e) {
            if (isAjax) {
                sendJsonError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error uploading document: " + e.getMessage());
            } else {
                req.setAttribute("errorMessage", "Error uploading document: " + e.getMessage());
                doGet(req, resp);
            }
        }
    }

    private void handleVaultDelete(HttpServletRequest req, HttpServletResponse resp, StudentProfile student) throws IOException {
        boolean isAjax = "XMLHttpRequest".equalsIgnoreCase(req.getHeader("X-Requested-With"))
                || (req.getHeader("Accept") != null && req.getHeader("Accept").contains("application/json"));
        try {
            String idStr = req.getParameter("id");
            if (idStr == null || idStr.trim().isEmpty()) {
                if (isAjax) sendJsonError(resp, HttpServletResponse.SC_BAD_REQUEST, "Missing document ID.");
                else resp.sendRedirect(req.getContextPath() + "/app/student/vault?error=" + java.net.URLEncoder.encode("Missing document ID.", java.nio.charset.StandardCharsets.UTF_8));
                return;
            }
            Long docId = Long.parseLong(idStr.trim());
            boolean deleted = profileService.deleteVaultDocument(docId, student.getStudentId());
            if (deleted) {
                if (isAjax) {
                    resp.setContentType("application/json;charset=UTF-8");
                    resp.getWriter().write("{\"success\":true,\"message\":\"Document deleted from Vault successfully.\"}");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/app/student/vault?deleted=true");
                }
            } else {
                if (isAjax) sendJsonError(resp, HttpServletResponse.SC_NOT_FOUND, "Document not found or cannot be removed.");
                else resp.sendRedirect(req.getContextPath() + "/app/student/vault?error=" + java.net.URLEncoder.encode("Document not found or cannot be removed.", java.nio.charset.StandardCharsets.UTF_8));
            }
        } catch (SecurityException e) {
            if (isAjax) sendJsonError(resp, HttpServletResponse.SC_FORBIDDEN, e.getMessage());
            else resp.sendRedirect(req.getContextPath() + "/app/student/vault?error=" + java.net.URLEncoder.encode(e.getMessage(), java.nio.charset.StandardCharsets.UTF_8));
        } catch (Exception e) {
            if (isAjax) sendJsonError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error deleting document: " + e.getMessage());
            else resp.sendRedirect(req.getContextPath() + "/app/student/vault?error=" + java.net.URLEncoder.encode("Error deleting document: " + e.getMessage(), java.nio.charset.StandardCharsets.UTF_8));
        }
    }

    private void handleVaultDownload(HttpServletRequest req, HttpServletResponse resp, User user, StudentProfile student) throws ServletException, IOException {
        String idParam = req.getParameter("id");
        if (idParam == null || idParam.trim().isEmpty()) {
            renderDownloadError(req, resp, HttpServletResponse.SC_BAD_REQUEST, "Missing Document ID", "No document ID was provided.", null);
            return;
        }

        Long docId = null;
        try {
            docId = Long.parseLong(idParam.trim());
            DocumentService.DownloadResource resource = documentService.downloadDocument(docId, user, getServletContext(), req);

            String encodedFileName = URLEncoder.encode(resource.getOriginalFileName(), StandardCharsets.UTF_8).replace("+", "%20");
            resp.setContentType(resource.getMimeType());
            resp.setHeader("Content-Disposition", "attachment; filename=\"" + resource.getOriginalFileName() + "\"; filename*=UTF-8''" + encodedFileName);
            resp.setHeader("Content-Length", String.valueOf(resource.getFileSize()));
            resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
            resp.setHeader("Pragma", "no-cache");
            resp.setHeader("Expires", "0");

            try (InputStream in = Files.newInputStream(resource.getFilePath());
                 OutputStream out = resp.getOutputStream()) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
                out.flush();
            }

        } catch (NumberFormatException e) {
            renderDownloadError(req, resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid Document ID", "The document ID provided is not a valid number.", null);
        } catch (SecurityException e) {
            renderDownloadError(req, resp, HttpServletResponse.SC_FORBIDDEN, "Access Denied", e.getMessage(), docId);
        } catch (java.util.NoSuchElementException e) {
            renderDownloadError(req, resp, HttpServletResponse.SC_NOT_FOUND, "Document File Not Found", e.getMessage(), docId);
        } catch (Exception e) {
            renderDownloadError(req, resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Download Processing Error", "Error downloading document: " + e.getMessage(), docId);
        }
    }

    private void renderDownloadError(HttpServletRequest req, HttpServletResponse resp, int statusCode, String title, String message, Long docId) throws ServletException, IOException {
        // Set OK status on response so Tomcat/browser error interception does not replace custom error UI
        resp.setStatus(HttpServletResponse.SC_OK);
        req.setAttribute("statusCode", statusCode);
        req.setAttribute("errorTitle", title);
        req.setAttribute("errorMessage", message);
        req.setAttribute("documentId", docId);
        if (docId != null && docId > 0) {
            documentService.getDocumentById(docId).ifPresent(d -> req.setAttribute("document", d));
        }
        req.getRequestDispatcher("/WEB-INF/views/placement/document-error.jsp").forward(req, resp);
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
