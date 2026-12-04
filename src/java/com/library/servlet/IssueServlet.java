package com.library.servlet;

import com.library.dao.BookDao;
import com.library.dao.LoanDao;
import com.library.dao.MemberDao;
import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Member;
import com.library.util.Text;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

public class IssueServlet extends BaseServlet {

    private final LoanDao loanDao = new LoanDao();
    private final BookDao bookDao = new BookDao();
    private final MemberDao memberDao = new MemberDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("/loans".equals(request.getServletPath())) {
            showLoans(request, response);
        } else {
            showForm(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("return".equals(request.getParameter("action"))) {
            doReturn(request, response);
        } else {
            doIssue(request, response);
        }
    }

    private void showLoans(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String filter = Text.clean(request.getParameter("filter"));
        if (!"issued".equals(filter) && !"returned".equals(filter) && !"overdue".equals(filter)) {
            filter = "all";
        }
        try {
            request.setAttribute("loans", loanDao.list(filter));
        } catch (SQLException ex) {
            request.setAttribute("error", dbError(ex));
            request.setAttribute("loans", new ArrayList<Loan>());
        }
        request.setAttribute("filter", filter);
        request.setAttribute("pageTitle", "Loans");
        request.setAttribute("nav", "loans");
        request.setAttribute("finePerDay", Integer.valueOf(LoanDao.FINE_PER_DAY));
        request.getRequestDispatcher("/WEB-INF/views/loans.jsp").forward(request, response);
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (request.getAttribute("issueDate") == null) {
            request.setAttribute("issueDate", LocalDate.now().toString());
        }
        if (request.getAttribute("dueDate") == null) {
            request.setAttribute("dueDate", LocalDate.now().plusDays(14).toString());
        }
        if (request.getAttribute("bookId") == null) {
            request.setAttribute("bookId", "");
        }
        if (request.getAttribute("memberId") == null) {
            request.setAttribute("memberId", "");
        }
        try {
            request.setAttribute("books", bookDao.available());
            request.setAttribute("members", memberDao.all());
        } catch (SQLException ex) {
            request.setAttribute("error", dbError(ex));
            request.setAttribute("books", new ArrayList<Book>());
            request.setAttribute("members", new ArrayList<Member>());
        }
        request.setAttribute("pageTitle", "Issue a book");
        request.setAttribute("nav", "issue");
        request.setAttribute("finePerDay", Integer.valueOf(LoanDao.FINE_PER_DAY));
        request.getRequestDispatcher("/WEB-INF/views/issue.jsp").forward(request, response);
    }

    private void doIssue(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int bookId = Text.id(request.getParameter("bookId"), "Choose a book.");
            int memberId = Text.id(request.getParameter("memberId"), "Choose a member.");
            LocalDate issueDate = readDate(request.getParameter("issueDate"), "Issue date");
            LocalDate dueDate = readDate(request.getParameter("dueDate"), "Due date");
            if (dueDate.isBefore(issueDate)) {
                throw new IllegalArgumentException("Due date can't be before the issue date.");
            }
            loanDao.issue(bookId, memberId, issueDate, dueDate);
            flash(request, "Book issued.", "ok");
            redirect(request, response, "/loans");
        } catch (IllegalArgumentException ex) {
            keepIssueForm(request);
            request.setAttribute("error", ex.getMessage());
            showForm(request, response);
        } catch (SQLException ex) {
            keepIssueForm(request);
            request.setAttribute("error", dbError(ex));
            showForm(request, response);
        }
    }

    private void doReturn(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            loanDao.returnCopy(Text.id(request.getParameter("id"), "That loan id is not valid."));
            flash(request, "Book marked as returned.", "ok");
        } catch (IllegalArgumentException ex) {
            flash(request, ex.getMessage(), "bad");
        } catch (SQLException ex) {
            flash(request, dbError(ex), "bad");
        }
        redirect(request, response, "/loans");
    }

    private void keepIssueForm(HttpServletRequest request) {
        request.setAttribute("bookId", Text.clean(request.getParameter("bookId")));
        request.setAttribute("memberId", Text.clean(request.getParameter("memberId")));
        request.setAttribute("issueDate", Text.clean(request.getParameter("issueDate")));
        request.setAttribute("dueDate", Text.clean(request.getParameter("dueDate")));
    }

    private LocalDate readDate(String raw, String label) {
        try {
            return LocalDate.parse(Text.clean(raw));
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(label + " is not a valid date.");
        }
    }
}
