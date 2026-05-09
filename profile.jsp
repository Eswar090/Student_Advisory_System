<%@ page contentType="text/html;charset=UTF-8" language="java" import="java.util.Map" %>
<%
if (request.getAttribute("profileReady") == null && !"POST".equalsIgnoreCase(request.getMethod())) {
    request.getRequestDispatcher("/profile").forward(request, response);
    return;
}

@SuppressWarnings("unchecked")
Map<String, Object> profile = (Map<String, Object>) request.getAttribute("profileData");
if (profile == null) {
    profile = new java.util.HashMap<String, Object>();
}

boolean editMode = Boolean.TRUE.equals(request.getAttribute("editMode"));
boolean openPasswordModal = Boolean.TRUE.equals(request.getAttribute("openPasswordModal"));
String pageMessage = request.getAttribute("pageMessage") != null ? request.getAttribute("pageMessage").toString() : "";
String pageTone = request.getAttribute("pageTone") != null ? request.getAttribute("pageTone").toString() : "text-emerald-600";
if (pageMessage.isEmpty()) {
    if ("1".equals(request.getParameter("updated"))) {
        pageMessage = "Profile updated successfully.";
        pageTone = "text-emerald-600";
    } else if ("1".equals(request.getParameter("passwordUpdated"))) {
        pageMessage = "Password updated successfully.";
        pageTone = "text-emerald-600";
    }
}

String role = profile.get("role") != null ? profile.get("role").toString() : "";
boolean isStudent = "STUDENT".equalsIgnoreCase(role);
boolean isFaculty = "FACULTY".equalsIgnoreCase(role);
String displayName = profile.get("displayName") != null ? profile.get("displayName").toString() : "EduPulse User";
String displayRole = profile.get("displayRole") != null ? profile.get("displayRole").toString() : role.toLowerCase();
String referenceId = profile.get("referenceId") != null ? profile.get("referenceId").toString() : "";
String email = profile.get("email") != null ? profile.get("email").toString() : "";
String section = profile.get("section") != null ? profile.get("section").toString() : "--";
String semester = profile.get("semester") != null ? profile.get("semester").toString() : "--";
String subjects = profile.get("subjects") != null ? profile.get("subjects").toString() : "";
String initials = "";
String cleanedName = displayName == null ? "" : displayName.trim().replace('@', ' ').replace('.', ' ').replace('_', ' ').replace('-', ' ');
String[] nameParts = cleanedName.split("\\s+");
for (int i = 0; i < nameParts.length && initials.length() < 2; i++) {
    if (!nameParts[i].isEmpty()) {
        initials += Character.toUpperCase(nameParts[i].charAt(0));
    }
}
if (initials.isEmpty()) {
    initials = "EP";
}

