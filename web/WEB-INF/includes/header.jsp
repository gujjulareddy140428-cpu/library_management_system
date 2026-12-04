<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.library.model.User" %>
<%@ page import="com.library.util.Text" %>
<%
    String pageTitle = (String) request.getAttribute("pageTitle");
    if (pageTitle == null || pageTitle.length() == 0) {
        pageTitle = "Library";
    }
    String nav = (String) request.getAttribute("nav");
    if (nav == null) {
        nav = "";
    }
    String flash = (String) request.getAttribute("flash");
    String flashType = (String) request.getAttribute("flashType");
    if (flashType == null) {
        flashType = "ok";
    }
    String error = (String) request.getAttribute("error");
    User currentUser = (User) session.getAttribute("user");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><%= Text.esc(pageTitle) %> � Library</title>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>
<div class="app">
    <aside class="side">
        <div class="brand">
            <strong>Library desk</strong>
            <span>Staff</span>
        </div>
        <nav>
            <a class="<%= "dashboard".equals(nav) ? "on" : "" %>" href="<%= ctx %>/dashboard">Dashboard</a>
            <a class="<%= "books".equals(nav) ? "on" : "" %>" href="<%= ctx %>/books">Books</a>
            <a class="<%= "members".equals(nav) ? "on" : "" %>" href="<%= ctx %>/members">Members</a>
            <a class="<%= "issue".equals(nav) ? "on" : "" %>" href="<%= ctx %>/issue">Issue a book</a>
            <a class="<%= "loans".equals(nav) ? "on" : "" %>" href="<%= ctx %>/loans">Loans</a>
        </nav>
        <div class="who">
            <span><%= currentUser == null ? "" : Text.esc(currentUser.getFullName()) %></span>
            <a href="<%= ctx %>/logout">Log out</a>
        </div>
    </aside>
    <section class="main">
        <h1><%= Text.esc(pageTitle) %></h1>
        <% if (flash != null) { %>
            <p class="flash <%= Text.esc(flashType) %>"><%= Text.esc(flash) %></p>
        <% } %>
        <% if (error != null) { %>
            <p class="flash bad"><%= Text.esc(error) %></p>
        <% } %>
