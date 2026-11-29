package com.nhadat.model;

/**
 * Thực thể địa điểm (Tỉnh/Thành phố, Quận/Huyện, Phường/Xã) ánh xạ bảng locations.
 */
public class Location {

    private int id;
    private String city;
    private String district;
    private String ward;
    private int propertyCount;

    public Location() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public int getPropertyCount() {
        return propertyCount;
    }

    public void setPropertyCount(int propertyCount) {
        this.propertyCount = propertyCount;
    }

    public String getFullName() {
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
}
