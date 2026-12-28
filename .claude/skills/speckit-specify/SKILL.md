---
name: speckit-specify
description: Create spec from 双输入源：企微PRD链接(prd-read skill) + 本地方案文档md路径。两个源都读入后整合为
  feature description。
argument-hint: "Describe the feature you want to specify"
compatibility: Requires spec-kit project structure with .specify/ directory
metadata:
  author: github-spec-kit
  source: preset:letsvan-prd-workflow
user-invocable: true
disable-model-invocation: false
---

# Speckit Specify Skill

## User Input

```text
$ARGUMENTS
```

You **MUST** consider the user input before proceeding (if not empty).

## Step 0: 双源需求读取（本 preset 核心）

从用户输入中识别两类需求来源，**两类都要读取，缺一不可时要追问**：

### 来源 A：企微/腾讯文档 PRD 链接

检测输入中是否包含 `doc.weixin.qq.com` / `page.weixin.qq.com` / `drive.weixin.qq.com` 链接：

- **若包含**：调用已注册的 `prd-read` skill 读取该文档；Claude Code 项目技能路径为 `.claude/skills/prd-read`，Codex 技能路径为 `.agents/skills/prd-read`。1:1 保留原文结构（标题/表格/列表）
- **若读取失败/需要授权/链接无效**：向用户说明并停止，不静默跳过
- **PRD 定位**：这是**产品需求主体**，回答"要做什么、为什么做、验收标准"

### 来源 B：本地方案参考文档

检测输入中是否包含本地 Markdown 文件路径（以下任一形式）：

- 相对路径：`./docs/xxx.md`、`docs/xxx.md`、`specs/drafts/xxx.md`
- 绝对路径：`/Users/.../xxx.md`
- 多个路径用空格分隔

对每个路径：
- **直接 Read 文件内容**（不需要走 prd-read，本地文件直接读）
- **方案文档定位**：这是开发侧的技术参考，其中：
  - ✅ **要吸收进 spec 的**：业务边界补充、数据模型/表结构约束、非功能需求（性能/兼容性/权限）、已确认的技术约束
  - ❌ **不要直接写进 spec.md 的**：具体技术选型（框架/中间件）、实现步骤、代码结构——这些属于 plan/implement 阶段
- 如果路径不存在或读取失败，向用户报错并停止，不静默跳过

### 来源 C：用户自然语言补充

链接和文件路径之外的自然语言描述，作为**补充说明**（如"这个需求优先级 P1"、"只做 XX 不做 YY"）。

### 整合规则

1. 把三类来源合并为完整的 feature description：
   - PRD 原文为主体（保留结构，不做总结改写）
   - 方案文档中属于"业务边界/数据约束/非功能需求"的内容，**追加**到对应章节
   - 用户补充说明作为额外约束
2. 如果 PRD 和方案文档有**冲突**（比如 PRD 说要 A，方案文档写的是 B），**不要自行裁决**，在 spec.md 开头列一个「待澄清冲突」清单，留给 $speckit-clarify 阶段处理
3. 合并后，feature description 必须覆盖：用户角色、核心功能、业务规则、验收标准、非功能约束

## 其余流程

沿用默认 speckit-specify 的全部后续逻辑：生成短名 → 建 spec 目录 → 解析 spec-template → 写 spec.md → 质量校验 → 生成 checklists/requirements.md。

## 使用示例

用户执行（方案文档路径由用户在参数中传入，不固定）：

```text
$speckit-specify PRD: <企微链接> 方案: <本地方案md路径> 优先级P1，本期只做消息通知不做页面
```

其中 `<企微链接>` 和 `<本地方案md路径>` 都是用户运行时实际传入的值，你**必须**从 `$ARGUMENTS` 中解析出这两个真实值，不要假设任何固定路径。

你应：
1. 用 prd-read 读用户传入的企微链接
2. 用 Read 读用户传入的本地方案文档路径（可能是 1 个或多个）
3. 提取方案文档中的业务约束/数据模型/非功能需求
4. 三者合并后生成 spec.md

**如果用户没有传入企微链接，或没有传入本地方案文档路径**：向用户追问缺失的那一项，不要自行假设或跳过。
