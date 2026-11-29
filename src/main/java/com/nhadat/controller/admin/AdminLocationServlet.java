package com.nhadat.controller.admin;

import com.nhadat.dao.LocationDAO;
import com.nhadat.model.Location;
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
 * Servlet CRUD danh mục khu vực (Tỉnh/Thành phố, Quận/Huyện, Phường/Xã) dành cho Admin.
 */
@WebServlet("/admin/locations")
public class AdminLocationServlet extends HttpServlet {

    private final LocationDAO locationDAO = new LocationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("locations", locationDAO.findAll(false));
            req.getRequestDispatcher("/WEB-INF/views/admin/locations.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Lỗi tải danh sách khu vực.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        String action = ValidationUtil.trimToEmpty(req.getParameter("action"));
        String redirect = req.getContextPath() + "/admin/locations";

        try {
            if ("create".equals(action) || "update".equals(action)) {
                String city = ValidationUtil.trimToEmpty(req.getParameter("city"));
                String district = ValidationUtil.trimToEmpty(req.getParameter("district"));
                String ward = ValidationUtil.trimToEmpty(req.getParameter("ward"));
                Integer id = "update".equals(action) ? ValidationUtil.parsePositiveInt(req.getParameter("id")) : null;

                if ("update".equals(action) && id == null) {
                    FlashUtil.setError(session, "Mã khu vực không hợp lệ.");
                } else if (city.length() < 2 || city.length() > 100 || district.length() < 2 || district.length() > 100) {
                    FlashUtil.setError(session, "Tỉnh/Thành phố và Quận/Huyện phải từ 2 đến 100 ký tự.");
                } else if (ward.length() > 100) {
                    FlashUtil.setError(session, "Tên Phường/Xã không vượt quá 100 ký tự.");
                } else if (locationDAO.existsDuplicate(city, district, ward, id)) {
                    FlashUtil.setError(session, "Khu vực này đã tồn tại trong hệ thống.");
                } else {
                    Location loc = new Location();
                    loc.setCity(city);
                    loc.setDistrict(district);
                    loc.setWard(ward.isEmpty() ? null : ward);
                    if ("create".equals(action)) {
                        locationDAO.create(loc);
                        FlashUtil.setSuccess(session, "Thêm khu vực thành công.");
                    } else {
                        loc.setId(id);
                        if (locationDAO.update(loc)) {
                            FlashUtil.setSuccess(session, "Cập nhật khu vực thành công.");
                        } else {
                            FlashUtil.setError(session, "Không tìm thấy khu vực cần sửa.");
                        }
                    }
                }
            } else if ("delete".equals(action)) {
                Integer id = ValidationUtil.parsePositiveInt(req.getParameter("id"));
                if (id == null) {
                    FlashUtil.setError(session, "Mã khu vực không hợp lệ.");
                } else if (locationDAO.isInUse(id)) {
                    FlashUtil.setError(session, "Không thể xóa khu vực đang có tin đăng sử dụng.");
                } else if (locationDAO.delete(id)) {
                    FlashUtil.setSuccess(session, "Đã xóa khu vực thành công.");
                } else {
                    FlashUtil.setError(session, "Không tìm thấy khu vực.");
                }
            } else {
                FlashUtil.setError(session, "Thao tác không hợp lệ.");
            }
            resp.sendRedirect(redirect);
        } catch (SQLException e) {
            throw new ServletException("Lỗi thao tác khu vực.", e);
        }
    }
}
