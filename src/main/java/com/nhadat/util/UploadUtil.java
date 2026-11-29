package com.nhadat.util;

import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Tiện ích xử lý upload và xóa ảnh bên ngoài thư mục deploy.
 * Chỉ chấp nhận tối đa 5 ảnh, mỗi ảnh <= 5MB, định dạng jpg/jpeg/png/webp.
 */
public final class UploadUtil {

    public static final int MAX_IMAGES = 5;
    public static final long MAX_FILE_SIZE = 5L * 1024L * 1024L;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of("image/jpeg", "image/jpg", "image/png", "image/webp");

    private UploadUtil() {
    }

    /**
     * Lấy đường dẫn thư mục lưu ảnh upload cấu hình từ biến môi trường hoặc db.properties.
     */
    public static Path getUploadDirectory() throws IOException {
        String envDir = System.getenv("NHADAT_UPLOAD_DIR");
        String configured = (envDir != null && !envDir.trim().isEmpty())
                ? envDir.trim()
                : DBConnection.getConfig("upload.dir", System.getProperty("user.home") + "/nhadat-uploads");
        Path dir = Paths.get(configured).toAbsolutePath().normalize();
        if (!Files.exists(dir)) {
            Files.createDirectories(dir);
        }
        return dir;
    }

    /**
     * Kiểm tra một Part upload có phải là ảnh hợp lệ (kích thước, đuôi file, MIME type, magic bytes).
     */
    public static String validateImagePart(Part part) throws IOException {
        if (part == null || part.getSize() <= 0) {
            return "File ảnh rỗng.";
        }
        if (part.getSize() > MAX_FILE_SIZE) {
            return "Mỗi ảnh không được vượt quá 5MB.";
        }
        String submitted = part.getSubmittedFileName();
        String ext = extractExtension(submitted);
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            return "Chỉ chấp nhận ảnh định dạng JPG, PNG hoặc WEBP.";
        }
        String contentType = part.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            return "Loại nội dung file ảnh không hợp lệ.";
        }
        if (!hasValidImageMagicBytes(part, ext)) {
            return "Nội dung tệp không khớp với định dạng ảnh cho phép.";
        }
        return null;
    }

    /**
     * Lưu file ảnh vào thư mục ngoài deploy với tên UUID và trả về URL nội bộ dạng /uploads/<uuid>.<ext>.
     */
    public static String saveImage(Part part) throws IOException {
        String ext = extractExtension(part.getSubmittedFileName());
        if ("jpeg".equals(ext)) {
            ext = "jpg";
        }
        String filename = UUID.randomUUID() + "." + ext;
        Path uploadDir = getUploadDirectory();
        Path target = uploadDir.resolve(filename).normalize();
        if (!target.startsWith(uploadDir)) {
            throw new SecurityException("Đường dẫn lưu tệp không hợp lệ.");
        }
        try (InputStream is = part.getInputStream()) {
            Files.copy(is, target, StandardCopyOption.REPLACE_EXISTING);
        }
        return "/uploads/" + filename;
    }

    /**
     * Xóa file vật lý nếu URL thuộc thư mục /uploads/.
     */
    public static void deleteImageFile(String imageUrl) {
        if (imageUrl == null || !imageUrl.startsWith("/uploads/")) {
            return;
        }
        String filename = imageUrl.substring("/uploads/".length());
        Path file = resolveUploadFile(filename);
        if (file != null) {
            try {
                Files.deleteIfExists(file);
            } catch (IOException ignored) {
                // Không làm gián đoạn luồng chính nếu file đã bị xóa trước đó
            }
        }
    }

    /**
     * Kiểm tra an toàn đường dẫn chống Path Traversal khi phục vụ ảnh qua ImageServlet.
     */
    public static Path resolveUploadFile(String requestedName) {
        if (requestedName == null || requestedName.isBlank()) {
            return null;
        }
        String clean = requestedName.startsWith("/") ? requestedName.substring(1) : requestedName;
        if (clean.contains("..") || clean.contains("/") || clean.contains("\\")) {
            return null;
        }
        try {
            Path uploadDir = getUploadDirectory();
            Path target = uploadDir.resolve(clean).normalize();
            if (!target.startsWith(uploadDir)) {
                return null;
            }
            return target;
        } catch (IOException e) {
            return null;
        }
    }

    private static String extractExtension(String filename) {
        if (filename == null) {
            return "";
        }
        String baseName = Paths.get(filename).getFileName().toString();
        int dotIdx = baseName.lastIndexOf('.');
        if (dotIdx < 0 || dotIdx == baseName.length() - 1) {
            return "";
        }
        return baseName.substring(dotIdx + 1).toLowerCase(Locale.ROOT);
    }

    private static boolean hasValidImageMagicBytes(Part part, String ext) throws IOException {
        byte[] header = new byte[12];
        int read;
        try (InputStream is = part.getInputStream()) {
            read = is.read(header);
        }
        if (read < 4) {
            return false;
        }
        if ("jpg".equals(ext) || "jpeg".equals(ext)) {
            return (header[0] & 0xFF) == 0xFF && (header[1] & 0xFF) == 0xD8 && (header[2] & 0xFF) == 0xFF;
        }
        if ("png".equals(ext)) {
            return (header[0] & 0xFF) == 0x89 && header[1] == 0x50 && header[2] == 0x4E && header[3] == 0x47;
        }
        if ("webp".equals(ext)) {
            return read >= 12
                    && header[0] == 'R' && header[1] == 'I' && header[2] == 'F' && header[3] == 'F'
                    && header[8] == 'W' && header[9] == 'E' && header[10] == 'B' && header[11] == 'P';
        }
        return false;
    }
}
