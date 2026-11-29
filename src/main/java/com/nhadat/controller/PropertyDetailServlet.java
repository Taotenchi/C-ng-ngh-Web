package com.nhadat.controller;

import com.nhadat.dao.FavoriteDAO;
import com.nhadat.dao.PropertyDAO;
import com.nhadat.model.Property;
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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Servlet xem chi tiết một tin đăng bất động sản.
 */
@WebServlet("/property")
public class PropertyDetailServlet extends HttpServlet {

    private final PropertyDAO propertyDAO = new PropertyDAO();
    private final FavoriteDAO favoriteDAO = new FavoriteDAO();

    @Override
    @SuppressWarnings("unchecked")
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = ValidationUtil.parsePositiveInt(req.getParameter("id"));
        if (id == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy tin đăng.");
            return;
        }

        try {
            Property property = propertyDAO.findById(id);
            if (property == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Tin đăng không tồn tại.");
                return;
            }

            HttpSession session = req.getSession(false);
            User currentUser = session != null ? (User) session.getAttribute("currentUser") : null;
            boolean isOwnerOrAdmin = currentUser != null
                    && (currentUser.isAdmin() || currentUser.getId() == property.getUserId());

            // Tin chưa duyệt hoặc đã ẩn chỉ hiển thị cho chính người đăng hoặc Admin
            if (!"APPROVED".equals(property.getStatus()) && !isOwnerOrAdmin) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Tin đăng không khả dụng.");
                return;
            }

            // Tăng lượt xem cho tin đã duyệt (tránh tăng trùng trong cùng phiên)
            if ("APPROVED".equals(property.getStatus())) {
                HttpSession activeSession = req.getSession(true);
                Set<Integer> viewedIds = (Set<Integer>) activeSession.getAttribute("viewedPropertyIds");
                if (viewedIds == null) {
                    viewedIds = new HashSet<>();
                    activeSession.setAttribute("viewedPropertyIds", viewedIds);
                }
                if (viewedIds.add(id)) {
                    propertyDAO.incrementViews(id);
                    property.setViews(property.getViews() + 1);
                }
            }

            boolean isFavorite = currentUser != null && favoriteDAO.isFavorite(currentUser.getId(), id);
            List<Property> relatedProperties = propertyDAO.findRelated(
                    id, property.getCategoryId(), property.getLocationId(), 3);

            req.setAttribute("property", property);
            req.setAttribute("isFavorite", isFavorite);
            req.setAttribute("relatedProperties", relatedProperties);
            req.getRequestDispatcher("/WEB-INF/views/public/property-detail.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Lỗi tải chi tiết tin đăng.", e);
        }
    }
}
