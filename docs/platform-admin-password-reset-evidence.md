# 平台管理员密码重置证据

验证日期：2026-12-29

## 操作结果

- 已重置本地开发库中的 `platform-admin` 密码。
- 已递增 `session_version`，旧登录会话失效。
- 仅更新 `t_sys_user` 中 `platform_admin=true` 且 `company_id IS NULL` 的平台管理员记录。
- 未修改代码、配置或迁移脚本。
- 本文件不记录明文密码。

## 验证结果

- `POST http://127.0.0.1:8080/api/auth/login`：HTTP `200`
- 返回身份：`username=platform-admin`、`platformAdmin=true`
- 后端健康检查：`{"status":"UP"}`
