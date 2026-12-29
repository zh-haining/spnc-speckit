UPDATE sys_user u
JOIN (
  SELECT user_id
  FROM user_company
  WHERE status = 'ENABLED' AND deleted_at IS NULL
  GROUP BY user_id
  HAVING COUNT(DISTINCT company_id) > 1
) multi ON multi.user_id = u.id
SET u.company_id = NULL,
    u.company_admin = FALSE
WHERE u.platform_admin = FALSE;
