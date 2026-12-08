package com.shop.dao;

import com.shop.model.Supplier;
import com.shop.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SupplierDAO {
    public List<Supplier> findAll() throws Exception {
        List<Supplier> list = new ArrayList<>();
        String sql = "SELECT supplierID, supplierName, phone, email, address FROM supplier ORDER BY supplierID";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Supplier(
                        rs.getInt("supplierID"),
                        rs.getString("supplierName"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("address")));
            }
        }
        return list;
    }

    public void insert(Supplier s) throws Exception {
        String sql = "INSERT INTO supplier (supplierName, phone, email, address) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getSupplierName());
            ps.setString(2, s.getPhone());
            ps.setString(3, s.getEmail());
            ps.setString(4, s.getAddress());
            ps.executeUpdate();
        }
    }
}
