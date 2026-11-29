package com.nhadat.model;

import com.nhadat.util.ValidationUtil;

import java.math.BigDecimal;

/**
 * Đối tượng đóng gói tham số tìm kiếm, lọc, sắp xếp và phân trang tin đăng.
 */
public class PropertyFilter {

    private String keyword;
    private String type;
    private Integer categoryId;
    private Integer locationId;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private BigDecimal minArea;
    private BigDecimal maxArea;
    private Integer bedrooms;
    private String sort = "newest";
    private String status = "APPROVED";
    private int page = 1;
    private int pageSize = 9;

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public Integer getLocationId() {
        return locationId;
    }

    public void setLocationId(Integer locationId) {
        this.locationId = locationId;
    }

    public BigDecimal getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(BigDecimal minPrice) {
        this.minPrice = minPrice;
    }

    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }

    public BigDecimal getMinArea() {
        return minArea;
    }

    public void setMinArea(BigDecimal minArea) {
        this.minArea = minArea;
    }

    public BigDecimal getMaxArea() {
        return maxArea;
    }

    public void setMaxArea(BigDecimal maxArea) {
        this.maxArea = maxArea;
    }

    public Integer getBedrooms() {
        return bedrooms;
    }

    public void setBedrooms(Integer bedrooms) {
        this.bedrooms = bedrooms;
    }

    public String getSort() {
        return sort;
    }

    public void setSort(String sort) {
        this.sort = sort;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = Math.max(1, page);
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public int getOffset() {
        return (page - 1) * pageSize;
    }

    /**
     * Tạo chuỗi query string giữ nguyên toàn bộ điều kiện lọc (trừ page) cho phân trang.
     */
    public String getQueryStringWithoutPage() {
        StringBuilder sb = new StringBuilder();
        appendParam(sb, "keyword", keyword);
        appendParam(sb, "type", type);
        appendParam(sb, "categoryId", categoryId != null ? categoryId.toString() : null);
        appendParam(sb, "locationId", locationId != null ? locationId.toString() : null);
        appendParam(sb, "minPrice", minPrice != null ? minPrice.toPlainString() : null);
        appendParam(sb, "maxPrice", maxPrice != null ? maxPrice.toPlainString() : null);
        appendParam(sb, "minArea", minArea != null ? minArea.toPlainString() : null);
        appendParam(sb, "maxArea", maxArea != null ? maxArea.toPlainString() : null);
        appendParam(sb, "bedrooms", bedrooms != null ? bedrooms.toString() : null);
        appendParam(sb, "sort", sort);
        return sb.toString();
    }

    private void appendParam(StringBuilder sb, String name, String value) {
        if (!ValidationUtil.isBlank(value)) {
            if (sb.length() > 0) {
                sb.append("&");
            }
            sb.append(name).append("=").append(ValidationUtil.urlEncode(value.trim()));
        }
    }
}
