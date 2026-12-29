# 系统表名前缀改造验证证据

验证日期：2026-12-29

## 变更范围

- 新增 `backend/src/main/resources/db/migration/V11__prefix_system_tables.sql`，通过 Flyway 将系统表统一改为 `t_sys_*`。
- 所有 MyBatis-Plus 实体的 `@TableName` 已切换到 `t_sys_*`。
- 同步迁移契约测试、数据模型、术语表、ADR、OpenAPI 描述和本地测试指南。
- 保持 V1-V10 不变，避免已执行迁移的 checksum 变化。

## 后端自动化测试

命令：

```bash
mvn -q -o -f backend/pom.xml clean test
```

结果：通过。Maven 测试进程退出码为 `0`。

## Flyway 和数据库验证

后端使用 `local` profile 在 `8081` 启动，日志结果：

- Successfully validated 11 migrations
- Successfully applied 1 migration
- schema version `v11`

数据库 `SHOW TABLES` 结果：

```text
flyway_schema_history
t_sys_audit_log
t_sys_company
t_sys_department
t_sys_menu
t_sys_position
t_sys_role
t_sys_role_menu_permission
t_sys_user
t_sys_user_company
t_sys_user_company_role
t_sys_user_role
t_sys_user_theme_preference
```

Flyway 版本记录：`1` 至 `11` 全部 `success=1`。

## 后端运行验证

- `http://127.0.0.1:8080/health` → HTTP `200`，响应 `{"status":"UP"}`。
- `http://127.0.0.1:8081/health` → HTTP `200`，响应 `{"status":"UP"}`。
- `POST http://127.0.0.1:8081/api/auth/login` 使用无效探针账号 → HTTP `401`，响应为统一认证失败错误，未泄露数据库信息。
- 运行时代码扫描未发现实体或直接 SQL 仍引用未加前缀的旧表名。

## 前端自动化测试

以下命令均在 `frontend` 目录执行：

```bash
npm run typecheck
npm run test:unit
npm run build
npm run lint
npm run test:e2e
```

结果：

- `typecheck`：通过。
- `test:unit`：2 个测试文件、2 个测试通过。
- `build`：通过，Vite 生产构建完成。
- `lint`：0 error；存在既有格式类 warning，不阻断构建。
- `test:e2e`：5 个 Chrome 场景全部通过。

## 访问地址

- 后端开发服务：`http://127.0.0.1:8080`
- 前端开发服务：`http://127.0.0.1:5173/login`
- 本次迁移专用后端验证端口：`8081`（验证完成后已停止）

## 其他检查

- `git diff --check`：通过。
- 未在本证据文件中记录本地数据库或 Redis 凭据。
