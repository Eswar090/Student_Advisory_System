<%
request.setAttribute("pageTitle", "EduPulse");
request.setAttribute("bodyClass", "min-h-screen bg-gradient-to-b from-slate-50 via-white to-slate-100 text-gray-900 flex flex-col");
request.setAttribute("bodyPage", "home");
request.setAttribute("headerVariant", "guest");
request.setAttribute("activePage", "home");
String homeSessionRole = session.getAttribute("role") != null ? session.getAttribute("role").toString() : "";
String dashboardHref = "login.jsp";
if ("ADMIN".equalsIgnoreCase(homeSessionRole)) {
    dashboardHref = "adminDashboard.jsp";
} else if ("FACULTY".equalsIgnoreCase(homeSessionRole)) {
    dashboardHref = "facultyDashboard.jsp";
} else if ("STUDENT".equalsIgnoreCase(homeSessionRole)) {
    dashboardHref = "studentDashboard.jsp";
}
%>
<%@ include file="includes/head.jsp" %>
<%@ include file="includes/header.jsp" %>
<main class="flex-1 max-w-7xl mx-auto w-full px-4 sm:px-6 lg:px-8 py-6">
    <div class="space-y-16 py-10">
        <section id="about" class="relative overflow-hidden rounded-3xl border border-slate-200 bg-gradient-to-br from-sky-50 via-indigo-50 to-blue-100 p-8 sm:p-12">
            <div class="absolute -top-16 -right-16 w-56 h-56 rounded-full bg-blue-400/20 blur-3xl"></div>
            <div class="absolute -bottom-20 -left-20 w-64 h-64 rounded-full bg-indigo-500/20 blur-3xl"></div>
            <div class="relative grid lg:grid-cols-2 gap-10 items-center">
                <div>
                    <h1 class="text-4xl sm:text-5xl font-semibold leading-tight text-slate-900">Smart Student Performance &amp; Learning Advisory System</h1>
                    <p class="mt-5 text-slate-600 max-w-2xl leading-7">
                        Track marks, attendance, risk signals, and personalized advisory insights in one modern and
                        interactive dashboard experience.
                    </p>
                    <div class="mt-8 flex flex-wrap gap-3">
                        <a href="login.jsp" class="inline-flex items-center gap-2 rounded-xl bg-blue-600 hover:bg-blue-700 text-white px-5 py-3 shadow-lg shadow-blue-600/30">
                            Get Started
                            <span>&rarr;</span>
                        </a>
                        <a href="<%= dashboardHref %>" class="inline-flex items-center gap-2 rounded-xl bg-white/80 border border-slate-300 px-5 py-3 text-slate-800">
                            View Dashboard
                        </a>
                    </div>
                </div>
                <div class="grid grid-cols-2 gap-4">
                    <div class="rounded-2xl border border-white/60 bg-white/80 p-4 backdrop-blur"><div class="w-8 h-8 rounded-lg bg-blue-100 text-blue-600 grid place-items-center mb-3"></div><p class="text-sm text-slate-500">Performance Accuracy</p><p class="text-xl font-semibold mt-1">94%</p></div>
                    <div class="rounded-2xl border border-white/60 bg-white/80 p-4 backdrop-blur"><div class="w-8 h-8 rounded-lg bg-blue-100 text-blue-600 grid place-items-center mb-3"></div><p class="text-sm text-slate-500">Early Risk Detection</p><p class="text-xl font-semibold mt-1">89%</p></div>
                    <div class="rounded-2xl border border-white/60 bg-white/80 p-4 backdrop-blur"><div class="w-8 h-8 rounded-lg bg-blue-100 text-blue-600 grid place-items-center mb-3"></div><p class="text-sm text-slate-500">Faculty Productivity</p><p class="text-xl font-semibold mt-1">+42%</p></div>
                    <div class="rounded-2xl border border-white/60 bg-white/80 p-4 backdrop-blur"><div class="w-8 h-8 rounded-lg bg-blue-100 text-blue-600 grid place-items-center mb-3"></div><p class="text-sm text-slate-500">Student Engagement</p><p class="text-xl font-semibold mt-1">+58%</p></div>
                </div>
            </div>
        </section>
        <section id="features" class="grid md:grid-cols-3 gap-5">
            <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm"><h3 class="font-semibold text-lg mb-2">Intelligent Risk Scoring</h3><p class="text-sm text-slate-600 leading-6">Attendance, marks, GPA trend, and assignment completion drive dynamic risk assessment.</p></div>
            <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm"><h3 class="font-semibold text-lg mb-2">Advisory Engine</h3><p class="text-sm text-slate-600 leading-6">Generates subject priority, weekly plans, and intervention alerts with clear actions.</p></div>
            <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm"><h3 class="font-semibold text-lg mb-2">Semester Analytics</h3><p class="text-sm text-slate-600 leading-6">Compares performance trends with growth indicators and insight summaries.</p></div>
        </section>
    </div>
</main>
<%@ include file="includes/footer.jsp" %>
