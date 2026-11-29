package com.nhadat.dao;

import com.nhadat.model.DashboardStats;
import com.nhadat.model.Property;
import com.nhadat.model.PropertyFilter;
import com.nhadat.model.PropertyImage;
import com.nhadat.util.DBConnection;
import com.nhadat.util.ValidationUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO thao tác dữ liệu bảng properties, property_images và thống kê tổng hợp.
 */
public class PropertyDAO {

    private static final String BASE_SELECT =
            "SELECT p.*, c.name AS category_name, l.city, l.district, l.ward, "
                    + "u.full_name AS owner_name, u.phone AS owner_phone, u.email AS owner_email, "
                    + "(SELECT pi.image_url FROM property_images pi WHERE pi.property_id = p.id "
                    + " ORDER BY pi.is_cover DESC, pi.id ASC LIMIT 1) AS cover_image "
                    + "FROM properties p "
                    + "JOIN categories c ON p.category_id = c.id "
                    + "JOIN locations l ON p.location_id = l.id "
                    + "JOIN users u ON p.user_id = u.id ";

    public static Property mapRow(ResultSet rs) throws SQLException {
        Property p = new Property();
        p.setId(rs.getInt("id"));
        p.setTitle(rs.getString("title"));
        p.setDescription(rs.getString("description"));
        p.setPrice(rs.getBigDecimal("price"));
        p.setArea(rs.getBigDecimal("area"));
        p.setAddress(rs.getString("address"));
        p.setBedrooms(rs.getInt("bedrooms"));
        p.setBathrooms(rs.getInt("bathrooms"));
        p.setType(rs.getString("type"));
        p.setCategoryId(rs.getInt("category_id"));
        p.setLocationId(rs.getInt("location_id"));
        p.setUserId(rs.getInt("user_id"));
        p.setStatus(rs.getString("status"));
        p.setViews(rs.getInt("views"));
        p.setCreatedAt(rs.getTimestamp("created_at"));
        p.setUpdatedAt(rs.getTimestamp("updated_at"));
        p.setCategoryName(rs.getString("category_name"));
        p.setCity(rs.getString("city"));
        p.setDistrict(rs.getString("district"));
        p.setWard(rs.getString("ward"));
        p.setOwnerName(rs.getString("owner_name"));
        p.setOwnerPhone(rs.getString("owner_phone"));
        p.setOwnerEmail(rs.getString("owner_email"));
        p.setCoverImage(rs.getString("cover_image"));
        return p;
    }

