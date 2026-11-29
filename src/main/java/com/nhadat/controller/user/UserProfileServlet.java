package com.nhadat.controller.user;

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
import java.util.ArrayList;
import java.util.List;

/**
 * Servlet xem và cập nhật hồ sơ cá nhân của người dùng.
 */
@WebServlet("/user/profile")
public class UserProfileServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/user/profile.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User currentUser = (User) session.getAttribute("currentUser");

        String fullName = ValidationUtil.trimToEmpty(req.getParameter("fullName"));
        String email = ValidationUtil.trimToEmpty(req.getParameter("email"));
        String phone = ValidationUtil.normalizePhone(req.getParameter("phone"));

        List<String> errors = new ArrayList<>();
        if (fullName.length() < 2 || fullName.length() > 100) {
            errors.add("Họ tên phải từ 2 đến 100 ký tự.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            errors.add("Email không hợp lệ.");
        }
        if (!ValidationUtil.isValidPhoneVN(phone)) {
            errors.add("Số điện thoại Việt Nam không hợp lệ.");
        }

        try {
            if (errors.isEmpty() && userDAO.existsByEmail(email, currentUser.getId())) {
                errors.add("Email này đã được tài khoản khác sử dụng.");
            }
            if (!errors.isEmpty()) {
                req.setAttribute("errors", errors);
                req.setAttribute("fullNameVal", fullName);
                req.setAttribute("emailVal", email);
                req.setAttribute("phoneVal", phone);
                req.getRequestDispatcher("/WEB-INF/views/user/profile.jsp").forward(req, resp);
                return;
            }

            userDAO.updateProfile(currentUser.getId(), fullName, email, phone);
            User updated = userDAO.findById(currentUser.getId());
            session.setAttribute("currentUser", updated);
            FlashUtil.setSuccess(session, "Cập nhật hồ sơ cá nhân thành công!");
            resp.sendRedirect(req.getContextPath() + "/user/profile");
        } catch (SQLException e) {
            throw new ServletException("Lỗi cập nhật hồ sơ cá nhân.", e);
        }
    }
}
