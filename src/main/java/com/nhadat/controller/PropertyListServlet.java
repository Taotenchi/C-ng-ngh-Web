package com.nhadat.controller;

import com.nhadat.dao.CategoryDAO;
import com.nhadat.dao.FavoriteDAO;
import com.nhadat.dao.LocationDAO;
import com.nhadat.dao.PropertyDAO;
import com.nhadat.model.Property;
import com.nhadat.model.PropertyFilter;
import com.nhadat.model.User;
import com.nhadat.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Servlet danh sách, tìm kiếm, lọc đa tiêu chí và phân trang (9 tin/trang).
 */
@WebServlet("/properties")
public class PropertyListServlet extends HttpServlet {

    private static final int PAGE_SIZE = 9;

    private final PropertyDAO propertyDAO = new PropertyDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final LocationDAO locationDAO = new LocationDAO();
    private final FavoriteDAO favoriteDAO = new FavoriteDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        PropertyFilter filter = new PropertyFilter();
        filter.setStatus("APPROVED");
        filter.setPageSize(PAGE_SIZE);
        filter.setKeyword(ValidationUtil.trimToNull(req.getParameter("keyword")));

        String type = ValidationUtil.trimToNull(req.getParameter("type"));
        if ("SALE".equalsIgnoreCase(type) || "RENT".equalsIgnoreCase(type)) {
            filter.setType(type.toUpperCase());
        }
        filter.setCategoryId(ValidationUtil.parsePositiveInt(req.getParameter("categoryId")));
        filter.setLocationId(ValidationUtil.parsePositiveInt(req.getParameter("locationId")));
        filter.setMinPrice(ValidationUtil.parseNonNegativeBigDecimal(req.getParameter("minPrice")));
        filter.setMaxPrice(ValidationUtil.parseNonNegativeBigDecimal(req.getParameter("maxPrice")));
        filter.setMinArea(ValidationUtil.parseNonNegativeBigDecimal(req.getParameter("minArea")));
        filter.setMaxArea(ValidationUtil.parseNonNegativeBigDecimal(req.getParameter("maxArea")));
        filter.setBedrooms(ValidationUtil.parsePositiveInt(req.getParameter("bedrooms")));

        String sort = ValidationUtil.trimToNull(req.getParameter("sort"));
        if (sort != null) {
            filter.setSort(sort);
        }
        filter.setPage(ValidationUtil.parsePage(req.getParameter("page")));

        try {
            int totalProperties = propertyDAO.count(filter);
            int totalPages = Math.max(1, (int) Math.ceil((double) totalProperties / PAGE_SIZE));
            if (filter.getPage() > totalPages) {
                filter.setPage(totalPages);
            }
            List<Property> properties = propertyDAO.search(filter);

            HttpSession session = req.getSession(false);
            User currentUser = session != null ? (User) session.getAttribute("currentUser") : null;
            Set<Integer> favoriteIds = currentUser != null
                    ? favoriteDAO.findFavoritePropertyIds(currentUser.getId())
                    : Collections.emptySet();

            req.setAttribute("properties", properties);
            req.setAttribute("filter", filter);
            req.setAttribute("totalProperties", totalProperties);
            req.setAttribute("totalPages", totalPages);
            req.setAttribute("categories", categoryDAO.findAll(true));
            req.setAttribute("locations", locationDAO.findAll(true));
            req.setAttribute("favoriteIds", favoriteIds);

            req.getRequestDispatcher("/WEB-INF/views/public/properties.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Lỗi tìm kiếm bất động sản.", e);
        }
    }
}
