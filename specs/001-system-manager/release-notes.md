# 提测文档：管理系统基础能力

## 基础信息

- 提测分支：`feature/20261228/system-manager`
- 涉及项目：`backend`、`frontend`
- 数据模型：单公司用户、公司管理员、用户角色、角色菜单 CRUD

## 提测范围

1. 用户名/手机号登录和 Redis Session。
2. 平台管理员公司管理和公司管理员维护。
3. 公司管理员本公司用户、部门、岗位管理。
4. 公司管理员菜单、角色、角色菜单 CRUD 配置。
5. 用户角色分配和多角色权限并集。
6. 动态菜单、接口鉴权、主题和审计日志。

## 重点验证

- 平台管理员不属于公司，不能访问公司菜单和公司接口。
- 普通用户只属于一个公司，登录后自动进入该公司。
- 公司管理员只能管理本公司资源。
- 用户分配角色后只能看到角色授予的菜单和接口权限。
- 取消角色、停用角色或停用菜单后权限立即消失。
- 未授权接口直接请求返回 403。
- 停用用户或公司后已有会话失效。

## 相关配置项

- 数据字典：用户身份、对象状态、主题代码。
- Nacos：数据库、Redis、Session、CORS、日志脱敏。
- 数据库：Flyway V1-V10；不使用外键。
- Job：无新增 job。

## 接口清单

- 认证：`/api/auth/login`、`/api/auth/me`、`/api/auth/refresh`、`/api/auth/logout`
- 平台：`/api/companies`、`/api/users/company-admins`
- 公司用户：`/api/users`
- 组织：`/api/organization/departments`、`/api/organization/positions`
- 权限：`/api/permissions/effective`、`/api/permissions/roles`、`/api/permissions/all-menus`、`/api/permissions/user-roles/{userId}`
- 主题：`/api/theme`
- 审计：`/api/audit-logs`
