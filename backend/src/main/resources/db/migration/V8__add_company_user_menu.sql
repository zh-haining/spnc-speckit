INSERT INTO menu (company_id, parent_id, code, name, type, route, sort, status)
SELECT c.id, parent.id, 'organization-users', '用户管理', 'PAGE', '/organization/users', 5, 'ENABLED'
FROM company c
JOIN menu parent ON parent.company_id = c.id
  AND parent.code = 'organization'
  AND parent.deleted_at IS NULL
WHERE c.deleted_at IS NULL
  AND NOT EXISTS (
    SELECT 1 FROM menu m
    WHERE m.company_id = c.id
      AND (m.code = 'organization-users' OR m.name = '用户管理')
      AND m.deleted_at IS NULL
  );
