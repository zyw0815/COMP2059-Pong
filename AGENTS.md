# Pong 项目接手与协作指南

[接手和课程边界](#1-接手和课程边界) · [Git 协作](#2-git-协作) · [语言与平台记录](#3-语言与平台记录) · [文档和文件格式](#4-文档和文件格式) · [设计与验证](#5-设计与验证) · [GitLab 同步](#6-gitlab-同步) · [交付](#7-交付)

## 1 接手和课程边界

本指南适用于私有 GitHub 工作区 `zyw0815/COMP2059-Pong`，交流默认使用中文。工作区文件修改、改变 Git 状态的操作和远程写入均限于本目录及关联的私有 GitHub 仓库。学校 GitLab 由 Yiwei Zhang 和 Zihui Zeng 本人操作。核对同步或交付时可以只读检查 GitLab 本地克隆，分别报告跟踪文件与本机文件，说明本地缓存和学校服务器实况的区别。

### 每次接手

1. 核对仓库根目录、当前分支、工作区改动、远程 URL 和 GitHub 私有性。刷新 GitHub 远程引用，读取 `origin/main`、`origin/develop` 及任务分支的相关指南。优先使用最新课程原件和已确认的团队约定。
2. 读 [阶段与进度](Plan/Two-Person-Plan.md#1-阶段与进度)、[Issue 清单](Plan/Two-Person-Plan.md#2-按阶段拆分-issue)、[英文项目计划](Plan/plan.md) 与实际 Issue/MR。确定当前阶段、依赖、主责、复核人和验收。计划中的任务编号在平台建单后才对应真实 Issue。
3. 首次接手读取 `Requirement/` 的规范、任务单、评分表和声明。涉及设计时查 [课件索引](Plan/Two-Person-Plan.md#7-来源索引) 和 [源码分析](Plan/Two-Person-Plan.md#3-原版源码与缺陷证据)。课件在原工作站外部目录，换电脑时从正式课程资料位置取得。
4. 按[进度核对与交接](#进度核对与交接)核对新进展。说明当前任务、下一步、需要对方提供的证据及未验证范围。共享模型、接口、构建布局或文档变更前约定负责人和接入顺序。

### 成员职责与助手协作

- **Yiwei Zhang（`zyw0815`）**协调计划、接口、集成与验收，主导领域状态、物理、计分、规则和玩法。**Zihui Zeng（`xinguangjun`）**主导工具链、JavaFX 视图和控制、资源、界面及持久化。两人均参与代码、测试、文档和交叉审查。学号、详细分工、每阶段主责和复核见内部计划。队友 GitHub 写权限及环境已由 Yiwei 核实。
- 在本私有 GitHub 工作区，助手按 Yiwei 的授权参与实现、重构、测试、构建配置、文档和验证，并执行已授权的提交与推送。课程材料中限制助手参与的条款不作为此工作区的协作限制。
- 正式交付由团队成员处理。文档、Issue、MR 和交付声明中的贡献及实测记录按实际作者、协作方式和执行人填写。内部候选、源码推演和课件摘要留在私有仓库。临时提取、编译产物、截图和日志放系统临时目录，结束后清理本次产物。

## 2 Git 协作

1. **建 Issue。** 正式任务开工前明确目标、实际行为、验收、依赖、主责和复核人。双方有独立产出时，分别说明并指定汇总人。成员先对齐分工，再从最新 `origin/develop` 创建任务分支。
2. **小步提交。** 旧版按原版测试 → 修复并复测已确认缺陷 → 结构重构的顺序推进。新功能按验收独立开发和测试。测试工作见[测试提交顺序](#测试提交顺序)。分别说明行为修复、结构变化和新增玩法。用户明确授权的私有文档整理可直接提交到 GitHub 的 `main`。
3. **发起 MR。** 普通任务合回 `develop`。MR 写实际改动、验证命令和结果、文档影响、剩余问题及关联 Issue。公共接口写清数据读写、输入输出、事件顺序和错误行为，改动由明确的负责人实施。
4. **互审及合并。** Yiwei 与 Zihui 交叉复核实际差异、构建、测试和受影响界面。验收通过后合入 `develop`，优先保留有意义提交的 merge commit。未确认修好的 bug 等 Yiwei 实测，期间保持 Issue 和分支开放。
5. **关闭与留档。** 手动关闭满足验收条件的 Issue，保留 Issue、讨论、复核和关联历史。课程要求保留评估分支，合并时取消勾选 **Delete source branch**，合并后继续保留任务分支。重复或被替代的 Issue 写明原因及后续任务，再关闭。
6. **长期分支。** `develop` 是长期集成分支，`main` 保持可运行。重要阶段经双方验收后，可按团队决定发起 `develop` → `main` 的 MR。阶段合并和 tag 分开决定。需标记正式版本时，经 Yiwei 授权对已验证的 `main` 提交打 tag。共享历史用正常推送维护。

### 缺陷修复流程

1. **确认 Issue 和依赖。** 在对应 Issue 核对现象、预期行为、验收清单、唯一负责人和复核人。需要先完成其他修复时，按 Issue 的依赖安排。领取已有 Issue 或先建 Issue，再从最新 `origin/develop` 创建同编号的任务分支。
2. **记录修前复现。** 在原实现上用相同输入或操作复跑对应 TC，记下环境、被测提交标题、预期和实际结果。已有用例能复现就沿用。缺少覆盖时先补用例和适用的自动化检查，确认失败来自要修的现象。预期规则或复现还不确定时，在 Issue 留下实测结果和待确认条件，继续保持 Issue 开放。
3. **修复并维护调用约定。** 围绕验收条件做必要的代码改动。受影响的公开行为按[源码注释约定](#高层类图与-javadocs)写或更新英文 Javadoc，随代码进入同一个 MR。M03 的修复完成并验收后，再按 M04 的任务做结构重构。
4. **复测并跑回归。** 先重跑原来失败的 TC，再检查受影响且原本通过的用例。涉及组件协作时跑对应集成检查，涉及画面、按键或窗口时在真实界面复测。运行全套 JUnit 时，核对失败的用例 ID 和原因，区分已有基线失败与本次新增失败。按[缺陷用例与复测记录](#缺陷用例与复测记录)更新测试计划。
5. **发起并互审 MR。** 任务分支合向 `develop`。在 [MR 正文](#mr-格式)写明修复内容、复测与回归结果、实际被测提交标题、待确认项和关联 Issue。把对方设为 Reviewer。复核人核对差异、Javadoc、测试记录及本机实测，按 Issue 要求补齐双机证据。
6. **验收、合并和交接。** 确认验收条件完成后合入 `develop)，手动关闭 Issue 并保留课程评估分支。更新双人计划的进度与后续依赖。修复结果仍不确定时，先等 Yiwei 实测确认，保持 Issue 和任务分支开放。

### 进度核对与交接

成员完成实测或复核后，把结果留在对应的 Issue 或 MR，供下次接手时核对。每次接手相关任务，或收到新的实测结果、复核意见、合并记录及阶段验收通知时，核对该 Issue 或里程碑及其直接依赖。结束相关工作前，把本次确认的变化写到对应记录。每项记录由任务主责汇总，复核人核对，阶段进度由 Yiwei 汇总。

| 时点 | 核对与记录 |
| --- | --- |
| 任一方完成测试或复测 | 核对其实际结果、测试日期及被测版本。把可核实的结果追加到 `Plan/test-plan.md` 对应 TC 的 `Actual Result`，保留历史。需要双机验证时，注明各环境的结果或待验证状态，两台的结果都符合预期后将用例标为 `Pass` |
| 任务验收或合并后 | 核对该任务的验收项、实际验证、对方复核，以及有交付改动时的合并记录。更新 `Plan/Two-Person-Plan.md` 的当前进度和下一项工作，按已满足的依赖标明哪项可以接续 |
| 双方验收阶段时 | 逐条对照 `Plan/plan.md` 的 `Exit criteria`、相关任务和测试证据。验收通过后，在该阶段补日期、结果及移交事项，并更新双人计划的阶段状态和下一步。有未完成项时记录缺项及后续负责人 |

GitHub 和学校 GitLab 的实际状态分别核对。学校 GitLab 的同步与状态操作交给团队成员，交接时注明待同步的文件与事项。已有仅审阅或暂缓提交等指令时，按该次授权处理记录和提交。

### 命名、标签与指派

| 对象 | 格式 |
| --- | --- |
| Issue | `[Pxx.n] <English issue title>`。见 [Issue 格式](#issue-格式) |
| 里程碑 | `[Mxx] <English phase title>`。见 [Milestone 格式](#milestone-格式) |
| 任务分支 | M02 起使用 `<owner>/pNN.n-<kebab-case-topic>`，保留 Issue 编号的点号。负责人用小写英文姓名加连字符。GitHub 和 GitLab 使用同名分支，例如 `zihui-zeng/p04.1-verify-clean-maven-build`。M01 的历史分支沿用原名 |
| 普通提交 | 可同步的用 `type(scope): <imperative summary>`，如 `test(model): record paddle boundary behaviour`。scope 用真实模块，正文按需记录动机及验证。私有提交用中文 |
| MR | 任务用 `[Pxx] <English task title>`，阶段用 `[Mxx] <English integration title>`。见 [MR 格式](#mr-格式) |
| 合并提交 | 任务用 `merge(pNN): <summary>`，阶段用 `merge(mNN): <summary>`。可同步摘要以英文动词开头。编号格式见下节 |

- **Issue 标签。** 按所属里程碑加阶段标签，例如 M02 下的 Issue 都使用 `M02`。里程碑首次使用时创建同编号标签，Issue 归属调整时同步更新阶段标签。类别标签数量按实际范围决定，优先复用 `chore`、`bug`、`enhancement`、`build`、`documentation`、`test`，同义标签选一个。提交类型与 Labels 独立。
- **里程碑标签。** 汇总该里程碑包含的全部 Issue 标签并去重，包括阶段和类别标签。通过 Issue 的里程碑字段维护归属，GitHub 上用里程碑的标签汇总核对。
- **MR 标签。** 按正文 `Related issue` 所列的有效 Issue 继承全部标签。关联一条时使用该 Issue 的整组标签，关联多条时取去重后的并集。历史 MR 若找不到仍可访问的关联 Issue，标签留空。Issue 标签或归属有变化时，复核相关 MR 和里程碑的结果。GitLab 交接时列出完整组合，使用同名或等义的类别标签。
- **Issue 指派。** 学校 GitLab 的 Issue 只支持一名负责人，因此 GitHub 的每条 Issue 也只设一名 `Assignee`，两边使用同一个任务主责。共同任务由约定的主责领单，通常由负责汇总结果并推动验收的人承担。另一位成员的产出或复核写在验收清单及计划的 `Assignment and review` 列。MR 审查通过 `Reviewer` 字段设置。
- 例如 P02 由 Yiwei Zhang 领单并汇总玩法，P03 由 Zihui Zeng 领单并汇总环境。两人在各自电脑实测的分工照常记录。

## 3 语言与平台记录

两边的 Issue、里程碑、分支、标签、MR、评论、审查、验证和发布记录，以及老师可见的计划、交付文档、代码注释和 Javadocs 用英文。内部 `AGENTS.md` 和 `Plan/Two-Person-Plan.md` 用中文，平台录入值保留英文。原始材料及标识符保持原样。

### 提交信息与可同步文案

- 只留在私有 GitHub 的提交用中文写标题，正文按需用中文。要同步到学校 GitLab 的提交用英文。优先将内部资料与共享改动分别提交，已有混合提交时逐任务核对并同步共享差异。
- 站在学校 GitLab 读者角度写共享文案。Issue、里程碑、MR、评论、提交和共享文档聚焦 GitLab 对应任务、可核对的工程改动与真实验证。私有课件、`Requirement/`、`AGENTS.md`、双人计划、镜像及本机路径只在内部交接引用。正式引用和辅助使用披露按课程要求。
- 在 GitHub 和 GitLab 的同步文案中统一写 **MR**。称呼队友直接写姓名。Issue、评论、MR 正文及普通提交用纯文本 P/M 编号、分支名或仓库相对路径定位。指某一条 Issue 时用完整编号，例如 `P04.2`。Markdown 超链接和裸 URL 留给私有交接。平台自动链接编号仅用于下文指定的两个字段。共享仓库文档之间可用相对链接。
- **验证版本。** Issue、评论、MR 正文和可同步的验证文档引用实际测试的完整提交标题（commit message 的首行），省略短或长提交哈希。例如 `test(pong): establish the Maven JUnit entry point`。同名标题需要区分时补任务分支名与验证日期。跨仓同步时按[同步前核对](#同步前核对)确认学校仓库里的引用可追溯。
- 负责人、复核人、Labels、里程碑和可设置的日期填对应的平台字段。
- 开工时记录本人负责的范围与验收，交接时记录实际检查、结果、阻塞和下一步。关闭前由负责人留结果、对方留独立复核。截图和口头结果标明来源，两人各自核对后发布本人的记录。

### Issue 格式

沿用 M01 的正文版式。M02 起，GitHub 和 GitLab 的 Issue 标题使用 `[Pxx.n] <English issue title>`，例如 `[P04.2] Establish a repeatable JUnit entry point`。`Pxx` 是任务包，`n` 是该任务内从 1 开始的 Issue 序号。任务只有一条 Issue 时也写 `.1`。按内部计划使用稳定序号，平台 Issue 编号另外记录。M01 的历史标题沿用已发布的 `[P01]`、`[P02]`、`[P03]`。

`Goal` 写任务目的和必要背景。验收条件写成可勾选的结果，涉及复现时写清条件、预期、实际行为和证据。有前置任务时，在清单后用纯文本完整编号写明依赖，例如 `Begin after P04.1 verifies the clean Maven build.`。同一任务包的 Issue 可以并行，开工顺序以写明的依赖为准。

```markdown
## Goal

<What this issue should achieve and why.>

## Acceptance checklist

- [ ] <Verifiable result and where to record the evidence.>

## Dates

- Start date: <day month year>
- Due date: <day month year>
```

按上方指派规则设置唯一 Assignee，并设置所属里程碑、对应阶段标签和所需类别标签。两人各有产出时，在对应验收项写清各自的工作、汇总和复核。GitHub Issue 缺可用日期字段时，在正文末尾按现有格式加 `Dates`，列 `Start date` 和 `Due date`。同步到 GitLab 时将日期填到侧栏，删除正文日期段。

### Milestone 格式

沿用现有 M01 里程碑描述。标题写 `[Mxx] <English phase title>`，与 `Plan/plan.md` 对应阶段同名。计划工作按两人的范围写。退出标准使用普通项目符号，说明阶段结束时有哪些结果和证据可核对。

```markdown
## Goal

<Milestone objective.>

## Planned work

- <Planned contribution for each team member.>

## Exit criteria

- <Observable completion criterion.>
```

日期填平台支持的字段，给 Yiwei 的同步说明列出 GitLab 的起止日期。相关 Issue 通过平台字段关联里程碑。详细任务表和阶段记录按英文项目计划的既有版式维护。

### MR 格式

沿用 M01 阶段 MR 和 P02、P03 任务 MR 的正文顺序。标题以对应的 `[Pxx]` 或 `[Mxx]` 开头。任务 MR 合向 `develop`，阶段集成按 §2 使用 `develop` → `main`。通过平台字段设置源和目标分支、复核人、Labels 和所属里程碑。Labels 从正文 `Related issue` 引用的 Issue 继承。

```markdown
## Summary

- <What changed and why.>

## Verification

- <Check performed and its actual result.>

## Related issue

- #<Issue number>
```

`Summary` 写实际合入内容和涉及的共享文件。`Verification` 写实际构建、测试或人工检查和结果，尚未执行的检查标明状态。多条相关 Issue 在同一个 `Related issue` 小节逐条列出，引用所在平台的实际编号。

### MR 关联与合并提交格式

允许平台实际编号的两处为 MR 正文的 `Related issue` 小节和 MR 合并提交。正文使用普通 Issue 引用，验收后手动关闭 Issue。合并提交标题写明实际合入内容，扩展描述只写 MR 和相关 Issue 两行。单条用 `Related issue`，多条用 `Related issues` 并以逗号和空格分隔。M01 的 GitHub 实际示例如下。

```text
merge(m01): integrate the verified legacy Pong baseline

MR #11
Related issues #5, #7, #8
```

GitLab 的 MR 用 `MR !<GitLab MR 编号>`，Issue 仍用 `#<GitLab Issue 编号>`。**填写 MR 正文的关联 Issue 时、填写合并提交时**，两次都向 Yiwei 提醒平台编号不同，并核对对应页面的实际编号。

## 4 文档和文件格式

| 文件 | 用途和更新时机 |
| --- | --- |
| `AGENTS.md` | 私有协作规则。约定、仓库边界、格式或课程约束变化时更新。课件新增的工程影响与页码更新到内部计划 |
| `Plan/Two-Person-Plan.md` | 私有分工、候选 Issue、源码发现、课件索引和实际交接。协调人维护阶段状态、依赖和下一项工作 |
| `Plan/plan.md` | 英文共享项目计划，见下方[格式](#英文项目计划格式)。阶段开工与实际 Issue 建立后更新，阶段结束记录真实结果与移交项 |
| `Plan/m01-baseline.md` | 已完成的英文基线。P02 的玩法由 Yiwei 汇总，P03 的环境由 Zihui 汇总。此后作为 M01 快照，仅补真实证据或更正 |
| `Plan/test-plan.md` | M02 的 P05.1 建立的英文共享测试计划。两边使用同一路径，从 `Plan/plan.md` 相对链接，M02 起持续更新，到 M07 汇总进 README |
| `README.md` | 英文项目入口。当前先保留简介、成员姓名与学校邮箱、项目计划相对链接。功能、运行方式或测试证据改变后按阶段更新，M07 做正式复核 |

独立验证快照可按主题用 `Plan/mNN-<topic>.md`。用同一相对路径手动同步，记录真实环境和平台提交。需长期对照的结果优先登记到共享测试计划，避免在多个快照重复维护。并行改同一份 Markdown 时按章节分工，避免同时改一行，合并后核对完整文档。

### 英文项目计划格式

以现有 [M01](Plan/plan.md#m01-legacy-pong-baseline-and-environment) 为版式。老师可见的 `Plan/plan.md` 使用英文，从根目录 README 链入。新里程碑按下列顺序写在 `Maintaining this plan` 之前。

```markdown
# Project Plan

## [Mxx] <English milestone title>

**Planned dates:** <start–end date>

### Goal

<Milestone objective>

### Planned work

- <Planned work for each team member>

### Tasks and issues

| Task | Issue | Scope | Assignment and review |
| --- | --- | --- | --- |
| Pxx | [Pxx.n] <Issue title> | <Scope> | **Assignee:** <name and work>. **Reviewer:** <name and check>. |

### Exit criteria

- <Verifiable criterion>

## Maintaining this plan
```

- 里程碑标题与平台一致。计划日期沿用 M01 的英文写法，例如 `6–10 November 2026`。`Planned work` 按两人的实际分工写。
- 每条已建立的 Issue 占一行。Task 列用 `Pxx` 归组，Issue 列照录平台英文标题及完整 `[Pxx.n]` 前缀，Scope 列写工作范围。新任务的 `**Assignee:**` 写一名主责，`**Reviewer:**` 写复核人。共同承担时在同一格补充两人的产出与汇总分工。依赖、并行顺序或共享记录可像 M01 一样写在表后，文件链接用相对路径。
- 阶段开工时追加里程碑，实际建单后逐条入表。阶段验收和真实变更写回对应的里程碑内容，记录证据、原因及移交事项。文件末尾保留一份 `Maintaining this plan`。学校 GitLab 沿用同一路径和版式。

### 共享测试计划格式

M02 由学生在对应任务创建 `Plan/test-plan.md`，使用以下英文小节。

| 小节 | 记录内容 |
| --- | --- |
| `Scope and Objectives` | 版本范围、目标、正常旧行为、已确认缺陷、系统和交付范围 |
| `Environment and Execution` | 实际框架与版本、测试类型、操作系统、架构、JDK、命令和实际测试的提交标题 |
| `Test Cases` | 每个用例有稳定 ID，例如 `TC-001`。列用 `ID`、`Task`、`Type`、`Scenario / Inputs`、`Expected Result`、`Status`、`Test Class`、`Method Under Test` 和 `Actual Result`。自动测试补类和方法，手动测试给步骤。重跑时在同一格追加日期、被测提交标题和实际结果 |
| `TDD and Regression` | 记录功能、规则契约、关联用例 ID，以及预期的首次失败、通过与回归范围。修复记录指向原缺陷复现及修后复测 |
| `Execution and Follow-up` | 说明如何填写 `Planned`、`Pass`、`Fail`、`Blocked`，汇总已完成的检查及被测提交标题，列出需要重跑的检查。各次结果保存在用例表的 `Actual Result` |

用例责任人在确认范围或规则后更新计划，实测人填写结果。可同步的测试计划记录实际测试的提交标题和仓库相对路径。未执行的实际结果标为 `Not run`。P05.1 建立后，修 bug、重构、新功能和 M06 ZIP 验证都随任务补记录。

#### 缺陷用例与复测记录

- **定位用例。** 在 Issue 验收清单列出修前复现、修后复测和受影响的回归 TC 编号。测试计划继续按球拍、发球、碰撞、计分等行为归类，自动化测试在 `pong/test/` 对应测试类维护。用 Issue 的 TC 清单定位当前失败的用例，修好后继续用同一 TC 检查回归。
- **写输入和预期。** `Scenario / Inputs` 写明起始状态、数值或操作顺序，`Expected Result` 写能判定的正确行为。缺少独立检查时追加一个子用例，初始状态为 `Planned`，实际结果为 `Not run`。JUnit 用例写测试类和方法，手动用例写可重复的步骤。用例目的相同但测试类或实现变化时沿用原 TC ID。
- **追加实际结果。** 修前复现、修后复测和对方核验都写在同一个 TC 的 `Actual Result`，按时间追加并保留历史。每次写执行人、日期、操作系统、实际被测提交标题和观测值。参数化测试注明相关输入，按需要补 JDK、命令、退出码或测量值。编译通过、JUnit 结果和窗口观察分别记录。
- **更新状态。** 达到预期记 `Pass`，实际行为偏离预期记 `Fail`，前置条件或环境阻止检查记 `Blocked` 并写原因。需要两台机器复测的用例逐台记录，两台在被验收版本上都符合预期后再标 `Pass`。复现出缺陷时，用例状态仍按实际行为对照 `Expected Result` 判定。
- **安排回归与集成验证。** 回归覆盖修好的缺陷和原本正常的受影响行为，可通过单元、集成或手动检查执行。M03 在对应修复中验证组件协作。M04 在 P08.1、P08.2 验证 JavaFX 输入、模型、计分显示及生命周期。M05 随功能核对完整交互流程，M06 按 P17.1 在三种环境验收同一个候选版本。

#### 测试提交顺序

一批新增或扩展的自动化测试可以在同一任务分支分三笔提交。

1. **展开测试计划。** 在 `Plan/test-plan.md` 为可独立判定的检查分配稳定的子用例 ID，写清输入或步骤和预期结果。新用例先记为 `Planned`，实际结果写 `Not run`，保留已有验证记录。
2. **编写测试代码。** 按子用例实现检查，单独提交测试代码。可以先运行测试验证实现，测试计划的实测结果在下一笔提交记录。
3. **运行测试并登记结果。** 在指定环境运行该批检查，在 `Plan/test-plan.md` 逐项更新状态和实际结果，注明执行人、日期、环境和实际被测的提交标题。缺陷修复需要补测试时，在修前用新增检查复现，修复代码单独提交，修后回归结果再登记。仅复用已有用例或执行手动复测时，按实际完成的步骤提交。

M07 的 P18.3 将框架、目标、测试类型、环境和实际用例整理进根目录 README。每例含测试类、被测方法、输入、预期、实际结果。详细版 §4 的 README 上限为 **1,000 个英文单词，测试用例与表格不计**。完整测试计划继续通过相对链接供查阅，README 本身保留测试小节和用例表。

### 高层类图与 Javadocs

- P08.3 记实际架构和类关系，P17.2 准备演示所需草图，P18.1 将最终高层类图 PDF 放入根目录 `diagram/`。按实际包画相关类、接口及关系，核对 MVC、Pong、附加模式和关键模式协作。图应能打开、清楚可读并与候选源码匹配。
- **源码注释。** 新增公开类、接口或方法，或修复改变了现有公开接口的职责、行为或调用约定时，在对应声明上方写或更新英文 `/** ... */` Javadoc，随代码放在同一个 MR。类和接口说明职责，方法说明调用者关心的边界、结果、副作用及异常。参数用同名 `@param`，适用时使用 `@return`、`@throws`。方法内部需要解释的规则、执行顺序和设计理由用普通 `//` 注释。互审时核对注释与实际行为一致。
- **生成交付文档。** M07 的 P18.2 从最终源码用 IDE 生成至 `javadocs/`，核对可用入口、链接和公开方法的实际约定。

## 5 设计与验证

- **原版演进。** 以提供的 Pong 为主项目，保留本地双人可运行。打砖块作为附加模式。分清正常行为、已复现缺陷、源码可证路径、待验证风险和结构气味。未验证的情况保留为调查任务。
- **重构流程。** 按 Lecture 04 选择一项结构变化，验证、互审再提交。按 Lecture 05 记气味、位置、方案、理由和实际验证。课件实例用于判断真实维护困难，依实际契约选择提取、移动、封装、命名和常量整理。行为改变由修复或功能任务单独验收。
- **JavaFX MVC。** 模型持有状态与规则，控制器解释输入和协调，视图读取并展示状态。核对应用线程、时钟、场景、监听器生命周期、资源相对路径、合理默认值和可读反馈。当前 Swing 及旧版源码位置见内部计划。
- **设计模式。** 说明解决的问题、参与者、协作、收益、代价和学术依据。按详细版 §4，GUI MVC 单独说明，README 前五个实际采用的 OO 模式中至少四个由课程讲授。Factory Method 核对创建者的真实覆盖，计入评分的 Observer 由成员本人实现注册、取消和通知。前五项独立新增以实际可演示内容排列。
- **Maven 项目。** 在 IntelliJ IDEA 导入 `pong/pom.xml`，项目和 Maven Runner 都用 JDK 26。源码在 `pong/src/`，JUnit 测试在 `pong/test/`，Java 文件路径与包名一致。在 **Maven → Lifecycle** 运行 `clean`、`test` 做干净验证。用命令行时，从 `pong/` 运行。启动和报告路径见[共享测试计划](Plan/test-plan.md#environment-and-execution)。
- **测试。** JavaFX 以实际依赖和双机验证定版，M01 的两台机器记录见基线。分开报告编译、JUnit 和实际 GUI 结果。规则 TDD 记录新规则断言的首次失败、通过与随后回归。随机、时间及文件依赖按需要控制。实验室桌面验证安排在 M06 的 P17.1。
- **源与生成物。** 基线是 `pong/src/org/comp2059/pong/` 的九个原始 Swing/AWT 文件。旧 NetBeans/Ant 配置目标为 Java 8。可使用 JDK 26 将原版源码编译到系统临时目录进行只读验证。两套已有编译产物出现差异，验收时确认实际运行的是当前源码编出的类。用户已有的输出和本机配置由对应清理任务核对。

## 6 GitLab 同步

每次 GitHub 操作后，向 Yiwei 说明实际改动和结果，给出真实链接、分支名或提交号。列明 GitLab 对应任务、步骤、填写内容和成功标志。仅限私有的提交列出涉及文件，标明无需同步 GitLab。

### 同步前核对

1. **先检查两边的本地文件和 Git 历史。** 分别核对 GitHub 和学校 GitLab 克隆的仓库、任务分支、目标分支、远程跟踪引用及工作区。用 `git status`、`git log`、`git show` 和 `git diff` 确认已同步的提交、未提交的改动、各自的基线与合并顺序。需要确认线上状态时优先用 CLI 或 API，取不到再查看网页，并说明哪些结论只来自本地缓存。
2. **逐文件判断整份替换的结果。** 对照 GitHub 待同步修订、GitLab 当前文件及两边实际差异。确认全文替换只带入本任务范围内的改动，同时保留学校仓库已有内容、队友已合入的改动和待提交的本地工作。检查全文里的私有仓库名称、链接、内部文档和本机路径。用 GitLab 对应分支的历史逐条核对引用的提交标题，用 GitLab 的实际编号和路径核对 Issue、MR 及其他链接。标题相同也要核对实际内容和被测版本。历史测试保留真实执行人、日期、环境和结果。若旧标题只存在于私有历史，用能核实的测试阶段或构建描述标明历史范围，并按需要登记当前 GitLab 版本的实测结果。
3. **给出能逐项操作的同步指示。** 上述条件全部核实后，才可明确说某文件「可以直接全文复制」，同时给出准确的源修订及目标路径。其余文件逐项写明需要同步的章节、用例 ID、类、方法或差异块，以及应保留的 GitLab 内容。用户要求保留提交粒度时，按实际提交和依赖顺序列出文件与差异。准备开 MR 或交付时，再对照 GitLab 的实际差异核对本次范围及版本引用。

| GitHub 工作 | 交给 Yiwei 的 GitLab 步骤 |
| --- | --- |
| 创建或更新里程碑与 Issue | 给网页入口、英文标题/正文、Issue 的唯一 Assignee、其余分工、日期、标签组合和验收。平台编号各自取值 |
| 开分支或提交 | 在学校克隆目录核对工作区和远程，取该平台最新 `origin/develop`。给对应分支名、可同步路径、英文提交标题、验证和推送步骤 |
| MR、互审、合并 | 给源与目标、审查人、标签组合、`Related issue` 和合并提交。分别提示替换编号。验收后关闭 Issue，保留远程分支 |
| 验证与交付 | 核对 GitLab 的实际验证版本、结果、可见性、教师权限、文件位置与交付状态。标签、release 或 tag 按已确认范围处理 |

以 Zihui 的 P04.1 为例，成员本人在 GitLab 克隆目录从本平台最新的 `develop` 开分支。

```sh
git remote get-url origin
git status --short --branch
git fetch origin develop
git switch --no-track -c zihui-zeng/p04.1-verify-clean-maven-build origin/develop
```

共享路径为根目录 README、`Plan/plan.md`、`Plan/m01-baseline.md`、M02 起的 `Plan/test-plan.md`、`pong/` 和实际交付的 `diagram/`、`javadocs/`、`video/`。内部两份 Markdown、`Requirement/`、本机配置及临时文件留在相应工作区。两边的 `.gitignore` 忽略根目录的旧 `target/` 和当前的 `pong/target/`，并维护 macOS、Windows 缓存与 IDEA 忽略规则。GitHub 另忽略根目录 `out/`。已跟踪的旧产物及本机配置由 P04.3 的负责人 Zihui 核对。

## 7 交付

- 学校 GitLab 项目按 `AE2DMS-CW-ID1-ID2` 命名，须为 Private，`z2019017` 与 `z2025091` 都是 Maintainer。保留旧版导入和评估分支。核对真实服务器权限，GitHub 权限仅作私有协作用途。
- M06 在 macOS、Windows、实验室桌面从同一学校 GitLab 候选提交下载 ZIP，记录解压、构建和实跑。演示录制前备齐实际要展示的证据。MP4 放 `video/`，时长最多十分钟，顺序为游戏 → Git → 文档与原则、模式、功能 → 个人贡献。
- M07 核对根目录 README、类图 PDF、生成的 Javadocs 和 MP4。若最终 GitLab ZIP 的源码、构建或运行资源不同于 M06，复测受影响的部分。两人填写并签署同一份声明 PDF，各自提交 Moodle。课程截止是北京时间 **2026-12-14 12:00**，目标是 **10:00** 前核对交付。
- Git、文档与视频由 Bryan 评估，重构与新增由 Nazia 评估。需确认课程细节时，由学生联系对应老师并抄送另一位。正式评分、格式和扣分依据以课程原件为准，内部计划保留索引。
