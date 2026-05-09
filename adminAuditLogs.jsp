<%
request.setAttribute("pageTitle", "Audit Logs");
request.setAttribute("bodyClass", "admin-shell");
request.setAttribute("bodyPage", "admin-audit");
request.setAttribute("headerVariant", "admin");
request.setAttribute("activePage", "admin-audit");
request.setAttribute("userRole", "admin");
request.setAttribute("userName", "Dr. Ananya Iyer");
request.setAttribute("userInitials", "DA");
%>
<%@ include file="includes/head.jsp" %>
<div class="flex min-h-screen"><%@ include file="includes/sidebar.jsp" %><div class="flex-1 lg:pl-72"><%@ include file="includes/header.jsp" %><main class="px-4 sm:px-6 py-6">
    <div class="rounded-2xl border border-slate-200/80 bg-gradient-to-r from-cyan-500/20 via-blue-500/20 to-indigo-500/20 p-5 sm:p-6 mb-6"><h1 class="text-2xl sm:text-3xl font-semibold text-slate-900">Audit Logs</h1><p class="mt-1 text-sm text-slate-700">Track timeline-level edits and actions by faculty and students.</p></div>
    <div class="rounded-xl border border-slate-200 bg-white p-4 mb-4 grid gap-3 sm:grid-cols-2"><select id="auditRole" class="rounded-xl border border-slate-300 bg-transparent px-3 py-2 text-sm"><option value="all">All Roles</option><option value="faculty">Faculty</option><option value="student">Student</option></select><input id="auditDate" type="date" class="rounded-xl border border-slate-300 bg-transparent px-3 py-2 text-sm" /></div>
    <div class="rounded-xl border border-slate-200 bg-white p-6"><h3 class="font-semibold mb-4">Activity Timeline</h3><div class="max-h-[500px] overflow-y-auto pr-1 space-y-3">
        <div data-audit-item data-role="faculty" data-date="2026-02-12" class="border border-slate-200 rounded-xl p-3"><p class="text-xs text-slate-500">Feb 12, 2026 - 09:45 AM</p><p class="mt-1 text-sm font-medium">Marks Upload</p><p class="text-xs text-slate-600">Faculty</p><p class="mt-1 text-sm text-slate-700">Faculty uploaded Test 2 marks for Section A.</p></div>
        <div data-audit-item data-role="faculty" data-date="2026-02-14" class="border border-slate-200 rounded-xl p-3"><p class="text-xs text-slate-500">Feb 14, 2026 - 11:10 AM</p><p class="mt-1 text-sm font-medium">Attendance Edit</p><p class="text-xs text-slate-600">Faculty</p><p class="mt-1 text-sm text-slate-700">Attendance modified for Section A.</p></div>
        <div data-audit-item data-role="student" data-date="2026-02-15" class="border border-slate-200 rounded-xl p-3"><p class="text-xs text-slate-500">Feb 15, 2026 - 03:30 PM</p><p class="mt-1 text-sm font-medium">Appeal Raised</p><p class="text-xs text-slate-600">Student</p><p class="mt-1 text-sm text-slate-700">Student requested re-evaluation for DBMS internal marks.</p></div>
        <div data-audit-item data-role="faculty" data-date="2026-02-16" class="border border-slate-200 rounded-xl p-3"><p class="text-xs text-slate-500">Feb 16, 2026 - 10:50 AM</p><p class="mt-1 text-sm font-medium">Risk Flag</p><p class="text-xs text-slate-600">Faculty</p><p class="mt-1 text-sm text-slate-700">High-risk alert updated for Section B.</p></div>
        <div data-audit-item data-role="student" data-date="2026-02-17" class="border border-slate-200 rounded-xl p-3"><p class="text-xs text-slate-500">Feb 17, 2026 - 01:05 PM</p><p class="mt-1 text-sm font-medium">Profile Update</p><p class="text-xs text-slate-600">Student</p><p class="mt-1 text-sm text-slate-700">Student updated contact information.</p></div>
    </div></div>
</main></div></div></body></html>
