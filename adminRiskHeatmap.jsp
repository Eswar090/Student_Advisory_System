<%@ page import="java.util.List,java.util.Map,java.util.ArrayList,com.student.dao.AdminDAO" %>
<%!
private double adminHeatDouble(Object value) {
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

private String adminHeatCellClass(String riskLevel) {
    if ("High".equalsIgnoreCase(riskLevel)) {
        return "bg-red-500/80 text-white";
    }
    if ("Medium".equalsIgnoreCase(riskLevel)) {
        return "bg-orange-400/85 text-white";
    }
    return "bg-emerald-400/85 text-emerald-950";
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
List<Map<String, Object>> heatmapRows = adminDAO.getRiskHeatmapRows(5);
if (heatmapRows == null) {
    heatmapRows = new ArrayList<Map<String, Object>>();
}

request.setAttribute("pageTitle", "Risk Heatmap");
request.setAttribute("bodyClass", "admin-shell");
request.setAttribute("bodyPage", "admin-risk");
request.setAttribute("headerVariant", "admin");
request.setAttribute("activePage", "admin-risk");
request.setAttribute("userRole", "admin");
request.setAttribute("userName", displayName);
%>
<%@ include file="includes/head.jsp" %>
<div class="flex min-h-screen"><%@ include file="includes/sidebar.jsp" %><div class="flex-1 lg:pl-72"><%@ include file="includes/header.jsp" %><main class="px-4 sm:px-6 py-6">
    <div class="rounded-2xl border border-slate-200/80 bg-gradient-to-r from-cyan-500/20 via-blue-500/20 to-indigo-500/20 p-5 sm:p-6 mb-6"><h1 class="text-2xl sm:text-3xl font-semibold text-slate-900">Risk Heatmap</h1><p class="mt-1 text-sm text-slate-700">Section-wise and semester-wise risk concentration for quick intervention planning.</p></div>
    <div class="rounded-xl border border-slate-200 bg-white p-6"><h3 class="font-semibold mb-6">Risk Grid</h3><div class="min-w-[650px] grid gap-2" style="grid-template-columns:140px repeat(5,minmax(90px,1fr));"><div></div><p class="text-center">Sem 1</p><p class="text-center">Sem 2</p><p class="text-center">Sem 3</p><p class="text-center">Sem 4</p><p class="text-center">Sem 5</p>
        <% if (heatmapRows.isEmpty()) { %>
        <p class="text-sm text-slate-500 col-span-6">No risk heatmap data available yet.</p>
        <% } else { for (int i = 0; i < heatmapRows.size(); i++) { Map<String, Object> row = heatmapRows.get(i); List<Map<String, Object>> cells = row.get("cells") instanceof List ? (List<Map<String, Object>>) row.get("cells") : new ArrayList<Map<String, Object>>(); %>
        <p class="text-sm font-medium flex items-center"><%= row.get("sectionTitle") %></p>
        <% for (int j = 0; j < cells.size(); j++) { Map<String, Object> cell = cells.get(j); String riskLevel = cell.get("riskLevel") == null ? "Low" : cell.get("riskLevel").toString(); %>
        <div class="rounded-xl h-16 grid place-items-center <%= adminHeatCellClass(riskLevel) %> font-semibold"><%= String.format(java.util.Locale.US, "%.1f", adminHeatDouble(cell.get("riskPct"))) %>%</div>
        <% } %>
        <% } } %>
    </div><div class="mt-4 flex flex-wrap gap-4 text-xs text-slate-600"><div class="flex items-center gap-2"><span class="w-3 h-3 rounded bg-emerald-400 inline-block"></span> Low</div><div class="flex items-center gap-2"><span class="w-3 h-3 rounded bg-orange-400 inline-block"></span> Medium</div><div class="flex items-center gap-2"><span class="w-3 h-3 rounded bg-red-500 inline-block"></span> High</div></div></div>
</main></div></div></body></html>
