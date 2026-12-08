package com.shop.controller;

import com.shop.dao.SerialDAO;
import com.shop.dao.WarrantyDAO;
import com.shop.model.Serial;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/warranty-lookup")
public class WarrantyLookupServlet extends HttpServlet {
    private final SerialDAO serialDAO = new SerialDAO();
    private final WarrantyDAO warrantyDAO = new WarrantyDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String serialIdStr = req.getParameter("serialId");
        if (serialIdStr != null && !serialIdStr.trim().isEmpty()) {
            try {
                int serialId = Integer.parseInt(serialIdStr.trim());
                Serial serial = serialDAO.findById(serialId);
                if (serial == null) {
                    req.setAttribute("error", "Không tìm thấy mã Serial #" + serialId);
                } else {
                    req.setAttribute("serial", serial);
                    req.setAttribute("warranties", warrantyDAO.findBySerialId(serialId));
                }
            } catch (NumberFormatException e) {
                req.setAttribute("error", "Mã Serial phải là số nguyên.");
            } catch (Exception e) {
                req.setAttribute("error", "Lỗi tra cứu bảo hành: " + e.getMessage());
            }
        }
        req.getRequestDispatcher("/WEB-INF/views/warranty-lookup.jsp").forward(req, resp);
    }
}
