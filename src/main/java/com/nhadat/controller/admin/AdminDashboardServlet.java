package com.nhadat.controller.admin;

import com.nhadat.dao.CategoryDAO;
import com.nhadat.dao.ContactDAO;
import com.nhadat.dao.PropertyDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Servlet trang tổng quan thống kê dành cho Admin.
 */
@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private final PropertyDAO propertyDAO = new PropertyDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final ContactDAO contactDAO = new ContactDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("stats", propertyDAO.getDashboardStats());
            req.setAttribute("recentPending", propertyDAO.findRecentPending(6));
            req.setAttribute("categoryStats", categoryDAO.findAll(false));
            req.setAttribute("recentContacts", contactDAO.findRecent(5));
            req.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Lỗi tải thống kê quản trị.", e);
        }
    }
}
