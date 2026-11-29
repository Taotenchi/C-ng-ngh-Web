package com.nhadat.controller;

import com.nhadat.dao.CategoryDAO;
import com.nhadat.dao.FavoriteDAO;
import com.nhadat.dao.LocationDAO;
import com.nhadat.dao.PropertyDAO;
import com.nhadat.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.Set;

/**
 * Servlet trang chủ hiển thị tin mới nhất, tin xem nhiều và bộ lọc nhanh.
 */
@WebServlet(urlPatterns = {"", "/home"})
public class HomeServlet extends HttpServlet {

    private final PropertyDAO propertyDAO = new PropertyDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final LocationDAO locationDAO = new LocationDAO();
    private final FavoriteDAO favoriteDAO = new FavoriteDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("latestProperties", propertyDAO.findLatestApproved(6));
            req.setAttribute("featuredProperties", propertyDAO.findMostViewedApproved(6));
            req.setAttribute("categories", categoryDAO.findAll(true));
            req.setAttribute("locations", locationDAO.findAll(true));

            HttpSession session = req.getSession(false);
            User currentUser = session != null ? (User) session.getAttribute("currentUser") : null;
            Set<Integer> favoriteIds = currentUser != null
                    ? favoriteDAO.findFavoritePropertyIds(currentUser.getId())
                    : Collections.emptySet();
            req.setAttribute("favoriteIds", favoriteIds);

            req.getRequestDispatcher("/WEB-INF/views/public/home.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Lỗi tải dữ liệu trang chủ.", e);
        }
    }
}
