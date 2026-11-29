package com.nhadat.model;

import com.nhadat.util.FormatUtil;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Thực thể tin đăng bất động sản ánh xạ bảng properties cùng các thông tin liên kết.
 */
public class Property {

    private int id;
    private String title;
    private String description;
    private BigDecimal price;
    private BigDecimal area;
    private String address;
    private int bedrooms;
    private int bathrooms;
    private String type;
    private int categoryId;
    private int locationId;
    private int userId;
    private String status;
    private int views;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Thuộc tính mở rộng từ JOIN
    private String categoryName;
    private String city;
    private String district;
    private String ward;
    private String ownerName;
    private String ownerPhone;
    private String ownerEmail;
    private String coverImage;
    private List<PropertyImage> images = new ArrayList<>();

    public Property() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getArea() {
        return area;
    }

    public void setArea(BigDecimal area) {
        this.area = area;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public int getBedrooms() {
        return bedrooms;
    }

    public void setBedrooms(int bedrooms) {
        this.bedrooms = bedrooms;
    }

    public int getBathrooms() {
        return bathrooms;
    }

    public void setBathrooms(int bathrooms) {
        this.bathrooms = bathrooms;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public int getLocationId() {
        return locationId;
    }

    public void setLocationId(int locationId) {
        this.locationId = locationId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getViews() {
        return views;
    }

    public void setViews(int views) {
        this.views = views;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getWard() {
        return ward;
    }

    public void setWard(String ward) {
        this.ward = ward;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getOwnerPhone() {
        return ownerPhone;
    }

    public void setOwnerPhone(String ownerPhone) {
        this.ownerPhone = ownerPhone;
    }

    public String getOwnerEmail() {
        return ownerEmail;
    }

    public void setOwnerEmail(String ownerEmail) {
        this.ownerEmail = ownerEmail;
    }

    public String getCoverImage() {
        return coverImage;
    }

    public void setCoverImage(String coverImage) {
        this.coverImage = coverImage;
    }

    public List<PropertyImage> getImages() {
        return images;
    }

    public void setImages(List<PropertyImage> images) {
        this.images = images;
    }

    // Các getter tiện ích phục vụ JSP EL (không cần scriptlet)

    public String getFormattedPrice() {
        return FormatUtil.formatPrice(price, type);
    }

    public String getFormattedArea() {
        return FormatUtil.formatArea(area);
    }

    public String getCreatedAtFormatted() {
        return FormatUtil.formatDateTime(createdAt);
    }

    public String getCreatedDateFormatted() {
        return FormatUtil.formatDate(createdAt);
    }

    public String getUpdatedAtFormatted() {
        return FormatUtil.formatDateTime(updatedAt);
    }

    public String getFullLocation() {
        StringBuilder sb = new StringBuilder();
        if (ward != null && !ward.trim().isEmpty()) {
            sb.append(ward.trim()).append(", ");
        }
        if (district != null && !district.trim().isEmpty()) {
            sb.append(district.trim()).append(", ");
        }
        if (city != null) {
            sb.append(city.trim());
        }
        return sb.toString();
    }

    public String getTypeLabel() {
        return "SALE".equalsIgnoreCase(type) ? "Nhà đất bán" : "Nhà đất cho thuê";
    }

    public String getStatusLabel() {
        if ("APPROVED".equalsIgnoreCase(status)) {
            return "Đã duyệt";
        }
        if ("HIDDEN".equalsIgnoreCase(status)) {
            return "Đã ẩn";
        }
        return "Chờ duyệt";
    }

    public String getStatusBadgeClass() {
        if ("APPROVED".equalsIgnoreCase(status)) {
            return "bg-success";
        }
        if ("HIDDEN".equalsIgnoreCase(status)) {
            return "bg-secondary";
        }
        return "bg-warning text-dark";
    }

    public String getDisplayCover() {
        if (coverImage != null && !coverImage.trim().isEmpty()) {
            return coverImage;
        }
        return "/assets/images/sample-1.svg";
    }
}
