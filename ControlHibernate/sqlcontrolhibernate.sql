/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET NAMES utf8 */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

CREATE DATABASE IF NOT EXISTS `controlhibernate` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `controlhibernate`;

CREATE TABLE IF NOT EXISTS `admin_users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password_plain` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `admin_users` (`id`, `username`, `password_plain`) VALUES
	(1, 'admin', 'ADMIN123');

CREATE TABLE IF NOT EXISTS `app_users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password_plain` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=42 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `app_users` (`id`, `username`, `password_plain`) VALUES
	(1, 'user01', 'Pass001'),
	(2, 'user02', 'Pass002'),
	(3, 'user03', 'Pass003'),
	(4, 'user04', 'Pass004'),
	(5, 'user05', 'Pass005'),
	(6, 'user06', 'Pass006'),
	(7, 'user07', 'Pass007'),
	(8, 'user08', 'Pass008'),
	(9, 'user09', 'Pass009'),
	(10, 'user10', 'Pass010'),
	(11, 'user11', 'Pass011'),
	(12, 'user12', 'Pass012'),
	(13, 'user13', 'Pass013'),
	(14, 'user14', 'Pass014'),
	(15, 'user15', 'Pass015'),
	(16, 'user16', 'Pass016'),
	(17, 'user17', 'Pass017'),
	(18, 'user18', 'Pass018'),
	(19, 'user19', 'Pass019'),
	(20, 'user20', 'Pass020'),
	(21, 'user21', 'Pass021'),
	(22, 'user22', 'Pass022'),
	(23, 'user23', 'Pass023'),
	(24, 'user24', 'Pass024'),
	(25, 'user25', 'Pass025'),
	(26, 'user26', 'Pass026'),
	(27, 'user27', 'Pass027'),
	(28, 'user28', 'Pass028'),
	(29, 'user29', 'Pass029'),
	(30, 'user30', 'Pass030'),
	(31, 'user31', 'Pass031'),
	(32, 'user32', 'Pass032'),
	(33, 'user33', 'Pass033'),
	(34, 'user34', 'Pass034'),
	(35, 'user35', 'Pass035'),
	(36, 'user36', 'Pass036'),
	(37, 'user37', 'Pass037'),
	(38, 'user38', 'Pass038'),
	(39, 'user39', 'Pass039'),
	(40, 'user40', 'Pass040'),
	(41, 'admin', 'admin123');

