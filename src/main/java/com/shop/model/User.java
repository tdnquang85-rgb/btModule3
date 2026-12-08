package com.shop.model;

public class User {
    private int id;
    private String username;
    private String fullName;
    private String role;
    private Integer staffID;
    private Integer customerID;

    public User() {
    }

    public User(int id, String username, String fullName, String role, Integer staffID, Integer customerID) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
        this.staffID = staffID;
        this.customerID = customerID;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Integer getStaffID() {
        return staffID;
    }

    public void setStaffID(Integer staffID) {
        this.staffID = staffID;
    }

    public Integer getCustomerID() {
        return customerID;
    }

    public void setCustomerID(Integer customerID) {
        this.customerID = customerID;
    }
}
