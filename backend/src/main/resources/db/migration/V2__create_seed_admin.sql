-- 仅以 hash 写入初始平台管理员；部署后必须通过用户管理立即轮换凭据。
INSERT INTO sys_user (username, password_hash, status, platform_admin)
SELECT 'platform-admin', '$2a$10$FRPjoODrCnkz0zxvhD7Xx.Okbd0n2mhsZIw1tBZQ9PI9xuRhY41Dy', 'ENABLED', TRUE
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE username = 'platform-admin' AND deleted_at IS NULL);
