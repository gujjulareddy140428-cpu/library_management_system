<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.library.model.Book" %>
<%@ page import="com.library.util.Text" %>
<%@ page import="java.util.List" %>
<%
    List<Book> books = (List<Book>) request.getAttribute("books");
    String query = (String) request.getAttribute("q");
    if (query == null) {
        query = "";
    }
%>
<%@ include file="../includes/header.jsp" %>

<form class="toolbar" method="get" action="<%= ctx %>/books">
    <input type="search" name="q" value="<%= Text.esc(query) %>" placeholder="Title, author, ISBN or category">
    <button type="submit">Search</button>
    <a class="btn" href="<%= ctx %>/books?action=new">Add a book</a>
</form>

<div class="panel">
    <table>
        <thead>
            <tr>
                <th>Title</th>
                <th>Author</th>
                <th>Category</th>
                <th>ISBN</th>
                <th>Shelf</th>
                <th></th>
            </tr>
        </thead>
        <tbody>
            <% if (books == null || books.isEmpty()) { %>
                <tr><td colspan="6" class="empty">No books match that.</td></tr>
            <% } else { %>
                <% for (Book book : books) { %>
                    <tr>
                        <td>
                            <strong><%= Text.esc(book.getTitle()) %></strong>
                            <% if (book.getPublisher().length() > 0) { %>
                                <div class="muted"><%= Text.esc(book.getPublisher()) %></div>
                            <% } %>
                        </td>
                        <td><%= Text.esc(book.getAuthor()) %></td>
                        <td><%= Text.esc(book.getCategory()) %></td>
                        <td><%= Text.esc(book.getIsbn()) %></td>
                        <td><%= book.getAvailableCopies() %> / <%= book.getTotalCopies() %></td>
                        <td class="actions">
                            <a href="<%= ctx %>/books?action=edit&id=<%= book.getId() %>">Edit</a>
                            <form method="post" action="<%= ctx %>/books" onsubmit="return confirm('Remove this book from the catalogue?');">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="<%= book.getId() %>">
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
