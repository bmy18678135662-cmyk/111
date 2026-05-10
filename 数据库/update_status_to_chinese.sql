
-- 更新信贷订单的状态为中文
UPDATE `credit_order` SET `order_status` = CASE 
    WHEN `order_status` = 'pending' THEN '待风控'
    WHEN `order_status` = 'approved' THEN '已放款'
    WHEN `order_status` = 'rejected' THEN '已驳回'
    WHEN `order_status` = 'processing' THEN '风控中'
    WHEN `order_status` = 'writeoff_pending' THEN '核销待审'
    WHEN `order_status` = 'writeoff_approved' THEN '已核销'
    ELSE `order_status` 
END;

-- 更新信贷订单的阶段为中文
UPDATE `credit_order` SET `stage` = CASE 
    WHEN `stage` = 'pre' THEN '贷前'
    WHEN `stage` = 'middle' THEN '贷中'
    WHEN `stage` = 'post' THEN '贷后'
    ELSE `stage` 
END;

-- 更新风控记录的场景类型为中文
UPDATE `risk_record` SET `scene_type` = CASE 
    WHEN `scene_type` = 'pre-loan' THEN '贷前'
    WHEN `scene_type` = 'in-loan' THEN '贷中'
    WHEN `scene_type` = 'post-loan' THEN '贷后'
    ELSE `scene_type` 
END;

-- 更新风控记录的审核状态为中文
UPDATE `risk_record` SET `review_status` = CASE 
    WHEN `review_status` = 'pending' THEN '待审核'
    WHEN `review_status` = 'approved' THEN '已通过'
    WHEN `review_status` = 'rejected' THEN '已驳回'
    ELSE `review_status` 
END;

-- 更新预警记录的状态为中文
UPDATE `alert_record` SET `alert_status` = CASE 
    WHEN `alert_status` = 'triggered' THEN '已触发'
    WHEN `alert_status` = 'processing' THEN '处理中'
    WHEN `alert_status` = 'resolved' THEN '已解决'
    ELSE `alert_status` 
END;

-- 更新借款人信息为中文
UPDATE `borrower_info` SET `name` = CASE 
    WHEN `name` = 'Zhang Wei' THEN '张三'
    WHEN `name` = 'Li Si' THEN '李四'
    WHEN `name` = 'Wang Wu' THEN '王五'
    WHEN `name` = 'Zhao Liu' THEN '赵六'
    WHEN `name` = 'Qian Qi' THEN '钱七'
    ELSE `name` 
END;

UPDATE `borrower_info` SET `occupation` = CASE 
    WHEN `occupation` = 'Engineer' THEN '程序员'
    WHEN `occupation` = 'Manager' THEN '管理者'
    WHEN `occupation` = 'Teacher' THEN '教师'
    WHEN `occupation` = 'Doctor' THEN '医生'
    WHEN `occupation` = 'Business' THEN '个体经营'
    ELSE `occupation` 
END;

SELECT '状态码已全部更新为中文！' as message;
