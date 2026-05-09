<%@ page import="java.util.List,java.util.Map,com.student.dao.StudentDAO" %>
<%
String sessionRole = session.getAttribute("role") != null ? session.getAttribute("role").toString() : "";
if (!"STUDENT".equalsIgnoreCase(sessionRole)) {
    response.sendRedirect(request.getContextPath() + "/login.jsp?error=1&role=student");
    return;
}

String loginUsername = session.getAttribute("username") != null ? session.getAttribute("username").toString() : "";
StudentDAO studentDAO = new StudentDAO();
Map<String, Object> dashboard = studentDAO.getStudentDashboard(loginUsername);
@SuppressWarnings("unchecked")
List<Map<String, Object>> facultyList = (List<Map<String, Object>>) dashboard.get("facultyList");
if (facultyList == null) {
    facultyList = new java.util.ArrayList<Map<String, Object>>();
}

String displayName = dashboard.get("name") != null ? dashboard.get("name").toString() : "Student";
String section = dashboard.get("section") != null ? dashboard.get("section").toString() : "N/A";
String semester = dashboard.get("semester") != null ? dashboard.get("semester").toString() : "-";
double attendanceRate = dashboard.get("attendanceRate") != null ? ((Double) dashboard.get("attendanceRate")).doubleValue() : 0.0;
double overallAverage = dashboard.get("overallAverage") != null ? ((Double) dashboard.get("overallAverage")).doubleValue() : 0.0;
String riskLabel = dashboard.get("riskLabel") != null ? dashboard.get("riskLabel").toString() : "Low";
int classStrength = dashboard.get("classStrength") != null ? ((Integer) dashboard.get("classStrength")).intValue() : 0;
String coordinator = dashboard.get("coordinator") != null ? dashboard.get("coordinator").toString() : "Faculty Coordinator";

request.setAttribute("pageTitle", "Student Section Overview");
request.setAttribute("bodyClass", "min-h-screen bg-gradient-to-b from-slate-50 via-white to-slate-100 text-gray-900 flex flex-col");
request.setAttribute("bodyPage", "student-overview");
request.setAttribute("headerVariant", "default");
request.setAttribute("activePage", "student-overview");
request.setAttribute("userRole", "student");
request.setAttribute("userName", displayName);
request.setAttribute("userSummary", "Average: " + overallAverage + "%<br>Attendance: " + attendanceRate + "%<br>Risk: " + riskLabel);
%>
<%@ include file="includes/head.jsp" %>
<%@ include file="includes/header.jsp" %>
<main class="flex-1 max-w-7xl mx-auto w-full px-4 sm:px-6 lg:px-8 py-6">
    <div class="space-y-5">
        <section class="rounded-3xl p-6 sm:p-8 bg-gradient-to-r from-indigo-700 via-blue-700 to-cyan-700 text-white shadow-xl">
            <h1 class="text-3xl font-semibold">Student Section Overview</h1>
            <p class="text-blue-100 mt-2">Welcome <%= displayName %> - your faculty mapping and office support details.</p>
        </section>
        <div class="grid sm:grid-cols-3 gap-4">
            <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm">
                <p class="text-sm text-slate-500">Section</p>
                <p class="text-lg font-semibold mt-1"><%= section %> - Semester <%= semester %></p>
            </div>
            <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm">
                <p class="text-sm text-slate-500">Class Strength</p>
                <p class="text-lg font-semibold mt-1"><%= classStrength %> Students</p>
            </div>
            <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm">
                <p class="text-sm text-slate-500">Coordinator</p>
                <p class="text-lg font-semibold mt-1"><%= coordinator %></p>
            </div>
        </div>
        <div class="grid md:grid-cols-2 xl:grid-cols-3 gap-4">
            <% if (facultyList.isEmpty()) { %>
            <article class="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm md:col-span-2 xl:col-span-3">
                <h2 class="text-lg font-semibold">No registered faculty mapping found yet</h2>
                <p class="text-sm text-slate-500 mt-2">Once faculty subjects are registered, the assigned faculty list will appear here.</p>
            </article>
            <% } else { for (int i = 0; i < facultyList.size(); i++) {
                Map<String, Object> faculty = facultyList.get(i);
            %>
            <article class="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
                <h2 class="text-lg font-semibold"><%= faculty.get("facultyName") %></h2>
                <p class="text-sm text-slate-500 mt-1"><%= faculty.get("courseName") %></p>
                <div class="mt-4 space-y-2 text-sm">
                    <p class="text-slate-600"><%= faculty.get("facultyEmail") %></p>
                    <p class="text-slate-600"><%= faculty.get("officeHours") %></p>
                </div>
            </article>
            <% } } %>
        </div>
    </div>
</main>
<%@ include file="includes/footer.jsp" %>
