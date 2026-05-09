<%@ page import="java.util.List,java.util.Map,com.student.dao.FacultyDAO" %>
<%!
private Integer parseIntegerValue(String value) {
    try {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return Integer.valueOf(Integer.parseInt(value.trim()));
    } catch (Exception e) {
        return null;
    }
}
%>
<%
String sessionRole = session.getAttribute("role") != null ? session.getAttribute("role").toString() : "";
if (!"FACULTY".equalsIgnoreCase(sessionRole)) {
    response.sendRedirect(request.getContextPath() + "/login.jsp?error=1&role=faculty");
    return;
}

String loginUsername = session.getAttribute("username") != null ? session.getAttribute("username").toString() : "";
String displayName = session.getAttribute("displayName") != null ? session.getAttribute("displayName").toString() : "Faculty";
String profileSummary = session.getAttribute("profileSummary") != null ? session.getAttribute("profileSummary").toString() : "";

FacultyDAO facultyDAO = new FacultyDAO();
Integer selectedSemester = parseIntegerValue(request.getParameter("semester"));
String selectedSection = request.getParameter("section") != null ? request.getParameter("section").trim() : "";
Map<String, Object> dashboard = facultyDAO.getFacultyDashboard(loginUsername, selectedSemester, selectedSection);
@SuppressWarnings("unchecked")
List<Integer> semesters = (List<Integer>) dashboard.get("semesters");
@SuppressWarnings("unchecked")
List<String> sections = (List<String>) dashboard.get("sections");
@SuppressWarnings("unchecked")
List<Map<String, Object>> assignedCourses = (List<Map<String, Object>>) dashboard.get("assignedCourses");
if (semesters == null) semesters = new java.util.ArrayList<Integer>();
if (sections == null) sections = new java.util.ArrayList<String>();
if (assignedCourses == null) assignedCourses = new java.util.ArrayList<Map<String, Object>>();
if (selectedSemester == null) {
    selectedSemester = Integer.valueOf(4);
    dashboard = facultyDAO.getFacultyDashboard(loginUsername, selectedSemester, selectedSection);
    sections = (List<String>) dashboard.get("sections");
    if (sections == null) sections = new java.util.ArrayList<String>();
}
if (selectedSection == null || selectedSection.isEmpty()) {
    selectedSection = "CSE-A";
    dashboard = facultyDAO.getFacultyDashboard(loginUsername, selectedSemester, selectedSection);
}

