<%@ page import="java.util.List,java.util.Map,java.util.ArrayList,com.student.dao.AdminDAO" %>
<%!
private double adminExplorerDouble(Object value) {
    if (value instanceof Number) {
        return ((Number) value).doubleValue();
    }
    if (value == null) {
        return 0.0;
    }
    try {
        return Double.parseDouble(String.valueOf(value));
    } catch (Exception e) {
        return 0.0;
    }
}

private String adminExplorerRiskClass(String riskLevel) {
    if ("High".equalsIgnoreCase(riskLevel)) {
        return "bg-rose-100 text-rose-700";
    }
    if ("Medium".equalsIgnoreCase(riskLevel)) {
        return "bg-amber-100 text-amber-700";
    }
    return "bg-emerald-100 text-emerald-700";
}
%>
<%
String sessionRole = session.getAttribute("role") != null ? session.getAttribute("role").toString() : "";
if (!"ADMIN".equalsIgnoreCase(sessionRole)) {
    response.sendRedirect(request.getContextPath() + "/login.jsp?error=1&role=admin");
    return;
}

String displayName = session.getAttribute("displayName") != null ? session.getAttribute("displayName").toString() : "System Admin";
AdminDAO adminDAO = new AdminDAO();
List<Map<String, Object>> studentRows = adminDAO.getStudentExplorerRows();
if (studentRows == null) {
    studentRows = new ArrayList<Map<String, Object>>();
}

request.setAttribute("pageTitle", "Student Explorer");
request.setAttribute("bodyClass", "admin-shell");
request.setAttribute("bodyPage", "admin-students");
request.setAttribute("headerVariant", "admin");
request.setAttribute("activePage", "admin-students");
request.setAttribute("userRole", "admin");
request.setAttribute("userName", displayName);
%>
<%@ include file="includes/head.jsp" %>
<div class="flex min-h-screen"><%@ include file="includes/sidebar.jsp" %><div class="flex-1 lg:pl-72"><%@ include file="includes/header.jsp" %><main class="px-4 sm:px-6 py-6">
    <div class="rounded-2xl border border-slate-200/80 bg-gradient-to-r from-cyan-500/20 via-blue-500/20 to-indigo-500/20 p-5 sm:p-6 mb-6"><h1 class="text-2xl sm:text-3xl font-semibold text-slate-900">Student Explorer</h1><p class="mt-1 text-sm text-slate-700">Search and inspect student-level risk, marks trend, and attendance analytics.</p></div>
    <div class="rounded-xl border border-slate-200 bg-white p-4 mb-4"><input id="studentExplorerSearch" class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm" placeholder="Search by roll number, name, risk level, or section" /></div>
    <div class="rounded-xl border border-slate-200 bg-white overflow-hidden"><table class="w-full text-sm"><thead><tr class="border-b border-slate-200 text-left text-slate-500"><th class="p-4">Roll No</th><th>Name</th><th>Section</th><th>GPA</th><th>Attendance</th><th>Risk</th></tr></thead><tbody>
        <% if (studentRows.isEmpty()) { %>
        <tr data-student-row><td class="p-4 text-slate-500" colspan="6">No student analytics data available yet.</td></tr>
        <% } else { for (int i = 0; i < studentRows.size(); i++) { Map<String, Object> row = studentRows.get(i); String riskLevel = row.get("riskLevel") == null ? "Low" : row.get("riskLevel").toString(); %>
        <tr data-student-row class="<%= i < studentRows.size() - 1 ? "border-b border-slate-100" : "" %>"><td class="p-4 font-medium"><%= row.get("studentId") %></td><td><%= row.get("name") %></td><td><%= row.get("section") %></td><td><%= String.format(java.util.Locale.US, "%.1f", adminExplorerDouble(row.get("gpa"))) %></td><td><%= String.format(java.util.Locale.US, "%.1f", adminExplorerDouble(row.get("attendancePct"))) %>%</td><td><span class="px-2 py-1 rounded-full text-xs <%= adminExplorerRiskClass(riskLevel) %>"><%= riskLevel %></span></td></tr>
        <% } } %>
    </tbody></table></div>
</main></div></div></body></html>
