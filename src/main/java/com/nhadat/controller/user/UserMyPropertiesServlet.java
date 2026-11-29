package com.nhadat.controller.user;

import com.nhadat.dao.ContactDAO;
import com.nhadat.dao.PropertyDAO;
import com.nhadat.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Servlet hiển thị danh sách tin đã đăng của người dùng và các liên hệ nhận được.
 */
@WebServlet("/user/my-properties")
public class UserMyPropertiesServlet extends HttpServlet {

    private final PropertyDAO propertyDAO = new PropertyDAO();
    private final ContactDAO contactDAO = new ContactDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User currentUser = (User) req.getSession(false).getAttribute("currentUser");
        try {
            req.setAttribute("myProperties", propertyDAO.findByUserId(currentUser.getId()));
            req.setAttribute("receivedContacts", contactDAO.findByPropertyOwner(currentUser.getId()));
            req.getRequestDispatcher("/WEB-INF/views/user/my-properties.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Lỗi tải danh sách tin cá nhân.", e);
        }
    }
}
