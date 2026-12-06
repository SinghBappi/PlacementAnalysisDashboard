package com.nlogistic.filter;

import com.nlogistic.model.User;
import com.nlogistic.service.AuthorizationService;
import com.nlogistic.service.AuditService;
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
import java.util.HashMap;
import java.util.Map;

@WebFilter(filterName = "AuthorizationFilter", urlPatterns = {"/app/*"})
public class AuthorizationFilter implements Filter {
    private final AuthorizationService authzService = new AuthorizationService();
    private final AuditService auditService = new AuditService();

    private static final Map<String, String[]> PATH_PERMISSIONS = new HashMap<>();

    static {
        PATH_PERMISSIONS.put("/app/student/", new String[]{"VIEW_PROFILE", "APPLY_DRIVE", "VIEW_APPLICATIONS", "UPLOAD_DOCUMENTS", "VIEW_DOCUMENTS", "VIEW_ANALYTICS"});
        PATH_PERMISSIONS.put("/app/executive/", new String[]{"MANAGE_USERS", "MANAGE_COMPANIES", "MANAGE_DRIVES", "MANAGE_NOTICES", "MANAGE_INTERVIEWS", "VIEW_ANALYTICS", "GENERATE_REPORTS", "MANAGE_TRAINING", "UPLOAD_DOCUMENTS", "VIEW_DOCUMENTS"});
        PATH_PERMISSIONS.put("/app/coordinator/", new String[]{"MANAGE_DRIVES", "MANAGE_NOTICES", "APPROVE_NOTICES", "MANAGE_INTERVIEWS", "VIEW_ANALYTICS", "GENERATE_REPORTS", "VIEW_DOCUMENTS"});
        PATH_PERMISSIONS.put("/app/committee/", new String[]{"MANAGE_TRAINING", "MANAGE_INTERVIEWS", "VIEW_DOCUMENTS"});
        PATH_PERMISSIONS.put("/app/hod/", new String[]{"VIEW_ANALYTICS", "GENERATE_REPORTS", "VIEW_DOCUMENTS", "VIEW_AUDIT_LOGS"});
        PATH_PERMISSIONS.put("/app/consultant/", new String[]{"MANAGE_COMPANIES", "MANAGE_DRIVES", "MANAGE_INTERVIEWS", "VIEW_DOCUMENTS"});
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession httpSession = req.getSession(false);
        if (httpSession == null) {
            chain.doFilter(request, response);
            return;
        }

        User user = (User) httpSession.getAttribute("user");
        if (user == null) {
            chain.doFilter(request, response);
            return;
        }

        String requestURI = req.getRequestURI();
        String contextPath = req.getContextPath();
        String path = requestURI.substring(contextPath.length());

        String[] requiredPermissions = getRequiredPermissions(path);
        boolean roleAuthorized = isRoleAuthorizedForPath(path, user);
        
        if (!roleAuthorized) {
            auditService.logAccessDenied(user.getUserId(), path, req);
            resp.sendRedirect(req.getContextPath() + "/auth/access-denied");
            return;
        }

        if (requiredPermissions != null && requiredPermissions.length > 0) {
            boolean authorized = authzService.canAccess(user, requiredPermissions);
            if (!authorized) {
                auditService.logAccessDenied(user.getUserId(), path, req);
                resp.sendRedirect(req.getContextPath() + "/auth/access-denied");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    private boolean isRoleAuthorizedForPath(String path, User user) {
        if (path.startsWith("/app/student/")) {
            return authzService.isStudent(user);
        } else if (path.startsWith("/app/executive/")) {
            return authzService.isPlacementExecutive(user);
        } else if (path.startsWith("/app/coordinator/")) {
            return authzService.isPlacementCoordinator(user);
        } else if (path.startsWith("/app/committee/")) {
            return authzService.isCommitteeMember(user);
        } else if (path.startsWith("/app/hod/")) {
            return authzService.isHod(user);
        } else if (path.startsWith("/app/consultant/")) {
            return authzService.isConsultant(user);
        }
        return true;
    }

    private String[] getRequiredPermissions(String path) {
        for (Map.Entry<String, String[]> entry : PATH_PERMISSIONS.entrySet()) {
            if (path.startsWith(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }
}
