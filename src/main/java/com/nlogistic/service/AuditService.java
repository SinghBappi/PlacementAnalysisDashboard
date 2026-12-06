package com.nlogistic.service;

import com.nlogistic.dao.AuditLogDAO;
import com.nlogistic.dao.impl.AuditLogDAOImpl;
import com.nlogistic.model.AuditLog;
import com.nlogistic.util.SecurityUtil;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

public class AuditService {
    private final AuditLogDAO auditLogDAO;

    public AuditService() {
        this.auditLogDAO = new AuditLogDAOImpl();
    }

    public AuditService(AuditLogDAO auditLogDAO) {
        this.auditLogDAO = auditLogDAO;
    }

    /**
     * Wraps a plain string into valid JSON: {"value":"the string"}.
     * Returns null if input is null.
     */
    private String toJson(String value) {
        if (value == null) {
            return null;
        }
        // Escape quotes and backslashes for valid JSON
        String escaped = value.replace("\\", "\\\\").replace("\"", "\\\"");
        return "{\"value\":\"" + escaped + "\"}";
    }

    public void logAction(Long userId, String action, String tableName, Long recordId,
                          String oldValue, String newValue, HttpServletRequest request) {
        try {
            AuditLog auditLog = new AuditLog();
            auditLog.setUserId(userId);
            auditLog.setAction(action);
            auditLog.setTableName(tableName);
            auditLog.setRecordId(recordId);
            auditLog.setOldValue(toJson(oldValue));
            auditLog.setNewValue(toJson(newValue));
            auditLog.setIpAddress(SecurityUtil.getClientIp(request));
            auditLog.setCreatedAt(LocalDateTime.now());

            auditLogDAO.insertAuditLog(auditLog);
        } catch (Exception e) {
            // Audit logging must NEVER crash the main application flow
            System.err.println("WARN: Audit log failed for action=" + action + ": " + e.getMessage());
        }
    }

    public void logLoginSuccess(Long userId, HttpServletRequest request) {
        logAction(userId, "LOGIN_SUCCESS", "users", userId, null, null, request);
    }

    public void logLoginFailed(String email, HttpServletRequest request) {
        logAction(0L, "LOGIN_FAILED", "users", 0L, email, null, request);
    }

    public void logLogout(Long userId, HttpServletRequest request) {
        logAction(userId, "LOGOUT", "users", userId, null, null, request);
    }

    public void logPasswordChanged(Long userId, HttpServletRequest request) {
        logAction(userId, "PASSWORD_CHANGED", "users", userId, null, null, request);
    }

    public void logAccessDenied(Long userId, String resource, HttpServletRequest request) {
        logAction(userId, "ACCESS_DENIED", "security", 0L, resource, null, request);
    }

    public void logNoticeApproved(Long userId, Long noticeId, HttpServletRequest request) {
        logAction(userId, "NOTICE_APPROVED", "notices", noticeId, null, null, request);
    }

    public void logNoticeCreated(Long userId, Long noticeId, HttpServletRequest request) {
        logAction(userId, "NOTICE_CREATED", "notices", noticeId, null, null, request);
    }

    public void logNoticeEdited(Long userId, Long noticeId, HttpServletRequest request) {
        logAction(userId, "NOTICE_EDITED", "notices", noticeId, null, null, request);
    }

    public void logNoticeSaved(Long userId, Long noticeId, String status, HttpServletRequest request) {
        logAction(userId, "NOTICE_SAVED_" + status, "notices", noticeId, null, status, request);
    }

    public void logNoticeSubmitted(Long userId, Long noticeId, HttpServletRequest request) {
        logAction(userId, "NOTICE_SUBMITTED_FOR_APPROVAL", "notices", noticeId, "DRAFT", "PENDING_APPROVAL", request);
    }

    public void logNoticeGenerated(Long userId, Long driveId, HttpServletRequest request) {
        logAction(userId, "NOTICE_AI_GENERATED", "placement_drives", driveId, null, null, request);
    }

    public void logStatusChanged(Long userId, String tableName, Long recordId, String oldStatus, String newStatus, HttpServletRequest request) {
        logAction(userId, "STATUS_CHANGED", tableName, recordId, oldStatus, newStatus, request);
    }

    public void logDocumentUploaded(Long userId, Long documentId, HttpServletRequest request) {
        logAction(userId, "DOCUMENT_UPLOADED", "documents", documentId, null, null, request);
    }
}