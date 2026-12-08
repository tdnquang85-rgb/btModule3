package com.shop.controller;

import com.shop.dao.OrderDAO;
import com.shop.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/admin/orders")
public class AdminOrderServlet extends HttpServlet {
    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("orders", orderDAO.findAll());
        } catch (Exception e) {
            req.setAttribute("error", "Lỗi tải danh sách đơn hàng: " + e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/orders.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            int orderId = Integer.parseInt(req.getParameter("orderID"));
            String status = req.getParameter("orderStatus");
            User user = (User) req.getSession().getAttribute("currentUser");
            orderDAO.updateStatus(orderId, status, user.getStaffID());
            resp.sendRedirect(req.getContextPath() + "/admin/orders");
        } catch (Exception e) {
            req.setAttribute("error", "Không thể cập nhật trạng thái đơn: " + e.getMessage());
            doGet(req, resp);
        }
    }
}
