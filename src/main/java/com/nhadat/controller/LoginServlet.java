package com.nhadat.controller;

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
 * Servlet xử lý đăng nhập và chuyển hướng quay lại trang cũ nếu có.
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("currentUser") != null) {
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }
        String redirect = req.getParameter("redirect");
        if (ValidationUtil.isSafeRedirectPath(redirect)) {
            req.setAttribute("redirect", redirect.trim());
        }
        req.getRequestDispatcher("/WEB-INF/views/public/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = ValidationUtil.trimToEmpty(req.getParameter("username"));
        String password = req.getParameter("password");
        String redirect = req.getParameter("redirect");

        req.setAttribute("usernameVal", username);
        if (ValidationUtil.isSafeRedirectPath(redirect)) {
            req.setAttribute("redirect", redirect.trim());
        }

        if (ValidationUtil.isBlank(username) || ValidationUtil.isBlank(password)) {
            req.setAttribute("error", "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.");
            req.getRequestDispatcher("/WEB-INF/views/public/login.jsp").forward(req, resp);
            return;
        }

        try {
            User user = userDAO.findByUsername(username);
            if (user == null || !PasswordUtil.verify(password, user.getPasswordHash())) {
                req.setAttribute("error", "Tên đăng nhập hoặc mật khẩu không chính xác.");
                req.getRequestDispatcher("/WEB-INF/views/public/login.jsp").forward(req, resp);
                return;
            }
            if (user.isLocked()) {
                req.setAttribute("error", "Tài khoản của bạn đã bị khóa. Vui lòng liên hệ quản trị viên.");
                req.getRequestDispatcher("/WEB-INF/views/public/login.jsp").forward(req, resp);
                return;
            }

            // Chống Session Fixation: đổi session ID và xoay vòng CSRF token
            HttpSession session = req.getSession(true);
            req.changeSessionId();
            CsrfUtil.rotateToken(session);
            session.setAttribute("currentUser", user);
            FlashUtil.setSuccess(session, "Đăng nhập thành công! Xin chào " + user.getFullName() + ".");

            if (ValidationUtil.isSafeRedirectPath(redirect)) {
                resp.sendRedirect(req.getContextPath() + redirect.trim());
            } else if (user.isAdmin()) {
                resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
            } else {
                resp.sendRedirect(req.getContextPath() + "/home");
            }
        } catch (SQLException e) {
            throw new ServletException("Lỗi xử lý đăng nhập.", e);
        }
    }
}
