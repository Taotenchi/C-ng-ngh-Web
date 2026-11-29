package com.nhadat.controller.user;

import com.nhadat.dao.CategoryDAO;
import com.nhadat.dao.LocationDAO;
import com.nhadat.dao.PropertyDAO;
import com.nhadat.model.Property;
import com.nhadat.model.User;
import com.nhadat.util.CsrfUtil;
import com.nhadat.util.FlashUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Servlet đăng tin bất động sản mới của người dùng (trạng thái mặc định PENDING).
 */
@WebServlet("/user/property/new")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 10L * 1024L * 1024L,
        maxRequestSize = 35L * 1024L * 1024L
)
public class UserPropertyCreateServlet extends HttpServlet {

    private final PropertyDAO propertyDAO = new PropertyDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final LocationDAO locationDAO = new LocationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            PropertyFormHelper.loadDropdownData(req, categoryDAO, locationDAO);
            req.setAttribute("property", new Property());
            req.setAttribute("isEdit", false);
            req.getRequestDispatcher("/WEB-INF/views/user/property-form.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Lỗi tải biểu mẫu đăng tin.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<String> errors = new ArrayList<>();
        Property property = new Property();
        List<String> savedUrls = new ArrayList<>();

        try {
            if (!CsrfUtil.isValid(req)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "CSRF token không hợp lệ hoặc phiên đã hết hạn.");
                return;
            }

            User currentUser = (User) req.getSession(false).getAttribute("currentUser");
            property = PropertyFormHelper.bindAndValidate(req, categoryDAO, locationDAO, errors);
            property.setUserId(currentUser.getId());

            List<Part> imageParts = PropertyFormHelper.extractAndValidateImageParts(req, 0, errors);
            if (imageParts.isEmpty()) {
                errors.add("Vui lòng tải lên ít nhất 1 hình ảnh cho bất động sản.");
            }

            if (!errors.isEmpty()) {
                PropertyFormHelper.loadDropdownData(req, categoryDAO, locationDAO);
                req.setAttribute("errors", errors);
                req.setAttribute("property", property);
                req.setAttribute("isEdit", false);
                req.getRequestDispatcher("/WEB-INF/views/user/property-form.jsp").forward(req, resp);
                return;
            }

            savedUrls = PropertyFormHelper.saveParts(imageParts);
            propertyDAO.create(property, savedUrls);

            FlashUtil.setSuccess(req.getSession(), "Đăng tin thành công! Tin của bạn đang chờ quản trị viên duyệt.");
            resp.sendRedirect(req.getContextPath() + "/user/my-properties");
        } catch (IllegalStateException e) {
            errors.add("Dung lượng tệp tải lên vượt quá giới hạn cho phép (tối đa 5MB mỗi ảnh).");
            forwardWithErrors(req, resp, errors, property);
        } catch (SQLException e) {
            PropertyFormHelper.deleteAllQuietly(savedUrls);
            throw new ServletException("Lỗi lưu tin đăng mới.", e);
        }
    }

    private void forwardWithErrors(HttpServletRequest req, HttpServletResponse resp,
                                   List<String> errors, Property property) throws ServletException, IOException {
        try {
            PropertyFormHelper.loadDropdownData(req, categoryDAO, locationDAO);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.setAttribute("errors", errors);
        req.setAttribute("property", property);
        req.setAttribute("isEdit", false);
        req.getRequestDispatcher("/WEB-INF/views/user/property-form.jsp").forward(req, resp);
    }
}
