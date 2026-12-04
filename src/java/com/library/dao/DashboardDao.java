package com.library.dao;

import com.library.db.DBConnection;
import com.library.model.Counts;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardDao {

    public Counts load() throws SQLException {
        Counts counts = new Counts();
        counts.setBooks(scalar("SELECT COUNT(*) FROM books"));
        counts.setOnShelf(scalar("SELECT COALESCE(SUM(available_copies), 0) FROM books"));
        counts.setMembers(scalar("SELECT COUNT(*) FROM members"));
        counts.setOnLoan(scalar("SELECT COUNT(*) FROM issues WHERE status = 'issued'"));
        counts.setOverdue(scalar(
                "SELECT COUNT(*) FROM issues WHERE status = 'issued' AND due_date < CURDATE()"));
        return counts;
    }

    private int scalar(String sql) throws SQLException {
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
