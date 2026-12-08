package com.shop.dao;

import com.shop.model.Customer;
import com.shop.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {
    public List<Customer> findAll() throws Exception {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT customerID, customerName, phoneNumber, email, address FROM customers ORDER BY customerID DESC";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Customer(
                        rs.getInt("customerID"),
                        rs.getString("customerName"),
                        rs.getString("phoneNumber"),
                        rs.getString("email"),
                        rs.getString("address")));
            }
        }
        return list;
    }

    public Customer findById(int id) throws Exception {
        String sql = "SELECT customerID, customerName, phoneNumber, email, address FROM customers WHERE customerID = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Customer(
                            rs.getInt("customerID"),
                            rs.getString("customerName"),
                            rs.getString("phoneNumber"),
                            rs.getString("email"),
                            rs.getString("address"));
                }
            }
        }
        return null;
    }

    public void update(Customer c) throws Exception {
        String sql = "UPDATE customers SET customerName = ?, phoneNumber = ?, email = ?, address = ? WHERE customerID = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getCustomerName());
            ps.setString(2, c.getPhoneNumber());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getAddress());
            ps.setInt(5, c.getCustomerID());
            ps.executeUpdate();
        }
    }
}
