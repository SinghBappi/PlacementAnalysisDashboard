package com.nlogistic.controller.auth;

import com.nlogistic.model.User;
import com.nlogistic.service.AuditService;
import com.nlogistic.service.SessionService;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class LogoutAction extends HttpServlet {
    private final SessionService sessionService = new SessionService();
    private final AuditService auditService = new AuditService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doPost(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession httpSession = req.getSession(false);
        if (httpSession != null) {
            User user = (User) httpSession.getAttribute("user");
            String sessionToken = (String) httpSession.getAttribute("sessionToken");

            if (user != null) {
                auditService.logLogout(user.getUserId(), req);
                if (sessionToken != null) {
                    sessionService.invalidateSession(sessionToken);
                }
            }
            httpSession.invalidate();
        }
        resp.sendRedirect(req.getContextPath() + "/auth/login");
    }
}
