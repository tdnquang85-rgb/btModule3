package com.shop.controller;

import com.shop.dao.OrderDAO;
import com.shop.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/my-orders")
public class MyOrdersServlet extends HttpServlet {
    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("currentUser");
        try {
            if (user.getCustomerID() != null) {
                req.setAttribute("orders", orderDAO.findByCustomerId(user.getCustomerID()));
            } else {
                req.setAttribute("info", "Tài khoản quản trị không có lịch sử mua hàng cá nhân. Hãy xem mục Quản lý đơn hàng.");
            }
        } catch (Exception e) {
            req.setAttribute("error", "Không thể tải đơn hàng: " + e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/views/my-orders.jsp").forward(req, resp);
    }
}
