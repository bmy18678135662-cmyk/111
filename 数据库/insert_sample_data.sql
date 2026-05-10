INSERT INTO sys_config (config_name, config_key, config_value, remark) VALUES
('System Name', 'system.name', 'Book Management System', 'System display name'),
('System Version', 'system.version', '1.0.0', 'System version'),
('Page Size', 'system.page.size', '10', 'Default page size'),
('Login Timeout', 'system.login.timeout', '3600', 'Session timeout in seconds'),
('Max Upload Size', 'system.upload.maxSize', '10', 'Max upload size in MB');

INSERT INTO sys_oper_log (user_id, username, oper_module, oper_type, oper_content, oper_result, oper_time, oper_ip, cost_time) VALUES
(1, 'admin', 'User Management', 'Add', 'Add user: testuser', 'success', NOW(), '127.0.0.1', 125),
(1, 'admin', 'Role Management', 'Query', 'Query role list', 'success', NOW(), '127.0.0.1', 45),
(1, 'admin', 'Config Management', 'Update', 'Update config: system name', 'success', NOW(), '127.0.0.1', 89),
(1, 'admin', 'User Management', 'Delete', 'Delete user: testuser2', 'success', NOW(), '127.0.0.1', 67),
(13, 'zhao', 'Book Management', 'Query', 'Query book list', 'success', NOW(), '127.0.0.1', 34),
(1, 'admin', 'Role Management', 'Add', 'Add role: test role', 'success', NOW(), '127.0.0.1', 112),
(1, 'admin', 'Config Management', 'Query', 'Query config list', 'success', NOW(), '127.0.0.1', 23),
(15, 'user', 'Book Management', 'Borrow', 'Borrow book: Novel', 'success', NOW(), '127.0.0.1', 156);