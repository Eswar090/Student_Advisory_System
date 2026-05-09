<%!
private String deriveInitials(String value) {
    if (value == null) return "EP";
    String cleaned = value.trim().replace('@', ' ').replace('.', ' ').replace('_', ' ').replace('-', ' ');
    if (cleaned.isEmpty()) return "EP";
    String[] parts = cleaned.split("\\s+");
    StringBuilder initials = new StringBuilder();
    for (int i = 0; i < parts.length && initials.length() < 2; i++) {
        if (!parts[i].isEmpty()) {
            initials.append(Character.toUpperCase(parts[i].charAt(0)));
        }
    }
    if (initials.length() == 0) {
        return "EP";
    }
    return initials.toString();
}
%>
<%
String layoutHeaderPathPrefix = (String) request.getAttribute("pathPrefix");
if (layoutHeaderPathPrefix == null) layoutHeaderPathPrefix = "";
String layoutHeaderVariant = (String) request.getAttribute("headerVariant");
String layoutHeaderActivePage = (String) request.getAttribute("activePage");
String layoutHeaderUserRole = (String) request.getAttribute("userRole");
String layoutHeaderUserName = (String) request.getAttribute("userName");
String layoutHeaderUserInitials = (String) request.getAttribute("userInitials");
String layoutHeaderUserSummary = (String) request.getAttribute("userSummary");
String layoutHeaderContextPath = request.getContextPath();
String layoutHeaderSessionProfileSummary = session.getAttribute("profileSummary") != null ? session.getAttribute("profileSummary").toString() : null;
String layoutHeaderSessionRole = session.getAttribute("role") != null ? session.getAttribute("role").toString() : null;
String layoutHeaderSessionDisplayName = session.getAttribute("displayName") != null ? session.getAttribute("displayName").toString() : null;
String layoutHeaderSessionUsername = session.getAttribute("username") != null ? session.getAttribute("username").toString() : null;
if (layoutHeaderVariant == null) layoutHeaderVariant = "default";
if (layoutHeaderActivePage == null) layoutHeaderActivePage = "";
if (layoutHeaderUserRole == null) layoutHeaderUserRole = "guest";
if (layoutHeaderUserName == null) layoutHeaderUserName = "EduPulse User";
if (layoutHeaderUserInitials == null) layoutHeaderUserInitials = "EP";
if (layoutHeaderUserSummary == null) layoutHeaderUserSummary = "";
if (!"guest".equals(layoutHeaderVariant)) {
    if (layoutHeaderSessionRole != null && !layoutHeaderSessionRole.trim().isEmpty()) {
        layoutHeaderUserRole = layoutHeaderSessionRole.trim().toLowerCase();
    }
    String sessionName = null;
    if (layoutHeaderSessionDisplayName != null && !layoutHeaderSessionDisplayName.trim().isEmpty()) {
        sessionName = layoutHeaderSessionDisplayName.trim();
    } else if (layoutHeaderSessionUsername != null && !layoutHeaderSessionUsername.trim().isEmpty()) {
        sessionName = layoutHeaderSessionUsername.trim();
    }
    if (sessionName != null) {
        layoutHeaderUserName = sessionName;
        layoutHeaderUserInitials = deriveInitials(sessionName);
    }
    if (layoutHeaderSessionProfileSummary != null && !layoutHeaderSessionProfileSummary.trim().isEmpty()
            && ("faculty".equals(layoutHeaderUserRole) || layoutHeaderUserSummary == null || layoutHeaderUserSummary.trim().isEmpty())) {
        layoutHeaderUserSummary = layoutHeaderSessionProfileSummary;
    }
}
boolean layoutHeaderGuest = "guest".equals(layoutHeaderVariant);
boolean layoutHeaderAdmin = "admin".equals(layoutHeaderVariant);
boolean layoutHeaderStudent = "student".equals(layoutHeaderUserRole);
boolean layoutHeaderFaculty = "faculty".equals(layoutHeaderUserRole);
%>
<% if (layoutHeaderAdmin) { %>
<header class="h-16 sticky top-0 z-40 border-b border-slate-200 dark:border-slate-800 bg-white/90 dark:bg-slate-950/90 backdrop-blur px-4 sm:px-6">
    <div class="h-full flex items-center justify-between">
        <div class="flex items-center gap-2">
            <button type="button" class="p-2 rounded-lg hover:bg-slate-100 dark:hover:bg-slate-800 lg:hidden" data-action="toggle-admin-drawer">
                <svg class="w-4 h-4"><use href="<%= layoutHeaderPathPrefix %>assets/icons.svg#menu"></use></svg>
            </button>
            <p class="text-sm text-slate-600 dark:text-slate-300">Dean / HOD Panel</p>
        </div>
        <div class="flex items-center gap-2">
            <button type="button" class="p-2 rounded-lg hover:bg-slate-100 dark:hover:bg-slate-800" data-action="toggle-theme">
                <svg class="w-4 h-4 icon-moon"><use href="<%= layoutHeaderPathPrefix %>assets/icons.svg#moon"></use></svg>
                <svg class="w-4 h-4 icon-sun hidden"><use href="<%= layoutHeaderPathPrefix %>assets/icons.svg#sun"></use></svg>
            </button>
            <div class="relative" data-dropdown>
                <button type="button" class="flex items-center gap-2 border border-slate-200 dark:border-slate-700 rounded-xl px-2 py-1.5 hover:bg-slate-100 dark:hover:bg-slate-800" data-action="toggle-dropdown">
                    <span class="grid place-items-center w-7 h-7 rounded-full bg-gradient-to-br from-blue-600 to-indigo-600 text-white text-xs"><%= layoutHeaderUserInitials %></span>
                    <span class="hidden sm:block text-sm font-medium"><%= layoutHeaderUserName %></span>
                </button>
                <div class="dropdown-panel absolute right-0 mt-2 w-44 rounded-xl border border-slate-200 dark:border-slate-700 bg-white dark:bg-slate-900 shadow-lg p-1 z-50 hidden">
                    <a href="<%= layoutHeaderContextPath %>/profile.jsp" class="w-full flex items-center gap-2 text-left px-3 py-2 rounded-lg hover:bg-slate-100 dark:hover:bg-slate-800 text-sm">Profile</a>
                    <a href="<%= layoutHeaderContextPath %>/logout.jsp" class="w-full flex items-center gap-2 text-left px-3 py-2 rounded-lg hover:bg-rose-50 dark:hover:bg-rose-950/40 text-rose-600 dark:text-rose-300 text-sm">Logout</a>
                </div>
            </div>
        </div>
    </div>
</header>
<% } else { %>
<nav class="sticky top-0 z-50 border-b border-slate-200/80 dark:border-slate-800 bg-white/90 dark:bg-slate-950/90 backdrop-blur-xl">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between gap-4">
        <a href="<%= layoutHeaderContextPath %>/index.jsp" class="flex items-center gap-2 text-slate-900 dark:text-slate-100 font-semibold tracking-tight">
            <span class="grid place-items-center w-9 h-9 rounded-xl bg-gradient-to-br from-blue-600 to-indigo-600 text-white shadow-lg shadow-blue-600/20">
                <svg class="w-5 h-5"><use href="<%= layoutHeaderPathPrefix %>assets/icons.svg#graduation-cap"></use></svg>
            </span>
            EduPulse
        </a>
        <div class="hidden md:flex items-center gap-1 rounded-xl border border-slate-200/80 dark:border-slate-800 bg-slate-100/70 dark:bg-slate-900 px-2 py-1">
            <% if (layoutHeaderGuest) { %>
            <a href="<%= layoutHeaderContextPath %>/index.jsp" class="px-3 py-1.5 rounded-lg text-sm transition-all <%= "home".equals(layoutHeaderActivePage) ? "bg-white dark:bg-slate-800 text-blue-700 dark:text-blue-300 shadow-sm" : "text-slate-600 dark:text-slate-300 hover:text-slate-900 dark:hover:text-slate-100" %>">Home</a>
            <a href="<%= layoutHeaderContextPath %>/login.jsp" class="px-3 py-1.5 rounded-lg text-sm transition-all <%= "login".equals(layoutHeaderActivePage) ? "bg-white dark:bg-slate-800 text-blue-700 dark:text-blue-300 shadow-sm" : "text-slate-600 dark:text-slate-300 hover:text-slate-900 dark:hover:text-slate-100" %>">Login</a>
            <% } else if (layoutHeaderStudent) { %>
            <a href="<%= layoutHeaderContextPath %>/studentDashboard.jsp" class="px-3 py-1.5 rounded-lg text-sm transition-all <%= "student-overview".equals(layoutHeaderActivePage) ? "bg-white dark:bg-slate-800 text-blue-700 dark:text-blue-300 shadow-sm" : "text-slate-600 dark:text-slate-300 hover:text-slate-900 dark:hover:text-slate-100" %>">Section Overview</a>
            <a href="<%= layoutHeaderContextPath %>/studentMarks.jsp" class="px-3 py-1.5 rounded-lg text-sm transition-all <%= "student-marks".equals(layoutHeaderActivePage) ? "bg-white dark:bg-slate-800 text-blue-700 dark:text-blue-300 shadow-sm" : "text-slate-600 dark:text-slate-300 hover:text-slate-900 dark:hover:text-slate-100" %>">My Marks</a>
            <a href="<%= layoutHeaderContextPath %>/studentAttendance.jsp" class="px-3 py-1.5 rounded-lg text-sm transition-all <%= "student-attendance".equals(layoutHeaderActivePage) ? "bg-white dark:bg-slate-800 text-blue-700 dark:text-blue-300 shadow-sm" : "text-slate-600 dark:text-slate-300 hover:text-slate-900 dark:hover:text-slate-100" %>">My Attendance</a>
            <a href="<%= layoutHeaderContextPath %>/studentAdvisory.jsp" class="px-3 py-1.5 rounded-lg text-sm transition-all <%= "student-advisory".equals(layoutHeaderActivePage) ? "bg-white dark:bg-slate-800 text-blue-700 dark:text-blue-300 shadow-sm" : "text-slate-600 dark:text-slate-300 hover:text-slate-900 dark:hover:text-slate-100" %>">Learning Advisory</a>
            <% } else if (layoutHeaderFaculty) { %>
            <a href="<%= layoutHeaderContextPath %>/facultyMarksEntry.jsp" class="px-3 py-1.5 rounded-lg text-sm transition-all <%= "faculty-marks".equals(layoutHeaderActivePage) ? "bg-white dark:bg-slate-800 text-blue-700 dark:text-blue-300 shadow-sm" : "text-slate-600 dark:text-slate-300 hover:text-slate-900 dark:hover:text-slate-100" %>">Marks Entry</a>
            <a href="<%= layoutHeaderContextPath %>/facultyAttendanceEntry.jsp" class="px-3 py-1.5 rounded-lg text-sm transition-all <%= "faculty-attendance".equals(layoutHeaderActivePage) ? "bg-white dark:bg-slate-800 text-blue-700 dark:text-blue-300 shadow-sm" : "text-slate-600 dark:text-slate-300 hover:text-slate-900 dark:hover:text-slate-100" %>">Attendance Entry</a>
            <a href="<%= layoutHeaderContextPath %>/facultyDashboard.jsp" class="px-3 py-1.5 rounded-lg text-sm transition-all <%= "faculty-dashboard".equals(layoutHeaderActivePage) ? "bg-white dark:bg-slate-800 text-blue-700 dark:text-blue-300 shadow-sm" : "text-slate-600 dark:text-slate-300 hover:text-slate-900 dark:hover:text-slate-100" %>">Dashboard Analytics</a>
            <a href="<%= layoutHeaderContextPath %>/facultyAssistantChat.jsp" class="px-3 py-1.5 rounded-lg text-sm transition-all <%= "faculty-chat".equals(layoutHeaderActivePage) ? "bg-white dark:bg-slate-800 text-blue-700 dark:text-blue-300 shadow-sm" : "text-slate-600 dark:text-slate-300 hover:text-slate-900 dark:hover:text-slate-100" %>">Assistant Chat</a>
            <% } %>
        </div>
        <div class="flex items-center gap-2">
            <% if (layoutHeaderGuest) { %>
            <button type="button" class="p-2 rounded-lg text-slate-700 hover:bg-slate-100 dark:text-slate-300 dark:hover:bg-slate-800" data-action="toggle-theme">
                <svg class="w-4 h-4 icon-moon"><use href="<%= layoutHeaderPathPrefix %>assets/icons.svg#moon"></use></svg>
                <svg class="w-4 h-4 icon-sun hidden"><use href="<%= layoutHeaderPathPrefix %>assets/icons.svg#sun"></use></svg>
            </button>
            <% } else { %>
            <div class="relative" data-dropdown>
                <button type="button" class="flex items-center gap-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-white dark:bg-slate-900 px-2.5 py-1.5 hover:bg-slate-50 dark:hover:bg-slate-800 transition-colors" data-action="toggle-dropdown">
                    <span class="grid place-items-center w-8 h-8 rounded-full bg-gradient-to-br from-blue-600 to-indigo-600 text-white text-xs font-semibold"><%= layoutHeaderUserInitials %></span>
                    <div class="hidden sm:block text-left">
                        <p class="text-sm font-medium leading-4 text-slate-800 dark:text-slate-100"><%= layoutHeaderUserName %></p>
                        <span class="inline-flex mt-1 px-2 py-0.5 rounded-full text-[10px] font-semibold uppercase tracking-wide <%= layoutHeaderFaculty ? "bg-indigo-100 text-indigo-700" : "bg-emerald-100 text-emerald-700" %>"><%= layoutHeaderUserRole %></span>
                    </div>
                    <svg class="w-4 h-4 text-slate-500"><use href="<%= layoutHeaderPathPrefix %>assets/icons.svg#chevron-down"></use></svg>
                </button>
                <div class="dropdown-panel absolute right-0 mt-2 w-80 rounded-2xl border border-slate-200 dark:border-slate-700 bg-white/95 dark:bg-slate-900/95 backdrop-blur-lg shadow-xl z-50 hidden">
                    <div class="p-4 border-b border-slate-200 dark:border-slate-700">
                        <div class="flex items-center gap-3">
                            <span class="grid place-items-center w-10 h-10 rounded-full bg-gradient-to-br from-blue-600 to-indigo-600 text-white text-sm font-semibold"><%= layoutHeaderUserInitials %></span>
                            <div>
                                <p class="font-semibold text-slate-900 dark:text-slate-100"><%= layoutHeaderUserName %></p>
                                <span class="inline-flex mt-1 px-2 py-0.5 rounded-full text-[10px] font-semibold uppercase tracking-wide <%= layoutHeaderFaculty ? "bg-indigo-100 text-indigo-700" : "bg-emerald-100 text-emerald-700" %>"><%= layoutHeaderUserRole %></span>
                            </div>
                        </div>
                    </div>
                    <div class="p-4">
                        <div class="rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800/70 p-3 text-sm mb-3">
                            <p class="font-semibold mb-2">Profile Summary</p>
                            <%= layoutHeaderUserSummary %>
                        </div>
                        <div class="space-y-1">
                            <a href="<%= layoutHeaderContextPath %>/profile.jsp" class="w-full flex items-center gap-2 px-3 py-2 rounded-lg text-sm transition-colors text-slate-700 hover:bg-slate-100"><%= layoutHeaderStudent ? "My Profile" : "My Subjects" %></a>
                            <button type="button" class="w-full flex items-center gap-2 px-3 py-2 rounded-lg text-sm transition-colors text-slate-700 hover:bg-slate-100" data-action="toggle-theme">Dark Mode</button>
                            <a href="<%= layoutHeaderContextPath %>/logout.jsp" class="w-full flex items-center gap-2 px-3 py-2 rounded-lg text-sm transition-colors text-rose-600 hover:bg-rose-50">Logout</a>
                        </div>
                    </div>
                </div>
            </div>
            <% } %>
        </div>
    </div>
</nav>
<% } %>
