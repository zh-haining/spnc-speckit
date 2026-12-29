# 登录账号公司选择流程验证证据

验证日期：2026-12-29

## 交互流程

1. 首屏只输入账号，点击“下一步”。
2. 前端调用匿名接口 `/api/auth/account-companies?account=...` 查询账号关联的启用公司。
3. 账号只有一个公司：自动反显公司名称和公司编码，不要求用户手填公司编码。
4. 账号有多个公司：显示公司下拉选择，用户选择后再输入密码登录。
5. 平台管理员：返回 `platformAdmin=true`，不显示公司选择，直接输入密码登录。
6. 用户点击“更换账号”可回到账号输入步骤。

## 后端变更

- 新增 `GET /api/auth/account-companies`。
- 该接口匿名可访问，只返回公司 ID、名称、编码和平台管理员标记，不返回密码或敏感用户字段。
- `/api/auth/login` 仍按选中的 `companyCode + account + password` 完成最终认证。
- Spring Security 已放行 `/api/auth/account-companies`。

## 真实验证

- `GET /api/auth/account-companies?account=zh_haining` → HTTP `200`，返回单个公司 `HJS`。
- `GET /api/auth/account-companies?account=platform-admin` → HTTP `200`，返回 `platformAdmin=true`、空公司列表。
- 后端健康检查 → `{"status":"UP"}`。
- 后端测试 → 通过。
- 前端 typecheck → 通过。
- 前端单元测试 → 2 个通过。
- 前端 build → 通过。
- 前端 E2E → 5 个 Chrome 场景通过。
- `git diff --check` → 通过。

前端地址：`http://127.0.0.1:5173/login`
