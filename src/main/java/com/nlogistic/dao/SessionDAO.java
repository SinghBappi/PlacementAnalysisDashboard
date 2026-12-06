package com.nlogistic.dao;

import com.nlogistic.model.UserSession;
import java.util.List;
import java.util.Optional;

public interface SessionDAO {
    Optional<UserSession> findValidSession(String sessionToken);
    Long createSession(UserSession session);
    boolean updateLogout(String sessionToken, java.time.LocalDateTime logoutAt);
    int deleteExpiredSessions();
    boolean invalidateUserSessions(Long userId);
    List<UserSession> findByUserId(Long userId);
}
