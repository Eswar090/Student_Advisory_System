<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
request.setAttribute("pageTitle", "Login");
request.setAttribute("bodyClass", "min-h-screen bg-gradient-to-b from-slate-50 via-white to-slate-100 text-gray-900 flex flex-col");
request.setAttribute("bodyPage", "login");
request.setAttribute("headerVariant", "guest");
request.setAttribute("activePage", "login");
String error = request.getAttribute("error") != null ? request.getAttribute("error").toString() : request.getParameter("error");
String registered = request.getParameter("registered");
String message = "Invalid credentials".equalsIgnoreCase(error) ? "Invalid credentials!" : ("1".equals(error) ? "Invalid credentials!" : ("db".equals(error) ? "Database connection failed. Please try again." : ("1".equals(registered) ? "Registration completed. Please login." : "")));
String selectedRole = request.getParameter("role") != null ? request.getParameter("role") : "student";
String usernameValue = request.getParameter("username") != null ? request.getParameter("username") : "";
String usernameLabel = "student".equals(selectedRole) ? "Student ID" : ("faculty".equals(selectedRole) ? "Faculty Email" : "Admin Email");
String usernamePlaceholder = "student".equals(selectedRole) ? "STU001" : ("faculty".equals(selectedRole) ? "faculty@ssplas.edu" : "admin@ssplas.edu");
%>
<%@ include file="includes/head.jsp" %>
<%@ include file="includes/header.jsp" %>
<main class="flex-1 max-w-7xl mx-auto w-full px-4 sm:px-6 lg:px-8 py-6">
    <div class="min-h-[80vh] grid place-items-center px-4">
        <div class="w-full max-w-4xl grid lg:grid-cols-2 rounded-3xl overflow-hidden shadow-2xl shadow-slate-900/10 border border-slate-200 bg-white">
            <div class="hidden lg:flex flex-col justify-between p-8 bg-gradient-to-br from-blue-700 via-indigo-700 to-fuchsia-700 text-white">
                <div>
                    <div class="w-12 h-12 rounded-xl bg-white/15 grid place-items-center mb-6"><svg class="w-6 h-6"><use href="<%= request.getContextPath() %>/assets/icons.svg#graduation-cap"></use></svg></div>
                    <h2 class="text-3xl font-semibold leading-tight">Welcome to EduPulse</h2>
                    <p class="mt-4 text-blue-100 leading-7">Sign in to access student insights, analytics dashboards, and personalized advisory workflows.</p>
                </div>
                <p class="text-sm text-blue-100">Demo: Student <code>STU001</code>, Faculty <code>faculty@ssplas.edu</code>, Admin <code>admin@ssplas.edu</code> with passwords <code>student123</code>, <code>faculty123</code>, <code>admin123</code>.</p>
            </div>
            <form action="<%= request.getContextPath() %>/login" method="post" class="p-6 sm:p-8 space-y-4">
                <h1 class="text-3xl font-semibold">Login</h1>
                <p class="text-sm text-slate-500">Access your account as student, faculty, or admin.</p>
                <% if (!message.isEmpty()) { %><p class="text-sm text-rose-600"><%= message %></p><% } %>
                <label class="block text-sm font-medium">Role</label>
                <select id="loginRoleSelect" name="role" class="w-full rounded-xl border border-slate-300 bg-transparent px-3 py-3">
                    <option value="student" <%= "student".equals(selectedRole) ? "selected" : "" %>>Student</option>
                    <option value="faculty" <%= "faculty".equals(selectedRole) ? "selected" : "" %>>Faculty</option>
                    <option value="admin" <%= "admin".equals(selectedRole) ? "selected" : "" %>>Admin</option>
                </select>
                <label id="loginUsernameLabel" class="block text-sm font-medium"><%= usernameLabel %></label>
                <input id="loginUsernameInput" type="text" name="username" value="<%= usernameValue %>" class="w-full rounded-xl border border-slate-300 bg-transparent px-3 py-3" placeholder="<%= usernamePlaceholder %>" required />
                <label class="block text-sm font-medium">Password</label>
                <input type="password" name="password" class="w-full rounded-xl border border-slate-300 bg-transparent px-3 py-3" placeholder="Enter password" required />
                <div class="flex justify-end"><a href="#" class="text-sm text-blue-600 hover:underline">Forgot password?</a></div>
                <button type="submit" class="w-full rounded-xl bg-blue-600 hover:bg-blue-700 text-white py-3 font-medium">Sign In</button>
                <p class="text-sm text-slate-500 text-center">New student? <a href="<%= request.getContextPath() %>/register" class="text-blue-600 hover:underline">Register here</a></p>
            </form>
        </div>
    </div>
</main>
<%@ include file="includes/footer.jsp" %>
