INSERT INTO menu (company_id, parent_id, code, name, type, route, sort, status)
SELECT c.id, NULL, 'organization', '组织管理', 'DIRECTORY', NULL, 10, 'ENABLED'
FROM company c
WHERE c.deleted_at IS NULL
  AND NOT EXISTS (
    SELECT 1 FROM menu m WHERE m.company_id = c.id AND (m.code = 'organization' OR m.name = '组织管理') AND m.deleted_at IS NULL
  );

INSERT INTO menu (company_id, parent_id, code, name, type, route, sort, status)
SELECT c.id, NULL, 'permission', '权限管理', 'DIRECTORY', NULL, 20, 'ENABLED'
FROM company c
WHERE c.deleted_at IS NULL
  AND NOT EXISTS (
    SELECT 1 FROM menu m WHERE m.company_id = c.id AND (m.code = 'permission' OR m.name = '权限管理') AND m.deleted_at IS NULL
  );

INSERT INTO menu (company_id, parent_id, code, name, type, route, sort, status)
SELECT c.id, NULL, 'audit', '审计日志', 'PAGE', '/audit-logs', 30, 'ENABLED'
FROM company c
WHERE c.deleted_at IS NULL
  AND NOT EXISTS (
    SELECT 1 FROM menu m WHERE m.company_id = c.id AND (m.code = 'audit' OR m.name = '审计日志') AND m.deleted_at IS NULL
  );

INSERT INTO menu (company_id, parent_id, code, name, type, route, sort, status)
SELECT c.id, parent.id, child.code, child.name, 'PAGE', child.route, child.sort, 'ENABLED'
FROM company c
JOIN (
  SELECT 'organization' AS parent_code, 'organization-departments' AS code, '部门管理' AS name, '/organization/departments' AS route, 10 AS sort
  UNION ALL SELECT 'organization', 'organization-positions', '岗位管理', '/organization/positions', 20
  UNION ALL SELECT 'permission', 'permission-menus', '菜单管理', '/permission/menus', 10
  UNION ALL SELECT 'permission', 'permission-roles', '角色管理', '/permission/roles', 20
) child ON TRUE
JOIN menu parent ON parent.company_id = c.id AND parent.code = child.parent_code AND parent.deleted_at IS NULL
WHERE c.deleted_at IS NULL
  AND NOT EXISTS (
    SELECT 1 FROM menu m WHERE m.company_id = c.id AND (m.code = child.code OR m.name = child.name) AND m.deleted_at IS NULL
  );
