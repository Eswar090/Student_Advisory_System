package com.student.servlet;

import java.io.IOException;
import java.net.URLEncoder;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.student.dao.ProfileDAO;

public class ProfileServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null || session.getAttribute("role") == null) {
            res.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        loadProfilePage(req, res, session);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null || session.getAttribute("role") == null) {
            res.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        String action = trim(req.getParameter("action"));
        long userId = parseLong(session.getAttribute("userId"));
        String role = String.valueOf(session.getAttribute("role"));
        ProfileDAO dao = new ProfileDAO();

        if ("updateProfile".equals(action)) {
            String error = validateProfile(role, req);
            if (error != null) {
                req.setAttribute("pageMessage", error);
                req.setAttribute("pageTone", "text-rose-600");
                req.setAttribute("editMode", Boolean.TRUE);
                applyFormOverrides(req);
                loadProfilePage(req, res, session);
                return;
            }

            String updateError = dao.updateProfile(
                userId,
                role,
                trim(req.getParameter("fullName")),
                trim(req.getParameter("email")),
                trim(req.getParameter("section")),
                parseInteger(req.getParameter("semester")),
                trim(req.getParameter("subjects"))
            );

            if (updateError == null) {
                refreshSession(session, dao.getSessionState(userId));
                res.sendRedirect(req.getContextPath() + "/profile.jsp?updated=1");
                return;
            }

            req.setAttribute("pageMessage", updateError);
            req.setAttribute("pageTone", "text-rose-600");
            req.setAttribute("editMode", Boolean.TRUE);
            applyFormOverrides(req);
            loadProfilePage(req, res, session);
            return;
        }

        if ("changePassword".equals(action)) {
            String passwordError = dao.changePassword(
                userId,
                trim(req.getParameter("currentPassword")),
                trim(req.getParameter("newPassword")),
                trim(req.getParameter("confirmPassword"))
            );

            if (passwordError == null) {
                res.sendRedirect(req.getContextPath() + "/profile.jsp?passwordUpdated=1");
                return;
            }

            req.setAttribute("pageMessage", passwordError);
            req.setAttribute("pageTone", "text-rose-600");
            req.setAttribute("openPasswordModal", Boolean.TRUE);
            loadProfilePage(req, res, session);
            return;
        }

        res.sendRedirect(req.getContextPath() + "/profile.jsp");
    }

    private void loadProfilePage(HttpServletRequest req, HttpServletResponse res, HttpSession session)
            throws ServletException, IOException {
        long userId = parseLong(session.getAttribute("userId"));
        String role = String.valueOf(session.getAttribute("role"));
        ProfileDAO dao = new ProfileDAO();
        Map<String, Object> profile = dao.getProfile(userId, role);

        if (req.getAttribute("overrideFullName") != null) {
            profile.put("displayName", req.getAttribute("overrideFullName"));
        }
        if (req.getAttribute("overrideEmail") != null) {
            profile.put("email", req.getAttribute("overrideEmail"));
        }
        if (req.getAttribute("overrideSection") != null) {
            profile.put("section", req.getAttribute("overrideSection"));
        }
        if (req.getAttribute("overrideSemester") != null) {
            profile.put("semester", req.getAttribute("overrideSemester"));
        }
        if (req.getAttribute("overrideSubjects") != null) {
            profile.put("subjects", req.getAttribute("overrideSubjects"));
        }

        req.setAttribute("profileReady", Boolean.TRUE);
        req.setAttribute("profileData", profile);
        req.setAttribute("editMode", Boolean.valueOf("1".equals(req.getParameter("edit")) || Boolean.TRUE.equals(req.getAttribute("editMode"))));
        req.getRequestDispatcher("/profile.jsp").forward(req, res);
    }

    private String validateProfile(String role, HttpServletRequest req) throws IOException {
        String fullName = trim(req.getParameter("fullName"));
        String email = trim(req.getParameter("email"));
        if (fullName.isEmpty()) {
            return "Full name is required.";
        }
        if (email.isEmpty()) {
            return "Email is required.";
        }
        if ("STUDENT".equalsIgnoreCase(role)) {
            String section = trim(req.getParameter("section"));
            String semester = trim(req.getParameter("semester"));
            if (section.isEmpty()) {
                return "Section is required.";
            }
            if (semester.isEmpty()) {
                return "Semester is required.";
            }
            try {
                int semesterValue = Integer.parseInt(semester);
                if (semesterValue < 1 || semesterValue > 8) {
                    return "Semester must be between 1 and 8.";
                }
            } catch (NumberFormatException e) {
                return "Semester must be numeric.";
            }
        }
        if ("FACULTY".equalsIgnoreCase(role) && trim(req.getParameter("subjects")).isEmpty()) {
            return "Please provide at least one subject.";
        }
        return null;
    }

    private void applyFormOverrides(HttpServletRequest req) {
        req.setAttribute("overrideFullName", trim(req.getParameter("fullName")));
        req.setAttribute("overrideEmail", trim(req.getParameter("email")));
        req.setAttribute("overrideSection", trim(req.getParameter("section")));
        req.setAttribute("overrideSemester", trim(req.getParameter("semester")));
        req.setAttribute("overrideSubjects", trim(req.getParameter("subjects")));
    }

    private void refreshSession(HttpSession session, Map<String, String> state) {
        if (state == null || state.isEmpty()) {
            return;
        }
        if (state.get("username") != null) {
            session.setAttribute("username", state.get("username"));
        }
        if (state.get("role") != null) {
            session.setAttribute("role", state.get("role"));
        }
        if (state.get("displayName") != null) {
            session.setAttribute("displayName", state.get("displayName"));
        }
        if (state.get("referenceId") != null) {
            session.setAttribute("referenceId", state.get("referenceId"));
        }
        if (state.get("profileSummary") != null) {
            session.setAttribute("profileSummary", state.get("profileSummary"));
        }
    }

    private long parseLong(Object value) {
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (Exception e) {
            return 0L;
        }
    }

    private Integer parseInteger(String value) {
        try {
            String trimmed = trim(value);
            if (trimmed.isEmpty()) {
                return null;
            }
            return Integer.valueOf(Integer.parseInt(trimmed));
        } catch (Exception e) {
            return null;
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
