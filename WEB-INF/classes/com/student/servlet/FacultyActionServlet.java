package com.student.servlet;

import java.io.IOException;
import java.net.URLEncoder;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.student.dao.FacultyDAO;

public class FacultyActionServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("username") == null || session.getAttribute("role") == null
                || !"FACULTY".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            res.sendRedirect(req.getContextPath() + "/login.jsp?error=1&role=faculty");
            return;
        }

        String username = String.valueOf(session.getAttribute("username"));
        String action = trim(req.getParameter("action"));
        String returnPage = sanitizeReturnPage(req.getParameter("returnPage"));
        long subjectId = parseLong(req.getParameter("subjectId"), 0L);
        Integer semester = parseInteger(req.getParameter("semester"));
        String section = trim(req.getParameter("section"));

        FacultyDAO dao = new FacultyDAO();
        boolean ok;

        if ("saveMarks".equals(action)) {
            ok = dao.saveMarks(
                username,
                subjectId,
                semester,
                section,
                req.getParameterValues("studentId"),
                req.getParameterValues("test1"),
                req.getParameterValues("test2"),
                req.getParameterValues("finalExam")
            );
            res.sendRedirect(buildRedirectUrl(req, returnPage, ok, subjectId, semester, section));
            return;
        }

        if ("saveAttendance".equals(action)) {
            ok = dao.saveAttendance(
                username,
                subjectId,
                semester,
                section,
                req.getParameterValues("studentId"),
                req.getParameterValues("status")
            );
            res.sendRedirect(buildRedirectUrl(req, returnPage, ok, subjectId, semester, section));
            return;
        }

        res.sendRedirect(req.getContextPath() + "/facultyDashboard.jsp");
    }

    private String buildRedirectUrl(HttpServletRequest req, String returnPage, boolean ok, long subjectId, Integer semester, String section)
            throws IOException {
        StringBuilder url = new StringBuilder();
        url.append(req.getContextPath()).append("/").append(returnPage);
        url.append("?saved=").append(ok ? "1" : "0");
        if (subjectId > 0L) {
            url.append("&subjectId=").append(subjectId);
        }
        if (semester != null) {
            url.append("&semester=").append(semester.intValue());
        }
        if (!section.isEmpty()) {
            url.append("&section=").append(URLEncoder.encode(section, "UTF-8"));
        }
        return url.toString();
    }

    private String sanitizeReturnPage(String value) {
        String page = trim(value);
        if (page.isEmpty()) {
            return "facultyDashboard.jsp";
        }
        if (page.contains("..") || page.startsWith("/") || page.startsWith("\\")) {
            return "facultyDashboard.jsp";
        }
        return page;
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

    private long parseLong(String value, long fallback) {
        try {
            return Long.parseLong(trim(value));
        } catch (Exception e) {
            return fallback;
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
