package com.shop.dao;

import com.shop.model.Product;
import com.shop.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    private Product mapRow(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setProductID(rs.getInt("productID"));
        p.setCategoryID(rs.getInt("categoryID"));
        p.setCategoryName(rs.getString("categoryName"));
        p.setProductName(rs.getString("productName"));
        p.setManufacturer(rs.getString("manufacturer"));
        p.setParameters(rs.getString("parameters"));
        p.setPrice(rs.getDouble("price"));
        p.setWarrantyPriod(rs.getInt("warrantyPriod"));
        p.setStock(rs.getInt("stock"));
        return p;
    }

    public List<Product> findAll() throws Exception {
        return findAll(null, null);
    }

    public List<Product> findAll(Integer categoryID, String keyword) throws Exception {
        List<Product> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT p.productID, p.categoryID, c.categoryName, p.productName, " +
                "p.manufacturer, p.parameters, p.price, p.warrantyPriod, " +
                "COALESCE(SUM(CASE WHEN s.productStatus = 'Còn hàng' THEN 1 ELSE 0 END), 0) AS stock " +
                "FROM products p " +
                "LEFT JOIN categories c ON p.categoryID = c.categoryID " +
                "LEFT JOIN serials s ON p.productID = s.productID " +
                "WHERE 1=1 ");

        List<Object> params = new ArrayList<>();
        if (categoryID != null && categoryID > 0) {
            sql.append("AND p.categoryID = ? ");
            params.add(categoryID);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (p.productName LIKE ? OR p.manufacturer LIKE ? OR p.parameters LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append("GROUP BY p.productID, p.categoryID, c.categoryName, p.productName, " +
                   "p.manufacturer, p.parameters, p.price, p.warrantyPriod " +
                   "ORDER BY p.productID DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Product findById(int id) throws Exception {
        String sql = "SELECT p.productID, p.categoryID, c.categoryName, p.productName, " +
                     "p.manufacturer, p.parameters, p.price, p.warrantyPriod, " +
                     "COALESCE(SUM(CASE WHEN s.productStatus = 'Còn hàng' THEN 1 ELSE 0 END), 0) AS stock " +
                     "FROM products p " +
                     "LEFT JOIN categories c ON p.categoryID = c.categoryID " +
                     "LEFT JOIN serials s ON p.productID = s.productID " +
                     "WHERE p.productID = ? " +
                     "GROUP BY p.productID, p.categoryID, c.categoryName, p.productName, " +
                     "p.manufacturer, p.parameters, p.price, p.warrantyPriod";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public void insert(Product p) throws Exception {
        String sql = "INSERT INTO products (categoryID, productName, manufacturer, parameters, price, warrantyPriod) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getCategoryID());
            ps.setString(2, p.getProductName());
            ps.setString(3, p.getManufacturer());
            ps.setString(4, p.getParameters());
            ps.setDouble(5, p.getPrice());
            ps.setInt(6, p.getWarrantyPriod());
            ps.executeUpdate();
        }
    }

    public void update(Product p) throws Exception {
        String sql = "UPDATE products SET categoryID = ?, productName = ?, manufacturer = ?, " +
                     "parameters = ?, price = ?, warrantyPriod = ? WHERE productID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getCategoryID());
            ps.setString(2, p.getProductName());
            ps.setString(3, p.getManufacturer());
            ps.setString(4, p.getParameters());
            ps.setDouble(5, p.getPrice());
            ps.setInt(6, p.getWarrantyPriod());
            ps.setInt(7, p.getProductID());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws Exception {
        String sql = "DELETE FROM products WHERE productID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
