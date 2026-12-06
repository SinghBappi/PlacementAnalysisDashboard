package com.nlogistic.dao.impl;

import com.nlogistic.dao.PasswordResetTokenDAO;
import com.nlogistic.db_config.GetConnection;
import com.nlogistic.model.PasswordResetToken;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;

public class PasswordResetTokenDAOImpl implements PasswordResetTokenDAO {
    private static final String FIND_VALID_TOKEN = """
        SELECT token_id, user_id, token, expires_at, used_at, created_at
        FROM password_reset_tokens
        WHERE token = ? AND used_at IS NULL
        """;
    private static final String CREATE_TOKEN = """
        INSERT INTO password_reset_tokens (user_id, token, expires_at)
        VALUES (?, ?, ?)
        """;
    private static final String MARK_USED = """
        UPDATE password_reset_tokens SET used_at = NOW() WHERE token_id = ?
        """;
    private static final String DELETE_EXPIRED = """
        DELETE FROM password_reset_tokens WHERE expires_at <= NOW()
        """;

    @Override
    public Optional<PasswordResetToken> findValidToken(String token) {
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_VALID_TOKEN)) {
            ps.setString(1, token);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    PasswordResetToken resetToken = mapRow(rs);
                    if (resetToken.getExpiresAt() != null && resetToken.getExpiresAt().isAfter(LocalDateTime.now())) {
                        return Optional.of(resetToken);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding valid reset token", e);
        }
        return Optional.empty();
    }

    @Override
    public Long createToken(PasswordResetToken token) {
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(CREATE_TOKEN, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, token.getUserId());
            ps.setString(2, token.getToken());
            ps.setTimestamp(3, Timestamp.valueOf(token.getExpiresAt()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error creating password reset token for user: " + token.getUserId(), e);
        }
        throw new RuntimeException("Failed to create reset token, no ID generated");
    }

    @Override
    public boolean markUsed(Long tokenId) {
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(MARK_USED)) {
            ps.setLong(1, tokenId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error marking reset token as used: " + tokenId, e);
        }
    }

    @Override
    public int deleteExpiredTokens() {
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_EXPIRED)) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting expired reset tokens", e);
        }
    }

    private PasswordResetToken mapRow(ResultSet rs) throws SQLException {
        PasswordResetToken token = new PasswordResetToken();
        token.setTokenId(rs.getLong("token_id"));
        token.setUserId(rs.getLong("user_id"));
        token.setToken(rs.getString("token"));
        token.setExpiresAt(rs.getTimestamp("expires_at").toLocalDateTime());
        Timestamp usedTs = rs.getTimestamp("used_at");
        if (usedTs != null) {
            token.setUsedAt(usedTs.toLocalDateTime());
        }
        token.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return token;
    }
}
