# ADR-049 公司管理员管理用户角色集合

## Status

Accepted and aligned with the single-company user model.

## Decision

公司管理员通过 `t_sys_user_role` 给本公司用户分配或移除多个角色，角色必须属于同一公司。
