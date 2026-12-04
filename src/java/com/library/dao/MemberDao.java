package com.library.dao;

import com.library.db.DBConnection;
import com.library.model.Member;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MemberDao {

    public List<Member> search(String keyword) throws SQLException {
        String sql = "SELECT id, name, email, phone, address, joined_on FROM members ";
        boolean filtering = keyword != null && keyword.trim().length() > 0;
        if (filtering) {
            sql += "WHERE name LIKE ? OR email LIKE ? OR phone LIKE ? ";
        }
        sql += "ORDER BY name";

        List<Member> members = new ArrayList<Member>();
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            if (filtering) {
                String like = "%" + keyword.trim() + "%";
                ps.setString(1, like);
                ps.setString(2, like);
                ps.setString(3, like);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    members.add(map(rs));
                }
            }
        }
        return members;
    }

    public List<Member> all() throws SQLException {
        return search("");
    }

    public Member findById(int id) throws SQLException {
        String sql = "SELECT id, name, email, phone, address, joined_on FROM members WHERE id = ?";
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

    public void insert(Member member) throws SQLException {
        String sql = "INSERT INTO members (name, email, phone, address, joined_on) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            fill(ps, member);
            ps.executeUpdate();
        }
    }

    public void update(Member member) throws SQLException {
        if (findById(member.getId()) == null) {
            throw new IllegalArgumentException("That member is no longer on the register.");
        }
        String sql = "UPDATE members SET name = ?, email = ?, phone = ?, address = ?, joined_on = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            fill(ps, member);
            ps.setInt(6, member.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String countSql = "SELECT COUNT(*) FROM issues WHERE member_id = ?";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement countPs = con.prepareStatement(countSql)) {
            countPs.setInt(1, id);
            try (ResultSet rs = countPs.executeQuery()) {
                rs.next();
                if (rs.getInt(1) > 0) {
                    throw new IllegalArgumentException(
                            "This member has loan records, so the name stays on the register.");
                }
            }
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM members WHERE id = ?")) {
                ps.setInt(1, id);
                if (ps.executeUpdate() != 1) {
                    throw new IllegalArgumentException("That member is no longer on the register.");
                }
            }
        }
    }

    private void fill(PreparedStatement ps, Member member) throws SQLException {
        ps.setString(1, member.getName());
        optional(ps, 2, member.getEmail());
        optional(ps, 3, member.getPhone());
        optional(ps, 4, member.getAddress());
        ps.setDate(5, member.getJoinedOn());
    }

    private Member map(ResultSet rs) throws SQLException {
        Member member = new Member();
        member.setId(rs.getInt("id"));
        member.setName(rs.getString("name"));
        member.setEmail(text(rs, "email"));
        member.setPhone(text(rs, "phone"));
        member.setAddress(text(rs, "address"));
        member.setJoinedOn(rs.getDate("joined_on"));
        return member;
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
