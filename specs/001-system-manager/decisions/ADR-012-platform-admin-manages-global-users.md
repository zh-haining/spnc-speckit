# ADR-012 平台管理员管理公司管理员

## Status

Accepted and aligned with the single-company user model.

## Decision

平台管理员不维护全局普通用户。平台管理员仅通过 `/api/users/company-admins` 创建、修改、停用和恢复公司管理员；普通用户由公司管理员在公司上下文中管理。
