# ADR-055 公司管理员不能跨公司搜索用户

## Status

Accepted and aligned with the single-company user model.

## Decision

公司管理员的用户查询必须包含当前 `company_id`，不允许查询其他公司的用户。
