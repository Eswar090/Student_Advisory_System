<%
String sessionRole = (String) session.getAttribute("role");
if (sessionRole == null || !"ADMIN".equalsIgnoreCase(sessionRole)) {
    response.sendRedirect(request.getContextPath() + "/login.jsp?error=1&role=admin");
    return;
}
response.sendRedirect(request.getContextPath() + "/adminDashboard.jsp");
%>
