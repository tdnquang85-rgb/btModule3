package com.shop.controller;

import com.shop.dao.CategoryDAO;
import com.shop.dao.ProductDAO;
import com.shop.model.Product;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/admin/products")
public class ProductServlet extends HttpServlet {
    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) {
            action = "list";
        }

        try {
            switch (action) {
                case "new":
                    req.setAttribute("categories", categoryDAO.findAll());
                    req.getRequestDispatcher("/WEB-INF/views/product-form.jsp").forward(req, resp);
                    break;
                case "edit": {
                    int editId = Integer.parseInt(req.getParameter("id"));
                    Product product = productDAO.findById(editId);
                    if (product == null) {
                        resp.sendRedirect(req.getContextPath() + "/admin/products");
                        return;
                    }
                    req.setAttribute("categories", categoryDAO.findAll());
                    req.setAttribute("product", product);
                    req.getRequestDispatcher("/WEB-INF/views/product-form.jsp").forward(req, resp);
                    break;
                }
                case "delete": {
                    int delId = Integer.parseInt(req.getParameter("id"));
                    productDAO.delete(delId);
                    resp.sendRedirect(req.getContextPath() + "/admin/products");
                    break;
                }
                default:
                    req.setAttribute("products", productDAO.findAll());
                    req.getRequestDispatcher("/WEB-INF/views/product-list.jsp").forward(req, resp);
                    break;
            }
        } catch (Exception e) {
            req.setAttribute("error", "Lỗi xử lý dữ liệu: " + e.getMessage());
            try {
                req.setAttribute("products", productDAO.findAll());
            } catch (Exception ignored) {
            }
            req.getRequestDispatcher("/WEB-INF/views/product-list.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String idStr = req.getParameter("productID");

        try {
            int categoryID = Integer.parseInt(req.getParameter("categoryID"));
            String productName = trim(req.getParameter("productName"));
            String manufacturer = trim(req.getParameter("manufacturer"));
            String parameters = trim(req.getParameter("parameters"));
            double price = Double.parseDouble(req.getParameter("price"));
            int warrantyPriod = Integer.parseInt(req.getParameter("warrantyPriod"));

            if (productName.isEmpty() || manufacturer.isEmpty() || price < 0 || warrantyPriod < 0) {
                throw new IllegalArgumentException("Vui lòng nhập đầy đủ tên sản phẩm, hãng, giá và thời gian bảo hành hợp lệ.");
            }

            Product p = new Product(0, categoryID, productName, manufacturer, parameters, price, warrantyPriod);
            if (idStr == null || idStr.isEmpty()) {
                productDAO.insert(p);
            } else {
                p.setProductID(Integer.parseInt(idStr));
                productDAO.update(p);
            }
            resp.sendRedirect(req.getContextPath() + "/admin/products");
        } catch (Exception e) {
            req.setAttribute("error", "Không thể lưu sản phẩm: " + e.getMessage());
            try {
                req.setAttribute("categories", categoryDAO.findAll());
            } catch (Exception ignored) {
            }
            req.getRequestDispatcher("/WEB-INF/views/product-form.jsp").forward(req, resp);
        }
    }

    private String trim(String val) {
        return val != null ? val.trim() : "";
    }
}
