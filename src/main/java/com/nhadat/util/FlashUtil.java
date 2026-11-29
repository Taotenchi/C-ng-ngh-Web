package com.nhadat.util;

import jakarta.servlet.http.HttpSession;

/**
 * Tiện ích lưu thông báo Flash trong Session theo mẫu Post-Redirect-Get (PRG).
 */
public final class FlashUtil {

    public static final String SUCCESS_KEY = "flashSuccess";
    public static final String ERROR_KEY = "flashError";
    public static final String WARNING_KEY = "flashWarning";

    private FlashUtil() {
    }

    public static void setSuccess(HttpSession session, String message) {
        if (session != null) {
            session.setAttribute(SUCCESS_KEY, message);
        }
    }

    public static void setError(HttpSession session, String message) {
        if (session != null) {
            session.setAttribute(ERROR_KEY, message);
        }
    }

    public static void setWarning(HttpSession session, String message) {
        if (session != null) {
            session.setAttribute(WARNING_KEY, message);
        }
    }
}