    public List<Property> findLatestApproved(int limit) throws SQLException {
        String sql = BASE_SELECT + "WHERE p.status = 'APPROVED' ORDER BY p.created_at DESC, p.id DESC LIMIT ?";
        List<Property> list = new ArrayList<>();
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

    public List<Property> findMostViewedApproved(int limit) throws SQLException {
        String sql = BASE_SELECT + "WHERE p.status = 'APPROVED' ORDER BY p.views DESC, p.created_at DESC LIMIT ?";
        List<Property> list = new ArrayList<>();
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

    public List<Property> search(PropertyFilter filter) throws SQLException {
        List<Object> params = new ArrayList<>();
        String whereClause = buildWhereClause(filter, params);
        String orderBy = resolveOrderBy(filter.getSort());
        String sql = BASE_SELECT + whereClause + " " + orderBy + " LIMIT ? OFFSET ?";
        params.add(filter.getPageSize());
        params.add(filter.getOffset());

        List<Property> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setParameters(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int count(PropertyFilter filter) throws SQLException {
        List<Object> params = new ArrayList<>();
        String whereClause = buildWhereClause(filter, params);
        String sql = "SELECT COUNT(*) FROM properties p "
                + "JOIN categories c ON p.category_id = c.id "
                + "JOIN locations l ON p.location_id = l.id "
                + whereClause;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setParameters(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private String buildWhereClause(PropertyFilter filter, List<Object> params) {
        StringBuilder where = new StringBuilder("WHERE 1=1");
        if (!ValidationUtil.isBlank(filter.getStatus()) && !"ALL".equalsIgnoreCase(filter.getStatus())) {
            where.append(" AND p.status = ?");
            params.add(filter.getStatus().trim().toUpperCase());
        }
        if (!ValidationUtil.isBlank(filter.getKeyword())) {
            String like = "%" + filter.getKeyword().trim() + "%";
            where.append(" AND (p.title LIKE ? OR p.address LIKE ? OR l.city LIKE ? OR l.district LIKE ? OR l.ward LIKE ?)");
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if ("SALE".equalsIgnoreCase(filter.getType()) || "RENT".equalsIgnoreCase(filter.getType())) {
            where.append(" AND p.type = ?");
            params.add(filter.getType().trim().toUpperCase());
        }
        if (filter.getCategoryId() != null) {
            where.append(" AND p.category_id = ?");
            params.add(filter.getCategoryId());
        }
        if (filter.getLocationId() != null) {
            where.append(" AND p.location_id = ?");
            params.add(filter.getLocationId());
        }
        if (filter.getMinPrice() != null) {
            where.append(" AND p.price >= ?");
            params.add(filter.getMinPrice());
        }
        if (filter.getMaxPrice() != null) {
            where.append(" AND p.price <= ?");
            params.add(filter.getMaxPrice());
        }
        if (filter.getMinArea() != null) {
            where.append(" AND p.area >= ?");
            params.add(filter.getMinArea());
        }
        if (filter.getMaxArea() != null) {
            where.append(" AND p.area <= ?");
            params.add(filter.getMaxArea());
        }
        if (filter.getBedrooms() != null && filter.getBedrooms() > 0) {
            where.append(" AND p.bedrooms >= ?");
            params.add(filter.getBedrooms());
        }
        return where.toString();
    }

    private String resolveOrderBy(String sort) {
        if ("price_asc".equalsIgnoreCase(sort)) {
            return "ORDER BY p.price ASC, p.created_at DESC";
        }
        if ("price_desc".equalsIgnoreCase(sort)) {
            return "ORDER BY p.price DESC, p.created_at DESC";
        }
        if ("area_desc".equalsIgnoreCase(sort)) {
            return "ORDER BY p.area DESC, p.created_at DESC";
        }
        if ("views_desc".equalsIgnoreCase(sort)) {
            return "ORDER BY p.views DESC, p.created_at DESC";
        }
        return "ORDER BY p.created_at DESC, p.id DESC";
    }

    private void setParameters(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
    }

    public Property findById(int id) throws SQLException {
        String sql = BASE_SELECT + "WHERE p.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Property p = mapRow(rs);
                p.setImages(findImagesByPropertyId(conn, id));
                return p;
            }
        }
    }

    public List<Property> findRelated(int excludePropertyId, int categoryId, int locationId, int limit) throws SQLException {
        String sql = BASE_SELECT
                + "WHERE p.status = 'APPROVED' AND p.id <> ? AND (p.category_id = ? OR p.location_id = ?) "
                + "ORDER BY (p.category_id = ? AND p.location_id = ?) DESC, p.created_at DESC LIMIT ?";
        List<Property> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, excludePropertyId);
            ps.setInt(2, categoryId);
            ps.setInt(3, locationId);
            ps.setInt(4, categoryId);
            ps.setInt(5, locationId);
            ps.setInt(6, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Property> findByUserId(int userId) throws SQLException {
        String sql = BASE_SELECT + "WHERE p.user_id = ? ORDER BY p.created_at DESC, p.id DESC";
        List<Property> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Property> findRecentPending(int limit) throws SQLException {
        String sql = BASE_SELECT + "WHERE p.status = 'PENDING' ORDER BY p.created_at DESC, p.id DESC LIMIT ?";
        List<Property> list = new ArrayList<>();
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

    public void incrementViews(int propertyId) throws SQLException {
        String sql = "UPDATE properties SET views = views + 1 WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, propertyId);
            ps.executeUpdate();
        }
    }

    /**
     * Tạo mới tin đăng và danh sách ảnh trong cùng một transaction.
     */
    public int create(Property property, List<String> imageUrls) throws SQLException {
        String insertProp = "INSERT INTO properties "
                + "(title, description, price, area, address, bedrooms, bathrooms, type, category_id, location_id, user_id, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'PENDING')";
        String insertImg = "INSERT INTO property_images (property_id, image_url, is_cover) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psProp = conn.prepareStatement(insertProp, Statement.RETURN_GENERATED_KEYS)) {
                psProp.setString(1, property.getTitle());
                psProp.setString(2, property.getDescription());
                psProp.setBigDecimal(3, property.getPrice());
                psProp.setBigDecimal(4, property.getArea());
                psProp.setString(5, property.getAddress());
                psProp.setInt(6, property.getBedrooms());
                psProp.setInt(7, property.getBathrooms());
                psProp.setString(8, property.getType());
                psProp.setInt(9, property.getCategoryId());
                psProp.setInt(10, property.getLocationId());
                psProp.setInt(11, property.getUserId());
                psProp.executeUpdate();

                int propertyId;
                try (ResultSet keys = psProp.getGeneratedKeys()) {
                    if (!keys.next()) {
                        conn.rollback();
                        return 0;
                    }
                    propertyId = keys.getInt(1);
                }

                if (imageUrls != null && !imageUrls.isEmpty()) {
                    try (PreparedStatement psImg = conn.prepareStatement(insertImg)) {
                        for (int i = 0; i < imageUrls.size(); i++) {
                            psImg.setInt(1, propertyId);
                            psImg.setString(2, imageUrls.get(i));
                            psImg.setBoolean(3, i == 0);
                            psImg.addBatch();
                        }
                        psImg.executeBatch();
                    }
                }
                conn.commit();
                return propertyId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    /**
     * Cập nhật tin đăng của chủ sở hữu (kiểm tra user_id, đặt lại trạng thái PENDING, cập nhật ảnh).
     * Trả về danh sách image_url đã bị xóa để caller xóa file vật lý; trả về null nếu không có quyền hoặc không tồn tại.
     */
    public List<String> updateByOwner(Property property, List<String> newImageUrls,
                                      List<Integer> deleteImageIds, Integer coverImageId) throws SQLException {
        String updateSql = "UPDATE properties SET title = ?, description = ?, price = ?, area = ?, address = ?, "
                + "bedrooms = ?, bathrooms = ?, type = ?, category_id = ?, location_id = ?, "
                + "status = 'PENDING', updated_at = NOW() WHERE id = ? AND user_id = ?";

        List<String> deletedUrls = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    ps.setString(1, property.getTitle());
                    ps.setString(2, property.getDescription());
                    ps.setBigDecimal(3, property.getPrice());
                    ps.setBigDecimal(4, property.getArea());
                    ps.setString(5, property.getAddress());
                    ps.setInt(6, property.getBedrooms());
                    ps.setInt(7, property.getBathrooms());
                    ps.setString(8, property.getType());
                    ps.setInt(9, property.getCategoryId());
                    ps.setInt(10, property.getLocationId());
                    ps.setInt(11, property.getId());
                    ps.setInt(12, property.getUserId());
                    if (ps.executeUpdate() == 0) {
                        conn.rollback();
                        return null;
                    }
                }

                if (deleteImageIds != null && !deleteImageIds.isEmpty()) {
                    String findUrlSql = "SELECT image_url FROM property_images WHERE id = ? AND property_id = ?";
                    String delImgSql = "DELETE FROM property_images WHERE id = ? AND property_id = ?";
                    try (PreparedStatement psFind = conn.prepareStatement(findUrlSql);
                         PreparedStatement psDel = conn.prepareStatement(delImgSql)) {
                        for (Integer imgId : deleteImageIds) {
                            psFind.setInt(1, imgId);
                            psFind.setInt(2, property.getId());
                            try (ResultSet rs = psFind.executeQuery()) {
                                if (rs.next()) {
                                    deletedUrls.add(rs.getString("image_url"));
                                }
                            }
                            psDel.setInt(1, imgId);
                            psDel.setInt(2, property.getId());
                            psDel.executeUpdate();
                        }
                    }
                }

                if (newImageUrls != null && !newImageUrls.isEmpty()) {
                    String insertImgSql = "INSERT INTO property_images (property_id, image_url, is_cover) VALUES (?, ?, 0)";
                    try (PreparedStatement psIns = conn.prepareStatement(insertImgSql)) {
                        for (String url : newImageUrls) {
                            psIns.setInt(1, property.getId());
                            psIns.setString(2, url);
                            psIns.addBatch();
                        }
                        psIns.executeBatch();
                    }
                }

                if (coverImageId != null) {
                    try (PreparedStatement psReset = conn.prepareStatement("UPDATE property_images SET is_cover = 0 WHERE property_id = ?");
                         PreparedStatement psSet = conn.prepareStatement("UPDATE property_images SET is_cover = 1 WHERE id = ? AND property_id = ?")) {
                        psReset.setInt(1, property.getId());
                        psReset.executeUpdate();
                        psSet.setInt(1, coverImageId);
                        psSet.setInt(2, property.getId());
                        psSet.executeUpdate();
                    }
                }

                // Đảm bảo nếu còn ảnh thì luôn có 1 ảnh bìa
                ensureCoverImageExists(conn, property.getId());

                conn.commit();
                return deletedUrls;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private void ensureCoverImageExists(Connection conn, int propertyId) throws SQLException {
        String checkSql = "SELECT 1 FROM property_images WHERE property_id = ? AND is_cover = 1 LIMIT 1";
        try (PreparedStatement psCheck = conn.prepareStatement(checkSql)) {
            psCheck.setInt(1, propertyId);
            try (ResultSet rs = psCheck.executeQuery()) {
                if (rs.next()) {
                    return;
                }
            }
        }
        String firstIdSql = "SELECT id FROM property_images WHERE property_id = ? ORDER BY id ASC LIMIT 1";
        try (PreparedStatement psFirst = conn.prepareStatement(firstIdSql)) {
            psFirst.setInt(1, propertyId);
            try (ResultSet rs = psFirst.executeQuery()) {
                if (rs.next()) {
                    int firstId = rs.getInt("id");
                    try (PreparedStatement psUpdate = conn.prepareStatement("UPDATE property_images SET is_cover = 1 WHERE id = ?")) {
                        psUpdate.setInt(1, firstId);
                        psUpdate.executeUpdate();
                    }
                }
            }
        }
    }

    public List<String> deleteByOwner(int propertyId, int userId) throws SQLException {
        return deleteInternal(propertyId, userId);
    }

    public List<String> deleteByAdmin(int propertyId) throws SQLException {
        return deleteInternal(propertyId, null);
    }

    private List<String> deleteInternal(int propertyId, Integer ownerId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String verifySql = ownerId != null
                        ? "SELECT id FROM properties WHERE id = ? AND user_id = ?"
                        : "SELECT id FROM properties WHERE id = ?";
                try (PreparedStatement psVerify = conn.prepareStatement(verifySql)) {
                    psVerify.setInt(1, propertyId);
                    if (ownerId != null) {
                        psVerify.setInt(2, ownerId);
                    }
                    try (ResultSet rs = psVerify.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return null;
                        }
                    }
                }

                List<String> imageUrls = new ArrayList<>();
                try (PreparedStatement psImg = conn.prepareStatement("SELECT image_url FROM property_images WHERE property_id = ?")) {
                    psImg.setInt(1, propertyId);
                    try (ResultSet rs = psImg.executeQuery()) {
                        while (rs.next()) {
                            imageUrls.add(rs.getString("image_url"));
                        }
                    }
                }

                String deleteSql = ownerId != null
                        ? "DELETE FROM properties WHERE id = ? AND user_id = ?"
                        : "DELETE FROM properties WHERE id = ?";
                try (PreparedStatement psDel = conn.prepareStatement(deleteSql)) {
                    psDel.setInt(1, propertyId);
                    if (ownerId != null) {
                        psDel.setInt(2, ownerId);
                    }
                    psDel.executeUpdate();
                }

                conn.commit();
                return imageUrls;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public boolean updateStatus(int propertyId, String status) throws SQLException {
        String sql = "UPDATE properties SET status = ?, updated_at = NOW() WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, propertyId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<PropertyImage> findImagesByPropertyId(int propertyId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return findImagesByPropertyId(conn, propertyId);
        }
    }

    private List<PropertyImage> findImagesByPropertyId(Connection conn, int propertyId) throws SQLException {
        String sql = "SELECT id, property_id, image_url, is_cover FROM property_images WHERE property_id = ? ORDER BY is_cover DESC, id ASC";
        List<PropertyImage> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, propertyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PropertyImage img = new PropertyImage();
                    img.setId(rs.getInt("id"));
                    img.setPropertyId(rs.getInt("property_id"));
                    img.setImageUrl(rs.getString("image_url"));
                    img.setCover(rs.getBoolean("is_cover"));
                    list.add(img);
                }
            }
        }
        return list;
    }

    public DashboardStats getDashboardStats() throws SQLException {
        DashboardStats stats = new DashboardStats();
        try (Connection conn = DBConnection.getConnection()) {
            String userSql = "SELECT COUNT(*) AS total, "
                    + "SUM(CASE WHEN status = 'ACTIVE' THEN 1 ELSE 0 END) AS active_cnt, "
                    + "SUM(CASE WHEN status = 'LOCKED' THEN 1 ELSE 0 END) AS locked_cnt FROM users";
            try (PreparedStatement ps = conn.prepareStatement(userSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.setTotalUsers(rs.getInt("total"));
                    stats.setActiveUsers(rs.getInt("active_cnt"));
                    stats.setLockedUsers(rs.getInt("locked_cnt"));
                }
            }

            String propSql = "SELECT COUNT(*) AS total, "
                    + "SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) AS pending_cnt, "
                    + "SUM(CASE WHEN status = 'APPROVED' THEN 1 ELSE 0 END) AS approved_cnt, "
                    + "SUM(CASE WHEN status = 'HIDDEN' THEN 1 ELSE 0 END) AS hidden_cnt, "
                    + "SUM(CASE WHEN type = 'SALE' THEN 1 ELSE 0 END) AS sale_cnt, "
                    + "SUM(CASE WHEN type = 'RENT' THEN 1 ELSE 0 END) AS rent_cnt, "
                    + "COALESCE(SUM(views), 0) AS total_views FROM properties";
            try (PreparedStatement ps = conn.prepareStatement(propSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.setTotalProperties(rs.getInt("total"));
                    stats.setPendingProperties(rs.getInt("pending_cnt"));
                    stats.setApprovedProperties(rs.getInt("approved_cnt"));
                    stats.setHiddenProperties(rs.getInt("hidden_cnt"));
                    stats.setSaleProperties(rs.getInt("sale_cnt"));
                    stats.setRentProperties(rs.getInt("rent_cnt"));
                    stats.setTotalViews(rs.getLong("total_views"));
                }
            }

            String extraSql = "SELECT "
                    + "(SELECT COUNT(*) FROM contacts) AS total_contacts, "
                    + "(SELECT COUNT(*) FROM categories) AS total_categories, "
                    + "(SELECT COUNT(*) FROM locations) AS total_locations";
            try (PreparedStatement ps = conn.prepareStatement(extraSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.setTotalContacts(rs.getInt("total_contacts"));
                    stats.setTotalCategories(rs.getInt("total_categories"));
                    stats.setTotalLocations(rs.getInt("total_locations"));
                }
            }
        }
        return stats;
    }
}
