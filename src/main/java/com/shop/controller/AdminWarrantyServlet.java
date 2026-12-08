package com.shop.controller;

import com.shop.dao.SerialDAO;
import com.shop.dao.StaffDAO;
import com.shop.dao.WarrantyDAO;
import com.shop.model.Serial;
import com.shop.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/admin/warranties")
public class AdminWarrantyServlet extends HttpServlet {
    private final WarrantyDAO warrantyDAO = new WarrantyDAO();
    private final SerialDAO serialDAO = new SerialDAO();
    private final StaffDAO staffDAO = new StaffDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("warranties", warrantyDAO.findAll());
            req.setAttribute("soldSerials", serialDAO.findAll(null, "Đã bán"));
            req.setAttribute("staffList", staffDAO.findAll());
        } catch (Exception e) {
            req.setAttribute("error", "Lỗi tải danh sách bảo hành: " + e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/warranties.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        try {
            if ("updateStatus".equals(action)) {
                int warrantyID = Integer.parseInt(req.getParameter("warrantyID"));
                String status = req.getParameter("warrantyStatus");
                warrantyDAO.updateStatus(warrantyID, status);
                resp.sendRedirect(req.getContextPath() + "/admin/warranties");
                return;
            }

            int serialID = Integer.parseInt(req.getParameter("serialID"));
            Serial s = serialDAO.findById(serialID);
            if (s == null) {
                throw new IllegalArgumentException("Không tìm thấy Serial #" + serialID);
            }
            String desc = req.getParameter("warrantyDescription");
            User user = (User) req.getSession().getAttribute("currentUser");
            int staffID = (user.getStaffID() != null) ? user.getStaffID() : Integer.parseInt(req.getParameter("staffID"));
            warrantyDAO.create(serialID, staffID, desc != null ? desc.trim() : "");
            resp.sendRedirect(req.getContextPath() + "/admin/warranties");
        } catch (Exception e) {
            req.setAttribute("error", "Lỗi xử lý bảo hành: " + e.getMessage());
            doGet(req, resp);
        }
    }
}
