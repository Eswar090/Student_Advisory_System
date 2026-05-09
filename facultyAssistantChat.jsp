<%
request.setAttribute("pageTitle", "Faculty Assistant Chat");
request.setAttribute("bodyClass", "min-h-screen bg-gradient-to-b from-slate-50 via-white to-slate-100 text-gray-900 flex flex-col");
request.setAttribute("bodyPage", "faculty-chat");
request.setAttribute("headerVariant", "default");
request.setAttribute("activePage", "faculty-chat");
request.setAttribute("userRole", "faculty");
request.setAttribute("userName", "Dr. Kavitha Rao");
request.setAttribute("userInitials", "DK");
request.setAttribute("userSummary", "Subjects handled: 4<br>Total students: 60");
%>
<%@ include file="includes/head.jsp" %>
<%@ include file="includes/header.jsp" %>
<main class="flex-1 max-w-7xl mx-auto w-full px-4 sm:px-6 lg:px-8 py-6">
    <div class="space-y-5">
        <section class="rounded-3xl p-6 sm:p-8 bg-gradient-to-r from-violet-700 via-indigo-700 to-blue-700 text-white shadow-xl"><h1 class="text-3xl font-semibold">Faculty Smart Chat Assistant</h1><p class="text-blue-100 mt-2">Ask student-wise academic queries by roll number for actionable insights.</p></section>
        <div class="rounded-2xl border border-slate-200 bg-white shadow-sm overflow-hidden">
            <div id="chatMessages" class="chat-scroll p-4 space-y-3">
                <div class="flex justify-start"><div class="max-w-3xl rounded-2xl px-4 py-3 whitespace-pre-line bg-slate-100 text-slate-800"><div class="inline-flex items-center gap-1 text-xs opacity-80 mb-1">Assistant</div><p class="text-sm leading-6">Faculty Assistant ready. Ask with a roll number (example: Show full summary for STU012).</p></div></div>
            </div>
            <div class="border-t border-slate-200 p-3 flex items-center gap-2">
                <input id="chatInput" placeholder="Ask e.g., 'Show full summary for STU012'" class="flex-1 rounded-xl border border-slate-300 bg-transparent px-3 py-2.5 text-sm" />
                <button id="chatSend" class="inline-flex items-center gap-2 rounded-xl bg-indigo-600 hover:bg-indigo-700 text-white px-4 py-2.5">Send</button>
            </div>
        </div>
    </div>
</main>
<%@ include file="includes/footer.jsp" %>
