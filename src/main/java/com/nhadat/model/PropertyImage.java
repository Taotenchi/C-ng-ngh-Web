package com.nhadat.model;

/**
 * Thực thể hình ảnh bất động sản ánh xạ bảng property_images.
 */
public class PropertyImage {

    private int id;
    private int propertyId;
    private String imageUrl;
    private boolean cover;

    public PropertyImage() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPropertyId() {
        return propertyId;
    }

    public void setPropertyId(int propertyId) {
        this.propertyId = propertyId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public boolean isCover() {
        return cover;
    }

    public void setCover(boolean cover) {
        this.cover = cover;
    }
}
