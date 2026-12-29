# ADR: 002 multi company membership and admin boundaries

## Status

Accepted. This ADR is aligned with the single-company user model.

## Decision

普通用户通过 `t_sys_user.company_id` 归属一个且仅一个公司；平台管理员不归属公司，只管理公司和公司管理员。公司管理员只管理所属公司的用户、部门、岗位、菜单、角色和用户角色关系。用户权限链路固定为 `user -> t_sys_user_role -> role -> t_sys_role_menu_permission -> menu`，多角色权限取并集。系统不提供多公司选择，数据库不使用外键，跨表和公司一致性由服务层事务校验。
