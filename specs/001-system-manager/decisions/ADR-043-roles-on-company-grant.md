# ADR-043 用户角色关系

## Status

Accepted and aligned with the single-company user model.

## Decision

角色通过 `t_sys_user_role(user_id, company_id, role_id)` 直接分配给公司用户；角色菜单权限通过 `t_sys_role_menu_permission` 关联菜单。
