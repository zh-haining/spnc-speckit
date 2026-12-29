# ADR-051 公司用户可见范围

## Status

Accepted and aligned with the single-company user model.

## Decision

公司管理员只能查询当前公司用户；用户列表按 `t_sys_user.company_id` 过滤，手机号展示脱敏值。
