---
name: speckit-release-notes-generate
description: Converge 完成后，自动从 spec/plan/contracts 提取信息，生成提测文档
compatibility: Requires spec-kit project structure with .specify/ directory
metadata:
  author: github-spec-kit
  source: release-notes:commands/speckit.release-notes.md
---

## User Input

```text
$ARGUMENTS
```

You **MUST** consider the user input before proceeding (if not empty).

## Step 1: 加载上下文

1. 读取 `.specify/feature.json` 获取 `feature_directory`
2. 读取以下文件作为数据源：
   - `SPECIFY_FEATURE_DIRECTORY/spec.md`（需求和用户故事）
   - `SPECIFY_FEATURE_DIRECTORY/plan.md`（技术方案）
   - `SPECIFY_FEATURE_DIRECTORY/tasks.md`（任务列表）
   - `SPECIFY_FEATURE_DIRECTORY/data-model.md`（数据模型）
   - `SPECIFY_FEATURE_DIRECTORY/contracts/`（接口契约）
   - `SPECIFY_FEATURE_DIRECTORY/glossary.md`（术语表）

## Step 2: 按模板生成提测文档

按 `.specify/templates/test-template.md` 的结构，填充以下内容：

### 基础信息

- **原始需求地址**：从 spec.md 或对话历史中提取企微 PRD 链接
- **提测分支**：从当前 git 分支获取（`git branch --show-current`）
- **涉及项目列表**：从 plan.md 或 tasks.md 中提取改动的子模块名（如 letsvan-user、letsvan-job 等）

### 提测范围

从 spec.md 的 User Stories 和 FR 列表中，提炼出本次提测覆盖的功能点。

### 重点验证

从 spec.md 的验收标准（Acceptance Criteria）和 tasks.md 中，提炼出重点测试场景。

### 相关配置项

- **数据字典**：从 data-model.md 或 plan.md 中提取本次新增/修改的字典配置
- **nacos 配置**：从 plan.md 或 contracts 中提取新增的配置项
- **job 配置**：从 tasks.md 或 plan.md 中提取新增的定时任务
- **数据库脚本**：从 data-model.md 或 plan.md 中提取 DDL/DML 脚本

### 接口清单

从 `contracts/` 目录下的文件中提取：
- **C 端接口**：路径、作用、方法、参数示例、响应示例
- **B 端接口**：路径、作用、方法、参数示例、响应示例

## Step 3: 输出

将生成的提测文档写入 `SPECIFY_FEATURE_DIRECTORY/release-notes.md`。

## Step 4: 结果

输出：
```
✅ 提测文档已生成：SPECIFY_FEATURE_DIRECTORY/release-notes.md
包含：
- 基础信息：N 项
- 提测范围：N 个功能点
- 重点验证：N 个场景
- 配置项：N 项
- 接口清单：C 端 N 个，B 端 N 个
```

提醒用户：检查并补充模板中的占位符（如 nacos 配置、job 参数等 AI 无法自动获取的内容）。