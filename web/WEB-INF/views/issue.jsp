<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.library.model.Book" %>
<%@ page import="com.library.model.Member" %>
<%@ page import="com.library.util.Text" %>
<%@ page import="java.util.List" %>
<%
    List<Book> books = (List<Book>) request.getAttribute("books");
    List<Member> members = (List<Member>) request.getAttribute("members");
    String selectedBook = (String) request.getAttribute("bookId");
    String selectedMember = (String) request.getAttribute("memberId");
    String issueDate = (String) request.getAttribute("issueDate");
    String dueDate = (String) request.getAttribute("dueDate");
    if (selectedBook == null) selectedBook = "";
    if (selectedMember == null) selectedMember = "";
    if (issueDate == null) issueDate = "";
    if (dueDate == null) dueDate = "";
    if (books == null) books = java.util.Collections.emptyList();
    if (members == null) members = java.util.Collections.emptyList();
    Object finePerDay = request.getAttribute("finePerDay");
%>
<%@ include file="../includes/header.jsp" %>

<p class="muted">A loan runs 14 days unless you change the due date. After that it is Rs. <%= finePerDay %> a day.</p>

<% if (books.isEmpty() || members.isEmpty()) { %>
    <div class="panel pad">
        <p>You need a book with copies on the shelf, and at least one member, before you can issue anything.</p>
        <p>
            <a class="btn" href="<%= ctx %>/books?action=new">Add a book</a>
            <a class="btn ghost" href="<%= ctx %>/members?action=new">Add a member</a>
        </p>
    </div>
<% } else { %>
    <form class="panel pad fields" method="post" action="<%= ctx %>/issue">
        <label for="bookId">Book</label>
        <select id="bookId" name="bookId" required>
            <option value="">Select a book</option>
            <% for (Book book : books) { %>
                <option value="<%= book.getId() %>" <%= selectedBook.equals(String.valueOf(book.getId())) ? "selected" : "" %>>
                    <%= Text.esc(book.getTitle()) %> — <%= Text.esc(book.getAuthor()) %> (<%= book.getAvailableCopies() %> left)
                </option>
            <% } %>
        </select>

        <label for="memberId">Member</label>
        <select id="memberId" name="memberId" required>
            <option value="">Select a member</option>
            <% for (Member member : members) { %>
                <option value="<%= member.getId() %>" <%= selectedMember.equals(String.valueOf(member.getId())) ? "selected" : "" %>>
                    <%= Text.esc(member.getName()) %><%= member.getPhone().length() == 0 ? "" : " (" + Text.esc(member.getPhone()) + ")" %>
                </option>
            <% } %>
        </select>

        <label for="issueDate">Issue date</label>
        <input id="issueDate" name="issueDate" type="date" required value="<%= Text.esc(issueDate) %>">

        <label for="dueDate">Due date</label>
        <input id="dueDate" name="dueDate" type="date" required value="<%= Text.esc(dueDate) %>">

        <div class="actions">
            <button type="submit">Issue book</button>
        </div>
    </form>
<% } %>

<%@ include file="../includes/footer.jsp" %>
