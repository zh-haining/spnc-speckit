UPDATE sys_user
SET password_hash = '$2a$10$FRPjoODrCnkz0zxvhD7Xx.Okbd0n2mhsZIw1tBZQ9PI9xuRhY41Dy', updated_at = CURRENT_TIMESTAMP(3)
WHERE username = 'platform-admin' AND deleted_at IS NULL;
