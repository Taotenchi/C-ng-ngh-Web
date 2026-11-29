package com.nhadat.controller.user;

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
import java.util.List;

/**
 * Servlet xóa tin đăng của chính người dùng.
 */
@WebServlet("/user/property/delete")
public class UserPropertyDeleteServlet extends HttpServlet {

    private final PropertyDAO propertyDAO = new PropertyDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User currentUser = (User) session.getAttribute("currentUser");
        Integer id = ValidationUtil.parsePositiveInt(req.getParameter("id"));
        if (id == null) {
            FlashUtil.setError(session, "Mã tin đăng không hợp lệ.");
            resp.sendRedirect(req.getContextPath() + "/user/my-properties");
            return;
        }

        try {
            Property existing = propertyDAO.findById(id);
            if (existing == null) {
                FlashUtil.setError(session, "Tin đăng không tồn tại.");
                resp.sendRedirect(req.getContextPath() + "/user/my-properties");
                return;
            }
            if (existing.getUserId() != currentUser.getId()) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền xóa tin đăng của người khác.");
                return;
            }

            List<String> deletedUrls = propertyDAO.deleteByOwner(id, currentUser.getId());
            if (deletedUrls != null) {
                PropertyFormHelper.deleteAllQuietly(deletedUrls);
                FlashUtil.setSuccess(session, "Đã xóa tin đăng thành công.");
            } else {
                FlashUtil.setError(session, "Không thể xóa tin đăng.");
            }
            resp.sendRedirect(req.getContextPath() + "/user/my-properties");
        } catch (SQLException e) {
            throw new ServletException("Lỗi xóa tin đăng.", e);
        }
    }
}
