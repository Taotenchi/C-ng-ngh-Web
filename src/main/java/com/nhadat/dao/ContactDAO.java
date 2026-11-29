package com.nhadat.dao;

import com.nhadat.model.Contact;
import com.nhadat.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO thao tác dữ liệu bảng contacts.
 */
public class ContactDAO {

    public boolean create(Contact contact) throws SQLException {
        String sql = "INSERT INTO contacts (property_id, sender_name, sender_phone, sender_email, message) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, contact.getPropertyId());
            ps.setString(2, contact.getSenderName());
            ps.setString(3, contact.getSenderPhone());
            ps.setString(4, contact.getSenderEmail());
            ps.setString(5, contact.getMessage());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Lấy danh sách liên hệ gửi tới các tin đăng thuộc sở hữu của một người dùng.
     */
    public List<Contact> findByPropertyOwner(int ownerUserId) throws SQLException {
        String sql = "SELECT ct.*, p.title AS property_title "
                + "FROM contacts ct "
                + "JOIN properties p ON ct.property_id = p.id "
                + "WHERE p.user_id = ? "
                + "ORDER BY ct.created_at DESC, ct.id DESC";
        List<Contact> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ownerUserId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Contact> findRecent(int limit) throws SQLException {
        String sql = "SELECT ct.*, p.title AS property_title "
                + "FROM contacts ct "
                + "JOIN properties p ON ct.property_id = p.id "
                + "ORDER BY ct.created_at DESC, ct.id DESC LIMIT ?";
        List<Contact> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private Contact mapRow(ResultSet rs) throws SQLException {
        Contact c = new Contact();
        c.setId(rs.getInt("id"));
        c.setPropertyId(rs.getInt("property_id"));
        c.setSenderName(rs.getString("sender_name"));
        c.setSenderPhone(rs.getString("sender_phone"));
        c.setSenderEmail(rs.getString("sender_email"));
        c.setMessage(rs.getString("message"));
        c.setCreatedAt(rs.getTimestamp("created_at"));
        c.setPropertyTitle(rs.getString("property_title"));
        return c;
    }
}
