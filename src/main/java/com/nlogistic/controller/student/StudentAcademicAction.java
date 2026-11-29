package com.nlogistic.controller.student;

import com.nlogistic.dao.StudentAcademicSubjectDAO;
import com.nlogistic.dao.impl.StudentAcademicSubjectDAOImpl;
import com.nlogistic.model.StudentAcademicSubject;
import com.nlogistic.model.StudentProfile;
import com.nlogistic.model.User;
import com.nlogistic.service.AuthorizationService;
import com.nlogistic.service.MarksheetVerificationService;
import com.nlogistic.service.StudentProfileService;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@MultipartConfig(
        fileSizeThreshold = 1024 * 1024 * 2, // 2 MB
        maxFileSize = 1024 * 1024 * 15,      // 15 MB
        maxRequestSize = 1024 * 1024 * 30    // 30 MB
)
public class StudentAcademicAction extends HttpServlet {

    private final StudentProfileService profileService = new StudentProfileService();
    private final MarksheetVerificationService marksheetVerificationService = new MarksheetVerificationService();
    private final StudentAcademicSubjectDAO subjectDAO = new StudentAcademicSubjectDAOImpl();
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
            resp.sendRedirect(req.getContextPath() + "/app/student/profile");
            return;
        }
        StudentProfile student = spOpt.get();

        String pathInfo = req.getPathInfo();
        if (pathInfo == null) pathInfo = "";

        if ("/delete".equals(pathInfo)) {
            String recordIdStr = req.getParameter("id");
            if (recordIdStr != null && !recordIdStr.trim().isEmpty()) {
                try {
                    Long recordId = Long.parseLong(recordIdStr.trim());
                    profileService.deleteAcademicRecord(recordId, student.getStudentId());
                } catch (Exception ignored) {
                }
            }
            resp.sendRedirect(req.getContextPath() + "/app/student/profile?recordDeleted=true");
            return;
        }

        if ("/delete-marksheet".equals(pathInfo)) {
            String recordIdStr = req.getParameter("id");
            if (recordIdStr != null && !recordIdStr.trim().isEmpty()) {
                try {
                    Long recordId = Long.parseLong(recordIdStr.trim());
                    marksheetVerificationService.deleteUnverifiedMarksheet(recordId, student.getStudentId(), user.getUserId());
                    resp.sendRedirect(req.getContextPath() + "/app/student/profile?marksheetDeleted=true");
                    return;
                } catch (Exception e) {
                    resp.sendRedirect(req.getContextPath() + "/app/student/profile?error=" + java.net.URLEncoder.encode(e.getMessage(), java.nio.charset.StandardCharsets.UTF_8));
                    return;
                }
            }
            resp.sendRedirect(req.getContextPath() + "/app/student/profile");
            return;
        }

        if ("/subjects".equals(pathInfo)) {
            String recordIdStr = req.getParameter("recordId");
            if (recordIdStr != null && !recordIdStr.trim().isEmpty()) {
                try {
                    Long recordId = Long.parseLong(recordIdStr.trim());
                    List<StudentAcademicSubject> subjs = subjectDAO.findByAcademicRecordId(recordId);
                    resp.setContentType("application/json;charset=UTF-8");
                    StringBuilder sb = new StringBuilder("{\"success\":true,\"subjects\":[");
                    for (int i = 0; i < subjs.size(); i++) {
                        StudentAcademicSubject s = subjs.get(i);
                        if (i > 0) sb.append(",");
                        sb.append("{");
                        sb.append("\"subjectCode\":\"").append(escapeJson(s.getSubjectCode())).append("\",");
                        sb.append("\"subjectName\":\"").append(escapeJson(s.getSubjectName())).append("\",");
                        sb.append("\"credits\":").append(s.getCredits() != null ? s.getCredits() : "null").append(",");
                        sb.append("\"internalMarks\":\"").append(escapeJson(s.getInternalMarks())).append("\",");
                        sb.append("\"externalMarks\":\"").append(escapeJson(s.getExternalMarks())).append("\",");
                        sb.append("\"totalMarks\":\"").append(escapeJson(s.getTotalMarks())).append("\",");
                        sb.append("\"grade\":\"").append(escapeJson(s.getGrade())).append("\",");
                        sb.append("\"gradePoints\":").append(s.getGradePoints() != null ? s.getGradePoints() : "null").append(",");
                        sb.append("\"resultStatus\":\"").append(escapeJson(s.getResultStatus())).append("\",");
                        sb.append("\"isBacklog\":").append(Boolean.TRUE.equals(s.getIsBacklog())).append(",");
                        sb.append("\"isCleared\":").append(Boolean.TRUE.equals(s.getIsCleared()));
                        sb.append("}");
                    }
                    sb.append("]}");
                    resp.getWriter().write(sb.toString());
                    return;
                } catch (Exception e) {
                    sendJsonError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
                    return;
                }
            }
            sendJsonError(resp, HttpServletResponse.SC_BAD_REQUEST, "Missing recordId parameter.");
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/app/student/profile");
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
            handleDeleteRecord(req, resp, student);
            return;
        }

        if ("/delete-marksheet".equals(pathInfo)) {
            handleDeleteMarksheet(req, resp, student, user);
            return;
        }

        if ("/upload-marksheet".equals(pathInfo)) {
            handleUploadMarksheet(req, resp, student, user);
            return;
        }

        // Default POST: Save or update academic record
        handleSaveRecord(req, resp, student, user);
    }

    private void handleUploadMarksheet(HttpServletRequest req, HttpServletResponse resp, StudentProfile student, User user) throws IOException {
        boolean isAjax = "XMLHttpRequest".equalsIgnoreCase(req.getHeader("X-Requested-With"));
        if (isAjax) {
            resp.setContentType("application/json;charset=UTF-8");
        }

        try {
            Part filePart = req.getPart("marksheetFile");
            if (filePart == null || filePart.getSize() <= 0) {
                filePart = req.getPart("file");
            }
            if (filePart == null || filePart.getSize() <= 0) {
                if (isAjax) {
                    sendJsonError(resp, HttpServletResponse.SC_BAD_REQUEST, "Please select a marksheet file to upload.");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/app/student/profile?error=" + java.net.URLEncoder.encode("Please select a marksheet file to upload.", java.nio.charset.StandardCharsets.UTF_8));
                }
                return;
            }

            Integer semester = null;
            String semParam = req.getParameter("semester");
            if (semParam != null && !semParam.trim().isEmpty()) {
                semester = Integer.parseInt(semParam.trim());
            }

            Long recordId = null;
            String recParam = req.getParameter("academicRecordId");
            if (recParam != null && !recParam.trim().isEmpty()) {
                recordId = Long.parseLong(recParam.trim());
            }

            MarksheetVerificationService.VerificationUploadRequest vReq = new MarksheetVerificationService.VerificationUploadRequest();
            vReq.studentId = student.getStudentId();
            vReq.academicRecordId = recordId;
            vReq.semester = semester;
            vReq.filePart = filePart;
            vReq.uploadedByUserId = user.getUserId();
            vReq.servletContext = getServletContext();

            vReq.examSeatNumber = getParamTrim(req, "examRollNumber", "examSeatNumber", "seatNumber", "rollNumber");
            vReq.prnNumber = getParamTrim(req, "prnNumber", "prn");
            vReq.abcId = getParamTrim(req, "abcId", "abc_id");
            vReq.academicYearName = getParamTrim(req, "academicYearName", "academicYear");
            vReq.examSession = getParamTrim(req, "examSession");
            vReq.examMonthYear = getParamTrim(req, "examMonthYear");
            String sgpaStr = getParamTrim(req, "sgpa");
            if (sgpaStr != null && !sgpaStr.isEmpty()) {
                try { vReq.sgpa = new BigDecimal(sgpaStr); } catch (Exception ignored) {}
            }
            vReq.resultStatus = getParamTrim(req, "resultStatus");

            MarksheetVerificationService.VerificationUploadResult res = marksheetVerificationService.processMarksheetUpload(vReq);

            if (isAjax) {
                resp.getWriter().write("{\"success\":" + res.success +
                        ",\"workflowStatus\":\"" + escapeJson(res.workflowStatus) + "\"" +
                        ",\"feedback\":\"" + escapeJson(res.studentFeedback) + "\"" +
                        ",\"verificationId\":" + (res.verificationId != null ? res.verificationId : "null") +
                        ",\"error\":\"" + escapeJson(res.errorMessage) + "\"}");
            } else {
                if (res.success) {
                    resp.sendRedirect(req.getContextPath() + "/app/student/profile?marksheetSuccess=true&feedback=" +
                            java.net.URLEncoder.encode(res.studentFeedback != null ? res.studentFeedback : "Marksheet uploaded successfully.", java.nio.charset.StandardCharsets.UTF_8));
                } else {
                    resp.sendRedirect(req.getContextPath() + "/app/student/profile?error=" +
                            java.net.URLEncoder.encode(res.studentFeedback != null ? res.studentFeedback : (res.errorMessage != null ? res.errorMessage : "Verification failed"), java.nio.charset.StandardCharsets.UTF_8));
                }
            }

        } catch (Exception e) {
            if (isAjax) {
                sendJsonError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error processing marksheet: " + e.getMessage());
            } else {
                resp.sendRedirect(req.getContextPath() + "/app/student/profile?error=" + java.net.URLEncoder.encode("Error: " + e.getMessage(), java.nio.charset.StandardCharsets.UTF_8));
            }
        }
    }

    private void handleSaveRecord(HttpServletRequest req, HttpServletResponse resp, StudentProfile student, User user) throws IOException {
        boolean isAjax = "XMLHttpRequest".equalsIgnoreCase(req.getHeader("X-Requested-With"));
        if (isAjax) {
            resp.setContentType("application/json;charset=UTF-8");
        }
        try {
            String recordIdStr = req.getParameter("academicRecordId");
            if (recordIdStr == null || recordIdStr.trim().isEmpty()) {
                recordIdStr = req.getParameter("recordId");
            }
            String semStr = req.getParameter("semester");
            String cgpaStr = req.getParameter("cgpa");
            String sgpaStr = getParamTrim(req, "sgpa");
            String pctStr = req.getParameter("percentage");
            String activeBacklogsStr = req.getParameter("activeBacklogs");
            String totalBacklogsStr = req.getParameter("totalBacklogs");

            StudentProfileService.AcademicRecordRequest aReq = new StudentProfileService.AcademicRecordRequest();
            if (recordIdStr != null && !recordIdStr.trim().isEmpty()) {
                aReq.academicRecordId = Long.parseLong(recordIdStr.trim());
            }
            aReq.studentId = student.getStudentId();
            aReq.authenticatedUserId = user.getUserId();
            aReq.httpRequest = req;

            if (semStr != null && !semStr.trim().isEmpty()) {
                aReq.semester = Integer.parseInt(semStr.trim());
            }
            if (cgpaStr != null && !cgpaStr.trim().isEmpty()) {
                aReq.cgpa = new BigDecimal(cgpaStr.trim());
            }
            if (sgpaStr != null && !sgpaStr.isEmpty()) {
                try { aReq.sgpa = new BigDecimal(sgpaStr); } catch (Exception ignored) {}
            }
            if (aReq.cgpa == null && aReq.sgpa != null) {
                aReq.cgpa = aReq.sgpa;
            }
            if (pctStr != null && !pctStr.trim().isEmpty()) {
                aReq.percentage = new BigDecimal(pctStr.trim());
            }
            if (activeBacklogsStr != null && !activeBacklogsStr.trim().isEmpty()) {
                aReq.activeBacklogs = Integer.parseInt(activeBacklogsStr.trim());
            } else {
                aReq.activeBacklogs = 0;
            }
            if (totalBacklogsStr != null && !totalBacklogsStr.trim().isEmpty()) {
                aReq.totalBacklogs = Integer.parseInt(totalBacklogsStr.trim());
            } else {
                aReq.totalBacklogs = aReq.activeBacklogs;
            }

            aReq.examRollNumber = getParamTrim(req, "examRollNumber", "examSeatNumber", "seatNumber", "rollNumber");
            aReq.examSeatNumber = aReq.examRollNumber;
            aReq.prnNumber = getParamTrim(req, "prnNumber", "prn");
            aReq.abcId = getParamTrim(req, "abcId", "abc_id");
            aReq.academicYearName = getParamTrim(req, "academicYearName", "academicYear");
            aReq.examSession = getParamTrim(req, "examSession");
            aReq.examMonthYear = getParamTrim(req, "examMonthYear");
            aReq.resultStatus = getParamTrim(req, "resultStatus");

            Long savedId = profileService.saveOrUpdateAcademicRecord(aReq);

            // If a marksheet file was included in this submission, process marksheet verification immediately
            Part marksheetPart = null;
            try {
                marksheetPart = req.getPart("marksheetFile");
                if (marksheetPart == null || marksheetPart.getSize() <= 0) {
                    marksheetPart = req.getPart("file");
                }
            } catch (Exception ignored) {}

            String feedbackMsg = "Academic semester record saved successfully!";
            if (marksheetPart != null && marksheetPart.getSize() > 0) {
                MarksheetVerificationService.VerificationUploadRequest vReq = new MarksheetVerificationService.VerificationUploadRequest();
                vReq.studentId = student.getStudentId();
                vReq.academicRecordId = savedId;
                vReq.semester = aReq.semester;
                vReq.filePart = marksheetPart;
                vReq.uploadedByUserId = user.getUserId();
                vReq.servletContext = getServletContext();
                vReq.examSeatNumber = aReq.examRollNumber;
                vReq.prnNumber = aReq.prnNumber;
                vReq.abcId = aReq.abcId;
                vReq.academicYearName = aReq.academicYearName;
                vReq.examSession = aReq.examSession;
                vReq.examMonthYear = aReq.examMonthYear;
                vReq.sgpa = aReq.sgpa;
                vReq.resultStatus = aReq.resultStatus;

                MarksheetVerificationService.VerificationUploadResult res = marksheetVerificationService.processMarksheetUpload(vReq);
                if (res.studentFeedback != null) feedbackMsg = res.studentFeedback;
            }

            if (isAjax) {
                resp.getWriter().write("{\"success\":true,\"academicRecordId\":" + savedId + ",\"message\":\"" + escapeJson(feedbackMsg) + "\"}");
            } else {
                resp.sendRedirect(req.getContextPath() + "/app/student/profile?academicSuccess=true&feedback=" + java.net.URLEncoder.encode(feedbackMsg, java.nio.charset.StandardCharsets.UTF_8));
            }

        } catch (IllegalArgumentException e) {
            if (isAjax) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"success\":false,\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
            } else {
                resp.sendRedirect(req.getContextPath() + "/app/student/profile?error=" + java.net.URLEncoder.encode(e.getMessage(), java.nio.charset.StandardCharsets.UTF_8));
            }
        } catch (SecurityException e) {
            if (isAjax) {
                resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
                resp.getWriter().write("{\"success\":false,\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
            } else {
                resp.sendRedirect(req.getContextPath() + "/app/student/profile?error=" + java.net.URLEncoder.encode(e.getMessage(), java.nio.charset.StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            if (isAjax) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().write("{\"success\":false,\"error\":\"Error saving academic record: " + escapeJson(e.getMessage()) + "\"}");
            } else {
                resp.sendRedirect(req.getContextPath() + "/app/student/profile?error=" + java.net.URLEncoder.encode("Error: " + e.getMessage(), java.nio.charset.StandardCharsets.UTF_8));
            }
        }
    }

    private void handleDeleteRecord(HttpServletRequest req, HttpServletResponse resp, StudentProfile student) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            String recordIdStr = req.getParameter("id");
            if (recordIdStr == null || recordIdStr.trim().isEmpty()) {
                sendJsonError(resp, HttpServletResponse.SC_BAD_REQUEST, "Missing academic record ID.");
                return;
            }
            Long recordId = Long.parseLong(recordIdStr.trim());
            boolean deleted = profileService.deleteAcademicRecord(recordId, student.getStudentId());
            if (deleted) {
                resp.getWriter().write("{\"success\":true,\"message\":\"Academic record deleted successfully.\"}");
            } else {
                sendJsonError(resp, HttpServletResponse.SC_NOT_FOUND, "Record not found or already removed.");
            }
        } catch (SecurityException e) {
            sendJsonError(resp, HttpServletResponse.SC_FORBIDDEN, e.getMessage());
        } catch (Exception e) {
            sendJsonError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error deleting record: " + e.getMessage());
        }
    }

    private void handleDeleteMarksheet(HttpServletRequest req, HttpServletResponse resp, StudentProfile student, User user) throws IOException {
        boolean isAjax = "XMLHttpRequest".equalsIgnoreCase(req.getHeader("X-Requested-With"));
        if (isAjax) {
            resp.setContentType("application/json;charset=UTF-8");
        }
        try {
            String recordIdStr = req.getParameter("id");
            if (recordIdStr == null || recordIdStr.trim().isEmpty()) {
                recordIdStr = req.getParameter("academicRecordId");
            }
            if (recordIdStr == null || recordIdStr.trim().isEmpty()) {
                if (isAjax) sendJsonError(resp, HttpServletResponse.SC_BAD_REQUEST, "Missing academic record ID.");
                else resp.sendRedirect(req.getContextPath() + "/app/student/profile?error=" + java.net.URLEncoder.encode("Missing academic record ID.", java.nio.charset.StandardCharsets.UTF_8));
                return;
            }
            Long recordId = Long.parseLong(recordIdStr.trim());
            marksheetVerificationService.deleteUnverifiedMarksheet(recordId, student.getStudentId(), user.getUserId());
            if (isAjax) {
                resp.getWriter().write("{\"success\":true,\"message\":\"Marksheet deleted successfully. You can upload a new scan now.\"}");
            } else {
                resp.sendRedirect(req.getContextPath() + "/app/student/profile?marksheetDeleted=true");
            }
        } catch (SecurityException e) {
            if (isAjax) sendJsonError(resp, HttpServletResponse.SC_FORBIDDEN, e.getMessage());
            else resp.sendRedirect(req.getContextPath() + "/app/student/profile?error=" + java.net.URLEncoder.encode(e.getMessage(), java.nio.charset.StandardCharsets.UTF_8));
        } catch (Exception e) {
            if (isAjax) sendJsonError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error deleting marksheet: " + e.getMessage());
            else resp.sendRedirect(req.getContextPath() + "/app/student/profile?error=" + java.net.URLEncoder.encode("Error deleting marksheet: " + e.getMessage(), java.nio.charset.StandardCharsets.UTF_8));
        }
    }

    private void sendJsonError(HttpServletResponse resp, int code, String msg) throws IOException {
        resp.setStatus(code);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write("{\"success\":false,\"error\":\"" + escapeJson(msg) + "\"}");
    }

    private String getParamTrim(HttpServletRequest req, String... names) {
        for (String n : names) {
            String val = req.getParameter(n);
            if (val != null && !val.trim().isEmpty()) {
                return val.trim();
            }
        }
        return null;
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }
}
