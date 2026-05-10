-- 删除读者角色迁移脚本
-- 将所有 role=0 的用户转换为管理员(role=1)或根据需要删除

-- 方案1: 将所有读者角色转换为管理员
UPDATE user SET role = 1 WHERE role = 0;

-- 方案2: 如果想删除读者用户，请使用以下语句（请先备份数据）
-- DELETE FROM user WHERE role = 0;

-- 更新表注释（如果需要）
ALTER TABLE user MODIFY COLUMN role TINYINT NOT NULL COMMENT '1-管理员，2-风控专员，3-信贷业务员';

SELECT '读者角色移除完成' AS message;
SELECT userId, username, role FROM user;