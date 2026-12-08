package com.shop.dao;

import com.shop.model.User;
import com.shop.util.DBConnection;
import java.sql.*;

public class UserDAO {
    public User login(String username, String password) throws Exception {
        String sql = "SELECT id, username, full_name, role, staffID, customerID " +
                     "FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Integer staffId = (Integer) rs.getObject("staffID");
                    Integer customerId = (Integer) rs.getObject("customerID");
                    return new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("full_name"),
                            rs.getString("role"),
                            staffId,
                            customerId);
                }
            }
        }
        return null;
    }

    public boolean usernameExists(String username) throws Exception {
        String sql = "SELECT 1 FROM users WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public User registerCustomer(String username, String password, String fullName,
                                 String phone, String email, String address) throws Exception {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int customerID;
                String insertCustomer = "INSERT INTO customers (customerName, phoneNumber, email, address) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertCustomer, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, fullName);
                    ps.setString(2, phone);
                    ps.setString(3, email);
                    ps.setString(4, address);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        customerID = keys.getInt(1);
                    }
                }

                int userId;
                String insertUser = "INSERT INTO users (username, password, full_name, role, customerID) VALUES (?, ?, ?, 'CUSTOMER', ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertUser, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, username);
                    ps.setString(2, password);
                    ps.setString(3, fullName);
                    ps.setInt(4, customerID);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        userId = keys.getInt(1);
                    }
                }

                conn.commit();
                return new User(userId, username, fullName, "CUSTOMER", null, customerID);
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }
}
