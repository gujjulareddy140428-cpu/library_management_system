<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.library.model.Loan" %>
<%@ page import="com.library.util.Text" %>
<%@ page import="java.util.List" %>
<%
    List<Loan> loans = (List<Loan>) request.getAttribute("loans");
    String filter = (String) request.getAttribute("filter");
    if (filter == null) {
        filter = "all";
    }
    Object finePerDay = request.getAttribute("finePerDay");
%>
<%@ include file="../includes/header.jsp" %>

<p class="chips">
    <a class="<%= "all".equals(filter) ? "on" : "" %>" href="<%= ctx %>/loans">All</a>
    <a class="<%= "issued".equals(filter) ? "on" : "" %>" href="<%= ctx %>/loans?filter=issued">Out</a>
    <a class="<%= "overdue".equals(filter) ? "on" : "" %>" href="<%= ctx %>/loans?filter=overdue">Overdue</a>
    <a class="<%= "returned".equals(filter) ? "on" : "" %>" href="<%= ctx %>/loans?filter=returned">Returned</a>
</p>
<p class="muted">Late returns are charged Rs. <%= finePerDay %> for each day past the due date.</p>

<div class="panel">
    <table>
        <thead>
            <tr>
                <th>Book</th>
                <th>Member</th>
                <th>Issued</th>
                <th>Due</th>
                <th>Returned</th>
                <th>Fine</th>
                <th>Status</th>
                <th></th>
            </tr>
        </thead>
        <tbody>
            <% if (loans == null || loans.isEmpty()) { %>
                <tr><td colspan="8" class="empty">Nothing in this list.</td></tr>
            <% } else { %>
                <% for (Loan loan : loans) { %>
                    <tr class="<%= loan.isOverdue() ? "late" : "" %>">
                        <td><%= Text.esc(loan.getBookTitle()) %></td>
                        <td><%= Text.esc(loan.getMemberName()) %></td>
                        <td><%= loan.getIssueDate() %></td>
                        <td><%= loan.getDueDate() %></td>
                        <td><%= loan.getReturnDate() == null ? "-" : loan.getReturnDate().toString() %></td>
                        <td><%= loan.getFine() > 0 ? "Rs. " + loan.getFine() : "-" %></td>
                        <td>
                            <% if (loan.isOverdue()) { %>
                                <span class="badge late">Overdue</span>
                            <% } else if ("returned".equals(loan.getStatus())) { %>
                                <span class="badge back">Returned</span>
                            <% } else { %>
                                <span class="badge out">Out</span>
                            <% } %>
                        </td>
                        <td class="actions">
                            <% if ("issued".equals(loan.getStatus())) { %>
                                <form method="post" action="<%= ctx %>/loans" onsubmit="return confirm('Mark this book as returned?');">
                                    <input type="hidden" name="action" value="return">
                                    <input type="hidden" name="id" value="<%= loan.getId() %>">
                                    <button type="submit">Return</button>
                                </form>
                            <% } %>
                        </td>
                    </tr>
                <% } %>
            <% } %>
        </tbody>
    </table>
</div>

<%@ include file="../includes/footer.jsp" %>
