UPDATE menu child
JOIN menu parent ON parent.company_id = child.company_id
  AND parent.code = 'organization'
  AND parent.deleted_at IS NULL
SET child.parent_id = parent.id,
    child.code = 'organization-departments',
    child.route = '/organization/departments',
    child.sort = 10,
    child.status = 'ENABLED'
WHERE child.deleted_at IS NULL
  AND child.name = '部门管理'
  AND child.code = 'org-department';
