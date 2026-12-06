package com.nlogistic.service;

import com.nlogistic.dao.SessionDAO;
import com.nlogistic.dao.impl.SessionDAOImpl;
import com.nlogistic.model.User;
import com.nlogistic.model.UserSession;
import com.nlogistic.util.SecurityUtil;
import com.nlogistic.util.SessionTokenUtil;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.Optional;

public class SessionService {
    private static final int SESSION_TIMEOUT_MINUTES = 30;

    private final SessionDAO sessionDAO;

    public SessionService() {
        this.sessionDAO = new SessionDAOImpl();
    }

    public SessionService(SessionDAO sessionDAO) {
        this.sessionDAO = sessionDAO;
    }

    public String createAuthenticatedSession(User user, HttpServletRequest request) {
        String sessionToken = SessionTokenUtil.generateToken();
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(SESSION_TIMEOUT_MINUTES);

        UserSession session = new UserSession();
        session.setUserId(user.getUserId());
        session.setSessionToken(sessionToken);
        session.setIpAddress(SecurityUtil.getClientIp(request));
        session.setUserAgent(request.getHeader("User-Agent"));
        session.setCreatedAt(LocalDateTime.now());
        session.setExpiresAt(expiresAt);

        sessionDAO.createSession(session);
        return sessionToken;
    }

    public Optional<UserSession> validateSession(String sessionToken) {
        if (sessionToken == null || sessionToken.isEmpty()) {
            return Optional.empty();
        }
        return sessionDAO.findValidSession(sessionToken);
    }

    public boolean refreshSession(String sessionToken) {
        Optional<UserSession> sessionOpt = sessionDAO.findValidSession(sessionToken);
        if (sessionOpt.isEmpty()) {
            return false;
        }

        UserSession session = sessionOpt.get();
        LocalDateTime newExpiresAt = LocalDateTime.now().plusMinutes(SESSION_TIMEOUT_MINUTES);

        try (java.sql.Connection conn = com.nlogistic.db_config.GetConnection.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(
                 "UPDATE user_sessions SET expires_at = ? WHERE session_token = ?")) {
            ps.setTimestamp(1, java.sql.Timestamp.valueOf(newExpiresAt));
            ps.setString(2, sessionToken);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            throw new RuntimeException("Error refreshing session", e);
        }
    }

    public boolean invalidateSession(String sessionToken) {
        if (sessionToken == null || sessionToken.isEmpty()) {
            return false;
        }
        return sessionDAO.updateLogout(sessionToken, LocalDateTime.now());
    }

    public boolean invalidateAllUserSessions(Long userId) {
        return sessionDAO.invalidateUserSessions(userId);
    }

    public int cleanupExpiredSessions() {
        return sessionDAO.deleteExpiredSessions();
    }

    public boolean isSessionExpired(UserSession session) {
        return session == null || session.isExpired();
    }
}
