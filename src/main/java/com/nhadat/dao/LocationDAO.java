package com.nhadat.dao;

import com.nhadat.model.Location;
import com.nhadat.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO thao tác dữ liệu bảng locations.
 */
public class LocationDAO {

    /**
     * Lấy tất cả khu vực kèm số lượng tin đăng.
     */
    public List<Location> findAll(boolean approvedOnly) throws SQLException {
        String joinCondition = approvedOnly ? "AND p.status = 'APPROVED'" : "";
        String sql = "SELECT l.id, l.city, l.district, l.ward, COUNT(p.id) AS property_count "
                + "FROM locations l "
                + "LEFT JOIN properties p ON p.location_id = l.id " + joinCondition + " "
                + "GROUP BY l.id, l.city, l.district, l.ward "
                + "ORDER BY l.city ASC, l.district ASC, l.ward ASC";
        List<Location> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Location l = new Location();
                l.setId(rs.getInt("id"));
                l.setCity(rs.getString("city"));
                l.setDistrict(rs.getString("district"));
                l.setWard(rs.getString("ward"));
                l.setPropertyCount(rs.getInt("property_count"));
                list.add(l);
            }
        }
        return list;
    }

    public Location findById(int id) throws SQLException {
        String sql = "SELECT id, city, district, ward FROM locations WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Location l = new Location();
                    l.setId(rs.getInt("id"));
                    l.setCity(rs.getString("city"));
                    l.setDistrict(rs.getString("district"));
                    l.setWard(rs.getString("ward"));
                    return l;
                }
                return null;
            }
        }
    }

    public boolean existsDuplicate(String city, String district, String ward, Integer excludeId) throws SQLException {
        String cleanWard = ward == null ? "" : ward.trim();
        String sql = excludeId == null
                ? "SELECT 1 FROM locations WHERE LOWER(city) = LOWER(?) AND LOWER(district) = LOWER(?) AND LOWER(COALESCE(ward, '')) = LOWER(?)"
                : "SELECT 1 FROM locations WHERE LOWER(city) = LOWER(?) AND LOWER(district) = LOWER(?) AND LOWER(COALESCE(ward, '')) = LOWER(?) AND id <> ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, city.trim());
            ps.setString(2, district.trim());
            ps.setString(3, cleanWard);
            if (excludeId != null) {
                ps.setInt(4, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean create(Location loc) throws SQLException {
        String sql = "INSERT INTO locations (city, district, ward) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, loc.getCity().trim());
            ps.setString(2, loc.getDistrict().trim());
            ps.setString(3, loc.getWard() != null && !loc.getWard().trim().isEmpty() ? loc.getWard().trim() : null);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Location loc) throws SQLException {
        String sql = "UPDATE locations SET city = ?, district = ?, ward = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, loc.getCity().trim());
            ps.setString(2, loc.getDistrict().trim());
            ps.setString(3, loc.getWard() != null && !loc.getWard().trim().isEmpty() ? loc.getWard().trim() : null);
            ps.setInt(4, loc.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean isInUse(int id) throws SQLException {
        String sql = "SELECT 1 FROM properties WHERE location_id = ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM locations WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
