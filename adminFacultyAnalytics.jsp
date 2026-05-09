<%@ page import="java.util.List,com.student.model.FacultyAnalytics,com.student.dao.FacultyDAO" %>
<%
String sessionRole = session.getAttribute("role") != null ? session.getAttribute("role").toString() : "";
if (!"ADMIN".equalsIgnoreCase(sessionRole)) {
    response.sendRedirect(request.getContextPath() + "/login.jsp?error=1&role=admin");
    return;
}

String displayName = session.getAttribute("displayName") != null ? session.getAttribute("displayName").toString() : "System Admin";
FacultyDAO facultyDAO = new FacultyDAO();
String selectedSection = request.getParameter("section") != null ? request.getParameter("section").trim() : "";
String searchQuery = request.getParameter("search") != null ? request.getParameter("search").trim() : "";
boolean sortHighToLow = !"gpaAsc".equalsIgnoreCase(request.getParameter("sort"));
List<FacultyAnalytics> facultyList = facultyDAO.getFacultyAnalytics(
    selectedSection.isEmpty() ? null : selectedSection,
    searchQuery.isEmpty() ? null : searchQuery,
    sortHighToLow
);
List<String> sectionList = facultyDAO.getFacultyAnalyticsSections();

request.setAttribute("pageTitle", "Faculty Analytics");
request.setAttribute("bodyClass", "admin-shell");
request.setAttribute("bodyPage", "admin-faculty");
request.setAttribute("headerVariant", "admin");
request.setAttribute("activePage", "admin-faculty");
request.setAttribute("userRole", "admin");
request.setAttribute("userName", displayName);
%>
<%@ include file="includes/head.jsp" %>
<div class="flex min-h-screen"><%@ include file="includes/sidebar.jsp" %><div class="flex-1 lg:pl-72"><%@ include file="includes/header.jsp" %><main class="px-4 sm:px-6 py-6">
    <div class="rounded-2xl border border-slate-200/80 bg-gradient-to-r from-cyan-500/20 via-blue-500/20 to-indigo-500/20 p-5 sm:p-6 mb-6"><h1 class="text-2xl sm:text-3xl font-semibold text-slate-900">Faculty Analytics</h1><p class="mt-1 text-sm text-slate-700">Monitor faculty performance trends, section coverage, and submission compliance.</p></div>
    <form method="get" action="<%= request.getContextPath() %>/adminFacultyAnalytics.jsp" class="rounded-xl border border-slate-200 bg-white p-4 mb-4 grid gap-3 md:grid-cols-[1fr_auto_auto]">
        <input name="search" value="<%= searchQuery %>" placeholder="Search faculty name" class="rounded-xl border border-slate-300 px-3 py-2 text-sm" />
        <select name="section" class="rounded-xl border border-slate-300 bg-transparent px-3 py-2 text-sm" onchange="this.form.submit()">
            <option value="">All Sections</option>
            <% if (sectionList != null) {
                for (String sectionName : sectionList) {
                    String selected = sectionName != null && sectionName.equalsIgnoreCase(selectedSection) ? "selected" : "";
            %>
            <option value="<%= sectionName %>" <%= selected %>><%= sectionName %></option>
            <%  }
               } %>
        </select>
        <button type="submit" name="sort" value="gpaDesc" class="rounded-xl border border-slate-300 px-3 py-2 text-sm hover:bg-slate-100">Sort GPA: High-Low</button>
    </form>
    <div class="rounded-xl border border-slate-200 bg-white overflow-hidden"><table class="w-full text-sm"><thead><tr class="border-b border-slate-200 text-left text-slate-500"><th class="p-4">Faculty Name</th><th>Subject</th><th>Sections Handled</th><th>Avg Class GPA</th><th>Avg Attendance</th><th>High Risk %</th><th>Submission Status</th></tr></thead><tbody>
        <% if (facultyList != null && !facultyList.isEmpty()) {
            for (FacultyAnalytics row : facultyList) { %>
        <tr class="border-b border-slate-100">
            <td class="p-4 font-medium"><%= row.getFacultyName() %></td>
            <td><%= row.getSubject() %></td>
            <td><%= row.getSectionsHandled() %></td>
            <td><%= String.format(java.util.Locale.US, "%.1f", row.getAvgClassGpa()) %></td>
            <td><%= String.format(java.util.Locale.US, "%.0f", row.getAvgAttendance()) %>%</td>
            <td><%= String.format(java.util.Locale.US, "%.0f", row.getHighRiskPercent()) %>%</td>
            <td>
                <span class="px-2 py-1 rounded-full text-xs <%= "On Time".equalsIgnoreCase(row.getSubmissionStatus()) ? "text-emerald-600 border border-emerald-200" : "text-amber-600 border border-amber-200" %>"><%= row.getSubmissionStatus() %></span>
            </td>
        </tr>
        <%  }
           } else { %>
        <tr>
            <td class="p-4 text-slate-500" colspan="7">No faculty analytics data found in the database.</td>
        </tr>
        <% } %>
    </tbody></table></div>
</main></div></div></body></html>
