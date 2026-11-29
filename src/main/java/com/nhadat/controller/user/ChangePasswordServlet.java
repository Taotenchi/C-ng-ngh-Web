package com.nhadat.controller.user;

import com.nhadat.dao.UserDAO;
import com.nhadat.model.User;
import com.nhadat.util.CsrfUtil;
import com.nhadat.util.FlashUtil;
import com.nhadat.util.PasswordUtil;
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
 * Servlet xử lý đổi mật khẩu tài khoản hiện tại.
 */
@WebServlet("/user/change-password")
public class ChangePasswordServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User currentUser = (User) session.getAttribute("currentUser");

        String currentPassword = req.getParameter("currentPassword");
        String newPassword = req.getParameter("newPassword");
        String confirmPassword = req.getParameter("confirmPassword");

        try {
            User freshUser = userDAO.findById(currentUser.getId());
            if (freshUser == null || !PasswordUtil.verify(currentPassword, freshUser.getPasswordHash())) {
                FlashUtil.setError(session, "Mật khẩu hiện tại không chính xác.");
                resp.sendRedirect(req.getContextPath() + "/user/profile#passwordTab");
                return;
            }
            if (!ValidationUtil.isValidPassword(newPassword)) {
                FlashUtil.setError(session, "Mật khẩu mới phải từ 6 đến 100 ký tự.");
                resp.sendRedirect(req.getContextPath() + "/user/profile#passwordTab");
                return;
            }
            if (!newPassword.equals(confirmPassword)) {
                FlashUtil.setError(session, "Xác nhận mật khẩu mới không khớp.");
                resp.sendRedirect(req.getContextPath() + "/user/profile#passwordTab");
                return;
            }
            if (newPassword.equals(currentPassword)) {
                FlashUtil.setError(session, "Mật khẩu mới phải khác mật khẩu hiện tại.");
                resp.sendRedirect(req.getContextPath() + "/user/profile#passwordTab");
                return;
            }

            String newHash = PasswordUtil.hash(newPassword);
            userDAO.updatePassword(currentUser.getId(), newHash);
            freshUser.setPasswordHash(newHash);
            session.setAttribute("currentUser", freshUser);
            CsrfUtil.rotateToken(session);

            FlashUtil.setSuccess(session, "Đổi mật khẩu thành công!");
            resp.sendRedirect(req.getContextPath() + "/user/profile");
        } catch (SQLException e) {
            throw new ServletException("Lỗi đổi mật khẩu.", e);
        }
    }
}
