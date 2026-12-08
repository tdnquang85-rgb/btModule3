package com.shop.dao;

import com.shop.model.CartItem;
import com.shop.model.Order;
import com.shop.model.OrderItem;
import com.shop.util.DBConnection;
import java.sql.*;
import java.util.*;

public class OrderDAO {

    public int createOrder(int customerID, List<CartItem> cartItems) throws Exception {
        if (cartItems == null || cartItems.isEmpty()) {
            throw new IllegalArgumentException("Giỏ hàng trống!");
        }

        double totalSum = 0;
        int totalQty = 0;
        for (CartItem item : cartItems) {
            totalSum += item.getSubtotal();
            totalQty += item.getQuantity();
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                List<Integer> assignedSerialIds = new ArrayList<>();
                String findSerialSql = "SELECT serialID FROM serials WHERE productID = ? AND productStatus = 'Còn hàng' " +
                                       "ORDER BY serialID LIMIT ? FOR UPDATE";
                for (CartItem item : cartItems) {
                    int pid = item.getProduct().getProductID();
                    int qty = item.getQuantity();
                    List<Integer> productSerials = new ArrayList<>();
                    try (PreparedStatement ps = conn.prepareStatement(findSerialSql)) {
                        ps.setInt(1, pid);
                        ps.setInt(2, qty);
                        try (ResultSet rs = ps.executeQuery()) {
                            while (rs.next()) {
                                productSerials.add(rs.getInt("serialID"));
                            }
                        }
                    }
                    if (productSerials.size() < qty) {
                        throw new IllegalStateException("Sản phẩm \"" + item.getProduct().getProductName() +
                                "\" chỉ còn " + productSerials.size() + " máy trong kho!");
                    }
                    assignedSerialIds.addAll(productSerials);
                }

                int orderID;
                String insertOrder = "INSERT INTO orders (customerID, staffID, orderDate, orderStatus, sum) " +
                                     "VALUES (?, NULL, CURDATE(), 'Chờ xử lý', ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertOrder, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, customerID);
                    ps.setDouble(2, totalSum);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        orderID = keys.getInt(1);
                    }
                }

