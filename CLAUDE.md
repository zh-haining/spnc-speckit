## 项目概览

（待补充：2027-spnc 的模块划分、服务清单、Git 地址）

## 规约

（待补充：分层依赖规则、分支策略、ID 生成方式、性能要求、提测文档存放位置等）

## 强制规则：Speckit Hook 自动执行

执行完任何 `/speckit-*` 命令后，**必须**：

1. 读取 `.specify/extensions.yml`
2. 找到 `hooks.after_{当前命令名}`
3. 如果有配置，**必须自动执行**下一个命令
4. 不要等用户手动跑，不要遗漏

示例：

- 跑完 `/speckit-specify` → 自动检查 after_specify → 自动跑 `/speckit-clarify`
- 跑完 `/speckit-clarify` → 自动检查 after_clarify → 自动跑 `/speckit-plan`
- 跑完 `/speckit-plan` → 自动检查 after_plan → 自动跑 `/speckit-tasks`
- 跑完 `/speckit-tasks` → 自动检查 after_tasks → 自动跑 `/speckit-implement`
- 跑完 `/speckit-implement` → 自动检查 after_implement → 自动跑 `/speckit-code-review-review`
- 跑完 `/speckit-code-review-review` → 自动检查 after_code-review-review → 自动跑 `/speckit-analyze`
- 跑完 `/speckit-analyze` → 自动检查 after_analyze → 自动跑 `/speckit-converge`
- 跑完 `/speckit-converge` → 自动检查 after_converge → 自动跑 `/speckit-release-notes-generate`
- 跑完 `/speckit-release-notes-generate` → 自动检查 after_release-notes-generate → 自动跑 `/speckit-publish-guide-generate`

命令名转换规则：hook 里的点号换成连字符，例如 `speckit.release-notes.generate` → `/speckit-release-notes-generate`。
