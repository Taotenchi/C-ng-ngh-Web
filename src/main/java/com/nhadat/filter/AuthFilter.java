package com.nhadat.filter;

import com.nhadat.dao.UserDAO;
import com.nhadat.model.User;
import com.nhadat.util.FlashUtil;
import com.nhadat.util.ValidationUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Filter kiểm tra xác thực và phân quyền theo vai trò GUEST / USER / ADMIN.
 */
public class AuthFilter implements Filter {

    private final UserDAO userDAO = new UserDAO();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String contextPath = req.getContextPath();
        String path = req.getRequestURI().substring(contextPath.length());

        // Bỏ qua tài nguyên tĩnh và ảnh upload
        if (path.startsWith("/assets/") || path.startsWith("/uploads/")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        User currentUser = session != null ? (User) session.getAttribute("currentUser") : null;

        // Đồng bộ trạng thái tài khoản từ CSDL (xử lý ngay khi Admin khóa tài khoản hoặc đổi quyền)
        if (currentUser != null) {
            try {
                User freshUser = userDAO.findById(currentUser.getId());
                if (freshUser == null || freshUser.isLocked()) {
                    session.invalidate();
                    HttpSession newSession = req.getSession(true);
                    FlashUtil.setError(newSession, "Tài khoản của bạn đã bị khóa hoặc không còn tồn tại.");
                    res.sendRedirect(contextPath + "/login");
                    return;
                }
                session.setAttribute("currentUser", freshUser);
                currentUser = freshUser;
            } catch (SQLException e) {
                throw new ServletException("Không thể kiểm tra trạng thái người dùng.", e);
            }
        }

        boolean isAdminRoute = path.startsWith("/admin");
        boolean isUserRoute = path.startsWith("/user") || "/contact".equals(path);

        if (isAdminRoute || isUserRoute) {
            if (currentUser == null) {
                String redirectTarget = resolveRedirectTarget(req, path);
                HttpSession loginSession = req.getSession(true);
                FlashUtil.setWarning(loginSession, "Vui lòng đăng nhập để tiếp tục.");
                res.sendRedirect(contextPath + "/login?redirect=" + ValidationUtil.urlEncode(redirectTarget));
                return;
            }
            if (isAdminRoute && !currentUser.isAdmin()) {
                res.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập khu vực quản trị.");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    private String resolveRedirectTarget(HttpServletRequest req, String path) {
        if ("GET".equalsIgnoreCase(req.getMethod())) {
            String query = req.getQueryString();
            return query != null && !query.isEmpty() ? path + "?" + query : path;
        }
        String propertyId = req.getParameter("propertyId");
        if (ValidationUtil.parsePositiveInt(propertyId) != null) {
            return "/property?id=" + propertyId.trim();
        }
        return "/home";
    }
}
