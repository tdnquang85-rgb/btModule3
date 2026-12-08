package com.shop.model;

public class Staff {
    private int staffID;
    private String staffName;
    private String position;
    private String phoneNumber;
    private String email;

    public Staff() {
    }

    public Staff(int staffID, String staffName, String position, String phoneNumber, String email) {
        this.staffID = staffID;
        this.staffName = staffName;
        this.position = position;
        this.phoneNumber = phoneNumber;
        this.email = email;
    }

    public int getStaffID() {
        return staffID;
    }

    public void setStaffID(int staffID) {
        this.staffID = staffID;
    }

    public String getStaffName() {
        return staffName;
    }

    public void setStaffName(String staffName) {
        this.staffName = staffName;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
