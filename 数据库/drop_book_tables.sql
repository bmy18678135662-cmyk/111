-- ============================================
-- 图书管理系统 - 删除图书管理相关表
-- ============================================

-- 注意：删除前请先备份数据！

-- 删除借阅表（注意：需要先删除借阅表，因为它有外键关联）
DROP TABLE IF EXISTS borrow;

-- 删除图书信息表
DROP TABLE IF EXISTS book_info;

-- 删除图书类型表
DROP TABLE IF EXISTS book_type;

-- ============================================
-- 如果需要删除新添加的扩展表（可选）
-- ============================================

-- -- 删除系统参数表
-- DROP TABLE IF EXISTS sys_config;

-- -- 删除操作日志表
-- DROP TABLE IF EXISTS sys_oper_log;

-- -- 删除角色菜单关联表
-- DROP TABLE IF EXISTS sys_role_menu;

-- -- 删除用户角色关联表
-- DROP TABLE IF EXISTS sys_user_role;

-- -- 删除菜单表
-- DROP TABLE IF EXISTS sys_menu;

-- -- 删除角色表
-- DROP TABLE IF EXISTS sys_role;

-- -- 删除风控评估记录
-- DROP TABLE IF EXISTS risk_record;

-- -- 删除预警记录表
-- DROP TABLE IF EXISTS alert_record;

-- -- 删除信贷订单表
-- DROP TABLE IF EXISTS credit_order;
