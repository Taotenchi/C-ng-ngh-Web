package com.nhadat.filter;

import com.nhadat.util.CsrfUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Locale;

/**
 * Filter cấp phát và xác thực CSRF token cho mọi yêu cầu POST.
 */
public class CsrfFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String path = req.getRequestURI().substring(req.getContextPath().length());
        if (path.startsWith("/assets/") || path.startsWith("/uploads/")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(true);
        CsrfUtil.getOrCreateToken(session);

        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String contentType = req.getContentType();
            boolean isMultipartPropertyForm = contentType != null
                    && contentType.toLowerCase(Locale.ROOT).startsWith("multipart/form-data")
                    && ("/user/property/new".equals(path) || "/user/property/edit".equals(path));

            // Với multipart/form-data trên Servlet có @MultipartConfig, CSRF được kiểm tra ngay đầu doPost
            if (!isMultipartPropertyForm && !CsrfUtil.isValid(req)) {
                res.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "Phiên gửi biểu mẫu không hợp lệ hoặc đã hết hạn (CSRF).");
                return;
            }
        }

        chain.doFilter(request, response);
    }
}
