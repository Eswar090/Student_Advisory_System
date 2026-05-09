<%@ page contentType="text/html;charset=UTF-8" language="java" import="java.util.List" %>
<%
if (request.getAttribute("registerPageReady") == null && !"POST".equalsIgnoreCase(request.getMethod())) {
    request.getRequestDispatcher("/register").forward(request, response);
    return;
}
request.setAttribute("pageTitle", "Student Registration");
request.setAttribute("bodyClass", "min-h-screen bg-gradient-to-b from-slate-50 via-white to-slate-100 text-gray-900 flex flex-col");
request.setAttribute("bodyPage", "register");
request.setAttribute("headerVariant", "guest");
request.setAttribute("activePage", "login");

String message = request.getAttribute("message") != null ? request.getAttribute("message").toString() : "";
String toneClass = request.getAttribute("toneClass") != null ? request.getAttribute("toneClass").toString() : "text-rose-600";

String role = request.getParameter("role") != null ? request.getParameter("role") : "student";
String fullName = request.getParameter("fullName") != null ? request.getParameter("fullName") : "";
String studentId = request.getParameter("studentId") != null ? request.getParameter("studentId") : "";
String email = request.getParameter("email") != null ? request.getParameter("email") : "";
String section = request.getParameter("section") != null ? request.getParameter("section") : "";
String semester = request.getParameter("semester") != null ? request.getParameter("semester") : "";
String subjects = request.getParameter("subjects") != null ? request.getParameter("subjects") : "";
boolean registerFaculty = "faculty".equalsIgnoreCase(role);
@SuppressWarnings("unchecked")
List<String> availableCourses = (List<String>) request.getAttribute("availableCourses");
%>
<%@ include file="includes/head.jsp" %>
<%@ include file="includes/header.jsp" %>
<main class="flex-1 max-w-7xl mx-auto w-full px-4 sm:px-6 lg:px-8 py-6">
    <div class="min-h-[80vh] grid place-items-center px-4">
        <div class="w-full max-w-3xl rounded-3xl overflow-hidden shadow-2xl shadow-slate-900/10 border border-slate-200 bg-white">
            <div class="p-6 sm:p-8 border-b border-slate-200 bg-gradient-to-r from-blue-700 via-indigo-700 to-violet-700 text-white">
                <div class="flex items-center gap-3">
                    <div class="w-10 h-10 rounded-xl bg-white/20 grid place-items-center">
                        <svg class="w-5 h-5"><use href="<%= request.getContextPath() %>/assets/icons.svg#graduation-cap"></use></svg>
                    </div>
                    <div>
                        <h1 id="registerTitle" class="text-2xl font-semibold"><%= registerFaculty ? "Faculty Registration" : "Student Registration" %></h1>
                        <p id="registerSubtitle" class="text-blue-100 text-sm"><%= registerFaculty ? "Create your faculty account" : "Create your student account" %></p>
                    </div>
                </div>
            </div>

            <form action="<%= request.getContextPath() %>/register" method="post" class="p-6 sm:p-8 grid sm:grid-cols-2 gap-4">
                <% if (!message.isEmpty()) { %>
                <p class="sm:col-span-2 text-sm <%= toneClass %>"><%= message %></p>
                <% } %>

                <label class="block sm:col-span-2">
                    <span class="text-sm font-medium">Role</span>
                    <select id="registerRoleSelect" name="role" onchange="window.syncRegisterRolePage && window.syncRegisterRolePage()" class="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2.5 bg-transparent">
                        <option value="student" <%= "student".equalsIgnoreCase(role) ? "selected" : "" %>>Student</option>
                        <option value="faculty" <%= "faculty".equalsIgnoreCase(role) ? "selected" : "" %>>Faculty</option>
                    </select>
                </label>

                <label class="block">
                    <span class="text-sm font-medium">Full Name</span>
                    <input type="text" name="fullName" value="<%= fullName %>" class="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2.5 bg-transparent" />
                </label>

                <label class="block" id="registerStudentIdWrap">
                    <span class="text-sm font-medium" id="registerStudentIdLabel">Student ID</span>
                    <input type="text" name="studentId" value="<%= studentId %>" class="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2.5 bg-transparent" />
                </label>

                <label class="block sm:col-span-2" id="registerSubjectsWrap" style="<%= registerFaculty ? "" : "display:none;" %>">
                    <span class="text-sm font-medium">Subjects</span>
                    <input id="registerSubjectsInput" type="text" name="subjects" value="<%= subjects %>" list="facultySubjectSuggestions" placeholder="Operating Systems, Database Systems" class="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2.5 bg-transparent" <%= registerFaculty ? "" : "disabled" %> />
                    <datalist id="facultySubjectSuggestions">
                        <% if (availableCourses != null) { for (String courseName : availableCourses) { %>
                        <option value="<%= courseName %>"></option>
                        <% } } %>
                    </datalist>
                    <p class="mt-1 text-xs text-slate-500">Use comma-separated subjects for faculty registration.</p>
                </label>

                <label class="block">
                    <span class="text-sm font-medium">Email</span>
                    <input type="email" name="email" value="<%= email %>" class="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2.5 bg-transparent" />
                </label>

                <label class="block">
                    <span class="text-sm font-medium">Password</span>
                    <input type="password" name="password" class="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2.5 bg-transparent" />
                </label>

                <label class="block">
                    <span class="text-sm font-medium">Confirm Password</span>
                    <input type="password" name="confirmPassword" class="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2.5 bg-transparent" />
                </label>

                <label class="block" id="registerSectionWrap" style="<%= registerFaculty ? "display:none;" : "" %>">
                    <span class="text-sm font-medium">Section</span>
                    <input type="text" name="section" value="<%= section %>" placeholder="CSE-5A" class="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2.5 bg-transparent" <%= registerFaculty ? "disabled" : "" %> />
                </label>

                <label class="block" id="registerSemesterWrap" style="<%= registerFaculty ? "display:none;" : "" %>">
                    <span class="text-sm font-medium">Semester</span>
                    <input type="text" name="semester" value="<%= semester %>" placeholder="5" class="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2.5 bg-transparent" <%= registerFaculty ? "disabled" : "" %> />
                </label>

                <div class="sm:col-span-2 flex flex-wrap items-center justify-between gap-3 pt-2">
                    <a href="<%= request.getContextPath() %>/login.jsp" class="text-sm text-blue-600 hover:underline">Already have an account? Login</a>
                    <button type="submit" class="rounded-xl bg-blue-600 hover:bg-blue-700 text-white px-5 py-2.5 font-medium transition-colors">Register</button>
                </div>
            </form>
        </div>
    </div>
