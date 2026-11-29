package com.nhadat.controller.user;

import com.nhadat.dao.CategoryDAO;
import com.nhadat.dao.LocationDAO;
import com.nhadat.dao.PropertyDAO;
import com.nhadat.model.Property;
import com.nhadat.model.PropertyImage;
import com.nhadat.model.User;
import com.nhadat.util.CsrfUtil;
import com.nhadat.util.FlashUtil;
import com.nhadat.util.ValidationUtil;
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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Servlet chỉnh sửa tin đăng của chính người dùng.
 * Sau khi chỉnh sửa, trạng thái tin tự động quay lại PENDING để duyệt lại.
 */
@WebServlet("/user/property/edit")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 10L * 1024L * 1024L,
        maxRequestSize = 35L * 1024L * 1024L
)
public class UserPropertyEditServlet extends HttpServlet {

    private final PropertyDAO propertyDAO = new PropertyDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final LocationDAO locationDAO = new LocationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = ValidationUtil.parsePositiveInt(req.getParameter("id"));
        if (id == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        try {
            Property existing = propertyDAO.findById(id);
            if (existing == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            User currentUser = (User) req.getSession(false).getAttribute("currentUser");
            if (existing.getUserId() != currentUser.getId()) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn chỉ được phép sửa tin đăng của chính mình.");
                return;
            }
            PropertyFormHelper.loadDropdownData(req, categoryDAO, locationDAO);
            req.setAttribute("property", existing);
            req.setAttribute("isEdit", true);
            req.getRequestDispatcher("/WEB-INF/views/user/property-form.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Lỗi tải thông tin chỉnh sửa tin đăng.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<String> errors = new ArrayList<>();
        List<String> savedNewUrls = new ArrayList<>();
        Property existing = null;

        try {
            if (!CsrfUtil.isValid(req)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "CSRF token không hợp lệ hoặc phiên đã hết hạn.");
                return;
            }

            Integer id = ValidationUtil.parsePositiveInt(req.getParameter("id"));
            if (id == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            existing = propertyDAO.findById(id);
            if (existing == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            User currentUser = (User) req.getSession(false).getAttribute("currentUser");
            if (existing.getUserId() != currentUser.getId()) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn chỉ được phép sửa tin đăng của chính mình.");
                return;
            }

            Property formProp = PropertyFormHelper.bindAndValidate(req, categoryDAO, locationDAO, errors);
            formProp.setId(id);
            formProp.setUserId(currentUser.getId());
            formProp.setStatus(existing.getStatus());
            formProp.setImages(existing.getImages());

            // Xác định danh sách ID ảnh hiện tại bị người dùng đánh dấu xóa
            Set<Integer> ownedImageIds = new HashSet<>();
            for (PropertyImage img : existing.getImages()) {
                ownedImageIds.add(img.getId());
            }
            List<Integer> deleteImageIds = new ArrayList<>();
            String[] deleteRaw = req.getParameterValues("deleteImageIds");
            if (deleteRaw != null) {
                for (String rawId : deleteRaw) {
                    Integer imgId = ValidationUtil.parsePositiveInt(rawId);
                    if (imgId != null && ownedImageIds.contains(imgId) && !deleteImageIds.contains(imgId)) {
                        deleteImageIds.add(imgId);
                    }
                }
            }

            int remainingCount = existing.getImages().size() - deleteImageIds.size();
            List<Part> newImageParts = PropertyFormHelper.extractAndValidateImageParts(req, remainingCount, errors);

            if (remainingCount + newImageParts.size() <= 0) {
                errors.add("Tin đăng phải có ít nhất 1 hình ảnh.");
            }

            Integer coverImageId = ValidationUtil.parsePositiveInt(req.getParameter("coverImageId"));
            if (coverImageId != null && (!ownedImageIds.contains(coverImageId) || deleteImageIds.contains(coverImageId))) {
                coverImageId = null;
            }

            if (!errors.isEmpty()) {
                PropertyFormHelper.loadDropdownData(req, categoryDAO, locationDAO);
                req.setAttribute("errors", errors);
                req.setAttribute("property", formProp);
                req.setAttribute("isEdit", true);
                req.getRequestDispatcher("/WEB-INF/views/user/property-form.jsp").forward(req, resp);
                return;
            }

            savedNewUrls = PropertyFormHelper.saveParts(newImageParts);
            List<String> deletedUrls = propertyDAO.updateByOwner(formProp, savedNewUrls, deleteImageIds, coverImageId);
            if (deletedUrls == null) {
                PropertyFormHelper.deleteAllQuietly(savedNewUrls);
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Không có quyền cập nhật tin đăng này.");
                return;
            }
            PropertyFormHelper.deleteAllQuietly(deletedUrls);

            FlashUtil.setSuccess(req.getSession(),
                    "Cập nhật tin đăng thành công! Tin đã được chuyển sang trạng thái Chờ duyệt.");
            resp.sendRedirect(req.getContextPath() + "/user/my-properties");
        } catch (IllegalStateException e) {
            errors.add("Dung lượng tệp tải lên vượt quá giới hạn cho phép (tối đa 5MB mỗi ảnh).");
            try {
                if (existing == null) {
                    Integer id = ValidationUtil.parsePositiveInt(req.getParameter("id"));
                    if (id != null) {
                        existing = propertyDAO.findById(id);
                    }
                }
                PropertyFormHelper.loadDropdownData(req, categoryDAO, locationDAO);
            } catch (SQLException ex) {
                throw new ServletException(ex);
            }
            req.setAttribute("errors", errors);
            req.setAttribute("property", existing != null ? existing : new Property());
            req.setAttribute("isEdit", true);
            req.getRequestDispatcher("/WEB-INF/views/user/property-form.jsp").forward(req, resp);
        } catch (SQLException e) {
            PropertyFormHelper.deleteAllQuietly(savedNewUrls);
            throw new ServletException("Lỗi cập nhật tin đăng.", e);
        }
    }
}
