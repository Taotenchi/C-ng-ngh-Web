package com.nhadat.model;

/**
 * Đối tượng thống kê tổng quan cho trang Dashboard của Admin.
 */
public class DashboardStats {

    private int totalUsers;
    private int activeUsers;
    private int lockedUsers;
    private int totalProperties;
    private int pendingProperties;
    private int approvedProperties;
    private int hiddenProperties;
    private int saleProperties;
    private int rentProperties;
    private long totalViews;
    private int totalContacts;
    private int totalCategories;
    private int totalLocations;

    public int getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(int totalUsers) {
        this.totalUsers = totalUsers;
    }

    public int getActiveUsers() {
        return activeUsers;
    }

    public void setActiveUsers(int activeUsers) {
        this.activeUsers = activeUsers;
    }

    public int getLockedUsers() {
        return lockedUsers;
    }

    public void setLockedUsers(int lockedUsers) {
        this.lockedUsers = lockedUsers;
    }

    public int getTotalProperties() {
        return totalProperties;
    }

    public void setTotalProperties(int totalProperties) {
        this.totalProperties = totalProperties;
    }

    public int getPendingProperties() {
        return pendingProperties;
    }

    public void setPendingProperties(int pendingProperties) {
        this.pendingProperties = pendingProperties;
    }

    public int getApprovedProperties() {
        return approvedProperties;
    }

    public void setApprovedProperties(int approvedProperties) {
        this.approvedProperties = approvedProperties;
    }

    public int getHiddenProperties() {
        return hiddenProperties;
    }

    public void setHiddenProperties(int hiddenProperties) {
        this.hiddenProperties = hiddenProperties;
    }

    public int getSaleProperties() {
        return saleProperties;
    }

    public void setSaleProperties(int saleProperties) {
        this.saleProperties = saleProperties;
    }

    public int getRentProperties() {
        return rentProperties;
    }

    public void setRentProperties(int rentProperties) {
        this.rentProperties = rentProperties;
    }

    public long getTotalViews() {
        return totalViews;
    }

    public void setTotalViews(long totalViews) {
        this.totalViews = totalViews;
    }

    public int getTotalContacts() {
        return totalContacts;
    }

    public void setTotalContacts(int totalContacts) {
        this.totalContacts = totalContacts;
    }

    public int getTotalCategories() {
        return totalCategories;
    }

    public void setTotalCategories(int totalCategories) {
        this.totalCategories = totalCategories;
    }

    public int getTotalLocations() {
        return totalLocations;
    }

    public void setTotalLocations(int totalLocations) {
        this.totalLocations = totalLocations;
    }
}
