<%@ page import="java.util.List,java.util.Map,com.student.dao.FacultyDAO" %>
<%!
private long parseLongValue(String value, long fallback) {
    try {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return Long.parseLong(value.trim());
    } catch (Exception e) {
        return fallback;
    }
}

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

String saved = request.getParameter("saved");
String loginUsername = session.getAttribute("username") != null ? session.getAttribute("username").toString() : "";
String displayName = session.getAttribute("displayName") != null ? session.getAttribute("displayName").toString() : "Faculty";
String profileSummary = session.getAttribute("profileSummary") != null ? session.getAttribute("profileSummary").toString() : "";

FacultyDAO facultyDAO = new FacultyDAO();
List<Map<String, Object>> assignedCourses = facultyDAO.getAssignedCourses(loginUsername);
long selectedCourseId = parseLongValue(request.getParameter("subjectId"), assignedCourses.isEmpty() ? 0L : ((Long) assignedCourses.get(0).get("courseId")).longValue());
List<Integer> semesters = facultyDAO.getFacultySemesters(loginUsername, selectedCourseId > 0L ? Long.valueOf(selectedCourseId) : null);
Integer selectedSemester = parseIntegerValue(request.getParameter("semester"));
if (selectedSemester == null) {
    selectedSemester = Integer.valueOf(4);
}
List<String> sections = facultyDAO.getFacultySections(loginUsername, selectedCourseId > 0L ? Long.valueOf(selectedCourseId) : null, selectedSemester);
String selectedSection = request.getParameter("section") != null ? request.getParameter("section").toString().trim() : "";
if (selectedSection.isEmpty()) {
    selectedSection = "CSE-A";
}
List<Map<String, Object>> students = facultyDAO.getStudentsForAttendanceEntry(
    loginUsername,
    selectedCourseId > 0L ? Long.valueOf(selectedCourseId) : null,
    selectedSemester,
    selectedSection
);
int presentCount = 0;
for (int i = 0; i < students.size(); i++) {
    if ("P".equalsIgnoreCase(String.valueOf(students.get(i).get("status")))) {
        presentCount++;
    }
}
int totalCount = students.size();
int presentPercentage = totalCount == 0 ? 0 : (int) Math.round((presentCount * 100.0) / totalCount);

