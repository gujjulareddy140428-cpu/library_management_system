package com.library.dao;

import com.library.db.DBConnection;
import com.library.model.Book;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class BookDao {

    public List<Book> search(String keyword) throws SQLException {
        String sql = "SELECT id, title, author, isbn, category, publisher, total_copies, available_copies "
                + "FROM books ";
        boolean filtering = keyword != null && keyword.trim().length() > 0;
        if (filtering) {
            sql += "WHERE title LIKE ? OR author LIKE ? OR isbn LIKE ? OR category LIKE ? ";
        }
        sql += "ORDER BY title";

        List<Book> books = new ArrayList<Book>();
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            if (filtering) {
                String like = "%" + keyword.trim() + "%";
                ps.setString(1, like);
                ps.setString(2, like);
                ps.setString(3, like);
                ps.setString(4, like);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    books.add(map(rs));
                }
            }
        }
        return books;
    }

    public List<Book> available() throws SQLException {
        String sql = "SELECT id, title, author, isbn, category, publisher, total_copies, available_copies "
                + "FROM books WHERE available_copies > 0 ORDER BY title";
        List<Book> books = new ArrayList<Book>();
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                books.add(map(rs));
            }
        }
        return books;
    }

    public Book findById(int id) throws SQLException {
        String sql = "SELECT id, title, author, isbn, category, publisher, total_copies, available_copies "
                + "FROM books WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return map(rs);
            }
        }
    }

    public void insert(Book book) throws SQLException {
        String sql = "INSERT INTO books (title, author, isbn, category, publisher, total_copies, available_copies) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            optional(ps, 3, book.getIsbn());
            optional(ps, 4, book.getCategory());
            optional(ps, 5, book.getPublisher());
            ps.setInt(6, book.getTotalCopies());
            ps.setInt(7, book.getTotalCopies());
            ps.executeUpdate();
        }
    }

    public void update(Book book) throws SQLException {
        Book existing = findById(book.getId());
        if (existing == null) {
            throw new IllegalArgumentException("That book is no longer in the catalogue.");
        }
        int out = existing.getTotalCopies() - existing.getAvailableCopies();
        if (book.getTotalCopies() < out) {
            throw new IllegalArgumentException(
                    "Total copies can't be lower than the " + out + " already issued.");
        }
        int available = book.getTotalCopies() - out;
        String sql = "UPDATE books SET title = ?, author = ?, isbn = ?, category = ?, publisher = ?, "
                + "total_copies = ?, available_copies = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            optional(ps, 3, book.getIsbn());
            optional(ps, 4, book.getCategory());
            optional(ps, 5, book.getPublisher());
            ps.setInt(6, book.getTotalCopies());
            ps.setInt(7, available);
            ps.setInt(8, book.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String countSql = "SELECT COUNT(*) FROM issues WHERE book_id = ?";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement countPs = con.prepareStatement(countSql)) {
            countPs.setInt(1, id);
            try (ResultSet rs = countPs.executeQuery()) {
                rs.next();
                if (rs.getInt(1) > 0) {
                    throw new IllegalArgumentException(
                            "This book has loan records, so it stays in the catalogue.");
                }
            }
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM books WHERE id = ?")) {
                ps.setInt(1, id);
                if (ps.executeUpdate() != 1) {
                    throw new IllegalArgumentException("That book is no longer in the catalogue.");
                }
            }
        }
    }

    private Book map(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setId(rs.getInt("id"));
        book.setTitle(rs.getString("title"));
        book.setAuthor(rs.getString("author"));
        book.setIsbn(text(rs, "isbn"));
        book.setCategory(text(rs, "category"));
        book.setPublisher(text(rs, "publisher"));
        book.setTotalCopies(rs.getInt("total_copies"));
        book.setAvailableCopies(rs.getInt("available_copies"));
        return book;
    }

    private String text(ResultSet rs, String column) throws SQLException {
        String value = rs.getString(column);
        return value == null ? "" : value;
    }

    private void optional(PreparedStatement ps, int index, String value) throws SQLException {
        if (value == null || value.trim().length() == 0) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, value.trim());
        }
    }
}
