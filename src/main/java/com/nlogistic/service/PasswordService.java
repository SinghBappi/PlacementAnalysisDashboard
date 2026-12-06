package com.nlogistic.service;

import com.nlogistic.dao.PasswordResetTokenDAO;
import com.nlogistic.dao.UserDAO;
import com.nlogistic.dao.impl.PasswordResetTokenDAOImpl;
import com.nlogistic.dao.impl.UserDAOImpl;
import com.nlogistic.model.PasswordResetToken;
import com.nlogistic.model.User;
import com.nlogistic.util.BCryptUtil;
import com.nlogistic.util.SessionTokenUtil;
import java.time.LocalDateTime;
import java.util.Optional;

public class PasswordService {
    private static final int TOKEN_EXPIRY_HOURS = 1;

    private final UserDAO userDAO;
    private final PasswordResetTokenDAO tokenDAO;

    public PasswordService() {
        this.userDAO = new UserDAOImpl();
        this.tokenDAO = new PasswordResetTokenDAOImpl();
    }

    public PasswordService(UserDAO userDAO, PasswordResetTokenDAO tokenDAO) {
        this.userDAO = userDAO;
        this.tokenDAO = tokenDAO;
    }

    public String generateResetToken(String email) {
        Optional<User> userOpt = userDAO.findByEmail(email);
        if (userOpt.isEmpty()) {
            return null;
        }

        User user = userOpt.get();
        if (!user.isActive()) {
            return null;
        }

        String token = SessionTokenUtil.generateResetToken();
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(TOKEN_EXPIRY_HOURS);

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUserId(user.getUserId());
        resetToken.setToken(token);
        resetToken.setExpiresAt(expiresAt);

        tokenDAO.createToken(resetToken);
        return token;
    }

    public boolean validateResetToken(String token) {
        return tokenDAO.findValidToken(token).isPresent();
    }

    public Optional<User> getUserByResetToken(String token) {
        Optional<PasswordResetToken> tokenOpt = tokenDAO.findValidToken(token);
        if (tokenOpt.isEmpty()) {
            return Optional.empty();
        }
        return userDAO.findById(tokenOpt.get().getUserId());
    }

    public boolean resetPassword(String token, String newPassword) {
        Optional<PasswordResetToken> tokenOpt = tokenDAO.findValidToken(token);
        if (tokenOpt.isEmpty()) {
            return false;
        }

        PasswordResetToken resetToken = tokenOpt.get();
        Optional<User> userOpt = userDAO.findById(resetToken.getUserId());
        if (userOpt.isEmpty()) {
            return false;
        }

        String passwordHash = BCryptUtil.hashPassword(newPassword);
        boolean updated = userDAO.updatePassword(resetToken.getUserId(), passwordHash);
        if (updated) {
            tokenDAO.markUsed(resetToken.getTokenId());
        }
        return updated;
    }

    public boolean changePassword(Long userId, String currentPassword, String newPassword) {
        Optional<User> userOpt = userDAO.findById(userId);
        if (userOpt.isEmpty()) {
            return false;
        }

        User user = userOpt.get();
        if (!BCryptUtil.verifyPassword(currentPassword, user.getPasswordHash())) {
            return false;
        }

        String passwordHash = BCryptUtil.hashPassword(newPassword);
        return userDAO.updatePassword(userId, passwordHash);
    }

    public int cleanupExpiredTokens() {
        return tokenDAO.deleteExpiredTokens();
    }
}
