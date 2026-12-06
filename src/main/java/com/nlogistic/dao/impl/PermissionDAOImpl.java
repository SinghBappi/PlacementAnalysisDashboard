package com.nlogistic.dao.impl;

import com.nlogistic.dao.PermissionDAO;
import com.nlogistic.db_config.GetConnection;
import com.nlogistic.model.Permission;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PermissionDAOImpl implements PermissionDAO {
    private static final String FIND_ALL = "SELECT permission_id, permission_name, description FROM permissions ORDER BY permission_id";
    private static final String FIND_BY_ROLE = """
        SELECT p.permission_id, p.permission_name, p.description
        FROM permissions p
        JOIN role_permissions rp ON p.permission_id = rp.permission_id
        WHERE rp.role_id = ?
        ORDER BY p.permission_id
        """;
    private static final String CHECK_PERMISSION = """
        SELECT 1 FROM role_permissions rp
        JOIN permissions p ON rp.permission_id = p.permission_id
        WHERE rp.role_id = ? AND p.permission_name = ?
        """;

    @Override
    public List<Permission> findAll() {
        List<Permission> permissions = new ArrayList<>();
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                permissions.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding all permissions", e);
        }
        return permissions;
    }

    @Override
    public List<Permission> getPermissionsByRoleId(Integer roleId) {
        List<Permission> permissions = new ArrayList<>();
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_ROLE)) {
            ps.setInt(1, roleId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    permissions.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding permissions for role: " + roleId, e);
        }
        return permissions;
    }

    @Override
    public Set<String> getPermissionNamesByRoleId(Integer roleId) {
        Set<String> permissions = new HashSet<>();
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_ROLE)) {
            ps.setInt(1, roleId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    permissions.add(rs.getString("permission_name"));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding permission names for role: " + roleId, e);
        }
        return permissions;
    }

    @Override
    public boolean hasPermission(Integer roleId, String permissionName) {
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(CHECK_PERMISSION)) {
            ps.setInt(1, roleId);
            ps.setString(2, permissionName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error checking permission: " + permissionName + " for role: " + roleId, e);
        }
    }

    private Permission mapRow(ResultSet rs) throws SQLException {
        Permission permission = new Permission();
        permission.setPermissionId(rs.getInt("permission_id"));
        permission.setPermissionName(rs.getString("permission_name"));
        permission.setDescription(rs.getString("description"));
        return permission;
    }
}
