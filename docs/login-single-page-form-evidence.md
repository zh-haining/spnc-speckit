# 单页登录表单改造证据

验证日期：2026-12-29

## 交互调整

保留双栏视觉布局，右侧登录区域改为一个完整表单，不再分“下一步/登录”步骤：

- 账号
- 公司
- 密码
- 登录按钮

公司字段行为：

- 输入账号并离开账号框后，自动查询账号可用公司。
- 只有一个公司时自动选中该公司。
- 多个公司时显示公司下拉选择。
- 平台管理员显示“平台管理员无需选择公司”。
- 账号查询失败或没有可用公司时显示错误提示。

## 验证结果

- `npm run typecheck`：通过。
- `npm run test:unit`：2 个测试通过。
- `npm run build`：通过。
- `npm run test:e2e`：5 个 Chrome 场景通过。
- `npm run lint`：0 error，存在项目已有 Vue 格式 warning。
- `git diff --check`：通过。

实现文件：`frontend/src/views/auth/LoginView.vue`
