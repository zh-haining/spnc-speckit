# 跨公司同名用户隔离验证证据

验证日期：2026-12-29

## 采用方案

采用方案 B：不同公司可以存在相同的用户名或手机号，但登录时公司用户必须填写公司编码；平台管理员不填写公司编码。

## 实现变更

- 新增 `backend/src/main/resources/db/migration/V12__scope_user_identity_by_company.sql`。
- 用户唯一索引从全局唯一改为公司范围唯一：
  - `uk_user_company_username_active`
  - `uk_user_company_phone_active`
- 后端登录请求新增 `companyCode`。
- 普通公司用户按 `companyCode + username/phone` 查询；平台管理员按全局账号查询。
- 前端登录页新增“公司编码”字段，平台管理员可留空。
- 更新 OpenAPI、数据模型、快速验收指南和本地测试指南。

## Flyway 验证

V12 后端验证实例启动成功：

- 成功校验 12 个迁移。
- V12 成功执行。
- 数据库版本为 `v12`。
- `t_sys_user` 已存在公司范围唯一索引。

## 真实同名账号验证

使用两个现有启用公司创建临时同名账号，验证后已清理：

- 公司 `LOCAL-DEMO` 登录成功，返回 `companyId=1`。
- 公司 `HJS` 登录成功，返回 `companyId=3`。
- 使用错误公司编码 `TAL` 登录返回 HTTP `401` 和 `AUTH_INVALID_CREDENTIALS`。
- 临时用户已清理，数据库中无残留探针账号。

## 自动化验证

- 后端 `mvn -q -o -f backend/pom.xml clean test`：通过。
- 前端 `typecheck`：通过。
- 前端 `test:unit`：2 个测试通过。
- 前端 `build`：通过。
- 前端 `test:e2e`：5 个 Chrome 场景通过。
- `git diff --check`：通过。

## 使用方式

普通公司用户登录：

```json
{
  "companyCode": "公司编码",
  "account": "用户名或手机号",
  "password": "密码"
}
```

平台管理员登录时 `companyCode` 留空。

当前已经运行的旧后端进程需要重启，才能加载 V12 和新的 `companyCode` 登录接口；前端开发地址仍为 `http://127.0.0.1:5173/login`。
