<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<% 
    response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate, max-age=0");
    response.setHeader("Pragma", "no-cache");
    response.setDateHeader("Expires", 0);
    session.invalidate();
    response.sendRedirect(request.getContextPath() + "/index.jsp");
%>

