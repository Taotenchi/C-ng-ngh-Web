package com.nhadat.dao;

import com.nhadat.model.Category;
import com.nhadat.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO thao tác dữ liệu bảng categories.
 */
public class CategoryDAO {

    /**
     * Lấy tất cả danh mục kèm số lượng tin đăng (chỉ tin đã duyệt hoặc tất cả tin).
     */
    public List<Category> findAll(boolean approvedOnly) throws SQLException {
        String joinCondition = approvedOnly ? "AND p.status = 'APPROVED'" : "";
        String sql = "SELECT c.id, c.name, COUNT(p.id) AS property_count "
                + "FROM categories c "
                + "LEFT JOIN properties p ON p.category_id = c.id " + joinCondition + " "
                + "GROUP BY c.id, c.name "
                + "ORDER BY c.id ASC";
        List<Category> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Category c = new Category();
                c.setId(rs.getInt("id"));
                c.setName(rs.getString("name"));
                c.setPropertyCount(rs.getInt("property_count"));
                list.add(c);
            }
        }
        return list;
    }

    public Category findById(int id) throws SQLException {
        String sql = "SELECT id, name FROM categories WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Category(rs.getInt("id"), rs.getString("name"));
                }
                return null;
            }
        }
    }

    public boolean existsByName(String name, Integer excludeId) throws SQLException {
        String sql = excludeId == null
                ? "SELECT 1 FROM categories WHERE LOWER(name) = LOWER(?)"
                : "SELECT 1 FROM categories WHERE LOWER(name) = LOWER(?) AND id <> ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            if (excludeId != null) {
                ps.setInt(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean create(String name) throws SQLException {
        String sql = "INSERT INTO categories (name) VALUES (?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(int id, String name) throws SQLException {
        String sql = "UPDATE categories SET name = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean isInUse(int id) throws SQLException {
        String sql = "SELECT 1 FROM properties WHERE category_id = ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM categories WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
