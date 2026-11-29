package com.nhadat.dao;

import com.nhadat.model.Property;
import com.nhadat.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * DAO thao tác dữ liệu bảng favorites (tin đăng yêu thích của người dùng).
 */
public class FavoriteDAO {

    public boolean isFavorite(int userId, int propertyId) throws SQLException {
        String sql = "SELECT 1 FROM favorites WHERE user_id = ? AND property_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, propertyId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Đảo trạng thái yêu thích: nếu đã lưu thì bỏ, chưa lưu thì thêm.
     * Trả về true nếu sau thao tác tin nằm trong danh sách yêu thích.
     */
    public boolean toggle(int userId, int propertyId) throws SQLException {
        if (isFavorite(userId, propertyId)) {
            String delSql = "DELETE FROM favorites WHERE user_id = ? AND property_id = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(delSql)) {
                ps.setInt(1, userId);
                ps.setInt(2, propertyId);
                ps.executeUpdate();
            }
            return false;
        }
        String insSql = "INSERT INTO favorites (user_id, property_id) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(insSql)) {
            ps.setInt(1, userId);
            ps.setInt(2, propertyId);
            ps.executeUpdate();
        }
        return true;
    }

    public Set<Integer> findFavoritePropertyIds(int userId) throws SQLException {
        String sql = "SELECT property_id FROM favorites WHERE user_id = ?";
        Set<Integer> ids = new HashSet<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("property_id"));
                }
            }
        }
        return ids;
    }

    public List<Property> findFavoritesByUserId(int userId) throws SQLException {
        String sql = "SELECT p.*, c.name AS category_name, l.city, l.district, l.ward, "
                + "u.full_name AS owner_name, u.phone AS owner_phone, u.email AS owner_email, "
                + "(SELECT pi.image_url FROM property_images pi WHERE pi.property_id = p.id "
                + " ORDER BY pi.is_cover DESC, pi.id ASC LIMIT 1) AS cover_image "
                + "FROM favorites f "
                + "JOIN properties p ON f.property_id = p.id "
                + "JOIN categories c ON p.category_id = c.id "
                + "JOIN locations l ON p.location_id = l.id "
                + "JOIN users u ON p.user_id = u.id "
                + "WHERE f.user_id = ? AND p.status = 'APPROVED' "
                + "ORDER BY p.created_at DESC";
        List<Property> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(PropertyDAO.mapRow(rs));
                }
            }
        }
        return list;
    }
}
