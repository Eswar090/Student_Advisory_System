package com.student.servlet;

import java.io.IOException;
import java.util.List;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.student.dao.FacultyDAO;
import com.student.model.FacultyAnalytics;

public class FacultyAnalyticsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        String role = session != null && session.getAttribute("role") != null
            ? session.getAttribute("role").toString()
            : "";

        if (!"ADMIN".equalsIgnoreCase(role)) {
            res.sendRedirect(req.getContextPath() + "/login.jsp?error=1&role=admin");
            return;
        }

        String search = trimToNull(req.getParameter("search"));
        String section = trimToNull(req.getParameter("section"));
        boolean sortHighToLow = !"gpaAsc".equalsIgnoreCase(req.getParameter("sort"));

        FacultyDAO facultyDAO = new FacultyDAO();
        List<FacultyAnalytics> facultyList = facultyDAO.getFacultyAnalytics(section, search, sortHighToLow);

        req.setAttribute("facultyList", facultyList);
        req.setAttribute("sectionList", facultyDAO.getFacultyAnalyticsSections());
        req.setAttribute("selectedSection", section == null ? "" : section);
        req.setAttribute("searchQuery", search == null ? "" : search);
        req.setAttribute("selectedSort", sortHighToLow ? "gpaDesc" : "gpaAsc");

        RequestDispatcher dispatcher = req.getRequestDispatcher("/adminFacultyAnalytics.jsp");
        dispatcher.forward(req, res);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
