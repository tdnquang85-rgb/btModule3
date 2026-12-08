package com.shop.controller;

import com.shop.dao.ProductDAO;
import com.shop.model.CartItem;
import com.shop.model.Product;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {
    private final ProductDAO productDAO = new ProductDAO();

    @SuppressWarnings("unchecked")
    private Map<Integer, CartItem> getCart(HttpSession session) {
        Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new LinkedHashMap<>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Map<Integer, CartItem> cart = getCart(req.getSession());
        double total = 0;
        for (CartItem item : cart.values()) {
            total += item.getSubtotal();
        }
        req.setAttribute("cartItems", cart.values());
        req.setAttribute("cartTotal", total);
        req.getRequestDispatcher("/WEB-INF/views/cart.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "add";

        HttpSession session = req.getSession();
        Map<Integer, CartItem> cart = getCart(session);

        try {
            if ("clear".equals(action)) {
                cart.clear();
                resp.sendRedirect(req.getContextPath() + "/cart");
                return;
            }

            int productId = Integer.parseInt(req.getParameter("productId"));
            if ("remove".equals(action)) {
                cart.remove(productId);
                resp.sendRedirect(req.getContextPath() + "/cart");
                return;
            }

            Product p = productDAO.findById(productId);
            if (p == null) {
                resp.sendRedirect(req.getContextPath() + "/shop");
                return;
            }

            int qty = 1;
            String qtyStr = req.getParameter("quantity");
            if (qtyStr != null && !qtyStr.isEmpty()) {
                qty = Integer.parseInt(qtyStr);
            }

            if ("update".equals(action)) {
                if (qty <= 0) {
                    cart.remove(productId);
                } else if (qty > p.getStock()) {
                    session.setAttribute("cartMessage", "Sản phẩm \"" + p.getProductName() + "\" chỉ còn " + p.getStock() + " máy trong kho.");
                    cart.put(productId, new CartItem(p, p.getStock()));
                } else {
                    cart.put(productId, new CartItem(p, qty));
                }
                resp.sendRedirect(req.getContextPath() + "/cart");
                return;
            }

            // action = add
            CartItem existing = cart.get(productId);
            int newQty = (existing != null ? existing.getQuantity() : 0) + Math.max(1, qty);
            if (p.getStock() <= 0) {
                session.setAttribute("cartMessage", "Sản phẩm \"" + p.getProductName() + "\" hiện đã hết hàng.");
            } else if (newQty > p.getStock()) {
                cart.put(productId, new CartItem(p, p.getStock()));
                session.setAttribute("cartMessage", "Đã thêm tối đa số lượng hiện có trong kho (" + p.getStock() + ").");
            } else {
                cart.put(productId, new CartItem(p, newQty));
            }
            resp.sendRedirect(req.getContextPath() + "/cart");
        } catch (Exception e) {
            session.setAttribute("cartMessage", "Lỗi giỏ hàng: " + e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/cart");
        }
    }
}
