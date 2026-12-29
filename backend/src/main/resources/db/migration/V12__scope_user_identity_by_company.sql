ALTER TABLE t_sys_user
  DROP INDEX uk_user_username_active,
  DROP INDEX uk_user_phone_active,
  ADD UNIQUE KEY uk_user_company_username_active ((IFNULL(company_id, 0)), username, (IF(deleted_at IS NULL, 1, NULL))),
  ADD UNIQUE KEY uk_user_company_phone_active ((IFNULL(company_id, 0)), phone, (IF(deleted_at IS NULL, 1, NULL)));
