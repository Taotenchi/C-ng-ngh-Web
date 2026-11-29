package com.nhadat.util;

import at.favre.lib.crypto.bcrypt.BCrypt;

/**
 * Tiện ích mã hóa và kiểm tra mật khẩu bằng thuật toán BCrypt.
 */
public final class PasswordUtil {

    private static final int COST = 12;

    private PasswordUtil() {
    }

    /**
     * Băm mật khẩu dạng văn bản thuần sang chuỗi BCrypt.
     */
    public static String hash(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Mật khẩu không được để trống.");
        }
        return BCrypt.withDefaults().hashToString(COST, plainPassword.toCharArray());
    }

    /**
     * Kiểm tra mật khẩu nhập vào có khớp với chuỗi băm BCrypt hay không.
     */
    public static boolean verify(String plainPassword, String passwordHash) {
        if (plainPassword == null || passwordHash == null || passwordHash.isEmpty()) {
            return false;
        }
        BCrypt.Result result = BCrypt.verifyer().verify(plainPassword.toCharArray(), passwordHash);
        return result.verified;
    }
}
