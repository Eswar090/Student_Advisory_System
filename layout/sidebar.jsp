<%
String pathPrefix = (String) request.getAttribute("pathPrefix");
if (pathPrefix == null) pathPrefix = "";
String activeAdminPage = (String) request.getAttribute("activePage");
if (activeAdminPage == null) activeAdminPage = "";
%>
<aside id="adminSidebar" class="fixed inset-y-0 left-0 z-50 w-72 border-r border-slate-200 dark:border-slate-800 bg-white/95 dark:bg-slate-950/95 backdrop-blur transition-transform duration-200 lg:translate-x-0 -translate-x-full">
    <div class="h-16 px-4 border-b border-slate-200 dark:border-slate-800 flex items-center justify-between">
        <a href="<%= pathPrefix %>admin/dashboard.jsp" class="flex items-center gap-2 font-semibold">
            <span class="grid place-items-center w-9 h-9 rounded-xl bg-gradient-to-br from-cyan-500 to-blue-600 text-white">
                <svg class="w-5 h-5"><use href="<%= pathPrefix %>assets/icons.svg#graduation-cap"></use></svg>
            </span>
            EduPulse Admin
        </a>
        <button type="button" class="p-1.5 rounded-lg hover:bg-slate-100 dark:hover:bg-slate-800 lg:hidden" data-action="close-admin-drawer">
            <svg class="w-4 h-4"><use href="<%= pathPrefix %>assets/icons.svg#x"></use></svg>
        </button>
    </div>
    <nav class="p-3 space-y-1">
        <a href="<%= pathPrefix %>admin/dashboard.jsp" class="flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm transition-colors <%= "admin-dashboard".equals(activeAdminPage) ? "bg-cyan-50 text-cyan-700 border border-cyan-200" : "text-slate-700 hover:bg-slate-100" %>">Dashboard Overview</a>
        <a href="<%= pathPrefix %>admin/faculty.jsp" class="flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm transition-colors <%= "admin-faculty".equals(activeAdminPage) ? "bg-cyan-50 text-cyan-700 border border-cyan-200" : "text-slate-700 hover:bg-slate-100" %>">Faculty Analytics</a>
        <a href="<%= pathPrefix %>admin/section.jsp" class="flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm transition-colors <%= "admin-section".equals(activeAdminPage) ? "bg-cyan-50 text-cyan-700 border border-cyan-200" : "text-slate-700 hover:bg-slate-100" %>">Section Comparison</a>
        <a href="<%= pathPrefix %>admin/students.jsp" class="flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm transition-colors <%= "admin-students".equals(activeAdminPage) ? "bg-cyan-50 text-cyan-700 border border-cyan-200" : "text-slate-700 hover:bg-slate-100" %>">Student Explorer</a>
        <a href="<%= pathPrefix %>admin/risk.jsp" class="flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm transition-colors <%= "admin-risk".equals(activeAdminPage) ? "bg-cyan-50 text-cyan-700 border border-cyan-200" : "text-slate-700 hover:bg-slate-100" %>">Risk Heatmap</a>
        <a href="<%= pathPrefix %>admin/reports.jsp" class="flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm transition-colors <%= "admin-reports".equals(activeAdminPage) ? "bg-cyan-50 text-cyan-700 border border-cyan-200" : "text-slate-700 hover:bg-slate-100" %>">Reports</a>
        <a href="<%= pathPrefix %>admin/audit.jsp" class="flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm transition-colors <%= "admin-audit".equals(activeAdminPage) ? "bg-cyan-50 text-cyan-700 border border-cyan-200" : "text-slate-700 hover:bg-slate-100" %>">Audit Logs</a>
        <a href="<%= pathPrefix %>admin/settings.jsp" class="flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm transition-colors <%= "admin-settings".equals(activeAdminPage) ? "bg-cyan-50 text-cyan-700 border border-cyan-200" : "text-slate-700 hover:bg-slate-100" %>">Settings</a>
    </nav>
</aside>
