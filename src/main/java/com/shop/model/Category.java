package com.shop.model;

public class Category {
    private int categoryID;
    private String categoryName;
    private String discription;

    public Category() {
    }

    public Category(int categoryID, String categoryName, String discription) {
        this.categoryID = categoryID;
        this.categoryName = categoryName;
        this.discription = discription;
    }

    public int getCategoryID() {
        return categoryID;
    }

    public void setCategoryID(int categoryID) {
        this.categoryID = categoryID;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getDiscription() {
        return discription;
    }

    public void setDiscription(String discription) {
        this.discription = discription;
    }
}
