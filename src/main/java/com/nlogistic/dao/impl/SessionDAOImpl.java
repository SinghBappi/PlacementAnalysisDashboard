package com.nlogistic.dao.impl;

import com.nlogistic.dao.SessionDAO;
import com.nlogistic.db_config.GetConnection;
import com.nlogistic.model.UserSession;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SessionDAOImpl implements SessionDAO {
    private static final String FIND_VALID_SESSION = """
        SELECT session_id, user_id, session_token, ip_address, user_agent, created_at, expires_at, logout_at
        FROM user_sessions
        WHERE session_token = ? AND logout_at IS NULL
        """;
    private static final String CREATE_SESSION = """
        INSERT INTO user_sessions (user_id, session_token, ip_address, user_agent, expires_at)
        VALUES (?, ?, ?, ?, ?)
        """;
    private static final String UPDATE_LOGOUT = """
        UPDATE user_sessions SET logout_at = ? WHERE session_token = ?
        """;
    private static final String DELETE_EXPIRED = """
        DELETE FROM user_sessions WHERE expires_at <= NOW()
        """;
    private static final String INVALIDATE_USER_SESSIONS = """
        UPDATE user_sessions SET logout_at = NOW() WHERE user_id = ? AND logout_at IS NULL
        """;
    private static final String FIND_BY_USER_ID = """
        SELECT session_id, user_id, session_token, ip_address, user_agent, created_at, expires_at, logout_at
        FROM user_sessions
        WHERE user_id = ?
        ORDER BY created_at DESC
        """;

    @Override
    public Optional<UserSession> findValidSession(String sessionToken) {
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_VALID_SESSION)) {
            ps.setString(1, sessionToken);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    UserSession session = mapRow(rs);
                    if (session.getExpiresAt() != null && session.getExpiresAt().isAfter(LocalDateTime.now())) {
                        return Optional.of(session);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding valid session", e);
        }
        return Optional.empty();
    }

    @Override
    public Long createSession(UserSession session) {
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(CREATE_SESSION, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, session.getUserId());
            ps.setString(2, session.getSessionToken());
            ps.setString(3, session.getIpAddress());
            ps.setString(4, session.getUserAgent());
            ps.setTimestamp(5, Timestamp.valueOf(session.getExpiresAt()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error creating session for user: " + session.getUserId(), e);
        }
        throw new RuntimeException("Failed to create session, no ID generated");
    }

    @Override
    public boolean updateLogout(String sessionToken, LocalDateTime logoutAt) {
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_LOGOUT)) {
            ps.setTimestamp(1, Timestamp.valueOf(logoutAt));
            ps.setString(2, sessionToken);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating logout for session: " + sessionToken, e);
        }
    }

    @Override
    public int deleteExpiredSessions() {
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_EXPIRED)) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting expired sessions", e);
        }
    }

    @Override
    public boolean invalidateUserSessions(Long userId) {
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INVALIDATE_USER_SESSIONS)) {
            ps.setLong(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error invalidating sessions for user: " + userId, e);
        }
    }

    @Override
    public List<UserSession> findByUserId(Long userId) {
        List<UserSession> sessions = new ArrayList<>();
        try (Connection conn = GetConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_USER_ID)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sessions.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding sessions for user: " + userId, e);
        }
        return sessions;
    }

    private UserSession mapRow(ResultSet rs) throws SQLException {
        UserSession session = new UserSession();
        session.setSessionId(rs.getLong("session_id"));
        session.setUserId(rs.getLong("user_id"));
        session.setSessionToken(rs.getString("session_token"));
        session.setIpAddress(rs.getString("ip_address"));
        session.setUserAgent(rs.getString("user_agent"));
        session.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        session.setExpiresAt(rs.getTimestamp("expires_at").toLocalDateTime());
        Timestamp logoutTs = rs.getTimestamp("logout_at");
        if (logoutTs != null) {
            session.setLogoutAt(logoutTs.toLocalDateTime());
        }
        return session;
    }
}
