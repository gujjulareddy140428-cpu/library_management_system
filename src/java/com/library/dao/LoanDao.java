package com.library.dao;

import com.library.db.DBConnection;
import com.library.model.Loan;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class LoanDao {

    /** Rupees charged for each day past the due date. */
    public static final int FINE_PER_DAY = 5;

    private static final String BASE =
            "SELECT i.id, i.book_id, i.member_id, b.title AS book_title, m.name AS member_name, "
            + "i.issue_date, i.due_date, i.return_date, i.fine, i.status "
            + "FROM issues i "
            + "JOIN books b ON b.id = i.book_id "
            + "JOIN members m ON m.id = i.member_id ";

    public List<Loan> list(String filter) throws SQLException {
        String sql = BASE;
        if ("issued".equals(filter)) {
            sql += "WHERE i.status = 'issued' ";
        } else if ("returned".equals(filter)) {
            sql += "WHERE i.status = 'returned' ";
        } else if ("overdue".equals(filter)) {
            sql += "WHERE i.status = 'issued' AND i.due_date < CURDATE() ";
        }
        sql += "ORDER BY i.id DESC";
        return query(sql, 0);
    }

    public List<Loan> recent(int limit) throws SQLException {
        return query(BASE + "ORDER BY i.id DESC LIMIT ?", limit);
    }

    public void issue(int bookId, int memberId, LocalDate issueDate, LocalDate dueDate) throws SQLException {
        Connection con = DBConnection.getConnection();
        try {
            con.setAutoCommit(false);
            if (!exists(con, "SELECT id FROM books WHERE id = ?", bookId)) {
                throw new IllegalArgumentException("Pick a book from the list.");
            }
            if (!exists(con, "SELECT id FROM members WHERE id = ?", memberId)) {
                throw new IllegalArgumentException("Pick a member from the list.");
            }
            String already = "SELECT COUNT(*) FROM issues WHERE book_id = ? AND member_id = ? AND status = 'issued'";
            try (PreparedStatement ps = con.prepareStatement(already)) {
                ps.setInt(1, bookId);
                ps.setInt(2, memberId);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    if (rs.getInt(1) > 0) {
                        throw new IllegalArgumentException("This member already has that book out.");
                    }
                }
            }
            String takeCopy = "UPDATE books SET available_copies = available_copies - 1 "
                    + "WHERE id = ? AND available_copies > 0";
            try (PreparedStatement ps = con.prepareStatement(takeCopy)) {
                ps.setInt(1, bookId);
                if (ps.executeUpdate() != 1) {
                    throw new IllegalArgumentException("No copies of that book are left on the shelf.");
                }
            }
            String insert = "INSERT INTO issues (book_id, member_id, issue_date, due_date, status) "
                    + "VALUES (?, ?, ?, ?, 'issued')";
            try (PreparedStatement ps = con.prepareStatement(insert)) {
                ps.setInt(1, bookId);
                ps.setInt(2, memberId);
                ps.setDate(3, Date.valueOf(issueDate));
                ps.setDate(4, Date.valueOf(dueDate));
                ps.executeUpdate();
            }
            con.commit();
        } catch (RuntimeException | SQLException ex) {
            rollback(con);
            throw ex;
        } finally {
            close(con);
        }
    }

    public void returnCopy(int issueId) throws SQLException {
        Connection con = DBConnection.getConnection();
        try {
            con.setAutoCommit(false);
            int bookId;
            Date due;
            String status;
            String lock = "SELECT book_id, due_date, status FROM issues WHERE id = ? FOR UPDATE";
            try (PreparedStatement ps = con.prepareStatement(lock)) {
                ps.setInt(1, issueId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("That loan is not in the register.");
                    }
                    bookId = rs.getInt("book_id");
                    due = rs.getDate("due_date");
                    status = rs.getString("status");
                }
            }
            if (!"issued".equals(status)) {
                throw new IllegalArgumentException("This book is already back on the shelf.");
            }
            long lateDays = ChronoUnit.DAYS.between(due.toLocalDate(), LocalDate.now());
            int fine = lateDays > 0 ? (int) lateDays * FINE_PER_DAY : 0;
            String updateLoan = "UPDATE issues SET return_date = ?, fine = ?, status = 'returned' "
                    + "WHERE id = ? AND status = 'issued'";
            try (PreparedStatement ps = con.prepareStatement(updateLoan)) {
                ps.setDate(1, Date.valueOf(LocalDate.now()));
                ps.setInt(2, fine);
                ps.setInt(3, issueId);
                if (ps.executeUpdate() != 1) {
                    throw new IllegalArgumentException("This book is already back on the shelf.");
                }
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE books SET available_copies = available_copies + 1 WHERE id = ?")) {
                ps.setInt(1, bookId);
                ps.executeUpdate();
            }
            con.commit();
        } catch (RuntimeException | SQLException ex) {
            rollback(con);
            throw ex;
        } finally {
            close(con);
        }
    }

    private List<Loan> query(String sql, int limit) throws SQLException {
        List<Loan> loans = new ArrayList<Loan>();
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            if (limit > 0) {
                ps.setInt(1, limit);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    loans.add(map(rs));
                }
            }
        }
        return loans;
    }

    private boolean exists(Connection con, String sql, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Loan map(ResultSet rs) throws SQLException {
        Loan loan = new Loan();
        loan.setId(rs.getInt("id"));
        loan.setBookId(rs.getInt("book_id"));
        loan.setMemberId(rs.getInt("member_id"));
        loan.setBookTitle(rs.getString("book_title"));
        loan.setMemberName(rs.getString("member_name"));
        loan.setIssueDate(rs.getDate("issue_date"));
        loan.setDueDate(rs.getDate("due_date"));
        loan.setReturnDate(rs.getDate("return_date"));
        loan.setFine(rs.getInt("fine"));
        loan.setStatus(rs.getString("status"));
        boolean overdue = "issued".equals(loan.getStatus())
                && loan.getDueDate() != null
                && loan.getDueDate().toLocalDate().isBefore(LocalDate.now());
        loan.setOverdue(overdue);
        return loan;
    }

    private void rollback(Connection con) {
        try {
            con.rollback();
        } catch (SQLException ignored) {
            // the original error is the one worth showing
        }
    }

    private void close(Connection con) {
        try {
            con.setAutoCommit(true);
            con.close();
        } catch (SQLException ignored) {
            // connection is going away anyway
        }
    }
}
