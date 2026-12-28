---
name: speckit-publish-guide-generate
description: Converge 完成后，基于提测文档生成上线发布操作步骤
compatibility: Requires spec-kit project structure with .specify/ directory
metadata:
  author: github-spec-kit
  source: publish-guide:commands/speckit.publish-guide.md
---

## User Input

```text
$ARGUMENTS
```

You **MUST** consider the user input before proceeding (if not empty).

## Step 1: 加载上下文

1. 读取 `.specify/feature.json` 获取 `feature_directory`
2. 读取以下文件作为数据源：
   - `SPECIFY_FEATURE_DIRECTORY/release-notes.md`（提测文档）
   - `SPECIFY_FEATURE_DIRECTORY/spec.md`（需求）
   - `SPECIFY_FEATURE_DIRECTORY/plan.md`（技术方案）

## Step 2: 生成上线操作步骤

基于提测文档，简明扼要地列出上线步骤：

### 规则

- **不标记项目发版顺序**（不需要先上哪个后上哪个）
- **只列步骤，不啰嗦**
- 必须包含：数据字典、nacos 配置、数据库脚本、job 配置

### 模板结构

```markdown
# 上线发布操作步骤

## 上线步骤

1. [步骤 1]
2. [步骤 2]
...

## 生产配置

### 数据字典
[生产环境的数据字典配置，和测试环境不一样的要单独列出来]

### nacos 配置
[生产环境的 nacos 配置项]

### 数据库脚本
[生产环境要执行的 SQL]

### job 配置
[生产环境的 job 配置]
```

## Step 3: 生产环境差异确认（强制）

**生产环境配置和测试环境可能不一样。如果提测文档（release-notes.md）里没有标记某个配置是生产专用的，必须主动询问用户确认，不要私自做主。**

逐个检查以下配置项：
- 数据字典里的环境相关值
- nacos 配置里的环境相关值（如 topic、address）
- 数据库脚本里的环境相关值
- job 的 cron 表达式

对每个不确定的项，问用户：

```
**Question:** [配置项名] 测试环境的值是 [xxx]，生产环境要改成什么？
A. 和测试一样（确认）
B. 改成：______
```

## Step 4: 输出

将生成的发布操作文档写入 `SPECIFY_FEATURE_DIRECTORY/publish-guide.md`。

## Step 5: 结果

输出：
```
✅ 上线操作文档已生成：SPECIFY_FEATURE_DIRECTORY/publish-guide.md
包含：
- 上线步骤：N 步
- 生产配置：N 项
```

提醒用户：最后检查一遍生产配置值，确认无误后再发布。