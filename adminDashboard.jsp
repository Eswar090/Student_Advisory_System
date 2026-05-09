<%@ page import="java.util.Map,java.util.List,java.util.ArrayList,com.student.dao.AdminDAO" %>
<%!
private double asDouble(Object value) {
    if (value instanceof Number) {
        return ((Number) value).doubleValue();
    }
    if (value == null) {
        return 0.0;
    }
    try {
        return Double.parseDouble(String.valueOf(value));
    } catch (Exception e) {
        return 0.0;
    }
}

private int asInt(Object value) {
    if (value instanceof Number) {
        return ((Number) value).intValue();
    }
    if (value == null) {
        return 0;
    }
    try {
        return Integer.parseInt(String.valueOf(value));
    } catch (Exception e) {
        return 0;
    }
}

private String oneDecimal(double value) {
    return String.format(java.util.Locale.US, "%.1f", value);
}
%>
<%
String sessionRole = session.getAttribute("role") != null ? session.getAttribute("role").toString() : "";
if (!"ADMIN".equalsIgnoreCase(sessionRole)) {
    response.sendRedirect(request.getContextPath() + "/login.jsp?error=1&role=admin");
    return;
}

String displayName = session.getAttribute("displayName") != null ? session.getAttribute("displayName").toString() : "System Admin";
AdminDAO adminDAO = new AdminDAO();
Map<String, Object> stats = adminDAO.getDashboardStats();

int totalStudents = asInt(stats.get("totalStudents"));
int totalFaculty = asInt(stats.get("totalFaculty"));
double overallAverage = asDouble(stats.get("overallAverage"));
double attendancePct = asDouble(stats.get("attendancePct"));
int highRiskStudents = asInt(stats.get("highRiskStudents"));
int backlogs = asInt(stats.get("backlogs"));

List<Map<String, Object>> semesterTrend = stats.get("semesterTrend") instanceof List
    ? (List<Map<String, Object>>) stats.get("semesterTrend")
    : new ArrayList<Map<String, Object>>();
List<Map<String, Object>> sectionPerformance = stats.get("sectionPerformance") instanceof List
    ? (List<Map<String, Object>>) stats.get("sectionPerformance")
    : new ArrayList<Map<String, Object>>();
Map<String, Integer> riskDistribution = stats.get("riskDistribution") instanceof Map
    ? (Map<String, Integer>) stats.get("riskDistribution")
    : null;

int lowRisk = riskDistribution != null ? asInt(riskDistribution.get("low")) : 0;
int mediumRisk = riskDistribution != null ? asInt(riskDistribution.get("medium")) : 0;
int highRisk = riskDistribution != null ? asInt(riskDistribution.get("high")) : 0;
int riskTotal = lowRisk + mediumRisk + highRisk;

String riskGradient = "conic-gradient(#cbd5e1 0deg 360deg)";
if (riskTotal > 0) {
    double lowEnd = (lowRisk * 360.0) / riskTotal;
    double mediumEnd = lowEnd + (mediumRisk * 360.0) / riskTotal;
    riskGradient =
        "conic-gradient(" +
        "#10b981 0deg " + oneDecimal(lowEnd) + "deg," +
        "#f59e0b " + oneDecimal(lowEnd) + "deg " + oneDecimal(mediumEnd) + "deg," +
        "#ef4444 " + oneDecimal(mediumEnd) + "deg 360deg)";
}

StringBuilder trendPoints = new StringBuilder();
double[] trendX = new double[semesterTrend.size()];
double[] trendY = new double[semesterTrend.size()];
for (int i = 0; i < semesterTrend.size(); i++) {
    Map<String, Object> row = semesterTrend.get(i);
    double value = Math.max(0.0, Math.min(100.0, asDouble(row.get("avgMarks"))));
    double x = semesterTrend.size() == 1 ? 390.0 : 40.0 + (700.0 * i / (semesterTrend.size() - 1));
    double y = 280.0 - (value * 2.2);
    trendX[i] = x;
    trendY[i] = y;
    if (i > 0) {
        trendPoints.append(' ');
    }
    trendPoints.append(oneDecimal(x)).append(',').append(oneDecimal(y));
}

