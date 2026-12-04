<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.library.model.Counts" %>
<%@ page import="com.library.model.Loan" %>
<%@ page import="com.library.util.Text" %>
<%@ page import="java.util.List" %>
<%
    Counts counts = (Counts) request.getAttribute("counts");
    List<Loan> recent = (List<Loan>) request.getAttribute("recent");
%>
<%@ include file="../includes/header.jsp" %>

<% if (counts != null) { %>
    <% if (counts.getOverdue() > 0) { %>
        <p class="banner">
            <%= counts.getOverdue() %> <%= counts.getOverdue() == 1 ? "book is" : "books are" %> overdue.
            <a href="<%= ctx %>/loans?filter=overdue">See them</a>
        </p>
    <% } %>
    <div class="stats">
        <a class="stat" href="<%= ctx %>/books">
            <span>Titles</span>
            <strong><%= counts.getBooks() %></strong>
        </a>
        <a class="stat" href="<%= ctx %>/books">
            <span>Copies on the shelf</span>
            <strong><%= counts.getOnShelf() %></strong>
        </a>
        <a class="stat" href="<%= ctx %>/members">
            <span>Members</span>
            <strong><%= counts.getMembers() %></strong>
        </a>
        <a class="stat" href="<%= ctx %>/loans?filter=issued">
            <span>Out on loan</span>
            <strong><%= counts.getOnLoan() %></strong>
        </a>
    </div>
<% } %>

<h2>Latest loans</h2>
<div class="panel">
    <table>
        <thead>
            <tr>
                <th>Book</th>
                <th>Member</th>
                <th>Due</th>
                <th>Status</th>
            </tr>
        </thead>
        <tbody>
            <% if (recent == null || recent.isEmpty()) { %>
                <tr><td colspan="4" class="empty">No loans yet.</td></tr>
            <% } else { %>
                <% for (Loan loan : recent) { %>
                    <tr class="<%= loan.isOverdue() ? "late" : "" %>">
                        <td><%= Text.esc(loan.getBookTitle()) %></td>
                        <td><%= Text.esc(loan.getMemberName()) %></td>
                        <td><%= loan.getDueDate() %></td>
                        <td>
                            <% if (loan.isOverdue()) { %>
                                <span class="badge late">Overdue</span>
                            <% } else if ("returned".equals(loan.getStatus())) { %>
                                <span class="badge back">Returned</span>
                            <% } else { %>
                                <span class="badge out">Out</span>
                            <% } %>
                        </td>
                    </tr>
                <% } %>
            <% } %>
        </tbody>
    </table>
</div>

<%@ include file="../includes/footer.jsp" %>
