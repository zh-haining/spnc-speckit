# 平台管理员无权限问题修复证据

验证日期：2026-12-29

## 根因

平台管理员没有公司上下文，但前端工作区初始化仍调用公司级主题接口 `/api/theme`。后端按设计返回 403，前端全局 403 事件处理器将页面错误跳转到 `/no-permission`。

## 修复

文件：`frontend/src/layouts/WorkspaceLayout.vue`

- 平台管理员跳过 `theme.load()`，不再访问需要公司上下文的主题接口。
- 平台管理员隐藏公司主题切换控件。
- 普通公司用户继续加载并持久化公司主题。
- 会话恢复失败仍跳转 `/login`；已认证的普通用户无公司归属才跳转 `/no-permission`。

## 验证

- 平台管理员数据库状态：`platform_admin=1`、`company_id=NULL`、`status=ENABLED`。
- 真实登录响应：`platformAdmin=true`、`companySelected=true`、`companyId=0`。
- 同一 Session 请求 `/api/auth/me`：HTTP `200`。
- 同一 Session 请求 `/api/permissions/effective`：HTTP `200`，空菜单和空权限符合平台管理员边界。
- Vite 实时源码已确认：平台管理员不执行 `theme.load()`。
- `npm run typecheck`：通过。
- `npm run test:unit`：2 个测试通过。
- `npm run build`：通过。
- `npm run test:e2e`：5 个 Chrome 场景通过。
- `npm run lint`：0 error，存在既有格式 warning。
- `http://127.0.0.1:8080/health`：HTTP `200`，`{"status":"UP"}`。

## 浏览器操作

当前浏览器如果已经停留在 `/no-permission`，请访问：

```text
http://127.0.0.1:5173/login
```

然后重新登录平台管理员。不要直接刷新 `/no-permission` 页面；该页面不会自动把旧路由恢复为工作台。
