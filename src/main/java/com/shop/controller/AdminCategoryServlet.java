package com.shop.controller;

import com.shop.dao.CategoryDAO;
import com.shop.model.Category;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/admin/categories")
public class AdminCategoryServlet extends HttpServlet {
    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        try {
            if ("edit".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                req.setAttribute("editCategory", categoryDAO.findById(id));
            } else if ("delete".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                categoryDAO.delete(id);
                resp.sendRedirect(req.getContextPath() + "/admin/categories");
                return;
            }
            req.setAttribute("categories", categoryDAO.findAll());
        } catch (Exception e) {
            req.setAttribute("error", "Không thể thao tác danh mục (có thể đang có sản phẩm thuộc danh mục này): " + e.getMessage());
            try {
                req.setAttribute("categories", categoryDAO.findAll());
            } catch (Exception ignored) {
            }
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/categories.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String idStr = req.getParameter("categoryID");
        String name = req.getParameter("categoryName");
        String desc = req.getParameter("discription");

        try {
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("Tên danh mục không được để trống.");
            }
            if (idStr == null || idStr.isEmpty()) {
                categoryDAO.insert(new Category(0, name.trim(), desc != null ? desc.trim() : ""));
            } else {
                categoryDAO.update(new Category(Integer.parseInt(idStr), name.trim(), desc != null ? desc.trim() : ""));
            }
            resp.sendRedirect(req.getContextPath() + "/admin/categories");
        } catch (Exception e) {
            req.setAttribute("error", e.getMessage());
            doGet(req, resp);
        }
    }
}