                String insertOrdersDetail = "INSERT INTO ordersdetail (orderID, customerID, quantity, price) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertOrdersDetail)) {
                    ps.setInt(1, orderID);
                    ps.setInt(2, customerID);
                    ps.setInt(3, totalQty);
                    ps.setDouble(4, totalSum);
                    ps.executeUpdate();
                }

                String insertItem = "INSERT INTO order_items (orderID, productID, quantity, price) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertItem)) {
                    for (CartItem item : cartItems) {
                        ps.setInt(1, orderID);
                        ps.setInt(2, item.getProduct().getProductID());
                        ps.setInt(3, item.getQuantity());
                        ps.setDouble(4, item.getProduct().getPrice());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                String updateSerial = "UPDATE serials SET productStatus = 'Đã bán' WHERE serialID = ?";
                String insertOrderSerial = "INSERT INTO order_serials (orderID, serialID) VALUES (?, ?)";
                try (PreparedStatement psUpdate = conn.prepareStatement(updateSerial);
                     PreparedStatement psLink = conn.prepareStatement(insertOrderSerial)) {
                    for (int sid : assignedSerialIds) {
                        psUpdate.setInt(1, sid);
                        psUpdate.addBatch();
                        psLink.setInt(1, orderID);
                        psLink.setInt(2, sid);
                        psLink.addBatch();
                    }
                    psUpdate.executeBatch();
                    psLink.executeBatch();
                }

                conn.commit();
                return orderID;
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<Order> findAll() throws Exception {
        return queryOrders(null);
    }

    public List<Order> findByCustomerId(int customerID) throws Exception {
        return queryOrders(customerID);
    }

    private List<Order> queryOrders(Integer customerID) throws Exception {
        List<Order> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT o.orderID, o.customerID, c.customerName, c.phoneNumber, c.address, " +
                "o.staffID, s.staffName, o.orderDate, o.orderStatus, o.sum " +
                "FROM orders o " +
                "LEFT JOIN customers c ON o.customerID = c.customerID " +
                "LEFT JOIN staff s ON o.staffID = s.staffID ");
        if (customerID != null) {
            sql.append("WHERE o.customerID = ? ");
        }
        sql.append("ORDER BY o.orderID DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (customerID != null) {
                ps.setInt(1, customerID);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order o = mapOrder(rs);
                    loadOrderDetails(conn, o);
                    list.add(o);
                }
            }
        }
        return list;
    }

    public Order findById(int orderID) throws Exception {
        String sql = "SELECT o.orderID, o.customerID, c.customerName, c.phoneNumber, c.address, " +
                     "o.staffID, s.staffName, o.orderDate, o.orderStatus, o.sum " +
                     "FROM orders o " +
                     "LEFT JOIN customers c ON o.customerID = c.customerID " +
                     "LEFT JOIN staff s ON o.staffID = s.staffID " +
                     "WHERE o.orderID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Order o = mapOrder(rs);
                    loadOrderDetails(conn, o);
                    return o;
                }
            }
        }
        return null;
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setOrderID(rs.getInt("orderID"));
        o.setCustomerID(rs.getInt("customerID"));
        o.setCustomerName(rs.getString("customerName"));
        o.setCustomerPhone(rs.getString("phoneNumber"));
        o.setCustomerAddress(rs.getString("address"));
        o.setStaffID((Integer) rs.getObject("staffID"));
        o.setStaffName(rs.getString("staffName"));
        o.setOrderDate(rs.getDate("orderDate"));
        o.setOrderStatus(rs.getString("orderStatus"));
        o.setSum(rs.getDouble("sum"));
        return o;
    }

    private void loadOrderDetails(Connection conn, Order o) throws SQLException {
        String itemSql = "SELECT oi.orderItemID, oi.orderID, oi.productID, p.productName, p.manufacturer, p.warrantyPriod, oi.quantity, oi.price " +
                         "FROM order_items oi LEFT JOIN products p ON oi.productID = p.productID WHERE oi.orderID = ?";
        try (PreparedStatement ps = conn.prepareStatement(itemSql)) {
            ps.setInt(1, o.getOrderID());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setOrderItemID(rs.getInt("orderItemID"));
                    item.setOrderID(rs.getInt("orderID"));
                    item.setProductID(rs.getInt("productID"));
                    item.setProductName(rs.getString("productName"));
                    item.setManufacturer(rs.getString("manufacturer"));
                    item.setWarrantyPriod(rs.getInt("warrantyPriod"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setPrice(rs.getDouble("price"));
                    o.getItems().add(item);
                }
            }
        }

        String serialSql = "SELECT serialID FROM order_serials WHERE orderID = ? ORDER BY serialID";
        try (PreparedStatement ps = conn.prepareStatement(serialSql)) {
            ps.setInt(1, o.getOrderID());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    o.getSerialIds().add(rs.getInt("serialID"));
                }
            }
        }
    }

    public void updateStatus(int orderID, String newStatus, Integer staffID) throws Exception {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String sql = "UPDATE orders SET orderStatus = ?, staffID = COALESCE(?, staffID) WHERE orderID = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, newStatus);
                    if (staffID != null) {
                        ps.setInt(2, staffID);
                    } else {
                        ps.setNull(2, Types.INTEGER);
                    }
                    ps.setInt(3, orderID);
                    ps.executeUpdate();
                }

                if ("Đã hủy".equals(newStatus)) {
                    String restoreSerials = "UPDATE serials s JOIN order_serials os ON s.serialID = os.serialID " +
                                            "SET s.productStatus = 'Còn hàng' WHERE os.orderID = ?";
                    try (PreparedStatement ps = conn.prepareStatement(restoreSerials)) {
                        ps.setInt(1, orderID);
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

    public Map<String, Object> getDashboardStats() throws Exception {
        Map<String, Object> stats = new HashMap<>();
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) AS cnt, COALESCE(SUM(CASE WHEN orderStatus <> 'Đã hủy' THEN sum ELSE 0 END), 0) AS rev FROM orders");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.put("totalOrders", rs.getInt("cnt"));
                    stats.put("revenue", rs.getDouble("rev"));
                }
            }
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM products");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) stats.put("totalProducts", rs.getInt(1));
            }
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM serials WHERE productStatus = 'Còn hàng'");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) stats.put("availableSerials", rs.getInt(1));
            }
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM warranty WHERE warrantyStatus <> 'Hoàn tất'");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) stats.put("activeWarranties", rs.getInt(1));
            }
        }
        return stats;
    }
}