request.setAttribute("pageTitle", "Institution Dashboard Overview");
request.setAttribute("bodyClass", "admin-shell");
request.setAttribute("bodyPage", "admin-dashboard");
request.setAttribute("headerVariant", "admin");
request.setAttribute("activePage", "admin-dashboard");
request.setAttribute("userRole", "admin");
request.setAttribute("userName", displayName);
%>
<%@ include file="includes/head.jsp" %>
<div class="flex min-h-screen">
    <%@ include file="includes/sidebar.jsp" %>
    <div class="flex-1 lg:pl-72">
        <%@ include file="includes/header.jsp" %>
        <main class="px-4 sm:px-6 py-6">
            <div class="rounded-2xl border border-slate-200/80 bg-gradient-to-r from-cyan-500/20 via-blue-500/20 to-indigo-500/20 p-5 sm:p-6 mb-6">
                <h1 class="text-2xl sm:text-3xl font-semibold text-slate-900">Institution Dashboard Overview</h1>
                <p class="mt-1 text-sm text-slate-700">Consolidated academic health across students, faculty, and sections.</p>
            </div>

            <div class="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
                <div class="overflow-hidden bg-gradient-to-br from-blue-500/20 to-blue-600/5 rounded-xl border border-slate-200">
                    <div class="px-5 py-4">
                        <p class="text-sm font-medium text-slate-700">Total Students</p>
                        <p class="mt-3 text-2xl font-semibold text-slate-900"><%= totalStudents %></p>
                    </div>
                </div>
                <div class="overflow-hidden bg-gradient-to-br from-teal-500/20 to-teal-600/5 rounded-xl border border-slate-200">
                    <div class="px-5 py-4">
                        <p class="text-sm font-medium text-slate-700">Total Faculty</p>
                        <p class="mt-3 text-2xl font-semibold text-slate-900"><%= totalFaculty %></p>
                    </div>
                </div>
                <div class="overflow-hidden bg-gradient-to-br from-violet-500/20 to-violet-600/5 rounded-xl border border-slate-200">
                    <div class="px-5 py-4">
                        <p class="text-sm font-medium text-slate-700">Overall GPA %</p>
                        <p class="mt-3 text-2xl font-semibold text-slate-900"><%= oneDecimal(overallAverage) %>%</p>
                    </div>
                </div>
                <div class="overflow-hidden bg-gradient-to-br from-emerald-500/20 to-emerald-600/5 rounded-xl border border-slate-200">
                    <div class="px-5 py-4">
                        <p class="text-sm font-medium text-slate-700">Overall Attendance %</p>
                        <p class="mt-3 text-2xl font-semibold text-slate-900"><%= oneDecimal(attendancePct) %>%</p>
                    </div>
                </div>
                <div class="overflow-hidden bg-gradient-to-br from-rose-500/20 to-rose-600/5 rounded-xl border border-slate-200">
                    <div class="px-5 py-4">
                        <p class="text-sm font-medium text-slate-700">High Risk Students</p>
                        <p class="mt-3 text-2xl font-semibold text-slate-900"><%= highRiskStudents %></p>
                    </div>
                </div>
                <div class="overflow-hidden bg-gradient-to-br from-amber-500/20 to-amber-600/5 rounded-xl border border-slate-200">
                    <div class="px-5 py-4">
                        <p class="text-sm font-medium text-slate-700">Total Backlogs</p>
                        <p class="mt-3 text-2xl font-semibold text-slate-900"><%= backlogs %></p>
                    </div>
                </div>
            </div>

            <div class="grid gap-4 mt-6 lg:grid-cols-2">
                <div class="rounded-xl border border-slate-200 bg-white p-4">
                    <h3 class="font-semibold mb-3">Semester GPA Trend</h3>
                    <% if (semesterTrend.isEmpty()) { %>
                    <div class="h-72 grid place-items-center text-sm text-slate-500">No semester performance data available yet.</div>
                    <% } else { %>
                    <svg viewBox="0 0 800 320" class="w-full h-72">
                        <line x1="40" y1="280" x2="760" y2="280" stroke="#cbd5e1" />
                        <line x1="40" y1="40" x2="40" y2="280" stroke="#cbd5e1" />
                        <% if (trendPoints.length() > 0) { %>
                        <polyline points="<%= trendPoints.toString() %>" fill="none" stroke="#0284c7" stroke-width="4" stroke-linecap="round" stroke-linejoin="round" />
                        <% } %>
                        <% for (int i = 0; i < semesterTrend.size(); i++) {
                            Map<String, Object> row = semesterTrend.get(i);
                        %>
                        <circle cx="<%= oneDecimal(trendX[i]) %>" cy="<%= oneDecimal(trendY[i]) %>" r="5" fill="#0284c7" />
                        <text x="<%= oneDecimal(trendX[i]) %>" y="304" text-anchor="middle" fill="#64748b" font-size="14"><%= row.get("label") %></text>
                        <text x="<%= oneDecimal(trendX[i]) %>" y="<%= oneDecimal(Math.max(24.0, trendY[i] - 10.0)) %>" text-anchor="middle" fill="#0f172a" font-size="13"><%= oneDecimal(asDouble(row.get("avgMarks"))) %>%</text>
                        <% } %>
                    </svg>
                    <% } %>
                </div>

                <div class="rounded-xl border border-slate-200 bg-white p-4">
                    <h3 class="font-semibold mb-3">Section-wise Performance</h3>
                    <% if (sectionPerformance.isEmpty()) { %>
                    <div class="h-72 grid place-items-center text-sm text-slate-500">No section performance data available yet.</div>
                    <% } else { %>
                    <div class="h-72 flex items-end justify-around gap-6 px-4 pb-4">
                        <% for (int i = 0; i < sectionPerformance.size(); i++) {
                            Map<String, Object> row = sectionPerformance.get(i);
                            double marksValue = Math.max(0.0, Math.min(100.0, asDouble(row.get("avgMarks"))));
                            double attendanceValue = Math.max(0.0, Math.min(100.0, asDouble(row.get("attendancePct"))));
                            int marksHeight = (int) Math.round(marksValue * 2.0);
                            int attendanceHeight = (int) Math.round(attendanceValue * 2.0);
                        %>
                        <div class="flex flex-col items-center gap-2 flex-1">
                            <div class="text-xs text-slate-500"><%= row.get("section") %></div>
                            <div class="w-full h-full flex items-end justify-center gap-3">
                                <div class="flex flex-col items-center justify-end">
                                    <div class="text-xs text-slate-600 mb-2"><%= oneDecimal(marksValue) %>%</div>
                                    <div class="w-10 bg-cyan-600 rounded-t-lg" style="height:<%= marksHeight %>px"></div>
                                </div>
                                <div class="flex flex-col items-center justify-end">
                                    <div class="text-xs text-slate-600 mb-2"><%= oneDecimal(attendanceValue) %>%</div>
                                    <div class="w-10 bg-indigo-600 rounded-t-lg" style="height:<%= attendanceHeight %>px"></div>
                                </div>
                            </div>
                            <div class="text-[11px] text-slate-500"><%= asInt(row.get("students")) %> students</div>
                        </div>
                        <% } %>
                    </div>
                    <div class="flex items-center justify-center gap-6 text-xs text-slate-600">
                        <div class="flex items-center gap-2"><span class="w-3 h-3 rounded bg-cyan-600 inline-block"></span> Avg Marks</div>
                        <div class="flex items-center gap-2"><span class="w-3 h-3 rounded bg-indigo-600 inline-block"></span> Attendance</div>
                    </div>
                    <% } %>
                </div>

                <div class="rounded-xl border border-slate-200 bg-white p-4 lg:col-span-2">
                    <h3 class="font-semibold mb-3">Risk Distribution</h3>
                    <div class="h-72 grid place-items-center">
                        <div class="relative w-72 h-72 rounded-full" style="background:<%= riskGradient %>;">
                            <% if (riskTotal == 0) { %>
                            <div class="absolute inset-0 grid place-items-center text-sm text-slate-500">No risk data</div>
                            <% } %>
                        </div>
                    </div>
                    <div class="mt-2 flex flex-wrap items-center justify-center gap-6 text-sm text-slate-600">
                        <div class="flex items-center gap-2"><span class="w-3 h-3 rounded bg-emerald-500 inline-block"></span> Low <strong class="text-slate-900"><%= lowRisk %></strong></div>
                        <div class="flex items-center gap-2"><span class="w-3 h-3 rounded bg-amber-500 inline-block"></span> Medium <strong class="text-slate-900"><%= mediumRisk %></strong></div>
                        <div class="flex items-center gap-2"><span class="w-3 h-3 rounded bg-red-500 inline-block"></span> High <strong class="text-slate-900"><%= highRisk %></strong></div>
                    </div>
                </div>
            </div>
        </main>
    </div>
</div>
</body>
</html>
