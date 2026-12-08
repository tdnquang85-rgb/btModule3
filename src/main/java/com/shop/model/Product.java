package com.shop.model;

public class Product {
    private int productID;
    private int categoryID;
    private String categoryName;
    private String productName;
    private String manufacturer;
    private String parameters;
    private double price;
    private int warrantyPriod;
    private int stock;

    public Product() {
    }

    public Product(int productID, int categoryID, String productName, String manufacturer,
                   String parameters, double price, int warrantyPriod) {
        this.productID = productID;
        this.categoryID = categoryID;
        this.productName = productName;
        this.manufacturer = manufacturer;
        this.parameters = parameters;
        this.price = price;
        this.warrantyPriod = warrantyPriod;
    }

    public int getProductID() {
        return productID;
    }

    public void setProductID(int productID) {
        this.productID = productID;
    }

    public int getId() {
        return productID;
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

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getName() {
        return productName;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public String getParameters() {
        return parameters;
    }

    public void setParameters(String parameters) {
        this.parameters = parameters;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getWarrantyPriod() {
        return warrantyPriod;
    }

    public void setWarrantyPriod(int warrantyPriod) {
        this.warrantyPriod = warrantyPriod;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }
}