CREATE TABLE IF NOT EXISTS `time_entries` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `person` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `entry_type` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `date` date NOT NULL,
  `entry_time` time NOT NULL,
  `exit_time` time DEFAULT NULL,
  `weather` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `duration_minutes` bigint NOT NULL DEFAULT '0',
  `expected_entry_time` time DEFAULT '06:00:00',
  `expected_exit_time` time DEFAULT '14:00:00',
  PRIMARY KEY (`id`),
  KEY `idx_time_entries_person_date` (`person`,`date`),
  KEY `idx_time_entries_date` (`date`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `time_entries` (`id`, `person`, `entry_type`, `date`, `entry_time`, `exit_time`, `weather`, `duration_minutes`, `expected_entry_time`, `expected_exit_time`) VALUES
	(1, 'Pedro Carrero', 'Entrada', '2025-12-04', '16:32:00', NULL, 'Nublado (11,4°C)', 0, '06:00:00', '14:00:00'),
	(2, 'Pedro Zifre', 'Entrada', '2025-12-04', '16:00:00', NULL, 'Nublado (11,4°C)', 0, '06:00:00', '14:00:00'),
	(3, 'Pedro Zifre', 'Salida', '2025-12-04', '16:20:00', '16:20:00', 'Nublado (11,4°C)', 0, '06:00:00', '14:00:00'),
	(4, 'admin', 'Salida', '2025-12-04', '16:54:00', '18:00:00', 'Nublado (11,2°C)', 66, '06:00:00', '14:00:00'),
	(5, 'admin', 'Entrada', '2025-12-04', '16:54:00', NULL, 'Nublado (11,2°C)', 0, '06:00:00', '14:00:00'),
	(6, 'admin', 'Salida', '2025-12-05', '09:02:00', '09:10:00', 'Principalmente despejado (5,4°C)', 8, '06:00:00', '14:00:00'),
	(7, 'user01', 'Salida', '2025-12-05', '09:17:00', '09:17:00', 'Principalmente despejado (5,6°C)', 0, '06:00:00', '14:00:00'),
	(8, 'user01', 'Salida', '2025-12-05', '09:17:00', '12:35:00', 'Principalmente despejado (5,6°C)', 198, '06:00:00', '14:00:00'),
	(9, 'user05', 'Salida', '2025-12-05', '09:27:00', '09:27:00', 'Principalmente despejado (5,6°C)', 0, '06:00:00', '14:00:00'),
	(10, 'user05', 'Salida', '2025-12-05', '09:27:00', '09:27:00', 'Principalmente despejado (5,6°C)', 0, '06:00:00', '14:00:00'),
	(11, 'user02', 'Salida', '2025-12-05', '12:35:00', '12:35:00', 'Parcialmente nublado (9,9°C)', 0, '06:00:00', '14:00:00'),
	(12, 'user35', 'Salida', '2025-12-05', '12:39:00', '12:41:00', 'Parcialmente nublado (9,9°C)', 2, '06:00:00', '14:00:00');

CREATE TABLE IF NOT EXISTS `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `password` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `role` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `username` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_r43af9ap4edm43mmtq01oddj6` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=45 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `users` (`id`, `created_at`, `password`, `role`, `username`) VALUES
	(1, '2025-12-09 00:39:24.732962', 'ADMIN123', 'ADMIN', 'admin'),
	(2, '2025-12-09 00:39:24.774279', 'Pass001', 'USER', 'user01'),
	(3, '2025-12-09 00:39:24.787768', 'Pass002', 'USER', 'user02'),
	(4, '2025-12-09 00:39:24.799907', 'Pass003', 'USER', 'user03'),
	(6, '2025-12-09 00:39:24.826692', 'Pass005', 'USER', 'user05'),
	(7, '2025-12-09 00:39:24.846414', 'Pass006', 'USER', 'user06'),
	(8, '2025-12-09 00:39:24.860823', 'Pass007', 'USER', 'user07'),
	(9, '2025-12-09 00:39:24.874607', 'Pass008', 'USER', 'user08'),
	(10, '2025-12-09 00:39:24.887073', 'Pass009', 'USER', 'user09'),
	(11, '2025-12-09 00:39:24.898167', 'Pass010', 'USER', 'user10'),
	(12, '2025-12-09 00:39:24.910034', 'Pass011', 'USER', 'user11'),
	(13, '2025-12-09 00:39:24.922069', 'Pass012', 'USER', 'user12'),
	(14, '2025-12-09 00:39:24.934673', 'Pass013', 'USER', 'user13'),
	(15, '2025-12-09 00:39:24.946895', 'Pass014', 'USER', 'user14'),
	(16, '2025-12-09 00:39:24.960388', 'Pass015', 'USER', 'user15'),
	(17, '2025-12-09 00:39:24.975869', 'Pass016', 'USER', 'user16'),
	(18, '2025-12-09 00:39:25.000264', 'Pass017', 'USER', 'user17'),
	(19, '2025-12-09 00:39:25.028467', 'Pass018', 'USER', 'user18'),
	(20, '2025-12-09 00:39:25.053147', 'Pass019', 'USER', 'user19'),
	(21, '2025-12-09 00:39:25.069668', 'Pass020', 'USER', 'user20'),
	(22, '2025-12-09 00:39:25.087913', 'Pass021', 'USER', 'user21'),
	(23, '2025-12-09 00:39:25.100677', 'Pass022', 'USER', 'user22'),
	(24, '2025-12-09 00:39:25.112279', 'Pass023', 'USER', 'user23'),
	(25, '2025-12-09 00:39:25.123135', 'Pass024', 'USER', 'user24'),
	(26, '2025-12-09 00:39:25.136643', 'Pass025', 'USER', 'user25'),
	(27, '2025-12-09 00:39:25.153947', 'Pass026', 'USER', 'user26'),
	(28, '2025-12-09 00:39:25.165695', 'Pass027', 'USER', 'user27'),
	(29, '2025-12-09 00:39:25.178218', 'Pass028', 'USER', 'user28'),
	(30, '2025-12-09 00:39:25.191900', 'Pass029', 'USER', 'user29'),
	(31, '2025-12-09 00:39:25.204054', 'Pass030', 'USER', 'user30'),
	(32, '2025-12-09 00:39:25.216084', 'Pass031', 'USER', 'user31'),
	(33, '2025-12-09 00:39:25.229026', 'Pass032', 'USER', 'user32'),
	(34, '2025-12-09 00:39:25.240556', 'Pass033', 'USER', 'user33'),
	(35, '2025-12-09 00:39:25.250615', 'Pass034', 'USER', 'user34'),
	(36, '2025-12-09 00:39:25.262245', 'Pass035', 'USER', 'user35'),
	(37, '2025-12-09 00:39:25.273193', 'Pass036', 'USER', 'user36'),
	(38, '2025-12-09 00:39:25.284865', 'Pass037', 'USER', 'user37'),
	(39, '2025-12-09 00:39:25.296238', 'Pass038', 'USER', 'user38'),
	(40, '2025-12-09 00:39:25.307361', 'Pass039', 'USER', 'user39'),
	(41, '2025-12-09 00:39:25.319122', 'Pass040', 'USER', 'user40'),
	(42, '2025-12-09 00:40:53.363275', 'asa', 'ADMIN', 'user99'),
	(43, '2025-12-09 00:44:06.156171', 'Pass004', 'USER', 'user04'),
	(44, '2025-12-09 00:44:56.061473', 'haka', 'USER', 'user88');

/*!40103 SET TIME_ZONE=IFNULL(@OLD_TIME_ZONE, 'system') */;
/*!40101 SET SQL_MODE=IFNULL(@OLD_SQL_MODE, '') */;
/*!40014 SET FOREIGN_KEY_CHECKS=IFNULL(@OLD_FOREIGN_KEY_CHECKS, 1) */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40111 SET SQL_NOTES=IFNULL(@OLD_SQL_NOTES, 1) */;
