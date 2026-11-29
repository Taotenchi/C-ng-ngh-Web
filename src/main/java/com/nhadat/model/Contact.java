package com.nhadat.model;

import com.nhadat.util.FormatUtil;

import java.sql.Timestamp;

/**
 * Thực thể liên hệ gửi tới người đăng tin ánh xạ bảng contacts.
 */
public class Contact {

    private int id;
    private int propertyId;
    private String senderName;
    private String senderPhone;
    private String senderEmail;
    private String message;
    private Timestamp createdAt;

    // Thuộc tính mở rộng từ JOIN
    private String propertyTitle;

    public Contact() {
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

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getSenderPhone() {
        return senderPhone;
    }

    public void setSenderPhone(String senderPhone) {
        this.senderPhone = senderPhone;
    }

    public String getSenderEmail() {
        return senderEmail;
    }

    public void setSenderEmail(String senderEmail) {
        this.senderEmail = senderEmail;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getPropertyTitle() {
        return propertyTitle;
    }

    public void setPropertyTitle(String propertyTitle) {
        this.propertyTitle = propertyTitle;
    }

    public String getCreatedAtFormatted() {
        return FormatUtil.formatDateTime(createdAt);
    }
}
