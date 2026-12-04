<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.library.model.Member" %>
<%@ page import="com.library.util.Text" %>
<%
    Member member = (Member) request.getAttribute("member");
    boolean editing = member != null && member.getId() > 0;
    String joined = "";
    if (member != null && member.getJoinedOn() != null) {
        joined = member.getJoinedOn().toString();
    }
    if (member == null) {
        member = new Member();
    }
%>
<%@ include file="../includes/header.jsp" %>

<p><a href="<%= ctx %>/members">Back to members</a></p>
<form class="panel pad fields" method="post" action="<%= ctx %>/members">
    <input type="hidden" name="action" value="save">
    <% if (editing) { %>
        <input type="hidden" name="id" value="<%= member.getId() %>">
    <% } %>

    <label for="name">Name</label>
    <input id="name" name="name" maxlength="100" required value="<%= Text.esc(member.getName()) %>">

    <label for="email">Email</label>
    <input id="email" name="email" type="email" maxlength="120" value="<%= Text.esc(member.getEmail()) %>">

    <label for="phone">Phone</label>
    <input id="phone" name="phone" maxlength="20" value="<%= Text.esc(member.getPhone()) %>">

    <label for="address">Address</label>
    <textarea id="address" name="address" maxlength="255" rows="3"><%= Text.esc(member.getAddress()) %></textarea>

    <label for="joinedOn">Joined</label>
    <input id="joinedOn" name="joinedOn" type="date" required value="<%= Text.esc(joined) %>">

    <div class="actions">
        <button type="submit"><%= editing ? "Save changes" : "Add member" %></button>
        <a class="btn ghost" href="<%= ctx %>/members">Cancel</a>
    </div>
</form>

<%@ include file="../includes/footer.jsp" %>
