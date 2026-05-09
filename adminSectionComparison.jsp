<%@ page import="java.util.List,java.util.Map,java.util.ArrayList,com.student.dao.AdminDAO" %>
<%!
private double adminSectionDouble(Object value) {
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

private int adminSectionInt(Object value) {
    if (value instanceof Number) {
        return ((Number) value).intValue();
    }
    if (value == null) {
        return 0;
    }
    try {
        return Integer.parseInt(String.valueOf(value));
    } catch (Exception e) {
        return 0;
    }
}

private String adminSectionCsv(List<Map<String, Object>> rows, String key) {
    StringBuilder builder = new StringBuilder();
    for (int i = 0; i < rows.size(); i++) {
        if (i > 0) {
            builder.append(',');
        }
        Object value = rows.get(i).get(key);
        builder.append(value == null ? "0" : String.valueOf(value));
    }
    return builder.toString();
}

private String adminSectionHeight(double value, boolean riskMetric) {
    double height = riskMetric ? value * 12.0 : value * 28.0;
    if (height < 8.0) {
        height = 8.0;
    }
    return String.format(java.util.Locale.US, "%.0f", height);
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
List<Map<String, Object>> sectionRows = adminDAO.getSectionComparisonRows();
if (sectionRows == null) {
    sectionRows = new ArrayList<Map<String, Object>>();
}

String gpaCsv = adminSectionCsv(sectionRows, "avgGpa");
String attendanceCsv = adminSectionCsv(sectionRows, "attendancePct");
String riskCsv = adminSectionCsv(sectionRows, "highRiskCount");

request.setAttribute("pageTitle", "Section Comparison");
request.setAttribute("bodyClass", "admin-shell");
request.setAttribute("bodyPage", "admin-section");
request.setAttribute("headerVariant", "admin");
request.setAttribute("activePage", "admin-section");
request.setAttribute("userRole", "admin");
request.setAttribute("userName", displayName);
%>
<%@ include file="includes/head.jsp" %>
<div class="flex min-h-screen"><%@ include file="includes/sidebar.jsp" %><div class="flex-1 lg:pl-72"><%@ include file="includes/header.jsp" %><main class="px-4 sm:px-6 py-6">
    <div class="rounded-2xl border border-slate-200/80 bg-gradient-to-r from-cyan-500/20 via-blue-500/20 to-indigo-500/20 p-5 sm:p-6 mb-6"><h1 class="text-2xl sm:text-3xl font-semibold text-slate-900">Section Comparison</h1><p class="mt-1 text-sm text-slate-700">Compare Section A, B, and C by academic and risk indicators.</p></div>
    <div class="grid gap-4 sm:grid-cols-3">
        <% if (sectionRows.isEmpty()) { %>
        <div class="rounded-xl border border-slate-200 bg-white p-6 sm:col-span-3 text-slate-500">No section comparison data available yet.</div>
        <% } else { for (int i = 0; i < sectionRows.size(); i++) { Map<String, Object> row = sectionRows.get(i); %>
        <div class="rounded-xl border border-slate-200 bg-white p-6"><h3 class="text-xl font-semibold mb-8"><%= row.get("sectionTitle") %></h3><p>Avg GPA: <%= String.format(java.util.Locale.US, "%.1f", adminSectionDouble(row.get("avgGpa"))) %></p><p>Attendance: <%= String.format(java.util.Locale.US, "%.1f", adminSectionDouble(row.get("attendancePct"))) %>%</p><p>High Risk: <%= adminSectionInt(row.get("highRiskCount")) %></p></div>
        <% } } %>
    </div>
    <div class="rounded-xl border border-slate-200 bg-white p-6 mt-6" id="sectionMetricsData" data-gpa="<%= gpaCsv %>" data-attendance="<%= attendanceCsv %>" data-risk="<%= riskCsv %>"><div class="flex flex-row items-center justify-between"><h3 class="font-semibold">Section Metrics Comparison</h3><div class="flex rounded-xl border border-slate-300 overflow-hidden"><button data-metric-tab="gpa" class="px-3 py-1.5 text-sm bg-cyan-100 text-cyan-700">GPA</button><button data-metric-tab="attendance" class="px-3 py-1.5 text-sm hover:bg-slate-100">Attendance %</button><button data-metric-tab="risk" class="px-3 py-1.5 text-sm hover:bg-slate-100">High Risk Count</button></div></div><div class="h-72 flex items-end justify-around mt-10">
        <% if (sectionRows.isEmpty()) { %>
        <div class="w-full h-full grid place-items-center text-sm text-slate-500">No section metrics available yet.</div>
        <% } else { for (int i = 0; i < sectionRows.size(); i++) { Map<String, Object> row = sectionRows.get(i); double gpa = adminSectionDouble(row.get("avgGpa")); %>
        <div class="flex flex-col items-center"><div class="bar-value mb-2 text-sm"><%= String.format(java.util.Locale.US, "%.1f", gpa) %></div><div data-section-bar class="w-48 bg-cyan-600 rounded-t-xl" style="height:<%= adminSectionHeight(gpa, false) %>px"></div><div class="mt-2"><%= row.get("sectionKey") %></div></div>
        <% } } %>
    </div></div>
</main></div></div></body></html>
