-- 信贷风控管理系统数据库迁移脚本
-- 删除图书管理相关表

-- 1. 将所有读者角色(role=0)的用户转换为管理员(role=1)
UPDATE user SET role = 1 WHERE role = 0;

-- 2. 删除图书相关表
DROP TABLE IF EXISTS `borrow`;
DROP TABLE IF EXISTS `book_info`;
DROP TABLE IF EXISTS `book_type`;

-- 3. 验证结果
SELECT '迁移完成' AS message;

-- 显示剩余表
SHOW TABLES;

-- 显示用户角色分布
SELECT user_id, username, role FROM user;
