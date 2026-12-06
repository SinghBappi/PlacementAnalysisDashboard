package com.nlogistic.dao.impl;

import com.nlogistic.dao.AuditLogDAO;
import com.nlogistic.db_config.GetConnection;
import com.nlogistic.model.AuditLog;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AuditLogDAOImpl implements AuditLogDAO {
    private static final String INSERT_AUDIT =
        "INSERT INTO audit_logs (user_id, action, table_name, record_id, old_value, new_value, ip_address) " +
        "VALUES (?, ?, ?, ?, CAST(? AS JSON), CAST(? AS JSON), ?)";

    private static final String FIND_BY_USER =
        "SELECT audit_id, user_id, action, table_name, record_id, old_value, new_value, ip_address, created_at " +
        "FROM audit_logs WHERE user_id = ? ORDER BY created_at DESC LIMIT ?";

    private static final String FIND_BY_ACTION =
        "SELECT audit_id, user_id, action, table_name, record_id, old_value, new_value, ip_address, created_at " +
        "FROM audit_logs WHERE action = ? ORDER BY created_at DESC LIMIT ?";

    private static final String FIND_BY_TABLE_RECORD =
        "SELECT audit_id, user_id, action, table_name, record_id, old_value, new_value, ip_address, created_at " +
        "FROM audit_logs WHERE table_name = ? AND record_id = ? ORDER BY created_at DESC LIMIT ?";

    @Override
    public Long insertAuditLog(AuditLog auditLog) {
        try (Connection conn = GetConnection.getConnection()) {
            return insertAuditLog(auditLog, conn);
        } catch (SQLException e) {
            throw new RuntimeException("Error inserting audit log", e);
        }
    }

    @Override
    public Long insertAuditLog(AuditLog auditLog, Connection conn) {
        try (PreparedStatement ps = conn.prepareStatement(INSERT_AUDIT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, auditLog.getUserId());
            ps.setString(2, auditLog.getAction());
            ps.setString(3, auditLog.getTableName());
            if (auditLog.getRecordId() != null) {
                ps.setLong(4, auditLog.getRecordId());
            } else {
                ps.setNull(4, Types.BIGINT);
            }
            // JSON columns: pass valid JSON string or NULL
            if (auditLog.getOldValue() != null) {
                ps.setString(5, auditLog.getOldValue());
            } else {
                ps.setNull(5, Types.VARCHAR);
            }
            if (auditLog.getNewValue() != null) {
                ps.setString(6, auditLog.getNewValue());
            } else {
                ps.setNull(6, Types.VARCHAR);
            }
            ps.setString(7, auditLog.getIpAddress());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error inserting audit log with connection", e);
        }
        throw new RuntimeException("Failed to insert audit log, no ID generated");
    }

    @Override
    public List<AuditLog> findByUserId(Long userId, int limit) {
        List<AuditLog> logs = new ArrayList<>();
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_USER)) {
            ps.setLong(1, userId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    logs.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding audit logs for user: " + userId, e);
        }
        return logs;
    }

    @Override
    public List<AuditLog> findByAction(String action, int limit) {
        List<AuditLog> logs = new ArrayList<>();
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_ACTION)) {
            ps.setString(1, action);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    logs.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding audit logs by action: " + action, e);
        }
        return logs;
    }

    @Override
    public List<AuditLog> findByTableAndRecord(String tableName, Long recordId, int limit) {
        List<AuditLog> logs = new ArrayList<>();
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_TABLE_RECORD)) {
            ps.setString(1, tableName);
            ps.setLong(2, recordId);
            ps.setInt(3, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    logs.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding audit logs for table: " + tableName + " record: " + recordId, e);
        }
        return logs;
    }

    private AuditLog mapRow(ResultSet rs) throws SQLException {
        AuditLog log = new AuditLog();
        log.setAuditId(rs.getLong("audit_id"));
        log.setUserId(rs.getLong("user_id"));
        log.setAction(rs.getString("action"));
        log.setTableName(rs.getString("table_name"));
        long recordId = rs.getLong("record_id");
        if (!rs.wasNull()) {
            log.setRecordId(recordId);
        }
        log.setOldValue(rs.getString("old_value"));
        log.setNewValue(rs.getString("new_value"));
        log.setIpAddress(rs.getString("ip_address"));
        log.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return log;
    }
}