-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Máy chủ: 127.0.0.1
-- Thời gian đã tạo: Th12 11, 2026 lúc 12:28 PM
-- Phiên bản máy phục vụ: 10.4.32-MariaDB
-- Phiên bản PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Cơ sở dữ liệu: `nhadat_db`
--
CREATE DATABASE IF NOT EXISTS `nhadat_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `nhadat_db`;

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `categories`
--

DROP TABLE IF EXISTS `categories`;
CREATE TABLE `categories` (
  `id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `categories`
--

INSERT INTO `categories` (`id`, `name`) VALUES
(4, 'Biệt thự'),
(1, 'Căn hộ chung cư'),
(3, 'Đất nền'),
(2, 'Nhà phố / Nhà riêng'),
(6, 'Phòng trọ'),
(5, 'Văn phòng / Mặt bằng');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `contacts`
--

DROP TABLE IF EXISTS `contacts`;
CREATE TABLE `contacts` (
  `id` int(11) NOT NULL,
  `property_id` int(11) NOT NULL,
  `sender_name` varchar(100) NOT NULL,
  `sender_phone` varchar(20) NOT NULL,
  `sender_email` varchar(100) NOT NULL,
  `message` text NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `contacts`
--

INSERT INTO `contacts` (`id`, `property_id`, `sender_name`, `sender_phone`, `sender_email`, `message`, `created_at`) VALUES
(1, 1, 'Lê Hoàng Nam', '0934567890', 'nam.le@example.com', 'Xin chào, tôi quan tâm căn hộ Bạch Đằng. Cuối tuần này tôi có thể hẹn xem nhà vào lúc 9h sáng được không?', '2026-11-29 10:09:13'),
(2, 5, 'Phạm Quỳnh Anh', '0978112233', 'quynhanh@example.com', 'Cho mình hỏi căn hộ Thảo Điền đã bao gồm phí sang tên và thuế chưa ạ? Tôi muốn xem thực tế trong tuần.', '2026-11-29 10:09:13');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `favorites`
--

DROP TABLE IF EXISTS `favorites`;
CREATE TABLE `favorites` (
  `user_id` int(11) NOT NULL,
  `property_id` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `favorites`
--

INSERT INTO `favorites` (`user_id`, `property_id`) VALUES
(2, 5),
(2, 7),
(3, 1),
(3, 2);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `locations`
--

DROP TABLE IF EXISTS `locations`;
CREATE TABLE `locations` (
  `id` int(11) NOT NULL,
  `city` varchar(100) NOT NULL,
  `district` varchar(100) NOT NULL,
  `ward` varchar(100) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `locations`
--

INSERT INTO `locations` (`id`, `city`, `district`, `ward`) VALUES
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

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `properties`
--

DROP TABLE IF EXISTS `properties`;
CREATE TABLE `properties` (
  `id` int(11) NOT NULL,
  `title` varchar(200) NOT NULL,
  `description` text NOT NULL,
  `price` decimal(15,0) NOT NULL,
  `area` decimal(10,2) NOT NULL,
  `address` varchar(255) NOT NULL,
  `bedrooms` int(11) NOT NULL DEFAULT 0,
  `bathrooms` int(11) NOT NULL DEFAULT 0,
  `type` enum('SALE','RENT') NOT NULL,
  `category_id` int(11) NOT NULL,
  `location_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `status` enum('PENDING','APPROVED','HIDDEN') NOT NULL DEFAULT 'PENDING',
  `views` int(11) NOT NULL DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `properties`
--

INSERT INTO `properties` (`id`, `title`, `description`, `price`, `area`, `address`, `bedrooms`, `bathrooms`, `type`, `category_id`, `location_id`, `user_id`, `status`, `views`, `created_at`, `updated_at`) VALUES
(1, 'Bán căn hộ view sông Hàn trung tâm Hải Châu full nội thất cao cấp', 'Căn hộ tầng trung hướng Đông Nam thoáng mát quanh năm, nhìn trực diện sông Hàn và cầu Rồng. Nội thất gỗ tự nhiên nhập khẩu, bếp từ Bosch, khóa từ thông minh. Sổ hồng lâu dài, hỗ trợ vay ngân hàng đến 70%.', 3450000000, 82.50, '36 Bạch Đằng, Hải Châu', 2, 2, 'SALE', 1, 1, 2, 'APPROVED', 142, '2026-11-29 10:09:13', '2026-11-29 10:09:13'),
(2, 'Nhà phố 4 tầng mặt tiền đường Nguyễn Văn Thoại cách biển Mỹ Khê 300m', 'Nhà xây mới kiên cố 4 tầng 1 tum, thiết kế hiện đại phù hợp vừa ở vừa kinh doanh homestay hoặc spa. Đường rộng 10,5m có vỉa hè 4m, khu dân cư sầm uất, cách bãi biển Mỹ Khê chỉ 3 phút đi bộ.', 8900000000, 100.00, '124 Nguyễn Văn Thoại, Ngũ Hành Sơn', 4, 5, 'SALE', 2, 3, 2, 'APPROVED', 220, '2026-11-29 10:09:13', '2026-12-11 11:16:41'),
(3, 'Cho thuê căn hộ 2PN tại Sơn Trà gần cầu Sông Hàn, đầy đủ tiện nghi', 'Căn hộ mới bàn giao, trang bị đầy đủ máy lạnh inverter, máy giặt sấy, tivi 55 inch, ban công rộng đón gió biển. Tiện ích tòa nhà có hồ bơi, phòng gym miễn phí và bảo vệ 24/7.', 14000000, 70.00, '88 Phạm Văn Đồng, Sơn Trà', 2, 2, 'RENT', 1, 2, 3, 'APPROVED', 96, '2026-11-29 10:09:13', '2026-12-11 10:54:47'),
(4, 'Bán lô đất nền góc 2 mặt tiền khu đô thị ven sông Ngũ Hành Sơn', 'Lô đất vuông vức, hạ tầng hoàn thiện điện âm nước máy, xung quanh nhiều biệt thự và trường quốc tế. Pháp lý sổ đỏ chính chủ trao tay ngay trong ngày, tiềm năng tăng giá cao.', 4200000000, 120.00, 'Lô B2-15 Đường Minh Mạng', 0, 0, 'SALE', 3, 3, 2, 'APPROVED', 77, '2026-11-29 10:09:13', '2026-12-11 10:58:29'),
(5, 'Bán căn hộ cao cấp Thảo Điền Quận 2 view sông Sài Gòn tuyệt đẹp', 'Căn hộ góc 3 phòng ngủ thiết kế sang trọng theo phong cách châu Âu. Kết nối trực tiếp tuyến Metro số 1 chỉ 5 phút, gần các trường quốc tế BIS, ISHCMC và trung tâm thương mại Estella.', 7600000000, 112.00, '159 Xa Lộ Hà Nội, Thảo Điền', 3, 2, 'SALE', 1, 9, 3, 'APPROVED', 305, '2026-11-29 10:09:13', '2026-11-29 10:09:13'),
(6, 'Cho thuê biệt thự sân vườn hồ bơi riêng khu Phú Mỹ Hưng Quận 7', 'Biệt thự đơn lập sân vườn rộng rãi nhiều cây xanh, có hồ bơi riêng và gara 2 ô tô. Khu an ninh khép kín, yên tĩnh, phù hợp gia đình chuyên gia nước ngoài sinh sống và làm việc lâu dài.', 55000000, 280.00, 'Số 18 Đường Nội Khu Tân Phong', 4, 4, 'RENT', 4, 8, 2, 'APPROVED', 164, '2026-11-29 10:09:13', '2026-11-29 10:09:13'),
(7, 'Cho thuê văn phòng hạng B mặt tiền Lê Lợi trung tâm Quận 1', 'Sàn văn phòng trống suốt dễ chia vách ngăn theo nhu cầu doanh nghiệp. Hệ thống điều hòa trung tâm, 2 thang máy tốc độ cao, lễ tân chuyên nghiệp, hầm để xe máy và ô tô rộng rãi.', 48000000, 150.00, '92 Lê Lợi, Bến Nghé', 0, 2, 'RENT', 5, 7, 3, 'APPROVED', 112, '2026-11-29 10:09:13', '2026-11-29 10:09:13'),
(8, 'Bán căn hộ Landmark khu Vinhomes Bình Thạnh nội thất tối giản', 'Căn hộ 1 phòng ngủ cộng thiết kế thông minh, tối ưu công năng sử dụng. Tiện ích nội khu chuẩn 5 sao với công viên ven sông 14ha, bệnh viện Vinmec, trung tâm mua sắm sầm uất.', 4850000000, 56.00, '208 Nguyễn Hữu Cảnh, Phường 22', 1, 1, 'SALE', 1, 10, 2, 'APPROVED', 261, '2026-11-29 10:09:13', '2026-12-11 11:02:02'),
(9, 'Bán nhà liền kề phân lô Dịch Vọng Cầu Giấy ô tô tránh đỗ cửa', 'Nhà 5 tầng khung bê tông cốt thép chắc chắn, ngõ rộng 6m thông thoáng, cách công viên Cầu Giấy 200m. Gần nhiều trường học chất lượng cao và các tòa văn phòng lớn.', 12500000000, 68.00, 'Ngõ 76 Duy Tân, Dịch Vọng', 4, 4, 'SALE', 2, 4, 3, 'APPROVED', 189, '2026-11-29 10:09:13', '2026-11-29 10:09:13'),
(10, 'Cho thuê căn hộ dịch vụ view Hồ Tây ban công lớn phố Quảng An', 'Không gian yên tĩnh bậc nhất Hà Nội, ban công ngắm toàn cảnh Hồ Tây. Giá thuê đã bao gồm dịch vụ dọn phòng 2 lần/tuần, internet tốc độ cao và nước sinh hoạt.', 18000000, 65.00, '45 Xuân Diệu, Quảng An', 1, 1, 'RENT', 1, 5, 2, 'APPROVED', 133, '2026-11-29 10:09:13', '2026-12-11 11:01:59'),
(11, 'Cho thuê phòng trọ khép kín mới xây gần khu đô thị Mộ Lao Hà Đông', 'Phòng rộng rãi có gác lửng, điều hòa, nóng lạnh, kệ bếp nấu ăn và ban công phơi đồ riêng. Khóa vân tay an ninh, giờ giấc tự do, gần các trường đại học lớn.', 4200000, 28.00, '22 Thanh Bình, Mộ Lao', 1, 1, 'RENT', 6, 6, 3, 'APPROVED', 86, '2026-11-29 10:09:13', '2026-12-11 10:59:23'),
(12, 'Bán biệt thự song lập view công viên ven hồ trung tâm Hải Châu', 'Biệt thự 3 tầng kiến trúc tân cổ điển, sân vườn trước sau thoáng đãng. Khu vực dân trí cao, an ninh tuyệt đối, thuận tiện di chuyển ra sân bay quốc tế Đà Nẵng chỉ 10 phút.', 16800000000, 220.00, '12 Đảo Xanh, Hải Châu', 5, 5, 'SALE', 4, 1, 2, 'HIDDEN', 197, '2026-11-29 10:09:13', '2026-12-11 11:22:18'),
(13, 'Cho thuê mặt bằng kinh doanh góc 2 mặt tiền Cầu Giấy phù hợp showroom', 'Mặt bằng tầng 1 và tầng 2 diện tích sử dụng lớn, vỉa hè rộng để được nhiều xe máy và ô tô. Hợp đồng thuê dài hạn 3-5 năm ổn định giá.', 35000000, 110.00, '105 Trần Thái Tông, Dịch Vọng', 0, 2, 'RENT', 5, 4, 2, 'APPROVED', 14, '2026-11-29 10:09:13', '2026-12-11 11:15:23'),
(14, 'Bán đất nền thổ cư khu vực An Hải Bắc Sơn Trà gần sông Hàn', 'Đất ở đô thị lâu dài, đường kiệt 5m ô tô vào tận nơi, thích hợp xây căn hộ mini cho thuê hoặc nhà ở gia đình. Cần bán gấp nên giá tốt hơn thị trường.', 3150000000, 75.00, '31 Chính Hữu, An Hải Bắc', 0, 0, 'SALE', 3, 2, 3, 'HIDDEN', 32, '2026-11-29 10:09:13', '2026-12-11 11:22:00');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `property_images`
--

DROP TABLE IF EXISTS `property_images`;
CREATE TABLE `property_images` (
  `id` int(11) NOT NULL,
  `property_id` int(11) NOT NULL,
  `image_url` varchar(255) NOT NULL,
  `is_cover` tinyint(1) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `property_images`
--

INSERT INTO `property_images` (`id`, `property_id`, `image_url`, `is_cover`) VALUES
(1, 1, '/assets/images/img-1.jpg', 1),
(2, 1, '/assets/images/img-2.jpg', 0),
(3, 2, '/assets/images/img-3.jpg', 1),
(4, 2, '/assets/images/img-4.jpg', 0),
(5, 3, '/assets/images/img-5.jpg', 1),
(6, 4, '/assets/images/img-6.jpg', 1),
(7, 5, '/assets/images/img-7.jpg', 1),
(8, 5, '/assets/images/img-8.jpg', 0),
(9, 6, '/assets/images/img-9.jpg', 1),
(10, 6, '/assets/images/img-10.jpg', 0),
(11, 7, '/assets/images/img-11.jpg', 1),
(12, 8, '/assets/images/img-12.jpg', 1),
(13, 9, '/assets/images/img-13.jpg', 1),
(14, 10, '/assets/images/img-14.jpg', 1),
(15, 11, '/assets/images/img-15.jpg', 1),
(16, 12, '/assets/images/img-16.jpg', 1),
(17, 13, '/assets/images/img-17.jpg', 1),
(18, 14, '/assets/images/img-18.jpg', 1),
(19, 1, '/assets/images/img-1.jpg', 1),
(20, 1, '/assets/images/img-2.jpg', 0),
(21, 2, '/assets/images/img-3.jpg', 1),
(22, 2, '/assets/images/img-4.jpg', 0),
(23, 3, '/assets/images/img-5.jpg', 1),
(24, 4, '/assets/images/img-6.jpg', 1),
(25, 5, '/assets/images/img-7.jpg', 1),
(26, 5, '/assets/images/img-8.jpg', 0),
(27, 6, '/assets/images/img-9.jpg', 1),
(28, 6, '/assets/images/img-10.jpg', 0),
(29, 7, '/assets/images/img-11.jpg', 1),
(30, 8, '/assets/images/img-12.jpg', 1),
(31, 9, '/assets/images/img-13.jpg', 1),
(32, 10, '/assets/images/img-14.jpg', 1),
(33, 11, '/assets/images/img-15.jpg', 1),
(34, 12, '/assets/images/img-16.jpg', 1),
(35, 13, '/assets/images/img-17.jpg', 1),
(36, 14, '/assets/images/img-18.jpg', 1);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `users`
--

DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password_hash` varchar(100) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `phone` varchar(20) NOT NULL,
  `role` enum('USER','ADMIN') NOT NULL DEFAULT 'USER',
  `status` enum('ACTIVE','LOCKED') NOT NULL DEFAULT 'ACTIVE',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `users`
--

INSERT INTO `users` (`id`, `username`, `password_hash`, `full_name`, `email`, `phone`, `role`, `status`, `created_at`) VALUES
(1, 'admin', '$2a$12$GjeE1LZclkVwP7NlKtpkh.G21hKYZV5Lm8slm2uWT/SWNCfAPLjOC', 'Quản Trị Viên', 'admin@nhadat.vn', '0901234567', 'ADMIN', 'ACTIVE', '2026-11-29 10:09:12'),
(2, 'user1', '$2a$12$.Y2o.8ZkLYaRplH82e6UmOidfDCUt.CY.Pjxzq5y/1S1QVk0vHayS', 'Nguyễn Minh Tuấn', 'tuan.nguyen@nhadat.vn', '0912345678', 'USER', 'ACTIVE', '2026-11-29 10:09:12'),
(3, 'user2', '$2a$12$ZfSJ2S/s5olbawZuQ1/GQOYGIbjeQq1fIVKV2MU6spsdnXYf1N4pW', 'Trần Thị Thu Hà', 'ha.tran@nhadat.vn', '0987654321', 'USER', 'ACTIVE', '2026-11-29 10:09:12');

--
-- Chỉ mục cho các bảng đã đổ
--

--
-- Chỉ mục cho bảng `categories`
--
ALTER TABLE `categories`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `name` (`name`);

--
-- Chỉ mục cho bảng `contacts`
--
ALTER TABLE `contacts`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_contacts_property` (`property_id`),
  ADD KEY `idx_contacts_created` (`created_at`);

--
-- Chỉ mục cho bảng `favorites`
--
ALTER TABLE `favorites`
  ADD PRIMARY KEY (`user_id`,`property_id`),
  ADD KEY `fk_favorites_property` (`property_id`);

--
-- Chỉ mục cho bảng `locations`
--
ALTER TABLE `locations`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_locations_city_district` (`city`,`district`);

--
-- Chỉ mục cho bảng `properties`
--
ALTER TABLE `properties`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_properties_status_type` (`status`,`type`),
  ADD KEY `idx_properties_price` (`price`),
  ADD KEY `idx_properties_area` (`area`),
  ADD KEY `idx_properties_bedrooms` (`bedrooms`),
  ADD KEY `idx_properties_created` (`created_at`),
  ADD KEY `idx_properties_views` (`views`),
  ADD KEY `idx_properties_category` (`category_id`),
  ADD KEY `idx_properties_location` (`location_id`),
  ADD KEY `idx_properties_user` (`user_id`);

--
-- Chỉ mục cho bảng `property_images`
--
ALTER TABLE `property_images`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_images_property_cover` (`property_id`,`is_cover`);

--
-- Chỉ mục cho bảng `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`),
  ADD UNIQUE KEY `email` (`email`),
  ADD KEY `idx_users_role_status` (`role`,`status`);

--
-- AUTO_INCREMENT cho các bảng đã đổ
--

--
-- AUTO_INCREMENT cho bảng `categories`
--
ALTER TABLE `categories`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT cho bảng `contacts`
--
ALTER TABLE `contacts`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT cho bảng `locations`
--
ALTER TABLE `locations`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT cho bảng `properties`
--
ALTER TABLE `properties`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=15;

--
-- AUTO_INCREMENT cho bảng `property_images`
--
ALTER TABLE `property_images`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=37;

--
-- AUTO_INCREMENT cho bảng `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- Các ràng buộc cho các bảng đã đổ
--

--
-- Các ràng buộc cho bảng `contacts`
--
ALTER TABLE `contacts`
  ADD CONSTRAINT `fk_contacts_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`id`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Các ràng buộc cho bảng `favorites`
--
ALTER TABLE `favorites`
  ADD CONSTRAINT `fk_favorites_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_favorites_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Các ràng buộc cho bảng `properties`
--
ALTER TABLE `properties`
  ADD CONSTRAINT `fk_properties_category` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_properties_location` FOREIGN KEY (`location_id`) REFERENCES `locations` (`id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_properties_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Các ràng buộc cho bảng `property_images`
--
ALTER TABLE `property_images`
  ADD CONSTRAINT `fk_images_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`id`) ON DELETE CASCADE ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
