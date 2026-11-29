package com.nlogistic.controller.student;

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

public class StudentApplicationHistoryAction extends HttpServlet {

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
        if (spOpt.isEmpty()) {
            req.setAttribute("errorMessage", "No student profile found for current user.");
            req.getRequestDispatcher("/WEB-INF/views/student/applications.jsp").forward(req, resp);
            return;
        }
        StudentProfile student = spOpt.get();

        String statusFilter = req.getParameter("status");
        String search = req.getParameter("search");
        String sortBy = req.getParameter("sortBy");

        List<StudentApplication> applications = profileService.getApplicationHistory(
                student.getStudentId(), statusFilter, search, sortBy);

        req.setAttribute("studentProfile", student);
        req.setAttribute("applications", applications);
        req.setAttribute("selectedStatus", statusFilter != null ? statusFilter : "ALL");
        req.setAttribute("searchKeyword", search != null ? search : "");
        req.setAttribute("selectedSort", sortBy != null ? sortBy : "newest");
        req.setAttribute("user", user);
        req.setAttribute("activeNav", "applications");

        req.getRequestDispatcher("/WEB-INF/views/student/applications.jsp").forward(req, resp);
    }
}
