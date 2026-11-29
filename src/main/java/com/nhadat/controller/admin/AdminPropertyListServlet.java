package com.nhadat.controller.admin;

import com.nhadat.dao.PropertyDAO;
import com.nhadat.model.PropertyFilter;
import com.nhadat.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Servlet danh sách tin đăng trong khu vực quản trị, hỗ trợ lọc theo trạng thái.
 */
@WebServlet("/admin/properties")
public class AdminPropertyListServlet extends HttpServlet {

    private static final int PAGE_SIZE = 9;
    private final PropertyDAO propertyDAO = new PropertyDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String status = ValidationUtil.trimToEmpty(req.getParameter("status")).toUpperCase();
        if (!"PENDING".equals(status) && !"APPROVED".equals(status) && !"HIDDEN".equals(status)) {
            status = "ALL";
        }
        String keyword = ValidationUtil.trimToNull(req.getParameter("keyword"));
        int page = ValidationUtil.parsePage(req.getParameter("page"));

        PropertyFilter filter = new PropertyFilter();
        filter.setStatus(status);
        filter.setKeyword(keyword);
        filter.setPageSize(PAGE_SIZE);
        filter.setPage(page);

        try {
            int totalProperties = propertyDAO.count(filter);
            int totalPages = Math.max(1, (int) Math.ceil((double) totalProperties / PAGE_SIZE));
            if (filter.getPage() > totalPages) {
                filter.setPage(totalPages);
            }
            req.setAttribute("properties", propertyDAO.search(filter));
            req.setAttribute("filter", filter);
            req.setAttribute("totalProperties", totalProperties);
            req.setAttribute("totalPages", totalPages);
            req.setAttribute("stats", propertyDAO.getDashboardStats());
            req.getRequestDispatcher("/WEB-INF/views/admin/properties.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Lỗi tải danh sách tin quản trị.", e);
        }
    }
}
