package com.nlogistic.controller.dashboard;

import com.nlogistic.model.StudentApplication;
import com.nlogistic.model.StudentProfile;
import com.nlogistic.model.User;
import com.nlogistic.service.AuthorizationService;
import com.nlogistic.service.StudentProfileService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class StudentDashboardAction extends HttpServlet {

    private final StudentProfileService profileService = new StudentProfileService();
    private final AuthorizationService authzService = new AuthorizationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        if (!authzService.isStudent(user)) {
            resp.sendRedirect(req.getContextPath() + "/auth/access-denied");
            return;
        }

        Optional<StudentProfile> spOpt = profileService.getStudentProfileByUserId(user.getUserId());
        if (spOpt.isPresent()) {
            StudentProfile profile = spOpt.get();
            if (user != null) {
                user.setProfilePhotoUrl(profile.getPhotoUrl());
                session.setAttribute("user", user);
            }
            List<StudentApplication> recentApps = profileService.getApplicationHistory(profile.getStudentId(), "ALL", null, "newest");
            if (recentApps.size() > 5) {
                recentApps = recentApps.subList(0, 5);
            }
            req.setAttribute("studentProfile", profile);
            req.setAttribute("recentApplications", recentApps);
        }

        req.setAttribute("user", user);
        req.setAttribute("activeNav", "dashboard");
        req.getRequestDispatcher("/WEB-INF/views/student/dashboard.jsp").forward(req, resp);
    }
}
