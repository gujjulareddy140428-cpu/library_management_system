package com.library.servlet;

import com.library.dao.BookDao;
import com.library.model.Book;
import com.library.util.Text;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

public class BookServlet extends BaseServlet {

    private final BookDao bookDao = new BookDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if ("new".equals(action)) {
            Book book = new Book();
            book.setTotalCopies(1);
            showForm(request, response, book);
            return;
        }
        if ("edit".equals(action)) {
            try {
                int id = Text.id(request.getParameter("id"), "That book id is not valid.");
                Book book = bookDao.findById(id);
                if (book == null) {
                    flash(request, "That book is not in the catalogue.", "bad");
                    redirect(request, response, "/books");
                    return;
                }
                showForm(request, response, book);
            } catch (IllegalArgumentException ex) {
                flash(request, ex.getMessage(), "bad");
                redirect(request, response, "/books");
            } catch (SQLException ex) {
                flash(request, dbError(ex), "bad");
                redirect(request, response, "/books");
            }
            return;
        }
        list(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if ("delete".equals(action)) {
            try {
                bookDao.delete(Text.id(request.getParameter("id"), "That book id is not valid."));
                flash(request, "Book removed from the catalogue.", "ok");
            } catch (IllegalArgumentException ex) {
                flash(request, ex.getMessage(), "bad");
            } catch (SQLException ex) {
                flash(request, dbError(ex), "bad");
            }
            redirect(request, response, "/books");
            return;
        }

        try {
            Book book = readBook(request, true);
            if (book.getId() == 0) {
                bookDao.insert(book);
                flash(request, "Book added.", "ok");
            } else {
                bookDao.update(book);
                flash(request, "Book updated.", "ok");
            }
            redirect(request, response, "/books");
        } catch (IllegalArgumentException ex) {
            request.setAttribute("error", ex.getMessage());
            showForm(request, response, readBook(request, false));
        } catch (SQLException ex) {
            request.setAttribute("error", dbError(ex));
            showForm(request, response, readBook(request, false));
        }
    }

    private void list(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String query = Text.clean(request.getParameter("q"));
        try {
            request.setAttribute("books", bookDao.search(query));
        } catch (SQLException ex) {
            request.setAttribute("error", dbError(ex));
            request.setAttribute("books", new ArrayList<Book>());
        }
        request.setAttribute("q", query);
        request.setAttribute("pageTitle", "Books");
        request.setAttribute("nav", "books");
        request.getRequestDispatcher("/WEB-INF/views/books.jsp").forward(request, response);
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, Book book)
            throws ServletException, IOException {
        request.setAttribute("book", book);
        if (book.getId() > 0) {
            request.setAttribute("pageTitle", "Edit book");
        } else {
            request.setAttribute("pageTitle", "Add a book");
        }
        request.setAttribute("nav", "books");
        request.getRequestDispatcher("/WEB-INF/views/book-form.jsp").forward(request, response);
    }

    private Book readBook(HttpServletRequest request, boolean strict) {
        Book book = new Book();
        String idRaw = Text.clean(request.getParameter("id"));
        if (idRaw.length() > 0) {
            try {
                book.setId(Integer.parseInt(idRaw));
            } catch (NumberFormatException ex) {
                if (strict) {
                    throw new IllegalArgumentException("That book id is not valid.");
                }
            }
        }
        book.setTitle(Text.clean(request.getParameter("title")));
        book.setAuthor(Text.clean(request.getParameter("author")));
        book.setIsbn(Text.clean(request.getParameter("isbn")));
        book.setCategory(Text.clean(request.getParameter("category")));
        book.setPublisher(Text.clean(request.getParameter("publisher")));

        String copies = Text.clean(request.getParameter("totalCopies"));
        if (copies.length() == 0) {
            book.setTotalCopies(0);
        } else {
            try {
                book.setTotalCopies(Integer.parseInt(copies));
            } catch (NumberFormatException ex) {
                if (strict) {
                    throw new IllegalArgumentException("Copies have to be a whole number.");
                }
                book.setTotalCopies(0);
            }
        }

        if (!strict) {
            return book;
        }
        if (book.getTitle().length() == 0) {
            throw new IllegalArgumentException("Title is required.");
        }
        if (book.getTitle().length() > 200) {
            throw new IllegalArgumentException("Title is too long.");
        }
        if (book.getAuthor().length() == 0) {
            throw new IllegalArgumentException("Author is required.");
        }
        if (book.getAuthor().length() > 150) {
            throw new IllegalArgumentException("Author name is too long.");
        }
        if (book.getIsbn().length() > 30) {
            throw new IllegalArgumentException("ISBN is too long.");
        }
        if (book.getCategory().length() > 80) {
            throw new IllegalArgumentException("Category is too long.");
        }
        if (book.getPublisher().length() > 120) {
            throw new IllegalArgumentException("Publisher name is too long.");
        }
        if (book.getTotalCopies() < 1) {
            throw new IllegalArgumentException("Keep at least 1 copy.");
        }
        if (book.getTotalCopies() > 500) {
            throw new IllegalArgumentException("500 copies is the limit for one title.");
        }
        return book;
    }
}
