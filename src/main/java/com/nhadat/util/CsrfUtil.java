package com.nhadat.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Tiện ích sinh và kiểm tra CSRF Token lưu trong HttpSession cho mọi form POST.
 */
public final class CsrfUtil {

    public static final String SESSION_KEY = "csrfToken";
    public static final String PARAM_NAME = "_csrf";
    private static final SecureRandom RANDOM = new SecureRandom();

    private CsrfUtil() {
    }

    /**
     * Lấy CSRF token hiện có trong session hoặc tạo mới nếu chưa có.
     */
    public static String getOrCreateToken(HttpSession session) {
        Object existing = session.getAttribute(SESSION_KEY);
        if (existing instanceof String token && !token.isEmpty()) {
            return token;
        }
        return rotateToken(session);
    }

    /**
     * Tạo mới CSRF token (dùng khi đăng nhập/đăng ký để chống Session Fixation).
     */
    public static String rotateToken(HttpSession session) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        session.setAttribute(SESSION_KEY, token);
        return token;
    }

    /**
     * So sánh an toàn theo thời gian hằng số giữa token trong session và tham số _csrf gửi lên.
     */
    public static boolean isValid(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        Object sessionAttr = session.getAttribute(SESSION_KEY);
        if (!(sessionAttr instanceof String expected) || expected.isEmpty()) {
            return false;
        }
        String actual = request.getParameter(PARAM_NAME);
        if (actual == null || actual.isEmpty()) {
            return false;
        }
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                actual.getBytes(StandardCharsets.UTF_8)
        );
    }
}
