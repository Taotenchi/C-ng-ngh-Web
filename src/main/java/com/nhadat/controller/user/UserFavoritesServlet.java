package com.nhadat.controller.user;

import com.nhadat.dao.FavoriteDAO;
import com.nhadat.model.Property;
import com.nhadat.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Servlet hiển thị danh sách bất động sản yêu thích của người dùng.
 */
@WebServlet("/user/favorites")
public class UserFavoritesServlet extends HttpServlet {

    private final FavoriteDAO favoriteDAO = new FavoriteDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User currentUser = (User) req.getSession(false).getAttribute("currentUser");
        try {
            List<Property> favorites = favoriteDAO.findFavoritesByUserId(currentUser.getId());
            Set<Integer> favoriteIds = new HashSet<>();
            for (Property p : favorites) {
                favoriteIds.add(p.getId());
            }
            req.setAttribute("favorites", favorites);
            req.setAttribute("favoriteIds", favoriteIds);
            req.getRequestDispatcher("/WEB-INF/views/user/favorites.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Lỗi tải danh sách tin yêu thích.", e);
        }
    }
}
