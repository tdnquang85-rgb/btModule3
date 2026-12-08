package com.shop.controller;

import com.shop.dao.CustomerDAO;
import com.shop.dao.StaffDAO;
import com.shop.model.Staff;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/admin/people")
public class AdminPeopleServlet extends HttpServlet {
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final StaffDAO staffDAO = new StaffDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("customers", customerDAO.findAll());
            req.setAttribute("staffList", staffDAO.findAll());
        } catch (Exception e) {
            req.setAttribute("error", "Lỗi tải dữ liệu nhân viên/khách hàng: " + e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/people.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            Staff s = new Staff(0,
                    req.getParameter("staffName"),
                    req.getParameter("position"),
                    req.getParameter("phoneNumber"),
                    req.getParameter("email"));
            staffDAO.insert(s);
            resp.sendRedirect(req.getContextPath() + "/admin/people");
        } catch (Exception e) {
            req.setAttribute("error", "Không thể thêm nhân viên: " + e.getMessage());
            doGet(req, resp);
        }
    }
}
