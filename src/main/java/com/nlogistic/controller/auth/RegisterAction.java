package com.nlogistic.controller.auth;

import com.nlogistic.dao.RoleDAO;
import com.nlogistic.dao.UserDAO;
import com.nlogistic.dao.impl.RoleDAOImpl;
import com.nlogistic.dao.impl.UserDAOImpl;
import com.nlogistic.model.Role;
import com.nlogistic.model.User;
import com.nlogistic.service.AuditService;
import com.nlogistic.util.BCryptUtil;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;

public class RegisterAction extends HttpServlet {
    private final UserDAO userDAO = new UserDAOImpl();
    private final RoleDAO roleDAO = new RoleDAOImpl();
    private final AuditService auditService = new AuditService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String fullName = req.getParameter("fullName");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");
        String phone = req.getParameter("phone");

        if (fullName == null || fullName.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || password == null || password.isEmpty()
                || confirmPassword == null || confirmPassword.isEmpty()) {
            req.setAttribute("error", "All required fields must be filled");
            req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
            return;
        }

        if (!password.equals(confirmPassword)) {
            req.setAttribute("error", "Passwords do not match");
            req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
            return;
        }

        if (password.length() < 8) {
            req.setAttribute("error", "Password must be at least 8 characters");
            req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
            return;
        }

        Optional<User> existing = userDAO.findByEmail(email.trim().toLowerCase());
        if (existing.isPresent()) {
            req.setAttribute("error", "Email already registered");
            req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
            return;
        }

        Optional<Role> studentRole = roleDAO.findByName("STUDENT");
        if (studentRole.isEmpty()) {
            req.setAttribute("error", "System configuration error: STUDENT role not found");
            req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
            return;
        }

        User user = new User();
        user.setRoleId(studentRole.get().getRoleId());
        user.setFullName(fullName.trim());
        user.setEmail(email.trim().toLowerCase());
        user.setPasswordHash(BCryptUtil.hashPassword(password));
        user.setPhone(phone != null ? phone.trim() : null);
        user.setStatus("ACTIVE");
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        Long userId = userDAO.createUser(user);
        auditService.logAction(userId, "REGISTER", "users", userId, null, "New user registered", req);

        req.setAttribute("success", "Registration successful. Please login.");
        req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
    }
}
