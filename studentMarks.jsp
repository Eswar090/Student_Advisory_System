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
List<Map<String, Object>> marks = studentDAO.getStudentMarks(loginUsername);
double overallAverage = 0.0;
String overallGrade = "NA";
if (!marks.isEmpty()) {
    for (Map<String, Object> row : marks) {
        overallAverage += ((Double) row.get("average")).doubleValue();
    }
    overallAverage = Math.round((overallAverage / marks.size()) * 10.0) / 10.0;
    overallGrade = StudentDAO.calculateGrade(overallAverage);
}

request.setAttribute("pageTitle", "My Marks");
request.setAttribute("bodyClass", "min-h-screen bg-gradient-to-b from-slate-50 via-white to-slate-100 text-gray-900 flex flex-col");
request.setAttribute("bodyPage", "student-marks");
request.setAttribute("headerVariant", "default");
request.setAttribute("activePage", "student-marks");
request.setAttribute("userRole", "student");
request.setAttribute("userName", displayName);
request.setAttribute("userSummary", "Average: " + overallAverage + "%");
%>
<%@ include file="includes/head.jsp" %>
<%@ include file="includes/header.jsp" %>
<main class="flex-1 max-w-7xl mx-auto w-full px-4 sm:px-6 lg:px-8 py-6">
    <div class="space-y-5">
        <section class="rounded-3xl p-6 sm:p-8 bg-gradient-to-r from-fuchsia-600 via-violet-600 to-blue-600 text-white shadow-xl"><h1 class="text-3xl font-semibold">My Marks</h1><p class="text-violet-100 mt-2">Academic performance report across all subjects.</p></section>
        <div class="grid md:grid-cols-3 gap-4">
            <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm"><p class="text-sm text-slate-500">Overall Average</p><p class="text-2xl font-semibold mt-1"><%= overallAverage %>%</p></div>
            <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm"><p class="text-sm text-slate-500">Overall Grade</p><p class="text-2xl font-semibold mt-1"><%= overallGrade %></p></div>
            <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm"><p class="text-sm text-slate-500">Total Subjects</p><p class="text-2xl font-semibold mt-1"><%= marks.size() %></p></div>
        </div>
        <div class="rounded-2xl border border-slate-200 bg-white p-4 overflow-x-auto shadow-sm">
            <h2 class="font-semibold mb-4">Subject-wise Performance</h2>
            <table class="w-full text-sm">
                <thead><tr class="text-left border-b border-slate-200 text-slate-500"><th class="py-2">Subject</th><th>Test1</th><th>Test2</th><th>Final</th><th>Average</th><th>Grade</th></tr></thead>
                <tbody>
                    <% if (marks.isEmpty()) { %>
                    <tr class="border-b border-slate-100"><td class="py-3" colspan="6">No marks found for the logged-in student.</td></tr>
                    <% } else { for (Map<String, Object> row : marks) { %>
                    <tr class="border-b border-slate-100">
                        <td class="py-3"><%= row.get("subjectName") %></td>
                        <td><%= row.get("test1") %></td>
                        <td><%= row.get("test2") %></td>
                        <td><%= row.get("finalExam") %></td>
                        <td><%= row.get("average") %></td>
                        <td><span class="px-2 py-1 rounded-full text-xs bg-blue-50 text-blue-700"><%= row.get("grade") %></span></td>
                    </tr>
                    <% } } %>
                </tbody>
            </table>
        </div>
    </div>
</main>
<%@ include file="includes/footer.jsp" %>
