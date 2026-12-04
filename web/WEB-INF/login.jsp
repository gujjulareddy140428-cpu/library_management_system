<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.library.util.Text" %>
<%
    String flash = (String) request.getAttribute("flash");
    String flashType = (String) request.getAttribute("flashType");
    if (flashType == null) {
        flashType = "ok";
    }
    String error = (String) request.getAttribute("error");
    String username = (String) request.getAttribute("username");
    if (username == null) {
        username = "";
    }
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Sign in · Library</title>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body class="gate">
    <main class="card">
        <p class="kicker">Library desk</p>
        <h1>Sign in</h1>
        <p class="muted">Books, members, and loans for the staff counter.</p>
        <% if (flash != null) { %>
            <p class="flash <%= Text.esc(flashType) %>"><%= Text.esc(flash) %></p>
        <% } %>
        <% if (error != null) { %>
            <p class="flash bad"><%= Text.esc(error) %></p>
        <% } %>
        <form method="post" action="<%= ctx %>/login" class="stack">
            <label for="username">Username</label>
            <input id="username" name="username" value="<%= Text.esc(username) %>" autocomplete="username" required>
            <label for="password">Password</label>
            <input id="password" name="password" type="password" autocomplete="current-password" required>
            <button type="submit">Sign in</button>
        </form>
        <p class="muted foot">First login is admin / admin123.</p>
    </main>
</body>
</html>
