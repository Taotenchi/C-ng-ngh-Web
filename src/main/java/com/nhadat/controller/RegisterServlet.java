package com.nhadat.controller;

import com.nhadat.dao.UserDAO;
import com.nhadat.model.User;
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
import java.util.ArrayList;
import java.util.List;

/**
 * Servlet đăng ký tài khoản thành viên mới (mặc định vai trò USER).
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("currentUser") != null) {
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/public/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = ValidationUtil.trimToEmpty(req.getParameter("username"));
        String fullName = ValidationUtil.trimToEmpty(req.getParameter("fullName"));
        String email = ValidationUtil.trimToEmpty(req.getParameter("email"));
        String phone = ValidationUtil.normalizePhone(req.getParameter("phone"));
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");

        List<String> errors = new ArrayList<>();
        if (!ValidationUtil.isValidUsername(username)) {
            errors.add("Tên đăng nhập phải gồm 4-30 ký tự chữ, số hoặc dấu gạch dưới.");
        }
        if (fullName.length() < 2 || fullName.length() > 100) {
            errors.add("Họ tên phải từ 2 đến 100 ký tự.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            errors.add("Địa chỉ email không hợp lệ.");
        }
        if (!ValidationUtil.isValidPhoneVN(phone)) {
            errors.add("Số điện thoại Việt Nam không hợp lệ (ví dụ: 0912345678 hoặc +84912345678).");
        }
        if (!ValidationUtil.isValidPassword(password)) {
            errors.add("Mật khẩu phải từ 6 đến 100 ký tự.");
        } else if (!password.equals(confirmPassword)) {
            errors.add("Xác nhận mật khẩu không khớp.");
        }

        try {
            if (errors.isEmpty()) {
                if (userDAO.existsByUsername(username)) {
                    errors.add("Tên đăng nhập đã được sử dụng.");
                }
                if (userDAO.existsByEmail(email, null)) {
                    errors.add("Email đã được đăng ký cho tài khoản khác.");
                }
            }

            if (!errors.isEmpty()) {
                req.setAttribute("errors", errors);
                req.setAttribute("usernameVal", username);
                req.setAttribute("fullNameVal", fullName);
                req.setAttribute("emailVal", email);
                req.setAttribute("phoneVal", phone);
                req.getRequestDispatcher("/WEB-INF/views/public/register.jsp").forward(req, resp);
                return;
            }

            User user = new User();
            user.setUsername(username);
            user.setFullName(fullName);
            user.setEmail(email);
            user.setPhone(phone);
            user.setPasswordHash(PasswordUtil.hash(password));
            user.setRole("USER");
            user.setStatus("ACTIVE");
            userDAO.create(user);

            FlashUtil.setSuccess(req.getSession(true), "Đăng ký tài khoản thành công! Vui lòng đăng nhập.");
            resp.sendRedirect(req.getContextPath() + "/login");
        } catch (SQLException e) {
            throw new ServletException("Lỗi đăng ký tài khoản.", e);
        }
    }
}
