<%
request.setAttribute("pageTitle", "Settings");
request.setAttribute("bodyClass", "admin-shell");
request.setAttribute("bodyPage", "admin-settings");
request.setAttribute("headerVariant", "admin");
request.setAttribute("activePage", "admin-settings");
request.setAttribute("userRole", "admin");
request.setAttribute("userName", "Dr. Ananya Iyer");
request.setAttribute("userInitials", "DA");
%>
<%@ include file="includes/head.jsp" %>
<div class="flex min-h-screen"><%@ include file="includes/sidebar.jsp" %><div class="flex-1 lg:pl-72"><%@ include file="includes/header.jsp" %><main class="px-4 sm:px-6 py-6">
    <div class="rounded-2xl border border-slate-200/80 bg-gradient-to-r from-cyan-500/20 via-blue-500/20 to-indigo-500/20 p-5 sm:p-6 mb-6"><h1 class="text-2xl sm:text-3xl font-semibold text-slate-900">Settings</h1><p class="mt-1 text-sm text-slate-700">Control institution-level policy and notification switches.</p></div>
    <div class="rounded-xl border border-slate-200 bg-white p-6"><h3 class="font-semibold mb-4">Global Controls</h3><div class="space-y-3">
        <div class="rounded-xl border border-slate-200 p-4 flex items-center justify-between gap-4"><div><p class="font-medium">Lock Marks Editing</p><p class="text-sm text-slate-600">Prevent faculty from modifying marks after freeze date.</p></div><button data-switch data-checked="false" class="switch-track"></button></div>
        <div class="rounded-xl border border-slate-200 p-4 flex items-center justify-between gap-4"><div><p class="font-medium">Lock Attendance Editing</p><p class="text-sm text-slate-600">Disable attendance updates outside configured windows.</p></div><button data-switch data-checked="false" class="switch-track"></button></div>
        <div class="rounded-xl border border-slate-200 p-4 flex items-center justify-between gap-4"><div><p class="font-medium">Enable Risk Alerts</p><p class="text-sm text-slate-600">Trigger alerts for high-risk student thresholds.</p></div><button data-switch data-checked="true" class="switch-track"></button></div>
        <div class="rounded-xl border border-slate-200 p-4 flex items-center justify-between gap-4"><div><p class="font-medium">Dark Mode Default</p><p class="text-sm text-slate-600">Set default portal appearance to dark mode.</p></div><button data-switch data-checked="false" class="switch-track"></button></div>
    </div></div>
</main></div></div></body></html>
