# Pong 双人协作计划

这份计划供 Yiwei Zhang、Zihui Zeng 和各自的助手在私有 GitHub 交接。学校 GitLab 的英文项目计划从已确认的范围和已建立的任务逐步整理，见 [Project Plan](plan.md)。课程截止为 **2026-12-14 12:00**，团队目标是当日 **10:00** 前完成交付核对。

[阶段与进度](#1-阶段与进度) · [Issue 清单](#2-按阶段拆分-issue) · [源码发现](#3-原版源码与缺陷证据) · [课件与重构](#4-课件与重构依据) · [测试与交付](#5-测试和交付证据) · [分工与交接](#6-分工与交接)

**P11.1 历史进展（12 月 9 日）：** 三阶段 Boss、同侧双拍、四种道具及两层模式菜单已在任务分支实现。Windows 完整 Maven 303 项通过，原预览计时测试的固定场景重复 200 次通过，严格 Javadoc 51 个生产文件及原 608 条规则 Sonar 78 个 Java 文件检查通过。Zihui 确认本轮手测正常；MAIN Exit 和标题栏关闭的两次正式 Maven 启动均 BUILD SUCCESS、退出码 0。测试计划按实际范围区分实体结果和控制器推进。Yiwei 的独立 macOS 复核及原生 IDEA 检查仍待完成。此前五笔共享改动及一笔内部记录已由 Zihui 推送；12 月 9 日根据新截图反馈，继续统一 Boss／经典外层布局、全屏暂停与倒计时，并新增经典切出窗口自动暂停、手动恢复。当前修订 303 项 Maven、510 项程序化界面断言、严格 Javadoc 52 个生产文件和 Sonar 79 个 Java 文件／608 条原规则通过；Zihui 已确认本轮实体观感、阶段效果和切窗均正常；正式 MAIN Exit 为 BUILD SUCCESS、退出码 0。当前三笔共享修订已本地提交并准备按本次授权推送，独立 macOS 和原生 IDEA 复核仍待完成，不能进入下一项。

## 1 阶段与进度

**当前进度（12 月 13 日）：M06 已完成阶段审核并合入 main，进入 M07 视频与正式交付阶段，TC-013 为 Pass。** GitHub [M05 阶段 MR](https://github.com/zyw0815/COMP2059-Pong/pull/84) 已获批准并于 12 月 11 日合入 main，阶段里程碑已关闭。TC-019 为 18 Pass／0 Planned，保留原测试日期与构建范围。Zihui 完成实验室和个人 Windows 验证，Yiwei 在 macOS 独立解压并确认 136 个运行相关文件与 M05 一致；三端各 433 项通过，各两种退出均为 0。实验室实体清单、个人 Windows 存储与重启补测，以及 macOS 十配置和 240 状态受控界面、独立 JVM 存储及生产页面重启检查均通过。未改玩法沿用 12 月 11 日适用记录；macOS 受控通关与音频请求不扩写成人工完整 Boss 通关或听音验收。诊断按实际范围保留。P13.1 已于 12 月 12 日经 Yiwei 批准并合入 develop；P13.2 已于 12 月 13 日经 Zihui 批准并合入 develop，README、无成员高层类图及 IDE 生成的 Javadocs 已交付，两项 Issue 均已关闭。合并后 CI 433 项通过，评估分支保留；M06 阶段 MR 已经 Zihui 批准并按 Yiwei 授权合入 main，main CI 433 项通过，里程碑已关闭；develop 已接回 main 的合并历史，P14.1 已开始录制准备，P14.2 最终交付检查随后推进。M06 由 Zihui 主责三端验证、Yiwei 主责全部项目文档；M07 由 Zihui 录制并讲解游戏功能演示，Yiwei 录制并讲解其余部分；Zihui 剪辑字幕并主责最终交付检查，Yiwei 复核。

**P10.1 历史交接（12 月 8 日）：GitHub P09.1、P09.2、P09.4、P10.1 已完成。** P10.1 经 Zihui 正式批准后按 Yiwei 授权合入 develop，五项验收已完成，Issue 已关闭，合并后全套 CI 通过；评估分支及真实 TDD 提交保留。两台 Maven 套件各 262 项，P10.1 的 16 条 TC 及受影响的 TC-012.4.3–TC-012.4.4 均为 Pass。下一项为 P11.1（Zihui，单人／合作闯关与 Boss），再到 P12.1（Yiwei，CSV 榜单／历史、八色设置与 M05 验收）；按顺序验收合并后才开始下一项。M05 截止仍为 12 月 10 日，尚未整体验收。学校 P09.4 合并及计划补记已由 Yiwei 报告完成；M05 重新规划和 P10.1 尚未同步，下一轮先按授权核对学校实际状态。

**P09.1 历史交接（12 月 6 日）：P09.1 已经 Zihui 正式批准并按 Yiwei 授权合入 GitHub develop，合并后 CI 155 项通过，8 项验收已勾选、GitHub Issue 已关闭，评估分支保留；学校前 8 笔已由 Yiwei 提交推送，Zihui 正式批准后，Yiwei 于 12 月 6 日合入学校 develop；合并后 CI 155 项通过。第 9 笔集成记录本地已准备，等 Yiwei 检查、提交及推送。** M04 阶段 MR 已于 12 月 5 日合并，后续文案修正已同步到 GitHub 的 main 和 develop，两条分支的全套 CI 均通过 132 项。首个标签尚未创建。M05 的 P09.1–P09.4、P10.1–P16.1 已配置唯一负责人、阶段／类别标签、验收、依赖和正文日期。当时分工为 Yiwei 主责 6 项、Zihui 主责 5 项；打砖块关卡和 Boss 的规则、测试与界面整体交给 Zihui。该轮计划把已有代码重构、基础必做、高分项和五项新增分开；原 12 月 3–9 日及 6–9 日 Issue 排期已由下方 12 月 8 日串行计划替代。学校 GitLab 的文件修改继续按 Yiwei 逐笔授权，提交与推送由 Yiwei 操作；下次同步前重新核对学校实际状态。

P08.3 的设计说明与类图输入见 [P08.3 MR](https://github.com/zyw0815/COMP2059-Pong/pull/63#mvc-design-and-class-diagram-inputs)，验证见[共享测试计划](test-plan.md#p083-verification-procedure)及 TC-011.6；候选引用和后续整理见 [README 引用与内部备忘待办](#readme-引用与内部备忘待办)。最终类图 PDF 由 M06 的 P13.2 交付，五模式实施见下方 P09.1 记录。P08.3 验证时，21 个源码／测试／POM 输入与 P07.5 验收版一致。本机两轮干净套件各通过 132 项，严格 Javadoc、依赖方向和 608 规则独立扫描通过；原生输入配合只读观察器核对模型、画面和旧会话清理，另两次正式 Maven Exit／标题栏关闭均退出 0。实际方法与范围见[本机结果](test-plan.md#p083-macos-review-results)；独立结论见[P08.3 审阅记录](test-plan.md#p083-independent-review)。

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

| 编号与英文名称 | 日期 | 状态 | 完成条件 |
| --- | --- | --- | --- |
| M01 · Legacy Pong baseline and environment | 11/06–11/10 | GitHub 已关闭 | 两人分别运行旧版，汇总可复现行为、缺陷和环境差异，基线记录合入 `main` |
| M02 · Reproducible build and legacy tests | 11/11–11/21 | GitHub 已关闭，11 月 22 日合入 `main` | 两人在 macOS arm64 和 Windows x64 用同一 Maven 入口与 JDK 26 从干净检出运行 JUnit。已认可的旧版行为有回归，已确认缺陷有复现，英文测试计划开始维护 |
| M03 · Confirmed legacy defect fixes | 11/22–11/27 | 11 月 28 日完成双机验收并合入两边的 `main` | 逐项修复已确认的旧版缺陷。每项都有修前复现、修后结果和回归。对待验证问题给出实测结论或继续跟踪的理由 |
| M04 · Behaviour-preserving refactoring and JavaFX MVC | 11/29–12/03 | GitHub 阶段 MR 已于 12 月 5 日合入 main，后续 main/develop CI 均通过 | CI 执行全套 JUnit。不同尺寸的两局相互独立，模型可脱离界面测试。原双人 Pong 通过 JavaFX MVC 在两台电脑运行；连续输入、代码质量检查、设计和验证证据齐全 |
| M05 · Pattern-based refactoring, game features and acceptance | 12/03–12/10 | GitHub 阶段 MR 于 12 月 11 日合入 main，阶段里程碑已关闭 | 先在一个 Issue 完成已有 Pong 的五模式重构，再交付基础界面、高分榜／历史和五项新增，核对实际设计及测试后冻结范围 |
| M06 · Cross-platform verification and final documentation | 12/11–12/12 | 12 月 13 日阶段 MR 合入 main，里程碑已关闭 | Zihui 主责同一学校源码 ZIP 三端验证，Yiwei 主责全部项目文档，双方交叉复核 |
| M07 · Demonstration video and final submission | 12/13–12/14 10:00 | P14.1 已开录制准备分支；录制、剪辑、字幕和验收待完成 | Zihui 讲解游戏功能演示，Yiwei 讲解其余部分；Zihui 剪辑字幕并主责交付检查，Yiwei 复核 |

**推进顺序。** 旧版行为／缺陷复现 → 修复与复测 → M04 基础重构与 JavaFX 迁移 → M05 已有代码的五模式重构 → 基础界面与新增玩法。新规则随实现测试和互审，仅 P09.4 回合结算、P10.1 道具时效／恢复及 P12.1 结果只存一次这三组核心规则采用 TDD；其他功能直接开发后常规验证。M06 完成同一源码 ZIP 三端验证及全部项目文档，M07 完成视频和交付；最终源码、构建或运行资源改变时补受影响复测。M05 延至 12 月 10 日，M06 为 11–12 日，M07 交付日期不变。

## 2 按阶段拆分 Issue

`Pxx` 是任务包。M02 起，每条 Issue 标题使用完整的 `[Pxx.n]`，同一任务包内从 `.1` 编号。依赖指向具体 Issue，编号与平台实际 Issue 编号分别记录。按能独立分工、验证或合并的边界建单，同一结果下的测试情形放在验收清单里。M01–M05 已在 GitHub 建单。M06–M07 已按 12 月 12 日确认的四项范围在 GitHub 建单，平台编号见下方任务清单。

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

P07.5 已完成；原扫描配置、调用核对、删除依据、碰撞提取及覆盖迁移集中在[共享测试计划](test-plan.md#p075-cleanup-and-static-analysis-checks)，不继续维护已执行的五步安排。有效问题修复，误报／框架入口按位置与理由记录；不能关闭规则、提高阈值、排除业务或测试源码来凑零。TC 按行为而非每条格式提示建立。

**并行顺序。** P07.1 验证 CI 后进入 P07.2。会话接口确认后，Yiwei 依次做 P07.3、P07.4，Zihui 并行做 P08.1。三项就绪后由 Zihui 做 P08.2。JavaFX 可玩流程验收后，先完成 P07.6 连续输入验收，再由 Yiwei 做 P07.5 清理，最后汇总 P08.3。若分支共享模型、构建配置或文档，先约定修改和合入顺序。

**向 M05 移交。** JavaFX 双人游戏可以从干净检出启动，保留 M03 已验证的玩法。两人核对全套 JUnit 与实机结果、应用线程及资源清理、模型与界面依赖，把实际设计和后续证据记入 P08.3。Observer 等候选按真实需求采用，M05 的规则、模式与道具另做验收。

### M05 · 五模式重构、新功能开发与验收

12 月 8 日在 P09.4 完成后将剩余工作合为三条串行任务，减少 Issue 和交接。P09.1 的五模式重构、P09.2 的首页导航和 P09.4 的规则／SCORE 保留原记录；P10.1 的电脑和道具现已验收合并，剩余 P11.1、P12.1 依次接续。五项新增仍分别验收，不按 Issue 数量计数。

#### 范围分组

| 分组 | 当前承接任务 | 计数和边界 |
| --- | --- | --- |
| 已有代码重构 | 已完成 P09.1 | Strategy、Observer、Adapter、Factory Method、Template Method 各有角色、协作和回归证据；MVC 单列 |
| 基础必做 | 已完成 P09.2／P09.4；P12.1 补八色与最终 INFO | 保留 MAIN 图片、START、OPTION、INFO、每球一次 SCORE，不以美化凑新增数量 |
| 五项新增 | P10.1 电脑、道具；P11.1 合作、打砖块、Boss | 每项有可独立说明和演示的玩法，原本地双人 Pong 保留 |
| 高分项与验收 | P12.1 | CSV 榜单／历史、支持组合、质量与双机验收；交给 M06 同一 ZIP 三端检查 |

#### 已建 Issue 与分工

GitHub [M05](https://github.com/zyw0815/COMP2059-Pong/milestone/6) 截止延至 12 月 10 日。平台 Issue 的 `#` 编号沿用，任务前缀重新连续编号；闭合的旧任务标为被替代，不登记为功能已完成。下表任务各有一名主责，另一人独立复核并在自己的电脑验证；主责完整负责规则、界面、测试和文档，不再把同一任务的 UI 交给另一人并行接入。

| 英文 Issue 标题 | 状态／顺序 | 依赖 | 范围和验收 | 主责 / 复核 | 标签 |
| --- | --- | --- | --- | --- | --- |
| [P09.1] Apply five taught OO patterns to the existing Pong flow · [#67](https://github.com/zyw0815/COMP2059-Pong/issues/67) | 已完成 | 已验收 M04 | 五模式实现、独立验证和 TC-017.1–TC-017.5，见[模式证据](#m05-五模式重构依据) | Yiwei / Zihui | chore, test |
| [P09.2] Build the required home screen and mode navigation · [#68](https://github.com/zyw0815/COMP2059-Pong/issues/68) | 已完成 | P09.1 | MAIN、游戏图片／Live Demo、START、OPTION／INFO 入口和干净切换 | Zihui / Yiwei | enhancement, test |
| [P09.4] Define round completion and display the required score popup · [#70](https://github.com/zyw0815/COMP2059-Pong/issues/70) | 已完成 | P09.2 | 单局、11 分净胜两分、3 秒倒计时、开局锁球拍、每球 SCORE、整窗暂停／结果、New Game、已接受球速 | Yiwei / Zihui | enhancement, test |
| [P10.1] Add computer-opponent Pong and four power-up effects · [#71](https://github.com/zyw0815/COMP2059-Pong/issues/71) | 已完成 | P09.4 已验收并合入 develop | 两档电脑难度；单人／本地双人可选道具；板变大／变小、球加速／减速；中线随机出现向左右移动；图标清楚且不挡球路；限时效果核心 TDD | Yiwei 完整实现及 macOS / Zihui 独立复核及 Windows | enhancement, test |
| [P11.1] Add solo and cooperative Breakout progression with a boss encounter · [#73](https://github.com/zyw0815/COMP2059-Pong/issues/73) | 下一项，依赖已满足 | P10.1 已验收并合入 develop | 单人关卡 → 接道具 → 同侧前后合作 → 途中 Boss → 完整流程；两三个固定布局、一个独特 Boss，保留 Pong | Zihui 完整实现及 Windows / Yiwei 复核碰撞、伤害、合作及 macOS | enhancement, test |
| [P12.1] Add local rankings, history and background settings and verify M05 · [#76](https://github.com/zyw0815/COMP2059-Pong/issues/76) | 12 月 11 日已验收集成 | P11.1 验收并合入 develop | CSV 榜单／历史、八种实际生效的背景色、最终 INFO、所有玩法／模式／质量和双机验收；结果只存一次核心 TDD | Yiwei 完整实现并汇总 / Zihui 独立复核；两人各验本机 | enhancement, test, documentation |

**旧 Issue 去向。** 原 P14.1（#75）并入 P10.1（#71）；原 P11.1（#72）和 P13.1（#74）并入重新编号的 P11.1（#73）；原 P09.3（#69）和 P16.1（#77）并入重新编号的 P12.1（#76）。承接 Issue 的旧 P12.1／P15.1 范围一起保留。五张旧单关闭为 Superseded／Not planned，原讨论与历史不删，不勾成已实现。

**串行流程。** P09.4 → P10.1 → P11.1 → P12.1。每项从已合入上一项的最新 develop 开分支，任务内按责任分笔提交，完成后互审、双机检查并合回 develop。另一位只复核和验证当前任务，不提前实现下一项。P12.1 验收完成后才进入 M06，不能提前登记 M05 已完成。

**P10.1 已验收交接（12 月 8 日）。** [MR 审批与合并](https://github.com/zyw0815/COMP2059-Pong/pull/81)、[已完成的 Issue](https://github.com/zyw0815/COMP2059-Pong/issues/71) 和[共享验证记录](test-plan.md#p101-windows-verification-reported-on-9-december)已核对。两档均为 110 ms／600 px/s；Easy 延迟跟球，只有 Hard 的 10% 来球使用稳定的 90–130 px 预判偏差。四种道具为 1.5／0.5 倍，板长与未使用的下次击球蓄力持续六秒有效时间；快慢球在真正击球后生效，到对方回击时解除，加速上限 1170 px/s。每次得分、新局及清理均还原状态。菜单与真实独立演示已接受，演示每二十秒切换；蓝色增益、黄色减益，只有球速蓄力描边高亮。单局模型接口和有效断言已保留，多局接口与四项过时测试退役；完整套件 262 项。原实体手测沿用真实日期，接口清理后的 Windows 复测为自动化，不写成又做一次手测。Pong 的道具飞行期不自动套用到砖块／Boss，P11.1 实施前另定其持续与伤害规则。现有快照提供模式、难度、道具开关、比分和单局胜者；结果唯一标识和 CSV 写入仍由 P12.1 完成。

**P11.1 confirmed design, 8 December.** Zihui confirmed one visible Boss across three phases instead of the earlier level-then-Boss candidate: a 24-brick shield, a moving 22-brick formation with telegraphed hazards, and a moving exposed core with faster attacks. Solo uses left Q/A with a right-side Boss. The clarified cooperative layout has two left-side vertical paddles: Q/A is the leftmost rear paddle (x=30), and Up/Down is the forward paddle (x=80). Shields and Boss stay on the right. Lives and points are shared; the left edge is the miss line and the right edge is a wall. Attacks alternate paddle targets while travelling left, and both paddles can collect drops. Initial core health is 20; normal/fast/slow damage is 1/2/1. Size effects, unused charges and consumed flight effects each use six active seconds; fast pierces at most two bricks per paddle hit and slow still breaks shield bricks and damages the core at reduced speed. Phase changes preserve score/lives and clear transient effects; life loss clears effects and re-serves; Retry resets the encounter. Concrete parameters and obtainable core-phase drops are in the shared P11.1 contract. Implementation, Windows automation and the reported physical checklist are complete as of 9 December. Both formal Windows closure routes returned BUILD SUCCESS and exit code 0. Independent macOS verification, native IDEA inspection and review remain pending. No classic four-player Pong, level editor or persistence is included.

**P11.1 flight-rule revision, 9 December.** Zihui subsequently changed the confirmed contract: Classic fast/slow flight now ends at six active seconds or on an opponent return. Boss Fast destroys two shield bricks, rebounding at normal speed from the second; Boss Slow destroys none, rebounding at normal speed from its first shield contact. Core damage remains 1/2/1. Shared Classic-style charged-paddle outlines are implemented. The revised build passed 307 Maven invocations and 481 affected programmatic interface assertions, strict Javadoc for 52 production sources, and the unchanged 608-rule Sonar scan over 79 Java files with zero findings. Earlier physical acceptance retains its earlier rule scope; these changed contact rules await physical and independent macOS verification. The changes are ready for the requested task-branch delivery; independent verification remains pending.

**P11.1 phase-clear recovery, 9 December.** Zihui requested one shared life back for each completed Boss phase. Recovery is capped at three. Zihui clarified that the final victory result must retain the pre-recovery life count; only current lives receive the final-phase recovery. The revised build passed 316 Maven invocations and the affected 53 Boss/35 consistency assertions; physical and independent macOS checks of this recovery remain pending. Prior flight-rule results retain their dated scope. The changes are ready for the requested task-branch delivery; independent verification remains pending.

**P11.1 macOS 结果与 MR 准备（12 月 9 日）。** 已核对 Yiwei 在 P11.1 Issue 的独立报告：316 项 Maven、52 个生产文件严格 Javadoc、79 个 Java 文件／原 608 条 Sonar 规则零问题、21 项 INFO 与 32 项其他 JavaFX 检查通过；实体玩法／导航、按键、道具反馈、暂停与焦点恢复正常，MAIN Exit 与 Boss 游戏中标题栏关闭两次正式 Maven 启动均 BUILD SUCCESS、退出码 0。共享测试计划按原日期和实际范围追加，未补造环境版本或逐项手测。39 项 TC-018 为 Pass；TC-018.26／.39／.43 的 Windows 新规则实体范围及 TC-018.35 的独立四配置受控复测仍 Planned；未新增 IDEA 扫描结果。

**P11.1 MR 计划。** 先自检本次三份计划差异和九列表格，按共享文档与内部计划分两笔提交；获用户授权后推送现有任务分支。源为 `zihui-zeng/p11.1-add-solo-and-cooperative-breakout-with-boss`，目标 `develop`，负责人 xinguangjun、Reviewer zyw0815，里程碑 M05、标签 enhancement/test/M05，关联 GitHub Issue 73（学校编号另核对）。MR 使用 Summary／Verification／Related issue；说明规则、共用反馈与生命周期、316 项双端自动结果及各平台独立 GUI 数量，明确剩余 Planned 范围。不提前登记已批准／合并，不改 develop，不自动创建 MR。审核前核对源分支 CI 和待确认范围；合并时保留课程任务分支。

**P11.1 MR 审查跟进（12 月 9 日稍后）。** 用户已创建 GitHub MR 82。截图中的两项意见已核对：未蓄力回拍错误重置 Fast 剩余穿透次数；MR 已写 macOS 结果，但记录当时尚未提交。已新增双方球拍／新旧蓄力的四输入回归，修前两项失败（20 分期望实际 30 分），修后完整 Windows 320 项通过。预算只在消费新蓄力时初始化，未蓄力回拍保留次数与倒计时。此前 macOS 316 项不扩写为修复后复测；TC-018.12 待 Yiwei 独立复测，当前 38 Pass、5 Planned，其余四项待确认范围保留。用户已授权将代码、测试、共享验证记录和内部交接分四笔提交并正常推送。MR 正文／评论仍仅提供用户手动填写，不直接修改云端；修复后的 macOS 复测及原四项待确认范围保留。

**P11.1 验收收尾（12 月 9 日后续）。** 用户提供最新 macOS 复审截图：320 项干净构建与 52 源严格 Javadoc 通过，Fast 新增四输入修前两失败／修后全通过，独立复现只计 20 分；79 Java 文件与已验 Sonar 零发现版本逐字一致，仅复用扫描证据，不写成新扫描。截图未替代平台实测评论；记录明确来源为后续复审截图。TC-018.12 更新 Pass，当前 39 Pass／4 Planned。一次完成 Windows TC-018.26（当前新规则玩法／回血）、.39（道具蓄力描边）、.43（INFO 实体滚动与返回）；TC-018.35 的 macOS 四配置受控全流程由 Yiwei 独立完成后回传逐配置胜负、得分／生命、道具收集、结果不变性和释放结果。MR 正文与评论由用户手动更新，禁止代改；仍需在提交前说明数量、标题与中文翻译并自检。

**P11.1 球颜色统一（12 月 9 日后续）。** 用户完成当前 Windows 合并手测，反馈除球需变色外其他正常；TC-018.26／.39／.43 已登记实际正常，正式 Maven 进程 BUILD SUCCESS、exit 0。新要求独立归 TC-018.44：Boss 原有蓝快黄慢颜色，Classic 仍固定白；现通过不可变 Snapshot 暴露 flight multiplier，两模式共用颜色函数。未击球蓄力仅球拍描边，生效后球蓝／黄，到期、终止或清理白；INFO 和详情同步说明，未改玩法。Windows 322 项及新实际画面26断言通过，新增颜色实体/macOS待确认；TC-018.35 macOS独立四配置受控复测仍待回传。当前 42 Pass／2 Planned（35、44）。本轮本地改动尚未提交推送，MR文案只交用户手动处理。

**P11.1 四配置补齐（12 月 9 日再后续）。** 用户提供 Yiwei 的 macOS TC-018.35 复测截图：单人／合作 × 道具关／开四组合均自然胜利，各 460 分；两组开启道具运行均接到四类道具。自然生命耗尽、完成结果保留、释放及迟到输入均通过，96 场景断言、退出码 0。接口本轮刷新失败，明确以用户提供截图为报告来源，不写成平台新评论。仅补受控复测，不新增 JUnit／Javadoc／Sonar 执行记录、不虚构生命数或耗时。TC-018.35 现 Pass。由于此前用户已确认三项 Windows 手测，且随后新增球色 TC-018.44，当前为 43 Pass／1 Planned。仅新球色实体及 macOS 复测待确认；文档和球色改动仍在本地，未提交推送，MR 正文只提供用户自行填写。

**P11.1 球色双方确认（12 月 9 日最终补充）。** 用户明确回复 TC-018.44「Windows 和 macOS 都已确认正常」。按该实体确认更新新球色用例 Pass；目前 TC-018 共 44 项全 Pass。保留 Windows 新颜色代码 322 项和 macOS 先前规则修复后 320 项完整套件各自范围，球色双方实体确认不扩写为新 macOS 322 项或质量扫描。旧状态记录作为真实历史保留。用户已授权把本轮球色实现、测试、共享验收记录和内部交接分四笔提交并推送现有 P11.1 分支；MR 正文／评论仍由用户自行更新，不代改。

**P12.1 数据与设置。** 本地 UTF-8 CSV 保存结果唯一标识、姓名、日期、模式、规则／难度、单人／合作、道具开关、胜负、得分／关卡及适用用时；所有支持模式进历史，可比配置才排名，经典双人可只进历史。确认排行资格与并列规则，验空／损坏／不可写／重启及数据保护。真实玩家数据不进 Git。八色和准确 INFO 必做，音效、额外动效与小幅界面优化只在必做完成后安排。

**样式沿用。** 开工前读 `MenuStyle`、`NavigationPage`、`PongView`、`FxPage` 与相关图片／预览，启动现有页面对照；优先复用字体层级、配色、按钮状态／焦点、标题与内容基线、留白、遮罩和动效。新模式允许内容不同，不能自行换成另一套视觉风格。背景色更换只作用于约定表面，始终检查文字／球／球拍可读性。复核时把新旧页面并排看，并检查默认窗口、键盘、切换跳动／闪白；显著风格变化先让 Yiwei 确认。

**排期与编号（12 月 12 日调整）。** 保留 M06 的 11–12 日及 M07 的 13–14 日阶段排期。为避免演示准备和文档重复整理，M06 收为 P13.1 三端源码 ZIP 验证、P13.2 全部项目文档；M07 收为 P14.1 视频录制／剪辑／字幕、P14.2 全部交付检查。原分散候选并入四项，实际完成日期按真实验收记录。

#### P09.4 已确认规则与分工 · 12 月 7 日

以下为 12 月 7 日议定、12 月 8 日完成验收的 P09.4 行为契约；实际测试与失败历史见共享测试计划。课程仅写每个 round 后弹出 SCORE；团队在经典 Pong 中把 round 定义为一次发球至漏接结束的对打，与 11 分净胜两分的一局分开；本次一局即决定整场胜负。

- **得分／局／场：** 每次漏接给对方一分；单局至少 11 分且领先两分才结束，10:10 后继续，不设封顶分；单局定胜负，该局胜者就是整场胜者。这里只采用乒乓球的计分／胜负规则，不顺带引入其发球轮换或交换场地。
- **开局倒计时：** Play 或 New Game 进入球台后，球台范围全屏半透明遮罩显示 3、2、1、GO；倒计时共 3 秒、数字大小不变，只放大说明文字；倒数期间球与双拍都锁住，提前按键不排队到开局后执行。
- **每球 SCORE：** 每次对打结束，上方临时弹出得分方和本局累计比分，包含赢下局／场的最后一分；它不是常驻比分，也不是只在局末弹出的结果页。普通得分后与下一次发球倒计时共用 3 秒（3、2、1、GO），SCORE 弹出、停留、完整收回都安排在这 3 秒内，替代原 1.5 秒等待，不另叠加等待，不用点确认。必须同时满足倒计时结束、SCORE 已完全收回才发球；若动画卡顿，延后发球，不能在面板尚未收回时提前发球。
- **局／场结束：** 一局结束即停止游戏，用整窗遮罩展示胜者和最终点分，背景与右下提示一起模糊、压暗，文字和按钮放大；只提供 New Game／Exit to Main Menu。New Game 释放旧会话、清空所有分数／局数和输入、复位球拍与球，重新完整倒计时；经典 Pong 没有 Next Game。
- **赛制配置：** 经典 Pong 固定使用单局。模型保留显式配置较长奇数局赛制的能力供以后设置使用，配置只影响新一场；本次不做设置控件。
- **暂停菜单：** Esc 打开／关闭，只留 Resume、New Game、Exit to Main Menu；移除单独 Reset／Start Game／应用 Exit，主页 Exit 与标题栏关闭保留。New Game 合并清分、复位与重开能力。菜单覆盖完整游戏内容区，球台和右下 Esc 提示一起模糊、压暗；标题／按钮／提示一同放大，暂停期间不消耗倒计时或 SCORE 时间。
- **球速手感：** 发球更慢，每次有效击中球拍小幅提速，到总球速上限后保持；撞墙不加速，修正角落反射后逐轴截断造成的意外减速。每次新发球恢复初始球速。双方已接受初始分量 ±3 px／10 ms、约 424 px/s 总速，每次有效球拍反弹 +30 px/s，总速上限 780 px/s；球速与计分／结算分成独立提交，不改已接受的球拍 600 px/s 和 50 ms 输入恢复上限。
- **分工／验证：** Yiwei 完整负责规则、倒计时、SCORE 与结束界面、球速、测试和 macOS 验证；Zihui 独立审阅并完成受影响 Windows 检查。选定核心 TDD 为对打／局／场结束条件与单次完成通知；界面和手感按实际开发后验证。倒计时、SCORE 和结束状态均检查 New Game、失焦、返回主页、关窗及旧回调取消。TC-012.4 在任务分支记录实际输入和结果，历史实测保留。

### M06 · 跨平台验证与全部项目文档

**排期与验收。** 阶段计划为 12 月 11–12 日；12 月 12 日确认两项分工。Zihui 主责三端验证，Yiwei 主责全部文档，双方交叉复核。文档可先整理，最终测试汇总等 P13.1 的真实结果；协调测试计划的接入顺序，避免同时覆盖。既有发布游戏包的验证不替代学校源码 ZIP 的三端实跑。

| 英文 Issue 标题 | 依赖 | 范围和验收 | 主责 / 复核 | 标签 |
| --- | --- | --- | --- | --- |
| [P13.1] Validate one school GitLab ZIP across three environments | 已验收 M05／P12.1 | 同一学校候选源码 ZIP 在 macOS、Windows、实验室电脑解压、构建、运行 JUnit 并实玩。检查全部支持模式、资源、设置／语言／音效、存档和生命周期；在 TC-013 记录真实执行人、环境、命令、结果及失败复测 | Zihui / Yiwei。Zihui 组织执行和汇总三端记录，Yiwei 审核；执行人按实际操作登记 | `M06`, `build`, `test`, `documentation` |
| [P13.2] Finalise and verify all project documentation | M05／P12.1；最终测试汇总依赖 P13.1 | Yiwei 完成 README、最终高层类图 PDF、IDE 生成的 Javadocs、共享计划及测试证据；核对五项新增、MVC 与五个 OO 模式、真实贡献、来源、格式／链接及 README 1,000 词口径。文档与同一候选源码一致 | Yiwei / Zihui。Yiwei 整理全部项目文档，Zihui 对照实现和实测证据审核 | `M06`, `documentation`, `test` |

### M07 · 演示视频与正式交付

**排期与验收。** 12 月 13 日完成录制、剪辑、字幕和互审，14 日 10:00 前完成全部交付核对，课程截止为当天 12:00。可提前录游戏／Git 素材及检查仓库；最终成片与交付验收依赖 M06 的真实验证和定稿文档。

| 英文 Issue 标题 | 依赖 | 范围和验收 | 主责 / 复核 | 标签 |
| --- | --- | --- | --- | --- |
| [P14.1] Record, edit and review the assessed demonstration | P13.1、P13.2 | Zihui 录制并讲解游戏功能演示，Yiwei 录制并讲解 Git、文档、设计、实现、测试和贡献部分；Zihui 核对事实、剪辑和加完整同步字幕。覆盖游戏、Git、维护／重构、MVC 与五个 OO 模式、五项新增、文档测试、真实贡献及规范要求的使用声明。MP4 放 `video/`，不超过十分钟，音画和字幕清楚 | Yiwei 领单统筹，两人按上述分工录制并讲解；Zihui 复核内容、剪辑和字幕；Yiwei 看完整片复核导出，双方确认事实 | `M07`, `documentation` |
| [P14.2] Verify all final coursework deliverables and submission readiness | 最终验收依赖 P13.1、P13.2、P14.1 | 核对学校最终候选、Private、两位教师 Maintainer、评估分支、所有文件格式／目录／链接和可访问性，比较最终 ZIP 与 M06 运行相关输入；变更处补受影响复测。检查误入的私有／本机文件及玩家数据、双方声明表和 Moodle 实际提交状态 | Zihui / Yiwei。Zihui 汇总所有待交付检查，Yiwei 复核最终版本、交付文件和实际提交状态；双方本人签署并完成所需提交 | `M07`, `documentation`, `test` |

原独立演示准备、视频及三个文档候选合并到上述四项；旧候选不另开 Issue。GitHub 已核对的任务为：P13.1 [#87](https://github.com/zyw0815/COMP2059-Pong/issues/87)；P13.2 [#88](https://github.com/zyw0815/COMP2059-Pong/issues/88)；P14.1 [#89](https://github.com/zyw0815/COMP2059-Pong/issues/89)；P14.2 [#90](https://github.com/zyw0815/COMP2059-Pong/issues/90)。里程碑：[M06](https://github.com/zyw0815/COMP2059-Pong/milestone/7)，[M07](https://github.com/zyw0815/COMP2059-Pong/milestone/8)。学校对应单按后续授权另行安排，编号分别核对。

#### P14.1 录制准备 · 12 月 13 日

**当前状态。** 已核对 GitHub P14.1 Issue 的分工和验收，并从最新 `origin/develop` 建立 `yiwei-zhang/p14.1-record-assessed-demonstration`。录制相关的源码、测试、资源、README、类图 PDF、Javadocs、测试计划和基线共 449 个文件，与学校本地已合入 P13.2 的候选逐项一致；VPP 按 Yiwei 的决定只留 GitHub。学校 M06 阶段审核单独推进。当前为录制准备，两人分段录制的画面、本人录音、剪辑、字幕及完整成片复核待完成。

**录制依据。** 详细规范 §05 要求依次展示：游戏；Git；文档、设计与新增；个人贡献。评分表的高分视频要求完整字幕、音频讲解及清楚的工程解释。Issue Sheet 的 `Uses of Generative AI` 栏要求在视频和声明表中如实说明相应使用。目标成片 **9:35**，上限 **10:00**，片头、过渡、片尾均计入。下列时间是剪辑预算，须试读后按真实语速调整。

##### 1. 录前准备与素材

- 成片展示学校 GitLab、学校项目源码和实际游戏。关闭私有 GitHub、内部计划、Requirement、聊天窗口和通知；IDE 隐藏本机绝对路径及无关文件。图只展示 `diagram/Pong-High-Level-Design.pdf`。
- 推荐 1920×1080、30 fps，代码和浏览器文字放大到录后可读。先录一段十秒样片，确认本人讲解能听清、游戏音效不盖住人声、代码和字幕不挤在一起。
- 游戏使用默认英文；按录制用设置检查实际键位。默认 P1 为 **Q/A**，P2 为 **↑/↓**，不是 W/S。录制前确认名字、音量、背景和道具开关。用独立数据目录准备演示记录，保留自己的正常存档。
- 游戏长过程分段录制，保留真实的道具拾取、两块砖／零块砖、Boss 三阶段和结束画面。剪去等待；阶段跳切用字幕标注，不改代码、改存档或把首页自动演示当作手动实玩。
- Zihui 录制并讲解 `01-game`；Yiwei 录制并讲解 `02-git` 至 `06-contributions`。每人先录干净画面，再录本人讲解，方便 Zihui 剪辑。原始片段按下表编号命名，交接时注明采用的段落与重录项；原片保存在仓库外，只有最终 MP4 放 `video/`。

| 素材 | 必须拍到的内容 | 对应证据 |
| --- | --- | --- |
| 01-game | MAIN；Classic 开局／有效回球／每球 SCORE／暂停；电脑档位；同侧双拍；四种道具；砖块；Boss 三阶段；OPTION／INFO／历史与榜单 | 当前游戏；README §§2、4；`BackgroundSettings` 默认键位 |
| 02-git | 学校 GitLab 的提交图和评估分支；M05／M06 里程碑与标签；一条有验收及复核的 Issue；P13.2 MR 的实际差异、审批、合并和通过的流水线；一项模式重构的提交差异 | 学校项目页面；P13.1／P13.2 的实际任务记录；提交图中的物理查询和页面生命周期重构 |
| 03-design | 类图全貌及模式区域；README 重构表；模型和控制／视图边界；五种模式的接口、实现及调用者 | `diagram/Pong-High-Level-Design.pdf`；README §3；下方代码导航 |
| 04-additions | 五项新增各自的规则入口，而非只展示 UI 类 | README §4；下方代码导航 |
| 05-api-test | Javadocs 类说明、参数／返回／异常；README 的测试表与真实 TDD 历史；计分测试；三端原日期记录和当前适用的 CI | `javadocs/org/comp2059/pong/PowerUpEffects.html`；README §5；`Plan/test-plan.md` |
| 06-contributions | 两人的实际分工及一项交叉复核例子；核实后的实际辅助使用说明 | README §1；P11.1 Fast-shot 修复与 macOS 四输入复测；双方最终声明表 |

##### 2. 成片顺序与时间预算

**主讲分工：00:00–02:10 为 Zihui 的游戏功能演示；02:10–09:25 已写定的其余讲解段由 Yiwei 负责。**

| 时间 | 画面及必须讲清的内容 |
| --- | --- |
| 00:00–00:20 | MAIN 起；OPTION 中 Background、Display／语言、Controls 和 Audio 一掠而过，INFO 和历史／榜单各给清楚一帧。开头不放长片头。 |
| 00:20–00:45 | 实玩 Classic：Q/A 与方向键、一次回球、每球 SCORE／下次发球，Esc 暂停。说明 11 分且领先两分、移动拍擦球。 |
| 00:45–01:10 | 电脑 Easy／Hard；四种道具的清楚片段。说明难度改变预测；尺寸与下一击速度分开，生效时间只计算有效游戏时间。 |
| 01:10–01:35 | 合作双拍独立移动；后拍回球穿过前拍；砖块靶阵；Normal／Fast／Slow 的砖块差异。 |
| 01:35–02:10 | Boss 三阶段、红色预警与子弹、躲避、护盾／核心和实际结束画面。 |
| 02:10–03:15 | 按“里程碑 → Issue 验收和标签 → 分支和提交差异 → MR 互审／CI → develop／main”解释一次真实流程；说明保留评估分支及 `.gitignore`。 |
| 03:15–04:00 | 类图全貌后放大 MVC。状态从模型快照到视图；控制器传入输入和时间，视图不判分。解释 SRP、封装，以及依赖输入接口的用途。 |
| 04:00–04:35 | 用一处旧缺陷和一处结构重构解释“先复现修错，再保持行为改结构”：右拍位置＋测试；静态边界改为每场独立 `PlayfieldBounds`。 |
| 04:35–06:40 | 五个 OO 模式各约 25 秒，按 README 顺序：Strategy → Observer → Adapter → Factory Method → Template Method。每个点出问题、接口／参与者、一次真实调用、收益和代价。 |
| 06:40–07:45 | 按五项新增逐个打开代码位置，把之前的实玩与实现连起来，约 13 秒一项。 |
| 07:45–08:55 | Javadocs 参数、返回和异常；测试表五项；TDD 的真实 Red／Green；M06 三端 433 项结果和日期。不要等待 Maven 重新跑完整套件。 |
| 08:55–09:25 | 两人具体贡献与一项“对方发现／修复、本人复测”的例子。 |
| 09:25–09:35 | 根据双方真实使用情况录制简短说明，与最终声明表一致。实际文字须由双方确认；如需更长，从游戏等待片段腾时间，不能加到十分钟以外。 |

##### 3. 英文讲解草稿

下列第一稿由 Zihui 试读游戏功能演示段，Yiwei 试读其余讲解段。源码标识符在画面上指给老师看，不必逐个拼读。Zihui 核对技术和贡献表述后，按两人的最终本人录音制作同步字幕。

**00:00–02:10 · Game demonstration · Zihui**

> I am Zihui Zeng. I will demonstrate our maintained version of Pong. Main leads to the game, settings, instructions and local records. Settings include background colours, language, key mappings and individual sound effects. History and rankings show completed games.
>
> Classic keeps the original local two-player game. The default controls are Q and A for player one, and the arrow keys for player two. Each rally shows SCORE before the next serve. A game needs at least eleven points and a two-point lead. Moving the paddle during contact changes the ball's vertical velocity. Escape pauses the game without consuming active-play time.
>
> We added computer opposition with Easy and Hard modes. Hard predicts the ball's path after wall reflections; it does not get a faster paddle. Both have a reaction delay. Grow and Shrink change paddle size. Fast and Slow charge the next valid hit. Size and speed effects are separate, and their timers use active play rather than paused time.
>
> In cooperative Breakout, both players defend the same side. The rear paddle's outgoing return passes through the front paddle. Normal shots break one brick, a Fast charge allows two, and Slow rebounds without destroying one.
>
> The Boss has three phases. It starts behind a shield, then moves and fires, and finally exposes a moving core. The red warning shows the attack lane before a bullet is fired. Players must return the ball and dodge. These clips show the actual progression and result. I will now hand over to Yiwei for the development process and design.

**02:10–03:15 · Git usage · Yiwei**

> I am Yiwei Zhang. We planned work through milestones and issues with owners, labels and acceptance checks. This issue connects the requested work to its verification and review. Each task branched from develop. We kept test, fix and refactoring commits separate where they had different purposes.
>
> This collision change moves contact calculations behind a shared interface. Its diff shows a structural change rather than a new scoring rule. The related checks compare the previous and refactored behaviour.
>
> This merge request shows the actual changes, the other member's review and the passed pipeline. Reviewed tasks went into develop; accepted milestone versions went into main. We retained assessment branches. The ignore file excludes generated build outputs and local IDE files. CI checks the build and tests, while desktop records cover gameplay and platform-specific behaviour.

**03:15–04:00 · Architecture and principles · Yiwei**

> This high-level diagram groups the final classes and interfaces by package and shows their relationships. MVC is separate from our five OO patterns. GameSession and BreakoutSession hold rules and state. Controllers translate input and advance the game. Views draw snapshots.
>
> This follows single responsibility: repainting cannot award a point, and a rule test does not need a window. Private geometry protects paddle state. Input interfaces separate logical movement from JavaFX key events. The extra classes require more wiring, but let us test and change these responsibilities separately.

**04:00–04:35 · Maintenance and refactoring · Yiwei**

> We separated bug fixes from refactoring. The invisible right paddle still received input, so tests led us to its position rather than the drawing code. We corrected the inset and reran the same collision case.
>
> For refactoring, static playfield edges let one game affect another. Each session now owns immutable PlayfieldBounds. We must pass those bounds consistently, but a smaller court no longer changes another game's collision checks. The session-isolation test checks that case.

**04:35–05:00 · Strategy · Yiwei**

> Wall and paddle contacts need different geometry calculations. WallContactQuery and PaddleContactQuery implement ContactQuery.find. Ball asks them for possible contact times, then chooses contact order and scoring priority. We can change a calculation without changing the tick's decisions. The cost is extra query objects. Contact tests check corners, overlaps and timing.

**05:00–05:25 · Observer · Yiwei**

> GameSession owns our custom observer registration, removal and notification code. ScoreObserver receives score changes; RoundObserver receives completed rallies. They are separate because Reset changes scores without completing a rally. The model does not call a particular view. Pages must unsubscribe when released, and tests check removal and one notification per completion.

**05:25–05:50 · Adapter · Yiwei**

> FxInputAdapter converts JavaFX key presses and releases into PaddleInput actions. This lets us remap controls without changing movement rules. It also clears held input on focus loss and close. The cost is that the adapter must manage event consumption and input lifetime. Tests cover remapping, simultaneous keys and closed adapters.

**05:50–06:15 · Factory Method · Yiwei**

> ScreenCreator.show replaces the old page and calls createPage. GameScreenCreator and NavigationScreenCreator override that method to construct different FxPage objects. Page construction can change without rewriting the replacement steps. This adds creator subclasses, so we checked both the returned page types and repeated page replacement.

**06:15–06:40 · Template Method · Yiwei**

> FxPage.show and close define the page lifecycle. Concrete pages provide bind and release. The fixed order stops pages from reopening after closure and runs release once. Factory Method chooses which page to create; Template Method controls how a page opens and closes. Each page must still release its own listeners, input and animation.

**06:40–07:45 · Addition implementation · Yiwei**

> ComputerOpponent.update uses delayed observations. Its target calculation predicts reflected shots on Hard; PickupSteering only takes an item detour when defence remains possible.
>
> BreakoutController.input and pulse handle the two players independently. BreakoutSession keeps both paddles on the left and allows the rear return through the front one.
>
> PowerUpEffects.activate stores size and shot channels separately. takeShotMultiplier consumes a charge on its owner's valid hit, and advance handles active-time expiry.
>
> BreakoutSession.formation creates the targets. brickContact and chargeFlight enforce brick damage and the two-brick Fast allowance, which an uncharged return cannot renew.
>
> updateAttack controls the Boss warnings and shots. The session applies core damage and captures the winning result before the final life reward, so that reward cannot inflate ranking lives.

**07:45–08:55 · Javadocs and testing · Yiwei**

> The generated Javadocs explain class responsibilities and API behaviour. For activate, the parameter and exception tags define valid player indices and pickup types. takeShotMultiplier documents its return value and the fact that it consumes a charge. These details help callers use the API correctly.
>
> Our test plan covers unit rules, integration and desktop checks. README cases include the test class, method, inputs, expected result and actual result. We used JUnit and supplied clocks and random seeds where repeatability mattered.
>
> TDD was selective. The historical scoring test failed because the game ended at eleven to ten. We changed the completion rule to require a two-point lead. The current deuce test continues to forty-two to forty and rejects later scoring.
>
> The recorded M06 source-ZIP runs passed all 433 tests on macOS, personal Windows and a lab desktop. The records retain their actual dates and testers. Automated passes and CI do not replace the separately recorded desktop checks.

**08:55–09:25 · Personal contributions · Yiwei**

> I worked on session rules, collisions, scoring, the computer opponent, items, records, settings, integration and documentation. Zihui Zeng worked on the build setup, JavaFX migration and navigation, Breakout, Boss encounters and three-environment test coordination. We reviewed each other's work. For example, after Zihui fixed the Fast-shot allowance, I repeated the four cases on macOS.

**09:25–09:35 · Actual use statement**

此段待双方按实际情况确认后写定；不预填“未使用”或“仅纠错”。当前录制脚本已使用辅助起草，录制讲解和提交的任何使用说明应与双方实际使用及签署声明表一致。

##### 4. 预先打开的代码位置

以下路径都相对仓库根目录；录制时用 IDE 搜索类／方法，不在成片输入长路径。

| 画面 | 文件和定位 |
| --- | --- |
| 模型／边界 | `pong/src/org/comp2059/pong/GameSession.java`；`PlayfieldBounds.java`；`Paddle.java` |
| MVC | `pong/src/org/comp2059/pong/control/PongSessionController.java`；`pong/src/org/comp2059/pong/fx/FxPongController.java`；`PongView.java` |
| Strategy | `pong/src/org/comp2059/pong/ContactQuery.java`；`WallContactQuery.java`；`PaddleContactQuery.java`；`Ball.java` 的 `advanceTick` |
| Observer | `GameSession.java` 的 `addScoreObserver`、`removeScoreObserver`、`addRoundObserver`、`removeRoundObserver` 和通知；`ScoreObserver.java`；`RoundObserver.java`；`fx/GamePage.java` 的 `release` |
| Adapter | `pong/src/org/comp2059/pong/fx/FxInputAdapter.java`；`pong/src/org/comp2059/pong/control/PaddleInput.java` |
| Factory Method | `pong/src/org/comp2059/pong/fx/FxPongApplication.java` 的 `ScreenCreator.show`、`createPage` 及具体创建者 |
| Template Method | `pong/src/org/comp2059/pong/fx/FxPage.java` 的 `show`、`close`、`bind`、`release`，对照 `GamePage.java` 和 `NavigationPage.java` |
| 电脑 | `pong/src/org/comp2059/pong/control/ComputerOpponent.java` 的 `update`、`chooseTarget`、`predict`；`PickupSteering.java` |
| 合作／砖块／Boss | `pong/src/org/comp2059/pong/breakout/BreakoutController.java` 的 `input`、`pulse`；同包 `BreakoutSession.java` 的 `formation`、`brickContact`、`chargeFlight`、`updateAttack` |
| 道具／API | `pong/src/org/comp2059/pong/PowerUpEffects.java` 的 `activate`、`advance`、`takeShotMultiplier`；对应 Javadocs |
| 测试 | `pong/test/org/comp2059/pong/MatchScoreTest.java` 的 `deuceContinuesUntilTwoPointLead`；README §§5.2、5.3；`Plan/test-plan.md` 的 P13.1 三端记录 |

##### 5. 给 Zihui 的剪辑与回片要求

1. 按上面的四大段顺序剪；五种模式和五项新增都要留下“为什么＋在哪里”的讲解及对应画面。不要只保留名称或以快速滚屏代替解释。
2. 使用 Zihui 游戏功能演示段和 Yiwei 其余段落的本人最终录音制作完整同步英文字幕，保留类／方法拼写；统一两段人声音量。字幕放在预留区，不挡关键代码、计分或道具状态；同一句太长就拆开。
3. 原片里的等待、导航失误和重录段可剪去；不拼接成并未发生的连续通关或新测试。历史测试和 CI 画面保留适用日期／范围。
4. 输出 H.264 视频、AAC 音频的 MP4，建议文件名 `Pong-Demonstration.mp4`；最终以课程明确命名要求为准。总时长目标 9:35，字幕、片尾及媒体尾部均算时长。用 `ffprobe` 读取实际时长和流，再完整播放检查同步、音量及代码清晰度。
5. Yiwei 看完整个导出文件，双方确认事实、贡献、实际使用说明和字幕。最终文件放 `video/` 后再按 P14.1 发 MR；录制、剪辑或复核尚未完成时不勾选验收项。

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
| A02 · 速度上限不对称 | `Ball.speedLimitCheck`（原版 `pong/src/org/comp2059/pong/Ball.java:135`） 只钳制大于 6 的分量。从 (100,100) 各走一步，速度 (20,-20) 到 (106,80)，(-20,20) 到 (80,106) | **受控复现**。旧版普通发球为 ±6，常速对打是否能到超限输入待实测。P05.2、P06.4、P10.1 |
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
| A16 · 资源和持久化 | 九个源码未见 MAIN 图片、FXML 或持久化。新增布局、图片、数据后，资源大小写、ZIP 相对路径和首次/失败写入需要验证 | **交付验证风险**。P09.1、P13.1、P14.2 |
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
| S11 | 重复选择与接口隔离。 `keyTyped`、 `keyPressed`、 `keyReleased` 的键码分支和两侧标志 | P06.7 处理实证缺陷，P07.4 集中键位与状态；P09.1 提取现有 JavaFX 输入 Adapter。P10.1 的电脑难度另作新行为验收 |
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
| FXML、Scene Builder 与控制器初始化，pp.1–9、28–30 | P08.2、P08.3 核对 MVC 边界。采用 FXML 的页面由 FXML 描述控件与布局，控制器转交输入和显示反馈，模型维护碰撞、计分和比赛规则。核对 `fx:id`、事件处理器和 `@FXML` 注入，控件绑定在 `initialize()` 中完成。P10.1、P12.1 验证默认值、有效输入和错误提示；当前代码式页面不据此写成已使用 FXML |
| CSS 与布局资源，pp.9–18 | P09.2、P12.1 按实际重复评估样式表，用样式类统一首页和设置页的常用控件。验收颜色设置和视觉反馈。P13.1 从解压后的 ZIP 实际启动，检查 FXML、CSS 和图片能找到并正确加载 |
| 界面响应与后台任务，pp.19–22 | P08.2 检查 JavaFX 应用线程上的回调能及时返回。P12.1 若需要耗时读档，可用 `Task`，需反复执行时再评估 `Service`。模拟慢读和读取失败，验证页面仍可操作，离开后旧任务的结果不会写回已退出的页面 |
| 单窗口页面切换，pp.22–24 | P09.2 可在同一 `Stage` 和 `Scene` 中更换根节点。沿首页、选模式、开局、返回、重进的路径检查，退出旧页面时清理该局的计时与监听，确保新局的焦点和状态正确 |
| 时间线、过渡与界面反馈，pp.24–28 | P09.4、P10.1、P11.1 若使用动画，用于提示回合结果、Boss 攻击或道具状态。按实际用途统一时长和反馈。回归得分、Boss 伤害与道具到期由模型判定，返回或重开后旧动画及回调结束 |

### M05 五模式重构依据

P09.1 只重构既有 Pong 行为。12 月 6 日，按 Yiwei 在本聊天中“全部五种由助手完成”的授权，助手在任务分支编写了以下实现与测试，并执行本机自动化验证；不能把这些代码写成 Zihui 已实现或 Yiwei/Zihui 已亲自实测。原定共同编写的分工随此授权调整，Yiwei 汇总并检查，Zihui 负责独立代码／设计审核及 Windows 验证。正式交付前由成员按课程要求核对辅助范围、实际作者与必要披露。

| 模式与课程位置 | 实际参与者和协作 | 收益与代价 |
| --- | --- | --- |
| Strategy · Lecture 02 pp.4–8 | Ball.advanceTick 是上下文，经 ContactQuery.find 委托 WallContactQuery 和 PaddleContactQuery；Motion 提供同一份查询输入，BallContact 保留面／角几何 | 墙和平面／角算法脱离行程与计分循环，新增算法只需实现候选接触契约；增加接口、对象和一次委托。保留原选择顺序，不为未来道具提前加规则 |
| Observer · Lecture 03 pp.17–21 | GameSession 维护 LinkedHashSet 注册表；ScoreObserver 是通知接口，FxPongController 订阅 PongView.showScores；reset／awardPoint 完成状态更新后通知，退出取消并清空 | 比分不再每帧轮询重写；初次注册立即显示，重复注册不重发，按注册顺序通知，允许取消。增加订阅生命周期；回调在所属线程同步执行，不能改玩法状态或抛异常。这是项目自定义注册／取消／通知，不把框架焦点监听算成 Observer |
| Adapter · Lecture 03 pp.14–17 | Scene 的事件过滤器接收 EventHandler<KeyEvent>；FxInputAdapter 实现该入口，把 JavaFX 键码和事件转换为 PaddleInput 的 press／release／clear；PongSessionController 实现逻辑输入 | 将原 FxPongController 已存在的适配职责独立出来，可用记录型逻辑输入测试；增加一个接口与适配对象。动画、渲染和监听装卸仍归 FxPongController，不改变键位或速度 |
| Factory Method · Lecture 03 pp.4–9 | FxPongApplication.ScreenCreator 是 Creator，GameScreenCreator／SessionScreenCreator 真实覆盖 createPage(Stage)，返回共同 FxPage；产品为 GamePage／SessionEndedPage | 把页面构建及会话归属放到具体创建者／产品；避免外层重复创建细节，增加创建者类型。不是 switch 工厂或单个 createFoo 帮助函数 |
| Template Method · Lecture 04 pp.18–22 | FxPage.show 固定校验、建 Scene、bind、安装 Scene、sizeToScene；两个产品分别覆盖 bind／release，final close 只释放一次 | 页面的固定显示顺序集中，页面自己拥有回调和资源；增加一次性产品约束。与 Factory Method 共用页面重构，但创建覆盖和显示序列是两套独立协作，不重复计同一方法 |

**分支与基线。** 分支为 `yiwei-zhang/p09.1-apply-five-oo-patterns`，从 develop 建立。助手先在跟踪输入的独立副本运行 JDK 26.0.2.1／Maven 3.9.16：原套件 132 项全部通过。最终套件 155 项、12 个测试类全部通过；严格 Javadoc 为零警告，608 规则 Sonar 扫描全部 32 个 Java 文件为零发现。IDEA 使用原 Project Default 配置和实际 Java 8 模块语言级别；早先扫描的工具类私有构造器警告已有保留理由；测试夹具整理后的最终扫描为零代码错误／警告、14 条英式拼写及 7 条调试建议，逐项见[本机检查](test-plan.md#p091-macos-refactoring-checks)，不称零警告。

**提交与验证。** 按时区文字、Strategy、查询断言、Observer、订阅断言、Adapter、转换断言、共同页面重构、关闭顺序、扫描修正、测试夹具整理、英文结果及中文交接分别提交；Factory Method／Template Method 形成同一个可运行页面变化。每个代码步骤都重跑当时的全套，新增测试保留原行为用例，不为凑数拆空提交。

**测试清理。** 逐类核对全部 12 个测试类及 CollisionFixtures：没有残留 Swing 事件／计时器依赖或无人调用的夹具方法。重复的速度字段反射准备统一复用 CollisionFixtures.velocity；不删除有效用例换取较小数量。BallMovement 的普通／超限发球采样各有不同输入和断言；BallCollision 负责模型几何，GameSessionCollision 负责碰撞与计分时序，终止测试必须保留独立子进程及输入／输出协议。新增三类只覆盖接触查询、订阅和事件转换，不能用最终位置断言替代这些边界检查。TC ID 和既有结果保留。

**本机桌面证据。** 助手运行真实 Stage 的按钮、比分与生命周期探针、30 次页面替换，以及 JavaFX Robot 原生按键和跨窗口失焦／窗外松键检查；600 px/s、50 ms 上限和 1500 ms 等待由保留的受控时钟测试核对。另用临时 UI 驱动 agent 验证两次正式 Maven 启动，Leave／Exit 和标题栏关闭均 BUILD SUCCESS、退出 0。临时探针的首次标题栏检查误把关闭引发的失焦计时当成额外移动，修正为检查关闭后停止；原始失败与修正输出保留在临时验证目录，不当作游戏缺陷或新关闭异常。当前结果不是 Yiwei 的新一轮手感报告，也不是 Zihui 的 Windows 记录。

**独立审阅与下一步。** Zihui 已于 12 月 6 日在 P09.1 回复：Windows 干净套件 155 项、严格 Javadoc、32 个 Java 文件的 608 规则 Sonar、原生 IDEA 检查、物理输入／焦点／计分／等待／Reset／离场／新游戏及两个正式 Maven 关闭路径通过；补充的 30 次页面替换、比分更新、清理和物理对照通过，五种模式协作无阻塞项。回复未重述精确系统／工具版本或 Windows 对照次数，记录不擅自补值。本次只据该真实回复更新结果与五条 TC 的 Pass，33 项构建输入与受检版本一致。已按 Yiwei 授权使用 gh 打开 [P09.1 MR](https://github.com/zyw0815/COMP2059-Pong/pull/78)，目标为 develop、审阅人为 xinguangjun，标签 chore／test／M05，归属 M05 里程碑。首轮 MR CI 155 项通过、失败／错误／跳过均为零。Zihui 随后对当前 MR 版本正式批准，Yiwei 授权合入 develop；合并后 CI 再次通过全部 155 项。正文沿用 Summary／Verification／Related issue，并保留五种模式的实际协作及取舍；任务评估分支保留；现已核对并勾选 8 项验收，关闭 GitHub P09.1 Issue，没有新增评论。共享改动为 22 个文件，AGENTS.md 和本计划为私有改动，不进入学校同步；后续学校 MR 的关联 Issue 改为学校实际编号。

**评分证据。** 五种均来自课内，MVC 另列。会话隔离、职责拆分、碰撞方法提取等保留为 M04 的重构成果，不充当五种 OO 模式名称。电脑难度、道具、关卡、合作及 Boss 的新规则在各自新增 Issue 验收，不作为 P09.1 的行为保持证据。P12.1 核对实际参与者、协作、替代方案、代价、回归和可演示性；学术依据先记线索，最终 README 对照实现统一引用。正确使用五种模式和五项新增分别是目标，不预先承诺评分结果。

## 5 测试和交付证据

### 测试计划维护

测试格式、提交顺序和结果追加规则见[协作指南](../AGENTS.md#共享测试计划格式)。[共享测试计划](test-plan.md)保存完整 TC、执行环境、修前失败和修后结果；这里保留阶段覆盖安排。

| 验证范围 | 必覆盖场景 | 计划归属 |
| --- | --- | --- |
| 构建与启动 | 干净检出、JDK 26、JUnit、入口、JavaFX 依赖、退出 | P04、P08、P13 |
| 原 Pong 行为 | 双拍、边界、四向发球、速度、墙角、漏接、计分、Reset | P05、P06、P07 |
| 输入与生命周期 | 独立键位、失焦释放、多会话、重复开局、弹窗、计时与监听清理 | P05、P06、P08、P09 |
| UI 与模式切换 | 首页、设置与八色、帮助、SCORE、进出模式、全局／局部配置 | P09–P12 |
| 五模式重构 | 接触委托、比分订阅／取消、输入转换、页面创建与显示顺序，保留 M04 契约 | P09.1；TC-017.1–TC-017.5 |
| 新玩法与存储 | 两档电脑难度、同侧前后合作、四种限时道具、固定关卡、Boss 攻击／血量、损坏数据与重复保存 | P10–P12；TC-012.5–TC-012.14 |
| 分发与复测 | 同一 GitLab ZIP 的三端构建、资源／持久化／实玩；最终包变更影响 | P13.1、P14.2 |

M05 的 P09.1 用已有通过行为对照结构变化，不为纯重构制造新的玩法失败。12 月 6 日调整后，仅下列已选定的核心规则采用 TDD；其余功能直接开发，不强制测试先行。真实界面的菜单、焦点、反馈和退出单独验收。M06 的 P13.2 由实际测试记录汇总 README，保留课程要求的测试小节与用例表。

### M05 核心 TDD 与直接开发安排

| 任务 | 先失败再实现的核心规则 | 主责／复核 |
| --- | --- | --- |
| P09.4 | 已约定的对打／局／场结束条件、完成事件只触发一次，每次对打 SCORE 不重复展示 | Yiwei 完整实现／Zihui 独立复核 |
| P10.1 | 四种限时道具的生效、到期恢复、New Game／离场后的状态还原 | Yiwei／Zihui |
| P12.1 | 已完成结果只保存一次，重复回调和页面往返不重复写入 | Yiwei／Zihui |

只对这三组规则保留真实的失败测试 → 最小实现通过 → 整理代码 → 回归过程；具体参数、输入和 TC 在对应任务分支展开，不提前写成已完成。扩大 TDD 范围先取得 Yiwei 同意。其他界面、导航、电脑、合作、关卡和 Boss 等功能可直接开发，实现后运行保留的全套测试及受影响的桌面检查，按实际需要补覆盖；不要求每个功能开工前先改测试或测试计划。配色、排版、动效和白屏用视觉／GUI 检查，既有测试与历史结果保留，先实现后验证如实记录。

**P09.4 Issue 对齐。** 12 月 7 日按 Yiwei 授权，把已确认规则、倒计时、每球 SCORE、球速方向和完整分工写入 GitHub P09.4，并与本计划及英文项目计划对齐。核心 TDD 仍聚焦结束条件和单次完成通知，不扩展为所有界面和球速调整必须测试先行；当时 P14.1／P15.1 的核心规则已在 12 月 8 日分别转交 P10.1／P12.1，TDD 要求保留。具体测试用例在任务分支展开，学校同步另按授权执行。

**P09.2 历史交接。** Yiwei 要求 Zihui 的助手先备份自己的 GitHub 任务分支和旧版验证材料，再将该任务分支回退到包含本次约定的最新 develop，重新开发。实际回退由 Zihui 一侧操作，本次只提供交接文字，不在本机改写他的分支。回退之后这轮先不新增、修改或删除测试代码，也不先改测试计划；直接做已确认的首页／导航与对局入口改进。开发后运行现有回归并报告桌面检查；若现有断言与新契约冲突，先列明并等 Yiwei 确认，不删断言或放宽条件。旧版实测只作为旧版历史，不能当作重做后版本的通过结果。develop、main、其他任务分支和学校 GitLab 均不在该分支回退范围。

### README 引用与内部备忘待办

12 月 5 日约定：MR 聚焦实际改动、设计理由、取舍和验证，不强制单列正式 `References`，也不保留没有书目对应的引用编号。候选文献和后续 README 整理事项先留在本计划，不写进共享测试记录。完整书目信息见 [M04 学术来源](#m04-学术来源)，最终引用由 P13.2 对照实际实现核对。

| 待整理内容 | 现有线索与适用点 | 后续处理 |
| --- | --- | --- |
| 信息隐藏 | Parnas (1972)；P07.2/P07.4 的 `GameSession` 会话边界、几何封装与全局状态移除 | 核对原文和最终实现，说明实际解决的问题与代价 |
| MVC 职责分离 | Krasner and Pope (1988)；P08.1–P08.3 的模型、调度、JavaFX 交互与快照绘制 | 区分当前 snapshot/pull 方案与原文协作方式，GUI MVC 单独说明 |
| 重构手法 | Fowler (2018)；P07.5 的 Extract Method / Extract Class，特别是 `Ball.advanceTick()` 决策和 `PaddleSweep` | 按保留的实际改动核对手法名称、来源和取舍，不作为新增 GoF 模式计数 |
| M05 五模式 | GoF 书目；Lecture 02 的 Strategy、Lecture 03 的 Observer／Adapter／Factory Method、Lecture 04 的 Template Method | P09.1 实现后逐一核对参与者和对应章节、手头版本年份与取舍。MVC 另列，不把计划写成已采用 |

P13.2 由 Yiwei 汇总设计事实、来源线索并完成 README，Zihui 对照最终实现审核；双方核对原文适用性、书目信息和正文引用对应关系。最终只保留实际使用且能说明设计的来源。其他内部提醒按各任务归入本计划对应章节；已完成事项更新状态并指向正式记录。

### 可复现构建与维护文档

| Lecture 09 内容 | Pong 中的应用与验收 |
| --- | --- |
| 构建自动化、Ant 和 Maven，pp.1–11、17 | 通过原版 Ant 配置理解基线的编译入口。P04、P06.1、P08.1、P13.1 使用项目的 `pong/pom.xml`，由 POM 声明实际的依赖、插件和编译目标。修改 POM 后在 IDEA 重新加载 Maven 模型，从干净检出按文档命令构建。`test-compile` 检查游戏及测试源码能否编译，`test` 执行 JUnit。采用打包时在候选版本上核对实际产物、入口和资源加载。公开运行说明写明 JDK、执行目录及可复现命令 |
| Javadoc 的接口契约，pp.17–19 | P07、P08 和后续功能在改变公开契约时同步维护 Javadoc，说明有效输入、返回值、副作用和异常条件。P13.2 从最终源码生成文档，核对关键 API 的契约、入口和链接 |
| 测试计划、用例与运行证据，pp.19–25 | 沿用共享测试计划的表格。范围、分工与测试策略写在计划中。用例保留稳定 TC ID、起始状态、输入或步骤和可观察的预期。P06、P13.1 的实际结果记执行人、日期、环境、被测版本、观测值和状态，关联需要跟进的缺陷。保留修前复现与修后复测，用同一 TC ID 对照。P13.2 从这些实测记录汇总 README |

### 持续集成

P06.1 从编译检查起步，P07.1 已切换为干净的无头 Maven 全套 JUnit，覆盖面向 develop 的 MR 与 develop 更新。MR 核对运行的是该分支源码／测试，数量按实际发现报告；实体按键与窗口检查单独记录。候选发布复用 CI，并完成 P13.1 三端 ZIP 验证。历史 24 项失败及后续修复结果留在共享测试计划。

### GitLab 项目交付核对

| 交付或评分点 | 核对依据 |
| --- | --- |
| 比例与过程 | 本作业占课程 75%。Git 30%、重构 40%、新增 10%、文档 10%、视频 10%。保留实际 Issue、MR、分支、提交和双人审查 |
| 核心与创新 | 可玩的原 Pong、课程 MAIN/OPTION/INFO/SCORE、JavaFX MVC、可复现构建、有意义的测试。按实际交付记录前五项独立新增和前五种模式，说明设计理由与学术依据 |
| `README.md` | 根目录文件名保持不变，按详细规范最多 1,000 个英文单词，测试用例和表格不计。正文写实际开发和重大改动，用行内代码标记文件、类和方法，文字说明保留 |
| `diagram/` | P13.2 由 Yiwei 交最终高层类图 PDF，Zihui 审核。只画相关类、接口及真实关系，表现包和主要协作，可打开且与最终代码匹配 |
| `javadocs/` | P13.2 由 Yiwei 从最终源码用 IDE 生成，Zihui 审核，抽查可用入口、类职责和公开方法的实际契约 |
| `video/` | P14.1 由 Zihui 录制并讲解游戏功能演示、Yiwei 录制并讲解其余部分；Zihui 剪辑和加字幕，交最长十分钟的 MP4；覆盖游戏、Git、维护／重构、模式、新增、文档测试、真实个人贡献和必要使用声明 |
| 学校 GitLab | 核对仓库为 Private、指定老师有 Maintainer 权限，并保留所有供评估的任务分支 |
| 格式风险 | 规范列明错误文档或媒体格式每项扣 5 分，错误文件名、文件夹名或目录结构每项扣 2 分。README 超限每多一词扣 1 分，视频超时扣 2 分。零分情形见正式规范，包括用新游戏替换原代码、公开仓库、缺任一指定老师及违规使用 GenAI |

两人本人负责正式代码、测试、构建配置、反思和视频内容。课程允许的文档辅助按正式要求核对和披露。正式工作以课程原件和老师最新通知为准。

## 6 分工与交接

| 成员 | 主要责任 |
| --- | --- |
| Yiwei Zhang（20721596，`zyw0815`） | 协调、领域状态、球拍/碰撞/计分、五模式重构整合、电脑难度／道具与对应界面测试，P12.1 的 CSV 榜单／历史、背景设置及 M05 验收。M06 的 P13.2 负责全部项目文档；M07 的 P14.1 统筹录制、讲解游戏功能演示以外的部分并复核成片，复核三端验证和最终交付；保留对 Zihui 单人／合作关卡和 Boss 的复核职责 |
| Zihui Zeng（20721430，`xinguangjun`） | 主导 Maven/JUnit 工具链、键盘与窗口、JavaFX 迁移、本次输入 Adapter／页面创建与显示重构的独立复核、共享 UI 与导航；P11.1 完整负责单人／合作打砖块、道具接入和 Boss 的规则、测试和界面。M06 的 P13.1 主责三端验证并审核 Yiwei 的全部文档；M07 录制并讲解游戏功能演示、剪辑视频和加字幕，P14.2 主责最终交付检查；保留对 Yiwei 电脑／道具、持久化／设置和验收的复核职责 |
| 两人 | 先约定共享接口和所有权，再按 P10.1 → P11.1 → P12.1 串行开发；另一人复核当前任务。分别运行和记录自己的环境与结果，各自真实提交、交叉审查。一起验证候选、演示和学校 GitLab 的最终交付 |

建议每周安排一次接口或联调、一次互审和一次共同验收，具体时段由两人协调。共享文件约定章节负责人和接入顺序。遇到工期变化，先保住原版回归、已确认缺陷修复、课程必做界面、跨平台验证和正式交付。M05 先保证选定玩法各自完整，未完成的候选单独记录。

从本计划向英文项目计划摘录时，登记已确认的阶段范围；尚未建立的任务明确标为计划标题，实际建单后再核对标题、分工及平台字段。记录分工、验收、已验证的结果与变更原因。私有课件索引、源码推演及内部候选留在这里。用所在平台的任务编号、实际被测构建描述及仓库相对路径定位。日常 Git、语言、标签、MR、保留分支和同步步骤见 [协作指南](../AGENTS.md)。

### 当前交接与同步

- **当前下一步。** M05 已验收并合入 GitHub main，按上方四项推进 M06／M07；不要继续使用 P10.1 或 P11.1 尚未完成的历史交接作为当前状态。
- **文档和提交。** 本轮在 develop 同次更新英文 `Plan/plan.md` 的 M06／M07 及测试计划的相关任务引用，使用英文提交；`AGENTS.md` 和本计划单独中文提交。README、类图和 Javadocs 的实际制作属于 P13.2，不把本轮计划调整登记为已完成交付物。
- **学校待授权同步。** 本轮新增的共享改动为 `Plan/plan.md`、`Plan/test-plan.md`；四条 Issue 和两个里程碑也需按学校实际编号、标签、负责人和日期建立或调整。`AGENTS.md`、本计划和平台 CI 保持私有／平台独立。学校本地修改、提交与推送继续由 Yiwei 逐笔安排。
- **证据和接入。** P13.1 由 Zihui 汇总真实三端结果，P13.2 由 Yiwei 在其后整理测试证据；保留实际执行人、日期和被测范围，TC-013 未实测前维持 Planned／Not run。12 月 13 日视频分工更新为 Zihui 录制并讲解游戏功能演示、Yiwei 录制并讲解其余部分，Zihui 继续负责剪辑字幕。

### P09.1 学校同步安排

**开工基线（历史）。** 12 月 6 日开分支前已核对：GitHub 的 P09.1 已正式批准、合并且关闭 Issue，合并后及补记录后 CI 均通过 155 项；最终共享内容从 GitHub develop 取得。本次开分支前学校本地位于 develop，工作区干净，已由 Yiwei 推送 M05 的 Plan/plan.md，三处分工正确；尚未加入 P09.1 代码或测试记录，原 21 项源码／测试／POM 输入仍与已验收 M04 相同。学校线上状态在实际开工前通过 Edge 复核，不把本地远程跟踪缓存当成新的线上确认。

**任务与权限。** 学校 P09.1 是 Issue #28，GitHub 是 #67；MR 编号也各自核对，不直接照抄。12 月 6 日按 Yiwei 本次授权，助手已从经 Edge 核对的最新学校 develop 创建并切换到本地分支 `yiwei-zhang/p09.1-apply-five-oo-patterns`；开分支时学校 Issue #28 为 Open，本地 27 个跟踪文件内容与开分支前相同，分支当时尚未推送。每次 Yiwei 指定开始哪一笔或哪一组，助手只修改对应学校本地文件，Yiwei 检查、提交和推送；本规划不授权一次执行全部步骤，不代办学校网络 CLI／API、评论、审批或合并。

**本地修改分组建议。** 已按实际文件范围核对，可分为 1–3、4、5–7、8、9 五组，仍保留原来九笔独立提交。1–3 分别是测试计划、Strategy 和 Observer，文件互不重叠；5–7 分别是页面实现、测试和验证文档，也可分文件提交。3／4 同时改 PongSessionController 和 FxPongController，须先提交第 3 笔，再写第 4 笔，避免同一文件混入两阶段变化。第 3 笔采用最终 ScoreObserver 契约文案，第 4 笔纳入最终控制器释放顺序。每个实现阶段先在独立副本验证，再写对应学校本地文件；第 7 笔只能在最终检查完成后登记。8 等 Zihui 本人确认，9 等学校实际合并及流水线。第 1–8 笔现已由 Yiwei 按预定分组提交推送并通过任务 MR 合入学校 develop。第 9 笔只补合并后记录，学校两份英文 Plan 等 Yiwei 检查、提交及推送；本私有计划单独保留，不进入学校提交。

**第 1–3 笔本地交接（历史）。** 12 月 6 日，先在独立副本依次验证修前基线、Strategy 阶段和 Observer 阶段，各为 132 项／9 类，失败、错误、跳过均为零；额外临时副本中的接触查询 9 项、比分订阅及会话替换 10 项通过，Observer 阶段 14 个生产源码的严格 Javadoc 无警告。随后只写入这三笔的 10 个学校本地文件；实际 25 项源码／测试／POM 输入与受检 Observer 阶段一致。169 条原用例和历史保留，仅去除两处时区后缀；新增五条 TC-017 仍为 Planned / Not run。新增模式测试暂只在临时验证副本使用，学校测试代码留待第 6 笔同步。已核对 511 个本地文档链接，并在额外副本验证补丁反向应用及恢复脚本。学校索引和历史在写入时保持原状态；Yiwei 随后已按预定文件组分三笔提交，已核对内容一致，推送仍由 Yiwei 处理。

**第 4 笔本地交接（历史）。** 12 月 6 日已核对前三笔提交与对应文件组、内容一致，学校工作区干净。独立副本的 Adapter 接入前后各通过原有 132 项／9 类；临时加入的 FxInputAdapterTest 通过 7 项，覆盖 Q/A／方向键转换、事件消费、无关／typed 事件、独立及反向输入、失焦与重复释放。16 个生产源码的严格 Javadoc 无警告。随后只写入 PaddleInput、FxInputAdapter、PongSessionController、FxPongController 四份最终确认源文件，保留先停止会话再释放适配器的顺序；实际 27 项源码／测试／POM 与受检 Adapter 阶段一致。其余 29 个学校跟踪文件内容不变，学校测试代码和共享文档不在这笔修改范围。补丁反向应用及带内容校验的恢复脚本已在额外副本通过；学校提交与推送交由 Yiwei，下一组 5–7 等待授权。

#### A · 同步代码和本机检查：第 1–7 笔

| 笔次与英文提交标题 | 对应文件与范围 | 验证及状态 |
| --- | --- | --- |
| 1 · docs(test): define P09.1 checks and record the passing baseline | Plan/test-plan.md：只展开 P09.1 流程、TC-017.1–.5 的输入／预期、修前基线；去时区后缀，不改历史日期／结果 | 原 21 项输入核对，记录实际运行或同源证据复用的方法；五条新用例先为 Planned / Not run，不提前写已完成 |
| 2 · refactor(physics): delegate contact queries to obstacle strategies | Ball、ContactQuery、WallContactQuery、PaddleContactQuery | 使用 Strategy 阶段的已通过来源；旧 132 项回归通过，不提前混入订阅或输入结构 |
| 3 · refactor(score): publish complete score updates to explicit observers | GameSession、ScoreObserver、PongSessionController、PongView、FxPongController 的 Observer 阶段变化 | 使用 Observer 接入后的可运行快照，不直接复制依赖尚不存在 Adapter 的最终控制器；旧套件通过，核对初次／Reset／点后通知及取消 |
| 4 · refactor(input): adapt JavaFX events to logical paddle actions | PaddleInput、FxInputAdapter、PongSessionController、FxPongController | 旧套件通过；纳入已确认的最终关闭顺序和公开契约修正，先停会话再释放适配器 |
| 5 · refactor(fx): create owned pages through factory and display template | FxPongApplication、FxPage、GamePage、SessionEndedPage | 两种模式共一笔可运行页面变化，创建覆盖和固定显示序列分别举证；旧套件与页面／关闭检查 |
| 6 · test(pong): cover pattern boundaries and reuse shared fixtures | ContactQueryTest、ScoreObserverTest、FxInputAdapterTest、PongGameFlowTest、BallMovementTest | 测试代码单独提交，保留原 TC 和有效断言，复用速度夹具；全套为 155 项、12 类 |
| 7 · docs(test): record P09.1 macOS checks and pending evidence confirmation | Plan/test-plan.md 记录测试映射、本机结果、扫描及保留建议；Plan/plan.md 只登记学校任务分支进度，不改正确分工 | 最终 33 项构建输入须与已验证 P09.1 相同；完整 Maven、Javadoc、链接及必要本机检查通过。已有相同源码的桌面证据可按原日期／方法复用。五条 TC 暂为 Blocked，原因是学校侧独立证据确认待完成，不写成 Windows 从未运行 |

**这一阶段的边界。** 只加入五条 TC-017，共 174 条，保留原 169 条用例及所有 M04 历史；TC-012.1–.14 仍是内部预留，不随 P09.1 同步。中间实现按对应可运行阶段取文件，最终内容再与 GitHub develop 核对，不能整份混用最终控制器和旧接口。既定键位、600 px/s、50 ms、1500 ms、几何和计分顺序不变。CI 使用学校已有配置，不复制 GitHub workflow，也不在本轮调整工具链。

#### B · 确认已有 Windows 证据：评论／回复与第 8 笔

第 7 笔推送后，先核对全部 33 项源码／测试／POM 输入完全一致，再由两人各自在学校 Issue 发表本人的结果或确认；助手只在 Yiwei 明确要求时提供／发布 Yiwei 的评论，不冒用 Zihui 发表回复。GitHub 的 Windows 实测可沿用原报告日期、方法和范围，请 Zihui 确认它对当前学校同源版本仍适用；没有具体差异或覆盖缺口时，不因复制仓库而强制重跑全量 Windows／物理手感测试，也不能把复用写成又执行了一次。

| 笔次与英文提交标题 | 对应文件与范围 | 完成条件 |
| --- | --- | --- |
| 8 · docs(test): record confirmed Windows evidence and pass P09.1 checks | Plan/test-plan.md 登记 Zihui 本人对当前同源版本的确认及原 Windows 结果，将 TC-017.1–.5 更新为 Pass；Plan/plan.md 更新学校任务进度 | 评论／回复已由本人确认，33 项输入相同，原日期和实际范围保留；这笔不写学校 MR 已批准、已合并或 M05 完成 |

#### C · 学校任务 MR 与第 9 笔

第 8 笔已提交推送，Yiwei 已开学校任务 MR !31，关联学校 Issue #28，保留五种模式的实际协作和取舍；未恢复已由 Yiwei 删除的 MR／Issue 泛泛辅助表述。学校 Plan/plan.md 中 Yiwei 已决定保留的分工末句保持原样。已核对 Assignee 为 Yiwei、Reviewer 为 Zihui、M05 里程碑及 chore／test／M05 标签。

**学校合并与第 9 笔本地交接（12 月 6 日）。** Edge 实际页面确认：Zihui 于 18:00 正式批准当前学校任务 MR，并报告当前构建全套 155 项通过、失败／错误／跳过均为零；Yiwei 于 18:22 合入 develop，评估分支保留。任务 MR 流水线为 #1233；合并后 develop 流水线 #1241、作业 #2298 的实际日志同样为 155 项全部通过、BUILD SUCCESS 和 Job succeeded。检出阶段出现 runner Git pack-index 诊断，随后成功检出 develop 并完成构建；将该诊断与 JUnit 的零失败／错误分开记录，不写成 CI 全程没有诊断。

第 9 笔仅在学校本地更新 Plan/plan.md、Plan/test-plan.md：登记真实批准、合并、合并后 CI 和证据适用性；保留第 8 笔的 26 项专项结果、原 169 条历史用例及五条 TC-017 的 Pass。本私有计划同步更新学校交接状态，另行中文提交，不同步学校。当前为本地已准备，等待 Yiwei 检查、提交及推送；学校 Issue 当前仍为 Open、验收 1/8；第 9 笔推送后的 CI 和剩余验收勾选／关闭，待 Yiwei 实际完成后核对。P09.1 完成不写成 M05 验收，也不自动开工后续任务。

| 笔次与英文提交标题 | 对应文件与范围 | 完成条件 |
| --- | --- | --- |
| 9 · docs(test): record P09.1 school integration and verified results | 学校 Plan/plan.md 与 Plan/test-plan.md 已准备真实审批、合并及 develop CI 结果；本私有计划单独记录交接 | 学校 MR 已合并、develop CI 155 项通过；本地文档等待 Yiwei 检查、提交及推送。推送后再核对实际流水线和 Issue 关闭，不提前写已完成 |

#### 最终一致性验收

- 比较全部 **38 个共享文件**，不是只比较源码：33 项源码／测试／POM 逐字一致，README、.gitignore、M01 基线三份也须一致；两份 Plan 按最新确认版逐段比较。
- 日期字段文案、各平台真实审批／合并／CI 事件若产生差异，单独列明并请 Yiwei 确认；其余共享内容差异应消除。不得为凑“相同”而改写真实执行日期或把一个平台的事件当作另一平台已经发生。需要额外调整 GitHub 共享文案时先提出差异和建议，取得同意后再修改。
- 共享新增／修改仍为 22 个文件。AGENTS.md、双人计划、Requirement、本机配置、临时探针／日志、私有链接及对应私有提交不进学校仓库，不整串搬运 GitHub 分支历史。MR 的 Related issue 使用学校编号，不照抄 GitHub 编号。
- 当前全部 33 项源码／测试／POM 与 GitHub 已验收版一致；README、.gitignore 和 M01 基线也一致，共 36 个共享文件逐字相同。两份 Plan 保留真实平台差异：日期字段写法、学校额外 26 项专项及 MR 中报告的当前构建全套结果、各自实际批准／合并／CI 记录。学校 CI 配置沿用本平台，未复制 GitHub workflow。本次不修改 GitHub 共享文档；若后续要统一新增的学校验证记录，先请 Yiwei 授权。第 9 笔推送后再核对两份 Plan 和流水线，学校 Issue 的关闭按实际页面登记；P09.1 只完成该任务，不提前验收 M05 其他任务。

### M05 后续测试规划候选

TC-012.1 和 TC-012.4 已有共享用例及实测；其余下列编号仍是内部预留，尚未执行。保留编号，按新三项任务调整归属，具体输入、预期和类／方法映射在相应任务分支展开，再写共享测试计划；不在 develop 提前制造功能测试。

| 预留编号 | 对应任务 | 检查方向 |
| --- | --- | --- |
| TC-012.1 | P09.2（已完成） | 首页图片、导航、返回和重新进入 |
| TC-012.2–.3 | P12.1 | 八种背景色、准确的模式说明 |
| TC-012.4 | P09.4（已完成） | 单次 SCORE、单局 11 分净胜两分、3 秒等待、开局锁拍、菜单／New Game、球速和生命周期 |
| TC-012.5 | P10.1 | 两档电脑难度与本地双人切换 |
| TC-012.6 | P11.1 | 同侧前后双拍、救球与共享结果 |
| TC-012.7 | P10.1 | 四种道具激活、超时恢复、New Game 和退出；核心 TDD |
| TC-012.8 | P10.1 | 两档电脑与道具开关组合 |
| TC-012.9 | P11.1 | 单人关卡、砖块／生命／过关及快慢球伤害 |
| TC-012.10 | P11.1 | 合作打砖块及道具组合 |
| TC-012.11 | P11.1 | Boss 血量、攻击、速度影响伤害、胜负和重试 |
| TC-012.12 | P11.1 | 合作 Boss |
| TC-012.13 | P12.1 | CSV 榜单／历史、可比配置、重复保存核心 TDD 和错误处理 |
| TC-012.14 | P12.1 | 跨模式、组合、视觉一致性和生命周期统一验收 |

**共享文档边界。** M04 后曾为 169 条用例，P09.1 增至 174 条；这些是对应阶段的历史数量，不作为后续删减目标。P09.4 合入后的 GitHub develop 共有 199 条用例行，保留 P09.2、P09.4 的验收与各阶段历史结果。新任务先在自己的分支记录实际结果，合并后随任务进入 develop；不能再用旧的 M04／P09.1 数量覆盖现有测试计划。学校同步按当次授权逐文件核对共享内容，范围外工作只提建议。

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

以下是供最终 README 核对的来源候选和适用线索，不是已定稿的正式参考文献表。完整引用由 P13.2 结合最终实现和原文统一筛选；本节不用于宣称某种模式已经采用。

- Martin Fowler (2018). *Refactoring: Improving the Design of Existing Code*, 2nd ed. 重构步骤和手法按实际改动引用。 [作者说明](https://martinfowler.com/books/refactoring.html)
- David L. Parnas (1972). “On the Criteria To Be Used in Decomposing Systems into Modules.” *Communications of the ACM*, 15(12), 1053–1058. 会话边界和配置归属可用信息隐藏解释。 [论文](https://john.cs.olemiss.edu/~hcc/csci658/notes/localcopy/Parnas_Criteria_Decomposing.pdf)
- Glenn E. Krasner and Stephen T. Pope (1988). “A Cookbook for Using the Model-View-Controller User Interface Paradigm in Smalltalk-80.” *Journal of Object-Oriented Programming*, 1(3), 26–49. 对照模型、输入控制和表示的职责。 [论文](https://files.ifi.uzh.ch/rerg/amadeus/teaching/courses/ase_fs10/KrasnerPope1988.pdf)
- Erich Gamma, Richard Helm, Ralph Johnson and John Vlissides. *Design Patterns: Elements of Reusable Object-Oriented Software*. Addison-Wesley, ISBN 978-0-201-63361-0. 最终引用使用手头版本的年份与对应章节。 [出版社书目](https://www.informit.com/store/design-patterns-elements-of-reusable-object-oriented-9780201633610)
