# Pong 双人协作计划

这份计划供 Yiwei Zhang、Zihui Zeng 和各自的助手在私有 GitHub 交接。学校 GitLab 的英文项目计划从已确认、已建立的工作逐步整理，见 [Project Plan](plan.md)。排期使用北京时间，课程截止为 **2026-12-14 12:00**，团队目标是当日 **10:00** 前完成交付核对。

[阶段与进度](#1-阶段与进度) · [Issue 清单](#2-按阶段拆分-issue) · [源码发现](#3-原版源码与缺陷证据) · [课件与重构](#4-课件与重构依据) · [测试与交付](#5-测试和交付证据) · [分工与交接](#6-分工与交接)

## 1 阶段与进度

**当前进度：P08.3 已在 GitHub 合入 develop；P07.7 正在准备 M04 阶段 MR。** P08.3 已有 Zihui 的独立审核、合入 develop 后 132 项 CI 和原双机验证依据，TC-011.6 保持 Pass。P07.7 已将 main 历史纳入准备分支、补 main 的 CI 触发，并在合并前定稿共享项目计划的技术结果及测试计划的实际验证记录。正式审批、合并、main 合入后 CI 和 tag 在 MR／Actions／Git 留档，不为重复登记这些流程另补共享文档提交。准备 MR 合回 develop 后，再开 develop → main 的 M04 阶段 MR；经 Zihui 审核、合并并验证 main 后，才创建首个标签 `v0.1.0-m04`。保留长期 develop 和评估分支。学校侧任何修改或状态操作仍需另行授权。本机原 develop 输入与准备版各通过 132 项，工作流通过 Actionlint 1.7.12，准备 MR CI 通过 132 项；独立审核继续在准备 MR 中记录。

P08.3 的设计说明与类图输入见 [P08.3 MR](https://github.com/zyw0815/COMP2059-Pong/pull/63#mvc-design-and-class-diagram-inputs)，验证见[共享测试计划](test-plan.md#p083-verification-procedure)及 TC-011.6；候选引用和后续整理见 [README 引用与内部备忘待办](#readme-引用与内部备忘待办)。最终类图 PDF 留到 P18.1，候选 OO 模式仍按实际实现核对。21 个源码／测试／POM 输入与 P07.5 验收版一致。本机两轮干净套件各通过 132 项，严格 Javadoc、依赖方向和 608 规则独立扫描通过；原生输入配合只读观察器核对模型、画面和旧会话清理，另两次正式 Maven Exit／标题栏关闭均退出 0。实际方法与范围见[本机结果](test-plan.md#p083-macos-review-results)；独立结论见[P08.3 审阅记录](test-plan.md#p083-independent-review)。

### 已完成阶段与关键决定

| 阶段／任务 | 已确认结果与后续依据 |
| --- | --- |
| M01–M03 | 11 月 28 日完成修复后 Swing 双机验收，合入两边 main。Windows Maven 44 项专项及全套 143 项、macOS IDEA 全套 143 项通过；保留修前失败及原始环境，见[基线](m01-baseline.md)和[历史检查](test-plan.md#completed-checks) |
| P07.1–P07.3 | CI 改为无头全套 JUnit；会话边界与比分脱离静态 Swing 组件，定时与规则分开。11 月 30 日双机 147 项、12 月 1 日双机及 MR CI 148 项通过；原 Swing 验证是迁移历史 |
| P07.4、P08.1–P08.2 | 12 月 2 日完成几何／键位／样式分离及 JavaFX 可玩迁移，双机套件各 155 项；输入、计分、发球等待及清理成为后续回归契约 |
| P07.6 | 12 月 3 日验收。420 px/s 初版被 Yiwei 实玩判定过慢，改为双方认可的 600 px/s，保留 50 ms 恢复上限、小数行程、独立输入与失焦清除。新增断言先失败后通过，双机各 13 项专项及 161 项全套通过；旧步长和 420 px/s 结果保留为历史 |
| P07.5 | 12 月 4 日经 Zihui 批准及 Yiwei 授权后合入 GitHub develop，8 项验收完成并关闭 Issue，评估分支保留。JavaFX 成为唯一受支持入口；Swing 组件／计时器和专用兼容 API 退役，有效断言迁到模型／控制器。测试按责任整理为 9 类加 1 夹具、132 项，历史 TC 保留，不按数量删覆盖 |
| P07.5 质量与诊断 | 同配置 608 规则扫描由 38 条到零源码发现，严格 Javadoc 从 57 条警告到零。回溯 IDEA 原版基线是在实现后补扫，不能倒写为修前已执行；最终 Java 入口按真实框架调用登记。双机验收及扫描差异详见[质量记录](test-plan.md#p075-cleanup-and-static-analysis-checks)，35 个历史 Swing／旧步长用例标 Retired |

macOS 的一次正常退出出现 InvokeLaterDispatcher 线程异常，后续同源检查未复现。按[退出诊断](test-plan.md#p075-macos-shutdown-diagnostic)作为非阻塞项跟踪；上游相似栈只是线索，根因未确认，不能写成永久忽略或已证实与代码无关。若发生在玩法期间、妨碍关闭或出现非零退出，继续调查。完整实测和失败历史只在共享测试计划维护，内部计划保留任务结论与下一步。

| 编号与英文名称 | 北京时间 | 状态 | 完成条件 |
| --- | --- | --- | --- |
| M01 · Legacy Pong baseline and environment | 11/06–11/10 | GitHub 已关闭 | 两人分别运行旧版，汇总可复现行为、缺陷和环境差异，基线记录合入 `main` |
| M02 · Reproducible build and legacy tests | 11/11–11/21 | GitHub 已关闭，11 月 22 日合入 `main` | 两人在 macOS arm64 和 Windows x64 用同一 Maven 入口与 JDK 26 从干净检出运行 JUnit。已认可的旧版行为有回归，已确认缺陷有复现，英文测试计划开始维护 |
| M03 · Confirmed legacy defect fixes | 11/22–11/27 | 11 月 28 日完成双机验收并合入两边的 `main` | 逐项修复已确认的旧版缺陷。每项都有修前复现、修后结果和回归。对待验证问题给出实测结论或继续跟踪的理由 |
| M04 · Behaviour-preserving refactoring and JavaFX MVC | 11/29–12/03 | P07.1–P07.6、P08.1–P08.3 已合入 develop；P07.7 准备中，M04 待阶段级 MR 验收 | CI 执行全套 JUnit。不同尺寸的两局相互独立，模型可脱离界面测试。原双人 Pong 通过 JavaFX MVC 在两台电脑运行；连续输入、代码质量检查、设计和验证证据齐全 |
| M05 · Game features, UI and acceptance | 12/03–12/09 | 计划 | 课程必做界面与选定玩法同阶段开发、测试和互审。各项可独立演示，核对评分所需的设计证据，冻结交付范围 |
| M06 · Cross-platform verification and demonstration | 12/10–12/12 | 计划 | 同一学校 GitLab 候选提交的 ZIP 在 macOS、Windows、实验室桌面完成解压、构建和实跑。两人审核基于该版本的演示 |
| M07 · Final documentation and submission | 12/13–12/14 10:00 | 计划 | 类图 PDF、Javadocs、README、测试证据和视频与最终候选匹配，两人核对学校 GitLab 项目交付物 |

**推进顺序。** 旧版行为／缺陷复现 → 修复与复测 → 结构重构；M05 新功能随实现测试和互审，可断言规则采用 TDD。M06 先验同一 ZIP 再录制，M07 对运行相关变更补受影响复测。既定日期暂不调整。

## 2 按阶段拆分 Issue

`Pxx` 是任务包。M02 起，每条 Issue 标题使用完整的 `[Pxx.n]`，同一任务包内从 `.1` 编号。依赖指向具体 Issue，编号与平台实际 Issue 编号分别记录。按能独立分工、验证或合并的边界建单，同一结果下的测试情形放在验收清单里。M01–M04 已在 GitHub 建单。M05–M07 的英文标题为候选。

**分工读法。** 下表的 Yiwei 是 Yiwei Zhang，Zihui 是 Zihui Zeng。每条 Issue 在 GitHub 和学校 GitLab 都只指派一名主责。“主责 / 复核”左侧就是两边要设置的唯一 Assignee，右侧是复核人。共同任务在同一格注明两人的具体产出与汇总分工。已建单以平台标签为准，候选任务的标签按实际范围选取。开单时加所属里程碑的阶段标签，例如 `[P06.2]` 属于 M03，使用 `M03`。MR 和里程碑按[标签约定](../AGENTS.md#命名标签与指派)汇总关联 Issue 的标签。

### M01 · 原版基线

| 索引 | 实际 Issue | 分工与结果 |
| --- | --- | --- |
| P01.1 | [Verify repository setup and development workflow](https://github.com/zyw0815/COMP2059-Pong/issues/5) | Yiwei 领单并初始化，Zihui 复核。README 和英文计划入口已建立 |
| P02.1 | [Record the original Pong gameplay baseline](https://github.com/zyw0815/COMP2059-Pong/issues/7) | Yiwei 领单并汇总，Zihui 复核。两人各自实跑。记录启动、键位、边界、碰撞、计分、重置和关闭，两台机器均复现右球拍不可见 |
| P03.1 | [Verify both development environments](https://github.com/zyw0815/COMP2059-Pong/issues/8) | Zihui 领单并汇总，Yiwei 复核。两人各记本机环境。记录 JDK、IDE、可用工具和 JavaFX 检查，移交 P04 的干净构建 |

### M02 · 编写测试代码

GitHub [M02](https://github.com/zyw0815/COMP2059-Pong/milestone/3) 已发布。P04.1–P04.3 对应 Issue `#12`–`#14`，P05.1–P05.4 对应 `#15`–`#18`。

| 英文 Issue 标题 | 依赖 | 范围和验收 | 主责 / 复核 | 标签 |
| --- | --- | --- | --- | --- |
| [P04.1] Verify a clean Maven build on both development machines | P03.1 | 两边从同一提交的干净检出使用同一 Maven 入口。记录实际 Maven/JDK、架构、命令与退出码，确认由 JDK 26 编译源码并能运行原 Swing 入口。两套旧字节码不能充当编译结果 | Zihui / Yiwei | `build`, `test` |
| [P04.2] Establish a repeatable JUnit entry point | P04.1 | 两台机器用同一命令运行测试，能区分发现的测试数、通过、失败及报告。用常规构建入口运行无需窗口的用例，保存结果 | Zihui / Yiwei | `build`, `test` |
| [P04.3] Remove tracked build output and machine-specific metadata | P04.1 | 清点 18 个旧 `.class`、NetBeans 生成标记、个人项目属性与 GitLab 中仍跟踪的 IDEA 元数据。先确认边界，保留项目源文件、用户本机配置和历史。清理后重做干净构建并确认生成物不再进入暂存区 | Zihui / Yiwei | `build`, `chore` |
| [P05.1] Establish the shared test plan | P04.1 | 在两边的 `Plan/test-plan.md` 建英文测试计划，从 `Plan/plan.md` 链接。登记目标、框架、环境、用例 ID、验收方式与实际结果字段。首次列出 M02–M06 的测试范围和 TDD 候选，未执行项注明状态 | Yiwei / Zihui | `documentation`, `test` |
| [P05.2] Characterise legacy movement, collision and scoring | P04.2、P05.1 | 覆盖球拍边界、发球四种方向、正负速度、正常墙拍反弹、左右漏接、计分、重置和得分后的下一球。用受控输入分开记录旧行为和预期正确行为，右拍、限速及碰撞异常留可复查证据 | Yiwei / Zihui | `test` |
| [P05.3] Reproduce legacy input and window lifecycle issues | P04.2、P05.1 | 验证 Q/A、↑/↓、按住、同时输入、无关键、失焦恢复、重复 Start/Reset、窗口关闭和程序调用关闭。记录平台、提交、输入顺序和计时现象，区分窗口检查与 JUnit | Zihui / Yiwei | `test` |
| [P05.4] Review legacy defect evidence before starting fixes | P05.2–P05.3 | 对照 §3 核定缺陷范围。对可稳定复现的问题记录预期、实际、验证方式和归属。对极端状态采用受控且限时的复现，保留证据强度和未达到的条件 | Yiwei / Zihui。两人分别核对各自范围，Yiwei 汇总缺陷证据 | `test`, `documentation` |

### M03 · 修复已确认的旧版缺陷

GitHub [M03](https://github.com/zyw0815/COMP2059-Pong/milestone/4) 已发布。P06.1–P06.7 依次对应 Issue `#29`–`#35`。P06.8 对应 Issue `#42`。八项任务已合入 GitHub 的 `develop`，对应 Issue 均已关闭。

**P06.1 验收。** Zihui 审核工作流并确认 Windows 编译通过。11 月 23 日，MR 合入 `develop` 后自动触发 [Maven 编译检查](https://github.com/zyw0815/COMP2059-Pong/actions/runs/45105085077)。Ubuntu Runner 用 Temurin JDK 26 成功编译 9 个游戏源码和 9 个测试源码文件。确认 MR 和推送两种触发都已通过后关闭 Issue。

以下保留 M03 的立项范围、依赖及原排期。修前复现、修后验收和规则判断均已记录在共享测试计划。

**排期。** 11 月 22–23 日，Yiwei 启动 P06.1 [CI](#持续集成)和 P06.2 右球拍修复，Zihui 并行启动 P06.3 生命周期问题复现和 P06.4 限速与发球。24–25 日推进 P06.5–P06.7 中已具备条件的碰撞、计分和输入修复。P06.8 原计划于 26–27 日完成。Zihui 先在修前 Swing 基线上运行加强后的回归，于 27 日完成 Windows 修后验证。Yiwei 于 28 日完成 macOS 复核，确认 M04 使用的修复后行为基线。

| 英文 Issue 标题 | 依赖 | 范围和验收 | 主责 / 复核 | 标签 |
| --- | --- | --- | --- | --- |
| [P06.1] Add automated Maven build checks | P04.1、P04.2 | 在 CI 中用 JDK 26 和 `pong/pom.xml` 运行 `mvn test-compile`。验证面向 `develop` 的 MR 和合入后的 `develop` 均能显示构建结果。全套 JUnit 按[持续集成](#持续集成)的条件接入 | Yiwei / Zihui | `build`, `test` |
| [P06.2] Restore the right paddle and align the playable bounds | P05.2、P05.4 | A01、A08、A09。左右拍都在可玩区域，绘制与碰撞区域一致，两套键位可验证。核对有边框、奇数尺寸、居中和上下夹取。位置修复后回归墙、拍和左右计分 | Yiwei / Zihui | `bug`, `test` |
| [P06.3] Resolve verified startup, reset and close lifecycle defects | P05.3–P05.4 | A12、A19。检查 Swing 启动线程、创建窗口与显示顺序、重复 Start、窗口关闭和 `dispose()` 路径。按可复现问题修复，验证时钟和输入不残留，关闭一局后重开仍正常 | Zihui / Yiwei | `bug`, `test` |
| [P06.4] Correct directional speed limits and verify serves | P05.2、P05.4 | A02、A03。给定正负超限、等于限值和零速，确认同一限速契约。区分普通对打可达输入、受控方法输入和未来道具输入。随机速度幅值变化要有明确玩法依据，原发球方向和速度回归照常保留 | Zihui / Yiwei | `bug`, `test` |
| [P06.5] Resolve reproducible collision stalls and contact errors | P05.2、P05.4、P06.2 | A04、A05。覆盖重叠且零速、已离墙方向、墙角、球拍侧面、同 tick 多接触及高速漏碰。先确认哪种能复现，再验证处理会结束、碰撞与位移契约一致、命中不会误计分 | Yiwei / Zihui | `bug`, `test` |
| [P06.6] Correct scoring and serve transition defects | P05.2、P05.4、P06.2 | A06、A17。以左右漏接、方向与越界侧不一致、连续得分、计分后重置为样例。确认得分侧与次数、延迟语义、下一球何时移动、标签何时更新。课程的回合弹窗和比赛规则归 M05 | Yiwei / Zihui | `bug`, `test` |
| [P06.7] Fix reproduced keyboard and focus defects | P05.3、P05.4、P06.2 | A10、A18。复测按住一侧时按无关键、双方同时按键、同侧上下同时按、失焦后释放、Reset 后再次开局。确认可操作、无粘键、无意外额外移动，记录两台机器的差异 | Zihui / Yiwei | `bug`, `test` |
| [P06.8] Correct paddle movement in short playfields | P05.2、P06.2、P06.6、P06.7 | A09。球拍高于场地时将顶边固定在上界。球拍放得下且所选方向还有空间时，零步长按 1 像素处理。复跑 TC-004.15、TC-004.17、正常移动、夹取和禁用球拍用例。TC-006.38 的四种墙面与得分线组合要求越线后一 tick 才计分。TC-009.18 补 A/↓，断言发球等待期间按住后持续向下移动 | Zihui / Yiwei | `bug`, `test` |

### M04 · 小步重构与 JavaFX MVC

GitHub [M04](https://github.com/zyw0815/COMP2059-Pong/milestone/5)。下列 Issue 均使用 `M04`，表中另列类别标签。每项按[重构流程](../AGENTS.md#重构流程)登记对照行为、结构改动与实测结果。

| 英文 Issue 标题 | 计划日期 | 依赖 | 范围和验收 | 主责 / 复核 | 类别标签 |
| --- | --- | --- | --- | --- | --- |
| [P07.1] Run the full JUnit regression suite in CI · [#46](https://github.com/zyw0815/COMP2059-Pong/issues/46) | 11/29 | M03 验收 | 先保留当前 JDK 与编译目标，从干净 Runner 实际执行全套 JUnit。登记 143 项基线和各触发场景，通过后再核对是否设为合并条件。真实窗口验证单独记录 | Yiwei / Zihui | `build`, `test` |
| [P07.2] Isolate game sessions from Swing components · [#47](https://github.com/zyw0815/COMP2059-Pong/issues/47) | 11/29–11/30 | P07.1 | S02、S03、S05。保留不同尺寸双球桌修前复现。隔离边界、实体与比分，解除静态窗口、比分标签和球桌的循环依赖。第二局移动、计分、Reset、关闭时第一局保持独立。两人先确认状态读取、操作与生命周期契约 | Yiwei / Zihui | `bug`, `test` |
| [P07.3] Separate game rules from timing and lifecycle callbacks · [#48](https://github.com/zyw0815/COMP2059-Pong/issues/48) | 11/30–12/01 | P07.2 | S01、S05、S06。沿用 `BallContact`，分步拆接触计算、tick、计分及调度。用 TC-006.38/.39 检查计分顺序和同时接触后的运动，累计行程另测，卡死检查保留独立 JVM。待发球仍可操作球拍，关闭清理和再次启动各自验证 | Yiwei / Zihui | `chore`, `test` |
| [P07.4] Separate geometry, input bindings and presentation settings · [#49](https://github.com/zyw0815/COMP2059-Pong/issues/49) | 12/01 | P07.3 | S04、S07、S08、S11。封装几何并按职责归置规则、键位与样式。保留半径、位置、取整、碰撞形状和 TC-004.15/.17。检查双拍独立、反向键抵消、按住与松开、失焦和等待发球时输入 | Yiwei / Zihui | `chore`, `test` |
| [P08.1] Verify a JavaFX slice against the Pong model · [#50](https://github.com/zyw0815/COMP2059-Pong/issues/50) | 11/30–12/01 | P07.2 | 课程 JavaFX 工具链和首个可运行球桌切片。UI 画真实模型的球与球拍，键盘经过控制器进入同一模型，比分随之刷新。Windows 与 macOS 分别登记干净构建、启动与交互结果 | Zihui / Yiwei | `build`, `test` |
| [P08.2] Migrate the playable legacy flow to JavaFX MVC · [#51](https://github.com/zyw0815/COMP2059-Pong/issues/51) | 12/01–12/02 | P07.3、P07.4、P08.1 | 迁移双人可玩入口。核对应用线程、输入、绘制、计分及 1,500 ms 待发球，真实窗口验证焦点、Reset、重开与关闭。两人各自实测，检查计时与监听器释放 | Zihui / Yiwei | `chore`, `test` |
| [P07.6] Replace stepped paddle input with continuous movement · [#60](https://github.com/zyw0815/COMP2059-Pong/issues/60) | 12/02–12/03 | P08.2 | 记录 59 像素首步、250 ms 等待及 40 ms 重复的修前证据。JavaFX 采用按住状态和经过时间推进球拍，保留小数行程；验收无首跳、不同脉冲下等时等距、双拍独立、反向键抵消、失焦清除、边界、待发球输入、Reset 和离场。已验收速度 600 px/s，单次恢复上限 50 ms；Swing 原步长契约保留至 P07.5 核对 | Yiwei / Zihui | `bug`, `test` |
| [P07.5] Clean up legacy paths and resolve static-analysis findings · [#52](https://github.com/zyw0815/COMP2059-Pong/issues/52) | 12/03 | P07.4、P08.2、P07.6 | S06、S08–S10。全量检查生产和测试代码，记录 IDEA、SonarQube 的版本、配置和去重基线。核对调用后清理旧路径及失效测试，保留有效断言；整理命名、类型、空回调和 Javadoc，拆分复杂碰撞方法。以同配置复扫、全套回归和双机桌面验证验收 | Yiwei / Zihui | `chore`, `test` |
| [P08.3] Review MVC boundaries and capture class diagram inputs · [#53](https://github.com/zyw0815/COMP2059-Pong/issues/53) | 12/03 | P07.5、P07.6、P08.2 | 核对真实包与依赖、控制器和生命周期，追踪一次按键和一次得分。记录位置、实际方案、学术依据、取舍、测试和类图关系。Yiwei 汇总，Zihui 核对 JavaFX 与 Windows 证据 | Yiwei / Zihui | `documentation`, `test` |
| [P07.7] Prepare M04 main-branch integration checks · [#64](https://github.com/zyw0815/COMP2059-Pong/issues/64) | 12/05 | P07.5、P07.6、P08.3 | 仅 GitHub：将 main 历史纳入准备分支，保留 develop 最新协作规则和双人计划；main MR／push 与 develop 同跑全套 JUnit；共享技术结果和验证记录先定稿，正式阶段审批与集成事件留在平台。准备 MR 审核合入后再开阶段 MR，验证 main 后标记 `v0.1.0-m04` | Yiwei / Zihui | `build`, `test`, `documentation`, `chore` |

P07.5 已完成；原扫描配置、调用核对、删除依据、碰撞提取及覆盖迁移集中在[共享测试计划](test-plan.md#p075-cleanup-and-static-analysis-checks)，不继续维护已执行的五步安排。有效问题修复，误报／框架入口按位置与理由记录；不能关闭规则、提高阈值、排除业务或测试源码来凑零。TC 按行为而非每条格式提示建立。

**并行顺序。** P07.1 验证 CI 后进入 P07.2。会话接口确认后，Yiwei 依次做 P07.3、P07.4，Zihui 并行做 P08.1。三项就绪后由 Zihui 做 P08.2。JavaFX 可玩流程验收后，先完成 P07.6 连续输入验收，再由 Yiwei 做 P07.5 清理，最后汇总 P08.3。若分支共享模型、构建配置或文档，先约定修改和合入顺序。

**向 M05 移交。** JavaFX 双人游戏可以从干净检出启动，保留 M03 已验证的玩法。两人核对全套 JUnit 与实机结果、应用线程及资源清理、模型与界面依赖，把实际设计和后续证据记入 P08.3。Observer 等候选按真实需求采用，M05 的规则、模式与道具另做验收。

### M05 · 新功能开发与验收

先约定 `point`、`round`、`match` 的具体含义、不同模式可设置的规则、入榜条件和导航顺序。旧版只观测到得分后继续发球，课程的回合比分和新比赛规则在这一阶段定义并实现。M05 开始先对齐 P11.1 的规则、P09.1 的导航和 P12.1 的共用边界，再按依赖并行推进 P09–P15。每项新增随任务写测试并更新测试计划。

**排期。** 12 月 3 日对齐比赛规则、导航和共用边界。4–7 日并行推进必做界面和已选玩法。8–9 日做集成验收与取舍，9 日确认候选范围并冻结，随开发整理演示和文档证据。

| 英文 Issue 标题 | 依赖 | 范围和验收 | 主责 / 复核 | 标签 |
| --- | --- | --- | --- | --- |
| [P09.1] Redesign the home screen and mode navigation | M04 验收 | 首页可进入单人、双人、设置及退出，单人可选 Pong 或打砖块。明确课程 START 的进入路径、展示游戏图片。统一布局与视觉层级，检查返回、重进、退出和窗口缩放 | Zihui / Yiwei | `enhancement`, `test` |
| [P09.2] Add game settings and accurate instructions | P09.1 | OPTION 提供至少八种背景颜色并实际应用，设置在预期场景生效。INFO 说明实际键位、玩法、道具与结束条件，返回导航正常。区分全局设置和模式开局配置 | Zihui / Yiwei | `enhancement`, `test` |
| [P09.3] Display the required score popup after each round | P09.1、P11.1 | 每回合恰好一次，显示正确的回合分数。普通回合、最后一回合、重开、关闭、焦点恢复及暂停/继续符合双方约定，避免重复事件或后台继续推进 | Zihui / Yiwei | `enhancement`, `test` |
| [P10.1] Add a computer opponent with distinct Pong difficulties | M04 验收 | 玩家与电脑对战，至少两档有可验证的行为差异。受控输入测试反应、移动边界、切换与重置。沿用 Pong 的规则和碰撞基础并回归本地双人 | Yiwei / Zihui | `enhancement`, `test` |
| [P10.2] Connect single-player difficulty and rule settings | P09.1、P10.1、P11.1 | 开局前选择难度和适用规则，默认值、非法输入、返回重开和跨模式状态清理均有用例。界面选项与真实采用的难度、规则一致 | Zihui / Yiwei | `enhancement`, `test` |
| [P11.1] Define and test configurable Pong match rules | M04 验收 | 约定点、回合与整场语义，确认允许的目标分数或局制、胜负边界及设置何时生效。用 TDD 核对边界、连续得分、结束条件和重开 | Yiwei / Zihui | `enhancement`, `test` |
| [P11.2] Integrate local two-player rule selection and match completion | P09.1、P09.3、P11.1 | 两组控制继续可用。开局配置实际改变双人比赛的判定，完成、弹窗、返回、重开和恢复默认有端到端验收 | Zihui / Yiwei | `enhancement`, `test` |
| [P12.1] Add playable single-player Breakout | M04 验收 | 作为 Pong 项目的附加模式。约定球拍、砖块、得分及失败条件，验证反弹、砖块只计一次、漏球、重试与清场。共享有相同契约的球拍和碰撞能力 | Yiwei / Zihui | `enhancement`, `test` |
| [P12.2] Add and verify Breakout level progression | P12.1 | 定义可玩的多关卡、布局和过关条件。验证首关、最后一关、清砖、失败重试、状态继承与重置。按实际内容决定选关入口和开放条件 | Yiwei / Zihui | `enhancement`, `test` |
| [P12.3] Connect Breakout navigation and level feedback | P09.1、P12.2 | 单人可进入打砖块并选择适用设置及关卡。显示关卡、得分、过关及失败结果，支持继续、重试和退出，来回切换 Pong 与打砖块时不会留下旧局状态 | Zihui / Yiwei | `enhancement`, `test` |
| [P13.1] Add a distinct Breakout boss encounter | P12.2 | Boss 至少有一种区别于普通清砖的行为和独立胜负条件。验证命中、行为或阶段切换、通关、失败、重试和退出。由双方选定实际场景与可演示范围 | Yiwei / Zihui | `enhancement`, `test` |
| [P13.2] Integrate boss battle feedback and completion flow | P12.3、P13.1 | 从约定的入口进入 Boss 战，能辨认 Boss 状态和结束结果。验证反馈与模型一致，返回或重试无残留计时和重复完成事件 | Zihui / Yiwei | `enhancement`, `test` |
| [P14.1] Define and test random power-up drops and catches | P12.1 | 约定掉落和接取规则，以受控随机与时间测试生成、接住、漏接、重复触发和清理。球拍接住后才触发效果，同一掉落只触发一次 | Yiwei / Zihui | `enhancement`, `test` |
| [P14.2] Add ball splitting and ball enlargement effects | P14.1 | 验证新增球、尺寸变化、叠加、到期、换关和重置。明确多球的失球、碰撞和计分规则，覆盖靠墙变大、速度边界及旧效果清除 | Yiwei / Zihui | `enhancement`, `test` |
| [P14.3] Show active power-ups and gameplay feedback | P12.3、P14.2 | 玩家能看出掉落、接住及生效状态。连续触发、到期、Boss 转场或退出时，界面与真实效果一致 | Zihui / Yiwei | `enhancement`, `test` |
| [P15.1] Store comparable scores and match history | P11.1、P12.2 的适用范围 | 选定有可比成绩或历史价值的模式，记录玩家名、日期、模式、规则或难度及结果。验证首次空数据、并列、重启、损坏、无法写入和只保存一次。按模式和难度比较榜单 | Zihui / Yiwei | `enhancement`, `test` |
| [P15.2] Display high scores and relevant match history | P09.1、P15.1 | 适用模式能查看正确排名与对局历史，空状态和错误提示可理解。分别核对跨场次排名和单次对局记录的展示，避免混排不可比成绩 | Zihui / Yiwei | `enhancement`, `test` |
| [P16.1] Verify selected additions and freeze the release scope | 所有纳入交付的 M05 Issue | 两人复测主界面、双人、单人、打砖块及所选功能。逐项核对独立用户价值、实际用例、演示和贡献。确认前五项新增、实际采用的设计模式、学术来源与类图所需信息，记录候选取舍 | Yiwei / Zihui。两人各自验证，Yiwei 汇总结果和功能范围 | `test`, `documentation` |

### M06 · 跨平台验证与演示

**排期。** 12 月 10 日从同一学校 GitLab 候选提交开始三端验收，优先安排工作日的实验室桌面检查。11 日收尾复测并核对演示材料。12 日完成录制和互审。

| 英文 Issue 标题 | 依赖 | 范围和验收 | 主责 / 复核 | 标签 |
| --- | --- | --- | --- | --- |
| [P17.1] Validate one school GitLab ZIP across three environments | P16.1 | macOS、Windows 和实验室桌面均从同一学校 GitLab 提交下载 ZIP，解压、构建、运行并检查核心及新增玩法。记录提交、OS、架构、JDK、命令、资源路径、持久化写入和结果。失败项复现并复测 | Yiwei / Zihui。各验本机，Yiwei 协调实验室验证并汇总，Zihui 复核三端记录 | `build`, `test`, `documentation` |
| [P17.2] Verify release evidence and prepare the demonstration | P16.1、P17.1 | 两人核对候选提交、实际贡献、Git 历史、测试和设计依据。录制前备好要展示的 README、类图、Javadocs 与测试证据草稿，核对每项希望得分的内容有对应实际实现 | Zihui / Yiwei。各备本人证据，Zihui 汇总演示所需材料 | `documentation` |
| [P17.3] Record and review the assessed demonstration | P17.2 | 两位学生本人录制并互审 MP4。顺序为游戏演示、Git、文档与原则/模式/新增、个人贡献。核对候选版本、可播放性、音频、字幕和实际时长不超过十分钟 | Zihui / Yiwei。两人各录本人内容，Zihui 汇总成片，Yiwei 复核 | `documentation` |

### M07 · 文档整理与正式交付

**排期。** 类图、README 和 Javadocs 的草稿在 M04–M06 随实现和演示准备。12 月 13 日以实际交付版本核对文档和视频，完成学校 GitLab 项目交付。14 日 10:00 前由两人核对最终提交和交付文件。

| 英文 Issue 标题 | 依赖 | 范围和验收 | 主责 / 复核 | 标签 |
| --- | --- | --- | --- | --- |
| [P18.1] Produce and verify the final high-level class diagram PDF | P08.3、P16.1 | 以 P17.2 演示草图和最终代码为依据，导出最终高层类图 PDF 放在根目录 `diagram/`。按真实包展示相关类、接口和关系，标出 MVC、Pong 与附加模式及主要模式协作。逐条与候选代码核对，检查 PDF 能打开、可读，类图和视频引用同一设计版本 | Yiwei / Zihui | `documentation` |
| [P18.2] Generate and verify final Javadocs | P16.1 | 核对 P17.2 演示中展示的契约，从最终源码用 IDE 生成至根目录 `javadocs/`。抽查公开类、接口、方法契约和适用的 `@param`、`@return`、`@throws`，检查入口和链接 | Zihui / Yiwei | `documentation` |
| [P18.3] Finalise README and reconcile the test evidence | P16.1、P17.1 | 将测试计划中的实际范围、框架、类型、环境及测试用例整理进 README。核对构建、运行说明、关键变更、前五项新增和前五个模式的顺序与依据。校验行内代码、相对链接和 1,000 词口径 | Zihui / Yiwei。两人各写本人部分，Zihui 汇总 README，Yiwei 复核 | `documentation`, `test` |
| [P19.1] Verify the final school GitLab delivery | P17.1、P17.3、P18.1–P18.3 | 核对最终提交、Private、教师 Maintainer、评估分支、目录和文件格式。比较最终 ZIP 与 M06 验证包的源码、构建及资源，变更处重做相关验证，更新受影响的文档或演示证据。检查 README、类图、Javadocs 和视频可访问 | Yiwei / Zihui | `documentation`, `test` |

## 3 原版源码与缺陷证据

审阅对象为 `pong/src` 下与 M01 原版基线一致的 Swing 源码。这是 M01–M02 的历史审阅。表中的位置指原版，可从历史基线回查。M04 以第 4 节的修复后源码和验证结果为准。此轮使用 Oracle JDK 26.0.2.1，以 `javac --release 8 -encoding UTF-8` 从源码编译九个文件，成功并出现 Java 8 目标过时警告。反汇编忽略常量池索引后，两个旧编译目录的 `Ball`、`GameFrame`、`PongTable` 均与新编译结果存在声明或指令差异。旧版 GUI 实测沿用 [M01 基线记录](m01-baseline.md) 及历史受控观察。本轮的新增源码发现由 M02 的对应 Issue 实测。

以下源码路径和行号对应原始导入版本，应从保留的历史分支查看；P07.5 已退役的类不再链接到当前工作树。

### 3.1 九个类与主要调用路径

| 源码 | 现有职责与重要依赖 |
| --- | --- |
| `Main`（原版 `pong/src/org/comp2059/pong/Main.java:5`） | 入口创建 `PongGame` 并直接调用 `run()` |
| `PongGame`（原版 `pong/src/org/comp2059/pong/PongGame.java:3`） | 公开窗口引用，创建窗口并转发帮助、重置与关闭 |
| `GameFrame`（原版 `pong/src/org/comp2059/pong/GameFrame.java:9`） | 装配球桌、操作栏、比分栏，静态暴露组件。负责窗口关闭及一段旧帮助文本 |
| `ControlPanel`（原版 `pong/src/org/comp2059/pong/ControlPanel.java:15`） | 首次 Start 初始化，Reset 停表及清分，通过全局球桌调用并维护按钮状态 |
| `PongTable`（原版 `pong/src/org/comp2059/pong/PongTable.java:13`） | 同时承担 Swing 绘制、输入、定时、边界、实体、碰撞调度、发球和计分 |
| `Ball`（原版 `pong/src/org/comp2059/pong/Ball.java:7`） | 位置、速度、半径、初始状态、静态边界、随机发球、碰撞和 AWT 绘制 |
| `Paddle`（原版 `pong/src/org/comp2059/pong/Paddle.java:6`） | 继承可变 AWT `Rectangle`，持有启用状态，依赖静态边界与默认尺寸，移动并绘制 |
| `ScorePanel`（原版 `pong/src/org/comp2059/pong/ScorePanel.java:9`） | 静态持有标签，通过 `GameFrame` 查当前球桌的分数并更新 |
| `Customization`（原版 `pong/src/org/comp2059/pong/Customization.java:6`） | 常量接口混合样式、窗体、物理尺寸、时钟、键位和控制模式标志 |

运行路径为 `Main.main → PongGame.run → GameFrame`。首次 Start 通过 `resetGame()` 依次设置边界、清键、清分、创建球拍和球、停表并重绘，再请求焦点和开表。时钟每 10 ms 调用球的更新，按键回调单独移动球拍。每次更新先判断上下墙，再判断左右球拍和左右得分线，最后移动当前球。得分路径先重启时钟并设初始延迟，再按横向速度加分、更新标签并创建下一球。当前 tick 还会执行一次移动。Reset 复位并停表。系统关闭按钮走 `EXIT_ON_CLOSE`，程序方法 `close()` 走 `dispose()`。

### 3.2 缺陷、风险与保留的旧行为

证据栏标明 **双机复现**、**受控复现**、**源码可证**或**待实测**。源码可证描述代码路径，是否违反预期、在普通对打是否可达和修复边界由任务验收确认。

| 证据 | 位置与现象 | 判断和验收入口 |
| --- | --- | --- |
| A01 · 右拍不可见 | `PongTable.resetPaddles`（原版 `pong/src/org/comp2059/pong/PongTable.java:61`） 将右拍左缘设在 `getWidth()`。默认球桌宽 790、右拍 x=790、宽 10。从首次 Start 推进两种向右的发球，不移动球拍，球分别在 `(782, 200)`、`(782, 224)` 到达计分区。两种高度都在右拍范围内，球还没碰到球拍就给左方计了一分 | **双机复现不可见，计分影响已在默认开局的逐 tick 检查中观察**。TC-006.33 保存受控碰撞和开局跟进步骤。TC-008.4 用坐标检查方向键，桌面可见性仍由 TC-008.2 验证。P05.2、P05.3、P06.2 |
| A02 · 速度上限不对称 | `Ball.speedLimitCheck`（原版 `pong/src/org/comp2059/pong/Ball.java:135`） 只钳制大于 6 的分量。从 (100,100) 各走一步，速度 (20,-20) 到 (106,80)，(-20,20) 到 (80,106) | **受控复现**。旧版普通发球为 ±6，常速对打是否能到超限输入待实测。P05.2、P06.4、P14.2 |
| A03 · 随机幅值 | `Ball.randomSpeedChange`（原版 `pong/src/org/comp2059/pong/Ball.java:111`） 中 `(int)(Math.random() * 1)` 恒为 0。方法另有只限制正向的 10，移动时又应用 6。发球的独立符号翻转仍有效 | **源码可证**。现行行为是固定幅值、随机方向。查清预期后决定保留、删除无效路径或单列行为变更。P06.4、P07.5 |
| A04 · 碰撞分离可能无法结束 | `Ball.collisionPaddle / collisionBoundaryHorizontal`（原版 `pong/src/org/comp2059/pong/Ball.java:144`） 反向后一直移动直到脱离。上下墙重叠且纵向速度为零时无法脱离。两轴都为零时球拍路径同样无法前进。已重叠但正在离墙时，无条件反向也会推向墙外 | **源码可证的受控输入风险**。限时验证正常对打是否可达、终止条件与正确反弹方向。P05.2、P06.5 |
| A05 · 接触顺序、角碰和穿透 | `PongTable.ballAction`（原版 `pong/src/org/comp2059/pong/PongTable.java:146`） 在最终移动前依次检查墙、左拍、右拍、得分。球拍用整数化的包围盒。接触时分离环会额外移动，再执行最终移动。同样从 `x=10` 以 `(-6,-6)` 移动，在 `y=9` 碰到上墙时第一 tick 就得分，在 `y=70` 时第一 tick 只移动球 | **受控观察到墙面处理影响计分时机**。TC-006.38 补四个墙与计分线组合，先验证只计一分，再在 P05.4 核定时序。自然对打的可达性另行验证。P05.2、P06.5、P06.6 |
| A06 · 用速度方向推断得分侧 | `PongTable.scoreSequence`（原版 `pong/src/org/comp2059/pong/PongTable.java:155`） 横向方向为 1 才给左方，其他都给右方。速度为零或与越界侧不一致时结果取决于方向。既有受控漏接得到 1:0、1:1，Reset 得到 0:0 | **受控复现正常漏接，源码可证异常分支**。独立验证靠边接触、连续得分和每次只计一分。P05.2、P06.6 |
| A07 · 第二条左右边界路径 | `Ball.collisionBoundaryVertical`（原版 `pong/src/org/comp2059/pong/Ball.java:161`） 直接复位并随机发球，实际更新路径另走 `PongTable.scoreSequence()` | **九类中未找到调用**。核对调用契约再清理，避免两条状态变更路径。P07.5 |
| A08 · 边界原点与取整 | `Ball 构造函数`（原版 `pong/src/org/comp2059/pong/Ball.java:25`） 对边界差做整数除法，未加左或上原点。 `PongTable.resetBounds`（原版 `pong/src/org/comp2059/pong/PongTable.java:47`） 按组件尺寸扣固定边距，球拍另用固定位置和尺寸 | **源码可证算式**。核对旧尺寸下发球坐标、非零原点、奇数尺寸、有效区和小窗口。P05.2、P06.2、P07.4 |
| A09 · 球拍步幅和夹取 | `Paddle.move`（原版 `pong/src/org/comp2059/pong/Paddle.java:38`） 依赖静态上下界，步幅取高度整除 7。有效高度小于球拍时无法满足两端约束，步幅还可能取 0。上下界为 20 和 300、球拍高 45、起始 y=100 时，传入 `Integer.MAX_VALUE` 会使边界计算溢出，球拍到达 y=20 | **极大移动量已受控复现**。按现有夹取规则，向下超界应停在 y=255。普通按键步长无法触发此条件，留作 P05.4 的方法边界候选。极小尺寸按 TC-004 现有证据复核。P05.2、P06.2 |
| A10 · 事件路径与焦点 | `PongTable.keyTyped / keyPressed`（原版 `pong/src/org/comp2059/pong/PongTable.java:102`） 有两条读取键码的路径。按下保存标志，松开清除，Reset 也清除。普通失焦未见清理，计时回调只移动球 | **源码可证事件分工**。按住重复、错过松开、切换窗口和焦点恢复待双机实测。P05.3、P06.7、P08.2 |
| A11 · 静态跨会话依赖 | `GameFrame`（原版 `pong/src/org/comp2059/pong/GameFrame.java:9`）、`ScorePanel`（原版 `pong/src/org/comp2059/pong/ScorePanel.java:9`）、`Ball`（原版 `pong/src/org/comp2059/pong/Ball.java:14`） 和 `Paddle`（原版 `pong/src/org/comp2059/pong/Paddle.java:7`） 共享组件、标签或几何。后一窗口构造会覆盖全局引用 | **源码可证共享状态**。原版以单窗口为基线，M04 的双会话复现和验收见第 4 节。P05.3、P07.2 |
| A12 · UI 线程与关闭路径 | `Main.main`（原版 `pong/src/org/comp2059/pong/Main.java:5`） 直接建 Swing 窗口。`GameFrame.close`（原版 `pong/src/org/comp2059/pong/GameFrame.java:44`） 只 dispose，与标题栏关闭不同。时钟的显式停止在球桌重置路径 | **源码可证线程入口与清理差异**。M01 的标题栏关闭成功。程序关闭后是否仍推进、可否退出以及重开行为待实测。P05.3、P06.3、P08.2 |
| A13 · 常量和未用状态 | `Customization`（原版 `pong/src/org/comp2059/pong/Customization.java:6`） 混放 UI、物理、键位和标志。球的加速度只写入和恢复，移动未读取。 `isHumanLeft/Right` 未见调用，`userLeft/Right` 为固定初值且未见设置入口 | **源码可证**。保留实际默认行为，验证调用后再改。P07.4–P07.5、P10.1 |
| A14 · 帮助和缺失界面 | `GameFrame.displayControls`（原版 `pong/src/org/comp2059/pong/GameFrame.java:50`） 描述电脑演示和设置，原入口没有可用的模式设置或帮助入口。旧比分为常驻标签，未定义自动结束回合或整局 | **源码与 M01 基线一致**。帮助要匹配实际玩法，课程 MAIN、OPTION、INFO、SCORE 及新规则由 M05 验收。P09.1–P09.3、P10、P11 |
| A15 · 旧构建入口 | 原版 `build.xml`（原版 `pong/build.xml`） 使用 NetBeans Ant，目标 Java 8，私有属性引用旧电脑路径。原版导入时没有已跟踪的 JUnit 测试 | **仓库可证**。M02 建立了 Maven 和 JUnit，当前入口为 `pong/pom.xml`。旧产物的清理范围由 P04.3 核对 |
| A16 · 资源和持久化 | 九个源码未见 MAIN 图片、FXML 或持久化。新增布局、图片、数据后，资源大小写、ZIP 相对路径和首次/失败写入需要验证 | **交付验证风险**。P09.1、P15、P17.1 |
| A17 · 发球延迟内先移动一次 | `PongTable.ballAction / scoreSequence`（原版 `pong/src/org/comp2059/pong/PongTable.java:146`） 重启时钟时设 1500 ms 初始延迟，创建新球后当前回调仍走 `b.move()`。在得分后的等待期直接向球桌发送方向键，球拍移动，球保持在得分回调结束时的位置 | **受控观察**。用 TC-007 的时钟结果核对发球位置和间隔，在 P05.4 确认等待期间是否允许球拍提前站位。P05.2、P06.6 |
| A18 · 无关键与同时输入 | `PongTable.keyPressed / keyAction`（原版 `pong/src/org/comp2059/pong/PongTable.java:118`） 在识别键码的分支之外调用 `keyAction()`，所有仍为真的标志都执行。同一球拍先上后下，边界夹取会影响结果 | **源码可证处理顺序**。实测按住时按无关键、左右同时按、上下同时按及释放先后。P05.3、P06.7 |
| A19 · 首次初始化与重复调用 | `ControlPanel.startClick`（原版 `pong/src/org/comp2059/pong/ControlPanel.java:39`） 用 `initialized` 控制第一次 Start 的初始化。`PongGame`（原版 `pong/src/org/comp2059/pong/PongGame.java:4`） 公共转发在窗口创建前直接解引用，重复 run 会重建窗口。受控检查中，Reset 后向球桌发送 `Q`，左拍从 y=154 移至 y=95，再次 Start 沿用该位置 | **首次 Start 的 TC-007.30 已在 macOS 通过**。Reset 后输入的实际桌面表现还取决于焦点，在 P05.4 确认可否预先移动。公开 API 的非正常时序单独验证。P05.2、P05.3、P06.3、P07.2 |
| A20 · 两套导入产物的漂移 | `pong/out/production/gravity-pong/` 与 `pong/out/production/pong/` 共 18 个跟踪类文件。当前 JDK 新编译对照中，两套产物的三个关键类均有反汇编差异 | **反汇编已核对**。复现须记录实际编译和运行入口。清理后验证干净检出不读取旧产物。P04.1、P04.3 |
| A21 · 初始与绘制行为 | `Ball`（原版 `pong/src/org/comp2059/pong/Ball.java:15`）、`Paddle`（原版 `pong/src/org/comp2059/pong/Paddle.java:10`） 在启动前使用负坐标占位。`ControlPanel`（原版 `pong/src/org/comp2059/pong/ControlPanel.java:16`） 在 `GridLayout` 下传入方向约束 | **源码可证**。启动前空场属于旧版界面观察范围。布局、空白状态和反馈随 JavaFX UI 核对。P05.3、P08.2、P09.1 |

## 4 课件与重构依据

Lecture 04 pp.22–24 的 Pong 步骤是先留可运行基线，选择一项聚焦重构，运行游戏和相关测试，描述性提交并记录改动、位置及理由。Lecture 05 pp.19–20 要求把气味、位置、拟做重构、理由和验证连起来。课件中的 Zoo 和 Video Rental 是分析示例。下表保留 M04 立项时的气味与重构映射；已实施结果见“结构演进与现行依据”和共享测试计划，不把旧 Swing 位置当作当前待修问题。

| 编号 | 课件对应的气味及 Pong 位置 | 可评估的改动、理由及验收 |
| --- | --- | --- |
| S01 | Large Class、Divergent Change。 `PongTable` 因规则、时钟、输入和渲染分别变化 | P07.2–P07.3 评估 Extract Class、Extract Method、Move Method。分离有独立变化原因的职责，回归实际的 tick、输入、计分与重置 |
| S02 | Inappropriate Intimacy、静态耦合。 `ControlPanel → GameFrame → PongTable → ScorePanel → GameFrame` | P07.2、P08.2 核对依赖和事件方向。比分由当前模型实例提供，视图只显示，验证双会话及重开隔离 |
| S03 | Feature Envy、Message Chains。 `ScorePanel.updateScore` 通过全局窗口读比分， `PongTable` 写球拍矩形字段 | P07.2–P07.4 评估 Move Method、Encapsulate Field、Hide Delegate。读取和修改通过实际所有者，保留比分文本、边界与碰撞结果 |
| S04 | Data Clumps、Primitive Obsession。多个 `tableLeft/Right/Top/Bottom`、球的坐标/速度/初值，跨类共享边界 | P07.4 检查一组边界和坐标的真实契约，必要时引入有语义的参数或状态对象。测原点、尺寸、夹取，避免把不同含义的参数塞进同一对象 |
| S05 | Shotgun Surgery。比分显示、按钮可用、启动与清理分散在四个窗口组件，标志另行维护 | P07.2–P07.3 按会话集中生命周期责任。验证 Start、Reset、关窗、重开时的模型、视图和时钟一致 |
| S06 | 小方法中的多个步骤与隐含顺序。 `ballAction`、 `scoreSequence`、 `resetGame` 已有步骤划分，仍混合处理规则、调度和更新展示 | P07.3 仅提取有明确职责的步骤。用测试保护墙/拍/计分顺序、计分后发球及重置次序，保留 P06 有意改变的契约 |
| S07 | 继承使用面过宽。 `Paddle extends Rectangle` 暴露可变字段和几何 API，球和球拍使用 AWT 类型 | P07.4 评估组合、明确碰撞形状及接口。评估真实替换契约后再使用 LSP 或 Refused Bequest 术语。验证默认尺寸、边界和渲染坐标 |
| S08 | Magic Numbers、Duplicate Code。球拍尺寸 10×110、居中偏移、3/5 边距、6/10 限速、重复方向和边界逻辑 | P07.4–P07.5 核对各数值的含义，合并真正同义的决定并命名。保留现有数值，修正位置、数值或舍入时追溯 P06 验收 |
| S09 | Dead Code、重复路径与噪声注释。未用加速度、未接通帮助和控制标志、重复边界复位、 `reverseDirection` 和 `setSizePaddle` 等 | P07.5 核对调用、历史及可能的间接入口。小步删除或澄清。保留有用的契约和非显然理由，测试旧入口与可达行为 |
| S10 | Middle Man 或必要门面。 `PongGame` 和 `GameFrame` 的重复转发、公开可变窗口和静态 getter | P07.5 核查对调用方有无生命周期价值，再决定保留边界、减少转发或改名。验证正常启动和程序关闭 |
| S11 | 重复选择与接口隔离。 `keyTyped`、 `keyPressed`、 `keyReleased` 的键码分支和两侧标志 | P06.7 处理实证缺陷，P07.4 集中键位与状态，P10.1 在确有不同控制算法时评估 Strategy。稳定的键码映射可保持简单 |
| S12 | MVC 与可维护 GUI。旧组件直接访问全局状态，界面与游戏规则紧耦合 | P08 通过真实状态、命令和事件验证边界。P09 检查常用操作易找到、布局和术语一致、状态反馈明确、安全默认值、场景退出释放监听器 |

Lecture 04 的 Replace Temporary with Query、Pull Up/Push Down 与 Form Template Method 要根据实际重复和契约决定。若临时量保存同一 tick 的时间或尺寸快照，先验证重复读取是否会改变结果。

Lecture 05 的其余检查也纳入 P07.5 的审查记录。当前少量位置参数可见于边界和球拍构造，先看数据是否成组。暂未发现需要平行继承层次或通用空对象的实际契约。没有重叠接口族时保持现有边界。检查临时字段、纯数据类、过轻类、推测性通用化和库适配时，写明实际维护成本再决定是否立项。IDE 检查结果和代码阅读互相验证。

### M04 结构演进与现行依据

此处曾记录 M03 Swing 结构的重构方向，现已完成。原始问题保留在第 3 节；当前类与依赖以[P08.3 MR 设计记录](https://github.com/zyw0815/COMP2059-Pong/pull/63#mvc-design-and-class-diagram-inputs)为准。

| 原结构问题 | 已实施的边界与回归 |
| --- | --- |
| 静态场地／比分与窗口循环依赖 | P07.2 用 GameSession 隔离每局状态，TC-015 检查不同尺寸两局的移动、计分、Reset 与关闭互不影响 |
| 碰撞、计分与计时混合 | P07.3／P07.5 提取接触步骤，PongSessionController 管调度；TC-006.38／.39 保护计分顺序、同时接触与行程预算，独立 JVM 检查有界返回 |
| 可变 AWT 几何、Swing 键码与绘制混合 | P07.4 封装几何和 Control，P08.2 用 JavaFX 视图读快照；TC-004、TC-011、TC-016 保护默认位置和交互 |
| 跨组件时钟与旧运行路径 | P07.5 删除 Swing 内部调用树及专用兼容 API，有效断言迁移后再删除旧测试；生命周期和 1500 ms 发球等待继续由模型／控制器及桌面证据覆盖 |

### 设计依据与记录

- 每个主要决定写明源码位置、结构问题、实际方案、替代方案及代价、采用的课件或学术依据和回归结果。例如，P07.2 用双球桌复现说明边界属于会话。显式传入会话依赖会调整组装和测试夹具，对照前后状态确认收益。依据为 Lecture 04–05、Fowler 的 Extract Class/Move Field，以及 Parnas 的信息隐藏。
- P08.1–P08.3 用 Lecture 06 pp.22–25、Lecture 07 pp.19–22、28–30 和 Krasner、Pope 的 MVC 论文判断职责。通过按键到模型，以及计分到视图的真实路径核对，记录线程要求与关闭清理。
- 实际采用的 OO 模式以 GoF 的意图、参与者与协作核对，记录替代方案和验证结果。MVC、重构手法和 OO 模式分别记录。学术来源见第 7 节。

### JavaFX 界面的设计与验收

| Lecture 07 内容 | Pong 中的应用与验收 |
| --- | --- |
| FXML、Scene Builder 与控制器初始化，pp.1–9、28–30 | P08.2、P08.3 核对 MVC 边界。采用 FXML 的页面由 FXML 描述控件与布局，控制器转交输入和显示反馈，模型维护碰撞、计分和比赛规则。核对 `fx:id`、事件处理器和 `@FXML` 注入，控件绑定在 `initialize()` 中完成。P09.2、P10.2 验证默认值、有效输入和错误提示 |
| CSS 与布局资源，pp.9–18 | P09.1、P09.2 把重复外观规则集中到样式表，用样式类统一首页和设置页的常用控件。验收颜色设置和视觉反馈。P17.1 从解压后的 ZIP 实际启动，检查 FXML、CSS 和图片能找到并正确加载 |
| 界面响应与后台任务，pp.19–22 | P08.2 检查 JavaFX 应用线程上的回调能及时返回。P15.2 若需要耗时读档，可用 `Task`，需反复执行时再评估 `Service`。模拟慢读和读取失败，验证页面仍可操作，离开后旧任务的结果不会写回已退出的页面 |
| 单窗口页面切换，pp.22–24 | P09.1 可在同一 `Stage` 和 `Scene` 中更换根节点。沿首页、选模式、开局、返回、重进的路径检查，退出旧页面时清理该局的计时与监听，确保新局的焦点和状态正确 |
| 时间线、过渡与界面反馈，pp.24–28 | P09.3、P13.2、P14.3 若使用动画，用于提示回合结果、Boss 阶段或道具状态。按实际用途统一时长和反馈。回归得分、阶段与道具到期由模型判定，返回或重开后旧动画及回调结束 |

### 五种 OO 模式的候选证据

| 模式 | 适用前提与验收 |
| --- | --- |
| Strategy · Lecture 02 pp.4–8 | P10 中确有可替换的电脑难度或控制算法。验证委托、相同控制契约和不同难度的实际行为 |
| Decorator · Lecture 02 pp.11–17 | P14 的效果需要经同一组件契约包装并组合。展示包装委托、叠加、顺序、到期和重置 |
| Factory Method · Lecture 03 pp.4–9 | P10–P13 中出现真实共享创建流程，具体创建者决定产品。展示覆盖的创建步骤与参与者；普通条件工厂按其实际设计命名 |
| 自制 Observer · Lecture 03 pp.17–21 | 从 P07.2、P08 的比分或会话通知评估，P09、P15 同样只在规则事件有独立消费者时采用。学生本人实现订阅、取消和通知，检查重复注册、通知顺序与场景退出。框架监听用于界面绑定 |
| Template Method · Lecture 04 pp.18–22 | 两个实际玩法或输出确有固定序列与不同步骤时再采用。回归两个真实路径、共享步骤及各自变化 |
| Adapter · Lecture 03 pp.14–17 | 若现存控制、数据或展示接口在最终版确实不兼容，评估适配器。展示接口转换和最终调用者。可作五种模式候选的替补 |

P16.1 核对每种实际采用模式的问题、参与者、协作、收益与代价、学术来源和验证。按照详细规范，GUI MVC 单独说明，前五种 OO 模式中至少四种为本模块讲授。分层设计、JavaFX 自带监听与真实采用的 OO 模式分别举证。重构最高档的目标是 JavaFX MVC 加至少五种正确应用的 OO 模式，并有充分学术依据。新增最高档看五项独立、可演示、有创意且论证清楚的功能。前五项新增由最终交付中可独立验收的内容决定，排行榜与对局历史是候选，UI 美化和必做界面另作明确的交付任务。

## 5 测试和交付证据

### 测试计划维护

测试格式、提交顺序和结果追加规则见[协作指南](../AGENTS.md#共享测试计划格式)。[共享测试计划](test-plan.md)保存完整 TC、执行环境、修前失败和修后结果；这里保留阶段覆盖安排。

| 验证范围 | 必覆盖场景 | 计划归属 |
| --- | --- | --- |
| 构建与启动 | 干净检出、JDK 26、JUnit、入口、JavaFX 依赖、退出 | P04、P08、P17 |
| 原 Pong 行为 | 双拍、边界、四向发球、速度、墙角、漏接、计分、Reset | P05、P06、P07 |
| 输入与生命周期 | 独立键位、失焦释放、多会话、重复开局、弹窗、计时与监听清理 | P05、P06、P08、P09 |
| UI 与模式切换 | 首页、设置与八色、帮助、SCORE、进出模式、全局／局部配置 | P09–P13 |
| 新玩法与存储 | 难度、胜负边界、关卡、Boss、随机道具、多球、到期、损坏数据与重复保存 | P10–P16 |
| 分发与复测 | 同一 GitLab ZIP 的三端构建、资源／持久化／实玩；最终包变更影响 | P17.1、P19.1 |

M05 针对可断言规则先验证失败再实现；真实界面的菜单、焦点、反馈和退出单独验收。M07 由实际测试记录汇总 README，保留课程要求的测试小节与用例表。

### README 引用与内部备忘待办

12 月 5 日约定：MR 聚焦实际改动、设计理由、取舍和验证，不强制单列正式 `References`，也不保留没有书目对应的引用编号。候选文献和后续 README 整理事项先留在本计划，不写进共享测试记录。完整书目信息见 [M04 学术来源](#m04-学术来源)，最终引用尚待 P18.3 核对。

| 待整理内容 | 现有线索与适用点 | 后续处理 |
| --- | --- | --- |
| 信息隐藏 | Parnas (1972)；P07.2/P07.4 的 `GameSession` 会话边界、几何封装与全局状态移除 | 核对原文和最终实现，说明实际解决的问题与代价 |
| MVC 职责分离 | Krasner and Pope (1988)；P08.1–P08.3 的模型、调度、JavaFX 交互与快照绘制 | 区分当前 snapshot/pull 方案与原文协作方式，GUI MVC 单独说明 |
| 重构手法 | Fowler (2018)；P07.5 的 Extract Method / Extract Class，特别是 `Ball.advanceTick()` 决策和 `PaddleSweep` | 按保留的实际改动核对手法名称、来源和取舍，不作为新增 GoF 模式计数 |
| 后续 OO 模式 | GoF 书目及课程来源，仅作候选 | 等模式真实实现后再选择对应章节和手头版本年份，不把候选写成已采用 |

P18.3 由 Yiwei 汇总设计事实和来源线索，Zihui 结合最终实现汇总 README，双方核对原文适用性、书目信息和正文引用对应关系。最终只保留实际使用且能说明设计的来源。其他内部提醒按各任务归入本计划对应章节；已完成事项更新状态并指向正式记录。

### 可复现构建与维护文档

| Lecture 09 内容 | Pong 中的应用与验收 |
| --- | --- |
| 构建自动化、Ant 和 Maven，pp.1–11、17 | 通过原版 Ant 配置理解基线的编译入口。P04、P06.1、P08.1、P17.1 使用项目的 `pong/pom.xml`，由 POM 声明实际的依赖、插件和编译目标。修改 POM 后在 IDEA 重新加载 Maven 模型，从干净检出按文档命令构建。`test-compile` 检查游戏及测试源码能否编译，`test` 执行 JUnit。采用打包时在候选版本上核对实际产物、入口和资源加载。公开运行说明写明 JDK、执行目录及可复现命令 |
| Javadoc 的接口契约，pp.17–19 | P07、P08 和后续功能在改变公开契约时同步维护 Javadoc，说明有效输入、返回值、副作用和异常条件。P18.2 从最终源码生成文档，核对关键 API 的契约、入口和链接 |
| 测试计划、用例与运行证据，pp.19–25 | 沿用共享测试计划的表格。范围、分工与测试策略写在计划中。用例保留稳定 TC ID、起始状态、输入或步骤和可观察的预期。P06、P17.1 的实际结果记执行人、日期、环境、被测版本、观测值和状态，关联需要跟进的缺陷。保留修前复现与修后复测，用同一 TC ID 对照。P18.3 从这些实测记录汇总 README |

### 持续集成

P06.1 从编译检查起步，P07.1 已切换为干净的无头 Maven 全套 JUnit，覆盖面向 develop 的 MR 与 develop 更新。MR 核对运行的是该分支源码／测试，数量按实际发现报告；实体按键与窗口检查单独记录。候选发布复用 CI，并完成 P17.1 三端 ZIP 验证。历史 24 项失败及后续修复结果留在共享测试计划。

### GitLab 项目交付核对

| 交付或评分点 | 核对依据 |
| --- | --- |
| 比例与过程 | 本作业占课程 75%。Git 30%、重构 40%、新增 10%、文档 10%、视频 10%。保留实际 Issue、MR、分支、提交和双人审查 |
| 核心与创新 | 可玩的原 Pong、课程 MAIN/OPTION/INFO/SCORE、JavaFX MVC、可复现构建、有意义的测试。按实际交付记录前五项独立新增和前五种模式，说明设计理由与学术依据 |
| `README.md` | 根目录文件名保持不变，按详细规范最多 1,000 个英文单词，测试用例和表格不计。正文写实际开发和重大改动，用行内代码标记文件、类和方法，文字说明保留 |
| `diagram/` | P18.1 交最终高层类图 PDF。只画相关类、接口及真实关系，表现包和主要协作，可打开且与最终代码匹配 |
| `javadocs/` | P18.2 从最终源码用 IDE 生成，抽查可用入口、类职责和公开方法的实际契约 |
| `video/` | P17.3 交 MP4，最长十分钟，按任务单顺序展示和说明希望计分的成果、真实 Git 使用和个人贡献 |
| 学校 GitLab | 核对仓库为 Private、指定老师有 Maintainer 权限，并保留所有供评估的任务分支 |
| 格式风险 | 规范列明错误文档或媒体格式每项扣 5 分，错误文件名、文件夹名或目录结构每项扣 2 分。README 超限每多一词扣 1 分，视频超时扣 2 分。零分情形见正式规范，包括用新游戏替换原代码、公开仓库、缺任一指定老师及违规使用 GenAI |

两人本人负责正式代码、测试、构建配置、反思和视频内容。课程允许的文档辅助按正式要求核对和披露。正式工作以课程原件和老师最新通知为准。

## 6 分工与交接

| 成员 | 主要责任 |
| --- | --- |
| Yiwei Zhang（20721596，`zyw0815`） | 协调、领域状态、球拍/碰撞/计分、Pong 规则、打砖块关卡/Boss/道具与对应测试。负责高层类图定稿，复核 Zihui 的构建、界面与数据改动 |
| Zihui Zeng（20721430，`xinguangjun`） | 主导 Maven/JUnit 工具链、键盘与窗口、JavaFX 迁移、整套 UI、导航和持久化，负责任务内的实现与验收。负责 Javadocs 并汇总 README，复核 Yiwei 的规则与测试 |
| 两人 | 先约定共享接口和所有权，再并行开发。分别运行和记录自己的环境与结果，各自真实提交、交叉审查。一起验证候选、演示和学校 GitLab 的最终交付 |

建议每周安排一次接口或联调、一次互审和一次共同验收，具体时段由两人协调。共享文件约定章节负责人和接入顺序。遇到工期变化，先保住原版回归、已确认缺陷修复、课程必做界面、跨平台验证和正式交付。M05 先保证选定玩法各自完整，未完成的候选单独记录。

从本计划向英文项目计划摘录时，只登记实际开工的阶段和实际建立的 Issue。记录分工、验收、已验证的结果与变更原因。私有课件索引、源码推演及内部候选留在这里。用所在平台的任务编号、实际被测构建描述及仓库相对路径定位。日常 Git、语言、标签、MR、保留分支和同步步骤见 [协作指南](../AGENTS.md)。

学校同步按[协作指南](../AGENTS.md#6-gitlab-同步)逐笔核对。P08.3 的四笔学校提交已由 Yiwei 提交并推送，当前 Issue MR 为 !29，关联学校 Issue #26。Zihui 已确认实现与验证记录，以及 12 月 3–4 日 Windows 证据的复用。第五笔按下方新安排补齐 P08.3 最终记录，先提交推送到同一个 Issue MR，再完成 MR 审阅与合并。MR 正式审批、合并及合入后 CI 均按实际发生记录，不提前写成完成。候选文献和完整书目信息留在本计划，最终 README 统一核对；学校平台写入仍由成员操作。

### P08.3 第五笔同步：任务验证记录

- **目标与文件：** 只完善学校 `Plan/test-plan.md` 的 P08.3 最终验证记录。保留已有 macOS、Windows 的原日期、执行方法和历史结果；核对并同步已有通过依据，将 TC-011.6 记为 Pass。TC 结果与学校 MR 的正式审批状态分开记录，不能把尚未发生的审批、合并或 CI 写成完成。
- **不纳入本笔：** M04 的 `Outcome`、阶段已验收声明、阶段级 MR 结论，以及把 P08.3 Issue MR 合并直接写成 M04 完成。学校 `Plan/plan.md` 本笔不补 M04 验收段落。
- **检查与提交：** 核对通过结论的实际依据、未解决事项、既有覆盖、相对链接和同步边界；只留本笔文件的未暂存改动，由 Yiwei 检查、提交并推送同一任务分支。建议提交说明为 `docs(test): finalize P08.3 verification records`。
- **后续顺序：** 第五笔推入当前 Issue MR → Zihui 审阅完整材料 → 按反馈修订并复核 → 合并该 Issue MR 到 develop。M04 在 develop 的阶段工作齐备后通过阶段级 MR 验收；共享文档先写齐已完成的技术结果，正式审批、合并与相应 CI 在平台留档。

**阶段文档定稿约定：** P07.7 在合并前写齐共享项目计划的已完成技术结果及后续工作，测试计划只保留实际检查、原日期、覆盖与结果。P08.3 的任务 Pass／集成与 M04 的正式审批分开；正式审批、合并时间、main 合入后 CI 及 tag 以 MR／Actions／Git 为准，不为复制平台流程再补共享文档提交。学校第五笔的授权范围不变，后续同步另按 Yiwei 的单笔授权进行。

## 7 来源索引

| 文件 | 使用位置 |
| --- | --- |
| [Specification Sheet](../Requirement/Specification%20Sheet.md) | 仓库内的规范查阅入口。按 Assessment/Grading、To Pass、To Get Higher Mark、Deliverables 和 Penalties 核对评分、功能、分支保留、项目交付和扣分条目 |
| 课程资料中的详细规范存档 | §3–4 评分、README 前五项与前五种模式、测试字段及交付格式。适用处以正式更新为准 |
| [任务单](../Requirement/issue_sheet.pdf)、[评分表](../Requirement/marking_rubric.pdf) | 截止时间、提交渠道、评分类别及档次 |
| Lecture 01 - Export | 13 页。pp.1–2、8–12 可维护性、维护类型和理解旧系统 |
| Lecture 02 - Export | 19 页。pp.4–8、11–17 Strategy、组合、Decorator 与 YAGNI |
| Lecture 03 - Design Principles and Patterns 2 | 23 页。pp.2–21 SOLID、Factory Method、Singleton、Adapter、Observer 与 MVC |
| Lecture 04 - Export | 26 页。pp.3–17 行为保持、日常重构与回归，pp.18–24 Template Method 和 Pong 小步重构 |
| Lecture 05 - Refactoring Skills 2 | 22 页。pp.2–14 气味分类和 IDE 检查，pp.19–20 Pong 改动记录、回归与边界 |
| Lecture 06 - Export | 26 页。pp.4–6 界面可用性，pp.7–15 事件、JavaFX 应用线程与场景图，pp.16–21 布局和属性绑定，pp.22–25 MVC 与 Observer |
| Lecture 07 - Export | 31 页。pp.1–9 FXML、Scene Builder 与控制器初始化，pp.9–18 CSS，pp.19–22 JavaFX 并发和后台任务，pp.22–24 视图切换，pp.24–28 动画，pp.28–30 MVC 示例和输入校验 |
| Lecture 08 - Export | 19 页。pp.1–8 分支、工作流和 tag，pp.8–10 提交信息，pp.10–18 Issue、互审、标签和里程碑 |
| Lecture 09 - Export | 27 页。pp.1–11 可复现构建、Ant、Maven POM 和生命周期，pp.11–17 其他构建工具与选型，pp.17–19 Javadoc，pp.19–25 测试计划、用例与执行记录 |

课件位于原工作站的 `/Users/yiweizhang/Study/Slides/Year3Autumn/Developing Maintainable Software (COMP2059)/`，换电脑时使用正式课程资料副本。

### M04 学术来源

以下是供最终 README 核对的来源候选和适用线索，不是已定稿的正式参考文献表。完整引用由 P18.3 结合最终实现和原文统一筛选；本节不用于宣称某种模式已经采用。

- Martin Fowler (2018). *Refactoring: Improving the Design of Existing Code*, 2nd ed. 重构步骤和手法按实际改动引用。 [作者说明](https://martinfowler.com/books/refactoring.html)
- David L. Parnas (1972). “On the Criteria To Be Used in Decomposing Systems into Modules.” *Communications of the ACM*, 15(12), 1053–1058. 会话边界和配置归属可用信息隐藏解释。 [论文](https://john.cs.olemiss.edu/~hcc/csci658/notes/localcopy/Parnas_Criteria_Decomposing.pdf)
- Glenn E. Krasner and Stephen T. Pope (1988). “A Cookbook for Using the Model-View-Controller User Interface Paradigm in Smalltalk-80.” *Journal of Object-Oriented Programming*, 1(3), 26–49. 对照模型、输入控制和表示的职责。 [论文](https://files.ifi.uzh.ch/rerg/amadeus/teaching/courses/ase_fs10/KrasnerPope1988.pdf)
- Erich Gamma, Richard Helm, Ralph Johnson and John Vlissides. *Design Patterns: Elements of Reusable Object-Oriented Software*. Addison-Wesley, ISBN 978-0-201-63361-0. 最终引用使用手头版本的年份与对应章节。 [出版社书目](https://www.informit.com/store/design-patterns-elements-of-reusable-object-oriented-9780201633610)
