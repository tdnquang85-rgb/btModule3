package com.shop.controller;

import com.shop.dao.CategoryDAO;
import com.shop.dao.ProductDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/shop")
public class ShopServlet extends HttpServlet {
    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String categoryIdStr = req.getParameter("categoryId");
        String keyword = req.getParameter("q");
        Integer categoryId = null;
        if (categoryIdStr != null && !categoryIdStr.isEmpty()) {
            try {
                categoryId = Integer.parseInt(categoryIdStr);
            } catch (NumberFormatException ignored) {
            }
        }

        try {
            req.setAttribute("categories", categoryDAO.findAll());
            req.setAttribute("products", productDAO.findAll(categoryId, keyword));
            req.setAttribute("selectedCategoryId", categoryId);
            req.setAttribute("keyword", keyword);
        } catch (Exception e) {
            req.setAttribute("error", "Không thể tải danh sách sản phẩm: " + e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/views/shop.jsp").forward(req, resp);
    }
}
