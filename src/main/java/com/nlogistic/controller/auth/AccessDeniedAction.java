package com.nlogistic.controller.auth;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class AccessDeniedAction extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("error", "You do not have permission to access this resource.");
        req.getRequestDispatcher("/WEB-INF/views/auth/access-denied.jsp").forward(req, resp);
    }
}
