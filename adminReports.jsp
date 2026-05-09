<%
request.setAttribute("pageTitle", "Reports");
request.setAttribute("bodyClass", "admin-shell");
request.setAttribute("bodyPage", "admin-reports");
request.setAttribute("headerVariant", "admin");
request.setAttribute("activePage", "admin-reports");
request.setAttribute("userRole", "admin");
request.setAttribute("userName", "Dr. Ananya Iyer");
request.setAttribute("userInitials", "DA");
%>
<%@ include file="includes/head.jsp" %>
<div class="flex min-h-screen"><%@ include file="includes/sidebar.jsp" %><div class="flex-1 lg:pl-72"><%@ include file="includes/header.jsp" %><main class="px-4 sm:px-6 py-6">
    <div class="rounded-2xl border border-slate-200/80 bg-gradient-to-r from-cyan-500/20 via-blue-500/20 to-indigo-500/20 p-5 sm:p-6 mb-6"><h1 class="text-2xl sm:text-3xl font-semibold text-slate-900">Reports</h1><p class="mt-1 text-sm text-slate-700">Generate and export summary reports for leadership reviews.</p></div>
    <div class="rounded-xl border border-slate-200 bg-white p-6"><h3 class="font-semibold mb-4">Generate Reports</h3><div class="grid gap-3 sm:grid-cols-2 xl:grid-cols-3"><button data-report-button="Export Institution Summary (PDF mock)" class="text-left rounded-xl border border-slate-200 p-4 hover:bg-slate-50 transition-colors"><div class="w-10 h-10 rounded-lg bg-blue-100 text-blue-700 grid place-items-center mb-3"></div><p class="font-medium text-slate-900">Export Institution Summary (PDF mock)</p></button><button data-report-button="Export Section Report" class="text-left rounded-xl border border-slate-200 p-4 hover:bg-slate-50 transition-colors"><div class="w-10 h-10 rounded-lg bg-blue-100 text-blue-700 grid place-items-center mb-3"></div><p class="font-medium text-slate-900">Export Section Report</p></button><button data-report-button="Export Faculty Performance" class="text-left rounded-xl border border-slate-200 p-4 hover:bg-slate-50 transition-colors"><div class="w-10 h-10 rounded-lg bg-blue-100 text-blue-700 grid place-items-center mb-3"></div><p class="font-medium text-slate-900">Export Faculty Performance</p></button></div></div>
</main></div></div></body></html>