request.setAttribute("pageTitle", "Bulk Attendance Entry");
request.setAttribute("bodyClass", "min-h-screen bg-gradient-to-b from-slate-50 via-white to-slate-100 text-gray-900 flex flex-col");
request.setAttribute("bodyPage", "faculty-attendance");
request.setAttribute("headerVariant", "default");
request.setAttribute("activePage", "faculty-attendance");
request.setAttribute("userRole", "faculty");
request.setAttribute("userName", displayName);
request.setAttribute("userSummary", profileSummary);
%>
<%@ include file="includes/head.jsp" %>
<%@ include file="includes/header.jsp" %>
<main class="flex-1 max-w-7xl mx-auto w-full px-4 sm:px-6 lg:px-8 py-6">
    <div class="space-y-5">
        <section class="rounded-3xl p-6 sm:p-8 bg-gradient-to-r from-emerald-700 via-teal-700 to-cyan-700 text-white shadow-xl">
            <h1 class="text-3xl font-semibold">Bulk Attendance Entry</h1>
            <p class="text-emerald-100 mt-2">Mark attendance for the full class in one realistic faculty workflow.</p>
        </section>

        <% if ("1".equals(saved)) { %>
        <p class="text-sm text-emerald-600">Attendance saved to Oracle successfully.</p>
        <% } else if ("0".equals(saved)) { %>
        <p class="text-sm text-rose-600">Unable to save one or more attendance records.</p>
        <% } %>

        <form method="get" class="rounded-2xl border border-slate-200 bg-white p-4 grid md:grid-cols-3 gap-3">
            <label class="text-sm">
                <span class="text-slate-600">Semester</span>
                <select name="semester" class="w-full mt-1 rounded-xl border border-slate-300 bg-transparent px-3 py-2.5" onchange="this.form.submit()">
                    <% for (int semester = 1; semester <= 8; semester++) { %>
                    <option value="<%= semester %>" <%= selectedSemester != null && selectedSemester.intValue() == semester ? "selected" : "" %>>Semester <%= semester %></option>
                    <% } %>
                </select>
            </label>
            <label class="text-sm">
                <span class="text-slate-600">Subject</span>
                <select name="subjectId" class="w-full mt-1 rounded-xl border border-slate-300 bg-transparent px-3 py-2.5" onchange="this.form.submit()">
                    <% if (assignedCourses.isEmpty()) { %>
                    <option value="">No subjects assigned</option>
                    <% } else { for (int i = 0; i < assignedCourses.size(); i++) { Map<String, Object> course = assignedCourses.get(i); long courseId = ((Long) course.get("courseId")).longValue(); %>
                    <option value="<%= courseId %>" <%= selectedCourseId == courseId ? "selected" : "" %>><%= course.get("courseDisplayName") != null ? course.get("courseDisplayName") : course.get("courseName") %></option>
                    <% } } %>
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

        <form action="<%= request.getContextPath() %>/faculty-data" method="post" class="space-y-5">
            <input type="hidden" name="action" value="saveAttendance" />
            <input type="hidden" name="returnPage" value="facultyAttendanceEntry.jsp" />
            <input type="hidden" name="subjectId" value="<%= selectedCourseId %>" />
            <input type="hidden" name="semester" value="<%= selectedSemester == null ? "" : selectedSemester %>" />
            <input type="hidden" name="section" value="<%= selectedSection %>" />

            <div class="flex flex-wrap items-center gap-2">
                <button type="button" id="markAllPresent" class="inline-flex items-center gap-2 rounded-lg bg-emerald-600 hover:bg-emerald-700 text-white px-3 py-2 text-sm">Mark All Present</button>
                <button type="button" id="markAllAbsent" class="inline-flex items-center gap-2 rounded-lg bg-rose-600 hover:bg-rose-700 text-white px-3 py-2 text-sm">Mark All Absent</button>
                <span class="ml-auto text-sm inline-flex items-center gap-2 px-3 py-1.5 rounded-full bg-blue-50 text-blue-700 border border-blue-100" id="attendanceSummary">Present: <%= presentCount %>/<%= totalCount %> (<%= presentPercentage %>%)</span>
            </div>

            <div class="rounded-2xl border border-slate-200 bg-white overflow-hidden">
                <div class="table-scroll">
                    <table class="w-full text-sm">
                        <thead class="sticky top-0 z-10 bg-slate-100 text-slate-700">
                            <tr>
                                <th class="text-left px-3 py-3">Student ID</th>
                                <th class="text-left px-3 py-3">Name</th>
                                <th class="text-left px-3 py-3">Status</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% if (students.isEmpty()) { %>
                            <tr class="border-b border-slate-100">
                                <td class="px-3 py-3" colspan="3">No students found for the selected subject, semester, and section.</td>
                            </tr>
                            <% } else { for (int i = 0; i < students.size(); i++) {
                                Map<String, Object> student = students.get(i);
                                boolean present = "P".equalsIgnoreCase(String.valueOf(student.get("status")));
                            %>
                            <tr data-attendance-row data-present="<%= present ? "true" : "false" %>" class="border-b border-slate-100">
                                <td class="px-3 py-2 font-medium">
                                    <%= student.get("studentLabel") %>
                                    <input type="hidden" name="studentId" value="<%= student.get("studentId") %>" />
                                </td>
                                <td class="px-3 py-2"><%= student.get("studentName") %></td>
                                <td class="px-3 py-2">
                                    <input type="hidden" name="status" value="<%= present ? "P" : "A" %>" data-attendance-status />
                                    <div class="inline-flex rounded-lg overflow-hidden border border-slate-300">
                                        <button type="button" data-attendance-toggle="present" class="px-3 py-1.5 text-xs <%= present ? "bg-emerald-600 text-white" : "bg-transparent" %>">Present</button>
                                        <button type="button" data-attendance-toggle="absent" class="px-3 py-1.5 text-xs <%= present ? "bg-transparent" : "bg-rose-600 text-white" %>">Absent</button>
                                    </div>
                                </td>
                            </tr>
                            <% } } %>
                        </tbody>
                    </table>
                </div>
            </div>

            <button type="submit" class="inline-flex items-center gap-2 rounded-xl bg-cyan-600 hover:bg-cyan-700 text-white px-5 py-2.5">Save Attendance</button>
        </form>
    </div>
</main>
<%@ include file="includes/footer.jsp" %>
