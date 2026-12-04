<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.library.model.Book" %>
<%@ page import="com.library.util.Text" %>
<%
    Book book = (Book) request.getAttribute("book");
    boolean editing = book != null && book.getId() > 0;
    if (book == null) {
        book = new Book();
        book.setTotalCopies(1);
    }
%>
<%@ include file="../includes/header.jsp" %>

<p><a href="<%= ctx %>/books">Back to books</a></p>
<form class="panel pad fields" method="post" action="<%= ctx %>/books">
    <input type="hidden" name="action" value="save">
    <% if (editing) { %>
        <input type="hidden" name="id" value="<%= book.getId() %>">
    <% } %>

    <label for="title">Title</label>
    <input id="title" name="title" maxlength="200" required value="<%= Text.esc(book.getTitle()) %>">

    <label for="author">Author</label>
    <input id="author" name="author" maxlength="150" required value="<%= Text.esc(book.getAuthor()) %>">

    <label for="isbn">ISBN</label>
    <input id="isbn" name="isbn" maxlength="30" value="<%= Text.esc(book.getIsbn()) %>">

    <label for="category">Category</label>
    <input id="category" name="category" maxlength="80" value="<%= Text.esc(book.getCategory()) %>" placeholder="Fiction, Textbook, History">

    <label for="publisher">Publisher</label>
    <input id="publisher" name="publisher" maxlength="120" value="<%= Text.esc(book.getPublisher()) %>">

    <label for="totalCopies">Total copies</label>
    <input id="totalCopies" name="totalCopies" type="number" min="1" max="500" required value="<%= book.getTotalCopies() %>">

    <% if (editing) { %>
        <p class="note">Available copies follow the total. Copies that are already out are left alone.</p>
    <% } %>

    <div class="actions">
        <button type="submit"><%= editing ? "Save changes" : "Add book" %></button>
        <a class="btn ghost" href="<%= ctx %>/books">Cancel</a>
    </div>
</form>

<%@ include file="../includes/footer.jsp" %>
