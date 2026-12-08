package com.shop.dao;

import com.shop.model.GRN;
import com.shop.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GrnDAO {
    public List<GRN> findAll() throws Exception {
        List<GRN> list = new ArrayList<>();
        String sql = "SELECT g.GRNID, g.supplierID, s.supplierName, g.staffID, st.staffName, g.GRNDate, g.sum " +
                     "FROM grn g " +
                     "LEFT JOIN supplier s ON g.supplierID = s.supplierID " +
                     "LEFT JOIN staff st ON g.staffID = st.staffID " +
                     "ORDER BY g.GRNID DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                GRN g = new GRN();
                g.setGrnID(rs.getInt("GRNID"));
                g.setSupplierID(rs.getInt("supplierID"));
                g.setSupplierName(rs.getString("supplierName"));
                g.setStaffID(rs.getInt("staffID"));
                g.setStaffName(rs.getString("staffName"));
                g.setGrnDate(rs.getDate("GRNDate"));
                g.setSum(rs.getDouble("sum"));
                list.add(g);
            }
        }
        return list;
    }

    public int createImport(int supplierID, int staffID, int productID, int quantity, double inputPrice) throws Exception {
        double total = quantity * inputPrice;
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int grnID;
                String insertGrn = "INSERT INTO grn (supplierID, staffID, GRNDate, sum) VALUES (?, ?, CURDATE(), ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertGrn, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, supplierID);
                    ps.setInt(2, staffID);
                    ps.setDouble(3, total);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        grnID = keys.getInt(1);
                    }
                }

                String insertDetail = "INSERT INTO inputdetail (productID, quantity, inputPrice) VALUES (?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertDetail)) {
                    ps.setInt(1, productID);
                    ps.setInt(2, quantity);
                    ps.setDouble(3, inputPrice);
                    ps.executeUpdate();
                }

                String insertSerial = "INSERT INTO serials (productID, GRNID, productStatus) VALUES (?, ?, 'Còn hàng')";
                try (PreparedStatement ps = conn.prepareStatement(insertSerial)) {
                    for (int i = 0; i < quantity; i++) {
                        ps.setInt(1, productID);
                        ps.setInt(2, grnID);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                conn.commit();
                return grnID;
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }
}