</main>
<script>
    (function () {
        function syncRegisterRolePage() {
            var roleSelect = document.getElementById('registerRoleSelect');
            var studentIdLabel = document.getElementById('registerStudentIdLabel');
            var sectionWrap = document.getElementById('registerSectionWrap');
            var semesterWrap = document.getElementById('registerSemesterWrap');
            var subjectsWrap = document.getElementById('registerSubjectsWrap');
            var sectionInput = sectionWrap ? sectionWrap.querySelector('input, select, textarea') : null;
            var semesterInput = semesterWrap ? semesterWrap.querySelector('input, select, textarea') : null;
            var subjectsInput = document.getElementById('registerSubjectsInput');
            var registerTitle = document.getElementById('registerTitle');
            var registerSubtitle = document.getElementById('registerSubtitle');

            if (!roleSelect || !studentIdLabel || !sectionWrap || !semesterWrap || !subjectsWrap) {
                return;
            }

            var isStudent = roleSelect.value === 'student';
            studentIdLabel.textContent = isStudent ? 'Student ID' : 'Faculty Code (Optional)';
            sectionWrap.style.display = isStudent ? '' : 'none';
            semesterWrap.style.display = isStudent ? '' : 'none';
            subjectsWrap.style.display = isStudent ? 'none' : '';
            if (sectionInput) sectionInput.disabled = !isStudent;
            if (semesterInput) semesterInput.disabled = !isStudent;
            if (subjectsInput) subjectsInput.disabled = isStudent;
            if (registerTitle) registerTitle.textContent = isStudent ? 'Student Registration' : 'Faculty Registration';
            if (registerSubtitle) registerSubtitle.textContent = isStudent ? 'Create your student account' : 'Create your faculty account';
        }

        window.syncRegisterRolePage = syncRegisterRolePage;
        if (document.readyState === 'loading') {
            document.addEventListener('DOMContentLoaded', syncRegisterRolePage);
        } else {
            syncRegisterRolePage();
        }
    })();
</script>
<%@ include file="includes/footer.jsp" %>
