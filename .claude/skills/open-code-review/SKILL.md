---
name: open-code-review
description: 使用本地 OpenCodeReview CLI 委托模式提取评审范围与规则，由当前 Claude/Codex 模型完成代码评审；禁止调用 OCR 内置 LLM。
user-invocable: true
---

# Open Code Review（纯委托模式，Claude/Codex 通用）

## 核心约束

1. `ocr` 是阿里 OpenCodeReview CLI，不是图片 OCR。
2. 全程使用 delegate 委托模式：CLI 仅负责范围预览与规则解析，代码分析由当前宿主模型完成。
3. **永久禁止**执行 `ocr review`、`ocr scan`、`ocr config`，避免调用 OCR 自带 LLM、重复评审或修改用户配置。
4. 当前兼容基线为 `open-code-review v1.13.8`：只依赖 `ocr delegate preview` 与 `ocr delegate rule`。
5. v1.13.8 没有 `ocr delegate diff`；精准 Diff 必须由宿主通过本地 `git diff` 获取，禁止调用不存在的命令。
6. 本技能只输出评审结论，不自动修复；修复必须遵循上层流程的用户确认规则。

## 前置检查

1. 当前目录必须是 Git 仓库；多仓库需求需要按 spec/plan/tasks 识别涉及仓库，逐仓执行本流程，最后汇总。
2. 执行 `command -v ocr` 与 `ocr --version`。若 CLI 不存在，停止并提示安装，不得静默降级成另一套未披露流程。
3. 若同目录存在 `custome_rule.md`，先完整读取，将其作为高于通用规则的项目评审规则。
4. 默认评审当前分支相对最新远程 `prod` 的变更：先执行 `git fetch origin prod`，然后使用 `origin/prod...HEAD`。只有用户明确要求 workspace/working copy 时，才评审 staged、unstaged 和 untracked 文件。

## 固定流程

### Step 1：获取结构化评审范围

默认分支评审：

```bash
ocr delegate preview --format json --from origin/prod --to HEAD
```

用户明确要求工作区评审时：

```bash
ocr delegate preview --format json
```

必须保存并解析完整输出，记录：仓库、baseline、target、模式、文件清单及匹配规则。不得用 `head`/`tail` 截断输出。

### Step 2：由 Git 获取精准 Diff

根据 preview 返回的模式和 refs 构造本地 Git 命令：

- 分支范围：`git diff --find-renames --unified=80 origin/prod...HEAD -- <preview文件清单>`
- 指定 from/to：`git diff --find-renames --unified=80 <from>...<to> -- <preview文件清单>`
- 单提交：`git show --find-renames --format=fuller --unified=80 <commit> -- <preview文件清单>`
- 工作区：分别读取 `git diff --unified=80`、`git diff --cached --unified=80`；对未跟踪文件使用 Read 完整读取。

Diff 较大时按文件分批读取，但所有 preview 文件必须覆盖；不得因输出长度静默漏评。

### Step 3：获取文件专属规则

对 preview 中的代码文件批量执行：

```bash
ocr delegate rule --format json --from origin/prod --to HEAD <file1> <file2> ...
```

若为工作区模式则不传 from/to。将输出规则与 `custome_rule.md` 合并；冲突时本地自定义规则优先。

### Step 4：宿主模型执行评审

基于以下材料由当前 Claude/Codex 模型独立评审：

- 业务背景与 spec/plan/tasks/data-model
- preview 文件范围
- Git 精准 Diff 与必要上下文
- delegate rule 输出
- `custome_rule.md`

至少检查：需求覆盖、正确性、数据模型、边界与并发、事务边界、性能、安全与敏感信息、兼容性、测试覆盖、代码质量。

每个问题必须包含：严重级别、文件路径与行号、可复现失败场景、影响、可执行修复建议。过滤没有具体失败场景的泛化建议和纯样式噪声。

## 输出要求

生成中文 Markdown 报告，至少包含：

1. 评审范围（逐仓 baseline/target/模式/文件数）
2. 执行命令（只列实际执行过的 delegate/git 命令）
3. P0/P1/P2 问题（路径+行号+失败场景+建议）
4. 通过项（覆盖的需求与关键规则）
5. 遗留风险（未编译、未测试、未覆盖仓库等）

若没有 P0/P1/P2 问题，明确写“评审通过，未发现可验证的高价值问题”，不得为了凑数输出问题。

## 异常处理

- 非 Git 目录：停止并指出正确仓库根目录。
- preview 无变更：报告当前范围无待评审变更。
- delegate 命令失败：允许按相同参数重试一次；仍失败则报告具体错误并停止，不调用 `ocr review` 兜底。
- Skill 未在宿主注册：上层流程必须直接 Read 本文件及 `custome_rule.md` 后按本流程执行，不得误报技能不存在。
