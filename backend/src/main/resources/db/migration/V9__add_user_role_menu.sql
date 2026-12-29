INSERT INTO menu (company_id, parent_id, code, name, type, route, sort, status)
SELECT c.id, parent.id, 'permission-user-roles', '用户角色', 'PAGE', '/permission/user-roles', 30, 'ENABLED'
FROM company c
JOIN menu parent ON parent.company_id = c.id AND parent.code = 'permission' AND parent.deleted_at IS NULL
WHERE c.deleted_at IS NULL
  AND NOT EXISTS (
    SELECT 1 FROM menu m WHERE m.company_id = c.id
      AND (m.code = 'permission-user-roles' OR m.name = '用户角色')
      AND m.deleted_at IS NULL
  );
