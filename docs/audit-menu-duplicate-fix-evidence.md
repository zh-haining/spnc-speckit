# 审计日志重复入口修复证据

验证日期：2026-12-29

## 根因

审计日志同时来自两个来源：

1. 后端 `/api/permissions/effective` 返回的动态菜单。
2. `frontend/src/views/HomeView.vue` 中手工追加的工作台快捷入口。

因此工作台快捷功能区域出现两个“审计日志”。

## 修复

移除 `HomeView.vue` 中手工追加的审计日志快捷入口，保留后端菜单管理驱动的动态入口，避免菜单管理与工作台硬编码重复。

## 验证

- `npm run typecheck`：通过。
- `npm run test:unit`：2 个测试通过。
- `npm run build`：通过。
- `npm run test:e2e`：5 个 Chrome 场景通过。
- `git diff --check`：通过。
- `HomeView.vue` 不再包含手工 `审计日志` 追加逻辑。
