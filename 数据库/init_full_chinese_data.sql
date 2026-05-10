
-- 删除旧表（如果存在）
DROP TABLE IF EXISTS `risk_record`;
DROP TABLE IF EXISTS `alert_record`;
DROP TABLE IF EXISTS `risk_material`;
DROP TABLE IF EXISTS `credit_order`;
DROP TABLE IF EXISTS `borrower_info`;

-- 创建借款人信息表
CREATE TABLE IF NOT EXISTS `borrower_info` (
  `borrower_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '借款人ID',
  `name` VARCHAR(50) NOT NULL COMMENT '姓名',
  `id_card` VARCHAR(18) COMMENT '身份证号（脱敏存储）',
  `phone` VARCHAR(20) COMMENT '联系方式',
  `annual_income` DECIMAL(12,2) COMMENT '年收入',
  `total_debt` DECIMAL(12,2) COMMENT '负债总额',
  `occupation` VARCHAR(50) COMMENT '职业类型',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`borrower_id`),
  UNIQUE KEY `uk_id_card` (`id_card`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='借款人信息表';

-- 创建信贷订单表
CREATE TABLE IF NOT EXISTS `credit_order` (
  `order_id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_no` VARCHAR(50) NOT NULL,
  `borrower_id` BIGINT COMMENT '借款人ID',
  `user_id` BIGINT NOT NULL,
  `loan_amount` DECIMAL(12,2) COMMENT '贷款金额',
  `loan_term` INT COMMENT '贷款期限（月）',
  `interest_rate` DECIMAL(6,4) COMMENT '利率',
  `order_status` VARCHAR(20) COMMENT '订单状态',
  `risk_score` INT COMMENT '风险评分',
  `risk_level` VARCHAR(10) COMMENT '风险等级',
  `stage` VARCHAR(10) COMMENT '阶段（贷前/贷中/贷后）',
  `apply_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `approve_time` DATETIME,
  `approve_user_id` BIGINT,
  `remark` VARCHAR(500) COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`order_id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_borrower_id` (`borrower_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='信贷订单表';

-- 创建风控记录表
CREATE TABLE IF NOT EXISTS `risk_record` (
  `record_id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_id` BIGINT COMMENT '订单ID',
  `scene_type` VARCHAR(20) COMMENT '场景类型（贷前/贷中/贷后）',
  `risk_score` INT COMMENT '风险评分 0-100',
  `risk_level` VARCHAR(10) COMMENT '风险等级（high/medium/low）',
  `risk_detail` VARCHAR(1000) COMMENT '风险详情',
  `review_status` VARCHAR(20) COMMENT '审核状态',
  `reviewer_id` BIGINT COMMENT '审核人ID',
  `review_opinion` TEXT COMMENT '审核意见',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`record_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='风控记录表';

-- 创建预警记录表
CREATE TABLE IF NOT EXISTS `alert_record` (
  `alert_id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_id` BIGINT COMMENT '订单ID',
  `alert_type` VARCHAR(20) COMMENT '预警类型',
  `alert_level` VARCHAR(10) COMMENT '预警等级',
  `trigger_condition` VARCHAR(200) COMMENT '触发条件',
  `alert_status` VARCHAR(20) COMMENT '预警状态',
  `handler_id` BIGINT COMMENT '处理人ID',
  `handle_opinion` TEXT COMMENT '处理意见',
  `trigger_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `handle_time` DATETIME,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`alert_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预警记录表';

-- 创建风控材料表
CREATE TABLE IF NOT EXISTS `risk_material` (
  `file_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '文件ID',
  `order_id` BIGINT COMMENT '关联订单ID',
  `file_type` VARCHAR(20) COMMENT '文件类型（PDF/图片/音频）',
  `file_path` VARCHAR(500) COMMENT '文件存储路径',
  `file_name` VARCHAR(200) COMMENT '原始文件名',
  `parse_status` VARCHAR(20) DEFAULT '待解析' COMMENT '解析状态（待解析/已解析/失败）',
  `parse_result` TEXT COMMENT '解析结果文本',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  PRIMARY KEY (`file_id`),
  KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='风控材料表';

-- 插入中文借款人信息
INSERT INTO `borrower_info` (`name`, `id_card`, `phone`, `annual_income`, `total_debt`, `occupation`) VALUES
('张三', '110101199001011234', '13800138001', 150000.00, 20000.00, '企业员工'),
('李四', '310101198805124321', '13900139002', 300000.00, 80000.00, '公务员'),
('王五', '440101199211205678', '13700137003', 80000.00, 10000.00, '个体经营'),
('赵六', '510101199503289012', '13600136004', 200000.00, 50000.00, '程序员'),
('钱七', '320101198709153456', '13500135005', 500000.00, 150000.00, '企业高管');

-- 插入中文信贷订单
INSERT INTO `credit_order` (`order_no`, `borrower_id`, `user_id`, `loan_amount`, `loan_term`, `interest_rate`, `order_status`, `risk_score`, `risk_level`, `stage`, `apply_time`) VALUES
('CR2024001', 1, 4, 50000.00, 12, 0.045, '待风控', 68, 'low', '贷前', '2024-01-10 09:00:00'),
('CR2024002', 2, 4, 30000.00, 24, 0.050, '已放款', 75, 'low', '贷中', '2024-01-11 14:30:00'),
('CR2024003', 3, 4, 100000.00, 36, 0.042, '待风控', 72, 'low', '贷前', '2024-01-16 16:00:00'),
('CR2024004', 4, 4, 80000.00, 18, 0.048, '已驳回', 45, 'high', '贷前', '2024-01-18 10:00:00'),
('CR2024005', 5, 4, 200000.00, 36, 0.055, '风控中', 55, 'medium', '贷前', '2024-01-20 11:30:00'),
('CR2024006', 1, 4, 150000.00, 12, 0.040, '核销待审', 60, 'medium', '贷后', '2024-02-05 09:15:00');

-- 插入中文风控记录
INSERT INTO `risk_record` (`order_id`, `scene_type`, `risk_score`, `risk_level`, `risk_detail`, `review_status`, `reviewer_id`, `review_opinion`) VALUES
(1, '贷前', 68, 'low', '{"credit":75,"income":70,"debt":60,"ability":68}', '待审核', NULL, NULL),
(2, '贷前', 75, 'low', '{"credit":90,"income":85,"debt":55,"ability":80}', '已通过', 2, '信用良好，收入稳定'),
(3, '贷前', 72, 'low', '{"credit":85,"income":78,"debt":62,"ability":75}', '待审核', NULL, NULL),
(4, '贷前', 45, 'high', '{"credit":40,"income":50,"debt":85,"ability":35}', '已驳回', 2, '信用较差，负债过高'),
(5, '贷前', 55, 'medium', '{"credit":60,"income":55,"debt":70,"ability":50}', '待审核', NULL, NULL),
(6, '贷后', 60, 'medium', '{"credit":65,"income":60,"debt":72,"ability":58}', '待审核', NULL, NULL);

-- 插入中文预警记录
INSERT INTO `alert_record` (`order_id`, `alert_type`, `alert_level`, `trigger_condition`, `alert_status`, `handler_id`, `handle_opinion`, `trigger_time`, `handle_time`) VALUES
(2, 'overdue', 'medium', '逾期超过7天', '处理中', 2, '正在联系用户', '2024-01-15 10:00:00', NULL),
(6, 'score_drop', 'high', '风险评分下降超过15分', '已触发', NULL, NULL, '2024-02-06 14:00:00', NULL);

-- 插入中文风控材料
INSERT INTO `risk_material` (`order_id`, `file_type`, `file_path`, `file_name`, `parse_status`, `parse_result`) VALUES
(1, 'PDF', '/files/id_card_1.pdf', '身份证正反面.pdf', '已解析', '身份证信息解析成功'),
(1, '图片', '/files/income_proof_1.jpg', '收入证明.jpg', '已解析', '月收入12500元'),
(2, 'PDF', '/files/id_card_2.pdf', '身份证.pdf', '已解析', '身份证信息解析成功'),
(3, '图片', '/files/bank_flow_3.jpg', '银行流水.jpg', '待解析', NULL),
(5, 'PDF', '/files/asset_proof_5.pdf', '资产证明.pdf', '已解析', '资产估值200万');

SELECT '所有表和中文数据初始化成功！' as message;
