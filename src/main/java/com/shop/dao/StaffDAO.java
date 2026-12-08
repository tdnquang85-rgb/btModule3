package com.shop.dao;

import com.shop.model.Staff;
import com.shop.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StaffDAO {
    public List<Staff> findAll() throws Exception {
        List<Staff> list = new ArrayList<>();
        String sql = "SELECT staffID, staffName, position, phoneNumber, email FROM staff ORDER BY staffID";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Staff(
                        rs.getInt("staffID"),
                        rs.getString("staffName"),
                        rs.getString("position"),
                        rs.getString("phoneNumber"),
                        rs.getString("email")));
            }
        }
        return list;
    }

    public void insert(Staff s) throws Exception {
        String sql = "INSERT INTO staff (staffName, position, phoneNumber, email) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getStaffName());
            ps.setString(2, s.getPosition());
            ps.setString(3, s.getPhoneNumber());
            ps.setString(4, s.getEmail());
            ps.executeUpdate();
        }
    }
}
