# ADR-021 角色权限即时生效

## Status

Accepted and aligned with the single-company user model.

## Decision

用户角色关系、角色状态、菜单状态或角色菜单 CRUD 权限变化后，下一次有效权限计算立即反映变化，不缓存旧权限。
