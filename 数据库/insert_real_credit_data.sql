
-- 插入真实的借款人信息
INSERT INTO `borrower_info` (`name`, `id_card`, `phone`, `annual_income`, `total_debt`, `occupation`) VALUES
('张三', '110101199001011234', '13800138001', 150000.00, 20000.00, '企业员工'),
('李四', '310101198805124321', '13900139002', 300000.00, 80000.00, '公务员'),
('王五', '440101199211205678', '13700137003', 80000.00, 10000.00, '个体经营'),
('赵六', '510101199503289012', '13600136004', 200000.00, 50000.00, '程序员'),
('钱七', '320101198709153456', '13500135005', 500000.00, 150000.00, '企业高管');

-- 插入真实的信贷订单（使用新字段结构）
INSERT INTO `credit_order` (`order_no`, `borrower_id`, `user_id`, `loan_amount`, `loan_term`, `interest_rate`, `order_status`, `risk_score`, `risk_level`, `stage`, `apply_time`) VALUES
('CR20240101001', 1, 4, 200000.00, 12, 0.045, '已放款', 75, 'low', '贷中', '2024-01-10 09:00:00'),
('CR20240101002', 2, 4, 500000.00, 24, 0.050, '已驳回', 45, 'high', '贷前', '2024-01-11 14:30:00'),
('CR20240101003', 3, 4, 150000.00, 6, 0.042, '已放款', 78, 'low', '贷后', '2024-01-16 16:00:00'),
('CR20240101004', 4, 4, 300000.00, 18, 0.048, '待风控', 55, 'medium', '贷前', '2024-01-18 10:00:00'),
('CR20240101005', 5, 4, 1000000.00, 36, 0.055, '风控中', 62, 'medium', '贷前', '2024-01-20 11:30:00'),
('CR20240101006', 1, 4, 80000.00, 12, 0.040, '核销待审', 68, 'medium', '贷后', '2024-02-05 09:15:00');

-- 插入风控记录
INSERT INTO `risk_record` (`order_id`, `scene_type`, `risk_score`, `risk_level`, `risk_detail`, `review_status`, `reviewer_id`, `review_opinion`) VALUES
(1, '贷前', 75, 'low', '{"credit":90,"income":80,"debt":65,"ability":75}', 'approved', 2, '信用良好，收入稳定'),
(2, '贷前', 45, 'high', '{"credit":40,"income":50,"debt":85,"ability":35}', 'rejected', 2, '信用较差，负债过高'),
(3, '贷前', 78, 'low', '{"credit":88,"income":82,"debt":60,"ability":78}', 'approved', 2, '信用良好'),
(4, '贷前', 55, 'medium', '{"credit":60,"income":55,"debt":70,"ability":50}', 'pending', NULL, NULL),
(5, '贷前', 62, 'medium', '{"credit":65,"income":72,"debt":68,"ability":58}', 'pending', NULL, NULL),
(6, '贷后', 68, 'medium', '{"credit":70,"income":65,"debt":75,"ability":60}', 'pending', NULL, NULL);

-- 插入预警记录
INSERT INTO `alert_record` (`order_id`, `alert_type`, `alert_level`, `trigger_condition`, `alert_status`, `handler_id`, `handle_opinion`, `trigger_time`, `handle_time`) VALUES
(1, 'overdue', 'medium', '逾期超过7天', 'resolved', 2, '已联系用户，确认还款', '2024-01-15 10:00:00', '2024-01-15 11:30:00'),
(3, 'score_drop', 'high', '风险评分下降超过15分', 'processing', 2, '正在核实中', '2024-01-16 09:00:00', NULL),
(6, 'multi-loan', 'low', '检测到多笔贷款申请', 'triggered', NULL, NULL, '2024-02-06 14:00:00', NULL);

-- 插入风控材料（模拟文件）
INSERT INTO `risk_material` (`order_id`, `file_type`, `file_path`, `file_name`, `parse_status`, `parse_result`) VALUES
(1, 'PDF', '/files/id_card_1.pdf', '身份证正反面.pdf', '已解析', '身份证信息解析成功'),
(1, '图片', '/files/income_proof_1.jpg', '收入证明.jpg', '已解析', '月收入12500元'),
(2, 'PDF', '/files/id_card_2.pdf', '身份证.pdf', '已解析', '身份证信息解析成功'),
(3, '图片', '/files/bank_flow_3.jpg', '银行流水.jpg', '已解析', '近6个月流水良好'),
(4, 'PDF', '/files/asset_proof_4.pdf', '资产证明.pdf', '待解析', NULL);

SELECT '真实信贷数据插入成功！' as message;
