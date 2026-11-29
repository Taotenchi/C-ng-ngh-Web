package com.nhadat.controller.admin;

import com.nhadat.dao.PropertyDAO;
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
import java.util.Set;

/**
 * Servlet duyệt, ẩn hoặc đưa về chờ duyệt đối với tin đăng.
 */
@WebServlet("/admin/property/status")
public class AdminPropertyStatusServlet extends HttpServlet {

    private static final Set<String> VALID_STATUSES = Set.of("PENDING", "APPROVED", "HIDDEN");
    private final PropertyDAO propertyDAO = new PropertyDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Integer id = ValidationUtil.parsePositiveInt(req.getParameter("id"));
        String status = ValidationUtil.trimToEmpty(req.getParameter("status")).toUpperCase();
        String returnUrl = req.getParameter("returnUrl");

        String target = ValidationUtil.isSafeRedirectPath(returnUrl)
                ? req.getContextPath() + returnUrl.trim()
                : req.getContextPath() + "/admin/properties";

        if (id == null || !VALID_STATUSES.contains(status)) {
            FlashUtil.setError(session, "Thông tin cập nhật trạng thái không hợp lệ.");
            resp.sendRedirect(target);
            return;
        }

        try {
            if (propertyDAO.updateStatus(id, status)) {
                String label = "APPROVED".equals(status) ? "Đã duyệt"
                        : ("HIDDEN".equals(status) ? "Đã ẩn" : "Chờ duyệt");
                FlashUtil.setSuccess(session, "Cập nhật trạng thái tin #" + id + " thành \"" + label + "\".");
            } else {
                FlashUtil.setError(session, "Không tìm thấy tin đăng #" + id + ".");
            }
            resp.sendRedirect(target);
        } catch (SQLException e) {
            throw new ServletException("Lỗi cập nhật trạng thái tin đăng.", e);
        }
    }
}
