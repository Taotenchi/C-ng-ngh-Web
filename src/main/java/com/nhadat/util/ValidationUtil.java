package com.nhadat.util;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

/**
 * Tiện ích kiểm tra hợp lệ (validate) dữ liệu đầu vào phía Server.
 */
public final class ValidationUtil {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{4,30}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,10}$");
    private static final Pattern VN_PHONE_PATTERN = Pattern.compile("^(0|\\+84)(3|5|7|8|9)[0-9]{8}$");

    private ValidationUtil() {
    }

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static String trimToNull(String s) {
        if (s == null) {
            return null;
        }
        String trimmed = s.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static String trimToEmpty(String s) {
        return s == null ? "" : s.trim();
    }

    public static boolean isValidUsername(String username) {
        return username != null && USERNAME_PATTERN.matcher(username.trim()).matches();
    }

    public static boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        String trimmed = email.trim();
        return trimmed.length() <= 100 && EMAIL_PATTERN.matcher(trimmed).matches();
    }

    public static boolean isValidPhoneVN(String phone) {
        if (phone == null) {
            return false;
        }
        String normalized = phone.trim().replaceAll("[\\s.-]", "");
        return VN_PHONE_PATTERN.matcher(normalized).matches();
    }

    public static String normalizePhone(String phone) {
        if (phone == null) {
            return "";
        }
        return phone.trim().replaceAll("[\\s.-]", "");
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6 && password.length() <= 100;
    }

    public static BigDecimal parsePositiveBigDecimal(String raw) {
        if (isBlank(raw)) {
            return null;
        }
        try {
            BigDecimal val = new BigDecimal(raw.trim().replace(",", ""));
            return val.compareTo(BigDecimal.ZERO) > 0 ? val : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static BigDecimal parseNonNegativeBigDecimal(String raw) {
        if (isBlank(raw)) {
            return null;
        }
        try {
            BigDecimal val = new BigDecimal(raw.trim().replace(",", ""));
            return val.compareTo(BigDecimal.ZERO) >= 0 ? val : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Integer parsePositiveInt(String raw) {
        if (isBlank(raw)) {
            return null;
        }
        try {
            int val = Integer.parseInt(raw.trim());
            return val > 0 ? val : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static int parseNonNegativeInt(String raw, int defaultVal) {
        if (isBlank(raw)) {
            return defaultVal;
        }
        try {
            int val = Integer.parseInt(raw.trim());
            return val >= 0 ? val : defaultVal;
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }

    public static int parsePage(String raw) {
        Integer page = parsePositiveInt(raw);
        return page == null ? 1 : page;
    }

    /**
     * Chỉ cho phép chuyển hướng nội bộ (bắt đầu bằng '/', không bắt đầu bằng '//', không chứa ký tự xuống dòng).
     */
    public static boolean isSafeRedirectPath(String path) {
        if (isBlank(path)) {
            return false;
        }
        String trimmed = path.trim();
        if (!trimmed.startsWith("/") || trimmed.startsWith("//") || trimmed.startsWith("/\\")) {
            return false;
        }
        return !trimmed.contains("\r") && !trimmed.contains("\n")
                && !trimmed.startsWith("/login") && !trimmed.startsWith("/register") && !trimmed.startsWith("/logout");
    }

    public static String urlEncode(String value) {
        if (value == null) {
            return "";
        }
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
