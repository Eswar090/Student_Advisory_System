<%@ page import="java.util.List,java.util.Map,com.student.dao.StudentDAO" %>
<%
String sessionRole = session.getAttribute("role") != null ? session.getAttribute("role").toString() : "";
if (!"STUDENT".equalsIgnoreCase(sessionRole)) {
    response.sendRedirect(request.getContextPath() + "/login.jsp?error=1&role=student");
    return;
}
String loginUsername = session.getAttribute("username") != null ? session.getAttribute("username").toString() : "";
String displayName = session.getAttribute("displayName") != null ? session.getAttribute("displayName").toString() : "Student";
StudentDAO studentDAO = new StudentDAO();
List<Map<String, Object>> attendanceRows = studentDAO.getStudentAttendance(loginUsername);
int totalPresent = 0;
int totalClasses = 0;
double attendanceRate = 0.0;
for (Map<String, Object> row : attendanceRows) {
    totalPresent += ((Integer) row.get("present")).intValue();
    totalClasses += ((Integer) row.get("total")).intValue();
}
if (totalClasses > 0) {
    attendanceRate = Math.round((totalPresent * 1000.0 / totalClasses)) / 10.0;
}

request.setAttribute("pageTitle", "My Attendance");
request.setAttribute("bodyClass", "min-h-screen bg-gradient-to-b from-slate-50 via-white to-slate-100 text-gray-900 flex flex-col");
request.setAttribute("bodyPage", "student-attendance");
request.setAttribute("headerVariant", "default");
request.setAttribute("activePage", "student-attendance");
request.setAttribute("userRole", "student");
request.setAttribute("userName", displayName);
request.setAttribute("userSummary", "Attendance: " + attendanceRate + "%");
%>
<%@ include file="includes/head.jsp" %>
<%@ include file="includes/header.jsp" %>
<main class="flex-1 max-w-7xl mx-auto w-full px-4 sm:px-6 lg:px-8 py-6">
    <div class="space-y-5">
        <section class="rounded-3xl p-6 sm:p-8 bg-gradient-to-r from-emerald-600 via-teal-600 to-cyan-600 text-white shadow-xl"><h1 class="text-3xl font-semibold">My Attendance</h1><p class="text-emerald-100 mt-2">Track your class attendance records and trends.</p></section>
        <div class="grid md:grid-cols-3 gap-4">
            <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm"><p class="text-sm text-slate-500">Total Present</p><p class="text-2xl font-semibold mt-2 text-emerald-600"><%= totalPresent %></p></div>
            <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm"><p class="text-sm text-slate-500">Total Classes</p><p class="text-2xl font-semibold mt-2 text-emerald-600"><%= totalClasses %></p></div>
            <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm"><p class="text-sm text-slate-500">Attendance Rate</p><p class="text-2xl font-semibold mt-2 <%= attendanceRate < 75 ? "text-rose-600" : "text-emerald-600" %>"><%= attendanceRate %>%</p></div>
        </div>
        <div class="rounded-2xl border border-slate-200 bg-white p-4 overflow-x-auto shadow-sm">
            <h2 class="font-semibold mb-4">Subject-wise Attendance</h2>
            <table class="w-full text-sm">
                <thead><tr class="text-left border-b border-slate-200 text-slate-500"><th class="py-2">Subject</th><th>Present</th><th>Total</th><th>Percentage</th></tr></thead>
                <tbody>
                    <% if (attendanceRows.isEmpty()) { %>
                    <tr class="border-b border-slate-100"><td class="py-3" colspan="4">No attendance records found for the logged-in student.</td></tr>
                    <% } else { for (Map<String, Object> row : attendanceRows) { double pct = ((Double) row.get("percentage")).doubleValue(); %>
                    <tr class="border-b border-slate-100">
                        <td class="py-3"><%= row.get("subjectName") %></td>
                        <td><%= row.get("present") %></td>
                        <td><%= row.get("total") %></td>
                        <td class="<%= pct < 75 ? "text-rose-600" : "text-emerald-600" %>"><%= pct %>%</td>
                    </tr>
                    <% } } %>
                </tbody>
            </table>
        </div>
    </div>
</main>
<%@ include file="includes/footer.jsp" %>
