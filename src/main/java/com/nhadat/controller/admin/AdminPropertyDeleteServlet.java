package com.nhadat.controller.admin;

import com.nhadat.dao.PropertyDAO;
import com.nhadat.util.FlashUtil;
import com.nhadat.util.UploadUtil;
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
 * Servlet xóa bất kỳ tin đăng nào dành cho Admin.
 */
@WebServlet("/admin/property/delete")
public class AdminPropertyDeleteServlet extends HttpServlet {

    private final PropertyDAO propertyDAO = new PropertyDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Integer id = ValidationUtil.parsePositiveInt(req.getParameter("id"));
        String returnUrl = req.getParameter("returnUrl");
        String target = ValidationUtil.isSafeRedirectPath(returnUrl)
                ? req.getContextPath() + returnUrl.trim()
                : req.getContextPath() + "/admin/properties";

        if (id == null) {
            FlashUtil.setError(session, "Mã tin đăng không hợp lệ.");
            resp.sendRedirect(target);
            return;
        }

        try {
            List<String> imageUrls = propertyDAO.deleteByAdmin(id);
            if (imageUrls != null) {
                for (String url : imageUrls) {
                    UploadUtil.deleteImageFile(url);
                }
                FlashUtil.setSuccess(session, "Đã xóa tin đăng #" + id + " thành công.");
            } else {
                FlashUtil.setError(session, "Không tìm thấy tin đăng #" + id + ".");
            }
            resp.sendRedirect(target);
        } catch (SQLException e) {
            throw new ServletException("Lỗi xóa tin đăng.", e);
        }
    }
}
