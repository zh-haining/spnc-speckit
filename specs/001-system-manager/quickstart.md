# 快速验收指南

## 前置条件

- MySQL 8 和 Redis 已启动。
- 后端使用 `local` profile 启动，前端使用 Vite 启动。
- 使用初始化平台管理员登录。

## 验收场景

1. 平台管理员登录：不填写公司编码，响应中 `platformAdmin=true`、`companyId` 为空；访问 `/api/permissions/effective` 返回空菜单和空权限。
2. 平台管理员创建公司，并在“公司管理员”页面创建属于该公司的管理员。
3. 公司管理员登录：填写所属公司的 `companyCode`，响应中只有一个 `companyId`，直接进入工作区，不出现公司选择页。
4. 在两个不同公司创建相同用户名，分别填写对应 `companyCode` 登录，确认账号互不冲突且不能跨公司登录。
4. 公司管理员创建普通用户、角色和菜单。
5. 在角色权限矩阵中给角色配置一个具体菜单的 `queryAllowed=true`，再通过“用户角色”给普通用户分配该角色。
6. 普通用户重新登录，确认 `/api/permissions/effective` 只返回其角色授权菜单及必要父目录。
7. 普通用户访问已授权菜单接口返回 200，访问未授权用户管理或角色管理接口返回 403。
8. 停用角色或移除用户角色后重新请求有效权限，确认菜单和接口权限消失。
9. 停用公司或用户，确认后续受保护请求被拒绝；恢复后必须重新登录。
10. 切换 light/dark 主题并刷新，确认主题按用户和公司恢复。
11. 查询审计日志，确认不包含密码、token、password_hash 或完整手机号。

## 验证命令

```bash
cd backend
mvn -q -o clean test
cd ../frontend
npm run typecheck
npm run test:unit
npm run build
npm run test:e2e
```
