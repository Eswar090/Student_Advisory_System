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
Map<String, Object> advisory = studentDAO.getStudentAdvisory(loginUsername);
@SuppressWarnings("unchecked")
List<Map<String, Object>> prioritySubjects = (List<Map<String, Object>>) advisory.get("prioritySubjects");
if (prioritySubjects == null) {
    prioritySubjects = new java.util.ArrayList<Map<String, Object>>();
}
@SuppressWarnings("unchecked")
List<String> recommendations = (List<String>) advisory.get("recommendations");
if (recommendations == null) {
    recommendations = new java.util.ArrayList<String>();
}
@SuppressWarnings("unchecked")
List<Map<String, Object>> studyPlan = (List<Map<String, Object>>) advisory.get("studyPlan");
if (studyPlan == null) {
    studyPlan = new java.util.ArrayList<Map<String, Object>>();
}

String riskLabel = advisory.get("riskLabel") != null ? advisory.get("riskLabel").toString() : "Low";
int riskScore = advisory.get("riskScore") != null ? ((Integer) advisory.get("riskScore")).intValue() : 0;
String weakSubject = advisory.get("weakSubject") != null ? advisory.get("weakSubject").toString() : "No subjects available";
double weakAverage = advisory.get("weakAverage") != null ? ((Double) advisory.get("weakAverage")).doubleValue() : 0.0;
double attendanceRate = advisory.get("attendanceRate") != null ? ((Double) advisory.get("attendanceRate")).doubleValue() : 0.0;
double overallAverage = advisory.get("overallAverage") != null ? ((Double) advisory.get("overallAverage")).doubleValue() : 0.0;
double recommendedHours = advisory.get("recommendedHours") != null ? ((Double) advisory.get("recommendedHours")).doubleValue() : 2.5;
String alertClass = "High".equalsIgnoreCase(riskLabel) ? "text-rose-600" : "text-emerald-600";
String alertMessage = "High".equalsIgnoreCase(riskLabel)
    ? "Immediate intervention recommended based on marks and attendance."
    : ("Medium".equalsIgnoreCase(riskLabel)
        ? "Focused improvement recommended for the next two study cycles."
        : "No critical intervention required this week.");

