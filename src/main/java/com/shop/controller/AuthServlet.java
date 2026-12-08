package com.shop.controller;

import com.shop.dao.UserDAO;
import com.shop.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet(urlPatterns = { "/login", "/logout", "/register" })
public class AuthServlet extends HttpServlet {
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();

        if ("/logout".equals(path)) {
            HttpSession session = req.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        HttpSession session = req.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("currentUser") : null;
        if (currentUser != null) {
            redirectByRole(req, resp, currentUser);
            return;
        }

        if ("/register".equals(path)) {
            req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
            return;
        }

        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String path = req.getServletPath();

        if ("/register".equals(path)) {
            handleRegister(req, resp);
            return;
        }

        String username = req.getParameter("username");
        String password = req.getParameter("password");

        try {
            User user = userDAO.login(
                    username != null ? username.trim() : "",
                    password != null ? password : "");
            if (user == null) {
                req.setAttribute("error", "Sai tài khoản hoặc mật khẩu!");
                req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
                return;
            }

            HttpSession session = req.getSession();
            session.setAttribute("currentUser", user);
            redirectByRole(req, resp, user);
        } catch (Exception e) {
            req.setAttribute("error", "Không thể kết nối cơ sở dữ liệu: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
        }
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = trim(req.getParameter("username"));
        String password = req.getParameter("password");
        String fullName = trim(req.getParameter("fullName"));
        String phone = trim(req.getParameter("phone"));
        String email = trim(req.getParameter("email"));
        String address = trim(req.getParameter("address"));

        if (username.isEmpty() || password == null || password.isEmpty() || fullName.isEmpty()) {
            req.setAttribute("error", "Vui lòng nhập đầy đủ tài khoản, mật khẩu và họ tên.");
            req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
            return;
        }

        try {
            if (userDAO.usernameExists(username)) {
                req.setAttribute("error", "Tên tài khoản đã tồn tại, vui lòng chọn tên khác.");
                req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
                return;
            }
            User user = userDAO.registerCustomer(username, password, fullName, phone, email, address);
            req.getSession().setAttribute("currentUser", user);
            resp.sendRedirect(req.getContextPath() + "/shop");
        } catch (Exception e) {
            req.setAttribute("error", "Đăng ký thất bại: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
        }
    }

    private String trim(String val) {
        return val != null ? val.trim() : "";
    }

    private void redirectByRole(HttpServletRequest req, HttpServletResponse resp, User user)
            throws IOException {
        if ("ADMIN".equals(user.getRole())) {
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
        } else {
            resp.sendRedirect(req.getContextPath() + "/shop");
        }
    }
}
