package com.nlogistic.service;

import com.nlogistic.dao.UserDAO;
import com.nlogistic.dao.impl.UserDAOImpl;
import com.nlogistic.model.User;
import com.nlogistic.util.BCryptUtil;
import java.util.Optional;

public class AuthenticationService {
    private final UserDAO userDAO;

    public AuthenticationService() {
        this.userDAO = new UserDAOImpl();
    }

    public AuthenticationService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public Optional<User> authenticate(String email, String password) {
        if (email == null || password == null) {
            return Optional.empty();
        }

        Optional<User> userOpt = userDAO.findByEmail(email.trim().toLowerCase());
        if (userOpt.isEmpty()) {
            return Optional.empty();
        }

        User user = userOpt.get();
        if (!user.isActive()) {
            return Optional.empty();
        }

        if (!BCryptUtil.verifyPassword(password, user.getPasswordHash())) {
            return Optional.empty();
        }

        return Optional.of(user);
    }

    public boolean validateCredentials(String email, String password) {
        return authenticate(email, password).isPresent();
    }

    public Optional<User> findUserByEmail(String email) {
        return userDAO.findByEmail(email);
    }

    public Optional<User> findUserById(Long userId) {
        return userDAO.findById(userId);
    }

    public boolean isAccountActive(User user) {
        return user != null && user.isActive();
    }
}
