-- FILE: database/schema_and_data.sql
-- Tạo cơ sở dữ liệu Website Dịch vụ Nhà đất (MySQL 8, utf8mb4)

CREATE DATABASE IF NOT EXISTS nhadat_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE nhadat_db;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS contacts;
DROP TABLE IF EXISTS favorites;
DROP TABLE IF EXISTS property_images;
DROP TABLE IF EXISTS properties;
DROP TABLE IF EXISTS locations;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;

SET FOREIGN_KEY_CHECKS = 1;

-- 1. Bảng người dùng
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    role ENUM('USER', 'ADMIN') NOT NULL DEFAULT 'USER',
    status ENUM('ACTIVE', 'LOCKED') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_users_role_status (role, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Bảng danh mục loại hình bất động sản
CREATE TABLE categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Bảng khu vực địa lý
CREATE TABLE locations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    city VARCHAR(100) NOT NULL,
    district VARCHAR(100) NOT NULL,
    ward VARCHAR(100) NULL,
    INDEX idx_locations_city_district (city, district)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Bảng tin đăng bất động sản
CREATE TABLE properties (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    price DECIMAL(15, 0) NOT NULL,
    area DECIMAL(10, 2) NOT NULL,
    address VARCHAR(255) NOT NULL,
    bedrooms INT NOT NULL DEFAULT 0,
    bathrooms INT NOT NULL DEFAULT 0,
    type ENUM('SALE', 'RENT') NOT NULL,
    category_id INT NOT NULL,
    location_id INT NOT NULL,
    user_id INT NOT NULL,
    status ENUM('PENDING', 'APPROVED', 'HIDDEN') NOT NULL DEFAULT 'PENDING',
    views INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_properties_category FOREIGN KEY (category_id) REFERENCES categories(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_properties_location FOREIGN KEY (location_id) REFERENCES locations(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_properties_user FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_properties_status_type (status, type),
    INDEX idx_properties_price (price),
    INDEX idx_properties_area (area),
    INDEX idx_properties_bedrooms (bedrooms),
    INDEX idx_properties_created (created_at),
    INDEX idx_properties_views (views),
    INDEX idx_properties_category (category_id),
    INDEX idx_properties_location (location_id),
    INDEX idx_properties_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Bảng hình ảnh tin đăng
CREATE TABLE property_images (
    id INT AUTO_INCREMENT PRIMARY KEY,
    property_id INT NOT NULL,
    image_url VARCHAR(255) NOT NULL,
    is_cover TINYINT(1) NOT NULL DEFAULT 0,
    CONSTRAINT fk_images_property FOREIGN KEY (property_id) REFERENCES properties(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_images_property_cover (property_id, is_cover)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. Bảng tin yêu thích (khóa chính kép)
CREATE TABLE favorites (
    user_id INT NOT NULL,
    property_id INT NOT NULL,
    PRIMARY KEY (user_id, property_id),
    CONSTRAINT fk_favorites_user FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_favorites_property FOREIGN KEY (property_id) REFERENCES properties(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. Bảng liên hệ khách hàng gửi tới người đăng tin
CREATE TABLE contacts (
    id INT AUTO_INCREMENT PRIMARY KEY,
    property_id INT NOT NULL,
    sender_name VARCHAR(100) NOT NULL,
    sender_phone VARCHAR(20) NOT NULL,
    sender_email VARCHAR(100) NOT NULL,
    message TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_contacts_property FOREIGN KEY (property_id) REFERENCES properties(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_contacts_property (property_id),
    INDEX idx_contacts_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==========================================================
-- DỮ LIỆU MẪU
-- Mật khẩu gốc tài khoản mẫu:
--   admin : Admin@123
--   user1 : User@123
--   user2 : User@123
-- ==========================================================

INSERT INTO users (id, username, password_hash, full_name, email, phone, role, status) VALUES
(1, 'admin', '$2a$12$GjeE1LZclkVwP7NlKtpkh.G21hKYZV5Lm8slm2uWT/SWNCfAPLjOC', 'Quản Trị Viên', 'admin@nhadat.vn', '0901234567', 'ADMIN', 'ACTIVE'),
(2, 'user1', '$2a$12$.Y2o.8ZkLYaRplH82e6UmOidfDCUt.CY.Pjxzq5y/1S1QVk0vHayS', 'Nguyễn Minh Tuấn', 'tuan.nguyen@nhadat.vn', '0912345678', 'USER', 'ACTIVE'),
(3, 'user2', '$2a$12$ZfSJ2S/s5olbawZuQ1/GQOYGIbjeQq1fIVKV2MU6spsdnXYf1N4pW', 'Trần Thị Thu Hà', 'ha.tran@nhadat.vn', '0987654321', 'USER', 'ACTIVE');

INSERT INTO categories (id, name) VALUES
(1, 'Căn hộ chung cư'),
(2, 'Nhà phố / Nhà riêng'),
(3, 'Đất nền'),
(4, 'Biệt thự'),
(5, 'Văn phòng / Mặt bằng'),
(6, 'Phòng trọ');

INSERT INTO locations (id, city, district, ward) VALUES
(1, 'Đà Nẵng', 'Hải Châu', 'Thạch Thang'),
(2, 'Đà Nẵng', 'Sơn Trà', 'An Hải Bắc'),
(3, 'Đà Nẵng', 'Ngũ Hành Sơn', 'Mỹ An'),
(4, 'Hà Nội', 'Cầu Giấy', 'Dịch Vọng'),
(5, 'Hà Nội', 'Tây Hồ', 'Quảng An'),
(6, 'Hà Nội', 'Hà Đông', 'Mộ Lao'),
(7, 'TP.HCM', 'Quận 1', 'Bến Nghé'),
(8, 'TP.HCM', 'Quận 7', 'Tân Phong'),
(9, 'TP.HCM', 'TP. Thủ Đức', 'Thảo Điền'),
(10, 'TP.HCM', 'Bình Thạnh', 'Phường 22');

INSERT INTO properties (id, title, description, price, area, address, bedrooms, bathrooms, type, category_id, location_id, user_id, status, views) VALUES
(1, 'Bán căn hộ view sông Hàn trung tâm Hải Châu full nội thất cao cấp',
 'Căn hộ tầng trung hướng Đông Nam thoáng mát quanh năm, nhìn trực diện sông Hàn và cầu Rồng. Nội thất gỗ tự nhiên nhập khẩu, bếp từ Bosch, khóa từ thông minh. Sổ hồng lâu dài, hỗ trợ vay ngân hàng đến 70%.',
 3450000000, 82.50, '36 Bạch Đằng, Hải Châu', 2, 2, 'SALE', 1, 1, 2, 'APPROVED', 142),

(2, 'Nhà phố 4 tầng mặt tiền đường Nguyễn Văn Thoại cách biển Mỹ Khê 300m',
 'Nhà xây mới kiên cố 4 tầng 1 tum, thiết kế hiện đại phù hợp vừa ở vừa kinh doanh homestay hoặc spa. Đường rộng 10,5m có vỉa hè 4m, khu dân cư sầm uất, cách bãi biển Mỹ Khê chỉ 3 phút đi bộ.',
 8900000000, 100.00, '124 Nguyễn Văn Thoại, Ngũ Hành Sơn', 4, 5, 'SALE', 2, 3, 2, 'APPROVED', 218),

(3, 'Cho thuê căn hộ 2PN tại Sơn Trà gần cầu Sông Hàn, đầy đủ tiện nghi',
 'Căn hộ mới bàn giao, trang bị đầy đủ máy lạnh inverter, máy giặt sấy, tivi 55 inch, ban công rộng đón gió biển. Tiện ích tòa nhà có hồ bơi, phòng gym miễn phí và bảo vệ 24/7.',
 14000000, 70.00, '88 Phạm Văn Đồng, Sơn Trà', 2, 2, 'RENT', 1, 2, 3, 'APPROVED', 95),

(4, 'Bán lô đất nền góc 2 mặt tiền khu đô thị ven sông Ngũ Hành Sơn',
 'Lô đất vuông vức, hạ tầng hoàn thiện điện âm nước máy, xung quanh nhiều biệt thự và trường quốc tế. Pháp lý sổ đỏ chính chủ trao tay ngay trong ngày, tiềm năng tăng giá cao.',
 4200000000, 120.00, 'Lô B2-15 Đường Minh Mạng', 0, 0, 'SALE', 3, 3, 2, 'APPROVED', 76),

(5, 'Bán căn hộ cao cấp Thảo Điền Quận 2 view sông Sài Gòn tuyệt đẹp',
 'Căn hộ góc 3 phòng ngủ thiết kế sang trọng theo phong cách châu Âu. Kết nối trực tiếp tuyến Metro số 1 chỉ 5 phút, gần các trường quốc tế BIS, ISHCMC và trung tâm thương mại Estella.',
 7600000000, 112.00, '159 Xa Lộ Hà Nội, Thảo Điền', 3, 2, 'SALE', 1, 9, 3, 'APPROVED', 305),

(6, 'Cho thuê biệt thự sân vườn hồ bơi riêng khu Phú Mỹ Hưng Quận 7',
 'Biệt thự đơn lập sân vườn rộng rãi nhiều cây xanh, có hồ bơi riêng và gara 2 ô tô. Khu an ninh khép kín, yên tĩnh, phù hợp gia đình chuyên gia nước ngoài sinh sống và làm việc lâu dài.',
 55000000, 280.00, 'Số 18 Đường Nội Khu Tân Phong', 4, 4, 'RENT', 4, 8, 2, 'APPROVED', 164),

(7, 'Cho thuê văn phòng hạng B mặt tiền Lê Lợi trung tâm Quận 1',
 'Sàn văn phòng trống suốt dễ chia vách ngăn theo nhu cầu doanh nghiệp. Hệ thống điều hòa trung tâm, 2 thang máy tốc độ cao, lễ tân chuyên nghiệp, hầm để xe máy và ô tô rộng rãi.',
 48000000, 150.00, '92 Lê Lợi, Bến Nghé', 0, 2, 'RENT', 5, 7, 3, 'APPROVED', 112),

(8, 'Bán căn hộ Landmark khu Vinhomes Bình Thạnh nội thất tối giản',
 'Căn hộ 1 phòng ngủ cộng thiết kế thông minh, tối ưu công năng sử dụng. Tiện ích nội khu chuẩn 5 sao với công viên ven sông 14ha, bệnh viện Vinmec, trung tâm mua sắm sầm uất.',
 4850000000, 56.00, '208 Nguyễn Hữu Cảnh, Phường 22', 1, 1, 'SALE', 1, 10, 2, 'APPROVED', 260),

(9, 'Bán nhà liền kề phân lô Dịch Vọng Cầu Giấy ô tô tránh đỗ cửa',
 'Nhà 5 tầng khung bê tông cốt thép chắc chắn, ngõ rộng 6m thông thoáng, cách công viên Cầu Giấy 200m. Gần nhiều trường học chất lượng cao và các tòa văn phòng lớn.',
 12500000000, 68.00, 'Ngõ 76 Duy Tân, Dịch Vọng', 4, 4, 'SALE', 2, 4, 3, 'APPROVED', 189),

(10, 'Cho thuê căn hộ dịch vụ view Hồ Tây ban công lớn phố Quảng An',
 'Không gian yên tĩnh bậc nhất Hà Nội, ban công ngắm toàn cảnh Hồ Tây. Giá thuê đã bao gồm dịch vụ dọn phòng 2 lần/tuần, internet tốc độ cao và nước sinh hoạt.',
 18000000, 65.00, '45 Xuân Diệu, Quảng An', 1, 1, 'RENT', 1, 5, 2, 'APPROVED', 131),

(11, 'Cho thuê phòng trọ khép kín mới xây gần khu đô thị Mộ Lao Hà Đông',
 'Phòng rộng rãi có gác lửng, điều hòa, nóng lạnh, kệ bếp nấu ăn và ban công phơi đồ riêng. Khóa vân tay an ninh, giờ giấc tự do, gần các trường đại học lớn.',
 4200000, 28.00, '22 Thanh Bình, Mộ Lao', 1, 1, 'RENT', 6, 6, 3, 'APPROVED', 84),

(12, 'Bán biệt thự song lập view công viên ven hồ trung tâm Hải Châu',
 'Biệt thự 3 tầng kiến trúc tân cổ điển, sân vườn trước sau thoáng đãng. Khu vực dân trí cao, an ninh tuyệt đối, thuận tiện di chuyển ra sân bay quốc tế Đà Nẵng chỉ 10 phút.',
 16800000000, 220.00, '12 Đảo Xanh, Hải Châu', 5, 5, 'SALE', 4, 1, 2, 'APPROVED', 197),

(13, 'Cho thuê mặt bằng kinh doanh góc 2 mặt tiền Cầu Giấy phù hợp showroom',
 'Mặt bằng tầng 1 và tầng 2 diện tích sử dụng lớn, vỉa hè rộng để được nhiều xe máy và ô tô. Hợp đồng thuê dài hạn 3-5 năm ổn định giá.',
 35000000, 110.00, '105 Trần Thái Tông, Dịch Vọng', 0, 2, 'RENT', 5, 4, 2, 'PENDING', 12),

(14, 'Bán đất nền thổ cư khu vực An Hải Bắc Sơn Trà gần sông Hàn',
 'Đất ở đô thị lâu dài, đường kiệt 5m ô tô vào tận nơi, thích hợp xây căn hộ mini cho thuê hoặc nhà ở gia đình. Cần bán gấp nên giá tốt hơn thị trường.',
 3150000000, 75.00, '31 Chính Hữu, An Hải Bắc', 0, 0, 'SALE', 3, 2, 3, 'HIDDEN', 27);

INSERT INTO property_images (property_id, image_url, is_cover) VALUES
(1, '/assets/images/sample-1.svg', 1),
(1, '/assets/images/sample-2.svg', 0),
(2, '/assets/images/sample-2.svg', 1),
(2, '/assets/images/sample-4.svg', 0),
(3, '/assets/images/sample-1.svg', 1),
(4, '/assets/images/sample-3.svg', 1),
(5, '/assets/images/sample-1.svg', 1),
(5, '/assets/images/sample-4.svg', 0),
(6, '/assets/images/sample-4.svg', 1),
(6, '/assets/images/sample-2.svg', 0),
(7, '/assets/images/sample-5.svg', 1),
(8, '/assets/images/sample-1.svg', 1),
(9, '/assets/images/sample-2.svg', 1),
(10, '/assets/images/sample-4.svg', 1),
(11, '/assets/images/sample-6.svg', 1),
(12, '/assets/images/sample-4.svg', 1),
(13, '/assets/images/sample-5.svg', 1),
(14, '/assets/images/sample-3.svg', 1);

INSERT INTO favorites (user_id, property_id) VALUES
(2, 5),
(2, 7),
(3, 1),
(3, 2);

INSERT INTO contacts (property_id, sender_name, sender_phone, sender_email, message) VALUES
(1, 'Lê Hoàng Nam', '0934567890', 'nam.le@example.com', 'Xin chào, tôi quan tâm căn hộ Bạch Đằng. Cuối tuần này tôi có thể hẹn xem nhà vào lúc 9h sáng được không?'),
(5, 'Phạm Quỳnh Anh', '0978112233', 'quynhanh@example.com', 'Cho mình hỏi căn hộ Thảo Điền đã bao gồm phí sang tên và thuế chưa ạ? Tôi muốn xem thực tế trong tuần.');