request.setAttribute("pageTitle", isFaculty ? "My Subjects" : "My Profile");
request.setAttribute("bodyClass", "min-h-screen bg-gradient-to-b from-slate-50 via-white to-slate-100 text-gray-900 flex flex-col");
request.setAttribute("bodyPage", "profile");
request.setAttribute("headerVariant", "default");
request.setAttribute("activePage", "");
request.setAttribute("userRole", displayRole);
request.setAttribute("userName", displayName);
request.setAttribute("userInitials", initials);
%>
<%@ include file="includes/head.jsp" %>
<%@ include file="includes/header.jsp" %>
<main class="flex-1 max-w-7xl mx-auto w-full px-4 sm:px-6 lg:px-8 py-6">
    <div class="rounded-[2rem] border border-slate-200 bg-white shadow-xl shadow-slate-900/5 p-6 sm:p-8">
        <form action="<%= request.getContextPath() %>/profile" method="post" class="space-y-6">
            <input type="hidden" name="action" value="updateProfile" />
            <div class="flex flex-wrap items-start justify-between gap-4">
                <div class="flex items-center gap-4">
                    <div class="grid place-items-center w-18 h-18 min-w-[72px] rounded-full bg-gradient-to-br from-blue-600 to-indigo-600 text-white text-4xl font-semibold">
                        <span class="text-2xl"><%= initials %></span>
                    </div>
                    <div>
                        <h1 class="text-3xl font-semibold text-slate-900"><%= isFaculty ? "My Subjects" : "My Profile" %></h1>
                        <p class="text-slate-500 text-xl leading-7"><%= isFaculty ? "Faculty Account" : (isStudent ? "Student Account" : "Admin Account") %></p>
                    </div>
                </div>
                <div class="flex flex-wrap items-center gap-3">
                    <% if (!editMode) { %>
                    <a href="<%= request.getContextPath() %>/profile.jsp?edit=1" class="inline-flex items-center gap-2 rounded-2xl border border-slate-300 px-5 py-3 text-slate-900 font-medium hover:bg-slate-50">
                        <svg class="w-5 h-5"><use href="<%= request.getContextPath() %>/assets/icons.svg#user-circle"></use></svg>
                        Edit Profile
                    </a>
                    <% } else { %>
                    <a href="<%= request.getContextPath() %>/profile.jsp" class="inline-flex items-center gap-2 rounded-2xl border border-slate-300 px-5 py-3 text-slate-900 font-medium hover:bg-slate-50">
                        Cancel
                    </a>
                    <button type="submit" class="inline-flex items-center gap-2 rounded-2xl bg-blue-600 hover:bg-blue-700 text-white px-5 py-3 font-medium">
                        Save Changes
                    </button>
                    <% } %>
                    <button type="button" id="openPasswordModal" class="inline-flex items-center gap-2 rounded-2xl bg-blue-600 hover:bg-blue-700 text-white px-5 py-3 font-medium">
                        <svg class="w-5 h-5"><use href="<%= request.getContextPath() %>/assets/icons.svg#settings"></use></svg>
                        Change Password
                    </button>
                </div>
            </div>

            <% if (!pageMessage.isEmpty()) { %>
            <p class="text-sm <%= pageTone %>"><%= pageMessage %></p>
            <% } %>

            <div class="grid md:grid-cols-2 gap-5">
                <label class="block">
                    <span class="text-sm font-medium text-slate-900"><%= isFaculty ? "Faculty ID / User ID" : "Student ID / User ID" %></span>
                    <input type="text" value="<%= referenceId %>" readonly class="mt-2 w-full rounded-2xl border border-slate-300 bg-slate-50 px-4 py-3 text-xl text-slate-500" />
                </label>

                <label class="block">
                    <span class="text-sm font-medium text-slate-900">Role</span>
                    <input type="text" value="<%= displayRole %>" readonly class="mt-2 w-full rounded-2xl border border-slate-300 bg-slate-50 px-4 py-3 text-xl text-slate-500" />
                </label>

                <label class="block">
                    <span class="text-sm font-medium text-slate-900">Full Name</span>
                    <input type="text" name="fullName" value="<%= displayName %>" <%= editMode ? "" : "readonly" %> class="mt-2 w-full rounded-2xl border border-slate-300 px-4 py-3 text-xl text-slate-700 <%= editMode ? "bg-white" : "bg-slate-50" %>" />
                </label>

                <label class="block">
                    <span class="text-sm font-medium text-slate-900">Email</span>
                    <input type="email" name="email" value="<%= email %>" <%= editMode ? "" : "readonly" %> class="mt-2 w-full rounded-2xl border border-slate-300 px-4 py-3 text-xl text-slate-700 <%= editMode ? "bg-white" : "bg-slate-50" %>" />
                </label>

                <% if (isStudent) { %>
                <label class="block">
                    <span class="text-sm font-medium text-slate-900">Section</span>
                    <input type="text" name="section" value="<%= section %>" <%= editMode ? "" : "readonly" %> class="mt-2 w-full rounded-2xl border border-slate-300 px-4 py-3 text-xl text-slate-700 <%= editMode ? "bg-white" : "bg-slate-50" %>" />
                </label>

                <label class="block">
                    <span class="text-sm font-medium text-slate-900">Semester</span>
                    <input type="text" name="semester" value="<%= semester %>" <%= editMode ? "" : "readonly" %> class="mt-2 w-full rounded-2xl border border-slate-300 px-4 py-3 text-xl text-slate-700 <%= editMode ? "bg-white" : "bg-slate-50" %>" />
                </label>
                <% } else if (isFaculty) { %>
                <label class="block md:col-span-2">
                    <span class="text-sm font-medium text-slate-900">Subjects</span>
                    <input type="text" name="subjects" value="<%= subjects %>" <%= editMode ? "" : "readonly" %> class="mt-2 w-full rounded-2xl border border-slate-300 px-4 py-3 text-xl text-slate-700 <%= editMode ? "bg-white" : "bg-slate-50" %>" />
                </label>
                <% } %>
            </div>
        </form>
    </div>

    <div id="passwordModal" class="<%= openPasswordModal ? "" : "hidden" %> fixed inset-0 z-[60]">
        <div class="absolute inset-0 bg-slate-950/50" id="passwordModalBackdrop"></div>
        <div class="relative min-h-screen flex items-center justify-center p-4">
            <div class="w-full max-w-xl rounded-[2rem] border border-slate-200 bg-white shadow-2xl shadow-slate-900/20 p-6 sm:p-8">
                <div class="flex items-start justify-between gap-3">
                    <h2 class="text-2xl font-semibold text-slate-900">Change Password</h2>
                    <button type="button" id="closePasswordModal" class="p-2 text-slate-700 hover:text-slate-900">
                        <svg class="w-6 h-6"><use href="<%= request.getContextPath() %>/assets/icons.svg#x"></use></svg>
                    </button>
                </div>
                <form action="<%= request.getContextPath() %>/profile" method="post" class="mt-6 space-y-5">
                    <input type="hidden" name="action" value="changePassword" />
                    <label class="block">
                        <span class="text-sm font-medium text-slate-900">Current Password</span>
                        <input type="password" name="currentPassword" class="mt-2 w-full rounded-2xl border border-slate-300 px-4 py-3 text-lg text-slate-700" />
                    </label>
                    <label class="block">
                        <span class="text-sm font-medium text-slate-900">New Password</span>
                        <input type="password" name="newPassword" class="mt-2 w-full rounded-2xl border border-slate-300 px-4 py-3 text-lg text-slate-700" />
                    </label>
                    <label class="block">
                        <span class="text-sm font-medium text-slate-900">Confirm New Password</span>
                        <input type="password" name="confirmPassword" class="mt-2 w-full rounded-2xl border border-slate-300 px-4 py-3 text-lg text-slate-700" />
                    </label>
                    <button type="submit" class="w-full rounded-2xl bg-blue-600 hover:bg-blue-700 text-white py-4 text-xl font-medium">
                        Update Password
                    </button>
                </form>
            </div>
        </div>
    </div>
</main>
<script>
    (function () {
        var modal = document.getElementById('passwordModal');
        var openButton = document.getElementById('openPasswordModal');
        var closeButton = document.getElementById('closePasswordModal');
        var backdrop = document.getElementById('passwordModalBackdrop');

        function openModal() {
            if (modal) modal.classList.remove('hidden');
        }

        function closeModal() {
            if (modal) modal.classList.add('hidden');
        }

        if (openButton) {
            openButton.addEventListener('click', openModal);
        }
        if (closeButton) {
            closeButton.addEventListener('click', closeModal);
        }
        if (backdrop) {
            backdrop.addEventListener('click', closeModal);
        }
    })();
</script>
<%@ include file="includes/footer.jsp" %>
