package com.nlogistic.controller.auth;

import com.nlogistic.service.AuditService;
import com.nlogistic.service.PasswordService;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class ForgotPasswordAction extends HttpServlet {
    private final PasswordService passwordService = new PasswordService();
    private final AuditService auditService = new AuditService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email");

        if (email == null || email.trim().isEmpty()) {
            req.setAttribute("error", "Email is required");
            req.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp").forward(req, resp);
            return;
        }

        String token = passwordService.generateResetToken(email.trim().toLowerCase());

        if (token != null) {
            String resetUrl = req.getRequestURL().toString().replace("forgot-password", "reset-password") + "?token=" + token;
            req.setAttribute("resetLink", resetUrl);
            req.setAttribute("success", "Password reset link has been generated. Check the link below (in production, this would be emailed).");
            auditService.logAction(0L, "PASSWORD_RESET_REQUESTED", "users", 0L, "email: " + email, null, req);
        } else {
            req.setAttribute("success", "If the email exists, a reset link has been sent.");
        }

        req.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp").forward(req, resp);
    }
}
