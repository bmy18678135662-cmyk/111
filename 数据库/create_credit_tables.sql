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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='非结构化文件表';

ALTER TABLE `credit_order` 
ADD COLUMN `borrower_id` BIGINT COMMENT '借款人ID（外键）' AFTER `order_no`,
ADD COLUMN `loan_amount` DECIMAL(12,2) COMMENT '贷款金额' AFTER `borrower_id`,
ADD COLUMN `loan_term` INT COMMENT '贷款期限（月）' AFTER `loan_amount`,
ADD COLUMN `interest_rate` DECIMAL(6,4) COMMENT '利率' AFTER `loan_term`,
ADD COLUMN `order_status` VARCHAR(20) COMMENT '订单状态' AFTER `status`,
ADD COLUMN `risk_score` INT COMMENT '风险评分' AFTER `order_status`,
ADD COLUMN `risk_level` VARCHAR(10) COMMENT '风险等级' AFTER `risk_score`,
ADD COLUMN `stage` VARCHAR(10) COMMENT '阶段（贷前/贷中/贷后）' AFTER `risk_level`;

ALTER TABLE `credit_order` ADD KEY `idx_borrower_id` (`borrower_id`);