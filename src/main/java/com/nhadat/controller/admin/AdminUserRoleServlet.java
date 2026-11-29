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
 * Servlet đổi vai trò người dùng giữa USER và ADMIN.
 */
@WebServlet("/admin/user/role")
public class AdminUserRoleServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User currentAdmin = (User) session.getAttribute("currentUser");
        Integer targetUserId = ValidationUtil.parsePositiveInt(req.getParameter("userId"));
        String role = ValidationUtil.trimToEmpty(req.getParameter("role")).toUpperCase();
        String redirect = req.getContextPath() + "/admin/users";

        if (targetUserId == null || (!"USER".equals(role) && !"ADMIN".equals(role))) {
            FlashUtil.setError(session, "Thông tin đổi vai trò không hợp lệ.");
            resp.sendRedirect(redirect);
            return;
        }
        if (targetUserId == currentAdmin.getId()) {
            FlashUtil.setError(session, "Không thể tự thay đổi vai trò của chính mình.");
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
            userDAO.updateRole(targetUserId, role);
            FlashUtil.setSuccess(session, "Đã đổi vai trò tài khoản \"" + target.getUsername() + "\" thành " + role + ".");
            resp.sendRedirect(redirect);
        } catch (SQLException e) {
            throw new ServletException("Lỗi cập nhật vai trò người dùng.", e);
        }
    }
}
