<%
String activeAdminPage = (String) request.getAttribute("activePage");
if (activeAdminPage == null) activeAdminPage = "";
String adminSidebarContextPath = request.getContextPath();
%>
<aside id="adminSidebar" class="fixed inset-y-0 left-0 z-50 w-72 border-r border-slate-200 dark:border-slate-800 bg-white/95 dark:bg-slate-950/95 backdrop-blur transition-transform duration-200 lg:translate-x-0 -translate-x-full">
    <div class="h-16 px-4 border-b border-slate-200 dark:border-slate-800 flex items-center justify-between">
        <a href="<%= adminSidebarContextPath %>/adminDashboard.jsp" class="flex items-center gap-2 font-semibold">
            <span class="grid place-items-center w-9 h-9 rounded-xl bg-gradient-to-br from-cyan-500 to-blue-600 text-white">
                <svg class="w-5 h-5"><use href="<%= adminSidebarContextPath %>/assets/icons.svg#graduation-cap"></use></svg>
            </span>
            EduPulse Admin
        </a>
        <button type="button" class="p-1.5 rounded-lg hover:bg-slate-100 dark:hover:bg-slate-800 lg:hidden" data-action="close-admin-drawer">
            <svg class="w-4 h-4"><use href="<%= adminSidebarContextPath %>/assets/icons.svg#x"></use></svg>
        </button>
    </div>
    <nav class="p-3 space-y-1">
        <a href="<%= adminSidebarContextPath %>/adminDashboard.jsp" class="flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm transition-colors <%= "admin-dashboard".equals(activeAdminPage) ? "bg-cyan-50 text-cyan-700 border border-cyan-200" : "text-slate-700 hover:bg-slate-100" %>"><svg class="w-4 h-4"><use href="<%= adminSidebarContextPath %>/assets/icons.svg#layout-dashboard"></use></svg><span>Dashboard Overview</span></a>
        <a href="<%= adminSidebarContextPath %>/adminFacultyAnalytics.jsp" class="flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm transition-colors <%= "admin-faculty".equals(activeAdminPage) ? "bg-cyan-50 text-cyan-700 border border-cyan-200" : "text-slate-700 hover:bg-slate-100" %>"><svg class="w-4 h-4"><use href="<%= adminSidebarContextPath %>/assets/icons.svg#bar-chart-3"></use></svg><span>Faculty Analytics</span></a>
        <a href="<%= adminSidebarContextPath %>/adminSectionComparison.jsp" class="flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm transition-colors <%= "admin-section".equals(activeAdminPage) ? "bg-cyan-50 text-cyan-700 border border-cyan-200" : "text-slate-700 hover:bg-slate-100" %>"><svg class="w-4 h-4"><use href="<%= adminSidebarContextPath %>/assets/icons.svg#clipboard-list"></use></svg><span>Section Comparison</span></a>
        <a href="<%= adminSidebarContextPath %>/adminStudentExplorer.jsp" class="flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm transition-colors <%= "admin-students".equals(activeAdminPage) ? "bg-cyan-50 text-cyan-700 border border-cyan-200" : "text-slate-700 hover:bg-slate-100" %>"><svg class="w-4 h-4"><use href="<%= adminSidebarContextPath %>/assets/icons.svg#search-check"></use></svg><span>Student Explorer</span></a>
        <a href="<%= adminSidebarContextPath %>/adminRiskHeatmap.jsp" class="flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm transition-colors <%= "admin-risk".equals(activeAdminPage) ? "bg-cyan-50 text-cyan-700 border border-cyan-200" : "text-slate-700 hover:bg-slate-100" %>"><svg class="w-4 h-4"><use href="<%= adminSidebarContextPath %>/assets/icons.svg#shield-alert"></use></svg><span>Risk Heatmap</span></a>
        <a href="<%= adminSidebarContextPath %>/adminReports.jsp" class="flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm transition-colors <%= "admin-reports".equals(activeAdminPage) ? "bg-cyan-50 text-cyan-700 border border-cyan-200" : "text-slate-700 hover:bg-slate-100" %>"><svg class="w-4 h-4"><use href="<%= adminSidebarContextPath %>/assets/icons.svg#file-down"></use></svg><span>Reports</span></a>
        <a href="<%= adminSidebarContextPath %>/adminAuditLogs.jsp" class="flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm transition-colors <%= "admin-audit".equals(activeAdminPage) ? "bg-cyan-50 text-cyan-700 border border-cyan-200" : "text-slate-700 hover:bg-slate-100" %>"><svg class="w-4 h-4"><use href="<%= adminSidebarContextPath %>/assets/icons.svg#book-user"></use></svg><span>Audit Logs</span></a>
        <a href="<%= adminSidebarContextPath %>/adminSettings.jsp" class="flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm transition-colors <%= "admin-settings".equals(activeAdminPage) ? "bg-cyan-50 text-cyan-700 border border-cyan-200" : "text-slate-700 hover:bg-slate-100" %>"><svg class="w-4 h-4"><use href="<%= adminSidebarContextPath %>/assets/icons.svg#settings"></use></svg><span>Settings</span></a>
    </nav>
</aside>
