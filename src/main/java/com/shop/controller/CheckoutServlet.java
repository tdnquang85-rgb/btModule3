package com.shop.controller;

import com.shop.dao.CustomerDAO;
import com.shop.dao.OrderDAO;
import com.shop.model.CartItem;
import com.shop.model.Customer;
import com.shop.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final OrderDAO orderDAO = new OrderDAO();

    @SuppressWarnings("unchecked")
    private Map<Integer, CartItem> getCart(HttpSession session) {
        Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");
        return cart != null ? cart : Collections.emptyMap();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession();
        Map<Integer, CartItem> cart = getCart(session);
        if (cart.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/cart");
            return;
        }

        User user = (User) session.getAttribute("currentUser");
        try {
            if (user.getCustomerID() != null) {
                req.setAttribute("customer", customerDAO.findById(user.getCustomerID()));
            }
        } catch (Exception e) {
            req.setAttribute("error", "Không thể tải thông tin khách hàng: " + e.getMessage());
        }

        double total = 0;
        for (CartItem item : cart.values()) total += item.getSubtotal();
        req.setAttribute("cartItems", cart.values());
        req.setAttribute("cartTotal", total);
        req.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        Map<Integer, CartItem> cart = getCart(session);
        if (cart.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/cart");
            return;
        }

        User user = (User) session.getAttribute("currentUser");
        if (user.getCustomerID() == null) {
            req.setAttribute("error", "Vui lòng sử dụng tài khoản khách hàng (CUSTOMER) để đặt hàng.");
            doGet(req, resp);
            return;
        }

        try {
            Customer c = new Customer(
                    user.getCustomerID(),
                    req.getParameter("customerName"),
                    req.getParameter("phoneNumber"),
                    req.getParameter("email"),
                    req.getParameter("address"));
            customerDAO.update(c);

            int orderId = orderDAO.createOrder(user.getCustomerID(), new ArrayList<>(cart.values()));
            session.removeAttribute("cart");
            resp.sendRedirect(req.getContextPath() + "/my-orders?ordered=" + orderId);
        } catch (Exception e) {
            req.setAttribute("error", "Đặt hàng thất bại: " + e.getMessage());
            doGet(req, resp);
        }
    }
}
