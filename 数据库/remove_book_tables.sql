-- 信贷风控管理系统数据库迁移脚本
-- 删除图书管理相关表

-- 删除图书借阅相关表
DROP TABLE IF EXISTS `borrow`;
DROP TABLE IF EXISTS `book_info`;
DROP TABLE IF EXISTS `book_type`;

-- 验证删除结果
SELECT '图书相关表已删除' AS message;

-- 显示剩余表
SHOW TABLES;