request.setAttribute("pageTitle", "Faculty Dashboard");
request.setAttribute("bodyClass", "min-h-screen bg-gradient-to-b from-slate-50 via-white to-slate-100 text-gray-900 flex flex-col");
request.setAttribute("bodyPage", "faculty-dashboard");
request.setAttribute("headerVariant", "default");
request.setAttribute("activePage", "faculty-dashboard");
request.setAttribute("userRole", "faculty");
request.setAttribute("userName", displayName);
request.setAttribute("userSummary", profileSummary);
%>
<%@ include file="includes/head.jsp" %>
<%@ include file="includes/header.jsp" %>
<main class="flex-1 max-w-7xl mx-auto w-full px-4 sm:px-6 lg:px-8 py-6">
    <div class="space-y-5">
        <section class="rounded-3xl p-6 sm:p-8 bg-gradient-to-r from-indigo-700 via-blue-700 to-cyan-700 text-white shadow-xl">
            <h1 class="text-3xl font-semibold">Faculty Dashboard</h1>
            <p class="text-blue-100 mt-2">Class-level analytics for data-driven academic intervention.</p>
        </section>
        <form method="get" class="rounded-2xl border border-slate-200 bg-white p-4 grid md:grid-cols-2 gap-3">
            <label class="text-sm">
                <span class="text-slate-600">Semester</span>
                <select name="semester" class="w-full mt-1 rounded-xl border border-slate-300 bg-transparent px-3 py-2.5" onchange="this.form.submit()">
                    <% for (int semester = 1; semester <= 8; semester++) { %>
                    <option value="<%= semester %>" <%= selectedSemester != null && selectedSemester.intValue() == semester ? "selected" : "" %>>Semester <%= semester %></option>
                    <% } %>
                </select>
            </label>
            <label class="text-sm">
                <span class="text-slate-600">Section</span>
                <select name="section" class="w-full mt-1 rounded-xl border border-slate-300 bg-transparent px-3 py-2.5" onchange="this.form.submit()">
                    <% String[] sectionOptions = { "CSE-A", "CSE-B", "CSE-C" }; for (int i = 0; i < sectionOptions.length; i++) { String sectionValue = sectionOptions[i]; %>
                    <option value="<%= sectionValue %>" <%= sectionValue.equalsIgnoreCase(selectedSection) ? "selected" : "" %>><%= sectionValue %></option>
                    <% } %>
                </select>
            </label>
        </form>
        <div class="grid sm:grid-cols-2 lg:grid-cols-5 gap-4">
            <div class="rounded-xl border border-slate-200 bg-white p-4"><p class="text-sm text-slate-500">Total Students</p><p class="text-2xl font-semibold mt-1 text-blue-600"><%= dashboard.get("totalStudents") %></p></div>
            <div class="rounded-xl border border-slate-200 bg-white p-4"><p class="text-sm text-slate-500">Class Average %</p><p class="text-2xl font-semibold mt-1 text-blue-600"><%= dashboard.get("classAverage") %>%</p></div>
            <div class="rounded-xl border border-slate-200 bg-white p-4"><p class="text-sm text-slate-500">Class Attendance %</p><p class="text-2xl font-semibold mt-1 text-blue-600"><%= dashboard.get("attendancePct") %>%</p></div>
            <div class="rounded-xl border border-slate-200 bg-white p-4"><p class="text-sm text-slate-500">Fail Count</p><p class="text-2xl font-semibold mt-1 text-emerald-600"><%= dashboard.get("failCount") %></p></div>
            <div class="rounded-xl border border-slate-200 bg-white p-4"><p class="text-sm text-slate-500">Risk Level</p><p class="text-2xl font-semibold mt-1 text-emerald-600"><%= dashboard.get("riskLevel") %></p></div>
        </div>
        <div class="grid md:grid-cols-3 gap-4">
            <div class="rounded-xl border border-slate-200 bg-white p-4"><p class="text-sm text-slate-500">Marks Improvement</p><p class="text-xl font-semibold mt-2 text-emerald-600"><%= dashboard.get("marksImprovement") %>%</p></div>
            <div class="rounded-xl border border-slate-200 bg-white p-4"><p class="text-sm text-slate-500">Attendance Change</p><p class="text-xl font-semibold mt-2 text-emerald-600"><%= dashboard.get("attendanceChange") %>%</p></div>
            <div class="rounded-xl border border-slate-200 bg-white p-4"><p class="text-sm text-slate-500">GPA Difference</p><p class="text-xl font-semibold mt-2 text-emerald-600"><%= dashboard.get("gpaDifference") %></p></div>
        </div>
        <div class="rounded-xl border border-slate-200 bg-white p-4">
            <h3 class="font-semibold mb-3">Assigned Subjects</h3>
            <div class="flex flex-wrap gap-2">
                <% if (assignedCourses.isEmpty()) { %>
                <span class="text-sm text-slate-500">No subjects assigned yet.</span>
                <% } else { for (int i = 0; i < assignedCourses.size(); i++) { Map<String, Object> course = assignedCourses.get(i); %>
                <span class="px-3 py-1.5 rounded-full bg-blue-50 text-blue-700 text-sm border border-blue-100"><%= course.get("courseDisplayName") != null ? course.get("courseDisplayName") : course.get("courseName") %></span>
                <% } } %>
            </div>
        </div>
    </div>
</main>
<%@ include file="includes/footer.jsp" %>
