package com.nlogistic.controller.auth;

import com.nlogistic.model.User;
import com.nlogistic.service.AuthenticationService;
import com.nlogistic.service.AuthorizationService;
import com.nlogistic.service.AuditService;
import com.nlogistic.service.SessionService;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class LoginAction extends HttpServlet {
    private final AuthenticationService authService = new AuthenticationService();
    private final SessionService sessionService = new SessionService();
    private final AuthorizationService authzService = new AuthorizationService();
    private final AuditService auditService = new AuditService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");
            resp.sendRedirect(req.getContextPath() + authzService.getDashboardUrl(user));
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");

        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            req.setAttribute("error", "Email and password are required");
            req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
            return;
        }

        java.util.Optional<User> userOpt = authService.authenticate(email.trim(), password);
        if (userOpt.isEmpty()) {
            auditService.logLoginFailed(email, req);
            req.setAttribute("error", "Invalid email or password");
            req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
            return;
        }

        User user = userOpt.get();
        String sessionToken = sessionService.createAuthenticatedSession(user, req);

        HttpSession httpSession = req.getSession(true);
        if (authzService.isStudent(user)) {
            new com.nlogistic.dao.impl.StudentDAOImpl().findByUserId(user.getUserId())
                    .ifPresent(p -> user.setProfilePhotoUrl(p.getPhotoUrl()));
        }
        httpSession.setAttribute("user", user);
        httpSession.setAttribute("sessionToken", sessionToken);
        httpSession.setMaxInactiveInterval(30 * 60);

        auditService.logLoginSuccess(user.getUserId(), req);

        String redirectUrl = req.getContextPath() + authzService.getDashboardUrl(user);
        resp.sendRedirect(redirectUrl);
    }
}
