CREATE TABLE IF NOT EXISTS `risk_record` (
  `record_id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_id` BIGINT COMMENT 'Order ID',
  `scene_type` VARCHAR(20) COMMENT 'Scene type',
  `risk_score` INT COMMENT 'Risk score 0-100',
  `risk_level` VARCHAR(10) COMMENT 'Risk level',
  `risk_detail` VARCHAR(1000) COMMENT 'Risk detail',
  `review_status` VARCHAR(20) COMMENT 'Review status',
  `reviewer_id` BIGINT COMMENT 'Reviewer ID',
  `review_opinion` TEXT COMMENT 'Review opinion',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`record_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `risk_record` (`order_id`, `scene_type`, `risk_score`, `risk_level`, `risk_detail`, `review_status`, `reviewer_id`, `review_opinion`) VALUES
(1, 'pre-loan', 75, 'low', '{\"credit\":90,\"income\":80,\"debt\":65,\"ability\":75}', 'approved', 2, 'Good credit, stable income'),
(2, 'pre-loan', 45, 'high', '{\"credit\":40,\"income\":50,\"debt\":85,\"ability\":35}', 'rejected', 2, 'Poor credit, high debt'),
(3, 'pre-loan', 78, 'low', '{\"credit\":88,\"income\":82,\"debt\":60,\"ability\":78}', 'approved', 2, 'Good credit'),
(4, 'pre-loan', 55, 'medium', '{\"credit\":60,\"income\":55,\"debt\":70,\"ability\":50}', 'pending', NULL, NULL);

CREATE TABLE IF NOT EXISTS `alert_record` (
  `alert_id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_id` BIGINT COMMENT 'Order ID',
  `alert_type` VARCHAR(20) COMMENT 'Alert type',
  `alert_level` VARCHAR(10) COMMENT 'Alert level',
  `trigger_condition` VARCHAR(200) COMMENT 'Trigger condition',
  `alert_status` VARCHAR(20) COMMENT 'Alert status',
  `handler_id` BIGINT COMMENT 'Handler ID',
  `handle_opinion` TEXT COMMENT 'Handle opinion',
  `trigger_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `handle_time` DATETIME,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`alert_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `alert_record` (`order_id`, `alert_type`, `alert_level`, `trigger_condition`, `alert_status`, `handler_id`, `handle_opinion`, `trigger_time`, `handle_time`) VALUES
(1, 'overdue', 'medium', 'Payment overdue more than 7 days', 'resolved', 2, 'Contacted user, confirmed payment', '2024-01-15 10:00:00', '2024-01-15 11:30:00'),
(2, 'score_drop', 'high', 'Risk score dropped more than 15 points', 'processing', 2, 'Verifying now', '2024-01-16 09:00:00', NULL),
(3, 'multi-loan', 'low', 'Multiple loan applications detected', 'triggered', NULL, NULL, '2024-01-17 14:00:00', NULL);

CREATE TABLE IF NOT EXISTS `credit_order` (
  `order_id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_no` VARCHAR(50) NOT NULL,
  `user_id` BIGINT NOT NULL,
  `order_type` VARCHAR(50) COMMENT 'Order type',
  `amount` DECIMAL(18,2) COMMENT 'Amount',
  `term` INT COMMENT 'Term in months',
  `status` VARCHAR(20) DEFAULT 'pending',
  `apply_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `approve_time` DATETIME,
  `approve_user_id` BIGINT,
  `remark` VARCHAR(500) COMMENT 'Remark',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`order_id`),
  UNIQUE KEY `uk_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `credit_order` (`order_no`, `user_id`, `order_type`, `amount`, `term`, `status`, `apply_time`, `approve_time`, `approve_user_id`) VALUES
('CR20240101001', 4, 'credit', 200000.00, 12, 'disbursed', '2024-01-10 09:00:00', '2024-01-15 10:30:00', 2),
('CR20240101002', 5, 'mortgage', 500000.00, 24, 'rejected', '2024-01-11 14:30:00', '2024-01-15 11:20:00', 2),
('CR20240101003', 4, 'credit', 150000.00, 6, 'disbursed', '2024-01-16 16:00:00', '2024-01-17 09:15:00', 2),
('CR20240101004', 5, 'guarantee', 300000.00, 18, 'pending', '2024-01-18 10:00:00', NULL, NULL),
('CR20240101005', 4, 'credit', 100000.00, 3, 'repaid', '2023-10-01 09:00:00', '2023-10-05 14:00:00', 2),
('CR20240101006', 5, 'credit', 80000.00, 12, 'writeoff_pending', '2024-01-19 11:00:00', NULL, NULL);

SELECT 'Tables and data initialized successfully!' as message;