<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
Boolean success = (Boolean) request.getAttribute("success");
String message = (String) request.getAttribute("message");
String sysdate = (String) request.getAttribute("sysdate");
String jdbcUrl = (String) request.getAttribute("jdbcUrl");
String stackTrace = (String) request.getAttribute("stackTrace");
if (success == null) {
    success = Boolean.FALSE;
}
if (message == null) {
    message = "No result available.";
}
if (jdbcUrl == null) {
    jdbcUrl = "jdbc:oracle:thin:@localhost:1521:xe";
}
if (stackTrace == null) {
    stackTrace = "";
}
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Oracle JDBC Servlet Test</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background: #f8fafc;
            color: #0f172a;
            margin: 0;
            padding: 32px;
        }
        .card {
            max-width: 900px;
            margin: 0 auto;
            background: #ffffff;
            border: 1px solid #cbd5e1;
            border-radius: 16px;
            padding: 24px;
            box-shadow: 0 10px 30px rgba(15, 23, 42, 0.08);
        }
        .ok {
            color: #15803d;
        }
        .bad {
            color: #dc2626;
        }
        pre {
            background: #0f172a;
            color: #e2e8f0;
            padding: 16px;
            border-radius: 12px;
            overflow: auto;
            white-space: pre-wrap;
        }
        .meta {
            margin-top: 12px;
            color: #475569;
        }
        .btn {
            display: inline-block;
            margin-top: 16px;
            padding: 10px 16px;
            background: #2563eb;
            color: #ffffff;
            text-decoration: none;
            border-radius: 10px;
        }
    </style>
</head>
<body>
    <div class="card">
        <h1>Oracle JDBC Servlet Test</h1>
        <p class="<%= success.booleanValue() ? "ok" : "bad" %>"><strong><%= message %></strong></p>
        <p class="meta">JDBC URL: <code><%= jdbcUrl %></code></p>

        <% if (success.booleanValue()) { %>
            <p class="meta">SELECT SYSDATE FROM DUAL returned: <strong><%= sysdate %></strong></p>
        <% } %>

        <% if (!stackTrace.isEmpty()) { %>
            <h3>Full Exception</h3>
            <pre><%= stackTrace.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;") %></pre>
        <% } %>

        <a class="btn" href="oracle-test">Run Test Again</a>
    </div>
</body>
</html>
