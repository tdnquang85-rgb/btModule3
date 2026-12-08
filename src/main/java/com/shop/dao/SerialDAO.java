package com.shop.dao;

import com.shop.model.Serial;
import com.shop.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SerialDAO {
    private Serial mapRow(ResultSet rs) throws SQLException {
        Serial s = new Serial();
        s.setSerialID(rs.getInt("serialID"));
        s.setProductID(rs.getInt("productID"));
        s.setProductName(rs.getString("productName"));
        s.setManufacturer(rs.getString("manufacturer"));
        s.setWarrantyPriod(rs.getInt("warrantyPriod"));
        s.setGrnID(rs.getInt("GRNID"));
        s.setProductStatus(rs.getString("productStatus"));
        return s;
    }

    public List<Serial> findAll(Integer productID, String status) throws Exception {
        List<Serial> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT s.serialID, s.productID, p.productName, p.manufacturer, p.warrantyPriod, s.GRNID, s.productStatus " +
                "FROM serials s LEFT JOIN products p ON s.productID = p.productID WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (productID != null && productID > 0) {
            sql.append("AND s.productID = ? ");
            params.add(productID);
        }
        if (status != null && !status.trim().isEmpty()) {
            sql.append("AND s.productStatus = ? ");
            params.add(status.trim());
        }
        sql.append("ORDER BY s.serialID DESC");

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

    public Serial findById(int serialID) throws Exception {
        String sql = "SELECT s.serialID, s.productID, p.productName, p.manufacturer, p.warrantyPriod, s.GRNID, s.productStatus " +
                     "FROM serials s LEFT JOIN products p ON s.productID = p.productID WHERE s.serialID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, serialID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }
}
