package com.student.servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.student.dao.LoginDAO;
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        res.sendRedirect(req.getContextPath() + "/login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String username = trim(req.getParameter("username"));
        String password = trim(req.getParameter("password"));
        String selectedRole = trim(req.getParameter("role")).toUpperCase();

        System.out.println("LOGIN TRY: " + username + " / " + password);

        if (username.isEmpty() || password.isEmpty()) {
            req.setAttribute("error", "Invalid credentials");
            req.getRequestDispatcher("/login.jsp").forward(req, res);
            return;
        }

        LoginDAO dao = new LoginDAO();
        String role = dao.checkLogin(username, password);

        if (role == null || (!selectedRole.isEmpty() && !role.equalsIgnoreCase(selectedRole))) {
            req.setAttribute("error", "Invalid credentials");
            req.getRequestDispatcher("/login.jsp").forward(req, res);
            return;
        }

        com.student.model.AuthUser user = dao.loadUserProfile(username, role);
        HttpSession session = req.getSession();
        session.setAttribute("role", role);
        session.setAttribute("username", username);
        session.setAttribute("userId", user != null ? Long.valueOf(user.getUserId()) : null);
        session.setAttribute("displayName", user != null && user.getDisplayName() != null ? user.getDisplayName() : username);
        session.setAttribute("referenceId", user != null ? user.getReferenceId() : null);
        session.setAttribute("profileSummary", user != null && user.getProfileSummary() != null ? user.getProfileSummary() : "");

        if ("ADMIN".equalsIgnoreCase(role)) {
            res.sendRedirect(req.getContextPath() + "/adminDashboard.jsp");
        } else if ("FACULTY".equalsIgnoreCase(role)) {
            res.sendRedirect(req.getContextPath() + "/facultyDashboard.jsp");
        } else {
            res.sendRedirect(req.getContextPath() + "/studentDashboard.jsp");
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
