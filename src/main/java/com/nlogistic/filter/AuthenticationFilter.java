package com.nlogistic.filter;

import com.nlogistic.model.User;
import com.nlogistic.service.SessionService;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter(filterName = "AuthenticationFilter", urlPatterns = {"/app/*"})
public class AuthenticationFilter implements Filter {
    private final SessionService sessionService = new SessionService();

    private static final String[] PUBLIC_PATHS = {
        "/auth/login",
        "/auth/logout",
        "/auth/register",
        "/auth/forgot-password",
        "/auth/reset-password",
        "/auth/access-denied",
        "/hr/register",
        "/hr/",
        "/assets/"
    };

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String requestURI = req.getRequestURI();
        String contextPath = req.getContextPath();
        String path = requestURI.substring(contextPath.length());

        if (isPublicPath(path)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession httpSession = req.getSession(false);
        if (httpSession == null) {
            redirectToLogin(req, resp);
            return;
        }

        User user = (User) httpSession.getAttribute("user");
        String sessionToken = (String) httpSession.getAttribute("sessionToken");

        if (user == null || sessionToken == null) {
            redirectToLogin(req, resp);
            return;
        }

        java.util.Optional<com.nlogistic.model.UserSession> sessionOpt = sessionService.validateSession(sessionToken);
        if (sessionOpt.isEmpty()) {
            httpSession.invalidate();
            redirectToLogin(req, resp);
            return;
        }

        if (!sessionOpt.get().getUserId().equals(user.getUserId())) {
            httpSession.invalidate();
            redirectToLogin(req, resp);
            return;
        }

        sessionService.refreshSession(sessionToken);
        chain.doFilter(request, response);
    }

    private boolean isPublicPath(String path) {
        for (String publicPath : PUBLIC_PATHS) {
            if (path.startsWith(publicPath)) {
                return true;
            }
        }
        return false;
    }

    private void redirectToLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String loginUrl = req.getContextPath() + "/auth/login";
        resp.sendRedirect(loginUrl);
    }
}
