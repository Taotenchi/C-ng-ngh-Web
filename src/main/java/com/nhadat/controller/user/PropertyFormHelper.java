package com.nhadat.controller.user;

import com.nhadat.dao.CategoryDAO;
import com.nhadat.dao.LocationDAO;
import com.nhadat.model.Property;
import com.nhadat.util.UploadUtil;
import com.nhadat.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp hỗ trợ đọc, kiểm tra hợp lệ dữ liệu biểu mẫu và ảnh upload cho tin đăng.
 */
final class PropertyFormHelper {

    private PropertyFormHelper() {
    }

    static Property bindAndValidate(HttpServletRequest req, CategoryDAO categoryDAO, LocationDAO locationDAO,
                                    List<String> errors) throws SQLException {
        Property p = new Property();
        String title = ValidationUtil.trimToEmpty(req.getParameter("title"));
        String description = ValidationUtil.trimToEmpty(req.getParameter("description"));
        String priceRaw = req.getParameter("price");
        String areaRaw = req.getParameter("area");
        String address = ValidationUtil.trimToEmpty(req.getParameter("address"));
        int bedrooms = ValidationUtil.parseNonNegativeInt(req.getParameter("bedrooms"), -1);
        int bathrooms = ValidationUtil.parseNonNegativeInt(req.getParameter("bathrooms"), -1);
        String type = ValidationUtil.trimToEmpty(req.getParameter("type")).toUpperCase();
        Integer categoryId = ValidationUtil.parsePositiveInt(req.getParameter("categoryId"));
        Integer locationId = ValidationUtil.parsePositiveInt(req.getParameter("locationId"));

        if (title.length() < 10 || title.length() > 200) {
            errors.add("Tiêu đề tin đăng phải từ 10 đến 200 ký tự.");
        }
        if (description.length() < 20 || description.length() > 5000) {
            errors.add("Mô tả chi tiết phải từ 20 đến 5000 ký tự.");
        }
        BigDecimal price = ValidationUtil.parsePositiveBigDecimal(priceRaw);
        if (price == null || price.compareTo(new BigDecimal("999999999999999")) > 0) {
            errors.add("Giá bất động sản phải là số dương hợp lệ.");
        }
        BigDecimal area = ValidationUtil.parsePositiveBigDecimal(areaRaw);
        if (area == null || area.compareTo(new BigDecimal("99999999.99")) > 0) {
            errors.add("Diện tích phải là số dương hợp lệ (m²).");
        }
        if (address.length() < 5 || address.length() > 255) {
            errors.add("Địa chỉ cụ thể phải từ 5 đến 255 ký tự.");
        }
        if (bedrooms < 0 || bedrooms > 50) {
            errors.add("Số phòng ngủ phải từ 0 đến 50.");
        }
        if (bathrooms < 0 || bathrooms > 50) {
            errors.add("Số phòng tắm phải từ 0 đến 50.");
        }
        if (!"SALE".equals(type) && !"RENT".equals(type)) {
            errors.add("Loại giao dịch phải là Mua bán hoặc Cho thuê.");
        }
        if (categoryId == null || categoryDAO.findById(categoryId) == null) {
            errors.add("Vui lòng chọn danh mục bất động sản hợp lệ.");
        }
        if (locationId == null || locationDAO.findById(locationId) == null) {
            errors.add("Vui lòng chọn khu vực hợp lệ.");
        }

        p.setTitle(title);
        p.setDescription(description);
        p.setPrice(price);
        p.setArea(area);
        p.setAddress(address);
        p.setBedrooms(Math.max(0, bedrooms));
        p.setBathrooms(Math.max(0, bathrooms));
        p.setType("RENT".equals(type) ? "RENT" : "SALE");
        p.setCategoryId(categoryId != null ? categoryId : 0);
        p.setLocationId(locationId != null ? locationId : 0);
        return p;
    }

    static List<Part> extractAndValidateImageParts(HttpServletRequest req, int existingRemainingCount,
                                                   List<String> errors) throws IOException, ServletException {
        List<Part> imageParts = new ArrayList<>();
        for (Part part : req.getParts()) {
            if ("images".equals(part.getName()) && part.getSubmittedFileName() != null
                    && !part.getSubmittedFileName().trim().isEmpty()) {
                imageParts.add(part);
            }
        }
        if (existingRemainingCount + imageParts.size() > UploadUtil.MAX_IMAGES) {
            errors.add("Tổng số ảnh của mỗi tin không được vượt quá " + UploadUtil.MAX_IMAGES + " ảnh.");
            return imageParts;
        }
        for (Part part : imageParts) {
            String err = UploadUtil.validateImagePart(part);
            if (err != null) {
                errors.add("Ảnh \"" + part.getSubmittedFileName() + "\": " + err);
            }
        }
        return imageParts;
    }

    static List<String> saveParts(List<Part> parts) throws IOException {
        List<String> savedUrls = new ArrayList<>();
        try {
            for (Part part : parts) {
                savedUrls.add(UploadUtil.saveImage(part));
            }
            return savedUrls;
        } catch (IOException | RuntimeException e) {
            deleteAllQuietly(savedUrls);
            throw e;
        }
    }

    static void deleteAllQuietly(List<String> urls) {
        if (urls == null) {
            return;
        }
        for (String url : urls) {
            UploadUtil.deleteImageFile(url);
        }
    }

    static void loadDropdownData(HttpServletRequest req, CategoryDAO categoryDAO, LocationDAO locationDAO)
            throws SQLException {
        req.setAttribute("categories", categoryDAO.findAll(false));
        req.setAttribute("locations", locationDAO.findAll(false));
    }
}