request.setAttribute("pageTitle", "Learning Advisory");
request.setAttribute("bodyClass", "min-h-screen bg-gradient-to-b from-slate-50 via-white to-slate-100 text-gray-900 flex flex-col");
request.setAttribute("bodyPage", "student-advisory");
request.setAttribute("headerVariant", "default");
request.setAttribute("activePage", "student-advisory");
request.setAttribute("userRole", "student");
request.setAttribute("userName", displayName);
request.setAttribute("userSummary", "Average: " + overallAverage + "%<br>Attendance: " + attendanceRate + "%<br>Risk: " + riskLabel);
%>
<%@ include file="includes/head.jsp" %>
<%@ include file="includes/header.jsp" %>
<main class="flex-1 max-w-7xl mx-auto w-full px-4 sm:px-6 lg:px-8 py-6">
    <div class="space-y-6">
        <section class="rounded-3xl p-6 sm:p-8 bg-gradient-to-r from-fuchsia-600 via-violet-600 to-blue-600 text-white shadow-xl border border-indigo-300/40">
            <div class="flex flex-wrap gap-3 items-start justify-between">
                <div>
                    <h1 class="text-3xl font-semibold">Learning Advisory</h1>
                    <p class="text-violet-100 mt-2">AI-simulated recommendations tailored to your risk profile and semester trend.</p>
                </div>
                <a href="<%= request.getContextPath() %>/advisory-pdf" class="inline-flex items-center gap-2 rounded-xl bg-white/95 text-indigo-700 px-4 py-2 font-medium hover:bg-white">Download Advisory as PDF</a>
            </div>
        </section>

        <div class="grid lg:grid-cols-3 gap-5">
            <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
                <h2 class="font-semibold mb-3">Risk Score Meter</h2>
                <div class="flex items-center gap-4">
                    <div class="w-28 h-28 rounded-full border-[12px] border-orange-400 grid place-items-center text-3xl font-semibold"><%= riskScore %></div>
                    <div>
                        <p class="inline-flex px-3 py-1 rounded-full text-sm font-medium bg-orange-100 text-orange-700"><%= riskLabel %> Risk</p>
                        <p class="text-xs text-slate-500 mt-2">Score range: 0-100</p>
                    </div>
                </div>
                <p class="text-sm mt-2 font-medium text-orange-600"><%= riskLabel %> Risk</p>
            </div>
            <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
                <h2 class="font-semibold mb-3">Performance Trend Insight</h2>
                <div class="text-sm space-y-2">
                    <p class="font-semibold text-emerald-500"><%= overallAverage %>%</p>
                    <p class="text-slate-700">Current average is <%= overallAverage %>%. Attendance is at <%= attendanceRate %>%.</p>
                    <p class="text-slate-500">Recommended weekly focus: <%= weakSubject %></p>
                    <p class="text-slate-500">Suggested study hours: <%= recommendedHours %> hrs</p>
                </div>
            </div>
            <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
                <h2 class="font-semibold mb-3">Advisory Logic Breakdown</h2>
                <ul class="space-y-2 text-sm">
                    <li class="rounded-lg border border-indigo-100 bg-indigo-50/70 p-2">
                        <p class="font-medium">Attendance evaluation</p>
                        <p class="text-slate-600 mt-1">Current attendance: <%= attendanceRate %>%</p>
                    </li>
                    <li class="rounded-lg border border-indigo-100 bg-indigo-50/70 p-2">
                        <p class="font-medium">Weakest subject</p>
                        <p class="text-slate-600 mt-1"><%= weakSubject %> - <%= weakAverage %>%</p>
                    </li>
                    <li class="rounded-lg border border-indigo-100 bg-indigo-50/70 p-2">
                        <p class="font-medium">Current academic average</p>
                        <p class="text-slate-600 mt-1"><%= overallAverage %>%</p>
                    </li>
                    <li class="rounded-lg border border-indigo-100 bg-indigo-50/70 p-2">
                        <p class="font-medium">Risk score</p>
                        <p class="text-slate-600 mt-1"><%= riskScore %>/100</p>
                    </li>
                </ul>
            </div>
        </div>

        <div class="grid lg:grid-cols-2 gap-5">
            <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
                <h2 class="font-semibold mb-3">Prioritized Subjects</h2>
                <ul class="space-y-2 text-sm">
                    <% if (prioritySubjects.isEmpty()) { %>
                    <li class="flex justify-between border-b border-slate-100 pb-2"><span>No subjects available</span><strong>0.0%</strong></li>
                    <% } else { for (int i = 0; i < prioritySubjects.size(); i++) { Map<String, Object> subject = prioritySubjects.get(i); %>
                    <li class="flex justify-between border-b border-slate-100 pb-2">
                        <span><%= subject.get("subjectName") %></span>
                        <strong><%= subject.get("average") %>%</strong>
                    </li>
                    <% } } %>
                </ul>
            </div>
            <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
                <h2 class="font-semibold mb-3">Recommended Weekly Study Hours</h2>
                <ul class="space-y-2 text-sm">
                    <% if (prioritySubjects.isEmpty()) { %>
                    <li class="flex justify-between border-b border-slate-100 pb-2"><span>No subjects available</span><strong><%= recommendedHours %> hrs</strong></li>
                    <% } else { for (int i = 0; i < prioritySubjects.size(); i++) { Map<String, Object> subject = prioritySubjects.get(i); %>
                    <li class="flex justify-between border-b border-slate-100 pb-2">
                        <span><%= subject.get("subjectName") %></span>
                        <strong><%= subject.get("weeklyHours") %> hrs</strong>
                    </li>
                    <% } } %>
                </ul>
            </div>
            <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
                <h2 class="font-semibold mb-3">Actionable Recommendations</h2>
                <ul class="list-disc pl-5 space-y-2 text-sm">
                    <% if (recommendations.isEmpty()) { %>
                    <li>Maintain your current pace and keep weekly revision sessions consistent.</li>
                    <% } else { for (int i = 0; i < recommendations.size(); i++) { %>
                    <li><%= recommendations.get(i) %></li>
                    <% } } %>
                </ul>
            </div>
            <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
                <h2 class="font-semibold mb-3">Intervention Alerts</h2>
                <p class="text-sm <%= alertClass %>"><%= alertMessage %></p>
            </div>
        </div>

        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
            <h2 class="font-semibold mb-3">Weekly Study Plan Schedule</h2>
            <div class="grid md:grid-cols-2 xl:grid-cols-3 gap-3">
                <% for (int i = 0; i < studyPlan.size(); i++) { Map<String, Object> row = studyPlan.get(i); %>
                <div class="rounded-xl border border-cyan-100 bg-cyan-50/70 p-3 text-sm">
                    <p class="font-semibold text-slate-900"><%= row.get("day") %></p>
                    <p class="text-slate-700 mt-3"><%= row.get("subjectName") %></p>
                    <p class="text-slate-500 mt-2"><%= row.get("hours") %> hrs</p>
                </div>
                <% } %>
            </div>
        </div>
    </div>
</main>
<%@ include file="includes/footer.jsp" %>
