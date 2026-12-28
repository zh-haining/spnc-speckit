---
name: speckit-clarify
description: Identify underspecified areas in the current feature spec. 强制使用 grill-with-docs
  技能（必须先读 grill-with-docs/SKILL.md，再依次读 grilling + domain-modeling），逐个提问澄清并回写 spec，同步产出
  ADR 与 glossary。
argument-hint: "Optional areas to clarify in the spec"
compatibility: Requires spec-kit project structure with .specify/ directory
metadata:
  author: github-spec-kit
  source: preset:letsvan-prd-workflow
user-invocable: true
disable-model-invocation: false
---

# Speckit Clarify Skill

## User Input

```text
$ARGUMENTS
```

You **MUST** consider the user input before proceeding (if not empty).

## Step 0: 加载已生成的 spec.md 和方案文档

1. 读取 `.specify/feature.json` 获取 `feature_directory`，再读取 `SPECIFY_FEATURE_DIRECTORY/spec.md`，这是本次澄清的对象。
2. 如果 specify 阶段用户传入了本地方案文档路径（在对话历史或 feature.json 中可查），一并读取作为先验约束。方案文档中的业务边界、数据模型、非功能需求必须被遵守，不得与 spec 冲突。
3. 若找不到方案文档，正常进入 Step 1。

## Step 1: 加载 grill-with-docs 技能（强制，不可跳过）

**在发起任何提问之前，必须执行以下动作，不允许只借格式不读技能文件：**

1. 找到 `grill-with-docs` 技能（用户级技能，位于 `~/.agents/skills/grill-with-docs/`；如果 Codex 环境有技能加载机制，使用该机制加载名为 `grill-with-docs` 的技能）。
2. **完整读取 `grill-with-docs/SKILL.md` 文件内容**，理解其定义：
   - grill-with-docs 的定义是："A relentless interview to sharpen a plan or design, which also creates docs (ADR's and glossary) as we go."
   - 它的执行方式是："Run a `/grilling` session, using the `/domain-modeling` skill."
3. 因此，必须**依次完成**：
   a. 找到并完整读取 `grilling/SKILL.md`（`~/.agents/skills/grilling/`），按其中规则执行访谈：
      - "Interview me relentlessly about every aspect"
      - "Walk down each branch of the decision tree"
      - **一次只问一个问题，等待反馈再继续**
      - facts 自己查，decisions 问用户
      - 未确认达成一致前不行动
   b. 找到并完整读取 `domain-modeling/SKILL.md`（`~/.agents/skills/domain-modeling/`），在澄清过程中同步维护领域模型：产出/更新领域术语表、`docs/adr/` 架构决策记录与 glossary。
4. 若任一技能未找到，**明确告知用户**"grill-with-docs 或其依赖技能（grilling / domain-modeling）未找到"，并回退到默认 clarify 流程，同时在结果中标注本次未使用 grill-with-docs。

## Step 2: 澄清（严格按 grill-with-docs / grilling 规则）

对当前 spec 中模糊、缺失、有歧义的部分，按 grill-with-docs 定义的规则逐项澄清：

1. **一次只问一个问题**，等待用户回答后再问下一个。
2. **不设问题数量上限**。一直追问，直到 grilling 技能认为 spec 中已没有未决的歧义/缺失/冲突（即 grilling 会话自然结束）。不要主动停下来凑数，也不要自行判定"已澄清完毕"。
3. 每轮回答后，重新扫描 spec.md，判断是否还有新的模糊点或被回答引出的新问题，有就继续问下一个。
4. 每个问题必须：
   - 以 `**Question:** ...?` 开头
   - 紧接一句「为什么这个决策重要」
   - 给出**推荐答案**（multiple-choice 选项或 ≤5 词的短答），
     **A. [推荐方案]** — [一句话说明为什么推荐]
     **B. [备选方案1]** — [一句话说明]
     **C. [备选方案2]** — [一句话说明]
5. **能查则不问**：任何可通过检查代码库、配置、已有流程、数据库 schema、spec.md 已写明内容得到的事实，自己查证，不占用提问名额。
6. 优先澄清影响 scope / 数据模型 / 架构 / 验收测试的高影响项。
7. 对每个确认的答案，**回写到 spec.md 对应位置**，并标记 `[CLARIFIED: ...]`。

## Step 3: 产出 ADR 与术语表

按 domain-modeling 的规则：

- 澄清过程中涉及的关键决策 → 记录到 `SPECIFY_FEATURE_DIRECTORY/decisions/`（ADR，每个决策一个文件）
- 涉及的领域术语 → 维护到 `SPECIFY_FEATURE_DIRECTORY/glossary.md`
- 若本次无重大决策，可跳过并在结果中说明

## 其余流程

沿用默认 speckit-clarify 的质量校验与收尾逻辑。
