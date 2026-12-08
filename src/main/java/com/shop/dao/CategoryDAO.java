package com.shop.dao;

import com.shop.model.Category;
import com.shop.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {
    public List<Category> findAll() throws Exception {
        List<Category> list = new ArrayList<>();
        String sql = "SELECT categoryID, categoryName, discription FROM categories ORDER BY categoryID";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Category(
                        rs.getInt("categoryID"),
                        rs.getString("categoryName"),
                        rs.getString("discription")));
            }
        }
        return list;
    }

    public Category findById(int id) throws Exception {
        String sql = "SELECT categoryID, categoryName, discription FROM categories WHERE categoryID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Category(
                            rs.getInt("categoryID"),
                            rs.getString("categoryName"),
                            rs.getString("discription"));
                }
            }
        }
        return null;
    }

    public void insert(Category c) throws Exception {
        String sql = "INSERT INTO categories (categoryName, discription) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getCategoryName());
            ps.setString(2, c.getDiscription());
            ps.executeUpdate();
        }
    }

    public void update(Category c) throws Exception {
        String sql = "UPDATE categories SET categoryName = ?, discription = ? WHERE categoryID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getCategoryName());
            ps.setString(2, c.getDiscription());
            ps.setInt(3, c.getCategoryID());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws Exception {
        String sql = "DELETE FROM categories WHERE categoryID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
