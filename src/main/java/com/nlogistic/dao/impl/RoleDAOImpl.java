package com.nlogistic.dao.impl;

import com.nlogistic.dao.RoleDAO;
import com.nlogistic.db_config.GetConnection;
import com.nlogistic.model.Role;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RoleDAOImpl implements RoleDAO {
    private static final String FIND_BY_ID = "SELECT role_id, role_name, description FROM roles WHERE role_id = ?";
    private static final String FIND_BY_NAME = "SELECT role_id, role_name, description FROM roles WHERE role_name = ?";
    private static final String FIND_ALL = "SELECT role_id, role_name, description FROM roles ORDER BY role_id";

    @Override
    public Optional<Role> findById(Integer roleId) {
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_ID)) {
            ps.setInt(1, roleId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding role by id: " + roleId, e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Role> findByName(String roleName) {
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_NAME)) {
            ps.setString(1, roleName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding role by name: " + roleName, e);
        }
        return Optional.empty();
    }

    @Override
    public List<Role> findAll() {
        List<Role> roles = new ArrayList<>();
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                roles.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding all roles", e);
        }
        return roles;
    }

    private Role mapRow(ResultSet rs) throws SQLException {
        Role role = new Role();
        role.setRoleId(rs.getInt("role_id"));
        role.setRoleName(rs.getString("role_name"));
        role.setDescription(rs.getString("description"));
        return role;
    }
}
