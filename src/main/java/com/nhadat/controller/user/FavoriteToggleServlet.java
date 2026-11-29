package com.nhadat.controller.user;

import com.nhadat.dao.FavoriteDAO;
import com.nhadat.dao.PropertyDAO;
import com.nhadat.model.Property;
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
 * Servlet thêm hoặc bỏ tin đăng khỏi danh sách yêu thích.
 */
@WebServlet("/user/favorite/toggle")
public class FavoriteToggleServlet extends HttpServlet {

    private final FavoriteDAO favoriteDAO = new FavoriteDAO();
    private final PropertyDAO propertyDAO = new PropertyDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User currentUser = (User) session.getAttribute("currentUser");
        Integer propertyId = ValidationUtil.parsePositiveInt(req.getParameter("propertyId"));
        String returnUrl = req.getParameter("returnUrl");

        String target = ValidationUtil.isSafeRedirectPath(returnUrl)
                ? req.getContextPath() + returnUrl.trim()
                : req.getContextPath() + "/user/favorites";

        if (propertyId == null) {
            FlashUtil.setError(session, "Tin đăng không hợp lệ.");
            resp.sendRedirect(target);
            return;
        }

        try {
            Property prop = propertyDAO.findById(propertyId);
            if (prop == null || !"APPROVED".equals(prop.getStatus())) {
                FlashUtil.setError(session, "Chỉ có thể lưu yêu thích các tin đăng đã được duyệt.");
                resp.sendRedirect(target);
                return;
            }
            boolean added = favoriteDAO.toggle(currentUser.getId(), propertyId);
            FlashUtil.setSuccess(session, added
                    ? "Đã lưu tin vào danh sách yêu thích."
                    : "Đã bỏ tin khỏi danh sách yêu thích.");
            resp.sendRedirect(target);
        } catch (SQLException e) {
            throw new ServletException("Lỗi cập nhật danh sách yêu thích.", e);
        }
    }
}
