package com.shop.dao;

import com.shop.model.Warranty;
import com.shop.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WarrantyDAO {
    private Warranty mapRow(ResultSet rs) throws SQLException {
        Warranty w = new Warranty();
        w.setWarrantyID(rs.getInt("warrantyID"));
        w.setSerialID(rs.getInt("serialID"));
        w.setProductName(rs.getString("productName"));
        w.setManufacturer(rs.getString("manufacturer"));
        w.setStaffID((Integer) rs.getObject("staffID"));
        w.setStaffName(rs.getString("staffName"));
        w.setRecievingDate(rs.getDate("recievingDate"));
        w.setWarrantyDescription(rs.getString("warrantyDescription"));
        w.setWarrantyStatus(rs.getString("warrantyStatus"));
        return w;
    }

    public List<Warranty> findAll() throws Exception {
        List<Warranty> list = new ArrayList<>();
        String sql = "SELECT w.warrantyID, w.serialID, p.productName, p.manufacturer, " +
                     "w.staffID, st.staffName, w.recievingDate, w.warrantyDescription, w.warrantyStatus " +
                     "FROM warranty w " +
                     "LEFT JOIN serials s ON w.serialID = s.serialID " +
                     "LEFT JOIN products p ON s.productID = p.productID " +
                     "LEFT JOIN staff st ON w.staffID = st.staffID " +
                     "ORDER BY w.warrantyID DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Warranty> findBySerialId(int serialID) throws Exception {
        List<Warranty> list = new ArrayList<>();
        String sql = "SELECT w.warrantyID, w.serialID, p.productName, p.manufacturer, " +
                     "w.staffID, st.staffName, w.recievingDate, w.warrantyDescription, w.warrantyStatus " +
                     "FROM warranty w " +
                     "LEFT JOIN serials s ON w.serialID = s.serialID " +
                     "LEFT JOIN products p ON s.productID = p.productID " +
                     "LEFT JOIN staff st ON w.staffID = st.staffID " +
                     "WHERE w.serialID = ? ORDER BY w.warrantyID DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, serialID);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public void create(int serialID, int staffID, String description) throws Exception {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String sql = "INSERT INTO warranty (serialID, staffID, recievingDate, warrantyDescription, warrantyStatus) " +
                             "VALUES (?, ?, CURDATE(), ?, 'Tiếp nhận')";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, serialID);
                    ps.setInt(2, staffID);
                    ps.setString(3, description);
                    ps.executeUpdate();
                }

                String updateSerial = "UPDATE serials SET productStatus = 'Đang bảo hành' WHERE serialID = ?";
                try (PreparedStatement ps = conn.prepareStatement(updateSerial)) {
                    ps.setInt(1, serialID);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void updateStatus(int warrantyID, String status) throws Exception {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String sql = "UPDATE warranty SET warrantyStatus = ? WHERE warrantyID = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, status);
                    ps.setInt(2, warrantyID);
                    ps.executeUpdate();
                }

                if ("Hoàn tất".equals(status)) {
                    String updateSerial = "UPDATE serials s JOIN warranty w ON s.serialID = w.serialID " +
                                          "SET s.productStatus = 'Đã bán' WHERE w.warrantyID = ?";
                    try (PreparedStatement ps = conn.prepareStatement(updateSerial)) {
                        ps.setInt(1, warrantyID);
                        ps.executeUpdate();
                    }
                }
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }
}
