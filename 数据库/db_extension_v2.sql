-- ============================================
-- 图书管理系统 - 扩展功能数据库脚本
-- ============================================

-- ============================================
-- 1. 用户信息表（user）- 扩展原有user表
-- ============================================
ALTER TABLE `user` 
ADD COLUMN IF NOT EXISTS `real_name` VARCHAR(50) COMMENT '真实姓名' AFTER `username`,
ADD COLUMN IF NOT EXISTS `phone` VARCHAR(20) COMMENT '手机号' AFTER `real_name`,
ADD COLUMN IF NOT EXISTS `email` VARCHAR(100) COMMENT '邮箱' AFTER `phone`,
ADD COLUMN IF NOT EXISTS `status` TINYINT DEFAULT 1 COMMENT '状态（1-启用 0-禁用）' AFTER `email`,
ADD COLUMN IF NOT EXISTS `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间' AFTER `status`,
ADD COLUMN IF NOT EXISTS `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间' AFTER `create_time`;

-- ============================================
-- 2. 角色信息表（sys_role）
-- ============================================
CREATE TABLE IF NOT EXISTS `sys_role` (
  `role_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
  `role_key` VARCHAR(50) NOT NULL COMMENT '角色标识',
  `status` TINYINT DEFAULT 1 COMMENT '状态（1-启用 0-禁用）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色信息表';

-- 初始化角色数据
INSERT IGNORE INTO `sys_role` (`role_id`, `role_name`, `role_key`) VALUES
(1, '管理员', 'admin'),
(2, '风控专员', 'risk'),
(3, '信贷业务员', 'credit'),
(4, '普通读者', 'reader');

-- ============================================
-- 3. 用户-角色关联表（sys_user_role）
-- ============================================
CREATE TABLE IF NOT EXISTS `sys_user_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- ============================================
-- 4. 菜单权限表（sys_menu）
-- ============================================
CREATE TABLE IF NOT EXISTS `sys_menu` (
  `menu_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `menu_name` VARCHAR(50) NOT NULL COMMENT '菜单名称',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父菜单ID',
  `path` VARCHAR(200) COMMENT '路由路径',
  `component` VARCHAR(200) COMMENT '前端组件路径',
  `menu_type` CHAR(1) COMMENT '菜单类型（M-目录 C-菜单 F-按钮）',
  `perms` VARCHAR(100) COMMENT '权限标识',
  `icon` VARCHAR(100) COMMENT '菜单图标',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT DEFAULT 1 COMMENT '状态（1-启用 0-禁用）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`menu_id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单权限表';

-- 初始化菜单数据
INSERT IGNORE INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `path`, `component`, `menu_type`, `perms`, `icon`, `sort_order`) VALUES
-- 一级菜单
(1, '首页', 0, '/dashboard', 'dashboard/index', 'C', NULL, 'el-icon-s-grid', 1),
(2, '图书管理', 0, '/bookmanage', NULL, 'M', NULL, 'el-icon-book', 2),
(3, '系统管理', 0, '/system', NULL, 'M', NULL, 'el-icon-setting', 3),
(4, '风控管理', 0, '/risk', NULL, 'M', NULL, 'el-icon-s-claim', 4),
(5, '数据报表', 0, '/report', NULL, 'M', NULL, 'el-icon-s-data', 5),
-- 图书管理子菜单
(6, '图书信息管理', 2, '/bookmanage/bookinfo', 'bookinfo/index', 'C', 'book:info:list', 'el-icon-notebook-1', 1),
(7, '图书类型管理', 2, '/bookmanage/booktype', 'booktype/index', 'C', 'book:type:list', 'el-icon-collection-tag', 2),
(8, '借阅信息管理', 2, '/bookmanage/borrow', 'borrow/index', 'C', 'book:borrow:list', 'el-icon-document', 3),
-- 系统管理子菜单
(9, '用户管理', 3, '/system/user', 'system/user/index', 'C', 'system:user:list', 'el-icon-user', 1),
(10, '角色管理', 3, '/system/role', 'system/role/index', 'C', 'system:role:list', 'el-icon-s-custom', 2),
(11, '菜单管理', 3, '/system/menu', 'system/menu/index', 'C', 'system:menu:list', 'el-icon-menu', 3),
(12, '参数配置', 3, '/system/config', 'system/config/index', 'C', 'system:config:list', 'el-icon-s-tools', 4),
(13, '操作日志', 3, '/system/log', 'system/log/index', 'C', 'system:log:list', 'el-icon-document-copy', 5),
-- 风控管理子菜单
(14, '风控评估', 4, '/risk/assessment', 'risk/assessment/index', 'C', 'risk:assessment:list', 'el-icon-s-marketing', 1),
(15, '预警管理', 4, '/risk/alert', 'risk/alert/index', 'C', 'risk:alert:list', 'el-icon-warning', 2),
-- 数据报表子菜单
(16, '业务报表', 5, '/report/business', 'report/business/index', 'C', 'report:business:view', 'el-icon-s-finance', 1),
(17, '风控报表', 5, '/report/risk', 'report/risk/index', 'C', 'report:risk:view', 'el-icon-s-data', 2),
(18, '数据大屏', 5, '/report/dashboard', 'report/dashboard/index', 'C', 'report:dashboard:view', 'el-icon-s-marketing', 3);

-- ============================================
-- 5. 角色-菜单关联表（sys_role_menu）
-- ============================================
CREATE TABLE IF NOT EXISTS `sys_role_menu` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `menu_id` BIGINT NOT NULL COMMENT '菜单ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_menu` (`role_id`, `menu_id`),
  KEY `idx_role_id` (`role_id`),
  KEY `idx_menu_id` (`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- ============================================
-- 6. 系统参数表（sys_config）
-- ============================================
CREATE TABLE IF NOT EXISTS `sys_config` (
  `config_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '参数ID',
  `config_name` VARCHAR(100) NOT NULL COMMENT '参数名称',
  `config_key` VARCHAR(100) NOT NULL COMMENT '参数键名',
  `config_value` VARCHAR(500) COMMENT '参数值',
  `remark` VARCHAR(500) COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`config_id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统参数表';

-- 初始化系统参数
INSERT IGNORE INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `remark`) VALUES
(1, '风控高风险线', 'risk.high.threshold', '50', '高风险评分阈值'),
(2, '风控低风险线', 'risk.low.threshold', '70', '低风险评分阈值'),
(3, '接口超时时间', 'api.timeout', '30000', '单位：毫秒'),
(4, '预警超时时限', 'alert.timeout', '48', '单位：小时'),
(5, '最大借阅天数', 'borrow.max.days', '30', '图书最长借阅天数'),
(6, '逾期罚款金额', 'borrow.overdue.fine', '0.5', '每天罚款金额：元'),
(7, '最大借阅数量', 'borrow.max.count', '5', '每人最多借阅图书数量');

-- ============================================
-- 7. 操作日志表（sys_oper_log）
-- ============================================
CREATE TABLE IF NOT EXISTS `sys_oper_log` (
  `log_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` BIGINT COMMENT '操作人ID',
  `username` VARCHAR(50) COMMENT '操作人用户名',
  `oper_module` VARCHAR(50) COMMENT '操作模块',
  `oper_type` VARCHAR(20) COMMENT '操作类型',
  `oper_content` TEXT COMMENT '操作内容描述',
  `oper_result` VARCHAR(10) COMMENT '操作结果',
  `oper_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  `oper_ip` VARCHAR(50) COMMENT '操作IP',
  `request_method` VARCHAR(10) COMMENT '请求方式',
  `request_url` VARCHAR(500) COMMENT '请求URL',
  `cost_time` INT COMMENT '耗时（毫秒）',
  PRIMARY KEY (`log_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_oper_time` (`oper_time`),
  KEY `idx_oper_module` (`oper_module`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ============================================
-- 8. 风控评估记录表（risk_record）
-- ============================================
CREATE TABLE IF NOT EXISTS `risk_record` (
  `record_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `risk_score` INT COMMENT '风险评分',
  `risk_level` VARCHAR(20) COMMENT '风险等级（高/中/低）',
  `assessment_items` TEXT COMMENT '评估项目（JSON格式）',
  `assessment_desc` TEXT COMMENT '评估说明',
  `assessor_id` BIGINT COMMENT '评估人ID',
  `assess_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '评估时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`record_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_assess_time` (`assess_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='风控评估记录表';

-- ============================================
-- 9. 预警信息表（alert_record）
-- ============================================
CREATE TABLE IF NOT EXISTS `alert_record` (
  `alert_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '预警ID',
  `user_id` BIGINT COMMENT '用户ID',
  `alert_type` VARCHAR(50) COMMENT '预警类型',
  `alert_title` VARCHAR(200) COMMENT '预警标题',
  `alert_content` TEXT COMMENT '预警内容',
  `alert_level` VARCHAR(20) COMMENT '预警等级（高/中/低）',
  `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态（PENDING-待处理 PROCESSING-处理中 RESOLVED-已解决）',
  `handle_user_id` BIGINT COMMENT '处理人ID',
  `handle_time` DATETIME COMMENT '处理时间',
  `handle_remark` TEXT COMMENT '处理备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`alert_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预警信息表';

-- ============================================
-- 10. 信贷订单表（credit_order）
-- ============================================
CREATE TABLE IF NOT EXISTS `credit_order` (
  `order_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` VARCHAR(50) NOT NULL COMMENT '订单编号',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `order_type` VARCHAR(50) COMMENT '订单类型',
  `amount` DECIMAL(18,2) COMMENT '金额',
  `term` INT COMMENT '期限（月）',
  `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态',
  `apply_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  `approve_time` DATETIME COMMENT '审批时间',
  `approve_user_id` BIGINT COMMENT '审批人ID',
  `remark` TEXT COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`order_id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_apply_time` (`apply_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='信贷订单表';
