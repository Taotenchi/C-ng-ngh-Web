package com.nhadat.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Lớp tiện ích quản lý kết nối JDBC tới MySQL 8 từ file cấu hình db.properties.
 */
public final class DBConnection {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream is = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (is == null) {
                throw new IllegalStateException("Không tìm thấy file cấu hình db.properties trong classpath.");
            }
            PROPS.load(new InputStreamReader(is, StandardCharsets.UTF_8));
            String driver = PROPS.getProperty("db.driver", "com.mysql.cj.jdbc.Driver").trim();
            Class.forName(driver);
        } catch (IOException | ClassNotFoundException e) {
            throw new ExceptionInInitializerError("Lỗi khởi tạo cấu hình CSDL: " + e.getMessage());
        }
    }

    private DBConnection() {
    }

    /**
     * Mở một kết nối mới tới MySQL 8. Caller chịu trách nhiệm đóng bằng try-with-resources.
     */
    public static Connection getConnection() throws SQLException {
        String url = PROPS.getProperty("db.url");
        String user = PROPS.getProperty("db.username");
        String password = PROPS.getProperty("db.password", "");
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Lấy giá trị cấu hình từ db.properties với giá trị mặc định.
     */
    public static String getConfig(String key, String defaultValue) {
        String val = PROPS.getProperty(key);
        if (val == null || val.trim().isEmpty()) {
            return defaultValue;
        }
        return val.trim();
    }
}
