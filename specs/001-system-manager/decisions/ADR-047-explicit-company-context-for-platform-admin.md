# ADR-047 平台管理员不建立公司上下文

## Status

Accepted and aligned with the single-company user model.

## Decision

平台管理员只访问平台资源，不选择或切换公司。任何公司级接口对平台管理员返回 403。
