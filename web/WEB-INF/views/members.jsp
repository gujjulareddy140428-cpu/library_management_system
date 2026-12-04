<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.library.model.Member" %>
<%@ page import="com.library.util.Text" %>
<%@ page import="java.util.List" %>
<%
    List<Member> members = (List<Member>) request.getAttribute("members");
    String query = (String) request.getAttribute("q");
    if (query == null) {
        query = "";
    }
%>
<%@ include file="../includes/header.jsp" %>

<form class="toolbar" method="get" action="<%= ctx %>/members">
    <input type="search" name="q" value="<%= Text.esc(query) %>" placeholder="Name, email or phone">
    <button type="submit">Search</button>
    <a class="btn" href="<%= ctx %>/members?action=new">Add a member</a>
</form>

<div class="panel">
    <table>
        <thead>
            <tr>
                <th>Name</th>
                <th>Phone</th>
                <th>Email</th>
                <th>Joined</th>
                <th></th>
            </tr>
        </thead>
        <tbody>
            <% if (members == null || members.isEmpty()) { %>
                <tr><td colspan="5" class="empty">No members match that.</td></tr>
            <% } else { %>
                <% for (Member member : members) { %>
                    <tr>
                        <td>
                            <strong><%= Text.esc(member.getName()) %></strong>
                            <% if (member.getAddress().length() > 0) { %>
                                <div class="muted"><%= Text.esc(member.getAddress()) %></div>
                            <% } %>
                        </td>
                        <td><%= Text.esc(member.getPhone()) %></td>
                        <td><%= Text.esc(member.getEmail()) %></td>
                        <td><%= member.getJoinedOn() %></td>
                        <td class="actions">
                            <a href="<%= ctx %>/members?action=edit&id=<%= member.getId() %>">Edit</a>
                            <form method="post" action="<%= ctx %>/members" onsubmit="return confirm('Remove this member?');">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="<%= member.getId() %>">
                                <button type="submit" class="danger">Delete</button>
                            </form>
                        </td>
                    </tr>
                <% } %>
            <% } %>
        </tbody>
    </table>
</div>

<%@ include file="../includes/footer.jsp" %>
