-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Apr 30, 2026 at 02:40 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `procuregov`
--

DELIMITER $$
--
-- Procedures
--
CREATE DEFINER=`root`@`localhost` PROCEDURE `auto_close_tenders` ()   BEGIN
    UPDATE tender 
    SET status = 'CLOSED' 
    WHERE status = 'OPEN' 
      AND submission_deadline < NOW();
END$$

DELIMITER ;

-- --------------------------------------------------------

--
-- Table structure for table `bid`
--

CREATE TABLE `bid` (
  `bid_id` int(11) NOT NULL,
  `tender_id` int(11) NOT NULL,
  `supplier_id` int(11) NOT NULL,
  `bid_amount` decimal(15,2) NOT NULL,
  `technical_compliance_statement` varchar(600) NOT NULL,
  `proposed_timeline_days` int(11) NOT NULL,
  `supporting_document_path` varchar(255) DEFAULT NULL,
  `submitted_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `is_winner` tinyint(1) DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `bid`
--

INSERT INTO `bid` (`bid_id`, `tender_id`, `supplier_id`, `bid_amount`, `technical_compliance_statement`, `proposed_timeline_days`, `supporting_document_path`, `submitted_at`, `is_winner`) VALUES
(1, 1, 3, 11250000.00, 'Fully compliant with all technical specifications. We have completed 3 similar road projects in the past 2 years.', 180, NULL, '2026-04-25 11:20:29', 0),
(2, 1, 4, 11875000.00, 'Technically compliant. Our methodology includes innovative drainage solutions.', 200, NULL, '2026-04-25 11:20:29', 0),
(3, 1, 5, 10800000.00, 'Complete compliance. We commit to using local labour and materials.', 165, NULL, '2026-04-25 11:20:29', 0),
(4, 2, 3, 42500000.00, 'Fully compliant with hospital construction standards. ISO 9001 certified.', 365, NULL, '2026-04-25 11:20:29', 0),
(5, 2, 4, 43800000.00, 'Technically compliant with all health facility requirements. Experienced in healthcare construction.', 380, NULL, '2026-04-25 11:20:29', 0),
(6, 2, 5, 44000000.00, 'Complete compliance. Specialized in hospital infrastructure projects.', 390, NULL, '2026-04-25 11:20:29', 0),
(7, 3, 3, 7950000.00, 'Comprehensive electrical upgrade solution with 10-year warranty.', 120, NULL, '2026-04-25 11:20:29', 0),
(8, 3, 4, 8200000.00, 'Advanced electrical systems with energy-efficient components.', 135, NULL, '2026-04-25 11:20:29', 0),
(9, 3, 5, 7650000.00, 'Cost-effective solution with modern smart grid integration.', 110, NULL, '2026-04-25 11:20:29', 0),
(10, 4, 3, 3050000.00, 'Complete plumbing renovation using high-quality materials.', 90, NULL, '2026-04-25 11:20:29', 0),
(11, 4, 4, 3180000.00, 'Modern plumbing systems with water conservation features.', 95, NULL, '2026-04-25 11:20:29', 0),
(12, 4, 5, 3120000.00, 'Efficient plumbing solutions with extended warranty.', 85, NULL, '2026-04-25 11:20:29', 0),
(13, 5, 3, 1720000.00, 'Professional cleaning services with eco-friendly products.', 365, NULL, '2026-04-25 11:20:29', 0),
(14, 5, 4, 1780000.00, 'Comprehensive cleaning solution with advanced equipment.', 365, NULL, '2026-04-25 11:20:29', 0),
(15, 5, 5, 1750000.00, 'Reliable cleaning services with trained staff.', 365, NULL, '2026-04-25 11:20:29', 0),
(16, 6, 3, 7200000.00, 'High-quality road maintenance equipment with full support.', 180, NULL, '2026-04-25 11:20:29', 0),
(17, 6, 4, 7350000.00, 'Advanced equipment with training and maintenance package.', 195, NULL, '2026-04-25 11:20:29', 0),
(18, 6, 5, 7125000.00, 'Cost-effective equipment with proven reliability.', 170, NULL, '2026-04-25 11:20:29', 0),
(19, 7, 3, 1980000.00, 'Complete security system installation with 24/7 monitoring support.', 90, NULL, '2026-04-25 11:20:29', 1),
(20, 7, 4, 2100000.00, 'Advanced security solutions with AI integration.', 85, NULL, '2026-04-25 11:20:29', 0),
(21, 7, 5, 2050000.00, 'Reliable security systems with 5-year warranty.', 95, NULL, '2026-04-25 11:20:29', 0),
(22, 9, 6, 26600000.00, 'Specialized in bridge construction with 20 years experience. All engineers are registered.', 420, NULL, '2026-04-25 11:20:53', 0),
(23, 9, 7, 27440000.00, 'Expert in large-scale infrastructure projects. ISO 9001 and ISO 14001 certified.', 450, NULL, '2026-04-25 11:20:53', 0),
(24, 9, 8, 25900000.00, 'Focused on bridge and road construction. Use advanced construction techniques.', 400, NULL, '2026-04-25 11:20:53', 0),
(25, 10, 7, 6175000.00, 'Certified solar installers with 15 years experience. All equipment SABS approved.', 120, NULL, '2026-04-25 11:20:53', 0),
(26, 10, 9, 6370000.00, 'Specialized in renewable energy projects. Provide 5-year warranty and maintenance.', 135, NULL, '2026-04-25 11:20:53', 0),
(27, 10, 10, 6050000.00, 'Expert in large-scale solar installations. Use premium quality panels.', 110, NULL, '2026-04-25 11:20:53', 0),
(28, 11, 8, 3990000.00, 'Specialized in pipeline construction with HDPE expertise. 10-year warranty.', 90, NULL, '2026-04-25 11:20:53', 0),
(29, 11, 9, 4284000.00, 'Expert in water infrastructure projects. Use modern trenchless technology.', 95, NULL, '2026-04-25 11:20:53', 0),
(30, 11, 10, 4116000.00, 'Comprehensive pipeline solutions with environmental considerations.', 85, NULL, '2026-04-25 11:20:53', 0),
(31, 12, 6, 8360000.00, 'High-quality equipment with full training package. 3-year warranty included.', 180, NULL, '2026-04-25 11:20:53', 0),
(32, 12, 7, 8800000.00, 'Advanced equipment with modern technology. Comprehensive maintenance plan.', 195, NULL, '2026-04-25 11:20:53', 0),
(33, 12, 9, 8448000.00, 'Cost-effective equipment with proven reliability. Extended warranty available.', 170, NULL, '2026-04-25 11:20:53', 0),
(34, 13, 8, 3325000.00, 'Premium office furniture with ergonomic design. 10-year warranty.', 60, NULL, '2026-04-25 11:20:53', 0),
(35, 13, 9, 3570000.00, 'Modern furniture solutions with space optimization. Installation included.', 75, NULL, '2026-04-25 11:20:53', 0),
(36, 13, 10, 3465000.00, 'Quality furniture with sustainable materials. Custom designs available.', 65, NULL, '2026-04-25 11:20:53', 0),
(37, 14, 7, 4940000.00, 'Certified generator installation with automatic transfer switches.', 90, NULL, '2026-04-25 11:20:53', 0),
(38, 14, 9, 5146000.00, 'Advanced generator systems with remote monitoring capabilities.', 105, NULL, '2026-04-25 11:20:53', 0),
(39, 14, 10, 4888000.00, 'Reliable power solutions with fuel efficiency optimization.', 85, NULL, '2026-04-25 11:20:53', 0),
(40, 15, 8, 2660000.00, 'Comprehensive maintenance services with 24/7 emergency support.', 1095, NULL, '2026-04-25 11:20:53', 0),
(41, 15, 9, 2800000.00, 'Professional maintenance with trained staff and modern equipment.', 1095, NULL, '2026-04-25 11:20:53', 0),
(42, 15, 10, 2744000.00, 'Efficient maintenance solutions with preventive maintenance program.', 1095, NULL, '2026-04-25 11:20:53', 0),
(43, 16, 6, 4275000.00, 'High-quality computers with 3-year warranty and technical support.', 90, NULL, '2026-04-25 11:20:53', 1),
(44, 16, 7, 4680000.00, 'Modern IT equipment with software licensing and training.', 105, NULL, '2026-04-25 11:20:53', 0),
(45, 16, 10, 4320000.00, 'Cost-effective solutions with proven reliability in educational settings.', 85, NULL, '2026-04-25 11:20:53', 0),
(46, 17, 7, 6460000.00, 'Energy-efficient LED lighting with smart control system.', 120, NULL, '2026-04-25 11:20:53', 0),
(47, 17, 9, 6800000.00, 'Advanced lighting solutions with remote monitoring capabilities.', 135, NULL, '2026-04-25 11:20:53', 1),
(48, 17, 10, 6328000.00, 'Reliable lighting systems with extended warranty and maintenance.', 110, NULL, '2026-04-25 11:20:53', 0),
(49, 20, 8, 1140000.00, 'Professional landscaping with native plants and water conservation.', 365, NULL, '2026-04-25 11:20:53', 0),
(50, 20, 9, 1260000.00, 'Comprehensive landscaping services with irrigation system design.', 365, NULL, '2026-04-25 11:20:53', 0),
(51, 20, 10, 1080000.00, 'Expert landscaping services with sustainable practices and maintenance.', 365, NULL, '2026-04-25 11:20:53', 1),
(52, 21, 6, 3610000.00, 'Quality roofing materials with 15-year warranty and leak protection.', 90, NULL, '2026-04-25 11:20:53', 1),
(53, 21, 7, 3990000.00, 'Advanced roofing solutions with energy-efficient materials.', 105, NULL, '2026-04-25 11:20:53', 0),
(54, 21, 8, 3800000.00, 'Professional roofing services with weather-resistant materials.', 95, NULL, '2026-04-25 11:20:53', 0);

-- --------------------------------------------------------

--
-- Table structure for table `bid_score`
--

CREATE TABLE `bid_score` (
  `score_id` int(11) NOT NULL,
  `bid_id` int(11) NOT NULL,
  `evaluator_id` int(11) NOT NULL,
  `price_score` decimal(10,2) DEFAULT NULL,
  `technical_score` decimal(10,2) DEFAULT NULL,
  `timeline_score` decimal(10,2) DEFAULT NULL,
  `weighted_total` decimal(10,2) DEFAULT NULL,
  `submitted_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `bid_score`
--

INSERT INTO `bid_score` (`score_id`, `bid_id`, `evaluator_id`, `price_score`, `technical_score`, `timeline_score`, `weighted_total`, `submitted_at`) VALUES
(1, 6, 3, 94.12, 88.00, 91.67, 91.67, '2026-04-25 11:20:29'),
(2, 7, 3, 91.46, 82.00, 81.48, 85.48, '2026-04-25 11:20:29'),
(3, 8, 3, 100.00, 90.00, 100.00, 97.00, '2026-04-25 11:20:29'),
(4, 6, 4, 94.12, 85.00, 91.67, 90.67, '2026-04-25 11:20:29'),
(5, 7, 4, 91.46, 80.00, 81.48, 84.48, '2026-04-25 11:20:29'),
(6, 8, 4, 100.00, 88.00, 100.00, 96.20, '2026-04-25 11:20:29'),
(7, 9, 3, 93.44, 85.00, 94.44, 90.78, '2026-04-25 11:20:29'),
(8, 10, 3, 89.62, 82.00, 89.47, 87.21, '2026-04-25 11:20:29'),
(9, 11, 3, 96.15, 88.00, 100.00, 94.15, '2026-04-25 11:20:29'),
(10, 9, 4, 93.44, 87.00, 94.44, 91.78, '2026-04-25 11:20:29'),
(11, 10, 4, 89.62, 80.00, 89.47, 86.21, '2026-04-25 11:20:29'),
(12, 11, 4, 96.15, 90.00, 100.00, 95.15, '2026-04-25 11:20:29'),
(13, 12, 3, 94.44, 85.00, 100.00, 92.22, '2026-04-25 11:20:29'),
(14, 13, 3, 91.01, 82.00, 100.00, 89.51, '2026-04-25 11:20:29'),
(15, 14, 3, 92.86, 88.00, 100.00, 91.86, '2026-04-25 11:20:29'),
(16, 12, 4, 94.44, 87.00, 100.00, 93.22, '2026-04-25 11:20:29'),
(17, 15, 3, 93.06, 85.00, 94.44, 90.61, '2026-04-25 11:20:29'),
(18, 16, 3, 91.84, 82.00, 87.18, 87.34, '2026-04-25 11:20:29'),
(19, 17, 3, 100.00, 90.00, 100.00, 96.50, '2026-04-25 11:20:29'),
(20, 15, 4, 93.06, 87.00, 94.44, 91.61, '2026-04-25 11:20:29'),
(21, 16, 4, 91.84, 80.00, 87.18, 86.34, '2026-04-25 11:20:29'),
(22, 17, 4, 100.00, 88.00, 100.00, 95.50, '2026-04-25 11:20:29'),
(23, 18, 3, 100.00, 92.00, 94.44, 95.56, '2026-04-25 11:20:29'),
(24, 19, 3, 94.29, 85.00, 89.47, 89.64, '2026-04-25 11:20:29'),
(25, 20, 3, 96.59, 82.00, 100.00, 92.05, '2026-04-25 11:20:29'),
(26, 18, 4, 100.00, 90.00, 94.44, 94.44, '2026-04-25 11:20:29'),
(27, 19, 4, 94.29, 83.00, 89.47, 88.64, '2026-04-25 11:20:29'),
(28, 20, 4, 96.59, 80.00, 100.00, 91.05, '2026-04-25 11:20:29'),
(29, 21, 5, 94.44, 85.00, 94.44, 91.22, '2026-04-25 11:20:53'),
(30, 22, 5, 90.00, 82.00, 85.71, 86.14, '2026-04-25 11:20:53'),
(31, 23, 5, 95.24, 88.00, 100.00, 94.10, '2026-04-25 11:20:53'),
(32, 21, 6, 94.44, 87.00, 94.44, 91.94, '2026-04-25 11:20:53'),
(33, 22, 6, 90.00, 80.00, 85.71, 85.14, '2026-04-25 11:20:53'),
(34, 23, 6, 95.24, 90.00, 100.00, 95.10, '2026-04-25 11:20:53'),
(35, 24, 5, 93.75, 85.00, 87.50, 88.75, '2026-04-25 11:20:53'),
(36, 25, 5, 87.50, 82.00, 75.00, 81.75, '2026-04-25 11:20:53'),
(37, 26, 5, 91.67, 88.00, 92.31, 90.65, '2026-04-25 11:20:53'),
(38, 24, 6, 93.75, 87.00, 87.50, 89.75, '2026-04-25 11:20:53'),
(39, 25, 6, 87.50, 80.00, 75.00, 80.75, '2026-04-25 11:20:53'),
(40, 26, 6, 91.67, 90.00, 92.31, 91.65, '2026-04-25 11:20:53'),
(41, 27, 5, 94.12, 85.00, 94.44, 91.19, '2026-04-25 11:20:53'),
(42, 28, 5, 90.57, 82.00, 85.71, 86.14, '2026-04-25 11:20:53'),
(43, 29, 5, 100.00, 88.00, 100.00, 96.00, '2026-04-25 11:20:53'),
(44, 27, 6, 94.12, 87.00, 94.44, 91.69, '2026-04-25 11:20:53'),
(45, 30, 5, 95.00, 85.00, 100.00, 92.50, '2026-04-25 11:20:53'),
(46, 31, 5, 90.00, 82.00, 100.00, 89.80, '2026-04-25 11:20:53'),
(47, 32, 5, 92.50, 88.00, 100.00, 93.00, '2026-04-25 11:20:53'),
(48, 33, 5, 93.33, 85.00, 94.44, 90.78, '2026-04-25 11:20:53'),
(49, 34, 5, 85.71, 82.00, 85.71, 84.43, '2026-04-25 11:20:53'),
(50, 35, 5, 97.67, 90.00, 100.00, 95.67, '2026-04-25 11:20:53'),
(51, 33, 6, 93.33, 87.00, 94.44, 91.56, '2026-04-25 11:20:53'),
(52, 34, 6, 85.71, 80.00, 85.71, 83.43, '2026-04-25 11:20:53'),
(53, 35, 6, 97.67, 88.00, 100.00, 94.67, '2026-04-25 11:20:53'),
(54, 36, 5, 92.06, 85.00, 88.89, 88.61, '2026-04-25 11:20:54'),
(55, 37, 5, 88.24, 82.00, 80.00, 83.29, '2026-04-25 11:20:54'),
(56, 38, 5, 100.00, 90.00, 100.00, 96.50, '2026-04-25 11:20:54'),
(57, 36, 6, 92.06, 87.00, 88.89, 89.39, '2026-04-25 11:20:54'),
(58, 37, 6, 88.24, 80.00, 80.00, 82.29, '2026-04-25 11:20:54'),
(59, 38, 6, 100.00, 88.00, 100.00, 95.50, '2026-04-25 11:20:54'),
(60, 39, 5, 87.50, 85.00, 100.00, 90.00, '2026-04-25 11:20:54'),
(61, 40, 5, 80.00, 82.00, 100.00, 86.30, '2026-04-25 11:20:54'),
(62, 41, 5, 100.00, 90.00, 100.00, 96.50, '2026-04-25 11:20:54'),
(63, 39, 6, 87.50, 87.00, 100.00, 91.00, '2026-04-25 11:20:54'),
(64, 40, 6, 80.00, 80.00, 100.00, 85.30, '2026-04-25 11:20:54'),
(65, 41, 6, 100.00, 88.00, 100.00, 95.50, '2026-04-25 11:20:54'),
(66, 42, 5, 94.18, 85.00, 94.44, 91.27, '2026-04-25 11:20:54'),
(67, 43, 5, 86.72, 82.00, 85.71, 84.86, '2026-04-25 11:20:54'),
(68, 44, 5, 90.53, 88.00, 100.00, 92.21, '2026-04-25 11:20:54'),
(69, 42, 6, 94.18, 87.00, 94.44, 91.89, '2026-04-25 11:20:54'),
(70, 43, 6, 86.72, 80.00, 85.71, 83.86, '2026-04-25 11:20:54'),
(71, 44, 6, 90.53, 90.00, 100.00, 93.21, '2026-04-25 11:20:54');

-- --------------------------------------------------------

--
-- Stand-in structure for view `ranked_bids_view`
-- (See below for the actual view)
--
CREATE TABLE `ranked_bids_view` (
`bid_id` int(11)
,`tender_id` int(11)
,`supplier_id` int(11)
,`supplier_name` varchar(100)
,`registration_number` varchar(50)
,`bid_amount` decimal(15,2)
,`proposed_timeline_days` int(11)
,`final_score` decimal(14,6)
,`rank_position` bigint(21)
);

-- --------------------------------------------------------

--
-- Table structure for table `tender`
--

CREATE TABLE `tender` (
  `tender_id` int(11) NOT NULL,
  `reference_number` varchar(20) NOT NULL,
  `title` varchar(200) NOT NULL,
  `category` enum('Construction','Roads','Electrical','Plumbing','General Services') NOT NULL,
  `description` text NOT NULL,
  `estimated_value` decimal(15,2) NOT NULL,
  `submission_deadline` datetime NOT NULL,
  `notice_file_path` varchar(255) NOT NULL,
  `status` enum('DRAFT','OPEN','CLOSED','UNDER_EVALUATION','EVALUATED','AWARDED') DEFAULT 'DRAFT',
  `award_justification` text DEFAULT NULL,
  `awarded_to_supplier_id` int(11) DEFAULT NULL,
  `awarded_value` decimal(15,2) DEFAULT NULL,
  `awarded_date` datetime DEFAULT NULL,
  `created_by_officer_id` int(11) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `tender`
--

INSERT INTO `tender` (`tender_id`, `reference_number`, `title`, `category`, `description`, `estimated_value`, `submission_deadline`, `notice_file_path`, `status`, `award_justification`, `awarded_to_supplier_id`, `awarded_value`, `awarded_date`, `created_by_officer_id`, `created_at`, `updated_at`) VALUES
(1, 'MPW-2026-0001', 'Rehabilitation of Maseru-Mafeteng Road (Phase 2)', 'Roads', 'Full rehabilitation of 45km stretch including drainage systems and road markings.', 12500000.00, '2026-12-15 14:00:00', '/uploads/tenders/MPW-2026-0001_notice.pdf', 'OPEN', NULL, NULL, NULL, NULL, 1, '2026-04-25 11:20:29', '2026-04-25 11:20:29'),
(2, 'MPW-2026-0002', 'Construction of Butha-Buthe District Hospital', 'Construction', 'New 150-bed district hospital with outpatient department and staff quarters.', 45000000.00, '2026-12-20 11:00:00', '/uploads/tenders/MPW-2026-0002_notice.pdf', 'OPEN', NULL, NULL, NULL, NULL, 2, '2026-04-25 11:20:29', '2026-04-25 11:20:29'),
(3, 'MPW-2026-0003', 'Electrical Infrastructure Upgrade - Maseru Central', 'Electrical', 'Complete electrical system upgrade for government facilities in Maseru central business district.', 8500000.00, '2026-04-10 17:00:00', '/uploads/tenders/MPW-2026-0003_notice.pdf', 'CLOSED', NULL, NULL, NULL, NULL, 1, '2026-04-25 11:20:29', '2026-04-25 11:20:29'),
(4, 'MPW-2026-0004', 'Plumbing Systems Renovation - Government Offices', 'Plumbing', 'Renovation of plumbing systems for 5 government office buildings.', 3200000.00, '2026-04-08 16:00:00', '/uploads/tenders/MPW-2026-0004_notice.pdf', 'CLOSED', NULL, NULL, NULL, NULL, 2, '2026-04-25 11:20:29', '2026-04-25 11:20:29'),
(5, 'MPW-2026-0005', 'General Services - Office Cleaning Contract', 'General Services', '3-year office cleaning and maintenance contract for government buildings.', 1800000.00, '2026-04-05 15:00:00', '/uploads/tenders/MPW-2026-0005_notice.pdf', 'UNDER_EVALUATION', NULL, NULL, NULL, NULL, 1, '2026-04-25 11:20:29', '2026-04-25 11:20:29'),
(6, 'MPW-2026-0006', 'Road Maintenance Equipment Procurement', 'Roads', 'Procurement of road maintenance equipment including graders, rollers, and trucks.', 7500000.00, '2026-03-25 14:00:00', '/uploads/tenders/MPW-2026-0006_notice.pdf', 'EVALUATED', NULL, NULL, NULL, NULL, 2, '2026-04-25 11:20:29', '2026-04-25 11:20:29'),
(7, 'MPW-2026-0008', 'IT Infrastructure Modernization', 'General Services', 'Complete IT infrastructure upgrade including servers, networking, and cloud migration.', 5500000.00, '2026-12-25 17:00:00', '/uploads/tenders/MPW-2026-0008_notice.pdf', 'DRAFT', NULL, NULL, NULL, NULL, 2, '2026-04-25 11:20:29', '2026-04-25 11:20:29'),
(8, 'MPW-2026-0007', 'Security System Installation', 'General Services', 'Installation of comprehensive security systems for 10 government facilities.', 2200000.00, '2026-03-15 12:00:00', '/uploads/tenders/MPW-2026-0007_notice.pdf', 'AWARDED', 'Most competitive pricing with excellent technical compliance and proven track record.', 3, 1980000.00, '2026-04-01 10:30:00', 1, '2026-04-25 11:20:29', '2026-04-25 11:20:29'),
(9, 'MPW-2026-0009', 'Bridge Construction - Notwane River', 'Construction', 'Design and construction of 120m bridge over Notwane River with approach roads.', 28000000.00, '2026-12-28 16:00:00', '/uploads/tenders/MPW-2026-0009_notice.pdf', 'OPEN', NULL, NULL, NULL, NULL, 3, '2026-04-25 11:20:53', '2026-04-25 11:20:53'),
(10, 'MPW-2026-0010', 'Solar Panel Installation - Government Schools', 'Electrical', 'Installation of solar systems for 25 government schools including battery storage.', 6500000.00, '2026-12-30 14:00:00', '/uploads/tenders/MPW-2026-0010_notice.pdf', 'OPEN', NULL, NULL, NULL, NULL, 4, '2026-04-25 11:20:53', '2026-04-25 11:20:53'),
(11, 'MPW-2026-0011', 'Water Pipeline Replacement - Mahikeng', 'Plumbing', 'Replacement of 15km aging water pipeline with modern HDPE piping.', 4200000.00, '2027-01-05 12:00:00', '/uploads/tenders/MPW-2026-0011_notice.pdf', 'OPEN', NULL, NULL, NULL, NULL, 3, '2026-04-25 11:20:53', '2026-04-25 11:20:53'),
(12, 'MPW-2026-0012', 'Road Maintenance Equipment - Northern Region', 'Roads', 'Procurement of road maintenance equipment for northern region depots.', 8800000.00, '2026-04-12 17:00:00', '/uploads/tenders/MPW-2026-0012_notice.pdf', 'CLOSED', NULL, NULL, NULL, NULL, 4, '2026-04-25 11:20:53', '2026-04-25 11:20:53'),
(13, 'MPW-2026-0013', 'Office Furniture Procurement - Ministry HQ', 'General Services', 'Supply and installation of office furniture for ministry headquarters renovation.', 3500000.00, '2026-04-11 15:00:00', '/uploads/tenders/MPW-2026-0013_notice.pdf', 'CLOSED', NULL, NULL, NULL, NULL, 3, '2026-04-25 11:20:53', '2026-04-25 11:20:53'),
(14, 'MPW-2026-0014', 'Generator Installation - Rural Clinics', 'Electrical', 'Installation of backup generators for 15 rural health clinics.', 5200000.00, '2026-04-06 16:00:00', '/uploads/tenders/MPW-2026-0014_notice.pdf', 'UNDER_EVALUATION', NULL, NULL, NULL, NULL, 4, '2026-04-25 11:20:53', '2026-04-25 11:20:53'),
(15, 'MPW-2026-0015', 'Building Maintenance Services - Government Complex', 'General Services', '3-year building maintenance contract for government complex.', 2800000.00, '2026-04-07 14:00:00', '/uploads/tenders/MPW-2026-0015_notice.pdf', 'UNDER_EVALUATION', NULL, NULL, NULL, NULL, 3, '2026-04-25 11:20:53', '2026-04-25 11:20:53'),
(16, 'MPW-2026-0016', 'IT Equipment Procurement - Schools', 'General Services', 'Procurement of computers and IT equipment for 20 primary schools.', 4500000.00, '2026-03-28 16:00:00', '/uploads/tenders/MPW-2026-0016_notice.pdf', 'AWARDED', 'tehbv', 6, 4275000.00, '2026-04-25 13:23:53', 4, '2026-04-25 11:20:53', '2026-04-25 11:23:53'),
(17, 'MPW-2026-0017', 'Street Lighting Upgrade - Gaborone', 'Electrical', 'Upgrade of street lighting system in Gaborone central business district.', 6800000.00, '2026-03-30 17:00:00', '/uploads/tenders/MPW-2026-0017_notice.pdf', 'AWARDED', 'meet all the requirements', 9, 6800000.00, '2026-04-25 13:31:26', 3, '2026-04-25 11:20:53', '2026-04-25 11:31:26'),
(18, 'MPW-2026-0018', 'Fleet Vehicle Procurement - Ministry Transport', 'General Services', 'Procurement of 20 vehicles for ministry transport department.', 15000000.00, '2027-01-10 16:00:00', '/uploads/tenders/MPW-2026-0018_notice.pdf', 'DRAFT', NULL, NULL, NULL, NULL, 4, '2026-04-25 11:20:53', '2026-04-25 11:20:53'),
(19, 'MPW-2026-0019', 'Sports Facility Construction - Village Complex', 'Construction', 'Construction of multi-purpose sports facility in village complex.', 12000000.00, '2027-01-15 14:00:00', '/uploads/tenders/MPW-2026-0019_notice.pdf', 'DRAFT', NULL, NULL, NULL, NULL, 3, '2026-04-25 11:20:53', '2026-04-25 11:20:53'),
(20, 'MPW-2026-0020', 'Landscaping Services - Government Gardens', 'General Services', 'Landscaping and maintenance services for government gardens.', 1200000.00, '2026-03-10 12:00:00', '/uploads/tenders/MPW-2026-0020_notice.pdf', 'AWARDED', 'Competitive pricing with proven expertise in government landscaping projects.', 8, 1080000.00, '2026-03-28 11:00:00', 4, '2026-04-25 11:20:53', '2026-04-25 11:20:53'),
(21, 'MPW-2026-0021', 'Roofing Repair - Government Buildings', 'Construction', 'Roofing repair and replacement for 8 government buildings.', 3800000.00, '2026-03-08 15:00:00', '/uploads/tenders/MPW-2026-0021_notice.pdf', 'AWARDED', 'Best value proposition with excellent technical specifications and warranty.', 6, 3420000.00, '2026-03-25 14:30:00', 3, '2026-04-25 11:20:53', '2026-04-25 11:20:53');

-- --------------------------------------------------------

--
-- Table structure for table `user`
--

CREATE TABLE `user` (
  `user_id` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password_hash` varchar(64) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `role` enum('SUPPLIER','PROCUREMENT_OFFICER','EVALUATION_COMMITTEE') NOT NULL,
  `registration_number` varchar(50) DEFAULT NULL,
  `physical_address` varchar(255) DEFAULT NULL,
  `contact_number` varchar(20) DEFAULT NULL,
  `is_locked` tinyint(1) DEFAULT 0,
  `failed_login_attempts` int(11) DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `user`
--

INSERT INTO `user` (`user_id`, `username`, `password_hash`, `full_name`, `email`, `role`, `registration_number`, `physical_address`, `contact_number`, `is_locked`, `failed_login_attempts`, `created_at`) VALUES
(1, 'mpheko.mokhosi', 'a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3', 'Mpheko Mokhosi', 'mpheko@publicworks.gov.ls', 'PROCUREMENT_OFFICER', NULL, NULL, NULL, 0, 0, '2026-04-25 11:20:29'),
(2, 'lineo.tlali', 'a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3', 'Lineo Tlali', 'lineo@publicworks.gov.ls', 'PROCUREMENT_OFFICER', NULL, NULL, NULL, 0, 0, '2026-04-25 11:20:29'),
(3, 'thabo.masilo', 'a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3', 'Thabo Masilo', 'thabo@publicworks.gov.ls', 'EVALUATION_COMMITTEE', NULL, NULL, NULL, 0, 0, '2026-04-25 11:20:29'),
(4, 'marethabile.sekoati', 'a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3', 'Marethabile Sekoati', 'marethabile@publicworks.gov.ls', 'EVALUATION_COMMITTEE', NULL, NULL, NULL, 0, 0, '2026-04-25 11:20:29'),
(5, 'khomong_construction', 'a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3', 'Khomong Construction (Pty) Ltd', 'info@khomong.co.ls', 'SUPPLIER', 'REG-2024-001', '123 Industrial Road, Maseru', '+266 5888 1234', 0, 0, '2026-04-25 11:20:29'),
(6, 'maluti_supplies', 'a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3', 'Maluti General Supplies', 'relebohile.mopa@bothouniversity.com', 'SUPPLIER', 'REG-2024-002', '45 Kingsway, Maseru', '+266 5888 5678', 0, 0, '2026-04-25 11:20:29'),
(7, 'lesotho_earthworks', 'a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3', 'Lesotho Earthworks (Pty) Ltd', 'releboohilemopa@gmail.com', 'SUPPLIER', 'REG-2024-003', '78 Airport Road, Mazenod', '+266 5888 9012', 0, 0, '2026-04-25 11:20:29'),
(8, 'botswana_construction', 'a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3', 'Botswana Construction Ltd', 'tenders@botswanaconstructions.co.bw', 'SUPPLIER', 'REG-2024-004', 'Mogoditshane Industrial Area, Gaborone', '+267 312 3456', 0, 0, '2026-04-25 11:20:53'),
(9, 'gaborone_electrical', 'a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3', 'Gaborone Electrical Solutions', 'info@gaboroneelectrical.co.bw', 'SUPPLIER', 'REG-2024-005', 'Broadhurst Industrial, Gaborone', '+267 312 7890', 0, 0, '2026-04-25 11:20:53'),
(10, 'northern_plumbing', 'a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3', 'Northern Plumbing Services', 'contact@northernplumbing.co.bw', 'SUPPLIER', 'REG-2024-006', 'Francistown Business Park, Francistown', '+267 467 1234', 0, 0, '2026-04-25 11:20:53'),
(11, 'maun_earthworks', 'a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3', 'Maun Earthworks Ltd', 'projects@maunearthworks.co.bw', 'SUPPLIER', 'REG-2024-007', 'Maun Airport Road, Maun', '+267 467 5678', 0, 0, '2026-04-25 11:20:53'),
(12, 'central_supplies', 'a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3', 'Central General Supplies', 'orders@centralsupplies.co.bw', 'SUPPLIER', 'REG-2024-008', 'Kgale Hill, Gaborone', '+267 312 9012', 0, 0, '2026-04-25 11:20:53'),
(13, 'kabo.molefhe', 'a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3', 'Kabo Molefhe', 'kabo.molefhe@publicworks.gov.bw', 'PROCUREMENT_OFFICER', NULL, NULL, NULL, 0, 0, '2026-04-25 11:20:53'),
(14, 'neo.mogotsi', 'a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3', 'Neo Mogotsi', 'neo.mogotsi@publicworks.gov.bw', 'PROCUREMENT_OFFICER', NULL, NULL, NULL, 0, 0, '2026-04-25 11:20:53'),
(15, 'tumelo.ramosweu', 'a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3', 'Tumelo Ramosweu', 'tumelo.ramosweu@publicworks.gov.bw', 'EVALUATION_COMMITTEE', NULL, NULL, NULL, 0, 0, '2026-04-25 11:20:53'),
(16, 'lebogang.mokgosi', 'a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3', 'Lebogang Mokgosi', 'lebogang.mokgosi@publicworks.gov.bw', 'EVALUATION_COMMITTEE', NULL, NULL, NULL, 0, 0, '2026-04-25 11:20:53');

-- --------------------------------------------------------

--
-- Structure for view `ranked_bids_view`
--
DROP TABLE IF EXISTS `ranked_bids_view`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `ranked_bids_view`  AS SELECT `b`.`bid_id` AS `bid_id`, `b`.`tender_id` AS `tender_id`, `b`.`supplier_id` AS `supplier_id`, `u`.`full_name` AS `supplier_name`, `u`.`registration_number` AS `registration_number`, `b`.`bid_amount` AS `bid_amount`, `b`.`proposed_timeline_days` AS `proposed_timeline_days`, avg(`bs`.`weighted_total`) AS `final_score`, rank() over ( partition by `b`.`tender_id` order by avg(`bs`.`weighted_total`) desc) AS `rank_position` FROM ((`bid` `b` join `user` `u` on(`b`.`supplier_id` = `u`.`user_id`)) join `bid_score` `bs` on(`b`.`bid_id` = `bs`.`bid_id`)) GROUP BY `b`.`bid_id` ;

--
-- Indexes for dumped tables
--

--
-- Indexes for table `bid`
--
ALTER TABLE `bid`
  ADD PRIMARY KEY (`bid_id`),
  ADD UNIQUE KEY `unique_bid_per_tender` (`tender_id`,`supplier_id`),
  ADD KEY `idx_tender` (`tender_id`),
  ADD KEY `idx_supplier` (`supplier_id`);

--
-- Indexes for table `bid_score`
--
ALTER TABLE `bid_score`
  ADD PRIMARY KEY (`score_id`),
  ADD UNIQUE KEY `unique_evaluator_score` (`bid_id`,`evaluator_id`),
  ADD KEY `idx_bid` (`bid_id`),
  ADD KEY `idx_evaluator` (`evaluator_id`);

--
-- Indexes for table `tender`
--
ALTER TABLE `tender`
  ADD PRIMARY KEY (`tender_id`),
  ADD UNIQUE KEY `reference_number` (`reference_number`),
  ADD KEY `created_by_officer_id` (`created_by_officer_id`),
  ADD KEY `awarded_to_supplier_id` (`awarded_to_supplier_id`),
  ADD KEY `idx_status` (`status`),
  ADD KEY `idx_reference` (`reference_number`),
  ADD KEY `idx_deadline` (`submission_deadline`),
  ADD KEY `idx_category` (`category`);

--
-- Indexes for table `user`
--
ALTER TABLE `user`
  ADD PRIMARY KEY (`user_id`),
  ADD UNIQUE KEY `username` (`username`),
  ADD UNIQUE KEY `email` (`email`),
  ADD UNIQUE KEY `registration_number` (`registration_number`),
  ADD KEY `idx_role` (`role`),
  ADD KEY `idx_email` (`email`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `bid`
--
ALTER TABLE `bid`
  MODIFY `bid_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=55;

--
-- AUTO_INCREMENT for table `bid_score`
--
ALTER TABLE `bid_score`
  MODIFY `score_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=72;

--
-- AUTO_INCREMENT for table `tender`
--
ALTER TABLE `tender`
  MODIFY `tender_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=22;

--
-- AUTO_INCREMENT for table `user`
--
ALTER TABLE `user`
  MODIFY `user_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=17;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `bid`
--
ALTER TABLE `bid`
  ADD CONSTRAINT `bid_ibfk_1` FOREIGN KEY (`tender_id`) REFERENCES `tender` (`tender_id`) ON DELETE CASCADE,
  ADD CONSTRAINT `bid_ibfk_2` FOREIGN KEY (`supplier_id`) REFERENCES `user` (`user_id`);

--
-- Constraints for table `bid_score`
--
ALTER TABLE `bid_score`
  ADD CONSTRAINT `bid_score_ibfk_1` FOREIGN KEY (`bid_id`) REFERENCES `bid` (`bid_id`) ON DELETE CASCADE,
  ADD CONSTRAINT `bid_score_ibfk_2` FOREIGN KEY (`evaluator_id`) REFERENCES `user` (`user_id`);

--
-- Constraints for table `tender`
--
ALTER TABLE `tender`
  ADD CONSTRAINT `tender_ibfk_1` FOREIGN KEY (`created_by_officer_id`) REFERENCES `user` (`user_id`),
  ADD CONSTRAINT `tender_ibfk_2` FOREIGN KEY (`awarded_to_supplier_id`) REFERENCES `user` (`user_id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
