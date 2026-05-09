package com.student.servlet;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.student.dao.RegisterDAO;
import com.student.model.RegistrationResult;

public class RegisterServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        loadRegisterPage(req, res, null, null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String role = trim(req.getParameter("role")).toUpperCase();
        String fullName = trim(req.getParameter("fullName"));
        String studentId = trim(req.getParameter("studentId"));
        String email = trim(req.getParameter("email"));
        String password = trim(req.getParameter("password"));
        String confirmPassword = trim(req.getParameter("confirmPassword"));
        String section = trim(req.getParameter("section"));
        String semesterText = trim(req.getParameter("semester"));
        String subjects = trim(req.getParameter("subjects"));

        if (role.isEmpty()) {
            role = "STUDENT";
        }

        String message = validate(role, fullName, studentId, email, password, confirmPassword, section, semesterText, subjects);
        if (message != null) {
            loadRegisterPage(req, res, message, "text-rose-600");
            return;
        }

        Integer semester = null;
        if (!semesterText.isEmpty()) {
            semester = Integer.valueOf(Integer.parseInt(semesterText));
        }

        String username = "STUDENT".equals(role) ? studentId : email;
        RegisterDAO dao = new RegisterDAO();
        RegistrationResult result = dao.registerUser(role, username, fullName, email, password, section, semester, subjects);

        if (result.isSuccess()) {
            res.sendRedirect(req.getContextPath() + "/login.jsp?registered=1&role=" + role.toLowerCase());
        } else {
            loadRegisterPage(req, res, result.getMessage(), "text-rose-600");
        }
    }

    private void loadRegisterPage(HttpServletRequest req, HttpServletResponse res, String message, String toneClass)
            throws ServletException, IOException {
        RegisterDAO dao = new RegisterDAO();
        List<String> courseNames = dao.getAvailableCourseNames();
        req.setAttribute("registerPageReady", Boolean.TRUE);
        req.setAttribute("availableCourses", courseNames);
        if (message != null) {
            req.setAttribute("message", message);
        }
        if (toneClass != null) {
            req.setAttribute("toneClass", toneClass);
        }
        req.getRequestDispatcher("/register.jsp").forward(req, res);
    }

    private String validate(String role, String fullName, String studentId, String email, String password,
                            String confirmPassword, String section, String semesterText, String subjects) {
        if (fullName.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            return "Please fill all required fields.";
        }
        if (!password.equals(confirmPassword)) {
            return "Password and confirm password must match.";
        }
        if ("STUDENT".equals(role)) {
            if (studentId.isEmpty() || section.isEmpty() || semesterText.isEmpty()) {
                return "Student registration requires student ID, section, and semester.";
            }
            try {
                int semester = Integer.parseInt(semesterText);
                if (semester < 1 || semester > 8) {
                    return "Semester must be between 1 and 8.";
                }
            } catch (NumberFormatException e) {
                return "Semester must be numeric.";
            }
        }
        if ("FACULTY".equals(role) && subjects.isEmpty()) {
            return "Faculty registration requires at least one subject.";
        }
        return null;
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
