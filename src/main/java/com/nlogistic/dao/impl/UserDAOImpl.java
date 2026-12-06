package com.nlogistic.dao.impl;

import com.nlogistic.dao.UserDAO;
import com.nlogistic.db_config.GetConnection;
import com.nlogistic.model.User;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDAOImpl implements UserDAO {
    private static final String FIND_BY_EMAIL = "SELECT u.user_id, u.role_id, r.role_name, u.full_name, u.email, u.password_hash, u.phone, u.status, u.created_at, u.updated_at FROM users u LEFT JOIN roles r ON u.role_id = r.role_id WHERE u.email = ?";
    private static final String FIND_BY_ID = "SELECT u.user_id, u.role_id, r.role_name, u.full_name, u.email, u.password_hash, u.phone, u.status, u.created_at, u.updated_at FROM users u LEFT JOIN roles r ON u.role_id = r.role_id WHERE u.user_id = ?";
    private static final String CREATE_USER = "INSERT INTO users (role_id, full_name, email, password_hash, phone, status) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String UPDATE_USER = "UPDATE users SET full_name = ?, phone = ?, status = ?, updated_at = CURRENT_TIMESTAMP WHERE user_id = ?";
    private static final String UPDATE_PASSWORD = "UPDATE users SET password_hash = ?, updated_at = CURRENT_TIMESTAMP WHERE user_id = ?";
    private static final String UPDATE_STATUS = "UPDATE users SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE user_id = ?";
    private static final String FIND_ALL = "SELECT u.user_id, u.role_id, r.role_name, u.full_name, u.email, u.password_hash, u.phone, u.status, u.created_at, u.updated_at FROM users u LEFT JOIN roles r ON u.role_id = r.role_id ORDER BY u.created_at DESC";
    private static final String FIND_BY_ROLE = "SELECT u.user_id, u.role_id, r.role_name, u.full_name, u.email, u.password_hash, u.phone, u.status, u.created_at, u.updated_at FROM users u LEFT JOIN roles r ON u.role_id = r.role_id WHERE u.role_id = ? ORDER BY u.created_at DESC";

    @Override
    public Optional<User> findByEmail(String email) {
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_EMAIL)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding user by email: " + email, e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<User> findById(Long userId) {
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_ID)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding user by id: " + userId, e);
        }
        return Optional.empty();
    }

    @Override
    public Long createUser(User user) {
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(CREATE_USER, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, user.getRoleId());
            ps.setString(2, user.getFullName());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPasswordHash());
            ps.setString(5, user.getPhone());
            ps.setString(6, user.getStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error creating user: " + user.getEmail(), e);
        }
        throw new RuntimeException("Failed to create user, no ID generated");
    }

    @Override
    public boolean updateUser(User user) {
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_USER)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getPhone());
            ps.setString(3, user.getStatus());
            ps.setLong(4, user.getUserId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating user: " + user.getUserId(), e);
        }
    }

    @Override
    public boolean updatePassword(Long userId, String passwordHash) {
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_PASSWORD)) {
            ps.setString(1, passwordHash);
            ps.setLong(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating password for user: " + userId, e);
        }
    }

    @Override
    public boolean updateStatus(Long userId, String status) {
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_STATUS)) {
            ps.setString(1, status);
            ps.setLong(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating status for user: " + userId, e);
        }
    }

    @Override
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                users.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding all users", e);
        }
        return users;
    }

    @Override
    public List<User> findByRoleId(Integer roleId) {
        List<User> users = new ArrayList<>();
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_ROLE)) {
            ps.setInt(1, roleId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding users by role: " + roleId, e);
        }
        return users;
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getLong("user_id"));
        user.setRoleId(rs.getInt("role_id"));
        try {
            user.setRoleName(rs.getString("role_name"));
        } catch (SQLException ignored) {}
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setPhone(rs.getString("phone"));
        user.setStatus(rs.getString("status"));
        Timestamp createdTs = rs.getTimestamp("created_at");
        user.setCreatedAt(createdTs != null ? createdTs.toLocalDateTime() : null);
        Timestamp updatedTs = rs.getTimestamp("updated_at");
        user.setUpdatedAt(updatedTs != null ? updatedTs.toLocalDateTime() : null);
        return user;
    }
}
