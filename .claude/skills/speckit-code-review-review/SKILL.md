---
name: speckit-code-review-review
description: Review 本次 implement 生成的代码，对照 spec/tasks 输出分级问题清单
compatibility: Requires spec-kit project structure with .specify/ directory
metadata:
  author: github-spec-kit
  source: code-review:commands/speckit.review.md
---

## User Input

```text
$ARGUMENTS
```

You **MUST** consider the user input before proceeding (if not empty).

## Step 1: 加载上下文

1. 读取 `.specify/feature.json` 获取 `feature_directory`
2. 读取以下文件作为 review 基准：
   - `SPECIFY_FEATURE_DIRECTORY/spec.md`（需求）
   - `SPECIFY_FEATURE_DIRECTORY/tasks.md`（任务列表）
   - `SPECIFY_FEATURE_DIRECTORY/plan.md`（技术方案）
   - `SPECIFY_FEATURE_DIRECTORY/data-model.md`（数据模型）

## Step 2: 调用 Code Review 技能（强制纯委托模式）

### 2.1 加载顺序与回退

1. Claude Code：优先调用项目级 `open-code-review` 技能（`.claude/skills/open-code-review/SKILL.md`）。
2. Codex/Agents：优先调用项目级 `.agents/skills/open-code-review/SKILL.md`。
3. 如果宿主未把技能注册为可调用项，**不得报告“技能不存在”并自行换流程**；必须直接 Read 对应项目级 `SKILL.md` 与同目录 `custome_rule.md`，按文件内容执行。
4. `~/.codex/skills` 仅是 Codex 的技能来源，不视为 Claude Code 已注册技能；禁止仅因该目录存在就宣称 Claude 已加载。
5. 永久禁止执行 `ocr review`、`ocr scan`、`ocr config`；评审只能使用 delegate 模式提取范围/规则，由当前宿主模型完成分析。

### 2.2 OCR CLI 兼容流程

当前兼容 `open-code-review v1.13.8`。该版本只有 `ocr delegate preview` 与 `ocr delegate rule`，没有 `ocr delegate diff`。

对 plan/tasks 涉及的每个 Git 子仓库逐仓执行：

1. 运行 `command -v ocr`、`ocr --version`，确认 CLI 可用。
2. 若仓库存在 staged/unstaged/untracked implement 改动：执行 `ocr delegate preview --format json`（workspace 模式）。
3. 若仓库工作区干净：先 `git fetch origin prod`，再执行 `ocr delegate preview --format json --from origin/prod --to HEAD`。
4. 根据 preview 输出的模式、refs 与文件清单，由宿主执行本地 `git diff`/`git show` 获取精准 Diff；未跟踪文件用 Read 完整读取。**不得调用不存在的 `ocr delegate diff`。**
5. 对 preview 文件执行 `ocr delegate rule --format json [--from origin/prod --to HEAD] <files...>`，并合并 `custome_rule.md`。
6. 当前 Claude/Codex 模型基于 spec/plan/tasks/data-model + preview + Git Diff + rules 完成评审。

### Review 范围

本次 implement 阶段涉及的所有仓库与代码文件。仓库列表从 plan/tasks 提取，不得只评审总仓库；不得使用文件时间戳猜测范围。

### Review 维度

按优先级检查：

1. **需求覆盖**（P0）：tasks.md 里的每个任务是否都实现了？有没有遗漏？
2. **正确性**（P0）：代码逻辑是否正确？有没有 bug？
3. **数据模型**（P1）：是否符合 data-model.md 的表结构？字段类型/约束是否正确？
4. **边界情况**（P1）：空值/异常/并发/权限等边界是否处理？
5. **代码质量**（P2）：命名/重复/复杂度/注释
6. **安全**（P1）：SQL 注入/XSS/越权/敏感信息泄露

## Step 3: 输出 Review 报告

将 review 结果写入 `SPECIFY_FEATURE_DIRECTORY/review-yyyyMMdd_HHmmss.md`，格式：

```markdown
# Code Review Report

## 总结
- P0 问题：N 个
- P1 问题：N 个
- P2 建议：N 个

## P0（必须修复）
- [ ] 文件:行号 - 问题描述 - 修复建议

## P1（建议修复）
- [ ] 文件:行号 - 问题描述 - 修复建议

## P2（可选优化）
- [ ] 文件:行号 - 问题描述 - 修复建议

## 通过项
- 已覆盖的任务列表
```

## Step 3.5: 用 grill-with-docs 确认问题（强制）

**在开始修复之前，必须执行以下动作：**

### 1. 加载 grill-with-docs 技能

和 clarify 阶段一样，强制加载：
- 读取 `grill-with-docs/SKILL.md`（`~/.agents/skills/grill-with-docs/`）
- 依次读取 `grilling/SKILL.md` 和 `domain-modeling/SKILL.md`

### 2. 批量确认 P0/P1 问题

对 review 报告里的每个 P0 和 P1 问题，用 grill 方式和用户确认：

**一次问 2 个问题**，等用户回答后再问下一批。每个问题的格式：

```
**Question 1/2:** 文件:行号 - 问题描述
为什么重要：[这个问题不修会有什么后果]
你的决定是什么？
  A. 按建议修（推荐）
  B. 不修，原因是 ______
  C. 换个方案修：______

**Question 2/2:** 文件:行号 - 问题描述
为什么重要：[这个问题不修会有什么后果]
你的决定是什么？
  A. 按建议修（推荐）
  B. 不修，原因是 ______
  C. 换个方案修：______
```

### 3. 记录确认结果

**全部问题确认完后**，统一把用户的决定写回 review 报告对应问题后面：
- 选 A → 标记 `✅ 待修复（按建议）`
- 选 B → 标记 `⏭️ 不修（原因：xxx）`
- 选 C → 标记 `✅ 待修复（方案：xxx）`

### 4. 统一修复执行

全部确认完后：
- 把所有标记为"待修复"的问题列成一个 TODO 清单
- 让 AI 按清单**统一修复**（不要修一个停一个）
- 全部修完后一次性汇总结果

## Step 4: 结果处理

- 如果有 P0 问题：输出"❌ Review 未通过，存在 N 个 P0 问题，请修复后重新 review"
- 如果只有 P1/P2：输出"✅ Review 基本通过，建议修复 P1 问题后继续 analyze"
- 如果全部通过：输出"✅ Review 通过，可以继续 analyze"