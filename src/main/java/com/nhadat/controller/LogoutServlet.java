package com.nhadat.controller;

import com.nhadat.util.FlashUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Servlet đăng xuất và hủy phiên làm việc hiện tại.
 */
@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        FlashUtil.setSuccess(req.getSession(true), "Bạn đã đăng xuất khỏi hệ thống.");
        resp.sendRedirect(req.getContextPath() + "/home");
    }
}
