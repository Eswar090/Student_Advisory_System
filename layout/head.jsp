<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
String pathPrefix = (String) request.getAttribute("pathPrefix");
if (pathPrefix == null) pathPrefix = "";
String pageTitle = (String) request.getAttribute("pageTitle");
if (pageTitle == null || pageTitle.trim().isEmpty()) pageTitle = "STUDENT_ADVISORY";
String bodyClass = (String) request.getAttribute("bodyClass");
if (bodyClass == null) bodyClass = "";
String bodyPage = (String) request.getAttribute("bodyPage");
if (bodyPage == null) bodyPage = "";
String headerVariant = (String) request.getAttribute("headerVariant");
if (headerVariant == null) headerVariant = "";
boolean publicPage = "guest".equalsIgnoreCase(headerVariant)
    || "home".equalsIgnoreCase(bodyPage)
    || "login".equalsIgnoreCase(bodyPage)
    || "register".equalsIgnoreCase(bodyPage)
    || "oracle-test".equalsIgnoreCase(bodyPage);

if (!publicPage) {
    response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate, max-age=0");
    response.setHeader("Pragma", "no-cache");
    response.setDateHeader("Expires", 0);

    if (session == null || session.getAttribute("userId") == null || session.getAttribute("role") == null) {
        response.sendRedirect(pathPrefix + "login.jsp");
        return;
    }
}
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title><%= pageTitle %></title>
    <script>
        (function () {
            try {
                if (localStorage.getItem('ssplas_theme') === 'dark') {
                    document.documentElement.classList.add('dark');
                }
            } catch (themeError) {
            }
        })();
    </script>
    <link rel="stylesheet" href="<%= pathPrefix %>css/style.css" />
    <link rel="stylesheet" href="<%= pathPrefix %>css/jsp-overrides.css" />
</head>
<body class="<%= bodyClass %>" data-page="<%= bodyPage %>">
