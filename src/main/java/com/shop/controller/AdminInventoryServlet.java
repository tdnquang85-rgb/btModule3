package com.shop.controller;

import com.shop.dao.*;
import com.shop.model.Supplier;
import com.shop.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/admin/inventory")
public class AdminInventoryServlet extends HttpServlet {
    private final GrnDAO grnDAO = new GrnDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final SerialDAO serialDAO = new SerialDAO();
    private final StaffDAO staffDAO = new StaffDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Integer filterProductId = null;
        String pidStr = req.getParameter("productId");
        if (pidStr != null && !pidStr.isEmpty()) {
            try {
                filterProductId = Integer.parseInt(pidStr);
            } catch (NumberFormatException ignored) {
            }
        }
        String filterStatus = req.getParameter("status");

        try {
            req.setAttribute("suppliers", supplierDAO.findAll());
            req.setAttribute("products", productDAO.findAll());
            req.setAttribute("grns", grnDAO.findAll());
            req.setAttribute("serials", serialDAO.findAll(filterProductId, filterStatus));
            req.setAttribute("staffList", staffDAO.findAll());
            req.setAttribute("filterProductId", filterProductId);
            req.setAttribute("filterStatus", filterStatus);
        } catch (Exception e) {
            req.setAttribute("error", "Lỗi tải dữ liệu kho: " + e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/inventory.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");

        try {
            if ("addSupplier".equals(action)) {
                Supplier s = new Supplier(0,
                        req.getParameter("supplierName"),
                        req.getParameter("phone"),
                        req.getParameter("email"),
                        req.getParameter("address"));
                supplierDAO.insert(s);
                resp.sendRedirect(req.getContextPath() + "/admin/inventory?msg=supplier_added");
                return;
            }

            // Nhập hàng tạo GRN + Serials
            int supplierID = Integer.parseInt(req.getParameter("supplierID"));
            int productID = Integer.parseInt(req.getParameter("productID"));
            int quantity = Integer.parseInt(req.getParameter("quantity"));
            double inputPrice = Double.parseDouble(req.getParameter("inputPrice"));

            User user = (User) req.getSession().getAttribute("currentUser");
            int staffID = (user.getStaffID() != null) ? user.getStaffID() : Integer.parseInt(req.getParameter("staffID"));

            if (quantity <= 0 || quantity > 500 || inputPrice < 0) {
                throw new IllegalArgumentException("Số lượng nhập phải từ 1 đến 500 và giá nhập không âm.");
            }
            grnDAO.createImport(supplierID, staffID, productID, quantity, inputPrice);
            resp.sendRedirect(req.getContextPath() + "/admin/inventory?msg=imported");
        } catch (Exception e) {
            req.setAttribute("error", "Thao tác kho thất bại: " + e.getMessage());
            doGet(req, resp);
        }
    }
}
