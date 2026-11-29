package com.nhadat.controller.admin;

import com.nhadat.dao.CategoryDAO;
import com.nhadat.util.FlashUtil;
import com.nhadat.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Servlet CRUD danh mục loại hình bất động sản dành cho Admin.
 */
@WebServlet("/admin/categories")
public class AdminCategoryServlet extends HttpServlet {

    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("categories", categoryDAO.findAll(false));
            req.getRequestDispatcher("/WEB-INF/views/admin/categories.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Lỗi tải danh sách danh mục.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        String action = ValidationUtil.trimToEmpty(req.getParameter("action"));
        String redirect = req.getContextPath() + "/admin/categories";

        try {
            if ("create".equals(action)) {
                String name = ValidationUtil.trimToEmpty(req.getParameter("name"));
                if (name.length() < 2 || name.length() > 100) {
                    FlashUtil.setError(session, "Tên danh mục phải từ 2 đến 100 ký tự.");
                } else if (categoryDAO.existsByName(name, null)) {
                    FlashUtil.setError(session, "Tên danh mục đã tồn tại.");
                } else {
                    categoryDAO.create(name);
                    FlashUtil.setSuccess(session, "Thêm danh mục thành công.");
                }
            } else if ("update".equals(action)) {
                Integer id = ValidationUtil.parsePositiveInt(req.getParameter("id"));
                String name = ValidationUtil.trimToEmpty(req.getParameter("name"));
                if (id == null || name.length() < 2 || name.length() > 100) {
                    FlashUtil.setError(session, "Dữ liệu cập nhật danh mục không hợp lệ.");
                } else if (categoryDAO.existsByName(name, id)) {
                    FlashUtil.setError(session, "Tên danh mục đã tồn tại.");
                } else if (categoryDAO.update(id, name)) {
                    FlashUtil.setSuccess(session, "Cập nhật danh mục thành công.");
                } else {
                    FlashUtil.setError(session, "Không tìm thấy danh mục.");
                }
            } else if ("delete".equals(action)) {
                Integer id = ValidationUtil.parsePositiveInt(req.getParameter("id"));
                if (id == null) {
                    FlashUtil.setError(session, "Mã danh mục không hợp lệ.");
                } else if (categoryDAO.isInUse(id)) {
                    FlashUtil.setError(session, "Không thể xóa danh mục đang có tin đăng sử dụng.");
                } else if (categoryDAO.delete(id)) {
                    FlashUtil.setSuccess(session, "Đã xóa danh mục thành công.");
                } else {
                    FlashUtil.setError(session, "Không tìm thấy danh mục.");
                }
            } else {
                FlashUtil.setError(session, "Thao tác không hợp lệ.");
            }
            resp.sendRedirect(redirect);
        } catch (SQLException e) {
            throw new ServletException("Lỗi thao tác danh mục.", e);
        }
    }
}
