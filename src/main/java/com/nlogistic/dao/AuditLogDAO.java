package com.nlogistic.dao;

import com.nlogistic.model.AuditLog;
import java.sql.Connection;
import java.util.List;

public interface AuditLogDAO {
    Long insertAuditLog(AuditLog auditLog);
    Long insertAuditLog(AuditLog auditLog, Connection conn);
    List<AuditLog> findByUserId(Long userId, int limit);
    List<AuditLog> findByAction(String action, int limit);
    List<AuditLog> findByTableAndRecord(String tableName, Long recordId, int limit);
}
