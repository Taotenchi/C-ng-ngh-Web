package com.nhadat.controller.admin;

import com.nhadat.dao.UserDAO;
import com.nhadat.model.User;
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
 * Servlet khóa hoặc mở khóa tài khoản người dùng (không được tự khóa chính mình).
 */
@WebServlet("/admin/user/toggle-lock")
public class AdminUserToggleLockServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User currentAdmin = (User) session.getAttribute("currentUser");
        Integer targetUserId = ValidationUtil.parsePositiveInt(req.getParameter("userId"));
        String redirect = req.getContextPath() + "/admin/users";

        if (targetUserId == null) {
            FlashUtil.setError(session, "Mã người dùng không hợp lệ.");
            resp.sendRedirect(redirect);
            return;
        }
        if (targetUserId == currentAdmin.getId()) {
            FlashUtil.setError(session, "Không thể tự khóa tài khoản quản trị đang đăng nhập.");
            resp.sendRedirect(redirect);
            return;
        }

        try {
            User target = userDAO.findById(targetUserId);
            if (target == null) {
                FlashUtil.setError(session, "Người dùng không tồn tại.");
                resp.sendRedirect(redirect);
                return;
            }
            String newStatus = target.isLocked() ? "ACTIVE" : "LOCKED";
            userDAO.updateStatus(targetUserId, newStatus);
            FlashUtil.setSuccess(session, ("LOCKED".equals(newStatus) ? "Đã khóa" : "Đã mở khóa")
                    + " tài khoản \"" + target.getUsername() + "\".");
            resp.sendRedirect(redirect);
        } catch (SQLException e) {
            throw new ServletException("Lỗi cập nhật trạng thái tài khoản.", e);
        }
    }
}
