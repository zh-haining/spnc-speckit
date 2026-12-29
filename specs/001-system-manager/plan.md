# Implementation Plan: 管理系统基础能力

**Branch**: `001-system-manager` | **Date**: 2026-12-28

## Summary

系统采用前后端分离结构：后端 Java 17、Spring Boot、Spring Security、Spring Session Redis、MyBatis-Plus、MySQL；前端 Vue 3、TypeScript、Vite、Pinia、Vue Router、Element Plus。

用户按 `t_sys_user.company_id` 归属单个公司。平台管理员 `company_id=NULL`，只管理公司和公司管理员；公司管理员管理本公司用户、组织、菜单、角色和用户角色。普通用户通过 `t_sys_user_role → t_sys_role_menu_permission → menu` 获取菜单和固定 CRUD 权限。

## Technical Context

- **Storage**：MySQL 8.0+ 业务主库，Redis 存储 Spring Session。
- **Testing**：JUnit 5、Spring Boot Test、Testcontainers、Vitest、Playwright。
- **Target**：桌面浏览器，不支持移动端。
- **Performance**：本期不设量化门槛，以登录、菜单加载和 CRUD 可用为准。
- **Constraints**：公司边界由后端上下文决定；不信任客户端公司参数；数据库不使用外键；禁止物理删除；平台管理员不访问公司权限资源；公司管理员不访问平台资源。

## Design Decisions

1. **认证与会话**：用户名或手机号加密码认证，BCrypt/Argon2 hash，Redis Session，固定有效期和主动刷新。用户或公司停用后会话失效。
2. **公司上下文**：平台管理员只进入平台工作区；普通用户登录后由 `t_sys_user.company_id` 自动建立唯一公司上下文，不提供多公司选择。
3. **授权模型**：平台管理员只管理公司和公司管理员；公司管理员固定拥有本公司管理权限；普通用户通过 `t_sys_user_role → t_sys_role_menu_permission → menu` 获得角色菜单 CRUD 权限，多角色取并集。
4. **数据隔离**：所有公司内查询强制使用服务端 CompanyContext 和 company_id 条件；跨表关系在服务层事务内校验。
5. **删除与状态**：核心对象使用逻辑删除和 ENABLED/DISABLED；停用对象不参与有效权限计算。
6. **审计**：关键认证、公司、用户、角色、菜单和管理操作写结构化审计日志，敏感字段排除或脱敏。
7. **主题**：light/dark 两套主题，按用户和公司持久化，加载失败回退 light。

## Project Structure

```text
backend/src/main/java/com/spnc/manager/
├── security/       # 认证、CompanyContext、权限判定、会话失效
├── user/           # 公司用户、公司管理员和登录
├── company/        # 公司管理
├── organization/   # 公司内部门、岗位
├── permission/     # 菜单、角色、t_sys_user_role、CRUD 权限
├── audit/          # 审计
└── theme/          # 公司主题
frontend/src/
├── api/ stores/ router/
├── layouts/ components/ theme/
└── views/
```

## Validation Gates

- 平台管理员有效菜单为空，访问公司接口返回 403。
- 公司管理员可创建公司用户、角色、菜单和用户角色。
- 普通用户只能访问角色授权菜单和接口。
- 迁移 V1-V10 可重复执行，数据库无外键。
- 后端测试、前端 typecheck/unit/build/e2e 全部通过。
